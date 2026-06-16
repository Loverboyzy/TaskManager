package com.taskmanager.util;

import org.apache.commons.dbcp2.BasicDataSource;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * 数据库连接池工具类
 */
public class DBUtil {
    private static BasicDataSource dataSource;

    static {
        try {
            // 初始化连接池
            dataSource = new BasicDataSource();

            // 基本配置
            dataSource.setDriverClassName(PropertiesUtil.getProperty("db.driver"));
            dataSource.setUrl(PropertiesUtil.getProperty("db.url"));
            dataSource.setUsername(PropertiesUtil.getProperty("db.username"));
            dataSource.setPassword(PropertiesUtil.getProperty("db.password"));

            // 连接池配置
            dataSource.setInitialSize(PropertiesUtil.getIntProperty("db.initialSize", 5));
            dataSource.setMaxTotal(PropertiesUtil.getIntProperty("db.maxTotal", 20));
            dataSource.setMaxIdle(PropertiesUtil.getIntProperty("db.maxIdle", 10));
            dataSource.setMinIdle(PropertiesUtil.getIntProperty("db.minIdle", 5));
            dataSource.setMaxWaitMillis(PropertiesUtil.getIntProperty("db.maxWaitMillis", 10000));

            // 连接验证
            dataSource.setValidationQuery("SELECT 1");
            dataSource.setTestOnBorrow(true);
            dataSource.setTestWhileIdle(true);
            dataSource.setTimeBetweenEvictionRunsMillis(60000);

            System.out.println("数据库连接池初始化成功");
        } catch (Exception e) {
            System.err.println("数据库连接池初始化失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 获取数据库连接
     */
    public static Connection getConnection() throws SQLException {
        if (dataSource == null) {
            throw new SQLException("数据库连接池未初始化");
        }
        return dataSource.getConnection();
    }

    /**
     * 关闭连接（归还到连接池）
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                System.err.println("关闭数据库连接失败: " + e.getMessage());
            }
        }
    }

    /**
     * 关闭资源
     */
    public static void closeResources(AutoCloseable... resources) {
        for (AutoCloseable resource : resources) {
            if (resource != null) {
                try {
                    resource.close();
                } catch (Exception e) {
                    System.err.println("关闭资源失败: " + e.getMessage());
                }
            }
        }
    }

    /**
     * 获取连接池状态信息
     */
    public static String getPoolStatus() {
        if (dataSource == null) {
            return "连接池未初始化";
        }
        return String.format("连接池状态 - 活跃连接: %d, 空闲连接: %d, 最大连接数: %d",
                dataSource.getNumActive(),
                dataSource.getNumIdle(),
                dataSource.getMaxTotal());
    }

    /**
     * 关闭连接池
     */
    public static void closeDataSource() {
        if (dataSource != null) {
            try {
                dataSource.close();
                System.out.println("数据库连接池已关闭");
            } catch (SQLException e) {
                System.err.println("关闭数据库连接池失败: " + e.getMessage());
            }
        }
    }
}
