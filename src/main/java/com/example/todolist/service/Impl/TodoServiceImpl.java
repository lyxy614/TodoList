package com.example.todolist.service.Impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.example.todolist.mapper.TodoMapper;
import com.example.todolist.service.TodoService;
import com.example.todolist.entity.Todo;
import org.springframework.stereotype.Service;

@Service
public class TodoServiceImpl extends ServiceImpl<TodoMapper, Todo> implements TodoService {
}
