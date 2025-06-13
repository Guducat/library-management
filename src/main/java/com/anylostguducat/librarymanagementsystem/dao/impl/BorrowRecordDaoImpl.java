package com.anylostguducat.librarymanagementsystem.dao.impl;

import com.anylostguducat.librarymanagementsystem.dao.BorrowRecordDao;
import com.anylostguducat.librarymanagementsystem.dao.BookDao;
import com.anylostguducat.librarymanagementsystem.dao.UserDao;
import com.anylostguducat.librarymanagementsystem.model.BorrowRecord;
import com.anylostguducat.librarymanagementsystem.util.DatabaseUtil;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 借阅记录数据访问实现类
 */
public class BorrowRecordDaoImpl implements BorrowRecordDao {
    
    private BookDao bookDao;
    private UserDao userDao;
    
    public BorrowRecordDaoImpl() {
        this.bookDao = new BookDaoImpl();
        this.userDao = new UserDaoImpl();
    }
    
    @Override
    public boolean create(BorrowRecord borrowRecord) {
        String sql = "INSERT INTO borrow_record (user_id, book_id, reserve_time, borrow_time, return_time, actual_return_time, is_damaged) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setLong(1, borrowRecord.getUserId());
            stmt.setLong(2, borrowRecord.getBookId());
            stmt.setTimestamp(3, borrowRecord.getReserveTime() != null ? Timestamp.valueOf(borrowRecord.getReserveTime()) : null);
            stmt.setTimestamp(4, borrowRecord.getBorrowTime() != null ? Timestamp.valueOf(borrowRecord.getBorrowTime()) : null);
            stmt.setTimestamp(5, borrowRecord.getReturnTime() != null ? Timestamp.valueOf(borrowRecord.getReturnTime()) : null);
            stmt.setTimestamp(6, borrowRecord.getActualReturnTime() != null ? Timestamp.valueOf(borrowRecord.getActualReturnTime()) : null);
            stmt.setBoolean(7, borrowRecord.getIsDamaged() != null ? borrowRecord.getIsDamaged() : false);
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    borrowRecord.setId(generatedKeys.getLong(1));
                }
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("创建借阅记录失败: " + e.getMessage());
        }
        return false;
    }
    
    @Override
    public BorrowRecord findById(Long id) {
        String sql = "SELECT * FROM borrow_record WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToBorrowRecord(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("查找借阅记录失败: " + e.getMessage());
        }
        return null;
    }
    
    @Override
    public boolean update(BorrowRecord borrowRecord) {
        String sql = "UPDATE borrow_record SET user_id = ?, book_id = ?, reserve_time = ?, borrow_time = ?, return_time = ?, actual_return_time = ?, is_damaged = ? WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, borrowRecord.getUserId());
            stmt.setLong(2, borrowRecord.getBookId());
            stmt.setTimestamp(3, borrowRecord.getReserveTime() != null ? Timestamp.valueOf(borrowRecord.getReserveTime()) : null);
            stmt.setTimestamp(4, borrowRecord.getBorrowTime() != null ? Timestamp.valueOf(borrowRecord.getBorrowTime()) : null);
            stmt.setTimestamp(5, borrowRecord.getReturnTime() != null ? Timestamp.valueOf(borrowRecord.getReturnTime()) : null);
            stmt.setTimestamp(6, borrowRecord.getActualReturnTime() != null ? Timestamp.valueOf(borrowRecord.getActualReturnTime()) : null);
            stmt.setBoolean(7, borrowRecord.getIsDamaged() != null ? borrowRecord.getIsDamaged() : false);
            stmt.setLong(8, borrowRecord.getId());
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("更新借阅记录失败: " + e.getMessage());
        }
        return false;
    }
    
    @Override
    public boolean delete(Long id) {
        String sql = "DELETE FROM borrow_record WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("删除借阅记录失败: " + e.getMessage());
        }
        return false;
    }
    
    @Override
    public List<BorrowRecord> findCurrentBorrowsByUserId(Long userId) {
        String sql = "SELECT * FROM borrow_record WHERE user_id = ? AND borrow_time IS NOT NULL AND actual_return_time IS NULL ORDER BY borrow_time DESC";
        return findBorrowRecordsByQuery(sql, userId);
    }
    
    @Override
    public List<BorrowRecord> findBorrowHistoryByUserId(Long userId) {
        String sql = "SELECT * FROM borrow_record WHERE user_id = ? AND actual_return_time IS NOT NULL ORDER BY actual_return_time DESC";
        return findBorrowRecordsByQuery(sql, userId);
    }
    
    @Override
    public List<BorrowRecord> findReservationsByUserId(Long userId) {
        String sql = "SELECT * FROM borrow_record WHERE user_id = ? AND reserve_time IS NOT NULL AND borrow_time IS NULL ORDER BY reserve_time DESC";
        return findBorrowRecordsByQuery(sql, userId);
    }

    @Override
    public List<BorrowRecord> findAllReservations() {
        String sql = "SELECT * FROM borrow_record WHERE reserve_time IS NOT NULL AND borrow_time IS NULL ORDER BY reserve_time DESC";
        return findBorrowRecordsByQuery(sql);
    }

    @Override
    public List<BorrowRecord> findAllCurrentBorrows() {
        String sql = "SELECT * FROM borrow_record WHERE borrow_time IS NOT NULL AND actual_return_time IS NULL ORDER BY borrow_time DESC";
        return findBorrowRecordsByQuery(sql);
    }

    @Override
    public List<BorrowRecord> findAllBorrowHistory() {
        String sql = "SELECT * FROM borrow_record WHERE actual_return_time IS NOT NULL ORDER BY actual_return_time DESC";
        return findBorrowRecordsByQuery(sql);
    }
    
    @Override
    public List<BorrowRecord> findAllByUserId(Long userId) {
        String sql = "SELECT * FROM borrow_record WHERE user_id = ? ORDER BY id DESC";
        return findBorrowRecordsByQuery(sql, userId);
    }
    
    @Override
    public BorrowRecord findCurrentBorrowByBookId(Long bookId) {
        String sql = "SELECT * FROM borrow_record WHERE book_id = ? AND borrow_time IS NOT NULL AND actual_return_time IS NULL LIMIT 1";
        List<BorrowRecord> records = findBorrowRecordsByQuery(sql, bookId);
        return records.isEmpty() ? null : records.get(0);
    }
    
    @Override
    public List<BorrowRecord> findAllByBookId(Long bookId) {
        String sql = "SELECT * FROM borrow_record WHERE book_id = ? ORDER BY id DESC";
        return findBorrowRecordsByQuery(sql, bookId);
    }
    
    @Override
    public boolean hasReservation(Long userId, Long bookId) {
        String sql = "SELECT COUNT(*) FROM borrow_record WHERE user_id = ? AND book_id = ? AND reserve_time IS NOT NULL AND borrow_time IS NULL";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            stmt.setLong(2, bookId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("检查预约记录失败: " + e.getMessage());
        }
        return false;
    }
    
    @Override
    public boolean hasBorrowed(Long userId, Long bookId) {
        String sql = "SELECT COUNT(*) FROM borrow_record WHERE user_id = ? AND book_id = ? AND borrow_time IS NOT NULL AND actual_return_time IS NULL";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            stmt.setLong(2, bookId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("检查借阅记录失败: " + e.getMessage());
        }
        return false;
    }
    
    @Override
    public int getCurrentBorrowCount(Long userId) {
        String sql = "SELECT COUNT(*) FROM borrow_record WHERE user_id = ? AND borrow_time IS NOT NULL AND actual_return_time IS NULL";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            
        } catch (SQLException e) {
            System.err.println("获取当前借阅数量失败: " + e.getMessage());
        }
        return 0;
    }
    
    @Override
    public List<BorrowRecord> findOverdueRecords() {
        String sql = "SELECT * FROM borrow_record WHERE return_time < NOW() AND actual_return_time IS NULL ORDER BY return_time ASC";
        return findBorrowRecordsByQuery(sql);
    }
    
    @Override
    public List<BorrowRecord> findOverdueRecordsByUserId(Long userId) {
        String sql = "SELECT * FROM borrow_record WHERE user_id = ? AND return_time < NOW() AND actual_return_time IS NULL ORDER BY return_time ASC";
        return findBorrowRecordsByQuery(sql, userId);
    }
    
    /**
     * 通用查询方法
     */
    private List<BorrowRecord> findBorrowRecordsByQuery(String sql, Object... params) {
        List<BorrowRecord> records = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                BorrowRecord record = mapResultSetToBorrowRecord(rs);
                records.add(record);
            }
            
        } catch (SQLException e) {
            System.err.println("查询借阅记录失败: " + e.getMessage());
        }
        return records;
    }
    
    @Override
    public List<BorrowRecord> findAllWithPagination(int offset, int limit) {
        String sql = "SELECT * FROM borrow_record ORDER BY id DESC LIMIT ? OFFSET ?";
        List<BorrowRecord> records = new ArrayList<>();

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, limit);
            stmt.setInt(2, offset);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                records.add(mapResultSetToBorrowRecord(rs));
            }

        } catch (SQLException e) {
            System.err.println("分页查询借阅记录失败: " + e.getMessage());
        }
        return records;
    }

    @Override
    public int getTotalCount() {
        String sql = "SELECT COUNT(*) FROM borrow_record";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            System.err.println("获取借阅记录总数失败: " + e.getMessage());
        }
        return 0;
    }

    @Override
    public List<BorrowRecord> searchRecords(Long userId, Long bookId, String startDate, String endDate,
                                          String status, int offset, int limit) {
        StringBuilder sql = new StringBuilder("SELECT * FROM borrow_record WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (userId != null) {
            sql.append(" AND user_id = ?");
            params.add(userId);
        }

        if (bookId != null) {
            sql.append(" AND book_id = ?");
            params.add(bookId);
        }

        if (startDate != null && !startDate.trim().isEmpty()) {
            sql.append(" AND DATE(borrow_time) >= ?");
            params.add(startDate);
        }

        if (endDate != null && !endDate.trim().isEmpty()) {
            sql.append(" AND DATE(borrow_time) <= ?");
            params.add(endDate);
        }

        if (status != null && !status.trim().isEmpty() && !"all".equalsIgnoreCase(status)) {
            switch (status) {
                case "current":
                    sql.append(" AND borrow_time IS NOT NULL AND actual_return_time IS NULL");
                    break;
                case "history":
                    sql.append(" AND actual_return_time IS NOT NULL");
                    break;
                case "reservation":
                    sql.append(" AND reserve_time IS NOT NULL AND borrow_time IS NULL");
                    break;
                case "overdue":
                    sql.append(" AND return_time < NOW() AND actual_return_time IS NULL");
                    break;
            }
        }

        sql.append(" ORDER BY id DESC LIMIT ? OFFSET ?");
        params.add(limit);
        params.add(offset);

        List<BorrowRecord> records = new ArrayList<>();

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                records.add(mapResultSetToBorrowRecord(rs));
            }

        } catch (SQLException e) {
            System.err.println("搜索借阅记录失败: " + e.getMessage());
        }
        return records;
    }

    @Override
    public int getSearchCount(Long userId, Long bookId, String startDate, String endDate, String status) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM borrow_record WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (userId != null) {
            sql.append(" AND user_id = ?");
            params.add(userId);
        }

        if (bookId != null) {
            sql.append(" AND book_id = ?");
            params.add(bookId);
        }

        if (startDate != null && !startDate.trim().isEmpty()) {
            sql.append(" AND DATE(borrow_time) >= ?");
            params.add(startDate);
        }

        if (endDate != null && !endDate.trim().isEmpty()) {
            sql.append(" AND DATE(borrow_time) <= ?");
            params.add(endDate);
        }

        if (status != null && !status.trim().isEmpty() && !"all".equalsIgnoreCase(status)) {
            switch (status) {
                case "current":
                    sql.append(" AND borrow_time IS NOT NULL AND actual_return_time IS NULL");
                    break;
                case "history":
                    sql.append(" AND actual_return_time IS NOT NULL");
                    break;
                case "reservation":
                    sql.append(" AND reserve_time IS NOT NULL AND borrow_time IS NULL");
                    break;
                case "overdue":
                    sql.append(" AND return_time < NOW() AND actual_return_time IS NULL");
                    break;
            }
        }

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            System.err.println("获取搜索结果总数失败: " + e.getMessage());
        }
        return 0;
    }

    @Override
    public boolean canRenew(Long id) {
        String sql = "SELECT return_time, borrow_time FROM borrow_record WHERE id = ? AND actual_return_time IS NULL";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Timestamp returnTime = rs.getTimestamp("return_time");
                Timestamp borrowTime = rs.getTimestamp("borrow_time");

                // 检查是否已经借出且未逾期
                if (borrowTime != null && returnTime != null) {
                    LocalDateTime now = LocalDateTime.now();
                    LocalDateTime returnDateTime = returnTime.toLocalDateTime();

                    // 可以续借的条件：未逾期且距离到期时间不超过7天
                    return now.isBefore(returnDateTime) && now.isAfter(returnDateTime.minusDays(7));
                }
            }

        } catch (SQLException e) {
            System.err.println("检查是否可以续借失败: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean renew(Long id, LocalDateTime newReturnTime) {
        String sql = "UPDATE borrow_record SET return_time = ? WHERE id = ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setTimestamp(1, Timestamp.valueOf(newReturnTime));
            stmt.setLong(2, id);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("续借失败: " + e.getMessage());
        }
        return false;
    }

    @Override
    public long countCurrentBorrows() {
        String sql = "SELECT COUNT(*) FROM borrow_record WHERE borrow_time IS NOT NULL AND actual_return_time IS NULL";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getLong(1);
            }

        } catch (SQLException e) {
            System.err.println("获取当前借阅总数失败: " + e.getMessage());
        }
        return 0;
    }

    @Override
    public long countOverdueBooks() {
        String sql = "SELECT COUNT(*) FROM borrow_record WHERE return_time < NOW() AND actual_return_time IS NULL";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getLong(1);
            }

        } catch (SQLException e) {
            System.err.println("获取逾期图书总数失败: " + e.getMessage());
        }
        return 0;
    }

    @Override
    public List<BorrowRecord> findRecentBorrows(int limit) {
        String sql = "SELECT * FROM borrow_record WHERE borrow_time IS NOT NULL ORDER BY borrow_time DESC LIMIT ?";
        List<BorrowRecord> records = new ArrayList<>();

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, limit);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                records.add(mapResultSetToBorrowRecord(rs));
            }

        } catch (SQLException e) {
            System.err.println("获取最新借阅记录失败: " + e.getMessage());
        }
        return records;
    }

    @Override
    public List<BorrowRecord> findRecentActivitiesByUserId(Long userId, int limit) {
        // 获取用户的最近活动记录，按时间倒序排列（包括预约、借阅、归还等活动）
        String sql = "SELECT * FROM borrow_record WHERE user_id = ? " +
                    "ORDER BY COALESCE(actual_return_time, borrow_time, reserve_time) DESC LIMIT ?";
        List<BorrowRecord> records = new ArrayList<>();

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, userId);
            stmt.setInt(2, limit);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                records.add(mapResultSetToBorrowRecord(rs));
            }

        } catch (SQLException e) {
            System.err.println("获取用户最近活动记录失败: " + e.getMessage());
        }
        return records;
    }

    /**
     * 将ResultSet映射为BorrowRecord对象
     */
    private BorrowRecord mapResultSetToBorrowRecord(ResultSet rs) throws SQLException {
        BorrowRecord record = new BorrowRecord();
        record.setId(rs.getLong("id"));
        record.setUserId(rs.getLong("user_id"));
        record.setBookId(rs.getLong("book_id"));

        Timestamp reserveTime = rs.getTimestamp("reserve_time");
        if (reserveTime != null) {
            record.setReserveTime(reserveTime.toLocalDateTime());
        }

        Timestamp borrowTime = rs.getTimestamp("borrow_time");
        if (borrowTime != null) {
            record.setBorrowTime(borrowTime.toLocalDateTime());
        }

        Timestamp returnTime = rs.getTimestamp("return_time");
        if (returnTime != null) {
            record.setReturnTime(returnTime.toLocalDateTime());
        }

        Timestamp actualReturnTime = rs.getTimestamp("actual_return_time");
        if (actualReturnTime != null) {
            record.setActualReturnTime(actualReturnTime.toLocalDateTime());
        }

        record.setIsDamaged(rs.getBoolean("is_damaged"));

        // 填充关联对象
        record.setUser(userDao.findById(record.getUserId()));
        record.setBook(bookDao.findById(record.getBookId()));

        return record;
    }

    @Override
    public int processOverdueBooks() {
        String sql = "CALL ProcessOverdueBooks()";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.execute();

            // 获取受影响的行数（这里简化处理，实际可能需要更复杂的逻辑）
            String countSql = "SELECT COUNT(*) FROM borrow_record WHERE is_damaged = TRUE AND actual_return_time IS NULL";
            try (PreparedStatement countStmt = conn.prepareStatement(countSql);
                 ResultSet rs = countStmt.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            System.err.println("执行逾期处理存储过程失败: " + e.getMessage());
        }
        return 0;
    }

    @Override
    public List<BorrowRecord> findDamagedRecords() {
        String sql = "SELECT * FROM borrow_record WHERE is_damaged = TRUE ORDER BY return_time DESC";
        List<BorrowRecord> records = new ArrayList<>();

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                BorrowRecord record = mapResultSetToBorrowRecord(rs);
                records.add(record);
            }

        } catch (SQLException e) {
            System.err.println("查询损毁记录失败: " + e.getMessage());
        }
        return records;
    }
}
