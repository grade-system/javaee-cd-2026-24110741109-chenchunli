package com.example.common;

/**
 * 应用异常基类：业务异常与数据访问异常都从这里派生，
 * 控制层只需要捕获一次，就能统一处理。
 */
public class AppException extends RuntimeException {

    public AppException(String message) {
        super(message);
    }

    public AppException(String message, Throwable cause) {
        super(message, cause);
    }
}
