package com.anylostguducat.librarymanagementsystem.service;

import com.anylostguducat.librarymanagementsystem.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 统计数据服务测试类
 */
@DisplayName("统计数据服务测试")
public class StatisticsServiceTest {
    
    private StatisticsService statisticsService;
    
    @BeforeEach
    void setUp() {
        statisticsService = new StatisticsService();
    }
    
    @Test
    @DisplayName("测试管理员获取系统统计数据")
    void testGetSystemStatisticsAsAdmin() {
        // 管理员角色获取统计数据
        StatisticsService.ServiceResult<StatisticsService.SystemStatistics> result = 
            statisticsService.getSystemStatistics(User.Role.ADMIN);
        
        assertTrue(result.isSuccess(), "管理员应该能够获取统计数据");
        assertNotNull(result.getData(), "统计数据不应为空");
        
        StatisticsService.SystemStatistics statistics = result.getData();
        assertTrue(statistics.getTotalUsers() >= 0, "用户总数应该大于等于0");
        assertTrue(statistics.getTotalBooks() >= 0, "图书总数应该大于等于0");
        assertTrue(statistics.getCurrentBorrows() >= 0, "当前借阅数应该大于等于0");
        assertTrue(statistics.getOverdueBooks() >= 0, "逾期图书数应该大于等于0");
        assertNotNull(statistics.getRecentUsers(), "最新用户列表不应为空");
        assertNotNull(statistics.getRecentBorrows(), "最新借阅记录列表不应为空");
    }
    
    @Test
    @DisplayName("测试超级管理员获取系统统计数据")
    void testGetSystemStatisticsAsSuperAdmin() {
        // 超级管理员角色获取统计数据
        StatisticsService.ServiceResult<StatisticsService.SystemStatistics> result = 
            statisticsService.getSystemStatistics(User.Role.SUPER_ADMIN);
        
        assertTrue(result.isSuccess(), "超级管理员应该能够获取统计数据");
        assertNotNull(result.getData(), "统计数据不应为空");
    }
    
    @Test
    @DisplayName("测试学生用户无权限获取统计数据")
    void testGetSystemStatisticsAsStudent() {
        // 学生角色尝试获取统计数据
        StatisticsService.ServiceResult<StatisticsService.SystemStatistics> result = 
            statisticsService.getSystemStatistics(User.Role.STUDENT);
        
        assertFalse(result.isSuccess(), "学生用户不应该能够获取统计数据");
        assertNull(result.getData(), "返回的数据应为空");
        assertTrue(result.getMessage().contains("权限不足"), "错误消息应包含权限不足信息");
    }
    
    @Test
    @DisplayName("测试获取用户总数")
    void testGetTotalUsers() {
        // 管理员获取用户总数
        StatisticsService.ServiceResult<Long> result = 
            statisticsService.getTotalUsers(User.Role.ADMIN);
        
        assertTrue(result.isSuccess(), "应该能够获取用户总数");
        assertNotNull(result.getData(), "用户总数不应为空");
        assertTrue(result.getData() >= 0, "用户总数应该大于等于0");
    }
    
    @Test
    @DisplayName("测试学生用户无权限获取用户总数")
    void testGetTotalUsersAsStudent() {
        // 学生角色尝试获取用户总数
        StatisticsService.ServiceResult<Long> result = 
            statisticsService.getTotalUsers(User.Role.STUDENT);
        
        assertFalse(result.isSuccess(), "学生用户不应该能够获取用户总数");
        assertTrue(result.getMessage().contains("权限不足"), "错误消息应包含权限不足信息");
    }
    
    @Test
    @DisplayName("测试获取图书总数")
    void testGetTotalBooks() {
        // 管理员获取图书总数
        StatisticsService.ServiceResult<Long> result = 
            statisticsService.getTotalBooks(User.Role.ADMIN);
        
        assertTrue(result.isSuccess(), "应该能够获取图书总数");
        assertNotNull(result.getData(), "图书总数不应为空");
        assertTrue(result.getData() >= 0, "图书总数应该大于等于0");
    }
    
