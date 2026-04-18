package com.example.mapper;

import com.example.entity.Department;

public interface DepartmentMapper {
    Department selectWithTeachersById(Integer id);
}
