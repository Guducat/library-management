package com.anylostguducat.librarymanagementsystem.service;

import com.anylostguducat.librarymanagementsystem.model.BorrowRecord;
import com.anylostguducat.librarymanagementsystem.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 借阅记录服务测试类
 */
@DisplayName("借阅记录服务测试")
public class BorrowRecordServiceTest {
    
    private BorrowRecordService borrowRecordService;
    
    @BeforeEach
    void setUp() {
        borrowRecordService = new BorrowRecordService();
    }
    
    @Test
    @DisplayName("测试获取当前借阅记录 - 学生权限")
    void testGetCurrentBorrowsAsStudent() {
        // 学生查看自己的借阅记录
        Long userId = 1L;
        BorrowRecordService.ServiceResult<List<BorrowRecord>> result = 
            borrowRecordService.getCurrentBorrows(userId, userId, User.Role.STUDENT);
        
        assertTrue(result.isSuccess(), "学生查看自己的借阅记录应该成功");
        assertNotNull(result.getData(), "借阅记录列表不应为空");
    }
    
    @Test
    @DisplayName("测试获取当前借阅记录 - 权限不足")
    void testGetCurrentBorrowsPermissionDenied() {
        // 学生尝试查看其他用户的借阅记录
        Long userId = 1L;
        Long currentUserId = 2L;
        BorrowRecordService.ServiceResult<List<BorrowRecord>> result = 
            borrowRecordService.getCurrentBorrows(userId, currentUserId, User.Role.STUDENT);
        
        assertFalse(result.isSuccess(), "学生查看其他用户的借阅记录应该失败");
        assertTrue(result.getMessage().contains("权限不足"), "应该提示权限不足");
    }
    
    @Test
    @DisplayName("测试获取当前借阅记录 - 管理员权限")
    void testGetCurrentBorrowsAsAdmin() {
        // 管理员查看任意用户的借阅记录
        Long userId = 1L;
        Long currentUserId = 2L;
        BorrowRecordService.ServiceResult<List<BorrowRecord>> result = 
            borrowRecordService.getCurrentBorrows(userId, currentUserId, User.Role.ADMIN);
        
        assertTrue(result.isSuccess(), "管理员查看任意用户的借阅记录应该成功");
        assertNotNull(result.getData(), "借阅记录列表不应为空");
    }
    
    @Test
    @DisplayName("测试获取借阅历史 - 学生权限")
    void testGetBorrowHistoryAsStudent() {
        // 学生查看自己的借阅历史
        Long userId = 1L;
        BorrowRecordService.ServiceResult<List<BorrowRecord>> result = 
            borrowRecordService.getBorrowHistory(userId, userId, User.Role.STUDENT);
        
        assertTrue(result.isSuccess(), "学生查看自己的借阅历史应该成功");
        assertNotNull(result.getData(), "借阅历史列表不应为空");
    }
    
    @Test
    @DisplayName("测试获取预约记录 - 学生权限")
    void testGetReservationsAsStudent() {
        // 学生查看自己的预约记录
        Long userId = 1L;
        BorrowRecordService.ServiceResult<List<BorrowRecord>> result = 
            borrowRecordService.getReservations(userId, userId, User.Role.STUDENT);
        
        assertTrue(result.isSuccess(), "学生查看自己的预约记录应该成功");
        assertNotNull(result.getData(), "预约记录列表不应为空");
    }
    
    @Test
    @DisplayName("测试预约图书 - 参数验证")
    void testReserveBookValidation() {
        // 测试空参数
        BorrowRecordService.ServiceResult<BorrowRecord> result1 = 
            borrowRecordService.reserveBook(null, 1L, User.Role.STUDENT);
        assertFalse(result1.isSuccess(), "用户ID为空应该失败");
        
        BorrowRecordService.ServiceResult<BorrowRecord> result2 = 
            borrowRecordService.reserveBook(1L, null, User.Role.STUDENT);
        assertFalse(result2.isSuccess(), "图书ID为空应该失败");
    }
    
    @Test
    @DisplayName("测试预约图书 - 权限检查")
    void testReserveBookPermission() {
        // 管理员尝试预约图书
        BorrowRecordService.ServiceResult<BorrowRecord> result = 
            borrowRecordService.reserveBook(1L, 1L, User.Role.ADMIN);
        
        assertFalse(result.isSuccess(), "管理员预约图书应该失败");
        assertTrue(result.getMessage().contains("只有学生可以预约图书"), "应该提示只有学生可以预约");
    }
    
    @Test
    @DisplayName("测试预约不存在的图书")
    void testReserveNonExistentBook() {
        // 预约不存在的图书
        BorrowRecordService.ServiceResult<BorrowRecord> result = 
            borrowRecordService.reserveBook(1L, 99999L, User.Role.STUDENT);
        
        assertFalse(result.isSuccess(), "预约不存在的图书应该失败");
        assertTrue(result.getMessage().contains("图书不存在"), "应该提示图书不存在");
    }
    
    @Test
    @DisplayName("测试取消预约 - 参数验证")
    void testCancelReservationValidation() {
        // 测试空参数
        BorrowRecordService.ServiceResult<Void> result1 = 
            borrowRecordService.cancelReservation(null, 1L, User.Role.STUDENT);
        assertFalse(result1.isSuccess(), "预约ID为空应该失败");
        
        BorrowRecordService.ServiceResult<Void> result2 = 
            borrowRecordService.cancelReservation(1L, null, User.Role.STUDENT);
        assertFalse(result2.isSuccess(), "用户ID为空应该失败");
    }
    
