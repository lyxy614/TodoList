package com.example.todolist.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @Email(message = "邮箱格式不正确")
        @Size(max = 50)
        String email
) {
}
