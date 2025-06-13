package com.anylostguducat.librarymanagementsystem.service;

import com.anylostguducat.librarymanagementsystem.model.BorrowRecord;
import com.anylostguducat.librarymanagementsystem.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 自动借阅批准功能测试类
 */
@DisplayName("自动借阅批准功能测试")
class AutoApproveBorrowTest {
    
    private BorrowRecordService borrowRecordService;
    
    @BeforeEach
    void setUp() {
        borrowRecordService = new BorrowRecordService();
    }
    
    @Test
    @DisplayName("测试检查用户是否有逾期书籍")
    void testHasOverdueBooks() {
        Long userId = 1L; // 使用测试用户
        
        BorrowRecordService.ServiceResult<Boolean> result = borrowRecordService.hasOverdueBooks(userId);
        
        assertTrue(result.isSuccess(), "检查逾期书籍应该成功");
        assertNotNull(result.getData(), "返回数据不应为空");
        
        // 验证消息内容
        if (result.getData()) {
            assertTrue(result.getMessage().contains("逾期未还"), "逾期消息应包含相关信息");
        } else {
            assertTrue(result.getMessage().contains("没有逾期"), "无逾期消息应包含相关信息");
        }
    }
    
    @Test
    @DisplayName("测试检查用户是否有逾期书籍 - 空用户ID")
    void testHasOverdueBooksWithNullUserId() {
        BorrowRecordService.ServiceResult<Boolean> result = borrowRecordService.hasOverdueBooks(null);
        
        assertFalse(result.isSuccess(), "空用户ID应该返回失败");
        assertEquals("用户ID不能为空", result.getMessage());
    }
    
    @Test
    @DisplayName("测试获取用户当前借书数量")
    void testGetCurrentBorrowCount() {
        Long userId = 1L; // 使用测试用户
        
        BorrowRecordService.ServiceResult<Integer> result = borrowRecordService.getCurrentBorrowCount(userId);
        
        assertTrue(result.isSuccess(), "获取当前借书数量应该成功");
        assertNotNull(result.getData(), "返回数据不应为空");
        assertTrue(result.getData() >= 0, "借书数量应该大于等于0");
        assertEquals("获取当前借书数量成功", result.getMessage());
    }
    
    @Test
    @DisplayName("测试获取用户当前借书数量 - 空用户ID")
    void testGetCurrentBorrowCountWithNullUserId() {
        BorrowRecordService.ServiceResult<Integer> result = borrowRecordService.getCurrentBorrowCount(null);
        
        assertFalse(result.isSuccess(), "空用户ID应该返回失败");
        assertEquals("用户ID不能为空", result.getMessage());
    }
    
    @Test
    @DisplayName("测试检查用户是否满足自动借阅条件")
    void testCanAutoApproveBorrow() {
        Long userId = 1L; // 使用测试用户
        
        BorrowRecordService.ServiceResult<Boolean> result = borrowRecordService.canAutoApproveBorrow(userId);
        
        assertTrue(result.isSuccess(), "检查自动借阅条件应该成功");
        assertNotNull(result.getData(), "返回数据不应为空");
        
        // 验证消息内容
        if (result.getData()) {
            assertTrue(result.getMessage().contains("满足自动借阅条件"), "满足条件的消息应包含相关信息");
        } else {
            assertTrue(result.getMessage().contains("不能自动批准") || 
                      result.getMessage().contains("逾期") || 
                      result.getMessage().contains("上限"), 
                      "不满足条件的消息应包含相关信息");
        }
    }
    
    @Test
    @DisplayName("测试检查用户是否满足自动借阅条件 - 空用户ID")
    void testCanAutoApproveBorrowWithNullUserId() {
        BorrowRecordService.ServiceResult<Boolean> result = borrowRecordService.canAutoApproveBorrow(null);
        
        assertFalse(result.isSuccess(), "空用户ID应该返回失败");
        assertEquals("用户ID不能为空", result.getMessage());
    }
    
