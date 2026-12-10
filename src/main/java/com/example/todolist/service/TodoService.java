package com.example.todolist.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.example.todolist.dto.request.TodoRequest;
import com.example.todolist.dto.response.TodoResponse;
import com.example.todolist.entity.Todo;

import java.util.List;

public interface TodoService extends IService<Todo> {

    List<TodoResponse> list(Long userId, Boolean isComplete);

    TodoResponse get(Long userId, Long todoId);

    void delete(Long userId, Long todoId);

    TodoResponse create(Long userId, TodoRequest todoRequest);

    TodoResponse update(Long userId, Long todoId, TodoRequest todoRequest);

    TodoResponse updateStatus(Long userId, Long todoId, Integer status);
}
