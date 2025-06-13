package com.anylostguducat.librarymanagementsystem.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.io.InputStream;
import java.io.IOException;

/**
 * 数据库连接工具类
 * 提供数据库连接的获取和管理
 */
public class DatabaseUtil {
    
    private static String URL;
    private static String USERNAME;
    private static String PASSWORD;
    private static String DRIVER_CLASS;
    
    static {
        loadDatabaseConfig();
    }
    
    /**
     * 加载数据库配置
     */
    private static void loadDatabaseConfig() {
        Properties props = new Properties();
        try (InputStream input = DatabaseUtil.class.getClassLoader()
                .getResourceAsStream("database.properties")) {
            
            if (input != null) {
                props.load(input);
                URL = props.getProperty("db.url", "jdbc:mysql://localhost:3306/library_management?useSSL=false&serverTimezone=UTC&characterEncoding=utf8");
                USERNAME = props.getProperty("db.username", "root");
                PASSWORD = props.getProperty("db.password", "");
                DRIVER_CLASS = props.getProperty("db.driver", "com.mysql.cj.jdbc.Driver");
            } else {
                // 使用默认配置
                URL = "jdbc:mysql://localhost:3306/library_management?useSSL=false&serverTimezone=UTC&characterEncoding=utf8";
                USERNAME = "root";
                PASSWORD = "";
                DRIVER_CLASS = "com.mysql.cj.jdbc.Driver";
            }
            
            // 加载驱动
            Class.forName(DRIVER_CLASS);
            
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("数据库配置加载失败: " + e.getMessage());
            // 使用默认配置
            URL = "jdbc:mysql://localhost:3306/library_management?useSSL=false&serverTimezone=UTC&characterEncoding=utf8";
            USERNAME = "root";
            PASSWORD = "";
            DRIVER_CLASS = "com.mysql.cj.jdbc.Driver";
            
            try {
                Class.forName(DRIVER_CLASS);
            } catch (ClassNotFoundException ex) {
                System.err.println("MySQL驱动加载失败: " + ex.getMessage());
            }
        }
    }
    
    /**
     * 获取数据库连接
     * @return 数据库连接对象
     * @throws SQLException 数据库连接异常
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
    
    /**
     * 关闭数据库连接
     * @param connection 数据库连接对象
     */
    public static void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                System.err.println("关闭数据库连接失败: " + e.getMessage());
            }
        }
    }
    
    /**
     * 测试数据库连接
     * @return 连接是否成功
     */
    public static boolean testConnection() {
        try (Connection connection = getConnection()) {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            System.err.println("数据库连接测试失败: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * 获取数据库配置信息（用于调试）
     * @return 配置信息字符串
     */
    public static String getConfigInfo() {
        return String.format("数据库配置 - URL: %s, 用户名: %s, 驱动: %s", 
                URL, USERNAME, DRIVER_CLASS);
    }
}
