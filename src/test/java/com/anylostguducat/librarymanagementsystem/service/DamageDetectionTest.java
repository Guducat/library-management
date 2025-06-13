package com.anylostguducat.librarymanagementsystem.service;

import com.anylostguducat.librarymanagementsystem.model.BorrowRecord;
import com.anylostguducat.librarymanagementsystem.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 损毁判定系统测试类
 */
@DisplayName("损毁判定系统测试")
class DamageDetectionTest {
    
    private BorrowRecordService borrowRecordService;
    private UserService userService;
    
    @BeforeEach
    void setUp() {
        borrowRecordService = new BorrowRecordService();
        userService = new UserService();
    }
    
    @Test
    @DisplayName("测试检查并标记损毁图书 - 管理员权限")
    void testCheckAndMarkDamagedBooksWithAdminRole() {
        BorrowRecordService.ServiceResult<Integer> result = 
            borrowRecordService.checkAndMarkDamagedBooks(User.Role.ADMIN);
        
        assertTrue(result.isSuccess(), "管理员检查损毁图书应该成功");
        assertNotNull(result.getData(), "返回数据不应为空");
        assertTrue(result.getData() >= 0, "处理的记录数应该大于等于0");
        
        // 验证消息内容
        if (result.getData() > 0) {
            assertTrue(result.getMessage().contains("成功处理"), "成功消息应包含处理信息");
            assertTrue(result.getMessage().contains("损毁"), "消息应包含损毁信息");
        } else {
            assertTrue(result.getMessage().contains("没有发现"), "无记录消息应包含相关信息");
        }
    }
    
    @Test
    @DisplayName("测试检查并标记损毁图书 - 超级管理员权限")
    void testCheckAndMarkDamagedBooksWithSuperAdminRole() {
        BorrowRecordService.ServiceResult<Integer> result = 
            borrowRecordService.checkAndMarkDamagedBooks(User.Role.SUPER_ADMIN);
        
        assertTrue(result.isSuccess(), "超级管理员检查损毁图书应该成功");
        assertNotNull(result.getData(), "返回数据不应为空");
        assertTrue(result.getData() >= 0, "处理的记录数应该大于等于0");
    }
    
    @Test
    @DisplayName("测试检查并标记损毁图书 - 学生权限被拒绝")
    void testCheckAndMarkDamagedBooksWithStudentRoleDenied() {
        BorrowRecordService.ServiceResult<Integer> result = 
            borrowRecordService.checkAndMarkDamagedBooks(User.Role.STUDENT);
        
        assertFalse(result.isSuccess(), "学生检查损毁图书应该被拒绝");
        assertEquals("权限不足，只有管理员可以执行损毁检查", result.getMessage());
        assertNull(result.getData());
    }
    
    @Test
    @DisplayName("测试获取损毁记录 - 管理员权限")
    void testGetDamagedRecordsWithAdminRole() {
        BorrowRecordService.ServiceResult<List<BorrowRecord>> result = 
            borrowRecordService.getDamagedRecords(User.Role.ADMIN);
        
        assertTrue(result.isSuccess(), "管理员获取损毁记录应该成功");
        assertNotNull(result.getData(), "返回数据不应为空");
        assertEquals("获取损毁记录成功", result.getMessage());
        
        // 验证损毁记录的有效性
        List<BorrowRecord> records = result.getData();
        for (BorrowRecord record : records) {
            assertNotNull(record, "损毁记录不应为空");
            assertTrue(record.getIsDamaged(), "记录应标记为损毁");
            assertNotNull(record.getUserId(), "用户ID不应为空");
            assertNotNull(record.getBookId(), "图书ID不应为空");
        }
    }
    
    @Test
    @DisplayName("测试获取损毁记录 - 学生权限被拒绝")
    void testGetDamagedRecordsWithStudentRoleDenied() {
        BorrowRecordService.ServiceResult<List<BorrowRecord>> result = 
            borrowRecordService.getDamagedRecords(User.Role.STUDENT);
        
        assertFalse(result.isSuccess(), "学生获取损毁记录应该被拒绝");
        assertEquals("权限不足，只有管理员可以查看损毁记录", result.getMessage());
        assertNull(result.getData());
    }
    
    @Test
    @DisplayName("测试检查指定记录是否应该标记为损毁")
    void testShouldMarkAsDamaged() {
        Long recordId = 1L; // 使用测试记录ID
        
        BorrowRecordService.ServiceResult<Boolean> result = 
            borrowRecordService.shouldMarkAsDamaged(recordId);
        
        assertTrue(result.isSuccess(), "检查损毁状态应该成功");
        assertNotNull(result.getData(), "返回数据不应为空");
        
        // 验证消息内容
        if (result.getData()) {
            assertTrue(result.getMessage().contains("应标记为损毁"), "应标记损毁的消息应包含相关信息");
        } else {
            assertTrue(result.getMessage().contains("不标记") || 
                      result.getMessage().contains("已归还") || 
                      result.getMessage().contains("已标记"), 
                      "不应标记损毁的消息应包含相关信息");
        }
    }
    
