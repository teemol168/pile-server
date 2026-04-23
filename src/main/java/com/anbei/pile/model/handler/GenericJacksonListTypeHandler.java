package com.anbei.pile.model.handler;
import com.baomidou.mybatisplus.extension.handlers.AbstractJsonTypeHandler;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;

/**
 * @author shuzhong
 * @Description
     * 泛型化 JSON List 类型处理器：支持任意 List<T> 类型的 JSON 转换
     * @param <T> List 中的泛型实体类型（如 FeeDetail、OtherEntity）
 * @createTime 2025/11/2 23:09
 */
public class GenericJacksonListTypeHandler<T> extends AbstractJsonTypeHandler<List<T>> {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private final TypeReference<List<T>> typeReference; // 存储目标泛型类型

    // 构造函数：传入具体的 TypeReference（明确泛型类型）
    public GenericJacksonListTypeHandler(TypeReference<List<T>> typeReference) {
        this.typeReference = typeReference;
    }

    @Override
    protected List<T> parse(String json) {
        try {
            // 根据传入的 TypeReference 反序列化为指定 List<T>
            return OBJECT_MAPPER.readValue(json, typeReference);
        } catch (Exception e) {
            throw new RuntimeException("JSON 反序列化为 List<" + typeReference.getType() + "> 失败：" + json, e);
        }
    }

    @Override
    protected String toJson(List<T> obj) {
        try {
            // 序列化 List<T> 为 JSON 字符串
            return OBJECT_MAPPER.writeValueAsString(obj);
        } catch (Exception e) {
            throw new RuntimeException("List<" + typeReference.getType() + "> 序列化为 JSON 失败", e);
        }
    }
}