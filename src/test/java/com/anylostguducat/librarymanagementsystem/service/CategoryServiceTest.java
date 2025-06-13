package com.anylostguducat.librarymanagementsystem.service;

import com.anylostguducat.librarymanagementsystem.dao.CategoryDao;
import com.anylostguducat.librarymanagementsystem.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * CategoryService测试类
 */
@DisplayName("图书分类服务测试")
class CategoryServiceTest {
    
    private CategoryService categoryService;
    
    @BeforeEach
    void setUp() {
        categoryService = new CategoryService();
    }
    
    @Test
    @DisplayName("测试获取所有分类")
    void testGetAllCategories() {
        CategoryService.ServiceResult<List<String>> result = categoryService.getAllCategories();
        
        assertTrue(result.isSuccess(), "获取分类应该成功");
        assertNotNull(result.getData(), "分类列表不应为空");
        assertEquals("获取分类成功", result.getMessage());
        
        List<String> categories = result.getData();
        // 验证分类列表
        for (String category : categories) {
            assertNotNull(category, "分类名称不应为空");
            assertFalse(category.trim().isEmpty(), "分类名称不应为空字符串");
        }
    }
    
    @Test
    @DisplayName("测试添加新分类 - 管理员权限")
    void testAddCategoryWithAdminRole() {
        String newCategory = "测试分类_" + System.currentTimeMillis();
        
        CategoryService.ServiceResult<String> result = categoryService.addCategory(newCategory, User.Role.ADMIN);
        
        assertTrue(result.isSuccess(), "管理员添加分类应该成功");
        assertEquals(newCategory, result.getData());
        assertEquals("分类添加成功", result.getMessage());
    }
    
    @Test
    @DisplayName("测试添加新分类 - 超级管理员权限")
    void testAddCategoryWithSuperAdminRole() {
        String newCategory = "超级管理员测试分类_" + System.currentTimeMillis();
        
        CategoryService.ServiceResult<String> result = categoryService.addCategory(newCategory, User.Role.SUPER_ADMIN);
        
        assertTrue(result.isSuccess(), "超级管理员添加分类应该成功");
        assertEquals(newCategory, result.getData());
        assertEquals("分类添加成功", result.getMessage());
    }
    
    @Test
    @DisplayName("测试添加新分类 - 学生权限被拒绝")
    void testAddCategoryWithStudentRoleDenied() {
        String newCategory = "学生测试分类";
        
        CategoryService.ServiceResult<String> result = categoryService.addCategory(newCategory, User.Role.STUDENT);
        
        assertFalse(result.isSuccess(), "学生添加分类应该被拒绝");
        assertEquals("权限不足，只有管理员可以添加分类", result.getMessage());
        assertNull(result.getData());
    }
    
    @Test
    @DisplayName("测试添加空分类名称")
    void testAddEmptyCategory() {
        CategoryService.ServiceResult<String> result1 = categoryService.addCategory("", User.Role.ADMIN);
        CategoryService.ServiceResult<String> result2 = categoryService.addCategory(null, User.Role.ADMIN);
        CategoryService.ServiceResult<String> result3 = categoryService.addCategory("   ", User.Role.ADMIN);
        
        assertFalse(result1.isSuccess(), "空字符串分类名应该被拒绝");
        assertFalse(result2.isSuccess(), "null分类名应该被拒绝");
        assertFalse(result3.isSuccess(), "空白字符分类名应该被拒绝");
        
        assertEquals("分类名称不能为空", result1.getMessage());
        assertEquals("分类名称不能为空", result2.getMessage());
        assertEquals("分类名称不能为空", result3.getMessage());
    }
    
    @Test
    @DisplayName("测试添加过长分类名称")
    void testAddTooLongCategory() {
        String longCategory = "a".repeat(51); // 超过50个字符
        
        CategoryService.ServiceResult<String> result = categoryService.addCategory(longCategory, User.Role.ADMIN);
        
        assertFalse(result.isSuccess(), "过长的分类名应该被拒绝");
        assertEquals("分类名称长度不能超过50个字符", result.getMessage());
    }
    
    @Test
    @DisplayName("测试添加包含特殊字符的分类名称")
    void testAddCategoryWithSpecialCharacters() {
        String invalidCategory = "测试@#$%分类";
        
        CategoryService.ServiceResult<String> result = categoryService.addCategory(invalidCategory, User.Role.ADMIN);
        
        assertFalse(result.isSuccess(), "包含特殊字符的分类名应该被拒绝");
        assertEquals("分类名称只能包含中文、英文、数字、空格、横线和下划线", result.getMessage());
    }
    
