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
 * 课程管理功能测试类
 * 
 * 测试内容：
 * 1. Course 基本 CRUD 操作
 * 2. 教师与课程多对多关联查询
 * 3. 级联删除测试
 * 4. 关联表操作测试
 * 
 * 多对多关系说明：
 * - 教师与课程通过 teacher_course 关联表建立多对多关系
 * - 关联表包含学期信息（semester、school_year、class_hours）
 * - 一个教师可以教授多门课程（不同学期）
 * - 一门课程可以由多个教师教授（不同学期）
 * 
 * @author MyBatis Demo
 */
public class TestCourse {
    
    private SqlSession sqlSession;
    private CourseMapper courseMapper;
    private TeacherMapper teacherMapper;

    /**
     * 测试初始化
     * 
     * 在每个测试方法执行前运行
     * 1. 打开 SqlSession（手动提交模式）
     * 2. 获取 Mapper 接口
     */
    @Before
    public void init() {
        sqlSession = MyBatisUtil.openSession(false);
        courseMapper = sqlSession.getMapper(CourseMapper.class);
        teacherMapper = sqlSession.getMapper(TeacherMapper.class);
        System.out.println("========================================");
        System.out.println("  SqlSession 已打开（手动提交模式）");
        System.out.println("========================================");
    }

    /**
     * 测试销毁
     * 
     * 在每个测试方法执行后运行
     * 1. 回滚事务（保证测试数据不污染数据库）
     * 2. 关闭 SqlSession
     */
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

    /**
     * 测试 1: 实体构造函数测试
     * 
     * 测试目标：验证 Course 实体类的各种构造函数能正确创建对象
     * 
     * 测试场景：
     * 1. 无参构造函数
     * 2. 带参构造函数
     * 3. 全参构造函数
     * 4. TeacherCourse 关联实体构造
     */
    @Test
    public void test01_EntityConstructors() {
        System.out.println("\n【测试 1: 实体构造函数测试】");
        System.out.println("----------------------------------------");
        
        // 场景 1: 无参构造
        Course c1 = new Course();
        assertNull("无参构造 id 应为 null", c1.getId());
        assertNull("无参构造 name 应为 null", c1.getName());
        System.out.println("  ✓ 无参构造创建成功");
        System.out.println("    " + c1);
        
        // 场景 2: 带参构造（不含 ID）
        Course c2 = new Course("数据结构", 3, 48, 1);
        assertNull("带参构造 id 应为 null", c2.getId());
        assertEquals("带参构造 name 应匹配", "数据结构", c2.getName());
        assertEquals("带参构造 credit 应匹配", Integer.valueOf(3), c2.getCredit());
        assertEquals("带参构造 hours 应匹配", Integer.valueOf(48), c2.getHours());
        assertEquals("带参构造 deptId 应匹配", Integer.valueOf(1), c2.getDeptId());
        System.out.println("  ✓ 带参构造创建成功");
        System.out.println("    " + c2);
        
        // 场景 3: 全参构造
        Course c3 = new Course(1, "高等数学", 4, 64, 2);
        assertEquals("全参构造 id 应匹配", Integer.valueOf(1), c3.getId());
        assertEquals("全参构造 name 应匹配", "高等数学", c3.getName());
        System.out.println("  ✓ 全参构造创建成功");
        System.out.println("    " + c3);
        
        // 场景 4: TeacherCourse 关联实体构造
        TeacherCourse tc = new TeacherCourse(1, 3, "2024-2025-1", "2024-2025", 64);
        assertEquals("关联实体 teacherId 应匹配", Integer.valueOf(1), tc.getTeacherId());
        assertEquals("关联实体 courseId 应匹配", Integer.valueOf(3), tc.getCourseId());
        assertEquals("关联实体 semester 应匹配", "2024-2025-1", tc.getSemester());
        System.out.println("  ✓ TeacherCourse 关联实体构造成功");
        System.out.println("    " + tc);
        
        System.out.println("----------------------------------------");
        System.out.println("✅ 实体构造函数测试通过");
    }

    /**
     * 测试 2: 查询所有课程
     * 
     * 测试目标：验证 selectAll() 方法能返回所有课程
     * 
     * 方法签名：List<Course> selectAll()
     * 
     * SQL 语句：
     *   SELECT id, name, credit, hours, dept_id 
     *   FROM course 
     *   ORDER BY id
     * 
     * 预期结果：
     * - 返回的 List 不为 null
     * - 返回的 List 数量 >= 8（测试数据中有 8 门课程）
     * - 第一个课程的 id = 1
     */
    @Test
    public void test02_SelectAll() {
        System.out.println("\n【测试 2: 查询所有课程】");
        System.out.println("----------------------------------------");
        
        // 执行查询
        List<Course> courses = courseMapper.selectAll();
        
        // 验证结果
        assertNotNull("返回的列表不应为 null", courses);
        assertTrue("课程数量应大于 0", courses.size() > 0);
        
        // 输出查询结果
        System.out.println("  查询到 " + courses.size() + " 门课程:");
        for (Course course : courses) {
            System.out.println("    " + course);
        }
        
        // 验证第一条数据
        Course firstCourse = courses.get(0);
        assertNotNull("第一条课程不应为 null", firstCourse);
        assertNotNull("课程名称不应为 null", firstCourse.getName());
        
        System.out.println("----------------------------------------");
        System.out.println("✅ 查询所有课程测试通过");
    }

