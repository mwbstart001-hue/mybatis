# MyBatis Demo 测试指南

本文档包含完整的测试脚本、参数说明、运行过程和预期结果。

---

## 前置条件

在运行测试前，请确保已完成以下步骤：

### 1. 数据库已创建并初始化

```bash
mysql -u root -p < src/main/resources/sql/schema.sql
```

### 2. 数据库连接已配置

```bash
cp src/main/resources/db.properties.example src/main/resources/db.properties
```

编辑 `db.properties`：
```properties
jdbc.driver=com.mysql.cj.jdbc.Driver
jdbc.url=jdbc:mysql://localhost:3306/mybatis_demo?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
jdbc.username=root
jdbc.password=你的MySQL密码
```

### 3. 项目已编译

```bash
mvn clean compile
```

---

## 快速测试命令

### 运行所有测试

```bash
mvn test
```

### 运行指定测试类

```bash
mvn test -Dtest=TestCRUD
```

```bash
mvn test -Dtest=TestCRUDComplete
```

### 运行单个测试方法

```bash
mvn test -Dtest=TestCRUD#test04_Teacher_Insert
```

---

## 测试方法详解

### TestCRUD 测试类

#### test01_EntityConstructors - 实体构造函数测试

**测试目标**：验证 Entity 类的各种构造函数能正确创建对象

**参数说明**：
| 构造方式 | 示例 |
|----------|------|
| 无参构造 | `new Teacher()` / `new Department()` |
| 带参构造 | `new Teacher("姓名", age, deptId)` |
| 全参构造 | `new Teacher(id, "姓名", age, deptId)` |

**运行过程**：
1. 创建 Teacher 对象（无参）
2. 创建 Teacher 对象（带参）
3. 创建 Teacher 对象（全参）
4. 创建 Department 对象（各种构造）
5. 验证各属性值正确

**预期结果**：
```
✅ 实体构造函数测试通过
```

**断言验证**：
```java
assertNull(t1.getId());           // 无参构造 id 为 null
assertEquals("TestTeacher", t2.getName());  // 带参构造 name 匹配
assertEquals(Integer.valueOf(999), t3.getId());  // 全参构造 id 匹配
```

---

#### test02_TeacherSelectAll - Teacher 查询全部

**测试目标**：验证 `selectAll()` 方法能返回所有教师

**方法签名**：
```java
List<Teacher> selectAll();
```

**参数说明**：无参数

**SQL 语句**：
```sql
SELECT id, name, age, dept_id FROM teacher ORDER BY id
```

**运行过程**：
1. 调用 `teacherMapper.selectAll()`
2. 验证返回的 List 不为 null
3. 验证返回的 List 数量 > 0（因为有测试数据）

**预期结果**：
```
查询到 7 个教师
  Teacher{id=1, name='张三', age=35, deptId=1}
  Teacher{id=2, name='李四', age=42, deptId=1}
  Teacher{id=3, name='王五', age=28, deptId=1}
  Teacher{id=4, name='赵六', age=38, deptId=2}
  Teacher{id=5, name='钱七', age=45, deptId=2}
  Teacher{id=6, name='孙八', age=32, deptId=3}
  Teacher{id=7, name='周九', age=50, deptId=3}
✅ Teacher selectAll 测试通过
```

**断言验证**：
```java
assertNotNull(teachers);          // 结果不为 null
assertTrue(teachers.size() > 0);  // 数量 > 0
```

---

#### test03_TeacherSelectById - Teacher 按 ID 查询

**测试目标**：验证 `selectById()` 方法能正确返回指定 ID 的教师

**方法签名**：
```java
Teacher selectById(@Param("id") Integer id);
```

**参数说明**：
| 参数 | 类型 | 说明 |
|------|------|------|
| id | Integer | 教师 ID（测试数据中 ID=1 为张三） |

**SQL 语句**：
```sql
SELECT id, name, age, dept_id FROM teacher WHERE id = ?
```

**运行过程**：
1. 调用 `teacherMapper.selectById(1)`
2. 验证返回的 Teacher 不为 null
3. 验证 id = 1

