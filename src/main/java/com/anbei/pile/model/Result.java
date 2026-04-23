package com.anbei.pile.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 统一返回结果封装
 * @author shuzhong
 * @since 2025-11-09
 */
@Data
@ApiModel("统一返回结果")
public class Result<T> implements Serializable {

    @ApiModelProperty("状态码：200=成功，400=参数错误，500=服务器错误")
    private int code;

    @ApiModelProperty("提示信息")
    private String message;

    @ApiModelProperty("返回数据")
    private T data;

    @ApiModelProperty("时间戳")
    private long timestamp = System.currentTimeMillis();

    // 成功
    public static <T> Result<T> success() {
        return success("操作成功");
    }

    public static <T> Result<T> success(String message) {
        return result(200, message, null);
    }

    public static <T> Result<T> success(T data) {
        return success("操作成功", data);
    }

    public static <T> Result<T> success(String message, T data) {
        return result(200, message, data);
    }

    // 失败
    public static <T> Result<T> error() {
        return error("操作失败");
    }

    public static <T> Result<T> error(String message) {
        return result(500, message, null);
    }

    public static <T> Result<T> error(int code, String message) {
        return result(code, message, null);
    }

    public static <T> Result<T> error(int code, String message, T data) {
        return result(code, message, data);
    }

    // 参数错误
    public static <T> Result<T> paramError(String message) {
        return result(400, message, null);
    }

    // 封装
    private static <T> Result<T> result(int code, String message, T data) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        result.setData(data);
        return result;
    }
}