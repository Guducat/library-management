package com.anylostguducat.librarymanagementsystem.service;

import com.anylostguducat.librarymanagementsystem.model.BorrowRecord;
import com.anylostguducat.librarymanagementsystem.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 管理员借阅管理功能测试类
 */
@DisplayName("管理员借阅管理功能测试")
public class BorrowManagementServiceTest {
    
    private BorrowRecordService borrowRecordService;
    private UserService userService;
    
    @BeforeEach
    void setUp() {
        borrowRecordService = new BorrowRecordService();
        userService = new UserService();
    }
    
    @Test
    @DisplayName("测试管理员获取借阅记录详情")
    void testAdminGetBorrowRecordDetail() {
        // 模拟管理员用户ID和借阅记录ID
        Long adminId = 100L;
        Long recordId = 1L;
        
        // 管理员获取借阅记录详情
        BorrowRecordService.ServiceResult<BorrowRecord> result = 
            borrowRecordService.getBorrowRecordById(recordId, adminId, User.Role.ADMIN);
        
        // 验证结果（如果记录存在）
        if (result.isSuccess()) {
            assertNotNull(result.getData(), "借阅记录详情不应为空");
            assertEquals(recordId, result.getData().getId(), "记录ID应该匹配");
            assertNotNull(result.getData().getUser(), "用户信息不应为空");
            assertNotNull(result.getData().getBook(), "图书信息不应为空");
        } else {
            // 如果记录不存在，应该返回相应的错误信息
            assertTrue(result.getMessage().contains("不存在") || result.getMessage().contains("未找到"), 
                      "错误信息应该说明记录不存在");
        }
    }
    
    @Test
    @DisplayName("测试学生无法获取借阅记录详情")
    void testStudentCannotGetBorrowRecordDetail() {
        // 模拟学生用户ID和借阅记录ID
        Long studentId = 1L;
        Long recordId = 1L;
        
        // 学生尝试获取借阅记录详情
        BorrowRecordService.ServiceResult<BorrowRecord> result = 
            borrowRecordService.getBorrowRecordById(recordId, studentId, User.Role.STUDENT);
        
        assertFalse(result.isSuccess(), "学生不应该能够获取借阅记录详情");
        assertNull(result.getData(), "应该返回空数据");
        assertTrue(result.getMessage().contains("权限不足"), "错误消息应该包含权限不足信息");
    }
    
    @Test
    @DisplayName("测试超级管理员获取借阅记录详情")
    void testSuperAdminGetBorrowRecordDetail() {
        // 模拟超级管理员用户ID和借阅记录ID
        Long superAdminId = 200L;
        Long recordId = 1L;
        
        // 超级管理员获取借阅记录详情
        BorrowRecordService.ServiceResult<BorrowRecord> result = 
            borrowRecordService.getBorrowRecordById(recordId, superAdminId, User.Role.SUPER_ADMIN);
        
        // 验证结果（如果记录存在）
        if (result.isSuccess()) {
            assertNotNull(result.getData(), "借阅记录详情不应为空");
            assertEquals(recordId, result.getData().getId(), "记录ID应该匹配");
        } else {
            // 如果记录不存在，应该返回相应的错误信息
            assertTrue(result.getMessage().contains("不存在") || result.getMessage().contains("未找到"), 
                      "错误信息应该说明记录不存在");
        }
    }
    
    @Test
    @DisplayName("测试通过学号搜索用户")
    void testSearchUserByStudentId() {
        // 测试通过学号搜索用户
        String studentId = "2021001";
        
        UserService.ServiceResult<User> result = userService.getUserByStudentId(studentId);
        
        // 验证结果
        if (result.isSuccess()) {
            assertNotNull(result.getData(), "用户信息不应为空");
            assertEquals(studentId, result.getData().getStudentId(), "学号应该匹配");
            assertNotNull(result.getData().getName(), "用户姓名不应为空");
            assertNotNull(result.getData().getPhone(), "用户手机号不应为空");
        } else {
            // 如果用户不存在，应该返回相应的错误信息
            assertTrue(result.getMessage().contains("不存在") || result.getMessage().contains("未找到"), 
                      "错误信息应该说明用户不存在");
        }
    }
    
    @Test
    @DisplayName("测试搜索不存在的学号")
    void testSearchNonExistentStudentId() {
        // 测试搜索不存在的学号
        String nonExistentStudentId = "9999999";
        
        UserService.ServiceResult<User> result = userService.getUserByStudentId(nonExistentStudentId);
        
        assertFalse(result.isSuccess(), "搜索不存在的学号应该失败");
        assertNull(result.getData(), "应该返回空数据");
        assertTrue(result.getMessage().contains("不存在") || result.getMessage().contains("未找到"), 
                  "错误信息应该说明用户不存在");
    }
    
    @Test
    @DisplayName("测试空学号搜索")
    void testSearchEmptyStudentId() {
        // 测试空学号搜索
        UserService.ServiceResult<User> result1 = userService.getUserByStudentId("");
        UserService.ServiceResult<User> result2 = userService.getUserByStudentId(null);
        UserService.ServiceResult<User> result3 = userService.getUserByStudentId("   ");
        
        assertFalse(result1.isSuccess(), "空学号搜索应该失败");
        assertFalse(result2.isSuccess(), "null学号搜索应该失败");
        assertFalse(result3.isSuccess(), "空白学号搜索应该失败");
        
        assertTrue(result1.getMessage().contains("不能为空"), "错误信息应该说明学号不能为空");
        assertTrue(result2.getMessage().contains("不能为空"), "错误信息应该说明学号不能为空");
        assertTrue(result3.getMessage().contains("不能为空"), "错误信息应该说明学号不能为空");
    }
    