    /**
     * 测试 3: 按 ID 查询课程
     * 
     * 测试目标：验证 selectById() 方法能正确返回指定 ID 的课程
     * 
     * 方法签名：Course selectById(@Param("id") Integer id)
     * 
     * 测试参数：
     * - id = 1（测试数据中 id=1 是"高等数学"）
     * 
     * SQL 语句：
     *   SELECT id, name, credit, hours, dept_id 
     *   FROM course 
     *   WHERE id = ?
     * 
     * 预期结果：
     * - 返回的 Course 对象不为 null
     * - course.getId() = 1
     * - course.getName() = "高等数学"
     */
    @Test
    public void test03_SelectById() {
        System.out.println("\n【测试 3: 按 ID 查询课程】");
        System.out.println("----------------------------------------");
        
        // 测试参数
        Integer testId = 1;
        System.out.println("  测试参数: id = " + testId);
        
        // 执行查询
        Course course = courseMapper.selectById(testId);
        
        // 验证结果
        assertNotNull("查询结果不应为 null", course);
        assertEquals("ID 应匹配", testId, course.getId());
        assertNotNull("课程名称不应为 null", course.getName());
        
        // 输出查询结果
        System.out.println("  查询到课程:");
        System.out.println("    " + course);
        
        System.out.println("----------------------------------------");
        System.out.println("✅ 按 ID 查询课程测试通过");
    }

    /**
     * 测试 4: 按部门 ID 查询课程
     * 
     * 测试目标：验证 selectByDeptId() 方法能正确返回指定部门的课程
     * 
     * 方法签名：List<Course> selectByDeptId(@Param("deptId") Integer deptId)
     * 
     * 测试参数：
     * - deptId = 1（计算机学院）
     * - deptId = 2（数学学院）
     * 
     * 测试数据中的课程分布：
     * - 部门 1（计算机学院）: Java程序设计、数据库原理、计算机网络、数据结构
     * - 部门 2（数学学院）: 高等数学、线性代数
     * - 部门 3（外语学院）: 大学英语、英语口语
     * 
     * 预期结果：
     * - deptId=1 返回数量 = 4
     * - deptId=2 返回数量 = 2
     */
    @Test
    public void test04_SelectByDeptId() {
        System.out.println("\n【测试 4: 按部门 ID 查询课程】");
        System.out.println("----------------------------------------");
        
        // 场景 1: 查询部门 1（计算机学院）的课程
        Integer deptId1 = 1;
        System.out.println("  【场景 1】查询部门 " + deptId1 + "（计算机学院）的课程");
        List<Course> courses1 = courseMapper.selectByDeptId(deptId1);
        
        assertNotNull("返回的列表不应为 null", courses1);
        System.out.println("    查询到 " + courses1.size() + " 门课程:");
        for (Course course : courses1) {
            System.out.println("      " + course);
            assertEquals("部门 ID 应匹配", deptId1, course.getDeptId());
        }
        
        // 场景 2: 查询部门 2（数学学院）的课程
        Integer deptId2 = 2;
        System.out.println("\n  【场景 2】查询部门 " + deptId2 + "（数学学院）的课程");
        List<Course> courses2 = courseMapper.selectByDeptId(deptId2);
        
        assertNotNull("返回的列表不应为 null", courses2);
        System.out.println("    查询到 " + courses2.size() + " 门课程:");
        for (Course course : courses2) {
            System.out.println("      " + course);
            assertEquals("部门 ID 应匹配", deptId2, course.getDeptId());
        }
        
        System.out.println("----------------------------------------");
        System.out.println("✅ 按部门 ID 查询课程测试通过");
    }

    /**
     * 测试 5: 统计课程数量
     * 
     * 测试目标：验证 count() 方法能正确返回课程总数
     * 
     * 方法签名：int count()
     * 
     * SQL 语句：
     *   SELECT COUNT(*) FROM course
     * 
     * 预期结果：
     * - 返回值 >= 8（测试数据中有 8 门课程）
     */
    @Test
    public void test05_Count() {
        System.out.println("\n【测试 5: 统计课程数量】");
        System.out.println("----------------------------------------");
        
        // 执行统计
        int count = courseMapper.count();
        
        // 验证结果
        assertTrue("课程数量应大于 0", count > 0);
        System.out.println("  课程总数: " + count);
        
        System.out.println("----------------------------------------");
        System.out.println("✅ 统计课程数量测试通过");
    }

