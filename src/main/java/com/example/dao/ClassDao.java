package com.example.dao;

import com.example.common.RowMapper;
import com.example.entity.ClassInfo;
import com.example.util.DBUtil;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/** 班级字典数据访问层 */
public class ClassDao {

    private static final RowMapper<ClassInfo> ROW_MAPPER = new RowMapper<ClassInfo>() {
        public ClassInfo mapRow(ResultSet rs) throws SQLException {
            ClassInfo c = new ClassInfo();
            c.setId(rs.getInt("id"));
            c.setClassName(rs.getString("class_name"));
            c.setStudentCount(rs.getInt("student_count"));
            return c;
        }
    };

    public List<ClassInfo> list() {
        String sql = "select c.id, c.class_name, "
                + "(select count(1) from app_user u where u.class_id = c.id and u.role = 'STUDENT') student_count "
                + "from class_info c order by c.id";
        return DBUtil.query(sql, ROW_MAPPER);
    }

    public ClassInfo findById(int id) {
        return DBUtil.queryOne("select c.id, c.class_name, 0 student_count from class_info c where c.id = ?",
                ROW_MAPPER, id);
    }

    public int insert(String className) {
        return DBUtil.update("insert into class_info(class_name) values(?)", className);
    }

    public int delete(int id) {
        return DBUtil.update("delete from class_info where id = ?", id);
    }

    public boolean exists(String className) {
        Integer count = DBUtil.queryOne("select count(1) from class_info where class_name = ?",
                new RowMapper<Integer>() {
                    public Integer mapRow(ResultSet rs) throws SQLException {
                        return rs.getInt(1);
                    }
                }, className);
        return count != null && count > 0;
    }

    /** 班级是否仍被学生或成绩引用，被引用时不允许删除 */
    public boolean isInUse(int id) {
        Integer count = DBUtil.queryOne("select (select count(1) from app_user where class_id = ?) "
                + "+ (select count(1) from score_record where class_id = ?)",
                new RowMapper<Integer>() {
                    public Integer mapRow(ResultSet rs) throws SQLException {
                        return rs.getInt(1);
                    }
                }, id, id);
        return count != null && count > 0;
    }
}
