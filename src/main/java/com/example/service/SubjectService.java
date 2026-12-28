package com.example.service;

import com.example.common.ServiceException;
import com.example.dao.SubjectDao;
import com.example.entity.SubjectInfo;

import java.util.List;

/** 科目业务层 */
public class SubjectService {

    private final SubjectDao subjectDao = new SubjectDao();

    public List<SubjectInfo> list() {
        return subjectDao.list();
    }

    public void add(String subjectName) {
        if (subjectName == null || subjectName.trim().isEmpty()) {
            throw new ServiceException("请填写科目名称");
        }
        String name = subjectName.trim();
        if (subjectDao.exists(name)) {
            throw new ServiceException("该科目已存在");
        }
        subjectDao.insert(name);
    }

    public void delete(int id) {
        if (subjectDao.isInUse(id)) {
            throw new ServiceException("该科目下还有成绩记录，不能删除");
        }
        subjectDao.delete(id);
    }
}
