package com.example.todolist.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TodoStatusRequest(
        @NotNull(message = "状态不能为空")
        @Max(value = 1, message = "状态只能为0或1，0代表未完成，1代表已完成")
        @Min(value = 0, message = "状态只能为0或1，0代表未完成，1代表已完成")
        Integer status
) {
}
