package com.example.todolist.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "请输入用户名")
        @Size(min = 3, max = 20)
        String username,
        @NotBlank(message = "请输入密码")
        @Size(min = 6, max = 20, message = "密码应为6-20个字符")
        String password
) {
}
