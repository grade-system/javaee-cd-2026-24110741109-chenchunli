package com.example.service;

import com.example.common.ServiceException;
import com.example.dao.ScoreDao;
import com.example.dao.UserDao;
import com.example.entity.ClassStat;
import com.example.entity.ScoreChangeLog;
import com.example.entity.ScoreRecord;
import com.example.entity.StudentTrend;
import com.example.entity.SubjectStat;
import com.example.entity.User;

import java.util.List;

/**
 * 成绩业务层：校验、唯一性、统计口径、修改/删除留痕
 */
public class ScoreService {

    /** 每页条数 */
    public static final int PAGE_SIZE = 10;

    private final ScoreDao scoreDao = new ScoreDao();
    private final UserDao userDao = new UserDao();

    public List<ScoreRecord> search(Integer classId, String subject, String keyword, int pageNo) {
        int page = pageNo < 1 ? 1 : pageNo;
        return scoreDao.find(classId, subject, keyword, (page - 1) * PAGE_SIZE, PAGE_SIZE);
    }

    /** 导出用：不分页，最多 5000 条 */
    public List<ScoreRecord> listForExport(Integer classId, String subject, String keyword) {
        return scoreDao.find(classId, subject, keyword, 0, 5000);
    }

    public double[] summary(Integer classId, String subject, String keyword) {
        return scoreDao.summary(classId, subject, keyword);
    }

    public int totalPages(double total) {
        int pages = (int) Math.ceil(total / PAGE_SIZE);
        return pages < 1 ? 1 : pages;
    }

    public List<String> subjects() {
        return scoreDao.findSubjects();
    }

    public ScoreRecord get(int id) {
        return scoreDao.findById(id);
    }

    public List<ScoreChangeLog> logs(int limit, String studentNo) {
        return scoreDao.findLogs(limit, studentNo);
    }

    public List<SubjectStat> subjectStats() {
        return scoreDao.findSubjectStats();
    }

    public List<ClassStat> classStats() {
        return scoreDao.findClassStats();
    }

    public int countAll() {
        return scoreDao.countAll();
    }

    public List<ScoreRecord> myScores(String studentNo) {
        if (studentNo == null || studentNo.trim().isEmpty()) {
            throw new ServiceException("当前账号未绑定学号，无法查询成绩");
        }
        return scoreDao.findByStudentNo(studentNo.trim());
    }

    public List<StudentTrend> myTrend(String studentNo) {
        if (studentNo == null || studentNo.trim().isEmpty()) {
            throw new ServiceException("当前账号未绑定学号，无法查询成绩");
        }
        return scoreDao.findTrend(studentNo.trim());
    }

    /**
     * 录入成绩：学生必须存在且启用，同一学生同一科目只允许一条
     */
    public void add(String studentNo, String subject, Double score) {
        if (studentNo == null || studentNo.trim().isEmpty()) {
            throw new ServiceException("请选择学生");
        }
        if (subject == null || subject.trim().isEmpty()) {
            throw new ServiceException("请选择科目");
        }
        if (score == null || score < 0 || score > 100) {
            throw new ServiceException("分数必须在 0 到 100 之间");
        }
        User student = userDao.findByStudentNo(studentNo.trim());
        if (student == null) {
            throw new ServiceException("学号 " + studentNo + " 没有对应的学生账号，请先由管理员创建");
        }
        String sub = subject.trim();
        if (scoreDao.exists(student.getStudentNo(), sub)) {
            throw new ServiceException("该学生该科目已有成绩，请使用修改功能");
        }
        ScoreRecord r = new ScoreRecord();
        r.setStudentNo(student.getStudentNo());
        r.setStudentName(student.getRealName());
        r.setClassId(student.getClassId());
        r.setSubject(sub);
        r.setScore(score);
        scoreDao.insert(r);
    }

    public void updateScore(int id, double newScore, String operator) {
        if (operator == null || operator.trim().isEmpty()) {
            throw new ServiceException("请填写修改人");
        }
        if (newScore < 0 || newScore > 100) {
            throw new ServiceException("分数必须在 0 到 100 之间");
        }
        if (!scoreDao.updateWithLog(id, newScore, operator.trim())) {
            throw new ServiceException("成绩记录不存在，无法修改");
        }
    }

    public void deleteScore(int id, String operator) {
        if (operator == null || operator.trim().isEmpty()) {
            throw new ServiceException("请填写操作人");
        }
        if (!scoreDao.deleteWithLog(id, operator.trim())) {
            throw new ServiceException("成绩记录不存在，无法删除");
        }
    }

    /** 学生页汇总：{总分, 平均分, 及格科目数} */
    public double[] studentSummary(List<ScoreRecord> list) {
        double sum = 0;
        int pass = 0;
        for (ScoreRecord r : list) {
            sum += r.getScore();
            if (r.isPass()) {
                pass++;
            }
        }
        double avg = list.isEmpty() ? 0 : sum / list.size();
        return new double[]{sum, avg, pass};
    }
}
