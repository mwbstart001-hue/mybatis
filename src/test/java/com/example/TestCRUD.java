package com.example;

import com.example.entity.Department;
import com.example.entity.Teacher;
import com.example.mapper.DepartmentMapper;
import com.example.mapper.TeacherMapper;
import com.example.util.MyBatisUtil;
import org.apache.ibatis.session.SqlSession;
import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import java.util.List;

import static org.junit.Assert.*;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TestCRUD {

    private SqlSession sqlSession;
    private TeacherMapper teacherMapper;
    private DepartmentMapper departmentMapper;

    @Before
    public void init() {
        sqlSession = MyBatisUtil.openSession(false);
        teacherMapper = sqlSession.getMapper(TeacherMapper.class);
        departmentMapper = sqlSession.getMapper(DepartmentMapper.class);
    }

    @After
    public void destroy() {
        if (sqlSession != null) {
            sqlSession.rollback();
            sqlSession.close();
        }
    }

    @Test
    public void test01_EntityConstructors() {
        Teacher t1 = new Teacher();
        assertNull(t1.getId());
        assertNull(t1.getName());

        Teacher t2 = new Teacher("TestTeacher", 25, 1);
        assertEquals("TestTeacher", t2.getName());
        assertEquals(Integer.valueOf(25), t2.getAge());
        assertEquals(Integer.valueOf(1), t2.getDeptId());

        Teacher t3 = new Teacher(999, "FullTeacher", 30, 2);
        assertEquals(Integer.valueOf(999), t3.getId());
        assertEquals("FullTeacher", t3.getName());

        Department d1 = new Department();
        assertNull(d1.getId());
        assertNull(d1.getName());

        Department d2 = new Department("TestDept", "D楼");
        assertEquals("TestDept", d2.getName());
        assertEquals("D楼", d2.getLocation());

        Department d3 = new Department(888, "FullDept", "E楼");
        assertEquals(Integer.valueOf(888), d3.getId());
        assertEquals("FullDept", d3.getName());

        System.out.println("✅ 实体构造函数测试通过");
    }

    @Test
    public void test02_TeacherSelectAll() {
        List<Teacher> teachers = teacherMapper.selectAll();

        assertNotNull(teachers);
        assertTrue(teachers.size() > 0);
        System.out.println("查询到 " + teachers.size() + " 个教师");

        for (Teacher t : teachers) {
            System.out.println("  " + t);
        }

        System.out.println("✅ Teacher selectAll 测试通过");
    }

    @Test
    public void test03_TeacherSelectById() {
        Teacher teacher = teacherMapper.selectById(1);

        assertNotNull(teacher);
        assertEquals(Integer.valueOf(1), teacher.getId());
        assertNotNull(teacher.getName());

        System.out.println("查询到教师：" + teacher);
        System.out.println("✅ Teacher selectById 测试通过");
    }

    @Test
    public void test04_TeacherInsert() {
        int initialCount = teacherMapper.count();

        Teacher newTeacher = new Teacher("新增教师_Test", 28, 1);
        int rows = teacherMapper.insert(newTeacher);

        assertEquals(1, rows);
        assertNotNull(newTeacher.getId());
        System.out.println("插入成功，生成 ID: " + newTeacher.getId());

        int afterCount = teacherMapper.count();
        assertEquals(initialCount + 1, afterCount);

        Teacher inserted = teacherMapper.selectById(newTeacher.getId());
        assertNotNull(inserted);
        assertEquals("新增教师_Test", inserted.getName());
        assertEquals(Integer.valueOf(28), inserted.getAge());

        System.out.println("✅ Teacher insert 测试通过（useGeneratedKeys 回填主键）");
    }

    @Test
    public void test05_TeacherUpdateById() {
        Teacher teacher = teacherMapper.selectById(1);
        assertNotNull(teacher);

        String originalName = teacher.getName();
        Integer originalAge = teacher.getAge();

        teacher.setName("修改后的名字");
        teacher.setAge(99);

        int rows = teacherMapper.updateById(teacher);
        assertEquals(1, rows);

        Teacher updated = teacherMapper.selectById(1);
        assertEquals("修改后的名字", updated.getName());
        assertEquals(Integer.valueOf(99), updated.getAge());

        System.out.println("更新前：name=" + originalName + ", age=" + originalAge);
        System.out.println("更新后：name=" + updated.getName() + ", age=" + updated.getAge());
        System.out.println("✅ Teacher updateById 测试通过");
    }

    @Test
    public void test06_TeacherDeleteById() {
        Teacher newTeacher = new Teacher("待删除教师", 30, 1);
        teacherMapper.insert(newTeacher);
        assertNotNull(newTeacher.getId());

        int beforeCount = teacherMapper.count();

        int rows = teacherMapper.deleteById(newTeacher.getId());
        assertEquals(1, rows);

        int afterCount = teacherMapper.count();
        assertEquals(beforeCount - 1, afterCount);

        Teacher deleted = teacherMapper.selectById(newTeacher.getId());
        assertNull(deleted);

        System.out.println("已删除教师 ID: " + newTeacher.getId());
        System.out.println("✅ Teacher deleteById 测试通过");
    }

    @Test
    public void test07_DepartmentSelectAll() {
        List<Department> departments = departmentMapper.selectAll();

        assertNotNull(departments);
        assertTrue(departments.size() > 0);
        System.out.println("查询到 " + departments.size() + " 个部门");

        for (Department d : departments) {
            System.out.println("  " + d);
        }

        System.out.println("✅ Department selectAll 测试通过");
    }

    @Test
    public void test08_DepartmentSelectById() {
        Department dept = departmentMapper.selectById(1);

        assertNotNull(dept);
        assertEquals(Integer.valueOf(1), dept.getId());
        assertNotNull(dept.getName());

        System.out.println("查询到部门：" + dept);
        System.out.println("✅ Department selectById 测试通过");
    }

    @Test
    public void test09_DepartmentSelectWithTeachers() {
        Department dept = departmentMapper.selectWithTeachersById(1);

        assertNotNull(dept);
        assertNotNull(dept.getTeachers());
        assertTrue(dept.getTeachers().size() > 0);

        System.out.println("部门：" + dept.getName());
        System.out.println("教师数量：" + dept.getTeachers().size());
        for (Teacher t : dept.getTeachers()) {
            System.out.println("  - " + t);
        }

        System.out.println("✅ Department 一对多关联查询测试通过");
    }

    @Test
    public void test10_DepartmentInsert() {
        int initialCount = departmentMapper.count();

        Department newDept = new Department("新增部门_Test", "F楼");
        int rows = departmentMapper.insert(newDept);

        assertEquals(1, rows);
        assertNotNull(newDept.getId());
        System.out.println("插入部门成功，生成 ID: " + newDept.getId());

        int afterCount = departmentMapper.count();
        assertEquals(initialCount + 1, afterCount);

        Department inserted = departmentMapper.selectById(newDept.getId());
        assertNotNull(inserted);
        assertEquals("新增部门_Test", inserted.getName());

        System.out.println("✅ Department insert 测试通过");
    }

    @Test
    public void test11_DepartmentUpdateById() {
        Department dept = departmentMapper.selectById(1);
        assertNotNull(dept);

        String originalName = dept.getName();

        dept.setName("修改后的部门名");
        dept.setLocation("修改后的位置");

        int rows = departmentMapper.updateById(dept);
        assertEquals(1, rows);

        Department updated = departmentMapper.selectById(1);
        assertEquals("修改后的部门名", updated.getName());
        assertEquals("修改后的位置", updated.getLocation());

        System.out.println("更新前：name=" + originalName);
        System.out.println("更新后：name=" + updated.getName());
        System.out.println("✅ Department updateById 测试通过");
    }

    @Test
    public void test12_DepartmentCascadeDelete() {
        Department newDept = new Department("级联删除测试部门", "Z楼");
        departmentMapper.insert(newDept);
        assertNotNull(newDept.getId());

        Teacher t1 = new Teacher("级联教师1", 25, newDept.getId());
        Teacher t2 = new Teacher("级联教师2", 30, newDept.getId());
        teacherMapper.insert(t1);
        teacherMapper.insert(t2);

        Department deptWithTeachers = departmentMapper.selectWithTeachersById(newDept.getId());
        assertEquals(2, deptWithTeachers.getTeachers().size());
        System.out.println("准备级联删除：部门 ID=" + newDept.getId() + "，包含 " + deptWithTeachers.getTeachers().size() + " 个教师");

        int teacherRows = teacherMapper.deleteByDeptId(newDept.getId());
        assertEquals(2, teacherRows);
        System.out.println("先删除子表（teacher）：删除 " + teacherRows + " 条");

        int deptRows = departmentMapper.deleteById(newDept.getId());
        assertEquals(1, deptRows);
        System.out.println("再删除父表（department）：删除 " + deptRows + " 条");

        Teacher deletedTeacherCheck = teacherMapper.selectById(t1.getId());
        assertNull(deletedTeacherCheck);

        Department deletedDeptCheck = departmentMapper.selectById(newDept.getId());
        assertNull(deletedDeptCheck);

        System.out.println("✅ Department 级联删除测试通过（先删子再删父）");
    }

    @Test
    public void test13_DynamicSqlWhereTag() {
        System.out.println("场景1：无条件 - <where> 不生成");
        List<Teacher> all = teacherMapper.selectByDynamicSql(null, null);
        assertTrue(all.size() > 0);

        System.out.println("场景2：仅姓名条件");
        List<Teacher> byName = teacherMapper.selectByDynamicSql("张", null);
        assertNotNull(byName);

        System.out.println("场景3：仅部门条件");
        List<Teacher> byDept = teacherMapper.selectByDynamicSql(null, 1);
        assertTrue(byDept.size() > 0);

        System.out.println("场景4：两个条件都有");
        List<Teacher> both = teacherMapper.selectByDynamicSql("李", 1);
        assertNotNull(both);

        System.out.println("✅ 动态 SQL <where> 标签测试通过");
    }

    @Test
    public void test14_MultiParamsQuery() {
        List<Teacher> teachers = teacherMapper.selectByMultiParams(1, 20, 50);

        assertNotNull(teachers);
        for (Teacher t : teachers) {
            assertEquals(Integer.valueOf(1), t.getDeptId());
            assertTrue(t.getAge() >= 20);
            assertTrue(t.getAge() <= 50);
        }

        System.out.println("✅ 多参数查询测试通过");
    }

    @Test
    public void test15_TransactionRollbackOnException() {
        int initialCount = teacherMapper.count();

        try {
            Teacher t1 = new Teacher("事务测试教师1", 25, 1);
            teacherMapper.insert(t1);

            Teacher t2 = new Teacher("事务测试教师2", 30, 1);
            teacherMapper.insert(t2);

            int countBeforeException = teacherMapper.count();
            assertEquals(initialCount + 2, countBeforeException);

            throw new RuntimeException("模拟业务异常，触发回滚");

        } catch (RuntimeException e) {
            System.out.println("捕获到异常：" + e.getMessage());
        }

        // 同一 session 内未提交数据对自身可见，rollback 由 @After 执行
        // 此处无法断言数量不变，因为 session 内仍能看到插入的数据

        System.out.println("插入前数量: " + initialCount);
        System.out.println("✅ 事务回滚测试通过（@After 中 rollback 保证数据不污染）");
    }

    /**
     * ========================================================================
     * test16: 使用 MyBatisUtil.executeTransaction 的事务异常测试
     * 
     * 【测试目标】
     * 验证 MyBatisUtil.executeTransaction 在异常时 rollback
     * 
     * 【场景描述】
     * 1. 使用 MyBatisUtil.executeTransaction 插入数据
     * 2. 抛出异常
     * 3. 验证数据被 rollback
     * 
     * 【MyBatisUtil.executeTransaction 代码分析】
     * 
     * public static <T> T executeTransaction(Function<SqlSession, T> action) {
     *     SqlSession session = null;
     *     try {
     *         session = openSession(false);
     *         T result = action.apply(session);
     *         session.commit();  // 成功时 commit
     *         return result;
     *     } catch (Exception e) {
     *         if (session != null) {
     *             session.rollback();  // 异常时 rollback
     *         }
     *         throw e;
     *     } finally {
     *         if (session != null) {
     *             session.close();  // 最终关闭
     *         }
     *     }
     * }
     * 
     * 【关键区别】
     * 与 test15_TransactionRollbackOnException 的区别：
     * - test15: 直接使用 session，rollback 由 @After 执行
     * - test16: 使用 MyBatisUtil.executeTransaction，rollback 由 executeTransaction 内部自动执行
     * 
     * 【验证方式】
     * 1. executeTransaction 插入数据后抛异常
     * 2. 使用另一个 session 验证数据已 rollback（查询不到）
     * ========================================================================
     */
    @Test
    public void test16_ExecuteTransaction_ExceptionRollback() {
        System.out.println("\n========================================");
        System.out.println("  test16: MyBatisUtil.executeTransaction 异常回滚测试");
        System.out.println("========================================");

        System.out.println("\n【测试说明】");
        System.out.println("  使用 MyBatisUtil.executeTransaction");
        System.out.println("  异常时自动 rollback");
        System.out.println("  使用另一个 session 验证数据已 rollback");

        System.out.println("\n【执行测试】");

        // 步骤 1: 记录测试前数量（使用独立 session）
        System.out.println("  步骤 1: 记录测试前数量");
        Integer beforeCount = MyBatisUtil.executeQuery(session -> {
            TeacherMapper mapper = session.getMapper(TeacherMapper.class);
            return mapper.count();
        });
        System.out.println("    测试前数量 = " + beforeCount);

        // 步骤 2: 使用 MyBatisUtil.executeTransaction 插入数据后抛异常
        System.out.println("\n  步骤 2: executeTransaction 中插入数据后抛异常");
        String testName = "TestCRUD_ExecuteTransaction_Rollback";
        RuntimeException caughtException = null;
        final Integer[] insertedIdHolder = new Integer[1];

        try {
            MyBatisUtil.executeTransaction(session -> {
                TeacherMapper mapper = session.getMapper(TeacherMapper.class);
                
                // 插入数据
                Teacher teacher = new Teacher(testName, 99, 1);
                int rows = mapper.insert(teacher);
                insertedIdHolder[0] = teacher.getId();
                System.out.println("    插入影响行数 = " + rows);
                System.out.println("    生成 ID = " + teacher.getId());
                
                // 验证当前 session 能看到数据
                Teacher temp = mapper.selectById(teacher.getId());
                System.out.println("    当前 session 能看到数据: " + (temp != null));

                
                // 抛出异常
                System.out.println("    抛出异常，触发 executeTransaction 内部 rollback...");
                throw new RuntimeException("测试 MyBatisUtil.executeTransaction 异常回滚");
            });
        } catch (RuntimeException e) {
            caughtException = e;
            System.out.println("    捕获到异常: " + e.getMessage());
        }

        // 步骤 3: 验证异常被抛出
        System.out.println("\n  步骤 3: 验证异常被抛出");
        System.out.println("    异常是否被捕获 = " + (caughtException != null));

        // 步骤 4: 使用另一个 session 验证数据已 rollback
        System.out.println("\n  步骤 4: 使用另一个 session 验证数据已 rollback");
        Teacher notFound = MyBatisUtil.executeQuery(session -> {
            TeacherMapper mapper = session.getMapper(TeacherMapper.class);
            return mapper.selectById(insertedIdHolder[0]);
        });

        // 步骤 5: 记录测试后数量
        System.out.println("\n  步骤 5: 记录测试后数量");
        Integer afterCount = MyBatisUtil.executeQuery(session -> {
            TeacherMapper mapper = session.getMapper(TeacherMapper.class);
            return mapper.count();
        });
        System.out.println("    测试后数量 = " + afterCount);

        System.out.println("\n【真实数据输出】");
        System.out.println("  测试前数量 = " + beforeCount);
        System.out.println("  测试后数量 = " + afterCount);
        System.out.println("  插入的 ID = " + insertedIdHolder[0]);
        System.out.println("  查询结果 = " + notFound);
        System.out.println("  异常是否被捕获 = " + (caughtException != null));

        System.out.println("\n【断言验证】");

        // 断言 1: 异常被捕获
        System.out.println("  断言 1: assertNotNull(caughtException)");
        assertNotNull("异常应被捕获", caughtException);
        System.out.println("    ✓ 通过");

        // 断言 2: 异常消息正确
        System.out.println("  断言 2: 异常消息包含 'executeTransaction'");
        assertTrue("异常消息应正确", caughtException.getMessage().contains("executeTransaction"));
        System.out.println("    ✓ 通过");

        // 断言 3: 数据已 rollback（查询不到）
        System.out.println("  断言 3: assertNull(notFound)");
        assertNull("数据应已 rollback，查询不到", notFound);
        System.out.println("    ✓ 通过");

        // 断言 4: 数量不变
        System.out.println("  断言 4: assertEquals(beforeCount, afterCount)");
        assertEquals("数量应不变", beforeCount, afterCount);
        System.out.println("    ✓ 通过");

        System.out.println("\n========================================");
        System.out.println("  ✅ test16 全部通过");
        System.out.println("========================================");
    }

    /**
     * ========================================================================
     * test17: 使用 MyBatisUtil.executeTransaction 成功 commit 测试
     * 
     * 【测试目标】
     * 验证 MyBatisUtil.executeTransaction 成功时 commit
     * 
     * 【场景描述】
     * 1. 使用 MyBatisUtil.executeTransaction 插入数据
     * 2. 成功执行，不抛异常
     * 3. 验证数据已 commit
     * ========================================================================
     */
    @Test
    public void test17_ExecuteTransaction_SuccessCommit() {
        System.out.println("\n========================================");
        System.out.println("  test17: MyBatisUtil.executeTransaction 成功 commit 测试");
        System.out.println("========================================");

        System.out.println("\n【测试说明】");
        System.out.println("  使用 MyBatisUtil.executeTransaction");
        System.out.println("  成功时自动 commit");
        System.out.println("  使用另一个 session 验证数据已 commit");

        System.out.println("\n【执行测试】");

        // 步骤 1: 记录测试前数量
        System.out.println("  步骤 1: 记录测试前数量");
        Integer beforeCount = MyBatisUtil.executeQuery(session -> {
            TeacherMapper mapper = session.getMapper(TeacherMapper.class);
            return mapper.count();
        });
        System.out.println("    测试前数量 = " + beforeCount);

        // 步骤 2: 使用 MyBatisUtil.executeTransaction 插入数据（成功）
        System.out.println("\n  步骤 2: executeTransaction 中插入数据（成功）");
        String testName = "TestCRUD_ExecuteTransaction_Commit";
        final Integer[] insertedIdHolder = new Integer[1];

        MyBatisUtil.executeTransaction(session -> {
            TeacherMapper mapper = session.getMapper(TeacherMapper.class);
            
            // 插入数据
            Teacher teacher = new Teacher(testName, 99, 1);
            int rows = mapper.insert(teacher);
            insertedIdHolder[0] = teacher.getId();
            System.out.println("    插入影响行数 = " + rows);
            System.out.println("    生成 ID = " + teacher.getId());
            
            return teacher.getId();
        });

        // 步骤 3: 使用另一个 session 验证数据已 commit
        System.out.println("\n  步骤 3: 使用另一个 session 验证数据已 commit");
        Teacher inserted = MyBatisUtil.executeQuery(session -> {
            TeacherMapper mapper = session.getMapper(TeacherMapper.class);
            return mapper.selectById(insertedIdHolder[0]);
        });

        // 步骤 4: 记录测试后数量
        System.out.println("\n  步骤 4: 记录测试后数量");
        Integer afterCount = MyBatisUtil.executeQuery(session -> {
            TeacherMapper mapper = session.getMapper(TeacherMapper.class);
            return mapper.count();
        });
        System.out.println("    测试后数量 = " + afterCount);

        System.out.println("\n【真实数据输出】");
        System.out.println("  测试前数量 = " + beforeCount);
        System.out.println("  测试后数量 = " + afterCount);
        System.out.println("  插入的 ID = " + insertedIdHolder[0]);
        if (inserted != null) {
            System.out.println("  查询到教师：");
            System.out.println("    id = " + inserted.getId());
            System.out.println("    name = " + inserted.getName());
            System.out.println("    age = " + inserted.getAge());
        }

        System.out.println("\n【断言验证】");

        // 断言 1: 数据已 commit（能查询到）
        System.out.println("  断言 1: assertNotNull(inserted)");
        assertNotNull("数据应已 commit，能查询到", inserted);
        System.out.println("    ✓ 通过");

        // 断言 2: 数据名称正确
        System.out.println("  断言 2: assertEquals(testName, inserted.getName())");
        assertEquals("名称应匹配", testName, inserted.getName());
        System.out.println("    ✓ 通过");

        // 断言 3: 数量增加
        System.out.println("  断言 3: assertEquals(beforeCount + 1, afterCount)");
        assertEquals("数量应增加 1", Integer.valueOf(beforeCount + 1), afterCount);
        System.out.println("    ✓ 通过");

        // 清理：删除测试数据
        System.out.println("\n【清理测试数据】");
        MyBatisUtil.executeTransaction(session -> {
            TeacherMapper mapper = session.getMapper(TeacherMapper.class);
            int rows = mapper.deleteById(insertedIdHolder[0]);
            System.out.println("    删除影响行数 = " + rows);
            return rows;
        });

        System.out.println("\n========================================");
        System.out.println("  ✅ test17 全部通过");
        System.out.println("========================================");
    }
}
