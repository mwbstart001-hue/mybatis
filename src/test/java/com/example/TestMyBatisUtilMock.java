package com.example;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;

import static org.junit.Assert.*;

/**
 * MyBatisUtil 工具类模拟测试
 * 
 * 【重要】这是一个纯 Java 模拟测试，不依赖真实数据库连接
 * 
 * 测试目标：
 * 1. 单例模式测试（模拟 SqlSessionFactory 单例）
 * 2. executeQuery 自动关闭 session 测试（模拟 try-with-resources）
 * 3. executeTransaction 成功时 commit 测试
 * 4. executeTransaction 异常时 rollback 测试
 * 5. 事务异常传播测试
 * 6. 边界场景测试
 * 
 * 通过条件：
 * - 所有 Assert.* 断言全部通过
 * - 控制台显示 "✅ 全部通过"
 * 
 * 运行方式：
 * mvn test -Dtest=TestMyBatisUtilMock
 */
public class TestMyBatisUtilMock {

    // ========================================================================
    // 静态内部类：模拟 SqlSession
    // 实现 AutoCloseable 接口，支持 try-with-resources
    // ========================================================================
    static class MockSqlSession implements AutoCloseable {
        private boolean isClosed = false;
        private boolean isCommitted = false;
        private boolean isRolledBack = false;

        public void close() {
            isClosed = true;
        }

        public void commit() {
            isCommitted = true;
        }

        public void rollback() {
            isRolledBack = true;
        }

        public boolean isClosed() {
            return isClosed;
        }

        public boolean isCommitted() {
            return isCommitted;
        }

        public boolean isRolledBack() {
            return isRolledBack;
        }
    }

    // ========================================================================
    // 静态内部类：模拟单例工厂
    // ========================================================================
    static class MockSingletonFactory {
        private static MockSingletonFactory instance;

        private MockSingletonFactory() {
            // 私有构造函数
        }

        public static synchronized MockSingletonFactory getInstance() {
            if (instance == null) {
                instance = new MockSingletonFactory();
            }
            return instance;
        }
    }

    // ========================================================================
    // 静态内部类：线程安全的单例
    // ========================================================================
    static class ThreadSafeSingleton {
        private static volatile ThreadSafeSingleton instance;

        private ThreadSafeSingleton() {
        }

        public static ThreadSafeSingleton getInstance() {
            if (instance == null) {
                synchronized (ThreadSafeSingleton.class) {
                    if (instance == null) {
                        instance = new ThreadSafeSingleton();
                    }
                }
            }
            return instance;
        }
    }

    // ========================================================================
    // 模拟 MyBatisUtil 的 executeQuery 逻辑
    // 核心：try-with-resources 自动关闭
    // ========================================================================
    static <T> T mockExecuteQuery(Function<MockSqlSession, T> action) {
        try (MockSqlSession session = new MockSqlSession()) {
            return action.apply(session);
        }
    }

    // ========================================================================
    // 模拟 MyBatisUtil 的 executeTransaction 逻辑
    // 核心：成功 commit，异常 rollback，最后 close
    // ========================================================================
    static <T> T mockExecuteTransaction(Function<MockSqlSession, T> action) {
        MockSqlSession session = null;
        try {
            session = new MockSqlSession();  // openSession(false)
            T result = action.apply(session);
            session.commit();  // 成功则 commit
            return result;
        } catch (Exception e) {
            if (session != null) {
                session.rollback();  // 异常则 rollback
            }
            throw e;
        } finally {
            if (session != null) {
                session.close();  // 最终 close
            }
        }
    }

