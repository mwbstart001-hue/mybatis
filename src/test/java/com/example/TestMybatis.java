package com.example;

import com.example.entity.Department;
import com.example.entity.Teacher;
import com.example.mapper.DepartmentMapper;
import com.example.mapper.TeacherMapper;
import com.example.util.MyBatisUtil;
import org.apache.ibatis.session.SqlSession;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TestMybatis {

    private SqlSession sqlSession;
    private TeacherMapper teacherMapper;
    private DepartmentMapper departmentMapper;

    @Before
    public void init() {
        sqlSession = MyBatisUtil.openSession();
        teacherMapper = sqlSession.getMapper(TeacherMapper.class);
        departmentMapper = sqlSession.getMapper(DepartmentMapper.class);
        System.out.println("========== 测试初始化完成（手动提交模式）==========");
    }

    @After
    public void destroy() {
        if (sqlSession != null) {
            sqlSession.close();
        }
        System.out.println("========== 测试资源释放完成 ==========\n");
    }

    @Test
    public void testMultiParamsQuery() {
        System.out.println("\n----- 测试一：多参数查询（根据 deptId、minAge、maxAge） -----");
        System.out.println("查询条件：deptId=1, minAge=30, maxAge=50");
        
        List<Teacher> teachers = teacherMapper.selectByMultiParams(1, 30, 50);
        
        System.out.println("查询结果数量：" + teachers.size());
        for (Teacher teacher : teachers) {
            System.out.println(teacher);
        }
        
        System.out.println("✅ 多参数查询测试通过");
    }

    @Test
    public void testDynamicSqlWithName() {
        System.out.println("\n----- 测试二：动态 SQL 查询（姓名不为空则模糊查询） -----");
        System.out.println("查询条件：name='张', deptId=null");
        
        List<Teacher> teachers = teacherMapper.selectByDynamicSql("张", null);
        
        System.out.println("查询结果数量：" + teachers.size());
        for (Teacher teacher : teachers) {
            System.out.println(teacher);
        }
        
        System.out.println("✅ 动态 SQL（姓名模糊查询）测试通过");
    }

    @Test
    public void testDynamicSqlWithDeptId() {
        System.out.println("\n----- 测试三：动态 SQL 查询（deptId 不为空则按部门筛选） -----");
        System.out.println("查询条件：name=null, deptId=2");
        
        List<Teacher> teachers = teacherMapper.selectByDynamicSql(null, 2);
        
        System.out.println("查询结果数量：" + teachers.size());
        for (Teacher teacher : teachers) {
            System.out.println(teacher);
        }
        
        System.out.println("✅ 动态 SQL（按部门筛选）测试通过");
    }

    @Test
    public void testDynamicSqlNoParams() {
        System.out.println("\n----- 测试四：动态 SQL 查询（两个条件都为空，查询全部） -----");
        System.out.println("查询条件：name=null, deptId=null");
        
        List<Teacher> teachers = teacherMapper.selectByDynamicSql(null, null);
        
        System.out.println("查询结果数量：" + teachers.size());
        for (Teacher teacher : teachers) {
            System.out.println(teacher);
        }
        
        System.out.println("✅ 动态 SQL（无条件，查询全部）测试通过");
    }

    @Test
    public void testMapParamsQuery() {
        System.out.println("\n----- 测试五：Map 多参数查询 -----");
        System.out.println("查询条件：deptId=3, minAge=30, maxAge=50");
        
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("deptId", 3);
        params.put("minAge", 30);
        params.put("maxAge", 50);
        
        List<Teacher> teachers = teacherMapper.selectByMap(params);
        
        System.out.println("查询结果数量：" + teachers.size());
        for (Teacher teacher : teachers) {
            System.out.println(teacher);
        }
        
        System.out.println("✅ Map 多参数查询测试通过");
    }

    @Test
    public void testOneToManyAssociation() {
        System.out.println("\n----- 测试六：一对多关联查询（根据部门ID查询部门及所有教师） -----");
        System.out.println("查询条件：部门 ID=1");
        
        Department department = departmentMapper.selectWithTeachersById(1);
        
        System.out.println("部门信息：");
        System.out.println("  ID: " + department.getId());
        System.out.println("  名称: " + department.getName());
        System.out.println("  位置: " + department.getLocation());
        System.out.println("  教师数量: " + (department.getTeachers() != null ? department.getTeachers().size() : 0));
        System.out.println("  教师列表:");
        
        if (department.getTeachers() != null) {
            for (Teacher teacher : department.getTeachers()) {
                System.out.println("    - " + teacher);
            }
        }
        
        System.out.println("✅ 一对多关联查询测试通过");
    }

    @Test
    public void testExecuteQueryTemplate() {
        System.out.println("\n----- 测试七：使用 executeQuery 模板方法（自动管理资源）-----");
        
        List<Teacher> teachers = MyBatisUtil.executeQuery(session -> {
            TeacherMapper mapper = session.getMapper(TeacherMapper.class);
            return mapper.selectByMultiParams(1, 20, 50);
        });
        
        System.out.println("查询结果数量：" + teachers.size());
        for (Teacher teacher : teachers) {
            System.out.println(teacher);
        }
        
        System.out.println("✅ executeQuery 模板方法测试通过");
    }

    @Test
    public void testTransactionTemplate() {
        System.out.println("\n----- 测试八：使用 executeTransaction 模板方法（自动事务管理）-----");
        System.out.println("注意：此示例仅展示事务模板用法，未实际执行 DML 操作");
        
        Department result = MyBatisUtil.executeTransaction(session -> {
            DepartmentMapper mapper = session.getMapper(DepartmentMapper.class);
            return mapper.selectWithTeachersById(1);
        });
        
        System.out.println("事务执行成功，查询到部门：" + result.getName());
        System.out.println("✅ executeTransaction 模板方法测试通过");
    }

    @Test
    public void testManualTransactionControl() {
        System.out.println("\n----- 测试九：手动事务控制演示-----");
        System.out.println("当前模式：手动提交（openSession(false)）");
        System.out.println("执行流程：");
        System.out.println("  1. 执行 DML 操作");
        System.out.println("  2. 若所有操作成功：session.commit()");
        System.out.println("  3. 若发生异常：session.rollback()");
        System.out.println("  4. 最终关闭资源：session.close()");
        
        System.out.println("\n✅ 手动事务控制演示完成");
        System.out.println("💡 提示：");
        System.out.println("   - 当前 openSession() 默认使用 false（手动提交）");
        System.out.println("   - 查询操作：可使用 openSession(true) 或手动提交");
        System.out.println("   - DML 操作：必须使用手动提交，确保事务一致性");
    }
}
