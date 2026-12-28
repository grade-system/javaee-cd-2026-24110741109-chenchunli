package com.example.entity;

import java.util.Date;

/** 成绩变更留痕 */
public class ScoreChangeLog {

    private Integer id;
    private Integer scoreId;
    private String studentNo;
    private String subject;
    private Double oldScore;
    private Double newScore;
    private String operation;
    private String operator;
    private Date changeTime;

    public String getOperationLabel() {
        return "DELETE".equals(operation) ? "删除" : "修改";
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getScoreId() {
        return scoreId;
    }

    public void setScoreId(Integer scoreId) {
        this.scoreId = scoreId;
    }

    public String getStudentNo() {
        return studentNo;
    }

    public void setStudentNo(String studentNo) {
        this.studentNo = studentNo;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public Double getOldScore() {
        return oldScore;
    }

    public void setOldScore(Double oldScore) {
        this.oldScore = oldScore;
    }

    public Double getNewScore() {
        return newScore;
    }

    public void setNewScore(Double newScore) {
        this.newScore = newScore;
    }

    public String getOperation() {
        return operation;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }

    public Date getChangeTime() {
        return changeTime;
    }

    public void setChangeTime(Date changeTime) {
        this.changeTime = changeTime;
    }
}
