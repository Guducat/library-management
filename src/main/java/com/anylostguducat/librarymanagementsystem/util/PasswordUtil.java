package com.anylostguducat.librarymanagementsystem.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * 密码工具类
 * 提供密码加密、验证和临时密码生成功能
 */
public class PasswordUtil {
    
    private static final String ALGORITHM = "SHA-256";
    private static final String CHARSET = "UTF-8";
    
    /**
     * 使用SHA-256算法加密密码
     * @param password 原始密码
     * @return 加密后的密码（十六进制字符串）
     */
    public static String encryptPassword(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("密码不能为空");
        }
        
        try {
            MessageDigest digest = MessageDigest.getInstance(ALGORITHM);
            byte[] hash = digest.digest(password.getBytes(CHARSET));
            
            // 转换为十六进制字符串
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            
            return hexString.toString();
            
        } catch (Exception e) {
            throw new RuntimeException("密码加密失败", e);
        }
    }
    
    /**
     * 验证密码是否正确
     * @param inputPassword 用户输入的密码
     * @param storedPassword 存储的加密密码
     * @return 密码是否匹配
     */
    public static boolean verifyPassword(String inputPassword, String storedPassword) {
        if (inputPassword == null || storedPassword == null) {
            return false;
        }
        
        String encryptedInput = encryptPassword(inputPassword);
        return encryptedInput.equals(storedPassword);
    }
    
    /**
     * 生成临时密码
     * @param length 密码长度（默认8位）
     * @return 临时密码
     */
    public static String generateTemporaryPassword(int length) {
        if (length < 6) {
            length = 6; // 最小长度为6位
        }
        
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        SecureRandom random = new SecureRandom();
        StringBuilder password = new StringBuilder();
        
        for (int i = 0; i < length; i++) {
            password.append(chars.charAt(random.nextInt(chars.length())));
        }
        
        return password.toString();
    }
    
    /**
     * 生成8位临时密码
     * @return 8位临时密码
     */
    public static String generateTemporaryPassword() {
        return generateTemporaryPassword(8);
    }
    
    /**
     * 验证密码强度
     * @param password 密码
     * @return 密码是否符合强度要求
     */
    public static boolean isPasswordStrong(String password) {
        if (password == null || password.length() < 6) {
            return false;
        }
        
        // 检查是否包含数字
        boolean hasDigit = password.matches(".*\\d.*");
        // 检查是否包含字母
        boolean hasLetter = password.matches(".*[a-zA-Z].*");
        
        return hasDigit && hasLetter;
    }
    
    /**
     * 获取密码强度描述
     * @param password 密码
     * @return 密码强度描述
     */
    public static String getPasswordStrengthDescription(String password) {
        if (password == null || password.isEmpty()) {
            return "密码不能为空";
        }
        
        if (password.length() < 6) {
            return "密码长度至少6位";
        }
        
        boolean hasDigit = password.matches(".*\\d.*");
        boolean hasLetter = password.matches(".*[a-zA-Z].*");
        boolean hasSpecial = password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*");
        
        if (hasDigit && hasLetter && hasSpecial) {
            return "强密码";
        } else if (hasDigit && hasLetter) {
            return "中等密码";
        } else {
            return "弱密码，建议包含字母和数字";
        }
    }
}
