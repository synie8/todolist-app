package com.example.todolist.dto;

import com.example.todolist.entity.Priority;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

@Data
public class TodoDTO {
    @NotBlank(message = "标题不能为空")
    @Size(max = 200, message = "标题最多200个字符")
    private String title;

    private String description;
    private Boolean completed;
    private Priority priority;
    private LocalDate dueDate;
    private Long categoryId;
}
