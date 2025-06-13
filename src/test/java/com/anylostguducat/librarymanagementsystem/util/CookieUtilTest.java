package com.anylostguducat.librarymanagementsystem.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * CookieUtil测试类
 */
public class CookieUtilTest {
    
    @Test
    public void testGenerateRememberMeToken() {
        String phone = "13800138000";
        Long userId = 1L;
        
        String token = CookieUtil.generateRememberMeToken(phone, userId);
        
        assertNotNull(token);
        assertEquals(64, token.length()); // SHA256哈希长度
    }
    
    @Test
    public void testGenerateRememberMeTokenWithNullParams() {
        String token1 = CookieUtil.generateRememberMeToken(null, 1L);
        String token2 = CookieUtil.generateRememberMeToken("13800138000", null);
        String token3 = CookieUtil.generateRememberMeToken(null, null);
        
        assertNull(token1);
        assertNull(token2);
        assertNull(token3);
    }
    
    @Test
    public void testValidateRememberMeToken() {
        String phone = "13800138000";
        Long userId = 1L;
        
        String token = CookieUtil.generateRememberMeToken(phone, userId);
        
        // 测试有效令牌
        assertTrue(CookieUtil.validateRememberMeToken(token, phone, userId));
        
        // 测试无效令牌
        assertFalse(CookieUtil.validateRememberMeToken("invalid_token", phone, userId));
        assertFalse(CookieUtil.validateRememberMeToken(null, phone, userId));
        assertFalse(CookieUtil.validateRememberMeToken(token, null, userId));
        assertFalse(CookieUtil.validateRememberMeToken(token, phone, null));
    }
    
    @Test
    public void testTokenUniqueness() {
        String phone = "13800138000";
        Long userId = 1L;
        
        String token1 = CookieUtil.generateRememberMeToken(phone, userId);
        // 等待一毫秒确保时间戳不同
        try {
            Thread.sleep(1);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        String token2 = CookieUtil.generateRememberMeToken(phone, userId);
        
        assertNotEquals(token1, token2, "每次生成的令牌应该是唯一的");
    }
}
