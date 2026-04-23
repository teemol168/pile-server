package com.anbei.pile.service;

import com.anbei.pile.model.db.FeeStrategy;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @author shuzhong
 * @Description
 *  * 计费模型策略Service（协议业务核心）
 *  * 协议依据：6.5~6.8节计费模型交互流程、9.5节计费模型设置
 * @createTime 2025/11/2 22:14
 */

public interface FeeStrategyService extends IService<FeeStrategy> {
    /**
     * 处理桩端0x05命令：计费模型验证请求
     * 协议流程：桩端发送本地模型编码→平台校验→返回一致/不一致结果（6.5~6.6节）
     */
    Boolean checkFeeModel(String pileCode ,String modelCode);


    /**
     * 根据充电桩编号查询计费模型
     * @param pileCode
     * @return
     */
    FeeStrategy selectStrategyByPileId(String pileCode);
}