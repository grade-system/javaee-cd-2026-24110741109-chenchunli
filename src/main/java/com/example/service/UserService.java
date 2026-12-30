package com.example.service;

import com.example.common.ServiceException;
import com.example.dao.UserDao;
import com.example.entity.User;
import com.example.util.PasswordUtil;

import java.util.List;

/**
 * 用户业务层：登录校验、账号维护、口令修改
 */
public class UserService {

    /** 管理员重置口令后的默认值 */
    public static final String DEFAULT_PASSWORD = "123456";

    private final UserDao userDao = new UserDao();

    /** 登录：先校验必填与账号状态，再比对加盐哈希 */
    public User login(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            throw new ServiceException("请填写用户名");
        }
        if (password == null || password.isEmpty()) {
            throw new ServiceException("请填写密码");
        }
        User user = userDao.findByUsername(username.trim());
        if (user == null || !PasswordUtil.matches(password, user.getSalt(), user.getPasswordHash())) {
            throw new ServiceException("用户名或密码错误");
        }
        if (!user.isEnabled()) {
            throw new ServiceException("该账号已停用，请联系管理员");
        }
        return user;
    }

    public List<User> list(String role, String keyword) {
        return userDao.find(role, keyword);
    }

    public List<User> students() {
        return userDao.findActiveStudents();
    }

    public User get(int id) {
        return userDao.findById(id);
    }

    /** 新建用户：用户名唯一；学生必须绑定未占用的学号，其他角色不绑定学号 */
    public void create(String username, String password, String realName, String role,
                       String studentNo, Integer classId) {
        if (realName == null || realName.trim().isEmpty()) {
            throw new ServiceException("请填写姓名");
        }
        if (username == null || username.trim().isEmpty()) {
            throw new ServiceException("请填写登录名");
        }
        String name = username.trim();
        if (name.length() > 32) {
            throw new ServiceException("登录名不能超过 32 个字符");
        }
        if (password == null || password.length() < 6) {
            throw new ServiceException("初始密码至少 6 位");
        }
        if (!isValidRole(role)) {
            throw new ServiceException("角色不合法");
        }
        if (userDao.existsUsername(name, null)) {
            throw new ServiceException("登录名已存在");
        }
        String no = null;
        Integer cid = null;
        if (User.ROLE_STUDENT.equals(role)) {
            if (studentNo == null || studentNo.trim().isEmpty()) {
                throw new ServiceException("学生账号必须填写学号");
            }
            no = studentNo.trim();
            checkStudentNoFormat(no);
            if (userDao.existsStudentNo(no, null)) {
                throw new ServiceException("该学号已绑定其他账号");
            }
            if (classId == null || classId <= 0) {
                throw new ServiceException("学生账号必须选择班级");
            }
            cid = classId;
        }
        User u = new User();
        u.setUsername(name);
        u.setRealName(realName.trim());
        u.setRole(role);
        u.setStudentNo(no);
        u.setClassId(cid);
        u.setSalt(PasswordUtil.randomSalt());
        u.setPasswordHash(PasswordUtil.hash(password, u.getSalt()));
        u.setStatus(1);
        userDao.insert(u);
    }

    /** 修改用户信息：可改姓名、角色、学号、班级、启用状态 */
    public void update(int id, String realName, String role, String studentNo, Integer classId, int status) {
        User exists = userDao.findById(id);
        if (exists == null) {
            throw new ServiceException("用户不存在");
        }
        if (realName == null || realName.trim().isEmpty()) {
            throw new ServiceException("请填写姓名");
        }
        if (!isValidRole(role)) {
            throw new ServiceException("角色不合法");
        }
        String no = null;
        Integer cid = null;
        if (User.ROLE_STUDENT.equals(role)) {
            if (studentNo == null || studentNo.trim().isEmpty()) {
                throw new ServiceException("学生账号必须填写学号");
            }
            no = studentNo.trim();
            checkStudentNoFormat(no);
            if (userDao.existsStudentNo(no, id)) {
                throw new ServiceException("该学号已绑定其他账号");
            }
            if (classId == null || classId <= 0) {
                throw new ServiceException("学生账号必须选择班级");
            }
            cid = classId;
        }
        exists.setRealName(realName.trim());
        exists.setRole(role);
        exists.setStudentNo(no);
        exists.setClassId(cid);
        exists.setStatus(status == 0 ? 0 : 1);
        userDao.update(exists);
    }

    /** 重置口令为默认值，返回提示文案 */
    public String resetPassword(int id) {
        User u = userDao.findById(id);
        if (u == null) {
            throw new ServiceException("用户不存在");
        }
        String salt = PasswordUtil.randomSalt();
        userDao.updatePassword(id, PasswordUtil.hash(DEFAULT_PASSWORD, salt), salt);
        return "已将 " + u.getUsername() + " 的口令重置为 " + DEFAULT_PASSWORD;
    }

    public void toggleStatus(int id) {
        User u = userDao.findById(id);
        if (u == null) {
            throw new ServiceException("用户不存在");
        }
        userDao.updateStatus(id, u.isEnabled() ? 0 : 1);
    }

    public void delete(int id, int currentUserId) {
        if (id == currentUserId) {
            throw new ServiceException("不能删除当前登录的账号");
        }
        User u = userDao.findById(id);
        if (u == null) {
            throw new ServiceException("用户不存在");
        }
        userDao.delete(id);
    }

    /** 修改自己的口令：校验旧口令 + 新口令长度 + 两次一致 */
    public void changePassword(int userId, String oldPassword, String newPassword, String confirmPassword) {
        User u = userDao.findById(userId);
        if (u == null) {
            throw new ServiceException("用户不存在，请重新登录");
        }
        if (oldPassword == null || oldPassword.isEmpty()) {
            throw new ServiceException("请填写原密码");
        }
        if (!PasswordUtil.matches(oldPassword, u.getSalt(), u.getPasswordHash())) {
            throw new ServiceException("原密码不正确");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new ServiceException("新密码至少 6 位");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new ServiceException("两次输入的新密码不一致");
        }
        String salt = PasswordUtil.randomSalt();
        userDao.updatePassword(userId, PasswordUtil.hash(newPassword, salt), salt);
    }

    private boolean isValidRole(String role) {
        return User.ROLE_ADMIN.equals(role) || User.ROLE_TEACHER.equals(role) || User.ROLE_STUDENT.equals(role);
    }

    /** 学号格式：6~20 位数字，避免把中文、空格或字母混进业务主键 */
    private void checkStudentNoFormat(String studentNo) {
        if (!studentNo.matches("\\d{6,20}")) {
            throw new ServiceException("学号必须是 6~20 位数字");
        }
    }
}
