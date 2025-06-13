package com.anylostguducat.librarymanagementsystem.dao;

import com.anylostguducat.librarymanagementsystem.model.Book;
import java.util.List;

/**
 * 图书数据访问接口
 */
public interface BookDao {
    
    /**
     * 创建图书
     * @param book 图书对象
     * @return 是否创建成功
     */
    boolean create(Book book);
    
    /**
     * 根据ID查找图书
     * @param id 图书ID
     * @return 图书对象，不存在返回null
     */
    Book findById(Long id);
    
    /**
     * 根据ISBN查找图书
     * @param isbn ISBN号
     * @return 图书对象，不存在返回null
     */
    Book findByIsbn(String isbn);
    
    /**
     * 更新图书信息
     * @param book 图书对象
     * @return 是否更新成功
     */
    boolean update(Book book);
    
    /**
     * 删除图书
     * @param id 图书ID
     * @return 是否删除成功
     */
    boolean delete(Long id);
    
    /**
     * 获取所有图书
     * @return 图书列表
     */
    List<Book> findAll();
    
    /**
     * 分页查询图书
     * @param offset 偏移量
     * @param limit 限制数量
     * @return 图书列表
     */
    List<Book> findWithPagination(int offset, int limit);
    
    /**
     * 获取图书总数
     * @return 图书总数
     */
    int getTotalCount();
    
    /**
     * 多条件搜索图书
     * @param title 书名（模糊搜索）
     * @param author 作者（模糊搜索）
     * @param isbn ISBN（精确搜索）
     * @param category 分类（精确搜索）
     * @param keyword 关键词（全文搜索）
     * @param offset 偏移量
     * @param limit 限制数量
     * @return 图书列表
     */
    List<Book> searchBooks(String title, String author, String isbn, String category, 
                          String keyword, int offset, int limit);
    
    /**
     * 获取搜索结果总数
     * @param title 书名（模糊搜索）
     * @param author 作者（模糊搜索）
     * @param isbn ISBN（精确搜索）
     * @param category 分类（精确搜索）
     * @param keyword 关键词（全文搜索）
     * @return 搜索结果总数
     */
    int getSearchCount(String title, String author, String isbn, String category, String keyword);
    
    /**
     * 获取所有分类
     * @return 分类列表
     */
    List<String> getAllCategories();
    
    /**
     * 检查ISBN是否已存在
     * @param isbn ISBN号
     * @return 是否存在
     */
    boolean existsByIsbn(String isbn);

    /**
     * 检查书架位置是否已存在
     * @param location 书架位置
     * @return 是否存在
     */
    boolean existsByLocation(String location);

    /**
     * 检查ISBN是否已存在（排除指定ID的图书）
     * @param isbn ISBN号
     * @param excludeId 要排除的图书ID
     * @return 是否存在
     */
    boolean existsByIsbnExcludeId(String isbn, Long excludeId);

    /**
     * 检查书架位置是否已存在（排除指定ID的图书）
     * @param location 书架位置
     * @param excludeId 要排除的图书ID
     * @return 是否存在
     */
    boolean existsByLocationExcludeId(String location, Long excludeId);
    
    /**
     * 根据状态查询图书
     * @param status 图书状态
     * @return 图书列表
     */
    List<Book> findByStatus(Book.Status status);
    
    /**
     * 更新图书状态
     * @param id 图书ID
     * @param status 新状态
     * @return 是否更新成功
     */
    boolean updateStatus(Long id, Book.Status status);

    /**
     * 获取图书总数（统计用）
     * @return 图书总数
     */
    long countAll();
}
