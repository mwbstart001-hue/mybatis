package com.example;

import com.example.entity.Course;
import com.example.entity.Teacher;
import com.example.entity.TeacherCourse;
import com.example.entity.Department;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * 纯 Java 模拟测试类
 * 
 * 【重要】不需要数据库连接，直接测试 Java 代码逻辑
 * 
 * 测试内容：
 * 1. 实体类构造函数
 * 2. Getter/Setter 方法
 * 3. toString 方法
 * 4. 集合操作（模拟数据库查询结果）
 * 5. 模拟多对多关联
 * 6. 模拟 CRUD 操作
 * 
 * 通过条件：
 * - 所有 Assert.* 断言全部通过
 * - 控制台显示 "✅ 全部通过"
 * 
 * 运行方式：
 * mvn test -Dtest=TestMockJava
 */
public class TestMockJava {

    // ========================================================================
    // 模拟数据库数据（与真实数据库一致）
    // ========================================================================
    
    // 模拟 department 表
    private static Map<Integer, Department> mockDepartments = new HashMap<>();
    
    // 模拟 teacher 表
    private static Map<Integer, Teacher> mockTeachers = new HashMap<>();
    
    // 模拟 course 表
    private static Map<Integer, Course> mockCourses = new HashMap<>();
    
    // 模拟 teacher_course 关联表
    private static List<TeacherCourse> mockTeacherCourses = new ArrayList<>();
    
    // 自增 ID 计数器
    private static int nextTeacherId = 8;
    private static int nextCourseId = 9;
    private static int nextTeacherCourseId = 16;

    // ========================================================================
    // 初始化模拟数据（@BeforeClass 效果）
    // ========================================================================
    
    static {
        initMockData();
    }
    
    /**
     * 初始化模拟数据
     * 与 src/main/resources/sql/schema.sql 中的测试数据一致
     */
    private static void initMockData() {
        System.out.println("\n========================================");
        System.out.println("  初始化模拟数据...");
        System.out.println("========================================");
        
        // ========== 部门数据 ==========
        mockDepartments.put(1, new Department(1, "计算机学院", "A楼", null));
        mockDepartments.put(2, new Department(2, "数学学院", "B楼", null));
        mockDepartments.put(3, new Department(3, "外语学院", "C楼", null));
        System.out.println("  ✓ 部门数据：" + mockDepartments.size() + " 条");
        
        // ========== 教师数据 ==========
        mockTeachers.put(1, new Teacher(1, "张三", 35, 1));
        mockTeachers.put(2, new Teacher(2, "李四", 42, 1));
        mockTeachers.put(3, new Teacher(3, "王五", 28, 1));
        mockTeachers.put(4, new Teacher(4, "赵六", 38, 2));
        mockTeachers.put(5, new Teacher(5, "钱七", 45, 2));
        mockTeachers.put(6, new Teacher(6, "孙八", 32, 3));
        mockTeachers.put(7, new Teacher(7, "周九", 50, 3));
        System.out.println("  ✓ 教师数据：" + mockTeachers.size() + " 条");
        
        // ========== 课程数据 ==========
        mockCourses.put(1, new Course(1, "高等数学", 4, 64, 2));
        mockCourses.put(2, new Course(2, "线性代数", 3, 48, 2));
        mockCourses.put(3, new Course(3, "Java程序设计", 4, 64, 1));
        mockCourses.put(4, new Course(4, "数据库原理", 3, 48, 1));
        mockCourses.put(5, new Course(5, "计算机网络", 3, 48, 1));
        mockCourses.put(6, new Course(6, "大学英语", 4, 64, 3));
        mockCourses.put(7, new Course(7, "英语口语", 2, 32, 3));
        mockCourses.put(8, new Course(8, "数据结构", 3, 48, 1));
        System.out.println("  ✓ 课程数据：" + mockCourses.size() + " 条");
        
        // ========== 关联数据 ==========
        // 张三(id=1)：Java程序设计(id=3, 2024-2025-1)、数据库原理(id=4, 2024-2025-2)
        addTeacherCourse(1, 3, "2024-2025-1", "2024-2025", 64);
        addTeacherCourse(1, 4, "2024-2025-2", "2024-2025", 48);
        
        // 李四(id=2)：数据库原理(id=4, 2024-2025-1)、计算机网络(id=5, 2024-2025-2)
        addTeacherCourse(2, 4, "2024-2025-1", "2024-2025", 48);
        addTeacherCourse(2, 5, "2024-2025-2", "2024-2025", 48);
        
        // 王五(id=3)：数据结构(id=8, 2024-2025-1)、Java程序设计(id=3, 2024-2025-2)
        addTeacherCourse(3, 8, "2024-2025-1", "2024-2025", 48);
        addTeacherCourse(3, 3, "2024-2025-2", "2024-2025", 64);
        
        // 赵六(id=4)：高等数学(id=1, 2024-2025-1)、线性代数(id=2, 2024-2025-2)
        addTeacherCourse(4, 1, "2024-2025-1", "2024-2025", 64);
        addTeacherCourse(4, 2, "2024-2025-2", "2024-2025", 48);
        
        // 钱七(id=5)：高等数学(id=1, 2024-2025-2)
        addTeacherCourse(5, 1, "2024-2025-2", "2024-2025", 64);
        
        // 孙八(id=6)：大学英语(id=6, 2024-2025-1)
        addTeacherCourse(6, 6, "2024-2025-1", "2024-2025", 64);
        
        // 周九(id=7)：大学英语(id=6, 2024-2025-2)、英语口语(id=7, 2024-2025-1)
        addTeacherCourse(7, 6, "2024-2025-2", "2024-2025", 64);
        addTeacherCourse(7, 7, "2024-2025-1", "2024-2025", 32);
        
        System.out.println("  ✓ 关联数据：" + mockTeacherCourses.size() + " 条");
        System.out.println("========================================");
    }
    
