package com.example;

import com.example.entity.Course;
import com.example.entity.Teacher;
import com.example.entity.TeacherCourse;
import com.example.mapper.CourseMapper;
import com.example.mapper.TeacherMapper;
import com.example.util.MyBatisUtil;
import org.apache.ibatis.session.SqlSession;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

/**
 * 真实测试数据测试类
 * 
 * 测试前准备：
 * 1. 确保 MySQL 数据库已启动
 * 2. 执行 src/main/resources/sql/schema.sql 初始化数据
 * 3. 配置 src/main/resources/db.properties 数据库连接
 * 
 * 运行方式：
 * mvn test -Dtest=TestRealData
 * 
 * 通过条件：
 * 所有 Assert.* 断言全部通过，无异常抛出
 */
public class TestRealData {
    
    private SqlSession sqlSession;
    private CourseMapper courseMapper;
    private TeacherMapper teacherMapper;

    @Before
    public void init() {
        sqlSession = MyBatisUtil.openSession(false);
        courseMapper = sqlSession.getMapper(CourseMapper.class);
        teacherMapper = sqlSession.getMapper(TeacherMapper.class);
    }

    @After
    public void destroy() {
        if (sqlSession != null) {
            sqlSession.rollback();
            sqlSession.close();
        }
    }

    // ========================================================================
    // 测试 1: 查询教师张三
    // 真实数据：
    //   输入参数：teacherId = 1
    //   数据库数据：id=1, name='张三', age=35, dept_id=1
    //   预期输出：Teacher 对象，name="张三", age=35, deptId=1
    //   通过条件：assertEquals("张三", teacher.getName());
    //             assertEquals(35, teacher.getAge().intValue());
    //             assertEquals(1, teacher.getDeptId().intValue());
    // ========================================================================
    @Test
    public void test01_SelectTeacherZhangSan() {
        System.out.println("\n========================================");
        System.out.println("  测试 1: 查询教师张三");
        System.out.println("========================================");
        
        // ========== 输入参数 ==========
        Integer teacherId = 1;
        System.out.println("\n【输入参数】");
        System.out.println("  teacherId = " + teacherId);
        
        // ========== 执行查询 ==========
        System.out.println("\n【执行查询】");
        Teacher teacher = teacherMapper.selectById(teacherId);
        
        // ========== 真实数据输出 ==========
        System.out.println("\n【真实数据输出】");
        if (teacher != null) {
            System.out.println("  id     = " + teacher.getId());
            System.out.println("  name   = " + teacher.getName());
            System.out.println("  age    = " + teacher.getAge());
            System.out.println("  deptId = " + teacher.getDeptId());
        } else {
            System.out.println("  teacher = null");
        }
        
        // ========== 通过条件（断言） ==========
        System.out.println("\n【通过条件（断言验证）】");
        
        // 断言 1: teacher 不应为 null
        System.out.println("  断言 1: assertNotNull(teacher)");
        assertNotNull("teacher 不应为 null", teacher);
        System.out.println("    ✓ 通过");
        
        // 断言 2: id 应为 1
        System.out.println("  断言 2: assertEquals(1, teacher.getId())");
        assertEquals("id 应为 1", Integer.valueOf(1), teacher.getId());
        System.out.println("    ✓ 通过");
        
        // 断言 3: name 应为 "张三"
        System.out.println("  断言 3: assertEquals(\"张三\", teacher.getName())");
        assertEquals("name 应为 '张三'", "张三", teacher.getName());
        System.out.println("    ✓ 通过");
        
        // 断言 4: age 应为 35
        System.out.println("  断言 4: assertEquals(35, teacher.getAge())");
        assertEquals("age 应为 35", Integer.valueOf(35), teacher.getAge());
        System.out.println("    ✓ 通过");
        
        // 断言 5: deptId 应为 1
        System.out.println("  断言 5: assertEquals(1, teacher.getDeptId())");
        assertEquals("deptId 应为 1", Integer.valueOf(1), teacher.getDeptId());
        System.out.println("    ✓ 通过");
        
        System.out.println("\n========================================");
        System.out.println("  ✅ 测试 1 全部通过");
        System.out.println("========================================");
    }

