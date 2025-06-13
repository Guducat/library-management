package com.anylostguducat.librarymanagementsystem.dao.impl;

import com.anylostguducat.librarymanagementsystem.dao.BookPurchaseRequestDao;
import com.anylostguducat.librarymanagementsystem.model.BookPurchaseRequest;
import com.anylostguducat.librarymanagementsystem.model.User;
import com.anylostguducat.librarymanagementsystem.util.DatabaseUtil;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 购书申请数据访问实现类
 */
public class BookPurchaseRequestDaoImpl implements BookPurchaseRequestDao {
    
    @Override
    public boolean create(BookPurchaseRequest request) {
        String sql = "INSERT INTO book_purchase_request (user_id, title, publisher, author, isbn, status, request_time, create_time, update_time) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setLong(1, request.getUserId());
            stmt.setString(2, request.getTitle());
            stmt.setString(3, request.getPublisher());
            stmt.setString(4, request.getAuthor());
            stmt.setString(5, request.getIsbn());
            stmt.setString(6, request.getStatus().name());
            stmt.setTimestamp(7, Timestamp.valueOf(request.getRequestTime()));
            stmt.setTimestamp(8, Timestamp.valueOf(request.getCreateTime()));
            stmt.setTimestamp(9, Timestamp.valueOf(request.getUpdateTime()));
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    request.setId(generatedKeys.getLong(1));
                }
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("创建购书申请失败: " + e.getMessage());
        }
        return false;
    }
    
    @Override
    public BookPurchaseRequest findById(Long id) {
        String sql = "SELECT bpr.*, u.name as user_name, u.student_id, u.phone, " +
                    "p.name as processor_name " +
                    "FROM book_purchase_request bpr " +
                    "LEFT JOIN user u ON bpr.user_id = u.id " +
                    "LEFT JOIN user p ON bpr.processed_by = p.id " +
                    "WHERE bpr.id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToRequest(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("查询购书申请失败: " + e.getMessage());
        }
        return null;
    }
    
    @Override
    public boolean update(BookPurchaseRequest request) {
        String sql = "UPDATE book_purchase_request SET title = ?, publisher = ?, author = ?, isbn = ?, " +
                    "status = ?, admin_comment = ?, process_time = ?, processed_by = ?, update_time = ? " +
                    "WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, request.getTitle());
            stmt.setString(2, request.getPublisher());
            stmt.setString(3, request.getAuthor());
            stmt.setString(4, request.getIsbn());
            stmt.setString(5, request.getStatus().name());
            stmt.setString(6, request.getAdminComment());
            
            if (request.getProcessTime() != null) {
                stmt.setTimestamp(7, Timestamp.valueOf(request.getProcessTime()));
            } else {
                stmt.setNull(7, Types.TIMESTAMP);
            }
            
            if (request.getProcessedBy() != null) {
                stmt.setLong(8, request.getProcessedBy());
            } else {
                stmt.setNull(8, Types.BIGINT);
            }
            
            stmt.setTimestamp(9, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setLong(10, request.getId());
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("更新购书申请失败: " + e.getMessage());
        }
        return false;
    }
    
    @Override
    public boolean delete(Long id) {
        String sql = "DELETE FROM book_purchase_request WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("删除购书申请失败: " + e.getMessage());
        }
        return false;
    }
    
    @Override
    public List<BookPurchaseRequest> findByUserId(Long userId) {
        String sql = "SELECT bpr.*, u.name as user_name, u.student_id, u.phone, " +
                    "p.name as processor_name " +
                    "FROM book_purchase_request bpr " +
                    "LEFT JOIN user u ON bpr.user_id = u.id " +
                    "LEFT JOIN user p ON bpr.processed_by = p.id " +
                    "WHERE bpr.user_id = ? ORDER BY bpr.request_time DESC";
        
        List<BookPurchaseRequest> requests = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                requests.add(mapResultSetToRequest(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("根据用户ID查询购书申请失败: " + e.getMessage());
        }
        
        return requests;
    }
    
    @Override
    public List<BookPurchaseRequest> findByUserIdAndTimeRange(Long userId, String startTime, String endTime) {
        String sql = "SELECT bpr.*, u.name as user_name, u.student_id, u.phone, " +
                    "p.name as processor_name " +
                    "FROM book_purchase_request bpr " +
                    "LEFT JOIN user u ON bpr.user_id = u.id " +
                    "LEFT JOIN user p ON bpr.processed_by = p.id " +
                    "WHERE bpr.user_id = ? AND bpr.request_time BETWEEN ? AND ? " +
                    "ORDER BY bpr.request_time DESC";
        
        List<BookPurchaseRequest> requests = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            stmt.setString(2, startTime);
            stmt.setString(3, endTime);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                requests.add(mapResultSetToRequest(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("根据用户ID和时间范围查询购书申请失败: " + e.getMessage());
        }
        
        return requests;
    }
    
    @Override
    public List<BookPurchaseRequest> findByStatus(BookPurchaseRequest.Status status) {
        String sql = "SELECT bpr.*, u.name as user_name, u.student_id, u.phone, " +
                    "p.name as processor_name " +
                    "FROM book_purchase_request bpr " +
                    "LEFT JOIN user u ON bpr.user_id = u.id " +
                    "LEFT JOIN user p ON bpr.processed_by = p.id " +
                    "WHERE bpr.status = ? ORDER BY bpr.request_time DESC";
        
        List<BookPurchaseRequest> requests = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status.name());
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                requests.add(mapResultSetToRequest(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("根据状态查询购书申请失败: " + e.getMessage());
        }
        
        return requests;
    }
    
    @Override
    public List<BookPurchaseRequest> findAll() {
        String sql = "SELECT bpr.*, u.name as user_name, u.student_id, u.phone, " +
                    "p.name as processor_name " +
                    "FROM book_purchase_request bpr " +
                    "LEFT JOIN user u ON bpr.user_id = u.id " +
                    "LEFT JOIN user p ON bpr.processed_by = p.id " +
                    "ORDER BY bpr.request_time DESC";
        
        List<BookPurchaseRequest> requests = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                requests.add(mapResultSetToRequest(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("查询所有购书申请失败: " + e.getMessage());
        }
        
        return requests;
    }

    @Override
    public List<BookPurchaseRequest> findWithPagination(int offset, int limit) {
        String sql = "SELECT bpr.*, u.name as user_name, u.student_id, u.phone, " +
                    "p.name as processor_name " +
                    "FROM book_purchase_request bpr " +
                    "LEFT JOIN user u ON bpr.user_id = u.id " +
                    "LEFT JOIN user p ON bpr.processed_by = p.id " +
                    "ORDER BY bpr.request_time DESC LIMIT ? OFFSET ?";

        List<BookPurchaseRequest> requests = new ArrayList<>();

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, limit);
            stmt.setInt(2, offset);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                requests.add(mapResultSetToRequest(rs));
            }

        } catch (SQLException e) {
            System.err.println("分页查询购书申请失败: " + e.getMessage());
        }

        return requests;
    }

    @Override
    public int getTotalCount() {
        String sql = "SELECT COUNT(*) FROM book_purchase_request";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            System.err.println("获取购书申请总数失败: " + e.getMessage());
        }
        return 0;
    }

    @Override
    public List<BookPurchaseRequest> searchRequests(String title, String author, String publisher,
                                                   BookPurchaseRequest.Status status, Long userId,
                                                   int offset, int limit) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT bpr.*, u.name as user_name, u.student_id, u.phone, ");
        sql.append("p.name as processor_name ");
        sql.append("FROM book_purchase_request bpr ");
        sql.append("LEFT JOIN user u ON bpr.user_id = u.id ");
        sql.append("LEFT JOIN user p ON bpr.processed_by = p.id ");
        sql.append("WHERE 1=1 ");

        List<Object> params = new ArrayList<>();

        if (title != null && !title.trim().isEmpty()) {
            sql.append("AND bpr.title LIKE ? ");
            params.add("%" + title.trim() + "%");
        }

        if (author != null && !author.trim().isEmpty()) {
            sql.append("AND bpr.author LIKE ? ");
            params.add("%" + author.trim() + "%");
        }

        if (publisher != null && !publisher.trim().isEmpty()) {
            sql.append("AND bpr.publisher LIKE ? ");
            params.add("%" + publisher.trim() + "%");
        }

        if (status != null) {
            sql.append("AND bpr.status = ? ");
            params.add(status.name());
        }

        if (userId != null) {
            sql.append("AND bpr.user_id = ? ");
            params.add(userId);
        }

        sql.append("ORDER BY bpr.request_time DESC LIMIT ? OFFSET ?");
        params.add(limit);
        params.add(offset);

        List<BookPurchaseRequest> requests = new ArrayList<>();

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                requests.add(mapResultSetToRequest(rs));
            }

        } catch (SQLException e) {
            System.err.println("搜索购书申请失败: " + e.getMessage());
        }

        return requests;
    }

    @Override
    public int getSearchCount(String title, String author, String publisher,
                             BookPurchaseRequest.Status status, Long userId) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT COUNT(*) FROM book_purchase_request bpr WHERE 1=1 ");

        List<Object> params = new ArrayList<>();

        if (title != null && !title.trim().isEmpty()) {
            sql.append("AND bpr.title LIKE ? ");
            params.add("%" + title.trim() + "%");
        }

        if (author != null && !author.trim().isEmpty()) {
            sql.append("AND bpr.author LIKE ? ");
            params.add("%" + author.trim() + "%");
        }

        if (publisher != null && !publisher.trim().isEmpty()) {
            sql.append("AND bpr.publisher LIKE ? ");
            params.add("%" + publisher.trim() + "%");
        }

        if (status != null) {
            sql.append("AND bpr.status = ? ");
            params.add(status.name());
        }

        if (userId != null) {
            sql.append("AND bpr.user_id = ? ");
            params.add(userId);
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
    public boolean updateStatus(Long id, BookPurchaseRequest.Status status, Long processedBy, String adminComment) {
        String sql = "UPDATE book_purchase_request SET status = ?, processed_by = ?, admin_comment = ?, " +
                    "process_time = ?, update_time = ? WHERE id = ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status.name());

            if (processedBy != null) {
                stmt.setLong(2, processedBy);
            } else {
                stmt.setNull(2, Types.BIGINT);
            }

            stmt.setString(3, adminComment);
            stmt.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setLong(6, id);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("更新申请状态失败: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean hasRecentRequest(Long userId, int hours) {
        String sql = "SELECT COUNT(*) FROM book_purchase_request WHERE user_id = ? " +
                    "AND request_time >= DATE_SUB(NOW(), INTERVAL ? HOUR)";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, userId);
            stmt.setInt(2, hours);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            System.err.println("检查最近申请失败: " + e.getMessage());
        }
        return false;
    }

    @Override
    public String getLastRequestTime(Long userId) {
        String sql = "SELECT MAX(request_time) FROM book_purchase_request WHERE user_id = ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Timestamp timestamp = rs.getTimestamp(1);
                if (timestamp != null) {
                    return timestamp.toLocalDateTime().format(
                        java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                }
            }

        } catch (SQLException e) {
            System.err.println("获取最近申请时间失败: " + e.getMessage());
        }
        return null;
    }

    @Override
    public long countPendingRequests() {
        String sql = "SELECT COUNT(*) FROM book_purchase_request WHERE status = 'PENDING'";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getLong(1);
            }

        } catch (SQLException e) {
            System.err.println("获取待处理申请数量失败: " + e.getMessage());
        }
        return 0;
    }

    @Override
    public List<BookPurchaseRequest> findRecentRequests(int limit) {
        String sql = "SELECT bpr.*, u.name as user_name, u.student_id, u.phone, " +
                    "p.name as processor_name " +
                    "FROM book_purchase_request bpr " +
                    "LEFT JOIN user u ON bpr.user_id = u.id " +
                    "LEFT JOIN user p ON bpr.processed_by = p.id " +
                    "ORDER BY bpr.request_time DESC LIMIT ?";

        List<BookPurchaseRequest> requests = new ArrayList<>();

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, limit);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                requests.add(mapResultSetToRequest(rs));
            }

        } catch (SQLException e) {
            System.err.println("获取最新申请失败: " + e.getMessage());
        }

        return requests;
    }

    @Override
    public List<BookPurchaseRequest> findByProcessedBy(Long processedBy) {
        String sql = "SELECT bpr.*, u.name as user_name, u.student_id, u.phone, " +
                    "p.name as processor_name " +
                    "FROM book_purchase_request bpr " +
                    "LEFT JOIN user u ON bpr.user_id = u.id " +
                    "LEFT JOIN user p ON bpr.processed_by = p.id " +
                    "WHERE bpr.processed_by = ? ORDER BY bpr.process_time DESC";

        List<BookPurchaseRequest> requests = new ArrayList<>();

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, processedBy);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                requests.add(mapResultSetToRequest(rs));
            }

        } catch (SQLException e) {
            System.err.println("根据处理人查询申请失败: " + e.getMessage());
        }

        return requests;
    }

    @Override
    public int[] getUserRequestStats(Long userId) {
        String sql = "SELECT " +
                    "COUNT(*) as total, " +
                    "SUM(CASE WHEN status = 'PENDING' THEN 1 ELSE 0 END) as pending, " +
                    "SUM(CASE WHEN status = 'APPROVED' THEN 1 ELSE 0 END) as approved, " +
                    "SUM(CASE WHEN status = 'REJECTED' THEN 1 ELSE 0 END) as rejected, " +
                    "SUM(CASE WHEN status = 'PURCHASED' THEN 1 ELSE 0 END) as purchased " +
                    "FROM book_purchase_request WHERE user_id = ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new int[]{
                    rs.getInt("total"),
                    rs.getInt("pending"),
                    rs.getInt("approved"),
                    rs.getInt("rejected"),
                    rs.getInt("purchased")
                };
            }

        } catch (SQLException e) {
            System.err.println("获取用户申请统计失败: " + e.getMessage());
        }
        return new int[]{0, 0, 0, 0, 0};
    }

    /**
     * 将ResultSet映射为BookPurchaseRequest对象
     */
    private BookPurchaseRequest mapResultSetToRequest(ResultSet rs) throws SQLException {
        BookPurchaseRequest request = new BookPurchaseRequest();

        request.setId(rs.getLong("id"));
        request.setUserId(rs.getLong("user_id"));
        request.setTitle(rs.getString("title"));
        request.setPublisher(rs.getString("publisher"));
        request.setAuthor(rs.getString("author"));
        request.setIsbn(rs.getString("isbn"));
        request.setStatus(BookPurchaseRequest.Status.valueOf(rs.getString("status")));
        request.setAdminComment(rs.getString("admin_comment"));

        // 处理时间字段
        Timestamp requestTime = rs.getTimestamp("request_time");
        if (requestTime != null) {
            request.setRequestTime(requestTime.toLocalDateTime());
        }

        Timestamp processTime = rs.getTimestamp("process_time");
        if (processTime != null) {
            request.setProcessTime(processTime.toLocalDateTime());
        }

        Timestamp createTime = rs.getTimestamp("create_time");
        if (createTime != null) {
            request.setCreateTime(createTime.toLocalDateTime());
        }

        Timestamp updateTime = rs.getTimestamp("update_time");
        if (updateTime != null) {
            request.setUpdateTime(updateTime.toLocalDateTime());
        }

        // 处理可能为null的processedBy字段
        long processedBy = rs.getLong("processed_by");
        if (!rs.wasNull()) {
            request.setProcessedBy(processedBy);
        }

        // 填充关联的用户信息
        String userName = rs.getString("user_name");
        if (userName != null) {
            User user = new User();
            user.setId(request.getUserId());
            user.setName(userName);
            user.setStudentId(rs.getString("student_id"));
            user.setPhone(rs.getString("phone"));
            request.setUser(user);
        }

        // 填充处理人信息
        String processorName = rs.getString("processor_name");
        if (processorName != null && request.getProcessedBy() != null) {
            User processor = new User();
            processor.setId(request.getProcessedBy());
            processor.setName(processorName);
            request.setProcessor(processor);
        }

        return request;
    }
}