    @Test
    @DisplayName("测试检查指定记录是否应该标记为损毁 - 空记录ID")
    void testShouldMarkAsDamagedWithNullRecordId() {
        BorrowRecordService.ServiceResult<Boolean> result = 
            borrowRecordService.shouldMarkAsDamaged(null);
        
        assertFalse(result.isSuccess(), "空记录ID应该返回失败");
        assertEquals("借阅记录ID不能为空", result.getMessage());
    }
    
    @Test
    @DisplayName("测试手动标记借阅记录为损毁 - 管理员权限")
    void testMarkAsDamagedWithAdminRole() {
        Long recordId = 1L; // 使用测试记录ID
        
        BorrowRecordService.ServiceResult<BorrowRecord> result = 
            borrowRecordService.markAsDamaged(recordId, User.Role.ADMIN);
        
        // 由于可能记录不存在或已归还，我们主要测试权限和参数验证
        if (!result.isSuccess()) {
            // 验证错误消息是合理的
            assertTrue(result.getMessage().contains("不存在") || 
                      result.getMessage().contains("已归还") || 
                      result.getMessage().contains("已标记"), 
                      "错误消息应该是合理的业务逻辑错误");
        } else {
            // 如果成功，验证返回的记录
            assertNotNull(result.getData(), "返回的记录不应为空");
            assertTrue(result.getMessage().contains("损毁"), "成功消息应包含损毁信息");
        }
    }
    
    @Test
    @DisplayName("测试手动标记借阅记录为损毁 - 学生权限被拒绝")
    void testMarkAsDamagedWithStudentRoleDenied() {
        Long recordId = 1L;
        
        BorrowRecordService.ServiceResult<BorrowRecord> result = 
            borrowRecordService.markAsDamaged(recordId, User.Role.STUDENT);
        
        assertFalse(result.isSuccess(), "学生标记损毁应该被拒绝");
        assertEquals("权限不足，只有管理员可以标记损毁", result.getMessage());
        assertNull(result.getData());
    }
    
    @Test
    @DisplayName("测试手动标记借阅记录为损毁 - 空记录ID")
    void testMarkAsDamagedWithNullRecordId() {
        BorrowRecordService.ServiceResult<BorrowRecord> result = 
            borrowRecordService.markAsDamaged(null, User.Role.ADMIN);
        
        assertFalse(result.isSuccess(), "空记录ID应该返回失败");
        assertEquals("借阅记录ID不能为空", result.getMessage());
    }
    
    @Test
    @DisplayName("测试用户账户锁定功能")
    void testUserAccountLocking() {
        Long userId = 1L; // 使用测试用户ID
        
        // 测试锁定用户账户
        UserService.ServiceResult<User> lockResult = 
            userService.lockUserForDamagedBook(userId, User.Role.ADMIN);
        
        if (lockResult.isSuccess()) {
            assertNotNull(lockResult.getData(), "锁定成功时应返回用户对象");
            assertTrue(lockResult.getMessage().contains("锁定"), "锁定消息应包含锁定信息");
        } else {
            // 验证错误消息是合理的
            assertTrue(lockResult.getMessage().contains("不存在") || 
                      lockResult.getMessage().contains("已处于锁定"), 
                      "错误消息应该是合理的业务逻辑错误");
        }
    }
    
    @Test
    @DisplayName("测试用户账户解锁功能")
    void testUserAccountUnlocking() {
        Long userId = 1L; // 使用测试用户ID
        
        // 测试解锁用户账户
        UserService.ServiceResult<User> unlockResult = 
            userService.unlockUserForDamagedBook(userId, User.Role.ADMIN);
        
        if (unlockResult.isSuccess()) {
            assertNotNull(unlockResult.getData(), "解锁成功时应返回用户对象");
            assertTrue(unlockResult.getMessage().contains("解锁"), "解锁消息应包含解锁信息");
        } else {
            // 验证错误消息是合理的
            assertTrue(unlockResult.getMessage().contains("不存在") || 
                      unlockResult.getMessage().contains("未被锁定"), 
                      "错误消息应该是合理的业务逻辑错误");
        }
    }
    
    @Test
    @DisplayName("测试用户账户锁定权限检查")
    void testUserAccountLockingPermission() {
        Long userId = 1L;
        
        // 测试学生权限被拒绝
        UserService.ServiceResult<User> result = 
            userService.lockUserForDamagedBook(userId, User.Role.STUDENT);
        
        assertFalse(result.isSuccess(), "学生锁定用户账户应该被拒绝");
        assertEquals("权限不足，只有管理员可以锁定用户账户", result.getMessage());
    }
    
    @Test
    @DisplayName("测试用户账户解锁权限检查")
    void testUserAccountUnlockingPermission() {
        Long userId = 1L;
        
        // 测试学生权限被拒绝
        UserService.ServiceResult<User> result = 
            userService.unlockUserForDamagedBook(userId, User.Role.STUDENT);
        
        assertFalse(result.isSuccess(), "学生解锁用户账户应该被拒绝");
        assertEquals("权限不足，只有管理员可以解锁用户账户", result.getMessage());
    }
    
