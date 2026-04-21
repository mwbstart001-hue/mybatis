package com.example.mapper;

import com.example.entity.Course;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Course Mapper 接口
 * 
 * 实现课程的增删改查及多对多关联查询
 * 
 * 多对多关系说明：
 * - 课程与教师通过 teacher_course 关联表建立多对多关系
 * - 关联表包含学期信息（semester、school_year、class_hours）
 * - 一门课程可以由多个教师教授（不同学期）
 * - 一个教师可以教授多门课程（不同学期）
 * 
 * @author MyBatis Demo
 */
public interface CourseMapper {

    /**
     * 查询所有课程
     * 
     * @return 课程列表
     * 
     * SQL: SELECT id, name, credit, hours, dept_id FROM course ORDER BY id
     */
    List<Course> selectAll();

    /**
     * 按 ID 查询课程
     * 
     * @param id 课程ID
     * @return 课程对象
     * 
     * SQL: SELECT id, name, credit, hours, dept_id FROM course WHERE id = ?
     */
    Course selectById(@Param("id") Integer id);

    /**
     * 按 ID 查询课程及其授课教师（多对多关联）
     * 
     * 使用嵌套查询方式实现多对多关联
     * 先查询课程，再通过关联表查询授课教师及学期信息
     * 
     * @param id 课程ID
     * @return 课程对象（包含 teacherCourses 列表）
     * 
     * 关联查询过程：
     * 1. 查询课程: SELECT * FROM course WHERE id = ?
     * 2. 查询关联: SELECT * FROM teacher_course WHERE course_id = ?
     * 3. 查询教师: SELECT * FROM teacher WHERE id = ?
     */
    Course selectWithTeachers(@Param("id") Integer id);

    /**
     * 按部门 ID 查询课程
     * 
     * @param deptId 部门ID
     * @return 课程列表
     * 
     * SQL: SELECT id, name, credit, hours, dept_id 
     *      FROM course WHERE dept_id = ? ORDER BY id
     */
    List<Course> selectByDeptId(@Param("deptId") Integer deptId);

    /**
     * 插入课程
     * 
     * useGeneratedKeys="true" 自动回填生成的主键到 course.id
     * 
     * @param course 课程对象
     * @return 影响行数
     * 
     * SQL: INSERT INTO course (name, credit, hours, dept_id) 
     *      VALUES (#{name}, #{credit}, #{hours}, #{deptId})
     */
    int insert(Course course);

    /**
     * 按 ID 更新课程
     * 
     * @param course 课程对象（必须包含 id）
     * @return 影响行数
     * 
     * SQL: UPDATE course 
     *      SET name = ?, credit = ?, hours = ?, dept_id = ? 
     *      WHERE id = ?
     */
    int updateById(Course course);

    /**
     * 按 ID 删除课程
     * 
     * 注意：删除课程前，必须先删除 teacher_course 关联表中的记录
     * 因为外键约束，不能直接删除有关联记录的课程
     * 
     * @param id 课程ID
     * @return 影响行数
     * 
     * SQL: DELETE FROM course WHERE id = ?
     */
    int deleteById(@Param("id") Integer id);

    /**
     * 统计课程数量
     * 
     * @return 课程总数
     * 
     * SQL: SELECT COUNT(*) FROM course
     */
    int count();

    /**
     * 删除课程关联（教师-课程关联）
     * 
     * 用于级联删除课程时，先删除关联表记录
     * 
     * @param courseId 课程ID
     * @return 影响行数
     * 
     * SQL: DELETE FROM teacher_course WHERE course_id = ?
     */
    int deleteTeacherCourseByCourseId(@Param("courseId") Integer courseId);

    /**
     * 插入教师-课程关联
     * 
     * 用于建立教师与课程的多对多关系
     * 
     * @param teacherId 教师ID
     * @param courseId 课程ID
     * @param semester 学期（如：2024-2025-1）
     * @param schoolYear 学年（如：2024-2025）
     * @param classHours 授课课时
     * @return 影响行数
     * 
     * SQL: INSERT INTO teacher_course (teacher_id, course_id, semester, school_year, class_hours)
     *      VALUES (?, ?, ?, ?, ?)
     */
    int insertTeacherCourse(@Param("teacherId") Integer teacherId,
                             @Param("courseId") Integer courseId,
                             @Param("semester") String semester,
                             @Param("schoolYear") String schoolYear,
                             @Param("classHours") Integer classHours);
}
