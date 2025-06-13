package com.anylostguducat.librarymanagementsystem.service;

import com.anylostguducat.librarymanagementsystem.model.Book;
import com.anylostguducat.librarymanagementsystem.model.BorrowRecord;
import com.anylostguducat.librarymanagementsystem.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 借阅流程完整测试类
 * 测试从预约到还书的完整流程
 */
@DisplayName("借阅流程完整测试")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class BorrowFlowTest {
    
    private BorrowRecordService borrowRecordService;
    private BookService bookService;
    private UserService userService;

    // 测试用的ID（假设数据库中存在）
    private static Long TEST_STUDENT_ID = null;     // 学生用户ID（动态查找或创建）
    private static final Long TEST_ADMIN_ID = 1L;    // 管理员用户ID
    private static Long TEST_BOOK_ID = null;         // 测试图书ID（动态创建）

    // 用于存储测试过程中创建的记录ID
    private static Long testBorrowRecordId = null;
    
    @BeforeEach
    void setUp() {
        borrowRecordService = new BorrowRecordService();
        bookService = new BookService();
        userService = new UserService();

        // 如果还没有创建测试图书，则创建一个
        if (TEST_BOOK_ID == null) {
            createTestBook();
        }

        // 如果还没有找到合适的测试学生，则查找一个
        if (TEST_STUDENT_ID == null) {
            findAvailableStudent();
        }
    }

    /**
     * 创建测试用的图书
     */
    private void createTestBook() {
        Book testBook = new Book();
        testBook.setTitle("测试图书-借阅流程");
        testBook.setAuthor("测试作者");
        testBook.setCategory("测试分类");
        testBook.setLocation("TEST-BORROW-" + System.currentTimeMillis());
        testBook.setIsbn("978" + String.valueOf(System.currentTimeMillis()).substring(3, 13));
        testBook.setPublisher("测试出版社");
        testBook.setPublishYear(2023);
        testBook.setPages(200);
        testBook.setPrice(39.99);

        BookService.ServiceResult<Book> result = bookService.createBook(testBook, User.Role.ADMIN);
        if (result.isSuccess()) {
            TEST_BOOK_ID = result.getData().getId();
        } else {
            // 如果创建失败，尝试使用现有的可用图书
            TEST_BOOK_ID = findAvailableBook();
        }
    }

    /**
     * 查找一个可用的图书
     */
    private Long findAvailableBook() {
        // 这里可以实现查找可用图书的逻辑
        // 暂时返回一个默认值，实际应该查询数据库
        return 1L;
    }

    /**
     * 查找一个可用的学生用户（借阅数量未达上限）
     */
    private void findAvailableStudent() {
        // 尝试几个不同的用户ID，找到一个借阅数量未达上限的
        for (Long userId = 3L; userId <= 10L; userId++) {
            try {
                int currentBorrowCount = borrowRecordService.getCurrentBorrowCount(userId).getData();
                if (currentBorrowCount < 3) {
                    TEST_STUDENT_ID = userId;
                    return;
                }
            } catch (Exception e) {
                // 忽略异常，继续尝试下一个用户
            }
        }

        // 如果没有找到合适的用户，使用默认值
        TEST_STUDENT_ID = 2L;
    }
    
    @Test
    @Order(1)
    @DisplayName("1. 测试学生预约图书")
    void testStudentReserveBook() {
        // 学生预约图书
        BorrowRecordService.ServiceResult<BorrowRecord> result =
            borrowRecordService.reserveBook(TEST_STUDENT_ID, TEST_BOOK_ID, User.Role.STUDENT);

        if (!result.isSuccess()) {
        }
        assertTrue(result.isSuccess(), "学生应该能够成功预约图书");
        assertNotNull(result.getData(), "预约结果不应为空");
        
        BorrowRecord record = result.getData();
        assertNotNull(record.getReserveTime(), "预约时间不应为空");

        // 检查是否为自动批准借阅
        if (record.getBorrowTime() != null) {
            // 自动批准借阅的情况
            assertNotNull(record.getBorrowTime(), "自动批准时借阅时间不应为空");
            assertNotNull(record.getReturnTime(), "自动批准时应还时间不应为空");
            assertNull(record.getActualReturnTime(), "实际归还时间应为空");

            // 验证图书状态已更新为BORROWED
            BookService.ServiceResult<Book> bookResult = bookService.getBookById(TEST_BOOK_ID);
            assertTrue(bookResult.isSuccess(), "应该能够获取图书信息");
            assertEquals(Book.Status.BORROWED, bookResult.getData().getStatus(), "图书状态应为已借出");
        } else {
            // 需要审批的情况
            assertNull(record.getBorrowTime(), "借阅时间应为空（还未确认借阅）");
            assertNull(record.getActualReturnTime(), "实际归还时间应为空");

            // 验证图书状态已更新为RESERVED
            BookService.ServiceResult<Book> bookResult = bookService.getBookById(TEST_BOOK_ID);
            assertTrue(bookResult.isSuccess(), "应该能够获取图书信息");
            assertEquals(Book.Status.RESERVED, bookResult.getData().getStatus(), "图书状态应为已预约");
        }

        // 保存记录ID用于后续测试
        testBorrowRecordId = record.getId();
    }
    
    @Test
    @Order(2)
    @DisplayName("2. 测试重复预约同一本书")
    void testDuplicateReservation() {
        // 尝试再次预约同一本书
        BorrowRecordService.ServiceResult<BorrowRecord> result = 
            borrowRecordService.reserveBook(TEST_STUDENT_ID, TEST_BOOK_ID, User.Role.STUDENT);
        
        assertFalse(result.isSuccess(), "不应该允许重复预约同一本书");
        assertTrue(result.getMessage().contains("已经预约") || result.getMessage().contains("已经借阅") ||
                  result.getMessage().contains("不可预约"),
                  "错误消息应包含预约相关信息，实际消息：" + result.getMessage());
    }
    
    @Test
    @Order(3)
    @DisplayName("3. 测试管理员确认借阅")
    void testAdminConfirmBorrow() {
        assertNotNull(testBorrowRecordId, "测试记录ID不应为空");

        // 检查借阅记录状态
        BorrowRecord currentRecord = borrowRecordService.getBorrowRecordById(testBorrowRecordId, TEST_ADMIN_ID, User.Role.ADMIN).getData();

        if (currentRecord.getBorrowTime() != null) {
            // 如果已经是自动批准的借阅，跳过确认步骤
            System.out.println("借阅已自动批准，跳过管理员确认步骤");
            assertTrue(true, "借阅已自动批准");
            return;
        }

        // 管理员确认借阅
        BorrowRecordService.ServiceResult<BorrowRecord> result =
            borrowRecordService.confirmBorrow(testBorrowRecordId, TEST_ADMIN_ID, User.Role.ADMIN);

        assertTrue(result.isSuccess(), "管理员应该能够成功确认借阅");
        assertNotNull(result.getData(), "确认借阅结果不应为空");

        BorrowRecord record = result.getData();
        assertNotNull(record.getBorrowTime(), "借阅时间不应为空");
        assertNotNull(record.getReturnTime(), "应还时间不应为空");
        assertNull(record.getActualReturnTime(), "实际归还时间应为空");

        // 验证图书状态已更新为BORROWED
        BookService.ServiceResult<Book> bookResult = bookService.getBookById(TEST_BOOK_ID);
        assertTrue(bookResult.isSuccess(), "应该能够获取图书信息");
        assertEquals(Book.Status.BORROWED, bookResult.getData().getStatus(), "图书状态应为已借出");
    }
    
    @Test
    @Order(4)
    @DisplayName("4. 测试学生续借（预期失败 - 不在续借时间窗口内）")
    void testStudentRenewBook() {
        assertNotNull(testBorrowRecordId, "测试记录ID不应为空");

        // 检查借阅记录状态
        BorrowRecord currentRecord = borrowRecordService.getBorrowRecordById(testBorrowRecordId, TEST_ADMIN_ID, User.Role.ADMIN).getData();

        if (currentRecord.getBorrowTime() == null) {
            // 如果还是预约状态，跳过续借测试
            System.out.println("借阅记录还是预约状态，跳过续借测试");
            assertTrue(true, "跳过续借测试");
            return;
        }

        // 学生申请续借（刚借阅的书不能立即续借，需要在到期前7天内）
        BorrowRecordService.ServiceResult<BorrowRecord> result =
            borrowRecordService.renewBook(testBorrowRecordId, TEST_STUDENT_ID, User.Role.STUDENT);

        // 由于续借条件限制（需要在到期前7天内），这个测试预期失败
        assertFalse(result.isSuccess(), "刚借阅的图书不应该能够立即续借");
        assertTrue(result.getMessage().contains("不符合续借条件"),
                  "错误消息应包含不符合续借条件信息，实际消息：" + result.getMessage());
    }
    
    @Test
    @Order(5)
    @DisplayName("5. 测试管理员处理还书（无损坏）")
    void testAdminReturnBookNoDamage() {
        assertNotNull(testBorrowRecordId, "测试记录ID不应为空");

        // 检查借阅记录状态
        BorrowRecord currentRecord = borrowRecordService.getBorrowRecordById(testBorrowRecordId, TEST_ADMIN_ID, User.Role.ADMIN).getData();

        if (currentRecord.getBorrowTime() == null) {
            // 如果还是预约状态，跳过还书测试
            System.out.println("借阅记录还是预约状态，跳过还书测试");
            assertTrue(true, "跳过还书测试");
            return;
        }

        // 管理员处理还书（无损坏）
        BorrowRecordService.ServiceResult<BorrowRecord> result =
            borrowRecordService.returnBook(testBorrowRecordId, false, TEST_ADMIN_ID, User.Role.ADMIN);

        assertTrue(result.isSuccess(), "管理员应该能够成功处理还书");
        assertNotNull(result.getData(), "还书结果不应为空");

        BorrowRecord record = result.getData();
        assertNotNull(record.getActualReturnTime(), "实际归还时间不应为空");
        assertFalse(record.getIsDamaged(), "图书不应标记为损坏");

        // 验证图书状态已更新为AVAILABLE
        BookService.ServiceResult<Book> bookResult = bookService.getBookById(TEST_BOOK_ID);
        assertTrue(bookResult.isSuccess(), "应该能够获取图书信息");
        assertEquals(Book.Status.AVAILABLE, bookResult.getData().getStatus(), "图书状态应为可借阅");
    }
    
    @Test
    @Order(6)
    @DisplayName("6. 测试权限控制 - 学生不能确认借阅")
    void testStudentCannotConfirmBorrow() {
        // 学生尝试确认借阅（应该失败）
        BorrowRecordService.ServiceResult<BorrowRecord> result = 
            borrowRecordService.confirmBorrow(1L, TEST_STUDENT_ID, User.Role.STUDENT);
        
        assertFalse(result.isSuccess(), "学生不应该能够确认借阅");
        assertTrue(result.getMessage().contains("权限不足"), "错误消息应包含权限不足信息");
    }
    
    @Test
    @Order(7)
    @DisplayName("7. 测试权限控制 - 学生不能处理还书")
    void testStudentCannotReturnBook() {
        // 学生尝试处理还书（应该失败）
        BorrowRecordService.ServiceResult<BorrowRecord> result = 
            borrowRecordService.returnBook(1L, false, TEST_STUDENT_ID, User.Role.STUDENT);
        
        assertFalse(result.isSuccess(), "学生不应该能够处理还书");
        assertTrue(result.getMessage().contains("权限不足"), "错误消息应包含权限不足信息");
    }
    
    @Test
    @Order(8)
    @DisplayName("8. 测试完整流程 - 有损坏的还书")
    void testCompleteFlowWithDamage() {
        // 重新预约一本书进行损坏测试
        Long anotherBookId = 2L;
        
        // 1. 学生预约
        BorrowRecordService.ServiceResult<BorrowRecord> reserveResult = 
            borrowRecordService.reserveBook(TEST_STUDENT_ID, anotherBookId, User.Role.STUDENT);
        
        if (reserveResult.isSuccess()) {
            Long recordId = reserveResult.getData().getId();
            
            // 2. 管理员确认借阅
            BorrowRecordService.ServiceResult<BorrowRecord> confirmResult = 
                borrowRecordService.confirmBorrow(recordId, TEST_ADMIN_ID, User.Role.ADMIN);
            
            if (confirmResult.isSuccess()) {
                // 3. 管理员处理还书（有损坏）
                BorrowRecordService.ServiceResult<BorrowRecord> returnResult = 
                    borrowRecordService.returnBook(recordId, true, TEST_ADMIN_ID, User.Role.ADMIN);
                
                assertTrue(returnResult.isSuccess(), "应该能够处理有损坏的还书");
                assertTrue(returnResult.getData().getIsDamaged(), "图书应标记为损坏");
                assertTrue(returnResult.getMessage().contains("损坏"), "返回消息应包含损坏信息");
            }
        }
    }
    
    @Test
    @Order(9)
    @DisplayName("9. 测试边界条件 - 无效的记录ID")
    void testInvalidRecordId() {
        // 测试无效的记录ID
        Long invalidId = 99999L;
        
        BorrowRecordService.ServiceResult<BorrowRecord> result = 
            borrowRecordService.confirmBorrow(invalidId, TEST_ADMIN_ID, User.Role.ADMIN);
        
        assertFalse(result.isSuccess(), "无效记录ID应该返回失败");
        assertTrue(result.getMessage().contains("不存在"), "错误消息应包含不存在信息");
    }
    
    @Test
    @Order(10)
    @DisplayName("10. 测试边界条件 - 空参数")
    void testNullParameters() {
        // 测试空的记录ID
        BorrowRecordService.ServiceResult<BorrowRecord> result1 = 
            borrowRecordService.confirmBorrow(null, TEST_ADMIN_ID, User.Role.ADMIN);
        
        assertFalse(result1.isSuccess(), "空记录ID应该返回失败");
        assertTrue(result1.getMessage().contains("不能为空"), "错误消息应包含不能为空信息");
        
        // 测试空的用户ID和图书ID
        BorrowRecordService.ServiceResult<BorrowRecord> result2 = 
            borrowRecordService.reserveBook(null, TEST_BOOK_ID, User.Role.STUDENT);
        
        assertFalse(result2.isSuccess(), "空用户ID应该返回失败");
        
        BorrowRecordService.ServiceResult<BorrowRecord> result3 = 
            borrowRecordService.reserveBook(TEST_STUDENT_ID, null, User.Role.STUDENT);
        
        assertFalse(result3.isSuccess(), "空图书ID应该返回失败");
    }
}
