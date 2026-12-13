package com.example.todolist.support;

import com.example.todolist.mapper.UserMapper;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@TestConfiguration
public class TestSupportConfig {
    @Bean
    public TestSupport testSupport(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        return new TestSupport(userMapper, passwordEncoder);
    }
}
