package com.example.todolist.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.example.todolist.common.exception.BusinessException;
import com.example.todolist.dto.request.TodoRequest;
import com.example.todolist.dto.response.TodoResponse;
import com.example.todolist.mapper.TodoMapper;
import com.example.todolist.service.TodoService;
import com.example.todolist.entity.Todo;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TodoServiceImpl extends ServiceImpl<TodoMapper, Todo> implements TodoService {

    @Override
    public List<TodoResponse> list(Long userId, Boolean isComplete) {
        LambdaQueryWrapper<Todo> queryWrapper = new LambdaQueryWrapper<Todo>()
                .eq(Todo::getUserId, userId)
                .orderByDesc(Todo::getCreateTime);

        if (isComplete != null) queryWrapper.eq(Todo::getStatus, isComplete ? 1 : 0);
        return list(queryWrapper).stream().map(TodoResponse::from).toList();
    }

    @Override
    public TodoResponse get(Long userId, Long todoId) {
        LambdaQueryWrapper<Todo> queryWrapper = new LambdaQueryWrapper<Todo>()
                .eq(Todo::getId, todoId)
                .eq(Todo::getUserId, userId);

        Todo todo = getOne(queryWrapper);

        if (todo == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "待办不存在");
        }

        return TodoResponse.from(todo);
    }

    @Override
    public void delete(Long userId, Long todoId){
        boolean removed = remove(new LambdaQueryWrapper<Todo>()
                .eq(Todo::getId, todoId)
                .eq(Todo::getUserId, userId)
        );
        if (!removed) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "待办不存在");
        }
    }

    @Override
    public TodoResponse create(Long userId, TodoRequest req){
        Todo todo = new Todo();
        todo.setUserId(userId);
        todo.setTitle(req.title());
        todo.setStatus(0);
        todo.setContent(req.content() == null ? "" : req.content());
        todo.setStartTime(req.startTime());
        todo.setEndTime(req.endTime());
        //createTime, updateTime由MyMetaObjectHandler自动填充
        save(todo);
        return TodoResponse.from(todo);
    }

    @Override
    public TodoResponse update(Long userId, Long todoId, TodoRequest req) {
        boolean updated = lambdaUpdate()
                .eq(Todo::getId, todoId)
                .eq(Todo::getUserId, userId)
                .set(Todo::getTitle, req.title())
                .set(Todo::getContent, req.content() == null ? "" : req.content())
                .set(Todo::getStartTime, req.startTime())
                .set(Todo::getEndTime, req.endTime())
                .update();
        if (!updated) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "待办不存在");
        }
        return get(userId, todoId);
    }

    @Override
    public TodoResponse updateStatus(Long userId, Long todoId, Integer status) {
        boolean updated = lambdaUpdate()
                .eq(Todo::getId, todoId)
                .eq(Todo::getUserId, userId)
                .set(Todo::getStatus, status)
                .update();
        if (!updated) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "待办不存在");
        }
        return get(userId, todoId);
    }
}
