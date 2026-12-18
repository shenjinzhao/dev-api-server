package com.changchun.device_api;

// 导入唯一键冲突异常
import org.springframework.dao.DuplicateKeyException;
// 导入异常处理注解
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
// 导入全局控制器增强
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Comparator;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // 捕获唯一键冲突
    @ExceptionHandler(DuplicateKeyException.class)
    public Result<Void>handleDuplicate(DuplicateKeyException e) {
        // 返回统一格式 不再抛500页面
        return Result.fail("设备编号已存在");
    }

    // 兜底: 其他未处理的异常
    @ExceptionHandler(Exception.class)
    public Result<Void>handleOther(Exception e) {
        // 记录日志
        e.printStackTrace();
        // 对外只返回通用提示
        return Result.fail("服务器内部错误");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void>handleInvalid(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .sorted(Comparator.comparing(f -> f.getField()))
                .map(f -> f.getDefaultMessage())
                .collect(Collectors.joining(";"));
        return Result.fail(msg);
    }
}
