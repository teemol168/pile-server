package com.anbei.pile.service.impl;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.anbei.pile.mapper.FeeStrategyMapper;
import com.anbei.pile.model.db.FeeStrategy;
import com.anbei.pile.service.FeeStrategyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author shuzhong
 * @Description 计费模型策略Service实现（严格遵循协议交互逻辑）
 * @createTime 2025/11/2 22:15
 */
@Slf4j
@Service
public class FeeStrategyServiceImpl extends ServiceImpl<FeeStrategyMapper, FeeStrategy>
        implements FeeStrategyService {

    @Override
    public Boolean checkFeeModel(String pileCode, String modelCode) {
        FeeStrategy strategy = this.getBaseMapper().selectStrategyByPileId(pileCode);
        if ((strategy != null) && strategy.getStrategyCode().equals(modelCode)) {
            return true;
        } else {
            return false;
        }
    }

    @Override
    public FeeStrategy selectStrategyByPileId(String pileCode) {
        return this.getBaseMapper().selectStrategyByPileId(pileCode);
    }

}