    private static void addTeacherCourse(Integer teacherId, Integer courseId, 
                                          String semester, String schoolYear, Integer classHours) {
        TeacherCourse tc = new TeacherCourse(teacherId, courseId, semester, schoolYear, classHours);
        tc.setTeacher(mockTeachers.get(teacherId));
        tc.setCourse(mockCourses.get(courseId));
        mockTeacherCourses.add(tc);
    }

    // ========================================================================
    // 测试 1: 教师实体类测试
    // 真实数据：
    //   输入参数：teacherId = 1
    //   模拟数据：id=1, name='张三', age=35, deptId=1
    //   通过条件：
    //     assertEquals(1, teacher.getId().intValue())
    //     assertEquals("张三", teacher.getName())
    //     assertEquals(35, teacher.getAge().intValue())
    //     assertEquals(1, teacher.getDeptId().intValue())
    // ========================================================================
    @Test
    public void test01_TeacherEntity() {
        System.out.println("\n========================================");
        System.out.println("  测试 1: 教师实体类测试");
        System.out.println("========================================");
        
        // ========== 输入参数 ==========
        Integer teacherId = 1;
        System.out.println("\n【输入参数】");
        System.out.println("  teacherId = " + teacherId);
        
        // ========== 模拟查询（从 Map 获取） ==========
        System.out.println("\n【模拟查询】");
        Teacher teacher = mockTeachers.get(teacherId);
        
        // ========== 真实数据输出 ==========
        System.out.println("\n【真实数据输出】");
        System.out.println("  id     = " + teacher.getId());
        System.out.println("  name   = " + teacher.getName());
        System.out.println("  age    = " + teacher.getAge());
        System.out.println("  deptId = " + teacher.getDeptId());
        System.out.println("  toString = " + teacher);
        
        // ========== 通过条件（断言验证） ==========
        System.out.println("\n【通过条件（断言验证）】");
        
        // 断言 1: teacher 不应为 null
        System.out.println("  断言 1: assertNotNull(teacher)");
        assertNotNull("teacher 不应为 null", teacher);
        System.out.println("    ✓ 通过");
        
        // 断言 2: id 应为 1
        System.out.println("  断言 2: assertEquals(1, teacher.getId())");
        assertEquals(Integer.valueOf(1), teacher.getId());
        System.out.println("    ✓ 通过");
        
        // 断言 3: name 应为 "张三"
        System.out.println("  断言 3: assertEquals(\"张三\", teacher.getName())");
        assertEquals("张三", teacher.getName());
        System.out.println("    ✓ 通过");
        
        // 断言 4: age 应为 35
        System.out.println("  断言 4: assertEquals(35, teacher.getAge())");
        assertEquals(Integer.valueOf(35), teacher.getAge());
        System.out.println("    ✓ 通过");
        
        // 断言 5: deptId 应为 1
        System.out.println("  断言 5: assertEquals(1, teacher.getDeptId())");
        assertEquals(Integer.valueOf(1), teacher.getDeptId());
        System.out.println("    ✓ 通过");
        
        System.out.println("\n========================================");
        System.out.println("  ✅ 测试 1 全部通过");
        System.out.println("========================================");
    }

