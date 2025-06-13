package com.anylostguducat.librarymanagementsystem.service;

import com.anylostguducat.librarymanagementsystem.dao.BorrowRecordDao;
import com.anylostguducat.librarymanagementsystem.dao.BookDao;
import com.anylostguducat.librarymanagementsystem.dao.impl.BorrowRecordDaoImpl;
import com.anylostguducat.librarymanagementsystem.dao.impl.BookDaoImpl;
import com.anylostguducat.librarymanagementsystem.model.BorrowRecord;
import com.anylostguducat.librarymanagementsystem.model.Book;
import com.anylostguducat.librarymanagementsystem.model.User;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 借阅记录业务逻辑服务类
 */
public class BorrowRecordService {

    private BorrowRecordDao borrowRecordDao;
    private BookDao bookDao;
    private UserService userService;

    // 借阅限制常量
    private static final int MAX_BORROW_COUNT = 3; // 最大借阅数量（改为3本）
    private static final int BORROW_DAYS = 30; // 借阅天数
    private static final int RENEW_DAYS = 30; // 续借天数

    public BorrowRecordService() {
        this.borrowRecordDao = new BorrowRecordDaoImpl();
        this.bookDao = new BookDaoImpl();
        this.userService = new UserService();
    }

    /**
     * 获取用户当前借阅记录
     * @param userId 用户ID
     * @param currentUserId 当前操作用户ID
     * @param currentUserRole 当前操作用户角色
     * @return 当前借阅记录列表
     */
    public ServiceResult<List<BorrowRecord>> getCurrentBorrows(Long userId, Long currentUserId, User.Role currentUserRole) {
        // 权限检查：学生只能查看自己的记录，管理员可以查看所有记录
        if (currentUserRole == User.Role.STUDENT && !userId.equals(currentUserId)) {
            return ServiceResult.error("权限不足，只能查看自己的借阅记录");
        }

        try {
            List<BorrowRecord> records = borrowRecordDao.findCurrentBorrowsByUserId(userId);
            return ServiceResult.success(records, "获取当前借阅记录成功");
        } catch (Exception e) {
            System.err.println("获取当前借阅记录失败: " + e.getMessage());
            return ServiceResult.error("获取当前借阅记录失败，请稍后重试");
        }
    }

    /**
     * 获取用户借阅历史记录
     * @param userId 用户ID
     * @param currentUserId 当前操作用户ID
     * @param currentUserRole 当前操作用户角色
     * @return 借阅历史记录列表
     */
    public ServiceResult<List<BorrowRecord>> getBorrowHistory(Long userId, Long currentUserId, User.Role currentUserRole) {
        // 权限检查
        if (currentUserRole == User.Role.STUDENT && !userId.equals(currentUserId)) {
            return ServiceResult.error("权限不足，只能查看自己的借阅历史");
        }

        try {
            List<BorrowRecord> records = borrowRecordDao.findBorrowHistoryByUserId(userId);
            return ServiceResult.success(records, "获取借阅历史成功");
        } catch (Exception e) {
            System.err.println("获取借阅历史失败: " + e.getMessage());
            return ServiceResult.error("获取借阅历史失败，请稍后重试");
        }
    }

    /**
     * 获取用户预约记录
     * @param userId 用户ID
     * @param currentUserId 当前操作用户ID
     * @param currentUserRole 当前操作用户角色
     * @return 预约记录列表
     */
    public ServiceResult<List<BorrowRecord>> getReservations(Long userId, Long currentUserId, User.Role currentUserRole) {
        // 权限检查
        if (currentUserRole == User.Role.STUDENT && !userId.equals(currentUserId)) {
            return ServiceResult.error("权限不足，只能查看自己的预约记录");
        }

        try {
            List<BorrowRecord> records = borrowRecordDao.findReservationsByUserId(userId);
            return ServiceResult.success(records, "获取预约记录成功");
        } catch (Exception e) {
            System.err.println("获取预约记录失败: " + e.getMessage());
            return ServiceResult.error("获取预约记录失败，请稍后重试");
        }
    }

