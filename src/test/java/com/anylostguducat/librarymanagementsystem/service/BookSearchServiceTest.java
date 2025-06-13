package com.anylostguducat.librarymanagementsystem.service;

import com.anylostguducat.librarymanagementsystem.model.Book;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 图书搜索功能测试类
 */
@DisplayName("图书搜索功能测试")
public class BookSearchServiceTest {
    
    private BookService bookService;
    
    @BeforeEach
    void setUp() {
        bookService = new BookService();
    }
    
    @Test
    @DisplayName("测试基本图书搜索功能")
    void testBasicBookSearch() {
        // 测试基本搜索功能
        BookService.ServiceResult<BookService.SearchResult> result = 
            bookService.searchBooks("Java", null, null, null, null, 1, 10);
        
        assertTrue(result.isSuccess(), "图书搜索应该成功");
        assertNotNull(result.getData(), "搜索结果不应为空");
        
        BookService.SearchResult searchResult = result.getData();
        assertNotNull(searchResult.getBooks(), "图书列表不应为空");
        assertTrue(searchResult.getTotalCount() >= 0, "总数应该大于等于0");
        assertTrue(searchResult.getCurrentPage() >= 1, "当前页应该大于等于1");
        assertTrue(searchResult.getPageSize() > 0, "页面大小应该大于0");
        assertTrue(searchResult.getTotalPages() >= 0, "总页数应该大于等于0");
    }
    
    @Test
    @DisplayName("测试按标题搜索")
    void testSearchByTitle() {
        // 测试按标题搜索
        BookService.ServiceResult<BookService.SearchResult> result = 
            bookService.searchBooks("Java编程思想", null, null, null, null, 1, 10);
        
        assertTrue(result.isSuccess(), "按标题搜索应该成功");
        
        if (result.getData().getTotalCount() > 0) {
            // 如果有结果，验证结果中包含搜索关键词
            List<Book> books = result.getData().getBooks();
            for (Book book : books) {
                assertTrue(book.getTitle().toLowerCase().contains("java") || 
                          book.getTitle().toLowerCase().contains("编程") ||
                          book.getTitle().toLowerCase().contains("思想"), 
                          "搜索结果应该包含相关关键词");
            }
        }
    }
    
    @Test
    @DisplayName("测试按作者搜索")
    void testSearchByAuthor() {
        // 测试按作者搜索
        BookService.ServiceResult<BookService.SearchResult> result = 
            bookService.searchBooks(null, "张三", null, null, null, 1, 10);
        
        assertTrue(result.isSuccess(), "按作者搜索应该成功");
        
        if (result.getData().getTotalCount() > 0) {
            // 如果有结果，验证结果中包含搜索的作者
            List<Book> books = result.getData().getBooks();
            for (Book book : books) {
                assertTrue(book.getAuthor().contains("张三"), 
                          "搜索结果应该包含指定作者");
            }
        }
    }
    
    @Test
    @DisplayName("测试按分类搜索")
    void testSearchByCategory() {
        // 测试按分类搜索
        BookService.ServiceResult<BookService.SearchResult> result = 
            bookService.searchBooks(null, null, null, "计算机科学", null, 1, 10);
        
        assertTrue(result.isSuccess(), "按分类搜索应该成功");
        
        if (result.getData().getTotalCount() > 0) {
            // 如果有结果，验证结果中包含指定分类
            List<Book> books = result.getData().getBooks();
            for (Book book : books) {
                assertEquals("计算机科学", book.getCategory(), 
                           "搜索结果应该属于指定分类");
            }
        }
    }
    
    @Test
    @DisplayName("测试按ISBN搜索")
    void testSearchByISBN() {
        // 测试按ISBN搜索
        String testISBN = "978-7-111-40804-4";
        BookService.ServiceResult<BookService.SearchResult> result = 
            bookService.searchBooks(null, null, testISBN, null, null, 1, 10);
        
        assertTrue(result.isSuccess(), "按ISBN搜索应该成功");
        
        if (result.getData().getTotalCount() > 0) {
            // 如果有结果，验证结果中包含指定ISBN
            List<Book> books = result.getData().getBooks();
            for (Book book : books) {
                assertEquals(testISBN, book.getIsbn(), 
                           "搜索结果应该包含指定ISBN");
            }
        }
    }
    
    @Test
    @DisplayName("测试关键词搜索")
    void testSearchByKeyword() {
        // 测试关键词搜索
        BookService.ServiceResult<BookService.SearchResult> result = 
            bookService.searchBooks(null, null, null, null, "编程", 1, 10);
        
        assertTrue(result.isSuccess(), "关键词搜索应该成功");
        
        if (result.getData().getTotalCount() > 0) {
            // 如果有结果，验证结果中包含关键词
            List<Book> books = result.getData().getBooks();
            for (Book book : books) {
                assertTrue(book.getTitle().contains("编程") || 
                          book.getAuthor().contains("编程") ||
                          book.getCategory().contains("编程"), 
                          "搜索结果应该包含关键词");
            }
        }
    }
    
