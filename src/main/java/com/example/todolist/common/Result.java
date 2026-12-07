package com.example.todolist.common;

import lombok.Data;

import java.io.Serializable;

@Data
public class Result implements Serializable {
    private int code;
    private String message;
    private Object data;

    public static Result success(int code, String message, Object data) {
        Result result = success(code, message);
        result.data = data;
        return result;
    }

    public static Result success(int code, String message) {
        Result result = new Result();
        result.code = code;
        result.message = message;
        return result;
    }

    public static Result success() {
        Result result = new Result();
        result.code = 200;
        result.message = "Success";
        return result;
    }

    public static Result fail(int code, String message) {
        Result result = new Result();
        result.code = code;
        result.message = message;
        return result;
    }
    public static Result fail(String message) {
        Result result = new Result();
        result.code = 400;
        result.message = message;
        return result;
    }

    public static Result fail() {
        Result result = new Result();
        result.code = 400;
        result.message = "Fail";
        return result;
    }
}
