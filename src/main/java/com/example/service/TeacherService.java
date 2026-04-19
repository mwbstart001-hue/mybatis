package com.example.service;

import com.example.constant.Constants;
import com.example.entity.Teacher;
import com.example.exception.BusinessException;
import com.example.mapper.DepartmentMapper;
import com.example.mapper.TeacherMapper;
import com.example.util.MyBatisUtil;

import java.util.List;

public class TeacherService {

    public List<Teacher> queryWithOrder(String name, Integer deptId, String orderBy) {
        String safeOrderBy = validateAndBuildOrderBy(orderBy);
        
        return MyBatisUtil.executeQuery(session -> {
            TeacherMapper mapper = session.getMapper(TeacherMapper.class);
            return mapper.selectByDynamicSqlWithOrder(name, deptId, safeOrderBy);
        });
    }

    public int addTeacher(Teacher teacher) {
        if (teacher.getName() == null || teacher.getName().trim().isEmpty()) {
            throw new BusinessException("教师姓名不能为空");
        }
        if (teacher.getDeptId() == null) {
            throw new BusinessException("部门ID不能为空");
        }
        
        validateDepartmentExists(teacher.getDeptId());
        
        return MyBatisUtil.executeTransaction(session -> {
            TeacherMapper mapper = session.getMapper(TeacherMapper.class);
            int rows = mapper.insert(teacher);
            return rows;
        });
    }

    public int batchAddTeachers(List<Teacher> teachers) {
        if (teachers == null || teachers.isEmpty()) {
            throw new BusinessException("批量插入的教师列表不能为空");
        }
        
        for (Teacher teacher : teachers) {
            if (teacher.getName() == null || teacher.getName().trim().isEmpty()) {
                throw new BusinessException("教师姓名不能为空");
            }
            if (teacher.getDeptId() == null) {
                throw new BusinessException("部门ID不能为空");
            }
            validateDepartmentExists(teacher.getDeptId());
        }
        
        return MyBatisUtil.executeTransaction(session -> {
            TeacherMapper mapper = session.getMapper(TeacherMapper.class);
            int rows = mapper.batchInsert(teachers);
            return rows;
        });
    }

    private void validateDepartmentExists(Integer deptId) {
        Boolean exists = MyBatisUtil.executeQuery(session -> {
            DepartmentMapper mapper = session.getMapper(DepartmentMapper.class);
            return mapper.selectById(deptId) != null;
        });
        
        if (!exists) {
            throw new BusinessException("部门不存在，ID: " + deptId);
        }
    }

    private String validateAndBuildOrderBy(String orderBy) {
        if (orderBy == null || orderBy.trim().isEmpty()) {
            return Constants.OrderField.DEFAULT;
        }
        
        String trimmed = orderBy.trim().toUpperCase();
        String field = trimmed.split("\\s+")[0].toLowerCase();
        
        if ("DEPT_ID".equalsIgnoreCase(field)) {
            field = "dept_id";
        }
        
        if (!Constants.OrderField.ALLOWED_ORDER_FIELDS.contains(field)) {
            throw new BusinessException("不允许的排序字段: " + orderBy + 
                    "，允许的字段: " + Constants.OrderField.ALLOWED_ORDER_FIELDS);
        }
        
        String direction = "ASC";
        if (trimmed.contains("DESC")) {
            direction = "DESC";
        }
        
        return field + " " + direction;
    }
}
