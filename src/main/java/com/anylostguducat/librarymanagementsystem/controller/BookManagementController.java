package com.anylostguducat.librarymanagementsystem.controller;

import com.anylostguducat.librarymanagementsystem.model.Book;
import com.anylostguducat.librarymanagementsystem.model.User;
import com.anylostguducat.librarymanagementsystem.service.BookService;
import com.anylostguducat.librarymanagementsystem.service.CategoryService;
import com.anylostguducat.librarymanagementsystem.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * 图书管理控制器
 * 处理管理员的图书管理功能
 */
public class BookManagementController extends HttpServlet {

    private final BookService bookService = new BookService();
    private final CategoryService categoryService = new CategoryService();
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // 权限检查
        if (!SessionUtil.isAdmin(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "权限不足，只有管理员可以访问此页面");
            return;
        }
        
        String pathInfo = request.getPathInfo();
        if (pathInfo == null) {
            pathInfo = "/";
        }
        
        switch (pathInfo) {
            case "/":
            case "/list":
                showBookList(request, response);
                break;
            case "/view":
                showBookDetail(request, response);
                break;
            case "/add":
                showAddBookForm(request, response);
                break;
            case "/edit":
                showEditBookForm(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                break;
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // 权限检查
        if (!SessionUtil.isAdmin(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "权限不足");
            return;
        }
        
        String pathInfo = request.getPathInfo();
        if (pathInfo == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        
        switch (pathInfo) {
            case "/add":
                handleAddBook(request, response);
                break;
            case "/edit":
                handleEditBook(request, response);
                break;
            case "/delete":
                handleDeleteBook(request, response);
                break;
            case "/update-status":
                handleUpdateBookStatus(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                break;
        }
    }
    
    /**
     * 显示图书列表
     */
    private void showBookList(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // 获取搜索参数
        String title = request.getParameter("title");
        String author = request.getParameter("author");
        String category = request.getParameter("category");
        String keyword = request.getParameter("keyword");
        
        // 获取分页参数
        int page = 1;
        int pageSize = 10;
        try {
            String pageStr = request.getParameter("page");
            if (pageStr != null) {
                page = Integer.parseInt(pageStr);
            }
            String pageSizeStr = request.getParameter("pageSize");
            if (pageSizeStr != null) {
                pageSize = Integer.parseInt(pageSizeStr);
            }
        } catch (NumberFormatException e) {
            // 使用默认值
        }
        
        // 执行搜索
        BookService.ServiceResult<BookService.SearchResult> result = 
            bookService.searchBooks(title, author, null, category, keyword, page, pageSize);
        
        if (result.isSuccess()) {
            request.setAttribute("searchResult", result.getData());
            request.setAttribute("books", result.getData().getBooks());
        } else {
            request.setAttribute("error", result.getMessage());
        }
        
        // 获取所有分类用于筛选
        CategoryService.ServiceResult<List<String>> categoriesResult = categoryService.getAllCategories();
        if (categoriesResult.isSuccess()) {
            request.setAttribute("categories", categoriesResult.getData());
        }
        
        // 设置搜索参数用于表单回显
        request.setAttribute("searchTitle", title);
        request.setAttribute("searchAuthor", author);
        request.setAttribute("searchCategory", category);
        request.setAttribute("searchKeyword", keyword);
        request.setAttribute("currentPage", page);
        request.setAttribute("pageSize", pageSize);
        
        request.getRequestDispatcher("/WEB-INF/views/admin/book-management.jsp").forward(request, response);
    }
    
    /**
     * 显示图书详情
     */
    private void showBookDetail(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String bookIdStr = request.getParameter("id");
        if (bookIdStr == null || bookIdStr.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/admin/books");
            return;
        }
        
        try {
            Long bookId = Long.parseLong(bookIdStr);
            BookService.ServiceResult<Book> result = bookService.getBookById(bookId);
            
            if (result.isSuccess()) {
                request.setAttribute("book", result.getData());
            } else {
                request.setAttribute("error", result.getMessage());
            }
            
        } catch (NumberFormatException e) {
            request.setAttribute("error", "无效的图书ID");
        }
        
        request.getRequestDispatcher("/WEB-INF/views/admin/book-detail.jsp").forward(request, response);
    }
    
    /**
     * 显示添加图书表单
     */
    private void showAddBookForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 获取所有分类用于下拉选择
        CategoryService.ServiceResult<List<String>> categoriesResult = categoryService.getAllCategories();
        if (categoriesResult.isSuccess()) {
            request.setAttribute("categories", categoriesResult.getData());
        }

        request.getRequestDispatcher("/WEB-INF/views/admin/book-add.jsp").forward(request, response);
    }
    
    /**
     * 显示编辑图书表单
     */
    private void showEditBookForm(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String bookIdStr = request.getParameter("id");
        if (bookIdStr == null || bookIdStr.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/admin/books");
            return;
        }
        
        try {
            Long bookId = Long.parseLong(bookIdStr);
            BookService.ServiceResult<Book> result = bookService.getBookById(bookId);
            
            if (result.isSuccess()) {
                Book book = result.getData();
                request.setAttribute("book", book);

                // 获取所有分类用于下拉选择
                BookService.ServiceResult<List<String>> categoriesResult = bookService.getAllCategories();
                if (categoriesResult.isSuccess()) {
                    List<String> categories = categoriesResult.getData();
                    request.setAttribute("categories", categories);

                    // 检查当前分类是否在预定义分类中，如果不在则作为自定义分类
                    String currentCategory = book.getCategory();
                    if (currentCategory != null && !currentCategory.trim().isEmpty()) {
                        boolean isStandardCategory = categories.contains(currentCategory) ||
                                                   isStandardCategory(currentCategory);
                        if (!isStandardCategory) {
                            request.setAttribute("customCategory", currentCategory);
                        }
                    }
                }

                request.getRequestDispatcher("/WEB-INF/views/admin/book-edit.jsp").forward(request, response);
            } else {
                request.getSession().setAttribute("errorMessage", result.getMessage());
                response.sendRedirect(request.getContextPath() + "/admin/books");
            }
            
        } catch (NumberFormatException e) {
            request.getSession().setAttribute("errorMessage", "无效的图书ID");
            response.sendRedirect(request.getContextPath() + "/admin/books");
        }
    }
    
    /**
     * 处理添加图书
     */
    private void handleAddBook(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String isbn = request.getParameter("isbn");
        String title = request.getParameter("title");
        String author = request.getParameter("author");
        String category = request.getParameter("category");
        String location = request.getParameter("location");
        String publisher = request.getParameter("publisher");
        String publishYearStr = request.getParameter("publishYear");
        String pagesStr = request.getParameter("pages");
        String priceStr = request.getParameter("price");

        // 创建图书对象
        Book book = new Book(isbn, title, author, category, location);

        // 设置新增字段
        if (publisher != null && !publisher.trim().isEmpty()) {
            book.setPublisher(publisher.trim());
        }

        if (publishYearStr != null && !publishYearStr.trim().isEmpty()) {
            try {
                book.setPublishYear(Integer.parseInt(publishYearStr));
            } catch (NumberFormatException e) {
                request.getSession().setAttribute("errorMessage", "出版年份格式不正确");
                response.sendRedirect(request.getContextPath() + "/admin/books/add");
                return;
            }
        }

        if (pagesStr != null && !pagesStr.trim().isEmpty()) {
            try {
                book.setPages(Integer.parseInt(pagesStr));
            } catch (NumberFormatException e) {
                request.getSession().setAttribute("errorMessage", "页数格式不正确");
                response.sendRedirect(request.getContextPath() + "/admin/books/add");
                return;
            }
        }

        if (priceStr != null && !priceStr.trim().isEmpty()) {
            try {
                book.setPrice(Double.parseDouble(priceStr));
            } catch (NumberFormatException e) {
                request.getSession().setAttribute("errorMessage", "价格格式不正确");
                response.sendRedirect(request.getContextPath() + "/admin/books/add");
                return;
            }
        }

        User.Role currentUserRole = SessionUtil.getCurrentUserRole(request);
        BookService.ServiceResult<Book> result = bookService.createBook(book, currentUserRole);

        if (result.isSuccess()) {
            request.getSession().setAttribute("successMessage", "图书添加成功");
        } else {
            request.getSession().setAttribute("errorMessage", result.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/admin/books");
    }
    
    /**
     * 处理编辑图书
     */
    private void handleEditBook(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String bookIdStr = request.getParameter("id");
        String isbn = request.getParameter("isbn");
        String title = request.getParameter("title");
        String author = request.getParameter("author");
        String category = request.getParameter("category");
        String location = request.getParameter("location");
        String publisher = request.getParameter("publisher");
        String publishYearStr = request.getParameter("publishYear");
        String pagesStr = request.getParameter("pages");
        String priceStr = request.getParameter("price");
        String customCategory = request.getParameter("customCategory");
        String isDamagedStr = request.getParameter("isDamaged");

        if (bookIdStr == null || bookIdStr.trim().isEmpty()) {
            request.getSession().setAttribute("errorMessage", "图书ID不能为空");
            response.sendRedirect(request.getContextPath() + "/admin/books");
            return;
        }

        try {
            Long bookId = Long.parseLong(bookIdStr);

            // 获取现有图书信息
            BookService.ServiceResult<Book> getResult = bookService.getBookById(bookId);
            if (!getResult.isSuccess()) {
                request.getSession().setAttribute("errorMessage", "图书不存在");
                response.sendRedirect(request.getContextPath() + "/admin/books");
                return;
            }

            // 更新图书信息
            Book book = getResult.getData();
            book.setIsbn(isbn);
            book.setTitle(title);
            book.setAuthor(author);

            // 处理分类：优先使用自定义分类
            if (customCategory != null && !customCategory.trim().isEmpty()) {
                book.setCategory(customCategory.trim());
            } else {
                book.setCategory(category);
            }

            book.setLocation(location);

            // 设置新增字段
            if (publisher != null && !publisher.trim().isEmpty()) {
                book.setPublisher(publisher.trim());
            } else {
                book.setPublisher(null);
            }

            if (publishYearStr != null && !publishYearStr.trim().isEmpty()) {
                try {
                    book.setPublishYear(Integer.parseInt(publishYearStr));
                } catch (NumberFormatException e) {
                    request.getSession().setAttribute("errorMessage", "出版年份格式不正确");
                    response.sendRedirect(request.getContextPath() + "/admin/books/edit?id=" + bookId);
                    return;
                }
            } else {
                book.setPublishYear(null);
            }

            if (pagesStr != null && !pagesStr.trim().isEmpty()) {
                try {
                    book.setPages(Integer.parseInt(pagesStr));
                } catch (NumberFormatException e) {
                    request.getSession().setAttribute("errorMessage", "页数格式不正确");
                    response.sendRedirect(request.getContextPath() + "/admin/books/edit?id=" + bookId);
                    return;
                }
            } else {
                book.setPages(null);
            }

            if (priceStr != null && !priceStr.trim().isEmpty()) {
                try {
                    book.setPrice(Double.parseDouble(priceStr));
                } catch (NumberFormatException e) {
                    request.getSession().setAttribute("errorMessage", "价格格式不正确");
                    response.sendRedirect(request.getContextPath() + "/admin/books/edit?id=" + bookId);
                    return;
                }
            } else {
                book.setPrice(null);
            }

            // 处理损毁状态
            if ("true".equals(isDamagedStr)) {
                book.setStatus(Book.Status.DAMAGED);
            } else {
                // 如果取消损毁状态，恢复为可借阅状态
                if (book.getStatus() == Book.Status.DAMAGED) {
                    book.setStatus(Book.Status.AVAILABLE);
                }
            }

            User.Role currentUserRole = SessionUtil.getCurrentUserRole(request);
            BookService.ServiceResult<Book> result = bookService.updateBook(book, currentUserRole);

            if (result.isSuccess()) {
                request.getSession().setAttribute("successMessage", "图书信息更新成功");
            } else {
                request.getSession().setAttribute("errorMessage", result.getMessage());
            }

        } catch (NumberFormatException e) {
            request.getSession().setAttribute("errorMessage", "无效的图书ID");
        }

        response.sendRedirect(request.getContextPath() + "/admin/books");
    }
    
    /**
     * 处理删除图书
     */
    private void handleDeleteBook(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String bookIdStr = request.getParameter("id");
        
        if (bookIdStr == null || bookIdStr.trim().isEmpty()) {
            request.getSession().setAttribute("errorMessage", "图书ID不能为空");
            response.sendRedirect(request.getContextPath() + "/admin/books");
            return;
        }
        
        try {
            Long bookId = Long.parseLong(bookIdStr);
            User.Role currentUserRole = SessionUtil.getCurrentUserRole(request);
            
            BookService.ServiceResult<Void> result = bookService.deleteBook(bookId, currentUserRole);
            
            if (result.isSuccess()) {
                request.getSession().setAttribute("successMessage", "图书删除成功");
            } else {
                request.getSession().setAttribute("errorMessage", result.getMessage());
            }
            
        } catch (NumberFormatException e) {
            request.getSession().setAttribute("errorMessage", "无效的图书ID");
        }
        
        response.sendRedirect(request.getContextPath() + "/admin/books");
    }
    
    /**
     * 处理更新图书状态
     */
    private void handleUpdateBookStatus(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String bookIdStr = request.getParameter("bookId");
        String statusStr = request.getParameter("status");
        
        if (bookIdStr == null || statusStr == null) {
            request.getSession().setAttribute("errorMessage", "参数缺失");
            response.sendRedirect(request.getContextPath() + "/admin/books");
            return;
        }
        
        try {
            Long bookId = Long.parseLong(bookIdStr);
            Book.Status status = Book.Status.valueOf(statusStr);
            User.Role currentUserRole = SessionUtil.getCurrentUserRole(request);
            
            BookService.ServiceResult<Void> result = bookService.updateBookStatus(bookId, status, currentUserRole);
            
            if (result.isSuccess()) {
                request.getSession().setAttribute("successMessage", "图书状态更新成功");
            } else {
                request.getSession().setAttribute("errorMessage", result.getMessage());
            }
            
        } catch (Exception e) {
            request.getSession().setAttribute("errorMessage", "操作失败：" + e.getMessage());
        }
        
        response.sendRedirect(request.getContextPath() + "/admin/books");
    }

    /**
     * 检查是否为标准分类
     */
    private boolean isStandardCategory(String category) {
        if (category == null) return false;

        // 预定义的标准分类
        String[] standardCategories = {
            "计算机科学", "文学", "历史", "哲学", "艺术", "科学", "技术", "医学",
            "法律", "经济", "管理", "教育", "心理学", "社会学", "政治学", "数学",
            "物理", "化学", "生物", "地理", "语言学", "新闻传播", "体育", "音乐"
        };

        for (String standardCategory : standardCategories) {
            if (standardCategory.equals(category)) {
                return true;
            }
        }
        return false;
    }
}
