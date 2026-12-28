package com.example.dao;

import com.example.common.RowMapper;
import com.example.entity.User;
import com.example.util.DBUtil;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户数据访问层：全部 SQL 与结果集映射集中在这里
 */
public class UserDao {

    private static final String BASE_SELECT = "select u.id, u.username, u.password_hash, u.salt, u.real_name, "
            + "u.role, u.student_no, u.class_id, u.status, u.create_time, c.class_name "
            + "from app_user u left join class_info c on u.class_id = c.id ";

    private static final RowMapper<User> ROW_MAPPER = new RowMapper<User>() {
        public User mapRow(ResultSet rs) throws SQLException {
            User u = new User();
            u.setId(rs.getInt("id"));
            u.setUsername(rs.getString("username"));
            u.setPasswordHash(rs.getString("password_hash"));
            u.setSalt(rs.getString("salt"));
            u.setRealName(rs.getString("real_name"));
            u.setRole(rs.getString("role"));
            u.setStudentNo(rs.getString("student_no"));
            int classId = rs.getInt("class_id");
            u.setClassId(rs.wasNull() ? null : classId);
            u.setClassName(rs.getString("class_name"));
            u.setStatus(rs.getInt("status"));
            u.setCreateTime(rs.getTimestamp("create_time"));
            return u;
        }
    };

    public User findByUsername(String username) {
        return DBUtil.queryOne(BASE_SELECT + "where u.username = ?", ROW_MAPPER, username);
    }

    public User findById(int id) {
        return DBUtil.queryOne(BASE_SELECT + "where u.id = ?", ROW_MAPPER, id);
    }

    public User findByStudentNo(String studentNo) {
        return DBUtil.queryOne(BASE_SELECT + "where u.student_no = ? and u.role = 'STUDENT'", ROW_MAPPER, studentNo);
    }

    /** 用户列表：role 为空表示全部，keyword 匹配登录名/姓名/学号 */
    public List<User> find(String role, String keyword) {
        StringBuilder sql = new StringBuilder(BASE_SELECT + "where 1 = 1");
        List<Object> args = new ArrayList<Object>();
        if (role != null && !role.trim().isEmpty()) {
            sql.append(" and u.role = ?");
            args.add(role.trim());
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" and (u.username like ? or u.real_name like ? or u.student_no like ?)");
            String like = "%" + keyword.trim() + "%";
            args.add(like);
            args.add(like);
            args.add(like);
        }
        sql.append(" order by field(u.role, 'ADMIN', 'TEACHER', 'STUDENT'), u.id");
        return DBUtil.query(sql.toString(), ROW_MAPPER, args.toArray());
    }

    /** 学生下拉：仅启用状态的学生 */
    public List<User> findActiveStudents() {
        return DBUtil.query(BASE_SELECT + "where u.role = 'STUDENT' and u.status = 1 order by u.student_no",
                ROW_MAPPER);
    }

    public int insert(User u) {
        String sql = "insert into app_user(username, password_hash, salt, real_name, role, student_no, class_id, status) "
                + "values(?, ?, ?, ?, ?, ?, ?, ?)";
        return DBUtil.update(sql, u.getUsername(), u.getPasswordHash(), u.getSalt(), u.getRealName(),
                u.getRole(), u.getStudentNo(), u.getClassId(), u.getStatus() == null ? 1 : u.getStatus());
    }

    public int update(User u) {
        String sql = "update app_user set real_name = ?, role = ?, student_no = ?, class_id = ?, status = ? where id = ?";
        return DBUtil.update(sql, u.getRealName(), u.getRole(), u.getStudentNo(), u.getClassId(),
                u.getStatus(), u.getId());
    }

    public int updateStatus(int id, int status) {
        return DBUtil.update("update app_user set status = ? where id = ?", status, id);
    }

    public int updatePassword(int id, String hash, String salt) {
        return DBUtil.update("update app_user set password_hash = ?, salt = ? where id = ?", hash, salt, id);
    }

    public int delete(int id) {
        return DBUtil.update("delete from app_user where id = ?", id);
    }

    public boolean existsUsername(String username, Integer excludeId) {
        String sql = "select count(1) from app_user where username = ?";
        List<Object> args = new ArrayList<Object>();
        args.add(username);
        if (excludeId != null) {
            sql += " and id <> ?";
            args.add(excludeId);
        }
        Integer count = DBUtil.queryOne(sql, new RowMapper<Integer>() {
            public Integer mapRow(ResultSet rs) throws SQLException {
                return rs.getInt(1);
            }
        }, args.toArray());
        return count != null && count > 0;
    }

    public boolean existsStudentNo(String studentNo, Integer excludeId) {
        if (studentNo == null || studentNo.trim().isEmpty()) {
            return false;
        }
        String sql = "select count(1) from app_user where student_no = ?";
        List<Object> args = new ArrayList<Object>();
        args.add(studentNo.trim());
        if (excludeId != null) {
            sql += " and id <> ?";
            args.add(excludeId);
        }
        Integer count = DBUtil.queryOne(sql, new RowMapper<Integer>() {
            public Integer mapRow(ResultSet rs) throws SQLException {
                return rs.getInt(1);
            }
        }, args.toArray());
        return count != null && count > 0;
    }

    public int countByRole(String role) {
        Integer count = DBUtil.queryOne("select count(1) from app_user where role = ?",
                new RowMapper<Integer>() {
                    public Integer mapRow(ResultSet rs) throws SQLException {
                        return rs.getInt(1);
                    }
                }, role);
        return count == null ? 0 : count;
    }
}
