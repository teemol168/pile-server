package com.anbei.pile.constant;

/**
 * 云快充协议帧类型常量
 * 
 * @author shuzhong
 * @createTime 2025/10/24
 */
public class FrameType {
    /**
     * 注册心跳帧
     */
    // 登录相关
    public static final byte LOGIN_REQUEST = 0x01;
    public static final byte LOGIN_RESPONSE = 0x02;
    
    // 心跳相关
    public static final byte HEARTBEAT_REQUEST = 0x03;
    public static final byte HEARTBEAT_RESPONSE = 0x04;

    // 计费模型相关
    public static final byte FEE_CHECCK_REQUEST = 0x05;
    public static final byte FEE_CHECCK_RESPONSE = 0x06;
    public static final byte FEE_REQUEST_REQUEST = 0x09;
    public static final byte FEE_REQUEST_RESPONSE = 0x0A;

    /**
     * 运营平台交互帧
     */
    // 充电桩主动请求 启动充电
    public static final byte CHARGE_START_REQUEST_PILE = 0x31;
    public static final byte CHARGE_START_RESPONSE_PILE = 0x32;
    //运营平台远程控制启动充电
    public static final byte CHARGE_START_REQUEST_PLATFORM = 0x34;
    public static final byte CHARGE_START_RESPONSE_FLATFORM = 0x33;
    // 充电停止相关
    public static final byte CHARGE_STOP_REQUEST = 0x36;
    public static final byte CHARGE_STOP_RESPONSE = 0x35;
    //交易账单上报
    public static final byte TRADE_RECORD_REPORT = 0x3B;
    public static final byte TRADE_RECORD_RESPONSE = 0x40;

    /**
     * 数据上报帧
      */
    public static final byte REALTIME_DATA_REQUEST = 0x12;
    public static final byte REALTIME_DATA_REPORT = 0x13;

    public static final byte HANDSHAKE_RESPONSE = 0x15;
    public static final byte CHARGE_END_RESPONSE = 0x19;  //充电结束
    public static final byte CHARGE_STOP_REPORT = 0x21;  //充电桩与 BMS 充电阶段充电机中止报文
    public static final byte BMS_STOP_REPORT = 0x1D;  //充电阶段 BMS 中止
    public static final byte ERROR_PILE_BMS_REPORT = 0x1B;
    public static final byte BMS_PARAM_CONFIG = (byte) 0x17;  // 参数配置
    public static final byte BMS_CHARGING_INFO = (byte) 0x25; //充电桩与 BMS 充电过程 BMS 信息

    /**
     * 维护指令帧
     */
    public static final byte RESTART_REQUEST = (byte) 0x92;
    public static final byte RESTART_RESPONSE = (byte) 0x91;

    public static final byte UPGRADE_REQUEST = (byte) 0x94;      // 远程更新指令
    public static final byte UPGRADE_RESPONSE = (byte) 0x93;     // 远程更新应答

    public static final byte TIME_SYNC_REQUEST  = (byte) 0x56;  // 对时设置
    public static final byte TIME_SYNC_RESPONSE = (byte) 0x55;  // 对时应答
    /**
     * 设置命令
     */
    public static final byte SET_FEE_STRATEGY_REQUEST = (byte) 0x58;
    public static final byte SET_FEE_STRATEGY_RESPONSE = (byte) 0x57;
    public static final byte SET_PILE_PARAM_REQUEST = (byte) 0x52;   //设置充电桩参数
    public static final byte SET_PILE_PARAM_RESPONSE = (byte) 0x57;

    public static final byte SET_QR_CODE_REQUEST = (byte) 0xF0;  // 下发二维码
    public static final byte SET_QR_CODE_RESPONSE = (byte) 0xF1; // 应答


    // 帧起始标识
    public static final byte FRAME_START_FLAG = 0x68;

    // 加密标志
    public static final byte ENCRYPT_NONE = 0x00;
    public static final byte ENCRYPT_AES = 0x01;

    // 响应结果
    public static final byte RESULT_SUCCESS = 0x00;
    public static final byte RESULT_FAILURE = 0x01;


    private FrameType() {
        // 工具类，禁止实例化
    }
}
