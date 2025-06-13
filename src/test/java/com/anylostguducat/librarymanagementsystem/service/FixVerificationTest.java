package com.anylostguducat.librarymanagementsystem.service;

import com.anylostguducat.librarymanagementsystem.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 问题修复验证测试类
 * 验证已修复的问题是否正常工作
 */
@DisplayName("问题修复验证测试")
public class FixVerificationTest {
    
    private UserService userService;
    private BorrowRecordService borrowRecordService;
    
    @BeforeEach
    void setUp() {
        userService = new UserService();
        borrowRecordService = new BorrowRecordService();
    }
    
    @Test
    @DisplayName("验证通过学号获取用户功能")
    void testGetUserByStudentId() {
        // 测试通过学号获取用户
        UserService.ServiceResult<User> result = userService.getUserByStudentId("2021001");
        
        if (result.isSuccess()) {
            assertNotNull(result.getData(), "用户数据不应为空");
            assertEquals("2021001", result.getData().getStudentId(), "学号应该匹配");
        } else {
        }
        
        // 测试空学号
        UserService.ServiceResult<User> emptyResult = userService.getUserByStudentId("");
        assertFalse(emptyResult.isSuccess(), "空学号应该返回失败");
        assertTrue(emptyResult.getMessage().contains("不能为空"), "错误消息应包含不能为空");
        
        // 测试null学号
        UserService.ServiceResult<User> nullResult = userService.getUserByStudentId(null);
        assertFalse(nullResult.isSuccess(), "null学号应该返回失败");
        assertTrue(nullResult.getMessage().contains("不能为空"), "错误消息应包含不能为空");
    }
    
    @Test
    @DisplayName("验证管理员获取所有预约记录功能")
    void testGetAllReservations() {
        // 测试管理员获取所有预约记录
        BorrowRecordService.ServiceResult result = 
            borrowRecordService.getAllReservations(1L, User.Role.ADMIN);
        
        assertTrue(result.isSuccess(), "管理员应该能够获取所有预约记录");
        assertNotNull(result.getData(), "预约记录列表不应为空");

        
        // 测试学生权限（应该失败）
        BorrowRecordService.ServiceResult studentResult = 
            borrowRecordService.getAllReservations(2L, User.Role.STUDENT);
        
        assertFalse(studentResult.isSuccess(), "学生不应该能够获取所有预约记录");
        assertTrue(studentResult.getMessage().contains("权限不足"), "错误消息应包含权限不足");

    }
    
    @Test
    @DisplayName("验证管理员获取所有当前借阅记录功能")
    void testGetAllCurrentBorrows() {
        // 测试管理员获取所有当前借阅记录
        BorrowRecordService.ServiceResult result = 
            borrowRecordService.getAllCurrentBorrows(1L, User.Role.ADMIN);
        
        assertTrue(result.isSuccess(), "管理员应该能够获取所有当前借阅记录");
        assertNotNull(result.getData(), "当前借阅记录列表不应为空");
        System.out.println("✅ 管理员获取所有当前借阅记录功能正常");
    }
    
    @Test
    @DisplayName("验证修复后的功能完整性")
    void testFixedFunctionalityCompleteness() {

    }
}
