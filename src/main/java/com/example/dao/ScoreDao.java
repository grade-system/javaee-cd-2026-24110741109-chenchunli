package com.example.dao;

import com.example.common.RowMapper;
import com.example.entity.ClassStat;
import com.example.entity.ScoreChangeLog;
import com.example.entity.ScoreRecord;
import com.example.entity.StudentTrend;
import com.example.entity.SubjectStat;
import com.example.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 成绩数据访问层：SQL 与结果集映射；修改/删除与留痕在同一事务内完成
 */
public class ScoreDao {

    private static final String BASE_SELECT = "select r.id, r.student_no, r.student_name, r.class_id, "
            + "r.subject, r.score, r.create_time, r.modifier, r.update_time, c.class_name "
            + "from score_record r left join class_info c on r.class_id = c.id ";

    private static final RowMapper<ScoreRecord> ROW_MAPPER = new RowMapper<ScoreRecord>() {
        public ScoreRecord mapRow(ResultSet rs) throws SQLException {
            ScoreRecord r = new ScoreRecord();
            r.setId(rs.getInt("id"));
            r.setStudentNo(rs.getString("student_no"));
            r.setStudentName(rs.getString("student_name"));
            int classId = rs.getInt("class_id");
            r.setClassId(rs.wasNull() ? null : classId);
            r.setClassName(rs.getString("class_name"));
            r.setSubject(rs.getString("subject"));
            r.setScore(rs.getDouble("score"));
            r.setCreateTime(rs.getTimestamp("create_time"));
            r.setModifier(rs.getString("modifier"));
            r.setUpdateTime(rs.getTimestamp("update_time"));
            return r;
        }
    };

    private static final RowMapper<ScoreChangeLog> LOG_MAPPER = new RowMapper<ScoreChangeLog>() {
        public ScoreChangeLog mapRow(ResultSet rs) throws SQLException {
            ScoreChangeLog log = new ScoreChangeLog();
            log.setId(rs.getInt("id"));
            log.setScoreId(rs.getInt("score_id"));
            log.setStudentNo(rs.getString("student_no"));
            log.setSubject(rs.getString("subject"));
            log.setOldScore(rs.getDouble("old_score"));
            log.setNewScore(rs.getDouble("new_score"));
            log.setOperation(rs.getString("operation"));
            log.setOperator(rs.getString("operator"));
            log.setChangeTime(rs.getTimestamp("change_time"));
            return log;
        }
    };

    /** 列表：班级 + 科目 + 关键字 + 分页，按 id 倒序 */
    public List<ScoreRecord> find(Integer classId, String subject, String keyword, int offset, int limit) {
        StringBuilder sql = new StringBuilder(BASE_SELECT + "where 1 = 1");
        List<Object> args = new ArrayList<Object>();
        appendConditions(sql, args, classId, subject, keyword);
        sql.append(" order by r.id desc limit ? offset ?");
        args.add(limit);
        args.add(offset);
        return DBUtil.query(sql.toString(), ROW_MAPPER, args.toArray());
    }

    /** 汇总：{总条数, 平均分, 及格率}，与列表同口径 */
    public double[] summary(Integer classId, String subject, String keyword) {
        StringBuilder sql = new StringBuilder("select count(*) total, coalesce(avg(r.score), 0) avg_score, "
                + "coalesce(sum(case when r.score >= 60 then 1 else 0 end), 0) pass_count "
                + "from score_record r where 1 = 1");
        List<Object> args = new ArrayList<Object>();
        appendConditions(sql, args, classId, subject, keyword);
        Double[] result = DBUtil.queryOne(sql.toString(), new RowMapper<Double[]>() {
            public Double[] mapRow(ResultSet rs) throws SQLException {
                double total = rs.getDouble("total");
                double pass = rs.getDouble("pass_count");
                return new Double[]{total, rs.getDouble("avg_score"), total == 0 ? 0.0 : pass * 100.0 / total};
            }
        }, args.toArray());
        if (result == null) {
            return new double[]{0, 0, 0};
        }
        return new double[]{result[0], result[1], result[2]};
    }

