package com.example.todolist.service;

import com.example.todolist.entity.Priority;
import com.example.todolist.entity.Todo;
import com.example.todolist.exception.ResourceNotFoundException;
import com.example.todolist.mapper.TodoMapper;
import com.example.todolist.service.impl.TodoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TodoServiceTest {

    @Mock
    private TodoMapper todoMapper;

    @InjectMocks
    private TodoServiceImpl todoService;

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
    void getAllTodos_ShouldReturnListOfTodos() {
        // Arrange
        Todo todo2 = new Todo();
        todo2.setId(2L);
        todo2.setTitle("测试待办2");
        List<Todo> expectedTodos = Arrays.asList(testTodo, todo2);

        when(todoMapper.findAll(null, null, null, null, "createdAt", "desc"))
                .thenReturn(expectedTodos);

        // Act
        List<Todo> result = todoService.getAllTodos(null, null, null, null, "createdAt", "desc");

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(todoMapper, times(1)).findAll(null, null, null, null, "createdAt", "desc");
    }

    @Test
    void getAllTodos_WithFilters_ShouldReturnFilteredTodos() {
        // Arrange
        List<Todo> expectedTodos = Arrays.asList(testTodo);
        when(todoMapper.findAll(1L, false, "HIGH", "测试", "createdAt", "desc"))
                .thenReturn(expectedTodos);

        // Act
        List<Todo> result = todoService.getAllTodos(1L, false, "HIGH", "测试", "createdAt", "desc");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("测试待办", result.get(0).getTitle());
        verify(todoMapper, times(1)).findAll(1L, false, "HIGH", "测试", "createdAt", "desc");
    }

    @Test
    void getTodoById_WhenExists_ShouldReturnTodo() {
        // Arrange
        when(todoMapper.findById(1L)).thenReturn(testTodo);

        // Act
        Todo result = todoService.getTodoById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("测试待办", result.getTitle());
        verify(todoMapper, times(1)).findById(1L);
    }

    @Test
    void getTodoById_WhenNotExists_ShouldThrowException() {
        // Arrange
        when(todoMapper.findById(999L)).thenReturn(null);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> todoService.getTodoById(999L)
        );
        assertEquals("待办事项不存在", exception.getMessage());
        verify(todoMapper, times(1)).findById(999L);
    }

    @Test
    void createTodo_WithAllFields_ShouldCreateSuccessfully() {
        // Arrange
        Todo newTodo = new Todo();
        newTodo.setTitle("新待办");
        newTodo.setDescription("新描述");
        newTodo.setCompleted(false);
        newTodo.setPriority(Priority.HIGH);
        newTodo.setDueDate(LocalDate.now().plusDays(7));
        newTodo.setCategoryId(1L);

        doAnswer(invocation -> {
            Todo todo = invocation.getArgument(0);
            todo.setId(1L);
            return null;
        }).when(todoMapper).insert(any(Todo.class));

        when(todoMapper.findById(1L)).thenReturn(testTodo);

        // Act
        Todo result = todoService.createTodo(newTodo);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(todoMapper, times(1)).insert(any(Todo.class));
        verify(todoMapper, times(1)).findById(1L);
    }

    @Test
    void createTodo_WithDefaultValues_ShouldSetDefaults() {
        // Arrange
        Todo newTodo = new Todo();
        newTodo.setTitle("新待办");

        doAnswer(invocation -> {
            Todo todo = invocation.getArgument(0);
            todo.setId(1L);
            // 验证默认值是否被设置
            assertFalse(todo.getCompleted());
            assertEquals(Priority.MEDIUM, todo.getPriority());
            return null;
        }).when(todoMapper).insert(any(Todo.class));

        when(todoMapper.findById(1L)).thenReturn(testTodo);

        // Act
        Todo result = todoService.createTodo(newTodo);

        // Assert
        assertNotNull(result);
        verify(todoMapper, times(1)).insert(any(Todo.class));
    }

    @Test
    void updateTodo_WhenExists_ShouldUpdateSuccessfully() {
        // Arrange
        Todo updateData = new Todo();
        updateData.setTitle("更新的标题");
        updateData.setDescription("更新的描述");
        updateData.setCompleted(true);
        updateData.setPriority(Priority.LOW);

        when(todoMapper.findById(1L)).thenReturn(testTodo);

        // Act
        Todo result = todoService.updateTodo(1L, updateData);

        // Assert
        assertNotNull(result);
        verify(todoMapper, times(1)).update(any(Todo.class));
        verify(todoMapper, times(2)).findById(1L); // 一次检查存在，一次返回更新后的数据
    }

    @Test
    void updateTodo_WhenNotExists_ShouldThrowException() {
        // Arrange
        Todo updateData = new Todo();
        updateData.setTitle("更新的标题");

        when(todoMapper.findById(999L)).thenReturn(null);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> todoService.updateTodo(999L, updateData)
        );
        assertEquals("待办事项不存在", exception.getMessage());
        verify(todoMapper, times(1)).findById(999L);
        verify(todoMapper, never()).update(any(Todo.class));
    }

    @Test
    void deleteTodo_WhenExists_ShouldDeleteSuccessfully() {
        // Arrange
        when(todoMapper.findById(1L)).thenReturn(testTodo);

        // Act
        todoService.deleteTodo(1L);

        // Assert
        verify(todoMapper, times(1)).findById(1L);
        verify(todoMapper, times(1)).deleteById(1L);
    }

    @Test
    void deleteTodo_WhenNotExists_ShouldThrowException() {
        // Arrange
        when(todoMapper.findById(999L)).thenReturn(null);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> todoService.deleteTodo(999L)
        );
        assertEquals("待办事项不存在", exception.getMessage());
        verify(todoMapper, times(1)).findById(999L);
        verify(todoMapper, never()).deleteById(anyLong());
    }

    @Test
    void toggleComplete_WhenExists_ShouldToggleStatus() {
        // Arrange
        Todo completedTodo = new Todo();
        completedTodo.setId(1L);
        completedTodo.setTitle("测试待办");
        completedTodo.setCompleted(true);

        when(todoMapper.findById(1L)).thenReturn(testTodo).thenReturn(completedTodo);

        // Act
        Todo result = todoService.toggleComplete(1L);

        // Assert
        assertNotNull(result);
        verify(todoMapper, times(2)).findById(1L);
        verify(todoMapper, times(1)).toggleComplete(1L, true);
    }

    @Test
    void toggleComplete_WhenNotExists_ShouldThrowException() {
        // Arrange
        when(todoMapper.findById(999L)).thenReturn(null);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> todoService.toggleComplete(999L)
        );
        assertEquals("待办事项不存在", exception.getMessage());
        verify(todoMapper, times(1)).findById(999L);
        verify(todoMapper, never()).toggleComplete(anyLong(), anyBoolean());
    }
}
