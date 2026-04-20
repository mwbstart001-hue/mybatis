package com.example.mapper;

import com.example.entity.Teacher;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 教师数据访问接口
 */
public interface TeacherMapper {

    /**
     * 查询所有教师
     *
     * @return 教师列表，按ID排序
     */
    List<Teacher> selectAll();

    /**
     * 根据ID查询教师
     *
     * @param id 教师ID
     * @return 教师对象，不存在返回null
     */
    Teacher selectById(@Param("id") Integer id);

    /**
     * 根据部门ID查询教师（一对多关联内部使用）
     *
     * @param deptId 部门ID
     * @return 该部门下的教师列表
     */
    List<Teacher> selectByDeptId(@Param("deptId") Integer deptId);

    /**
     * 多参数查询教师
     *
     * @param deptId  部门ID
     * @param minAge  最小年龄
     * @param maxAge  最大年龄
     * @return 符合条件的教师列表
     */
    List<Teacher> selectByMultiParams(@Param("deptId") Integer deptId,
                                       @Param("minAge") Integer minAge,
                                       @Param("maxAge") Integer maxAge);

    /**
     * 动态SQL查询教师
     * 使用<where>标签自动处理条件拼接
     *
     * @param name   教师姓名（模糊查询）
     * @param deptId 部门ID
     * @return 符合条件的教师列表
     */
    List<Teacher> selectByDynamicSql(@Param("name") String name,
                                      @Param("deptId") Integer deptId);

    /**
     * 动态SQL查询教师（支持排序）
     * 使用 ${orderBy} 注入排序字段（需在 Service 层做白名单校验）
     *
     * @param name    教师姓名（模糊查询）
     * @param deptId  部门ID
     * @param orderBy 排序字段（如："age DESC", "name ASC"）
     * @return 符合条件的教师列表
     */
    List<Teacher> selectByDynamicSqlWithOrder(@Param("name") String name,
                                               @Param("deptId") Integer deptId,
                                               @Param("orderBy") String orderBy);

    /**
     * 批量插入教师
     * 使用 <foreach> 标签实现，避免循环单条插入
     *
     * @param teachers 教师列表
     * @return 影响行数
     */
    int batchInsert(@Param("list") List<Teacher> teachers);

    /**
     * 使用Map参数查询教师
     *
     * @param params 查询参数，包含：deptId, minAge, maxAge
     * @return 符合条件的教师列表
     */
    List<Teacher> selectByMap(Map<String, Object> params);

    /**
     * 统计教师数量
     *
     * @return 教师总数
     */
    int count();

    /**
     * 插入教师
     * 自动回填生成的主键到teacher.id
     *
     * @param teacher 教师对象
     * @return 影响行数
     */
    int insert(Teacher teacher);

    /**
     * 根据ID更新教师
     *
     * @param teacher 教师对象
     * @return 影响行数
     */
    int updateById(Teacher teacher);

    /**
     * 根据ID删除教师
     *
     * @param id 教师ID
     * @return 影响行数
     */
    int deleteById(@Param("id") Integer id);

    /**
     * 根据部门ID删除教师（级联删除用）
     *
     * @param deptId 部门ID
     * @return 影响行数
     */
    int deleteByDeptId(@Param("deptId") Integer deptId);

    /**
     * 分页查询教师
     * 支持姓名模糊查询和部门ID过滤
     *
     * @param name   教师姓名（模糊查询）
     * @param deptId 部门ID
     * @param offset 偏移量
     * @param limit  限制数
     * @return 符合条件的教师列表
     */
    List<Teacher> selectByPage(@Param("name") String name,
                                @Param("deptId") Integer deptId,
                                @Param("offset") int offset,
                                @Param("limit") int limit);

    /**
     * 统计符合条件的教师数量
     * 与 selectByPage 使用相同的条件
     *
     * @param name   教师姓名（模糊查询）
     * @param deptId 部门ID
     * @return 符合条件的教师总数
     */
    int countByCondition(@Param("name") String name,
                         @Param("deptId") Integer deptId);
}
