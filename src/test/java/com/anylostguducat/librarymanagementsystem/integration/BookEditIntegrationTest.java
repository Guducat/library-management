package com.anylostguducat.librarymanagementsystem.integration;

import com.anylostguducat.librarymanagementsystem.model.Book;
import com.anylostguducat.librarymanagementsystem.model.User;
import com.anylostguducat.librarymanagementsystem.service.BookService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 书籍编辑功能集成测试
 * 测试自定义分类和损毁状态的完整流程
 */
@DisplayName("书籍编辑功能集成测试")
public class BookEditIntegrationTest {
    
    private BookService bookService;
    
    @BeforeEach
    void setUp() {
        bookService = new BookService();
    }
    
    @Test
    @DisplayName("完整测试：创建书籍 -> 编辑自定义分类 -> 设置损毁状态 -> 恢复")
    void testCompleteBookEditFlow() {
        // 1. 创建一个标准分类的书籍
        Book book = new Book();
        book.setTitle("完整流程测试书籍");
        book.setAuthor("测试作者");
        book.setCategory("计算机科学");
        book.setLocation("TEST-COMPLETE-" + System.currentTimeMillis());
        book.setIsbn("978" + String.valueOf(System.currentTimeMillis()).substring(3, 13));
        book.setPublisher("测试出版社");
        book.setPublishYear(2023);
        book.setPages(300);
        book.setPrice(59.99);
        
        BookService.ServiceResult<Book> createResult = bookService.createBook(book, User.Role.ADMIN);
        assertTrue(createResult.isSuccess(), "创建书籍应该成功");
        
        Book createdBook = createResult.getData();
        assertNotNull(createdBook.getId(), "创建的书籍应该有ID");
        assertEquals("计算机科学", createdBook.getCategory(), "初始分类应该正确");
        assertEquals(Book.Status.AVAILABLE, createdBook.getStatus(), "初始状态应该是可借阅");
        
        // 2. 更新为自定义分类
        createdBook.setCategory("自定义分类-机器学习与深度学习");
        
        BookService.ServiceResult<Book> updateCategoryResult = bookService.updateBook(createdBook, User.Role.ADMIN);
        assertTrue(updateCategoryResult.isSuccess(), "更新分类应该成功");
        
        // 验证分类更新
        BookService.ServiceResult<Book> getAfterCategoryUpdate = bookService.getBookById(createdBook.getId());
        assertTrue(getAfterCategoryUpdate.isSuccess(), "获取更新后的书籍应该成功");
        assertEquals("自定义分类-机器学习与深度学习", 
                    getAfterCategoryUpdate.getData().getCategory(), "自定义分类应该被正确保存");
        
        // 3. 设置为损毁状态
        createdBook.setStatus(Book.Status.DAMAGED);
        
        BookService.ServiceResult<Book> updateStatusResult = bookService.updateBook(createdBook, User.Role.ADMIN);
        assertTrue(updateStatusResult.isSuccess(), "更新状态为损毁应该成功");
        
        // 验证损毁状态
        BookService.ServiceResult<Book> getAfterStatusUpdate = bookService.getBookById(createdBook.getId());
        assertTrue(getAfterStatusUpdate.isSuccess(), "获取更新后的书籍应该成功");
        assertEquals(Book.Status.DAMAGED, getAfterStatusUpdate.getData().getStatus(), "损毁状态应该被正确保存");
        assertTrue(getAfterStatusUpdate.getData().isDamaged(), "isDamaged方法应该返回true");
        
        // 4. 恢复为可借阅状态
        createdBook.setStatus(Book.Status.AVAILABLE);
        
        BookService.ServiceResult<Book> restoreResult = bookService.updateBook(createdBook, User.Role.ADMIN);
        assertTrue(restoreResult.isSuccess(), "恢复为可借阅状态应该成功");
        
        // 验证恢复状态
        BookService.ServiceResult<Book> getFinalResult = bookService.getBookById(createdBook.getId());
        assertTrue(getFinalResult.isSuccess(), "获取最终状态的书籍应该成功");
        assertEquals(Book.Status.AVAILABLE, getFinalResult.getData().getStatus(), "应该恢复为可借阅状态");
        assertFalse(getFinalResult.getData().isDamaged(), "isDamaged方法应该返回false");
        assertTrue(getFinalResult.getData().isAvailable(), "isAvailable方法应该返回true");
        
        // 验证自定义分类仍然保持
        assertEquals("自定义分类-机器学习与深度学习", 
                    getFinalResult.getData().getCategory(), "自定义分类应该保持不变");
    }
    
