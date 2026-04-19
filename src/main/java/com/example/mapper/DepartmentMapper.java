package com.example.mapper;

import com.example.entity.Department;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface DepartmentMapper {

    Department selectById(@Param("id") Integer id);

    Department selectWithTeachersById(@Param("id") Integer id);

    List<Department> selectAll();

    int insert(Department department);

    int updateById(Department department);

    int deleteById(@Param("id") Integer id);

    int count();
}