**预期结果**：
```
查询到教师：Teacher{id=1, name='张三', age=35, deptId=1}
✅ Teacher selectById 测试通过
```

**断言验证**：
```java
assertNotNull(teacher);              // 查询结果不为 null
assertEquals(Integer.valueOf(1), teacher.getId());  // id 匹配
assertNotNull(teacher.getName());    // name 不为 null
```

---

#### test04_TeacherInsert - Teacher 插入（useGeneratedKeys）

**测试目标**：验证 `insert()` 方法能正确插入数据，且 `useGeneratedKeys` 能自动回填主键

**方法签名**：
```java
int insert(Teacher teacher);
```

**参数说明**：
| 参数 | 类型 | 说明 |
|------|------|------|
| teacher | Teacher | 教师对象（name, age, deptId 必需） |

**关键配置**：
```xml
<insert id="insert" parameterType="Teacher" useGeneratedKeys="true" keyProperty="id">
    INSERT INTO teacher (name, age, dept_id)
    VALUES (#{name}, #{age}, #{deptId})
</insert>
```

**运行过程**：
1. 记录插入前的数量：`teacherMapper.count()`
2. 创建 Teacher 对象：`new Teacher("新增教师", 28, 1)`
3. 调用 `teacherMapper.insert(teacher)`
4. 验证影响行数 = 1
5. 验证 `teacher.getId()` 不为 null（主键已回填）
6. 验证插入后的数量 = 插入前 + 1
7. 验证 `selectById()` 能查到新插入的记录

**预期结果**：
```
插入前数量: 7
创建待插入对象: Teacher{id=null, name='新增教师_Test', age=28, deptId=1}
插入前 id: null
影响行数: 1
插入后回填 id: 8  (或其他自增值)
插入后数量: 8
验证查询结果: Teacher{id=8, name='新增教师_Test', age=28, deptId=1}
✅ Teacher insert 测试通过（useGeneratedKeys 回填主键）
```

**断言验证**：
```java
assertEquals(1, rows);                         // 影响行数 = 1
assertNotNull(newTeacher.getId());              // 主键已回填
assertEquals(initialCount + 1, afterCount);    // 数量 + 1
assertEquals("新增教师_Test", inserted.getName());  // 数据正确
```

---

#### test05_TeacherUpdateById - Teacher 更新

**测试目标**：验证 `updateById()` 方法能正确更新数据

**方法签名**：
```java
int updateById(Teacher teacher);
```

**参数说明**：
| 参数 | 类型 | 说明 |
|------|------|------|
| teacher | Teacher | 教师对象（id 必需，其他字段为更新值） |

**SQL 语句**：
```sql
UPDATE teacher 
SET name = ?, age = ?, dept_id = ? 
WHERE id = ?
```

**运行过程**：
1. 查询现有教师：`teacherMapper.selectById(1)`
2. 记录原始值（name, age）
3. 修改对象属性：`setName("修改后的名字")`, `setAge(99)`
4. 调用 `teacherMapper.updateById(teacher)`
5. 验证影响行数 = 1
6. 再次查询验证更新生效

**预期结果**：
```
原始数据: name=张三, age=35
修改后数据: name=修改后的名字_UpdateTest, age=99
影响行数: 1
验证更新结果: Teacher{id=1, name='修改后的名字_UpdateTest', age=99, deptId=1}
✅ Teacher updateById 测试通过
```

**断言验证**：
```java
assertEquals(1, rows);                                    // 影响行数 = 1
assertEquals("修改后的名字_UpdateTest", updated.getName());  // name 已更新
assertEquals(Integer.valueOf(99), updated.getAge());      // age 已更新
```

---

#### test06_TeacherDeleteById - Teacher 删除

**测试目标**：验证 `deleteById()` 方法能正确删除数据

**方法签名**：
```java
int deleteById(@Param("id") Integer id);
```

**参数说明**：
| 参数 | 类型 | 说明 |
|------|------|------|
| id | Integer | 要删除的教师 ID |

**SQL 语句**：
```sql
DELETE FROM teacher WHERE id = ?
```