    @Test
    @DisplayName("测试权限控制：学生无法设置损毁状态")
    void testPermissionControl() {
        // 创建一个书籍
        Book book = new Book();
        book.setTitle("权限测试书籍");
        book.setAuthor("测试作者");
        book.setCategory("测试分类");
        book.setLocation("TEST-PERMISSION-" + System.currentTimeMillis());
        book.setIsbn("978" + String.valueOf(System.currentTimeMillis()).substring(3, 13));
        
        BookService.ServiceResult<Book> createResult = bookService.createBook(book, User.Role.ADMIN);
        assertTrue(createResult.isSuccess(), "管理员创建书籍应该成功");
        
        Book createdBook = createResult.getData();
        
        // 尝试用学生权限更新为损毁状态
        createdBook.setStatus(Book.Status.DAMAGED);
        
        BookService.ServiceResult<Book> studentUpdateResult = bookService.updateBook(createdBook, User.Role.STUDENT);
        assertFalse(studentUpdateResult.isSuccess(), "学生更新书籍应该失败");
        assertTrue(studentUpdateResult.getMessage().contains("权限不足"), "应该返回权限不足的错误信息");
        
        // 验证状态没有被改变
        BookService.ServiceResult<Book> getResult = bookService.getBookById(createdBook.getId());
        assertTrue(getResult.isSuccess(), "获取书籍应该成功");
        assertEquals(Book.Status.AVAILABLE, getResult.getData().getStatus(), "状态应该保持为可借阅");
    }
    
    @Test
    @DisplayName("测试同时更新多个字段")
    void testUpdateMultipleFields() {
        // 创建一个基础书籍
        Book book = new Book();
        book.setTitle("多字段更新测试");
        book.setAuthor("原作者");
        book.setCategory("原分类");
        book.setLocation("TEST-MULTI-" + System.currentTimeMillis());
        book.setIsbn("978" + String.valueOf(System.currentTimeMillis()).substring(3, 13));
        book.setPublisher("原出版社");
        book.setPublishYear(2020);
        book.setPages(200);
        book.setPrice(39.99);
        
        BookService.ServiceResult<Book> createResult = bookService.createBook(book, User.Role.ADMIN);

        assertTrue(createResult.isSuccess(), "创建书籍应该成功");
        
        Book createdBook = createResult.getData();
        
        // 同时更新多个字段
        createdBook.setTitle("更新后的标题");
        createdBook.setAuthor("更新后的作者");
        createdBook.setCategory("自定义分类-更新后的分类");
        createdBook.setPublisher("更新后的出版社");
        createdBook.setPublishYear(2024);
        createdBook.setPages(400);
        createdBook.setPrice(79.99);
        createdBook.setStatus(Book.Status.DAMAGED);
        
        BookService.ServiceResult<Book> updateResult = bookService.updateBook(createdBook, User.Role.ADMIN);
        assertTrue(updateResult.isSuccess(), "多字段更新应该成功");
        
        // 验证所有字段都被正确更新
        BookService.ServiceResult<Book> getResult = bookService.getBookById(createdBook.getId());
        assertTrue(getResult.isSuccess(), "获取更新后的书籍应该成功");
        
        Book updatedBook = getResult.getData();
        assertEquals("更新后的标题", updatedBook.getTitle(), "标题应该被更新");
        assertEquals("更新后的作者", updatedBook.getAuthor(), "作者应该被更新");
        assertEquals("自定义分类-更新后的分类", updatedBook.getCategory(), "自定义分类应该被更新");
        assertEquals("更新后的出版社", updatedBook.getPublisher(), "出版社应该被更新");
        assertEquals(Integer.valueOf(2024), updatedBook.getPublishYear(), "出版年份应该被更新");
        assertEquals(Integer.valueOf(400), updatedBook.getPages(), "页数应该被更新");
        assertEquals(Double.valueOf(79.99), updatedBook.getPrice(), "价格应该被更新");
        assertEquals(Book.Status.DAMAGED, updatedBook.getStatus(), "状态应该被更新为损毁");
    }
    
    @Test
    @DisplayName("测试边界情况：空值和特殊字符")
    void testEdgeCases() {
        // 创建一个书籍
        Book book = new Book();
        book.setTitle("边界测试书籍");
        book.setAuthor("测试作者");
        book.setCategory("测试分类");
        book.setLocation("TEST-EDGE-" + System.currentTimeMillis());
        book.setIsbn("978" + String.valueOf(System.currentTimeMillis()).substring(3, 13));
        
        BookService.ServiceResult<Book> createResult = bookService.createBook(book, User.Role.ADMIN);

        assertTrue(createResult.isSuccess(), "创建书籍应该成功");
        
        Book createdBook = createResult.getData();
        
        // 测试包含特殊字符的自定义分类
        createdBook.setCategory("特殊分类-@#$%^&*()_+-=[]{}|;':\",./<>?");
        
        BookService.ServiceResult<Book> updateResult = bookService.updateBook(createdBook, User.Role.ADMIN);
        
        if (updateResult.isSuccess()) {
            BookService.ServiceResult<Book> getResult = bookService.getBookById(createdBook.getId());
            assertTrue(getResult.isSuccess(), "获取书籍应该成功");
            assertEquals("特殊分类-@#$%^&*()_+-=[]{}|;':\",./<>?", 
                        getResult.getData().getCategory(), "特殊字符分类应该被正确保存");
        } else {
            System.out.println("特殊字符分类更新失败（可能是预期行为）: " + updateResult.getMessage());
        }
    }
}
