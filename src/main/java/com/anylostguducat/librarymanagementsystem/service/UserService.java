package com.anylostguducat.librarymanagementsystem.service;

import com.anylostguducat.librarymanagementsystem.dao.UserDao;
import com.anylostguducat.librarymanagementsystem.dao.impl.UserDaoImpl;
import com.anylostguducat.librarymanagementsystem.model.User;
import com.anylostguducat.librarymanagementsystem.util.PasswordUtil;

import java.util.List;

/**
 * 用户业务逻辑服务类
 */
public class UserService {

    private final UserDao userDao;

    public UserService() {
        this.userDao = new UserDaoImpl();
    }

    /**
     * 用户注册
     * @param phone 手机号
     * @param studentId 学号
     * @param name 姓名
     * @param password 原始密码
     * @return 注册结果信息
     */
    public ServiceResult<User> register(String phone, String studentId, String name, String password) {
        // 参数验证
        if (phone == null || phone.trim().isEmpty()) {
            return ServiceResult.error("手机号不能为空");
        }
        if (studentId == null || studentId.trim().isEmpty()) {
            return ServiceResult.error("学号不能为空");
        }
        if (name == null || name.trim().isEmpty()) {
            return ServiceResult.error("姓名不能为空");
        }
        if (password == null || password.trim().isEmpty()) {
            return ServiceResult.error("密码不能为空");
        }

        // 手机号格式验证
        if (!phone.matches("^1[3-9]\\d{9}$")) {
            return ServiceResult.error("手机号格式不正确");
        }

        // 密码强度验证
        if (!PasswordUtil.isPasswordStrong(password)) {
            return ServiceResult.error("密码强度不够，" + PasswordUtil.getPasswordStrengthDescription(password));
        }

        // 检查手机号是否已存在
        if (userDao.existsByPhone(phone)) {
            return ServiceResult.error("手机号已被注册");
        }

        // 检查学号是否已存在
        if (userDao.existsByStudentId(studentId)) {
            return ServiceResult.error("学号已被注册");
        }

        // 创建用户
        String encryptedPassword = PasswordUtil.encryptPassword(password);
        User user = new User(phone, studentId, name, encryptedPassword);

        if (userDao.create(user)) {
            return ServiceResult.success(user, "注册成功");
        } else {
            return ServiceResult.error("注册失败，请稍后重试");
        }
    }

    /**
     * 用户登录
     * @param phone 手机号
     * @param password 原始密码
     * @return 登录结果
     */
    public ServiceResult<User> login(String phone, String password) {
        if (phone == null || phone.trim().isEmpty()) {
            return ServiceResult.error("手机号不能为空");
        }
        if (password == null || password.trim().isEmpty()) {
            return ServiceResult.error("密码不能为空");
        }

        // 先根据手机号获取用户（不限制状态），以便给出准确提示
        User user = userDao.findByPhone(phone.trim());
        return evaluateLogin(user, password);
    }

