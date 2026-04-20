package com.example.mapper;

import com.example.entity.Department;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 部门数据访问接口
 */
public interface DepartmentMapper {

    /**
     * 查询所有部门
     *
     * @return 部门列表，按ID排序
     */
    List<Department> selectAll();

    /**
     * 根据ID查询部门
     *
     * @param id 部门ID
     * @return 部门对象，不存在返回null
     */
    Department selectById(@Param("id") Integer id);

    /**
     * 根据ID查询部门及下属教师（一对多关联）
     * 使用嵌套查询方式实现
     *
     * @param id 部门ID
     * @return 部门对象，包含教师列表
     */
    Department selectWithTeachersById(@Param("id") Integer id);

    /**
     * 统计部门数量
     *
     * @return 部门总数
     */
    int count();

    /**
     * 插入部门
     * 自动回填生成的主键到department.id
     *
     * @param department 部门对象
     * @return 影响行数
     */
    int insert(Department department);

    /**
     * 根据ID更新部门
     *
     * @param department 部门对象
     * @return 影响行数
     */
    int updateById(Department department);

    /**
     * 根据ID删除部门
     * 注意：需先删除关联的teacher记录（级联删除）
     *
     * @param id 部门ID
     * @return 影响行数
     */
    int deleteById(@Param("id") Integer id);

    /**
     * 根据ID列表批量查询部门
     * 用于批量校验部门是否存在
     *
     * @param ids 部门ID列表
     * @return 存在的部门列表
     */
    List<Department> selectByIds(@Param("ids") List<Integer> ids);

    /**
     * 分页查询部门
     * 支持部门名称模糊查询
     *
     * @param name   部门名称（模糊查询）
     * @param offset 偏移量
     * @param limit  限制数
     * @return 符合条件的部门列表
     */
    List<Department> selectByPage(@Param("name") String name,
                                 @Param("offset") int offset,
                                 @Param("limit") int limit);

    /**
     * 统计符合条件的部门数量
     * 与 selectByPage 使用相同的条件
     *
     * @param name 部门名称（模糊查询）
     * @return 符合条件的部门总数
     */
    int countByCondition(@Param("name") String name);
}