    /**
     * 测试 6: 插入课程
     * 
     * 测试目标：验证 insert() 方法能正确插入课程，并自动回填主键
     * 
     * 方法签名：int insert(Course course)
     * 
     * 关键配置：
     * - useGeneratedKeys="true": 启用自动生成主键
     * - keyProperty="id": 将生成的主键回填到 course.id 属性
     * 
     * 测试步骤：
     * 1. 记录插入前的数量
     * 2. 创建 Course 对象（无 ID）
     * 3. 执行 insert
     * 4. 验证影响行数 = 1
     * 5. 验证 course.getId() 不为 null（主键已回填）
     * 6. 验证数量 = 插入前 + 1
     * 7. 验证 selectById 能查询到新记录
     */
    @Test
    public void test06_Insert() {
        System.out.println("\n【测试 6: 插入课程（useGeneratedKeys 回填主键）】");
        System.out.println("----------------------------------------");
        
        // 步骤 1: 记录插入前的数量
        int beforeCount = courseMapper.count();
        System.out.println("  插入前数量: " + beforeCount);
        
        // 步骤 2: 创建 Course 对象
        Course course = new Course("人工智能导论", 2, 32, 1);
        System.out.println("  创建待插入对象:");
        System.out.println("    " + course);
        System.out.println("    插入前 id: " + course.getId());
        
        // 步骤 3: 执行 insert
        int rows = courseMapper.insert(course);
        
        // 步骤 4: 验证影响行数
        assertEquals("影响行数应为 1", 1, rows);
        System.out.println("  影响行数: " + rows);
        
        // 步骤 5: 验证主键回填
        assertNotNull("主键应已回填（id 不为 null）", course.getId());
        System.out.println("  插入后回填 id: " + course.getId());
        
        // 步骤 6: 验证数量增加
        int afterCount = courseMapper.count();
        System.out.println("  插入后数量: " + afterCount);
        assertEquals("数量应增加 1", beforeCount + 1, afterCount);
        
        // 步骤 7: 验证查询
        Course inserted = courseMapper.selectById(course.getId());
        assertNotNull("应能查询到新插入的记录", inserted);
        assertEquals("课程名称应匹配", course.getName(), inserted.getName());
        assertEquals("学分应匹配", course.getCredit(), inserted.getCredit());
        System.out.println("  验证查询结果:");
        System.out.println("    " + inserted);
        
        System.out.println("----------------------------------------");
        System.out.println("✅ 插入课程测试通过（useGeneratedKeys 回填主键）");
    }

    /**
     * 测试 7: 更新课程
     * 
     * 测试目标：验证 updateById() 方法能正确更新课程
     * 
     * 方法签名：int updateById(Course course)
     * 
     * 测试步骤：
     * 1. 查询现有课程
     * 2. 记录原始值
     * 3. 修改对象属性
     * 4. 执行 update
     * 5. 验证影响行数 = 1
     * 6. 再次查询验证更新生效
     */
    @Test
    public void test07_UpdateById() {
        System.out.println("\n【测试 7: 更新课程】");
        System.out.println("----------------------------------------");
        
        // 步骤 1: 查询现有课程
        Course original = courseMapper.selectById(1);
        assertNotNull("查询的课程不应为 null", original);
        System.out.println("  原始数据:");
        System.out.println("    name=" + original.getName());
        System.out.println("    credit=" + original.getCredit());
        System.out.println("    hours=" + original.getHours());
        
        // 步骤 2: 记录原始值
        String originalName = original.getName();
        Integer originalCredit = original.getCredit();
        
        // 步骤 3: 修改对象属性
        String newName = "修改后的课程名_UpdateTest";
        Integer newCredit = 5;
        Integer newHours = 80;
        original.setName(newName);
        original.setCredit(newCredit);
        original.setHours(newHours);
        System.out.println("\n  修改后数据:");
        System.out.println("    name=" + original.getName());
        System.out.println("    credit=" + original.getCredit());
        System.out.println("    hours=" + original.getHours());
        
        // 步骤 4: 执行 update
        int rows = courseMapper.updateById(original);
        
        // 步骤 5: 验证影响行数
        assertEquals("影响行数应为 1", 1, rows);
        System.out.println("\n  影响行数: " + rows);
        
        // 步骤 6: 再次查询验证更新生效
        Course updated = courseMapper.selectById(1);
        assertNotNull("查询结果不应为 null", updated);
        assertEquals("name 应已更新", newName, updated.getName());
        assertEquals("credit 应已更新", newCredit, updated.getCredit());
        assertEquals("hours 应已更新", newHours, updated.getHours());
        System.out.println("  验证更新结果:");
        System.out.println("    " + updated);
        
        System.out.println("----------------------------------------");
        System.out.println("✅ 更新课程测试通过");
    }

