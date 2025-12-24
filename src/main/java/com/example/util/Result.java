package com.example.util;

import java.io.Serializable;

/**
 * 全局统一响应工具类（修复序列化异常版）
 */
public class Result<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final Integer SUCCESS_CODE = 200;
    public static final Integer FAIL_CODE = 500;
    public static final Integer PARAM_ERROR_CODE = 400;
    public static final Integer NO_AUTH_CODE = 401;

    private Integer code;
    private boolean success;
    private String message;
    private T data;

    // 无参构造器
    public Result() {}

    // 全参构造器（删除空数据转Object的逻辑）
    private Result(Integer code, boolean success, String message, T data) {
        this.code = code;
        this.success = success;
        this.message = message;
        this.data = data; // 直接赋值，null就存null
    }

    // -------------------------- 成功响应方法 --------------------------
    public static <T> Result<T> success(T data) {
        return new Result<>(SUCCESS_CODE, true, "操作成功", data);
    }

    public static <T> Result<T> success(T data, String message) {
        return new Result<>(SUCCESS_CODE, true, message, data);
    }

    public static <T> Result<T> success() {
        return new Result<>(SUCCESS_CODE, true, "操作成功", null);
    }

    public static <T> Result<T> success(String message) {
        return new Result<>(SUCCESS_CODE, true, message, null);
    }

    // -------------------------- 失败响应方法 --------------------------
    public static <T> Result<T> fail(String message) {
        return new Result<>(FAIL_CODE, false, message, null); // data直接为null
    }

    public static <T> Result<T> fail(Integer code, String message) {
        return new Result<>(code, false, message, null);
    }

    public static <T> Result<T> fail(String message, T data) {
        return new Result<>(FAIL_CODE, false, message, data);
    }

    // Getter + Setter（保持不变）
    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
        this.success = SUCCESS_CODE.equals(code);
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data; // 直接赋值，不处理null
    }

    @Override
    public String toString() {
        return "Result{" +
                "code=" + code +
                ", success=" + success +
                ", message='" + message + '\'' +
                ", data=" + data +
                '}';
    }
}