package com.example.mapper;

import com.example.entity.Teacher;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface TeacherMapper {
    List<Teacher> selectByMultiParams(@Param("deptId") Integer deptId, 
                                       @Param("minAge") Integer minAge, 
                                       @Param("maxAge") Integer maxAge);
    
    List<Teacher> selectByDynamicSql(@Param("name") String name, 
                                      @Param("deptId") Integer deptId);
    
    List<Teacher> selectByMap(Map<String, Object> params);
}