    // ========================================================================
    // 测试 2: 查询课程 Java程序设计
    // 真实数据：
    //   输入参数：courseId = 3
    //   数据库数据：id=3, name='Java程序设计', credit=4, hours=64, dept_id=1
    //   预期输出：Course 对象，name="Java程序设计", credit=4, hours=64, deptId=1
    // ========================================================================
    @Test
    public void test02_SelectCourseJava() {
        System.out.println("\n========================================");
        System.out.println("  测试 2: 查询课程 Java程序设计");
        System.out.println("========================================");
        
        // ========== 输入参数 ==========
        Integer courseId = 3;
        System.out.println("\n【输入参数】");
        System.out.println("  courseId = " + courseId);
        
        // ========== 执行查询 ==========
        Course course = courseMapper.selectById(courseId);
        
        // ========== 真实数据输出 ==========
        System.out.println("\n【真实数据输出】");
        if (course != null) {
            System.out.println("  id     = " + course.getId());
            System.out.println("  name   = " + course.getName());
            System.out.println("  credit = " + course.getCredit());
            System.out.println("  hours  = " + course.getHours());
            System.out.println("  deptId = " + course.getDeptId());
        }
        
        // ========== 通过条件（断言） ==========
        System.out.println("\n【通过条件（断言验证）】");
        
        assertNotNull("course 不应为 null", course);
        System.out.println("  ✓ assertNotNull(course)");
        
        assertEquals(Integer.valueOf(3), course.getId());
        System.out.println("  ✓ assertEquals(3, course.getId())");
        
        assertEquals("Java程序设计", course.getName());
        System.out.println("  ✓ assertEquals(\"Java程序设计\", course.getName())");
        
        assertEquals(Integer.valueOf(4), course.getCredit());
        System.out.println("  ✓ assertEquals(4, course.getCredit())");
        
        assertEquals(Integer.valueOf(64), course.getHours());
        System.out.println("  ✓ assertEquals(64, course.getHours())");
        
        assertEquals(Integer.valueOf(1), course.getDeptId());
        System.out.println("  ✓ assertEquals(1, course.getDeptId())");
        
        System.out.println("\n========================================");
        System.out.println("  ✅ 测试 2 全部通过");
        System.out.println("========================================");
    }

    // ========================================================================
    // 测试 3: 统计课程数量
    // 真实数据：
    //   数据库数据：8 门课程
    //   预期输出：count = 8
    // ========================================================================
    @Test
    public void test03_CountCourses() {
        System.out.println("\n========================================");
        System.out.println("  测试 3: 统计课程数量");
        System.out.println("========================================");
        
        // ========== 执行统计 ==========
        int count = courseMapper.count();
        
        // ========== 真实数据输出 ==========
        System.out.println("\n【真实数据输出】");
        System.out.println("  count = " + count);
        
        // ========== 通过条件（断言） ==========
        System.out.println("\n【通过条件（断言验证）】");
        
        assertEquals("课程数量应为 8", 8, count);
        System.out.println("  ✓ assertEquals(8, count)");
        
        System.out.println("\n========================================");
        System.out.println("  ✅ 测试 3 全部通过");
        System.out.println("========================================");
    }

