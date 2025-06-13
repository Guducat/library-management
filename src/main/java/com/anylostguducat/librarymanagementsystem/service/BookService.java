package com.anylostguducat.librarymanagementsystem.service;

import com.anylostguducat.librarymanagementsystem.dao.BookDao;
import com.anylostguducat.librarymanagementsystem.dao.BorrowRecordDao;
import com.anylostguducat.librarymanagementsystem.dao.impl.BookDaoImpl;
import com.anylostguducat.librarymanagementsystem.dao.impl.BorrowRecordDaoImpl;
import com.anylostguducat.librarymanagementsystem.model.Book;
import com.anylostguducat.librarymanagementsystem.model.User;

import java.util.List;

/**
 * 图书业务逻辑服务类
 */
public class BookService {
    
    private BookDao bookDao;
    private BorrowRecordDao borrowRecordDao;

    public BookService() {
        this.bookDao = new BookDaoImpl();
        this.borrowRecordDao = new BorrowRecordDaoImpl();
    }
    
    /**
     * 搜索图书
     * @param title 书名（模糊搜索）
     * @param author 作者（模糊搜索）
     * @param isbn ISBN（精确搜索）
     * @param category 分类（精确搜索）
     * @param keyword 关键词（全文搜索）
     * @param page 页码（从1开始）
     * @param pageSize 每页大小
     * @return 搜索结果
     */
    public ServiceResult<SearchResult> searchBooks(String title, String author, String isbn, 
                                                  String category, String keyword, int page, int pageSize) {
        try {
            // 参数验证
            if (page < 1) page = 1;
            if (pageSize < 1 || pageSize > 100) pageSize = 10;
            
            int offset = (page - 1) * pageSize;
            
            // 执行搜索
            List<Book> books = bookDao.searchBooks(title, author, isbn, category, keyword, offset, pageSize);
            int totalCount = bookDao.getSearchCount(title, author, isbn, category, keyword);
            
            // 计算分页信息
            int totalPages = (int) Math.ceil((double) totalCount / pageSize);
            
            SearchResult result = new SearchResult();
            result.setBooks(books);
            result.setTotalCount(totalCount);
            result.setCurrentPage(page);
            result.setPageSize(pageSize);
            result.setTotalPages(totalPages);
            result.setHasNext(page < totalPages);
            result.setHasPrevious(page > 1);
            
            return ServiceResult.success(result, "搜索成功");
            
        } catch (Exception e) {
            System.err.println("搜索图书失败: " + e.getMessage());
            return ServiceResult.error("搜索失败，请稍后重试");
        }
    }
    
    /**
     * 获取所有分类
     * @return 分类列表
     */
    public ServiceResult<List<String>> getAllCategories() {
        try {
            List<String> categories = bookDao.getAllCategories();
            return ServiceResult.success(categories, "获取分类成功");
        } catch (Exception e) {
            System.err.println("获取分类失败: " + e.getMessage());
            return ServiceResult.error("获取分类失败，请稍后重试");
        }
    }
    
    /**
     * 根据ID获取图书详情
     * @param id 图书ID
     * @return 图书详情
     */
    public ServiceResult<Book> getBookById(Long id) {
        if (id == null) {
            return ServiceResult.error("图书ID不能为空");
        }
        
        try {
            Book book = bookDao.findById(id);
            if (book == null) {
                return ServiceResult.error("图书不存在");
            }
            
            return ServiceResult.success(book, "获取图书详情成功");
            
        } catch (Exception e) {
            System.err.println("获取图书详情失败: " + e.getMessage());
            return ServiceResult.error("获取图书详情失败，请稍后重试");
        }
    }
    