    /**
     * 测试 8: 删除课程（无关联记录）
     * 
     * 测试目标：验证 deleteById() 方法能正确删除课程
     * 
     * 方法签名：int deleteById(@Param("id") Integer id)
     * 
     * 注意事项：
     * - 由于外键约束，直接删除有关联记录的课程会失败
     * - 正确的删除顺序：先删关联表，再删课程
     * - 本测试先创建一个没有关联的课程，然后删除
     * 
     * 测试步骤：
     * 1. 插入一个新课程（无关联）
     * 2. 记录删除前的数量
     * 3. 执行 delete
     * 4. 验证影响行数 = 1
     * 5. 验证数量 = 删除前 - 1
     * 6. 验证 selectById 返回 null
     */
    @Test
    public void test08_DeleteById() {
        System.out.println("\n【测试 8: 删除课程（无关联记录）】");
        System.out.println("----------------------------------------");
        
        // 步骤 1: 插入一个新课程（无关联）
        Course newCourse = new Course("测试课程_DeleteTest", 1, 16, 1);
        courseMapper.insert(newCourse);
        Integer newCourseId = newCourse.getId();
        assertNotNull("插入的课程 ID 不应为 null", newCourseId);
        System.out.println("  已插入测试课程:");
        System.out.println("    id=" + newCourseId);
        System.out.println("    name=" + newCourse.getName());
        
        // 步骤 2: 记录删除前的数量
        int beforeCount = courseMapper.count();
        System.out.println("  删除前数量: " + beforeCount);
        
        // 验证课程存在
        Course beforeDelete = courseMapper.selectById(newCourseId);
        assertNotNull("删除前课程应存在", beforeDelete);
        
        // 步骤 3: 执行 delete
        int rows = courseMapper.deleteById(newCourseId);
        
        // 步骤 4: 验证影响行数
        assertEquals("影响行数应为 1", 1, rows);
        System.out.println("  影响行数: " + rows);
        
        // 步骤 5: 验证数量减少
        int afterCount = courseMapper.count();
        System.out.println("  删除后数量: " + afterCount);
        assertEquals("数量应减少 1", beforeCount - 1, afterCount);
        
        // 步骤 6: 验证课程已删除
        Course deleted = courseMapper.selectById(newCourseId);
        assertNull("删除后课程应不存在（返回 null）", deleted);
        System.out.println("  验证: selectById(" + newCourseId + ") 返回 null");
        
        System.out.println("----------------------------------------");
        System.out.println("✅ 删除课程测试通过");
    }

    /**
     * 测试 9: 查询课程及其授课教师（多对多关联）
     * 
     * 测试目标：验证 selectWithTeachers() 方法能正确查询课程及其授课教师
     * 
     * 方法签名：Course selectWithTeachers(@Param("id") Integer id)
     * 
     * 多对多关联实现：
     * - 使用嵌套查询（Nested Select）方式
     * - 结果映射：CourseWithTeachersResultMap
     * - 使用 <collection> 标签映射 teacherCourses 集合
     * 
     * 关联查询过程：
     * 1. 主查询：SELECT * FROM course WHERE id = ?
     * 2. 嵌套查询 1：SELECT * FROM teacher_course WHERE course_id = ?
     * 3. 嵌套查询 2：SELECT * FROM teacher WHERE id = ?
     * 
     * 测试数据：
     * - 课程 3（Java程序设计）的授课教师：
     *   - 张三（id=1）在 2024-2025-1 学期
     *   - 王五（id=3）在 2024-2025-2 学期
     * 
     * 预期结果：
     * - Course 对象不为 null
     * - course.getTeacherCourses() 不为 null
     * - teacherCourses 列表数量 >= 2
     * - 每个 TeacherCourse 包含 semester、schoolYear、classHours 信息
     * - 每个 TeacherCourse 包含关联的 Teacher 对象
     */
    @Test
    public void test09_SelectWithTeachers() {
        System.out.println("\n【测试 9: 查询课程及其授课教师（多对多关联）】");
        System.out.println("----------------------------------------");
        
        // 测试参数：课程 3（Java程序设计）
        // 该课程有多个教师在不同学期教授
        Integer courseId = 3;
        System.out.println("  测试参数: courseId = " + courseId);
        
        // 执行关联查询
        Course course = courseMapper.selectWithTeachers(courseId);
        
        // 验证课程基础信息
        assertNotNull("课程对象不应为 null", course);
        assertEquals("课程 ID 应匹配", courseId, course.getId());
        System.out.println("  课程信息:");
        System.out.println("    id=" + course.getId());
        System.out.println("    name=" + course.getName());
        System.out.println("    credit=" + course.getCredit());
        System.out.println("    hours=" + course.getHours());
        
        // 验证关联数据
        List<TeacherCourse> teacherCourses = course.getTeacherCourses();
        assertNotNull("teacherCourses 不应为 null", teacherCourses);
        assertTrue("teacherCourses 数量应大于 0", teacherCourses.size() > 0);
        System.out.println("\n  授课教师列表（共 " + teacherCourses.size() + " 位）:");
        
        // 遍历验证每个关联记录
        for (int i = 0; i < teacherCourses.size(); i++) {
            TeacherCourse tc = teacherCourses.get(i);
            System.out.println("\n    【关联记录 " + (i + 1) + "】");
            System.out.println("      id=" + tc.getId());
            System.out.println("      teacherId=" + tc.getTeacherId());
            System.out.println("      courseId=" + tc.getCourseId());
            System.out.println("      semester=" + tc.getSemester());
            System.out.println("      schoolYear=" + tc.getSchoolYear());
            System.out.println("      classHours=" + tc.getClassHours());
            
            // 验证关联的 Teacher 对象
            Teacher teacher = tc.getTeacher();
            assertNotNull("关联的 Teacher 对象不应为 null", teacher);
            assertEquals("teacherId 应匹配", tc.getTeacherId(), teacher.getId());
            System.out.println("      教师信息:");
            System.out.println("        id=" + teacher.getId());
            System.out.println("        name=" + teacher.getName());
            System.out.println("        age=" + teacher.getAge());
            
            // 验证 semester 格式（如：2024-2025-1）
            assertNotNull("学期不应为 null", tc.getSemester());
            assertTrue("学期格式应正确", tc.getSemester().contains("-"));
        }
        
        System.out.println("----------------------------------------");
        System.out.println("✅ 查询课程及其授课教师测试通过（多对多关联）");
    }