    // ========================================================================
    // 测试 4: 按部门查询课程
    // 真实数据：
    //   输入参数：deptId = 1（计算机学院）
    //   数据库数据：4 门课程
    //     - id=3, name='Java程序设计'
    //     - id=4, name='数据库原理'
    //     - id=5, name='计算机网络'
    //     - id=8, name='数据结构'
    //   预期输出：4 门课程，deptId 都为 1
    // ========================================================================
    @Test
    public void test04_SelectByDeptId() {
        System.out.println("\n========================================");
        System.out.println("  测试 4: 按部门查询课程（deptId=1）");
        System.out.println("========================================");
        
        // ========== 输入参数 ==========
        Integer deptId = 1;
        System.out.println("\n【输入参数】");
        System.out.println("  deptId = " + deptId);
        
        // ========== 执行查询 ==========
        List<Course> courses = courseMapper.selectByDeptId(deptId);
        
        // ========== 真实数据输出 ==========
        System.out.println("\n【真实数据输出】");
        System.out.println("  课程数量 = " + courses.size());
        for (Course c : courses) {
            System.out.println("    id=" + c.getId() + ", name=" + c.getName() + ", deptId=" + c.getDeptId());
        }
        
        // ========== 通过条件（断言） ==========
        System.out.println("\n【通过条件（断言验证）】");
        
        assertNotNull("课程列表不应为 null", courses);
        System.out.println("  ✓ assertNotNull(courses)");
        
        assertEquals("课程数量应为 4", 4, courses.size());
        System.out.println("  ✓ assertEquals(4, courses.size())");
        
        // 验证每门课程的 deptId 都是 1
        for (int i = 0; i < courses.size(); i++) {
            Course c = courses.get(i);
            assertEquals("第 " + (i+1) + " 门课程 deptId 应为 1", Integer.valueOf(1), c.getDeptId());
            System.out.println("  ✓ 第 " + (i+1) + " 门课程 deptId=" + c.getDeptId());
        }
        
        System.out.println("\n========================================");
        System.out.println("  ✅ 测试 4 全部通过");
        System.out.println("========================================");
    }

    // ========================================================================
    // 测试 5: 多对多关联查询 - 课程及其授课教师
    // 真实数据：
    //   输入参数：courseId = 4（数据库原理）
    //   数据库数据：
    //     - 课程：id=4, name='数据库原理'
    //     - 关联：
    //       1. teacher_id=1（张三）, semester='2024-2025-2'
    //       2. teacher_id=2（李四）, semester='2024-2025-1'
    //   预期输出：
    //     - course.name = "数据库原理"
    //     - teacherCourses.size() = 2
    //     - 包含张三（id=1）和李四（id=2）
    // ========================================================================
    @Test
    public void test05_SelectCourseWithTeachers() {
        System.out.println("\n========================================");
        System.out.println("  测试 5: 多对多关联查询 - 课程及其授课教师");
        System.out.println("========================================");
        
        // ========== 输入参数 ==========
        Integer courseId = 4;
        System.out.println("\n【输入参数】");
        System.out.println("  courseId = " + courseId + "（数据库原理）");
        
        // ========== 执行查询 ==========
        Course course = courseMapper.selectWithTeachers(courseId);
        
        // ========== 真实数据输出 ==========
        System.out.println("\n【真实数据输出】");
        System.out.println("  课程信息：");
        System.out.println("    id   = " + course.getId());
        System.out.println("    name = " + course.getName());
        
        List<TeacherCourse> teacherCourses = course.getTeacherCourses();
        System.out.println("\n  授课教师数量：" + teacherCourses.size());
        
        for (int i = 0; i < teacherCourses.size(); i++) {
            TeacherCourse tc = teacherCourses.get(i);
            Teacher teacher = tc.getTeacher();
            System.out.println("\n    【教师 " + (i+1) + "】");
            System.out.println("      teacherId   = " + tc.getTeacherId());
            System.out.println("      courseId    = " + tc.getCourseId());
            System.out.println("      semester    = " + tc.getSemester());
            System.out.println("      schoolYear  = " + tc.getSchoolYear());
            System.out.println("      classHours  = " + tc.getClassHours());
            if (teacher != null) {
                System.out.println("      教师姓名    = " + teacher.getName());
            }
        }
        
        // ========== 通过条件（断言） ==========
        System.out.println("\n【通过条件（断言验证）】");
        
        assertNotNull("course 不应为 null", course);
        System.out.println("  ✓ assertNotNull(course)");
        
        assertEquals("课程名称应为 '数据库原理'", "数据库原理", course.getName());
        System.out.println("  ✓ assertEquals(\"数据库原理\", course.getName())");
        
        assertNotNull("teacherCourses 不应为 null", teacherCourses);
        System.out.println("  ✓ assertNotNull(teacherCourses)");
        
        assertTrue("teacherCourses 数量应 >= 2", teacherCourses.size() >= 2);
        System.out.println("  ✓ teacherCourses.size() = " + teacherCourses.size());
        
        // 验证包含张三（id=1）和李四（id=2）
        boolean foundZhangSan = false;
        boolean foundLiSi = false;
        
        for (TeacherCourse tc : teacherCourses) {
            if (tc.getTeacherId() == 1) {
                foundZhangSan = true;
                System.out.println("  ✓ 找到张三（teacherId=1）");
            }
            if (tc.getTeacherId() == 2) {
                foundLiSi = true;
                System.out.println("  ✓ 找到李四（teacherId=2）");
            }
        }
        
        assertTrue("应包含张三", foundZhangSan);
        assertTrue("应包含李四", foundLiSi);
        
        System.out.println("\n========================================");
        System.out.println("  ✅ 测试 5 全部通过");
        System.out.println("========================================");
    }

