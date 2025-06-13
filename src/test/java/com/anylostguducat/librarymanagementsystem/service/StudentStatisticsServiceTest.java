package com.anylostguducat.librarymanagementsystem.service;

import com.anylostguducat.librarymanagementsystem.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 学生统计数据服务测试类
 */
@DisplayName("学生统计数据服务测试")
public class StudentStatisticsServiceTest {
    
    private StatisticsService statisticsService;
    
    @BeforeEach
    void setUp() {
        statisticsService = new StatisticsService();
    }
    
    @Test
    @DisplayName("测试学生获取自己的统计数据")
    void testStudentGetOwnStatistics() {
        // 模拟学生用户ID
        Long studentId = 1L;
        
        // 学生获取自己的统计数据
        StatisticsService.ServiceResult<StatisticsService.StudentStatistics> result = 
            statisticsService.getStudentStatistics(studentId, studentId, User.Role.STUDENT);
        
        assertTrue(result.isSuccess(), "学生应该能够获取自己的统计数据");
        assertNotNull(result.getData(), "统计数据不应为空");
        
        StatisticsService.StudentStatistics statistics = result.getData();
        assertTrue(statistics.getCurrentBorrows() >= 0, "当前借阅数应该大于等于0");
        assertTrue(statistics.getBorrowHistory() >= 0, "借阅历史数应该大于等于0");
        assertTrue(statistics.getReservations() >= 0, "预约数应该大于等于0");
        assertTrue(statistics.getOverdueBooks() >= 0, "逾期图书数应该大于等于0");
        assertNotNull(statistics.getRecentActivities(), "最近活动记录不应为空");
    }
    
    @Test
    @DisplayName("测试学生无法获取其他学生的统计数据")
    void testStudentCannotGetOtherStudentStatistics() {
        // 模拟两个不同的学生用户ID
        Long studentId1 = 1L;
        Long studentId2 = 2L;
        
        // 学生1尝试获取学生2的统计数据
        StatisticsService.ServiceResult<StatisticsService.StudentStatistics> result = 
            statisticsService.getStudentStatistics(studentId2, studentId1, User.Role.STUDENT);
        
        assertFalse(result.isSuccess(), "学生不应该能够获取其他学生的统计数据");
        assertNull(result.getData(), "应该返回空数据");
        assertTrue(result.getMessage().contains("权限不足"), "错误消息应该包含权限不足信息");
    }
    
    @Test
    @DisplayName("测试管理员获取学生统计数据")
    void testAdminGetStudentStatistics() {
        // 模拟学生和管理员用户ID
        Long studentId = 1L;
        Long adminId = 100L;
        
        // 管理员获取学生的统计数据
        StatisticsService.ServiceResult<StatisticsService.StudentStatistics> result = 
            statisticsService.getStudentStatistics(studentId, adminId, User.Role.ADMIN);
        
        assertTrue(result.isSuccess(), "管理员应该能够获取学生的统计数据");
        assertNotNull(result.getData(), "统计数据不应为空");
        
        StatisticsService.StudentStatistics statistics = result.getData();
        assertTrue(statistics.getCurrentBorrows() >= 0, "当前借阅数应该大于等于0");
        assertTrue(statistics.getBorrowHistory() >= 0, "借阅历史数应该大于等于0");
        assertTrue(statistics.getReservations() >= 0, "预约数应该大于等于0");
        assertTrue(statistics.getOverdueBooks() >= 0, "逾期图书数应该大于等于0");
        assertNotNull(statistics.getRecentActivities(), "最近活动记录不应为空");
    }
    
    @Test
    @DisplayName("测试超级管理员获取学生统计数据")
    void testSuperAdminGetStudentStatistics() {
        // 模拟学生和超级管理员用户ID
        Long studentId = 1L;
        Long superAdminId = 200L;
        
        // 超级管理员获取学生的统计数据
        StatisticsService.ServiceResult<StatisticsService.StudentStatistics> result = 
            statisticsService.getStudentStatistics(studentId, superAdminId, User.Role.SUPER_ADMIN);
        
        assertTrue(result.isSuccess(), "超级管理员应该能够获取学生的统计数据");
        assertNotNull(result.getData(), "统计数据不应为空");
        
        StatisticsService.StudentStatistics statistics = result.getData();
        assertTrue(statistics.getCurrentBorrows() >= 0, "当前借阅数应该大于等于0");
        assertTrue(statistics.getBorrowHistory() >= 0, "借阅历史数应该大于等于0");
        assertTrue(statistics.getReservations() >= 0, "预约数应该大于等于0");
        assertTrue(statistics.getOverdueBooks() >= 0, "逾期图书数应该大于等于0");
        assertNotNull(statistics.getRecentActivities(), "最近活动记录不应为空");
    }
    
