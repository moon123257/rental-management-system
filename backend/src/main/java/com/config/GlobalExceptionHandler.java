package com.config;

import com.entity.BusinessException;
import com.utils.R;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public R businessException(BusinessException exception) {
        return R.error(exception.getCode(), exception.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public R illegalArgumentException(IllegalArgumentException exception) {
        return R.error(400, exception.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public R exception(Exception exception) {
        log.error("Unhandled request error", exception);
        return R.error(500, "系统处理失败，请稍后重试");
    }
}