**运行过程**：
1. 先插入一个测试教师（避免删除已有数据）
2. 记录删除前的数量
3. 调用 `teacherMapper.deleteById(newTeacherId)`
4. 验证影响行数 = 1
5. 验证删除后的数量 = 删除前 - 1
6. 验证 `selectById()` 返回 null

**预期结果**：
```
插入测试教师: id=8
删除前数量: 8
影响行数: 1
删除后数量: 7
验证: selectById(8) 返回 null
✅ Teacher deleteById 测试通过
```

**断言验证**：
```java
assertEquals(1, rows);                      // 影响行数 = 1
assertEquals(beforeCount - 1, afterCount);  // 数量 - 1
assertNull(deleted);                         // 已删除
```

---

#### test07_DepartmentSelectAll - Department 查询全部

**测试目标**：验证 `selectAll()` 方法能返回所有部门

**方法签名**：
```java
List<Department> selectAll();
```

**SQL 语句**：
```sql
SELECT id, name, location FROM department ORDER BY id
```

**预期结果**：
```
查询到 3 个部门
  Department{id=1, name='计算机学院', location='A楼', teachers=null}
  Department{id=2, name='数学学院', location='B楼', teachers=null}
  Department{id=3, name='外语学院', location='C楼', teachers=null}
✅ Department selectAll 测试通过
```

---

#### test08_DepartmentSelectById - Department 按 ID 查询

**测试目标**：验证 `selectById()` 方法能正确返回指定 ID 的部门

**方法签名**：
```java
Department selectById(@Param("id") Integer id);
```

**预期结果**：
```
查询到部门：Department{id=1, name='计算机学院', location='A楼', teachers=null}
✅ Department selectById 测试通过
```

---

#### test09_DepartmentSelectWithTeachers - 一对多关联查询

**测试目标**：验证 `selectWithTeachersById()` 方法能正确关联查询部门及其教师列表

**方法签名**：
```java
Department selectWithTeachersById(@Param("id") Integer id);
```

**关键配置**：
```xml
<resultMap id="DepartmentWithTeachersResultMap" type="Department" extends="DepartmentResultMap">
    <collection property="teachers" ofType="Teacher" column="id" 
                select="com.example.mapper.TeacherMapper.selectByDeptId"/>
</resultMap>
```

**运行过程**：
1. 先查部门表：`SELECT id, name, location FROM department WHERE id = 1`
2. 再查教师表：`SELECT id, name, age, dept_id FROM teacher WHERE dept_id = 1`
3. MyBatis 自动组装 teachers 列表

**预期结果**：
```
部门：计算机学院
教师数量：3
  - Teacher{id=1, name='张三', age=35, deptId=1}
  - Teacher{id=2, name='李四', age=42, deptId=1}
  - Teacher{id=3, name='王五', age=28, deptId=1}
✅ Department 一对多关联查询测试通过
```

**断言验证**：
```java
assertNotNull(dept);                           // 部门不为 null
assertNotNull(dept.getTeachers());             // teachers 列表不为 null
assertTrue(dept.getTeachers().size() > 0);     // 有教师数据
```

---

#### test10_DepartmentInsert - Department 插入

**测试目标**：验证 `insert()` 方法能正确插入部门，且主键自动回填

**方法签名**：
```java
int insert(Department department);
```

**预期结果**：
```
插入前数量: 3
创建待插入对象: Department{id=null, name='新增部门_Test', location='F楼', teachers=null}
影响行数: 1
回填主键: 4
插入后数量: 4
验证查询结果: Department{id=4, name='新增部门_Test', location='F楼', teachers=null}
✅ Department insert 测试通过
```

---

#### test11_DepartmentUpdateById - Department 更新

**测试目标**：验证 `updateById()` 方法能正确更新部门

**预期结果**：
```
原始数据: name=计算机学院
修改后数据: name=修改后的部门名_UpdateTest, location=修改后的位置_UpdateTest
影响行数: 1
验证更新结果: Department{id=1, name='修改后的部门名_UpdateTest', location='修改后的位置_UpdateTest', teachers=null}
✅ Department updateById 测试通过
```

