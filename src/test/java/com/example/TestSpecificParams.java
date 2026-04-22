package com.example;

import com.example.entity.Course;
import com.example.entity.Teacher;
import com.example.entity.TeacherCourse;
import com.example.entity.Department;
import com.example.mapper.CourseMapper;
import com.example.mapper.TeacherMapper;
import com.example.mapper.DepartmentMapper;
import com.example.util.MyBatisUtil;
import org.apache.ibatis.session.SqlSession;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

/**
 * 具体参数测试类
 * 
 * 包含具体数字参数的测试用例，可以直接运行
 * 
 * 测试数据说明：
 * - 部门：
 *   - id=1: 计算机学院
 *   - id=2: 数学学院
 *   - id=3: 外语学院
 * 
 * - 教师：
 *   - id=1: 张三，age=35，deptId=1（计算机学院）
 *   - id=2: 李四，age=42，deptId=1（计算机学院）
 *   - id=3: 王五，age=28，deptId=1（计算机学院）
 *   - id=4: 赵六，age=38，deptId=2（数学学院）
 *   - id=5: 钱七，age=45，deptId=2（数学学院）
 *   - id=6: 孙八，age=32，deptId=3（外语学院）
 *   - id=7: 周九，age=50，deptId=3（外语学院）
 * 
 * - 课程：
 *   - id=1: 高等数学，credit=4，hours=64，deptId=2
 *   - id=2: 线性代数，credit=3，hours=48，deptId=2
 *   - id=3: Java程序设计，credit=4，hours=64，deptId=1
 *   - id=4: 数据库原理，credit=3，hours=48，deptId=1
 *   - id=5: 计算机网络，credit=3，hours=48，deptId=1
 *   - id=6: 大学英语，credit=4，hours=64，deptId=3
 *   - id=7: 英语口语，credit=2，hours=32，deptId=3
 *   - id=8: 数据结构，credit=3，hours=48，deptId=1
 * 
 * - 教师-课程关联：
 *   - 张三(id=1)：Java程序设计(id=3, 2024-2025-1)、数据库原理(id=4, 2024-2025-2)
 *   - 李四(id=2)：数据库原理(id=4, 2024-2025-1)、计算机网络(id=5, 2024-2025-2)
 *   - 王五(id=3)：数据结构(id=8, 2024-2025-1)、Java程序设计(id=3, 2024-2025-2)
 *   - 赵六(id=4)：高等数学(id=1, 2024-2025-1)、线性代数(id=2, 2024-2025-2)
 *   - 钱七(id=5)：高等数学(id=1, 2024-2025-2)
 *   - 孙八(id=6)：大学英语(id=6, 2024-2025-1)
 *   - 周九(id=7)：大学英语(id=6, 2024-2025-2)、英语口语(id=7, 2024-2025-1)
 */
public class TestSpecificParams {
    
    private SqlSession sqlSession;
    private CourseMapper courseMapper;
    private TeacherMapper teacherMapper;
    private DepartmentMapper departmentMapper;

    @Before
    public void init() {
        sqlSession = MyBatisUtil.openSession(false);
        courseMapper = sqlSession.getMapper(CourseMapper.class);
        teacherMapper = sqlSession.getMapper(TeacherMapper.class);
        departmentMapper = sqlSession.getMapper(DepartmentMapper.class);
        System.out.println("========================================");
        System.out.println("  SqlSession 已打开（手动提交模式）");
        System.out.println("========================================");
    }

    @After
    public void destroy() {
        if (sqlSession != null) {
            sqlSession.rollback();
            sqlSession.close();
            System.out.println("========================================");
            System.out.println("  事务已回滚，SqlSession 已关闭");
            System.out.println("========================================");
        }
    }

