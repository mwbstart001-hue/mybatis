package com.example.service;

import com.example.common.PageParam;
import com.example.common.PageResult;
import com.example.entity.Department;
import com.example.exception.BusinessException;
import com.example.mapper.DepartmentMapper;
import com.example.mapper.TeacherMapper;
import com.example.util.MyBatisUtil;

import java.util.ArrayList;
import java.util.List;

public class DepartmentService {

    public Department getDepartmentWithTeachers(Integer deptId) {
        if (deptId == null) {
            throw new BusinessException("部门ID不能为空");
        }
        return MyBatisUtil.executeQuery(session -> {
            DepartmentMapper mapper = session.getMapper(DepartmentMapper.class);
            return mapper.selectWithTeachersById(deptId);
        });
    }

    public int addDepartment(Department department) {
        if (department.getName() == null || department.getName().trim().isEmpty()) {
            throw new BusinessException("部门名称不能为空");
        }
        
        return MyBatisUtil.executeTransaction(session -> {
            DepartmentMapper mapper = session.getMapper(DepartmentMapper.class);
            int rows = mapper.insert(department);
            return rows;
        });
    }

    public int updateDepartment(Department department) {
        if (department.getId() == null) {
            throw new BusinessException("部门ID不能为空");
        }
        
        return MyBatisUtil.executeTransaction(session -> {
            DepartmentMapper mapper = session.getMapper(DepartmentMapper.class);
            int rows = mapper.updateById(department);
            return rows;
        });
    }

    public int deleteDepartmentCascade(Integer deptId) {
        if (deptId == null) {
            throw new BusinessException("部门ID不能为空");
        }
        
        Boolean exists = MyBatisUtil.executeQuery(session -> {
            DepartmentMapper mapper = session.getMapper(DepartmentMapper.class);
            return mapper.selectById(deptId) != null;
        });
        
        if (!exists) {
            throw new BusinessException("部门不存在，ID: " + deptId);
        }
        
        return MyBatisUtil.executeTransaction(session -> {
            TeacherMapper teacherMapper = session.getMapper(TeacherMapper.class);
            DepartmentMapper deptMapper = session.getMapper(DepartmentMapper.class);
            
            int teacherDeleted = teacherMapper.deleteByDeptId(deptId);
            
            int deptDeleted = deptMapper.deleteById(deptId);
            
            return deptDeleted;
        });
    }

    public List<Department> getAllDepartments() {
        return MyBatisUtil.executeQuery(session -> {
            DepartmentMapper mapper = session.getMapper(DepartmentMapper.class);
            return mapper.selectAll();
        });
    }

    public int getDepartmentCount() {
        return MyBatisUtil.executeQuery(session -> {
            DepartmentMapper mapper = session.getMapper(DepartmentMapper.class);
            return mapper.count();
        });
    }

    /**
     * 分页查询部门
     * 支持部门名称模糊查询
     * 
     * @param name     部门名称（模糊查询）
     * @param pageParam 分页参数
     * @return 分页结果
     */
    public PageResult<Department> queryByPage(String name, PageParam pageParam) {
        final String finalName = name;
        final PageParam finalPageParam;
        if (pageParam == null) {
            finalPageParam = new PageParam();
        } else {
            finalPageParam = pageParam;
        }
        
        return MyBatisUtil.executeQuery(session -> {
            DepartmentMapper mapper = session.getMapper(DepartmentMapper.class);
            
            // 1. 统计符合条件的总数
            int total = mapper.countByCondition(finalName);
            
            // 2. 短路优化：count = 0 时直接返回空 PageResult
            if (total == 0) {
                return new PageResult<>(new ArrayList<Department>(), 0, finalPageParam.getPageNum(), finalPageParam.getPageSize());
            }
            
            // 3. 查询分页数据（同一个 session，保证事务一致性）
            List<Department> list = mapper.selectByPage(finalName, finalPageParam.getOffset(), finalPageParam.getLimit());
            
            // 4. 组装分页结果
            return new PageResult<>(list, total, finalPageParam.getPageNum(), finalPageParam.getPageSize());
        });
    }
}