    @Test
    @DisplayName("测试学生统计数据结构完整性")
    void testStudentStatisticsStructure() {
        // 模拟学生用户ID
        Long studentId = 1L;
        
        // 获取学生统计数据
        StatisticsService.ServiceResult<StatisticsService.StudentStatistics> result = 
            statisticsService.getStudentStatistics(studentId, studentId, User.Role.STUDENT);
        
        if (result.isSuccess()) {
            StatisticsService.StudentStatistics statistics = result.getData();
            
            // 验证所有字段都已正确设置
            assertNotNull(statistics, "统计数据对象不应为空");
            
            // 验证数值字段
            assertTrue(statistics.getCurrentBorrows() >= 0, "当前借阅数应该是非负数");
            assertTrue(statistics.getBorrowHistory() >= 0, "借阅历史数应该是非负数");
            assertTrue(statistics.getReservations() >= 0, "预约数应该是非负数");
            assertTrue(statistics.getOverdueBooks() >= 0, "逾期图书数应该是非负数");
            
            // 验证列表字段
            assertNotNull(statistics.getRecentActivities(), "最近活动记录列表不应为空");
            assertTrue(statistics.getRecentActivities().size() <= 10, "最近活动记录数量不应超过10条");
            
            // 如果有活动记录，验证记录的完整性
            if (!statistics.getRecentActivities().isEmpty()) {
                statistics.getRecentActivities().forEach(activity -> {
                    assertNotNull(activity, "活动记录不应为空");
                    assertNotNull(activity.getUserId(), "活动记录的用户ID不应为空");
                    assertNotNull(activity.getBookId(), "活动记录的图书ID不应为空");
                    assertEquals(studentId, activity.getUserId(), "活动记录应该属于当前学生");
                });
            }
        }
    }
    
    @Test
    @DisplayName("测试统计数据的逻辑一致性")
    void testStatisticsLogicalConsistency() {
        // 模拟学生用户ID
        Long studentId = 1L;
        
        // 获取学生统计数据
        StatisticsService.ServiceResult<StatisticsService.StudentStatistics> result = 
            statisticsService.getStudentStatistics(studentId, studentId, User.Role.STUDENT);
        
        if (result.isSuccess()) {
            StatisticsService.StudentStatistics statistics = result.getData();
            
            // 逻辑验证：逾期图书数不应超过当前借阅数
            assertTrue(statistics.getOverdueBooks() <= statistics.getCurrentBorrows(), 
                      "逾期图书数不应超过当前借阅数");
            
            // 如果有最近活动记录，验证活动记录的时间顺序
            if (statistics.getRecentActivities().size() > 1) {
                for (int i = 0; i < statistics.getRecentActivities().size() - 1; i++) {
                    var current = statistics.getRecentActivities().get(i);
                    var next = statistics.getRecentActivities().get(i + 1);
                    
                    // 获取活动时间进行比较（最新的应该在前面）
                    var currentTime = getActivityTime(current);
                    var nextTime = getActivityTime(next);
                    
                    if (currentTime != null && nextTime != null) {
                        assertTrue(currentTime.isAfter(nextTime) || currentTime.isEqual(nextTime), 
                                  "最近活动记录应该按时间倒序排列");
                    }
                }
            }
        }
    }
    
    /**
     * 获取活动记录的时间（优先级：归还时间 > 借阅时间 > 预约时间）
     */
    private java.time.LocalDateTime getActivityTime(com.anylostguducat.librarymanagementsystem.model.BorrowRecord record) {
        if (record.getActualReturnTime() != null) {
            return record.getActualReturnTime();
        } else if (record.getBorrowTime() != null) {
            return record.getBorrowTime();
        } else {
            return record.getReserveTime();
        }
    }
}
