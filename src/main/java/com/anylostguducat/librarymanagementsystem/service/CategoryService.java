package com.anylostguducat.librarymanagementsystem.service;

import com.anylostguducat.librarymanagementsystem.dao.CategoryDao;
import com.anylostguducat.librarymanagementsystem.dao.impl.CategoryDaoImpl;
import com.anylostguducat.librarymanagementsystem.model.User;

import java.util.List;

/**
 * 图书分类服务类
 */
public class CategoryService {
    
    private final CategoryDao categoryDao;
    
    public CategoryService() {
        this.categoryDao = new CategoryDaoImpl();
    }
    
    /**
     * 服务结果封装类
     */
    public static class ServiceResult<T> {
        private boolean success;
        private String message;
        private T data;
        
        private ServiceResult(boolean success, String message, T data) {
            this.success = success;
            this.message = message;
            this.data = data;
        }
        
        public static <T> ServiceResult<T> success(T data, String message) {
            return new ServiceResult<>(true, message, data);
        }
        
        public static <T> ServiceResult<T> error(String message) {
            return new ServiceResult<>(false, message, null);
        }
        
        public boolean isSuccess() {
            return success;
        }
        
        public String getMessage() {
            return message;
        }
        
        public T getData() {
            return data;
        }
    }
    
    /**
     * 获取所有分类
     * @return 分类列表
     */
    public ServiceResult<List<String>> getAllCategories() {
        try {
            List<String> categories = categoryDao.getAllCategories();
            return ServiceResult.success(categories, "获取分类成功");
        } catch (Exception e) {
            System.err.println("获取分类失败: " + e.getMessage());
            return ServiceResult.error("获取分类失败，请稍后重试");
        }
    }
    
    /**
     * 添加新分类
     * @param category 分类名称
     * @param operatorRole 操作员角色
     * @return 添加结果
     */
    public ServiceResult<String> addCategory(String category, User.Role operatorRole) {
        // 权限检查：只有管理员可以添加分类
        if (operatorRole != User.Role.ADMIN && operatorRole != User.Role.SUPER_ADMIN) {
            return ServiceResult.error("权限不足，只有管理员可以添加分类");
        }
        
        if (category == null || category.trim().isEmpty()) {
            return ServiceResult.error("分类名称不能为空");
        }
        
        category = category.trim();
        
        // 验证分类名称长度
        if (category.length() > 50) {
            return ServiceResult.error("分类名称长度不能超过50个字符");
        }
        
        // 验证分类名称格式（不能包含特殊字符）
        if (!category.matches("^[\\u4e00-\\u9fa5a-zA-Z0-9\\s\\-_]+$")) {
            return ServiceResult.error("分类名称只能包含中文、英文、数字、空格、横线和下划线");
        }
        
        try {
            if (categoryDao.existsCategory(category)) {
                return ServiceResult.error("分类 '" + category + "' 已存在");
            }
            
            if (categoryDao.addCategory(category)) {
                return ServiceResult.success(category, "分类添加成功");
            } else {
                return ServiceResult.error("分类添加失败，请稍后重试");
            }
            
        } catch (Exception e) {
            System.err.println("添加分类失败: " + e.getMessage());
            return ServiceResult.error("添加分类失败，请稍后重试");
        }
    }
    
    /**
     * 检查分类是否存在
     * @param category 分类名称
     * @return 检查结果
     */
    public ServiceResult<Boolean> existsCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            return ServiceResult.success(false, "分类名称为空");
        }
        
        try {
            boolean exists = categoryDao.existsCategory(category.trim());
            return ServiceResult.success(exists, exists ? "分类存在" : "分类不存在");
        } catch (Exception e) {
            System.err.println("检查分类是否存在失败: " + e.getMessage());
            return ServiceResult.error("检查分类失败，请稍后重试");
        }
    }
    
    /**
     * 删除分类
     * @param category 分类名称
     * @param operatorRole 操作员角色
     * @return 删除结果
     */
    public ServiceResult<String> deleteCategory(String category, User.Role operatorRole) {
        // 权限检查：只有管理员可以删除分类
        if (operatorRole != User.Role.ADMIN && operatorRole != User.Role.SUPER_ADMIN) {
            return ServiceResult.error("权限不足，只有管理员可以删除分类");
        }
        
        if (category == null || category.trim().isEmpty()) {
            return ServiceResult.error("分类名称不能为空");
        }
        
        try {
            if (!categoryDao.existsCategory(category.trim())) {
                return ServiceResult.error("分类 '" + category + "' 不存在");
            }
            
            if (categoryDao.deleteCategory(category.trim())) {
                return ServiceResult.success(category, "分类删除成功");
            } else {
                return ServiceResult.error("无法删除分类，仍有图书使用该分类");
            }
            
        } catch (Exception e) {
            System.err.println("删除分类失败: " + e.getMessage());
            return ServiceResult.error("删除分类失败，请稍后重试");
        }
    }
    
    /**
     * 获取分类使用统计
     * @param operatorRole 操作员角色
     * @return 分类统计结果
     */
    public ServiceResult<List<CategoryDao.CategoryStats>> getCategoryStats(User.Role operatorRole) {
        // 权限检查：只有管理员可以查看分类统计
        if (operatorRole != User.Role.ADMIN && operatorRole != User.Role.SUPER_ADMIN) {
            return ServiceResult.error("权限不足，只有管理员可以查看分类统计");
        }
        
        try {
            List<CategoryDao.CategoryStats> stats = categoryDao.getCategoryStats();
            return ServiceResult.success(stats, "获取分类统计成功");
        } catch (Exception e) {
            System.err.println("获取分类统计失败: " + e.getMessage());
            return ServiceResult.error("获取分类统计失败，请稍后重试");
        }
    }
    
    /**
     * 验证分类名称格式
     * @param category 分类名称
     * @return 验证结果
     */
    public ServiceResult<String> validateCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            return ServiceResult.error("分类名称不能为空");
        }
        
        category = category.trim();
        
        if (category.length() > 50) {
            return ServiceResult.error("分类名称长度不能超过50个字符");
        }
        
        if (!category.matches("^[\\u4e00-\\u9fa5a-zA-Z0-9\\s\\-_]+$")) {
            return ServiceResult.error("分类名称只能包含中文、英文、数字、空格、横线和下划线");
        }
        
        return ServiceResult.success(category, "分类名称格式正确");
    }
}
