package com.anylostguducat.librarymanagementsystem.controller;

import com.anylostguducat.librarymanagementsystem.model.User;
import com.anylostguducat.librarymanagementsystem.service.UserService;
import com.anylostguducat.librarymanagementsystem.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * 用户管理控制器
 * 处理管理员的用户管理功能
 */
public class UserManagementController extends HttpServlet {
    
    private UserService userService;
    
    @Override
    public void init() throws ServletException {
        super.init();
        this.userService = new UserService();
    }
    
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
                showUserList(request, response);
                break;
            case "/view":
                showUserDetail(request, response);
                break;
            case "/update-status":
            case "/reset-password":
            case "/update-role":
                // 这些路径只支持POST请求，GET请求重定向到用户列表
                response.sendRedirect(request.getContextPath() + "/admin/users");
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
            case "/update-status":
                updateUserStatus(request, response);
                break;
            case "/reset-password":
                resetUserPassword(request, response);
                break;
            case "/update-role":
                updateUserRole(request, response);
                break;
            case "/update-info":
                updateUserInfo(request, response);
                break;
            case "/unlock":
                unlockUser(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                break;
        }
    }
    
    /**
     * 显示用户列表
     */
    private void showUserList(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        User.Role currentUserRole = SessionUtil.getCurrentUserRole(request);
        UserService.ServiceResult<List<User>> result = userService.getUserList(currentUserRole);
        
        if (result.isSuccess()) {
            request.setAttribute("users", result.getData());
            request.setAttribute("currentUser", SessionUtil.getCurrentUser(request));
        } else {
            request.setAttribute("error", result.getMessage());
        }
        
        request.getRequestDispatcher("/WEB-INF/views/admin/user-management.jsp").forward(request, response);
    }
    
    /**
     * 显示用户详情
     */
    private void showUserDetail(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String userIdStr = request.getParameter("id");
        if (userIdStr == null || userIdStr.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/admin/users");
            return;
        }
        
        try {
            Long userId = Long.parseLong(userIdStr);
            UserService.ServiceResult<User> result = userService.getUserById(userId);
            
            if (result.isSuccess()) {
                request.setAttribute("user", result.getData());
                request.setAttribute("currentUser", SessionUtil.getCurrentUser(request));
            } else {
                request.setAttribute("error", result.getMessage());
            }
            
        } catch (NumberFormatException e) {
            request.setAttribute("error", "无效的用户ID");
        }
        
        request.getRequestDispatcher("/WEB-INF/views/admin/user-detail.jsp").forward(request, response);
    }
    
    /**
     * 更新用户状态
     */
    private void updateUserStatus(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String userIdStr = request.getParameter("userId");
        String statusStr = request.getParameter("status");

        // 调试日志
        System.out.println("DEBUG: updateUserStatus - userId=" + userIdStr + ", status=" + statusStr);

        if (userIdStr == null || statusStr == null) {
            System.out.println("DEBUG: 参数缺失，重定向到错误页面");
            response.sendRedirect(request.getContextPath() + "/admin/users?error=参数缺失");
            return;
        }

        try {
            Long userId = Long.parseLong(userIdStr);
            User.Status status = User.Status.valueOf(statusStr);
            User.Role currentUserRole = SessionUtil.getCurrentUserRole(request);

            System.out.println("DEBUG: 准备调用userService.updateUserStatus");
            UserService.ServiceResult<User> result = userService.updateUserStatus(userId, status, currentUserRole);

            if (result.isSuccess()) {
                // 使用session存储成功消息，避免URL编码问题
                request.getSession().setAttribute("successMessage", "用户状态更新成功");
                System.out.println("DEBUG: 操作成功，设置成功消息到session");
            } else {
                // 使用session存储错误消息，避免URL编码问题
                request.getSession().setAttribute("errorMessage", result.getMessage());
                System.out.println("DEBUG: 操作失败，设置错误消息到session: " + result.getMessage());
            }

            // 统一重定向到用户列表页面
            String redirectUrl = request.getContextPath() + "/admin/users";
            System.out.println("DEBUG: 重定向到: " + redirectUrl);
            response.sendRedirect(redirectUrl);

        } catch (Exception e) {
            System.out.println("DEBUG: 异常发生: " + e.getMessage());
            e.printStackTrace();
            // 使用session存储错误消息，避免URL编码问题
            request.getSession().setAttribute("errorMessage", "操作失败：" + e.getMessage());
            String redirectUrl = request.getContextPath() + "/admin/users";
            System.out.println("DEBUG: 异常重定向到: " + redirectUrl);
            response.sendRedirect(redirectUrl);
        }
    }
    
    /**
     * 重置用户密码
     */
    private void resetUserPassword(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String userIdStr = request.getParameter("userId");
        
        if (userIdStr == null) {
            request.getSession().setAttribute("errorMessage", "参数缺失");
            response.sendRedirect(request.getContextPath() + "/admin/users");
            return;
        }

        try {
            Long userId = Long.parseLong(userIdStr);
            User.Role currentUserRole = SessionUtil.getCurrentUserRole(request);

            UserService.ServiceResult<String> result = userService.resetPassword(userId, currentUserRole);

            if (result.isSuccess()) {
                request.getSession().setAttribute("resetPasswordResult", result.getMessage());
                request.getSession().setAttribute("successMessage", "密码重置成功");
            } else {
                request.getSession().setAttribute("errorMessage", result.getMessage());
            }

        } catch (Exception e) {
            request.getSession().setAttribute("errorMessage", "操作失败：" + e.getMessage());
        }

        // 统一重定向到用户列表页面
        response.sendRedirect(request.getContextPath() + "/admin/users");
    }

    /**
     * 更新用户角色
     */
    private void updateUserRole(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String userIdStr = request.getParameter("userId");
        String roleStr = request.getParameter("role");

        if (userIdStr == null || roleStr == null) {
            request.getSession().setAttribute("errorMessage", "参数缺失");
            response.sendRedirect(request.getContextPath() + "/admin/users");
            return;
        }

        try {
            Long userId = Long.parseLong(userIdStr);
            User.Role newRole = User.Role.valueOf(roleStr);
            User.Role currentUserRole = SessionUtil.getCurrentUserRole(request);

            // 只有超级管理员可以修改用户角色
            if (currentUserRole != User.Role.SUPER_ADMIN) {
                request.getSession().setAttribute("errorMessage", "权限不足，只有超级管理员可以修改用户角色");
                response.sendRedirect(request.getContextPath() + "/admin/users");
                return;
            }

            // 不能修改自己的角色
            Long currentUserId = SessionUtil.getCurrentUserId(request);
            if (userId.equals(currentUserId)) {
                request.getSession().setAttribute("errorMessage", "不能修改自己的角色");
                response.sendRedirect(request.getContextPath() + "/admin/users");
                return;
            }

            UserService.ServiceResult<User> result = userService.updateUserRole(userId, newRole, currentUserRole);

            if (result.isSuccess()) {
                String roleText = getRoleText(newRole);
                request.getSession().setAttribute("successMessage", "用户角色已更新为：" + roleText);
            } else {
                request.getSession().setAttribute("errorMessage", result.getMessage());
            }

        } catch (NumberFormatException e) {
            request.getSession().setAttribute("errorMessage", "无效的用户ID");
        } catch (IllegalArgumentException e) {
            request.getSession().setAttribute("errorMessage", "无效的角色类型");
        }

        // 统一重定向到用户列表页面
        response.sendRedirect(request.getContextPath() + "/admin/users");
    }

    /**
     * 更新用户信息
     */
    private void updateUserInfo(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String userIdStr = request.getParameter("userId");
        String name = request.getParameter("name");
        String phone = request.getParameter("phone");
        String studentId = request.getParameter("studentId");

        // 调试日志
        System.out.println("DEBUG: updateUserInfo - userId=" + userIdStr + ", name=" + name +
                          ", phone=" + phone + ", studentId=" + studentId);

        if (userIdStr == null || name == null || name.trim().isEmpty()) {
            System.out.println("DEBUG: 参数缺失，重定向到错误页面");
            request.getSession().setAttribute("errorMessage", "参数缺失或姓名不能为空");
            response.sendRedirect(request.getContextPath() + "/admin/users");
            return;
        }

        try {
            Long userId = Long.parseLong(userIdStr);
            User currentUser = SessionUtil.getCurrentUser(request);

            UserService.ServiceResult<User> result =
                userService.updateProfile(userId, name, phone, studentId,
                                        currentUser.getId(), currentUser.getRole());

            if (result.isSuccess()) {
                System.out.println("DEBUG: 用户信息更新成功");
                request.getSession().setAttribute("successMessage", result.getMessage());
            } else {
                System.out.println("DEBUG: 用户信息更新失败: " + result.getMessage());
                request.getSession().setAttribute("errorMessage", result.getMessage());
            }

            // 重定向到用户详情页面
            String redirectUrl = request.getContextPath() + "/admin/users/view?id=" + userId;
            System.out.println("DEBUG: 重定向到: " + redirectUrl);
            response.sendRedirect(redirectUrl);

        } catch (NumberFormatException e) {
            System.out.println("DEBUG: 用户ID格式错误: " + e.getMessage());
            request.getSession().setAttribute("errorMessage", "用户ID格式错误");
            response.sendRedirect(request.getContextPath() + "/admin/users");
        } catch (Exception e) {
            System.out.println("DEBUG: 异常发生: " + e.getMessage());
            e.printStackTrace();
            request.getSession().setAttribute("errorMessage", "操作失败：" + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/admin/users");
        }
    }

    /**
     * 获取角色的中文描述
     */
    private String getRoleText(User.Role role) {
        switch (role) {
            case SUPER_ADMIN:
                return "超级管理员";
            case ADMIN:
                return "管理员";
            case STUDENT:
                return "学生";
            default:
                return role.toString();
        }
    }

    /**
     * 解锁用户账户
     */
    private void unlockUser(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String userIdStr = request.getParameter("userId");

        if (userIdStr == null || userIdStr.trim().isEmpty()) {
            response.getWriter().write("{\"success\": false, \"message\": \"用户ID不能为空\"}");
            return;
        }

        try {
            Long userId = Long.parseLong(userIdStr);
            User.Role currentUserRole = SessionUtil.getCurrentUserRole(request);

            // 调用UserService的解锁方法
            UserService.ServiceResult<User> result = userService.unlockUserForDamagedBook(userId, currentUserRole);

            if (result.isSuccess()) {
                response.getWriter().write("{\"success\": true, \"message\": \"" + result.getMessage() + "\"}");
            } else {
                response.getWriter().write("{\"success\": false, \"message\": \"" + result.getMessage() + "\"}");
            }

        } catch (NumberFormatException e) {
            response.getWriter().write("{\"success\": false, \"message\": \"用户ID格式错误\"}");
        } catch (Exception e) {
            System.err.println("解锁用户失败: " + e.getMessage());
            response.getWriter().write("{\"success\": false, \"message\": \"解锁用户失败，请稍后重试\"}");
        }
    }
}
