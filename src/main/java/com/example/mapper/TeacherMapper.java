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

    Teacher selectById(@Param("id") Integer id);

    List<Teacher> selectAll();

    List<Teacher> selectByDeptId(@Param("deptId") Integer deptId);

    int insert(Teacher teacher);

    int updateById(Teacher teacher);

    int deleteById(@Param("id") Integer id);

    int deleteByDeptId(@Param("deptId") Integer deptId);

    int count();
}
