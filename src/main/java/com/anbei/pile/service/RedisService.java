package com.anbei.pile.service;

import com.anbei.pile.utils.JacksonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/9 15:11
 */
@Component
public class RedisService {
    @Autowired
    private StringRedisTemplate redis;

    // 存字符串（最快！）
    public void setString(String key, String value) {
        redis.opsForValue().set(key, value);
    }

    public void setString(String key, String value, long timeout, TimeUnit unit) {
        redis.opsForValue().set(key, value, timeout, unit);
    }

    // 存对象（自动转 JSON）
    public <T> void setObject(String key, T obj) {
        redis.opsForValue().set(key, JacksonUtil.toJson(obj));
    }

    public <T> void setObject(String key, T obj, long timeout, TimeUnit unit) {
        redis.opsForValue().set(key, JacksonUtil.toJson(obj), timeout, unit);
    }

    // 取字符串
    public String getString(String key) {
        return redis.opsForValue().get(key);
    }

    // 取对象
    public <T> T getObject(String key, Class<T> clazz) {
        String json = redis.opsForValue().get(key);
        return json == null ? null : JacksonUtil.readValue(json, clazz);
    }

    // 删除
    public void delete(String key) {
        redis.delete(key);
    }
}