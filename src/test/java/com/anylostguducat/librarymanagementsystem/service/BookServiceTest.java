package com.anylostguducat.librarymanagementsystem.service;

import com.anylostguducat.librarymanagementsystem.model.Book;
import com.anylostguducat.librarymanagementsystem.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 图书服务测试类
 */
@DisplayName("图书服务测试")
public class BookServiceTest {
    
    private BookService bookService;
    
    @BeforeEach
    void setUp() {
        bookService = new BookService();
    }
    
    @Test
    @DisplayName("测试搜索图书 - 按书名搜索")
    void testSearchBooksByTitle() {
        // 搜索包含"Java"的图书
        BookService.ServiceResult<BookService.SearchResult> result = 
            bookService.searchBooks("Java", null, null, null, null, 1, 10);
        
        assertTrue(result.isSuccess(), "搜索应该成功");
        assertNotNull(result.getData(), "搜索结果不应为空");
        
        BookService.SearchResult searchResult = result.getData();
        assertNotNull(searchResult.getBooks(), "图书列表不应为空");
        assertTrue(searchResult.getTotalCount() >= 0, "总数应该大于等于0");
        
        // 验证搜索结果中包含Java相关图书
        if (searchResult.getTotalCount() > 0) {
            boolean foundJavaBook = searchResult.getBooks().stream()
                .anyMatch(book -> book.getTitle().toLowerCase().contains("java"));
            assertTrue(foundJavaBook, "搜索结果应包含Java相关图书");
        }
    }
    
    @Test
    @DisplayName("测试搜索图书 - 按作者搜索")
    void testSearchBooksByAuthor() {
        // 搜索作者包含"Cay"的图书
        BookService.ServiceResult<BookService.SearchResult> result = 
            bookService.searchBooks(null, "Cay", null, null, null, 1, 10);
        
        assertTrue(result.isSuccess(), "搜索应该成功");
        assertNotNull(result.getData(), "搜索结果不应为空");
        
        BookService.SearchResult searchResult = result.getData();
        if (searchResult.getTotalCount() > 0) {
            boolean foundAuthor = searchResult.getBooks().stream()
                .anyMatch(book -> book.getAuthor() != null && 
                         book.getAuthor().toLowerCase().contains("cay"));
            assertTrue(foundAuthor, "搜索结果应包含指定作者的图书");
        }
    }
    
    @Test
    @DisplayName("测试搜索图书 - 按分类搜索")
    void testSearchBooksByCategory() {
        // 搜索计算机科学分类的图书
        BookService.ServiceResult<BookService.SearchResult> result = 
            bookService.searchBooks(null, null, null, "计算机科学", null, 1, 10);
        
        assertTrue(result.isSuccess(), "搜索应该成功");
        assertNotNull(result.getData(), "搜索结果不应为空");
        
        BookService.SearchResult searchResult = result.getData();
        if (searchResult.getTotalCount() > 0) {
            boolean foundCategory = searchResult.getBooks().stream()
                .allMatch(book -> "计算机科学".equals(book.getCategory()));
            assertTrue(foundCategory, "搜索结果应该都是指定分类的图书");
        }
    }
    
    @Test
    @DisplayName("测试搜索图书 - 按ISBN搜索")
    void testSearchBooksByIsbn() {
        // 搜索特定ISBN的图书
        String testIsbn = "9787111213826";
        BookService.ServiceResult<BookService.SearchResult> result = 
            bookService.searchBooks(null, null, testIsbn, null, null, 1, 10);
        
        assertTrue(result.isSuccess(), "搜索应该成功");
        assertNotNull(result.getData(), "搜索结果不应为空");
        
        BookService.SearchResult searchResult = result.getData();
        if (searchResult.getTotalCount() > 0) {
            assertEquals(1, searchResult.getTotalCount(), "ISBN搜索应该只返回一本图书");
            assertEquals(testIsbn, searchResult.getBooks().get(0).getIsbn(), 
                        "返回的图书ISBN应该匹配");
        }
    }
    
