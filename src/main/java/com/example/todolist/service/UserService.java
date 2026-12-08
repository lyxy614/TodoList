package com.example.todolist.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.example.todolist.dto.request.LoginRequest;
import com.example.todolist.dto.request.RegisterRequest;
import com.example.todolist.dto.response.UserResponse;
import com.example.todolist.entity.User;

public interface UserService extends IService<User> {

    UserResponse register(RegisterRequest registerRequest);

    UserResponse login(LoginRequest loginRequest);

    UserResponse getResponseById(Long id);

    UserResponse changeEmailById(Long id, String email);

    void changePasswordById(Long id, String oldPassword, String newPassword);
}
