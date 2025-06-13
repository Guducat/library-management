package com.anylostguducat.librarymanagementsystem.service;

import com.anylostguducat.librarymanagementsystem.dao.BookDao;
import com.anylostguducat.librarymanagementsystem.dao.BorrowRecordDao;
import com.anylostguducat.librarymanagementsystem.dao.UserDao;
import com.anylostguducat.librarymanagementsystem.dao.impl.BookDaoImpl;
import com.anylostguducat.librarymanagementsystem.dao.impl.BorrowRecordDaoImpl;
import com.anylostguducat.librarymanagementsystem.dao.impl.UserDaoImpl;
import com.anylostguducat.librarymanagementsystem.model.BorrowRecord;
import com.anylostguducat.librarymanagementsystem.model.User;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 统计数据服务
 * 提供系统各种统计数据
 */
public class StatisticsService {
    
    private final UserDao userDao = new UserDaoImpl();
    private final BookDao bookDao = new BookDaoImpl();
    private final BorrowRecordDao borrowRecordDao = new BorrowRecordDaoImpl();
    
    /**
     * 统计数据结果类
     */
    public static class ServiceResult<T> {
        private boolean success;
        private T data;
        private String message;
        
        private ServiceResult(boolean success, T data, String message) {
            this.success = success;
            this.data = data;
            this.message = message;
        }
        
        public static <T> ServiceResult<T> success(T data, String message) {
            return new ServiceResult<>(true, data, message);
        }
        
        public static <T> ServiceResult<T> error(String message) {
            return new ServiceResult<>(false, null, message);
        }
        
        public boolean isSuccess() {
            return success;
        }
        
        public T getData() {
            return data;
        }
        
        public String getMessage() {
            return message;
        }
    }
    
    /**
     * 系统统计数据类
     */
    public static class SystemStatistics {
        private long totalUsers;
        private long totalBooks;
        private long currentBorrows;
        private long overdueBooks;
        private List<User> recentUsers;
        private List<BorrowRecord> recentBorrows;
        
        public SystemStatistics() {}
        
        public SystemStatistics(long totalUsers, long totalBooks, long currentBorrows, 
                               long overdueBooks, List<User> recentUsers, List<BorrowRecord> recentBorrows) {
            this.totalUsers = totalUsers;
            this.totalBooks = totalBooks;
            this.currentBorrows = currentBorrows;
            this.overdueBooks = overdueBooks;
            this.recentUsers = recentUsers;
            this.recentBorrows = recentBorrows;
        }
        
        // Getters and Setters
        public long getTotalUsers() { return totalUsers; }
        public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }
        
        public long getTotalBooks() { return totalBooks; }
        public void setTotalBooks(long totalBooks) { this.totalBooks = totalBooks; }
        
        public long getCurrentBorrows() { return currentBorrows; }
        public void setCurrentBorrows(long currentBorrows) { this.currentBorrows = currentBorrows; }
        
        public long getOverdueBooks() { return overdueBooks; }
        public void setOverdueBooks(long overdueBooks) { this.overdueBooks = overdueBooks; }
        
        public List<User> getRecentUsers() { return recentUsers; }
        public void setRecentUsers(List<User> recentUsers) { this.recentUsers = recentUsers; }
        