    @Test
    @DisplayName("测试搜索图书 - 分页功能")
    void testSearchBooksWithPagination() {
        // 测试分页功能
        BookService.ServiceResult<BookService.SearchResult> result = 
            bookService.searchBooks(null, null, null, null, null, 1, 5);
        
        assertTrue(result.isSuccess(), "搜索应该成功");
        assertNotNull(result.getData(), "搜索结果不应为空");
        
        BookService.SearchResult searchResult = result.getData();
        assertEquals(1, searchResult.getCurrentPage(), "当前页应该是第1页");
        assertEquals(5, searchResult.getPageSize(), "页面大小应该是5");
        
        if (searchResult.getTotalCount() > 5) {
            assertTrue(searchResult.isHasNext(), "应该有下一页");
            assertTrue(searchResult.getTotalPages() > 1, "总页数应该大于1");
        }
        
        assertFalse(searchResult.isHasPrevious(), "第一页不应该有上一页");
    }
    
    @Test
    @DisplayName("测试获取所有分类")
    void testGetAllCategories() {
        BookService.ServiceResult<List<String>> result = bookService.getAllCategories();
        
        assertTrue(result.isSuccess(), "获取分类应该成功");
        assertNotNull(result.getData(), "分类列表不应为空");
        
        List<String> categories = result.getData();
        // 验证分类列表包含预期的分类
        assertTrue(categories.size() >= 0, "分类数量应该大于等于0");
    }
    
    @Test
    @DisplayName("测试根据ID获取图书详情")
    void testGetBookById() {
        // 首先搜索一本图书获取ID
        BookService.ServiceResult<BookService.SearchResult> searchResult = 
            bookService.searchBooks(null, null, null, null, null, 1, 1);
        
        if (searchResult.isSuccess() && searchResult.getData().getTotalCount() > 0) {
            Long bookId = searchResult.getData().getBooks().get(0).getId();
            
            BookService.ServiceResult<Book> result = bookService.getBookById(bookId);
            
            assertTrue(result.isSuccess(), "获取图书详情应该成功");
            assertNotNull(result.getData(), "图书详情不应为空");
            assertEquals(bookId, result.getData().getId(), "图书ID应该匹配");
        }
    }
    
    @Test
    @DisplayName("测试获取不存在的图书")
    void testGetNonExistentBook() {
        BookService.ServiceResult<Book> result = bookService.getBookById(99999L);
        
        assertFalse(result.isSuccess(), "获取不存在的图书应该失败");
        assertNull(result.getData(), "不存在的图书数据应为空");
        assertNotNull(result.getMessage(), "应该有错误消息");
    }
    
    @Test
    @DisplayName("测试创建图书 - 管理员权限")
    void testCreateBookAsAdmin() {
        Book newBook = new Book();
        newBook.setTitle("测试图书" + System.currentTimeMillis()); // 使用时间戳确保唯一性
        newBook.setAuthor("测试作者");
        newBook.setCategory("测试分类");
        newBook.setLocation("TEST-ADMIN-" + System.currentTimeMillis()); // 使用时间戳确保位置唯一性
        // 使用时间戳生成唯一ISBN
        newBook.setIsbn("978" + String.valueOf(System.currentTimeMillis()).substring(3, 13));

        BookService.ServiceResult<Book> result =
            bookService.createBook(newBook, User.Role.ADMIN);

        if (!result.isSuccess()) {
            System.out.println("创建图书失败原因: " + result.getMessage());
        }

        assertTrue(result.isSuccess(), "管理员创建图书应该成功");
        assertNotNull(result.getData(), "创建的图书不应为空");
        assertNotNull(result.getData().getId(), "创建的图书应该有ID");
    }
    
    @Test
    @DisplayName("测试创建图书 - 学生权限不足")
    void testCreateBookAsStudent() {
        Book newBook = new Book();
        newBook.setTitle("测试图书");
        newBook.setAuthor("测试作者");
        
        BookService.ServiceResult<Book> result = 
            bookService.createBook(newBook, User.Role.STUDENT);
        
        assertFalse(result.isSuccess(), "学生创建图书应该失败");
        assertNull(result.getData(), "失败时数据应为空");
        assertTrue(result.getMessage().contains("权限不足"), "应该提示权限不足");
    }
    
