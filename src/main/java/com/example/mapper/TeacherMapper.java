package com.example.mapper;

import com.example.entity.Teacher;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * Teacher Mapper 接口
 * 
 * 实现教师的增删改查及多对多关联查询
 * 
 * 多对多关系说明：
 * - 教师与课程通过 teacher_course 关联表建立多对多关系
 * - 关联表包含学期信息（semester、school_year、class_hours）
 * 
 * @author MyBatis Demo
 */
public interface TeacherMapper {

    /**
     * 多参数查询教师
     * 
     * @param deptId 部门ID
     * @param minAge 最小年龄
     * @param maxAge 最大年龄
     * @return 教师列表
     */
    List<Teacher> selectByMultiParams(@Param("deptId") Integer deptId,
                                       @Param("minAge") Integer minAge,
                                       @Param("maxAge") Integer maxAge);

    /**
     * 动态 SQL 查询教师
     * 
     * 使用 <where> 标签处理动态条件
     * 
     * @param name 姓名（模糊查询）
     * @param deptId 部门ID
     * @return 教师列表
     */
    List<Teacher> selectByDynamicSql(@Param("name") String name,
                                      @Param("deptId") Integer deptId);

    /**
     * Map 参数查询教师
     * 
     * @param params 参数 Map（包含 deptId, minAge, maxAge）
     * @return 教师列表
     */
    List<Teacher> selectByMap(Map<String, Object> params);

    /**
     * 按 ID 查询教师
     * 
     * @param id 教师ID
     * @return 教师对象
     */
    Teacher selectById(@Param("id") Integer id);

    /**
     * 查询所有教师
     * 
     * @return 教师列表
     */
    List<Teacher> selectAll();

    /**
     * 按部门 ID 查询教师
     * 
     * @param deptId 部门ID
     * @return 教师列表
     */
    List<Teacher> selectByDeptId(@Param("deptId") Integer deptId);

    /**
     * 按 ID 查询教师及其教授的课程（多对多关联）
     * 
     * 使用嵌套查询方式实现多对多关联
     * 先查询教师，再通过关联表查询教授的课程及学期信息
     * 
     * @param id 教师ID
     * @return 教师对象（包含 teacherCourses 列表）
     * 
     * 关联查询过程：
     * 1. 查询教师: SELECT * FROM teacher WHERE id = ?
     * 2. 查询关联: SELECT * FROM teacher_course WHERE teacher_id = ?
     * 3. 查询课程: SELECT * FROM course WHERE id = ?
     */
    Teacher selectWithCourses(@Param("id") Integer id);

    /**
     * 插入教师
     * 
     * useGeneratedKeys="true" 自动回填生成的主键到 teacher.id
     * 
     * @param teacher 教师对象
     * @return 影响行数
     */
    int insert(Teacher teacher);

    /**
     * 按 ID 更新教师
     * 
     * @param teacher 教师对象（必须包含 id）
     * @return 影响行数
     */
    int updateById(Teacher teacher);

    /**
     * 按 ID 删除教师
     * 
     * 注意：删除教师前，必须先删除 teacher_course 关联表中的记录
     * 因为外键约束，不能直接删除有关联记录的教师
     * 
     * @param id 教师ID
     * @return 影响行数
     */
    int deleteById(@Param("id") Integer id);

    /**
     * 按部门 ID 删除教师
     * 
     * 用于级联删除部门时，先删除该部门下的教师
     * 
     * @param deptId 部门ID
     * @return 影响行数
     */
    int deleteByDeptId(@Param("deptId") Integer deptId);

    /**
     * 统计教师数量
     * 
     * @return 教师总数
     */
    int count();

    /**
     * 删除教师关联（教师-课程关联）
     * 
     * 用于级联删除教师时，先删除关联表记录
     * 
     * @param teacherId 教师ID
     * @return 影响行数
     * 
     * SQL: DELETE FROM teacher_course WHERE teacher_id = ?
     */
    int deleteTeacherCourseByTeacherId(@Param("teacherId") Integer teacherId);
}
