package com.anbei.pile.mapper;

import com.anbei.pile.model.realtime.PileGunRealtime;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/9 14:57
 */

@Mapper
public interface PileGunRealtimeMapper extends BaseMapper<PileGunRealtime> {
    /**
     * 7.2 实时数据全量落库（18个字段）
     * XML 实现，JDK 1.8 完美兼容
     */
    int upsertRealtime(PileGunRealtime gun);
}