---

#### test12_DepartmentCascadeDelete - 级联删除（先删子再删父）

**测试目标**：验证删除部门前必须先删除关联的教师（外键约束）

**方法组合**：
```java
// 1. 先删子表
int deleteByDeptId(@Param("deptId") Integer deptId);

// 2. 再删父表
int deleteById(@Param("id") Integer id);
```

**运行过程**：
1. 插入测试部门
2. 插入 2 个教师，关联到新部门
3. 验证部门有 2 个教师
4. **先删子表**：`deleteByDeptId(deptId)` → 删除 2 个教师
5. **再删父表**：`deleteById(deptId)` → 删除部门
6. 验证教师和部门都已删除

**预期结果**：
```
插入测试部门: id=4
插入 2 个教师，deptId=4
验证: 部门有 2 个教师
先删子表（teacher）: 删除 2 条
再删父表（department）: 删除 1 条
验证: 教师和部门都已删除
✅ Department 级联删除测试通过（先删子再删父）
```

**关键说明**：
- 如果直接删除有子记录的部门，会报外键约束错误
- 正确顺序：**先删子表（teacher），再删父表（department）**

---

#### test13_DynamicSqlWhereTag - 动态 SQL <where> 标签

**测试目标**：验证 `<where>` 标签能正确处理各种条件组合

**方法签名**：
```java
List<Teacher> selectByDynamicSql(@Param("name") String name, 
                                   @Param("deptId") Integer deptId);
```

**关键配置**：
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

**<where> 标签功能**：
1. 所有条件为空时，**不生成 WHERE 子句**
2. 有条件时，**自动添加 WHERE 关键字**
3. 自动忽略条件开头的 **AND/OR**

**测试场景**：

| 场景 | name | deptId | 生成的 SQL |
|------|------|--------|-----------|
| 场景 1 | null | null | `SELECT ... FROM teacher`（无 WHERE） |
| 场景 2 | "张" | null | `WHERE name LIKE '%张%'` |
| 场景 3 | null | 1 | `WHERE dept_id = 1` |
| 场景 4 | "李" | 1 | `WHERE name LIKE '%李%' AND dept_id = 1` |

**预期结果**：
```
【场景1: 两个条件都为空】
  ✓ 查询到 7 个教师

【场景2: 只有 name 条件】
  ✓ name='张' 查询到 1 个教师（张三）

【场景3: 只有 deptId 条件】
  ✓ deptId=1 查询到 3 个教师（张三、李四、王五）

【场景4: 两个条件都有】
  ✓ name='李' 且 deptId=1 查询到 1 个教师（李四）

✅ 动态 SQL <where> 标签测试通过
```

---

#### test14_MultiParamsQuery - 多参数查询（@Param 注解）

**测试目标**：验证 `@Param` 注解能正确绑定多个参数

**方法签名**：
```java
List<Teacher> selectByMultiParams(@Param("deptId") Integer deptId,
                                   @Param("minAge") Integer minAge,
                                   @Param("maxAge") Integer maxAge);
```

**SQL 语句**：
```sql
SELECT id, name, age, dept_id
FROM teacher
WHERE dept_id = #{deptId}
  AND age >= #{minAge}
  AND age <= #{maxAge}
```

**测试参数**：
- `deptId = 1`（计算机学院）
- `minAge = 20`
- `maxAge = 50`

**预期结果**：
```
查询到 3 个教师
  - Teacher{id=1, name='张三', age=35, deptId=1}
  - Teacher{id=2, name='李四', age=42, deptId=1}
  - Teacher{id=3, name='王五', age=28, deptId=1}
每个教师的 deptId=1，age 在 20-50 之间
✅ 多参数查询测试通过
```

**断言验证**：
```java
assertEquals(Integer.valueOf(1), t.getDeptId());  // deptId 匹配
assertTrue(t.getAge() >= 20);                       // age >= minAge
assertTrue(t.getAge() <= 50);                       // age <= maxAge
```

---

#### test15_MapParamsQuery - Map 参数查询

**测试目标**：验证 Map 参数能正确绑定到 SQL