    /**
     * 通过手机号获取用户信息
     * @param phone 手机号
     * @return 用户信息
     */
    public ServiceResult<User> getUserByPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return ServiceResult.error("手机号不能为空");
        }

        User user = userDao.findByPhone(phone);
        if (user == null) {
            return ServiceResult.error("用户不存在");
        }

        if (!user.isActive()) {
            return ServiceResult.error("账户已被锁定或过期");
        }

        return ServiceResult.success(user, "获取用户信息成功");
    }

    /**
     * 获取用户个人信息
     * @param userId 用户ID
     * @param currentUserId 当前操作用户ID
     * @param currentUserRole 当前操作用户角色
     * @return 用户信息
     */
    public ServiceResult<User> getProfile(Long userId, Long currentUserId, User.Role currentUserRole) {
        if (userId == null) {
            return ServiceResult.error("用户ID不能为空");
        }

        // 权限检查：学生只能查看自己的信息，管理员可以查看所有用户信息
        if (currentUserRole == User.Role.STUDENT && !userId.equals(currentUserId)) {
            return ServiceResult.error("权限不足，只能查看自己的个人信息");
        }

        User user = userDao.findById(userId);
        if (user == null) {
            return ServiceResult.error("用户不存在");
        }

        return ServiceResult.success(user, "获取个人信息成功");
    }

    /**
     * 更新用户个人信息
     * @param userId 用户ID
     * @param name 新姓名
     * @param phone 新手机号（管理员可修改）
     * @param studentId 新学号（管理员可修改）
     * @param currentUserId 当前操作用户ID
     * @param currentUserRole 当前操作用户的角色
     * @return 更新结果
     */
    public ServiceResult<User> updateProfile(Long userId, String name, String phone, String studentId,
                                           Long currentUserId, User.Role currentUserRole) {
        if (userId == null) {
            return ServiceResult.error("用户ID不能为空");
        }
        if (name == null || name.trim().isEmpty()) {
            return ServiceResult.error("姓名不能为空");
        }

        // 权限检查：学生只能修改自己的信息
        if (currentUserRole == User.Role.STUDENT && !userId.equals(currentUserId)) {
            return ServiceResult.error("权限不足，只能修改自己的个人信息");
        }

        User user = userDao.findById(userId);
        if (user == null) {
            return ServiceResult.error("用户不存在");
        }

        // 学生只能修改姓名
        if (currentUserRole == User.Role.STUDENT) {
            user.setName(name.trim());
        } else {
            // 管理员可以修改更多字段
            user.setName(name.trim());

            if (phone != null && !phone.trim().isEmpty()) {
                // 验证手机号格式
                if (!phone.matches("^1[3-9]\\d{9}$")) {
                    return ServiceResult.error("手机号格式不正确");
                }

                // 检查手机号是否已被其他用户使用
                if (!phone.equals(user.getPhone()) && userDao.existsByPhone(phone)) {
                    return ServiceResult.error("手机号已被其他用户使用");
                }

                user.setPhone(phone.trim());
            }

            if (studentId != null && !studentId.trim().isEmpty()) {
                // 检查学号是否已被其他用户使用
                if (!studentId.equals(user.getStudentId()) && userDao.existsByStudentId(studentId)) {
                    return ServiceResult.error("学号已被其他用户使用");
                }

                user.setStudentId(studentId.trim());
            }
        }

        if (userDao.update(user)) {
            return ServiceResult.success(user, "个人信息更新成功");
        } else {
            return ServiceResult.error("更新失败，请稍后重试");
        }
    }

    /**
     * 修改密码
     * @param userId 用户ID
     * @param oldPassword 旧密码（原始密码）
     * @param newPassword 新密码（原始密码）
     * @param currentUserId 当前操作用户ID
     * @param currentUserRole 当前操作用户角色
     * @return 修改结果
     */
    public ServiceResult<Void> changePassword(Long userId, String oldPassword, String newPassword,
                                            Long currentUserId, User.Role currentUserRole) {
        if (userId == null) {
            return ServiceResult.error("用户ID不能为空");
        }
        if (oldPassword == null || oldPassword.trim().isEmpty()) {
            return ServiceResult.error("旧密码不能为空");
        }
        if (newPassword == null || newPassword.trim().isEmpty()) {
            return ServiceResult.error("新密码不能为空");
        }

        // 权限检查：学生只能修改自己的密码
        if (currentUserRole == User.Role.STUDENT && !userId.equals(currentUserId)) {
            return ServiceResult.error("权限不足，只能修改自己的密码");
        }

        User user = userDao.findById(userId);
        if (user == null) {
            return ServiceResult.error("用户不存在");
        }

        // 验证旧密码
        String encryptedOldPassword = PasswordUtil.encryptPassword(oldPassword);
        if (!encryptedOldPassword.equals(user.getPasswordSha256())) {
            return ServiceResult.error("旧密码不正确");
        }

        // 检查新密码是否与旧密码相同
        if (oldPassword.equals(newPassword)) {
            return ServiceResult.error("新密码不能与旧密码相同");
        }

        // 验证新密码强度
        if (!PasswordUtil.isPasswordStrong(newPassword)) {
            return ServiceResult.error("新密码强度不够，" + PasswordUtil.getPasswordStrengthDescription(newPassword));
        }

        // 更新密码
        String encryptedNewPassword = PasswordUtil.encryptPassword(newPassword);
        if (userDao.updatePassword(userId, encryptedNewPassword)) {
            return ServiceResult.success(null, "密码修改成功");
        } else {
            return ServiceResult.error("密码修改失败，请稍后重试");
        }
    }

    /**
     * 重置用户密码（管理员功能）
     * @param userId 用户ID
     * @param operatorRole 操作者角色
     * @return 重置结果，包含临时密码
     */
    public ServiceResult<String> resetPassword(Long userId, User.Role operatorRole) {
        if (userId == null) {
            return ServiceResult.error("用户ID不能为空");
        }

        // 权限检查
        if (operatorRole != User.Role.ADMIN && operatorRole != User.Role.SUPER_ADMIN) {
            return ServiceResult.error("权限不足，只有管理员可以重置密码");
        }

        User user = userDao.findById(userId);
        if (user == null) {
            return ServiceResult.error("用户不存在");
        }

        // 生成临时密码
        String tempPassword = PasswordUtil.generateTemporaryPassword();
        String encryptedPassword = PasswordUtil.encryptPassword(tempPassword);

        if (userDao.updatePassword(userId, encryptedPassword)) {
            return ServiceResult.success(tempPassword, "密码重置成功，临时密码为：" + tempPassword);
        } else {
            return ServiceResult.error("密码重置失败，请稍后重试");
        }
    }

    /**
     * 修改密码
     * @param userId 用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 修改结果
     */
    public ServiceResult<Void> changePassword(Long userId, String oldPassword, String newPassword) {
        if (userId == null) {
            return ServiceResult.error("用户ID不能为空");
        }
        if (oldPassword == null || oldPassword.trim().isEmpty()) {
            return ServiceResult.error("旧密码不能为空");
        }
        if (newPassword == null || newPassword.trim().isEmpty()) {
            return ServiceResult.error("新密码不能为空");
        }

        User user = userDao.findById(userId);
        if (user == null) {
            return ServiceResult.error("用户不存在");
        }

        // 验证旧密码
        String encryptedOldPassword = PasswordUtil.encryptPassword(oldPassword);
        if (!encryptedOldPassword.equals(user.getPasswordSha256())) {
            return ServiceResult.error("旧密码不正确");
        }

        // 验证新密码强度
        if (!PasswordUtil.isPasswordStrong(newPassword)) {
            return ServiceResult.error("新密码强度不够，" + PasswordUtil.getPasswordStrengthDescription(newPassword));
        }

        // 更新密码
        String encryptedNewPassword = PasswordUtil.encryptPassword(newPassword);
        if (userDao.updatePassword(userId, encryptedNewPassword)) {
            return ServiceResult.success(null, "密码修改成功");
        } else {
            return ServiceResult.error("密码修改失败，请稍后重试");
        }
    }

    /**
     * 更新用户状态（管理员功能）
     * @param userId 用户ID
     * @param status 新状态
     * @param operatorRole 操作者角色
     * @return 更新结果
     */
    public ServiceResult<User> updateUserStatus(Long userId, User.Status status, User.Role operatorRole) {
        if (userId == null) {
            return ServiceResult.error("用户ID不能为空");
        }
        if (status == null) {
            return ServiceResult.error("状态不能为空");
        }

        // 权限检查
        if (operatorRole != User.Role.ADMIN && operatorRole != User.Role.SUPER_ADMIN) {
            return ServiceResult.error("权限不足，只有管理员可以修改用户状态");
        }

        User user = userDao.findById(userId);
        if (user == null) {
            return ServiceResult.error("用户不存在");
        }

        if (userDao.updateStatus(userId, status)) {
            user.setStatus(status);
            return ServiceResult.success(user, "用户状态更新成功");
        } else {
            return ServiceResult.error("状态更新失败，请稍后重试");
        }
    }

    /**
     * 获取用户列表（管理员功能）
     * @param operatorRole 操作者角色
     * @return 用户列表
     */
    public ServiceResult<List<User>> getUserList(User.Role operatorRole) {
        // 权限检查
        if (operatorRole != User.Role.ADMIN && operatorRole != User.Role.SUPER_ADMIN) {
            return ServiceResult.error("权限不足，只有管理员可以查看用户列表");
        }

        List<User> users = userDao.findAll();
        return ServiceResult.success(users, "获取用户列表成功");
    }

    /**
     * 根据ID获取用户信息
     * @param userId 用户ID
     * @return 用户信息
     */
    public ServiceResult<User> getUserById(Long userId) {
        if (userId == null) {
            return ServiceResult.error("用户ID不能为空");
        }

        User user = userDao.findById(userId);
        if (user == null) {
            return ServiceResult.error("用户不存在");
        }

        return ServiceResult.success(user, "获取用户信息成功");
    }

    /**
     * 根据学号获取用户信息
     * @param studentId 学号
     * @return 用户信息
     */
    public ServiceResult<User> getUserByStudentId(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            return ServiceResult.error("学号不能为空");
        }

        User user = userDao.findByStudentId(studentId.trim());
        if (user == null) {
            return ServiceResult.error("用户不存在");
        }

        return ServiceResult.success(user, "获取用户信息成功");
    }

    /**
     * 更新用户角色（超级管理员功能）
     * @param userId 用户ID
     * @param newRole 新角色
     * @param operatorRole 操作者角色
     * @return 更新结果
     */
    public ServiceResult<User> updateUserRole(Long userId, User.Role newRole, User.Role operatorRole) {
        if (userId == null) {
            return ServiceResult.error("用户ID不能为空");
        }
        if (newRole == null) {
            return ServiceResult.error("角色不能为空");
        }

        // 权限检查：只有超级管理员可以修改用户角色
        if (operatorRole != User.Role.SUPER_ADMIN) {
            return ServiceResult.error("权限不足，只有超级管理员可以修改用户角色");
        }

        User user = userDao.findById(userId);
        if (user == null) {
            return ServiceResult.error("用户不存在");
        }

        // 检查是否有updateRole方法，如果没有则使用update方法
        try {
            user.setRole(newRole);
            if (userDao.update(user)) {
                return ServiceResult.success(user, "用户角色更新成功");
            } else {
                return ServiceResult.error("角色更新失败，请稍后重试");
            }
        } catch (Exception e) {
            return ServiceResult.error("角色更新失败：" + e.getMessage());
        }
    }

    /**
     * 因损毁书籍锁定用户账户
     * @param userId 用户ID
     * @param operatorRole 操作者角色（可选，用于权限检查）
     * @return 锁定结果
     */
    public ServiceResult<User> lockUserForDamagedBook(Long userId, User.Role operatorRole) {
        if (userId == null) {
            return ServiceResult.error("用户ID不能为空");
        }

        // 如果有操作者角色，进行权限检查
        if (operatorRole != null && operatorRole != User.Role.ADMIN && operatorRole != User.Role.SUPER_ADMIN) {
            return ServiceResult.error("权限不足，只有管理员可以锁定用户账户");
        }

        User user = userDao.findById(userId);
        if (user == null) {
            return ServiceResult.error("用户不存在");
        }

        // 如果用户已经被锁定，直接返回成功
        if (user.getStatus() == User.Status.LOCKED) {
            return ServiceResult.success(user, "用户账户已处于锁定状态");
        }

        if (userDao.updateStatus(userId, User.Status.LOCKED)) {
            user.setStatus(User.Status.LOCKED);
            return ServiceResult.success(user, "因损毁书籍，用户账户已被锁定");
        } else {
            return ServiceResult.error("锁定用户账户失败，请稍后重试");
        }
    }

    /**
     * 解锁因损毁书籍被锁定的用户账户
     * @param userId 用户ID
     * @param operatorRole 操作者角色
     * @return 解锁结果
     */
    public ServiceResult<User> unlockUserForDamagedBook(Long userId, User.Role operatorRole) {
        if (userId == null) {
            return ServiceResult.error("用户ID不能为空");
        }

        // 权限检查：只有管理员可以解锁账户
        if (operatorRole != User.Role.ADMIN && operatorRole != User.Role.SUPER_ADMIN) {
            return ServiceResult.error("权限不足，只有管理员可以解锁用户账户");
        }

        User user = userDao.findById(userId);
        if (user == null) {
            return ServiceResult.error("用户不存在");
        }

        // 检查用户是否被锁定
        if (user.getStatus() != User.Status.LOCKED) {
            return ServiceResult.error("用户账户未被锁定");
        }

        if (userDao.updateStatus(userId, User.Status.ACTIVE)) {
            user.setStatus(User.Status.ACTIVE);
            return ServiceResult.success(user, "用户账户已解锁");
        } else {
            return ServiceResult.error("解锁用户账户失败，请稍后重试");
        }
    }

    /**
     * 获取所有被锁定的用户列表
     * @param operatorRole 操作者角色
     * @return 被锁定的用户列表
     */
    public ServiceResult<List<User>> getLockedUsers(User.Role operatorRole) {
        // 权限检查：只有管理员可以查看被锁定的用户
        if (operatorRole != User.Role.ADMIN && operatorRole != User.Role.SUPER_ADMIN) {
            return ServiceResult.error("权限不足，只有管理员可以查看被锁定的用户");
        }

        try {
            List<User> lockedUsers = userDao.findByStatus(User.Status.LOCKED);
            return ServiceResult.success(lockedUsers, "获取被锁定用户列表成功");
        } catch (Exception e) {
            System.err.println("获取被锁定用户列表失败: " + e.getMessage());
            return ServiceResult.error("获取被锁定用户列表失败，请稍后重试");
        }
    }

    /**
     * 检查用户是否因损毁书籍被锁定
     * @param userId 用户ID
     * @return 检查结果
     */
    public ServiceResult<Boolean> isLockedForDamagedBook(Long userId) {
        if (userId == null) {
            return ServiceResult.error("用户ID不能为空");
        }

        User user = userDao.findById(userId);
        if (user == null) {
            return ServiceResult.error("用户不存在");
        }

        boolean isLocked = user.getStatus() == User.Status.LOCKED;
        String message = isLocked ? "用户账户已被锁定" : "用户账户正常";

        return ServiceResult.success(isLocked, message);
    }


    // 包内可见，便于单元测试；集中处理登录校验和提示信息
    static ServiceResult<User> evaluateLogin(User user, String rawPassword) {
        if (user == null) {
            return ServiceResult.error("手机号或密码错误");
        }
        if (user.getStatus() == User.Status.LOCKED) {
            return ServiceResult.error("账号已被锁定，请联系管理员解锁");
        }
        if (user.getStatus() == User.Status.EXPIRED) {
            return ServiceResult.error("账号已过期，请联系管理员");
        }
        String encryptedPassword = PasswordUtil.encryptPassword(rawPassword);
        if (!encryptedPassword.equals(user.getPasswordSha256())) {
            return ServiceResult.error("手机号或密码错误");
        }
        return ServiceResult.success(user, "登录成功");
    }

    /**
     * 服务结果封装类
     */
    public static class ServiceResult<T> {
        private boolean success;
        private String message;
        private T data;

        private ServiceResult(boolean success, String message, T data) {
            this.success = success;
            this.message = message;
            this.data = data;
        }

        public static <T> ServiceResult<T> success(T data, String message) {
            return new ServiceResult<>(true, message, data);
        }

        public static <T> ServiceResult<T> error(String message) {
            return new ServiceResult<>(false, message, null);
        }

        // Getters
        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public T getData() { return data; }
    }
}