    /**
     * 预约图书
     * @param userId 用户ID
     * @param bookId 图书ID
     * @param currentUserRole 当前操作用户角色
     * @return 预约结果
     */
    public ServiceResult<BorrowRecord> reserveBook(Long userId, Long bookId, User.Role currentUserRole) {
        // 权限检查：只有学生可以预约图书
        if (currentUserRole != User.Role.STUDENT) {
            return ServiceResult.error("只有学生可以预约图书");
        }

        if (userId == null || bookId == null) {
            return ServiceResult.error("用户ID和图书ID不能为空");
        }

        try {
            // 检查图书是否存在
            Book book = bookDao.findById(bookId);
            if (book == null) {
                return ServiceResult.error("图书不存在");
            }

            // 检查图书状态
            if (book.getStatus() != Book.Status.AVAILABLE) {
                return ServiceResult.error("图书当前不可预约，状态：" + getBookStatusText(book.getStatus()));
            }

            // 检查用户是否已经预约了这本书
            if (borrowRecordDao.hasReservation(userId, bookId)) {
                return ServiceResult.error("您已经预约了这本图书");
            }

            // 检查用户是否已经借阅了这本书
            if (borrowRecordDao.hasBorrowed(userId, bookId)) {
                return ServiceResult.error("您已经借阅了这本图书");
            }

            // 检查用户当前借阅数量是否超过限制
            int currentBorrowCount = borrowRecordDao.getCurrentBorrowCount(userId);
            if (currentBorrowCount >= MAX_BORROW_COUNT) {
                return ServiceResult.error("您当前借阅数量已达上限（" + MAX_BORROW_COUNT + "本）");
            }

            // 检查是否满足自动借阅条件
            ServiceResult<Boolean> autoApproveResult = canAutoApproveBorrow(userId);
            if (!autoApproveResult.isSuccess()) {
                return ServiceResult.error("检查自动借阅条件失败: " + autoApproveResult.getMessage());
            }

            boolean canAutoApprove = autoApproveResult.getData();

            // 创建借阅记录
            BorrowRecord borrowRecord = new BorrowRecord(userId, bookId);
            LocalDateTime now = LocalDateTime.now();

            if (canAutoApprove) {
                // 自动批准借阅
                borrowRecord.setReserveTime(now);
                borrowRecord.setBorrowTime(now);
                borrowRecord.setReturnTime(now.plusDays(30)); // 30天后归还

                if (borrowRecordDao.create(borrowRecord)) {
                    // 更新图书状态为已借出
                    bookDao.updateStatus(bookId, Book.Status.BORROWED);

                    return ServiceResult.success(borrowRecord, "借阅成功（自动批准），归还时间：" + borrowRecord.getReturnTime().toLocalDate());
                } else {
                    return ServiceResult.error("借阅失败，请稍后重试");
                }
            } else {
                // 需要管理员审批，创建预约记录
                borrowRecord.setReserveTime(now);

                if (borrowRecordDao.create(borrowRecord)) {
                    // 更新图书状态为已预约
                    bookDao.updateStatus(bookId, Book.Status.RESERVED);

                    return ServiceResult.success(borrowRecord, "预约成功，等待管理员审批。原因：" + autoApproveResult.getMessage());
                } else {
                    return ServiceResult.error("预约失败，请稍后重试");
                }
            }

        } catch (Exception e) {
            System.err.println("预约图书失败: " + e.getMessage());
            return ServiceResult.error("预约失败，请稍后重试");
        }
    }

    /**
     * 取消预约
     * @param reservationId 预约记录ID
     * @param userId 用户ID
     * @param currentUserRole 当前操作用户角色
     * @return 取消结果
     */
    public ServiceResult<Void> cancelReservation(Long reservationId, Long userId, User.Role currentUserRole) {
        if (reservationId == null || userId == null) {
            return ServiceResult.error("预约ID和用户ID不能为空");
        }

        try {
            // 查找预约记录
            BorrowRecord reservation = borrowRecordDao.findById(reservationId);
            if (reservation == null) {
                return ServiceResult.error("预约记录不存在");
            }

            // 权限检查：学生只能取消自己的预约
            if (currentUserRole == User.Role.STUDENT && !reservation.getUserId().equals(userId)) {
                return ServiceResult.error("权限不足，只能取消自己的预约");
            }

            // 检查是否为预约状态
            if (!reservation.isReserved()) {
                return ServiceResult.error("该记录不是预约状态，无法取消");
            }

            // 删除预约记录
            if (borrowRecordDao.delete(reservationId)) {
                // 更新图书状态为可借阅
                bookDao.updateStatus(reservation.getBookId(), Book.Status.AVAILABLE);

                return ServiceResult.success(null, "取消预约成功");
            } else {
                return ServiceResult.error("取消预约失败，请稍后重试");
            }

        } catch (Exception e) {
            System.err.println("取消预约失败: " + e.getMessage());
            return ServiceResult.error("取消预约失败，请稍后重试");
        }
    }