    // ========================================================================
    // 测试 6: 插入新课程
    // 真实数据：
    //   输入参数：
    //     - name = "机器学习"
    //     - credit = 3
    //     - hours = 48
    //     - deptId = 1
    //   预期输出：
    //     - 影响行数 = 1
    //     - 主键自动回填（id > 8）
    //     - count = 9
    // ========================================================================
    @Test
    public void test06_InsertCourse() {
        System.out.println("\n========================================");
        System.out.println("  测试 6: 插入新课程");
        System.out.println("========================================");
        
        // ========== 插入前统计 ==========
        int beforeCount = courseMapper.count();
        System.out.println("\n【插入前】");
        System.out.println("  count = " + beforeCount);
        
        // ========== 输入参数 ==========
        Course newCourse = new Course("机器学习", 3, 48, 1);
        System.out.println("\n【输入参数】");
        System.out.println("  name   = " + newCourse.getName());
        System.out.println("  credit = " + newCourse.getCredit());
        System.out.println("  hours  = " + newCourse.getHours());
        System.out.println("  deptId = " + newCourse.getDeptId());
        System.out.println("  插入前 id = " + newCourse.getId());
        
        // ========== 执行插入 ==========
        int rows = courseMapper.insert(newCourse);
        
        // ========== 真实数据输出 ==========
        System.out.println("\n【真实数据输出】");
        System.out.println("  影响行数 = " + rows);
        System.out.println("  插入后 id = " + newCourse.getId());
        
        // ========== 插入后统计 ==========
        int afterCount = courseMapper.count();
        System.out.println("\n【插入后】");
        System.out.println("  count = " + afterCount);
        
        // ========== 通过条件（断言） ==========
        System.out.println("\n【通过条件（断言验证）】");
        
        assertEquals("影响行数应为 1", 1, rows);
        System.out.println("  ✓ assertEquals(1, rows)");
        
        assertNotNull("主键应已回填", newCourse.getId());
        System.out.println("  ✓ assertNotNull(newCourse.getId())");
        
        assertTrue("主键应大于 8", newCourse.getId() > 8);
        System.out.println("  ✓ newCourse.getId() = " + newCourse.getId() + " > 8");
        
        assertEquals("数量应增加 1", beforeCount + 1, afterCount);
        System.out.println("  ✓ assertEquals(" + (beforeCount + 1) + ", " + afterCount + ")");
        
        // 验证查询结果
        Course inserted = courseMapper.selectById(newCourse.getId());
        assertNotNull("应能查询到新插入的课程", inserted);
        System.out.println("  ✓ 能查询到新插入的课程");
        
        assertEquals("name 应匹配", "机器学习", inserted.getName());
        System.out.println("  ✓ assertEquals(\"机器学习\", inserted.getName())");
        
        System.out.println("\n========================================");
        System.out.println("  ✅ 测试 6 全部通过");
        System.out.println("========================================");
    }

