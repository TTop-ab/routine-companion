package com.excellent.routinecompanion.config;

import com.excellent.routinecompanion.bean.Result;
import com.excellent.routinecompanion.common.ResultCode;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        e.printStackTrace();
        return new Result<>(ResultCode.Failed, "服务器内部错误: " + e.getMessage(), null);
    }
}
