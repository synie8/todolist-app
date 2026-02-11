package com.example.todolist.service;

import com.example.todolist.entity.Todo;
import java.util.List;

public interface TodoService {
    List<Todo> getAllTodos(Long categoryId, Boolean completed, String priority,
                          String search, String sort, String order);
    Todo getTodoById(Long id);
    Todo createTodo(Todo todo);
    Todo updateTodo(Long id, Todo todo);
    void deleteTodo(Long id);
    Todo toggleComplete(Long id);
}
