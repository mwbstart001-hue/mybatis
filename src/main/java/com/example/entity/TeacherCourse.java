package com.example.entity;

import java.sql.Timestamp;

/**
 * 教师-课程关联实体类
 * 
 * 表结构：teacher_course
 * - id: 主键，自增
 * - teacher_id: 教师ID（外键）
 * - course_id: 课程ID（外键）
 * - semester: 学期（如：2024-2025-1）
 * - school_year: 学年（如：2024-2025）
 * - class_hours: 授课课时
 * - created_at: 创建时间
 * 
 * 多对多关系说明：
 * - 一个教师可以教授多门课程（不同学期）
 * - 一门课程可以由多个教师教授（不同学期）
 * - 关联表记录学期信息，实现"教师-课程-学期"的关系
 * 
 * 唯一约束：uk_teacher_course_semester (teacher_id, course_id, semester)
 * - 同一个教师在同一个学期不能教授同一门课程多次
 * 
 * @author MyBatis Demo
 */
public class TeacherCourse {
    
    /**
     * 关联记录ID（主键）
     */
    private Integer id;
    
    /**
     * 教师ID
     */
    private Integer teacherId;
    
    /**
     * 课程ID
     */
    private Integer courseId;
    
    /**
     * 学期
     * 格式：学年-学期编号，如：2024-2025-1 表示2024-2025学年第一学期
     */
    private String semester;
    
    /**
     * 学年
     * 格式：如：2024-2025
     */
    private String schoolYear;
    
    /**
     * 授课课时
     */
    private Integer classHours;
    
    /**
     * 创建时间
     */
    private Timestamp createdAt;
    
    /**
     * 关联的教师对象（多对一）
     */
    private Teacher teacher;
    
    /**
     * 关联的课程对象（多对一）
     */
    private Course course;

    /**
     * 无参构造函数
     */
    public TeacherCourse() {
    }

    /**
     * 带参构造函数
     * 
     * @param teacherId 教师ID
     * @param courseId 课程ID
     * @param semester 学期
     * @param schoolYear 学年
     * @param classHours 授课课时
     */
    public TeacherCourse(Integer teacherId, Integer courseId, String semester, 
                         String schoolYear, Integer classHours) {
        this.teacherId = teacherId;
        this.courseId = courseId;
        this.semester = semester;
        this.schoolYear = schoolYear;
        this.classHours = classHours;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(Integer teacherId) {
        this.teacherId = teacherId;
    }

    public Integer getCourseId() {
        return courseId;
    }

    public void setCourseId(Integer courseId) {
        this.courseId = courseId;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public String getSchoolYear() {
        return schoolYear;
    }

    public void setSchoolYear(String schoolYear) {
        this.schoolYear = schoolYear;
    }

    public Integer getClassHours() {
        return classHours;
    }

    public void setClassHours(Integer classHours) {
        this.classHours = classHours;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Teacher getTeacher() {
        return teacher;
    }

    public void setTeacher(Teacher teacher) {
        this.teacher = teacher;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    @Override
    public String toString() {
        return "TeacherCourse{" +
                "id=" + id +
                ", teacherId=" + teacherId +
                ", courseId=" + courseId +
                ", semester='" + semester + '\'' +
                ", schoolYear='" + schoolYear + '\'' +
                ", classHours=" + classHours +
                ", teacherName=" + (teacher != null ? teacher.getName() : "null") +
                ", courseName=" + (course != null ? course.getName() : "null") +
                '}';
    }
}
