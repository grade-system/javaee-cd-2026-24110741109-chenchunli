package com.example.entity;

/** 学生成绩趋势：本人分数与该科目班级平均分对比 */
public class StudentTrend {

    private String subject;
    private Double score;
    private Double classAverage;

    /** 与班级平均分的差值 */
    public double getDiff() {
        if (score == null || classAverage == null) {
            return 0;
        }
        return score - classAverage;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        this.score = score;
    }

    public Double getClassAverage() {
        return classAverage;
    }

    public void setClassAverage(Double classAverage) {
        this.classAverage = classAverage;
    }
}
