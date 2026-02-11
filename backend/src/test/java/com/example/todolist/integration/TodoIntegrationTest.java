package com.example.todolist.integration;

import com.example.todolist.entity.Category;
import com.example.todolist.entity.Priority;
import com.example.todolist.entity.Todo;
import com.example.todolist.mapper.CategoryMapper;
import com.example.todolist.mapper.TodoMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class TodoIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TodoMapper todoMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    private Category testCategory;

    @BeforeEach
    void setUp() {
        // 清理数据
        todoMapper.findAll(null, null, null, null, "createdAt", "desc")
                .forEach(todo -> todoMapper.deleteById(todo.getId()));
        categoryMapper.findAll()
                .forEach(category -> categoryMapper.deleteById(category.getId()));

        // 创建测试分类
        testCategory = new Category();
        testCategory.setName("测试分类");
        testCategory.setColor("#FF5733");
        categoryMapper.insert(testCategory);
    }

    @Test
    void fullTodoLifecycle_ShouldWorkCorrectly() throws Exception {
        // 1. 创建待办事项
        Map<String, Object> createDTO = new HashMap<>();
        createDTO.put("title", "集成测试待办");
        createDTO.put("description", "这是一个集成测试");
        createDTO.put("completed", false);
        createDTO.put("priority", "HIGH");
        createDTO.put("dueDate", LocalDate.now().plusDays(7).toString());
        createDTO.put("categoryId", testCategory.getId());

        String createResponse = mockMvc.perform(post("/api/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").exists())
                .andExpect(jsonPath("$.data.title").value("集成测试待办"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long todoId = objectMapper.readTree(createResponse).get("data").get("id").asLong();

        // 2. 获取待办事项
        mockMvc.perform(get("/api/todos/" + todoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(todoId))
                .andExpect(jsonPath("$.data.title").value("集成测试待办"));

        // 3. 获取所有待办事项
        mockMvc.perform(get("/api/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data", hasSize(1)));

        // 4. 更新待办事项
        Map<String, Object> updateDTO = new HashMap<>();
        updateDTO.put("title", "更新后的标题");
        updateDTO.put("description", "更新后的描述");
        updateDTO.put("completed", false);
        updateDTO.put("priority", "MEDIUM");
        updateDTO.put("dueDate", LocalDate.now().plusDays(14).toString());
        updateDTO.put("categoryId", testCategory.getId());

        mockMvc.perform(put("/api/todos/" + todoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.title").value("更新后的标题"));

        // 5. 切换完成状态
        mockMvc.perform(patch("/api/todos/" + todoId + "/toggle"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.completed").value(true));

        // 6. 删除待办事项
        mockMvc.perform(delete("/api/todos/" + todoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // 7. 验证已删除
        mockMvc.perform(get("/api/todos/" + todoId))
                .andExpect(status().isNotFound());
    }

    @Test
    void filterTodos_ShouldReturnFilteredResults() throws Exception {
        // 创建多个待办事项
        Todo todo1 = new Todo();
        todo1.setTitle("高优先级待办");
        todo1.setDescription("描述1");
        todo1.setCompleted(false);
        todo1.setPriority(Priority.HIGH);
        todo1.setCategoryId(testCategory.getId());
        todoMapper.insert(todo1);

        Todo todo2 = new Todo();
        todo2.setTitle("已完成待办");
        todo2.setDescription("描述2");
        todo2.setCompleted(true);
        todo2.setPriority(Priority.MEDIUM);
        todo2.setCategoryId(testCategory.getId());
        todoMapper.insert(todo2);

        Todo todo3 = new Todo();
        todo3.setTitle("低优先级待办");
        todo3.setDescription("描述3");
        todo3.setCompleted(false);
        todo3.setPriority(Priority.LOW);
        todo3.setCategoryId(testCategory.getId());
        todoMapper.insert(todo3);

        // 按完成状态过滤
        mockMvc.perform(get("/api/todos")
                        .param("completed", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(2)));

        // 按优先级过滤
        mockMvc.perform(get("/api/todos")
                        .param("priority", "HIGH"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].title").value("高优先级待办"));

        // 按分类过滤
        mockMvc.perform(get("/api/todos")
                        .param("category", testCategory.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(3)));

        // 搜索
        mockMvc.perform(get("/api/todos")
                        .param("search", "已完成"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].title").value("已完成待办"));
    }

    @Test
    void createTodoWithoutCategory_ShouldWorkCorrectly() throws Exception {
        Map<String, Object> createDTO = new HashMap<>();
        createDTO.put("title", "无分类待办");
        createDTO.put("description", "没有分类的待办");
        createDTO.put("completed", false);
        createDTO.put("priority", "MEDIUM");

        mockMvc.perform(post("/api/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.title").value("无分类待办"));
    }

    @Test
    void updateNonExistentTodo_ShouldReturn404() throws Exception {
        Map<String, Object> updateDTO = new HashMap<>();
        updateDTO.put("title", "更新标题");
        updateDTO.put("description", "更新描述");
        updateDTO.put("completed", false);
        updateDTO.put("priority", "MEDIUM");

        mockMvc.perform(put("/api/todos/999999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteNonExistentTodo_ShouldReturn404() throws Exception {
        mockMvc.perform(delete("/api/todos/999999"))
                .andExpect(status().isNotFound());
    }
}
