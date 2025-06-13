package com.anylostguducat.librarymanagementsystem.dao;

import com.anylostguducat.librarymanagementsystem.model.BorrowRecord;
import java.util.List;

/**
 * 借阅记录数据访问接口
 */
public interface BorrowRecordDao {
    
    /**
     * 创建借阅记录
     * @param borrowRecord 借阅记录对象
     * @return 是否创建成功
     */
    boolean create(BorrowRecord borrowRecord);
    
    /**
     * 根据ID查找借阅记录
     * @param id 借阅记录ID
     * @return 借阅记录对象，不存在返回null
     */
    BorrowRecord findById(Long id);
    
    /**
     * 更新借阅记录
     * @param borrowRecord 借阅记录对象
     * @return 是否更新成功
     */
    boolean update(BorrowRecord borrowRecord);
    
    /**
     * 删除借阅记录
     * @param id 借阅记录ID
     * @return 是否删除成功
     */
    boolean delete(Long id);
    
    /**
     * 获取用户的当前借阅记录（已借出但未归还）
     * @param userId 用户ID
     * @return 当前借阅记录列表
     */
    List<BorrowRecord> findCurrentBorrowsByUserId(Long userId);
    
    /**
     * 获取用户的借阅历史记录（已归还）
     * @param userId 用户ID
     * @return 借阅历史记录列表
     */
    List<BorrowRecord> findBorrowHistoryByUserId(Long userId);
    
    /**
     * 获取用户的预约记录（已预约但未借出）
     * @param userId 用户ID
     * @return 预约记录列表
     */
    List<BorrowRecord> findReservationsByUserId(Long userId);

    /**
     * 获取所有预约记录（管理员用）
     * @return 所有预约记录列表
     */
    List<BorrowRecord> findAllReservations();

    /**
     * 获取所有当前借阅记录（管理员用）
     * @return 所有当前借阅记录列表
     */
    List<BorrowRecord> findAllCurrentBorrows();

    /**
     * 获取所有借阅历史记录（管理员用）
     * @return 所有借阅历史记录列表
     */
    List<BorrowRecord> findAllBorrowHistory();
    
    /**
     * 获取用户的所有借阅记录
     * @param userId 用户ID
     * @return 所有借阅记录列表
     */
    List<BorrowRecord> findAllByUserId(Long userId);
    
    /**
     * 获取图书的当前借阅记录
     * @param bookId 图书ID
     * @return 当前借阅记录，不存在返回null
     */
    BorrowRecord findCurrentBorrowByBookId(Long bookId);
    
    /**
     * 获取图书的所有借阅记录
     * @param bookId 图书ID
     * @return 借阅记录列表
     */
    List<BorrowRecord> findAllByBookId(Long bookId);
    
    /**
     * 检查用户是否已经预约了指定图书
     * @param userId 用户ID
     * @param bookId 图书ID
     * @return 是否已预约
     */
    boolean hasReservation(Long userId, Long bookId);
    
    /**
     * 检查用户是否已经借阅了指定图书
     * @param userId 用户ID
     * @param bookId 图书ID
     * @return 是否已借阅
     */
    boolean hasBorrowed(Long userId, Long bookId);
    
    /**
     * 获取用户当前借阅数量
     * @param userId 用户ID
     * @return 当前借阅数量
     */
    int getCurrentBorrowCount(Long userId);
    
    /**
     * 获取逾期的借阅记录
     * @return 逾期借阅记录列表
     */
    List<BorrowRecord> findOverdueRecords();
    
    /**
     * 获取用户的逾期记录
     * @param userId 用户ID
     * @return 逾期记录列表
     */
    List<BorrowRecord> findOverdueRecordsByUserId(Long userId);
    
    /**
     * 分页获取所有借阅记录（管理员功能）
     * @param offset 偏移量
     * @param limit 限制数量
     * @return 借阅记录列表
     */
    List<BorrowRecord> findAllWithPagination(int offset, int limit);
    
    /**
     * 获取借阅记录总数（管理员功能）
     * @return 借阅记录总数
     */
    int getTotalCount();
    
    /**
     * 搜索借阅记录（管理员功能）
     * @param userId 用户ID（可选）
     * @param bookId 图书ID（可选）
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @param offset 偏移量
     * @param limit 限制数量
     * @return 借阅记录列表
     */
    List<BorrowRecord> searchRecords(Long userId, Long bookId, String startDate, String endDate,
                                     String status, int offset, int limit);
    
    /**
     * 获取搜索结果总数（管理员功能）
     * @param userId 用户ID（可选）
     * @param bookId 图书ID（可选）
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @return 搜索结果总数
     */
    int getSearchCount(Long userId, Long bookId, String startDate, String endDate, String status);
    
    /**
     * 检查借阅记录是否可以续借
     * @param id 借阅记录ID
     * @return 是否可以续借
     */
    boolean canRenew(Long id);
    
    /**
     * 续借操作
     * @param id 借阅记录ID
     * @param newReturnTime 新的归还时间
     * @return 是否续借成功
     */
    boolean renew(Long id, java.time.LocalDateTime newReturnTime);

    /**
     * 获取当前借阅总数（统计用）
     * @return 当前借阅总数
     */
    long countCurrentBorrows();

    /**
     * 获取逾期图书总数（统计用）
     * @return 逾期图书总数
     */
    long countOverdueBooks();

    /**
     * 获取最新借阅记录
     * @param limit 限制数量
     * @return 最新借阅记录列表
     */
    List<BorrowRecord> findRecentBorrows(int limit);

    /**
     * 获取用户的最近活动记录（包括借阅、归还、预约等）
     * @param userId 用户ID
     * @param limit 限制数量
     * @return 最近活动记录列表
     */
    List<BorrowRecord> findRecentActivitiesByUserId(Long userId, int limit);

    /**
     * 执行自动处理逾期图书的存储过程
     * @return 处理的记录数量
     */
    int processOverdueBooks();

    /**
     * 获取所有损毁的借阅记录
     * @return 损毁记录列表
     */
    List<BorrowRecord> findDamagedRecords();
}
