package com.anylostguducat.librarymanagementsystem.controller;

import com.anylostguducat.librarymanagementsystem.model.BookPurchaseRequest;
import com.anylostguducat.librarymanagementsystem.model.User;
import com.anylostguducat.librarymanagementsystem.service.BookPurchaseRequestService;
import com.anylostguducat.librarymanagementsystem.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * 购书申请控制器
 * 处理学生购书申请和管理员管理功能
 */
public class BookPurchaseRequestController extends HttpServlet {
    
    private BookPurchaseRequestService requestService;
    
    @Override
    public void init() throws ServletException {
        super.init();
        this.requestService = new BookPurchaseRequestService();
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
        if (pathInfo == null) {
            pathInfo = "/";
        }
        
        User currentUser = SessionUtil.getCurrentUser(request);
        
        switch (pathInfo) {
            case "/":
            case "/list":
                if (SessionUtil.isAdmin(request)) {
                    showAdminRequestList(request, response);
                } else {
                    showStudentRequestList(request, response);
                }
                break;
            case "/add":
                // 学生申请页面
                if (currentUser.getRole() == User.Role.STUDENT) {
                    showAddRequestForm(request, response);
                } else {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN, "只有学生可以提交购书申请");
                }
                break;
            case "/view":
                showRequestDetail(request, response);
                break;
            case "/admin":
                // 管理员管理页面
                if (SessionUtil.isAdmin(request)) {
                    showAdminRequestList(request, response);
                } else {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN, "权限不足，只有管理员可以访问此页面");
                }
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                break;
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
        if (pathInfo == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        
        switch (pathInfo) {
            case "/add":
                handleAddRequest(request, response);
                break;
            case "/process":
                handleProcessRequest(request, response);
                break;
            case "/delete":
                handleDeleteRequest(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                break;
        }
    }
    
    /**
     * 显示学生申请表单页面
     */
    private void showAddRequestForm(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        User currentUser = SessionUtil.getCurrentUser(request);
        
        // 检查用户是否可以提交新申请
        BookPurchaseRequestService.ServiceResult<Boolean> canSubmitResult = 
            requestService.canSubmitRequest(currentUser.getId());
        
        request.setAttribute("canSubmit", canSubmitResult.isSuccess() && canSubmitResult.getData());
        request.setAttribute("canSubmitMessage", canSubmitResult.getMessage());
        
        request.getRequestDispatcher("/WEB-INF/views/student/book-request.jsp").forward(request, response);
    }
    
    /**
     * 显示学生的申请列表
     */
    private void showStudentRequestList(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        User currentUser = SessionUtil.getCurrentUser(request);
        
        BookPurchaseRequestService.ServiceResult<List<BookPurchaseRequest>> result = 
            requestService.getUserRequests(currentUser.getId());
        
        if (result.isSuccess()) {
            request.setAttribute("requests", result.getData());
        } else {
            request.setAttribute("error", result.getMessage());
        }
        
        // 获取用户统计信息
        BookPurchaseRequestService.ServiceResult<BookPurchaseRequestService.RequestStats> statsResult = 
            requestService.getUserRequestStats(currentUser.getId());
        
        if (statsResult.isSuccess()) {
            request.setAttribute("stats", statsResult.getData());
        }
        
        request.getRequestDispatcher("/WEB-INF/views/student/book-request-list.jsp").forward(request, response);
    }
    
    /**
     * 显示管理员申请管理页面
     */
    private void showAdminRequestList(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // 权限检查
        if (!SessionUtil.isAdmin(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "权限不足，只有管理员可以访问此页面");
            return;
        }
        
        User currentUser = SessionUtil.getCurrentUser(request);
        
        // 获取分页参数
        String pageStr = request.getParameter("page");
        String pageSizeStr = request.getParameter("pageSize");
        
        int page = 1;
        int pageSize = 10;
        
        try {
            if (pageStr != null && !pageStr.trim().isEmpty()) {
                page = Integer.parseInt(pageStr);
            }
            if (pageSizeStr != null && !pageSizeStr.trim().isEmpty()) {
                pageSize = Integer.parseInt(pageSizeStr);
            }
        } catch (NumberFormatException e) {
            // 使用默认值
        }
        
        // 获取搜索参数
        String title = request.getParameter("title");
        String author = request.getParameter("author");
        String publisher = request.getParameter("publisher");
        String statusStr = request.getParameter("status");
        String userIdStr = request.getParameter("userId");
        
        BookPurchaseRequest.Status status = null;
        Long userId = null;
        
        try {
            if (statusStr != null && !statusStr.trim().isEmpty()) {
                status = BookPurchaseRequest.Status.valueOf(statusStr);
            }
            if (userIdStr != null && !userIdStr.trim().isEmpty()) {
                userId = Long.parseLong(userIdStr);
            }
        } catch (Exception e) {
            // 忽略无效参数
        }
        
        // 执行搜索
        BookPurchaseRequestService.ServiceResult<BookPurchaseRequestService.SearchResult> result;
        
        if (title != null || author != null || publisher != null || status != null || userId != null) {
            result = requestService.searchRequests(title, author, publisher, status, userId, 
                                                  page, pageSize, currentUser.getRole());
        } else {
            result = requestService.getRequestsWithPagination(page, pageSize, currentUser.getRole());
        }
        
        if (result.isSuccess()) {
            request.setAttribute("searchResult", result.getData());
            request.setAttribute("requests", result.getData().getRequests());
        } else {
            request.setAttribute("error", result.getMessage());
        }
        
        // 设置搜索参数到request中，用于页面回显
        request.setAttribute("searchTitle", title);
        request.setAttribute("searchAuthor", author);
        request.setAttribute("searchPublisher", publisher);
        request.setAttribute("searchStatus", statusStr);
        request.setAttribute("searchUserId", userIdStr);
        
        request.getRequestDispatcher("/WEB-INF/views/admin/book-requests.jsp").forward(request, response);
    }
    
    /**
     * 显示申请详情
     */
    private void showRequestDetail(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String requestIdStr = request.getParameter("id");
        if (requestIdStr == null || requestIdStr.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/book-requests");
            return;
        }
        
        try {
            Long requestId = Long.parseLong(requestIdStr);
            User currentUser = SessionUtil.getCurrentUser(request);
            
            BookPurchaseRequestService.ServiceResult<BookPurchaseRequest> result = 
                requestService.getRequestById(requestId, currentUser.getId(), currentUser.getRole());
            
            if (result.isSuccess()) {
                request.setAttribute("purchaseRequest", result.getData());
            } else {
                request.setAttribute("error", result.getMessage());
            }
            
        } catch (NumberFormatException e) {
            request.setAttribute("error", "无效的申请ID");
        }
        
        // 根据用户角色转发到不同页面
        if (SessionUtil.isAdmin(request)) {
            request.getRequestDispatcher("/WEB-INF/views/admin/book-request-detail.jsp").forward(request, response);
        } else {
            request.getRequestDispatcher("/WEB-INF/views/student/book-request-detail.jsp").forward(request, response);
        }
    }

    /**
     * 处理添加申请请求
     */
    private void handleAddRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User currentUser = SessionUtil.getCurrentUser(request);

        // 只有学生可以提交申请
        if (currentUser.getRole() != User.Role.STUDENT) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "只有学生可以提交购书申请");
            return;
        }

        // 获取表单参数
        String title = request.getParameter("title");
        String publisher = request.getParameter("publisher");
        String author = request.getParameter("author");
        String isbn = request.getParameter("isbn");

        // 调用服务层创建申请
        BookPurchaseRequestService.ServiceResult<BookPurchaseRequest> result =
            requestService.createRequest(currentUser.getId(), title, publisher, author, isbn);

        if (result.isSuccess()) {
            request.getSession().setAttribute("successMessage", result.getMessage());
            response.sendRedirect(request.getContextPath() + "/book-requests");
        } else {
            request.getSession().setAttribute("errorMessage", result.getMessage());
            response.sendRedirect(request.getContextPath() + "/book-requests/add");
        }
    }

    /**
     * 处理管理员处理申请请求
     */
    private void handleProcessRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 权限检查
        if (!SessionUtil.isAdmin(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "权限不足，只有管理员可以处理申请");
            return;
        }

        User currentUser = SessionUtil.getCurrentUser(request);

        // 获取表单参数
        String requestIdStr = request.getParameter("requestId");
        String statusStr = request.getParameter("status");
        String adminComment = request.getParameter("adminComment");

        if (requestIdStr == null || requestIdStr.trim().isEmpty()) {
            request.getSession().setAttribute("errorMessage", "申请ID不能为空");
            response.sendRedirect(request.getContextPath() + "/book-requests/admin");
            return;
        }

        if (statusStr == null || statusStr.trim().isEmpty()) {
            request.getSession().setAttribute("errorMessage", "处理状态不能为空");
            response.sendRedirect(request.getContextPath() + "/book-requests/admin");
            return;
        }

        try {
            Long requestId = Long.parseLong(requestIdStr);
            BookPurchaseRequest.Status status = BookPurchaseRequest.Status.valueOf(statusStr);

            BookPurchaseRequestService.ServiceResult<BookPurchaseRequest> result =
                requestService.processRequest(requestId, status, adminComment, currentUser.getId(), currentUser.getRole());

            if (result.isSuccess()) {
                request.getSession().setAttribute("successMessage", result.getMessage());
            } else {
                request.getSession().setAttribute("errorMessage", result.getMessage());
            }

        } catch (NumberFormatException e) {
            request.getSession().setAttribute("errorMessage", "无效的申请ID");
        } catch (IllegalArgumentException e) {
            request.getSession().setAttribute("errorMessage", "无效的处理状态");
        }

        response.sendRedirect(request.getContextPath() + "/book-requests/admin");
    }

    /**
     * 处理删除申请请求
     */
    private void handleDeleteRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User currentUser = SessionUtil.getCurrentUser(request);

        String requestIdStr = request.getParameter("requestId");
        if (requestIdStr == null || requestIdStr.trim().isEmpty()) {
            request.getSession().setAttribute("errorMessage", "申请ID不能为空");
            response.sendRedirect(request.getContextPath() + "/book-requests");
            return;
        }

        try {
            Long requestId = Long.parseLong(requestIdStr);

            BookPurchaseRequestService.ServiceResult<Boolean> result =
                requestService.deleteRequest(requestId, currentUser.getId(), currentUser.getRole());

            if (result.isSuccess()) {
                request.getSession().setAttribute("successMessage", result.getMessage());
            } else {
                request.getSession().setAttribute("errorMessage", result.getMessage());
            }

        } catch (NumberFormatException e) {
            request.getSession().setAttribute("errorMessage", "无效的申请ID");
        }

        // 根据用户角色重定向到不同页面
        if (SessionUtil.isAdmin(request)) {
            response.sendRedirect(request.getContextPath() + "/book-requests/admin");
        } else {
            response.sendRedirect(request.getContextPath() + "/book-requests");
        }
    }
}