    @Test
    @DisplayName("测试获取当前借阅数")
    void testGetCurrentBorrows() {
        // 管理员获取当前借阅数
        StatisticsService.ServiceResult<Long> result = 
            statisticsService.getCurrentBorrows(User.Role.ADMIN);
        
        assertTrue(result.isSuccess(), "应该能够获取当前借阅数");
        assertNotNull(result.getData(), "当前借阅数不应为空");
        assertTrue(result.getData() >= 0, "当前借阅数应该大于等于0");
    }
    
    @Test
    @DisplayName("测试获取逾期图书数")
    void testGetOverdueBooks() {
        // 管理员获取逾期图书数
        StatisticsService.ServiceResult<Long> result = 
            statisticsService.getOverdueBooks(User.Role.ADMIN);
        
        assertTrue(result.isSuccess(), "应该能够获取逾期图书数");
        assertNotNull(result.getData(), "逾期图书数不应为空");
        assertTrue(result.getData() >= 0, "逾期图书数应该大于等于0");
    }
    
    @Test
    @DisplayName("测试获取最新注册用户")
    void testGetRecentUsers() {
        // 管理员获取最新注册用户
        StatisticsService.ServiceResult<java.util.List<User>> result = 
            statisticsService.getRecentUsers(5, User.Role.ADMIN);
        
        assertTrue(result.isSuccess(), "应该能够获取最新注册用户");
        assertNotNull(result.getData(), "最新注册用户列表不应为空");
        assertTrue(result.getData().size() <= 5, "返回的用户数量不应超过限制");
    }
    
    @Test
    @DisplayName("测试获取最新借阅记录")
    void testGetRecentBorrows() {
        // 管理员获取最新借阅记录
        StatisticsService.ServiceResult<java.util.List<com.anylostguducat.librarymanagementsystem.model.BorrowRecord>> result = 
            statisticsService.getRecentBorrows(5, User.Role.ADMIN);
        
        assertTrue(result.isSuccess(), "应该能够获取最新借阅记录");
        assertNotNull(result.getData(), "最新借阅记录列表不应为空");
        assertTrue(result.getData().size() <= 5, "返回的借阅记录数量不应超过限制");
    }
    
    @Test
    @DisplayName("测试ServiceResult成功创建")
    void testServiceResultSuccess() {
        String testData = "测试数据";
        String testMessage = "测试消息";
        
        StatisticsService.ServiceResult<String> result = 
            StatisticsService.ServiceResult.success(testData, testMessage);
        
        assertTrue(result.isSuccess(), "结果应该是成功的");
        assertEquals(testData, result.getData(), "数据应该匹配");
        assertEquals(testMessage, result.getMessage(), "消息应该匹配");
    }
    
    @Test
    @DisplayName("测试ServiceResult错误创建")
    void testServiceResultError() {
        String testMessage = "错误消息";
        
        StatisticsService.ServiceResult<String> result = 
            StatisticsService.ServiceResult.error(testMessage);
        
        assertFalse(result.isSuccess(), "结果应该是失败的");
        assertNull(result.getData(), "数据应该为空");
        assertEquals(testMessage, result.getMessage(), "错误消息应该匹配");
    }
    
    @Test
    @DisplayName("测试SystemStatistics构造函数")
    void testSystemStatisticsConstructor() {
        long totalUsers = 100L;
        long totalBooks = 500L;
        long currentBorrows = 50L;
        long overdueBooks = 5L;
        java.util.List<User> recentUsers = new java.util.ArrayList<>();
        java.util.List<com.anylostguducat.librarymanagementsystem.model.BorrowRecord> recentBorrows = new java.util.ArrayList<>();
        
        StatisticsService.SystemStatistics statistics = new StatisticsService.SystemStatistics(
            totalUsers, totalBooks, currentBorrows, overdueBooks, recentUsers, recentBorrows
        );
        
        assertEquals(totalUsers, statistics.getTotalUsers(), "用户总数应该匹配");
        assertEquals(totalBooks, statistics.getTotalBooks(), "图书总数应该匹配");
        assertEquals(currentBorrows, statistics.getCurrentBorrows(), "当前借阅数应该匹配");
        assertEquals(overdueBooks, statistics.getOverdueBooks(), "逾期图书数应该匹配");
        assertEquals(recentUsers, statistics.getRecentUsers(), "最新用户列表应该匹配");
        assertEquals(recentBorrows, statistics.getRecentBorrows(), "最新借阅记录列表应该匹配");
    }
}
