package com.anylostguducat.librarymanagementsystem.filter;

import com.anylostguducat.librarymanagementsystem.model.User;
import com.anylostguducat.librarymanagementsystem.service.UserService;
import com.anylostguducat.librarymanagementsystem.util.CookieUtil;
import com.anylostguducat.librarymanagementsystem.util.SessionUtil;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * "记住我"功能过滤器
 * 在用户访问页面时检查"记住我"Cookie，如果有效则自动登录
 */
public class RememberMeFilter implements Filter {
    
    private UserService userService;
    
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        this.userService = new UserService();
    }
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        // 如果用户已经登录，直接继续
        if (SessionUtil.isLoggedIn(httpRequest)) {
            chain.doFilter(request, response);
            return;
        }
        
        // 检查"记住我"Cookie
        String rememberMeToken = CookieUtil.getRememberMeToken(httpRequest);
        String rememberedPhone = CookieUtil.getRememberedPhone(httpRequest);
        
        if (rememberMeToken != null && rememberedPhone != null) {
            try {
                // 尝试通过手机号获取用户信息
                UserService.ServiceResult<User> result = userService.getUserByPhone(rememberedPhone);
                
                if (result.isSuccess()) {
                    User user = result.getData();
                    
                    // 验证令牌
                    if (CookieUtil.validateRememberMeToken(rememberMeToken, user.getPhone(), user.getId())) {
                        // 令牌有效，自动登录用户
                        SessionUtil.setUserSession(httpRequest, user);
                        
                        // 刷新"记住我"Cookie的过期时间
                        String newToken = CookieUtil.generateRememberMeToken(user.getPhone(), user.getId());
                        boolean secure = httpRequest != null && httpRequest.isSecure();
                        CookieUtil.setRememberMeCookie(httpResponse, user.getPhone(), newToken, secure);
                    } else {
                        // 令牌无效，清除Cookie
                        CookieUtil.clearRememberMeCookies(httpResponse);
                    }
                } else {
                    // 用户不存在，清除Cookie
                    CookieUtil.clearRememberMeCookies(httpResponse);
                }
            } catch (Exception e) {
                // 发生异常，清除Cookie
                System.err.println("记住我功能处理异常: " + e.getMessage());
                CookieUtil.clearRememberMeCookies(httpResponse);
            }
        }
        
        // 继续处理请求
        chain.doFilter(request, response);
    }
    
    @Override
    public void destroy() {
        // 清理资源
    }
}
