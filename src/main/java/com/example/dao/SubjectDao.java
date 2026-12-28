package com.example.dao;

import com.example.common.RowMapper;
import com.example.entity.SubjectInfo;
import com.example.util.DBUtil;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/** 科目字典数据访问层 */
public class SubjectDao {

    private static final RowMapper<SubjectInfo> ROW_MAPPER = new RowMapper<SubjectInfo>() {
        public SubjectInfo mapRow(ResultSet rs) throws SQLException {
            SubjectInfo s = new SubjectInfo();
            s.setId(rs.getInt("id"));
            s.setSubjectName(rs.getString("subject_name"));
            s.setRecordCount(rs.getInt("record_count"));
            return s;
        }
    };

    public List<SubjectInfo> list() {
        String sql = "select s.id, s.subject_name, "
                + "(select count(1) from score_record r where r.subject = s.subject_name) record_count "
                + "from subject_info s order by s.id";
        return DBUtil.query(sql, ROW_MAPPER);
    }

    public int insert(String subjectName) {
        return DBUtil.update("insert into subject_info(subject_name) values(?)", subjectName);
    }

    public int delete(int id) {
        return DBUtil.update("delete from subject_info where id = ?", id);
    }

    public boolean exists(String subjectName) {
        Integer count = DBUtil.queryOne("select count(1) from subject_info where subject_name = ?",
                new RowMapper<Integer>() {
                    public Integer mapRow(ResultSet rs) throws SQLException {
                        return rs.getInt(1);
                    }
                }, subjectName);
        return count != null && count > 0;
    }

    public String findNameById(int id) {
        return DBUtil.queryOne("select subject_name from subject_info where id = ?",
                new RowMapper<String>() {
                    public String mapRow(ResultSet rs) throws SQLException {
                        return rs.getString(1);
                    }
                }, id);
    }

    public boolean isInUse(int id) {
        String name = findNameById(id);
        if (name == null) {
            return false;
        }
        Integer count = DBUtil.queryOne("select count(1) from score_record where subject = ?",
                new RowMapper<Integer>() {
                    public Integer mapRow(ResultSet rs) throws SQLException {
                        return rs.getInt(1);
                    }
                }, name);
        return count != null && count > 0;
    }
}
