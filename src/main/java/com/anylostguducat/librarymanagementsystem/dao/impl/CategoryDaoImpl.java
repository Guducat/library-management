package com.anylostguducat.librarymanagementsystem.dao.impl;

import com.anylostguducat.librarymanagementsystem.dao.CategoryDao;
import com.anylostguducat.librarymanagementsystem.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 图书分类数据访问实现类
 */
public class CategoryDaoImpl implements CategoryDao {
    
    @Override
    public List<String> getAllCategories() {
        String sql = "SELECT DISTINCT category FROM book WHERE category IS NOT NULL AND category != '' ORDER BY category";
        List<String> categories = new ArrayList<>();

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                String category = rs.getString("category");
                if (category != null && !category.trim().isEmpty()) {
                    categories.add(category.trim());
                }
            }

        } catch (SQLException e) {
            System.err.println("获取所有分类失败: " + e.getMessage());
        }
        return categories;
    }
    
    @Override
    public boolean addCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            return false;
        }
        
        category = category.trim();
        
        // 检查分类是否已存在
        if (existsCategory(category)) {
            return true; // 分类已存在，视为添加成功
        }
        
        // 由于我们使用book表的category字段来存储分类，
        // 这里不需要单独的分类表，分类会在添加图书时自动创建
        return true;
    }
    
    @Override
    public boolean existsCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            return false;
        }
        
        String sql = "SELECT COUNT(*) FROM book WHERE category = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, category.trim());
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("检查分类是否存在失败: " + e.getMessage());
        }
        return false;
    }
    
    @Override
    public boolean deleteCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            return false;
        }
        
        // 检查是否有图书使用该分类
        if (existsCategory(category)) {
            System.err.println("无法删除分类 '" + category + "'，仍有图书使用该分类");
            return false;
        }
        
        // 由于使用book表的category字段，不需要单独删除分类
        return true;
    }
    
    @Override
    public List<CategoryStats> getCategoryStats() {
        String sql = "SELECT category, COUNT(*) as count FROM book WHERE category IS NOT NULL AND category != '' GROUP BY category ORDER BY count DESC, category";
        List<CategoryStats> stats = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                String category = rs.getString("category");
                int count = rs.getInt("count");
                if (category != null && !category.trim().isEmpty()) {
                    stats.add(new CategoryStats(category.trim(), count));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("获取分类统计失败: " + e.getMessage());
        }
        return stats;
    }
}