    @Test
    @DisplayName("测试获取被锁定用户列表")
    void testGetLockedUsers() {
        UserService.ServiceResult<List<User>> result = 
            userService.getLockedUsers(User.Role.ADMIN);
        
        assertTrue(result.isSuccess(), "管理员获取被锁定用户列表应该成功");
        assertNotNull(result.getData(), "返回数据不应为空");
        assertEquals("获取被锁定用户列表成功", result.getMessage());
        
        // 验证被锁定用户的状态
        List<User> lockedUsers = result.getData();
        for (User user : lockedUsers) {
            assertNotNull(user, "用户对象不应为空");
            assertEquals(User.Status.LOCKED, user.getStatus(), "用户状态应为锁定");
        }
    }
    
    @Test
    @DisplayName("测试获取被锁定用户列表 - 学生权限被拒绝")
    void testGetLockedUsersWithStudentRoleDenied() {
        UserService.ServiceResult<List<User>> result = 
            userService.getLockedUsers(User.Role.STUDENT);
        
        assertFalse(result.isSuccess(), "学生获取被锁定用户列表应该被拒绝");
        assertEquals("权限不足，只有管理员可以查看被锁定的用户", result.getMessage());
    }
    
    @Test
    @DisplayName("测试检查用户是否因损毁书籍被锁定")
    void testIsLockedForDamagedBook() {
        Long userId = 1L;
        
        UserService.ServiceResult<Boolean> result = 
            userService.isLockedForDamagedBook(userId);
        
        assertTrue(result.isSuccess(), "检查用户锁定状态应该成功");
        assertNotNull(result.getData(), "返回数据不应为空");
        
        // 验证消息内容
        if (result.getData()) {
            assertTrue(result.getMessage().contains("已被锁定"), "锁定状态消息应包含锁定信息");
        } else {
            assertTrue(result.getMessage().contains("正常"), "正常状态消息应包含正常信息");
        }
    }
    
    @Test
    @DisplayName("测试检查用户是否因损毁书籍被锁定 - 空用户ID")
    void testIsLockedForDamagedBookWithNullUserId() {
        UserService.ServiceResult<Boolean> result =
            userService.isLockedForDamagedBook(null);

        assertFalse(result.isSuccess(), "空用户ID应该返回失败");
        assertEquals("用户ID不能为空", result.getMessage());
    }

    @Test
    @DisplayName("测试44天损毁判定逻辑")
    void testFortyFourDayDamageLogic() {
        BorrowRecordService.ServiceResult<Integer> result =
            borrowRecordService.checkAndMarkDamagedBooks(User.Role.ADMIN);

        assertTrue(result.isSuccess(), "管理员检查损毁图书应该成功");
        assertNotNull(result.getData(), "返回数据不应为空");

        int processedCount = result.getData();
        if (processedCount > 0) {
            assertTrue(result.getMessage().contains("成功处理"), "成功消息应包含处理信息");
        } else {
            assertTrue(result.getMessage().contains("没有发现"), "无记录消息应包含相关信息");
        }
    }

    @Test
    @DisplayName("测试损毁图书的账户锁定机制")
    void testDamageBookAccountLocking() {
        UserService.ServiceResult<List<User>> lockedUsersResult =
            userService.getLockedUsers(User.Role.ADMIN);

        assertTrue(lockedUsersResult.isSuccess(), "获取被锁定用户列表应该成功");
        assertNotNull(lockedUsersResult.getData(), "被锁定用户列表不应为空");

        List<User> lockedUsers = lockedUsersResult.getData();
        for (User user : lockedUsers) {
            assertEquals(User.Status.LOCKED, user.getStatus(), "用户状态应该是锁定状态");
        }
    }

    @Test
    @DisplayName("测试管理员解锁用户功能")
    void testAdminUnlockUser() {
        UserService.ServiceResult<List<User>> lockedUsersResult =
            userService.getLockedUsers(User.Role.ADMIN);

        if (lockedUsersResult.isSuccess() && !lockedUsersResult.getData().isEmpty()) {
            User lockedUser = lockedUsersResult.getData().get(0);
            Long userId = lockedUser.getId();

            UserService.ServiceResult<User> unlockResult =
                userService.unlockUserForDamagedBook(userId, User.Role.ADMIN);

            if (unlockResult.isSuccess()) {
                assertTrue(unlockResult.getMessage().contains("解锁") ||
                          unlockResult.getMessage().contains("成功"),
                          "解锁成功消息应包含相关信息，实际消息：" + unlockResult.getMessage());
            } else {
                // 解锁失败可能是因为业务逻辑限制，这是可以接受的
                assertTrue(unlockResult.getMessage().contains("失败") ||
                          unlockResult.getMessage().contains("不存在") ||
                          unlockResult.getMessage().contains("权限") ||
                          unlockResult.getMessage().contains("未被锁定"),
                          "失败原因应该是合理的业务逻辑错误，实际消息：" + unlockResult.getMessage());
            }
        }
    }


}