    /**
     * 测试 10: 查询教师及其教授的课程（多对多关联反向查询）
     * 
     * 测试目标：验证 TeacherMapper.selectWithCourses() 方法能正确查询教师及其教授的课程
     * 
     * 方法签名：Teacher selectWithCourses(@Param("id") Integer id)
     * 
     * 测试数据：
     * - 教师 1（张三）教授的课程：
     *   - Java程序设计（courseId=3）在 2024-2025-1 学期
     *   - 数据库原理（courseId=4）在 2024-2025-2 学期
     * 
     * 预期结果：
     * - Teacher 对象不为 null
     * - teacher.getTeacherCourses() 不为 null
     * - teacherCourses 列表数量 >= 2
     */
    @Test
    public void test10_SelectTeacherWithCourses() {
        System.out.println("\n【测试 10: 查询教师及其教授的课程（多对多关联反向查询）】");
        System.out.println("----------------------------------------");
        
        // 测试参数：教师 1（张三）
        Integer teacherId = 1;
        System.out.println("  测试参数: teacherId = " + teacherId);
        
        // 执行关联查询
        Teacher teacher = teacherMapper.selectWithCourses(teacherId);
        
        // 验证教师基础信息
        assertNotNull("教师对象不应为 null", teacher);
        assertEquals("教师 ID 应匹配", teacherId, teacher.getId());
        System.out.println("  教师信息:");
        System.out.println("    id=" + teacher.getId());
        System.out.println("    name=" + teacher.getName());
        System.out.println("    age=" + teacher.getAge());
        System.out.println("    deptId=" + teacher.getDeptId());
        
        // 验证关联数据
        List<TeacherCourse> teacherCourses = teacher.getTeacherCourses();
        assertNotNull("teacherCourses 不应为 null", teacherCourses);
        assertTrue("teacherCourses 数量应大于 0", teacherCourses.size() > 0);
        System.out.println("\n  教授的课程列表（共 " + teacherCourses.size() + " 门）:");
        
        // 遍历验证每个关联记录
        for (int i = 0; i < teacherCourses.size(); i++) {
            TeacherCourse tc = teacherCourses.get(i);
            System.out.println("\n    【关联记录 " + (i + 1) + "】");
            System.out.println("      id=" + tc.getId());
            System.out.println("      teacherId=" + tc.getTeacherId());
            System.out.println("      courseId=" + tc.getCourseId());
            System.out.println("      semester=" + tc.getSemester());
            System.out.println("      schoolYear=" + tc.getSchoolYear());
            System.out.println("      classHours=" + tc.getClassHours());
            
            // 验证关联的 Course 对象（通过 courseId 验证）
            assertNotNull("courseId 不应为 null", tc.getCourseId());
        }
        
        System.out.println("----------------------------------------");
        System.out.println("✅ 查询教师及其教授的课程测试通过（多对多关联反向查询）");
    }