    @Test
    @DisplayName("测试取消不存在的预约")
    void testCancelNonExistentReservation() {
        // 取消不存在的预约
        BorrowRecordService.ServiceResult<Void> result = 
            borrowRecordService.cancelReservation(99999L, 1L, User.Role.STUDENT);
        
        assertFalse(result.isSuccess(), "取消不存在的预约应该失败");
        assertTrue(result.getMessage().contains("预约记录不存在"), "应该提示预约记录不存在");
    }
    
    @Test
    @DisplayName("测试续借 - 参数验证")
    void testRenewBookValidation() {
        // 测试空参数
        BorrowRecordService.ServiceResult<BorrowRecord> result1 = 
            borrowRecordService.renewBook(null, 1L, User.Role.STUDENT);
        assertFalse(result1.isSuccess(), "借阅ID为空应该失败");
        
        BorrowRecordService.ServiceResult<BorrowRecord> result2 = 
            borrowRecordService.renewBook(1L, null, User.Role.STUDENT);
        assertFalse(result2.isSuccess(), "用户ID为空应该失败");
    }
    
    @Test
    @DisplayName("测试续借不存在的借阅记录")
    void testRenewNonExistentBorrow() {
        // 续借不存在的借阅记录
        BorrowRecordService.ServiceResult<BorrowRecord> result = 
            borrowRecordService.renewBook(99999L, 1L, User.Role.STUDENT);
        
        assertFalse(result.isSuccess(), "续借不存在的借阅记录应该失败");
        assertTrue(result.getMessage().contains("借阅记录不存在"), "应该提示借阅记录不存在");
    }
    
    @Test
    @DisplayName("测试获取逾期记录 - 学生权限")
    void testGetOverdueRecordsAsStudent() {
        // 学生查看自己的逾期记录
        Long userId = 1L;
        BorrowRecordService.ServiceResult<List<BorrowRecord>> result = 
            borrowRecordService.getOverdueRecords(userId, userId, User.Role.STUDENT);
        
        assertTrue(result.isSuccess(), "学生查看自己的逾期记录应该成功");
        assertNotNull(result.getData(), "逾期记录列表不应为空");
    }
    
    @Test
    @DisplayName("测试获取逾期记录 - 权限不足")
    void testGetOverdueRecordsPermissionDenied() {
        // 学生尝试查看其他用户的逾期记录
        Long userId = 1L;
        Long currentUserId = 2L;
        BorrowRecordService.ServiceResult<List<BorrowRecord>> result = 
            borrowRecordService.getOverdueRecords(userId, currentUserId, User.Role.STUDENT);
        
        assertFalse(result.isSuccess(), "学生查看其他用户的逾期记录应该失败");
        assertTrue(result.getMessage().contains("权限不足"), "应该提示权限不足");
    }
    
    @Test
    @DisplayName("测试获取逾期记录 - 管理员权限")
    void testGetOverdueRecordsAsAdmin() {
        // 管理员查看任意用户的逾期记录
        Long userId = 1L;
        Long currentUserId = 2L;
        BorrowRecordService.ServiceResult<List<BorrowRecord>> result = 
            borrowRecordService.getOverdueRecords(userId, currentUserId, User.Role.ADMIN);
        
        assertTrue(result.isSuccess(), "管理员查看任意用户的逾期记录应该成功");
        assertNotNull(result.getData(), "逾期记录列表不应为空");
    }
    
    @Test
    @DisplayName("测试服务结果封装类")
    void testServiceResult() {
        // 测试成功结果
        BorrowRecordService.ServiceResult<String> successResult = 
            BorrowRecordService.ServiceResult.success("test data", "success message");
        
        assertTrue(successResult.isSuccess(), "成功结果应该返回true");
        assertEquals("test data", successResult.getData(), "数据应该匹配");
        assertEquals("success message", successResult.getMessage(), "消息应该匹配");
        
        // 测试失败结果
        BorrowRecordService.ServiceResult<String> errorResult = 
            BorrowRecordService.ServiceResult.error("error message");
        
        assertFalse(errorResult.isSuccess(), "失败结果应该返回false");
        assertNull(errorResult.getData(), "失败时数据应该为空");
        assertEquals("error message", errorResult.getMessage(), "错误消息应该匹配");
    }
    
    @Test
    @DisplayName("测试边界条件")
    void testEdgeCases() {
        // 测试超级管理员权限
        Long userId = 1L;
        Long currentUserId = 2L;
        BorrowRecordService.ServiceResult<List<BorrowRecord>> result = 
            borrowRecordService.getCurrentBorrows(userId, currentUserId, User.Role.SUPER_ADMIN);
        
        assertTrue(result.isSuccess(), "超级管理员查看任意用户的借阅记录应该成功");
        
        // 测试相同用户ID的情况
        BorrowRecordService.ServiceResult<List<BorrowRecord>> result2 = 
            borrowRecordService.getCurrentBorrows(userId, userId, User.Role.STUDENT);
        
        assertTrue(result2.isSuccess(), "用户查看自己的记录应该成功");
    }
}
