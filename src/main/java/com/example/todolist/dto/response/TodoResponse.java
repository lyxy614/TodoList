package com.example.todolist.dto.response;

import com.example.todolist.entity.Todo;

import java.time.LocalDateTime;

public record TodoResponse(
        Long id,
        String title,
        String content,
        Integer status,
        LocalDateTime startTime,
        LocalDateTime endTime,
        LocalDateTime createTime,
        LocalDateTime updateTime
) {
    public static TodoResponse from(Todo todo) {
        return new TodoResponse(todo.getId(), todo.getTitle(), todo.getContent(),
                todo.getStatus(), todo.getStartTime(), todo.getEndTime(),
                todo.getCreateTime(), todo.getUpdateTime());
    }
}
