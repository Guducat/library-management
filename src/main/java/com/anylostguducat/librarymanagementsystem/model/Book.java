package com.anylostguducat.librarymanagementsystem.model;

import java.time.LocalDateTime;

/**
 * 图书实体类
 * 对应数据库中的BOOK表
 */
public class Book {
    
    public enum Status {
        AVAILABLE,  // 可借阅
        BORROWED,   // 已借出
        RESERVED,   // 已预约
        DAMAGED     // 已损毁
    }
    
    private Long id;
    private String isbn;        // ISBN号
    private String title;       // 书名
    private String author;      // 作者
    private String category;    // 分类
    private String location;    // 书架位置
    private String publisher;   // 出版社
    private Integer publishYear; // 出版年份
    private Integer pages;      // 页数
    private Double price;       // 价格
    private Status status;      // 状态
    private LocalDateTime createdAt;  // 创建时间
    private LocalDateTime updatedAt;  // 更新时间
    
    // 默认构造函数
    public Book() {
        this.status = Status.AVAILABLE;
    }
    
    // 带参构造函数
    public Book(String isbn, String title, String author, String category, String location) {
        this();
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.category = category;
        this.location = location;
    }
    
    // Getter和Setter方法
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getIsbn() {
        return isbn;
    }
    
    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getAuthor() {
        return author;
    }
    
    public void setAuthor(String author) {
        this.author = author;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public Integer getPublishYear() {
        return publishYear;
    }

    public void setPublishYear(Integer publishYear) {
        this.publishYear = publishYear;
    }

    public Integer getPages() {
        return pages;
    }

    public void setPages(Integer pages) {
        this.pages = pages;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    // 便利方法
    public boolean isAvailable() {
        return Status.AVAILABLE.equals(this.status);
    }
    
    public boolean isBorrowed() {
        return Status.BORROWED.equals(this.status);
    }
    
    public boolean isReserved() {
        return Status.RESERVED.equals(this.status);
    }

    public boolean isDamaged() {
        return Status.DAMAGED.equals(this.status);
    }
    
    @Override
    public String toString() {
        return "Book{" +
                "id=" + id +
                ", isbn='" + isbn + '\'' +
                ", title='" + title + '\'' +
                ", author='" + author + '\'' +
                ", category='" + category + '\'' +
                ", location='" + location + '\'' +
                ", status=" + status +
                '}';
    }
}
