# MyBatisUtil 工具类使用指南

## 概述

`MyBatisUtil` 是 MyBatis 的工具类，提供了以下核心功能：

| 功能 | 方法 | 用途 |
|------|------|------|
| 获取 SqlSessionFactory | `getSqlSessionFactory()` | 获取单例的 SqlSessionFactory |
| 打开 SqlSession | `openSession()` | 打开手动提交的 session |
| | `openSession(boolean autoCommit)` | 打开指定提交模式的 session |
| 执行查询 | `executeQuery(Function<SqlSession, T> action)` | 自动关闭 session 的查询模板 |
| 执行事务 | `executeTransaction(Function<SqlSession, T> action)` | 自动 commit/rollback 的事务模板 |

---

## 核心代码分析

### 1. 单例初始化

```java
public class MyBatisUtil {
    private static SqlSessionFactory sqlSessionFactory;

    static {
        String resource = "mybatis-config.xml";
        try (InputStream inputStream = Resources.getResourceAsStream(resource)) {
            sqlSessionFactory = new SqlSessionFactoryBuilder().build(inputStream);
        } catch (IOException e) {
            throw new RuntimeException("Failed to initialize MyBatis SqlSessionFactory", e);
        }
    }
}
```

**特点**：
- 使用静态代码块初始化，只初始化一次
- 使用 `try-with-resources` 自动关闭 `InputStream`
- 单例模式，保证全局唯一

---

### 2. executeQuery - 查询模板

```java
public static <T> T executeQuery(Function<SqlSession, T> action) {
    try (SqlSession session = openSession()) {
        return action.apply(session);
    }  // 自动关闭 session
}
```

**特点**：
- 使用 `try-with-resources` 自动关闭 `SqlSession`
- 适用于**只读查询**操作
- 即使抛出异常也会关闭 session
- 不需要手动 commit/rollback（查询不需要）

**适用场景**：
- `selectAll()`、`selectById()` 等查询操作
- 不需要事务控制的只读操作

---

### 3. executeTransaction - 事务模板

```java
public static <T> T executeTransaction(Function<SqlSession, T> action) {
    SqlSession session = null;
    try {
        session = openSession(false);  // 手动提交模式
        T result = action.apply(session);
        session.commit();  // 成功时 commit
        return result;
    } catch (Exception e) {
        if (session != null) {
            session.rollback();  // 异常时 rollback
        }
        throw e;  // 异常继续传播
    } finally {
        if (session != null) {
            session.close();  // 最终关闭
        }
    }
}
```

**特点**：
- 默认使用 `openSession(false)` - 手动提交模式
- 成功时调用 `session.commit()`
- 异常时调用 `session.rollback()`
- `finally` 中调用 `session.close()`
- 异常正确传播给调用方
- 保证事务原子性：**要么全部成功，要么全部失败**

**适用场景**：
- `insert()`、`update()`、`delete()` 等修改操作
- 需要事务控制的多个操作

---

## 使用示例

### 示例 1: 使用 executeQuery 查询

```java
// 查询所有教师
List<Teacher> teachers = MyBatisUtil.executeQuery(session -> {
    TeacherMapper mapper = session.getMapper(TeacherMapper.class);
    return mapper.selectAll();
});

// 按 ID 查询
Teacher teacher = MyBatisUtil.executeQuery(session -> {
    TeacherMapper mapper = session.getMapper(TeacherMapper.class);
    return mapper.selectById(1);
});

// 统计数量
int count = MyBatisUtil.executeQuery(session -> {
    TeacherMapper mapper = session.getMapper(TeacherMapper.class);
    return mapper.count();
});
```

**注意**：
- `executeQuery` 自动关闭 session
- 不需要手动 commit/rollback
- 适用于只读查询

---

### 示例 2: 使用 executeTransaction 插入

```java
// 插入单个教师
Integer teacherId = MyBatisUtil.executeTransaction(session -> {
    TeacherMapper mapper = session.getMapper(TeacherMapper.class);
    Teacher teacher = new Teacher("新教师", 25, 1);
    int rows = mapper.insert(teacher);
    System.out.println("影响行数: " + rows);
    return teacher.getId();  // useGeneratedKeys 回填主键
});
```

**注意**：
- 成功时自动 commit
- 异常时自动 rollback
- 异常会传播给调用方

---

### 示例 3: 使用 executeTransaction 批量操作