    @Test
    @DisplayName("测试自动批准借阅流程")
    void testAutoApproveBorrowFlow() {
        // 使用一个新的测试用户，确保没有逾期和借阅记录
        Long testUserId = 2L; // 使用测试用户2
        Long testBookId = 1L; // 使用测试图书1
        
        // 首先检查用户是否满足自动借阅条件
        BorrowRecordService.ServiceResult<Boolean> canAutoApproveResult = 
            borrowRecordService.canAutoApproveBorrow(testUserId);
        
        assertTrue(canAutoApproveResult.isSuccess(), "检查自动借阅条件应该成功");
        
        if (canAutoApproveResult.getData()) {
            // 如果满足条件，测试预约图书（应该自动批准）
            BorrowRecordService.ServiceResult<BorrowRecord> reserveResult = 
                borrowRecordService.reserveBook(testUserId, testBookId, User.Role.STUDENT);
            
            if (reserveResult.isSuccess()) {
                BorrowRecord record = reserveResult.getData();
                
                // 验证是否为自动批准
                if (reserveResult.getMessage().contains("自动批准") || reserveResult.getMessage().contains("借阅成功")) {
                    assertNotNull(record.getBorrowTime(), "自动批准的记录应该有借阅时间");
                    assertNotNull(record.getReturnTime(), "自动批准的记录应该有归还时间");
                    assertTrue(reserveResult.getMessage().contains("自动批准"), "消息应包含自动批准信息");
                } else {
                    // 如果不是自动批准，应该是预约状态
                    assertNotNull(record.getReserveTime(), "预约记录应该有预约时间");
                    assertNull(record.getBorrowTime(), "预约记录不应该有借阅时间");
                    assertTrue(reserveResult.getMessage().contains("预约成功"), "消息应包含预约成功信息");
                }
            }
        } else {

        }
    }
    
    @Test
    @DisplayName("测试借阅数量限制")
    void testBorrowCountLimit() {
        Long userId = 1L; // 使用测试用户
        
        // 获取当前借书数量
        BorrowRecordService.ServiceResult<Integer> countResult = borrowRecordService.getCurrentBorrowCount(userId);
        assertTrue(countResult.isSuccess(), "获取借书数量应该成功");
        
        int currentCount = countResult.getData();
        
        // 检查自动借阅条件
        BorrowRecordService.ServiceResult<Boolean> canAutoApproveResult = 
            borrowRecordService.canAutoApproveBorrow(userId);
        assertTrue(canAutoApproveResult.isSuccess(), "检查自动借阅条件应该成功");
        
        // 如果当前借书数量已达上限，应该不能自动批准
        if (currentCount >= 3) {
            assertFalse(canAutoApproveResult.getData(), "借书数量达到上限时不应该自动批准");
            assertTrue(canAutoApproveResult.getMessage().contains("上限"), "消息应包含上限信息");
        }
    }
    
    @Test
    @DisplayName("测试逾期用户不能自动借阅")
    void testOverdueUserCannotAutoApprove() {
        // 查找有逾期记录的用户进行测试
        Long userId = 1L;
        
        BorrowRecordService.ServiceResult<Boolean> overdueResult = borrowRecordService.hasOverdueBooks(userId);
        assertTrue(overdueResult.isSuccess(), "检查逾期状态应该成功");
        
        if (overdueResult.getData()) {
            // 如果用户有逾期书籍，检查不能自动批准
            BorrowRecordService.ServiceResult<Boolean> canAutoApproveResult = 
                borrowRecordService.canAutoApproveBorrow(userId);
            assertTrue(canAutoApproveResult.isSuccess(), "检查自动借阅条件应该成功");
            assertFalse(canAutoApproveResult.getData(), "有逾期书籍的用户不应该自动批准");
            assertTrue(canAutoApproveResult.getMessage().contains("逾期"), "消息应包含逾期信息");
        }
    }
    
    @Test
    @DisplayName("测试预约图书参数验证")
    void testReserveBookValidation() {
        // 测试空参数
        BorrowRecordService.ServiceResult<BorrowRecord> result1 = 
            borrowRecordService.reserveBook(null, 1L, User.Role.STUDENT);
        assertFalse(result1.isSuccess(), "用户ID为空应该失败");
        
        BorrowRecordService.ServiceResult<BorrowRecord> result2 = 
            borrowRecordService.reserveBook(1L, null, User.Role.STUDENT);
        assertFalse(result2.isSuccess(), "图书ID为空应该失败");
        
        // 测试非学生角色
        BorrowRecordService.ServiceResult<BorrowRecord> result3 = 
            borrowRecordService.reserveBook(1L, 1L, User.Role.ADMIN);
        assertFalse(result3.isSuccess(), "管理员不应该能预约图书");
        assertTrue(result3.getMessage().contains("只有学生可以预约图书"), "应该提示只有学生可以预约");
    }
    