    private static void appendConditions(StringBuilder sql, List<Object> args,
                                         Integer classId, String subject, String keyword) {
        if (classId != null && classId > 0) {
            sql.append(" and r.class_id = ?");
            args.add(classId);
        }
        if (subject != null && !subject.trim().isEmpty()) {
            sql.append(" and r.subject = ?");
            args.add(subject.trim());
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" and (r.student_no like ? or r.student_name like ?)");
            String like = "%" + keyword.trim() + "%";
            args.add(like);
            args.add(like);
        }
    }

    public ScoreRecord findById(int id) {
        return DBUtil.queryOne(BASE_SELECT + "where r.id = ?", ROW_MAPPER, id);
    }

    public List<ScoreRecord> findByStudentNo(String studentNo) {
        return DBUtil.query(BASE_SELECT + "where r.student_no = ? order by r.subject", ROW_MAPPER, studentNo);
    }

    public List<String> findSubjects() {
        return DBUtil.query("select subject_name from subject_info order by id",
                new RowMapper<String>() {
                    public String mapRow(ResultSet rs) throws SQLException {
                        return rs.getString(1);
                    }
                });
    }

    public int insert(ScoreRecord r) {
        String sql = "insert into score_record(student_no, student_name, class_id, subject, score) "
                + "values(?, ?, ?, ?, ?)";
        return DBUtil.update(sql, r.getStudentNo(), r.getStudentName(), r.getClassId(), r.getSubject(), r.getScore());
    }

    /** 修改成绩并写留痕（单事务） */
    public boolean updateWithLog(int id, double newScore, String operator) {
        return writeWithLog(id, newScore, operator, "UPDATE", false);
    }

    /** 删除成绩并写留痕（单事务） */
    public boolean deleteWithLog(int id, String operator) {
        return writeWithLog(id, 0, operator, "DELETE", true);
    }

    private boolean writeWithLog(int id, double newScore, String operator, String operation, boolean delete) {
        String selectSql = "select student_no, subject, score from score_record where id = ? for update";
        String updateSql = "update score_record set score = ?, modifier = ?, update_time = now() where id = ?";
        String deleteSql = "delete from score_record where id = ?";
        String logSql = "insert into score_change_log(score_id, student_no, subject, old_score, new_score, "
                + "operation, operator) values(?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);
            try {
                String studentNo;
                String subject;
                double oldScore;
                PreparedStatement ps = conn.prepareStatement(selectSql);
                try {
                    ps.setInt(1, id);
                    ResultSet rs = ps.executeQuery();
                    if (!rs.next()) {
                        rs.close();
                        conn.rollback();
                        return false;
                    }
                    studentNo = rs.getString("student_no");
                    subject = rs.getString("subject");
                    oldScore = rs.getDouble("score");
                    rs.close();
                } finally {
                    ps.close();
                }
                if (delete) {
                    PreparedStatement del = conn.prepareStatement(deleteSql);
                    try {
                        del.setInt(1, id);
                        del.executeUpdate();
                    } finally {
                        del.close();
                    }
                } else {
                    PreparedStatement upd = conn.prepareStatement(updateSql);
                    try {
                        upd.setDouble(1, newScore);
                        upd.setString(2, operator);
                        upd.setInt(3, id);
                        upd.executeUpdate();
                    } finally {
                        upd.close();
                    }
                }
                PreparedStatement log = conn.prepareStatement(logSql);
                try {
                    log.setInt(1, id);
                    log.setString(2, studentNo);
                    log.setString(3, subject);
                    log.setDouble(4, oldScore);
                    log.setDouble(5, newScore);
                    log.setString(6, operation);
                    log.setString(7, operator);
                    log.executeUpdate();
                } finally {
                    log.close();
                }
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("成绩写入失败", e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    /** 留痕：可按学号过滤，最多 limit 条 */
    public List<ScoreChangeLog> findLogs(int limit, String studentNo) {
        StringBuilder sql = new StringBuilder("select id, score_id, student_no, subject, old_score, new_score, "
                + "operation, operator, change_time from score_change_log where 1 = 1");
        List<Object> args = new ArrayList<Object>();
        if (studentNo != null && !studentNo.trim().isEmpty()) {
            sql.append(" and student_no = ?");
            args.add(studentNo.trim());
        }
        sql.append(" order by id desc limit ?");
        args.add(limit);
        return DBUtil.query(sql.toString(), LOG_MAPPER, args.toArray());
    }

    /** 科目统计 */
    public List<SubjectStat> findSubjectStats() {
        String sql = "select subject, count(*) total, avg(score) avg_score, max(score) max_score, "
                + "min(score) min_score, sum(case when score >= 60 then 1 else 0 end) pass_count "
                + "from score_record group by subject order by subject";
        return DBUtil.query(sql, new RowMapper<SubjectStat>() {
            public SubjectStat mapRow(ResultSet rs) throws SQLException {
                SubjectStat s = new SubjectStat();
                s.setSubject(rs.getString("subject"));
                s.setTotal(rs.getInt("total"));
                s.setAverage(rs.getDouble("avg_score"));
                s.setMaxScore(rs.getDouble("max_score"));
                s.setMinScore(rs.getDouble("min_score"));
                s.setPassCount(rs.getInt("pass_count"));
                return s;
            }
        });
    }

    /** 班级统计 */
    public List<ClassStat> findClassStats() {
        String sql = "select c.id class_id, c.class_name, count(r.id) total, coalesce(avg(r.score), 0) avg_score, "
                + "coalesce(sum(case when r.score >= 60 then 1 else 0 end), 0) pass_count "
                + "from class_info c left join score_record r on r.class_id = c.id "
                + "group by c.id, c.class_name order by c.id";
        return DBUtil.query(sql, new RowMapper<ClassStat>() {
            public ClassStat mapRow(ResultSet rs) throws SQLException {
                ClassStat s = new ClassStat();
                s.setClassId(rs.getInt("class_id"));
                s.setClassName(rs.getString("class_name"));
                s.setTotal(rs.getInt("total"));
                s.setAverage(rs.getDouble("avg_score"));
                s.setPassCount(rs.getInt("pass_count"));
                return s;
            }
        });
    }

    /** 全部成绩条数 */
    public int countAll() {
        Integer count = DBUtil.queryOne("select count(1) from score_record",
                new RowMapper<Integer>() {
                    public Integer mapRow(ResultSet rs) throws SQLException {
                        return rs.getInt(1);
                    }
                });
        return count == null ? 0 : count;
    }

    /** 学生成绩趋势：本人分数 + 同班同科目平均分 */
    public List<StudentTrend> findTrend(String studentNo) {
        String sql = "select r.subject, r.score, "
                + "(select round(avg(x.score), 1) from score_record x "
                + " where x.subject = r.subject and x.class_id = r.class_id) class_average "
                + "from score_record r where r.student_no = ? order by r.subject";
        return DBUtil.query(sql, new RowMapper<StudentTrend>() {
            public StudentTrend mapRow(ResultSet rs) throws SQLException {
                StudentTrend t = new StudentTrend();
                t.setSubject(rs.getString("subject"));
                t.setScore(rs.getDouble("score"));
                double avg = rs.getDouble("class_average");
                t.setClassAverage(rs.wasNull() ? null : avg);
                return t;
            }
        }, studentNo);
    }

    /** 同一学生同一科目是否已有成绩 */
    public boolean exists(String studentNo, String subject) {
        Integer count = DBUtil.queryOne("select count(1) from score_record where student_no = ? and subject = ?",
                new RowMapper<Integer>() {
                    public Integer mapRow(ResultSet rs) throws SQLException {
                        return rs.getInt(1);
                    }
                }, studentNo, subject);
        return count != null && count > 0;
    }
}
