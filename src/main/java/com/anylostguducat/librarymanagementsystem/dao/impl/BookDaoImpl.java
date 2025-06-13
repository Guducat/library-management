package com.anylostguducat.librarymanagementsystem.dao.impl;

import com.anylostguducat.librarymanagementsystem.dao.BookDao;
import com.anylostguducat.librarymanagementsystem.model.Book;
import com.anylostguducat.librarymanagementsystem.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 图书数据访问实现类
 */
public class BookDaoImpl implements BookDao {
    
    @Override
    public boolean create(Book book) {
        String sql = "INSERT INTO book (isbn, title, author, category, location, publisher, publish_year, pages, price, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, book.getIsbn());
            stmt.setString(2, book.getTitle());
            stmt.setString(3, book.getAuthor());
            stmt.setString(4, book.getCategory());
            stmt.setString(5, book.getLocation());
            stmt.setString(6, book.getPublisher());

            // 处理可能为null的Integer字段
            if (book.getPublishYear() != null) {
                stmt.setInt(7, book.getPublishYear());
            } else {
                stmt.setNull(7, java.sql.Types.INTEGER);
            }

            if (book.getPages() != null) {
                stmt.setInt(8, book.getPages());
            } else {
                stmt.setNull(8, java.sql.Types.INTEGER);
            }

            // 处理可能为null的Double字段
            if (book.getPrice() != null) {
                stmt.setDouble(9, book.getPrice());
            } else {
                stmt.setNull(9, java.sql.Types.DECIMAL);
            }

            stmt.setString(10, book.getStatus().name());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    book.setId(generatedKeys.getLong(1));
                }
                return true;
            }

        } catch (SQLException e) {
            System.err.println("创建图书失败: " + e.getMessage());
        }
        return false;
    }
    
    @Override
    public Book findById(Long id) {
        String sql = "SELECT * FROM book WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToBook(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("查找图书失败: " + e.getMessage());
        }
        return null;
    }
    
    @Override
    public Book findByIsbn(String isbn) {
        String sql = "SELECT * FROM book WHERE isbn = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, isbn);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToBook(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("根据ISBN查找图书失败: " + e.getMessage());
        }
        return null;
    }
    
    @Override
    public boolean update(Book book) {
        String sql = "UPDATE book SET isbn = ?, title = ?, author = ?, category = ?, location = ?, publisher = ?, publish_year = ?, pages = ?, price = ?, status = ? WHERE id = ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, book.getIsbn());
            stmt.setString(2, book.getTitle());
            stmt.setString(3, book.getAuthor());
            stmt.setString(4, book.getCategory());
            stmt.setString(5, book.getLocation());
            stmt.setString(6, book.getPublisher());

            // 处理可能为null的Integer字段
            if (book.getPublishYear() != null) {
                stmt.setInt(7, book.getPublishYear());
            } else {
                stmt.setNull(7, java.sql.Types.INTEGER);
            }

            if (book.getPages() != null) {
                stmt.setInt(8, book.getPages());
            } else {
                stmt.setNull(8, java.sql.Types.INTEGER);
            }

            // 处理可能为null的Double字段
            if (book.getPrice() != null) {
                stmt.setDouble(9, book.getPrice());
            } else {
                stmt.setNull(9, java.sql.Types.DECIMAL);
            }

            stmt.setString(10, book.getStatus().name());
            stmt.setLong(11, book.getId());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("更新图书失败: " + e.getMessage());
        }
        return false;
    }
    
    @Override
    public boolean delete(Long id) {
        String sql = "DELETE FROM book WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("删除图书失败: " + e.getMessage());
        }
        return false;
    }
    
    @Override
    public List<Book> findAll() {
        String sql = "SELECT * FROM book ORDER BY id DESC";
        List<Book> books = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                books.add(mapResultSetToBook(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("获取所有图书失败: " + e.getMessage());
        }
        return books;
    }
    
    @Override
    public List<Book> findWithPagination(int offset, int limit) {
        String sql = "SELECT * FROM book ORDER BY id DESC LIMIT ? OFFSET ?";
        List<Book> books = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, limit);
            stmt.setInt(2, offset);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                books.add(mapResultSetToBook(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("分页查询图书失败: " + e.getMessage());
        }
        return books;
    }
    
    @Override
    public int getTotalCount() {
        String sql = "SELECT COUNT(*) FROM book";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            
        } catch (SQLException e) {
            System.err.println("获取图书总数失败: " + e.getMessage());
        }
        return 0;
    }
    
    @Override
    public List<Book> searchBooks(String title, String author, String isbn, String category,
                                 String keyword, int offset, int limit) {
        StringBuilder sql = new StringBuilder("SELECT * FROM book WHERE 1=1");
        List<Object> params = new ArrayList<>();

        // 构建动态查询条件
        if (title != null && !title.trim().isEmpty()) {
            sql.append(" AND title LIKE ?");
            params.add("%" + title.trim() + "%");
        }

        if (author != null && !author.trim().isEmpty()) {
            sql.append(" AND author LIKE ?");
            params.add("%" + author.trim() + "%");
        }

        if (isbn != null && !isbn.trim().isEmpty()) {
            sql.append(" AND isbn = ?");
            params.add(isbn.trim());
        }

        if (category != null && !category.trim().isEmpty()) {
            sql.append(" AND category = ?");
            params.add(category.trim());
        }

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND MATCH(title, author, category) AGAINST(? IN NATURAL LANGUAGE MODE)");
            params.add(keyword.trim());
        }

        sql.append(" ORDER BY id DESC LIMIT ? OFFSET ?");
        params.add(limit);
        params.add(offset);

        List<Book> books = new ArrayList<>();

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            // 设置参数
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                books.add(mapResultSetToBook(rs));
            }

        } catch (SQLException e) {
            System.err.println("搜索图书失败: " + e.getMessage());
        }
        return books;
    }

    @Override
    public int getSearchCount(String title, String author, String isbn, String category, String keyword) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM book WHERE 1=1");
        List<Object> params = new ArrayList<>();

        // 构建动态查询条件（与搜索方法相同）
        if (title != null && !title.trim().isEmpty()) {
            sql.append(" AND title LIKE ?");
            params.add("%" + title.trim() + "%");
        }

        if (author != null && !author.trim().isEmpty()) {
            sql.append(" AND author LIKE ?");
            params.add("%" + author.trim() + "%");
        }

        if (isbn != null && !isbn.trim().isEmpty()) {
            sql.append(" AND isbn = ?");
            params.add(isbn.trim());
        }

        if (category != null && !category.trim().isEmpty()) {
            sql.append(" AND category = ?");
            params.add(category.trim());
        }

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND MATCH(title, author, category) AGAINST(? IN NATURAL LANGUAGE MODE)");
            params.add(keyword.trim());
        }

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            // 设置参数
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
    public List<String> getAllCategories() {
        String sql = "SELECT DISTINCT category FROM book WHERE category IS NOT NULL ORDER BY category";
        List<String> categories = new ArrayList<>();

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                String category = rs.getString("category");
                if (category != null && !category.trim().isEmpty()) {
                    categories.add(category);
                }
            }

        } catch (SQLException e) {
            System.err.println("获取所有分类失败: " + e.getMessage());
        }
        return categories;
    }

    @Override
    public boolean existsByIsbn(String isbn) {
        String sql = "SELECT COUNT(*) FROM book WHERE isbn = ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, isbn);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            System.err.println("检查ISBN是否存在失败: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean existsByLocation(String location) {
        String sql = "SELECT COUNT(*) FROM book WHERE location = ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, location);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            System.err.println("检查书架位置是否存在失败: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean existsByIsbnExcludeId(String isbn, Long excludeId) {
        String sql = "SELECT COUNT(*) FROM book WHERE isbn = ? AND id != ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, isbn);
            stmt.setLong(2, excludeId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            System.err.println("检查ISBN是否存在失败: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean existsByLocationExcludeId(String location, Long excludeId) {
        String sql = "SELECT COUNT(*) FROM book WHERE location = ? AND id != ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, location);
            stmt.setLong(2, excludeId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            System.err.println("检查书架位置是否存在失败: " + e.getMessage());
        }
        return false;
    }

    @Override
    public List<Book> findByStatus(Book.Status status) {
        String sql = "SELECT * FROM book WHERE status = ? ORDER BY id DESC";
        List<Book> books = new ArrayList<>();

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status.name());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                books.add(mapResultSetToBook(rs));
            }

        } catch (SQLException e) {
            System.err.println("根据状态查询图书失败: " + e.getMessage());
        }
        return books;
    }

    @Override
    public boolean updateStatus(Long id, Book.Status status) {
        String sql = "UPDATE book SET status = ? WHERE id = ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status.name());
            stmt.setLong(2, id);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("更新图书状态失败: " + e.getMessage());
        }
        return false;
    }

    @Override
    public long countAll() {
        String sql = "SELECT COUNT(*) FROM book";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getLong(1);
            }

        } catch (SQLException e) {
            System.err.println("获取图书总数失败: " + e.getMessage());
        }
        return 0;
    }

    /**
     * 将ResultSet映射为Book对象
     */
    private Book mapResultSetToBook(ResultSet rs) throws SQLException {
        Book book = new Book();
        book.setId(rs.getLong("id"));
        book.setIsbn(rs.getString("isbn"));
        book.setTitle(rs.getString("title"));
        book.setAuthor(rs.getString("author"));
        book.setCategory(rs.getString("category"));
        book.setLocation(rs.getString("location"));
        book.setPublisher(rs.getString("publisher"));

        // 处理可能为null的Integer字段
        int publishYear = rs.getInt("publish_year");
        if (!rs.wasNull()) {
            book.setPublishYear(publishYear);
        }

        int pages = rs.getInt("pages");
        if (!rs.wasNull()) {
            book.setPages(pages);
        }

        // 处理可能为null的Double字段
        double price = rs.getDouble("price");
        if (!rs.wasNull()) {
            book.setPrice(price);
        }

        book.setStatus(Book.Status.valueOf(rs.getString("status")));

        // 处理时间字段
        java.sql.Timestamp createTime = rs.getTimestamp("create_time");
        if (createTime != null) {
            book.setCreatedAt(createTime.toLocalDateTime());
        }

        java.sql.Timestamp updateTime = rs.getTimestamp("update_time");
        if (updateTime != null) {
            book.setUpdatedAt(updateTime.toLocalDateTime());
        }

        return book;
    }
}