**方法签名**：
```java
List<Teacher> selectByMap(Map<String, Object> params);
```

**参数构造**：
```java
Map<String, Object> params = new HashMap<>();
params.put("deptId", 1);
params.put("minAge", 20);
params.put("maxAge", 50);
```

**SQL 引用**：
```sql
WHERE dept_id = #{deptId}    -- 从 Map 取 key="deptId" 的值
  AND age >= #{minAge}        -- 从 Map 取 key="minAge" 的值
  AND age <= #{maxAge}        -- 从 Map 取 key="maxAge" 的值
```

**预期结果**：
```
创建 Map 参数: {deptId=1, minAge=20, maxAge=50}
查询到 3 个教师
✅ Map 参数查询测试通过
```

---

#### test16_TransactionRollback - 事务回滚测试

**测试目标**：验证 `openSession(false)` 手动提交模式下，未 commit 的数据不会持久化

**测试类配置**：
```java
@Before
public void init() {
    sqlSession = MyBatisUtil.openSession(false);  // 手动提交模式
}

@After
public void destroy() {
    if (sqlSession != null) {
        sqlSession.rollback();   // 自动回滚
        sqlSession.close();
    }
}
```

**运行过程**：
1. 记录初始数量
2. 插入 2 个教师（未 commit）
3. 验证当前 session 中数量增加
4. 抛出异常模拟业务失败
5. 验证当前 session 中数量不变（因为未 commit）
6. `@After` 自动 rollback

**预期结果**：
```
初始数量: 7
插入教师 1
插入教师 2
当前 session 数量: 9
捕获到异常: 模拟业务异常，触发回滚
未提交，数量不变: 7
✅ 事务回滚测试通过（@After 中 rollback 保证数据不污染）
```

**关键说明**：
- `openSession(false)` = 手动提交模式
- 未调用 `commit()` 时，DML 操作只在当前 session 可见
- `@After` 自动 `rollback()`，测试数据不会污染数据库
- 这是**正常的测试设计**，保证测试的独立性

---

## TestCRUDComplete 测试类

这个测试类包含更详细的输出，包括：
- **参数说明**：方法签名、参数含义、返回类型
- **运行过程**：详细的执行步骤
- **结果预期**：Assert 断言验证

### 运行方式

```bash
mvn test -Dtest=TestCRUDComplete
```

### 示例输出

```
================================================================================
  Teacher insert 插入（useGeneratedKeys 回填主键）
================================================================================

【参数说明】
  - 方法签名: int insert(Teacher teacher)
  - 参数: Teacher 对象（name, age, deptId）
  - 返回: 影响行数（int）
  - 特殊: useGeneratedKeys="true" keyProperty="id" 自动回填主键

【运行过程】
  1. 记录插入前的数量: teacherMapper.count()
  2. 创建 Teacher 对象: new Teacher("新增教师", 28, 1)
  3. 调用 teacherMapper.insert(teacher)
  4. 执行 SQL: INSERT INTO teacher (name, age, dept_id) VALUES (?, ?, ?)
  5. 数据库自动生成主键，MyBatis 回填到 teacher.id
  6. 验证: count() + 1，且 selectById 能查到

  ✓ 插入前数量: 7
  ✓ 创建待插入对象: Teacher{id=null, name='新增教师_CRUD测试', age=28, deptId=1}
  ✓ 插入前 id: null
  ✓ 影响行数: 1
  ✓ 插入后回填 id: 8
  ✓ 插入后数量: 8
  ✓ 验证查询结果: Teacher{id=8, name='新增教师_CRUD测试', age=28, deptId=1}

【结果预期】
  ✓ 返回影响行数 1
  ✓ 主键自动回填到 teacher.id
  ✓ count() 增加 1
  ✓ selectById 能查询到新插入的记录
```

---

## 完整测试脚本

### 一键运行所有测试

