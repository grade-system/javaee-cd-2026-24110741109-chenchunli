package com.example.entity;

/**
 * 系统用户：ADMIN 管理员 / TEACHER 教师 / STUDENT 学生
 */
public class User {

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_TEACHER = "TEACHER";
    public static final String ROLE_STUDENT = "STUDENT";

    private Integer id;
    private String username;
    private String passwordHash;
    private String salt;
    private String realName;
    private String role;
    private String studentNo;
    private Integer classId;
    private String className;
    private Integer status;
    private java.util.Date createTime;

    public boolean isAdmin() {
        return ROLE_ADMIN.equals(role);
    }

    public boolean isTeacher() {
        return ROLE_TEACHER.equals(role);
    }

    public boolean isStudent() {
        return ROLE_STUDENT.equals(role);
    }

    public String getRoleLabel() {
        if (isAdmin()) {
            return "管理员";
        }
        if (isTeacher()) {
            return "教师";
        }
        return "学生";
    }

    /** 登录后各角色的默认首页 */
    public String homePath() {
        if (isAdmin()) {
            return "/admin/overview";
        }
        if (isTeacher()) {
            return "/scores";
        }
        return "/my-scores";
    }

    public boolean isEnabled() {
        return status != null && status == 1;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getSalt() {
        return salt;
    }

    public void setSalt(String salt) {
        this.salt = salt;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getStudentNo() {
        return studentNo;
    }

    public void setStudentNo(String studentNo) {
        this.studentNo = studentNo;
    }

    public Integer getClassId() {
        return classId;
    }

    public void setClassId(Integer classId) {
        this.classId = classId;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public java.util.Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(java.util.Date createTime) {
        this.createTime = createTime;
    }
}
