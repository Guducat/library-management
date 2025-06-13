package com.anylostguducat.librarymanagementsystem.controller;

import com.anylostguducat.librarymanagementsystem.model.User;
import com.anylostguducat.librarymanagementsystem.model.BorrowRecord;
import com.anylostguducat.librarymanagementsystem.service.BorrowRecordService;
import com.anylostguducat.librarymanagementsystem.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * 学生借阅管理控制器
 * 处理学生借阅相关请求
 */
public class StudentBorrowController extends HttpServlet {
    
    private BorrowRecordService borrowRecordService;
    
    @Override
    public void init() throws ServletException {
        super.init();
        this.borrowRecordService = new BorrowRecordService();
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // 检查用户是否已登录
        if (!SessionUtil.isLoggedIn(request)) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }
        
        User currentUser = SessionUtil.getCurrentUser(request);
        String pathInfo = request.getPathInfo();
        
        if (pathInfo == null || pathInfo.equals("/")) {
            showBorrowsPage(request, response, currentUser);
        } else {
            switch (pathInfo) {
                case "/current":
                    getCurrentBorrows(request, response, currentUser);
                    break;
                case "/history":
                    getBorrowHistory(request, response, currentUser);
                    break;
                case "/reservations":
                    getReservations(request, response, currentUser);
                    break;
                case "/overdue":
                    getOverdueRecords(request, response, currentUser);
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
        
        User currentUser = SessionUtil.getCurrentUser(request);
        String pathInfo = request.getPathInfo();
        
        if (pathInfo != null) {
            switch (pathInfo) {
                case "/reserve":
                    handleReserveBook(request, response, currentUser);
                    break;
                case "/cancel-reservation":
                    handleCancelReservation(request, response, currentUser);
                    break;
                case "/renew":
                    handleRenewBook(request, response, currentUser);
                    break;
                default:
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    break;
            }
        } else {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }
    
    /**
     * 显示借阅管理页面
     */
    private void showBorrowsPage(HttpServletRequest request, HttpServletResponse response, User currentUser) 
            throws ServletException, IOException {
        
        // 获取当前借阅记录
        BorrowRecordService.ServiceResult<List<BorrowRecord>> currentResult = 
            borrowRecordService.getCurrentBorrows(currentUser.getId(), currentUser.getId(), currentUser.getRole());
        
        if (currentResult.isSuccess()) {
            request.setAttribute("currentBorrows", currentResult.getData());
        } else {
            request.setAttribute("error", currentResult.getMessage());
        }
        
        // 获取预约记录
        BorrowRecordService.ServiceResult<List<BorrowRecord>> reservationResult = 
            borrowRecordService.getReservations(currentUser.getId(), currentUser.getId(), currentUser.getRole());
        
        if (reservationResult.isSuccess()) {
            request.setAttribute("reservations", reservationResult.getData());
        }
        
        // 获取借阅历史
        BorrowRecordService.ServiceResult<List<BorrowRecord>> historyResult = 
            borrowRecordService.getBorrowHistory(currentUser.getId(), currentUser.getId(), currentUser.getRole());
        
        if (historyResult.isSuccess()) {
            request.setAttribute("borrowHistory", historyResult.getData());
        }
        
        // 获取逾期记录
        BorrowRecordService.ServiceResult<List<BorrowRecord>> overdueResult = 
            borrowRecordService.getOverdueRecords(currentUser.getId(), currentUser.getId(), currentUser.getRole());
        
        if (overdueResult.isSuccess()) {
            request.setAttribute("overdueRecords", overdueResult.getData());
        }
        
        request.getRequestDispatcher("/WEB-INF/views/student/borrows.jsp").forward(request, response);
    }
    
    /**
     * 获取当前借阅记录（AJAX）
     */
    private void getCurrentBorrows(HttpServletRequest request, HttpServletResponse response, User currentUser) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        BorrowRecordService.ServiceResult<List<BorrowRecord>> result = 
            borrowRecordService.getCurrentBorrows(currentUser.getId(), currentUser.getId(), currentUser.getRole());
        
        if (result.isSuccess()) {
            StringBuilder json = new StringBuilder();
            json.append("{\"success\": true, \"data\": [");
            
            List<BorrowRecord> records = result.getData();
            for (int i = 0; i < records.size(); i++) {
                if (i > 0) json.append(", ");
                json.append(borrowRecordToJson(records.get(i)));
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
     * 获取借阅历史（AJAX）
     */
    private void getBorrowHistory(HttpServletRequest request, HttpServletResponse response, User currentUser) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        BorrowRecordService.ServiceResult<List<BorrowRecord>> result = 
            borrowRecordService.getBorrowHistory(currentUser.getId(), currentUser.getId(), currentUser.getRole());
        
        if (result.isSuccess()) {
            StringBuilder json = new StringBuilder();
            json.append("{\"success\": true, \"data\": [");
            
            List<BorrowRecord> records = result.getData();
            for (int i = 0; i < records.size(); i++) {
                if (i > 0) json.append(", ");
                json.append(borrowRecordToJson(records.get(i)));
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
     * 获取预约记录（AJAX）
     */
    private void getReservations(HttpServletRequest request, HttpServletResponse response, User currentUser) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        BorrowRecordService.ServiceResult<List<BorrowRecord>> result = 
            borrowRecordService.getReservations(currentUser.getId(), currentUser.getId(), currentUser.getRole());
        
        if (result.isSuccess()) {
            StringBuilder json = new StringBuilder();
            json.append("{\"success\": true, \"data\": [");
            
            List<BorrowRecord> records = result.getData();
            for (int i = 0; i < records.size(); i++) {
                if (i > 0) json.append(", ");
                json.append(borrowRecordToJson(records.get(i)));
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
     * 获取逾期记录（AJAX）
     */
    private void getOverdueRecords(HttpServletRequest request, HttpServletResponse response, User currentUser) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        BorrowRecordService.ServiceResult<List<BorrowRecord>> result = 
            borrowRecordService.getOverdueRecords(currentUser.getId(), currentUser.getId(), currentUser.getRole());
        
        if (result.isSuccess()) {
            StringBuilder json = new StringBuilder();
            json.append("{\"success\": true, \"data\": [");
            
            List<BorrowRecord> records = result.getData();
            for (int i = 0; i < records.size(); i++) {
                if (i > 0) json.append(", ");
                json.append(borrowRecordToJson(records.get(i)));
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
     * 处理预约图书请求
     */
    private void handleReserveBook(HttpServletRequest request, HttpServletResponse response, User currentUser) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        String bookIdStr = request.getParameter("bookId");
        if (bookIdStr == null || bookIdStr.trim().isEmpty()) {
            response.getWriter().write("{\"success\": false, \"message\": \"图书ID不能为空\"}");
            return;
        }
        
        try {
            Long bookId = Long.parseLong(bookIdStr);
            
            BorrowRecordService.ServiceResult<BorrowRecord> result = 
                borrowRecordService.reserveBook(currentUser.getId(), bookId, currentUser.getRole());
            
            if (result.isSuccess()) {
                String successJson = String.format("{\"success\": true, \"message\": \"%s\"}", 
                                                  result.getMessage().replace("\"", "\\\""));
                response.getWriter().write(successJson);
            } else {
                String errorJson = String.format("{\"success\": false, \"message\": \"%s\"}", 
                                                result.getMessage().replace("\"", "\\\""));
                response.getWriter().write(errorJson);
            }
            
        } catch (NumberFormatException e) {
            response.getWriter().write("{\"success\": false, \"message\": \"图书ID格式错误\"}");
        }
    }
    
    /**
     * 处理取消预约请求
     */
    private void handleCancelReservation(HttpServletRequest request, HttpServletResponse response, User currentUser) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        String reservationIdStr = request.getParameter("reservationId");
        if (reservationIdStr == null || reservationIdStr.trim().isEmpty()) {
            response.getWriter().write("{\"success\": false, \"message\": \"预约ID不能为空\"}");
            return;
        }
        
        try {
            Long reservationId = Long.parseLong(reservationIdStr);
            
            BorrowRecordService.ServiceResult<Void> result = 
                borrowRecordService.cancelReservation(reservationId, currentUser.getId(), currentUser.getRole());
            
            if (result.isSuccess()) {
                String successJson = String.format("{\"success\": true, \"message\": \"%s\"}", 
                                                  result.getMessage().replace("\"", "\\\""));
                response.getWriter().write(successJson);
            } else {
                String errorJson = String.format("{\"success\": false, \"message\": \"%s\"}", 
                                                result.getMessage().replace("\"", "\\\""));
                response.getWriter().write(errorJson);
            }
            
        } catch (NumberFormatException e) {
            response.getWriter().write("{\"success\": false, \"message\": \"预约ID格式错误\"}");
        }
    }
    
    /**
     * 处理续借请求
     */
    private void handleRenewBook(HttpServletRequest request, HttpServletResponse response, User currentUser) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        String borrowIdStr = request.getParameter("borrowId");
        if (borrowIdStr == null || borrowIdStr.trim().isEmpty()) {
            response.getWriter().write("{\"success\": false, \"message\": \"借阅ID不能为空\"}");
            return;
        }
        
        try {
            Long borrowId = Long.parseLong(borrowIdStr);
            
            BorrowRecordService.ServiceResult<BorrowRecord> result = 
                borrowRecordService.renewBook(borrowId, currentUser.getId(), currentUser.getRole());
            
            if (result.isSuccess()) {
                String successJson = String.format("{\"success\": true, \"message\": \"%s\"}", 
                                                  result.getMessage().replace("\"", "\\\""));
                response.getWriter().write(successJson);
            } else {
                String errorJson = String.format("{\"success\": false, \"message\": \"%s\"}", 
                                                result.getMessage().replace("\"", "\\\""));
                response.getWriter().write(errorJson);
            }
            
        } catch (NumberFormatException e) {
            response.getWriter().write("{\"success\": false, \"message\": \"借阅ID格式错误\"}");
        }
    }
    
    /**
     * 将借阅记录转换为JSON字符串
     */
    private String borrowRecordToJson(BorrowRecord record) {
        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"id\": ").append(record.getId()).append(",");
        json.append("\"bookTitle\": \"").append(escapeJson(record.getBook() != null ? record.getBook().getTitle() : "")).append("\",");
        json.append("\"bookAuthor\": \"").append(escapeJson(record.getBook() != null ? record.getBook().getAuthor() : "")).append("\",");
        json.append("\"reserveTime\": \"").append(record.getReserveTime() != null ? record.getReserveTime().toString() : "").append("\",");
        json.append("\"borrowTime\": \"").append(record.getBorrowTime() != null ? record.getBorrowTime().toString() : "").append("\",");
        json.append("\"returnTime\": \"").append(record.getReturnTime() != null ? record.getReturnTime().toString() : "").append("\",");
        json.append("\"actualReturnTime\": \"").append(record.getActualReturnTime() != null ? record.getActualReturnTime().toString() : "").append("\",");
        json.append("\"isDamaged\": ").append(record.getIsDamaged() != null ? record.getIsDamaged() : false).append(",");
        json.append("\"isOverdue\": ").append(record.isOverdue());
        json.append("}");
        return json.toString();
    }
    
    /**
     * 转义JSON字符串
     */
    private String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
    }
}