```bash
#!/bin/bash
cd /path/to/your/project

echo "========================================"
echo "  MyBatis Demo 完整测试"
echo "========================================"

# 清理并编译
echo ""
echo "[1/4] 清理并编译项目..."
mvn clean compile

# 运行所有测试
echo ""
echo "[2/4] 运行所有测试..."
mvn test

# 运行指定测试类
echo ""
echo "[3/4] 运行 TestCRUD 测试类..."
mvn test -Dtest=TestCRUD

# 运行详细测试类
echo ""
echo "[4/4] 运行详细测试类（含参数说明）..."
mvn test -Dtest=TestCRUDComplete

echo ""
echo "========================================"
echo "  测试完成"
echo "========================================"
```

### 分步测试脚本

```bash
# 编译
mvn clean compile

# 测试 Entity 构造函数
mvn test -Dtest=TestCRUD#test01_EntityConstructors

# 测试查询
mvn test -Dtest=TestCRUD#test02_TeacherSelectAll
mvn test -Dtest=TestCRUD#test03_TeacherSelectById
mvn test -Dtest=TestCRUD#test07_DepartmentSelectAll
mvn test -Dtest=TestCRUD#test08_DepartmentSelectById
mvn test -Dtest=TestCRUD#test09_DepartmentSelectWithTeachers

# 测试增删改
mvn test -Dtest=TestCRUD#test04_TeacherInsert
mvn test -Dtest=TestCRUD#test05_TeacherUpdateById
mvn test -Dtest=TestCRUD#test06_TeacherDeleteById
mvn test -Dtest=TestCRUD#test10_DepartmentInsert
mvn test -Dtest=TestCRUD#test11_DepartmentUpdateById
mvn test -Dtest=TestCRUD#test12_DepartmentCascadeDelete

# 测试动态 SQL
mvn test -Dtest=TestCRUD#test13_DynamicSqlWhereTag
mvn test -Dtest=TestCRUD#test14_MultiParamsQuery
mvn test -Dtest=TestCRUD#test15_MapParamsQuery

# 测试事务
mvn test -Dtest=TestCRUD#test16_TransactionRollback
```

---

## 测试结果汇总

### 预期全部通过

| 测试方法 | 功能 | 预期结果 |
|----------|------|----------|
| test01 | Entity 构造函数 | ✅ 通过 |
| test02 | Teacher 查全部 | ✅ 通过 |
| test03 | Teacher 按 ID 查 | ✅ 通过 |
| test04 | Teacher 插入 | ✅ 通过 |
| test05 | Teacher 更新 | ✅ 通过 |
| test06 | Teacher 删除 | ✅ 通过 |
| test07 | Department 查全部 | ✅ 通过 |
| test08 | Department 按 ID 查 | ✅ 通过 |
| test09 | 一对多关联查询 | ✅ 通过 |
| test10 | Department 插入 | ✅ 通过 |
| test11 | Department 更新 | ✅ 通过 |
| test12 | 级联删除 | ✅ 通过 |
| test13 | 动态 SQL <where> | ✅ 通过 |
| test14 | 多参数查询 | ✅ 通过 |
| test15 | Map 参数查询 | ✅ 通过 |
| test16 | 事务回滚 | ✅ 通过 |

### 成功输出示例

```
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running com.example.TestCRUD
✅ 实体构造函数测试通过
✅ Teacher selectAll 测试通过
✅ Teacher selectById 测试通过
✅ Teacher insert 测试通过（useGeneratedKeys 回填主键）
✅ Teacher updateById 测试通过
✅ Teacher deleteById 测试通过
✅ Department selectAll 测试通过
✅ Department selectById 测试通过
✅ Department 一对多关联查询测试通过
✅ Department insert 测试通过
✅ Department updateById 测试通过
✅ Department 级联删除测试通过（先删子再删父）
✅ 动态 SQL <where> 标签测试通过
✅ 多参数查询测试通过
✅ Map 参数查询测试通过
✅ 事务回滚测试通过
[INFO] Tests run: 16, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
```

---

## 常见问题排查

### 问题 1: 测试全部失败

**现象**：所有测试都报 `Communications link failure`

**原因**：MySQL 服务未启动或连接配置错误

