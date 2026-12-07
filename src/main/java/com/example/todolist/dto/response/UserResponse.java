package com.example.todolist.dto.response;

import com.example.todolist.entity.User;

import java.time.LocalDateTime;

public record UserResponse (Long id, String name, String email, LocalDateTime registerTime){
    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRegisterTime());
    }
}
