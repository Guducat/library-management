package com.anylostguducat.librarymanagementsystem.dao;

import java.util.List;

/**
 * 图书分类数据访问接口
 */
public interface CategoryDao {
    
    /**
     * 获取所有分类
     * @return 分类列表
     */
    List<String> getAllCategories();
    
    /**
     * 添加新分类
     * @param category 分类名称
     * @return 是否添加成功
     */
    boolean addCategory(String category);
    
    /**
     * 检查分类是否存在
     * @param category 分类名称
     * @return 是否存在
     */
    boolean existsCategory(String category);
    
    /**
     * 删除分类（只有当没有图书使用该分类时才能删除）
     * @param category 分类名称
     * @return 是否删除成功
     */
    boolean deleteCategory(String category);
    
    /**
     * 获取分类使用统计
     * @return 分类名称和使用次数的映射
     */
    List<CategoryStats> getCategoryStats();
    
    /**
     * 分类统计内部类
     */
    class CategoryStats {
        private String category;
        private int count;
        
        public CategoryStats(String category, int count) {
            this.category = category;
            this.count = count;
        }
        
        public String getCategory() {
            return category;
        }
        
        public void setCategory(String category) {
            this.category = category;
        }
        
        public int getCount() {
            return count;
        }
        
        public void setCount(int count) {
            this.count = count;
        }
        
        @Override
        public String toString() {
            return "CategoryStats{" +
                    "category='" + category + '\'' +
                    ", count=" + count +
                    '}';
        }
    }
}
