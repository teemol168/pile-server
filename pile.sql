/*
SQLyog v10.2 
MySQL - 5.7.15-log : Database - engine_backend
*********************************************************************
*/

/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
CREATE DATABASE /*!32312 IF NOT EXISTS*/`engine_backend` /*!40100 DEFAULT CHARACTER SET utf8mb4 */;

USE `engine_backend`;

/*Table structure for table `t_fee_strategy` */

DROP TABLE IF EXISTS `t_fee_strategy`;

CREATE TABLE `t_fee_strategy` (
  `id` int(20) NOT NULL AUTO_INCREMENT,
  `strategy_code` varchar(20) NOT NULL COMMENT '策略编码/计费模型',
  `name` varchar(100) NOT NULL COMMENT '策略名称',
  `region` varchar(50) DEFAULT NULL COMMENT '适用地区',
  `description` varchar(255) DEFAULT NULL COMMENT '描述',
  `fee_detail_json` json NOT NULL COMMENT '电价明细配置(JSON存储尖峰平谷时段)',
  `effective_date` date DEFAULT NULL COMMENT '生效日期',
  `expire_date` date DEFAULT NULL COMMENT '失效日期',
  `status` tinyint(4) DEFAULT '1' COMMENT '状态: 1启用,0禁用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `strategy_code` (`strategy_code`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COMMENT='电价策略表(JSON结构)';

/*Data for the table `t_fee_strategy` */

insert  into `t_fee_strategy`(`id`,`strategy_code`,`name`,`region`,`description`,`fee_detail_json`,`effective_date`,`expire_date`,`status`,`create_time`,`update_time`) values (1,'0003','北京市2024年尖峰平谷电价策略','广东','北京市2024年充电桩标准电价策略，尖时段10:00-12:00/19:00-21:00，谷时段21:00-次日08:00','[{\"type\": \"尖\", \"price\": 1.3, \"periods\": [{\"end\": \"15:00\", \"start\": \"14:00\"}], \"servicePrice\": 0.16}, {\"type\": \"峰\", \"price\": 1.14, \"periods\": [{\"end\": \"11:00\", \"start\": \"10:00\"}, {\"end\": \"12:00\", \"start\": \"11:00\"}, {\"end\": \"19:00\", \"start\": \"15:00\"}], \"servicePrice\": 0.16}, {\"type\": \"平\", \"price\": 0.68, \"periods\": [{\"end\": \"10:00\", \"start\": \"08:00\"}, {\"end\": \"14:00\", \"start\": \"12:00\"}, {\"end\": \"23:59\", \"start\": \"19:00\"}], \"servicePrice\": 0.17}, {\"type\": \"谷\", \"price\": 0.28, \"periods\": [{\"end\": \"08:00\", \"start\": \"00:00\"}], \"servicePrice\": 0.19}]','2024-01-01','2024-12-31',1,'2025-11-02 16:11:58','2025-11-07 16:18:32'),(3,'0002','示例数据',NULL,NULL,'[{\"type\": \"尖\", \"price\": 2, \"periods\": [{\"end\": \"06:00\", \"start\": \"00:00\"}], \"servicePrice\": 0.4}, {\"type\": \"峰\", \"price\": 2, \"periods\": [{\"end\": \"12:00\", \"start\": \"06:00\"}], \"servicePrice\": 0.4}, {\"type\": \"平\", \"price\": 4, \"periods\": [{\"end\": \"18:00\", \"start\": \"12:00\"}], \"servicePrice\": 0.4}, {\"type\": \"谷\", \"price\": 5, \"periods\": [{\"end\": \"23:59\", \"start\": \"18:00\"}], \"servicePrice\": 0.4}]',NULL,NULL,1,'2025-11-07 16:10:11','2025-11-11 09:32:34');

/*Table structure for table `t_pile` */

DROP TABLE IF EXISTS `t_pile`;

CREATE TABLE `t_pile` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `pile_code` varchar(32) NOT NULL COMMENT '充电桩编码（BCD码转字符串）',
  `station_id` bigint(20) NOT NULL COMMENT '所属充电站ID',
  `name` varchar(100) DEFAULT NULL COMMENT '桩名称',
  `type` tinyint(4) DEFAULT '0' COMMENT '桩类型：0=交流桩，1=直流桩',
  `gun_count` tinyint(4) DEFAULT '1' COMMENT '枪数量',
  `protocol_version` varchar(10) DEFAULT 'V1.0' COMMENT '协议版本',
  `software_version` varchar(20) DEFAULT NULL COMMENT '软件版本号',
  `install_position` varchar(100) DEFAULT NULL COMMENT '安装位置或编号',
  `status` varchar(20) DEFAULT 'OFFLINE' COMMENT '状态: ONLINE, OFFLINE, CHARGING, FAULT',
  `last_heartbeat` datetime DEFAULT NULL COMMENT '最后心跳时间',
  `last_login` datetime DEFAULT NULL COMMENT '最后登录时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `pile_id` (`pile_code`),
  KEY `idx_station_id` (`station_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COMMENT='充电桩主表';

/*Data for the table `t_pile` */

insert  into `t_pile`(`id`,`pile_code`,`station_id`,`name`,`type`,`gun_count`,`protocol_version`,`software_version`,`install_position`,`status`,`last_heartbeat`,`last_login`,`create_time`,`update_time`) values (1,'55031412782305',0,NULL,0,2,'V1.5','D20v7.45',NULL,'OFFLINE','2025-11-11 10:07:45','2025-11-11 10:07:32','2025-11-02 15:51:12','2025-11-11 10:10:17'),(2,'77031000001805',0,NULL,0,2,'V1.5','V4.1.50',NULL,'ONLINE','2026-04-23 22:46:25','2026-04-23 22:45:05','2026-04-23 16:27:51','2026-04-23 22:46:24');

/*Table structure for table `t_pile_fee_strategy` */

DROP TABLE IF EXISTS `t_pile_fee_strategy`;

CREATE TABLE `t_pile_fee_strategy` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `pile_code` varchar(32) NOT NULL COMMENT '充电桩ID',
  `fee_strategy_id` bigint(20) NOT NULL COMMENT '价格策略ID',
  `bind_type` tinyint(4) DEFAULT '1' COMMENT '绑定类型: 1=人工设置, 2=区域默认',
  `effective_date` date DEFAULT NULL COMMENT '生效日期',
  `expire_date` date DEFAULT NULL COMMENT '失效日期',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_pile_strategy` (`pile_code`,`fee_strategy_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COMMENT='充电桩与电价策略绑定表';

/*Data for the table `t_pile_fee_strategy` */

insert  into `t_pile_fee_strategy`(`id`,`pile_code`,`fee_strategy_id`,`bind_type`,`effective_date`,`expire_date`,`create_time`,`update_time`) values (1,'55031412782305',1,1,NULL,NULL,'2025-11-03 00:53:06','2025-11-11 09:35:17');

/*Table structure for table `t_pile_gun` */

DROP TABLE IF EXISTS `t_pile_gun`;

CREATE TABLE `t_pile_gun` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `pile_code` varchar(32) NOT NULL COMMENT '充电桩编码',
  `gun_no` tinyint(4) NOT NULL COMMENT '枪号 1-8',
  `status` varchar(20) NOT NULL DEFAULT 'OFFLINE' COMMENT 'OFFLINE,FAULT,IDLE,CHARGING',
  `gun_returned` tinyint(1) NOT NULL DEFAULT '2' COMMENT '归位: 0=否 1=是 2=未知',
  `gun_connected` tinyint(1) NOT NULL DEFAULT '0' COMMENT '插枪: 0=否 1=是',
  `voltage` decimal(6,1) DEFAULT '0.0' COMMENT '输出电压 V ×0.1',
  `current` decimal(6,1) DEFAULT '0.0' COMMENT '输出电流 A ×0.1',
  `gun_temp` tinyint(4) DEFAULT '0' COMMENT '枪线温度 ℃，偏移-50',
  `gun_code` varchar(16) DEFAULT '' COMMENT '枪线编码 16位十六进制',
  `soc` tinyint(3) unsigned DEFAULT '0' COMMENT 'SOC %',
  `battery_max_temp` tinyint(4) DEFAULT '0' COMMENT '电池最高温度 ℃，偏移-50',
  `charged_minutes` int(11) DEFAULT '0' COMMENT '累计充电时间(分)',
  `remain_minutes` int(11) DEFAULT '0' COMMENT '剩余时间(分)',
  `energy` decimal(12,4) DEFAULT '0.0000' COMMENT '充电度数 kWh ×0.0001',
  `loss_energy` decimal(12,4) DEFAULT '0.0000' COMMENT '计损度数 kWh',
  `charged_amount` decimal(12,4) DEFAULT '0.0000' COMMENT '已充金额 元',
  `fault_bits` int(10) unsigned DEFAULT '0' COMMENT '硬件故障位图 18位',
  `fault_desc` varchar(500) DEFAULT '' COMMENT '故障描述，缓存用',
  `transaction_id` varchar(64) DEFAULT NULL COMMENT '当前交易流水号',
  `last_transaction_id` varchar(64) DEFAULT NULL COMMENT '最近完成的交易号',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_pile_gun` (`pile_code`,`gun_no`),
  KEY `idx_status` (`status`),
  KEY `idx_update` (`update_time`),
  KEY `idx_transaction` (`transaction_id`)
) ENGINE=InnoDB AUTO_INCREMENT=75 DEFAULT CHARSET=utf8mb4 COMMENT='充电枪实时状态表（最新）';

/*Data for the table `t_pile_gun` */

insert  into `t_pile_gun`(`id`,`pile_code`,`gun_no`,`status`,`gun_returned`,`gun_connected`,`voltage`,`current`,`gun_temp`,`gun_code`,`soc`,`battery_max_temp`,`charged_minutes`,`remain_minutes`,`energy`,`loss_energy`,`charged_amount`,`fault_bits`,`fault_desc`,`transaction_id`,`last_transaction_id`,`update_time`) values (1,'55031412782305',2,'1',2,0,'0.0','0.0',8,'0000000000000000',0,-50,0,0,'0.0000','0.0000','0.0000',0,'无','0',NULL,'2025-11-11 10:07:46'),(2,'55031412782305',1,'1',2,0,'0.0','0.0',7,'0000000000000000',0,-50,0,0,'0.0000','0.0000','0.0000',0,'无','0',NULL,'2025-11-11 10:07:45'),(3,'77031000001805',1,'2',1,1,'0.0','0.0',-50,'0000000000000000',0,-50,0,0,'0.0000','0.0000','0.0000',0,'无','0',NULL,'2026-04-23 20:04:36');

/*Table structure for table `t_station` */

DROP TABLE IF EXISTS `t_station`;

CREATE TABLE `t_station` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `station_code` varchar(32) NOT NULL COMMENT '充电站编码',
  `name` varchar(100) NOT NULL COMMENT '充电站名称',
  `operator` varchar(100) DEFAULT NULL COMMENT '所属运营商',
  `province` varchar(50) DEFAULT NULL COMMENT '省份',
  `city` varchar(50) DEFAULT NULL COMMENT '城市',
  `district` varchar(50) DEFAULT NULL COMMENT '区县',
  `address` varchar(255) DEFAULT NULL COMMENT '详细地址',
  `longitude` decimal(10,6) DEFAULT NULL COMMENT '经度',
  `latitude` decimal(10,6) DEFAULT NULL COMMENT '纬度',
  `fee_strategy_id` int(20) DEFAULT NULL COMMENT '站点默认电价策略ID',
  `status` varchar(20) DEFAULT 'NORMAL' COMMENT '状态：NORMAL、MAINTENANCE、OFFLINE',
  `open_time_start` time DEFAULT NULL COMMENT '营业开始时间',
  `open_time_end` time DEFAULT NULL COMMENT '营业结束时间',
  `facilities` varchar(100) DEFAULT NULL COMMENT '设施列表：地上,便利店,厕所,休息室',
  `parking_fee_rule` varchar(200) DEFAULT NULL COMMENT '停车费规则说明',
  `occupy_fee_rule` varchar(200) DEFAULT NULL COMMENT '展位费说明',
  `occupy_fee_rate` decimal(10,2) DEFAULT NULL COMMENT '超时占位费(元/分钟)',
  `occupy_fee_cap` decimal(10,2) DEFAULT NULL COMMENT '占位费封顶(元)',
  `occupy_free_minutes` tinyint(4) DEFAULT NULL COMMENT '免费占位时长(分钟)',
  `images` varchar(500) DEFAULT NULL COMMENT '图片列表，逗号分隔',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `station_code` (`station_code`),
  KEY `idx_city` (`city`),
  KEY `idx_operator` (`operator`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COMMENT='充电站主表';

/*Data for the table `t_station` */

insert  into `t_station`(`id`,`station_code`,`name`,`operator`,`province`,`city`,`district`,`address`,`longitude`,`latitude`,`fee_strategy_id`,`status`,`open_time_start`,`open_time_end`,`facilities`,`parking_fee_rule`,`occupy_fee_rule`,`occupy_fee_rate`,`occupy_fee_cap`,`occupy_free_minutes`,`images`,`create_time`,`update_time`) values (1,'JW123456','第一个充电站','aa',NULL,NULL,NULL,'aaaaa',NULL,NULL,4,'NORMAL','00:00:00','23:59:59',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'2026-02-28 22:56:46','2026-02-28 22:56:46');

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