    @Test
    @DisplayName("测试管理员获取所有当前借阅记录")
    void testAdminGetAllCurrentBorrows() {
        // 模拟管理员用户ID
        Long adminId = 100L;
        
        // 管理员获取所有当前借阅记录
        BorrowRecordService.ServiceResult<java.util.List<BorrowRecord>> result = 
            borrowRecordService.getAllCurrentBorrows(adminId, User.Role.ADMIN);
        
        assertTrue(result.isSuccess(), "管理员应该能够获取所有当前借阅记录");
        assertNotNull(result.getData(), "借阅记录列表不应为空");
        
        // 验证返回的记录都是当前借阅状态
        for (BorrowRecord record : result.getData()) {
            assertNotNull(record.getBorrowTime(), "当前借阅记录应该有借阅时间");
            assertNull(record.getActualReturnTime(), "当前借阅记录不应该有归还时间");
        }
    }
    
    @Test
    @DisplayName("测试管理员获取所有借阅历史记录")
    void testAdminGetAllBorrowHistory() {
        // 模拟管理员用户ID
        Long adminId = 100L;
        
        // 管理员获取所有借阅历史记录
        BorrowRecordService.ServiceResult<java.util.List<BorrowRecord>> result = 
            borrowRecordService.getAllBorrowHistory(adminId, User.Role.ADMIN);
        
        assertTrue(result.isSuccess(), "管理员应该能够获取所有借阅历史记录");
        assertNotNull(result.getData(), "借阅历史记录列表不应为空");
        
        // 验证返回的记录都是已归还状态
        for (BorrowRecord record : result.getData()) {
            assertNotNull(record.getActualReturnTime(), "借阅历史记录应该有归还时间");
        }
    }
    
    @Test
    @DisplayName("测试管理员获取所有预约记录")
    void testAdminGetAllReservations() {
        // 模拟管理员用户ID
        Long adminId = 100L;
        
        // 管理员获取所有预约记录
        BorrowRecordService.ServiceResult<java.util.List<BorrowRecord>> result = 
            borrowRecordService.getAllReservations(adminId, User.Role.ADMIN);
        
        assertTrue(result.isSuccess(), "管理员应该能够获取所有预约记录");
        assertNotNull(result.getData(), "预约记录列表不应为空");
        
        // 验证返回的记录都是预约状态
        for (BorrowRecord record : result.getData()) {
            assertNotNull(record.getReserveTime(), "预约记录应该有预约时间");
            assertNull(record.getBorrowTime(), "预约记录不应该有借阅时间");
        }
    }
    
    @Test
    @DisplayName("测试学生无法获取所有借阅记录")
    void testStudentCannotGetAllBorrowRecords() {
        // 模拟学生用户ID
        Long studentId = 1L;
        
        // 学生尝试获取所有当前借阅记录
        BorrowRecordService.ServiceResult<java.util.List<BorrowRecord>> result1 = 
            borrowRecordService.getAllCurrentBorrows(studentId, User.Role.STUDENT);
        
        // 学生尝试获取所有借阅历史记录
        BorrowRecordService.ServiceResult<java.util.List<BorrowRecord>> result2 = 
            borrowRecordService.getAllBorrowHistory(studentId, User.Role.STUDENT);
        
        // 学生尝试获取所有预约记录
        BorrowRecordService.ServiceResult<java.util.List<BorrowRecord>> result3 = 
            borrowRecordService.getAllReservations(studentId, User.Role.STUDENT);
        
        assertFalse(result1.isSuccess(), "学生不应该能够获取所有当前借阅记录");
        assertFalse(result2.isSuccess(), "学生不应该能够获取所有借阅历史记录");
        assertFalse(result3.isSuccess(), "学生不应该能够获取所有预约记录");
        
        assertTrue(result1.getMessage().contains("权限不足"), "错误消息应该包含权限不足信息");
        assertTrue(result2.getMessage().contains("权限不足"), "错误消息应该包含权限不足信息");
        assertTrue(result3.getMessage().contains("权限不足"), "错误消息应该包含权限不足信息");
    }
    
    @Test
    @DisplayName("测试借阅记录详情的完整性")
    void testBorrowRecordDetailCompleteness() {
        // 模拟管理员用户ID和借阅记录ID
        Long adminId = 100L;
        Long recordId = 1L;
        
        // 获取借阅记录详情
        BorrowRecordService.ServiceResult<BorrowRecord> result = 
            borrowRecordService.getBorrowRecordById(recordId, adminId, User.Role.ADMIN);
        
        if (result.isSuccess()) {
            BorrowRecord record = result.getData();
            
            // 验证基本字段
            assertNotNull(record.getId(), "记录ID不应为空");
            assertNotNull(record.getUserId(), "用户ID不应为空");
            assertNotNull(record.getBookId(), "图书ID不应为空");
            
            // 验证关联对象
            assertNotNull(record.getUser(), "用户对象不应为空");
            assertNotNull(record.getBook(), "图书对象不应为空");
            
            // 验证用户信息完整性
            assertNotNull(record.getUser().getName(), "用户姓名不应为空");
            assertNotNull(record.getUser().getStudentId(), "用户学号不应为空");
            assertNotNull(record.getUser().getPhone(), "用户手机号不应为空");
            
            // 验证图书信息完整性
            assertNotNull(record.getBook().getTitle(), "图书标题不应为空");
            assertNotNull(record.getBook().getAuthor(), "图书作者不应为空");
            assertNotNull(record.getBook().getIsbn(), "图书ISBN不应为空");
        }
    }
}