    // ========================================================================
    // 测试用例 1: 查询特定 ID 的教师
    // 参数：teacherId = 1（张三）
    // 预期：name = "张三"，age = 35，deptId = 1
    // ========================================================================
    @Test
    public void test01_SelectTeacherById_1() {
        System.out.println("\n【测试 1】查询教师 ID=1（张三）");
        System.out.println("----------------------------------------");
        
        // 具体参数
        Integer teacherId = 1;
        
        System.out.println("  参数：teacherId = " + teacherId);
        
        // 执行查询
        Teacher teacher = teacherMapper.selectById(teacherId);
        
        // 输出结果
        System.out.println("  查询结果：");
        System.out.println("    id = " + teacher.getId());
        System.out.println("    name = " + teacher.getName());
        System.out.println("    age = " + teacher.getAge());
        System.out.println("    deptId = " + teacher.getDeptId());
        
        // 断言验证
        assertNotNull("教师不应为 null", teacher);
        assertEquals("ID 应为 1", Integer.valueOf(1), teacher.getId());
        assertEquals("姓名应为 张三", "张三", teacher.getName());
        assertEquals("年龄应为 35", Integer.valueOf(35), teacher.getAge());
        assertEquals("部门 ID 应为 1", Integer.valueOf(1), teacher.getDeptId());
        
        System.out.println("----------------------------------------");
        System.out.println("✅ 测试 1 通过");
    }

    // ========================================================================
    // 测试用例 2: 查询特定 ID 的课程
    // 参数：courseId = 3（Java程序设计）
    // 预期：name = "Java程序设计"，credit = 4，hours = 64，deptId = 1
    // ========================================================================
    @Test
    public void test02_SelectCourseById_3() {
        System.out.println("\n【测试 2】查询课程 ID=3（Java程序设计）");
        System.out.println("----------------------------------------");
        
        // 具体参数
        Integer courseId = 3;
        
        System.out.println("  参数：courseId = " + courseId);
        
        // 执行查询
        Course course = courseMapper.selectById(courseId);
        
        // 输出结果
        System.out.println("  查询结果：");
        System.out.println("    id = " + course.getId());
        System.out.println("    name = " + course.getName());
        System.out.println("    credit = " + course.getCredit());
        System.out.println("    hours = " + course.getHours());
        System.out.println("    deptId = " + course.getDeptId());
        
        // 断言验证
        assertNotNull("课程不应为 null", course);
        assertEquals("ID 应为 3", Integer.valueOf(3), course.getId());
        assertEquals("名称应为 Java程序设计", "Java程序设计", course.getName());
        assertEquals("学分应为 4", Integer.valueOf(4), course.getCredit());
        assertEquals("课时应为 64", Integer.valueOf(64), course.getHours());
        assertEquals("部门 ID 应为 1", Integer.valueOf(1), course.getDeptId());
        
        System.out.println("----------------------------------------");
        System.out.println("✅ 测试 2 通过");
    }

    // ========================================================================
    // 测试用例 3: 按部门查询课程（部门 ID=1，计算机学院）
    // 参数：deptId = 1
    // 预期：返回 4 门课程（Java程序设计、数据库原理、计算机网络、数据结构）
    // ========================================================================
    @Test
    public void test03_SelectCourseByDeptId_1() {
        System.out.println("\n【测试 3】按部门 ID=1 查询课程（计算机学院）");
        System.out.println("----------------------------------------");
        
        // 具体参数
        Integer deptId = 1;
        
        System.out.println("  参数：deptId = " + deptId);
        
        // 执行查询
        List<Course> courses = courseMapper.selectByDeptId(deptId);
        
        // 输出结果
        System.out.println("  查询到 " + courses.size() + " 门课程：");
        for (Course c : courses) {
            System.out.println("    " + c.getName() + " (id=" + c.getId() + ")");
        }
        
        // 断言验证
        assertNotNull("课程列表不应为 null", courses);
        assertEquals("数量应为 4", 4, courses.size());
        
        // 验证每门课程的 deptId 都是 1
        for (Course c : courses) {
            assertEquals("部门 ID 应为 1", Integer.valueOf(1), c.getDeptId());
        }
        
        System.out.println("----------------------------------------");
        System.out.println("✅ 测试 3 通过");
    }

