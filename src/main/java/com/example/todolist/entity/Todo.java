package com.example.todolist.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`todos`")
public class Todo {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String content;
    private Integer status;
    private Long userId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(value = "update_time",  fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
