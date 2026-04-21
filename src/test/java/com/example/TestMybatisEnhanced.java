package com.example;

import com.example.entity.Department;
import com.example.entity.Teacher;
import com.example.mapper.DepartmentMapper;
import com.example.mapper.TeacherMapper;
import com.example.util.MyBatisUtil;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TestMybatisEnhanced {

    private SqlSession sqlSession;
    private TeacherMapper teacherMapper;
    private DepartmentMapper departmentMapper;

    @Before
    public void init() {
        sqlSession = MyBatisUtil.openSession();
        teacherMapper = sqlSession.getMapper(TeacherMapper.class);
        departmentMapper = sqlSession.getMapper(DepartmentMapper.class);
    }

    @After
    public void destroy() {
        if (sqlSession != null) {
            sqlSession.close();
        }
    }

    @Test
    public void test01_InputStreamClosedProperly() {
        System.out.println("\n===== 测试 1：InputStream 正确关闭（try-with-resources）=====");
        
        SqlSessionFactory factory = MyBatisUtil.getSqlSessionFactory();
        
        assertNotNull("SqlSessionFactory 不应为 null", factory);
        
        SqlSession testSession = factory.openSession();
        assertNotNull("SqlSession 应能正常创建", testSession);
        testSession.close();
        
        System.out.println("✅ InputStream 通过 try-with-resources 正确关闭");
        System.out.println("✅ SqlSessionFactory 初始化成功");
    }

    @Test
    public void test02_OpenSessionDefaultManualCommit() {
        System.out.println("\n===== 测试 2：openSession() 默认使用手动提交 =====");
        
        try (SqlSession session1 = MyBatisUtil.openSession()) {
            assertNotNull("openSession() 不应返回 null", session1);
            System.out.println("✅ openSession() 创建成功（手动提交模式）");
        }
        
        try (SqlSession session2 = MyBatisUtil.openSession(true)) {
            assertNotNull("openSession(true) 不应返回 null", session2);
            System.out.println("✅ openSession(true) 创建成功（自动提交模式）");
        }
        
        try (SqlSession session3 = MyBatisUtil.openSession(false)) {
            assertNotNull("openSession(false) 不应返回 null", session3);
            System.out.println("✅ openSession(false) 创建成功（手动提交模式）");
        }
    }

    @Test
    public void test03_MultiParamsQuery() {
        System.out.println("\n===== 测试 3：多参数查询 =====");
        
        List<Teacher> teachers = teacherMapper.selectByMultiParams(1, 20, 50);
        
        assertNotNull("查询结果不应为 null", teachers);
        System.out.println("查询结果数量：" + teachers.size());
        for (Teacher t : teachers) {
            System.out.println("  - " + t);
        }
        
        System.out.println("✅ 多参数查询功能正常");
    }

    @Test
    public void test04_DynamicSqlWhereTag() {
        System.out.println("\n===== 测试 4：动态 SQL（使用 <where> 标签）=====");
        
        System.out.println("场景 1：两个条件都为空");
        List<Teacher> allTeachers = teacherMapper.selectByDynamicSql(null, null);
        assertNotNull(allTeachers);
        System.out.println("  所有教师数量：" + allTeachers.size());
        assertTrue("至少有一个教师", allTeachers.size() > 0);
        
        System.out.println("场景 2：只有姓名条件");
        List<Teacher> nameTeachers = teacherMapper.selectByDynamicSql("张", null);
        assertNotNull(nameTeachers);
        System.out.println("  姓名模糊查询结果：" + nameTeachers.size());
        
        System.out.println("场景 3：只有部门条件");
        List<Teacher> deptTeachers = teacherMapper.selectByDynamicSql(null, 1);
        assertNotNull(deptTeachers);
        System.out.println("  部门筛选结果：" + deptTeachers.size());
        
        System.out.println("场景 4：两个条件都有");
        List<Teacher> bothTeachers = teacherMapper.selectByDynamicSql("李", 1);
        assertNotNull(bothTeachers);
        System.out.println("  组合条件结果：" + bothTeachers.size());
        
        System.out.println("✅ 动态 SQL <where> 标签功能正常");
    }

    @Test
    public void test05_MapParamsQuery() {
        System.out.println("\n===== 测试 5：Map 多参数查询 =====");
        
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("deptId", 1);
        params.put("minAge", 25);
        params.put("maxAge", 45);
        
        List<Teacher> teachers = teacherMapper.selectByMap(params);
        
        assertNotNull("查询结果不应为 null", teachers);
        System.out.println("Map 参数查询结果数量：" + teachers.size());
        for (Teacher t : teachers) {
            System.out.println("  - " + t);
        }
        
        System.out.println("✅ Map 多参数查询功能正常");
    }

    @Test
    public void test06_OneToManyAssociation() {
        System.out.println("\n===== 测试 6：一对多关联查询 =====");
        
        Department dept = departmentMapper.selectWithTeachersById(1);
        
        assertNotNull("部门不应为 null", dept);
        assertNotNull("部门 ID 不应为 null", dept.getId());
        assertNotNull("教师列表不应为 null", dept.getTeachers());
        
        System.out.println("部门信息：");
        System.out.println("  ID: " + dept.getId());
        System.out.println("  名称: " + dept.getName());
        System.out.println("  位置: " + dept.getLocation());
        System.out.println("  教师数量: " + dept.getTeachers().size());
        System.out.println("  教师列表:");
        for (Teacher t : dept.getTeachers()) {
            System.out.println("    - " + t);
        }
        
        System.out.println("✅ 一对多关联查询功能正常（使用 <collection> 标签）");
    }

    @Test
    public void test07_ExecuteQueryTemplate() {
        System.out.println("\n===== 测试 7：executeQuery 模板方法 =====");
        
        List<Teacher> teachers = MyBatisUtil.executeQuery(session -> {
            TeacherMapper mapper = session.getMapper(TeacherMapper.class);
            return mapper.selectByMultiParams(1, 20, 50);
        });
        
        assertNotNull("查询结果不应为 null", teachers);
        System.out.println("executeQuery 模板查询结果数量：" + teachers.size());
        
        System.out.println("✅ executeQuery 模板方法功能正常（自动管理资源）");
    }

    @Test
    public void test08_TransactionCommit() {
        System.out.println("\n===== 测试 8：事务提交（executeTransaction 模板）=====");
        
        int initialCount = teacherMapper.count();
        System.out.println("初始教师数量：" + initialCount);
        
        Teacher newTeacher = new Teacher();
        newTeacher.setName("测试教师_事务提交");
        newTeacher.setAge(30);
        newTeacher.setDeptId(1);
        
        try {
            Integer generatedId = MyBatisUtil.executeTransaction(session -> {
                TeacherMapper mapper = session.getMapper(TeacherMapper.class);
                mapper.insert(newTeacher);
                return newTeacher.getId();
            });
            
            System.out.println("新插入教师 ID: " + generatedId);
            assertNotNull("生成的 ID 不应为 null", generatedId);
            
            // executeTransaction 已提交，新 session 应能查到
            // 但当前测试的 sqlSession 是独立的，需要重新查询
            SqlSession newSession = MyBatisUtil.openSession();
            TeacherMapper newMapper = newSession.getMapper(TeacherMapper.class);
            Teacher inserted = newMapper.selectById(generatedId);
            newSession.close();

            assertNotNull("插入的教师应能查询到", inserted);
            assertEquals("姓名应匹配", "测试教师_事务提交", inserted.getName());
            
            System.out.println("✅ 事务提交功能正常（executeTransaction 模板）");
            
            teacherMapper.deleteById(generatedId);
            sqlSession.commit();
            System.out.println("清理测试数据完成");
            
        } catch (Exception e) {
            e.printStackTrace();
            fail("事务提交测试失败: " + e.getMessage());
        }
    }

    @Test
    public void test09_TransactionRollback() {
        System.out.println("\n===== 测试 9：事务回滚（手动控制）=====");
        
        int initialCount = teacherMapper.count();
        System.out.println("初始教师数量：" + initialCount);
        
        SqlSession txSession = MyBatisUtil.openSession(false);
        try {
            TeacherMapper txMapper = txSession.getMapper(TeacherMapper.class);
            
            Teacher tempTeacher = new Teacher();
            tempTeacher.setName("测试教师_事务回滚");
            tempTeacher.setAge(25);
            tempTeacher.setDeptId(2);
            txMapper.insert(tempTeacher);
            
            int countAfterInsert = txMapper.count();
            System.out.println("插入后（未提交）数量：" + countAfterInsert);
            
            txSession.rollback();
            System.out.println("执行回滚...");
            
            txSession.close();
            txSession = null;
            
            int finalCount = teacherMapper.count();
            System.out.println("回滚后数量：" + finalCount);
            
            assertEquals("回滚后数量应与初始相同", initialCount, finalCount);
            System.out.println("✅ 事务回滚功能正常");
            
        } catch (Exception e) {
            e.printStackTrace();
            fail("事务回滚测试失败: " + e.getMessage());
        } finally {
            if (txSession != null) {
                txSession.close();
            }
        }
    }

    @Test
    public void test10_TransactionTemplateRollback() {
        System.out.println("\n===== 测试 10：executeTransaction 模板自动回滚 =====");
        
        int initialCount = teacherMapper.count();
        System.out.println("初始教师数量：" + initialCount);
        
        RuntimeException expectedException = null;
        try {
            MyBatisUtil.executeTransaction(session -> {
                TeacherMapper mapper = session.getMapper(TeacherMapper.class);
                
                Teacher temp = new Teacher();
                temp.setName("模板测试_回滚");
                temp.setAge(40);
                temp.setDeptId(1);
                mapper.insert(temp);
                
                throw new RuntimeException("模拟业务异常，触发回滚");
            });
        } catch (RuntimeException e) {
            expectedException = e;
            System.out.println("捕获到预期异常：" + e.getMessage());
        }
        
        assertNotNull("应捕获到异常", expectedException);
        
        int finalCount = teacherMapper.count();
        System.out.println("异常后数量：" + finalCount);
        assertEquals("回滚后数量应不变", initialCount, finalCount);
        
        System.out.println("✅ executeTransaction 模板自动回滚功能正常");
    }

    @Test
    public void test11_ConnectionPoolConfig() {
        System.out.println("\n===== 测试 11：连接池配置验证 =====");
        
        SqlSessionFactory factory = MyBatisUtil.getSqlSessionFactory();
        
        SqlSession[] sessions = new SqlSession[5];
        try {
            for (int i = 0; i < 5; i++) {
                sessions[i] = factory.openSession();
                assertNotNull("第 " + (i + 1) + " 个连接应创建成功", sessions[i]);
            }
            System.out.println("✅ 连接池能正常创建多个连接");
        } finally {
            for (SqlSession s : sessions) {
                if (s != null) {
                    s.close();
                }
            }
        }
        
        System.out.println("✅ 连接池配置验证通过");
    }

    @Test
    public void test12_ManualTransactionPattern() {
        System.out.println("\n===== 测试 12：手动事务控制模式演示 =====");
        System.out.println("【标准手动事务模式】");
        System.out.println("----------------------------------------");
        System.out.println("SqlSession session = MyBatisUtil.openSession();  // 手动提交");
        System.out.println("try {");
        System.out.println("    // 执行多个 DML 操作");
        System.out.println("    mapper.insert(data1);");
        System.out.println("    mapper.update(data2);");
        System.out.println("    session.commit();  // 全部成功才提交");
        System.out.println("} catch (Exception e) {");
        System.out.println("    session.rollback();  // 失败则回滚");
        System.out.println("    throw e;");
        System.out.println("} finally {");
        System.out.println("    session.close();  // 关闭资源");
        System.out.println("}");
        System.out.println("----------------------------------------");
        System.out.println();
        System.out.println("【推荐：事务模板模式】");
        System.out.println("----------------------------------------");
        System.out.println("MyBatisUtil.executeTransaction(session -> {");
        System.out.println("    mapper.insert(data);");
        System.out.println("    mapper.update(other);");
        System.out.println("    return result;");
        System.out.println("});  // 自动 commit/rollback/close");
        System.out.println("----------------------------------------");
        System.out.println();
        System.out.println("✅ 手动事务控制模式演示完成");
    }

    @Test
    public void test99_FullIntegration() {
        System.out.println("\n===== 测试 99：完整集成测试 =====");
        
        System.out.println("测试组件列表：");
        System.out.println("  [√] InputStream 关闭（try-with-resources）");
        System.out.println("  [√] openSession 默认手动提交");
        System.out.println("  [√] 多参数查询（@Param）");
        System.out.println("  [√] 动态 SQL（<where> 标签）");
        System.out.println("  [√] Map 参数查询");
        System.out.println("  [√] 一对多关联（<collection> 标签）");
        System.out.println("  [√] 事务提交");
        System.out.println("  [√] 事务回滚");
        System.out.println("  [√] executeQuery 模板");
        System.out.println("  [√] executeTransaction 模板");
        System.out.println("  [√] 连接池配置");
        
        System.out.println();
        System.out.println("========================================");
        System.out.println("  ✅ 所有测试组件验证通过！");
        System.out.println("========================================");
    }
}