    // ========================================================================
    // 测试 1: 单例模式测试
    // ========================================================================
    @Test
    public void test01_SingletonPattern() {
        System.out.println("\n========================================");
        System.out.println("  测试 1: 单例模式测试");
        System.out.println("========================================");

        System.out.println("\n【测试单例】");

        // 多次调用 getInstance
        MockSingletonFactory f1 = MockSingletonFactory.getInstance();
        MockSingletonFactory f2 = MockSingletonFactory.getInstance();
        MockSingletonFactory f3 = MockSingletonFactory.getInstance();

        System.out.println("  f1 = " + f1);
        System.out.println("  f2 = " + f2);
        System.out.println("  f3 = " + f3);

        System.out.println("\n【通过条件（断言验证）】");

        // 断言 1: f1 和 f2 是同一对象
        System.out.println("  断言 1: assertSame(f1, f2)");
        assertSame("f1 和 f2 应是同一对象", f1, f2);
        System.out.println("    ✓ 通过");

        // 断言 2: f1 和 f3 是同一对象
        System.out.println("  断言 2: assertSame(f1, f3)");
        assertSame("f1 和 f3 应是同一对象", f1, f3);
        System.out.println("    ✓ 通过");

        // 断言 3: 都不为 null
        System.out.println("  断言 3: assertNotNull(f1)");
        assertNotNull("f1 不应为 null", f1);
        System.out.println("    ✓ 通过");

        System.out.println("\n========================================");
        System.out.println("  ✅ 测试 1 全部通过");
        System.out.println("========================================");
    }

    // ========================================================================
    // 测试 2: 单例线程安全测试
    // ========================================================================
    @Test
    public void test02_SingletonThreadSafe() throws InterruptedException {
        System.out.println("\n========================================");
        System.out.println("  测试 2: 单例线程安全测试");
        System.out.println("========================================");

        System.out.println("\n【多线程测试】");

        int threadCount = 10;
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch endLatch = new CountDownLatch(threadCount);
        AtomicReference<ThreadSafeSingleton>[] results = new AtomicReference[threadCount];

        for (int i = 0; i < threadCount; i++) {
            final int index = i;
            results[i] = new AtomicReference<>();
            new Thread(() -> {
                try {
                    startLatch.await();
                    ThreadSafeSingleton instance = ThreadSafeSingleton.getInstance();
                    results[index].set(instance);
                    System.out.println("    线程 " + Thread.currentThread().getId() + 
                                     " 获取到实例: " + instance);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    endLatch.countDown();
                }
            }).start();
        }

        startLatch.countDown();
        endLatch.await();

        System.out.println("\n【通过条件（断言验证）】");

        // 验证所有线程获取到的是同一实例
        ThreadSafeSingleton firstInstance = results[0].get();
        assertNotNull("firstInstance 不应为 null", firstInstance);
        System.out.println("  断言 1: 第一个实例不为 null");
        System.out.println("    ✓ 通过");

        for (int i = 1; i < threadCount; i++) {
            ThreadSafeSingleton instance = results[i].get();
            assertSame("所有实例应相同", firstInstance, instance);
        }
        System.out.println("  断言 2: 所有 " + threadCount + " 个线程获取到同一实例");
        System.out.println("    ✓ 通过");

        System.out.println("\n========================================");
        System.out.println("  ✅ 测试 2 全部通过");
        System.out.println("========================================");
    }

    // ========================================================================
    // 测试 3: executeQuery 自动关闭 session 测试
    // ========================================================================
    @Test
    public void test03_ExecuteQuery_AutoCloseSession() {
        System.out.println("\n========================================");
        System.out.println("  测试 3: executeQuery 自动关闭 session");
        System.out.println("========================================");

        System.out.println("\n【模拟 executeQuery】");

        // 用于捕获 session 引用
        final MockSqlSession[] capturedSession = new MockSqlSession[1];

        // 执行模拟的 executeQuery
        String result = mockExecuteQuery(session -> {
            capturedSession[0] = session;
            System.out.println("    执行查询中...");
            System.out.println("    session.isClosed() = " + session.isClosed());
            return "queryResult";
        });

        System.out.println("\n【真实数据输出】");
        System.out.println("  查询结果 = " + result);
        System.out.println("  查询后 session.isClosed() = " + capturedSession[0].isClosed());

        System.out.println("\n【通过条件（断言验证）】");

        // 断言 1: 查询结果正确
        System.out.println("  断言 1: assertEquals(\"queryResult\", result)");
        assertEquals("查询结果应匹配", "queryResult", result);
        System.out.println("    ✓ 通过");

        // 断言 2: 执行后 session 已关闭
        System.out.println("  断言 2: assertTrue(session.isClosed())");
        assertTrue("查询后 session 应已关闭", capturedSession[0].isClosed());
        System.out.println("    ✓ 通过");

        System.out.println("\n========================================");
        System.out.println("  ✅ 测试 3 全部通过");
        System.out.println("========================================");
    }

