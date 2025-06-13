package com.anylostguducat.librarymanagementsystem.dao.impl;

import com.anylostguducat.librarymanagementsystem.dao.UserDao;
import com.anylostguducat.librarymanagementsystem.model.User;
import com.anylostguducat.librarymanagementsystem.util.DatabaseUtil;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户数据访问实现类
 */
public class UserDaoImpl implements UserDao {
    
    @Override
    public User findById(Long id) {
        String sql = "SELECT * FROM user WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("查询用户失败: " + e.getMessage());
        }
        return null;
    }
    
    @Override
    public User findByPhone(String phone) {
        String sql = "SELECT * FROM user WHERE phone = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, phone);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("根据手机号查询用户失败: " + e.getMessage());
        }
        return null;
    }
    
    @Override
    public User findByStudentId(String studentId) {
        String sql = "SELECT * FROM user WHERE student_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, studentId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("根据学号查询用户失败: " + e.getMessage());
        }
        return null;
    }
    
    @Override
    public User login(String phone, String passwordSha256) {
        String sql = "SELECT * FROM user WHERE phone = ? AND password_sha256 = ? AND status = 'ACTIVE'";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, phone);
            stmt.setString(2, passwordSha256);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("用户登录验证失败: " + e.getMessage());
        }
        return null;
    }
    
    @Override
    public boolean create(User user) {
        String sql = "INSERT INTO user (phone, student_id, name, password_sha256, role, status, create_time) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, user.getPhone());
            stmt.setString(2, user.getStudentId());
            stmt.setString(3, user.getName());
            stmt.setString(4, user.getPasswordSha256());
            stmt.setString(5, user.getRole().name());
            stmt.setString(6, user.getStatus().name());
            stmt.setTimestamp(7, Timestamp.valueOf(user.getCreateTime()));
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    user.setId(generatedKeys.getLong(1));
                }
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("创建用户失败: " + e.getMessage());
        }
        return false;
    }
    
    @Override
    public boolean update(User user) {
        String sql = "UPDATE user SET phone = ?, student_id = ?, name = ?, role = ?, status = ? WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, user.getPhone());
            stmt.setString(2, user.getStudentId());
            stmt.setString(3, user.getName());
            stmt.setString(4, user.getRole().name());
            stmt.setString(5, user.getStatus().name());
            stmt.setLong(6, user.getId());
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("更新用户失败: " + e.getMessage());
        }
        return false;
    }
    
    @Override
    public boolean updatePassword(Long userId, String newPasswordSha256) {
        String sql = "UPDATE user SET password_sha256 = ? WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, newPasswordSha256);
            stmt.setLong(2, userId);
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("更新用户密码失败: " + e.getMessage());
        }
        return false;
    }
    
    @Override
    public boolean updateStatus(Long userId, User.Status status) {
        String sql = "UPDATE user SET status = ? WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status.name());
            stmt.setLong(2, userId);
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("更新用户状态失败: " + e.getMessage());
        }
        return false;
    }
    
    @Override
    public boolean delete(Long id) {
        String sql = "DELETE FROM user WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("删除用户失败: " + e.getMessage());
        }
        return false;
    }
    
    @Override
    public List<User> findAll() {
        String sql = "SELECT * FROM user ORDER BY create_time DESC";
        List<User> users = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("查询所有用户失败: " + e.getMessage());
        }
        
        return users;
    }
    
    @Override
    public List<User> findByRole(User.Role role) {
        String sql = "SELECT * FROM user WHERE role = ? ORDER BY create_time DESC";
        List<User> users = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, role.name());
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("根据角色查询用户失败: " + e.getMessage());
        }
        
        return users;
    }
    
    @Override
    public List<User> findByStatus(User.Status status) {
        String sql = "SELECT * FROM user WHERE status = ? ORDER BY create_time DESC";
        List<User> users = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status.name());
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("根据状态查询用户失败: " + e.getMessage());
        }
        
        return users;
    }
    
    @Override
    public List<User> findWithPagination(int offset, int limit) {
        String sql = "SELECT * FROM user ORDER BY create_time DESC LIMIT ? OFFSET ?";
        List<User> users = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, limit);
            stmt.setInt(2, offset);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("分页查询用户失败: " + e.getMessage());
        }
        
        return users;
    }
    
    @Override
    public int getTotalCount() {
        String sql = "SELECT COUNT(*) FROM user";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            
        } catch (SQLException e) {
            System.err.println("获取用户总数失败: " + e.getMessage());
        }
        return 0;
    }
    
    @Override
    public boolean existsByPhone(String phone) {
        String sql = "SELECT COUNT(*) FROM user WHERE phone = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, phone);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("检查手机号是否存在失败: " + e.getMessage());
        }
        return false;
    }
    
    @Override
    public boolean existsByStudentId(String studentId) {
        String sql = "SELECT COUNT(*) FROM user WHERE student_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, studentId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("检查学号是否存在失败: " + e.getMessage());
        }
        return false;
    }

    @Override
    public long countAll() {
        String sql = "SELECT COUNT(*) FROM user";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getLong(1);
            }

        } catch (SQLException e) {
            System.err.println("获取用户总数失败: " + e.getMessage());
        }
        return 0;
    }

    @Override
    public List<User> findRecentUsers(int limit) {
        String sql = "SELECT * FROM user ORDER BY create_time DESC LIMIT ?";
        List<User> users = new ArrayList<>();

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, limit);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }

        } catch (SQLException e) {
            System.err.println("获取最新注册用户失败: " + e.getMessage());
        }
        return users;
    }

    /**
     * 将ResultSet映射为User对象
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getLong("id"));
        user.setPhone(rs.getString("phone"));
        user.setStudentId(rs.getString("student_id"));
        user.setName(rs.getString("name"));
        user.setPasswordSha256(rs.getString("password_sha256"));
        user.setRole(User.Role.valueOf(rs.getString("role")));
        user.setStatus(User.Status.valueOf(rs.getString("status")));

        Timestamp createTime = rs.getTimestamp("create_time");
        if (createTime != null) {
            user.setCreateTime(createTime.toLocalDateTime());
        }

        return user;
    }
}