    // ========================================================================
    // 测试 7: 完整 CRUD 流程
    // 真实数据：
    //   步骤 1: Create - 插入课程 "测试CRUD"
    //   步骤 2: Read - 查询验证
    //   步骤 3: Update - 更新为 "测试CRUD_Updated"
    //   步骤 4: Read - 验证更新
    //   步骤 5: Delete - 删除课程
    //   步骤 6: Read - 验证删除（返回 null）
    // ========================================================================
    @Test
    public void test07_FullCRUD() {
        System.out.println("\n========================================");
        System.out.println("  测试 7: 完整 CRUD 流程");
        System.out.println("========================================");
        
        Integer courseId = null;
        
        try {
            // ========== Step 1: Create ==========
            System.out.println("\n【Step 1】Create - 插入新课程");
            Course course = new Course("测试CRUD", 2, 32, 1);
            int insertRows = courseMapper.insert(course);
            courseId = course.getId();
            
            System.out.println("  插入影响行数 = " + insertRows);
            System.out.println("  自动生成 id = " + courseId);
            
            assertEquals("插入影响行数应为 1", 1, insertRows);
            assertNotNull("主键应已回填", courseId);
            System.out.println("  ✓ Create 通过");
            
            // ========== Step 2: Read ==========
            System.out.println("\n【Step 2】Read - 查询验证");
            Course readCourse = courseMapper.selectById(courseId);
            
            System.out.println("  查询到课程：");
            System.out.println("    id   = " + readCourse.getId());
            System.out.println("    name = " + readCourse.getName());
            
            assertNotNull("查询结果不应为 null", readCourse);
            assertEquals("name 应为 '测试CRUD'", "测试CRUD", readCourse.getName());
            System.out.println("  ✓ Read 通过");
            
            // ========== Step 3: Update ==========
            System.out.println("\n【Step 3】Update - 更新课程");
            readCourse.setName("测试CRUD_Updated");
            readCourse.setCredit(3);
            int updateRows = courseMapper.updateById(readCourse);
            
            System.out.println("  更新影响行数 = " + updateRows);
            
            assertEquals("更新影响行数应为 1", 1, updateRows);
            System.out.println("  ✓ Update 通过");
            
            // ========== Step 4: Read - 验证更新 ==========
            System.out.println("\n【Step 4】Read - 验证更新");
            Course updatedCourse = courseMapper.selectById(courseId);
            
            System.out.println("  查询到课程：");
            System.out.println("    name   = " + updatedCourse.getName());
            System.out.println("    credit = " + updatedCourse.getCredit());
            
            assertEquals("name 应为 '测试CRUD_Updated'", "测试CRUD_Updated", updatedCourse.getName());
            assertEquals("credit 应为 3", Integer.valueOf(3), updatedCourse.getCredit());
            System.out.println("  ✓ 验证更新通过");
            
            // ========== Step 5: Delete ==========
            System.out.println("\n【Step 5】Delete - 删除课程");
            int deleteRows = courseMapper.deleteById(courseId);
            
            System.out.println("  删除影响行数 = " + deleteRows);
            
            assertEquals("删除影响行数应为 1", 1, deleteRows);
            System.out.println("  ✓ Delete 通过");
            
            // ========== Step 6: Read - 验证删除 ==========
            System.out.println("\n【Step 6】Read - 验证删除");
            Course deletedCourse = courseMapper.selectById(courseId);
            
            System.out.println("  查询结果 = " + deletedCourse);
            
            assertNull("查询结果应为 null", deletedCourse);
            System.out.println("  ✓ 验证删除通过");
            
            System.out.println("\n========================================");
            System.out.println("  ✅ 测试 7 全部通过");
            System.out.println("========================================");
            
        } catch (Exception e) {
            // 清理
            if (courseId != null) {
                try {
                    courseMapper.deleteById(courseId);
                } catch (Exception ex) {
                    // 忽略
                }
            }
            throw e;
        }
    }
}
