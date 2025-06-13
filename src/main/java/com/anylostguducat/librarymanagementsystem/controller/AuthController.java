package com.anylostguducat.librarymanagementsystem.controller;

import com.anylostguducat.librarymanagementsystem.model.User;
import com.anylostguducat.librarymanagementsystem.service.UserService;
import com.anylostguducat.librarymanagementsystem.util.SessionUtil;
import com.anylostguducat.librarymanagementsystem.util.CookieUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * 认证控制器
 * 处理用户登录、注册、退出等认证相关请求
 */
public class AuthController extends HttpServlet {

    private UserService userService;

    @Override
    public void init() throws ServletException {
        super.init();
        this.userService = new UserService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String pathInfo = request.getPathInfo();
        if (pathInfo == null) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }

        switch (pathInfo) {
            case "/login":
                showLoginPage(request, response);
                break;
            case "/register":
                showRegisterPage(request, response);
                break;
            case "/logout":
                handleLogout(request, response);
                break;
            case "/check-login":
                checkLoginStatus(request, response);
                break;
            case "/check-remember":
                checkRememberCookies(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String pathInfo = request.getPathInfo();
        if (pathInfo == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        switch (pathInfo) {
            case "/login":
                handleLogin(request, response);
                break;
            case "/register":
                handleRegister(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                break;
        }
    }

    /**
     * 显示登录页面
     */
    private void showLoginPage(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 如果已经登录，重定向到仪表板
        if (SessionUtil.isLoggedIn(request)) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }

        // 检查是否有记住的手机号，用于自动填充
        String rememberedPhone = CookieUtil.getRememberedPhone(request);
        if (rememberedPhone != null && !rememberedPhone.isEmpty()) {
            request.setAttribute("phone", rememberedPhone);
            request.setAttribute("rememberMe", true);
        }

        request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
    }

    /**
     * 显示注册页面
     */
    private void showRegisterPage(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 如果已经登录，重定向到仪表板
        if (SessionUtil.isLoggedIn(request)) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }

        request.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(request, response);
    }

    /**
     * 处理用户登录
     */
    private void handleLogin(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String phone = request.getParameter("phone");
        String password = request.getParameter("password");
        String rememberMeParam = request.getParameter("remember-me");
        boolean rememberMe = "on".equals(rememberMeParam) || "true".equals(rememberMeParam);

        UserService.ServiceResult<User> result = userService.login(phone, password);

        if (result.isSuccess()) {
            // 登录成功，设置Session和处理"记住我"功能
            SessionUtil.setUserSession(request, response, result.getData(), rememberMe);

            // 如果未勾选"记住我"，清除可能存在的Cookie（避免历史勾选导致误记住）
            if (!rememberMe) {
                CookieUtil.clearRememberMeCookies(response);
            }

            // 重定向到仪表板或原来要访问的页面
            String redirectUrl = request.getParameter("redirect");
            if (redirectUrl == null || redirectUrl.isEmpty()) {
                redirectUrl = request.getContextPath() + "/dashboard";
            }
            response.sendRedirect(redirectUrl);

        } else {
            // 登录失败，返回登录页面并显示错误信息
            request.setAttribute("error", result.getMessage());
            request.setAttribute("phone", phone); // 保留用户输入的手机号
            request.setAttribute("rememberMe", rememberMe); // 保留"记住我"状态
            request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
        }
    }

    /**
     * 处理用户注册
     */
    private void handleRegister(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String phone = request.getParameter("phone");
        String studentId = request.getParameter("studentId");
        String name = request.getParameter("name");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        // 确认密码验证
        if (!password.equals(confirmPassword)) {
            request.setAttribute("error", "两次输入的密码不一致");
            request.setAttribute("phone", phone);
            request.setAttribute("studentId", studentId);
            request.setAttribute("name", name);
            request.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(request, response);
            return;
        }

        UserService.ServiceResult<User> result = userService.register(phone, studentId, name, password);

        if (result.isSuccess()) {
            // 注册成功，自动登录
            SessionUtil.setUserSession(request, result.getData());

            // 设置成功消息并重定向到仪表板
            request.getSession().setAttribute("successMessage", "注册成功，欢迎使用图书管理系统！");
            response.sendRedirect(request.getContextPath() + "/dashboard");

        } else {
            // 注册失败，返回注册页面并显示错误信息
            request.setAttribute("error", result.getMessage());
            request.setAttribute("phone", phone);
            request.setAttribute("studentId", studentId);
            request.setAttribute("name", name);
            request.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(request, response);
        }
    }

    /**
     * 处理用户退出登录
     */
    private void handleLogout(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 清除Session和"记住我"Cookie
        SessionUtil.clearUserSession(request, response);

        // 重定向到登录页面
        response.sendRedirect(request.getContextPath() + "/auth/login");
    }

    /**
     * 检查用户登录状态（AJAX接口）
     */
    private void checkLoginStatus(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        boolean isLoggedIn = SessionUtil.isLoggedIn(request);

        // 返回JSON格式的登录状态
        String jsonResponse = String.format("{\"loggedIn\": %s}", isLoggedIn);
        response.getWriter().write(jsonResponse);
    }

    /**
     * 检查服务端是否检测到记住我与手机号Cookie（用于HttpOnly场景的前端验证）
     */
    private void checkRememberCookies(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String token = CookieUtil.getRememberMeToken(request);
        String phone = CookieUtil.getRememberedPhone(request);
        boolean loggedIn = SessionUtil.isLoggedIn(request);

        String json = String.format(
                "{\"rememberMeCookiePresent\": %s, \"rememberPhoneCookiePresent\": %s, \"loggedIn\": %s}",
                token != null, phone != null, loggedIn
        );
        response.getWriter().write(json);
    }
}