    /**
     * 创建图书（管理员功能）
     * @param book 图书对象
     * @param operatorRole 操作者角色
     * @return 创建结果
     */
    public ServiceResult<Book> createBook(Book book, User.Role operatorRole) {
        // 权限检查
        if (!isAdmin(operatorRole)) {
            return ServiceResult.error("权限不足，只有管理员可以创建图书");
        }

        // 参数验证
        if (book == null) {
            return ServiceResult.error("图书信息不能为空");
        }

        if (book.getTitle() == null || book.getTitle().trim().isEmpty()) {
            return ServiceResult.error("书名不能为空");
        }

        // ISBN验证和重复检查
        if (book.getIsbn() != null && !book.getIsbn().trim().isEmpty()) {
            String isbn = book.getIsbn().trim();
            // 简单的ISBN格式验证（10位或13位数字）
            if (!isbn.matches("\\d{10}|\\d{13}")) {
                return ServiceResult.error("ISBN格式不正确，应为10位或13位数字");
            }
            // 检查ISBN是否已存在
            if (bookDao.existsByIsbn(isbn)) {
                return ServiceResult.error("ISBN号已存在，请检查后重新输入");
            }
            book.setIsbn(isbn);
        }

        // 书架位置验证和重复检查
        if (book.getLocation() != null && !book.getLocation().trim().isEmpty()) {
            String location = book.getLocation().trim();
            // 检查书架位置是否已存在
            if (bookDao.existsByLocation(location)) {
                return ServiceResult.error("书架位置已被占用，请选择其他位置");
            }
            book.setLocation(location);
        }

        // 出版年份验证
        if (book.getPublishYear() != null) {
            int currentYear = java.time.Year.now().getValue();
            if (book.getPublishYear() < 1000 || book.getPublishYear() > currentYear) {
                return ServiceResult.error("出版年份应在1000年到" + currentYear + "年之间");
            }
        }

        // 页数验证
        if (book.getPages() != null && book.getPages() <= 0) {
            return ServiceResult.error("页数必须大于0");
        }

        // 价格验证
        if (book.getPrice() != null && book.getPrice() < 0) {
            return ServiceResult.error("价格不能为负数");
        }

        try {
            if (bookDao.create(book)) {
                return ServiceResult.success(book, "创建图书成功");
            } else {
                return ServiceResult.error("创建图书失败，请稍后重试");
            }

        } catch (Exception e) {
            System.err.println("创建图书失败: " + e.getMessage());
            return ServiceResult.error("创建图书失败，请稍后重试");
        }
    }
    
    /**
     * 更新图书信息（管理员功能）
     * @param book 图书对象
     * @param operatorRole 操作者角色
     * @return 更新结果
     */
    public ServiceResult<Book> updateBook(Book book, User.Role operatorRole) {
        // 权限检查
        if (!isAdmin(operatorRole)) {
            return ServiceResult.error("权限不足，只有管理员可以修改图书");
        }

        // 参数验证
        if (book == null || book.getId() == null) {
            return ServiceResult.error("图书信息不完整");
        }

        if (book.getTitle() == null || book.getTitle().trim().isEmpty()) {
            return ServiceResult.error("书名不能为空");
        }

        try {
            // 检查图书是否存在
            Book existingBook = bookDao.findById(book.getId());
            if (existingBook == null) {
                return ServiceResult.error("图书不存在");
            }

            // ISBN验证和重复检查
            if (book.getIsbn() != null && !book.getIsbn().trim().isEmpty()) {
                String isbn = book.getIsbn().trim();
                // 简单的ISBN格式验证（10位或13位数字）
                if (!isbn.matches("\\d{10}|\\d{13}")) {
                    return ServiceResult.error("ISBN格式不正确，应为10位或13位数字");
                }
                // 如果修改了ISBN，检查新ISBN是否已被其他图书使用
                if (!isbn.equals(existingBook.getIsbn())) {
                    if (bookDao.existsByIsbnExcludeId(isbn, book.getId())) {
                        return ServiceResult.error("ISBN号已被其他图书使用");
                    }
                }
                book.setIsbn(isbn);
            }

            // 书架位置验证和重复检查
            if (book.getLocation() != null && !book.getLocation().trim().isEmpty()) {
                String location = book.getLocation().trim();
                // 如果修改了书架位置，检查新位置是否已被其他图书使用
                if (!location.equals(existingBook.getLocation())) {
                    if (bookDao.existsByLocationExcludeId(location, book.getId())) {
                        return ServiceResult.error("书架位置已被其他图书占用，请选择其他位置");
                    }
                }
                book.setLocation(location);
            }

            // 出版年份验证
            if (book.getPublishYear() != null) {
                int currentYear = java.time.Year.now().getValue();
                if (book.getPublishYear() < 1000 || book.getPublishYear() > currentYear) {
                    return ServiceResult.error("出版年份应在1000年到" + currentYear + "年之间");
                }
            }

            // 页数验证
            if (book.getPages() != null && book.getPages() <= 0) {
                return ServiceResult.error("页数必须大于0");
            }

            // 价格验证
            if (book.getPrice() != null && book.getPrice() < 0) {
                return ServiceResult.error("价格不能为负数");
            }

            if (bookDao.update(book)) {
                return ServiceResult.success(book, "更新图书成功");
            } else {
                return ServiceResult.error("更新图书失败，请稍后重试");
            }

        } catch (Exception e) {
            System.err.println("更新图书失败: " + e.getMessage());
            return ServiceResult.error("更新图书失败，请稍后重试");
        }
    }
    
