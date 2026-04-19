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
        assertNull(t1.getAge());
        assertNull(t1.getDeptId());

        Teacher t2 = new Teacher("TestTeacher", 25, 1);
        assertNull(t2.getId());
        assertEquals("TestTeacher", t2.getName());
        assertEquals(Integer.valueOf(25), t2.getAge());
        assertEquals(Integer.valueOf(1), t2.getDeptId());

        Teacher t3 = new Teacher(999, "FullTeacher", 30, 2);
        assertEquals(Integer.valueOf(999), t3.getId());
        assertEquals("FullTeacher", t3.getName());
        assertEquals(Integer.valueOf(30), t3.getAge());
        assertEquals(Integer.valueOf(2), t3.getDeptId());

        Department d1 = new Department();
        assertNull(d1.getId());
        assertNull(d1.getName());
        assertNull(d1.getLocation());
        assertNull(d1.getTeachers());

        Department d2 = new Department("TestDept", "D楼");
        assertNull(d2.getId());
        assertEquals("TestDept", d2.getName());
        assertEquals("D楼", d2.getLocation());

        Department d3 = new Department(888, "FullDept", "E楼");
        assertEquals(Integer.valueOf(888), d3.getId());
        assertEquals("FullDept", d3.getName());
        assertEquals("E楼", d3.getLocation());
    }

    @Test
    public void test02_TeacherSelectAll() {
        List<Teacher> teachers = teacherMapper.selectAll();

        assertNotNull(teachers);
        assertEquals(7, teachers.size());

        Teacher t1 = teachers.get(0);
        assertEquals(Integer.valueOf(1), t1.getId());
        assertEquals("张三", t1.getName());
        assertEquals(Integer.valueOf(35), t1.getAge());
        assertEquals(Integer.valueOf(1), t1.getDeptId());

        Teacher t2 = teachers.get(1);
        assertEquals(Integer.valueOf(2), t2.getId());
        assertEquals("李四", t2.getName());
        assertEquals(Integer.valueOf(42), t2.getAge());

        Teacher t7 = teachers.get(6);
        assertEquals(Integer.valueOf(7), t7.getId());
        assertEquals("周九", t7.getName());
        assertEquals(Integer.valueOf(50), t7.getAge());
        assertEquals(Integer.valueOf(3), t7.getDeptId());
    }

    @Test
    public void test03_TeacherSelectById() {
        Teacher teacher = teacherMapper.selectById(1);

        assertNotNull(teacher);
        assertEquals(Integer.valueOf(1), teacher.getId());
        assertEquals("张三", teacher.getName());
        assertEquals(Integer.valueOf(35), teacher.getAge());
        assertEquals(Integer.valueOf(1), teacher.getDeptId());

        Teacher teacher5 = teacherMapper.selectById(5);
        assertNotNull(teacher5);
        assertEquals("钱七", teacher5.getName());
        assertEquals(Integer.valueOf(45), teacher5.getAge());
        assertEquals(Integer.valueOf(2), teacher5.getDeptId());
    }

    @Test
    public void test04_TeacherSelectById_NotFound() {
        Teacher notExist = teacherMapper.selectById(99999);
        assertNull(notExist);

        Teacher notExist2 = teacherMapper.selectById(-1);
        assertNull(notExist2);
    }

    @Test
    public void test05_TeacherInsert() {
        int initialCount = teacherMapper.count();
        assertEquals(7, initialCount);

        Teacher newTeacher = new Teacher("新增教师", 28, 1);
        int rows = teacherMapper.insert(newTeacher);

        assertEquals(1, rows);
        assertNotNull(newTeacher.getId());
        assertTrue(newTeacher.getId() > 7);

        int afterCount = teacherMapper.count();
        assertEquals(8, afterCount);

        Teacher inserted = teacherMapper.selectById(newTeacher.getId());
        assertNotNull(inserted);
        assertEquals("新增教师", inserted.getName());
        assertEquals(Integer.valueOf(28), inserted.getAge());
        assertEquals(Integer.valueOf(1), inserted.getDeptId());
    }

    @Test
    public void test06_TeacherUpdateById() {
        Teacher teacher = teacherMapper.selectById(1);
        assertNotNull(teacher);
        assertEquals("张三", teacher.getName());
        assertEquals(Integer.valueOf(35), teacher.getAge());

        teacher.setName("修改后的张三");
        teacher.setAge(99);
        teacher.setDeptId(2);

        int rows = teacherMapper.updateById(teacher);
        assertEquals(1, rows);

        Teacher updated = teacherMapper.selectById(1);
        assertEquals("修改后的张三", updated.getName());
        assertEquals(Integer.valueOf(99), updated.getAge());
        assertEquals(Integer.valueOf(2), updated.getDeptId());
    }

    @Test
    public void test07_TeacherDeleteById() {
        Teacher newTeacher = new Teacher("待删除教师", 30, 1);
        teacherMapper.insert(newTeacher);
        assertNotNull(newTeacher.getId());

        int beforeCount = teacherMapper.count();
        assertEquals(8, beforeCount);

        int rows = teacherMapper.deleteById(newTeacher.getId());
        assertEquals(1, rows);

        int afterCount = teacherMapper.count();
        assertEquals(7, afterCount);

        Teacher deleted = teacherMapper.selectById(newTeacher.getId());
        assertNull(deleted);
    }

    @Test
    public void test08_DepartmentSelectAll() {
        List<Department> departments = departmentMapper.selectAll();

        assertNotNull(departments);
        assertEquals(3, departments.size());

        Department d1 = departments.get(0);
        assertEquals(Integer.valueOf(1), d1.getId());
        assertEquals("计算机学院", d1.getName());
        assertEquals("A楼", d1.getLocation());

        Department d2 = departments.get(1);
        assertEquals(Integer.valueOf(2), d2.getId());
        assertEquals("数学学院", d2.getName());
        assertEquals("B楼", d2.getLocation());

        Department d3 = departments.get(2);
        assertEquals(Integer.valueOf(3), d3.getId());
        assertEquals("外语学院", d3.getName());
        assertEquals("C楼", d3.getLocation());
    }

    @Test
    public void test09_DepartmentSelectById() {
        Department dept1 = departmentMapper.selectById(1);
        assertNotNull(dept1);
        assertEquals(Integer.valueOf(1), dept1.getId());
        assertEquals("计算机学院", dept1.getName());
        assertEquals("A楼", dept1.getLocation());

        Department dept2 = departmentMapper.selectById(2);
        assertNotNull(dept2);
        assertEquals("数学学院", dept2.getName());
        assertEquals("B楼", dept2.getLocation());

        Department dept3 = departmentMapper.selectById(3);
        assertNotNull(dept3);
        assertEquals("外语学院", dept3.getName());
        assertEquals("C楼", dept3.getLocation());
    }

    @Test
    public void test10_DepartmentSelectById_NotFound() {
        Department notExist = departmentMapper.selectById(99999);
        assertNull(notExist);

        Department notExist2 = departmentMapper.selectById(-1);
        assertNull(notExist2);
    }

    @Test
    public void test11_DepartmentOneToManyAssociation() {
        Department dept1 = departmentMapper.selectWithTeachersById(1);

        assertNotNull(dept1);
        assertEquals("计算机学院", dept1.getName());
        assertEquals("A楼", dept1.getLocation());

        assertNotNull(dept1.getTeachers());
        assertEquals(3, dept1.getTeachers().size());

        List<Teacher> teachers = dept1.getTeachers();
        boolean foundZhangSan = false;
        boolean foundLiSi = false;
        boolean foundWangWu = false;

        for (Teacher t : teachers) {
            assertEquals(Integer.valueOf(1), t.getDeptId());
            if ("张三".equals(t.getName())) {
                assertEquals(Integer.valueOf(35), t.getAge());
                foundZhangSan = true;
            } else if ("李四".equals(t.getName())) {
                assertEquals(Integer.valueOf(42), t.getAge());
                foundLiSi = true;
            } else if ("王五".equals(t.getName())) {
                assertEquals(Integer.valueOf(28), t.getAge());
                foundWangWu = true;
            }
        }

        assertTrue(foundZhangSan);
        assertTrue(foundLiSi);
        assertTrue(foundWangWu);

        Department dept2 = departmentMapper.selectWithTeachersById(2);
        assertNotNull(dept2);
        assertEquals(2, dept2.getTeachers().size());

        Department dept3 = departmentMapper.selectWithTeachersById(3);
        assertNotNull(dept3);
        assertEquals(2, dept3.getTeachers().size());
    }

    @Test
    public void test12_DepartmentInsert() {
        int initialCount = departmentMapper.count();
        assertEquals(3, initialCount);

        Department newDept = new Department("新增部门", "F楼");
        int rows = departmentMapper.insert(newDept);

        assertEquals(1, rows);
        assertNotNull(newDept.getId());
        assertTrue(newDept.getId() > 3);

        int afterCount = departmentMapper.count();
        assertEquals(4, afterCount);

        Department inserted = departmentMapper.selectById(newDept.getId());
        assertNotNull(inserted);
        assertEquals("新增部门", inserted.getName());
        assertEquals("F楼", inserted.getLocation());
    }

    @Test
    public void test13_DepartmentUpdateById() {
        Department dept = departmentMapper.selectById(1);
        assertNotNull(dept);
        assertEquals("计算机学院", dept.getName());
        assertEquals("A楼", dept.getLocation());

        dept.setName("修改后的计算机学院");
        dept.setLocation("修改后的A楼");

        int rows = departmentMapper.updateById(dept);
        assertEquals(1, rows);

        Department updated = departmentMapper.selectById(1);
        assertEquals("修改后的计算机学院", updated.getName());
        assertEquals("修改后的A楼", updated.getLocation());
    }

    @Test
    public void test14_DepartmentCascadeDelete() {
        Department newDept = new Department("级联删除测试部门", "Z楼");
        departmentMapper.insert(newDept);
        assertNotNull(newDept.getId());

        Teacher t1 = new Teacher("级联教师1", 25, newDept.getId());
        Teacher t2 = new Teacher("级联教师2", 30, newDept.getId());
        teacherMapper.insert(t1);
        teacherMapper.insert(t2);

        Department deptWithTeachers = departmentMapper.selectWithTeachersById(newDept.getId());
        assertEquals(2, deptWithTeachers.getTeachers().size());

        int teacherRows = teacherMapper.deleteByDeptId(newDept.getId());
        assertEquals(2, teacherRows);

        int deptRows = departmentMapper.deleteById(newDept.getId());
        assertEquals(1, deptRows);

        Teacher deletedTeacher1 = teacherMapper.selectById(t1.getId());
        assertNull(deletedTeacher1);

        Teacher deletedTeacher2 = teacherMapper.selectById(t2.getId());
        assertNull(deletedTeacher2);

        Department deletedDept = departmentMapper.selectById(newDept.getId());
        assertNull(deletedDept);
    }

    @Test
    public void test15_DynamicSqlWhereTag() {
        List<Teacher> all = teacherMapper.selectByDynamicSql(null, null);
        assertEquals(7, all.size());

        List<Teacher> byName = teacherMapper.selectByDynamicSql("张", null);
        assertEquals(1, byName.size());
        assertEquals("张三", byName.get(0).getName());
        assertEquals(Integer.valueOf(35), byName.get(0).getAge());

        List<Teacher> byDept = teacherMapper.selectByDynamicSql(null, 1);
        assertEquals(3, byDept.size());
        for (Teacher t : byDept) {
            assertEquals(Integer.valueOf(1), t.getDeptId());
        }

        List<Teacher> byNameAndDept = teacherMapper.selectByDynamicSql("李", 1);
        assertEquals(1, byNameAndDept.size());
        assertEquals("李四", byNameAndDept.get(0).getName());
        assertEquals(Integer.valueOf(1), byNameAndDept.get(0).getDeptId());

        List<Teacher> noMatch = teacherMapper.selectByDynamicSql("不存在的名字", null);
        assertEquals(0, noMatch.size());
    }

    @Test
    public void test16_MultiParamsQuery() {
        List<Teacher> teachers = teacherMapper.selectByMultiParams(1, 30, 50);

        assertNotNull(teachers);
        assertEquals(2, teachers.size());

        for (Teacher t : teachers) {
            assertEquals(Integer.valueOf(1), t.getDeptId());
            assertTrue(t.getAge() >= 30);
            assertTrue(t.getAge() <= 50);
        }

        List<Teacher> teachers2 = teacherMapper.selectByMultiParams(1, 20, 50);
        assertEquals(3, teachers2.size());

        List<Teacher> noMatch = teacherMapper.selectByMultiParams(1, 100, 200);
        assertEquals(0, noMatch.size());
    }

    @Test
    public void test17_SelectByMapParams() {
        java.util.Map<String, Object> params = new java.util.HashMap<String, Object>();
        params.put("deptId", 2);
        params.put("minAge", 40);
        params.put("maxAge", 50);

        List<Teacher> teachers = teacherMapper.selectByMap(params);

        assertNotNull(teachers);
        assertEquals(1, teachers.size());
        assertEquals("钱七", teachers.get(0).getName());
        assertEquals(Integer.valueOf(45), teachers.get(0).getAge());
        assertEquals(Integer.valueOf(2), teachers.get(0).getDeptId());
    }

    @Test
    public void test18_SelectByDeptId() {
        List<Teacher> dept1Teachers = teacherMapper.selectByDeptId(1);
        assertEquals(3, dept1Teachers.size());

        List<Teacher> dept2Teachers = teacherMapper.selectByDeptId(2);
        assertEquals(2, dept2Teachers.size());

        List<Teacher> dept3Teachers = teacherMapper.selectByDeptId(3);
        assertEquals(2, dept3Teachers.size());

        List<Teacher> noTeachers = teacherMapper.selectByDeptId(999);
        assertEquals(0, noTeachers.size());
    }

    @Test
    public void test19_CountMethods() {
        int teacherCount = teacherMapper.count();
        assertEquals(7, teacherCount);

        int deptCount = departmentMapper.count();
        assertEquals(3, deptCount);
    }

    @Test
    public void test20_TransactionRollback() {
        int initialCount = teacherMapper.count();
        assertEquals(7, initialCount);

        Teacher t1 = new Teacher("事务测试教师1", 25, 1);
        Teacher t2 = new Teacher("事务测试教师2", 30, 1);
        teacherMapper.insert(t1);
        teacherMapper.insert(t2);

        int countBeforeRollback = teacherMapper.count();
        assertEquals(9, countBeforeRollback);

        sqlSession.rollback();

        int countAfterRollback = teacherMapper.count();
        assertEquals(7, countAfterRollback);

        Teacher deleted1 = teacherMapper.selectById(t1.getId());
        assertNull(deleted1);

        Teacher deleted2 = teacherMapper.selectById(t2.getId());
        assertNull(deleted2);
    }

    @Test
    public void test21_ExecuteQueryTemplate() {
        List<Teacher> teachers = MyBatisUtil.executeQuery(session -> {
            TeacherMapper mapper = session.getMapper(TeacherMapper.class);
            return mapper.selectByDeptId(1);
        });

        assertNotNull(teachers);
        assertEquals(3, teachers.size());

        for (Teacher t : teachers) {
            assertEquals(Integer.valueOf(1), t.getDeptId());
        }
    }

    @Test
    public void test22_ExecuteTransactionTemplate() {
        int initialCount = teacherMapper.count();
        assertEquals(7, initialCount);

        Integer newTeacherId = MyBatisUtil.executeTransaction(session -> {
            TeacherMapper mapper = session.getMapper(TeacherMapper.class);
            Teacher t = new Teacher("事务模板测试", 22, 2);
            mapper.insert(t);
            return t.getId();
        });

        int afterCount = teacherMapper.count();
        assertEquals(8, afterCount);

        Teacher inserted = teacherMapper.selectById(newTeacherId);
        assertNotNull(inserted);
        assertEquals("事务模板测试", inserted.getName());
        assertEquals(Integer.valueOf(22), inserted.getAge());
        assertEquals(Integer.valueOf(2), inserted.getDeptId());

        sqlSession.rollback();

        int afterRollback = teacherMapper.count();
        assertEquals(7, afterRollback);
    }
}
