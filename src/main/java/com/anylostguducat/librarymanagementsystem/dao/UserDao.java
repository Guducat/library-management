package com.anylostguducat.librarymanagementsystem.dao;

import com.anylostguducat.librarymanagementsystem.model.User;
import java.util.List;

/**
 * 用户数据访问接口
 */
public interface UserDao {
    
    /**
     * 根据ID查找用户
     * @param id 用户ID
     * @return 用户对象，如果不存在则返回null
     */
    User findById(Long id);
    
    /**
     * 根据手机号查找用户
     * @param phone 手机号
     * @return 用户对象，如果不存在则返回null
     */
    User findByPhone(String phone);
    
    /**
     * 根据学号查找用户
     * @param studentId 学号
     * @return 用户对象，如果不存在则返回null
     */
    User findByStudentId(String studentId);
    
    /**
     * 用户登录验证
     * @param phone 手机号
     * @param passwordSha256 SHA256加密后的密码
     * @return 用户对象，如果验证失败则返回null
     */
    User login(String phone, String passwordSha256);
    
    /**
     * 创建新用户
     * @param user 用户对象
     * @return 创建成功返回true，否则返回false
     */
    boolean create(User user);
    
    /**
     * 更新用户信息
     * @param user 用户对象
     * @return 更新成功返回true，否则返回false
     */
    boolean update(User user);
    
    /**
     * 更新用户密码
     * @param userId 用户ID
     * @param newPasswordSha256 新密码（SHA256加密）
     * @return 更新成功返回true，否则返回false
     */
    boolean updatePassword(Long userId, String newPasswordSha256);
    
    /**
     * 更新用户状态
     * @param userId 用户ID
     * @param status 新状态
     * @return 更新成功返回true，否则返回false
     */
    boolean updateStatus(Long userId, User.Status status);
    
    /**
     * 删除用户
     * @param id 用户ID
     * @return 删除成功返回true，否则返回false
     */
    boolean delete(Long id);
    
    /**
     * 获取所有用户列表
     * @return 用户列表
     */
    List<User> findAll();
    
    /**
     * 根据角色查找用户
     * @param role 用户角色
     * @return 用户列表
     */
    List<User> findByRole(User.Role role);
    
    /**
     * 根据状态查找用户
     * @param status 用户状态
     * @return 用户列表
     */
    List<User> findByStatus(User.Status status);
    
    /**
     * 分页查询用户
     * @param offset 偏移量
     * @param limit 限制数量
     * @return 用户列表
     */
    List<User> findWithPagination(int offset, int limit);
    
    /**
     * 获取用户总数
     * @return 用户总数
     */
    int getTotalCount();
    
    /**
     * 检查手机号是否已存在
     * @param phone 手机号
     * @return 存在返回true，否则返回false
     */
    boolean existsByPhone(String phone);
    
    /**
     * 检查学号是否已存在
     * @param studentId 学号
     * @return 存在返回true，否则返回false
     */
    boolean existsByStudentId(String studentId);

    /**
     * 获取用户总数（统计用）
     * @return 用户总数
     */
    long countAll();

    /**
     * 获取最新注册的用户
     * @param limit 限制数量
     * @return 最新注册用户列表
     */
    List<User> findRecentUsers(int limit);
}
