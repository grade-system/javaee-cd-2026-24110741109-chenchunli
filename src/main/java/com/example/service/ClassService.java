package com.example.service;

import com.example.common.ServiceException;
import com.example.dao.ClassDao;
import com.example.entity.ClassInfo;

import java.util.List;

/** 班级业务层 */
public class ClassService {

    private final ClassDao classDao = new ClassDao();

    public List<ClassInfo> list() {
        return classDao.list();
    }

    public ClassInfo get(int id) {
        return classDao.findById(id);
    }

    public void add(String className) {
        if (className == null || className.trim().isEmpty()) {
            throw new ServiceException("请填写班级名称");
        }
        String name = className.trim();
        if (classDao.exists(name)) {
            throw new ServiceException("该班级已存在");
        }
        classDao.insert(name);
    }

    public void delete(int id) {
        if (classDao.isInUse(id)) {
            throw new ServiceException("该班级下还有学生或成绩，不能删除");
        }
        classDao.delete(id);
    }
}
