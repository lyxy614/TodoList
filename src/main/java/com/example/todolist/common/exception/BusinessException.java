package com.example.todolist.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * 业务异常：只带 HTTP 状态码和给人看的消息。
 * 统一响应体 Result 的 code 直接用 status.value()，不再维护另一套业务码。
 */
@Getter
public class BusinessException extends RuntimeException {

    private final HttpStatus status;

    public BusinessException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }
}
