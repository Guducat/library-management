package com.anylostguducat.librarymanagementsystem.model;

import java.time.LocalDateTime;

/**
 * 购书申请实体类
 * 对应数据库中的book_purchase_request表
 */
public class BookPurchaseRequest {
    
    public enum Status {
        PENDING,    // 待处理
        APPROVED,   // 已批准
        REJECTED,   // 已拒绝
        PURCHASED   // 已采购
    }
    
    private Long id;
    private Long userId;                    // 申请用户ID
    private String title;                   // 书名
    private String publisher;               // 出版社
    private String author;                  // 作者
    private String isbn;                    // ISBN号（可选）
    private Status status;                  // 申请状态
    private String adminComment;            // 管理员备注
    private LocalDateTime requestTime;      // 申请时间
    private LocalDateTime processTime;      // 处理时间
    private Long processedBy;               // 处理人ID
    private LocalDateTime createTime;       // 创建时间
    private LocalDateTime updateTime;       // 更新时间
    
    // 关联对象（用于查询时填充）
    private User user;                      // 申请用户
    private User processor;                 // 处理人
    
    // 默认构造函数
    public BookPurchaseRequest() {
        this.status = Status.PENDING;
        this.requestTime = LocalDateTime.now();
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }
    
    // 带参构造函数
    public BookPurchaseRequest(Long userId, String title, String publisher, String author) {
        this();
        this.userId = userId;
        this.title = title;
        this.publisher = publisher;
        this.author = author;
    }
    
    // 带ISBN的构造函数
    public BookPurchaseRequest(Long userId, String title, String publisher, String author, String isbn) {
        this(userId, title, publisher, author);
        this.isbn = isbn;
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
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getPublisher() {
        return publisher;
    }
    
    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }
    
    public String getAuthor() {
        return author;
    }
    
    public void setAuthor(String author) {
        this.author = author;
    }
    
    public String getIsbn() {
        return isbn;
    }
    
    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }
    
    public Status getStatus() {
        return status;
    }
    
    public void setStatus(Status status) {
        this.status = status;
    }
    
    public String getAdminComment() {
        return adminComment;
    }
    
    public void setAdminComment(String adminComment) {
        this.adminComment = adminComment;
    }
    
    public LocalDateTime getRequestTime() {
        return requestTime;
    }
    
    public void setRequestTime(LocalDateTime requestTime) {
        this.requestTime = requestTime;
    }
    
    public LocalDateTime getProcessTime() {
        return processTime;
    }
    
    public void setProcessTime(LocalDateTime processTime) {
        this.processTime = processTime;
    }
    
    public Long getProcessedBy() {
        return processedBy;
    }
    
    public void setProcessedBy(Long processedBy) {
        this.processedBy = processedBy;
    }
    
    public LocalDateTime getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
    
    public LocalDateTime getUpdateTime() {
        return updateTime;
    }
    
    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public User getProcessor() {
        return processor;
    }
    
    public void setProcessor(User processor) {
        this.processor = processor;
    }
    
    // 便利方法
    public boolean isPending() {
        return Status.PENDING.equals(this.status);
    }
    
    public boolean isApproved() {
        return Status.APPROVED.equals(this.status);
    }
    
    public boolean isRejected() {
        return Status.REJECTED.equals(this.status);
    }
    
    public boolean isPurchased() {
        return Status.PURCHASED.equals(this.status);
    }
    
    public boolean isProcessed() {
        return !Status.PENDING.equals(this.status);
    }
    
    public String getFormattedRequestTime() {
        if (requestTime == null) return "";
        return requestTime.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
    
    public String getFormattedProcessTime() {
        if (processTime == null) return "";
        return processTime.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
    
    public String getStatusDisplayName() {
        switch (status) {
            case PENDING:
                return "待处理";
            case APPROVED:
                return "已批准";
            case REJECTED:
                return "已拒绝";
            case PURCHASED:
                return "已采购";
            default:
                return "未知";
        }
    }
    
    @Override
    public String toString() {
        return "BookPurchaseRequest{" +
                "id=" + id +
                ", userId=" + userId +
                ", title='" + title + '\'' +
                ", publisher='" + publisher + '\'' +
                ", author='" + author + '\'' +
                ", isbn='" + isbn + '\'' +
                ", status=" + status +
                ", requestTime=" + requestTime +
                ", processTime=" + processTime +
                ", processedBy=" + processedBy +
                '}';
    }
}
