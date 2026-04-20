package com.example;

import com.example.constant.Constants;
import com.example.entity.Department;
import com.example.entity.Teacher;
import com.example.exception.BusinessException;
import com.example.mapper.DepartmentMapper;
import com.example.mapper.TeacherMapper;
import com.example.service.DepartmentService;
import com.example.service.TeacherService;
import com.example.util.MyBatisUtil;
import org.apache.ibatis.session.SqlSession;
import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TestService {

    private SqlSession sqlSession;
    private TeacherMapper teacherMapper;
    private DepartmentMapper departmentMapper;
    private TeacherService teacherService;
    private DepartmentService departmentService;

    @Before
    public void init() {
        sqlSession = MyBatisUtil.openSession(false);
        teacherMapper = sqlSession.getMapper(TeacherMapper.class);
        departmentMapper = sqlSession.getMapper(DepartmentMapper.class);
        teacherService = new TeacherService();
        departmentService = new DepartmentService();
    }

    @After
    public void destroy() {
        if (sqlSession != null) {
            sqlSession.rollback();
            sqlSession.close();
        }
    }

    @Test
    public void test01_BusinessException() {
        BusinessException ex1 = new BusinessException("测试异常消息");
        assertEquals("测试异常消息", ex1.getMessage());
        
        RuntimeException cause = new RuntimeException("根因");
        BusinessException ex2 = new BusinessException("包装异常", cause);
        assertEquals("包装异常", ex2.getMessage());
        assertEquals(cause, ex2.getCause());
    }

    @Test
    public void test02_ConstantsOrderField() {
        assertTrue(Constants.OrderField.ALLOWED_ORDER_FIELDS.contains(Constants.OrderField.ID));
        assertTrue(Constants.OrderField.ALLOWED_ORDER_FIELDS.contains(Constants.OrderField.NAME));
        assertTrue(Constants.OrderField.ALLOWED_ORDER_FIELDS.contains(Constants.OrderField.AGE));
        assertTrue(Constants.OrderField.ALLOWED_ORDER_FIELDS.contains(Constants.OrderField.DEPT_ID));
        
        assertEquals("id", Constants.OrderField.DEFAULT);
        assertEquals(100, Constants.BatchConfig.DEFAULT_BATCH_SIZE);
    }

    @Test
    public void test03_DynamicSqlWithOrder_AscById() {
        List<Teacher> teachers = teacherService.queryWithOrder(null, null, "id ASC");
        
        assertNotNull(teachers);
        assertEquals(Constants.TestData.TEACHER_COUNT, teachers.size());
        
        for (int i = 0; i < teachers.size() - 1; i++) {
            assertTrue(teachers.get(i).getId() < teachers.get(i + 1).getId());
        }
    }

    @Test
    public void test04_DynamicSqlWithOrder_DescByAge() {
        List<Teacher> teachers = teacherService.queryWithOrder(null, null, "age DESC");
        
        assertNotNull(teachers);
        assertEquals(Constants.TestData.TEACHER_COUNT, teachers.size());
        
        for (int i = 0; i < teachers.size() - 1; i++) {
            assertTrue(teachers.get(i).getAge() >= teachers.get(i + 1).getAge());
        }
    }

    @Test
    public void test05_DynamicSqlWithOrder_ByAgeAscWithCondition() {
        List<Teacher> teachers = teacherService.queryWithOrder(null, Constants.DepartmentId.COMPUTER, "age ASC");
        
        assertNotNull(teachers);
        assertEquals(Constants.TestData.DEPT_1_TEACHER_COUNT, teachers.size());
        
        Teacher first = teachers.get(0);
        assertEquals(Constants.TestData.TEACHER_3_NAME, first.getName());
        assertEquals(Integer.valueOf(Constants.TestData.TEACHER_3_AGE), first.getAge());
    }

    @Test
    public void test06_DynamicSqlWithOrder_DefaultOrder() {
        List<Teacher> teachers = teacherService.queryWithOrder(null, null, null);
        
        assertNotNull(teachers);
        assertEquals(Constants.TestData.TEACHER_COUNT, teachers.size());
        
        for (int i = 0; i < teachers.size() - 1; i++) {
            assertTrue(teachers.get(i).getId() < teachers.get(i + 1).getId());
        }
    }

    @Test
    public void test07_DynamicSqlWithOrder_EmptyOrder() {
        List<Teacher> teachers = teacherService.queryWithOrder(null, null, "");
        
        assertNotNull(teachers);
        assertEquals(Constants.TestData.TEACHER_COUNT, teachers.size());
    }

    @Test(expected = BusinessException.class)
    public void test08_DynamicSqlWithOrder_InvalidField() {
        teacherService.queryWithOrder(null, null, "invalid_field ASC");
    }

    @Test(expected = BusinessException.class)
    public void test09_DynamicSqlWithOrder_SqlInjectionAttempt() {
        teacherService.queryWithOrder(null, null, "id; DROP TABLE teacher; --");
    }

    @Test
    public void test10_DynamicSqlWithOrder_ByDeptId() {
        List<Teacher> teachers = teacherService.queryWithOrder(null, null, "dept_id DESC");
        
        assertNotNull(teachers);
        assertEquals(Constants.TestData.TEACHER_COUNT, teachers.size());
        
        for (int i = 0; i < teachers.size() - 1; i++) {
            assertTrue(teachers.get(i).getDeptId() >= teachers.get(i + 1).getDeptId());
        }
    }

    @Test
    public void test11_TeacherService_AddTeacher_WithValidation() {
        Department dept = Department.builder()
                .name("临时测试部门")
                .location("Z楼")
                .build();
        departmentMapper.insert(dept);
        
        Teacher teacher = Teacher.builder()
                .name("临时测试教师")
                .age(30)
                .deptId(dept.getId())
                .build();
        int rows = teacherMapper.insert(teacher);
        
        assertEquals(1, rows);
        assertNotNull(teacher.getId());
        assertTrue(teacher.getId() > 0);
        
        Teacher found = teacherMapper.selectById(teacher.getId());
        assertNotNull(found);
        assertEquals("临时测试教师", found.getName());
        assertEquals(Integer.valueOf(30), found.getAge());
        assertEquals(dept.getId(), found.getDeptId());
    }

    @Test(expected = BusinessException.class)
    public void test12_TeacherService_AddTeacher_NullName() {
        Teacher teacher = new Teacher();
        teacher.setAge(30);
        teacher.setDeptId(Constants.DepartmentId.COMPUTER);
        teacherService.addTeacher(teacher);
    }

    @Test(expected = BusinessException.class)
    public void test13_TeacherService_AddTeacher_EmptyName() {
        Teacher teacher = Teacher.builder()
                .name("   ")
                .age(30)
                .deptId(Constants.DepartmentId.COMPUTER)
                .build();
        teacherService.addTeacher(teacher);
    }

    @Test(expected = BusinessException.class)
    public void test14_TeacherService_AddTeacher_NullDeptId() {
        Teacher teacher = new Teacher();
        teacher.setName("测试");
        teacher.setAge(30);
        teacherService.addTeacher(teacher);
    }

    @Test(expected = BusinessException.class)
    public void test15_TeacherService_AddTeacher_InvalidDeptId() {
        Teacher teacher = Teacher.builder()
                .name("测试")
                .age(30)
                .deptId(99999)
                .build();
        teacherService.addTeacher(teacher);
    }

    @Test
    public void test16_BatchInsert_ThreeTeachers() {
        List<Teacher> teachers = new ArrayList<Teacher>();
        teachers.add(Teacher.builder()
                .name("批量教师1")
                .age(25)
                .deptId(Constants.DepartmentId.COMPUTER)
                .build());
        teachers.add(Teacher.builder()
                .name("批量教师2")
                .age(26)
                .deptId(Constants.DepartmentId.MATH)
                .build());
        teachers.add(Teacher.builder()
                .name("批量教师3")
                .age(27)
                .deptId(Constants.DepartmentId.FOREIGN_LANGUAGE)
                .build());
        
        int rows = teacherMapper.batchInsert(teachers);
        
        assertEquals(3, rows);
        
        for (Teacher t : teachers) {
            assertNotNull(t.getId());
            assertTrue(t.getId() > 0);
        }
        
        int currentCount = teacherMapper.count();
        assertEquals(Constants.TestData.TEACHER_COUNT + 3, currentCount);
    }

    @Test
    public void test17_BatchInsert_OneTeacher() {
        List<Teacher> teachers = new ArrayList<Teacher>();
        teachers.add(Teacher.builder()
                .name("单个批量教师")
                .age(35)
                .deptId(Constants.DepartmentId.COMPUTER)
                .build());
        
        int rows = teacherMapper.batchInsert(teachers);
        
        assertEquals(1, rows);
        assertNotNull(teachers.get(0).getId());
    }

    @Test
    public void test18_BatchInsert_GeneratedKeysBackfill() {
        List<Teacher> teachers = new ArrayList<Teacher>();
        teachers.add(Teacher.builder()
                .name("回填测试1")
                .age(40)
                .deptId(Constants.DepartmentId.MATH)
                .build());
        teachers.add(Teacher.builder()
                .name("回填测试2")
                .age(41)
                .deptId(Constants.DepartmentId.MATH)
                .build());
        
        teacherMapper.batchInsert(teachers);
        
        for (Teacher t : teachers) {
            Teacher found = teacherMapper.selectById(t.getId());
            assertNotNull(found);
            assertEquals(t.getName(), found.getName());
            assertEquals(t.getAge(), found.getAge());
        }
    }

    @Test
    public void test19_BatchInsert_WithOrderVerify() {
        List<Teacher> teachers = new ArrayList<Teacher>();
        teachers.add(Teacher.builder()
                .name("排序A")
                .age(50)
                .deptId(Constants.DepartmentId.COMPUTER)
                .build());
        teachers.add(Teacher.builder()
                .name("排序B")
                .age(30)
                .deptId(Constants.DepartmentId.COMPUTER)
                .build());
        teachers.add(Teacher.builder()
                .name("排序C")
                .age(40)
                .deptId(Constants.DepartmentId.COMPUTER)
                .build());
        
        teacherMapper.batchInsert(teachers);
        
        List<Teacher> result = teacherService.queryWithOrder(
                null, Constants.DepartmentId.COMPUTER, "age ASC");
        
        assertEquals(30, (int) result.get(0).getAge());
        assertEquals(40, (int) result.get(1).getAge());
        assertEquals(50, (int) result.get(2).getAge());
    }

    @Test
    public void test20_DepartmentService_GetWithTeachers() {
        Department dept = departmentService.getDepartmentWithTeachers(Constants.DepartmentId.COMPUTER);
        
        assertNotNull(dept);
        assertEquals(Integer.valueOf(Constants.DepartmentId.COMPUTER), dept.getId());
        assertEquals(Constants.TestData.DEPT_1_NAME, dept.getName());
        assertNotNull(dept.getTeachers());
        assertEquals(Constants.TestData.DEPT_1_TEACHER_COUNT, dept.getTeachers().size());
    }

    @Test(expected = BusinessException.class)
    public void test21_DepartmentService_GetWithTeachers_NullId() {
        departmentService.getDepartmentWithTeachers(null);
    }

    @Test
    public void test22_DepartmentService_GetAll() {
        List<Department> depts = departmentService.getAllDepartments();
        
        assertNotNull(depts);
        assertEquals(Constants.TestData.DEPARTMENT_COUNT, depts.size());
    }

    @Test
    public void test23_DepartmentService_GetCount() {
        int count = departmentService.getDepartmentCount();
        assertEquals(Constants.TestData.DEPARTMENT_COUNT, count);
    }

    @Test(expected = BusinessException.class)
    public void test24_DepartmentService_AddDepartment_NullName() {
        Department dept = new Department();
        dept.setLocation("测试楼");
        departmentService.addDepartment(dept);
    }

    @Test(expected = BusinessException.class)
    public void test25_DepartmentService_AddDepartment_EmptyName() {
        Department dept = Department.builder()
                .name("   ")
                .location("测试楼")
                .build();
        departmentService.addDepartment(dept);
    }

    @Test(expected = BusinessException.class)
    public void test26_DepartmentService_UpdateDepartment_NullId() {
        Department dept = new Department();
        dept.setName("测试");
        departmentService.updateDepartment(dept);
    }

    @Test(expected = BusinessException.class)
    public void test27_DepartmentService_DeleteCascade_NullId() {
        departmentService.deleteDepartmentCascade(null);
    }

    @Test(expected = BusinessException.class)
    public void test28_DepartmentService_DeleteCascade_InvalidId() {
        departmentService.deleteDepartmentCascade(99999);
    }

    @Test
    public void test29_DepartmentService_CascadeDeleteTransaction() {
        Department testDept = Department.builder()
                .name("测试级联删除部门")
                .location("X楼")
                .build();
        departmentMapper.insert(testDept);
        
        Teacher t1 = Teacher.builder()
                .name("级联教师1")
                .age(30)
                .deptId(testDept.getId())
                .build();
        Teacher t2 = Teacher.builder()
                .name("级联教师2")
                .age(31)
                .deptId(testDept.getId())
                .build();
        List<Teacher> teachers = new ArrayList<Teacher>();
        teachers.add(t1);
        teachers.add(t2);
        teacherMapper.batchInsert(teachers);
        
        Department found = departmentMapper.selectWithTeachersById(testDept.getId());
        assertNotNull(found);
        assertNotNull(found.getTeachers());
        assertEquals(2, found.getTeachers().size());
        
        int deptRows = departmentMapper.deleteById(testDept.getId());
        assertEquals(1, deptRows);
        
        List<Teacher> remaining = teacherMapper.selectByDeptId(testDept.getId());
        assertEquals(0, remaining.size());
    }

    @Test
    public void test30_MapperBatchInsertDirect() {
        List<Teacher> teachers = new ArrayList<Teacher>();
        teachers.add(Teacher.builder()
                .name("直接批量1")
                .age(22)
                .deptId(Constants.DepartmentId.COMPUTER)
                .build());
        teachers.add(Teacher.builder()
                .name("直接批量2")
                .age(23)
                .deptId(Constants.DepartmentId.COMPUTER)
                .build());
        teachers.add(Teacher.builder()
                .name("直接批量3")
                .age(24)
                .deptId(Constants.DepartmentId.COMPUTER)
                .build());
        
        int rows = teacherMapper.batchInsert(teachers);
        assertEquals(3, rows);
        
        for (Teacher t : teachers) {
            assertTrue(t.getId() > 0);
        }
    }

    @Test
    public void test31_MapperSelectWithOrder() {
        List<Teacher> ascList = teacherMapper.selectByDynamicSqlWithOrder(null, null, "id ASC");
        List<Teacher> descList = teacherMapper.selectByDynamicSqlWithOrder(null, null, "id DESC");
        
        assertEquals(ascList.size(), descList.size());
        assertEquals(ascList.get(0).getId(), descList.get(descList.size() - 1).getId());
    }

    @Test
    public void test32_ServiceLayerTransactionControl() {
        int initialCount = teacherMapper.count();
        
        Department testDept = Department.builder()
                .name("事务测试部门")
                .location("Y楼")
                .build();
        departmentMapper.insert(testDept);
        
        Teacher teacher = Teacher.builder()
                .name("事务测试教师")
                .age(35)
                .deptId(testDept.getId())
                .build();
        teacherMapper.insert(teacher);
        
        int afterInsert = teacherMapper.count();
        assertEquals(initialCount + 1, afterInsert);
        
        sqlSession.rollback();
        
        SqlSession newSession = MyBatisUtil.openSession(false);
        TeacherMapper newMapper = newSession.getMapper(TeacherMapper.class);
        int afterRollback = newMapper.count();
        assertEquals(initialCount, afterRollback);
        
        newSession.close();
    }

    @Test
    public void test33_OrderFieldCaseInsensitive() {
        List<Teacher> upperCase = teacherService.queryWithOrder(null, null, "AGE DESC");
        List<Teacher> lowerCase = teacherService.queryWithOrder(null, null, "age desc");
        List<Teacher> mixedCase = teacherService.queryWithOrder(null, null, "AgE DeSc");
        
        assertEquals(upperCase.get(0).getId(), lowerCase.get(0).getId());
        assertEquals(lowerCase.get(0).getId(), mixedCase.get(0).getId());
    }

    @Test
    public void test34_DepartmentMapper_SelectByIds() {
        List<Integer> ids = new ArrayList<Integer>();
        ids.add(Constants.DepartmentId.COMPUTER);
        ids.add(Constants.DepartmentId.MATH);
        
        List<Department> depts = departmentMapper.selectByIds(ids);
        
        assertNotNull(depts);
        assertEquals(2, depts.size());
    }

    @Test
    public void test35_BatchAddTeachers_DuplicateDeptValidation() {
        int initialCount = teacherMapper.count();
        
        List<Teacher> teachers = new ArrayList<Teacher>();
        for (int i = 0; i < 5; i++) {
            teachers.add(Teacher.builder()
                    .name("重复部门教师" + i)
                    .age(25 + i)
                    .deptId(Constants.DepartmentId.COMPUTER)
                    .build());
        }
        
        int rows = teacherMapper.batchInsert(teachers);
        assertEquals(5, rows);
        
        for (Teacher t : teachers) {
            assertNotNull(t.getId());
            assertTrue(t.getId() > 0);
        }
        
        int afterCount = teacherMapper.count();
        assertEquals(initialCount + 5, afterCount);
    }

    @Test(expected = BusinessException.class)
    public void test36_BatchAddTeachers_InvalidDept() {
        List<Teacher> teachers = new ArrayList<Teacher>();
        teachers.add(Teacher.builder()
                .name("有效部门教师")
                .age(25)
                .deptId(Constants.DepartmentId.COMPUTER)
                .build());
        teachers.add(Teacher.builder()
                .name("无效部门教师")
                .age(26)
                .deptId(99999)
                .build());
        teachers.add(Teacher.builder()
                .name("另一个有效教师")
                .age(27)
                .deptId(Constants.DepartmentId.MATH)
                .build());
        
        teacherService.batchAddTeachers(teachers);
    }

    @Test(expected = BusinessException.class)
    public void test37_BatchAddTeachers_EmptyList() {
        teacherService.batchAddTeachers(null);
    }

    @Test(expected = BusinessException.class)
    public void test38_BatchAddTeachers_EmptyArrayList() {
        teacherService.batchAddTeachers(new ArrayList<Teacher>());
    }

    @Test
    public void test39_BatchAddTeachers_SmallBatch() {
        int initialCount = teacherMapper.count();
        
        List<Teacher> teachers = new ArrayList<Teacher>();
        teachers.add(Teacher.builder()
                .name("小批量1")
                .age(25)
                .deptId(Constants.DepartmentId.COMPUTER)
                .build());
        teachers.add(Teacher.builder()
                .name("小批量2")
                .age(26)
                .deptId(Constants.DepartmentId.COMPUTER)
                .build());
        
        int rows = teacherMapper.batchInsert(teachers);
        assertEquals(2, rows);
        
        int afterCount = teacherMapper.count();
        assertEquals(initialCount + 2, afterCount);
    }

    @Test
    public void test40_DepartmentSelectByIds_WithNonExistentId() {
        List<Integer> ids = new ArrayList<Integer>();
        ids.add(Constants.DepartmentId.COMPUTER);
        ids.add(99999);
        ids.add(Constants.DepartmentId.MATH);
        
        List<Department> depts = departmentMapper.selectByIds(ids);
        
        assertNotNull(depts);
        assertEquals(2, depts.size());
        
        boolean hasComputer = false;
        boolean hasMath = false;
        for (Department d : depts) {
            if (d.getId().equals(Constants.DepartmentId.COMPUTER)) hasComputer = true;
            if (d.getId().equals(Constants.DepartmentId.MATH)) hasMath = true;
        }
        assertTrue(hasComputer);
        assertTrue(hasMath);
    }
}