    @Test
    @DisplayName("测试分页功能")
    void testPagination() {
        // 测试第一页
        BookService.ServiceResult<BookService.SearchResult> page1Result = 
            bookService.searchBooks(null, null, null, null, null, 1, 5);
        
        assertTrue(page1Result.isSuccess(), "第一页搜索应该成功");
        
        BookService.SearchResult page1 = page1Result.getData();
        assertEquals(1, page1.getCurrentPage(), "当前页应该是1");
        assertEquals(5, page1.getPageSize(), "页面大小应该是5");
        
        if (page1.getTotalCount() > 5) {
            // 如果总数大于5，测试第二页
            BookService.ServiceResult<BookService.SearchResult> page2Result = 
                bookService.searchBooks(null, null, null, null, null, 2, 5);
            
            assertTrue(page2Result.isSuccess(), "第二页搜索应该成功");
            
            BookService.SearchResult page2 = page2Result.getData();
            assertEquals(2, page2.getCurrentPage(), "当前页应该是2");
            assertEquals(page1.getTotalCount(), page2.getTotalCount(), "总数应该相同");
            
            // 验证分页逻辑
            assertTrue(page1.isHasNext(), "第一页应该有下一页");
            assertTrue(page2.isHasPrevious(), "第二页应该有上一页");
        }
    }
    
    @Test
    @DisplayName("测试分页边界条件")
    void testPaginationBoundary() {
        // 测试页码为0的情况
        BookService.ServiceResult<BookService.SearchResult> result1 = 
            bookService.searchBooks(null, null, null, null, null, 0, 10);
        
        assertTrue(result1.isSuccess(), "页码为0应该被修正为1");
        assertEquals(1, result1.getData().getCurrentPage(), "页码应该被修正为1");
        
        // 测试页面大小为0的情况
        BookService.ServiceResult<BookService.SearchResult> result2 = 
            bookService.searchBooks(null, null, null, null, null, 1, 0);
        
        assertTrue(result2.isSuccess(), "页面大小为0应该被修正");
        assertEquals(10, result2.getData().getPageSize(), "页面大小应该被修正为10");
        
        // 测试页面大小超过限制的情况
        BookService.ServiceResult<BookService.SearchResult> result3 = 
            bookService.searchBooks(null, null, null, null, null, 1, 200);
        
        assertTrue(result3.isSuccess(), "页面大小超过限制应该被修正");
        assertEquals(10, result3.getData().getPageSize(), "页面大小应该被修正为10");
    }
    
    @Test
    @DisplayName("测试空搜索条件")
    void testEmptySearchConditions() {
        // 测试所有搜索条件都为空的情况
        BookService.ServiceResult<BookService.SearchResult> result = 
            bookService.searchBooks(null, null, null, null, null, 1, 10);
        
        assertTrue(result.isSuccess(), "空搜索条件应该成功");
        assertNotNull(result.getData(), "搜索结果不应为空");
        
        // 空搜索应该返回所有图书
        BookService.SearchResult searchResult = result.getData();
        assertTrue(searchResult.getTotalCount() >= 0, "总数应该大于等于0");
    }
    
    @Test
    @DisplayName("测试搜索结果结构完整性")
    void testSearchResultStructure() {
        // 执行搜索
        BookService.ServiceResult<BookService.SearchResult> result = 
            bookService.searchBooks("Java", null, null, null, null, 1, 10);
        
        assertTrue(result.isSuccess(), "搜索应该成功");
        
        BookService.SearchResult searchResult = result.getData();
        
        // 验证搜索结果结构
        assertNotNull(searchResult.getBooks(), "图书列表不应为空");
        assertTrue(searchResult.getCurrentPage() >= 1, "当前页应该大于等于1");
        assertTrue(searchResult.getPageSize() > 0, "页面大小应该大于0");
        assertTrue(searchResult.getTotalCount() >= 0, "总数应该大于等于0");
        assertTrue(searchResult.getTotalPages() >= 0, "总页数应该大于等于0");
        
        // 验证分页逻辑
        if (searchResult.getTotalPages() > 1) {
            assertTrue(searchResult.isHasNext(), "多页时第一页应该有下一页");
        } else {
            assertFalse(searchResult.isHasNext(), "单页时不应该有下一页");
        }
        
        assertFalse(searchResult.isHasPrevious(), "第一页不应该有上一页");
        
        // 验证图书对象完整性
        for (Book book : searchResult.getBooks()) {
            assertNotNull(book.getId(), "图书ID不应为空");
            assertNotNull(book.getTitle(), "图书标题不应为空");
            assertNotNull(book.getAuthor(), "图书作者不应为空");
            assertNotNull(book.getStatus(), "图书状态不应为空");
        }
    }
    
    @Test
    @DisplayName("测试复合搜索条件")
    void testComplexSearchConditions() {
        // 测试多个搜索条件组合
        BookService.ServiceResult<BookService.SearchResult> result = 
            bookService.searchBooks("Java", "张三", null, "计算机科学", null, 1, 10);
        
        assertTrue(result.isSuccess(), "复合搜索应该成功");
        
        if (result.getData().getTotalCount() > 0) {
            // 如果有结果，验证所有条件都满足
            List<Book> books = result.getData().getBooks();
            for (Book book : books) {
                assertTrue(book.getTitle().toLowerCase().contains("java"), 
                          "标题应该包含Java");
                assertTrue(book.getAuthor().contains("张三"), 
                          "作者应该包含张三");
                assertEquals("计算机科学", book.getCategory(), 
                           "分类应该是计算机科学");
            }
        }
    }
    
    @Test
    @DisplayName("测试获取所有分类")
    void testGetAllCategories() {
        // 测试获取所有分类
        BookService.ServiceResult<List<String>> result = bookService.getAllCategories();
        
        assertTrue(result.isSuccess(), "获取分类应该成功");
        assertNotNull(result.getData(), "分类列表不应为空");
        
        List<String> categories = result.getData();
        
        // 验证分类列表
        for (String category : categories) {
            assertNotNull(category, "分类名称不应为空");
            assertFalse(category.trim().isEmpty(), "分类名称不应为空字符串");
        }
    }
}
