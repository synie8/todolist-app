package com.example.todolist.controller;

import com.example.todolist.entity.Priority;
import com.example.todolist.entity.Todo;
import com.example.todolist.exception.ResourceNotFoundException;
import com.example.todolist.service.TodoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TodoController.class)
class TodoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TodoService todoService;

    private Todo testTodo;

    @BeforeEach
    void setUp() {
        testTodo = new Todo();
        testTodo.setId(1L);
        testTodo.setTitle("测试待办");
        testTodo.setDescription("这是一个测试待办");
        testTodo.setCompleted(false);
        testTodo.setPriority(Priority.HIGH);
        testTodo.setDueDate(LocalDate.now().plusDays(7));
        testTodo.setCategoryId(1L);
    }

    @Test
    void getAllTodos_ShouldReturnTodosList() throws Exception {
        // Arrange
        Todo todo2 = new Todo();
        todo2.setId(2L);
        todo2.setTitle("测试待办2");

        List<Todo> todos = Arrays.asList(testTodo, todo2);
        when(todoService.getAllTodos(null, null, null, null, "createdAt", "desc"))
                .thenReturn(todos);

        // Act & Assert
        mockMvc.perform(get("/api/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[0].id").value(1))
                .andExpect(jsonPath("$.data[0].title").value("测试待办"));

        verify(todoService, times(1)).getAllTodos(null, null, null, null, "createdAt", "desc");
    }

    @Test
    void getAllTodos_WithFilters_ShouldReturnFilteredTodos() throws Exception {
        // Arrange
        List<Todo> todos = Arrays.asList(testTodo);
        when(todoService.getAllTodos(1L, false, "HIGH", "测试", "createdAt", "desc"))
                .thenReturn(todos);

        // Act & Assert
        mockMvc.perform(get("/api/todos")
                        .param("category", "1")
                        .param("completed", "false")
                        .param("priority", "HIGH")
                        .param("search", "测试")
                        .param("sort", "createdAt")
                        .param("order", "desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].title").value("测试待办"));

        verify(todoService, times(1)).getAllTodos(1L, false, "HIGH", "测试", "createdAt", "desc");
    }

    @Test
    void getTodoById_WhenExists_ShouldReturnTodo() throws Exception {
        // Arrange
        when(todoService.getTodoById(1L)).thenReturn(testTodo);

        // Act & Assert
        mockMvc.perform(get("/api/todos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.title").value("测试待办"));

        verify(todoService, times(1)).getTodoById(1L);
    }

    @Test
    void getTodoById_WhenNotExists_ShouldReturn404() throws Exception {
        // Arrange
        when(todoService.getTodoById(999L)).thenThrow(new ResourceNotFoundException("待办事项不存在"));

        // Act & Assert
        mockMvc.perform(get("/api/todos/999"))
                .andExpect(status().isNotFound());

        verify(todoService, times(1)).getTodoById(999L);
    }

    @Test
    void createTodo_WithValidData_ShouldCreateSuccessfully() throws Exception {
        // Arrange
        Map<String, Object> todoDTO = new HashMap<>();
        todoDTO.put("title", "新待办");
        todoDTO.put("description", "新描述");
        todoDTO.put("completed", false);
        todoDTO.put("priority", "HIGH");
        todoDTO.put("dueDate", LocalDate.now().plusDays(7).toString());
        todoDTO.put("categoryId", 1);

        when(todoService.createTodo(any(Todo.class))).thenReturn(testTodo);

        // Act & Assert
        mockMvc.perform(post("/api/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(todoDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("待办事项创建成功"))
                .andExpect(jsonPath("$.data.id").value(1));

        verify(todoService, times(1)).createTodo(any(Todo.class));
    }

    @Test
    void createTodo_WithInvalidData_ShouldReturn400() throws Exception {
        // Arrange - 缺少必需的 title 字段
        Map<String, Object> invalidTodoDTO = new HashMap<>();
        invalidTodoDTO.put("description", "无标题的待办");

        // Act & Assert
        mockMvc.perform(post("/api/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidTodoDTO)))
                .andExpect(status().isBadRequest());

        verify(todoService, never()).createTodo(any(Todo.class));
    }

    @Test
    void updateTodo_WhenExists_ShouldUpdateSuccessfully() throws Exception {
        // Arrange
        Map<String, Object> updateDTO = new HashMap<>();
        updateDTO.put("title", "更新的标题");
        updateDTO.put("description", "更新的描述");
        updateDTO.put("completed", true);
        updateDTO.put("priority", "LOW");
        updateDTO.put("dueDate", LocalDate.now().plusDays(14).toString());
        updateDTO.put("categoryId", 2);

        Todo updatedTodo = new Todo();
        updatedTodo.setId(1L);
        updatedTodo.setTitle("更新的标题");
        updatedTodo.setDescription("更新的描述");
        updatedTodo.setCompleted(true);

        when(todoService.updateTodo(eq(1L), any(Todo.class))).thenReturn(updatedTodo);

        // Act & Assert
        mockMvc.perform(put("/api/todos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("待办事项更新成功"))
                .andExpect(jsonPath("$.data.title").value("更新的标题"));

        verify(todoService, times(1)).updateTodo(eq(1L), any(Todo.class));
    }

    @Test
    void updateTodo_WhenNotExists_ShouldReturn404() throws Exception {
        // Arrange
        Map<String, Object> updateDTO = new HashMap<>();
        updateDTO.put("title", "更新的标题");
        updateDTO.put("description", "更新的描述");
        updateDTO.put("completed", true);
        updateDTO.put("priority", "LOW");

        when(todoService.updateTodo(eq(999L), any(Todo.class)))
                .thenThrow(new ResourceNotFoundException("待办事项不存在"));

        // Act & Assert
        mockMvc.perform(put("/api/todos/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isNotFound());

        verify(todoService, times(1)).updateTodo(eq(999L), any(Todo.class));
    }

    @Test
    void toggleComplete_WhenExists_ShouldToggleSuccessfully() throws Exception {
        // Arrange
        Todo toggledTodo = new Todo();
        toggledTodo.setId(1L);
        toggledTodo.setTitle("测试待办");
        toggledTodo.setCompleted(true);

        when(todoService.toggleComplete(1L)).thenReturn(toggledTodo);

        // Act & Assert
        mockMvc.perform(patch("/api/todos/1/toggle"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("状态切换成功"))
                .andExpect(jsonPath("$.data.completed").value(true));

        verify(todoService, times(1)).toggleComplete(1L);
    }

    @Test
    void deleteTodo_WhenExists_ShouldDeleteSuccessfully() throws Exception {
        // Arrange
        doNothing().when(todoService).deleteTodo(1L);

        // Act & Assert
        mockMvc.perform(delete("/api/todos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("待办事项删除成功"));

        verify(todoService, times(1)).deleteTodo(1L);
    }

    @Test
    void deleteTodo_WhenNotExists_ShouldReturn404() throws Exception {
        // Arrange
        doThrow(new ResourceNotFoundException("待办事项不存在"))
                .when(todoService).deleteTodo(999L);

        // Act & Assert
        mockMvc.perform(delete("/api/todos/999"))
                .andExpect(status().isNotFound());

        verify(todoService, times(1)).deleteTodo(999L);
    }
}
