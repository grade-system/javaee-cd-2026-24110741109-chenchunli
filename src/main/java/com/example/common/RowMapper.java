package com.example.common;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 结果集映射接口：把 ResultSet 的一行转换成实体对象。
 * 由各 DAO 提供实现，DBUtil 负责循环与资源关闭。
 */
public interface RowMapper<T> {

    T mapRow(ResultSet rs) throws SQLException;
}
