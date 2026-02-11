package com.example.todolist.controller;

import com.example.todolist.dto.ApiResponse;
import com.example.todolist.dto.TodoDTO;
import com.example.todolist.entity.Todo;
import com.example.todolist.service.TodoService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/todos")
@CrossOrigin(origins = "*")
public class TodoController {

    private final TodoService todoService;

    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }

    @GetMapping
    public ApiResponse<List<Todo>> getAllTodos(
            @RequestParam(required = false) Long category,
            @RequestParam(required = false) Boolean completed,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String search,
            @RequestParam(required = false, defaultValue = "createdAt") String sort,
            @RequestParam(required = false, defaultValue = "desc") String order) {
        List<Todo> todos = todoService.getAllTodos(category, completed, priority, search, sort, order);
        return ApiResponse.success(todos);
    }

    @GetMapping("/{id}")
    public ApiResponse<Todo> getTodoById(@PathVariable Long id) {
        Todo todo = todoService.getTodoById(id);
        return ApiResponse.success(todo);
    }

    @PostMapping
    public ApiResponse<Todo> createTodo(@Valid @RequestBody TodoDTO todoDTO) {
        Todo todo = new Todo();
        todo.setTitle(todoDTO.getTitle());
        todo.setDescription(todoDTO.getDescription());
        todo.setCompleted(todoDTO.getCompleted());
        todo.setPriority(todoDTO.getPriority());
        todo.setDueDate(todoDTO.getDueDate());
        todo.setCategoryId(todoDTO.getCategoryId());

        Todo created = todoService.createTodo(todo);
        return ApiResponse.success(created, "待办事项创建成功");
    }

    @PutMapping("/{id}")
    public ApiResponse<Todo> updateTodo(
            @PathVariable Long id,
            @Valid @RequestBody TodoDTO todoDTO) {
        Todo todo = new Todo();
        todo.setTitle(todoDTO.getTitle());
        todo.setDescription(todoDTO.getDescription());
        todo.setCompleted(todoDTO.getCompleted());
        todo.setPriority(todoDTO.getPriority());
        todo.setDueDate(todoDTO.getDueDate());
        todo.setCategoryId(todoDTO.getCategoryId());

        Todo updated = todoService.updateTodo(id, todo);
        return ApiResponse.success(updated, "待办事项更新成功");
    }

    @PatchMapping("/{id}/toggle")
    public ApiResponse<Todo> toggleComplete(@PathVariable Long id) {
        Todo updated = todoService.toggleComplete(id);
        return ApiResponse.success(updated, "状态切换成功");
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteTodo(@PathVariable Long id) {
        todoService.deleteTodo(id);
        return ApiResponse.success(null, "待办事项删除成功");
    }
}