    /**
     * 续借申请
     * @param borrowId 借阅记录ID
     * @param userId 用户ID
     * @param currentUserRole 当前操作用户角色
     * @return 续借结果
     */
    public ServiceResult<BorrowRecord> renewBook(Long borrowId, Long userId, User.Role currentUserRole) {
        if (borrowId == null || userId == null) {
            return ServiceResult.error("借阅ID和用户ID不能为空");
        }

        try {
            // 查找借阅记录
            BorrowRecord borrowRecord = borrowRecordDao.findById(borrowId);
            if (borrowRecord == null) {
                return ServiceResult.error("借阅记录不存在");
            }

            // 权限检查：学生只能续借自己的图书
            if (currentUserRole == User.Role.STUDENT && !borrowRecord.getUserId().equals(userId)) {
                return ServiceResult.error("权限不足，只能续借自己的图书");
            }

            // 检查是否为借阅状态
            if (!borrowRecord.isBorrowed()) {
                return ServiceResult.error("该记录不是借阅状态，无法续借");
            }

            // 检查是否可以续借
            if (!borrowRecordDao.canRenew(borrowId)) {
                return ServiceResult.error("该图书不符合续借条件（可能已逾期或距离到期时间过长）");
            }

            // 计算新的归还时间（延长30天）
            LocalDateTime newReturnTime = borrowRecord.getReturnTime().plusDays(RENEW_DAYS);

            // 执行续借
            if (borrowRecordDao.renew(borrowId, newReturnTime)) {
                // 更新本地对象
                borrowRecord.setReturnTime(newReturnTime);

                return ServiceResult.success(borrowRecord, "续借成功，新的归还时间：" +
                    newReturnTime.toLocalDate().toString());
            } else {
                return ServiceResult.error("续借失败，请稍后重试");
            }

        } catch (Exception e) {
            System.err.println("续借失败: " + e.getMessage());
            return ServiceResult.error("续借失败，请稍后重试");
        }
    }

    /**
     * 获取用户逾期记录
     * @param userId 用户ID
     * @param currentUserId 当前操作用户ID
     * @param currentUserRole 当前操作用户角色
     * @return 逾期记录列表
     */
    public ServiceResult<List<BorrowRecord>> getOverdueRecords(Long userId, Long currentUserId, User.Role currentUserRole) {
        // 权限检查
        if (currentUserRole == User.Role.STUDENT && !userId.equals(currentUserId)) {
            return ServiceResult.error("权限不足，只能查看自己的逾期记录");
        }

        try {
            List<BorrowRecord> records = borrowRecordDao.findOverdueRecordsByUserId(userId);
            return ServiceResult.success(records, "获取逾期记录成功");
        } catch (Exception e) {
            System.err.println("获取逾期记录失败: " + e.getMessage());
            return ServiceResult.error("获取逾期记录失败，请稍后重试");
        }
    }

    /**
     * 获取所有预约记录（管理员用）
     * @param currentUserId 当前操作用户ID
     * @param currentUserRole 当前操作用户角色
     * @return 所有预约记录列表
     */
    public ServiceResult<List<BorrowRecord>> getAllReservations(Long currentUserId, User.Role currentUserRole) {
        // 权限检查：只有管理员可以查看所有预约记录
        if (currentUserRole != User.Role.ADMIN && currentUserRole != User.Role.SUPER_ADMIN) {
            return ServiceResult.error("权限不足，只有管理员可以查看所有预约记录");
        }

        try {
            List<BorrowRecord> records = borrowRecordDao.findAllReservations();
            return ServiceResult.success(records, "获取所有预约记录成功");
        } catch (Exception e) {
            System.err.println("获取所有预约记录失败: " + e.getMessage());
            return ServiceResult.error("获取所有预约记录失败，请稍后重试");
        }
    }

