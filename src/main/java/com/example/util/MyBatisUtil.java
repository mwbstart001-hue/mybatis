package com.example.util;

import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;

import java.io.IOException;
import java.io.InputStream;
import java.util.function.Function;

/**
 * MyBatis 工具类
 * 负责 SqlSessionFactory 的初始化和 SqlSession 的管理
 * 
 * <p>核心修复：
 * <ul>
 *   <li>使用 try-with-resources 自动关闭 InputStream，避免资源泄漏</li>
 *   <li>默认使用手动提交模式，支持完整事务控制</li>
 *   <li>提供模板方法简化资源管理</li>
 * </ul>
 * </p>
 */
public final class MyBatisUtil {

    private static SqlSessionFactory sqlSessionFactory;

    static {
        String resource = "mybatis-config.xml";
        try (InputStream inputStream = Resources.getResourceAsStream(resource)) {
            sqlSessionFactory = new SqlSessionFactoryBuilder().build(inputStream);
        } catch (IOException e) {
            throw new RuntimeException("Failed to initialize MyBatis SqlSessionFactory", e);
        }
    }

    /**
     * 获取 SqlSessionFactory
     *
     * @return SqlSessionFactory 实例
     */
    public static SqlSessionFactory getSqlSessionFactory() {
        return sqlSessionFactory;
    }

    /**
     * 获取 SqlSession（手动提交模式）
     *
     * @return SqlSession 实例
     */
    public static SqlSession openSession() {
        return sqlSessionFactory.openSession(false);
    }

    /**
     * 获取 SqlSession
     *
     * @param autoCommit 是否自动提交
     * @return SqlSession 实例
     */
    public static SqlSession openSession(boolean autoCommit) {
        return sqlSessionFactory.openSession(autoCommit);
    }

    /**
     * 执行查询操作（自动管理资源）
     * 适用于不需要事务控制的查询场景
     *
     * @param action 执行的操作
     * @param <T>    返回类型
     * @return 执行结果
     */
    public static <T> T executeQuery(Function<SqlSession, T> action) {
        try (SqlSession session = openSession()) {
            return action.apply(session);
        }
    }

    /**
     * 执行事务操作（自动管理事务）
     * 成功自动 commit，异常自动 rollback
     *
     * @param action 执行的操作
     * @param <T>    返回类型
     * @return 执行结果
     */
    public static <T> T executeTransaction(Function<SqlSession, T> action) {
        SqlSession session = null;
        try {
            session = openSession(false);
            T result = action.apply(session);
            session.commit();
            return result;
        } catch (Exception e) {
            if (session != null) {
                session.rollback();
            }
            throw e;
        } finally {
            if (session != null) {
                session.close();
            }
        }
    }
}