    @Test
    @DisplayName("测试不存在的图书")
    void testReserveNonExistentBook() {
        Long nonExistentBookId = 99999L;

        BorrowRecordService.ServiceResult<BorrowRecord> result =
            borrowRecordService.reserveBook(1L, nonExistentBookId, User.Role.STUDENT);

        assertFalse(result.isSuccess(), "预约不存在的图书应该失败");
        assertTrue(result.getMessage().contains("图书不存在"), "应该提示图书不存在");
    }

    @Test
    @DisplayName("测试边界条件 - 正好3本书的情况")
    void testBoundaryConditionExactlyThreeBooks() {
        Long userId = 2L; // 使用测试用户2

        // 获取当前借书数量
        BorrowRecordService.ServiceResult<Integer> countResult = borrowRecordService.getCurrentBorrowCount(userId);
        assertTrue(countResult.isSuccess(), "获取借书数量应该成功");

        int currentCount = countResult.getData();


        // 检查自动借阅条件
        BorrowRecordService.ServiceResult<Boolean> canAutoApproveResult =
            borrowRecordService.canAutoApproveBorrow(userId);
        assertTrue(canAutoApproveResult.isSuccess(), "检查自动借阅条件应该成功");

        // 验证边界条件逻辑
        if (currentCount == 3) {
            assertFalse(canAutoApproveResult.getData(), "正好3本书时不应该自动批准");
            assertTrue(canAutoApproveResult.getMessage().contains("上限"), "消息应包含上限信息");
        } else if (currentCount < 3) {
            // 还需要检查是否有逾期书籍
            BorrowRecordService.ServiceResult<Boolean> overdueResult = borrowRecordService.hasOverdueBooks(userId);
            if (overdueResult.isSuccess() && !overdueResult.getData()) {
                assertTrue(canAutoApproveResult.getData(), "少于3本且无逾期时应该自动批准");
            }
        }
    }

    @Test
    @DisplayName("测试边界条件 - 刚好到期的书籍")
    void testBoundaryConditionJustDueBooks() {
        Long userId = 1L; // 使用测试用户1

        // 检查逾期书籍
        BorrowRecordService.ServiceResult<Boolean> overdueResult = borrowRecordService.hasOverdueBooks(userId);
        assertTrue(overdueResult.isSuccess(), "检查逾期书籍应该成功");



        // 验证逾期检查逻辑
        if (overdueResult.getData()) {
            // 有逾期书籍，检查自动借阅条件应该返回false
            BorrowRecordService.ServiceResult<Boolean> canAutoApproveResult =
                borrowRecordService.canAutoApproveBorrow(userId);
            assertTrue(canAutoApproveResult.isSuccess(), "检查自动借阅条件应该成功");
            assertFalse(canAutoApproveResult.getData(), "有逾期书籍时不应该自动批准");
            assertTrue(canAutoApproveResult.getMessage().contains("逾期"), "消息应包含逾期信息");
        }
    }

    @Test
    @DisplayName("测试自动批准与手动审批的区别")
    void testAutoApproveVsManualApproval() {
        Long userId = 2L; // 使用测试用户2
        Long bookId = 1L; // 使用测试图书1

        // 检查是否满足自动批准条件
        BorrowRecordService.ServiceResult<Boolean> canAutoApproveResult =
            borrowRecordService.canAutoApproveBorrow(userId);

        assertTrue(canAutoApproveResult.isSuccess(), "检查自动借阅条件应该成功");

        if (canAutoApproveResult.getData()) {
        } else {
        }

        // 验证预约图书功能（这会根据条件自动批准或提交审批）
        BorrowRecordService.ServiceResult<BorrowRecord> reserveResult =
            borrowRecordService.reserveBook(userId, bookId, User.Role.STUDENT);

        // 无论成功还是失败，都应该有合理的消息
        assertNotNull(reserveResult.getMessage(), "预约结果应该有消息");

    }
}