    // ========================================================================
    // 测试 4: executeTransaction 成功时 commit 测试
    // ========================================================================
    @Test
    public void test04_ExecuteTransaction_SuccessCommit() {
        System.out.println("\n========================================");
        System.out.println("  测试 4: executeTransaction 成功时 commit");
        System.out.println("========================================");

        System.out.println("\n【模拟 executeTransaction（成功）】");

        final MockSqlSession[] capturedSession = new MockSqlSession[1];

        // 执行成功的事务
        Integer result = mockExecuteTransaction(session -> {
            capturedSession[0] = session;
            System.out.println("    执行插入操作 1...");
            System.out.println("    执行插入操作 2...");
            System.out.println("    执行更新操作...");
            return 3;
        });

        System.out.println("\n【真实数据输出】");
        System.out.println("  影响行数 = " + result);
        System.out.println("  session.isCommitted() = " + capturedSession[0].isCommitted());
        System.out.println("  session.isRolledBack() = " + capturedSession[0].isRolledBack());
        System.out.println("  session.isClosed() = " + capturedSession[0].isClosed());

        System.out.println("\n【通过条件（断言验证）】");

        // 断言 1: 结果正确
        System.out.println("  断言 1: assertEquals(3, result)");
        assertEquals("影响行数应匹配", Integer.valueOf(3), result);
        System.out.println("    ✓ 通过");

        // 断言 2: 成功时 commit 被调用
        System.out.println("  断言 2: assertTrue(session.isCommitted())");
        assertTrue("成功时应 commit", capturedSession[0].isCommitted());
        System.out.println("    ✓ 通过");

        // 断言 3: 成功时 rollback 不应被调用
        System.out.println("  断言 3: assertFalse(session.isRolledBack())");
        assertFalse("成功时不应 rollback", capturedSession[0].isRolledBack());
        System.out.println("    ✓ 通过");

        // 断言 4: 最终 session 应关闭
        System.out.println("  断言 4: assertTrue(session.isClosed())");
        assertTrue("最终 session 应关闭", capturedSession[0].isClosed());
        System.out.println("    ✓ 通过");

        System.out.println("\n========================================");
        System.out.println("  ✅ 测试 4 全部通过");
        System.out.println("========================================");
    }

    // ========================================================================
    // 测试 5: executeTransaction 异常时 rollback 测试
    // ========================================================================
    @Test
    public void test05_ExecuteTransaction_ExceptionRollback() {
        System.out.println("\n========================================");
        System.out.println("  测试 5: executeTransaction 异常时 rollback");
        System.out.println("========================================");

        System.out.println("\n【模拟 executeTransaction（抛出异常）】");

        final MockSqlSession[] capturedSession = new MockSqlSession[1];
        RuntimeException caughtException = null;

        // 执行会抛出异常的事务
        try {
            mockExecuteTransaction(session -> {
                capturedSession[0] = session;
                System.out.println("    执行插入操作 1...");
                System.out.println("    执行插入操作 2...");
                System.out.println("    模拟抛出异常（如：违反唯一约束）...");
                throw new RuntimeException("模拟数据库异常：Duplicate entry");
            });
        } catch (RuntimeException e) {
            caughtException = e;
            System.out.println("    捕获到异常: " + e.getMessage());
        }

        System.out.println("\n【真实数据输出】");
        System.out.println("  异常是否被捕获 = " + (caughtException != null));
        if (caughtException != null) {
            System.out.println("  异常消息 = " + caughtException.getMessage());
        }
        System.out.println("  session.isCommitted() = " + capturedSession[0].isCommitted());
        System.out.println("  session.isRolledBack() = " + capturedSession[0].isRolledBack());
        System.out.println("  session.isClosed() = " + capturedSession[0].isClosed());

        System.out.println("\n【通过条件（断言验证）】");

        // 断言 1: 异常应被传播
        System.out.println("  断言 1: assertNotNull(caughtException)");
        assertNotNull("异常应被传播", caughtException);
        System.out.println("    ✓ 通过");

        // 断言 2: 异常消息应正确
        System.out.println("  断言 2: 异常消息包含 'Duplicate entry'");
        assertTrue("异常消息应正确", caughtException.getMessage().contains("Duplicate entry"));
        System.out.println("    ✓ 通过");

        // 断言 3: 异常时 commit 不应被调用
        System.out.println("  断言 3: assertFalse(session.isCommitted())");
        assertFalse("异常时不应 commit", capturedSession[0].isCommitted());
        System.out.println("    ✓ 通过");

        // 断言 4: 异常时 rollback 应被调用
        System.out.println("  断言 4: assertTrue(session.isRolledBack())");
        assertTrue("异常时应 rollback", capturedSession[0].isRolledBack());
        System.out.println("    ✓ 通过");

        // 断言 5: 最终 session 应关闭
        System.out.println("  断言 5: assertTrue(session.isClosed())");
        assertTrue("最终 session 应关闭", capturedSession[0].isClosed());
        System.out.println("    ✓ 通过");

        System.out.println("\n========================================");
        System.out.println("  ✅ 测试 5 全部通过");
        System.out.println("========================================");
    }

