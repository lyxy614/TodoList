package com.example.todolist.support;

import com.example.todolist.entity.User;
import com.example.todolist.mapper.UserMapper;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.UUID;

public class TestSupport {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public TestSupport(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    /** 造一个用户，密码统一123456，返回userId */
    public Long newUser(String name) {
        User user = new User();
        user.setName(name);
        user.setPassword(passwordEncoder.encode("123456"));
        userMapper.insert(user);
        return user.getId();
    }

    /** 随机用户名，避免重复 */
    public String uniqueName() {
        return "u_" + UUID.randomUUID().toString().substring(0, 8);
    }

    /** 模拟登录态：拦截器从Session里取userId */
    public MockHttpSession createSession(Long userId) {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("userId", userId);
        return session;
    }
}
