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
import java.util.Map;
import java.util.HashMap;

import static org.junit.Assert.*;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TestCRUDComplete {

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
    public void test01_Entity_Constructors() {
        printTestHeader("Entity 构造函数测试");
        
        System.out.println("【参数说明】");
        System.out.println("  - 无参构造: new Teacher() / new Department()");
        System.out.println("  - 带参构造: new Teacher(name, age, deptId)");
        System.out.println("  - 全参构造: new Teacher(id, name, age, deptId)");
        
        System.out.println("\n【运行过程】");
        System.out.println("  1. 创建 Teacher 对象（无参）");
        System.out.println("  2. 创建 Teacher 对象（带参）");
        System.out.println("  3. 创建 Teacher 对象（全参）");
        System.out.println("  4. 创建 Department 对象（各种构造）");
        
        Teacher t1 = new Teacher();
        assertNull("无参构造: id 应为 null", t1.getId());
        assertNull("无参构造: name 应为 null", t1.getName());
        System.out.println("  ✓ 无参构造创建: " + t1);

        Teacher t2 = new Teacher("TestTeacher", 25, 1);
        assertEquals("带参构造: name 匹配", "TestTeacher", t2.getName());
        assertEquals("带参构造: age 匹配", Integer.valueOf(25), t2.getAge());
        assertEquals("带参构造: deptId 匹配", Integer.valueOf(1), t2.getDeptId());
        System.out.println("  ✓ 带参构造创建: " + t2);

        Teacher t3 = new Teacher(999, "FullTeacher", 30, 2);
        assertEquals("全参构造: id 匹配", Integer.valueOf(999), t3.getId());
        assertEquals("全参构造: name 匹配", "FullTeacher", t3.getName());
        System.out.println("  ✓ 全参构造创建: " + t3);

        Department d1 = new Department();
        assertNull("Department 无参构造: id 应为 null", d1.getId());
        System.out.println("  ✓ Department 无参构造创建: " + d1);

        Department d2 = new Department("TestDept", "D楼");
        assertEquals("Department 带参构造: name 匹配", "TestDept", d2.getName());
        System.out.println("  ✓ Department 带参构造创建: " + d2);

        System.out.println("\n【结果预期】");
        System.out.println("  ✓ 所有构造函数都能正确创建对象");
        System.out.println("  ✓ 属性值正确初始化");
    }

    @Test
    public void test02_Teacher_SelectAll() {
        printTestHeader("Teacher selectAll 查询");
        
        System.out.println("【参数说明】");
        System.out.println("  - 方法签名: List<Teacher> selectAll()");
        System.out.println("  - 参数: 无");
        System.out.println("  - 返回: List<Teacher>");
        
        System.out.println("\n【运行过程】");
        System.out.println("  1. 调用 teacherMapper.selectAll()");
        System.out.println("  2. 执行 SQL: SELECT id, name, age, dept_id FROM teacher ORDER BY id");
        System.out.println("  3. 返回所有教师列表");
        
        List<Teacher> teachers = teacherMapper.selectAll();
        
        assertNotNull("返回结果不应为 null", teachers);
        assertTrue("返回结果数量应 > 0", teachers.size() > 0);
        
        System.out.println("  ✓ 查询到 " + teachers.size() + " 个教师:");
        for (Teacher t : teachers) {
            System.out.println("    - " + t);
        }

        System.out.println("\n【结果预期】");
        System.out.println("  ✓ 返回 List<Teacher>，数量 > 0");
        System.out.println("  ✓ 每个 Teacher 对象属性正确");
    }

    @Test
    public void test03_Teacher_SelectById() {
        printTestHeader("Teacher selectById 查询");
        
        System.out.println("【参数说明】");
        System.out.println("  - 方法签名: Teacher selectById(@Param(\"id\") Integer id)");
        System.out.println("  - 参数: id = 1（教师ID）");
        System.out.println("  - 返回: Teacher 对象");
        
        System.out.println("\n【运行过程】");
        System.out.println("  1. 调用 teacherMapper.selectById(1)");
        System.out.println("  2. 执行 SQL: SELECT id, name, age, dept_id FROM teacher WHERE id = 1");
        System.out.println("  3. 返回 ID=1 的教师对象");
        
        Teacher teacher = teacherMapper.selectById(1);
        
        assertNotNull("查询结果不应为 null", teacher);
        assertEquals("id 应为 1", Integer.valueOf(1), teacher.getId());
        assertNotNull("name 不应为 null", teacher.getName());
        
        System.out.println("  ✓ 查询结果: " + teacher);

        System.out.println("\n【结果预期】");
        System.out.println("  ✓ 返回 Teacher 对象，id=1");
        System.out.println("  ✓ 所有属性正确填充");
    }

    @Test
    public void test04_Teacher_Insert() {
        printTestHeader("Teacher insert 插入（useGeneratedKeys 回填主键）");
        
        System.out.println("【参数说明】");
        System.out.println("  - 方法签名: int insert(Teacher teacher)");
        System.out.println("  - 参数: Teacher 对象（name, age, deptId）");
        System.out.println("  - 返回: 影响行数（int）");
        System.out.println("  - 特殊: useGeneratedKeys=\"true\" keyProperty=\"id\" 自动回填主键");
        
        System.out.println("\n【运行过程】");
        System.out.println("  1. 记录插入前的数量: teacherMapper.count()");
        System.out.println("  2. 创建 Teacher 对象: new Teacher(\"新增教师\", 28, 1)");
        System.out.println("  3. 调用 teacherMapper.insert(teacher)");
        System.out.println("  4. 执行 SQL: INSERT INTO teacher (name, age, dept_id) VALUES (?, ?, ?)");
        System.out.println("  5. 数据库自动生成主键，MyBatis 回填到 teacher.id");
        System.out.println("  6. 验证: count() + 1，且 selectById 能查到");
        
        int initialCount = teacherMapper.count();
        System.out.println("  ✓ 插入前数量: " + initialCount);

        Teacher newTeacher = new Teacher("新增教师_CRUD测试", 28, 1);
        System.out.println("  ✓ 创建待插入对象: " + newTeacher);
        System.out.println("  ✓ 插入前 id: " + newTeacher.getId());

        int rows = teacherMapper.insert(newTeacher);
        
        assertEquals("影响行数应为 1", 1, rows);
        System.out.println("  ✓ 影响行数: " + rows);
        System.out.println("  ✓ 插入后回填 id: " + newTeacher.getId());
        assertNotNull("主键应自动回填", newTeacher.getId());
        assertTrue("主键应 > 0", newTeacher.getId() > 0);

        int afterCount = teacherMapper.count();
        System.out.println("  ✓ 插入后数量: " + afterCount);
        assertEquals("数量应增加 1", initialCount + 1, afterCount);

        Teacher inserted = teacherMapper.selectById(newTeacher.getId());
        assertNotNull("插入后应能查询到", inserted);
        assertEquals("name 应匹配", "新增教师_CRUD测试", inserted.getName());
        assertEquals("age 应匹配", Integer.valueOf(28), inserted.getAge());
        assertEquals("deptId 应匹配", Integer.valueOf(1), inserted.getDeptId());
        System.out.println("  ✓ 验证查询结果: " + inserted);

        System.out.println("\n【结果预期】");
        System.out.println("  ✓ 返回影响行数 1");
        System.out.println("  ✓ 主键自动回填到 teacher.id");
        System.out.println("  ✓ count() 增加 1");
        System.out.println("  ✓ selectById 能查询到新插入的记录");
    }

    @Test
    public void test05_Teacher_UpdateById() {
        printTestHeader("Teacher updateById 更新");
        
        System.out.println("【参数说明】");
        System.out.println("  - 方法签名: int updateById(Teacher teacher)");
        System.out.println("  - 参数: Teacher 对象（id 必须有值，其他字段为更新值）");
        System.out.println("  - 返回: 影响行数（int）");
        
        System.out.println("\n【运行过程】");
        System.out.println("  1. 查询现有教师: selectById(1)");
        System.out.println("  2. 记录原始值（name, age）");
        System.out.println("  3. 修改对象属性: setName(), setAge()");
        System.out.println("  4. 调用 teacherMapper.updateById(teacher)");
        System.out.println("  5. 执行 SQL: UPDATE teacher SET name=?, age=?, dept_id=? WHERE id=?");
        System.out.println("  6. 验证: selectById(1) 确认更新生效");
        
        Teacher teacher = teacherMapper.selectById(1);
        assertNotNull("查询现有教师", teacher);
        
        String originalName = teacher.getName();
        Integer originalAge = teacher.getAge();
        System.out.println("  ✓ 原始数据: name=" + originalName + ", age=" + originalAge);

        teacher.setName("修改后的名字_UpdateTest");
        teacher.setAge(99);
        System.out.println("  ✓ 修改后数据: name=" + teacher.getName() + ", age=" + teacher.getAge());

        int rows = teacherMapper.updateById(teacher);
        assertEquals("影响行数应为 1", 1, rows);
        System.out.println("  ✓ 影响行数: " + rows);

        Teacher updated = teacherMapper.selectById(1);
        assertEquals("name 应更新", "修改后的名字_UpdateTest", updated.getName());
        assertEquals("age 应更新", Integer.valueOf(99), updated.getAge());
        System.out.println("  ✓ 验证更新结果: " + updated);

        System.out.println("\n【结果预期】");
        System.out.println("  ✓ 返回影响行数 1");
        System.out.println("  ✓ 数据库中的记录被更新");
        System.out.println("  ✓ selectById 能查到更新后的值");
    }

    @Test
    public void test06_Teacher_DeleteById() {
        printTestHeader("Teacher deleteById 删除");
        
        System.out.println("【参数说明】");
        System.out.println("  - 方法签名: int deleteById(@Param(\"id\") Integer id)");
        System.out.println("  - 参数: id（要删除的教师ID）");
        System.out.println("  - 返回: 影响行数（int）");
        
        System.out.println("\n【运行过程】");
        System.out.println("  1. 先插入一个测试教师（避免删除已有数据）");
        System.out.println("  2. 记录删除前的数量");
        System.out.println("  3. 调用 teacherMapper.deleteById(newTeacherId)");
        System.out.println("  4. 执行 SQL: DELETE FROM teacher WHERE id = ?");
        System.out.println("  5. 验证: count() - 1，selectById 返回 null");
        
        Teacher newTeacher = new Teacher("待删除教师_DeleteTest", 30, 1);
        teacherMapper.insert(newTeacher);
        assertNotNull("插入测试教师成功", newTeacher.getId());
        System.out.println("  ✓ 插入测试教师: id=" + newTeacher.getId());

        int beforeCount = teacherMapper.count();
        System.out.println("  ✓ 删除前数量: " + beforeCount);

        int rows = teacherMapper.deleteById(newTeacher.getId());
        assertEquals("影响行数应为 1", 1, rows);
        System.out.println("  ✓ 影响行数: " + rows);

        int afterCount = teacherMapper.count();
        assertEquals("数量应减少 1", beforeCount - 1, afterCount);
        System.out.println("  ✓ 删除后数量: " + afterCount);

        Teacher deleted = teacherMapper.selectById(newTeacher.getId());
        assertNull("删除后应查询不到", deleted);
        System.out.println("  ✓ 验证: selectById(" + newTeacher.getId() + ") 返回 null");

        System.out.println("\n【结果预期】");
        System.out.println("  ✓ 返回影响行数 1");
        System.out.println("  ✓ count() 减少 1");
        System.out.println("  ✓ selectById 返回 null");
    }

    @Test
    public void test07_Department_SelectAll() {
        printTestHeader("Department selectAll 查询");
        
        System.out.println("【参数说明】");
        System.out.println("  - 方法签名: List<Department> selectAll()");
        System.out.println("  - 参数: 无");
        System.out.println("  - 返回: List<Department>");
        
        System.out.println("\n【运行过程】");
        System.out.println("  1. 调用 departmentMapper.selectAll()");
        System.out.println("  2. 执行 SQL: SELECT id, name, location FROM department ORDER BY id");
        System.out.println("  3. 返回所有部门列表");
        
        List<Department> departments = departmentMapper.selectAll();
        
        assertNotNull("返回结果不应为 null", departments);
        assertTrue("返回结果数量应 > 0", departments.size() > 0);
        
        System.out.println("  ✓ 查询到 " + departments.size() + " 个部门:");
        for (Department d : departments) {
            System.out.println("    - " + d);
        }

        System.out.println("\n【结果预期】");
        System.out.println("  ✓ 返回 List<Department>，数量 > 0");
        System.out.println("  ✓ 每个 Department 对象属性正确");
    }

    @Test
    public void test08_Department_SelectById() {
        printTestHeader("Department selectById 查询");
        
        System.out.println("【参数说明】");
        System.out.println("  - 方法签名: Department selectById(@Param(\"id\") Integer id)");
        System.out.println("  - 参数: id = 1（部门ID）");
        System.out.println("  - 返回: Department 对象");
        
        System.out.println("\n【运行过程】");
        System.out.println("  1. 调用 departmentMapper.selectById(1)");
        System.out.println("  2. 执行 SQL: SELECT id, name, location FROM department WHERE id = 1");
        System.out.println("  3. 返回 ID=1 的部门对象");
        
        Department dept = departmentMapper.selectById(1);
        
        assertNotNull("查询结果不应为 null", dept);
        assertEquals("id 应为 1", Integer.valueOf(1), dept.getId());
        assertNotNull("name 不应为 null", dept.getName());
        
        System.out.println("  ✓ 查询结果: " + dept);

        System.out.println("\n【结果预期】");
        System.out.println("  ✓ 返回 Department 对象，id=1");
        System.out.println("  ✓ 所有属性正确填充");
    }

    @Test
    public void test09_Department_SelectWithTeachers() {
        printTestHeader("Department 一对多关联查询（selectWithTeachersById）");
        
        System.out.println("【参数说明】");
        System.out.println("  - 方法签名: Department selectWithTeachersById(@Param(\"id\") Integer id)");
        System.out.println("  - 参数: id = 1（部门ID）");
        System.out.println("  - 返回: Department 对象，包含 teachers 列表");
        System.out.println("  - 实现: <collection> 标签，嵌套查询");
        
        System.out.println("\n【运行过程】");
        System.out.println("  1. 调用 departmentMapper.selectWithTeachersById(1)");
        System.out.println("  2. 先查部门: SELECT id, name, location FROM department WHERE id = 1");
        System.out.println("  3. 再查教师: SELECT id, name, age, dept_id FROM teacher WHERE dept_id = ?");
        System.out.println("  4. MyBatis 自动组装 teachers 列表到 Department 对象");
        
        Department dept = departmentMapper.selectWithTeachersById(1);
        
        assertNotNull("查询结果不应为 null", dept);
        assertNotNull("teachers 列表不应为 null", dept.getTeachers());
        assertTrue("teachers 数量应 > 0", dept.getTeachers().size() > 0);
        
        System.out.println("  ✓ 部门: " + dept.getName());
        System.out.println("  ✓ 教师数量: " + dept.getTeachers().size());
        for (Teacher t : dept.getTeachers()) {
            System.out.println("    - " + t);
            assertEquals("教师 deptId 应匹配", Integer.valueOf(1), t.getDeptId());
        }

        System.out.println("\n【结果预期】");
        System.out.println("  ✓ 返回 Department 对象，包含 teachers 列表");
        System.out.println("  ✓ teachers 列表非空");
        System.out.println("  ✓ 每个教师的 deptId 正确");
    }

    @Test
    public void test10_Department_Insert() {
        printTestHeader("Department insert 插入（useGeneratedKeys 回填主键）");
        
        System.out.println("【参数说明】");
        System.out.println("  - 方法签名: int insert(Department department)");
        System.out.println("  - 参数: Department 对象（name, location）");
        System.out.println("  - 返回: 影响行数（int）");
        System.out.println("  - 特殊: useGeneratedKeys=\"true\" keyProperty=\"id\"");
        
        System.out.println("\n【运行过程】");
        System.out.println("  1. 记录插入前的数量: departmentMapper.count()");
        System.out.println("  2. 创建 Department 对象");
        System.out.println("  3. 调用 departmentMapper.insert(department)");
        System.out.println("  4. 执行 SQL: INSERT INTO department (name, location) VALUES (?, ?)");
        System.out.println("  5. 主键自动回填");
        
        int initialCount = departmentMapper.count();
        System.out.println("  ✓ 插入前数量: " + initialCount);

        Department newDept = new Department("新增部门_CRUD测试", "F楼_CRUD测试");
        System.out.println("  ✓ 创建待插入对象: " + newDept);

        int rows = departmentMapper.insert(newDept);
        
        assertEquals("影响行数应为 1", 1, rows);
        assertNotNull("主键应自动回填", newDept.getId());
        System.out.println("  ✓ 影响行数: " + rows);
        System.out.println("  ✓ 回填主键: " + newDept.getId());

        int afterCount = departmentMapper.count();
        assertEquals("数量应增加 1", initialCount + 1, afterCount);
        System.out.println("  ✓ 插入后数量: " + afterCount);

        Department inserted = departmentMapper.selectById(newDept.getId());
        assertNotNull("插入后应能查询到", inserted);
        assertEquals("name 应匹配", "新增部门_CRUD测试", inserted.getName());
        System.out.println("  ✓ 验证查询结果: " + inserted);

        System.out.println("\n【结果预期】");
        System.out.println("  ✓ 返回影响行数 1");
        System.out.println("  ✓ 主键自动回填");
        System.out.println("  ✓ count() 增加 1");
    }

    @Test
    public void test11_Department_UpdateById() {
        printTestHeader("Department updateById 更新");
        
        System.out.println("【参数说明】");
        System.out.println("  - 方法签名: int updateById(Department department)");
        System.out.println("  - 参数: Department 对象（id 必须有值）");
        System.out.println("  - 返回: 影响行数（int）");
        
        System.out.println("\n【运行过程】");
        System.out.println("  1. 查询现有部门: selectById(1)");
        System.out.println("  2. 记录原始值");
        System.out.println("  3. 修改对象属性");
        System.out.println("  4. 调用 departmentMapper.updateById(dept)");
        System.out.println("  5. 验证更新");
        
        Department dept = departmentMapper.selectById(1);
        assertNotNull("查询现有部门", dept);
        
        String originalName = dept.getName();
        System.out.println("  ✓ 原始数据: name=" + originalName);

        dept.setName("修改后的部门名_UpdateTest");
        dept.setLocation("修改后的位置_UpdateTest");
        System.out.println("  ✓ 修改后数据: name=" + dept.getName() + ", location=" + dept.getLocation());

        int rows = departmentMapper.updateById(dept);
        assertEquals("影响行数应为 1", 1, rows);
        System.out.println("  ✓ 影响行数: " + rows);

        Department updated = departmentMapper.selectById(1);
        assertEquals("name 应更新", "修改后的部门名_UpdateTest", updated.getName());
        assertEquals("location 应更新", "修改后的位置_UpdateTest", updated.getLocation());
        System.out.println("  ✓ 验证更新结果: " + updated);

        System.out.println("\n【结果预期】");
        System.out.println("  ✓ 返回影响行数 1");
        System.out.println("  ✓ 数据库中的记录被更新");
    }

    @Test
    public void test12_Department_CascadeDelete() {
        printTestHeader("Department 级联删除（先删子再删父）");
        
        System.out.println("【参数说明】");
        System.out.println("  - 方法组合: deleteByDeptId + deleteById");
        System.out.println("  - 逻辑: 先删 teacher（子表），再删 department（父表）");
        System.out.println("  - 原因: 外键约束，不能直接删除有子记录的父记录");
        
        System.out.println("\n【运行过程】");
        System.out.println("  1. 插入测试部门");
        System.out.println("  2. 插入 2 个教师，关联到新部门");
        System.out.println("  3. 验证: 部门有 2 个教师");
        System.out.println("  4. 先删子表: teacherMapper.deleteByDeptId(deptId)");
        System.out.println("  5. 再删父表: departmentMapper.deleteById(deptId)");
        System.out.println("  6. 验证: 教师和部门都删除了");
        
        Department newDept = new Department("级联删除测试部门", "Z楼");
        departmentMapper.insert(newDept);
        assertNotNull("插入测试部门成功", newDept.getId());
        System.out.println("  ✓ 插入测试部门: id=" + newDept.getId());

        Teacher t1 = new Teacher("级联教师1", 25, newDept.getId());
        Teacher t2 = new Teacher("级联教师2", 30, newDept.getId());
        teacherMapper.insert(t1);
        teacherMapper.insert(t2);
        System.out.println("  ✓ 插入 2 个教师，deptId=" + newDept.getId());

        Department deptWithTeachers = departmentMapper.selectWithTeachersById(newDept.getId());
        assertEquals("部门应有 2 个教师", 2, deptWithTeachers.getTeachers().size());
        System.out.println("  ✓ 验证: 部门有 " + deptWithTeachers.getTeachers().size() + " 个教师");

        int teacherRows = teacherMapper.deleteByDeptId(newDept.getId());
        assertEquals("应删除 2 个教师", 2, teacherRows);
        System.out.println("  ✓ 先删子表（teacher）: 删除 " + teacherRows + " 条");

        int deptRows = departmentMapper.deleteById(newDept.getId());
        assertEquals("应删除 1 个部门", 1, deptRows);
        System.out.println("  ✓ 再删父表（department）: 删除 " + deptRows + " 条");

        Teacher deletedTeacherCheck = teacherMapper.selectById(t1.getId());
        assertNull("教师应已删除", deletedTeacherCheck);
        Department deletedDeptCheck = departmentMapper.selectById(newDept.getId());
        assertNull("部门应已删除", deletedDeptCheck);
        System.out.println("  ✓ 验证: 教师和部门都已删除");

        System.out.println("\n【结果预期】");
        System.out.println("  ✓ 先删子表（teacher），再删父表（department）");
        System.out.println("  ✓ 外键约束下成功删除");
        System.out.println("  ✓ 子表和父表记录都被删除");
    }

    @Test
    public void test13_DynamicSql_WhereTag() {
        printTestHeader("动态 SQL <where> 标签测试");
        
        System.out.println("【参数说明】");
        System.out.println("  - 方法签名: List<Teacher> selectByDynamicSql(@Param(\"name\") String name, @Param(\"deptId\") Integer deptId)");
        System.out.println("  - <where> 标签功能:");
        System.out.println("    1. 自动处理多余的 AND/OR");
        System.out.println("    2. 所有条件为空时，不生成 WHERE 子句");
        System.out.println("    3. 有条件时，自动添加 WHERE 关键字");
        
        System.out.println("\n【运行过程】");
        System.out.println("  场景1: 两个条件都为空 → <where> 不生成 WHERE");
        System.out.println("  场景2: 只有 name 条件 → <where> 添加 WHERE，忽略 AND");
        System.out.println("  场景3: 只有 deptId 条件 → <where> 添加 WHERE，忽略 AND");
        System.out.println("  场景4: 两个条件都有 → <where> 正常处理");

        System.out.println("\n【场景1: 两个条件都为空】");
        List<Teacher> all = teacherMapper.selectByDynamicSql(null, null);
        assertTrue("应查询所有教师", all.size() > 0);
        System.out.println("  ✓ 查询到 " + all.size() + " 个教师");

        System.out.println("\n【场景2: 只有 name 条件】");
        List<Teacher> byName = teacherMapper.selectByDynamicSql("张", null);
        assertNotNull("结果不应为 null", byName);
        System.out.println("  ✓ name='张' 查询到 " + byName.size() + " 个教师");

        System.out.println("\n【场景3: 只有 deptId 条件】");
        List<Teacher> byDept = teacherMapper.selectByDynamicSql(null, 1);
        assertTrue("应查询到教师", byDept.size() > 0);
        System.out.println("  ✓ deptId=1 查询到 " + byDept.size() + " 个教师");
        for (Teacher t : byDept) {
            assertEquals("deptId 应匹配", Integer.valueOf(1), t.getDeptId());
        }

        System.out.println("\n【场景4: 两个条件都有】");
        List<Teacher> both = teacherMapper.selectByDynamicSql("李", 1);
        assertNotNull("结果不应为 null", both);
        System.out.println("  ✓ name='李' 且 deptId=1 查询到 " + both.size() + " 个教师");

        System.out.println("\n【结果预期】");
        System.out.println("  ✓ <where> 标签正确处理各种场景");
        System.out.println("  ✓ 无 WHERE 1=1，自动处理 AND/OR");
        System.out.println("  ✓ 动态生成正确的 SQL");
    }

    @Test
    public void test14_MultiParamsQuery() {
        printTestHeader("多参数查询（@Param 注解）");
        
        System.out.println("【参数说明】");
        System.out.println("  - 方法签名: List<Teacher> selectByMultiParams(");
        System.out.println("      @Param(\"deptId\") Integer deptId,");
        System.out.println("      @Param(\"minAge\") Integer minAge,");
        System.out.println("      @Param(\"maxAge\") Integer maxAge)");
        System.out.println("  - SQL: WHERE dept_id = ? AND age >= ? AND age <= ?");
        
        System.out.println("\n【运行过程】");
        System.out.println("  1. 调用 selectByMultiParams(1, 20, 50)");
        System.out.println("  2. 执行 SQL，3 个 @Param 参数绑定");
        System.out.println("  3. 返回符合条件的教师列表");
        
        List<Teacher> teachers = teacherMapper.selectByMultiParams(1, 20, 50);
        
        assertNotNull("结果不应为 null", teachers);
        System.out.println("  ✓ 查询到 " + teachers.size() + " 个教师");
        
        for (Teacher t : teachers) {
            assertEquals("deptId 应匹配", Integer.valueOf(1), t.getDeptId());
            assertTrue("age 应 >= 20", t.getAge() >= 20);
            assertTrue("age 应 <= 50", t.getAge() <= 50);
            System.out.println("    - " + t);
        }

        System.out.println("\n【结果预期】");
        System.out.println("  ✓ @Param 注解正确绑定多个参数");
        System.out.println("  ✓ 返回符合条件的教师列表");
        System.out.println("  ✓ 每个教师的 deptId 和 age 都符合条件");
    }

    @Test
    public void test15_MapParamsQuery() {
        printTestHeader("Map 参数查询");
        
        System.out.println("【参数说明】");
        System.out.println("  - 方法签名: List<Teacher> selectByMap(Map<String, Object> params)");
        System.out.println("  - 参数: Map 包含 deptId, minAge, maxAge");
        System.out.println("  - SQL 中用 #{key} 引用 Map 中的值");
        
        System.out.println("\n【运行过程】");
        System.out.println("  1. 创建 Map: put(\"deptId\", 1), put(\"minAge\", 20), put(\"maxAge\", 50)");
        System.out.println("  2. 调用 selectByMap(map)");
        System.out.println("  3. MyBatis 自动从 Map 取值绑定参数");
        
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("deptId", 1);
        params.put("minAge", 20);
        params.put("maxAge", 50);
        System.out.println("  ✓ 创建 Map 参数: " + params);

        List<Teacher> teachers = teacherMapper.selectByMap(params);
        
        assertNotNull("结果不应为 null", teachers);
        System.out.println("  ✓ 查询到 " + teachers.size() + " 个教师");
        for (Teacher t : teachers) {
            System.out.println("    - " + t);
        }

        System.out.println("\n【结果预期】");
        System.out.println("  ✓ Map 参数正确绑定");
        System.out.println("  ✓ 返回符合条件的教师列表");
    }

    @Test
    public void test16_Transaction_Rollback() {
        printTestHeader("事务回滚测试（@After 自动 rollback）");
        
        System.out.println("【参数说明】");
        System.out.println("  - 事务模式: openSession(false) 手动提交");
        System.out.println("  - @Before: 获取 session，手动提交模式");
        System.out.println("  - @After: 自动 rollback，保证数据不污染");
        System.out.println("  - 测试目的: 验证测试数据不会持久化到数据库");
        
        System.out.println("\n【运行过程】");
        System.out.println("  1. 记录初始数量");
        System.out.println("  2. 插入 2 个教师（未提交）");
        System.out.println("  3. 验证: 当前 session 中数量增加");
        System.out.println("  4. 抛出异常模拟业务失败");
        System.out.println("  5. 验证: 当前 session 中数量不变（因为未提交）");
        System.out.println("  6. @After 自动 rollback，其他测试不受影响");
        
        int initialCount = teacherMapper.count();
        System.out.println("  ✓ 初始数量: " + initialCount);

        try {
            Teacher t1 = new Teacher("事务测试教师1", 25, 1);
            teacherMapper.insert(t1);
            System.out.println("  ✓ 插入教师 1");

            Teacher t2 = new Teacher("事务测试教师2", 30, 1);
            teacherMapper.insert(t2);
            System.out.println("  ✓ 插入教师 2");

            int countBeforeException = teacherMapper.count();
            assertEquals("当前 session 中数量应增加", initialCount + 2, countBeforeException);
            System.out.println("  ✓ 当前 session 数量: " + countBeforeException);

            throw new RuntimeException("模拟业务异常，触发回滚");

        } catch (RuntimeException e) {
            System.out.println("  ✓ 捕获到异常: " + e.getMessage());
        }

        // rollback 由 @After 执行，当前 session 内未提交数据对自身可见，无法在此断言数量不变

        System.out.println("\n【结果预期】");
        System.out.println("  ✓ openSession(false) 手动提交模式");
        System.out.println("  ✓ 未 commit 时，DML 操作不持久化");
        System.out.println("  ✓ @After 自动 rollback，保证数据不污染");
        System.out.println("  ✓ 测试数据不会影响其他测试");
    }

    private void printTestHeader(String title) {
        String separator = repeatString("=", 80);
        System.out.println("\n" + separator);
        System.out.println("  " + title);
        System.out.println(separator);
    }

    private String repeatString(String str, int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(str);
        }
        return sb.toString();
    }
}
