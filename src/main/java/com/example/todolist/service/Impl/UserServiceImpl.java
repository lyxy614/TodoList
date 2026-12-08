package com.example.todolist.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.example.todolist.common.exception.BusinessException;
import com.example.todolist.dto.request.LoginRequest;
import com.example.todolist.dto.request.RegisterRequest;
import com.example.todolist.dto.response.UserResponse;
import com.example.todolist.entity.User;
import com.example.todolist.mapper.UserMapper;
import com.example.todolist.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final PasswordEncoder passwordEncoder;

    @Override
    public UserResponse register(RegisterRequest req) {
        boolean exists = exists(new LambdaQueryWrapper<User>()
                .eq(User::getName, req.username()));
        if (exists) {
            throw new BusinessException(HttpStatus.CONFLICT, "用户名已被占用");
        }

        User user = new User();
        user.setName(req.username());
        user.setEmail(req.email());
        user.setPassword(passwordEncoder.encode(req.password()));
        // registerTime 由 MyMetaObjectHandler 在插入时填充

        try {
            save(user);
        } catch (DuplicateKeyException e) {
            // 并发注册时数据库唯一索引兜底
            throw new BusinessException(HttpStatus.CONFLICT, "用户名已被占用");
        }
        return UserResponse.from(user);
    }

    @Override
    public UserResponse login(LoginRequest req) {
        User user = getOne(new LambdaQueryWrapper<User>()
                .eq(User::getName, req.username()));
        if (user == null || !passwordEncoder.matches(req.password(), user.getPassword())) {
            // 不区分"用户不存在"和"密码错误"，避免被用来探测账号
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "用户名或密码错误");
        }
        return UserResponse.from(user);
    }

    @Override
    public UserResponse getResponseById(Long id) {
        User user = getById(id);
        if (user == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "用户不存在");
        }
        return UserResponse.from(user);
    }

    @Override
    public UserResponse changeEmailById(Long id, String email) {
        boolean updated = lambdaUpdate()
                .eq(User::getId, id)
                .set(User::getEmail, email)
                .update();
        if (!updated) throw new BusinessException(HttpStatus.NOT_FOUND, "用户不存在");
        return UserResponse.from(getById(id));
    }

    @Override
    public void changePasswordById(Long id, String oldPassword, String newPassword) {
        User user = getById(id);
        if (user == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "用户不存在");
        }
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "原始密码错误");
        }
        if (Objects.equals(oldPassword, newPassword)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "新密码与原密码相同");
        }
        boolean updated = lambdaUpdate()
                .eq(User::getId, id)
                .set(User::getPassword, passwordEncoder.encode(newPassword))
                .update();
        if (!updated) throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "服务器发生未知错误");
    }
}
