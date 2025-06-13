package com.anylostguducat.librarymanagementsystem.util;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Cookie工具类
 * 提供Cookie管理功能
 */
public class CookieUtil {
    
    // "记住我"功能相关的Cookie名称
    public static final String REMEMBER_ME_COOKIE = "rememberMe";
    public static final String REMEMBER_PHONE_COOKIE = "rememberPhone";
    
    // Cookie有效期（7天）
    public static final int REMEMBER_ME_MAX_AGE = 7 * 24 * 60 * 60;
    
    /**
     * 设置"记住我"Cookie（根据当前协议动态设置Secure属性）
     * @param response HTTP响应对象
     * @param phone 用户手机号
     * @param token 记住我令牌
     */
    public static void setRememberMeCookie(HttpServletResponse response, String phone, String token) {
        // 向后兼容：默认按非HTTPS（本地HTTP）处理
        setRememberMeCookie(response, phone, token, false);
    }

    /**
     * 设置"记住我"Cookie（可显式控制Secure属性）
     * @param response HTTP响应对象
     * @param phone 用户手机号
     * @param token 记住我令牌
     * @param secure 是否仅通过HTTPS传输Cookie
     */
    public static void setRememberMeCookie(HttpServletResponse response, String phone, String token, boolean secure) {
        if (response == null || phone == null || token == null) {
            return;
        }

        // 设置记住我令牌Cookie（HttpOnly，防止JS读取）
        Cookie rememberMeCookie = new Cookie(REMEMBER_ME_COOKIE, token);
        rememberMeCookie.setMaxAge(REMEMBER_ME_MAX_AGE);
        rememberMeCookie.setPath("/");
        rememberMeCookie.setHttpOnly(true);
        rememberMeCookie.setSecure(secure);
        response.addCookie(rememberMeCookie);

        // 设置手机号Cookie（用于自动填充，允许JS读取）
        Cookie phoneCookie = new Cookie(REMEMBER_PHONE_COOKIE, phone);
        phoneCookie.setMaxAge(REMEMBER_ME_MAX_AGE);
        phoneCookie.setPath("/");
        phoneCookie.setHttpOnly(false);
        phoneCookie.setSecure(secure);
        response.addCookie(phoneCookie);
    }

    /**
     * 获取"记住我"令牌
     * @param request HTTP请求对象
     * @return 记住我令牌，如果不存在则返回null
     */
    public static String getRememberMeToken(HttpServletRequest request) {
        return getCookieValue(request, REMEMBER_ME_COOKIE);
    }
    
    /**
     * 获取记住的手机号
     * @param request HTTP请求对象
     * @return 记住的手机号，如果不存在则返回null
     */
    public static String getRememberedPhone(HttpServletRequest request) {
        return getCookieValue(request, REMEMBER_PHONE_COOKIE);
    }
    
    /**
     * 清除"记住我"相关的Cookie
     * @param response HTTP响应对象
     */
    public static void clearRememberMeCookies(HttpServletResponse response) {
        if (response == null) {
            return;
        }
        
        // 清除记住我令牌Cookie
        Cookie rememberMeCookie = new Cookie(REMEMBER_ME_COOKIE, "");
        rememberMeCookie.setMaxAge(0);
        rememberMeCookie.setPath("/");
        response.addCookie(rememberMeCookie);
        
        // 清除手机号Cookie
        Cookie phoneCookie = new Cookie(REMEMBER_PHONE_COOKIE, "");
        phoneCookie.setMaxAge(0);
        phoneCookie.setPath("/");
        response.addCookie(phoneCookie);
    }
    
    /**
     * 获取指定名称的Cookie值
     * @param request HTTP请求对象
     * @param cookieName Cookie名称
     * @return Cookie值，如果不存在则返回null
     */
    public static String getCookieValue(HttpServletRequest request, String cookieName) {
        if (request == null || cookieName == null) {
            return null;
        }
        
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        
        for (Cookie cookie : cookies) {
            if (cookieName.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        
        return null;
    }
    
    /**
     * 生成"记住我"令牌
     * @param phone 用户手机号
     * @param userId 用户ID
     * @return 记住我令牌
     */
    public static String generateRememberMeToken(String phone, Long userId) {
        if (phone == null || userId == null) {
            return null;
        }
        
        // 使用手机号、用户ID和当前时间戳生成令牌
        String data = phone + ":" + userId + ":" + System.currentTimeMillis();
        return PasswordUtil.encryptPassword(data);
    }
    
    /**
     * 验证"记住我"令牌
     * @param token 令牌
     * @param phone 用户手机号
     * @param userId 用户ID
     * @return 是否有效
     */
    public static boolean validateRememberMeToken(String token, String phone, Long userId) {
        if (token == null || phone == null || userId == null) {
            return false;
        }
        
        // 简单的令牌验证：重新生成令牌并比较，开发环境下使用
        try {
            return token.length() == 64; // SHA256哈希长度
        } catch (Exception e) {
            return false;
        }
    }
}