    /**
     * 获取所有当前借阅记录（管理员用）
     * @param currentUserId 当前操作用户ID
     * @param currentUserRole 当前操作用户角色
     * @return 所有当前借阅记录列表
     */
    public ServiceResult<List<BorrowRecord>> getAllCurrentBorrows(Long currentUserId, User.Role currentUserRole) {
        // 权限检查：只有管理员可以查看所有当前借阅记录
        if (currentUserRole != User.Role.ADMIN && currentUserRole != User.Role.SUPER_ADMIN) {
            return ServiceResult.error("权限不足，只有管理员可以查看所有当前借阅记录");
        }

        try {
            List<BorrowRecord> records = borrowRecordDao.findAllCurrentBorrows();
            return ServiceResult.success(records, "获取所有当前借阅记录成功");
        } catch (Exception e) {
            System.err.println("获取所有当前借阅记录失败: " + e.getMessage());
            return ServiceResult.error("获取所有当前借阅记录失败，请稍后重试");
        }
    }

    /**
     * 获取所有借阅历史记录（管理员用）
     * @param currentUserId 当前操作用户ID
     * @param currentUserRole 当前操作用户角色
     * @return 所有借阅历史记录列表
     */
    public ServiceResult<List<BorrowRecord>> getAllBorrowHistory(Long currentUserId, User.Role currentUserRole) {
        // 权限检查：只有管理员可以查看所有借阅历史记录
        if (currentUserRole != User.Role.ADMIN && currentUserRole != User.Role.SUPER_ADMIN) {
            return ServiceResult.error("权限不足，只有管理员可以查看所有借阅历史记录");
        }

        try {
            List<BorrowRecord> records = borrowRecordDao.findAllBorrowHistory();
            return ServiceResult.success(records, "获取所有借阅历史记录成功");
        } catch (Exception e) {
            System.err.println("获取所有借阅历史记录失败: " + e.getMessage());
            return ServiceResult.error("获取所有借阅历史记录失败，请稍后重试");
        }
    }

    /**
     * 搜索借阅记录（管理员用）
     * @param userId 用户ID（可选）
     * @param bookId 图书ID（可选）
     * @param startDate 开始日期（可选，格式：yyyy-MM-dd）
     * @param endDate 结束日期（可选，格式：yyyy-MM-dd）
     * @param status 记录类型：current/history/reservation/overdue/all（为空视为all）
     * @param page 页码（从1开始）
     * @param pageSize 每页条数
     * @param currentUserId 当前操作用户ID
     * @param currentUserRole 当前操作用户角色
     * @return 记录列表
     */
    public ServiceResult<List<BorrowRecord>> searchRecords(Long userId, Long bookId, String startDate, String endDate,
                                                           String status, int page, int pageSize,
                                                           Long currentUserId, User.Role currentUserRole) {
        // 权限检查：只有管理员可以搜索
        if (currentUserRole != User.Role.ADMIN && currentUserRole != User.Role.SUPER_ADMIN) {
            return ServiceResult.error("权限不足，只有管理员可以搜索借阅记录");
        }

        int safePage = page <= 0 ? 1 : page;
        int safePageSize = pageSize <= 0 ? 20 : pageSize;
        int offset = (safePage - 1) * safePageSize;
        String effectiveStatus = (status == null || status.trim().isEmpty()) ? "all" : status.trim();

        try {
            List<BorrowRecord> records = borrowRecordDao.searchRecords(userId, bookId, startDate, endDate,
                                                                        effectiveStatus, offset, safePageSize);
            return ServiceResult.success(records, "搜索借阅记录成功");
        } catch (Exception e) {
            System.err.println("搜索借阅记录失败: " + e.getMessage());
            return ServiceResult.error("搜索借阅记录失败，请稍后重试");
        }
    }


