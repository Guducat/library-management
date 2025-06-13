package com.anylostguducat.librarymanagementsystem.model;

import java.time.LocalDateTime;

/**
 * 用户实体类
 * 对应数据库中的USER表
 */
public class User {
    
    public enum Role {
        STUDENT, ADMIN, SUPER_ADMIN
    }
    
    public enum Status {
        ACTIVE, LOCKED, EXPIRED
    }
    
    private Long id;
    private String phone;           // 手机号
    private String studentId;       // 学号
    private String name;            // 姓名
    private String passwordSha256;  // SHA256加密密码
    private Role role;              // 角色
    private Status status;          // 状态
    private LocalDateTime createTime; // 创建时间
    
    // 默认构造函数
    public User() {
        this.role = Role.STUDENT;
        this.status = Status.ACTIVE;
        this.createTime = LocalDateTime.now();
    }
    
    // 带参构造函数
    public User(String phone, String studentId, String name, String passwordSha256) {
        this();
        this.phone = phone;
        this.studentId = studentId;
        this.name = name;
        this.passwordSha256 = passwordSha256;
    }
    
    // Getter和Setter方法
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public String getStudentId() {
        return studentId;
    }
    
    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getPasswordSha256() {
        return passwordSha256;
    }
    
    public void setPasswordSha256(String passwordSha256) {
        this.passwordSha256 = passwordSha256;
    }
    
    public Role getRole() {
        return role;
    }
    
    public void setRole(Role role) {
        this.role = role;
    }
    
    public Status getStatus() {
        return status;
    }
    
    public void setStatus(Status status) {
        this.status = status;
    }
    
    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
    
    public String getFormattedCreateTime() {
        return createTime.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
    
    // 便利方法
    public boolean isActive() {
        return Status.ACTIVE.equals(this.status);
    }
    
    public boolean isAdmin() {
        return Role.ADMIN.equals(this.role) || Role.SUPER_ADMIN.equals(this.role);
    }
    
    public boolean isSuperAdmin() {
        return Role.SUPER_ADMIN.equals(this.role);
    }
    
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", phone='" + phone + '\'' +
                ", studentId='" + studentId + '\'' +
                ", name='" + name + '\'' +
                ", role=" + role +
                ", status=" + status +
                ", createTime=" + createTime +
                '}';
    }
}