```java
// 多个操作在同一事务中
Integer result = MyBatisUtil.executeTransaction(session -> {
    TeacherMapper teacherMapper = session.getMapper(TeacherMapper.class);
    DepartmentMapper deptMapper = session.getMapper(DepartmentMapper.class);
    
    // 操作 1: 插入部门
    Department dept = new Department("新部门", "A楼");
    deptMapper.insert(dept);
    System.out.println("部门 ID: " + dept.getId());
    
    // 操作 2: 插入教师（使用部门 ID）
    Teacher teacher = new Teacher("新教师", 25, dept.getId());
    teacherMapper.insert(teacher);
    System.out.println("教师 ID: " + teacher.getId());
    
    return teacher.getId();
});
```

**原子性保证**：
- 如果任何一步抛出异常，所有操作都会 rollback
- 要么全部成功，要么全部失败

---

### 示例 4: 事务异常处理

```java
RuntimeException caughtException = null;
Integer insertedId = null;

try {
    MyBatisUtil.executeTransaction(session -> {
        TeacherMapper mapper = session.getMapper(TeacherMapper.class);
        
        // 插入数据
        Teacher teacher = new Teacher("测试教师", 25, 1);
        mapper.insert(teacher);
        insertedId = teacher.getId();
        System.out.println("插入成功，ID: " + insertedId);
        
        // 模拟业务异常
        if (true) {
            throw new RuntimeException("模拟业务异常");
        }
        
        return null;
    });
} catch (RuntimeException e) {
    caughtException = e;
    System.out.println("捕获到异常: " + e.getMessage());
}

// 验证数据已 rollback
Teacher notFound = MyBatisUtil.executeQuery(session -> {
    TeacherMapper mapper = session.getMapper(TeacherMapper.class);
    return mapper.selectById(insertedId);
});

// notFound 为 null，说明数据已 rollback
System.out.println("数据已 rollback: " + (notFound == null));
```

---

## 事务原子性说明

### 什么是事务原子性？

**原子性（Atomicity）**：事务中的所有操作要么全部成功，要么全部失败。

**示例场景**：

```
场景：插入部门，然后插入教师

如果使用 executeTransaction：
    1. 插入部门 → 成功
    2. 插入教师 → 失败（抛出异常）
    3. rollback → 部门和教师都被撤销
    结果：数据库中没有新数据

如果不使用事务（自动提交）：
    1. 插入部门 → 成功，自动 commit
    2. 插入教师 → 失败
    结果：数据库中有部门，但没有教师（数据不一致）
```

---

### executeTransaction 事务流程

```
调用 executeTransaction(action)
        │
        ▼
    openSession(false)  // 手动提交模式
        │
        ▼
    action.apply(session)  // 执行用户逻辑
        │
        ├── 成功
        │       │
        │       ▼
        │   session.commit()  // 提交事务
        │       │
        │       ▼
        │   session.close()
        │       │
        │       ▼
        │   返回结果
        │
        └── 失败（抛出异常）
                │
                ▼
            session.rollback()  // 回滚事务
                │
                ▼
            session.close()
                │
                ▼
            继续抛出异常
```

---

## 测试覆盖

### 测试类说明

| 测试类 | 用途 | 数据库依赖 |
|--------|------|-----------|
| `TestMyBatisUtil.java` | 真实数据库测试 | ✅ 需要数据库 |
| `TestMyBatisUtilMock.java` | 纯 Java 模拟测试 | ❌ 不需要数据库 |

---

### TestMyBatisUtil 测试方法

| 测试方法 | 测试内容 |
|----------|----------|
| `test01_GetSqlSessionFactory_Singleton` | 单例模式测试 |
| `test02_GetSqlSessionFactory_ThreadSafe` | 单例线程安全测试 |
| `test03_ExecuteQuery_AutoCloseSession` | executeQuery 自动关闭 session |
| `test04_ExecuteTransaction_SuccessCommit` | executeTransaction 成功时 commit |
| `test05_ExecuteTransaction_ExceptionRollback` | executeTransaction 异常时 rollback |
| `test06_TransactionExceptionPropagation` | 事务异常传播测试 |
| `test07_Boundary_EmptyAction` | 边界场景 - 空操作 |
| `test08_FullTransactionScenario` | 完整事务场景测试 |

---

### TestCRUD 新增测试方法

| 测试方法 | 测试内容 |
|----------|----------|
| `test16_ExecuteTransaction_ExceptionRollback` | executeTransaction 异常回滚 |
| `test17_ExecuteTransaction_SuccessCommit` | executeTransaction 成功提交 |

