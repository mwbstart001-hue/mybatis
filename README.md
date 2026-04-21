# MyBatis Demo 项目

一个基于 MyBatis 3.5.13 + Java 8 + JUnit 4 的 MyBatis 基础教学项目。

## 技术栈

- **Java**: 1.8+
- **MyBatis**: 3.5.13
- **MySQL**: 5.7+ 或 8.x
- **JUnit**: 4
- **Maven**: 3.6+

## 项目结构

```
src/
├── main/
│   ├── java/
│   │   └── com/example/
│   │       ├── entity/          # 实体类
│   │       │   ├── Teacher.java
│   │       │   └── Department.java
│   │       ├── mapper/          # Mapper 接口
│   │       │   ├── TeacherMapper.java
│   │       │   └── DepartmentMapper.java
│   │       └── util/            # 工具类
│   │           └── MyBatisUtil.java
│   └── resources/
│       ├── mybatis-config.xml   # MyBatis 配置文件
│       ├── db.properties        # 数据库连接配置（需自行创建）
│       ├── db.properties.example # 数据库配置模板
│       ├── mapper/              # Mapper XML
│       │   ├── TeacherMapper.xml
│       │   └── DepartmentMapper.xml
│       └── sql/
│           └── schema.sql       # 数据库表结构和测试数据
└── test/
    └── java/
        └── com/example/
            ├── TestCRUD.java           # 基础 CRUD 测试
            └── TestCRUDComplete.java   # 详细 CRUD 测试（含参数说明）
```

## 快速开始

### 1. 环境准备

确保已安装并启动：
- JDK 1.8+
- Maven 3.6+
- MySQL 5.7+

### 2. 创建数据库和表

**方式一：使用命令行执行 SQL**

```bash
mysql -u root -p < src/main/resources/sql/schema.sql
```

**方式二：在 MySQL 客户端中执行**

登录 MySQL：
```bash
mysql -u root -p
```

然后执行：
```sql
source /path/to/project/src/main/resources/sql/schema.sql
```

**方式三：手动执行 SQL 语句**

创建数据库和表（复制 `src/main/resources/sql/schema.sql` 中的内容执行）。

### 3. 配置数据库连接

**步骤 1**：复制配置模板

```bash
cp src/main/resources/db.properties.example src/main/resources/db.properties
```

**步骤 2**：编辑 `db.properties` 文件

将 `your_username` 和 `your_password` 替换为你的 MySQL 用户名和密码：

```properties
jdbc.driver=com.mysql.cj.jdbc.Driver
jdbc.url=jdbc:mysql://localhost:3306/mybatis_demo?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
jdbc.username=root                    # 你的 MySQL 用户名
jdbc.password=你的密码                  # 你的 MySQL 密码
```

**配置说明**：

| 配置项 | 说明 |
|--------|------|
| `jdbc.driver` | MySQL 驱动类（MySQL 8.x 使用 `com.mysql.cj.jdbc.Driver`） |
| `jdbc.url` | 数据库连接 URL |
| `jdbc.username` | 数据库用户名 |
| `jdbc.password` | 数据库密码 |

**URL 参数说明**：

| 参数 | 说明 |
|------|------|
| `useUnicode=true` | 使用 Unicode 编码 |
| `characterEncoding=utf8` | 字符编码为 UTF-8 |
| `useSSL=false` | 不使用 SSL 连接（本地开发推荐） |
| `serverTimezone=Asia/Shanghai` | 时区设置（MySQL 8.x 必需） |

### 4. 编译项目

```bash
mvn clean compile
```

### 5. 运行测试

**运行所有测试**：
```bash
mvn test
```

**运行指定测试类**：
```bash
mvn test -Dtest=TestCRUD
```

**运行单个测试方法**：
```bash
mvn test -Dtest=TestCRUD#test04_Teacher_Insert
```

## 数据库表结构

### department 表（部门表）

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | INT | PRIMARY KEY, AUTO_INCREMENT | 部门 ID |
| name | VARCHAR(50) | NOT NULL | 部门名称 |
| location | VARCHAR(100) | | 部门位置 |

### teacher 表（教师表）

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | INT | PRIMARY KEY, AUTO_INCREMENT | 教师 ID |
| name | VARCHAR(50) | NOT NULL | 教师姓名 |
| age | INT | | 年龄 |
| dept_id | INT | FOREIGN KEY | 所属部门 ID（关联 department.id） |

### 表关系

```
teacher.dept_id ───────► department.id
     (子表)                  (父表)
```