        public List<BorrowRecord> getRecentBorrows() { return recentBorrows; }
        public void setRecentBorrows(List<BorrowRecord> recentBorrows) { this.recentBorrows = recentBorrows; }
    }
    
    /**
     * 获取系统统计数据
     * @param operatorRole 操作者角色
     * @return 统计数据
     */
    public ServiceResult<SystemStatistics> getSystemStatistics(User.Role operatorRole) {
        // 权限检查
        if (operatorRole != User.Role.ADMIN && operatorRole != User.Role.SUPER_ADMIN) {
            return ServiceResult.error("权限不足，只有管理员可以查看统计数据");
        }
        
        try {
            SystemStatistics statistics = new SystemStatistics();
            
            // 获取用户总数
            statistics.setTotalUsers(userDao.countAll());
            
            // 获取图书总数
            statistics.setTotalBooks(bookDao.countAll());
            
            // 获取当前借阅数
            statistics.setCurrentBorrows(borrowRecordDao.countCurrentBorrows());
            
            // 获取逾期图书数
            statistics.setOverdueBooks(borrowRecordDao.countOverdueBooks());
            
            // 获取最新注册用户（最近5个）
            statistics.setRecentUsers(userDao.findRecentUsers(5));
            
            // 获取最新借阅记录（最近5个）
            statistics.setRecentBorrows(borrowRecordDao.findRecentBorrows(5));
            
            return ServiceResult.success(statistics, "获取统计数据成功");
            
        } catch (Exception e) {
            System.err.println("获取统计数据失败: " + e.getMessage());
            e.printStackTrace();
            return ServiceResult.error("获取统计数据失败，请稍后重试");
        }
    }
    
    /**
     * 获取用户总数
     * @param operatorRole 操作者角色
     * @return 用户总数
     */
    public ServiceResult<Long> getTotalUsers(User.Role operatorRole) {
        if (operatorRole != User.Role.ADMIN && operatorRole != User.Role.SUPER_ADMIN) {
            return ServiceResult.error("权限不足");
        }
        
        try {
            long count = userDao.countAll();
            return ServiceResult.success(count, "获取用户总数成功");
        } catch (Exception e) {
            System.err.println("获取用户总数失败: " + e.getMessage());
            return ServiceResult.error("获取用户总数失败");
        }
    }
    
    /**
     * 获取图书总数
     * @param operatorRole 操作者角色
     * @return 图书总数
     */
    public ServiceResult<Long> getTotalBooks(User.Role operatorRole) {
        if (operatorRole != User.Role.ADMIN && operatorRole != User.Role.SUPER_ADMIN) {
            return ServiceResult.error("权限不足");
        }
        
        try {
            long count = bookDao.countAll();
            return ServiceResult.success(count, "获取图书总数成功");
        } catch (Exception e) {
            System.err.println("获取图书总数失败: " + e.getMessage());
            return ServiceResult.error("获取图书总数失败");
        }
    }
    
    /**
     * 获取当前借阅数
     * @param operatorRole 操作者角色
     * @return 当前借阅数
     */
    public ServiceResult<Long> getCurrentBorrows(User.Role operatorRole) {
        if (operatorRole != User.Role.ADMIN && operatorRole != User.Role.SUPER_ADMIN) {
            return ServiceResult.error("权限不足");
        }
        
        try {
            long count = borrowRecordDao.countCurrentBorrows();
            return ServiceResult.success(count, "获取当前借阅数成功");
        } catch (Exception e) {
            System.err.println("获取当前借阅数失败: " + e.getMessage());
            return ServiceResult.error("获取当前借阅数失败");
        }
    }
    
    /**
     * 获取逾期图书数
     * @param operatorRole 操作者角色
     * @return 逾期图书数
     */
    public ServiceResult<Long> getOverdueBooks(User.Role operatorRole) {
        if (operatorRole != User.Role.ADMIN && operatorRole != User.Role.SUPER_ADMIN) {
            return ServiceResult.error("权限不足");
        }
        
        try {
            long count = borrowRecordDao.countOverdueBooks();
            return ServiceResult.success(count, "获取逾期图书数成功");
        } catch (Exception e) {
            System.err.println("获取逾期图书数失败: " + e.getMessage());
            return ServiceResult.error("获取逾期图书数失败");
        }
    }
    
    /**
     * 获取最新注册用户
     * @param limit 限制数量
     * @param operatorRole 操作者角色
     * @return 最新注册用户列表
     */
    public ServiceResult<List<User>> getRecentUsers(int limit, User.Role operatorRole) {
        if (operatorRole != User.Role.ADMIN && operatorRole != User.Role.SUPER_ADMIN) {
            return ServiceResult.error("权限不足");
        }
        
        try {
            List<User> users = userDao.findRecentUsers(limit);
            return ServiceResult.success(users, "获取最新注册用户成功");
        } catch (Exception e) {
            System.err.println("获取最新注册用户失败: " + e.getMessage());
            return ServiceResult.error("获取最新注册用户失败");
        }
    }
    
    /**
     * 获取最新借阅记录
     * @param limit 限制数量
     * @param operatorRole 操作者角色
     * @return 最新借阅记录列表
     */
    public ServiceResult<List<BorrowRecord>> getRecentBorrows(int limit, User.Role operatorRole) {
        if (operatorRole != User.Role.ADMIN && operatorRole != User.Role.SUPER_ADMIN) {
            return ServiceResult.error("权限不足");
        }

        try {
            List<BorrowRecord> records = borrowRecordDao.findRecentBorrows(limit);
            return ServiceResult.success(records, "获取最新借阅记录成功");
        } catch (Exception e) {
            System.err.println("获取最新借阅记录失败: " + e.getMessage());
            return ServiceResult.error("获取最新借阅记录失败");
        }
    }

    /**
     * 学生统计数据类
     */
    public static class StudentStatistics {
        private long currentBorrows;
        private long borrowHistory;
        private long reservations;
        private long overdueBooks;
        private List<BorrowRecord> recentActivities;

        public StudentStatistics() {}

        public StudentStatistics(long currentBorrows, long borrowHistory, long reservations,
                               long overdueBooks, List<BorrowRecord> recentActivities) {
            this.currentBorrows = currentBorrows;
            this.borrowHistory = borrowHistory;
            this.reservations = reservations;
            this.overdueBooks = overdueBooks;
            this.recentActivities = recentActivities;
        }

        // Getters and Setters
        public long getCurrentBorrows() { return currentBorrows; }
        public void setCurrentBorrows(long currentBorrows) { this.currentBorrows = currentBorrows; }

        public long getBorrowHistory() { return borrowHistory; }
        public void setBorrowHistory(long borrowHistory) { this.borrowHistory = borrowHistory; }

        public long getReservations() { return reservations; }
        public void setReservations(long reservations) { this.reservations = reservations; }

        public long getOverdueBooks() { return overdueBooks; }
        public void setOverdueBooks(long overdueBooks) { this.overdueBooks = overdueBooks; }

        public List<BorrowRecord> getRecentActivities() { return recentActivities; }
        public void setRecentActivities(List<BorrowRecord> recentActivities) { this.recentActivities = recentActivities; }
    }

    /**
     * 获取学生统计数据
     * @param userId 学生用户ID
     * @param operatorId 操作者ID
     * @param operatorRole 操作者角色
     * @return 学生统计数据
     */
    public ServiceResult<StudentStatistics> getStudentStatistics(Long userId, Long operatorId, User.Role operatorRole) {
        // 权限检查：学生只能查看自己的统计数据，管理员可以查看任何学生的统计数据
        if (operatorRole == User.Role.STUDENT && !userId.equals(operatorId)) {
            return ServiceResult.error("权限不足，只能查看自己的统计数据");
        }

        try {
            StudentStatistics statistics = new StudentStatistics();

            // 获取当前借阅数
            List<BorrowRecord> currentBorrows = borrowRecordDao.findCurrentBorrowsByUserId(userId);
            statistics.setCurrentBorrows(currentBorrows.size());

            // 获取借阅历史数
            List<BorrowRecord> borrowHistory = borrowRecordDao.findBorrowHistoryByUserId(userId);
            statistics.setBorrowHistory(borrowHistory.size());

            // 获取预约数
            List<BorrowRecord> reservations = borrowRecordDao.findReservationsByUserId(userId);
            statistics.setReservations(reservations.size());

            // 获取逾期图书数
            List<BorrowRecord> overdueRecords = borrowRecordDao.findOverdueRecordsByUserId(userId);
            statistics.setOverdueBooks(overdueRecords.size());

            // 获取最近活动记录（最近10条）
            List<BorrowRecord> recentActivities = borrowRecordDao.findRecentActivitiesByUserId(userId, 10);
            statistics.setRecentActivities(recentActivities);

            return ServiceResult.success(statistics, "获取学生统计数据成功");

        } catch (Exception e) {
            System.err.println("获取学生统计数据失败: " + e.getMessage());
            e.printStackTrace();
            return ServiceResult.error("获取学生统计数据失败，请稍后重试");
        }
    }
}
