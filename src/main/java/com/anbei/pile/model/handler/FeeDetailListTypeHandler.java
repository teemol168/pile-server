package com.anbei.pile.model.handler;

import com.anbei.pile.model.db.FeeStrategy;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.List;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/2 23:22
 */
public class FeeDetailListTypeHandler extends GenericJacksonListTypeHandler<FeeStrategy.FeeDetail> {
    private static final TypeReference<List<FeeStrategy.FeeDetail>> TYPE_REF =
            new TypeReference<List<FeeStrategy.FeeDetail>>() {};
    public FeeDetailListTypeHandler() {
        super(TYPE_REF);
    }
}