**级联删除规则**：删除部门前，必须先删除该部门下的所有教师。

## 测试数据

执行 `schema.sql` 后会自动插入以下测试数据：

### department 表

| id | name | location |
|----|------|----------|
| 1 | 计算机学院 | A楼 |
| 2 | 数学学院 | B楼 |
| 3 | 外语学院 | C楼 |

### teacher 表

| id | name | age | dept_id |
|----|------|-----|---------|
| 1 | 张三 | 35 | 1 |
| 2 | 李四 | 42 | 1 |
| 3 | 王五 | 28 | 1 |
| 4 | 赵六 | 38 | 2 |
| 5 | 钱七 | 45 | 2 |
| 6 | 孙八 | 32 | 3 |
| 7 | 周九 | 50 | 3 |

## Mapper 功能列表

### TeacherMapper

| 方法 | 功能 | 参数 | 返回值 |
|------|------|------|--------|
| `selectAll()` | 查询所有教师 | 无 | `List<Teacher>` |
| `selectById(Integer id)` | 按 ID 查询教师 | 教师 ID | `Teacher` |
| `selectByDeptId(Integer deptId)` | 按部门 ID 查询教师 | 部门 ID | `List<Teacher>` |
| `selectByDynamicSql(String name, Integer deptId)` | 动态条件查询 | 姓名（模糊）、部门 ID | `List<Teacher>` |
| `selectByMultiParams(Integer deptId, Integer minAge, Integer maxAge)` | 多参数查询 | 部门 ID、最小年龄、最大年龄 | `List<Teacher>` |
| `selectByMap(Map<String, Object> params)` | Map 参数查询 | 包含 deptId, minAge, maxAge | `List<Teacher>` |
| `insert(Teacher teacher)` | 插入教师 | Teacher 对象 | 影响行数 |
| `updateById(Teacher teacher)` | 更新教师 | Teacher 对象（需包含 id） | 影响行数 |
| `deleteById(Integer id)` | 删除教师 | 教师 ID | 影响行数 |
| `deleteByDeptId(Integer deptId)` | 按部门删除教师 | 部门 ID | 影响行数 |
| `count()` | 统计教师数量 | 无 | 总数 |

### DepartmentMapper

| 方法 | 功能 | 参数 | 返回值 |
|------|------|------|--------|
| `selectAll()` | 查询所有部门 | 无 | `List<Department>` |
| `selectById(Integer id)` | 按 ID 查询部门 | 部门 ID | `Department` |
| `selectWithTeachersById(Integer id)` | 按 ID 查询部门（含教师列表） | 部门 ID | `Department` |
| `insert(Department department)` | 插入部门 | Department 对象 | 影响行数 |
| `updateById(Department department)` | 更新部门 | Department 对象（需包含 id） | 影响行数 |
| `deleteById(Integer id)` | 删除部门 | 部门 ID | 影响行数 |
| `count()` | 统计部门数量 | 无 | 总数 |

## 常见问题

### Q1: 连接数据库报错 `Communications link failure`

**原因**：MySQL 服务未启动，或连接参数错误。

**解决方案**：
1. 检查 MySQL 服务是否启动
2. 检查 `db.properties` 中的 URL、用户名、密码是否正确
3. 确认数据库 `mybatis_demo` 已创建

### Q2: 报错 `Unknown database 'mybatis_demo'`

**原因**：数据库未创建。

**解决方案**：执行 `schema.sql` 创建数据库和表：
```bash
mysql -u root -p < src/main/resources/sql/schema.sql
```

### Q3: 报错 `Access denied for user 'your_username'@'localhost'`

**原因**：`db.properties` 中的用户名或密码错误。

**解决方案**：修改 `db.properties`，将 `your_username` 和 `your_password` 替换为正确的 MySQL 用户名和密码。

### Q4: 报错 `The server time zone value 'xxx' is unrecognized`

**原因**：MySQL 8.x 时区问题。

**解决方案**：确保 `jdbc.url` 中包含 `serverTimezone=Asia/Shanghai` 参数。

### Q5: 测试修改数据后，数据库中的数据没有变化

**原因**：测试类使用了 `openSession(false)` 手动提交模式，`@After` 方法会自动 `rollback()`，保证测试数据不污染数据库。

**说明**：这是正常的测试设计，测试数据不会持久化到数据库。如果需要持久化，请在代码中手动调用 `sqlSession.commit()`。

## 版本信息

- **v1.0**: MyBatis 基础功能（CRUD、动态 SQL、一对多关联）

## License

MIT License
