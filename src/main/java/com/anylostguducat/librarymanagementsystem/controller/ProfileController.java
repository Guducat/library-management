package com.anylostguducat.librarymanagementsystem.controller;

import com.anylostguducat.librarymanagementsystem.model.User;
import com.anylostguducat.librarymanagementsystem.service.UserService;
import com.anylostguducat.librarymanagementsystem.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * 个人信息管理控制器
 * 处理用户个人信息相关请求
 */
@WebServlet("/profile/*")
public class ProfileController extends HttpServlet {
    
    private UserService userService;
    
    @Override
    public void init() throws ServletException {
        super.init();
        this.userService = new UserService();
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
            showProfilePage(request, response, currentUser);
        } else {
            switch (pathInfo) {
                case "/edit":
                    showEditPage(request, response, currentUser);
                    break;
                case "/change-password":
                    showChangePasswordPage(request, response, currentUser);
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
                case "/update":
                    handleUpdateProfile(request, response, currentUser);
                    break;
                case "/change-password":
                    handleChangePassword(request, response, currentUser);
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
     * 显示个人信息页面
     */
    private void showProfilePage(HttpServletRequest request, HttpServletResponse response, User currentUser) 
            throws ServletException, IOException {
        
        // 获取要查看的用户ID，默认为当前用户
        String userIdParam = request.getParameter("userId");
        Long userId = currentUser.getId();
        
        if (userIdParam != null && !userIdParam.trim().isEmpty()) {
            try {
                userId = Long.parseLong(userIdParam);
            } catch (NumberFormatException e) {
                request.setAttribute("error", "用户ID格式错误");
                userId = currentUser.getId();
            }
        }
        
        // 获取用户信息
        UserService.ServiceResult<User> result = 
            userService.getProfile(userId, currentUser.getId(), currentUser.getRole());
        
        if (result.isSuccess()) {
            request.setAttribute("profileUser", result.getData());
            request.setAttribute("canEdit", userId.equals(currentUser.getId()) || currentUser.isAdmin());
        } else {
            request.setAttribute("error", result.getMessage());
            // 如果获取失败，显示当前用户信息
            request.setAttribute("profileUser", currentUser);
            request.setAttribute("canEdit", true);
        }
        
        request.getRequestDispatcher("/WEB-INF/views/profile/index.jsp").forward(request, response);
    }
    
    /**
     * 显示编辑页面
     */
    private void showEditPage(HttpServletRequest request, HttpServletResponse response, User currentUser) 
            throws ServletException, IOException {
        
        // 获取要编辑的用户ID，默认为当前用户
        String userIdParam = request.getParameter("userId");
        Long userId = currentUser.getId();
        
        if (userIdParam != null && !userIdParam.trim().isEmpty()) {
            try {
                userId = Long.parseLong(userIdParam);
            } catch (NumberFormatException e) {
                request.setAttribute("error", "用户ID格式错误");
                response.sendRedirect(request.getContextPath() + "/profile");
                return;
            }
        }
        
        // 权限检查
        if (!userId.equals(currentUser.getId()) && !currentUser.isAdmin()) {
            request.setAttribute("error", "权限不足，只能编辑自己的信息");
            response.sendRedirect(request.getContextPath() + "/profile");
            return;
        }
        
        // 获取用户信息
        UserService.ServiceResult<User> result = 
            userService.getProfile(userId, currentUser.getId(), currentUser.getRole());
        
        if (result.isSuccess()) {
            request.setAttribute("profileUser", result.getData());
            request.setAttribute("isAdmin", currentUser.isAdmin());
        } else {
            request.setAttribute("error", result.getMessage());
            response.sendRedirect(request.getContextPath() + "/profile");
            return;
        }
        
        request.getRequestDispatcher("/WEB-INF/views/profile/edit.jsp").forward(request, response);
    }
    
    /**
     * 显示修改密码页面
     */
    private void showChangePasswordPage(HttpServletRequest request, HttpServletResponse response, User currentUser) 
            throws ServletException, IOException {
        
        request.getRequestDispatcher("/WEB-INF/views/profile/change-password.jsp").forward(request, response);
    }
    
    /**
     * 处理更新个人信息请求
     */
    private void handleUpdateProfile(HttpServletRequest request, HttpServletResponse response, User currentUser) 
            throws ServletException, IOException {
        
        String userIdParam = request.getParameter("userId");
        String name = request.getParameter("name");
        String phone = request.getParameter("phone");
        String studentId = request.getParameter("studentId");
        
        Long userId = currentUser.getId();
        if (userIdParam != null && !userIdParam.trim().isEmpty()) {
            try {
                userId = Long.parseLong(userIdParam);
            } catch (NumberFormatException e) {
                request.setAttribute("error", "用户ID格式错误");
                showProfilePage(request, response, currentUser);
                return;
            }
        }
        
        UserService.ServiceResult<User> result = 
            userService.updateProfile(userId, name, phone, studentId, currentUser.getId(), currentUser.getRole());
        
        if (result.isSuccess()) {
            // 如果修改的是当前用户，更新session中的用户信息
            if (userId.equals(currentUser.getId())) {
                SessionUtil.updateUserSession(request, result.getData());
            }
            
            request.setAttribute("success", result.getMessage());
            request.setAttribute("profileUser", result.getData());
            request.setAttribute("canEdit", userId.equals(currentUser.getId()) || currentUser.isAdmin());
        } else {
            request.setAttribute("error", result.getMessage());
            // 重新获取用户信息显示
            UserService.ServiceResult<User> userResult = 
                userService.getProfile(userId, currentUser.getId(), currentUser.getRole());
            if (userResult.isSuccess()) {
                request.setAttribute("profileUser", userResult.getData());
            }
            request.setAttribute("canEdit", userId.equals(currentUser.getId()) || currentUser.isAdmin());
        }
        
        request.getRequestDispatcher("/WEB-INF/views/profile/index.jsp").forward(request, response);
    }
    
    /**
     * 处理修改密码请求
     */
    private void handleChangePassword(HttpServletRequest request, HttpServletResponse response, User currentUser) 
            throws ServletException, IOException {
        
        String oldPassword = request.getParameter("oldPassword");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");
        
        // 验证新密码确认
        if (!newPassword.equals(confirmPassword)) {
            request.setAttribute("error", "新密码和确认密码不一致");
            request.getRequestDispatcher("/WEB-INF/views/profile/change-password.jsp").forward(request, response);
            return;
        }
        
        UserService.ServiceResult<Void> result = 
            userService.changePassword(currentUser.getId(), oldPassword, newPassword, 
                                     currentUser.getId(), currentUser.getRole());
        
        if (result.isSuccess()) {
            request.setAttribute("success", result.getMessage());
        } else {
            request.setAttribute("error", result.getMessage());
        }
        
        request.getRequestDispatcher("/WEB-INF/views/profile/change-password.jsp").forward(request, response);
    }
}
