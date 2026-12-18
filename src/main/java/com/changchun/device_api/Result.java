package com.changchun.device_api;

// 泛型返回体
public record Result<T>(int code,String message,T data) {

    // 成功
    public static <T>Result<T> ok(T data) {
        return new Result<>(200,"success",data);
    }

    // 失败
    public static <T>Result<T> fail(String message) {
        return new Result<>(500,message,null);
    }
}
