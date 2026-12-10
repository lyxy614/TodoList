package com.example.todolist.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record TodoRequest(
        @NotBlank(message = "待办标题不能为空")
        @Size(max = 100, message = "标题最大长度为100个字符")
        String title,
        @Size(max = 255, message = "内容最多255个字符")
        String content,
        LocalDateTime startTime,
        LocalDateTime endTime
) {
}