    // ========================================================================
    // 测试用例 4: 统计课程数量
    // 参数：无
    // 预期：count = 8（8 门课程）
    // ========================================================================
    @Test
    public void test04_CountCourses() {
        System.out.println("\n【测试 4】统计课程数量");
        System.out.println("----------------------------------------");
        
        // 执行统计
        int count = courseMapper.count();
        
        System.out.println("  课程总数 = " + count);
        
        // 断言验证
        assertEquals("课程数量应为 8", 8, count);
        
        System.out.println("----------------------------------------");
        System.out.println("✅ 测试 4 通过");
    }

    // ========================================================================
    // 测试用例 5: 插入新课程
    // 参数：
    //   - name = "人工智能导论"
    //   - credit = 2
    //   - hours = 32
    //   - deptId = 1
    // 预期：
    //   - 影响行数 = 1
    //   - 主键自动回填（id > 8）
    //   - count = 9
    // ========================================================================
    @Test
    public void test05_InsertCourse() {
        System.out.println("\n【测试 5】插入新课程");
        System.out.println("----------------------------------------");
        
        // 记录插入前的数量
        int beforeCount = courseMapper.count();
        System.out.println("  插入前数量 = " + beforeCount);
        
        // 具体参数
        String name = "人工智能导论";
        Integer credit = 2;
        Integer hours = 32;
        Integer deptId = 1;
        
        System.out.println("  插入参数：");
        System.out.println("    name = " + name);
        System.out.println("    credit = " + credit);
        System.out.println("    hours = " + hours);
        System.out.println("    deptId = " + deptId);
        
        // 创建课程对象
        Course course = new Course(name, credit, hours, deptId);
        
        System.out.println("  插入前 id = " + course.getId());
        
        // 执行插入
        int rows = courseMapper.insert(course);
        
        System.out.println("  影响行数 = " + rows);
        System.out.println("  插入后 id = " + course.getId());
        
        // 验证影响行数
        assertEquals("影响行数应为 1", 1, rows);
        
        // 验证主键回填
        assertNotNull("主键应已回填", course.getId());
        assertTrue("主键应大于 8", course.getId() > 8);
        
        // 验证数量增加
        int afterCount = courseMapper.count();
        System.out.println("  插入后数量 = " + afterCount);
        assertEquals("数量应增加 1", beforeCount + 1, afterCount);
        
        // 验证查询结果
        Course inserted = courseMapper.selectById(course.getId());
        System.out.println("  验证查询结果：");
        System.out.println("    name = " + inserted.getName());
        System.out.println("    credit = " + inserted.getCredit());
        System.out.println("    hours = " + inserted.getHours());
        System.out.println("    deptId = " + inserted.getDeptId());
        
        assertEquals("名称应匹配", name, inserted.getName());
        assertEquals("学分应匹配", credit, inserted.getCredit());
        assertEquals("课时应匹配", hours, inserted.getHours());
        assertEquals("部门 ID 应匹配", deptId, inserted.getDeptId());
        
        System.out.println("----------------------------------------");
        System.out.println("✅ 测试 5 通过");
    }

    // ========================================================================
    // 测试用例 6: 更新课程
    // 参数：
    //   - courseId = 1
    //   - newName = "高等数学_Updated"
    //   - newCredit = 5
    //   - newHours = 80
    // 预期：
    //   - 影响行数 = 1
    //   - 查询到的数据已更新
    // ========================================================================
    @Test
    public void test06_UpdateCourse() {
        System.out.println("\n【测试 6】更新课程 ID=1");
        System.out.println("----------------------------------------");
        
        // 先查询原始数据
        Course original = courseMapper.selectById(1);
        System.out.println("  原始数据：");
        System.out.println("    name = " + original.getName());
        System.out.println("    credit = " + original.getCredit());
        System.out.println("    hours = " + original.getHours());
        
        // 具体更新参数
        String newName = "高等数学_Updated";
        Integer newCredit = 5;
        Integer newHours = 80;
        
        System.out.println("\n  更新参数：");
        System.out.println("    newName = " + newName);
        System.out.println("    newCredit = " + newCredit);
        System.out.println("    newHours = " + newHours);
        
        // 修改对象
        original.setName(newName);
        original.setCredit(newCredit);
        original.setHours(newHours);
        
        // 执行更新
        int rows = courseMapper.updateById(original);
        System.out.println("\n  影响行数 = " + rows);
        
        // 验证影响行数
        assertEquals("影响行数应为 1", 1, rows);
        
        // 验证更新结果
        Course updated = courseMapper.selectById(1);
        System.out.println("  验证更新结果：");
        System.out.println("    name = " + updated.getName());
        System.out.println("    credit = " + updated.getCredit());
        System.out.println("    hours = " + updated.getHours());
        
        assertEquals("name 应已更新", newName, updated.getName());
        assertEquals("credit 应已更新", newCredit, updated.getCredit());
        assertEquals("hours 应已更新", newHours, updated.getHours());
        
        System.out.println("----------------------------------------");
        System.out.println("✅ 测试 6 通过");
    }