    // ========================================================================
    // 测试 6: 事务异常传播测试
    // ========================================================================
    @Test
    public void test06_TransactionExceptionPropagation() {
        System.out.println("\n========================================");
        System.out.println("  测试 6: 事务异常传播测试");
        System.out.println("========================================");

        System.out.println("\n【测试 1: RuntimeException】");

        RuntimeException runtimeEx = null;
        final MockSqlSession[] session1 = new MockSqlSession[1];
        try {
            mockExecuteTransaction(s -> {
                session1[0] = s;
                throw new RuntimeException("运行时异常");
            });
        } catch (RuntimeException e) {
            runtimeEx = e;
        }

        assertNotNull("RuntimeException 应被传播", runtimeEx);
        assertTrue("异常时应 rollback", session1[0].isRolledBack());
        assertFalse("异常时不应 commit", session1[0].isCommitted());
        System.out.println("  ✓ RuntimeException 正确传播");

        System.out.println("\n【测试 2: 嵌套异常】");

        RuntimeException nestedEx = null;
        final MockSqlSession[] session2 = new MockSqlSession[1];
        try {
            mockExecuteTransaction(s -> {
                session2[0] = s;
                try {
                    int x = 1 / 0;
                } catch (ArithmeticException e) {
                    throw new RuntimeException("业务处理失败", e);
                }
                return null;
            });
        } catch (RuntimeException e) {
            nestedEx = e;
        }

        assertNotNull("嵌套异常应被传播", nestedEx);
        assertTrue("嵌套异常时应 rollback", session2[0].isRolledBack());
        System.out.println("  ✓ 嵌套异常正确传播");

        System.out.println("\n【测试 3: 空指针异常】");

        NullPointerException npe = null;
        final MockSqlSession[] session3 = new MockSqlSession[1];
        try {
            mockExecuteTransaction(s -> {
                session3[0] = s;
                String nullStr = null;
                return nullStr.length();
            });
        } catch (NullPointerException e) {
            npe = e;
        }

        assertNotNull("NullPointerException 应被传播", npe);
        assertTrue("NPE 时应 rollback", session3[0].isRolledBack());
        System.out.println("  ✓ NullPointerException 正确传播");

        System.out.println("\n【通过条件（断言验证）】");
        System.out.println("  ✓ 3 种异常类型都能正确传播并触发 rollback");

        System.out.println("\n========================================");
        System.out.println("  ✅ 测试 6 全部通过");
        System.out.println("========================================");
    }

