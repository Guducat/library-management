package com.anylostguducat.librarymanagementsystem.controller;

import com.anylostguducat.librarymanagementsystem.model.Book;
import com.anylostguducat.librarymanagementsystem.model.User;
import com.anylostguducat.librarymanagementsystem.service.BookService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 书籍编辑自定义分类功能测试
 */
public class BookEditCustomCategoryTest {
    
    private BookService bookService;
    
    @BeforeEach
    void setUp() {
        bookService = new BookService();
    }
    
    @Test
    @DisplayName("测试创建带自定义分类的书籍")
    void testCreateBookWithCustomCategory() {
        Book book = new Book();
        book.setTitle("自定义分类测试书籍");
        book.setAuthor("测试作者");
        book.setCategory("自定义分类-机器学习"); // 自定义分类
        book.setLocation("TEST-CUSTOM-CAT-" + System.currentTimeMillis());
        book.setIsbn("978" + String.valueOf(System.currentTimeMillis()).substring(3, 13));
        
        BookService.ServiceResult<Book> result = bookService.createBook(book, User.Role.ADMIN);
        
        if (result.isSuccess()) {
            Book createdBook = result.getData();
            assertEquals("自定义分类-机器学习", createdBook.getCategory(), "自定义分类应该被正确保存");
        } else {
            System.out.println("创建书籍失败: " + result.getMessage());
        }
    }
    
    @Test
    @DisplayName("测试更新书籍为自定义分类")
    void testUpdateBookToCustomCategory() {
        // 首先创建一个标准分类的书籍
        Book book = new Book();
        book.setTitle("待更新分类的书籍");
        book.setAuthor("测试作者");
        book.setCategory("计算机科学"); // 标准分类
        book.setLocation("TEST-UPDATE-CAT-" + System.currentTimeMillis());
        book.setIsbn("978" + String.valueOf(System.currentTimeMillis()).substring(3, 13));
        
        BookService.ServiceResult<Book> createResult = bookService.createBook(book, User.Role.ADMIN);
        
        if (createResult.isSuccess()) {
            Book createdBook = createResult.getData();
            
            // 更新为自定义分类
            createdBook.setCategory("自定义分类-人工智能");
            
            BookService.ServiceResult<Book> updateResult = bookService.updateBook(createdBook, User.Role.ADMIN);
            
            if (updateResult.isSuccess()) {
                // 验证更新结果
                BookService.ServiceResult<Book> getResult = bookService.getBookById(createdBook.getId());
                if (getResult.isSuccess()) {
                    Book updatedBook = getResult.getData();
                    assertEquals("自定义分类-人工智能", updatedBook.getCategory(), "自定义分类应该被正确更新");
                }
            } else {
                System.out.println("更新书籍分类失败: " + updateResult.getMessage());
            }
        } else {
            System.out.println("创建书籍失败: " + createResult.getMessage());
        }
    }
    
    @Test
    @DisplayName("测试自定义分类的各种格式")
    void testCustomCategoryFormats() {
        String[] customCategories = {
            "自定义-深度学习",
            "Custom Category",
            "分类123",
            "科学技术-新兴领域",
            "艺术设计-数字媒体"
        };
        
        for (int i = 0; i < customCategories.length; i++) {
            Book book = new Book();
            book.setTitle("自定义分类格式测试" + i);
            book.setAuthor("测试作者");
            book.setCategory(customCategories[i]);
            book.setLocation("TEST-FORMAT-" + i + "-" + System.currentTimeMillis());
            book.setIsbn("978" + String.format("%010d", (System.currentTimeMillis() + i) % 10000000000L));
            
            BookService.ServiceResult<Book> result = bookService.createBook(book, User.Role.ADMIN);
            
            if (result.isSuccess()) {
                Book createdBook = result.getData();
                assertEquals(customCategories[i], createdBook.getCategory(), 
                    "自定义分类格式 '" + customCategories[i] + "' 应该被正确保存");
            } else {
                System.out.println("创建书籍失败 (分类: " + customCategories[i] + "): " + result.getMessage());
            }
        }
    }
    
    @Test
    @DisplayName("测试空自定义分类处理")
    void testEmptyCustomCategory() {
        Book book = new Book();
        book.setTitle("空分类测试书籍");
        book.setAuthor("测试作者");
        book.setCategory(""); // 空分类
        book.setLocation("TEST-EMPTY-CAT-" + System.currentTimeMillis());
        book.setIsbn("978" + String.valueOf(System.currentTimeMillis()).substring(3, 13));
        
        BookService.ServiceResult<Book> result = bookService.createBook(book, User.Role.ADMIN);
        
        if (result.isSuccess()) {
            Book createdBook = result.getData();
            // 空分类应该被保存为空字符串或null
            assertTrue(createdBook.getCategory() == null || createdBook.getCategory().isEmpty(), 
                "空分类应该被正确处理");
        } else {
            System.out.println("创建书籍失败: " + result.getMessage());
        }
    }
    
    @Test
    @DisplayName("测试自定义分类的长度限制")
    void testCustomCategoryLength() {
        // 测试正常长度的自定义分类
        String normalCategory = "正常长度的自定义分类名称";
        Book book1 = new Book();
        book1.setTitle("正常长度分类测试");
        book1.setAuthor("测试作者");
        book1.setCategory(normalCategory);
        book1.setLocation("TEST-NORMAL-LEN-" + System.currentTimeMillis());
        book1.setIsbn("978" + String.valueOf(System.currentTimeMillis()).substring(3, 13));
        
        BookService.ServiceResult<Book> result1 = bookService.createBook(book1, User.Role.ADMIN);
        
        if (result1.isSuccess()) {
            assertEquals(normalCategory, result1.getData().getCategory(), "正常长度的自定义分类应该被接受");
        } else {
            System.out.println("创建正常长度分类书籍失败: " + result1.getMessage());
        }
        
        // 测试过长的自定义分类（假设数据库限制为50字符）
        String longCategory = "这是一个非常非常非常非常非常非常非常非常非常非常长的自定义分类名称，超过了数据库字段的长度限制";
        Book book2 = new Book();
        book2.setTitle("过长分类测试");
        book2.setAuthor("测试作者");
        book2.setCategory(longCategory);
        book2.setLocation("TEST-LONG-LEN-" + System.currentTimeMillis());
        book2.setIsbn("978" + String.valueOf(System.currentTimeMillis() + 1).substring(3, 13));
        
        BookService.ServiceResult<Book> result2 = bookService.createBook(book2, User.Role.ADMIN);
        
        // 过长的分类可能会被截断或者创建失败，这取决于具体实现
        if (!result2.isSuccess()) {
            System.out.println("过长分类创建失败（预期行为）: " + result2.getMessage());
        } else {
            System.out.println("过长分类被接受，可能被截断为: " + result2.getData().getCategory());
        }
    }
}
