package com.anylostguducat.librarymanagementsystem.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * 数据库初始化工具类
 * 用于在应用启动时初始化MySQL数据库
 */
public class DatabaseInitializer {
    
    /**
     * 初始化数据库
     * 执行MySQL数据库初始化脚本
     */
    public static void initializeDatabase() {
        try (Connection connection = DatabaseUtil.getConnection()) {
            // 检查数据库连接
            if (connection == null) {
                System.err.println("数据库连接失败，跳过初始化");
                return;
            }
            
            // 执行初始化脚本
            executeInitScript(connection);
            System.out.println("数据库初始化完成");
            
        } catch (SQLException e) {
            System.err.println("数据库初始化失败: " + e.getMessage());
        }
    }
    
    /**
     * 执行初始化脚本
     */
    private static void executeInitScript(Connection connection) throws SQLException {
        String scriptPath = "/database/init.sql";
        
        try (InputStream inputStream = DatabaseInitializer.class.getResourceAsStream(scriptPath);
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, "UTF-8"));
             Statement statement = connection.createStatement()) {
            
            if (inputStream == null) {
                System.err.println("找不到初始化脚本: " + scriptPath);
                return;
            }
            
            StringBuilder sqlBuilder = new StringBuilder();
            String line;
            
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                
                // 跳过注释和空行
                if (line.isEmpty() || line.startsWith("--")) {
                    continue;
                }
                
                sqlBuilder.append(line).append(" ");
                
                // 如果行以分号结尾，执行SQL语句
                if (line.endsWith(";")) {
                    String sql = sqlBuilder.toString().trim();
                    if (!sql.isEmpty()) {
                        try {
                            statement.execute(sql);
                            System.out.println("执行SQL: " + sql.substring(0, Math.min(50, sql.length())) + "...");
                        } catch (SQLException e) {
                            System.err.println("SQL执行失败: " + sql);
                            System.err.println("错误信息: " + e.getMessage());
                        }
                    }
                    sqlBuilder.setLength(0);
                }
            }
            
        } catch (IOException e) {
            System.err.println("读取初始化脚本失败: " + e.getMessage());
        }
    }
    
    /**
     * 检查数据库是否已初始化
     */
    public static boolean isDatabaseInitialized() {
        try (Connection connection = DatabaseUtil.getConnection();
             Statement statement = connection.createStatement()) {
            
            // 检查user表是否存在且有数据
            statement.executeQuery("SELECT COUNT(*) FROM user");
            return true;
            
        } catch (SQLException e) {
            return false;
        }
    }
}
