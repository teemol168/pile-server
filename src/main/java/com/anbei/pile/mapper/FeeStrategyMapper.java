package com.anbei.pile.mapper;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/2 22:08
 */
import com.anbei.pile.model.db.FeeStrategy;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 计费模型策略Mapper（对应t_fee_strategy表）
 * 协议依据：6.5节模型验证、6.7节模型请求、9.5节模型设置
 */
@Mapper
public interface FeeStrategyMapper extends BaseMapper<FeeStrategy> {
    /**
     * 根据充电桩编号查询计费模型
     * @return 生效模型（无则返回null）
     */
//    @Select("SELECT fs.* " +
//            "FROM t_fee_strategy fs " +
//            "INNER JOIN t_pile_fee_strategy pfs ON fs.id = pfs.fee_strategy_id " +
//            "WHERE pfs.pile_id = #{pileId} " +
//            "  AND (pfs.effective_date IS NULL OR pfs.effective_date <= CURDATE()) " +
//            "  AND (pfs.expire_date IS NULL OR pfs.expire_date >= CURDATE()) " +
//            "  AND fs.status = 1 " +
//            "LIMIT 1")
    FeeStrategy selectStrategyByPileId(@Param("pileCode") String pileCode);
}