    /**
     * 删除图书（管理员功能）
     * @param id 图书ID
     * @param operatorRole 操作者角色
     * @return 删除结果
     */
    public ServiceResult<Void> deleteBook(Long id, User.Role operatorRole) {
        // 权限检查
        if (!isAdmin(operatorRole)) {
            return ServiceResult.error("权限不足，只有管理员可以删除图书");
        }
        
        if (id == null) {
            return ServiceResult.error("图书ID不能为空");
        }
        
        try {
            // 检查图书是否存在
            Book book = bookDao.findById(id);
            if (book == null) {
                return ServiceResult.error("图书不存在");
            }
            
            // 检查是否存在未归还的借阅记录（当前借阅）
            if (borrowRecordDao.findCurrentBorrowByBookId(id) != null) {
                return ServiceResult.error("该图书仍有未归还的借阅记录，无法删除");
            }

            if (bookDao.delete(id)) {
                return ServiceResult.success(null, "删除图书成功");
            } else {
                return ServiceResult.error("删除图书失败，请稍后重试");
            }
            
        } catch (Exception e) {
            System.err.println("删除图书失败: " + e.getMessage());
            return ServiceResult.error("删除图书失败，请稍后重试");
        }
    }
    
    /**
     * 更新图书状态
     * @param id 图书ID
     * @param status 新状态
     * @param operatorRole 操作者角色
     * @return 更新结果
     */
    public ServiceResult<Void> updateBookStatus(Long id, Book.Status status, User.Role operatorRole) {
        // 权限检查
        if (!isAdmin(operatorRole)) {
            return ServiceResult.error("权限不足，只有管理员可以修改图书状态");
        }
        
        if (id == null || status == null) {
            return ServiceResult.error("参数不能为空");
        }
        
        try {
            if (bookDao.updateStatus(id, status)) {
                return ServiceResult.success(null, "更新图书状态成功");
            } else {
                return ServiceResult.error("更新图书状态失败，请稍后重试");
            }
            
        } catch (Exception e) {
            System.err.println("更新图书状态失败: " + e.getMessage());
            return ServiceResult.error("更新图书状态失败，请稍后重试");
        }
    }
    
    /**
     * 检查是否为管理员
     */
    private boolean isAdmin(User.Role role) {
        return role == User.Role.ADMIN || role == User.Role.SUPER_ADMIN;
    }
    
    /**
     * 搜索结果封装类
     */
    public static class SearchResult {
        private List<Book> books;
        private int totalCount;
        private int currentPage;
        private int pageSize;
        private int totalPages;
        private boolean hasNext;
        private boolean hasPrevious;
        
        // Getters and Setters
        public List<Book> getBooks() { return books; }
        public void setBooks(List<Book> books) { this.books = books; }
        
        public int getTotalCount() { return totalCount; }
        public void setTotalCount(int totalCount) { this.totalCount = totalCount; }
        
        public int getCurrentPage() { return currentPage; }
        public void setCurrentPage(int currentPage) { this.currentPage = currentPage; }
        
        public int getPageSize() { return pageSize; }
        public void setPageSize(int pageSize) { this.pageSize = pageSize; }
        
        public int getTotalPages() { return totalPages; }
        public void setTotalPages(int totalPages) { this.totalPages = totalPages; }
        
        public boolean isHasNext() { return hasNext; }
        public void setHasNext(boolean hasNext) { this.hasNext = hasNext; }
        
        public boolean isHasPrevious() { return hasPrevious; }
        public void setHasPrevious(boolean hasPrevious) { this.hasPrevious = hasPrevious; }
    }
    
    /**
     * 服务结果封装类
     */
    public static class ServiceResult<T> {
        private boolean success;
        private String message;
        private T data;
        
        private ServiceResult(boolean success, String message, T data) {
            this.success = success;
            this.message = message;
            this.data = data;
        }
        
        public static <T> ServiceResult<T> success(T data, String message) {
            return new ServiceResult<>(true, message, data);
        }
        
        public static <T> ServiceResult<T> error(String message) {
            return new ServiceResult<>(false, message, null);
        }
        
        // Getters
        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public T getData() { return data; }
    }
}
