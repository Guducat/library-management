package com.anylostguducat.librarymanagementsystem.util;

import com.anylostguducat.librarymanagementsystem.model.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Session工具类
 * 提供用户会话管理功能
 */
public class SessionUtil {
    
    // Session中存储用户信息的键名
    public static final String USER_SESSION_KEY = "currentUser";
    public static final String USER_ID_SESSION_KEY = "userId";
    public static final String USER_ROLE_SESSION_KEY = "userRole";
    
    /**
     * 将用户信息存储到Session中
     * @param request HTTP请求对象
     * @param user 用户对象
     */
    public static void setUserSession(HttpServletRequest request, User user) {
        if (request == null || user == null) {
            return;
        }

        HttpSession session = request.getSession(true);
        session.setAttribute(USER_SESSION_KEY, user);
        session.setAttribute(USER_ID_SESSION_KEY, user.getId());
        session.setAttribute(USER_ROLE_SESSION_KEY, user.getRole());

        // 设置Session超时时间（30分钟）
        session.setMaxInactiveInterval(30 * 60);
    }

    /**
     * 将用户信息存储到Session中，处理"记住我"功能
     * @param request HTTP请求对象
     * @param response HTTP响应对象
     * @param user 用户对象
     * @param rememberMe 是否记住用户
     */
    public static void setUserSession(HttpServletRequest request, HttpServletResponse response, User user, boolean rememberMe) {
        // 设置普通Session
        setUserSession(request, user);

        // 处理"记住我"功能
        if (rememberMe && response != null) {
            String token = CookieUtil.generateRememberMeToken(user.getPhone(), user.getId());
            boolean secure = request != null && request.isSecure();
            CookieUtil.setRememberMeCookie(response, user.getPhone(), token, secure);
        }
    }
    
    /**
     * 从Session中获取当前用户
     * @param request HTTP请求对象
     * @return 当前用户对象，如果未登录则返回null
     */
    public static User getCurrentUser(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        
        return (User) session.getAttribute(USER_SESSION_KEY);
    }
    
    /**
     * 从Session中获取当前用户ID
     * @param request HTTP请求对象
     * @return 当前用户ID，如果未登录则返回null
     */
    public static Long getCurrentUserId(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        
        return (Long) session.getAttribute(USER_ID_SESSION_KEY);
    }
    
    /**
     * 从Session中获取当前用户角色
     * @param request HTTP请求对象
     * @return 当前用户角色，如果未登录则返回null
     */
    public static User.Role getCurrentUserRole(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        
        return (User.Role) session.getAttribute(USER_ROLE_SESSION_KEY);
    }
    
    /**
     * 检查用户是否已登录
     * @param request HTTP请求对象
     * @return 是否已登录
     */
    public static boolean isLoggedIn(HttpServletRequest request) {
        return getCurrentUser(request) != null;
    }

    /**
     * 检查用户是否已登录，包括"记住我"功能
     * @param request HTTP请求对象
     * @return 是否已登录
     */
    public static boolean isLoggedInWithRememberMe(HttpServletRequest request) {
        // 首先检查Session
        if (isLoggedIn(request)) {
            return true;
        }

        // 检查"记住我"Cookie
        String rememberMeToken = CookieUtil.getRememberMeToken(request);
        String rememberedPhone = CookieUtil.getRememberedPhone(request);

        if (rememberMeToken != null && rememberedPhone != null) {
            // 这里可以添加更复杂的令牌验证逻辑
            // 例如：从数据库验证令牌的有效性
            return CookieUtil.validateRememberMeToken(rememberMeToken, rememberedPhone, null);
        }

        return false;
    }
    
    /**
     * 检查当前用户是否为管理员
     * @param request HTTP请求对象
     * @return 是否为管理员
     */
    public static boolean isAdmin(HttpServletRequest request) {
        User.Role role = getCurrentUserRole(request);
        return role == User.Role.ADMIN || role == User.Role.SUPER_ADMIN;
    }
    
    /**
     * 检查当前用户是否为超级管理员
     * @param request HTTP请求对象
     * @return 是否为超级管理员
     */
    public static boolean isSuperAdmin(HttpServletRequest request) {
        User.Role role = getCurrentUserRole(request);
        return role == User.Role.SUPER_ADMIN;
    }
    
    /**
     * 清除用户Session（退出登录）
     * @param request HTTP请求对象
     */
    public static void clearUserSession(HttpServletRequest request) {
        if (request == null) {
            return;
        }

        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute(USER_SESSION_KEY);
            session.removeAttribute(USER_ID_SESSION_KEY);
            session.removeAttribute(USER_ROLE_SESSION_KEY);
            session.invalidate();
        }
    }

    /**
     * 清除用户Session和"记住我"Cookie（完全退出登录）
     * @param request HTTP请求对象
     * @param response HTTP响应对象
     */
    public static void clearUserSession(HttpServletRequest request, HttpServletResponse response) {
        // 清除Session
        clearUserSession(request);

        // 清除"记住我"Cookie
        if (response != null) {
            CookieUtil.clearRememberMeCookies(response);
        }
    }
    
    /**
     * 更新Session中的用户信息
     * @param request HTTP请求对象
     * @param user 更新后的用户对象
     */
    public static void updateUserSession(HttpServletRequest request, User user) {
        if (request == null || user == null) {
            return;
        }
        
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.setAttribute(USER_SESSION_KEY, user);
            session.setAttribute(USER_ROLE_SESSION_KEY, user.getRole());
        }
    }
}