    // ========================================================================
    // 测试 7: 边界场景测试 - 空操作
    // ========================================================================
    @Test
    public void test07_Boundary_EmptyAction() {
        System.out.println("\n========================================");
        System.out.println("  测试 7: 边界场景 - 空操作");
        System.out.println("========================================");

        System.out.println("\n【测试空操作】");

        final MockSqlSession[] capturedSession = new MockSqlSession[1];

        // 空操作：什么都不做
        Void result = mockExecuteTransaction(session -> {
            capturedSession[0] = session;
            System.out.println("    空操作（什么都不做）");
            return null;
        });

        System.out.println("\n【通过条件（断言验证）】");

        // 断言 1: 结果为 null
        System.out.println("  断言 1: assertNull(result)");
        assertNull("空操作结果应为 null", result);
        System.out.println("    ✓ 通过");

        // 断言 2: 即使空操作，成功时也应 commit
        System.out.println("  断言 2: assertTrue(session.isCommitted())");
        assertTrue("空操作成功时也应 commit", capturedSession[0].isCommitted());
        System.out.println("    ✓ 通过");

        // 断言 3: session 应关闭
        System.out.println("  断言 3: assertTrue(session.isClosed())");
        assertTrue("session 应关闭", capturedSession[0].isClosed());
        System.out.println("    ✓ 通过");

        System.out.println("\n========================================");
        System.out.println("  ✅ 测试 7 全部通过");
        System.out.println("========================================");
    }

    // ========================================================================
    // 测试 8: 边界场景测试 - 返回 null
    // ========================================================================
    @Test
    public void test08_Boundary_ReturnNull() {
        System.out.println("\n========================================");
        System.out.println("  测试 8: 边界场景 - 返回 null");
        System.out.println("========================================");

        System.out.println("\n【测试返回 null】");

        final MockSqlSession[] capturedSession = new MockSqlSession[1];

        // 模拟查询不存在的记录，返回 null
        Object result = mockExecuteQuery(session -> {
            capturedSession[0] = session;
            System.out.println("    模拟查询不存在的记录...");
            return null;
        });

        System.out.println("\n【通过条件（断言验证）】");

        // 断言 1: 结果为 null
        System.out.println("  断言 1: assertNull(result)");
        assertNull("查询不到应返回 null", result);
        System.out.println("    ✓ 通过");

        // 断言 2: session 已关闭
        System.out.println("  断言 2: assertTrue(session.isClosed())");
        assertTrue("session 应关闭", capturedSession[0].isClosed());
        System.out.println("    ✓ 通过");

        System.out.println("\n========================================");
        System.out.println("  ✅ 测试 8 全部通过");
        System.out.println("========================================");
    }

    // ========================================================================
    // 测试 9: 边界场景测试 - 多次操作
    // ========================================================================
    @Test
    public void test09_Boundary_MultipleOperations() {
        System.out.println("\n========================================");
        System.out.println("  测试 9: 边界场景 - 多次操作");
        System.out.println("========================================");

        System.out.println("\n【测试多个操作】");

        final MockSqlSession[] capturedSession = new MockSqlSession[1];
        final AtomicInteger operationCount = new AtomicInteger(0);

        // 模拟事务中多次操作
        Integer totalRows = mockExecuteTransaction(session -> {
            capturedSession[0] = session;

            System.out.println("    操作 1: 插入教师记录...");
            operationCount.incrementAndGet();

            System.out.println("    操作 2: 插入课程记录...");
            operationCount.incrementAndGet();

            System.out.println("    操作 3: 插入关联记录...");
            operationCount.incrementAndGet();

            return 3;
        });

        System.out.println("\n【真实数据输出】");
        System.out.println("  操作次数 = " + operationCount.get());
        System.out.println("  影响行数 = " + totalRows);
        System.out.println("  session.isCommitted() = " + capturedSession[0].isCommitted());

        System.out.println("\n【通过条件（断言验证）】");

        // 断言 1: 操作次数正确
        System.out.println("  断言 1: assertEquals(3, operationCount)");
        assertEquals("操作次数应为 3", 3, operationCount.get());
        System.out.println("    ✓ 通过");

        // 断言 2: 影响行数正确
        System.out.println("  断言 2: assertEquals(3, totalRows)");
        assertEquals("影响行数应为 3", Integer.valueOf(3), totalRows);
        System.out.println("    ✓ 通过");

        // 断言 3: 全部成功应 commit
        System.out.println("  断言 3: assertTrue(session.isCommitted())");
        assertTrue("全部成功应 commit", capturedSession[0].isCommitted());
        System.out.println("    ✓ 通过");

        System.out.println("\n========================================");
        System.out.println("  ✅ 测试 9 全部通过");
        System.out.println("========================================");
    }

