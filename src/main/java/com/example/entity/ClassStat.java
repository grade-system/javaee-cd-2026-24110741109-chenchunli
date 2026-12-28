package com.example.entity;

/** 班级统计结果 */
public class ClassStat {

    private Integer classId;
    private String className;
    private Integer total;
    private Double average;
    private Integer passCount;

    public double getPassRate() {
        if (total == null || total == 0) {
            return 0;
        }
        return passCount * 100.0 / total;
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

    public Integer getTotal() {
        return total;
    }

    public void setTotal(Integer total) {
        this.total = total;
    }

    public Double getAverage() {
        return average;
    }

    public void setAverage(Double average) {
        this.average = average;
    }

    public Integer getPassCount() {
        return passCount;
    }

    public void setPassCount(Integer passCount) {
        this.passCount = passCount;
    }
}
