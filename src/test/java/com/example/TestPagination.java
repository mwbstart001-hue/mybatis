package com.example;

import com.example.common.PageParam;
import com.example.common.PageResult;
import com.example.constant.Constants;
import com.example.entity.Department;
import com.example.entity.Teacher;
import com.example.service.DepartmentService;
import com.example.service.TeacherService;
import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import java.util.List;

import static org.junit.Assert.*;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TestPagination {

    private TeacherService teacherService;
    private DepartmentService departmentService;

    @Before
    public void init() {
        teacherService = new TeacherService();
        departmentService = new DepartmentService();
    }

    @Test
    public void test01_PageParamValidation() {
        // 测试默认值
        PageParam defaultParam = new PageParam();
        assertEquals(1, defaultParam.getPageNum());
        assertEquals(10, defaultParam.getPageSize());
        assertEquals(0, defaultParam.getOffset());
        assertEquals(10, defaultParam.getLimit());

        // 测试负参数
        PageParam negativeParam = new PageParam(-1, -5);
        assertEquals(1, negativeParam.getPageNum());
        assertEquals(10, negativeParam.getPageSize());

        // 测试正常参数
        PageParam normalParam = new PageParam(2, 20);
        assertEquals(2, normalParam.getPageNum());
        assertEquals(20, normalParam.getPageSize());
        assertEquals(20, normalParam.getOffset());
        assertEquals(20, normalParam.getLimit());

        // 测试超过最大页大小
        PageParam maxParam = new PageParam(1, 2000);
        assertEquals(1000, maxParam.getPageSize());
    }

    @Test
    public void test02_TeacherPagination_EmptyCondition() {
        PageParam pageParam = new PageParam(1, 5);
        PageResult<Teacher> result = teacherService.queryByPage(null, null, pageParam);

        assertNotNull(result);
        assertNotNull(result.getList());
        assertEquals(Constants.TestData.TEACHER_COUNT, result.getTotal());
        assertEquals(1, result.getPageNum());
        assertEquals(5, result.getPageSize());
        assertEquals((int) Math.ceil((double) Constants.TestData.TEACHER_COUNT / 5), result.getTotalPages());
        assertTrue(result.getList().size() <= 5);
    }

    @Test
    public void test03_TeacherPagination_WithDepartmentFilter() {
        PageParam pageParam = new PageParam(1, 10);
        PageResult<Teacher> result = teacherService.queryByPage(null, Constants.DepartmentId.COMPUTER, pageParam);

        assertNotNull(result);
        assertNotNull(result.getList());
        assertEquals(Constants.TestData.DEPT_1_TEACHER_COUNT, result.getTotal());
        assertEquals(1, result.getPageNum());
        assertEquals(10, result.getPageSize());
        assertEquals(1, result.getTotalPages());
        assertEquals(Constants.TestData.DEPT_1_TEACHER_COUNT, result.getList().size());

        // 验证所有教师都属于计算机学院
        for (Teacher teacher : result.getList()) {
            assertEquals(Integer.valueOf(Constants.DepartmentId.COMPUTER), teacher.getDeptId());
        }
    }

    @Test
    public void test04_TeacherPagination_WithNameFilter() {
        PageParam pageParam = new PageParam(1, 10);
        PageResult<Teacher> result = teacherService.queryByPage("张", null, pageParam);

        assertNotNull(result);
        assertNotNull(result.getList());
        // 应该只找到张三
        assertEquals(1, result.getTotal());
        assertEquals(1, result.getList().size());
        assertEquals("张三", result.getList().get(0).getName());
    }

    @Test
    public void test05_TeacherPagination_CombinedFilter() {
        PageParam pageParam = new PageParam(1, 10);
        PageResult<Teacher> result = teacherService.queryByPage("李", Constants.DepartmentId.COMPUTER, pageParam);

        assertNotNull(result);
        assertNotNull(result.getList());
        // 应该只找到李四（计算机学院）
        assertEquals(1, result.getTotal());
        assertEquals(1, result.getList().size());
        assertEquals("李四", result.getList().get(0).getName());
        assertEquals(Integer.valueOf(Constants.DepartmentId.COMPUTER), result.getList().get(0).getDeptId());
    }

    @Test
    public void test06_TeacherPagination_MultiplePages() {
        // 每页1条，应该有7页
        PageParam pageParam = new PageParam(2, 1);
        PageResult<Teacher> result = teacherService.queryByPage(null, null, pageParam);

        assertNotNull(result);
        assertNotNull(result.getList());
        assertEquals(Constants.TestData.TEACHER_COUNT, result.getTotal());
        assertEquals(2, result.getPageNum());
        assertEquals(1, result.getPageSize());
        assertEquals(Constants.TestData.TEACHER_COUNT, result.getTotalPages());
        assertEquals(1, result.getList().size());
    }

    @Test
    public void test07_DepartmentPagination_EmptyCondition() {
        PageParam pageParam = new PageParam(1, 10);
        PageResult<Department> result = departmentService.queryByPage(null, pageParam);

        assertNotNull(result);
        assertNotNull(result.getList());
        assertEquals(Constants.TestData.DEPARTMENT_COUNT, result.getTotal());
        assertEquals(1, result.getPageNum());
        assertEquals(10, result.getPageSize());
        assertEquals(1, result.getTotalPages());
        assertEquals(Constants.TestData.DEPARTMENT_COUNT, result.getList().size());
    }

    @Test
    public void test08_DepartmentPagination_WithNameFilter() {
        PageParam pageParam = new PageParam(1, 10);
        PageResult<Department> result = departmentService.queryByPage("计算机", pageParam);

        assertNotNull(result);
        assertNotNull(result.getList());
        // 应该只找到计算机学院
        assertEquals(1, result.getTotal());
        assertEquals(1, result.getList().size());
        assertEquals("计算机学院", result.getList().get(0).getName());
    }

    @Test
    public void test09_DepartmentPagination_InvalidName() {
        PageParam pageParam = new PageParam(1, 10);
        PageResult<Department> result = departmentService.queryByPage("不存在的部门", pageParam);

        assertNotNull(result);
        assertNotNull(result.getList());
        assertEquals(0, result.getTotal());
        assertEquals(0, result.getList().size());
        assertEquals(0, result.getTotalPages());
    }

    @Test
    public void test10_PageResultCalculation() {
        // 测试总页数计算
        PageResult<Teacher> result1 = new PageResult<>(null, 10, 1, 5);
        assertEquals(2, result1.getTotalPages());

        PageResult<Teacher> result2 = new PageResult<>(null, 11, 1, 5);
        assertEquals(3, result2.getTotalPages());

        PageResult<Teacher> result3 = new PageResult<>(null, 0, 1, 5);
        assertEquals(0, result3.getTotalPages());
    }

    @Test
    public void test11_TeacherPagination_ShortCircuit_ZeroCount() {
        // 测试教师分页：count=0 时短路返回空 PageResult
        PageParam pageParam = new PageParam(1, 10);
        // 使用不存在的教师姓名和不存在的部门ID，确保 count=0
        PageResult<Teacher> result = teacherService.queryByPage("不存在的教师姓名", 999999, pageParam);

        assertNotNull(result);
        assertNotNull(result.getList());
        assertEquals(0, result.getTotal());
        assertEquals(0, result.getList().size());
        assertEquals(0, result.getTotalPages());
        assertEquals(1, result.getPageNum());
        assertEquals(10, result.getPageSize());
    }

    @Test
    public void test12_TeacherPagination_ShortCircuit_NonExistentDept() {
        // 测试教师分页：使用不存在的部门ID，确保 count=0 短路
        PageParam pageParam = new PageParam(1, 10);
        // 使用存在的教师姓名前缀，但不存在的部门ID
        PageResult<Teacher> result = teacherService.queryByPage("张", 999999, pageParam);

        assertNotNull(result);
        assertNotNull(result.getList());
        assertEquals(0, result.getTotal());
        assertEquals(0, result.getList().size());
        assertEquals(0, result.getTotalPages());
    }

    @Test
    public void test13_DepartmentPagination_ShortCircuit_ZeroCount() {
        // 测试部门分页：count=0 时短路返回空 PageResult
        PageParam pageParam = new PageParam(1, 10);
        // 使用不存在的部门名称，确保 count=0
        PageResult<Department> result = departmentService.queryByPage("不存在的部门名称XXXX", pageParam);

        assertNotNull(result);
        assertNotNull(result.getList());
        assertEquals(0, result.getTotal());
        assertEquals(0, result.getList().size());
        assertEquals(0, result.getTotalPages());
        assertEquals(1, result.getPageNum());
        assertEquals(10, result.getPageSize());
    }
}