**排查**：
```bash
# 检查 MySQL 服务状态
systemctl status mysql        # Linux
brew services list            # Mac

# 检查连接配置
cat src/main/resources/db.properties
```

**解决方案**：
1. 启动 MySQL 服务
2. 确认 `db.properties` 中的用户名、密码、URL 正确
3. 确认数据库 `mybatis_demo` 已创建

---

### 问题 2: 部分测试失败

**现象**：查询测试通过，增删改测试失败

**原因**：可能是表结构或测试数据问题

**排查**：
```bash
# 检查表结构
mysql -u root -p mybatis_demo -e "DESCRIBE teacher;"
mysql -u root -p mybatis_demo -e "DESCRIBE department;"

# 检查测试数据
mysql -u root -p mybatis_demo -e "SELECT * FROM teacher;"
mysql -u root -p mybatis_demo -e "SELECT * FROM department;"
```

**解决方案**：重新执行初始化脚本
```bash
mysql -u root -p < src/main/resources/sql/schema.sql
```

---

### 问题 3: 测试修改后数据库无变化

**现象**：插入/更新/删除测试通过，但数据库中数据没有变化

**原因**：这是**正常设计**！测试类使用手动提交模式，`@After` 自动回滚

**说明**：
```java
@Before
public void init() {
    sqlSession = MyBatisUtil.openSession(false);  // 手动提交
}

@After
public void destroy() {
    sqlSession.rollback();  // 自动回滚！
    sqlSession.close();
}
```

**目的**：保证测试数据不会污染数据库，测试之间相互独立

---

## 附录：SQL 脚本

`src/main/resources/sql/schema.sql`

```sql
-- 创建数据库
CREATE DATABASE IF NOT EXISTS mybatis_demo DEFAULT CHARACTER SET utf8mb4;

USE mybatis_demo;

-- 删除表（先删子表，再删父表）
DROP TABLE IF EXISTS teacher;
DROP TABLE IF EXISTS department;

-- 创建 department 表（父表）
CREATE TABLE department (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    location VARCHAR(100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 创建 teacher 表（子表，外键关联 department）
CREATE TABLE teacher (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    age INT,
    dept_id INT,
    FOREIGN KEY (dept_id) REFERENCES department(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 插入部门数据
INSERT INTO department (name, location) VALUES 
('计算机学院', 'A楼'),
('数学学院', 'B楼'),
('外语学院', 'C楼');

-- 插入教师数据
INSERT INTO teacher (name, age, dept_id) VALUES 
('张三', 35, 1),
('李四', 42, 1),
('王五', 28, 1),
('赵六', 38, 2),
('钱七', 45, 2),
('孙八', 32, 3),
('周九', 50, 3);
```

---

## 附录：Mapper 接口汇总

### TeacherMapper

```java
public interface TeacherMapper {
    // 查询
    List<Teacher> selectAll();
    Teacher selectById(@Param("id") Integer id);
    List<Teacher> selectByDeptId(@Param("deptId") Integer deptId);
    List<Teacher> selectByDynamicSql(@Param("name") String name, 
                                       @Param("deptId") Integer deptId);
    List<Teacher> selectByMultiParams(@Param("deptId") Integer deptId,
                                       @Param("minAge") Integer minAge,
                                       @Param("maxAge") Integer maxAge);
    List<Teacher> selectByMap(Map<String, Object> params);
    
    // 增删改
    int insert(Teacher teacher);           // useGeneratedKeys
    int updateById(Teacher teacher);
    int deleteById(@Param("id") Integer id);
    int deleteByDeptId(@Param("deptId") Integer deptId);  // 级联用
    
    // 统计
    int count();
}
```

### DepartmentMapper

```java
public interface DepartmentMapper {
    // 查询
    List<Department> selectAll();
    Department selectById(@Param("id") Integer id);
    Department selectWithTeachersById(@Param("id") Integer id);  // 一对多
    
    // 增删改
    int insert(Department department);     // useGeneratedKeys
    int updateById(Department department);
    int deleteById(@Param("id") Integer id);
    
    // 统计
    int count();
}
```

---

**文档版本**：v1.0  
**最后更新**：2026-04-21
