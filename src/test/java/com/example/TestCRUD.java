package com.example;

import com.example.constant.Constants;
import com.example.entity.Department;
import com.example.entity.Teacher;
import com.example.mapper.DepartmentMapper;
import com.example.mapper.TeacherMapper;
import com.example.util.MapBuilder;
import com.example.util.MyBatisUtil;
import org.apache.ibatis.session.SqlSession;
import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import java.util.List;
import java.util.Map;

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

        Teacher t2 = Teacher.builder()
                .name("TestTeacher")
                .age(25)
                .deptId(Constants.DepartmentId.COMPUTER)
                .build();
        assertNull(t2.getId());
        assertEquals("TestTeacher", t2.getName());
        assertEquals(Integer.valueOf(25), t2.getAge());
        assertEquals(Integer.valueOf(Constants.DepartmentId.COMPUTER), t2.getDeptId());

        Teacher t3 = Teacher.builder()
                .id(999)
                .name("FullTeacher")
                .age(30)
                .deptId(Constants.DepartmentId.MATH)
                .build();
        assertEquals(Integer.valueOf(999), t3.getId());
        assertEquals("FullTeacher", t3.getName());
        assertEquals(Integer.valueOf(30), t3.getAge());
        assertEquals(Integer.valueOf(Constants.DepartmentId.MATH), t3.getDeptId());

        Department d1 = new Department();
        assertNull(d1.getId());
        assertNull(d1.getName());
        assertNull(d1.getLocation());
        assertNull(d1.getTeachers());

        Department d2 = Department.builder()
                .name("TestDept")
                .location("D楼")
                .build();
        assertNull(d2.getId());
        assertEquals("TestDept", d2.getName());
        assertEquals("D楼", d2.getLocation());

        Department d3 = Department.builder()
                .id(888)
                .name("FullDept")
                .location("E楼")
                .build();
        assertEquals(Integer.valueOf(888), d3.getId());
        assertEquals("FullDept", d3.getName());
        assertEquals("E楼", d3.getLocation());
    }

    @Test
    public void test02_EntityBuilder() {
        Teacher teacher = Teacher.builder()
                .id(100)
                .name("BuilderTeacher")
                .age(28)
                .deptId(Constants.DepartmentId.COMPUTER)
                .build();

        assertEquals(Integer.valueOf(100), teacher.getId());
        assertEquals("BuilderTeacher", teacher.getName());
        assertEquals(Integer.valueOf(28), teacher.getAge());
        assertEquals(Integer.valueOf(Constants.DepartmentId.COMPUTER), teacher.getDeptId());

        Department dept = Department.builder()
                .id(200)
                .name("BuilderDept")
                .location("G楼")
                .build();

        assertEquals(Integer.valueOf(200), dept.getId());
        assertEquals("BuilderDept", dept.getName());
        assertEquals("G楼", dept.getLocation());

        Teacher teacherNoId = Teacher.builder()
                .name("NoIdTeacher")
                .age(30)
                .deptId(Constants.DepartmentId.MATH)
                .build();

        assertNull(teacherNoId.getId());
        assertEquals("NoIdTeacher", teacherNoId.getName());
    }

    @Test
    public void test03_MapBuilder() {
        Map<String, Object> params = MapBuilder.create()
                .put(Constants.QueryParam.PARAM_DEPT_ID, Constants.DepartmentId.COMPUTER)
                .put(Constants.QueryParam.PARAM_MIN_AGE, 30)
                .put(Constants.QueryParam.PARAM_MAX_AGE, 50)
                .build();

        assertEquals(Constants.DepartmentId.COMPUTER, params.get(Constants.QueryParam.PARAM_DEPT_ID));
        assertEquals(30, params.get(Constants.QueryParam.PARAM_MIN_AGE));
        assertEquals(50, params.get(Constants.QueryParam.PARAM_MAX_AGE));

        Map<String, Object> simpleParams = MapBuilder.of(
                Constants.QueryParam.PARAM_DEPT_ID, Constants.DepartmentId.MATH,
                Constants.QueryParam.PARAM_NAME, "钱"
        );

        assertEquals(Constants.DepartmentId.MATH, simpleParams.get(Constants.QueryParam.PARAM_DEPT_ID));
        assertEquals("钱", simpleParams.get(Constants.QueryParam.PARAM_NAME));
    }

    @Test
    public void test04_TeacherSelectAll() {
        List<Teacher> teachers = teacherMapper.selectAll();

        assertNotNull(teachers);
        assertEquals(Constants.TestData.TEACHER_COUNT, teachers.size());

        Teacher t1 = teachers.get(0);
        assertEquals(Integer.valueOf(Constants.TestData.TEACHER_1_ID), t1.getId());
        assertEquals(Constants.TestData.TEACHER_1_NAME, t1.getName());
        assertEquals(Integer.valueOf(Constants.TestData.TEACHER_1_AGE), t1.getAge());
        assertEquals(Integer.valueOf(Constants.TestData.TEACHER_1_DEPT_ID), t1.getDeptId());

        Teacher t2 = teachers.get(1);
        assertEquals(Integer.valueOf(Constants.TestData.TEACHER_2_ID), t2.getId());
        assertEquals(Constants.TestData.TEACHER_2_NAME, t2.getName());
        assertEquals(Integer.valueOf(Constants.TestData.TEACHER_2_AGE), t2.getAge());

        Teacher t5 = teachers.get(4);
        assertEquals(Integer.valueOf(Constants.TestData.TEACHER_5_ID), t5.getId());
        assertEquals(Constants.TestData.TEACHER_5_NAME, t5.getName());
        assertEquals(Integer.valueOf(Constants.TestData.TEACHER_5_AGE), t5.getAge());
        assertEquals(Integer.valueOf(Constants.TestData.TEACHER_5_DEPT_ID), t5.getDeptId());
    }

    @Test
    public void test05_TeacherSelectById() {
        Teacher teacher = teacherMapper.selectById(Constants.TestData.TEACHER_1_ID);

        assertNotNull(teacher);
        assertEquals(Integer.valueOf(Constants.TestData.TEACHER_1_ID), teacher.getId());
        assertEquals(Constants.TestData.TEACHER_1_NAME, teacher.getName());
        assertEquals(Integer.valueOf(Constants.TestData.TEACHER_1_AGE), teacher.getAge());
        assertEquals(Integer.valueOf(Constants.TestData.TEACHER_1_DEPT_ID), teacher.getDeptId());

        Teacher teacher5 = teacherMapper.selectById(Constants.TestData.TEACHER_5_ID);
        assertNotNull(teacher5);
        assertEquals(Constants.TestData.TEACHER_5_NAME, teacher5.getName());
        assertEquals(Integer.valueOf(Constants.TestData.TEACHER_5_AGE), teacher5.getAge());
        assertEquals(Integer.valueOf(Constants.TestData.TEACHER_5_DEPT_ID), teacher5.getDeptId());
    }

    @Test
    public void test06_TeacherSelectById_NotFound() {
        Teacher notExist = teacherMapper.selectById(99999);
        assertNull(notExist);

        Teacher notExist2 = teacherMapper.selectById(-1);
        assertNull(notExist2);
    }

    @Test
    public void test07_TeacherInsert() {
        int initialCount = teacherMapper.count();
        assertEquals(Constants.TestData.TEACHER_COUNT, initialCount);

        Teacher newTeacher = Teacher.builder()
                .name("新增教师")
                .age(28)
                .deptId(Constants.DepartmentId.COMPUTER)
                .build();

        int rows = teacherMapper.insert(newTeacher);
        assertEquals(1, rows);
        assertNotNull(newTeacher.getId());
        assertTrue(newTeacher.getId() > Constants.TestData.TEACHER_COUNT);

        int afterCount = teacherMapper.count();
        assertEquals(Constants.TestData.TEACHER_COUNT + 1, afterCount);

        Teacher inserted = teacherMapper.selectById(newTeacher.getId());
        assertNotNull(inserted);
        assertEquals("新增教师", inserted.getName());
        assertEquals(Integer.valueOf(28), inserted.getAge());
        assertEquals(Integer.valueOf(Constants.DepartmentId.COMPUTER), inserted.getDeptId());
    }

    @Test
    public void test08_TeacherUpdateById() {
        Teacher teacher = teacherMapper.selectById(Constants.TestData.TEACHER_1_ID);
        assertNotNull(teacher);
        assertEquals(Constants.TestData.TEACHER_1_NAME, teacher.getName());
        assertEquals(Integer.valueOf(Constants.TestData.TEACHER_1_AGE), teacher.getAge());

        teacher.setName("修改后的张三");
        teacher.setAge(99);
        teacher.setDeptId(Constants.DepartmentId.MATH);

        int rows = teacherMapper.updateById(teacher);
        assertEquals(1, rows);

        Teacher updated = teacherMapper.selectById(Constants.TestData.TEACHER_1_ID);
        assertEquals("修改后的张三", updated.getName());
        assertEquals(Integer.valueOf(99), updated.getAge());
        assertEquals(Integer.valueOf(Constants.DepartmentId.MATH), updated.getDeptId());
    }

    @Test
    public void test09_TeacherDeleteById() {
        Teacher newTeacher = Teacher.builder()
                .name("待删除教师")
                .age(30)
                .deptId(Constants.DepartmentId.COMPUTER)
                .build();

        teacherMapper.insert(newTeacher);
        assertNotNull(newTeacher.getId());

        int beforeCount = teacherMapper.count();
        assertEquals(Constants.TestData.TEACHER_COUNT + 1, beforeCount);

        int rows = teacherMapper.deleteById(newTeacher.getId());
        assertEquals(1, rows);

        int afterCount = teacherMapper.count();
        assertEquals(Constants.TestData.TEACHER_COUNT, afterCount);

        Teacher deleted = teacherMapper.selectById(newTeacher.getId());
        assertNull(deleted);
    }

    @Test
    public void test10_DepartmentSelectAll() {
        List<Department> departments = departmentMapper.selectAll();

        assertNotNull(departments);
        assertEquals(Constants.TestData.DEPARTMENT_COUNT, departments.size());

        Department d1 = departments.get(0);
        assertEquals(Integer.valueOf(Constants.DepartmentId.COMPUTER), d1.getId());
        assertEquals(Constants.TestData.DEPT_1_NAME, d1.getName());
        assertEquals(Constants.TestData.DEPT_1_LOCATION, d1.getLocation());

        Department d2 = departments.get(1);
        assertEquals(Integer.valueOf(Constants.DepartmentId.MATH), d2.getId());
        assertEquals(Constants.TestData.DEPT_2_NAME, d2.getName());
        assertEquals(Constants.TestData.DEPT_2_LOCATION, d2.getLocation());

        Department d3 = departments.get(2);
        assertEquals(Integer.valueOf(Constants.DepartmentId.FOREIGN_LANGUAGE), d3.getId());
        assertEquals(Constants.TestData.DEPT_3_NAME, d3.getName());
        assertEquals(Constants.TestData.DEPT_3_LOCATION, d3.getLocation());
    }

    @Test
    public void test11_DepartmentSelectById() {
        Department dept1 = departmentMapper.selectById(Constants.DepartmentId.COMPUTER);
        assertNotNull(dept1);
        assertEquals(Integer.valueOf(Constants.DepartmentId.COMPUTER), dept1.getId());
        assertEquals(Constants.TestData.DEPT_1_NAME, dept1.getName());
        assertEquals(Constants.TestData.DEPT_1_LOCATION, dept1.getLocation());

        Department dept2 = departmentMapper.selectById(Constants.DepartmentId.MATH);
        assertNotNull(dept2);
        assertEquals(Constants.TestData.DEPT_2_NAME, dept2.getName());
        assertEquals(Constants.TestData.DEPT_2_LOCATION, dept2.getLocation());

        Department dept3 = departmentMapper.selectById(Constants.DepartmentId.FOREIGN_LANGUAGE);
        assertNotNull(dept3);
        assertEquals(Constants.TestData.DEPT_3_NAME, dept3.getName());
        assertEquals(Constants.TestData.DEPT_3_LOCATION, dept3.getLocation());
    }

    @Test
    public void test12_DepartmentSelectById_NotFound() {
        Department notExist = departmentMapper.selectById(99999);
        assertNull(notExist);

        Department notExist2 = departmentMapper.selectById(-1);
        assertNull(notExist2);
    }

    @Test
    public void test13_DepartmentOneToManyAssociation() {
        Department dept1 = departmentMapper.selectWithTeachersById(Constants.DepartmentId.COMPUTER);

        assertNotNull(dept1);
        assertEquals(Constants.TestData.DEPT_1_NAME, dept1.getName());
        assertEquals(Constants.TestData.DEPT_1_LOCATION, dept1.getLocation());

        assertNotNull(dept1.getTeachers());
        assertEquals(Constants.TestData.DEPT_1_TEACHER_COUNT, dept1.getTeachers().size());

        List<Teacher> teachers = dept1.getTeachers();
        boolean foundZhangSan = false;
        boolean foundLiSi = false;
        boolean foundWangWu = false;

        for (Teacher t : teachers) {
            assertEquals(Integer.valueOf(Constants.DepartmentId.COMPUTER), t.getDeptId());
            if (Constants.TestData.TEACHER_1_NAME.equals(t.getName())) {
                assertEquals(Integer.valueOf(Constants.TestData.TEACHER_1_AGE), t.getAge());
                foundZhangSan = true;
            } else if (Constants.TestData.TEACHER_2_NAME.equals(t.getName())) {
                assertEquals(Integer.valueOf(Constants.TestData.TEACHER_2_AGE), t.getAge());
                foundLiSi = true;
            } else if (Constants.TestData.TEACHER_3_NAME.equals(t.getName())) {
                assertEquals(Integer.valueOf(Constants.TestData.TEACHER_3_AGE), t.getAge());
                foundWangWu = true;
            }
        }

        assertTrue(foundZhangSan);
        assertTrue(foundLiSi);
        assertTrue(foundWangWu);

        Department dept2 = departmentMapper.selectWithTeachersById(Constants.DepartmentId.MATH);
        assertNotNull(dept2);
        assertEquals(Constants.TestData.DEPT_2_TEACHER_COUNT, dept2.getTeachers().size());

        Department dept3 = departmentMapper.selectWithTeachersById(Constants.DepartmentId.FOREIGN_LANGUAGE);
        assertNotNull(dept3);
        assertEquals(Constants.TestData.DEPT_3_TEACHER_COUNT, dept3.getTeachers().size());
    }

    @Test
    public void test14_DepartmentInsert() {
        int initialCount = departmentMapper.count();
        assertEquals(Constants.TestData.DEPARTMENT_COUNT, initialCount);

        Department newDept = Department.builder()
                .name("新增部门")
                .location("F楼")
                .build();

        int rows = departmentMapper.insert(newDept);
        assertEquals(1, rows);
        assertNotNull(newDept.getId());
        assertTrue(newDept.getId() > Constants.TestData.DEPARTMENT_COUNT);

        int afterCount = departmentMapper.count();
        assertEquals(Constants.TestData.DEPARTMENT_COUNT + 1, afterCount);

        Department inserted = departmentMapper.selectById(newDept.getId());
        assertNotNull(inserted);
        assertEquals("新增部门", inserted.getName());
        assertEquals("F楼", inserted.getLocation());
    }

    @Test
    public void test15_DepartmentUpdateById() {
        Department dept = departmentMapper.selectById(Constants.DepartmentId.COMPUTER);
        assertNotNull(dept);
        assertEquals(Constants.TestData.DEPT_1_NAME, dept.getName());
        assertEquals(Constants.TestData.DEPT_1_LOCATION, dept.getLocation());

        dept.setName("修改后的计算机学院");
        dept.setLocation("修改后的A楼");

        int rows = departmentMapper.updateById(dept);
        assertEquals(1, rows);

        Department updated = departmentMapper.selectById(Constants.DepartmentId.COMPUTER);
        assertEquals("修改后的计算机学院", updated.getName());
        assertEquals("修改后的A楼", updated.getLocation());
    }

    @Test
    public void test16_DepartmentCascadeDelete() {
        Department newDept = Department.builder()
                .name("级联删除测试部门")
                .location("Z楼")
                .build();

        departmentMapper.insert(newDept);
        assertNotNull(newDept.getId());

        Teacher t1 = Teacher.builder()
                .name("级联教师1")
                .age(25)
                .deptId(newDept.getId())
                .build();
        Teacher t2 = Teacher.builder()
                .name("级联教师2")
                .age(30)
                .deptId(newDept.getId())
                .build();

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
    public void test17_DynamicSqlWhereTag() {
        List<Teacher> all = teacherMapper.selectByDynamicSql(null, null);
        assertEquals(Constants.TestData.TEACHER_COUNT, all.size());

        List<Teacher> byName = teacherMapper.selectByDynamicSql("张", null);
        assertEquals(1, byName.size());
        assertEquals(Constants.TestData.TEACHER_1_NAME, byName.get(0).getName());
        assertEquals(Integer.valueOf(Constants.TestData.TEACHER_1_AGE), byName.get(0).getAge());

        List<Teacher> byDept = teacherMapper.selectByDynamicSql(null, Constants.DepartmentId.COMPUTER);
        assertEquals(Constants.TestData.DEPT_1_TEACHER_COUNT, byDept.size());
        for (Teacher t : byDept) {
            assertEquals(Integer.valueOf(Constants.DepartmentId.COMPUTER), t.getDeptId());
        }

        List<Teacher> byNameAndDept = teacherMapper.selectByDynamicSql("李", Constants.DepartmentId.COMPUTER);
        assertEquals(1, byNameAndDept.size());
        assertEquals(Constants.TestData.TEACHER_2_NAME, byNameAndDept.get(0).getName());
        assertEquals(Integer.valueOf(Constants.DepartmentId.COMPUTER), byNameAndDept.get(0).getDeptId());

        List<Teacher> noMatch = teacherMapper.selectByDynamicSql("不存在的名字", null);
        assertEquals(0, noMatch.size());
    }

    @Test
    public void test18_MultiParamsQuery() {
        List<Teacher> teachers = teacherMapper.selectByMultiParams(
                Constants.DepartmentId.COMPUTER,
                30,
                50
        );

        assertNotNull(teachers);
        assertEquals(2, teachers.size());

        for (Teacher t : teachers) {
            assertEquals(Integer.valueOf(Constants.DepartmentId.COMPUTER), t.getDeptId());
            assertTrue(t.getAge() >= 30);
            assertTrue(t.getAge() <= 50);
        }

        List<Teacher> teachers2 = teacherMapper.selectByMultiParams(
                Constants.DepartmentId.COMPUTER,
                Constants.DefaultValue.MIN_AGE,
                Constants.DefaultValue.MAX_AGE
        );
        assertEquals(Constants.TestData.DEPT_1_TEACHER_COUNT, teachers2.size());

        List<Teacher> noMatch = teacherMapper.selectByMultiParams(
                Constants.DepartmentId.COMPUTER,
                100,
                200
        );
        assertEquals(0, noMatch.size());
    }

    @Test
    public void test19_SelectByMapParams() {
        Map<String, Object> params = MapBuilder.create()
                .put(Constants.QueryParam.PARAM_DEPT_ID, Constants.DepartmentId.MATH)
                .put(Constants.QueryParam.PARAM_MIN_AGE, 40)
                .put(Constants.QueryParam.PARAM_MAX_AGE, 50)
                .build();

        List<Teacher> teachers = teacherMapper.selectByMap(params);

        assertNotNull(teachers);
        assertEquals(1, teachers.size());
        assertEquals(Constants.TestData.TEACHER_5_NAME, teachers.get(0).getName());
        assertEquals(Integer.valueOf(Constants.TestData.TEACHER_5_AGE), teachers.get(0).getAge());
        assertEquals(Integer.valueOf(Constants.DepartmentId.MATH), teachers.get(0).getDeptId());
    }

    @Test
    public void test20_SelectByDeptId() {
        List<Teacher> dept1Teachers = teacherMapper.selectByDeptId(Constants.DepartmentId.COMPUTER);
        assertEquals(Constants.TestData.DEPT_1_TEACHER_COUNT, dept1Teachers.size());

        List<Teacher> dept2Teachers = teacherMapper.selectByDeptId(Constants.DepartmentId.MATH);
        assertEquals(Constants.TestData.DEPT_2_TEACHER_COUNT, dept2Teachers.size());

        List<Teacher> dept3Teachers = teacherMapper.selectByDeptId(Constants.DepartmentId.FOREIGN_LANGUAGE);
        assertEquals(Constants.TestData.DEPT_3_TEACHER_COUNT, dept3Teachers.size());

        List<Teacher> noTeachers = teacherMapper.selectByDeptId(999);
        assertEquals(0, noTeachers.size());
    }

    @Test
    public void test21_CountMethods() {
        int teacherCount = teacherMapper.count();
        assertEquals(Constants.TestData.TEACHER_COUNT, teacherCount);

        int deptCount = departmentMapper.count();
        assertEquals(Constants.TestData.DEPARTMENT_COUNT, deptCount);
    }

    @Test
    public void test22_TransactionRollback() {
        int initialCount = teacherMapper.count();
        assertEquals(Constants.TestData.TEACHER_COUNT, initialCount);

        Teacher t1 = Teacher.builder()
                .name("事务测试教师1")
                .age(25)
                .deptId(Constants.DepartmentId.COMPUTER)
                .build();
        Teacher t2 = Teacher.builder()
                .name("事务测试教师2")
                .age(30)
                .deptId(Constants.DepartmentId.COMPUTER)
                .build();

        teacherMapper.insert(t1);
        teacherMapper.insert(t2);

        int countBeforeRollback = teacherMapper.count();
        assertEquals(Constants.TestData.TEACHER_COUNT + 2, countBeforeRollback);

        sqlSession.rollback();

        int countAfterRollback = teacherMapper.count();
        assertEquals(Constants.TestData.TEACHER_COUNT, countAfterRollback);

        Teacher deleted1 = teacherMapper.selectById(t1.getId());
        assertNull(deleted1);

        Teacher deleted2 = teacherMapper.selectById(t2.getId());
        assertNull(deleted2);
    }

    @Test
    public void test23_ExecuteQueryTemplate() {
        List<Teacher> teachers = MyBatisUtil.executeQuery(session -> {
            TeacherMapper mapper = session.getMapper(TeacherMapper.class);
            return mapper.selectByDeptId(Constants.DepartmentId.COMPUTER);
        });

        assertNotNull(teachers);
        assertEquals(Constants.TestData.DEPT_1_TEACHER_COUNT, teachers.size());

        for (Teacher t : teachers) {
            assertEquals(Integer.valueOf(Constants.DepartmentId.COMPUTER), t.getDeptId());
        }
    }

    @Test
    public void test24_ExecuteTransactionTemplate() {
        int initialCount = teacherMapper.count();
        assertEquals(Constants.TestData.TEACHER_COUNT, initialCount);

        Integer newTeacherId = MyBatisUtil.executeTransaction(session -> {
            TeacherMapper mapper = session.getMapper(TeacherMapper.class);
            Teacher t = Teacher.builder()
                    .name("事务模板测试")
                    .age(22)
                    .deptId(Constants.DepartmentId.MATH)
                    .build();
            mapper.insert(t);
            return t.getId();
        });

        int afterCount = teacherMapper.count();
        assertEquals(Constants.TestData.TEACHER_COUNT + 1, afterCount);

        Teacher inserted = teacherMapper.selectById(newTeacherId);
        assertNotNull(inserted);
        assertEquals("事务模板测试", inserted.getName());
        assertEquals(Integer.valueOf(22), inserted.getAge());
        assertEquals(Integer.valueOf(Constants.DepartmentId.MATH), inserted.getDeptId());

        sqlSession.rollback();

        int afterRollback = teacherMapper.count();
        assertEquals(Constants.TestData.TEACHER_COUNT, afterRollback);
    }
}