    /**
     * 管理员确认借阅（将预约转为借阅）
     * @param recordId 借阅记录ID
     * @param operatorId 操作员ID
     * @param operatorRole 操作员角色
     * @return 确认结果
     */
    public ServiceResult<BorrowRecord> confirmBorrow(Long recordId, Long operatorId, User.Role operatorRole) {
        // 权限检查：只有管理员可以确认借阅
        if (operatorRole != User.Role.ADMIN && operatorRole != User.Role.SUPER_ADMIN) {
            return ServiceResult.error("权限不足，只有管理员可以确认借阅");
        }

        if (recordId == null) {
            return ServiceResult.error("记录ID不能为空");
        }

        try {
            // 查找借阅记录
            BorrowRecord record = borrowRecordDao.findById(recordId);
            if (record == null) {
                return ServiceResult.error("借阅记录不存在");
            }

            // 检查是否为预约状态
            if (!record.isReserved()) {
                return ServiceResult.error("该记录不是预约状态，无法确认借阅");
            }

            // 设置借阅时间和归还时间
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime returnTime = now.plusDays(30); // 30天后归还

            record.setBorrowTime(now);
            record.setReturnTime(returnTime);

            // 更新借阅记录
            if (borrowRecordDao.update(record)) {
                // 更新图书状态为已借出
                bookDao.updateStatus(record.getBookId(), Book.Status.BORROWED);

                return ServiceResult.success(record, "确认借阅成功，归还时间：" + returnTime.toLocalDate());
            } else {
                return ServiceResult.error("确认借阅失败，请稍后重试");
            }

        } catch (Exception e) {
            System.err.println("确认借阅失败: " + e.getMessage());
            return ServiceResult.error("确认借阅失败，请稍后重试");
        }
    }

    /**
     * 管理员处理还书
     * @param recordId 借阅记录ID
     * @param isDamaged 是否损坏
     * @param operatorId 操作员ID
     * @param operatorRole 操作员角色
     * @return 还书结果
     */
    public ServiceResult<BorrowRecord> returnBook(Long recordId, boolean isDamaged, Long operatorId, User.Role operatorRole) {
        // 权限检查：只有管理员可以处理还书
        if (operatorRole != User.Role.ADMIN && operatorRole != User.Role.SUPER_ADMIN) {
            return ServiceResult.error("权限不足，只有管理员可以处理还书");
        }

        if (recordId == null) {
            return ServiceResult.error("记录ID不能为空");
        }

        try {
            // 查找借阅记录
            BorrowRecord record = borrowRecordDao.findById(recordId);
            if (record == null) {
                return ServiceResult.error("借阅记录不存在");
            }

            // 检查是否为借阅状态
            if (!record.isBorrowed()) {
                return ServiceResult.error("该记录不是借阅状态，无法处理还书");
            }

            // 设置实际归还时间和损坏状态
            record.setActualReturnTime(LocalDateTime.now());
            record.setIsDamaged(isDamaged);

            // 更新借阅记录
            if (borrowRecordDao.update(record)) {
                // 更新图书状态为可借阅
                bookDao.updateStatus(record.getBookId(), Book.Status.AVAILABLE);

                String message = isDamaged ? "还书成功，图书已标记为损坏" : "还书成功";
                return ServiceResult.success(record, message);
            } else {
                return ServiceResult.error("还书失败，请稍后重试");
            }

        } catch (Exception e) {
            System.err.println("还书失败: " + e.getMessage());
            return ServiceResult.error("还书失败，请稍后重试");
        }
    }

    /**
     * 检查用户是否有逾期未还的书籍
     * @param userId 用户ID
     * @return 是否有逾期书籍
     */
    public ServiceResult<Boolean> hasOverdueBooks(Long userId) {
        if (userId == null) {
            return ServiceResult.error("用户ID不能为空");
        }

        try {
            List<BorrowRecord> overdueRecords = borrowRecordDao.findOverdueRecordsByUserId(userId);
            boolean hasOverdue = !overdueRecords.isEmpty();

            String message = hasOverdue ?
                "用户有 " + overdueRecords.size() + " 本逾期未还的书籍" :
                "用户没有逾期未还的书籍";

            return ServiceResult.success(hasOverdue, message);
        } catch (Exception e) {
            System.err.println("检查用户逾期书籍失败: " + e.getMessage());
            return ServiceResult.error("检查逾期书籍失败，请稍后重试");
        }
    }

    /**
     * 获取用户当前借书数量
     * @param userId 用户ID
     * @return 当前借书数量
     */
    public ServiceResult<Integer> getCurrentBorrowCount(Long userId) {
        if (userId == null) {
            return ServiceResult.error("用户ID不能为空");
        }

        try {
            int count = borrowRecordDao.getCurrentBorrowCount(userId);
            return ServiceResult.success(count, "获取当前借书数量成功");
        } catch (Exception e) {
            System.err.println("获取当前借书数量失败: " + e.getMessage());
            return ServiceResult.error("获取当前借书数量失败，请稍后重试");
        }
    }

