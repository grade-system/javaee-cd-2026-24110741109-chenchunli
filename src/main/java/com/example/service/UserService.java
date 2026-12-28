package com.example.service;

import com.example.dao.UserDao;
import com.example.entity.User;
import com.example.util.PasswordUtil;

/**
 * 用户业务层：登录校验、口令哈希
 */
public class UserService {

    private final UserDao userDao = new UserDao();

    /**
     * 登录校验：用户名或口令为空、账号不存在、口令错误，统一返回 null，避免暴露账号是否存在
     */
    public User authenticate(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("请填写用户名");
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("请填写密码");
        }
        User user = userDao.findByUsername(username.trim());
        if (user == null) {
            return null;
        }
        if (!PasswordUtil.verify(password, user.getSalt(), user.getPasswordHash())) {
            return null;
        }
        return user;
    }
}
