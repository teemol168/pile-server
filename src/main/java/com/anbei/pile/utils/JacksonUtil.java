package com.anbei.pile.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/8 22:41
 */

@Slf4j
public final class JacksonUtil {

    // 全局唯一 ObjectMapper
    private static final ObjectMapper MAPPER = new ObjectMapper();

    static {
        // ✅ 注册时间模块
        MAPPER.registerModule(new JavaTimeModule());
        // 初始化配置
        MAPPER.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false); // 忽略未知字段
        MAPPER.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);   // 日期格式可读
    }

    private JacksonUtil() {}

    /**
     * 将 JSON 字符串反序列化为 Java 对象
     */
    public static <T> T readValue(String json, Class<T> clazz) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            return MAPPER.readValue(json, clazz);
        } catch (Exception e) {
            log.error("❌ JSON 解析失败: {}", json, e);
            throw new RuntimeException("JSON parse error", e);
        }
    }

    /**
     * 将 JSON 数组/泛型结构反序列化为 Java 对象
     */
    public static <T> T readValue(String json, TypeReference<T> typeRef) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            return MAPPER.readValue(json, typeRef);
        } catch (Exception e) {
            log.error("❌ JSON 解析失败: {}", json, e);
            throw new RuntimeException("JSON parse error", e);
        }
    }

    /**
     * 将对象序列化为 JSON 字符串
     */
    public static String toJson(Object obj) {
        if (obj == null) return null;
        try {
            return MAPPER.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            log.error("❌ 对象序列化为 JSON 失败: {}", obj, e);
            throw new RuntimeException("JSON serialize error", e);
        }
    }

    /**
     * 将对象序列化为格式化的 JSON 字符串
     */
    public static String toPrettyJson(Object obj) {
        if (obj == null) return null;
        try {
            return MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            log.error("❌ 对象序列化为美化 JSON 失败: {}", obj, e);
            throw new RuntimeException("JSON pretty serialize error", e);
        }
    }
}