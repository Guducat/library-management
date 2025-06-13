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
 * 图书检索控制器
 * 处理图书搜索相关请求
 */
public class BookSearchController extends HttpServlet {

    private BookService bookService;
    private CategoryService categoryService;
    
    @Override
    public void init() throws ServletException {
        super.init();
        this.bookService = new BookService();
        categoryService = new CategoryService();
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // 检查用户是否已登录
        if (!SessionUtil.isLoggedIn(request)) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }
        
        String pathInfo = request.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            showSearchPage(request, response);
        } else {
            switch (pathInfo) {
                case "/api/categories":
                    getCategories(request, response);
                    break;
                case "/detail":
                    showBookDetail(request, response);
                    break;
                default:
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    break;
            }
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // 检查用户是否已登录
        if (!SessionUtil.isLoggedIn(request)) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }
        
        String pathInfo = request.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            handleSearch(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }
    
    /**
     * 显示搜索页面
     */
    private void showSearchPage(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 获取所有分类用于下拉选择
        CategoryService.ServiceResult<List<String>> categoriesResult = categoryService.getAllCategories();
        if (categoriesResult.isSuccess()) {
            request.setAttribute("categories", categoriesResult.getData());
        }

        // 获取搜索参数
        String title = request.getParameter("title");
        String author = request.getParameter("author");
        String isbn = request.getParameter("isbn");
        String category = request.getParameter("category");
        String keyword = request.getParameter("keyword");
        String pageStr = request.getParameter("page");

        // 检查是否有搜索参数或分页参数
        boolean hasSearchParams = hasSearchParams(title, author, isbn, category, keyword);
        boolean hasPageParam = pageStr != null && !pageStr.trim().isEmpty();

        // 如果有搜索参数或分页参数，或者是首次访问（执行默认搜索显示所有图书）
        if (hasSearchParams || hasPageParam || (!hasSearchParams && !hasPageParam)) {
            performSearch(request, response, title, author, isbn, category, keyword, pageStr);
        }

        request.getRequestDispatcher("/WEB-INF/views/books/search.jsp").forward(request, response);
    }
    
    /**
     * 处理搜索请求
     */
    private void handleSearch(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String title = request.getParameter("title");
        String author = request.getParameter("author");
        String isbn = request.getParameter("isbn");
        String category = request.getParameter("category");
        String keyword = request.getParameter("keyword");
        String pageStr = request.getParameter("page");
        
        performSearch(request, response, title, author, isbn, category, keyword, pageStr);
        
        // 获取所有分类用于下拉选择
        CategoryService.ServiceResult<List<String>> categoriesResult = categoryService.getAllCategories();
        if (categoriesResult.isSuccess()) {
            request.setAttribute("categories", categoriesResult.getData());
        }
        
        request.getRequestDispatcher("/WEB-INF/views/books/search.jsp").forward(request, response);
    }
    
    /**
     * 执行搜索
     */
    private void performSearch(HttpServletRequest request, HttpServletResponse response,
                              String title, String author, String isbn, String category,
                              String keyword, String pageStr) {

        int page = 1;
        try {
            if (pageStr != null && !pageStr.trim().isEmpty()) {
                page = Integer.parseInt(pageStr);
            }
        } catch (NumberFormatException e) {
            page = 1;
        }

        int pageSize = 10; // 每页显示10条记录

        // 执行搜索（包括空条件搜索，显示所有图书）
        BookService.ServiceResult<BookService.SearchResult> result =
            bookService.searchBooks(title, author, isbn, category, keyword, page, pageSize);

        if (result.isSuccess()) {
            BookService.SearchResult searchResult = result.getData();
            request.setAttribute("searchResult", searchResult);
            request.setAttribute("books", searchResult.getBooks());

            // 设置分页信息
            request.setAttribute("currentPage", searchResult.getCurrentPage());
            request.setAttribute("totalPages", searchResult.getTotalPages());
            request.setAttribute("totalCount", searchResult.getTotalCount());
            request.setAttribute("hasNext", searchResult.isHasNext());
            request.setAttribute("hasPrevious", searchResult.isHasPrevious());

            // 构建分页URL参数
            StringBuilder urlParams = new StringBuilder();
            try {
                if (title != null && !title.trim().isEmpty()) {
                    urlParams.append("&title=").append(java.net.URLEncoder.encode(title, "UTF-8"));
                }
                if (author != null && !author.trim().isEmpty()) {
                    urlParams.append("&author=").append(java.net.URLEncoder.encode(author, "UTF-8"));
                }
                if (isbn != null && !isbn.trim().isEmpty()) {
                    urlParams.append("&isbn=").append(java.net.URLEncoder.encode(isbn, "UTF-8"));
                }
                if (category != null && !category.trim().isEmpty()) {
                    urlParams.append("&category=").append(java.net.URLEncoder.encode(category, "UTF-8"));
                }
                if (keyword != null && !keyword.trim().isEmpty()) {
                    urlParams.append("&keyword=").append(java.net.URLEncoder.encode(keyword, "UTF-8"));
                }
            } catch (java.io.UnsupportedEncodingException e) {
                // UTF-8编码异常，使用原始参数
                System.err.println("URL编码失败: " + e.getMessage());
            }

            request.setAttribute("urlParams", urlParams.toString());

        } else {
            request.setAttribute("error", result.getMessage());
        }

        // 保持搜索条件（包括空值，用于表单回显）
        request.setAttribute("searchTitle", title != null ? title : "");
        request.setAttribute("searchAuthor", author != null ? author : "");
        request.setAttribute("searchIsbn", isbn != null ? isbn : "");
        request.setAttribute("searchCategory", category != null ? category : "");
        request.setAttribute("searchKeyword", keyword != null ? keyword : "");
    }
    
    /**
     * 获取所有分类（AJAX接口）
     */
    private void getCategories(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        CategoryService.ServiceResult<List<String>> result = categoryService.getAllCategories();
        
        if (result.isSuccess()) {
            StringBuilder json = new StringBuilder();
            json.append("{\"success\": true, \"data\": [");
            
            List<String> categories = result.getData();
            for (int i = 0; i < categories.size(); i++) {
                if (i > 0) json.append(", ");
                json.append("\"").append(categories.get(i).replace("\"", "\\\"")).append("\"");
            }
            
            json.append("]}");
            response.getWriter().write(json.toString());
        } else {
            String errorJson = String.format("{\"success\": false, \"message\": \"%s\"}", 
                                           result.getMessage().replace("\"", "\\\""));
            response.getWriter().write(errorJson);
        }
    }
    
    /**
     * 显示图书详情
     */
    private void showBookDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String bookIdStr = request.getParameter("id");
        if (bookIdStr == null || bookIdStr.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/books/search");
            return;
        }

        try {
            Long bookId = Long.parseLong(bookIdStr);
            BookService.ServiceResult<Book> result = bookService.getBookById(bookId);

            if (result.isSuccess()) {
                request.setAttribute("book", result.getData());
                request.setAttribute("currentUser", SessionUtil.getCurrentUser(request));
            } else {
                request.setAttribute("error", result.getMessage());
            }

        } catch (NumberFormatException e) {
            request.setAttribute("error", "无效的图书ID");
        }

        request.getRequestDispatcher("/WEB-INF/views/books/book-detail.jsp").forward(request, response);
    }

    /**
     * 检查是否有搜索参数
     */
    private boolean hasSearchParams(String title, String author, String isbn, String category, String keyword) {
        return (title != null && !title.trim().isEmpty()) ||
               (author != null && !author.trim().isEmpty()) ||
               (isbn != null && !isbn.trim().isEmpty()) ||
               (category != null && !category.trim().isEmpty()) ||
               (keyword != null && !keyword.trim().isEmpty());
    }
}
