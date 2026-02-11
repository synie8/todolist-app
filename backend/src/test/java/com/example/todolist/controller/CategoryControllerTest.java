package com.example.todolist.controller;

import com.example.todolist.entity.Category;
import com.example.todolist.exception.DuplicateResourceException;
import com.example.todolist.exception.ResourceNotFoundException;
import com.example.todolist.service.CategoryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CategoryController.class)
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CategoryService categoryService;

    private Category testCategory;

    @BeforeEach
    void setUp() {
        testCategory = new Category();
        testCategory.setId(1L);
        testCategory.setName("工作");
        testCategory.setColor("#FF5733");
    }

    @Test
    void getAllCategories_ShouldReturnCategoriesList() throws Exception {
        // Arrange
        Category category2 = new Category();
        category2.setId(2L);
        category2.setName("学习");
        category2.setColor("#33C4FF");

        List<Category> categories = Arrays.asList(testCategory, category2);
        when(categoryService.getAllCategories()).thenReturn(categories);

        // Act & Assert
        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[0].id").value(1))
                .andExpect(jsonPath("$.data[0].name").value("工作"))
                .andExpect(jsonPath("$.data[0].color").value("#FF5733"));

        verify(categoryService, times(1)).getAllCategories();
    }

    @Test
    void getCategoryById_WhenExists_ShouldReturnCategory() throws Exception {
        // Arrange
        when(categoryService.getCategoryById(1L)).thenReturn(testCategory);

        // Act & Assert
        mockMvc.perform(get("/api/categories/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.name").value("工作"))
                .andExpect(jsonPath("$.data.color").value("#FF5733"));

        verify(categoryService, times(1)).getCategoryById(1L);
    }

    @Test
    void getCategoryById_WhenNotExists_ShouldReturn404() throws Exception {
        // Arrange
        when(categoryService.getCategoryById(999L))
                .thenThrow(new ResourceNotFoundException("分类不存在"));

        // Act & Assert
        mockMvc.perform(get("/api/categories/999"))
                .andExpect(status().isNotFound());

        verify(categoryService, times(1)).getCategoryById(999L);
    }

    @Test
    void createCategory_WithValidData_ShouldCreateSuccessfully() throws Exception {
        // Arrange
        Map<String, Object> categoryDTO = new HashMap<>();
        categoryDTO.put("name", "学习");
        categoryDTO.put("color", "#33C4FF");

        Category createdCategory = new Category();
        createdCategory.setId(2L);
        createdCategory.setName("学习");
        createdCategory.setColor("#33C4FF");

        when(categoryService.createCategory(any(Category.class))).thenReturn(createdCategory);

        // Act & Assert
        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(categoryDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("分类创建成功"))
                .andExpect(jsonPath("$.data.id").value(2))
                .andExpect(jsonPath("$.data.name").value("学习"));

        verify(categoryService, times(1)).createCategory(any(Category.class));
    }

    @Test
    void createCategory_WithInvalidData_ShouldReturn400() throws Exception {
        // Arrange - 缺少必需的 name 字段
        Map<String, Object> invalidCategoryDTO = new HashMap<>();
        invalidCategoryDTO.put("color", "#33C4FF");

        // Act & Assert
        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidCategoryDTO)))
                .andExpect(status().isBadRequest());

        verify(categoryService, never()).createCategory(any(Category.class));
    }

    @Test
    void createCategory_WithDuplicateName_ShouldReturn409() throws Exception {
        // Arrange
        Map<String, Object> categoryDTO = new HashMap<>();
        categoryDTO.put("name", "工作");
        categoryDTO.put("color", "#33C4FF");

        when(categoryService.createCategory(any(Category.class)))
                .thenThrow(new DuplicateResourceException("分类名称已存在"));

        // Act & Assert
        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(categoryDTO)))
                .andExpect(status().isConflict());

        verify(categoryService, times(1)).createCategory(any(Category.class));
    }

    @Test
    void updateCategory_WhenExists_ShouldUpdateSuccessfully() throws Exception {
        // Arrange
        Map<String, Object> updateDTO = new HashMap<>();
        updateDTO.put("name", "工作更新");
        updateDTO.put("color", "#00FF00");

        Category updatedCategory = new Category();
        updatedCategory.setId(1L);
        updatedCategory.setName("工作更新");
        updatedCategory.setColor("#00FF00");

        when(categoryService.updateCategory(eq(1L), any(Category.class)))
                .thenReturn(updatedCategory);

        // Act & Assert
        mockMvc.perform(put("/api/categories/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("分类更新成功"))
                .andExpect(jsonPath("$.data.name").value("工作更新"))
                .andExpect(jsonPath("$.data.color").value("#00FF00"));

        verify(categoryService, times(1)).updateCategory(eq(1L), any(Category.class));
    }

    @Test
    void updateCategory_WhenNotExists_ShouldReturn404() throws Exception {
        // Arrange
        Map<String, Object> updateDTO = new HashMap<>();
        updateDTO.put("name", "更新的名称");
        updateDTO.put("color", "#00FF00");

        when(categoryService.updateCategory(eq(999L), any(Category.class)))
                .thenThrow(new ResourceNotFoundException("分类不存在"));

        // Act & Assert
        mockMvc.perform(put("/api/categories/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isNotFound());

        verify(categoryService, times(1)).updateCategory(eq(999L), any(Category.class));
    }

    @Test
    void updateCategory_WithDuplicateName_ShouldReturn409() throws Exception {
        // Arrange
        Map<String, Object> updateDTO = new HashMap<>();
        updateDTO.put("name", "学习");
        updateDTO.put("color", "#00FF00");

        when(categoryService.updateCategory(eq(1L), any(Category.class)))
                .thenThrow(new DuplicateResourceException("分类名称已存在"));

        // Act & Assert
        mockMvc.perform(put("/api/categories/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isConflict());

        verify(categoryService, times(1)).updateCategory(eq(1L), any(Category.class));
    }

    @Test
    void deleteCategory_WhenExists_ShouldDeleteSuccessfully() throws Exception {
        // Arrange
        doNothing().when(categoryService).deleteCategory(1L);

        // Act & Assert
        mockMvc.perform(delete("/api/categories/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("分类删除成功"));

        verify(categoryService, times(1)).deleteCategory(1L);
    }

    @Test
    void deleteCategory_WhenNotExists_ShouldReturn404() throws Exception {
        // Arrange
        doThrow(new ResourceNotFoundException("分类不存在"))
                .when(categoryService).deleteCategory(999L);

        // Act & Assert
        mockMvc.perform(delete("/api/categories/999"))
                .andExpect(status().isNotFound());

        verify(categoryService, times(1)).deleteCategory(999L);
    }
}
