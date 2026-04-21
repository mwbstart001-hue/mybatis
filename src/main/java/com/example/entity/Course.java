package com.example.entity;

import java.util.List;

/**
 * 课程实体类
 * 
 * 表结构：course
 * - id: 主键，自增
 * - name: 课程名称
 * - credit: 学分
 * - hours: 课时
 * - dept_id: 所属部门ID
 * 
 * 多对多关系：
 * - 一门课程可以由多个教师教授（通过 teacher_course 关联表）
 * - 关联表包含学期信息（semester、school_year、class_hours）
 * 
 * @author MyBatis Demo
 */
public class Course {
    
    /**
     * 课程ID（主键）
     */
    private Integer id;
    
    /**
     * 课程名称
     */
    private String name;
    
    /**
     * 学分
     */
    private Integer credit;
    
    /**
     * 课时
     */
    private Integer hours;
    
    /**
     * 所属部门ID
     */
    private Integer deptId;
    
    /**
     * 授课教师列表（多对多关联）
     * 包含学期信息
     */
    private List<TeacherCourse> teacherCourses;

    /**
     * 无参构造函数
     * MyBatis 反射需要
     */
    public Course() {
    }

    /**
     * 带参构造函数（不含ID）
     * 用于插入新记录
     * 
     * @param name 课程名称
     * @param credit 学分
     * @param hours 课时
     * @param deptId 所属部门ID
     */
    public Course(String name, Integer credit, Integer hours, Integer deptId) {
        this.name = name;
        this.credit = credit;
        this.hours = hours;
        this.deptId = deptId;
    }

    /**
     * 全参构造函数
     * 
     * @param id 课程ID
     * @param name 课程名称
     * @param credit 学分
     * @param hours 课时
     * @param deptId 所属部门ID
     */
    public Course(Integer id, String name, Integer credit, Integer hours, Integer deptId) {
        this.id = id;
        this.name = name;
        this.credit = credit;
        this.hours = hours;
        this.deptId = deptId;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getCredit() {
        return credit;
    }

    public void setCredit(Integer credit) {
        this.credit = credit;
    }

    public Integer getHours() {
        return hours;
    }

    public void setHours(Integer hours) {
        this.hours = hours;
    }

    public Integer getDeptId() {
        return deptId;
    }

    public void setDeptId(Integer deptId) {
        this.deptId = deptId;
    }

    public List<TeacherCourse> getTeacherCourses() {
        return teacherCourses;
    }

    public void setTeacherCourses(List<TeacherCourse> teacherCourses) {
        this.teacherCourses = teacherCourses;
    }

    /**
     * toString 方法
     * 注意：teacherCourses 使用 size() 避免懒加载问题
     */
    @Override
    public String toString() {
        return "Course{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", credit=" + credit +
                ", hours=" + hours +
                ", deptId=" + deptId +
                ", teacherCoursesCount=" + (teacherCourses != null ? teacherCourses.size() : 0) +
                '}';
    }
}