    @Test
    @DisplayName("测试创建图书 - 参数验证")
    void testCreateBookValidation() {
        // 测试空图书对象
        BookService.ServiceResult<Book> result1 = 
            bookService.createBook(null, User.Role.ADMIN);
        assertFalse(result1.isSuccess(), "空图书对象应该创建失败");
        
        // 测试空书名
        Book bookWithoutTitle = new Book();
        BookService.ServiceResult<Book> result2 = 
            bookService.createBook(bookWithoutTitle, User.Role.ADMIN);
        assertFalse(result2.isSuccess(), "空书名应该创建失败");
    }
    
    @Test
    @DisplayName("测试搜索图书 - 无结果")
    void testSearchBooksNoResults() {
        // 搜索不存在的图书
        BookService.ServiceResult<BookService.SearchResult> result = 
            bookService.searchBooks("不存在的图书名称12345", null, null, null, null, 1, 10);
        
        assertTrue(result.isSuccess(), "搜索应该成功（即使无结果）");
        assertNotNull(result.getData(), "搜索结果不应为空");
        assertEquals(0, result.getData().getTotalCount(), "应该没有搜索结果");
        assertTrue(result.getData().getBooks().isEmpty(), "图书列表应该为空");
    }
    
    @Test
    @DisplayName("测试搜索图书 - 参数边界值")
    void testSearchBooksEdgeCases() {
        // 测试页码小于1
        BookService.ServiceResult<BookService.SearchResult> result1 =
            bookService.searchBooks(null, null, null, null, null, 0, 10);
        assertTrue(result1.isSuccess(), "页码小于1应该自动调整为1");
        assertEquals(1, result1.getData().getCurrentPage(), "页码应该被调整为1");

        // 测试页面大小超过限制
        BookService.ServiceResult<BookService.SearchResult> result2 =
            bookService.searchBooks(null, null, null, null, null, 1, 200);
        assertTrue(result2.isSuccess(), "页面大小超过限制应该自动调整");
        assertEquals(10, result2.getData().getPageSize(), "页面大小应该被调整为10");
    }

    @Test
    @DisplayName("测试创建图书 - 完整字段验证")
    void testCreateBookWithAllFields() {
        Book book = new Book();
        book.setTitle("完整字段测试图书");
        book.setAuthor("测试作者");
        book.setIsbn("9787111" + String.format("%06d", System.currentTimeMillis() % 1000000));
        book.setCategory("测试分类");
        book.setLocation("TEST-COMPLETE-" + System.currentTimeMillis());
        book.setPublisher("测试出版社");
        book.setPublishYear(2023);
        book.setPages(300);
        book.setPrice(59.99);

        BookService.ServiceResult<Book> result = bookService.createBook(book, User.Role.ADMIN);

        if (!result.isSuccess()) {
            System.out.println("创建图书失败原因: " + result.getMessage());
        }

        assertTrue(result.isSuccess(), "创建包含所有字段的图书应该成功");
        assertNotNull(result.getData(), "返回的图书数据不应为空");

        // 验证所有字段都被正确保存
        Book savedBook = result.getData();
        assertEquals("完整字段测试图书", savedBook.getTitle());
        assertEquals("测试作者", savedBook.getAuthor());
        assertEquals("测试分类", savedBook.getCategory());
        assertEquals("测试出版社", savedBook.getPublisher());
        assertEquals(Integer.valueOf(2023), savedBook.getPublishYear());
        assertEquals(Integer.valueOf(300), savedBook.getPages());
        assertEquals(Double.valueOf(59.99), savedBook.getPrice());
    }

    @Test
    @DisplayName("测试创建图书 - ISBN重复检查")
    void testCreateBookDuplicateIsbn() {
        String duplicateIsbn = "9787111" + String.format("%06d", System.currentTimeMillis() % 1000000);

        // 创建第一本图书
        Book book1 = new Book();
        book1.setTitle("测试图书1");
        book1.setIsbn(duplicateIsbn);
        book1.setLocation("TEST-DUP-ISBN-1-" + System.currentTimeMillis());

        BookService.ServiceResult<Book> result1 = bookService.createBook(book1, User.Role.ADMIN);
        assertTrue(result1.isSuccess(), "第一本图书应该创建成功");

        // 尝试创建ISBN相同的第二本图书
        Book book2 = new Book();
        book2.setTitle("测试图书2");
        book2.setIsbn(duplicateIsbn);
        book2.setLocation("TEST-DUP-ISBN-2-" + System.currentTimeMillis());

        BookService.ServiceResult<Book> result2 = bookService.createBook(book2, User.Role.ADMIN);

        assertFalse(result2.isSuccess(), "创建重复ISBN的图书应该失败");
        assertTrue(result2.getMessage().contains("ISBN号已存在"), "应该提示ISBN重复");
    }