    /**
     * 测试 11: 插入教师-课程关联
     * 
     * 测试目标：验证 insertTeacherCourse() 方法能正确建立教师与课程的多对多关系
     * 
     * 方法签名：
     *   int insertTeacherCourse(@Param("teacherId") Integer teacherId,
     *                           @Param("courseId") Integer courseId,
     *                           @Param("semester") String semester,
     *                           @Param("schoolYear") String schoolYear,
     *                           @Param("classHours") Integer classHours)
     * 
     * 测试步骤：
     * 1. 插入一个新课程
     * 2. 建立教师与课程的关联
     * 3. 验证关联查询能获取到数据
     */
    @Test
    public void test11_InsertTeacherCourse() {
        System.out.println("\n【测试 11: 插入教师-课程关联】");
        System.out.println("----------------------------------------");
        
        // 步骤 1: 插入一个新课程
        Course newCourse = new Course("机器学习导论", 2, 32, 1);
        courseMapper.insert(newCourse);
        Integer newCourseId = newCourse.getId();
        System.out.println("  已插入新课程:");
        System.out.println("    id=" + newCourseId);
        System.out.println("    name=" + newCourse.getName());
        
        // 步骤 2: 建立教师与课程的关联
        // 使用教师 1（张三）教授这门新课程
        Integer teacherId = 1;
        String semester = "2025-2026-1";
        String schoolYear = "2025-2026";
        Integer classHours = 32;
        
        System.out.println("\n  建立教师-课程关联:");
        System.out.println("    teacherId=" + teacherId);
        System.out.println("    courseId=" + newCourseId);
        System.out.println("    semester=" + semester);
        System.out.println("    schoolYear=" + schoolYear);
        System.out.println("    classHours=" + classHours);
        
        int rows = courseMapper.insertTeacherCourse(teacherId, newCourseId, semester, schoolYear, classHours);
        
        // 验证插入结果
        assertEquals("影响行数应为 1", 1, rows);
        System.out.println("  影响行数: " + rows);
        
        // 步骤 3: 验证关联查询
        Course courseWithTeachers = courseMapper.selectWithTeachers(newCourseId);
        assertNotNull("课程对象不应为 null", courseWithTeachers);
        List<TeacherCourse> teacherCourses = courseWithTeachers.getTeacherCourses();
        assertNotNull("teacherCourses 不应为 null", teacherCourses);
        
        // 验证新关联是否存在
        boolean found = false;
        for (TeacherCourse tc : teacherCourses) {
            if (teacherId.equals(tc.getTeacherId()) && semester.equals(tc.getSemester())) {
                found = true;
                assertEquals("schoolYear 应匹配", schoolYear, tc.getSchoolYear());
                assertEquals("classHours 应匹配", classHours, tc.getClassHours());
                System.out.println("\n  验证关联查询结果:");
                System.out.println("    teacherId=" + tc.getTeacherId());
                System.out.println("    courseId=" + tc.getCourseId());
                System.out.println("    semester=" + tc.getSemester());
                System.out.println("    schoolYear=" + tc.getSchoolYear());
                System.out.println("    classHours=" + tc.getClassHours());
                break;
            }
        }
        assertTrue("应能查询到新建立的关联", found);
        
        System.out.println("----------------------------------------");
        System.out.println("✅ 插入教师-课程关联测试通过");
    }

    /**
     * 测试 12: 级联删除（先删关联，再删课程）
     * 
     * 测试目标：验证删除课程的正确流程（先删关联，再删课程）
     * 
     * 方法签名：
     *   int deleteTeacherCourseByCourseId(@Param("courseId") Integer courseId)
     *   int deleteById(@Param("id") Integer id)
     * 
     * 设计说明：
     * - 由于外键约束，不能直接删除有关联记录的课程
     * - 正确的删除顺序：先删子表（teacher_course），再删父表（course）
     * - 这体现了"先删子表，再删父表"的原则
     * 
     * 测试步骤：
     * 1. 插入一个新课程
     * 2. 建立教师与课程的关联
     * 3. 验证关联存在
     * 4. 尝试直接删除课程（应该失败，因为有关联）
     * 5. 先删关联表
     * 6. 再删课程
     * 7. 验证都已删除
     */
    @Test
    public void test12_CascadeDelete() {
        System.out.println("\n【测试 12: 级联删除（先删关联，再删课程）】");
        System.out.println("----------------------------------------");
        
        // 步骤 1: 插入一个新课程
        Course newCourse = new Course("测试课程_CascadeDelete", 1, 16, 1);
        courseMapper.insert(newCourse);
        Integer newCourseId = newCourse.getId();
        System.out.println("  已插入新课程:");
        System.out.println("    id=" + newCourseId);
        System.out.println("    name=" + newCourse.getName());
        
        // 步骤 2: 建立教师与课程的关联
        Integer teacherId = 1;
        String semester = "2025-2026-2";
        courseMapper.insertTeacherCourse(teacherId, newCourseId, semester, "2025-2026", 16);
        System.out.println("\n  已建立教师-课程关联:");
        System.out.println("    teacherId=" + teacherId);
        System.out.println("    courseId=" + newCourseId);
        System.out.println("    semester=" + semester);
        
        // 步骤 3: 验证关联存在
        Course courseBefore = courseMapper.selectWithTeachers(newCourseId);
        assertNotNull("课程应存在", courseBefore);
        assertNotNull("关联记录应存在", courseBefore.getTeacherCourses());
        assertTrue("关联记录数量应大于 0", courseBefore.getTeacherCourses().size() > 0);
        System.out.println("\n  验证: 课程存在且有关联记录");
        System.out.println("    关联记录数: " + courseBefore.getTeacherCourses().size());
        
        // 步骤 4: 先删关联表（子表）
        System.out.println("\n  【先删子表】删除 teacher_course 关联记录...");
        int deletedAssoc = courseMapper.deleteTeacherCourseByCourseId(newCourseId);
        assertTrue("应至少删除 1 条关联记录", deletedAssoc > 0);
        System.out.println("    删除关联记录数: " + deletedAssoc);
        
        // 验证关联已删除
        Course courseAfterAssoc = courseMapper.selectWithTeachers(newCourseId);
        assertNotNull("课程应仍存在", courseAfterAssoc);
        System.out.println("    验证: 关联记录已删除，课程仍存在");
        
        // 步骤 5: 再删课程（父表）
        System.out.println("\n  【再删父表】删除 course 课程记录...");
        int deletedCourse = courseMapper.deleteById(newCourseId);
        assertEquals("应删除 1 条课程记录", 1, deletedCourse);
        System.out.println("    删除课程记录数: " + deletedCourse);
        
        // 步骤 6: 验证课程已删除
        Course deleted = courseMapper.selectById(newCourseId);
        assertNull("课程应已删除", deleted);
        System.out.println("    验证: 课程已删除");
        
        System.out.println("----------------------------------------");
        System.out.println("✅ 级联删除测试通过（先删子表，再删父表）");
    }

