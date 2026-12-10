package com.example.todolist.controller;

import com.example.todolist.auth.AuthInterceptor;
import com.example.todolist.common.Result;
import com.example.todolist.dto.request.TodoRequest;
import com.example.todolist.dto.request.TodoStatusRequest;
import com.example.todolist.service.TodoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/todos")
public class TodoController {

    private final TodoService todoService;

    @GetMapping
    public Result list(@RequestAttribute(AuthInterceptor.CURRENT_USER_ID) Long userId, @RequestParam(required = false) Boolean isComplete) {
        return Result.success(200, "待办列表查询成功", todoService.list(userId, isComplete));
    }

    @GetMapping("/{id}")
    public Result get(@RequestAttribute(AuthInterceptor.CURRENT_USER_ID) Long userId, @PathVariable Long id) {
        return Result.success(200, "获取单条待办成功", todoService.get(userId, id));
    }

    @DeleteMapping("/{id}")
    public Result delete(@RequestAttribute(AuthInterceptor.CURRENT_USER_ID) Long userId, @PathVariable Long id) {
        todoService.delete(userId, id);
        return Result.success(200, "删除待办成功");
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Result create(@RequestAttribute(AuthInterceptor.CURRENT_USER_ID) Long userId, @Valid @RequestBody TodoRequest req) {
        return Result.success(201, "添加待办成功", todoService.create(userId, req));
    }

    @PutMapping("/{id}")
    public Result update(@RequestAttribute(AuthInterceptor.CURRENT_USER_ID) Long userId,
                         @Valid @RequestBody TodoRequest req,
                         @PathVariable Long id) {
        return Result.success(200, "修改待办成功", todoService.update(userId, id, req));
    }

    @PatchMapping("/{id}/status")
    public Result updateStatus(@RequestAttribute(AuthInterceptor.CURRENT_USER_ID) Long userId,
                               @Valid @RequestBody TodoStatusRequest req,
                               @PathVariable Long id) {
        return Result.success(200, "待办状态修改成功", todoService.updateStatus(userId, id, req.status()));
    }
}
