package com.anylostguducat.librarymanagementsystem.controller;

import com.anylostguducat.librarymanagementsystem.model.BorrowRecord;
import com.anylostguducat.librarymanagementsystem.model.User;
import com.anylostguducat.librarymanagementsystem.service.BorrowRecordService;
import com.anylostguducat.librarymanagementsystem.service.UserService;
import com.anylostguducat.librarymanagementsystem.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * 借阅管理控制器
 * 处理管理员的借阅管理功能
 */
public class BorrowManagementController extends HttpServlet {

    private final BorrowRecordService borrowRecordService = new BorrowRecordService();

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
                showBorrowList(request, response);
                break;
            case "/overdue":
                showOverdueList(request, response);
                break;
            case "/statistics":
                showStatistics(request, response);
                break;
            case "/detail":
                showBorrowDetail(request, response);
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
            case "/confirm-borrow":
                handleConfirmBorrow(request, response);
                break;
            case "/return-book":
                handleReturnBook(request, response);
                break;
            case "/cancel-reservation":
                handleCancelReservation(request, response);
                break;
            case "/check-damaged":
                handleCheckDamagedBooks(request, response);
                break;
            case "/damaged-records":
                handleGetDamagedRecords(request, response);
                break;
            case "/mark-compensated":
                handleMarkAsCompensated(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                break;
        }
    }

    /**
     * 显示借阅记录列表
     */
    private void showBorrowList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 获取搜索参数
        String userIdStr = request.getParameter("userId");
        // 兼容学号参数命名：studentId 或 student_id
        String studentIdStr = request.getParameter("studentId");
        if (studentIdStr == null || studentIdStr.trim().isEmpty()) {
            studentIdStr = request.getParameter("student_id");
        }
        // 如果 studentId 为空而 userId 有值，则用学号作为输入源
        if (studentIdStr != null && !studentIdStr.trim().isEmpty()) {
            userIdStr = studentIdStr.trim();
        }

        String bookIdStr = request.getParameter("bookId");
        String startDate = request.getParameter("startDate");
        String endDate = request.getParameter("endDate");
        String status = request.getParameter("status"); // current, history, reservation, overdue
        // 默认显示当前借阅记录
        status = getEffectiveStatus(status);

        // 获取分页参数
        int page = 1;
        int pageSize = 20;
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

        Long userId = null;
        Long bookId = null;

        // 处理用户搜索（表单为“学号”，优先按学号解析，找不到再尝试按用户ID）
        if (userIdStr != null && !userIdStr.trim().isEmpty()) {
            String q = userIdStr.trim();
            // 先按学号查找
            UserService userService = new UserService();
            UserService.ServiceResult<User> userResult = userService.getUserByStudentId(q);
            if (userResult.isSuccess() && userResult.getData() != null) {
                userId = userResult.getData().getId();
                System.out.println("用户搜索：学号 " + q + " => 用户ID " + userId);
            } else {
                // 若学号不存在，再尝试把输入当作用户ID
                try {
                    userId = Long.parseLong(q);
                    System.out.println("用户搜索：直接使用用户ID " + userId);
                } catch (NumberFormatException e) {
                    System.out.println("用户搜索：未找到学号 " + q + " 对应的用户，且不是有效的用户ID");
                    request.setAttribute("userSearchError", "未找到学号为 " + q + " 的用户");
                }
            }
        }

        // 处理图书ID
        try {
            if (bookIdStr != null && !bookIdStr.trim().isEmpty()) {
                bookId = Long.parseLong(bookIdStr);
            }
        } catch (NumberFormatException e) {
            // 忽略无效的图书ID
        }

        // 获取记录（如存在任一筛选条件则统一使用搜索接口）
        BorrowRecordService.ServiceResult<List<BorrowRecord>> result = null;
        User.Role currentUserRole = SessionUtil.getCurrentUserRole(request);

        boolean hasFilters = (userId != null) || (bookId != null) ||
                (startDate != null && !startDate.trim().isEmpty()) ||
                (endDate != null && !endDate.trim().isEmpty()) ||
                (request.getParameter("status") != null && !request.getParameter("status").trim().isEmpty());

        if (hasFilters) {
            String searchStatus = (status == null || status.trim().isEmpty()) ? "all" : status;
            result = borrowRecordService.searchRecords(
                    userId, bookId, startDate, endDate, searchStatus,
                    page, pageSize, SessionUtil.getCurrentUserId(request), currentUserRole
            );
        } else {
            if ("current".equals(status)) {
                if (userId != null) {
                    result = borrowRecordService.getCurrentBorrows(userId, SessionUtil.getCurrentUserId(request), currentUserRole);
                } else {
                    // 管理员查看所有当前借阅记录
                    result = borrowRecordService.getAllCurrentBorrows(SessionUtil.getCurrentUserId(request), currentUserRole);
                }
            } else if ("history".equals(status)) {
                if (userId != null) {
                    result = borrowRecordService.getBorrowHistory(userId, SessionUtil.getCurrentUserId(request), currentUserRole);
                } else {
                    // 管理员查看所有借阅历史
                    result = borrowRecordService.getAllBorrowHistory(SessionUtil.getCurrentUserId(request), currentUserRole);
                }
            } else if ("reservation".equals(status)) {
                if (userId != null) {
                    result = borrowRecordService.getReservations(userId, SessionUtil.getCurrentUserId(request), currentUserRole);
                } else {
                    // 管理员查看所有预约记录
                    result = borrowRecordService.getAllReservations(SessionUtil.getCurrentUserId(request), currentUserRole);
                }
            } else {
                // 默认显示所有预约记录（管理员最常用的功能）
                if (currentUserRole == User.Role.ADMIN || currentUserRole == User.Role.SUPER_ADMIN) {
                    result = borrowRecordService.getAllReservations(SessionUtil.getCurrentUserId(request), currentUserRole);
                } else {
                    result = BorrowRecordService.ServiceResult.success(new ArrayList<>(), "请使用搜索功能查看记录");
                }
            }
        }

        if (result != null && result.isSuccess()) {
            request.setAttribute("borrowRecords", result.getData());
        } else if (result != null) {
            request.setAttribute("error", result.getMessage());
        }

        // 设置搜索参数用于表单回显
        request.setAttribute("searchUserId", userIdStr);
        request.setAttribute("searchBookId", bookIdStr);
        request.setAttribute("searchStartDate", startDate);
        request.setAttribute("searchEndDate", endDate);
        request.setAttribute("searchStatus", status);
        request.setAttribute("currentPage", page);
        request.setAttribute("pageSize", pageSize);

        request.getRequestDispatcher("/WEB-INF/views/admin/borrow-management.jsp").forward(request, response);
    }

    /**
     * 显示逾期记录列表
     */
    private void showOverdueList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 暂时显示提示信息，逾期记录功能需要进一步实现
        request.setAttribute("message", "逾期记录功能正在开发中，请通过主列表查看相关记录");

        request.getRequestDispatcher("/WEB-INF/views/admin/overdue-management.jsp").forward(request, response);
    }

    /**
     * 显示借阅统计
     */
    private void showStatistics(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 仅管理员可查看统计（双重保险）
        if (!SessionUtil.isAdmin(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "权限不足，只有管理员可以访问统计");
            return;
        }

        User.Role role = SessionUtil.getCurrentUserRole(request);
        Long currentUserId = SessionUtil.getCurrentUserId(request);

        int currentBorrowCount = 0;
        int historyBorrowCount = 0;
        int reservationCount = 0;
        int overdueCount = 0;

        // 聚合现有服务结果（不新增DAO方法）
        var currentResult = borrowRecordService.getAllCurrentBorrows(currentUserId, role);
        if (currentResult != null && currentResult.isSuccess() && currentResult.getData() != null) {
            currentBorrowCount = currentResult.getData().size();
            // 逾期 = 当前借阅中 isOverdue()
            for (var r : currentResult.getData()) {
                if (r != null && r.isOverdue()) overdueCount++;
            }
        }

        var historyResult = borrowRecordService.getAllBorrowHistory(currentUserId, role);
        if (historyResult != null && historyResult.isSuccess() && historyResult.getData() != null) {
            historyBorrowCount = historyResult.getData().size();
        }

        var reservationResult = borrowRecordService.getAllReservations(currentUserId, role);
        if (reservationResult != null && reservationResult.isSuccess() && reservationResult.getData() != null) {
            reservationCount = reservationResult.getData().size();
        }

        request.setAttribute("currentBorrowCount", currentBorrowCount);
        request.setAttribute("historyBorrowCount", historyBorrowCount);
        request.setAttribute("reservationCount", reservationCount);
        request.setAttribute("overdueCount", overdueCount);

        request.getRequestDispatcher("/WEB-INF/views/admin/borrow-statistics.jsp").forward(request, response);
    }

    /**
     * 显示借阅记录详情
     */
    private void showBorrowDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String recordIdStr = request.getParameter("id");
        if (recordIdStr == null || recordIdStr.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/admin/borrows");
            return;
        }

        try {
            Long recordId = Long.parseLong(recordIdStr);
            User currentUser = SessionUtil.getCurrentUser(request);

            // 获取借阅记录详情
            BorrowRecordService.ServiceResult<BorrowRecord> result =
                borrowRecordService.getBorrowRecordById(recordId, currentUser.getId(), currentUser.getRole());

            if (result.isSuccess()) {
                BorrowRecord record = result.getData();
                request.setAttribute("borrowRecord", record);

                // 兼容 JSTL fmt:formatDate（需要 java.util.Date），将 LocalDateTime 转换为 Date
                java.time.ZoneId zone = java.time.ZoneId.systemDefault();
                if (record.getReserveTime() != null) {
                    request.setAttribute("reserveTimeDate", java.util.Date.from(record.getReserveTime().atZone(zone).toInstant()));
                }
                if (record.getBorrowTime() != null) {
                    request.setAttribute("borrowTimeDate", java.util.Date.from(record.getBorrowTime().atZone(zone).toInstant()));
                }
                if (record.getReturnTime() != null) {
                    request.setAttribute("returnTimeDate", java.util.Date.from(record.getReturnTime().atZone(zone).toInstant()));
                }
                if (record.getActualReturnTime() != null) {
                    request.setAttribute("actualReturnTimeDate", java.util.Date.from(record.getActualReturnTime().atZone(zone).toInstant()));
                }

                // 设置当前时间用于时间比较(转换为Date)
                request.setAttribute("now",
                    java.util.Date.from(java.time.LocalDateTime.now()
                        .atZone(java.time.ZoneId.systemDefault())
                        .toInstant()));

            } else {
                request.setAttribute("error", result.getMessage());
            }

        } catch (NumberFormatException e) {
            request.setAttribute("error", "借阅记录ID格式错误");
        } catch (Exception e) {
            System.err.println("获取借阅记录详情失败: " + e.getMessage());
            request.setAttribute("error", "获取借阅记录详情失败，请稍后重试");
        }

        request.getRequestDispatcher("/WEB-INF/views/admin/borrow-detail.jsp").forward(request, response);
    }

    /**
     * 处理确认借书
     */
    private void handleConfirmBorrow(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String recordIdStr = request.getParameter("recordId");

        if (recordIdStr == null || recordIdStr.trim().isEmpty()) {
            request.getSession().setAttribute("errorMessage", "记录ID不能为空");
            response.sendRedirect(request.getContextPath() + "/admin/borrows");
            return;
        }

        try {
            Long recordId = Long.parseLong(recordIdStr);
            User currentUser = SessionUtil.getCurrentUser(request);

            // 调用BorrowRecordService的确认借阅方法
            BorrowRecordService.ServiceResult<BorrowRecord> result =
                borrowRecordService.confirmBorrow(recordId, currentUser.getId(), currentUser.getRole());

            if (result.isSuccess()) {
                request.getSession().setAttribute("successMessage", result.getMessage());
            } else {
                request.getSession().setAttribute("errorMessage", result.getMessage());
            }

        } catch (NumberFormatException e) {
            request.getSession().setAttribute("errorMessage", "记录ID格式错误");
        } catch (Exception e) {
            System.err.println("确认借阅失败: " + e.getMessage());
            request.getSession().setAttribute("errorMessage", "确认借阅失败：" + e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/admin/borrows");
    }

    /**
     * 处理还书
     */
    private void handleReturnBook(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String recordIdStr = request.getParameter("recordId");
        String isDamagedStr = request.getParameter("isDamaged");

        if (recordIdStr == null || recordIdStr.trim().isEmpty()) {
            request.getSession().setAttribute("errorMessage", "记录ID不能为空");
            response.sendRedirect(request.getContextPath() + "/admin/borrows");
            return;
        }

        try {
            Long recordId = Long.parseLong(recordIdStr);
            boolean isDamaged = "true".equals(isDamagedStr);
            User currentUser = SessionUtil.getCurrentUser(request);

            // 调用BorrowRecordService的还书方法
            BorrowRecordService.ServiceResult<BorrowRecord> result =
                borrowRecordService.returnBook(recordId, isDamaged, currentUser.getId(), currentUser.getRole());

            if (result.isSuccess()) {
                request.getSession().setAttribute("successMessage", result.getMessage());
            } else {
                request.getSession().setAttribute("errorMessage", result.getMessage());
            }

        } catch (NumberFormatException e) {
            request.getSession().setAttribute("errorMessage", "记录ID格式错误");
        } catch (Exception e) {
            System.err.println("还书失败: " + e.getMessage());
            request.getSession().setAttribute("errorMessage", "还书失败：" + e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/admin/borrows");
    }

    /**
     * 处理取消预约
     */
    private void handleCancelReservation(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String recordIdStr = request.getParameter("recordId");

        if (recordIdStr == null || recordIdStr.trim().isEmpty()) {
            request.getSession().setAttribute("errorMessage", "记录ID不能为空");
            response.sendRedirect(request.getContextPath() + "/admin/borrows");
            return;
        }

        try {
            Long recordId = Long.parseLong(recordIdStr);
            User currentUser = SessionUtil.getCurrentUser(request);

            // 调用BorrowRecordService的取消预约方法
            BorrowRecordService.ServiceResult<Void> result =
                borrowRecordService.cancelReservation(recordId, currentUser.getId(), currentUser.getRole());

            if (result.isSuccess()) {
                request.getSession().setAttribute("successMessage", result.getMessage());
            } else {
                request.getSession().setAttribute("errorMessage", result.getMessage());
            }

        } catch (NumberFormatException e) {
            request.getSession().setAttribute("errorMessage", "记录ID格式错误");
        } catch (Exception e) {
            System.err.println("取消预约失败: " + e.getMessage());
            request.getSession().setAttribute("errorMessage", "取消预约失败：" + e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/admin/borrows");
    }

    /**
     * 处理检查损毁图书
     */
    private void handleCheckDamagedBooks(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            User currentUser = SessionUtil.getCurrentUser(request);

            // 调用BorrowRecordService的检查损毁图书方法
            BorrowRecordService.ServiceResult<Integer> result =
                borrowRecordService.checkAndMarkDamagedBooks(currentUser.getRole());

            if (result.isSuccess()) {
                response.getWriter().write("{\"success\": true, \"message\": \"" + result.getMessage() + "\", \"data\": " + result.getData() + "}");
            } else {
                response.getWriter().write("{\"success\": false, \"message\": \"" + result.getMessage() + "\"}");
            }

        } catch (Exception e) {
            System.err.println("检查损毁图书失败: " + e.getMessage());
            response.getWriter().write("{\"success\": false, \"message\": \"检查损毁图书失败，请稍后重试\"}");
        }
    }

    /**
     * 获取损毁记录列表
     */
    private void handleGetDamagedRecords(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            User currentUser = SessionUtil.getCurrentUser(request);

            // 调用BorrowRecordService的获取损毁记录方法
            BorrowRecordService.ServiceResult<List<BorrowRecord>> result =
                borrowRecordService.getDamagedRecords(currentUser.getRole());

            if (result.isSuccess()) {
                // 构建JSON响应
                StringBuilder json = new StringBuilder();
                json.append("{\"success\": true, \"message\": \"").append(result.getMessage()).append("\", \"data\": [");

                List<BorrowRecord> records = result.getData();
                for (int i = 0; i < records.size(); i++) {
                    BorrowRecord record = records.get(i);
                    if (i > 0) json.append(",");

                    json.append("{")
                        .append("\"id\": ").append(record.getId()).append(",")
                        .append("\"userId\": ").append(record.getUserId()).append(",")
                        .append("\"bookId\": ").append(record.getBookId()).append(",")
                        .append("\"borrowTime\": \"").append(record.getBorrowTime()).append("\",")
                        .append("\"returnTime\": \"").append(record.getReturnTime()).append("\",")
                        .append("\"isDamaged\": ").append(record.getIsDamaged());

                    // 添加用户信息
                    if (record.getUser() != null) {
                        json.append(",\"user\": {")
                            .append("\"id\": ").append(record.getUser().getId()).append(",")
                            .append("\"name\": \"").append(record.getUser().getName()).append("\",")
                            .append("\"studentId\": \"").append(record.getUser().getStudentId()).append("\"")
                            .append("}");
                    }

                    // 添加图书信息
                    if (record.getBook() != null) {
                        json.append(",\"book\": {")
                            .append("\"id\": ").append(record.getBook().getId()).append(",")
                            .append("\"title\": \"").append(record.getBook().getTitle()).append("\",")
                            .append("\"isbn\": \"").append(record.getBook().getIsbn() != null ? record.getBook().getIsbn() : "").append("\"")
                            .append("}");
                    }

                    json.append("}");
                }

                json.append("]}");
                response.getWriter().write(json.toString());
            } else {
                response.getWriter().write("{\"success\": false, \"message\": \"" + result.getMessage() + "\"}");
            }

        } catch (Exception e) {
            System.err.println("获取损毁记录失败: " + e.getMessage());
            response.getWriter().write("{\"success\": false, \"message\": \"获取损毁记录失败，请稍后重试\"}");
        }
    }

    /**
     * 处理标记已赔偿
     */
    private void handleMarkAsCompensated(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String recordIdStr = request.getParameter("recordId");

        if (recordIdStr == null || recordIdStr.trim().isEmpty()) {
            response.getWriter().write("{\"success\": false, \"message\": \"记录ID不能为空\"}");
            return;
        }

        try {
            Long recordId = Long.parseLong(recordIdStr);
            User currentUser = SessionUtil.getCurrentUser(request);

            // 调用BorrowRecordService的还书方法，标记为已归还（不损毁）
            BorrowRecordService.ServiceResult<BorrowRecord> result =
                borrowRecordService.returnBook(recordId, false, currentUser.getId(), currentUser.getRole());

            if (result.isSuccess()) {
                response.getWriter().write("{\"success\": true, \"message\": \"已标记为赔偿完成\"}");
            } else {
                response.getWriter().write("{\"success\": false, \"message\": \"" + result.getMessage() + "\"}");
            }

        } catch (NumberFormatException e) {
            response.getWriter().write("{\"success\": false, \"message\": \"记录ID格式错误\"}");
        } catch (Exception e) {
            System.err.println("标记赔偿失败: " + e.getMessage());
            response.getWriter().write("{\"success\": false, \"message\": \"标记赔偿失败，请稍后重试\"}");
        }
    }

    // 包内可见，便于单元测试
    static String getEffectiveStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            return "current";
        }
        return status;
    }
}
