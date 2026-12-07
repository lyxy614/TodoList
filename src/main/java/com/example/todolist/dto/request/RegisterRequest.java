package com.example.todolist.dto.request;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "用户名不能为空")
        @Size(min = 3, max = 20)
        String username,
        @Email(message = "邮箱格式不正确")
        @Size(max = 50)
        String email,
        @NotBlank(message = "密码不能为空")
        @Size(min = 6, max = 20, message = "密码应为6-20个字符")
        String password
) {
}