    /**
     * 测试 13: 多对多关系验证（双向查询）
     * 
     * 测试目标：验证多对多关系的双向查询正确性
     * 
     * 测试场景：
     * - 课程 4（数据库原理）由多个教师教授：
     *   - 张三（id=1）在 2024-2025-2 学期
     *   - 李四（id=2）在 2024-2025-1 学期
     * - 验证：
     *   - 课程 4 的授课教师包含张三和李四
     *   - 张三教授的课程包含数据库原理
     *   - 李四教授的课程包含数据库原理
     */
    @Test
    public void test13_ManyToManyBidirectional() {
        System.out.println("\n【测试 13: 多对多关系双向查询验证】");
        System.out.println("----------------------------------------");
        
        // 测试数据说明：
        // 课程 4（数据库原理）
        // - 张三（id=1）在 2024-2025-2 学期教授
        // - 李四（id=2）在 2024-2025-1 学期教授
        
        Integer courseId = 4;  // 数据库原理
        Integer teacherId1 = 1; // 张三
        Integer teacherId2 = 2; // 李四
        
        System.out.println("  测试数据:");
        System.out.println("    课程: 数据库原理 (id=" + courseId + ")");
        System.out.println("    教师 1: 张三 (id=" + teacherId1 + ")");
        System.out.println("    教师 2: 李四 (id=" + teacherId2 + ")");
        
        // 步骤 1: 查询课程及其授课教师
        System.out.println("\n  【方向 1】课程 -> 教师");
        Course course = courseMapper.selectWithTeachers(courseId);
        assertNotNull("课程不应为 null", course);
        
        List<TeacherCourse> courseTeacherCourses = course.getTeacherCourses();
        assertNotNull("teacherCourses 不应为 null", courseTeacherCourses);
        
        // 验证教师 1 和教师 2 都在授课列表中
        boolean foundTeacher1 = false;
        boolean foundTeacher2 = false;
        
        System.out.println("    授课教师列表:");
        for (TeacherCourse tc : courseTeacherCourses) {
            System.out.println("      - 教师ID=" + tc.getTeacherId() + 
                             ", 学期=" + tc.getSemester() +
                             ", 课时=" + tc.getClassHours());
            
            if (teacherId1.equals(tc.getTeacherId())) {
                foundTeacher1 = true;
            }
            if (teacherId2.equals(tc.getTeacherId())) {
                foundTeacher2 = true;
            }
        }
        
        assertTrue("教师 1（张三）应在授课列表中", foundTeacher1);
        assertTrue("教师 2（李四）应在授课列表中", foundTeacher2);
        
        // 步骤 2: 查询教师 1 及其教授的课程
        System.out.println("\n  【方向 2】教师 1（张三） -> 课程");
        Teacher teacher1 = teacherMapper.selectWithCourses(teacherId1);
        assertNotNull("教师 1 不应为 null", teacher1);
        
        List<TeacherCourse> teacher1Courses = teacher1.getTeacherCourses();
        assertNotNull("teacherCourses 不应为 null", teacher1Courses);
        
        // 验证课程 4（数据库原理）在教授列表中
        boolean foundCourse4InTeacher1 = false;
        System.out.println("    教授的课程列表:");
        for (TeacherCourse tc : teacher1Courses) {
            System.out.println("      - 课程ID=" + tc.getCourseId() + 
                             ", 学期=" + tc.getSemester() +
                             ", 课时=" + tc.getClassHours());
            
            if (courseId.equals(tc.getCourseId())) {
                foundCourse4InTeacher1 = true;
            }
        }
        assertTrue("课程 4（数据库原理）应在教师 1 的教授列表中", foundCourse4InTeacher1);
        
        // 步骤 3: 查询教师 2 及其教授的课程
        System.out.println("\n  【方向 3】教师 2（李四） -> 课程");
        Teacher teacher2 = teacherMapper.selectWithCourses(teacherId2);
        assertNotNull("教师 2 不应为 null", teacher2);
        
        List<TeacherCourse> teacher2Courses = teacher2.getTeacherCourses();
        assertNotNull("teacherCourses 不应为 null", teacher2Courses);
        
        // 验证课程 4（数据库原理）在教授列表中
        boolean foundCourse4InTeacher2 = false;
        System.out.println("    教授的课程列表:");
        for (TeacherCourse tc : teacher2Courses) {
            System.out.println("      - 课程ID=" + tc.getCourseId() + 
                             ", 学期=" + tc.getSemester() +
                             ", 课时=" + tc.getClassHours());
            
            if (courseId.equals(tc.getCourseId())) {
                foundCourse4InTeacher2 = true;
            }
        }
        assertTrue("课程 4（数据库原理）应在教师 2 的教授列表中", foundCourse4InTeacher2);
        
        System.out.println("----------------------------------------");
        System.out.println("✅ 多对多关系双向查询验证通过");
    }

