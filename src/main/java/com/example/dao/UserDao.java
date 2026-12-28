package com.example.dao;

import com.example.entity.User;
import com.example.util.DBUtil;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 用户数据访问层：只负责用户表的 SQL 与映射
 */
public class UserDao {

    private static final DBUtil.RowMapper<User> ROW_MAPPER = new DBUtil.RowMapper<User>() {
        @Override
        public User mapRow(ResultSet rs) throws SQLException {
            User u = new User();
            u.setId(rs.getInt("id"));
            u.setUsername(rs.getString("username"));
            u.setDisplayName(rs.getString("display_name"));
            u.setRole(rs.getString("role"));
            u.setStudentNo(rs.getString("student_no"));
            u.setPasswordHash(rs.getString("password_hash"));
            u.setSalt(rs.getString("salt"));
            return u;
        }
    };

    public User findByUsername(String username) {
        String sql = "select id, username, display_name, role, student_no, password_hash, salt "
                + "from app_user where username = ?";
        return DBUtil.queryOne(sql, ROW_MAPPER, username);
    }
}
