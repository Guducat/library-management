package com.anylostguducat.librarymanagementsystem.service;

import com.anylostguducat.librarymanagementsystem.model.User;
import com.anylostguducat.librarymanagementsystem.util.PasswordUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserServiceLoginTest {

    private User buildUser(String rawPassword, User.Status status) {
        User u = new User();
        u.setPhone("13800000000");
        u.setStudentId("20210001");
        u.setName("测试用户");
        u.setPasswordSha256(PasswordUtil.encryptPassword(rawPassword));
        u.setStatus(status);
        return u;
    }

    @Test
    void evaluateLogin_success_whenActiveAndPasswordCorrect() {
        User active = buildUser("abc123", User.Status.ACTIVE);
        UserService.ServiceResult<User> res = UserService.evaluateLogin(active, "abc123");
        assertTrue(res.isSuccess());
        assertEquals("登录成功", res.getMessage());
        assertNotNull(res.getData());
    }

    @Test
    void evaluateLogin_error_whenWrongPassword() {
        User active = buildUser("abc123", User.Status.ACTIVE);
        UserService.ServiceResult<User> res = UserService.evaluateLogin(active, "wrong");
        assertFalse(res.isSuccess());
        assertEquals("手机号或密码错误", res.getMessage());
    }

    @Test
    void evaluateLogin_error_whenLocked() {
        User locked = buildUser("abc123", User.Status.LOCKED);
        UserService.ServiceResult<User> res = UserService.evaluateLogin(locked, "abc123");
        assertFalse(res.isSuccess());
        assertEquals("账号已被锁定，请联系管理员解锁", res.getMessage());
    }

    @Test
    void evaluateLogin_error_whenExpired() {
        User expired = buildUser("abc123", User.Status.EXPIRED);
        UserService.ServiceResult<User> res = UserService.evaluateLogin(expired, "abc123");
        assertFalse(res.isSuccess());
        assertEquals("账号已过期，请联系管理员", res.getMessage());
    }
}

