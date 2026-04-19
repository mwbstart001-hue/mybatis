# MyBatis CRUD 实战项目

## 一、项目概述

本项目是一个基于 MyBatis 3.5.13 的完整 CRUD 实战项目，包含多参数查询、动态 SQL、一对多关联查询等核心功能，并提供完整的 JUnit 测试。

### 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 1.8 | 编程语言 |
| MyBatis | 3.5.13 | ORM 框架 |
| MySQL | 8.0+ | 数据库 |
| JUnit | 4.13.2 | 测试框架 |
| Maven | 3.x | 构建工具 |

---

## 二、数据库设计

### 2.1 表结构

#### department 表

```sql
CREATE TABLE department (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    location VARCHAR(100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | INT | PRIMARY KEY, AUTO_INCREMENT | 主键 |
| name | VARCHAR(50) | NOT NULL | 部门名称 |
| location | VARCHAR(100) | - | 部门位置 |

#### teacher 表

```sql
CREATE TABLE teacher (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    age INT,
    dept_id INT,
    FOREIGN KEY (dept_id) REFERENCES department(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | INT | PRIMARY KEY, AUTO_INCREMENT | 主键 |
| name | VARCHAR(50) | NOT NULL | 教师姓名 |
| age | INT | - | 年龄 |
| dept_id | INT | FOREIGN KEY | 外键，关联 department.id |

### 2.2 测试数据

#### department 表初始数据

| id | name | location |
|----|------|----------|
| 1 | 计算机学院 | A楼 |
| 2 | 数学学院 | B楼 |
| 3 | 外语学院 | C楼 |

#### teacher 表初始数据

| id | name | age | dept_id |
|----|------|-----|---------|
| 1 | 张三 | 35 | 1 |
| 2 | 李四 | 42 | 1 |
| 3 | 王五 | 28 | 1 |
| 4 | 赵六 | 38 | 2 |
| 5 | 钱七 | 45 | 2 |
| 6 | 孙八 | 32 | 3 |
| 7 | 周九 | 50 | 3 |

**数据关系：**
- 计算机学院（id=1）：张三、李四、王五 → 3人
- 数学学院（id=2）：赵六、钱七 → 2人
- 外语学院（id=3）：孙八、周九 → 2人

---

## 三、实体类设计

### 3.1 Teacher 实体

```java
public class Teacher {
    private Integer id;
    private String name;
    private Integer age;
    private Integer deptId;
    
    // 无参构造
    public Teacher() { }
    
    // 部分参数构造（用于插入）
    public Teacher(String name, Integer age, Integer deptId) { }
    
    // 全参构造
    public Teacher(Integer id, String name, Integer age, Integer deptId) { }
    
    // Getter / Setter
    // toString()
}
```

### 3.2 Department 实体

```java
public class Department {
    private Integer id;
    private String name;
    private String location;
    private List<Teacher> teachers;  // 一对多关联
    
    // 无参构造
    public Department() { }
    
    // 部分参数构造
    public Department(String name, String location) { }
    
    // 全参构造
    public Department(Integer id, String name, String location, List<Teacher> teachers) { }
    
    // Getter / Setter
    // toString()
}
```

---

## 四、Mapper 接口设计

### 4.1 TeacherMapper

| 方法签名 | 说明 | 实现方式 |
|----------|------|----------|
| `List<Teacher> selectAll()` | 查询所有教师 | XML |
| `Teacher selectById(Integer id)` | 根据ID查询 | XML |
| `List<Teacher> selectByDeptId(Integer deptId)` | 按部门ID查询（一对多用） | XML |
| `int insert(Teacher teacher)` | 插入教师，回填主键 | XML, useGeneratedKeys |
| `int updateById(Teacher teacher)` | 根据ID更新 | XML |
| `int deleteById(Integer id)` | 根据ID删除 | XML |
| `int deleteByDeptId(Integer deptId)` | 按部门ID删除（级联用） | XML |
| `int count()` | 统计数量 | XML |
| `List<Teacher> selectByMultiParams(Integer deptId, Integer minAge, Integer maxAge)` | 多参数查询 | @Param 注解 |
| `List<Teacher> selectByDynamicSql(String name, Integer deptId)` | 动态SQL查询 | `<where>` + `<if>` |
| `List<Teacher> selectByMap(Map<String, Object> params)` | Map参数查询 | parameterType="map" |

### 4.2 DepartmentMapper

| 方法签名 | 说明 | 实现方式 |
|----------|------|----------|
| `List<Department> selectAll()` | 查询所有部门 | XML |
| `Department selectById(Integer id)` | 根据ID查询 | XML |
| `Department selectWithTeachersById(Integer id)` | 查询部门及下属教师 | 嵌套查询一对多 |
| `int insert(Department department)` | 插入部门，回填主键 | XML, useGeneratedKeys |
| `int updateById(Department department)` | 根据ID更新 | XML |
| `int deleteById(Integer id)` | 根据ID删除 | XML |
| `int count()` | 统计数量 | XML |

---

## 五、XML 映射文件详解

### 5.1 TeacherMapper.xml

#### 5.1.1 ResultMap 定义

```xml
<resultMap id="TeacherResultMap" type="Teacher">
    <id property="id" column="id"/>
    <result property="name" column="name"/>
    <result property="age" column="age"/>
    <result property="deptId" column="dept_id"/>
</resultMap>
```

#### 5.1.2 插入操作（useGeneratedKeys 回填主键）

```xml
<insert id="insert" parameterType="Teacher" useGeneratedKeys="true" keyProperty="id">
    INSERT INTO teacher (name, age, dept_id)
    VALUES (#{name}, #{age}, #{deptId})
</insert>
```

**关键点：**
- `useGeneratedKeys="true"`：启用主键回填
- `keyProperty="id"`：将生成的主键赋值到实体的 `id` 属性

#### 5.1.3 动态 SQL 查询（<where> 标签）

```xml
<select id="selectByDynamicSql" resultMap="TeacherResultMap">
    SELECT id, name, age, dept_id
    FROM teacher
    <where>
        <if test="name != null and name != ''">
            AND name LIKE CONCAT('%', #{name}, '%')
        </if>
        <if test="deptId != null">
            AND dept_id = #{deptId}
        </if>
    </where>
</select>
```

**`<where>` 标签特性：**
1. 自动添加 `WHERE` 关键字
2. 自动去除多余的 `AND` 或 `OR` 前缀
3. 如果没有条件满足，不生成 `WHERE` 子句

**场景测试：**

| 参数 | 生成的 SQL |
|------|-----------|
| `name=null, deptId=null` | `SELECT ... FROM teacher` |
| `name="张", deptId=null` | `SELECT ... FROM teacher WHERE name LIKE '%张%'` |
| `name=null, deptId=1` | `SELECT ... FROM teacher WHERE dept_id = 1` |
| `name="李", deptId=1` | `SELECT ... FROM teacher WHERE name LIKE '%李%' AND dept_id = 1` |

### 5.2 DepartmentMapper.xml

#### 5.2.1 一对多关联查询（嵌套查询方式）

```xml
<resultMap id="DepartmentResultMap" type="Department">
    <id property="id" column="id"/>
    <result property="name" column="name"/>
    <result property="location" column="location"/>
</resultMap>

<resultMap id="DepartmentWithTeachersResultMap" type="Department" extends="DepartmentResultMap">
    <collection property="teachers" ofType="Teacher" 
                column="id" 
                select="com.example.mapper.TeacherMapper.selectByDeptId"/>
</resultMap>

<select id="selectWithTeachersById" resultMap="DepartmentWithTeachersResultMap">
    SELECT id, name, location
    FROM department
    WHERE id = #{id}
</select>
```

**执行流程（N+1 问题）：**

1. 先执行主查询：
```sql
SELECT id, name, location FROM department WHERE id = 1
```

2. 对每条结果，执行嵌套查询（N次）：
```sql
-- N=1 时，执行 1 次
SELECT id, name, age, dept_id FROM teacher WHERE dept_id = 1
```

**优点：** SQL 简单，逻辑清晰
**缺点：** 存在 N+1 查询问题（如果查询多个部门，会执行 1 + N 次查询）

#### 5.2.2 级联删除说明

**注意：** 本项目中使用"先删子表，再删父表"的方式实现级联删除，而非依赖数据库外键的 `ON DELETE CASCADE`。

**代码示例：**
```java
// 1. 先删除子表（teacher）
int teacherRows = teacherMapper.deleteByDeptId(deptId);

// 2. 再删除父表（department）
int deptRows = departmentMapper.deleteById(deptId);
```

---

## 六、MyBatisUtil 工具类

### 6.1 核心修复点

#### 修复 1：InputStream 资源泄漏

**修复前（问题代码）：**
```java
static {
    try {
        String resource = "mybatis-config.xml";
        InputStream inputStream = Resources.getResourceAsStream(resource);
        sqlSessionFactory = new SqlSessionFactoryBuilder().build(inputStream);
        // 问题：inputStream 未关闭！
    } catch (IOException e) {
        throw new RuntimeException(e);
    }
}
```

**修复后：**
```java
static {
    String resource = "mybatis-config.xml";
    try (InputStream inputStream = Resources.getResourceAsStream(resource)) {
        sqlSessionFactory = new SqlSessionFactoryBuilder().build(inputStream);
    } catch (IOException e) {
        throw new RuntimeException("Failed to initialize MyBatis SqlSessionFactory", e);
    }
}
```

**说明：** 使用 `try-with-resources` 语句自动关闭流。

#### 修复 2：自动提交导致事务失控

**修复前（问题代码）：**
```java
public static SqlSession getSqlSession() {
    return sqlSessionFactory.openSession(true);  // 自动提交！
}
```

**问题场景：**
```java
public void transfer(Integer fromId, Integer toId, BigDecimal amount) {
    try (SqlSession session = MyBatisUtil.getSqlSession()) {
        accountMapper.deduct(fromId, amount);  // ① 立即提交！
        if (true) throw new RuntimeException("异常");  // ② 出错
        accountMapper.add(toId, amount);      // ③ 永远不执行
    }
    // 结果：fromId 扣款成功，toId 未入账！
}
```

**修复后：**
```java
public static SqlSession openSession() {
    return sqlSessionFactory.openSession(false);  // 手动提交
}

public static SqlSession openSession(boolean autoCommit) {
    return sqlSessionFactory.openSession(autoCommit);
}
```

### 6.2 模板方法

#### executeQuery（查询模板）

```java
public static <T> T executeQuery(Function<SqlSession, T> action) {
    try (SqlSession session = openSession()) {
        return action.apply(session);
    }
}
```

**使用示例：**
```java
List<Teacher> teachers = MyBatisUtil.executeQuery(session -> {
    TeacherMapper mapper = session.getMapper(TeacherMapper.class);
    return mapper.selectByDeptId(1);
});
```

**特性：**
- 自动管理 `SqlSession` 的打开和关闭
- 适用于查询操作（不需要事务控制）

#### executeTransaction（事务模板）

```java
public static <T> T executeTransaction(Function<SqlSession, T> action) {
    SqlSession session = null;
    try {
        session = openSession(false);
        T result = action.apply(session);
        session.commit();  // 成功则提交
        return result;
    } catch (Exception e) {
        if (session != null) {
            session.rollback();  // 异常则回滚
        }
        throw e;
    } finally {
        if (session != null) {
            session.close();
        }
    }
}
```

**使用示例：**
```java
Integer newTeacherId = MyBatisUtil.executeTransaction(session -> {
    TeacherMapper mapper = session.getMapper(TeacherMapper.class);
    Teacher t = new Teacher("测试教师", 25, 1);
    mapper.insert(t);
    return t.getId();
});
// 自动 commit 或 rollback
```

**特性：**
- 异常自动回滚
- 成功自动提交
- 自动关闭 `SqlSession`

---

## 七、测试类详解（TestCRUD）

### 7.1 测试环境设置

```java
@Before
public void init() {
    sqlSession = MyBatisUtil.openSession(false);  // 手动提交
    teacherMapper = sqlSession.getMapper(TeacherMapper.class);
    departmentMapper = sqlSession.getMapper(DepartmentMapper.class);
}

@After
public void destroy() {
    if (sqlSession != null) {
        sqlSession.rollback();  // 测试后自动回滚，防止数据污染
        sqlSession.close();
    }
}
```

**关键点：**
- `openSession(false)`：手动控制事务
- `@After` 中 `rollback()`：无论测试成功失败，都回滚数据
- 保证测试数据不会污染真实数据库

### 7.2 测试方法详解

#### test01_EntityConstructors - 实体构造函数测试

**测试目标：** 验证实体类的三个构造函数（无参、部分参数、全参）

**测试细节：**

| 构造函数 | 验证点 |
|----------|--------|
| 无参构造 | 所有字段为 `null` |
| 部分参数构造 | `id` 为 `null`，其他字段正确 |
| 全参构造 | 所有字段正确设置 |

**断言示例：**
```java
Teacher t1 = new Teacher();
assertNull(t1.getId());
assertNull(t1.getName());
assertNull(t1.getAge());
assertNull(t1.getDeptId());

Teacher t2 = new Teacher("TestTeacher", 25, 1);
assertNull(t2.getId());  // 部分构造，id 未设置
assertEquals("TestTeacher", t2.getName());
assertEquals(Integer.valueOf(25), t2.getAge());

Teacher t3 = new Teacher(999, "FullTeacher", 30, 2);
assertEquals(Integer.valueOf(999), t3.getId());  // 全参构造
assertEquals("FullTeacher", t3.getName());
```

#### test02_TeacherSelectAll - 查询所有教师

**测试目标：** 验证 `selectAll()` 方法返回所有 7 条测试数据

**预期数据：**
| 索引 | id | name | age | dept_id |
|------|----|------|-----|---------|
| 0 | 1 | 张三 | 35 | 1 |
| 1 | 2 | 李四 | 42 | 1 |
| 2 | 3 | 王五 | 28 | 1 |
| 3 | 4 | 赵六 | 38 | 2 |
| 4 | 5 | 钱七 | 45 | 2 |
| 5 | 6 | 孙八 | 32 | 3 |
| 6 | 7 | 周九 | 50 | 3 |

**断言示例：**
```java
List<Teacher> teachers = teacherMapper.selectAll();
assertNotNull(teachers);
assertEquals(7, teachers.size());  // 固定 7 条

Teacher t1 = teachers.get(0);
assertEquals(Integer.valueOf(1), t1.getId());
assertEquals("张三", t1.getName());
assertEquals(Integer.valueOf(35), t1.getAge());
assertEquals(Integer.valueOf(1), t1.getDeptId());

Teacher t7 = teachers.get(6);
assertEquals(Integer.valueOf(7), t7.getId());
assertEquals("周九", t7.getName());
assertEquals(Integer.valueOf(50), t7.getAge());
assertEquals(Integer.valueOf(3), t7.getDeptId());
```

#### test03_TeacherSelectById - 根据ID查询

**测试目标：** 验证 `selectById()` 方法返回正确的单条记录

**测试数据：**
| 测试ID | 预期name | 预期age | 预期dept_id |
|--------|----------|---------|-------------|
| 1 | 张三 | 35 | 1 |
| 5 | 钱七 | 45 | 2 |

**断言示例：**
```java
Teacher teacher = teacherMapper.selectById(1);
assertNotNull(teacher);
assertEquals(Integer.valueOf(1), teacher.getId());
assertEquals("张三", teacher.getName());
assertEquals(Integer.valueOf(35), teacher.getAge());
assertEquals(Integer.valueOf(1), teacher.getDeptId());

Teacher teacher5 = teacherMapper.selectById(5);
assertEquals("钱七", teacher5.getName());
assertEquals(Integer.valueOf(45), teacher5.getAge());
```

#### test04_TeacherSelectById_NotFound - 边界测试

**测试目标：** 验证查询不存在的 ID 时返回 `null`

**测试场景：**
| 测试场景 | 说明 |
|----------|------|
| `selectById(99999)` | 超大不存在ID |
| `selectById(-1)` | 负数ID |

**断言示例：**
```java
Teacher notExist = teacherMapper.selectById(99999);
assertNull(notExist);

Teacher notExist2 = teacherMapper.selectById(-1);
assertNull(notExist2);
```

#### test05_TeacherInsert - 插入测试

**测试目标：** 验证插入操作及 `useGeneratedKeys` 主键回填

**测试步骤：**

| 步骤 | 操作 | 预期结果 |
|------|------|----------|
| 1 | 查询初始数量 | `assertEquals(7, initialCount)` |
| 2 | 插入新教师 | `assertEquals(1, rows)` |
| 3 | 验证主键回填 | `assertNotNull(newTeacher.getId())` |
| 4 | 验证数量变化 | `assertEquals(8, afterCount)` |
| 5 | 查询验证数据 | 验证各字段值正确 |

**断言示例：**
```java
int initialCount = teacherMapper.count();
assertEquals(7, initialCount);

Teacher newTeacher = new Teacher("新增教师", 28, 1);
int rows = teacherMapper.insert(newTeacher);
assertEquals(1, rows);

assertNotNull(newTeacher.getId());  // 主键已回填
assertTrue(newTeacher.getId() > 7);  // 大于原有最大 ID

int afterCount = teacherMapper.count();
assertEquals(8, afterCount);

Teacher inserted = teacherMapper.selectById(newTeacher.getId());
assertNotNull(inserted);
assertEquals("新增教师", inserted.getName());
assertEquals(Integer.valueOf(28), inserted.getAge());
assertEquals(Integer.valueOf(1), inserted.getDeptId());
```

#### test06_TeacherUpdateById - 更新测试

**测试目标：** 验证根据ID更新操作

**测试步骤：**

| 步骤 | 操作 | 数据状态 |
|------|------|----------|
| 初始 | 查询 id=1 | name="张三", age=35, deptId=1 |
| 1 | 修改数据 | name="修改后的张三", age=99, deptId=2 |
| 2 | 执行更新 | `assertEquals(1, rows)` |
| 3 | 再次查询 | 验证修改后的值 |

**断言示例：**
```java
Teacher teacher = teacherMapper.selectById(1);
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
```

#### test07_TeacherDeleteById - 删除测试

**测试目标：** 验证根据ID删除操作

**测试步骤：**

| 步骤 | 操作 | 数量变化 |
|------|------|----------|
| 1 | 先插入一条测试数据 | count = 8 |
| 2 | 删除该数据 | `assertEquals(1, rows)` |
| 3 | 验证数量 | count = 7 |
| 4 | 验证已删除 | `assertNull(deleted)` |

**断言示例：**
```java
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
```

#### test08_DepartmentSelectAll - 查询所有部门

**测试目标：** 验证部门查询返回 3 条测试数据

**预期数据：**
| 索引 | id | name | location |
|------|----|------|----------|
| 0 | 1 | 计算机学院 | A楼 |
| 1 | 2 | 数学学院 | B楼 |
| 2 | 3 | 外语学院 | C楼 |

**断言示例：**
```java
List<Department> departments = departmentMapper.selectAll();
assertNotNull(departments);
assertEquals(3, departments.size());

Department d1 = departments.get(0);
assertEquals(Integer.valueOf(1), d1.getId());
assertEquals("计算机学院", d1.getName());
assertEquals("A楼", d1.getLocation());

Department d3 = departments.get(2);
assertEquals(Integer.valueOf(3), d3.getId());
assertEquals("外语学院", d3.getName());
assertEquals("C楼", d3.getLocation());
```

#### test09_DepartmentSelectById - 根据ID查询部门

**测试目标：** 验证部门单条查询

**测试数据：**
| id | 预期name | 预期location |
|----|----------|--------------|
| 1 | 计算机学院 | A楼 |
| 2 | 数学学院 | B楼 |
| 3 | 外语学院 | C楼 |

**断言示例：**
```java
Department dept1 = departmentMapper.selectById(1);
assertEquals("计算机学院", dept1.getName());
assertEquals("A楼", dept1.getLocation());

Department dept2 = departmentMapper.selectById(2);
assertEquals("数学学院", dept2.getName());
assertEquals("B楼", dept2.getLocation());
```

#### test10_DepartmentSelectById_NotFound - 部门边界测试

**测试目标：** 验证查询不存在的部门返回 `null`

```java
Department notExist = departmentMapper.selectById(99999);
assertNull(notExist);

Department notExist2 = departmentMapper.selectById(-1);
assertNull(notExist2);
```

#### test11_DepartmentOneToManyAssociation - 一对多关联查询

**测试目标：** 验证 `selectWithTeachersById()` 正确返回部门及下属教师

**预期关系：**
| 部门ID | 部门名称 | 教师数量 | 教师列表 |
|--------|----------|----------|----------|
| 1 | 计算机学院 | 3 | 张三(35)、李四(42)、王五(28) |
| 2 | 数学学院 | 2 | 赵六(38)、钱七(45) |
| 3 | 外语学院 | 2 | 孙八(32)、周九(50) |

**断言示例：**
```java
Department dept1 = departmentMapper.selectWithTeachersById(1);
assertEquals("计算机学院", dept1.getName());
assertEquals("A楼", dept1.getLocation());

assertNotNull(dept1.getTeachers());
assertEquals(3, dept1.getTeachers().size());

// 验证每个教师的 deptId 和具体字段
List<Teacher> teachers = dept1.getTeachers();
boolean foundZhangSan = false;
boolean foundLiSi = false;
boolean foundWangWu = false;

for (Teacher t : teachers) {
    assertEquals(Integer.valueOf(1), t.getDeptId());  // 所有教师都属于部门1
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

// 验证其他部门
Department dept2 = departmentMapper.selectWithTeachersById(2);
assertEquals(2, dept2.getTeachers().size());

Department dept3 = departmentMapper.selectWithTeachersById(3);
assertEquals(2, dept3.getTeachers().size());
```

#### test12_DepartmentInsert - 部门插入测试

**测试目标：** 验证部门插入及主键回填

**断言示例：**
```java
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
```

#### test13_DepartmentUpdateById - 部门更新测试

**测试目标：** 验证部门更新

**断言示例：**
```java
Department dept = departmentMapper.selectById(1);
assertEquals("计算机学院", dept.getName());
assertEquals("A楼", dept.getLocation());

dept.setName("修改后的计算机学院");
dept.setLocation("修改后的A楼");

int rows = departmentMapper.updateById(dept);
assertEquals(1, rows);

Department updated = departmentMapper.selectById(1);
assertEquals("修改后的计算机学院", updated.getName());
assertEquals("修改后的A楼", updated.getLocation());
```

#### test14_DepartmentCascadeDelete - 级联删除测试

**测试目标：** 验证"先删子表，再删父表"的级联删除策略

**测试步骤：**

| 步骤 | 操作 | 说明 |
|------|------|------|
| 1 | 插入新部门 | 创建测试部门 |
| 2 | 插入 2 个教师 | 关联到新部门 |
| 3 | 验证关联 | 部门应有 2 个教师 |
| 4 | 删除子表 | `deleteByDeptId()` 删除教师 |
| 5 | 删除父表 | `deleteById()` 删除部门 |
| 6 | 验证删除 | 教师和部门都应不存在 |

**断言示例：**
```java
// 准备数据
Department newDept = new Department("级联删除测试部门", "Z楼");
departmentMapper.insert(newDept);
assertNotNull(newDept.getId());

Teacher t1 = new Teacher("级联教师1", 25, newDept.getId());
Teacher t2 = new Teacher("级联教师2", 30, newDept.getId());
teacherMapper.insert(t1);
teacherMapper.insert(t2);

// 验证关联
Department deptWithTeachers = departmentMapper.selectWithTeachersById(newDept.getId());
assertEquals(2, deptWithTeachers.getTeachers().size());

// 先删子表
int teacherRows = teacherMapper.deleteByDeptId(newDept.getId());
assertEquals(2, teacherRows);

// 再删父表
int deptRows = departmentMapper.deleteById(newDept.getId());
assertEquals(1, deptRows);

// 验证已删除
Teacher deletedTeacher1 = teacherMapper.selectById(t1.getId());
assertNull(deletedTeacher1);

Teacher deletedTeacher2 = teacherMapper.selectById(t2.getId());
assertNull(deletedTeacher2);

Department deletedDept = departmentMapper.selectById(newDept.getId());
assertNull(deletedDept);
```

**注意：** 本项目使用代码实现级联删除，而非依赖数据库外键的 `ON DELETE CASCADE`。

#### test15_DynamicSqlWhereTag - 动态 SQL 测试

**测试目标：** 验证 `<where>` 标签在各种场景下的 SQL 生成

**测试场景：**

| 场景 | name 参数 | deptId 参数 | 预期结果数量 | 说明 |
|------|-----------|-------------|--------------|------|
| 场景1 | `null` | `null` | 7 | 无条件，返回全部 |
| 场景2 | `"张"` | `null` | 1 | 仅姓名模糊查询 |
| 场景3 | `null` | `1` | 3 | 仅部门筛选 |
| 场景4 | `"李"` | `1` | 1 | 两个条件都有 |
| 场景5 | `"不存在的名字"` | `null` | 0 | 无匹配数据 |

**断言示例：**
```java
// 场景1：无条件
List<Teacher> all = teacherMapper.selectByDynamicSql(null, null);
assertEquals(7, all.size());

// 场景2：仅姓名
List<Teacher> byName = teacherMapper.selectByDynamicSql("张", null);
assertEquals(1, byName.size());
assertEquals("张三", byName.get(0).getName());
assertEquals(Integer.valueOf(35), byName.get(0).getAge());

// 场景3：仅部门
List<Teacher> byDept = teacherMapper.selectByDynamicSql(null, 1);
assertEquals(3, byDept.size());
for (Teacher t : byDept) {
    assertEquals(Integer.valueOf(1), t.getDeptId());
}

// 场景4：两个条件
List<Teacher> byNameAndDept = teacherMapper.selectByDynamicSql("李", 1);
assertEquals(1, byNameAndDept.size());
assertEquals("李四", byNameAndDept.get(0).getName());
assertEquals(Integer.valueOf(1), byNameAndDept.get(0).getDeptId());

// 场景5：无匹配
List<Teacher> noMatch = teacherMapper.selectByDynamicSql("不存在的名字", null);
assertEquals(0, noMatch.size());
```

#### test16_MultiParamsQuery - 多参数查询测试

**测试目标：** 验证 `@Param` 注解多参数绑定

**测试场景：**

| 测试用例 | deptId | minAge | maxAge | 预期结果 | 说明 |
|----------|--------|--------|--------|----------|------|
| 用例1 | 1 | 30 | 50 | 2条 | 张三(35)、李四(42)，排除王五(28) |
| 用例2 | 1 | 20 | 50 | 3条 | 全部3人都在范围内 |
| 用例3 | 1 | 100 | 200 | 0条 | 无匹配 |

**断言示例：**
```java
// 用例1：年龄 30-50，排除王五(28)
List<Teacher> teachers = teacherMapper.selectByMultiParams(1, 30, 50);
assertEquals(2, teachers.size());
for (Teacher t : teachers) {
    assertEquals(Integer.valueOf(1), t.getDeptId());
    assertTrue(t.getAge() >= 30);
    assertTrue(t.getAge() <= 50);
}

// 用例2：年龄 20-50，全部匹配
List<Teacher> teachers2 = teacherMapper.selectByMultiParams(1, 20, 50);
assertEquals(3, teachers2.size());

// 用例3：无匹配
List<Teacher> noMatch = teacherMapper.selectByMultiParams(1, 100, 200);
assertEquals(0, noMatch.size());
```

#### test17_SelectByMapParams - Map 参数查询测试

**测试目标：** 验证 `parameterType="map"` 方式传参

**测试数据：**
- deptId=2（数学学院）
- minAge=40
- maxAge=50

**预期结果：** 钱七（45岁），赵六（38岁）被排除

**断言示例：**
```java
Map<String, Object> params = new HashMap<String, Object>();
params.put("deptId", 2);
params.put("minAge", 40);
params.put("maxAge", 50);

List<Teacher> teachers = teacherMapper.selectByMap(params);
assertEquals(1, teachers.size());
assertEquals("钱七", teachers.get(0).getName());
assertEquals(Integer.valueOf(45), teachers.get(0).getAge());
assertEquals(Integer.valueOf(2), teachers.get(0).getDeptId());
```

#### test18_SelectByDeptId - 按部门ID查询测试

**测试目标：** 验证 `selectByDeptId()` 方法（一对多关联内部使用）

**预期数据：**

| deptId | 预期数量 | 说明 |
|--------|----------|------|
| 1 | 3 | 计算机学院 |
| 2 | 2 | 数学学院 |
| 3 | 2 | 外语学院 |
| 999 | 0 | 不存在的部门 |

**断言示例：**
```java
List<Teacher> dept1Teachers = teacherMapper.selectByDeptId(1);
assertEquals(3, dept1Teachers.size());

List<Teacher> dept2Teachers = teacherMapper.selectByDeptId(2);
assertEquals(2, dept2Teachers.size());

List<Teacher> dept3Teachers = teacherMapper.selectByDeptId(3);
assertEquals(2, dept3Teachers.size());

List<Teacher> noTeachers = teacherMapper.selectByDeptId(999);
assertEquals(0, noTeachers.size());
```

#### test19_CountMethods - 统计方法测试

**测试目标：** 验证 `count()` 方法返回正确的统计数量

**断言示例：**
```java
int teacherCount = teacherMapper.count();
assertEquals(7, teacherCount);

int deptCount = departmentMapper.count();
assertEquals(3, deptCount);
```

#### test20_TransactionRollback - 事务回滚测试

**测试目标：** 验证手动事务控制和回滚功能

**测试步骤：**

| 步骤 | 操作 | 数量 |
|------|------|------|
| 初始 | 读取 count | 7 |
| 1 | 插入 2 条数据 | 9 |
| 2 | 执行 rollback | - |
| 3 | 验证数据已回滚 | 7 |

**断言示例：**
```java
int initialCount = teacherMapper.count();
assertEquals(7, initialCount);

// 插入数据
Teacher t1 = new Teacher("事务测试教师1", 25, 1);
Teacher t2 = new Teacher("事务测试教师2", 30, 1);
teacherMapper.insert(t1);
teacherMapper.insert(t2);

// 验证插入成功（事务中）
int countBeforeRollback = teacherMapper.count();
assertEquals(9, countBeforeRollback);

// 执行回滚
sqlSession.rollback();

// 验证数据已回滚
int countAfterRollback = teacherMapper.count();
assertEquals(7, countAfterRollback);

// 验证具体数据已不存在
Teacher deleted1 = teacherMapper.selectById(t1.getId());
assertNull(deleted1);

Teacher deleted2 = teacherMapper.selectById(t2.getId());
assertNull(deleted2);
```

#### test21_ExecuteQueryTemplate - executeQuery 模板测试

**测试目标：** 验证 `executeQuery()` 模板方法正确工作

**断言示例：**
```java
List<Teacher> teachers = MyBatisUtil.executeQuery(session -> {
    TeacherMapper mapper = session.getMapper(TeacherMapper.class);
    return mapper.selectByDeptId(1);
});

assertNotNull(teachers);
assertEquals(3, teachers.size());
for (Teacher t : teachers) {
    assertEquals(Integer.valueOf(1), t.getDeptId());
}
```

#### test22_ExecuteTransactionTemplate - executeTransaction 模板测试

**测试目标：** 验证 `executeTransaction()` 模板方法的事务管理

**测试步骤：**

| 步骤 | 操作 | 数量 |
|------|------|------|
| 初始 | count | 7 |
| 1 | executeTransaction 插入 | 8 |
| 2 | 验证插入成功 | - |
| 3 | 手动 rollback（当前 session） | 7 |

**断言示例：**
```java
int initialCount = teacherMapper.count();
assertEquals(7, initialCount);

// 使用模板插入（模板内部会 commit）
Integer newTeacherId = MyBatisUtil.executeTransaction(session -> {
    TeacherMapper mapper = session.getMapper(TeacherMapper.class);
    Teacher t = new Teacher("事务模板测试", 22, 2);
    mapper.insert(t);
    return t.getId();
});

// 验证插入成功
int afterCount = teacherMapper.count();
assertEquals(8, afterCount);

Teacher inserted = teacherMapper.selectById(newTeacherId);
assertNotNull(inserted);
assertEquals("事务模板测试", inserted.getName());

// 手动回滚（清理测试数据）
sqlSession.rollback();

int afterRollback = teacherMapper.count();
assertEquals(7, afterRollback);
```

---

## 八、配置文件说明

### 8.1 mybatis-config.xml

```xml
<?xml version="1.0" encoding="UTF-8" ?>
<!DOCTYPE configuration
        PUBLIC "-//mybatis.org//DTD Config 3.0//EN"
        "http://mybatis.org/dtd/mybatis-3-config.dtd">
<configuration>
    <properties resource="db.properties"/>
    
    <settings>
        <setting name="logImpl" value="STDOUT_LOGGING"/>
    </settings>

    <typeAliases>
        <package name="com.example.entity"/>
    </typeAliases>

    <environments default="development">
        <environment id="development">
            <transactionManager type="JDBC"/>
            <dataSource type="POOLED">
                <property name="driver" value="${jdbc.driver}"/>
                <property name="url" value="${jdbc.url}"/>
                <property name="username" value="${jdbc.username}"/>
                <property name="password" value="${jdbc.password}"/>
                <!-- 连接池配置 -->
                <property name="poolMaximumActiveConnections" value="20"/>
                <property name="poolMaximumIdleConnections" value="10"/>
                <property name="poolMaximumCheckoutTime" value="20000"/>
                <property name="poolTimeToWait" value="20000"/>
                <property name="poolPingQuery" value="SELECT 1"/>
                <property name="poolPingEnabled" value="true"/>
                <property name="poolPingConnectionsNotUsedFor" value="0"/>
            </dataSource>
        </environment>
    </environments>

    <mappers>
        <mapper resource="mapper/TeacherMapper.xml"/>
        <mapper resource="mapper/DepartmentMapper.xml"/>
    </mappers>
</configuration>
```

### 8.2 db.properties

```properties
jdbc.driver=com.mysql.cj.jdbc.Driver
jdbc.url=jdbc:mysql://localhost:3306/mybatis_demo?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
jdbc.username=root
jdbc.password=root
```

### 8.3 连接池配置说明

| 配置项 | 默认值 | 本项目值 | 说明 |
|--------|--------|----------|------|
| `poolMaximumActiveConnections` | 10 | 20 | 最大活跃连接数 |
| `poolMaximumIdleConnections` | 5 | 10 | 最大空闲连接数 |
| `poolMaximumCheckoutTime` | 20000ms | 20000ms | 连接超时时间 |
| `poolTimeToWait` | 20000ms | 20000ms | 获取连接等待时间 |
| `poolPingQuery` | 无 | `SELECT 1` | 连接检查 SQL |
| `poolPingEnabled` | false | true | 启用连接检查 |
| `poolPingConnectionsNotUsedFor` | 0 | 0 | 每次使用都检查 |

---

## 九、项目结构

```
07-mybatis/
├── pom.xml                          # Maven 配置
├── README.md                        # 本文档
├── .gitignore                       # Git 忽略文件
│
└── src/
    ├── main/
    │   ├── java/
    │   │   └── com/
    │   │       └── example/
    │   │           ├── entity/
    │   │           │   ├── Teacher.java           # 教师实体
    │   │           │   └── Department.java        # 部门实体
    │   │           ├── mapper/
    │   │           │   ├── TeacherMapper.java     # 教师 Mapper 接口
    │   │           │   └── DepartmentMapper.java  # 部门 Mapper 接口
    │   │           └── util/
    │   │               └── MyBatisUtil.java       # MyBatis 工具类
    │   │
    │   └── resources/
    │       ├── db.properties                       # 数据库配置
    │       ├── db.properties.example               # 配置模板
    │       ├── mybatis-config.xml                  # MyBatis 核心配置
    │       ├── mapper/
    │       │   ├── TeacherMapper.xml               # 教师 SQL 映射
    │       │   └── DepartmentMapper.xml            # 部门 SQL 映射
    │       └── sql/
    │           └── schema.sql                       # 建表脚本
    │
    └── test/
        └── java/
            └── com/
                └── example/
                    ├── TestCRUD.java               # 核心测试类（22个测试）
                    ├── TestMybatis.java            # 原始测试类
                    └── TestMybatisEnhanced.java    # 增强测试类
```

---

## 十、运行说明

### 10.1 环境准备

1. **安装 MySQL 8.0+**
2. **执行建表脚本：**
```bash
mysql -u root -p < src/main/resources/sql/schema.sql
```
3. **修改数据库配置：**
   - 复制 `db.properties.example` 为 `db.properties`
   - 修改用户名、密码等配置

### 10.2 Maven 命令

```bash
# 编译
mvn clean compile

# 编译测试代码
mvn test-compile

# 运行核心测试
mvn test -Dtest=TestCRUD

# 运行单个测试方法
mvn test -Dtest=TestCRUD#test11_DepartmentOneToManyAssociation

# 打包
mvn package
```

### 10.3 测试注意事项

1. **测试数据隔离：** 每个测试方法都在独立的事务中执行，`@After` 中自动 `rollback()`，不会污染数据库
2. **依赖固定数据：** 测试基于 `schema.sql` 中的固定测试数据（3部门、7教师）
3. **事务模板：** `executeTransaction` 模板内部会 `commit`，使用后需手动清理

---

## 十一、版本历史

| 版本 | 分支 | 说明 |
|------|------|------|
| v1 | `v1-qianshi` | 基础 MyBatis + 修复（InputStream 关闭、事务控制） |
| v2 | `v2-qianshi` | 完整 CRUD + 实体构造函数 + 22个测试用例 |

---

## 十二、常见问题

### Q1: 测试运行失败？

**可能原因：**
1. 数据库连接配置错误
2. 未执行 `schema.sql` 建表脚本
3. 测试数据被修改

**解决方案：**
1. 检查 `db.properties` 配置
2. 重新执行建表脚本：`mysql -u root -p < src/main/resources/sql/schema.sql`

### Q2: 一对多查询返回空集合？

**可能原因：** 嵌套查询方式需要 `TeacherMapper.selectByDeptId` 存在

**解决方案：** 确保 `TeacherMapper.xml` 中定义了 `selectByDeptId`

### Q3: useGeneratedKeys 不生效？

**可能原因：**
1. 数据库表主键未设置 `AUTO_INCREMENT`
2. 未正确配置 `keyProperty`

**解决方案：**
1. 检查表定义：`id INT PRIMARY KEY AUTO_INCREMENT`
2. 确保配置：`useGeneratedKeys="true" keyProperty="id"`

### Q4: 事务回滚不生效？

**可能原因：**
1. 使用了 `openSession(true)` 自动提交
2. 数据库引擎不是 InnoDB（MyISAM 不支持事务）

**解决方案：**
1. 使用 `openSession(false)` 手动提交
2. 检查表引擎：`SHOW CREATE TABLE teacher;`
3. 修改引擎：`ALTER TABLE teacher ENGINE=InnoDB;`

---

## 十三、参考链接

- [MyBatis 官方文档](https://mybatis.org/mybatis-3/zh/)
- [MyBatis XML 映射配置](https://mybatis.org/mybatis-3/zh/sqlmap-xml.html)
- [MyBatis 动态 SQL](https://mybatis.org/mybatis-3/zh/dynamic-sql.html)
