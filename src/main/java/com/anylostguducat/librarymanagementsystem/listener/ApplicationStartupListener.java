package com.anylostguducat.librarymanagementsystem.listener;

import com.anylostguducat.librarymanagementsystem.util.DatabaseInitializer;
import com.anylostguducat.librarymanagementsystem.util.DatabaseUtil;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

/**
 * 应用启动监听器
 * 在应用启动时执行初始化操作
 */
public class ApplicationStartupListener implements ServletContextListener {
    
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        System.out.println("========================================");
        System.out.println("图书管理系统启动中...");
        System.out.println("========================================");
        
        // 测试数据库连接
        if (DatabaseUtil.testConnection()) {
            System.out.println("✅ 数据库连接成功");
            System.out.println(DatabaseUtil.getConfigInfo());
            
            // 初始化数据库
            if (!DatabaseInitializer.isDatabaseInitialized()) {
                System.out.println("开始初始化数据库...");
                DatabaseInitializer.initializeDatabase();
            } else {
                System.out.println("数据库已初始化，跳过初始化步骤");
            }
        } else {
            System.err.println("❌ 数据库连接失败");
        }
        
        System.out.println("========================================");
        System.out.println("图书管理系统启动完成！");
        System.out.println("访问地址: http://localhost:8080/library-system/");
        System.out.println("测试页面: http://localhost:8080/library-system/test.jsp");
        System.out.println("登录页面: http://localhost:8080/library-system/auth/login");
        System.out.println("========================================");
    }
    
    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        System.out.println("图书管理系统正在关闭...");
    }
}