    @Test
    @DisplayName("测试添加有效的分类名称格式")
    void testAddValidCategoryFormats() {
        String[] validCategories = {
            "测试分类_" + System.currentTimeMillis(),
            "TestCategory_" + System.currentTimeMillis(),
            "数学-高等数学_" + System.currentTimeMillis(),
            "物理_量子力学_" + System.currentTimeMillis(),
            "历史 古代史_" + System.currentTimeMillis(),
            "ABC123_" + System.currentTimeMillis(),
            "中文English123-__" + System.currentTimeMillis()
        };

        for (String category : validCategories) {
            CategoryService.ServiceResult<String> result = categoryService.addCategory(category, User.Role.ADMIN);
            // 使用唯一的分类名称避免重复问题
            assertTrue(result.isSuccess(), "有效分类名 '" + category + "' 应该被接受，错误信息: " + result.getMessage());
        }
    }
    
    @Test
    @DisplayName("测试检查分类是否存在")
    void testExistsCategory() {
        // 测试空分类名
        CategoryService.ServiceResult<Boolean> result1 = categoryService.existsCategory("");
        CategoryService.ServiceResult<Boolean> result2 = categoryService.existsCategory(null);
        
        assertTrue(result1.isSuccess(), "检查空分类名应该成功");
        assertFalse(result1.getData(), "空分类名应该不存在");
        
        assertTrue(result2.isSuccess(), "检查null分类名应该成功");
        assertFalse(result2.getData(), "null分类名应该不存在");
    }
    
    @Test
    @DisplayName("测试删除分类 - 管理员权限")
    void testDeleteCategoryWithAdminRole() {
        String categoryToDelete = "待删除分类";
        
        CategoryService.ServiceResult<String> result = categoryService.deleteCategory(categoryToDelete, User.Role.ADMIN);
        
        // 由于分类不存在，应该返回错误
        assertFalse(result.isSuccess(), "删除不存在的分类应该失败");
        assertEquals("分类 '" + categoryToDelete + "' 不存在", result.getMessage());
    }
    
    @Test
    @DisplayName("测试删除分类 - 学生权限被拒绝")
    void testDeleteCategoryWithStudentRoleDenied() {
        String categoryToDelete = "测试分类";
        
        CategoryService.ServiceResult<String> result = categoryService.deleteCategory(categoryToDelete, User.Role.STUDENT);
        
        assertFalse(result.isSuccess(), "学生删除分类应该被拒绝");
        assertEquals("权限不足，只有管理员可以删除分类", result.getMessage());
    }
    
    @Test
    @DisplayName("测试获取分类统计 - 管理员权限")
    void testGetCategoryStatsWithAdminRole() {
        CategoryService.ServiceResult<List<CategoryDao.CategoryStats>> result = 
            categoryService.getCategoryStats(User.Role.ADMIN);
        
        assertTrue(result.isSuccess(), "管理员获取分类统计应该成功");
        assertNotNull(result.getData(), "分类统计数据不应为空");
        assertEquals("获取分类统计成功", result.getMessage());
    }
    
    @Test
    @DisplayName("测试获取分类统计 - 学生权限被拒绝")
    void testGetCategoryStatsWithStudentRoleDenied() {
        CategoryService.ServiceResult<List<CategoryDao.CategoryStats>> result = 
            categoryService.getCategoryStats(User.Role.STUDENT);
        
        assertFalse(result.isSuccess(), "学生获取分类统计应该被拒绝");
        assertEquals("权限不足，只有管理员可以查看分类统计", result.getMessage());
        assertNull(result.getData());
    }
    
    @Test
    @DisplayName("测试验证分类名称格式")
    void testValidateCategory() {
        // 测试有效分类名
        CategoryService.ServiceResult<String> validResult = categoryService.validateCategory("有效分类");
        assertTrue(validResult.isSuccess(), "有效分类名应该通过验证");
        assertEquals("分类名称格式正确", validResult.getMessage());
        assertEquals("有效分类", validResult.getData());
        
        // 测试无效分类名
        CategoryService.ServiceResult<String> invalidResult = categoryService.validateCategory("");
        assertFalse(invalidResult.isSuccess(), "空分类名应该验证失败");
        assertEquals("分类名称不能为空", invalidResult.getMessage());
        
        // 测试过长分类名
        String longCategory = "a".repeat(51);
        CategoryService.ServiceResult<String> longResult = categoryService.validateCategory(longCategory);
        assertFalse(longResult.isSuccess(), "过长分类名应该验证失败");
        assertEquals("分类名称长度不能超过50个字符", longResult.getMessage());
        
        // 测试包含特殊字符的分类名
        CategoryService.ServiceResult<String> specialResult = categoryService.validateCategory("测试@分类");
        assertFalse(specialResult.isSuccess(), "包含特殊字符的分类名应该验证失败");
        assertEquals("分类名称只能包含中文、英文、数字、空格、横线和下划线", specialResult.getMessage());
    }
}
