package com.example.todolist.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        @NotBlank(message = "请输入原密码")
        @Size(min = 6, max = 20, message = "密码应为6-20个字符")
        String oldPassword,
        @NotBlank(message = "新密码不能为空")
        @Size(min = 6, max = 20, message = "密码应为6-20个字符")
        String newPassword
) {
}
