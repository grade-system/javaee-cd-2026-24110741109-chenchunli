package com.example.common;

/**
 * 业务校验异常：由 Service 层抛出，提示信息可以直接展示给用户
 */
public class ServiceException extends AppException {

    public ServiceException(String message) {
        super(message);
    }
}