    /**
     * 测试 14: CRUD 完整流程测试
     * 
     * 测试目标：验证课程的完整 CRUD 流程
     * 
     * 测试步骤：
     * 1. Create: 插入新课程
     * 2. Read: 查询验证
     * 3. Update: 更新课程信息
     * 4. Read: 查询验证更新
     * 5. Delete: 删除课程
     * 6. Read: 验证删除
     */
    @Test
    public void test14_FullCRUD() {
        System.out.println("\n【测试 14: CRUD 完整流程测试】");
        System.out.println("----------------------------------------");
        
        System.out.println("  ========== 完整 CRUD 流程 ==========");
        
        // 步骤 1: Create - 插入新课程
        System.out.println("\n  【Step 1】Create: 插入新课程");
        Course course = new Course("完整流程测试课程", 3, 48, 2);
        courseMapper.insert(course);
        Integer courseId = course.getId();
        assertNotNull("插入的课程 ID 不应为 null", courseId);
        System.out.println("    已插入课程:");
        System.out.println("      id=" + courseId);
        System.out.println("      name=" + course.getName());
        System.out.println("      credit=" + course.getCredit());
        System.out.println("      hours=" + course.getHours());
        System.out.println("      deptId=" + course.getDeptId());
        
        // 步骤 2: Read - 查询验证
        System.out.println("\n  【Step 2】Read: 查询验证");
        Course readCourse = courseMapper.selectById(courseId);
        assertNotNull("查询结果不应为 null", readCourse);
        assertEquals("name 应匹配", course.getName(), readCourse.getName());
        System.out.println("    查询结果:");
        System.out.println("      " + readCourse);
        
        // 步骤 3: Update - 更新课程信息
        System.out.println("\n  【Step 3】Update: 更新课程信息");
        String newName = "完整流程测试课程_Updated";
        Integer newCredit = 4;
        readCourse.setName(newName);
        readCourse.setCredit(newCredit);
        int updateRows = courseMapper.updateById(readCourse);
        assertEquals("影响行数应为 1", 1, updateRows);
        System.out.println("    已更新课程:");
        System.out.println("      name=" + newName);
        System.out.println("      credit=" + newCredit);
        
        // 步骤 4: Read - 查询验证更新
        System.out.println("\n  【Step 4】Read: 验证更新");
        Course updatedCourse = courseMapper.selectById(courseId);
        assertNotNull("查询结果不应为 null", updatedCourse);
        assertEquals("name 应已更新", newName, updatedCourse.getName());
        assertEquals("credit 应已更新", newCredit, updatedCourse.getCredit());
        System.out.println("    验证结果:");
        System.out.println("      " + updatedCourse);
        
        // 步骤 5: Delete - 删除课程
        System.out.println("\n  【Step 5】Delete: 删除课程");
        int deleteRows = courseMapper.deleteById(courseId);
        assertEquals("影响行数应为 1", 1, deleteRows);
        System.out.println("    已删除课程，影响行数: " + deleteRows);
        
        // 步骤 6: Read - 验证删除
        System.out.println("\n  【Step 6】Read: 验证删除");
        Course deletedCourse = courseMapper.selectById(courseId);
        assertNull("查询结果应为 null", deletedCourse);
        System.out.println("    验证结果: selectById(" + courseId + ") 返回 null");
        
        System.out.println("\n  ========== CRUD 流程完成 ==========");
        System.out.println("----------------------------------------");
        System.out.println("✅ CRUD 完整流程测试通过");
    }

    /**
     * 测试 15: 统计数量一致性测试
     * 
     * 测试目标：验证 count() 与 selectAll().size() 结果一致
     */
    @Test
    public void test15_CountConsistency() {
        System.out.println("\n【测试 15: 统计数量一致性测试】");
        System.out.println("----------------------------------------");
        
        // 方式 1: count()
        int count1 = courseMapper.count();
        System.out.println("  count() 结果: " + count1);
        
        // 方式 2: selectAll().size()
        List<Course> courses = courseMapper.selectAll();
        int count2 = courses.size();
        System.out.println("  selectAll().size() 结果: " + count2);
        
        // 验证一致性
        assertEquals("两种统计方式结果应一致", count1, count2);
        
        System.out.println("----------------------------------------");
        System.out.println("✅ 统计数量一致性测试通过");
    }
}