    // ========================================================================
    // 测试用例 7: 删除课程（无关联记录）
    // 参数：
    //   - 先插入课程：name="测试删除课程"，credit=1，hours=16，deptId=1
    //   - 删除 courseId
    // 预期：
    //   - 插入影响行数 = 1
    //   - 删除影响行数 = 1
    //   - 删除后查询返回 null
    // ========================================================================
    @Test
    public void test07_DeleteCourse() {
        System.out.println("\n【测试 7】删除课程");
        System.out.println("----------------------------------------");
        
        // 步骤 1：插入测试课程
        Course testCourse = new Course("测试删除课程", 1, 16, 1);
        int insertRows = courseMapper.insert(testCourse);
        assertEquals("插入影响行数应为 1", 1, insertRows);
        Integer testCourseId = testCourse.getId();
        System.out.println("  已插入测试课程：");
        System.out.println("    id = " + testCourseId);
        System.out.println("    name = " + testCourse.getName());
        
        // 验证课程存在
        Course beforeDelete = courseMapper.selectById(testCourseId);
        assertNotNull("删除前课程应存在", beforeDelete);
        
        // 记录删除前数量
        int beforeCount = courseMapper.count();
        System.out.println("\n  删除前数量 = " + beforeCount);
        
        // 步骤 2：执行删除
        int deleteRows = courseMapper.deleteById(testCourseId);
        System.out.println("  删除影响行数 = " + deleteRows);
        
        // 验证影响行数
        assertEquals("删除影响行数应为 1", 1, deleteRows);
        
        // 验证数量减少
        int afterCount = courseMapper.count();
        System.out.println("  删除后数量 = " + afterCount);
        assertEquals("数量应减少 1", beforeCount - 1, afterCount);
        
        // 验证课程已删除
        Course deleted = courseMapper.selectById(testCourseId);
        assertNull("删除后课程应不存在", deleted);
        System.out.println("  验证：selectById(" + testCourseId + ") 返回 null");
        
        System.out.println("----------------------------------------");
        System.out.println("✅ 测试 7 通过");
    }