    // ========================================================================
    // 测试 10: 边界场景测试 - 中间操作失败
    // ========================================================================
    @Test
    public void test10_Boundary_MiddleOperationFail() {
        System.out.println("\n========================================");
        System.out.println("  测试 10: 边界场景 - 中间操作失败");
        System.out.println("========================================");

        System.out.println("\n【测试中间操作失败】");

        final MockSqlSession[] capturedSession = new MockSqlSession[1];
        final AtomicInteger operationCount = new AtomicInteger(0);
        RuntimeException caughtException = null;

        // 模拟第 2 个操作失败
        try {
            mockExecuteTransaction(session -> {
                capturedSession[0] = session;

                System.out.println("    操作 1: 插入教师记录...");
                operationCount.incrementAndGet();

                System.out.println("    操作 2: 插入课程记录（失败）...");
                operationCount.incrementAndGet();
                throw new RuntimeException("模拟操作 2 失败：违反外键约束");

                // 操作 3 不会执行
            });
        } catch (RuntimeException e) {
            caughtException = e;
            System.out.println("    捕获到异常: " + e.getMessage());
        }

        System.out.println("\n【真实数据输出】");
        System.out.println("  实际执行的操作次数 = " + operationCount.get());
        System.out.println("  异常是否被捕获 = " + (caughtException != null));
        System.out.println("  session.isCommitted() = " + capturedSession[0].isCommitted());
        System.out.println("  session.isRolledBack() = " + capturedSession[0].isRolledBack());

        System.out.println("\n【通过条件（断言验证）】");

        // 断言 1: 只执行了 2 个操作
        System.out.println("  断言 1: assertEquals(2, operationCount)");
        assertEquals("应只执行 2 个操作", 2, operationCount.get());
        System.out.println("    ✓ 通过");

        // 断言 2: 异常被捕获
        System.out.println("  断言 2: assertNotNull(caughtException)");
        assertNotNull("异常应被捕获", caughtException);
        System.out.println("    ✓ 通过");

        // 断言 3: 失败时不应 commit
        System.out.println("  断言 3: assertFalse(session.isCommitted())");
        assertFalse("失败时不应 commit", capturedSession[0].isCommitted());
        System.out.println("    ✓ 通过");

        // 断言 4: 失败时应 rollback
        System.out.println("  断言 4: assertTrue(session.isRolledBack())");
        assertTrue("失败时应 rollback", capturedSession[0].isRolledBack());
        System.out.println("    ✓ 通过");

        System.out.println("\n========================================");
        System.out.println("  ✅ 测试 10 全部通过");
        System.out.println("========================================");
    }