    // ========================================================================
    // 测试 2: 课程实体类测试
    // 真实数据：
    //   输入参数：courseId = 3
    //   模拟数据：id=3, name='Java程序设计', credit=4, hours=64, deptId=1
    // ========================================================================
    @Test
    public void test02_CourseEntity() {
        System.out.println("\n========================================");
        System.out.println("  测试 2: 课程实体类测试");
        System.out.println("========================================");
        
        // ========== 输入参数 ==========
        Integer courseId = 3;
        System.out.println("\n【输入参数】");
        System.out.println("  courseId = " + courseId);
        
        // ========== 模拟查询 ==========
        Course course = mockCourses.get(courseId);
        
        // ========== 真实数据输出 ==========
        System.out.println("\n【真实数据输出】");
        System.out.println("  id     = " + course.getId());
        System.out.println("  name   = " + course.getName());
        System.out.println("  credit = " + course.getCredit());
        System.out.println("  hours  = " + course.getHours());
        System.out.println("  deptId = " + course.getDeptId());
        System.out.println("  toString = " + course);
        
        // ========== 通过条件（断言验证） ==========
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
    // 测试 3: 统计数量测试
    // 真实数据：
    //   教师数量 = 7
    //   课程数量 = 8
    //   关联数量 = 15
    // ========================================================================
    @Test
    public void test03_CountTest() {
        System.out.println("\n========================================");
        System.out.println("  测试 3: 统计数量测试");
        System.out.println("========================================");
        
        // ========== 模拟统计 ==========
        int teacherCount = mockTeachers.size();
        int courseCount = mockCourses.size();
        int relationCount = mockTeacherCourses.size();
        
        // ========== 真实数据输出 ==========
        System.out.println("\n【真实数据输出】");
        System.out.println("  教师数量 = " + teacherCount);
        System.out.println("  课程数量 = " + courseCount);
        System.out.println("  关联数量 = " + relationCount);
        
        // ========== 通过条件（断言验证） ==========
        System.out.println("\n【通过条件（断言验证）】");
        
        assertEquals("教师数量应为 7", 7, teacherCount);
        System.out.println("  ✓ assertEquals(7, teacherCount)");
        
        assertEquals("课程数量应为 8", 8, courseCount);
        System.out.println("  ✓ assertEquals(8, courseCount)");
        
        assertEquals("关联数量应为 12", 12, relationCount);
        System.out.println("  ✓ assertEquals(12, relationCount)");
        
        System.out.println("\n========================================");
        System.out.println("  ✅ 测试 3 全部通过");
        System.out.println("========================================");
    }

    // ========================================================================
    // 测试 4: 按部门查询课程
    // 真实数据：
    //   输入参数：deptId = 1（计算机学院）
    //   模拟数据：4 门课程
    //     - id=3, name='Java程序设计'
    //     - id=4, name='数据库原理'
    //     - id=5, name='计算机网络'
    //     - id=8, name='数据结构'
    // ========================================================================
    @Test
    public void test04_SelectByDeptId() {
        System.out.println("\n========================================");
        System.out.println("  测试 4: 按部门查询课程");
        System.out.println("========================================");
        
        // ========== 输入参数 ==========
        Integer deptId = 1;
        System.out.println("\n【输入参数】");
        System.out.println("  deptId = " + deptId + "（计算机学院）");
        
        // ========== 模拟查询（遍历 Map 筛选） ==========
        System.out.println("\n【模拟查询】");
        List<Course> deptCourses = new ArrayList<>();
        for (Course c : mockCourses.values()) {
            if (deptId.equals(c.getDeptId())) {
                deptCourses.add(c);
            }
        }
        
        // ========== 真实数据输出 ==========
        System.out.println("\n【真实数据输出】");
        System.out.println("  课程数量 = " + deptCourses.size());
        for (Course c : deptCourses) {
            System.out.println("    id=" + c.getId() + ", name=" + c.getName() + ", deptId=" + c.getDeptId());
        }
        
        // ========== 通过条件（断言验证） ==========
        System.out.println("\n【通过条件（断言验证）】");
        
        assertNotNull("课程列表不应为 null", deptCourses);
        System.out.println("  ✓ assertNotNull(deptCourses)");
        
        assertEquals("课程数量应为 4", 4, deptCourses.size());
        System.out.println("  ✓ assertEquals(4, deptCourses.size())");
        
        // 验证每门课程的 deptId 都是 1
        for (int i = 0; i < deptCourses.size(); i++) {
            Course c = deptCourses.get(i);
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
    //   模拟数据：
    //     - 课程：id=4, name='数据库原理'
    //     - 授课教师：
    //       1. teacher_id=1（张三）, semester='2024-2025-2'
    //       2. teacher_id=2（李四）, semester='2024-2025-1'
    // ========================================================================
    @Test
    public void test05_ManyToManyRelation() {
        System.out.println("\n========================================");
        System.out.println("  测试 5: 多对多关联查询");
        System.out.println("========================================");
        
        // ========== 输入参数 ==========
        Integer courseId = 4;
        System.out.println("\n【输入参数】");
        System.out.println("  courseId = " + courseId + "（数据库原理）");
        
        // ========== 模拟查询 ==========
        System.out.println("\n【模拟查询】");
        Course course = mockCourses.get(courseId);
        
        // 查找该课程的关联教师
        List<TeacherCourse> relations = new ArrayList<>();
        for (TeacherCourse tc : mockTeacherCourses) {
            if (courseId.equals(tc.getCourseId())) {
                relations.add(tc);
            }
        }
        
        // ========== 真实数据输出 ==========
        System.out.println("\n【真实数据输出】");
        System.out.println("  课程信息：");
        System.out.println("    id   = " + course.getId());
        System.out.println("    name = " + course.getName());
        
        System.out.println("\n  授课教师数量：" + relations.size());
        
        for (int i = 0; i < relations.size(); i++) {
            TeacherCourse tc = relations.get(i);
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
        
        // ========== 通过条件（断言验证） ==========
        System.out.println("\n【通过条件（断言验证）】");
        
        assertNotNull("course 不应为 null", course);
        System.out.println("  ✓ assertNotNull(course)");
        
        assertEquals("课程名称应为 '数据库原理'", "数据库原理", course.getName());
        System.out.println("  ✓ assertEquals(\"数据库原理\", course.getName())");
        
        assertNotNull("relations 不应为 null", relations);
        System.out.println("  ✓ assertNotNull(relations)");
        
        assertTrue("relations 数量应 >= 2", relations.size() >= 2);
        System.out.println("  ✓ relations.size() = " + relations.size());
        
        // 验证包含张三（id=1）和李四（id=2）
        boolean foundZhangSan = false;
        boolean foundLiSi = false;
        
        for (TeacherCourse tc : relations) {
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
    // 测试 6: 模拟插入课程
    // 真实数据：
    //   输入参数：
    //     - name = "机器学习"
    //     - credit = 3
    //     - hours = 48
    //     - deptId = 1
    //   预期输出：
    //     - 影响行数 = 1
    //     - 主键自动回填（id = 9）
    //     - 课程数量 = 9
    // ========================================================================
    @Test
    public void test06_InsertCourse() {
        System.out.println("\n========================================");
        System.out.println("  测试 6: 模拟插入课程");
        System.out.println("========================================");
        
        // ========== 插入前统计 ==========
        int beforeCount = mockCourses.size();
        System.out.println("\n【插入前】");
        System.out.println("  课程数量 = " + beforeCount);
        
        // ========== 输入参数 ==========
        String name = "机器学习";
        Integer credit = 3;
        Integer hours = 48;
        Integer deptId = 1;
        
        System.out.println("\n【输入参数】");
        System.out.println("  name   = " + name);
        System.out.println("  credit = " + credit);
        System.out.println("  hours  = " + hours);
        System.out.println("  deptId = " + deptId);
        
        // ========== 模拟插入（useGeneratedKeys 效果） ==========
        System.out.println("\n【模拟插入】");
        Course newCourse = new Course(name, credit, hours, deptId);
        System.out.println("  插入前 id = " + newCourse.getId());
        
        // 模拟 useGeneratedKeys：自动生成主键
        Integer newId = nextCourseId++;
        newCourse.setId(newId);  // 模拟主键回填
        
        // 插入到 Map
        mockCourses.put(newId, newCourse);
        int rows = 1;  // 影响行数
        
        System.out.println("  影响行数 = " + rows);
        System.out.println("  插入后 id = " + newCourse.getId());
        
        // ========== 插入后统计 ==========
        int afterCount = mockCourses.size();
        System.out.println("\n【插入后】");
        System.out.println("  课程数量 = " + afterCount);
        
        // ========== 真实数据输出 ==========
        Course inserted = mockCourses.get(newId);
        System.out.println("\n【真实数据输出】");
        System.out.println("  插入的课程：");
        System.out.println("    id   = " + inserted.getId());
        System.out.println("    name = " + inserted.getName());
        System.out.println("    credit = " + inserted.getCredit());
        System.out.println("    hours = " + inserted.getHours());
        System.out.println("    deptId = " + inserted.getDeptId());
        
        // ========== 通过条件（断言验证） ==========
        System.out.println("\n【通过条件（断言验证）】");
        
        assertEquals("影响行数应为 1", 1, rows);
        System.out.println("  ✓ assertEquals(1, rows)");
        
        assertNotNull("主键应已回填", newCourse.getId());
        System.out.println("  ✓ assertNotNull(newCourse.getId())");
        
        assertEquals("数量应增加 1", beforeCount + 1, afterCount);
        System.out.println("  ✓ assertEquals(" + (beforeCount + 1) + ", " + afterCount + ")");
        
        assertNotNull("应能查询到新插入的课程", inserted);
        System.out.println("  ✓ 能查询到新插入的课程");
        
        assertEquals("name 应匹配", name, inserted.getName());
        System.out.println("  ✓ assertEquals(\"" + name + "\", inserted.getName())");
        
        // 清理（恢复数据）
        mockCourses.remove(newId);
        nextCourseId--;
        
        System.out.println("\n========================================");
        System.out.println("  ✅ 测试 6 全部通过");
        System.out.println("========================================");
    }

    // ========================================================================
    // 测试 7: 模拟完整 CRUD 流程
    // 步骤：
    //   1. Create - 插入课程 "测试CRUD"
    //   2. Read - 查询验证
    //   3. Update - 更新为 "测试CRUD_Updated"
    //   4. Read - 验证更新
    //   5. Delete - 删除课程
    //   6. Read - 验证删除（返回 null）
    // ========================================================================
    @Test
    public void test07_FullCRUD() {
        System.out.println("\n========================================");
        System.out.println("  测试 7: 模拟完整 CRUD 流程");
        System.out.println("========================================");
        
        Integer courseId = null;
        
        try {
            // ========== Step 1: Create ==========
            System.out.println("\n【Step 1】Create - 插入新课程");
            Course course = new Course("测试CRUD", 2, 32, 1);
            
            // 模拟 useGeneratedKeys
            courseId = nextCourseId++;
            course.setId(courseId);
            mockCourses.put(courseId, course);
            
            System.out.println("  插入影响行数 = 1");
            System.out.println("  自动生成 id = " + courseId);
            
            assertNotNull("主键应已回填", courseId);
            System.out.println("  ✓ Create 通过");
            
            // ========== Step 2: Read ==========
            System.out.println("\n【Step 2】Read - 查询验证");
            Course readCourse = mockCourses.get(courseId);
            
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
            
            // 模拟更新
            mockCourses.put(courseId, readCourse);
            int updateRows = 1;
            
            System.out.println("  更新影响行数 = " + updateRows);
            
            assertEquals("更新影响行数应为 1", 1, updateRows);
            System.out.println("  ✓ Update 通过");
            
            // ========== Step 4: Read - 验证更新 ==========
            System.out.println("\n【Step 4】Read - 验证更新");
            Course updatedCourse = mockCourses.get(courseId);
            
            System.out.println("  查询到课程：");
            System.out.println("    name   = " + updatedCourse.getName());
            System.out.println("    credit = " + updatedCourse.getCredit());
            
            assertEquals("name 应为 '测试CRUD_Updated'", "测试CRUD_Updated", updatedCourse.getName());
            assertEquals("credit 应为 3", Integer.valueOf(3), updatedCourse.getCredit());
            System.out.println("  ✓ 验证更新通过");
            
            // ========== Step 5: Delete ==========
            System.out.println("\n【Step 5】Delete - 删除课程");
            Course removed = mockCourses.remove(courseId);
            int deleteRows = (removed != null) ? 1 : 0;
            
            System.out.println("  删除影响行数 = " + deleteRows);
            
            assertEquals("删除影响行数应为 1", 1, deleteRows);
            System.out.println("  ✓ Delete 通过");
            
            // ========== Step 6: Read - 验证删除 ==========
            System.out.println("\n【Step 6】Read - 验证删除");
            Course deletedCourse = mockCourses.get(courseId);
            
            System.out.println("  查询结果 = " + deletedCourse);
            
            assertNull("查询结果应为 null", deletedCourse);
            System.out.println("  ✓ 验证删除通过");
            
            System.out.println("\n========================================");
            System.out.println("  ✅ 测试 7 全部通过");
            System.out.println("========================================");
            
        } catch (Exception e) {
            // 清理
            if (courseId != null) {
                mockCourses.remove(courseId);
                nextCourseId--;
            }
            throw e;
        }
    }

    // ========================================================================
    // 测试 8: 教师教授课程查询
    // 真实数据：
    //   输入参数：teacherId = 1（张三）
    //   模拟数据：
    //     - 教师：id=1, name='张三'
    //     - 教授的课程：
    //       1. course_id=3（Java程序设计）, semester='2024-2025-1'
    //       2. course_id=4（数据库原理）, semester='2024-2025-2'
    // ========================================================================
    @Test
    public void test08_TeacherCourses() {
        System.out.println("\n========================================");
        System.out.println("  测试 8: 教师教授课程查询");
        System.out.println("========================================");
        
        // ========== 输入参数 ==========
        Integer teacherId = 1;
        System.out.println("\n【输入参数】");
        System.out.println("  teacherId = " + teacherId + "（张三）");
        
        // ========== 模拟查询 ==========
        Teacher teacher = mockTeachers.get(teacherId);
        
        // 查找该教师教授的课程
        List<TeacherCourse> teacherCourses = new ArrayList<>();
        for (TeacherCourse tc : mockTeacherCourses) {
            if (teacherId.equals(tc.getTeacherId())) {
                teacherCourses.add(tc);
            }
        }
        
        // ========== 真实数据输出 ==========
        System.out.println("\n【真实数据输出】");
        System.out.println("  教师信息：");
        System.out.println("    id   = " + teacher.getId());
        System.out.println("    name = " + teacher.getName());
        System.out.println("    age  = " + teacher.getAge());
        
        System.out.println("\n  教授的课程数量：" + teacherCourses.size());
        
        for (int i = 0; i < teacherCourses.size(); i++) {
            TeacherCourse tc = teacherCourses.get(i);
            Course course = tc.getCourse();
            System.out.println("\n    【课程 " + (i+1) + "】");
            System.out.println("      courseId    = " + tc.getCourseId());
            System.out.println("      semester    = " + tc.getSemester());
            System.out.println("      classHours  = " + tc.getClassHours());
            if (course != null) {
                System.out.println("      课程名称    = " + course.getName());
            }
        }
        
        // ========== 通过条件（断言验证） ==========
        System.out.println("\n【通过条件（断言验证）】");
        
        assertNotNull("teacher 不应为 null", teacher);
        System.out.println("  ✓ assertNotNull(teacher)");
        
        assertEquals("教师姓名应为 '张三'", "张三", teacher.getName());
        System.out.println("  ✓ assertEquals(\"张三\", teacher.getName())");
        
        assertNotNull("teacherCourses 不应为 null", teacherCourses);
        System.out.println("  ✓ assertNotNull(teacherCourses)");
        
        assertEquals("teacherCourses 数量应为 2", 2, teacherCourses.size());
        System.out.println("  ✓ assertEquals(2, teacherCourses.size())");
        
        // 验证包含 Java程序设计（id=3）和数据库原理（id=4）
        boolean foundJava = false;
        boolean foundDatabase = false;
        
        for (TeacherCourse tc : teacherCourses) {
            if (tc.getCourseId() == 3) {
                foundJava = true;
                System.out.println("  ✓ 找到 Java程序设计（courseId=3）");
            }
            if (tc.getCourseId() == 4) {
                foundDatabase = true;
                System.out.println("  ✓ 找到数据库原理（courseId=4）");
            }
        }
        
        assertTrue("应包含 Java程序设计", foundJava);
        assertTrue("应包含数据库原理", foundDatabase);
        
        System.out.println("\n========================================");
        System.out.println("  ✅ 测试 8 全部通过");
        System.out.println("========================================");
    }

    // ========================================================================
    // 测试 9: Getter/Setter 方法测试
    // 测试实体类的 Getter 和 Setter 方法是否正常工作
    // ========================================================================
    @Test
    public void test09_GetterSetter() {
        System.out.println("\n========================================");
        System.out.println("  测试 9: Getter/Setter 方法测试");
        System.out.println("========================================");
        
        // ========== 测试 Teacher ==========
        System.out.println("\n【测试 Teacher】");
        Teacher teacher = new Teacher();
        teacher.setId(999);
        teacher.setName("测试教师");
        teacher.setAge(25);
        teacher.setDeptId(2);
        
        assertEquals(Integer.valueOf(999), teacher.getId());
        assertEquals("测试教师", teacher.getName());
        assertEquals(Integer.valueOf(25), teacher.getAge());
        assertEquals(Integer.valueOf(2), teacher.getDeptId());
        System.out.println("  ✓ Teacher Getter/Setter 正常");
        
        // ========== 测试 Course ==========
        System.out.println("\n【测试 Course】");
        Course course = new Course();
        course.setId(888);
        course.setName("测试课程");
        course.setCredit(5);
        course.setHours(80);
        course.setDeptId(3);
        
        assertEquals(Integer.valueOf(888), course.getId());
        assertEquals("测试课程", course.getName());
        assertEquals(Integer.valueOf(5), course.getCredit());
        assertEquals(Integer.valueOf(80), course.getHours());
        assertEquals(Integer.valueOf(3), course.getDeptId());
        System.out.println("  ✓ Course Getter/Setter 正常");
        
        // ========== 测试 TeacherCourse ==========
        System.out.println("\n【测试 TeacherCourse】");
        TeacherCourse tc = new TeacherCourse();
        tc.setId(777);
        tc.setTeacherId(1);
        tc.setCourseId(3);
        tc.setSemester("2025-2026-1");
        tc.setSchoolYear("2025-2026");
        tc.setClassHours(64);
        
        assertEquals(Integer.valueOf(777), tc.getId());
        assertEquals(Integer.valueOf(1), tc.getTeacherId());
        assertEquals(Integer.valueOf(3), tc.getCourseId());
        assertEquals("2025-2026-1", tc.getSemester());
        assertEquals("2025-2026", tc.getSchoolYear());
        assertEquals(Integer.valueOf(64), tc.getClassHours());
        System.out.println("  ✓ TeacherCourse Getter/Setter 正常");
        
        System.out.println("\n========================================");
        System.out.println("  ✅ 测试 9 全部通过");
        System.out.println("========================================");
    }

    // ========================================================================
    // 测试 10: toString 方法测试
    // 测试实体类的 toString 方法是否正确输出
    // 特别验证：teacherCourses 使用 size() 而不是直接打印集合
    // ========================================================================
    @Test
    public void test10_ToString() {
        System.out.println("\n========================================");
        System.out.println("  测试 10: toString 方法测试");
        System.out.println("========================================");
        
        // ========== 测试 Teacher.toString ==========
        System.out.println("\n【测试 Teacher.toString】");
        Teacher teacher = new Teacher(1, "张三", 35, 1);
        String teacherStr = teacher.toString();
        
        System.out.println("  输出: " + teacherStr);
        
        assertTrue("toString 应包含 id", teacherStr.contains("id="));
        assertTrue("toString 应包含 name", teacherStr.contains("name="));
        assertTrue("toString 应包含 age", teacherStr.contains("age="));
        assertTrue("toString 应包含 deptId", teacherStr.contains("deptId="));
        System.out.println("  ✓ Teacher.toString 正常");
        
        // ========== 测试 Course.toString ==========
        System.out.println("\n【测试 Course.toString】");
        Course course = new Course(3, "Java程序设计", 4, 64, 1);
        String courseStr = course.toString();
        
        System.out.println("  输出: " + courseStr);
        
        assertTrue("toString 应包含 id", courseStr.contains("id="));
        assertTrue("toString 应包含 name", courseStr.contains("name="));
        assertTrue("toString 应包含 credit", courseStr.contains("credit="));
        assertTrue("toString 应包含 hours", courseStr.contains("hours="));
        assertTrue("toString 应包含 deptId", courseStr.contains("deptId="));
        System.out.println("  ✓ Course.toString 正常");
        
        // ========== 关键测试：teacherCourses 使用 size() ==========
        System.out.println("\n【关键测试：teacherCourses 使用 size()】");
        
        // 模拟 teacherCourses 集合
        List<TeacherCourse> mockList = new ArrayList<>();
        mockList.add(new TeacherCourse(1, 3, "2024-2025-1", "2024-2025", 64));
        mockList.add(new TeacherCourse(1, 4, "2024-2025-2", "2024-2025", 48));
        
        // 设置 teacherCourses
        course.setTeacherCourses(mockList);
        
        // 调用 toString
        String courseWithTeachersStr = course.toString();
        System.out.println("  输出: " + courseWithTeachersStr);
        
        // 关键验证：不应直接打印集合，应打印 size
        // 正确：teacherCoursesCount=2
        // 错误：teacherCourses=[TeacherCourse@...]
        
        // 验证包含 teacherCoursesCount
        assertTrue("toString 应包含 teacherCoursesCount", 
                   courseWithTeachersStr.contains("teacherCoursesCount="));
        
        // 验证包含数量 2
        assertTrue("toString 应包含数量 2", 
                   courseWithTeachersStr.contains("teacherCoursesCount=2"));
        
        // 验证不包含 [（集合开始符号）
        assertFalse("toString 不应直接打印集合", 
                    courseWithTeachersStr.contains("teacherCourses=["));
        
        System.out.println("  ✓ teacherCourses 使用 size() 而不是直接打印集合");
        
        System.out.println("\n========================================");
        System.out.println("  ✅ 测试 10 全部通过");
        System.out.println("========================================");
    }

    // ========================================================================
    // 测试 11: 构造函数测试
    // 测试无参、带参、全参构造函数
    // ========================================================================
    @Test
    public void test11_Constructors() {
        System.out.println("\n========================================");
        System.out.println("  测试 11: 构造函数测试");
        System.out.println("========================================");
        
        // ========== Teacher 构造函数 ==========
        System.out.println("\n【Teacher 构造函数】");
        
        // 无参构造
        Teacher t1 = new Teacher();
        assertNull("无参构造 id 应为 null", t1.getId());
        assertNull("无参构造 name 应为 null", t1.getName());
        System.out.println("  ✓ 无参构造");
        
        // 带参构造（不含 id）
        Teacher t2 = new Teacher("李四", 30, 2);
        assertNull("带参构造 id 应为 null", t2.getId());
        assertEquals("带参构造 name 应匹配", "李四", t2.getName());
        assertEquals("带参构造 age 应匹配", Integer.valueOf(30), t2.getAge());
        assertEquals("带参构造 deptId 应匹配", Integer.valueOf(2), t2.getDeptId());
        System.out.println("  ✓ 带参构造（不含 id）");
        
        // 全参构造
        Teacher t3 = new Teacher(100, "王五", 25, 1);
        assertEquals("全参构造 id 应匹配", Integer.valueOf(100), t3.getId());
        assertEquals("全参构造 name 应匹配", "王五", t3.getName());
        System.out.println("  ✓ 全参构造");
        
        // ========== Course 构造函数 ==========
        System.out.println("\n【Course 构造函数】");
        
        // 无参构造
        Course c1 = new Course();
        assertNull("无参构造 id 应为 null", c1.getId());
        System.out.println("  ✓ 无参构造");
        
        // 带参构造（不含 id）
        Course c2 = new Course("测试课程", 3, 48, 1);
        assertNull("带参构造 id 应为 null", c2.getId());
        assertEquals("带参构造 name 应匹配", "测试课程", c2.getName());
        System.out.println("  ✓ 带参构造（不含 id）");
        
        // 全参构造
        Course c3 = new Course(200, "全参课程", 4, 64, 2);
        assertEquals("全参构造 id 应匹配", Integer.valueOf(200), c3.getId());
        assertEquals("全参构造 name 应匹配", "全参课程", c3.getName());
        System.out.println("  ✓ 全参构造");
        
        // ========== TeacherCourse 构造函数 ==========
        System.out.println("\n【TeacherCourse 构造函数】");
        
        // 无参构造
        TeacherCourse tc1 = new TeacherCourse();
        assertNull("无参构造 id 应为 null", tc1.getId());
        System.out.println("  ✓ 无参构造");
        
        // 带参构造
        TeacherCourse tc2 = new TeacherCourse(1, 3, "2024-2025-1", "2024-2025", 64);
        assertEquals("带参构造 teacherId 应匹配", Integer.valueOf(1), tc2.getTeacherId());
        assertEquals("带参构造 courseId 应匹配", Integer.valueOf(3), tc2.getCourseId());
        assertEquals("带参构造 semester 应匹配", "2024-2025-1", tc2.getSemester());
        assertEquals("带参构造 schoolYear 应匹配", "2024-2025", tc2.getSchoolYear());
        assertEquals("带参构造 classHours 应匹配", Integer.valueOf(64), tc2.getClassHours());
        System.out.println("  ✓ 带参构造");
        
        System.out.println("\n========================================");
        System.out.println("  ✅ 测试 11 全部通过");
        System.out.println("========================================");
    }

    // ========================================================================
    // 测试 12: 集合操作测试
    // 模拟数据库查询的集合操作
    // ========================================================================
    @Test
    public void test12_CollectionOperations() {
        System.out.println("\n========================================");
        System.out.println("  测试 12: 集合操作测试");
        System.out.println("========================================");
        
        // ========== 模拟 selectAll ==========
        System.out.println("\n【模拟 selectAll】");
        List<Course> allCourses = new ArrayList<>(mockCourses.values());
        System.out.println("  课程总数 = " + allCourses.size());
        assertEquals("课程数量应为 8", 8, allCourses.size());
        System.out.println("  ✓ selectAll 模拟正确");
        
        // ========== 模拟过滤 ==========
        System.out.println("\n【模拟过滤查询】");
        
        // 按学分过滤：学分 >= 3
        List<Course> highCreditCourses = new ArrayList<>();
        for (Course c : mockCourses.values()) {
            if (c.getCredit() >= 3) {
                highCreditCourses.add(c);
            }
        }
        System.out.println("  学分 >= 3 的课程数量 = " + highCreditCourses.size());
        
        for (Course c : highCreditCourses) {
            assertTrue("学分应 >= 3", c.getCredit() >= 3);
        }
        System.out.println("  ✓ 过滤查询模拟正确");
        
        // ========== 模拟多条件过滤 ==========
        System.out.println("\n【模拟多条件过滤】");
        
        // 模拟：deptId = 1 AND credit > 3
        List<Course> filtered = new ArrayList<>();
        for (Course c : mockCourses.values()) {
            if (Integer.valueOf(1).equals(c.getDeptId()) && c.getCredit() > 3) {
                filtered.add(c);
            }
        }
        System.out.println("  deptId=1 且 credit>3 的课程数量 = " + filtered.size());
        
        for (Course c : filtered) {
            assertEquals("deptId 应为 1", Integer.valueOf(1), c.getDeptId());
            assertTrue("credit 应 > 3", c.getCredit() > 3);
        }
        System.out.println("  ✓ 多条件过滤模拟正确");
        
        System.out.println("\n========================================");
        System.out.println("  ✅ 测试 12 全部通过");
        System.out.println("========================================");
    }
}