---

## 配置说明

### 数据库配置

**配置文件位置**：`src/main/resources/db.properties`

**配置内容**：
```properties
jdbc.driver=com.mysql.cj.jdbc.Driver
jdbc.url=jdbc:mysql://localhost:3306/mybatis_demo?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
jdbc.username=your_username      # 改为你的 MySQL 用户名
jdbc.password=your_password      # 改为你的 MySQL 密码
```

**配置步骤**：
1. 复制 `db.properties.example` 为 `db.properties`
2. 修改 `jdbc.username` 和 `jdbc.password`
3. 确保数据库 `mybatis_demo` 已创建
4. 执行 `src/main/resources/sql/schema.sql` 初始化表结构

---

### MyBatis 配置

**配置文件位置**：`src/main/resources/mybatis-config.xml`

**关键配置**：
```xml
<configuration>
    <!-- 引入数据库配置 -->
    <properties resource="db.properties"/>
    
    <!-- 日志配置 -->
    <settings>
        <setting name="logImpl" value="STDOUT_LOGGING"/>
    </settings>
    
    <!-- 类型别名 -->
    <typeAliases>
        <package name="com.example.entity"/>
    </typeAliases>
    
    <!-- 连接池配置 -->
    <dataSource type="POOLED">
        <property name="driver" value="${jdbc.driver}"/>
        <property name="url" value="${jdbc.url}"/>
        <property name="username" value="${jdbc.username}"/>
        <property name="password" value="${jdbc.password}"/>
        <!-- 连接池参数 -->
        <property name="poolMaximumActiveConnections" value="20"/>
        <property name="poolMaximumIdleConnections" value="10"/>
        <property name="poolPingQuery" value="SELECT 1"/>
        <property name="poolPingEnabled" value="true"/>
    </dataSource>
</configuration>
```

---

## 常见问题

### Q1: executeQuery 和 executeTransaction 的区别？

| 特性 | executeQuery | executeTransaction |
|------|--------------|-------------------|
| 提交模式 | 只读，不需要 | 手动提交 |
| 自动 commit | ❌ | ✅ 成功时 |
| 自动 rollback | ❌ | ✅ 异常时 |
| 自动 close | ✅ | ✅ |
| 适用场景 | 查询操作 | 修改操作 |
| 事务保证 | ❌ | ✅ 原子性 |

---

### Q2: 什么时候用 executeQuery，什么时候用 executeTransaction？

**使用 executeQuery**：
- 只执行 `SELECT` 操作
- 不需要事务控制
- 示例：`selectAll()`、`selectById()`、`count()`

**使用 executeTransaction**：
- 执行 `INSERT`、`UPDATE`、`DELETE` 操作
- 多个操作需要原子性
- 示例：插入部门后插入教师、批量操作

---

### Q3: 如何验证事务是否正确 rollback？

**验证方法**：
1. 在 `executeTransaction` 中插入数据
2. 抛出异常
3. 使用**另一个 session** 验证数据是否存在
4. 如果数据不存在，说明已 rollback

**示例代码**：
```java
// 步骤 1: 插入后抛异常
Integer insertedId = null;
try {
    MyBatisUtil.executeTransaction(session -> {
        TeacherMapper mapper = session.getMapper(TeacherMapper.class);
        Teacher teacher = new Teacher("测试", 25, 1);
        mapper.insert(teacher);
        insertedId = teacher.getId();
        throw new RuntimeException("测试 rollback");
    });
} catch (RuntimeException e) {
    // 异常被捕获
}

// 步骤 2: 使用另一个 session 验证
Teacher notFound = MyBatisUtil.executeQuery(session -> {
    TeacherMapper mapper = session.getMapper(TeacherMapper.class);
    return mapper.selectById(insertedId);
});

// 步骤 3: 验证
assertNull("数据应已 rollback", notFound);  // ✅ 通过
```

---

### Q4: 如何处理异常？

`executeTransaction` 会**继续抛出异常**，所以需要使用 try-catch 处理：

```java
try {
    MyBatisUtil.executeTransaction(session -> {
        // 业务逻辑
        return result;
    });
} catch (RuntimeException e) {
    // 处理异常
    System.err.println("事务失败: " + e.getMessage());
    throw e;  // 或者重新抛出
}
```

**注意**：
- 即使捕获了异常，`executeTransaction` 内部已经执行了 rollback
- 不需要手动 rollback

