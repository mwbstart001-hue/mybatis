package com.example.entity;

import java.util.List;

/**
 * 教师实体类
 * 
 * 表结构：teacher
 * - id: 主键，自增
 * - name: 姓名
 * - age: 年龄
 * - dept_id: 所属部门ID
 * 
 * 多对多关系：
 * - 一个教师可以教授多门课程（通过 teacher_course 关联表）
 * - 关联表包含学期信息（semester、school_year、class_hours）
 * 
 * @author MyBatis Demo
 */
public class Teacher {
    
    /**
     * 教师ID（主键）
     */
    private Integer id;
    
    /**
     * 教师姓名
     */
    private String name;
    
    /**
     * 年龄
     */
    private Integer age;
    
    /**
     * 所属部门ID
     */
    private Integer deptId;
    
    /**
     * 教授的课程列表（多对多关联）
     * 包含学期信息
     */
    private List<TeacherCourse> teacherCourses;

    /**
     * 无参构造函数
     * MyBatis 反射需要
     */
    public Teacher() {
    }

    /**
     * 带参构造函数（不含ID）
     * 用于插入新记录
     * 
     * @param name 姓名
     * @param age 年龄
     * @param deptId 所属部门ID
     */
    public Teacher(String name, Integer age, Integer deptId) {
        this.name = name;
        this.age = age;
        this.deptId = deptId;
    }

    /**
     * 全参构造函数
     * 
     * @param id 教师ID
     * @param name 姓名
     * @param age 年龄
     * @param deptId 所属部门ID
     */
    public Teacher(Integer id, String name, Integer age, Integer deptId) {
        this.id = id;
        this.name = name;
        this.age = age;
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

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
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
        return "Teacher{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", age=" + age +
                ", deptId=" + deptId +
                ", teacherCoursesCount=" + (teacherCourses != null ? teacherCourses.size() : 0) +
                '}';
    }
}