    // ========================================================================
    // 测试用例 8: 多对多关联查询 - 课程及其授课教师
    // 参数：courseId = 4（数据库原理）
    // 预期：
    //   - course.name = "数据库原理"
    //   - teacherCourses 数量 >= 2
    //   - 包含张三（id=1）和李四（id=2）
    // ========================================================================
    @Test
    public void test08_SelectCourseWithTeachers() {
        System.out.println("\n【测试 8】多对多关联查询 - 课程 ID=4 及其授课教师");
        System.out.println("----------------------------------------");
        
        // 具体参数
        Integer courseId = 4;
        
        System.out.println("  参数：courseId = " + courseId);
        
        // 执行关联查询
        Course course = courseMapper.selectWithTeachers(courseId);
        
        // 输出课程信息
        System.out.println("  课程信息：");
        System.out.println("    id = " + course.getId());
        System.out.println("    name = " + course.getName());
        System.out.println("    credit = " + course.getCredit());
        System.out.println("    hours = " + course.getHours());
        
        // 输出关联信息
        List<TeacherCourse> teacherCourses = course.getTeacherCourses();
        System.out.println("\n  授课教师列表（共 " + teacherCourses.size() + " 位）：");
        
        boolean foundZhangSan = false;  // 张三 id=1
        boolean foundLiSi = false;       // 李四 id=2
        
        for (TeacherCourse tc : teacherCourses) {
            Teacher teacher = tc.getTeacher();
            System.out.println("\n    【关联记录】");
            System.out.println("      teacherId = " + tc.getTeacherId());
            System.out.println("      semester = " + tc.getSemester());
            System.out.println("      schoolYear = " + tc.getSchoolYear());
            System.out.println("      classHours = " + tc.getClassHours());
            System.out.println("      教师姓名 = " + (teacher != null ? teacher.getName() : "null"));
            
            if (teacher != null) {
                if (teacher.getId() == 1) {
                    foundZhangSan = true;
                    System.out.println("      ✓ 找到张三");
                }
                if (teacher.getId() == 2) {
                    foundLiSi = true;
                    System.out.println("      ✓ 找到李四");
                }
            }
        }
        
        // 断言验证
        assertNotNull("课程不应为 null", course);
        assertEquals("课程名称应为 数据库原理", "数据库原理", course.getName());
        assertNotNull("teacherCourses 不应为 null", teacherCourses);
        assertTrue("teacherCourses 数量应大于 0", teacherCourses.size() > 0);
        assertTrue("应包含张三", foundZhangSan);
        assertTrue("应包含李四", foundLiSi);
        
        System.out.println("----------------------------------------");
        System.out.println("✅ 测试 8 通过");
    }

    // ========================================================================
    // 测试用例 9: 多对多关联查询 - 教师及其教授的课程
    // 参数：teacherId = 1（张三）
    // 预期：
    //   - teacher.name = "张三"
    //   - teacherCourses 数量 = 2
    //   - 包含 Java程序设计（id=3）和数据库原理（id=4）
    // ========================================================================
    @Test
    public void test09_SelectTeacherWithCourses() {
        System.out.println("\n【测试 9】多对多关联查询 - 教师 ID=1 及其教授的课程");
        System.out.println("----------------------------------------");
        
        // 具体参数
        Integer teacherId = 1;
        
        System.out.println("  参数：teacherId = " + teacherId);
        
        // 执行关联查询
        Teacher teacher = teacherMapper.selectWithCourses(teacherId);
        
        // 输出教师信息
        System.out.println("  教师信息：");
        System.out.println("    id = " + teacher.getId());
        System.out.println("    name = " + teacher.getName());
        System.out.println("    age = " + teacher.getAge());
        System.out.println("    deptId = " + teacher.getDeptId());
        
        // 输出关联信息
        List<TeacherCourse> teacherCourses = teacher.getTeacherCourses();
        System.out.println("\n  教授的课程列表（共 " + teacherCourses.size() + " 门）：");
        
        boolean foundJava = false;      // Java程序设计 id=3
        boolean foundDatabase = false;  // 数据库原理 id=4
        
        for (TeacherCourse tc : teacherCourses) {
            System.out.println("\n    【关联记录】");
            System.out.println("      courseId = " + tc.getCourseId());
            System.out.println("      semester = " + tc.getSemester());
            System.out.println("      schoolYear = " + tc.getSchoolYear());
            System.out.println("      classHours = " + tc.getClassHours());
            
            if (tc.getCourseId() == 3) {
                foundJava = true;
                System.out.println("      ✓ 找到 Java程序设计");
            }
            if (tc.getCourseId() == 4) {
                foundDatabase = true;
                System.out.println("      ✓ 找到数据库原理");
            }
        }
        
        // 断言验证
        assertNotNull("教师不应为 null", teacher);
        assertEquals("教师姓名应为 张三", "张三", teacher.getName());
        assertNotNull("teacherCourses 不应为 null", teacherCourses);
        assertEquals("teacherCourses 数量应为 2", 2, teacherCourses.size());
        assertTrue("应包含 Java程序设计", foundJava);
        assertTrue("应包含数据库原理", foundDatabase);
        
        System.out.println("----------------------------------------");
        System.out.println("✅ 测试 9 通过");
    }