---

### Q5: 如何测试不需要数据库？

使用 `TestMyBatisUtilMock.java` 进行纯 Java 模拟测试：

```bash
# 运行模拟测试（不需要数据库）
mvn test -Dtest=TestMyBatisUtilMock
```

**模拟测试覆盖**：
- 单例模式
- 线程安全
- 异常传播
- 边界场景

---

## 最佳实践

### 1. 始终使用模板方法

**推荐**：
```java
// 使用 executeQuery
List<Teacher> teachers = MyBatisUtil.executeQuery(session -> {
    TeacherMapper mapper = session.getMapper(TeacherMapper.class);
    return mapper.selectAll();
});

// 使用 executeTransaction
MyBatisUtil.executeTransaction(session -> {
    TeacherMapper mapper = session.getMapper(TeacherMapper.class);
    mapper.insert(teacher);
    return null;
});
```

**不推荐**：
```java
// 手动管理 session（容易出错）
SqlSession session = null;
try {
    session = MyBatisUtil.openSession();
    // ...
    session.commit();
} catch (Exception e) {
    if (session != null) session.rollback();
} finally {
    if (session != null) session.close();
}
```

---

### 2. 事务边界要明确

**推荐**：
```java
// 多个操作在同一事务中
MyBatisUtil.executeTransaction(session -> {
    DepartmentMapper deptMapper = session.getMapper(DepartmentMapper.class);
    TeacherMapper teacherMapper = session.getMapper(TeacherMapper.class);
    
    // 操作 1
    deptMapper.insert(dept);
    
    // 操作 2（使用操作 1 的结果）
    teacher.setDeptId(dept.getId());
    teacherMapper.insert(teacher);
    
    return null;
});
```

**不推荐**：
```java
// 操作分散在不同事务中
MyBatisUtil.executeTransaction(session -> {
    deptMapper.insert(dept);
    return null;
});

// 如果这里抛出异常，部门已插入，但教师未插入（数据不一致）
MyBatisUtil.executeTransaction(session -> {
    teacherMapper.insert(teacher);
    return null;
});
```

---

### 3. 异常要传播

**推荐**：
```java
try {
    MyBatisUtil.executeTransaction(session -> {
        // 业务逻辑
        return result;
    });
} catch (RuntimeException e) {
    // 记录日志
    logger.error("事务失败", e);
    // 继续抛出，让上层处理
    throw new BusinessException("操作失败", e);
}
```

**不推荐**：
```java
// 吞掉异常（隐藏问题）
try {
    MyBatisUtil.executeTransaction(session -> {
        // ...
        return null;
    });
} catch (RuntimeException e) {
    // 什么都不做，或者只打印日志
    e.printStackTrace();
}
```

---

## 总结

`MyBatisUtil` 提供了简洁、安全的 MyBatis 操作方式：

### 核心优势

1. **自动资源管理**：`try-with-resources` 自动关闭 session
2. **事务原子性**：`executeTransaction` 保证要么全部成功，要么全部失败
3. **异常传播**：异常正确传播，不会被吞掉
4. **代码简洁**：Lambda 表达式简化代码

### 使用口诀

| 场景 | 方法 | 记住 |
|------|------|------|
| 只读查询 | `executeQuery` | 查询用它 |
| 修改操作 | `executeTransaction` | 增删改用它 |
| 多个操作 | `executeTransaction` | 原子性保证 |

### 测试方式

| 方式 | 命令 | 数据库依赖 |
|------|------|-----------|
| 模拟测试 | `mvn test -Dtest=TestMyBatisUtilMock` | ❌ 不需要 |
| 真实测试 | `mvn test -Dtest=TestMyBatisUtil` | ✅ 需要 |
| CRUD 测试 | `mvn test -Dtest=TestCRUD` | ✅ 需要 |

---

## 相关文件

| 文件 | 路径 | 说明 |
|------|------|------|
| MyBatisUtil | `src/main/java/com/example/util/MyBatisUtil.java` | 工具类 |
| TestMyBatisUtil | `src/test/java/com/example/TestMyBatisUtil.java` | 真实测试 |
| TestMyBatisUtilMock | `src/test/java/com/example/TestMyBatisUtilMock.java` | 模拟测试 |
| db.properties | `src/main/resources/db.properties` | 数据库配置 |
| schema.sql | `src/main/resources/sql/schema.sql` | 表结构 |