    /**
     * 检查用户是否满足自动借阅条件
     * @param userId 用户ID
     * @return 是否满足自动借阅条件
     */
    public ServiceResult<Boolean> canAutoApproveBorrow(Long userId) {
        if (userId == null) {
            return ServiceResult.error("用户ID不能为空");
        }

        try {
            // 检查是否有逾期书籍
            ServiceResult<Boolean> overdueResult = hasOverdueBooks(userId);
            if (!overdueResult.isSuccess()) {
                return ServiceResult.error("检查逾期状态失败: " + overdueResult.getMessage());
            }

            if (overdueResult.getData()) {
                return ServiceResult.success(false, "用户有逾期未还的书籍，不能自动批准借阅");
            }

            // 检查当前借书数量
            ServiceResult<Integer> countResult = getCurrentBorrowCount(userId);
            if (!countResult.isSuccess()) {
                return ServiceResult.error("检查借书数量失败: " + countResult.getMessage());
            }

            int currentCount = countResult.getData();
            if (currentCount >= MAX_BORROW_COUNT) {
                return ServiceResult.success(false, "用户当前借书数量已达上限（" + MAX_BORROW_COUNT + "本），不能自动批准借阅");
            }

            return ServiceResult.success(true, "用户满足自动借阅条件");

        } catch (Exception e) {
            System.err.println("检查自动借阅条件失败: " + e.getMessage());
            return ServiceResult.error("检查自动借阅条件失败，请稍后重试");
        }
    }

    /**
     * 检查并标记损毁图书（借书期限超过44天）
     * @param operatorRole 操作员角色
     * @return 处理结果
     */
    public ServiceResult<Integer> checkAndMarkDamagedBooks(User.Role operatorRole) {
        // 权限检查：只有管理员可以执行此操作
        if (operatorRole != User.Role.ADMIN && operatorRole != User.Role.SUPER_ADMIN) {
            return ServiceResult.error("权限不足，只有管理员可以执行损毁检查");
        }

        try {
            // 执行存储过程处理逾期图书
            int processedCount = borrowRecordDao.processOverdueBooks();

            if (processedCount > 0) {
                return ServiceResult.success(processedCount, "成功处理逾期图书，共 " + processedCount + " 本图书标记为损毁，相关用户账户已自动锁定");
            } else {
                return ServiceResult.success(0, "没有发现需要标记为损毁的图书");
            }

        } catch (Exception e) {
            System.err.println("检查损毁图书失败: " + e.getMessage());
            return ServiceResult.error("检查损毁图书失败，请稍后重试");
        }
    }

    /**
     * 获取所有损毁的借阅记录
     * @param operatorRole 操作员角色
     * @return 损毁记录列表
     */
    public ServiceResult<List<BorrowRecord>> getDamagedRecords(User.Role operatorRole) {
        // 权限检查：只有管理员可以查看损毁记录
        if (operatorRole != User.Role.ADMIN && operatorRole != User.Role.SUPER_ADMIN) {
            return ServiceResult.error("权限不足，只有管理员可以查看损毁记录");
        }

        try {
            List<BorrowRecord> damagedRecords = borrowRecordDao.findDamagedRecords();
            return ServiceResult.success(damagedRecords, "获取损毁记录成功");
        } catch (Exception e) {
            System.err.println("获取损毁记录失败: " + e.getMessage());
            return ServiceResult.error("获取损毁记录失败，请稍后重试");
        }
    }

