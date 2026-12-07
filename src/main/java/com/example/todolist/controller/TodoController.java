package com.example.todolist.controller;

import com.example.todolist.common.Result;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/todos")
public class TodoController {

    @GetMapping
    @ResponseStatus(HttpStatus.NOT_IMPLEMENTED)
    public Result list() {
        return Result.fail(501, "待办接口尚未实现");
    }
}
