package com.anylostguducat.librarymanagementsystem.service;

import com.anylostguducat.librarymanagementsystem.model.Book;
import com.anylostguducat.librarymanagementsystem.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 数据完整性测试：禁止删除仍在借阅中的图书
 */
@DisplayName("Book 删除数据完整性测试")
public class BookDeletionIntegrityTest {

    private BookService bookService;
    private UserService userService;
    private BorrowRecordService borrowRecordService;

    @BeforeEach
    void setUp() {
        bookService = new BookService();
        userService = new UserService();
        borrowRecordService = new BorrowRecordService();
    }

    private Book createTestBook() {
        Book b = new Book();
        b.setTitle("删除完整性-测试图书");
        b.setAuthor("测试作者");
        b.setCategory("测试分类");
        b.setLocation("TEST-DEL-" + System.currentTimeMillis());
        b.setIsbn("978" + String.valueOf(System.currentTimeMillis()).substring(3, 13));
        b.setPublisher("测试出版社");
        b.setPublishYear(2024);
        b.setPages(123);
        b.setPrice(23.45);
        BookService.ServiceResult<Book> res = bookService.createBook(b, User.Role.ADMIN);
        assertTrue(res.isSuccess(), "创建测试图书应成功: " + res.getMessage());
        assertNotNull(res.getData());
        return res.getData();
    }

    private User createTestStudent() {
        String tail = String.format("%08d", System.currentTimeMillis() % 100_000_000L);
        String phone = "139" + tail; // 保证11位手机号
        String studentId = "SID" + (System.currentTimeMillis() % 1_000_000L);
        UserService.ServiceResult<User> res = userService.register(phone, studentId, "测试学生", "Abc123456");
        assertTrue(res.isSuccess(), "注册测试学生应成功: " + res.getMessage());
        return res.getData();
    }

    @Test
    @DisplayName("无借阅记录时允许删除")
    void deleteBook_success_whenNoBorrow() {
        Book created = createTestBook();
        BookService.ServiceResult<Void> del = bookService.deleteBook(created.getId(), User.Role.ADMIN);
        assertTrue(del.isSuccess(), "无借阅记录时删除应成功: " + del.getMessage());
    }

    @Test
    @DisplayName("存在未归还借阅记录时应阻止删除（当前用于重现Bug，预期先失败）")
    void deleteBook_blocked_whenBorrowed_unreturned() {
        // 1) 创建测试图书与学生
        Book created = createTestBook();
        User student = createTestStudent();

        // 2) 学生预约/借阅（新用户应满足自动批准条件，直接成为借阅状态）
        BorrowRecordService.ServiceResult<?> br =
                borrowRecordService.reserveBook(student.getId(), created.getId(), User.Role.STUDENT);
        assertTrue(br.isSuccess(), "预约/借阅应成功: " + br.getMessage());

        // 3) 尝试删除该书，期望：应被阻止并返回错误
        BookService.ServiceResult<Void> del = bookService.deleteBook(created.getId(), User.Role.ADMIN);
        // 期望修复后：!del.isSuccess() 且包含关键提示
        assertFalse(del.isSuccess(), "存在未归还借阅记录应阻止删除，但当前返回: " + del.getMessage());
        assertTrue(del.getMessage().contains("未归还") || del.getMessage().contains("无法删除"),
                "错误信息应提示未归还/无法删除，实际: " + del.getMessage());
    }
}

