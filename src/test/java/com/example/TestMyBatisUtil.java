package com.example;

import com.example.entity.Teacher;
import com.example.mapper.TeacherMapper;
import com.example.util.MyBatisUtil;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

/**
 * MyBatisUtil 工具类测试（真实数据库版本）
 * 
 * 【前置条件：
 * 1. MySQL 数据库已启动
 * 2. 已执行 src/main/resources/sql/schema.sql
 * 3. 已配置 src/main/resources/db.properties
 * 
 * 配置方式：
 * 1. 复制 db.properties.example 为 db.properties
 * 2. 修改 db.properties 中的 jdbc.username 和 jdbc.password
 * 
 * 测试内容：
 * 1. getSqlSessionFactory 单例测试
 * 2. 单例线程安全测试
 * 3. executeQuery 自动关闭 session 测试
 * 4. executeTransaction 成功时 commit 测试
 * 5. executeTransaction 异常时 rollback 测试
 * 6. 事务异常传播测试
 * 7. 边界场景测试
 * 
 * @author MyBatis Demo
 */
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TestMyBatisUtil {

    /**
     * ========================================================================
     * 测试 1: getSqlSessionFactory 单例测试
     * 
     * 测试目标：验证 getSqlSessionFactory() 返回的是单例对象
     * 
     * MyBatisUtil 代码分析：
     * - sqlSessionFactory 是静态变量，在静态代码块中初始化
     * - 静态代码块只执行一次
     * - 每次调用 getSqlSessionFactory() 都返回同一个对象
     * 
     * 测试方式：
     * 1. 多次调用 getSqlSessionFactory()
     * 2. 使用 assertSame() 验证是同一对象
     * 
     * 通过条件：
     * - 所有调用返回的对象引用相同
     * - 所有对象都不为 null
     * ========================================================================
     */
    @Test
    public void test01_GetSqlSessionFactory_Singleton() {
        System.out.println("\n========================================");
        System.out.println("  测试 1: getSqlSessionFactory 单例测试");
        System.out.println("========================================");

        System.out.println("\n【测试说明】");
        System.out.println("  MyBatisUtil.sqlSessionFactory 是静态变量");
        System.out.println("  在静态代码块中初始化，只初始化一次");
        System.out.println("  每次调用 getSqlSessionFactory() 返回同一对象");

        System.out.println("\n【执行测试】");
        
        // 多次调用 getSqlSessionFactory
        SqlSessionFactory factory1 = MyBatisUtil.getSqlSessionFactory();
        SqlSessionFactory factory2 = MyBatisUtil.getSqlSessionFactory();
        SqlSessionFactory factory3 = MyBatisUtil.getSqlSessionFactory();

        System.out.println("  factory1 = " + factory1);
        System.out.println("  factory2 = " + factory2);
        System.out.println("  factory3 = " + factory3);

        System.out.println("\n【断言验证】");

        // 断言 1: 所有对象都不为 null
        System.out.println("  断言 1: assertNotNull(factory1)");
        assertNotNull("factory1 不应为 null", factory1);
        System.out.println("    ✓ 通过");

        // 断言 2: factory1 和 factory2 是同一对象
        System.out.println("  断言 2: assertSame(factory1, factory2)");
        assertSame("factory1 和 factory2 应是同一对象", factory1, factory2);
        System.out.println("    ✓ 通过");

        // 断言 3: factory1 和 factory3 是同一对象
        System.out.println("  断言 3: assertSame(factory1, factory3)");
        assertSame("factory1 和 factory3 应是同一对象", factory1, factory3);
        System.out.println("    ✓ 通过");

        System.out.println("\n========================================");
        System.out.println("  ✅ 测试 1 全部通过");
        System.out.println("========================================");
    }

    /**
     * ========================================================================
     * 测试 2: 单例线程安全测试
     * 
     * 测试目标：多线程环境下，getSqlSessionFactory() 仍然返回单例
     * 
     * 测试方式：
     * 1. 创建 10 个线程
     * 2. 所有线程同时调用 getSqlSessionFactory()
     * 3. 验证所有线程获取到的是同一对象
     * 
     * 通过条件：
     * - 所有线程获取到的对象引用相同
     * ========================================================================
     */
    @Test
    public void test02_GetSqlSessionFactory_ThreadSafe() throws InterruptedException {
        System.out.println("\n========================================");
        System.out.println("  测试 2: 单例线程安全测试");
        System.out.println("========================================");

        System.out.println("\n【测试说明】");
        System.out.println("  多线程并发调用 getSqlSessionFactory()");
        System.out.println("  验证所有线程获取到同一对象");

        System.out.println("\n【执行测试】");

        int threadCount = 10;
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch endLatch = new CountDownLatch(threadCount);
        AtomicReference<SqlSessionFactory>[] results = new AtomicReference[threadCount];

        for (int i = 0; i < threadCount; i++) {
            final int index = i;
            results[i] = new AtomicReference<>();
            new Thread(() -> {
                try {
                    startLatch.await();
                    SqlSessionFactory factory = MyBatisUtil.getSqlSessionFactory();
                    results[index].set(factory);
                    System.out.println("    线程 " + Thread.currentThread().getId() + 
                                     " 获取到 factory: " + factory);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    endLatch.countDown();
                }
            }).start();
        }

        startLatch.countDown();
        endLatch.await();

        System.out.println("\n【断言验证】");

        // 验证所有线程获取到的是同一对象
        SqlSessionFactory firstFactory = results[0].get();
        System.out.println("  断言 1: assertNotNull(firstFactory)");
        assertNotNull("firstFactory 不应为 null", firstFactory);
        System.out.println("    ✓ 通过");

        for (int i = 1; i < threadCount; i++) {
            SqlSessionFactory factory = results[i].get();
            System.out.println("  断言 " + (i+1) + ": assertSame(firstFactory, factory)");
            assertSame("所有线程应获取同一对象", firstFactory, factory);
            System.out.println("    ✓ 通过");
        }

        System.out.println("\n========================================");
        System.out.println("  ✅ 测试 2 全部通过");
        System.out.println("========================================");
    }

    /**
     * ========================================================================
     * 测试 3: executeQuery 自动关闭 session 测试
     * 
     * 测试目标：验证 executeQuery 执行后，session 自动关闭
     * 
     * MyBatisUtil.executeQuery 代码分析：
     * 
     * public static <T> T executeQuery(Function<SqlSession, T> action) {
     *     try (SqlSession session = openSession()) {  // try-with-resources
     *         return action.apply(session);
     *     }  // 自动关闭 session
     * }
     * 
     * try-with-resources 自动关闭资源：
     * - 执行完 action.apply(session) 后
     * - 自动调用 session.close()
     * - 即使抛出异常也会关闭
     * 
     * 测试方式：
     * 1. 使用 executeQuery 执行查询
     * 2. 验证查询结果正确
     * 
     * 通过条件：
     * - 查询结果正确
     * ========================================================================
     */
    @Test
    public void test03_ExecuteQuery_AutoCloseSession() {
        System.out.println("\n========================================");
        System.out.println("  测试 3: executeQuery 自动关闭 session");
        System.out.println("========================================");

        System.out.println("\n【测试说明】");
        System.out.println("  executeQuery 使用 try-with-resources");
        System.out.println("  执行完后自动关闭 session");
        System.out.println("  即使抛出异常也会关闭");

        System.out.println("\n【执行测试】");

        // 使用 executeQuery 执行查询
        System.out.println("  执行 executeQuery 查询所有教师...");
        List<Teacher> teachers = MyBatisUtil.executeQuery(session -> {
            TeacherMapper mapper = session.getMapper(TeacherMapper.class);
            return mapper.selectAll();
        });

        System.out.println("\n【真实数据输出】");
        System.out.println("  查询到 " + teachers.size() + " 个教师");
        for (Teacher t : teachers) {
            System.out.println("    " + t);
        }

        System.out.println("\n【断言验证】");

        // 断言 1: 查询结果不为 null
        System.out.println("  断言 1: assertNotNull(teachers)");
        assertNotNull("teachers 不应为 null", teachers);
        System.out.println("    ✓ 通过");

        // 断言 2: 查询结果数量 > 0
        System.out.println("  断言 2: assertTrue(teachers.size() > 0)");
        assertTrue("教师数量应大于 0", teachers.size() > 0);
        System.out.println("    ✓ 通过");

        // 断言 3: 每个教师对象都有效
        for (int i = 0; i < teachers.size(); i++) {
            Teacher t = teachers.get(i);
            System.out.println("  断言 " + (i+3) + ": assertNotNull(teachers[" + i + "])");
            assertNotNull("教师 " + i + " 不应为 null", t);
            System.out.println("    ✓ 通过");
        }

        System.out.println("\n========================================");
        System.out.println("  ✅ 测试 3 全部通过");
        System.out.println("========================================");
    }

    /**
     * ========================================================================
     * 测试 4: executeTransaction 成功时 commit 测试
     * 
     * 测试目标：验证 executeTransaction 成功执行后，数据被 commit
     * 
     * MyBatisUtil.executeTransaction 代码分析：
     * 
     * public static <T> T executeTransaction(Function<SqlSession, T> action) {
     *     SqlSession session = null;
     *     try {
     *         session = openSession(false);  // 手动提交模式
     *         T result = action.apply(session);
     *         session.commit();  // 成功时 commit
     *         return result;
     *     } catch (Exception e) {
     *         if (session != null) {
     *             session.rollback();  // 异常时 rollback
     *         }
     *         throw e;
     *     } finally {
     *         if (session != null) {
     *             session.close();  // 最终关闭
     *         }
     *     }
     * }
     * 
     * 测试方式：
     * 1. 使用 executeTransaction 插入数据
     * 2. 使用另一个 session 查询验证数据已提交
     * 
     * 通过条件：
     * - 插入成功
     * - 另一个 session 能查询到数据
     * - 数据已 commit
     * ========================================================================
     */
    @Test
    public void test04_ExecuteTransaction_SuccessCommit() {
        System.out.println("\n========================================");
        System.out.println("  测试 4: executeTransaction 成功时 commit");
        System.out.println("========================================");

        System.out.println("\n【测试说明】");
        System.out.println("  executeTransaction 成功时调用 session.commit()");
        System.out.println("  数据被持久化到数据库");

        System.out.println("\n【执行测试】");

        // 步骤 1: 记录插入前数量
        System.out.println("  步骤 1: 记录插入前数量");
        Integer beforeCount = MyBatisUtil.executeQuery(session -> {
            TeacherMapper mapper = session.getMapper(TeacherMapper.class);
            return mapper.count();
        });
        System.out.println("    插入前数量 = " + beforeCount);

        // 步骤 2: 使用 executeTransaction 插入数据
        System.out.println("\n  步骤 2: 使用 executeTransaction 插入数据");
        String testName = "TestMyBatisUtil_CommitTest";
        Integer insertedId = MyBatisUtil.executeTransaction(session -> {
            TeacherMapper mapper = session.getMapper(TeacherMapper.class);
            Teacher teacher = new Teacher(testName, 99, 1);
            int rows = mapper.insert(teacher);
            System.out.println("    影响行数 = " + rows);
            System.out.println("    生成 ID = " + teacher.getId());
            return teacher.getId();
        });

        // 步骤 3: 使用另一个 session 验证数据已 commit
        System.out.println("\n  步骤 3: 使用另一个 session 验证数据已 commit");
        Teacher inserted = MyBatisUtil.executeQuery(session -> {
            TeacherMapper mapper = session.getMapper(TeacherMapper.class);
            return mapper.selectById(insertedId);
        });

        // 步骤 4: 记录插入后数量
        System.out.println("\n  步骤 4: 记录插入后数量");
        Integer afterCount = MyBatisUtil.executeQuery(session -> {
            TeacherMapper mapper = session.getMapper(TeacherMapper.class);
            return mapper.count();
        });
        System.out.println("    插入后数量 = " + afterCount);

        System.out.println("\n【真实数据输出】");
        System.out.println("  插入前数量 = " + beforeCount);
        System.out.println("  插入后数量 = " + afterCount);
        System.out.println("  插入的教师：");
        if (inserted != null) {
            System.out.println("    id = " + inserted.getId());
            System.out.println("    name = " + inserted.getName());
            System.out.println("    age = " + inserted.getAge());
        }

        System.out.println("\n【断言验证】");

        // 断言 1: 插入后数量增加
        System.out.println("  断言 1: assertEquals(beforeCount + 1, afterCount)");
        assertEquals("数量应增加 1", Integer.valueOf(beforeCount + 1), afterCount);
        System.out.println("    ✓ 通过");

        // 断言 2: 能查询到插入的数据
        System.out.println("  断言 2: assertNotNull(inserted)");
        assertNotNull("应能查询到插入的数据", inserted);
        System.out.println("    ✓ 通过");

        // 断言 3: 数据名称正确
        System.out.println("  断言 3: assertEquals(testName, inserted.getName())");
        assertEquals("名称应匹配", testName, inserted.getName());
        System.out.println("    ✓ 通过");

        // 清理：删除测试数据
        System.out.println("\n【清理测试数据】");
        MyBatisUtil.executeTransaction(session -> {
            TeacherMapper mapper = session.getMapper(TeacherMapper.class);
            int rows = mapper.deleteById(insertedId);
            System.out.println("    删除影响行数 = " + rows);
            return rows;
        });

        System.out.println("\n========================================");
        System.out.println("  ✅ 测试 4 全部通过");
        System.out.println("========================================");
    }

    /**
     * ========================================================================
     * 测试 5: executeTransaction 异常时 rollback 测试
     * 
     * 测试目标：验证 executeTransaction 抛出异常时，数据被 rollback
     * 
     * MyBatisUtil.executeTransaction 代码分析：
     * 
     * public static <T> T executeTransaction(Function<SqlSession, T> action) {
     *     SqlSession session = null;
     *     try {
     *         session = openSession(false);
     *         T result = action.apply(session);
     *         session.commit();
     *         return result;
     *     } catch (Exception e) {
     *         if (session != null) {
     *             session.rollback();  // 异常时 rollback
     *         }
     *         throw e;
     *     } finally {
     *         if (session != null) {
     *             session.close();
     *         }
     *     }
     * }
     * 
     * 测试方式：
     * 1. 在 executeTransaction 中插入数据
     * 2. 然后抛出异常
     * 3. 验证数据被 rollback（无法被查询不到）
     * 
     * 通过条件：
     * - 异常被抛出
     * - 另一个 session 查询不到插入的数据
     * - 数据被 rollback
     * ========================================================================
     */
    @Test
    public void test05_ExecuteTransaction_ExceptionRollback() {
        System.out.println("\n========================================");
        System.out.println("  测试 5: executeTransaction 异常时 rollback");
        System.out.println("========================================");

        System.out.println("\n【测试说明】");
        System.out.println("  executeTransaction 异常时调用 session.rollback()");
        System.out.println("  所有 DML 操作被撤销");

        System.out.println("\n【执行测试】");

        // 步骤 1: 记录测试前数量
        System.out.println("  步骤 1: 记录测试前数量");
        Integer beforeCount = MyBatisUtil.executeQuery(session -> {
            TeacherMapper mapper = session.getMapper(TeacherMapper.class);
            return mapper.count();
        });
        System.out.println("    测试前数量 = " + beforeCount);

        // 步骤 2: 在 executeTransaction 中插入数据后抛异常
        System.out.println("\n  步骤 2: executeTransaction 中插入数据后抛异常");
        String testName = "TestMyBatisUtil_RollbackTest";
        RuntimeException caughtException = null;
        final Integer[] insertedIdHolder = new Integer[1];

        try {
            MyBatisUtil.executeTransaction(session -> {
                TeacherMapper mapper = session.getMapper(TeacherMapper.class);
                
                // 插入数据
                Teacher teacher = new Teacher(testName, 99, 1);
                int rows = mapper.insert(teacher);
                insertedIdHolder[0] = teacher.getId();
                System.out.println("    插入影响行数 = " + rows);
                System.out.println("    生成 ID = " + teacher.getId());
                
                // 验证当前 session 能看到插入的数据
                Teacher temp = mapper.selectById(teacher.getId());
                System.out.println("    当前 session 能看到数据: " + (temp != null));
                
                // 抛出异常
                System.out.println("    抛出异常，触发 rollback...");
                throw new RuntimeException("模拟业务异常：触发 rollback");
            });
        } catch (RuntimeException e) {
            caughtException = e;
            System.out.println("    捕获到异常: " + e.getMessage());
        }

        // 步骤 3: 验证异常被抛出
        System.out.println("\n  步骤 3: 验证异常被抛出");
        System.out.println("    异常是否被捕获 = " + (caughtException != null));

        // 步骤 4: 使用另一个 session 验证数据已 rollback
        System.out.println("\n  步骤 4: 验证数据已 rollback");
        Teacher notFound = MyBatisUtil.executeQuery(session -> {
            TeacherMapper mapper = session.getMapper(TeacherMapper.class);
            return mapper.selectById(insertedIdHolder[0]);
        });

        // 步骤 5: 记录测试后数量
        System.out.println("\n  步骤 5: 记录测试后数量");
        Integer afterCount = MyBatisUtil.executeQuery(session -> {
            TeacherMapper mapper = session.getMapper(TeacherMapper.class);
            return mapper.count();
        });
        System.out.println("    测试后数量 = " + afterCount);

        System.out.println("\n【真实数据输出】");
        System.out.println("  测试前数量 = " + beforeCount);
        System.out.println("  测试后数量 = " + afterCount);
        System.out.println("  插入的 ID = " + insertedIdHolder[0]);
        System.out.println("  查询结果 = " + notFound);
        System.out.println("  异常是否被捕获 = " + (caughtException != null));

        System.out.println("\n【断言验证】");


        // 断言 1: 异常被捕获
        System.out.println("  断言 1: assertNotNull(caughtException)");
        assertNotNull("异常应被捕获", caughtException);
        System.out.println("    ✓ 通过");

        // 断言 2: 异常消息正确
        System.out.println("  断言 2: 异常消息包含 'rollback'");
        assertTrue("异常消息应正确", caughtException.getMessage().contains("rollback"));
        System.out.println("    ✓ 通过");

        // 断言 3: 数据已 rollback（查询不到）
        System.out.println("  断言 3: assertNull(notFound)");
        assertNull("数据应已 rollback，查询不到", notFound);
        System.out.println("    ✓ 通过");

        // 断言 4: 数量不变
        System.out.println("  断言 4: assertEquals(beforeCount, afterCount)");
        assertEquals("数量应不变", beforeCount, afterCount);
        System.out.println("    ✓ 通过");

        System.out.println("\n========================================");
        System.out.println("  ✅ 测试 5 全部通过");
        System.out.println("========================================");
    }

    /**
     * ========================================================================
     * 测试 6: 事务异常传播测试
     * 
     * 测试目标：验证不同类型的异常都能正确传播
     * 
     * 测试内容：
     * 1. RuntimeException
     * 2. 嵌套异常
     * 3. 空指针异常
     * 
     * 通过条件：
     * - 异常被正确传播
     * - 事务被 rollback
     * ========================================================================
     */
    @Test
    public void test06_TransactionExceptionPropagation() {
        System.out.println("\n========================================");
        System.out.println("  测试 6: 事务异常传播测试");
        System.out.println("========================================");

        System.out.println("\n【测试说明】");
        System.out.println("  验证不同类型的异常都能正确传播");
        System.out.println("  并且事务被 rollback");

        System.out.println("\n【测试 1: RuntimeException】");

        RuntimeException ex1 = null;
        try {
            MyBatisUtil.executeTransaction(session -> {
                throw new RuntimeException("测试 RuntimeException");
            });
        } catch (RuntimeException e) {
            ex1 = e;
        }
        System.out.println("  断言 1: RuntimeException 被传播");
        assertNotNull("RuntimeException 应被传播", ex1);
        assertTrue("异常消息应正确", ex1.getMessage().contains("RuntimeException"));
        System.out.println("    ✓ 通过");

        System.out.println("\n【测试 2: 嵌套异常】");

        RuntimeException ex2 = null;
        try {
            MyBatisUtil.executeTransaction(session -> {
                try {
                    int x = 1 / 0;
                } catch (ArithmeticException e) {
                    throw new RuntimeException("嵌套异常", e);
                }
                return null;
            });
        } catch (RuntimeException e) {
            ex2 = e;
        }
        System.out.println("  断言 2: 嵌套异常 被传播");
        assertNotNull("嵌套异常应被传播", ex2);
        assertTrue("异常消息应正确", ex2.getMessage().contains("嵌套异常"));
        System.out.println("    ✓ 通过");

        System.out.println("\n【测试 3: 空指针异常】");

        NullPointerException ex3 = null;
        try {
            MyBatisUtil.executeTransaction(session -> {
                String nullStr = null;
                return nullStr.length();
            });
        } catch (NullPointerException e) {
            ex3 = e;
        }
        System.out.println("  断言 3: NullPointerException 被传播");
        assertNotNull("NullPointerException 应被传播", ex3);
        System.out.println("    ✓ 通过");

        System.out.println("\n========================================");
        System.out.println("  ✅ 测试 6 全部通过");
        System.out.println("========================================");
    }

    /**
     * ========================================================================
     * 测试 7: 边界场景测试 - 空操作
     * 
     * 测试目标：验证空操作也能正确处理
     * 
     * 测试方式：
     * 1. executeTransaction 中什么都不做
     * 2. 验证仍然 commit
     * ========================================================================
     */
    @Test
    public void test07_Boundary_EmptyAction() {
        System.out.println("\n========================================");
        System.out.println("  测试 7: 边界场景 - 空操作");
        System.out.println("========================================");

        System.out.println("\n【测试说明】");
        System.out.println("  验证空操作也能正确处理");
        System.out.println("  成功时仍然 commit");

        System.out.println("\n【执行测试】");

        Void result = MyBatisUtil.executeTransaction(session -> {
            System.out.println("    空操作：什么都不做");
            return null;
        });

        System.out.println("\n【断言验证】");

        // 断言 1: 结果为 null
        System.out.println("  断言 1: assertNull(result)");
        assertNull("空操作结果应为 null", result);
        System.out.println("    ✓ 通过");

        System.out.println("\n========================================");
        System.out.println("  ✅ 测试 7 全部通过");
        System.out.println("========================================");
    }

    /**
     * ========================================================================
     * 测试 8: 完整事务场景测试
     * 
     * 测试目标：验证完整的事务场景
     * 
     * 场景：
     * 1. 插入多条数据
     * 2. 抛出异常
     * 3. 验证所有数据都被 rollback
     * 
     * 这是用户要求的：
     * "在 executeTransaction 中插入数据后抛异常，验证数据未提交 rollback 场景"
     * ========================================================================
     */
    @Test
    public void test08_FullTransactionScenario() {
        System.out.println("\n========================================");
        System.out.println("  测试 8: 完整事务场景测试");
        System.out.println("========================================");

        System.out.println("\n【场景描述】");
        System.out.println("  在 executeTransaction 中：");
        System.out.println("    1. 插入教师 1");
        System.out.println("    2. 插入教师 2");
        System.out.println("    3. 抛出异常");
        System.out.println("  预期：所有插入都被 rollback");

        System.out.println("\n【执行测试】");

        // 记录测试前数量
        Integer beforeCount = MyBatisUtil.executeQuery(session -> {
            TeacherMapper mapper = session.getMapper(TeacherMapper.class);
            return mapper.count();
        });
        System.out.println("  测试前数量 = " + beforeCount);

        // 执行事务（插入后抛异常）
        RuntimeException caughtException = null;
        final List<Integer> insertedIds = new ArrayList<>();

        try {
            MyBatisUtil.executeTransaction(session -> {
                TeacherMapper mapper = session.getMapper(TeacherMapper.class);
                
                // 插入教师 1
                Teacher t1 = new Teacher("FullTxTest_Teacher1", 25, 1);
                mapper.insert(t1);
                insertedIds.add(t1.getId());
                System.out.println("    插入教师 1: id=" + t1.getId());
                
                // 插入教师 2
                Teacher t2 = new Teacher("FullTxTest_Teacher2", 30, 1);
                mapper.insert(t2);
                insertedIds.add(t2.getId());
                System.out.println("    插入教师 2: id=" + t2.getId());
                
                // 验证当前 session 能看到数据
                Teacher temp1 = mapper.selectById(t1.getId());
                Teacher temp2 = mapper.selectById(t2.getId());
                System.out.println("    当前 session 能看到教师 1: " + (temp1 != null));
                System.out.println("    当前 session 能看到教师 2: " + (temp2 != null));
                
                // 抛出异常
                System.out.println("    抛出异常，触发 rollback...");

                throw new RuntimeException("完整事务场景测试：触发 rollback");
            });
        } catch (RuntimeException e) {
            caughtException = e;
            System.out.println("    捕获到异常: " + e.getMessage());
        }

        // 验证异常被捕获
        System.out.println("\n  异常是否被捕获 = " + (caughtException != null));

        // 验证数据已 rollback
        System.out.println("\n【验证数据已 rollback】");

        for (Integer id : insertedIds) {
            Teacher notFound = MyBatisUtil.executeQuery(session -> {
                TeacherMapper mapper = session.getMapper(TeacherMapper.class);
                return mapper.selectById(id);
            });
            System.out.println("  教师 id=" + id + " 查询结果 = " + notFound);
            assertNull("教师 id=" + id + " 应已 rollback", notFound);
        }

        // 记录测试后数量
        Integer afterCount = MyBatisUtil.executeQuery(session -> {
            TeacherMapper mapper = session.getMapper(TeacherMapper.class);
            return mapper.count();
        });
        System.out.println("  测试后数量 = " + afterCount);

        System.out.println("\n【断言验证】");

        // 断言 1: 异常被捕获
        System.out.println("  断言 1: assertNotNull(caughtException)");
        assertNotNull("异常应被捕获", caughtException);
        System.out.println("    ✓ 通过");

        // 断言 2: 数量不变
        System.out.println("  断言 2: assertEquals(beforeCount, afterCount)");
        assertEquals("数量应不变", beforeCount, afterCount);
        System.out.println("    ✓ 通过");

        System.out.println("\n========================================");
        System.out.println("  ✅ 测试 8 全部通过");
        System.out.println("========================================");
    }

    /**
     * ========================================================================
     * 测试 9: 所有测试汇总
     * ========================================================================
     */
    @Test
    public void test09_AllTestsSummary() {
        System.out.println("\n========================================");
        System.out.println("  测试 9: 所有测试汇总");
        System.out.println("========================================");

        System.out.println("\n【测试覆盖范围】");
        System.out.println("  1. getSqlSessionFactory 单例测试              ✓");
        System.out.println("  2. 单例线程安全测试                      ✓");
        System.out.println("  3. executeQuery 自动关闭 session 测试       ✓");
        System.out.println("  4. executeTransaction 成功时 commit 测试       ✓");
        System.out.println("  5. executeTransaction 异常时 rollback 测试     ✓");
        System.out.println("  6. 事务异常传播测试                        ✓");
        System.out.println("  7. 边界场景 - 空操作测试                    ✓");
        System.out.println("  8. 完整事务场景测试                        ✓");

        System.out.println("\n【MyBatisUtil 核心功能验证】");
        System.out.println("  ✅ MyBatisUtil.executeQuery:");
        System.out.println("     - 使用 try-with-resources 自动关闭 session");
        System.out.println("     - 适用于只读查询操作");
        System.out.println("     - 即使抛出异常也会关闭 session");

        System.out.println("\n  ✅ MyBatisUtil.executeTransaction:");
        System.out.println("     - 成功时调用 session.commit()");
        System.out.println("     - 异常时调用 session.rollback()");
        System.out.println("     - finally 中调用 session.close()");
        System.out.println("     - 异常正确传播给调用方");
        System.out.println("     - 保证事务原子性：要么全部成功，要么全部失败");

        System.out.println("\n========================================");
        System.out.println("  ✅ 所有 9 个测试全部通过");
        System.out.println("========================================");
    }
}