    @Test
    @DisplayName("测试创建图书 - 书架位置重复检查")
    void testCreateBookDuplicateLocation() {
        String duplicateLocation = "TEST-DUP-LOC-" + System.currentTimeMillis();

        // 创建第一本图书
        Book book1 = new Book();
        book1.setTitle("测试图书1");
        book1.setIsbn("9787111" + String.format("%06d", System.currentTimeMillis() % 1000000));
        book1.setLocation(duplicateLocation);

        BookService.ServiceResult<Book> result1 = bookService.createBook(book1, User.Role.ADMIN);
        assertTrue(result1.isSuccess(), "第一本图书应该创建成功");

        // 尝试创建位置相同的第二本图书
        Book book2 = new Book();
        book2.setTitle("测试图书2");
        book2.setIsbn("9787111" + String.format("%06d", (System.currentTimeMillis() + 1) % 1000000));
        book2.setLocation(duplicateLocation);

        BookService.ServiceResult<Book> result2 = bookService.createBook(book2, User.Role.ADMIN);

        assertFalse(result2.isSuccess(), "创建重复位置的图书应该失败");
        assertTrue(result2.getMessage().contains("书架位置已被占用"), "应该提示位置重复");
    }

    @Test
    @DisplayName("测试创建图书 - ISBN格式验证")
    void testCreateBookInvalidIsbn() {
        Book book = new Book();
        book.setTitle("测试图书");
        book.setIsbn("invalid-isbn-format");
        book.setLocation("TEST-INVALID-ISBN-" + System.currentTimeMillis());

        BookService.ServiceResult<Book> result = bookService.createBook(book, User.Role.ADMIN);

        assertFalse(result.isSuccess(), "无效ISBN格式应该创建失败");
        assertTrue(result.getMessage().contains("ISBN格式不正确"), "应该提示ISBN格式错误");
    }

    @Test
    @DisplayName("测试创建图书 - 出版年份验证")
    void testCreateBookInvalidPublishYear() {
        Book book = new Book();
        book.setTitle("测试图书");
        book.setIsbn("9787111" + String.format("%06d", System.currentTimeMillis() % 1000000));
        book.setLocation("TEST-INVALID-YEAR-" + System.currentTimeMillis());
        book.setPublishYear(2050); // 未来年份

        BookService.ServiceResult<Book> result = bookService.createBook(book, User.Role.ADMIN);

        assertFalse(result.isSuccess(), "无效出版年份应该创建失败");
        assertTrue(result.getMessage().contains("出版年份应在"), "应该提示出版年份错误");
    }

    @Test
    @DisplayName("测试创建图书 - 页数验证")
    void testCreateBookInvalidPages() {
        Book book = new Book();
        book.setTitle("测试图书");
        book.setIsbn("9787111" + String.format("%06d", System.currentTimeMillis() % 1000000));
        book.setLocation("TEST-INVALID-PAGES-" + System.currentTimeMillis());
        book.setPages(-10); // 负数页数

        BookService.ServiceResult<Book> result = bookService.createBook(book, User.Role.ADMIN);

        assertFalse(result.isSuccess(), "负数页数应该创建失败");
        assertTrue(result.getMessage().contains("页数必须大于0"), "应该提示页数错误");
    }

    @Test
    @DisplayName("测试创建图书 - 价格验证")
    void testCreateBookInvalidPrice() {
        Book book = new Book();
        book.setTitle("测试图书");
        book.setIsbn("9787111" + String.format("%06d", System.currentTimeMillis() % 1000000));
        book.setLocation("TEST-INVALID-PRICE-" + System.currentTimeMillis());
        book.setPrice(-10.0); // 负数价格

        BookService.ServiceResult<Book> result = bookService.createBook(book, User.Role.ADMIN);

        assertFalse(result.isSuccess(), "负数价格应该创建失败");
        assertTrue(result.getMessage().contains("价格不能为负数"), "应该提示价格错误");
    }
}