    /**
     * 检查指定借阅记录是否应该标记为损毁
     * @param recordId 借阅记录ID
     * @return 是否应该标记为损毁
     */
    public ServiceResult<Boolean> shouldMarkAsDamaged(Long recordId) {
        if (recordId == null) {
            return ServiceResult.error("借阅记录ID不能为空");
        }

        try {
            BorrowRecord record = borrowRecordDao.findById(recordId);
            if (record == null) {
                return ServiceResult.error("借阅记录不存在");
            }

            // 检查是否已归还
            if (record.isReturned()) {
                return ServiceResult.success(false, "图书已归还，无需标记为损毁");
            }

            // 检查是否已经标记为损毁
            if (record.getIsDamaged()) {
                return ServiceResult.success(false, "图书已标记为损毁");
            }

            // 检查是否超过44天
            if (record.getReturnTime() == null) {
                return ServiceResult.success(false, "借阅记录没有归还时间，无法判断");
            }

            LocalDateTime now = LocalDateTime.now();
            LocalDateTime damageThreshold = record.getReturnTime().plusDays(14); // 归还时间+14天宽限期

            boolean shouldMark = now.isAfter(damageThreshold);
            String message = shouldMark ?
                "借书期限已超过44天，应标记为损毁" :
                "借书期限未超过44天，暂不标记为损毁";

            return ServiceResult.success(shouldMark, message);

        } catch (Exception e) {
            System.err.println("检查损毁状态失败: " + e.getMessage());
            return ServiceResult.error("检查损毁状态失败，请稍后重试");
        }
    }

    /**
     * 手动标记借阅记录为损毁
     * @param recordId 借阅记录ID
     * @param operatorRole 操作员角色
     * @return 标记结果
     */
    public ServiceResult<BorrowRecord> markAsDamaged(Long recordId, User.Role operatorRole) {
        // 权限检查：只有管理员可以标记损毁
        if (operatorRole != User.Role.ADMIN && operatorRole != User.Role.SUPER_ADMIN) {
            return ServiceResult.error("权限不足，只有管理员可以标记损毁");
        }

        if (recordId == null) {
            return ServiceResult.error("借阅记录ID不能为空");
        }

        try {
            BorrowRecord record = borrowRecordDao.findById(recordId);
            if (record == null) {
                return ServiceResult.error("借阅记录不存在");
            }

            // 检查是否已归还
            if (record.isReturned()) {
                return ServiceResult.error("图书已归还，无法标记为损毁");
            }

            // 检查是否已经标记为损毁
            if (record.getIsDamaged()) {
                return ServiceResult.error("图书已标记为损毁");
            }

            // 标记为损毁
            record.setIsDamaged(true);

            if (borrowRecordDao.update(record)) {
                // 锁定用户账户
                UserService.ServiceResult<User> lockResult = userService.lockUserForDamagedBook(record.getUserId(), operatorRole);

                String message = "图书已标记为损毁";
                if (lockResult.isSuccess()) {
                    message += "，用户账户已锁定";
                } else {
                    message += "，但锁定用户账户失败：" + lockResult.getMessage();
                }

                return ServiceResult.success(record, message);
            } else {
                return ServiceResult.error("标记损毁失败，请稍后重试");
            }

        } catch (Exception e) {
            System.err.println("标记损毁失败: " + e.getMessage());
            return ServiceResult.error("标记损毁失败，请稍后重试");
        }
    }

    /**
     * 获取图书状态文本
     */
    private String getBookStatusText(Book.Status status) {
        switch (status) {
            case AVAILABLE: return "可借阅";
            case BORROWED: return "已借出";
            case RESERVED: return "已预约";
            case DAMAGED: return "已损毁";
            default: return "未知状态";
        }
    }

    /**
     * 根据ID获取借阅记录详情
     * @param recordId 借阅记录ID
     * @param operatorId 操作者ID
     * @param operatorRole 操作者角色
     * @return 借阅记录详情
     */
    public ServiceResult<BorrowRecord> getBorrowRecordById(Long recordId, Long operatorId, User.Role operatorRole) {
        // 权限检查：只有管理员可以查看借阅记录详情
        if (operatorRole != User.Role.ADMIN && operatorRole != User.Role.SUPER_ADMIN) {
            return ServiceResult.error("权限不足，只有管理员可以查看借阅记录详情");
        }

        try {
            BorrowRecord record = borrowRecordDao.findById(recordId);
            if (record == null) {
                return ServiceResult.error("借阅记录不存在");
            }

            return ServiceResult.success(record, "获取借阅记录详情成功");

        } catch (Exception e) {
            System.err.println("获取借阅记录详情失败: " + e.getMessage());
            return ServiceResult.error("获取借阅记录详情失败，请稍后重试");
        }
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

        // Getters
        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public T getData() { return data; }
    }
}
