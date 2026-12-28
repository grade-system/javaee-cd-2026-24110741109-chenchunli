package com.example.common;

/**
 * 数据访问异常：由 DAO 层抛出，屏蔽底层 SQLException
 */
public class DaoException extends AppException {

    public DaoException(String message) {
        super(message);
    }

    public DaoException(String message, Throwable cause) {
        super(message, cause);
    }
}
