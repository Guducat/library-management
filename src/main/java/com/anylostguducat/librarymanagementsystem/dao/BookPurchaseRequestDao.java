package com.anylostguducat.librarymanagementsystem.dao;

import com.anylostguducat.librarymanagementsystem.model.BookPurchaseRequest;
import java.util.List;

/**
 * 购书申请数据访问接口
 */
public interface BookPurchaseRequestDao {
    
    /**
     * 创建购书申请
     * @param request 购书申请对象
     * @return 是否创建成功
     */
    boolean create(BookPurchaseRequest request);
    
    /**
     * 根据ID查找购书申请
     * @param id 申请ID
     * @return 购书申请对象，不存在返回null
     */
    BookPurchaseRequest findById(Long id);
    
    /**
     * 更新购书申请
     * @param request 购书申请对象
     * @return 是否更新成功
     */
    boolean update(BookPurchaseRequest request);
    
    /**
     * 删除购书申请
     * @param id 申请ID
     * @return 是否删除成功
     */
    boolean delete(Long id);
    
    /**
     * 获取用户的所有购书申请
     * @param userId 用户ID
     * @return 购书申请列表
     */
    List<BookPurchaseRequest> findByUserId(Long userId);
    
    /**
     * 获取用户在指定时间范围内的购书申请
     * @param userId 用户ID
     * @param startTime 开始时间（格式：yyyy-MM-dd HH:mm:ss）
     * @param endTime 结束时间（格式：yyyy-MM-dd HH:mm:ss）
     * @return 购书申请列表
     */
    List<BookPurchaseRequest> findByUserIdAndTimeRange(Long userId, String startTime, String endTime);
    
    /**
     * 根据状态查找购书申请
     * @param status 申请状态
     * @return 购书申请列表
     */
    List<BookPurchaseRequest> findByStatus(BookPurchaseRequest.Status status);
    
    /**
     * 获取所有购书申请（管理员功能）
     * @return 购书申请列表
     */
    List<BookPurchaseRequest> findAll();
    
    /**
     * 分页查询购书申请（管理员功能）
     * @param offset 偏移量
     * @param limit 限制数量
     * @return 购书申请列表
     */
    List<BookPurchaseRequest> findWithPagination(int offset, int limit);
    
    /**
     * 获取购书申请总数
     * @return 申请总数
     */
    int getTotalCount();
    
    /**
     * 搜索购书申请（管理员功能）
     * @param title 书名（模糊搜索）
     * @param author 作者（模糊搜索）
     * @param publisher 出版社（模糊搜索）
     * @param status 申请状态（精确搜索）
     * @param userId 用户ID（精确搜索）
     * @param offset 偏移量
     * @param limit 限制数量
     * @return 购书申请列表
     */
    List<BookPurchaseRequest> searchRequests(String title, String author, String publisher, 
                                           BookPurchaseRequest.Status status, Long userId, 
                                           int offset, int limit);
    
    /**
     * 获取搜索结果总数（管理员功能）
     * @param title 书名（模糊搜索）
     * @param author 作者（模糊搜索）
     * @param publisher 出版社（模糊搜索）
     * @param status 申请状态（精确搜索）
     * @param userId 用户ID（精确搜索）
     * @return 搜索结果总数
     */
    int getSearchCount(String title, String author, String publisher, 
                      BookPurchaseRequest.Status status, Long userId);
    
    /**
     * 更新申请状态
     * @param id 申请ID
     * @param status 新状态
     * @param processedBy 处理人ID
     * @param adminComment 管理员备注
     * @return 是否更新成功
     */
    boolean updateStatus(Long id, BookPurchaseRequest.Status status, Long processedBy, String adminComment);
    
    /**
     * 检查用户在指定时间内是否已有申请
     * @param userId 用户ID
     * @param hours 时间范围（小时）
     * @return 是否存在申请
     */
    boolean hasRecentRequest(Long userId, int hours);
    
    /**
     * 获取用户最近的申请时间
     * @param userId 用户ID
     * @return 最近申请时间（格式：yyyy-MM-dd HH:mm:ss），无申请返回null
     */
    String getLastRequestTime(Long userId);
    
    /**
     * 获取待处理的申请数量（统计用）
     * @return 待处理申请数量
     */
    long countPendingRequests();
    
    /**
     * 获取最新的购书申请
     * @param limit 限制数量
     * @return 最新申请列表
     */
    List<BookPurchaseRequest> findRecentRequests(int limit);
    
    /**
     * 根据处理人查找申请
     * @param processedBy 处理人ID
     * @return 申请列表
     */
    List<BookPurchaseRequest> findByProcessedBy(Long processedBy);
    
    /**
     * 获取用户的申请统计信息
     * @param userId 用户ID
     * @return 统计信息数组 [总申请数, 待处理数, 已批准数, 已拒绝数, 已采购数]
     */
    int[] getUserRequestStats(Long userId);
}