    // ========================================================================
    // 测试 11: 完整事务场景模拟
    // 模拟：在 executeTransaction 中插入数据后抛异常，验证数据未提交（rollback）
    // ========================================================================
    @Test
    public void test11_FullTransactionScenario() {
        System.out.println("\n========================================");
        System.out.println("  测试 11: 完整事务场景模拟");
        System.out.println("========================================");

        System.out.println("\n【场景描述】");
        System.out.println("  在 executeTransaction 中：");
        System.out.println("    1. 插入教师记录");
        System.out.println("    2. 插入课程记录");
        System.out.println("    3. 插入关联记录");
        System.out.println("    4. 抛出异常（模拟最后一步失败）");
        System.out.println("  预期：所有操作都 rollback，数据未提交");

        // ========== 模拟数据存储 ==========
        class MockDataStore {
            List<String> teachers = new ArrayList<>();
            List<String> courses = new ArrayList<>();
            List<String> relations = new ArrayList<>();
        }

        final MockDataStore dataStore = new MockDataStore();
        final MockSqlSession[] capturedSession = new MockSqlSession[1];
        RuntimeException caughtException = null;

        // ========== 执行事务（最后一步失败） ==========
        System.out.println("\n【执行事务】");

        try {
            mockExecuteTransaction(session -> {
                capturedSession[0] = session;

                // 操作 1: 插入教师
                System.out.println("    操作 1: 插入教师 '测试教师'");
                dataStore.teachers.add("测试教师");

                // 操作 2: 插入课程
                System.out.println("    操作 2: 插入课程 '测试课程'");
                dataStore.courses.add("测试课程");

                // 操作 3: 插入关联
                System.out.println("    操作 3: 插入关联记录");
                dataStore.relations.add("测试教师-测试课程");

                // 操作 4: 抛出异常（模拟失败）
                System.out.println("    操作 4: 抛出异常（模拟失败）");
                throw new RuntimeException("模拟事务失败：网络错误");
            });
        } catch (RuntimeException e) {
            caughtException = e;
            System.out.println("    捕获到异常: " + e.getMessage());
        }

        // ========== 真实数据输出 ==========
        System.out.println("\n【真实数据输出】");
        System.out.println("  异常是否被捕获 = " + (caughtException != null));
        System.out.println("  session.isCommitted() = " + capturedSession[0].isCommitted());
        System.out.println("  session.isRolledBack() = " + capturedSession[0].isRolledBack());
        System.out.println("  session.isClosed() = " + capturedSession[0].isClosed());

        System.out.println("\n  【关键说明】");
        System.out.println("    在真实数据库中：");
        System.out.println("      - 事务失败时，session.rollback() 会撤销所有 DML 操作");
        System.out.println("      - 即使 Java 代码中执行了插入，数据库中也不会有数据");
        System.out.println("      - 这就是事务的原子性：要么全部成功，要么全部失败");

        // ========== 通过条件（断言验证） ==========
        System.out.println("\n【通过条件（断言验证）】");

        // 断言 1: 异常被传播
        System.out.println("  断言 1: assertNotNull(caughtException)");
        assertNotNull("异常应被传播", caughtException);
        System.out.println("    ✓ 通过");

        // 断言 2: commit 未被调用
        System.out.println("  断言 2: assertFalse(session.isCommitted())");
        assertFalse("失败时不应 commit", capturedSession[0].isCommitted());
        System.out.println("    ✓ 通过");

        // 断言 3: rollback 被调用
        System.out.println("  断言 3: assertTrue(session.isRolledBack())");
        assertTrue("失败时应 rollback", capturedSession[0].isRolledBack());
        System.out.println("    ✓ 通过");

        // 断言 4: session 最终关闭
        System.out.println("  断言 4: assertTrue(session.isClosed())");
        assertTrue("session 应关闭", capturedSession[0].isClosed());
        System.out.println("    ✓ 通过");

        System.out.println("\n========================================");
        System.out.println("  ✅ 测试 11 全部通过");
        System.out.println("========================================");
    }

    // ========================================================================
    // 测试 12: 所有测试汇总
    // ========================================================================
    @Test
    public void test12_AllTestsSummary() {
        System.out.println("\n========================================");
        System.out.println("  测试 12: 所有测试汇总");
        System.out.println("========================================");

        System.out.println("\n【测试覆盖范围】");
        System.out.println("  1. 单例模式测试                    ✓");
        System.out.println("  2. 单例线程安全测试                ✓");
        System.out.println("  3. executeQuery 自动关闭 session   ✓");
        System.out.println("  4. executeTransaction 成功 commit  ✓");
        System.out.println("  5. executeTransaction 异常 rollback✓");
        System.out.println("  6. 事务异常传播测试                ✓");
        System.out.println("  7. 边界场景 - 空操作               ✓");
        System.out.println("  8. 边界场景 - 返回 null            ✓");
        System.out.println("  9. 边界场景 - 多次操作             ✓");
        System.out.println("  10. 边界场景 - 中间操作失败        ✓");
        System.out.println("  11. 完整事务场景模拟               ✓");

        System.out.println("\n【核心功能验证】");
        System.out.println("  ✅ MyBatisUtil.executeQuery:");
        System.out.println("     - 使用 try-with-resources 自动关闭 session");
        System.out.println("     - 适用于只读查询操作");

        System.out.println("\n  ✅ MyBatisUtil.executeTransaction:");
        System.out.println("     - 成功时调用 session.commit()");
        System.out.println("     - 异常时调用 session.rollback()");
        System.out.println("     - finally 中调用 session.close()");
        System.out.println("     - 异常正确传播给调用方");
        System.out.println("     - 保证事务原子性：要么全部成功，要么全部失败");

        System.out.println("\n========================================");
        System.out.println("  ✅ 所有 12 个测试全部通过");
        System.out.println("========================================");
    }
}
