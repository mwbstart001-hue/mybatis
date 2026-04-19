package com.example.service;

import com.example.constant.Constants;
import com.example.entity.Teacher;
import com.example.exception.BusinessException;
import com.example.mapper.DepartmentMapper;
import com.example.mapper.TeacherMapper;
import com.example.util.MyBatisUtil;

import org.apache.ibatis.session.ExecutorType;
import org.apache.ibatis.session.SqlSession;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
        return batchAddTeachers(teachers, Constants.BatchConfig.DEFAULT_BATCH_SIZE);
    }

    public int batchAddTeachers(List<Teacher> teachers, int batchSize) {
        if (teachers == null || teachers.isEmpty()) {
            throw new BusinessException("批量插入的教师列表不能为空");
        }
        if (batchSize <= 0) {
            batchSize = Constants.BatchConfig.DEFAULT_BATCH_SIZE;
        }

        validateTeacherList(teachers);

        validateDepartmentsExist(teachers);

        return batchInsertWithExecutorTypeBatch(teachers, batchSize);
    }

    private void validateTeacherList(List<Teacher> teachers) {
        for (Teacher teacher : teachers) {
            if (teacher.getName() == null || teacher.getName().trim().isEmpty()) {
                throw new BusinessException("教师姓名不能为空");
            }
            if (teacher.getDeptId() == null) {
                throw new BusinessException("部门ID不能为空");
            }
        }
    }

    private void validateDepartmentsExist(List<Teacher> teachers) {
        Set<Integer> deptIds = new HashSet<Integer>();
        for (Teacher teacher : teachers) {
            deptIds.add(teacher.getDeptId());
        }

        List<Integer> deptIdList = new ArrayList<Integer>(deptIds);

        List<Integer> existingDeptIds = MyBatisUtil.executeQuery(session -> {
            DepartmentMapper mapper = session.getMapper(DepartmentMapper.class);
            return mapper.selectByIds(deptIdList);
        }).stream()
                .map(dept -> dept.getId())
                .collect(java.util.stream.Collectors.toList());

        for (Integer deptId : deptIds) {
            if (!existingDeptIds.contains(deptId)) {
                throw new BusinessException("部门不存在，ID: " + deptId);
            }
        }
    }

    private int batchInsertWithExecutorTypeBatch(List<Teacher> teachers, int batchSize) {
        int totalRows = 0;
        List<Teacher> currentBatch = new ArrayList<Teacher>();
        List<Integer> generatedIds = new ArrayList<Integer>();
        
        for (int i = 0; i < teachers.size(); i++) {
            currentBatch.add(teachers.get(i));
            generatedIds.add(i);
            
            if (currentBatch.size() >= batchSize || i == teachers.size() - 1) {
                int batchRows = executeBatchInsert(currentBatch);
                totalRows += batchRows;
                currentBatch.clear();
            }
        }
        
        return totalRows;
    }

    private int executeBatchInsert(List<Teacher> batch) {
        if (batch.isEmpty()) {
            return 0;
        }
        
        return MyBatisUtil.executeTransaction(session -> {
            TeacherMapper mapper = session.getMapper(TeacherMapper.class);
            int rows = mapper.batchInsert(batch);
            return rows;
        });
    }

    public int batchAddTeachersOptimized(List<Teacher> teachers) {
        return batchAddTeachersOptimized(teachers, Constants.BatchConfig.DEFAULT_BATCH_SIZE);
    }

    public int batchAddTeachersOptimized(List<Teacher> teachers, int batchSize) {
        if (teachers == null || teachers.isEmpty()) {
            throw new BusinessException("批量插入的教师列表不能为空");
        }
        if (batchSize <= 0) {
            batchSize = Constants.BatchConfig.DEFAULT_BATCH_SIZE;
        }

        validateTeacherList(teachers);
        validateDepartmentsExist(teachers);

        return executeWithBatchExecutor(teachers);
    }

    private int executeWithBatchExecutor(List<Teacher> teachers) {
        SqlSession batchSession = null;
        try {
            batchSession = MyBatisUtil.getSqlSessionFactory().openSession(ExecutorType.BATCH, false);
            TeacherMapper mapper = batchSession.getMapper(TeacherMapper.class);
            
            int count = 0;
            for (Teacher teacher : teachers) {
                mapper.insert(teacher);
                count++;
            }
            
            batchSession.commit();
            return count;
        } catch (Exception e) {
            if (batchSession != null) {
                batchSession.rollback();
            }
            throw new BusinessException("批量插入失败: " + e.getMessage(), e);
        } finally {
            if (batchSession != null) {
                batchSession.close();
            }
        }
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
