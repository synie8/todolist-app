package com.example.todolist.service.impl;

import com.example.todolist.entity.Todo;
import com.example.todolist.exception.ResourceNotFoundException;
import com.example.todolist.mapper.TodoMapper;
import com.example.todolist.service.TodoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TodoServiceImpl implements TodoService {

    private final TodoMapper todoMapper;

    public TodoServiceImpl(TodoMapper todoMapper) {
        this.todoMapper = todoMapper;
    }

    @Override
    public List<Todo> getAllTodos(Long categoryId, Boolean completed, String priority,
                                 String search, String sort, String order) {
        return todoMapper.findAll(categoryId, completed, priority, search, sort, order);
    }

    @Override
    public Todo getTodoById(Long id) {
        Todo todo = todoMapper.findById(id);
        if (todo == null) {
            throw new ResourceNotFoundException("待办事项不存在");
        }
        return todo;
    }

    @Override
    @Transactional
    public Todo createTodo(Todo todo) {
        // 设置默认值
        if (todo.getCompleted() == null) {
            todo.setCompleted(false);
        }
        if (todo.getPriority() == null) {
            todo.setPriority(com.example.todolist.entity.Priority.MEDIUM);
        }

        todoMapper.insert(todo);
        return todoMapper.findById(todo.getId());
    }

    @Override
    @Transactional
    public Todo updateTodo(Long id, Todo todo) {
        Todo existing = todoMapper.findById(id);
        if (existing == null) {
            throw new ResourceNotFoundException("待办事项不存在");
        }

        todo.setId(id);
        todoMapper.update(todo);
        return todoMapper.findById(id);
    }

    @Override
    @Transactional
    public void deleteTodo(Long id) {
        Todo existing = todoMapper.findById(id);
        if (existing == null) {
            throw new ResourceNotFoundException("待办事项不存在");
        }

        todoMapper.deleteById(id);
    }

    @Override
    @Transactional
    public Todo toggleComplete(Long id) {
        Todo existing = todoMapper.findById(id);
        if (existing == null) {
            throw new ResourceNotFoundException("待办事项不存在");
        }

        boolean newStatus = !existing.getCompleted();
        todoMapper.toggleComplete(id, newStatus);
        return todoMapper.findById(id);
    }
}
