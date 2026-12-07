package com.example.todolist.controller;

import com.example.todolist.common.Result;
import com.example.todolist.dto.request.LoginRequest;
import com.example.todolist.dto.request.RegisterRequest;
import com.example.todolist.dto.response.UserResponse;
import com.example.todolist.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * 注意：application-dev.yaml 里配置了 server.servlet.context-path: /todolist，
 * 所以这里的 /auth/register 实际地址是 /todolist/api/auth/register。
 */
@RestController
@RequestMapping("/api")
public class UserController {

    @Resource
    private UserService userService;

    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Result register(@Valid @RequestBody RegisterRequest req) {
        UserResponse user = userService.register(req);
        return Result.success(201, "注册成功", user);
    }

    @PostMapping("/auth/login")
    public Result login(@Valid @RequestBody LoginRequest req, HttpServletRequest request) {
        UserResponse user = userService.login(req);

        HttpSession session = request.getSession(true);
        session.setAttribute("userId", user.id());
        request.changeSessionId();

        return Result.success(200, "登录成功", user);
    }

    @PostMapping("/auth/logout")
    public Result logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return Result.success(200, "退出成功");
    }
}
