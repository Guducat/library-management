package com.anylostguducat.librarymanagementsystem.model;

import java.time.LocalDateTime;

/**
 * 借阅记录实体类
 * 对应数据库中的BORROW_RECORD表
 */
public class BorrowRecord {
    
    private Long id;
    private Long userId;                    // 用户ID
    private Long bookId;                    // 图书ID
    private LocalDateTime reserveTime;      // 预约时间
    private LocalDateTime borrowTime;       // 借出时间
    private LocalDateTime returnTime;       // 应还时间
    private LocalDateTime actualReturnTime; // 实际归还时间
    private Boolean isDamaged;              // 是否损坏
    
    // 关联对象（用于查询时填充）
    private User user;
    private Book book;
    
    // 默认构造函数
    public BorrowRecord() {
        this.isDamaged = false;
    }
    
    // 带参构造函数
    public BorrowRecord(Long userId, Long bookId) {
        this();
        this.userId = userId;
        this.bookId = bookId;
        this.reserveTime = LocalDateTime.now();
    }
    
    // Getter和Setter方法
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public Long getBookId() {
        return bookId;
    }
    
    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }
    
    public LocalDateTime getReserveTime() {
        return reserveTime;
    }
    
    public void setReserveTime(LocalDateTime reserveTime) {
        this.reserveTime = reserveTime;
    }
    
    public LocalDateTime getBorrowTime() {
        return borrowTime;
    }
    
    public void setBorrowTime(LocalDateTime borrowTime) {
        this.borrowTime = borrowTime;
    }
    
    public LocalDateTime getReturnTime() {
        return returnTime;
    }
    
    public void setReturnTime(LocalDateTime returnTime) {
        this.returnTime = returnTime;
    }
    
    public LocalDateTime getActualReturnTime() {
        return actualReturnTime;
    }
    
    public void setActualReturnTime(LocalDateTime actualReturnTime) {
        this.actualReturnTime = actualReturnTime;
    }
    
    public Boolean getIsDamaged() {
        return isDamaged;
    }
    
    public void setIsDamaged(Boolean isDamaged) {
        this.isDamaged = isDamaged;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public Book getBook() {
        return book;
    }
    
    public void setBook(Book book) {
        this.book = book;
    }
    
    // 便利方法
    public boolean isOverdue() {
        if (returnTime == null) return false;
        LocalDateTime now = LocalDateTime.now();
        return actualReturnTime == null && now.isAfter(returnTime);
    }

    // 为JSP EL表达式提供的getter方法
    public boolean getIsOverdue() {
        return isOverdue();
    }
    
    public boolean isReturned() {
        return actualReturnTime != null;
    }
    
    public boolean isBorrowed() {
        return borrowTime != null && actualReturnTime == null;
    }
    
    public boolean isReserved() {
        return reserveTime != null && borrowTime == null;
    }
    
    @Override
    public String toString() {
        return "BorrowRecord{" +
                "id=" + id +
                ", userId=" + userId +
                ", bookId=" + bookId +
                ", reserveTime=" + reserveTime +
                ", borrowTime=" + borrowTime +
                ", returnTime=" + returnTime +
                ", actualReturnTime=" + actualReturnTime +
                ", isDamaged=" + isDamaged +
                '}';
    }
}