    // ========================================================================
    // 测试用例 10: 多参数查询教师
    // 参数：
    //   - deptId = 1（计算机学院）
    //   - minAge = 30
    //   - maxAge = 50
    // 预期：
    //   - 返回 3 个教师（张三 35、李四 42、王五 28，但王五 28 < 30 不满足）
    //   - 实际返回 2 个（张三 35、李四 42）
    // ========================================================================
    @Test
    public void test10_SelectTeacherByMultiParams() {
        System.out.println("\n【测试 10】多参数查询教师");
        System.out.println("----------------------------------------");
        
        // 具体参数
        Integer deptId = 1;      // 计算机学院
        Integer minAge = 30;     // 最小年龄
        Integer maxAge = 50;     // 最大年龄
        
        System.out.println("  参数：");
        System.out.println("    deptId = " + deptId);
        System.out.println("    minAge = " + minAge);
        System.out.println("    maxAge = " + maxAge);
        
        // 执行查询
        List<Teacher> teachers = teacherMapper.selectByMultiParams(deptId, minAge, maxAge);
        
        // 输出结果
        System.out.println("\n  查询结果（共 " + teachers.size() + " 位）：");
        for (Teacher t : teachers) {
            System.out.println("    " + t.getName() + " (age=" + t.getAge() + ", deptId=" + t.getDeptId() + ")");
        }
        
        // 断言验证
        assertNotNull("教师列表不应为 null", teachers);
        
        // 验证每个教师都符合条件
        for (Teacher t : teachers) {
            assertEquals("deptId 应为 1", Integer.valueOf(1), t.getDeptId());
            assertTrue("age 应 >= " + minAge, t.getAge() >= minAge);
            assertTrue("age 应 <= " + maxAge, t.getAge() <= maxAge);
        }
        
        System.out.println("----------------------------------------");
        System.out.println("✅ 测试 10 通过");
    }

    // ========================================================================
    // 测试用例 11: 动态 SQL 查询
    // 参数组合：
    //   场景 1: name=null, deptId=null → 返回所有教师（7 个）
    //   场景 2: name="张", deptId=null → 模糊查询，返回张三（1 个）
    //   场景 3: name=null, deptId=1 → 返回计算机学院教师（3 个）
    // ========================================================================
    @Test
    public void test11_SelectByDynamicSql() {
        System.out.println("\n【测试 11】动态 SQL 查询");
        System.out.println("----------------------------------------");
        
        // 场景 1: 两个条件都为 null
        System.out.println("\n  【场景 1】name=null, deptId=null");
        List<Teacher> teachers1 = teacherMapper.selectByDynamicSql(null, null);
        System.out.println("    返回数量 = " + teachers1.size());
        assertEquals("场景 1 应返回 7 个", 7, teachers1.size());
        
        // 场景 2: 只有 name 条件
        System.out.println("\n  【场景 2】name=\"张\", deptId=null");
        List<Teacher> teachers2 = teacherMapper.selectByDynamicSql("张", null);
        System.out.println("    返回数量 = " + teachers2.size());
        for (Teacher t : teachers2) {
            System.out.println("      " + t.getName());
            assertTrue("姓名应包含 '张'", t.getName().contains("张"));
        }
        
        // 场景 3: 只有 deptId 条件
        System.out.println("\n  【场景 3】name=null, deptId=1");
        List<Teacher> teachers3 = teacherMapper.selectByDynamicSql(null, 1);
        System.out.println("    返回数量 = " + teachers3.size());
        for (Teacher t : teachers3) {
            System.out.println("      " + t.getName() + " (deptId=" + t.getDeptId() + ")");
            assertEquals("deptId 应为 1", Integer.valueOf(1), t.getDeptId());
        }
        
        System.out.println("----------------------------------------");
        System.out.println("✅ 测试 11 通过");
    }

