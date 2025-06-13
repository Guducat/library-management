package com.anylostguducat.librarymanagementsystem.service;


import com.anylostguducat.librarymanagementsystem.model.Book;
import com.anylostguducat.librarymanagementsystem.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 书籍损毁状态管理功能测试
 */
public class BookDamageStatusTest {
    
    private BookService bookService;
    
    @BeforeEach
    void setUp() {
        bookService = new BookService();
    }
    
    @Test
    @DisplayName("测试书籍损毁状态枚举")
    void testBookDamageStatusEnum() {
        // 测试DAMAGED状态是否正确添加到枚举中
        Book.Status[] statuses = Book.Status.values();
        boolean hasDamagedStatus = false;
        
        for (Book.Status status : statuses) {
            if (status == Book.Status.DAMAGED) {
                hasDamagedStatus = true;
                break;
            }
        }
        
        assertTrue(hasDamagedStatus, "Book.Status枚举应该包含DAMAGED状态");
    }
    
    @Test
    @DisplayName("测试书籍isDamaged方法")
    void testBookIsDamagedMethod() {
        Book book = new Book();
        
        // 测试默认状态不是损毁
        assertFalse(book.isDamaged(), "新创建的书籍不应该是损毁状态");
        
        // 测试设置为损毁状态
        book.setStatus(Book.Status.DAMAGED);
        assertTrue(book.isDamaged(), "设置为DAMAGED状态的书籍应该返回true");
        
        // 测试其他状态不是损毁
        book.setStatus(Book.Status.AVAILABLE);
        assertFalse(book.isDamaged(), "AVAILABLE状态的书籍不应该是损毁状态");
        
        book.setStatus(Book.Status.BORROWED);
        assertFalse(book.isDamaged(), "BORROWED状态的书籍不应该是损毁状态");
        
        book.setStatus(Book.Status.RESERVED);
        assertFalse(book.isDamaged(), "RESERVED状态的书籍不应该是损毁状态");
    }
    
    @Test
    @DisplayName("测试创建损毁状态的书籍")
    void testCreateDamagedBook() {
        Book book = new Book();
        book.setTitle("测试损毁书籍");
        book.setAuthor("测试作者");
        book.setCategory("测试分类");
        book.setLocation("TEST-DAMAGE-001");
        book.setStatus(Book.Status.DAMAGED);
        
        BookService.ServiceResult<Book> result = bookService.createBook(book, User.Role.ADMIN);
        
        if (result.isSuccess()) {
            Book createdBook = result.getData();
            assertEquals(Book.Status.DAMAGED, createdBook.getStatus(), "创建的书籍应该保持DAMAGED状态");
            assertTrue(createdBook.isDamaged(), "创建的书籍应该是损毁状态");
        } else {
            System.out.println("创建书籍失败: " + result.getMessage());
        }
    }
    
    @Test
    @DisplayName("测试更新书籍状态为损毁")
    void testUpdateBookStatusToDamaged() {
        // 首先创建一个可借阅的书籍
        Book book = new Book();
        book.setTitle("测试更新损毁状态书籍");
        book.setAuthor("测试作者");
        book.setCategory("测试分类");
        book.setLocation("TEST-UPDATE-DAMAGE-001");
        book.setStatus(Book.Status.AVAILABLE);
        
        BookService.ServiceResult<Book> createResult = bookService.createBook(book, User.Role.ADMIN);
        
        if (createResult.isSuccess()) {
            Book createdBook = createResult.getData();
            Long bookId = createdBook.getId();
            
            // 更新状态为损毁
            BookService.ServiceResult<Void> updateResult = bookService.updateBookStatus(bookId, Book.Status.DAMAGED, User.Role.ADMIN);
            
            if (updateResult.isSuccess()) {
                // 验证状态是否更新成功
                BookService.ServiceResult<Book> getResult = bookService.getBookById(bookId);
                if (getResult.isSuccess()) {
                    Book updatedBook = getResult.getData();
                    assertEquals(Book.Status.DAMAGED, updatedBook.getStatus(), "书籍状态应该更新为DAMAGED");
                    assertTrue(updatedBook.isDamaged(), "更新后的书籍应该是损毁状态");
                }
            } else {
                System.out.println("更新书籍状态失败: " + updateResult.getMessage());
            }
        } else {
            System.out.println("创建书籍失败: " + createResult.getMessage());
        }
    }
    
    @Test
    @DisplayName("测试权限控制 - 只有管理员可以设置损毁状态")
    void testPermissionControlForDamageStatus() {
        Book book = new Book();
        book.setTitle("测试权限控制书籍");
        book.setAuthor("测试作者");
        book.setCategory("测试分类");
        book.setLocation("TEST-PERMISSION-001");
        book.setStatus(Book.Status.AVAILABLE);
        
        BookService.ServiceResult<Book> createResult = bookService.createBook(book, User.Role.ADMIN);
        
        if (createResult.isSuccess()) {
            Book createdBook = createResult.getData();
            Long bookId = createdBook.getId();
            
            // 测试学生用户无法更新状态为损毁
            BookService.ServiceResult<Void> studentUpdateResult = bookService.updateBookStatus(bookId, Book.Status.DAMAGED, User.Role.STUDENT);
            assertFalse(studentUpdateResult.isSuccess(), "学生用户不应该能够设置书籍为损毁状态");
            assertTrue(studentUpdateResult.getMessage().contains("权限不足"), "应该返回权限不足的错误信息");
            
            // 测试管理员可以更新状态为损毁
            BookService.ServiceResult<Void> adminUpdateResult = bookService.updateBookStatus(bookId, Book.Status.DAMAGED, User.Role.ADMIN);
            if (!adminUpdateResult.isSuccess()) {
                System.out.println("管理员更新状态失败: " + adminUpdateResult.getMessage());
            }
        }
    }
    
    @Test
    @DisplayName("测试损毁书籍恢复为可借阅状态")
    void testRestoreDamagedBookToAvailable() {
        Book book = new Book();
        book.setTitle("测试恢复损毁书籍");
        book.setAuthor("测试作者");
        book.setCategory("测试分类");
        book.setLocation("TEST-RESTORE-001");
        book.setStatus(Book.Status.DAMAGED);
        
        BookService.ServiceResult<Book> createResult = bookService.createBook(book, User.Role.ADMIN);
        
        if (createResult.isSuccess()) {
            Book createdBook = createResult.getData();
            Long bookId = createdBook.getId();
            
            // 恢复为可借阅状态
            BookService.ServiceResult<Void> restoreResult = bookService.updateBookStatus(bookId, Book.Status.AVAILABLE, User.Role.ADMIN);
            
            if (restoreResult.isSuccess()) {
                // 验证状态是否恢复成功
                BookService.ServiceResult<Book> getResult = bookService.getBookById(bookId);
                if (getResult.isSuccess()) {
                    Book restoredBook = getResult.getData();
                    assertEquals(Book.Status.AVAILABLE, restoredBook.getStatus(), "书籍状态应该恢复为AVAILABLE");
                    assertFalse(restoredBook.isDamaged(), "恢复后的书籍不应该是损毁状态");
                    assertTrue(restoredBook.isAvailable(), "恢复后的书籍应该是可借阅状态");
                }
            } else {
                System.out.println("恢复书籍状态失败: " + restoreResult.getMessage());
            }
        }
    }
}
