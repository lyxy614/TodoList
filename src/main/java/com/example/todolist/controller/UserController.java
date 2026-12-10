package com.example.todolist.controller;

import com.example.todolist.auth.AuthInterceptor;
import com.example.todolist.common.Result;
import com.example.todolist.dto.request.ChangePasswordRequest;
import com.example.todolist.dto.request.LoginRequest;
import com.example.todolist.dto.request.RegisterRequest;
import com.example.todolist.dto.request.UpdateProfileRequest;
import com.example.todolist.dto.response.UserResponse;
import com.example.todolist.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * 注意：application-dev.yaml 里配置了 server.servlet.context-path: /todolist，
 * 所以这里的 /api/auth/register 实际地址是 /todolist/api/auth/register。
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class UserController {

    private final UserService userService;

    /**
     * /auth/**
     * 用户注册、登录、登出
     */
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

    /**
     * /user/me
     * 用户查看个人信息、修改邮箱、修改密码
     */
    @GetMapping("/user/me")
    public Result getMe(@RequestAttribute(AuthInterceptor.CURRENT_USER_ID) Long id) {
        return Result.success(200, "操作成功", userService.getResponseById(id));
    }

    @PutMapping("/user/me")
    public Result changeEmail(@RequestAttribute(AuthInterceptor.CURRENT_USER_ID) Long id, @Valid @RequestBody UpdateProfileRequest req) {
        return Result.success(200, "邮箱更改成功", userService.changeEmailById(id, req.email()));
    }

    @PutMapping("/user/me/password")
    public Result changePassword(@RequestAttribute(AuthInterceptor.CURRENT_USER_ID) Long id,
                                 @Valid @RequestBody ChangePasswordRequest req,
                                 HttpServletRequest request) {
        userService.changePasswordById(id, req.oldPassword(), req.newPassword());
        request.getSession().invalidate();
        return Result.success(200, "密码更改成功");
    }
}