    // ========================================================================
    // 测试用例 12: 完整 CRUD 流程
    // 步骤：
    //   1. Create: 插入新课程
    //   2. Read: 查询验证
    //   3. Update: 更新课程信息
    //   4. Read: 查询验证更新
    //   5. Delete: 删除课程
    //   6. Read: 验证删除
    // ========================================================================
    @Test
    public void test12_FullCRUD() {
        System.out.println("\n【测试 12】完整 CRUD 流程");
        System.out.println("----------------------------------------");
        
        System.out.println("\n  ========== 完整 CRUD 流程 ==========");
        
        // ========== Step 1: Create ==========
        System.out.println("\n  【Step 1】Create - 插入新课程");
        Course course = new Course("完整流程测试课程", 3, 48, 2);
        int insertRows = courseMapper.insert(course);
        assertEquals("插入影响行数应为 1", 1, insertRows);
        Integer courseId = course.getId();
        System.out.println("    已插入课程：");
        System.out.println("      id = " + courseId);
        System.out.println("      name = " + course.getName());
        System.out.println("      credit = " + course.getCredit());
        System.out.println("      hours = " + course.getHours());
        System.out.println("      deptId = " + course.getDeptId());
        
        // ========== Step 2: Read ==========
        System.out.println("\n  【Step 2】Read - 查询验证");
        Course readCourse = courseMapper.selectById(courseId);
        assertNotNull("查询结果不应为 null", readCourse);
        assertEquals("name 应匹配", course.getName(), readCourse.getName());
        System.out.println("    查询结果：");
        System.out.println("      " + readCourse);
        
        // ========== Step 3: Update ==========
        System.out.println("\n  【Step 3】Update - 更新课程信息");
        String newName = "完整流程测试课程_Updated";
        Integer newCredit = 4;
        readCourse.setName(newName);
        readCourse.setCredit(newCredit);
        int updateRows = courseMapper.updateById(readCourse);
        assertEquals("更新影响行数应为 1", 1, updateRows);
        System.out.println("    已更新课程：");
        System.out.println("      name = " + newName);
        System.out.println("      credit = " + newCredit);
        
        // ========== Step 4: Read - 验证更新 ==========
        System.out.println("\n  【Step 4】Read - 验证更新");
        Course updatedCourse = courseMapper.selectById(courseId);
        assertEquals("name 应已更新", newName, updatedCourse.getName());
        assertEquals("credit 应已更新", newCredit, updatedCourse.getCredit());
        System.out.println("    验证结果：");
        System.out.println("      " + updatedCourse);
        
        // ========== Step 5: Delete ==========
        System.out.println("\n  【Step 5】Delete - 删除课程");
        int deleteRows = courseMapper.deleteById(courseId);
        assertEquals("删除影响行数应为 1", 1, deleteRows);
        System.out.println("    已删除课程，影响行数 = " + deleteRows);
        
        // ========== Step 6: Read - 验证删除 ==========
        System.out.println("\n  【Step 6】Read - 验证删除");
        Course deletedCourse = courseMapper.selectById(courseId);
        assertNull("查询结果应为 null", deletedCourse);
        System.out.println("    验证结果：selectById(" + courseId + ") 返回 null");
        
        System.out.println("\n  ========== CRUD 流程完成 ==========");
        System.out.println("----------------------------------------");
        System.out.println("✅ 测试 12 通过");
    }

    // ========================================================================
    // 测试用例 13: 统计一致性验证
    // 验证 count() 与 selectAll().size() 结果一致
    // ========================================================================
    @Test
    public void test13_CountConsistency() {
        System.out.println("\n【测试 13】统计一致性验证");
        System.out.println("----------------------------------------");
        
        // 方式 1: count()
        int count1 = courseMapper.count();
        System.out.println("  count() 结果 = " + count1);
        
        // 方式 2: selectAll().size()
        List<Course> courses = courseMapper.selectAll();
        int count2 = courses.size();
        System.out.println("  selectAll().size() 结果 = " + count2);
        
        // 验证一致性
        assertEquals("两种统计方式结果应一致", count1, count2);
        
        System.out.println("----------------------------------------");
        System.out.println("✅ 测试 13 通过");
    }
}
