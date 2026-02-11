package com.example.todolist.service;

import com.example.todolist.entity.Category;
import com.example.todolist.exception.DuplicateResourceException;
import com.example.todolist.exception.ResourceNotFoundException;
import com.example.todolist.mapper.CategoryMapper;
import com.example.todolist.service.impl.CategoryServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryMapper categoryMapper;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    private Category testCategory;

    @BeforeEach
    void setUp() {
        testCategory = new Category();
        testCategory.setId(1L);
        testCategory.setName("工作");
        testCategory.setColor("#FF5733");
    }

    @Test
    void getAllCategories_ShouldReturnListOfCategories() {
        // Arrange
        Category category2 = new Category();
        category2.setId(2L);
        category2.setName("学习");
        category2.setColor("#33C4FF");

        List<Category> expectedCategories = Arrays.asList(testCategory, category2);
        when(categoryMapper.findAll()).thenReturn(expectedCategories);

        // Act
        List<Category> result = categoryService.getAllCategories();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(categoryMapper, times(1)).findAll();
    }

    @Test
    void getCategoryById_WhenExists_ShouldReturnCategory() {
        // Arrange
        when(categoryMapper.findById(1L)).thenReturn(testCategory);

        // Act
        Category result = categoryService.getCategoryById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("工作", result.getName());
        assertEquals("#FF5733", result.getColor());
        verify(categoryMapper, times(1)).findById(1L);
    }

    @Test
    void getCategoryById_WhenNotExists_ShouldThrowException() {
        // Arrange
        when(categoryMapper.findById(999L)).thenReturn(null);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> categoryService.getCategoryById(999L)
        );
        assertEquals("分类不存在", exception.getMessage());
        verify(categoryMapper, times(1)).findById(999L);
    }

    @Test
    void createCategory_WithUniqueName_ShouldCreateSuccessfully() {
        // Arrange
        Category newCategory = new Category();
        newCategory.setName("学习");
        newCategory.setColor("#33C4FF");

        when(categoryMapper.findByName("学习")).thenReturn(null);
        doAnswer(invocation -> {
            Category category = invocation.getArgument(0);
            category.setId(2L);
            return null;
        }).when(categoryMapper).insert(any(Category.class));

        // Act
        Category result = categoryService.createCategory(newCategory);

        // Assert
        assertNotNull(result);
        assertEquals(2L, result.getId());
        verify(categoryMapper, times(1)).findByName("学习");
        verify(categoryMapper, times(1)).insert(any(Category.class));
    }

    @Test
    void createCategory_WithDuplicateName_ShouldThrowException() {
        // Arrange
        Category newCategory = new Category();
        newCategory.setName("工作");
        newCategory.setColor("#33C4FF");

        when(categoryMapper.findByName("工作")).thenReturn(testCategory);

        // Act & Assert
        DuplicateResourceException exception = assertThrows(
                DuplicateResourceException.class,
                () -> categoryService.createCategory(newCategory)
        );
        assertEquals("分类名称已存在", exception.getMessage());
        verify(categoryMapper, times(1)).findByName("工作");
        verify(categoryMapper, never()).insert(any(Category.class));
    }

    @Test
    void updateCategory_WhenExists_ShouldUpdateSuccessfully() {
        // Arrange
        Category updateData = new Category();
        updateData.setName("工作更新");
        updateData.setColor("#00FF00");

        when(categoryMapper.findById(1L)).thenReturn(testCategory);
        when(categoryMapper.findByName("工作更新")).thenReturn(null);

        Category updatedCategory = new Category();
        updatedCategory.setId(1L);
        updatedCategory.setName("工作更新");
        updatedCategory.setColor("#00FF00");
        when(categoryMapper.findById(1L)).thenReturn(testCategory).thenReturn(updatedCategory);

        // Act
        Category result = categoryService.updateCategory(1L, updateData);

        // Assert
        assertNotNull(result);
        verify(categoryMapper, times(2)).findById(1L);
        verify(categoryMapper, times(1)).findByName("工作更新");
        verify(categoryMapper, times(1)).update(any(Category.class));
    }

    @Test
    void updateCategory_WhenNotExists_ShouldThrowException() {
        // Arrange
        Category updateData = new Category();
        updateData.setName("更新的名称");

        when(categoryMapper.findById(999L)).thenReturn(null);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> categoryService.updateCategory(999L, updateData)
        );
        assertEquals("分类不存在", exception.getMessage());
        verify(categoryMapper, times(1)).findById(999L);
        verify(categoryMapper, never()).update(any(Category.class));
    }

    @Test
    void updateCategory_WithDuplicateName_ShouldThrowException() {
        // Arrange
        Category existingCategory = new Category();
        existingCategory.setId(1L);
        existingCategory.setName("工作");

        Category duplicateCategory = new Category();
        duplicateCategory.setId(2L);
        duplicateCategory.setName("学习");

        Category updateData = new Category();
        updateData.setName("学习"); // 尝试更新为已存在的名称

        when(categoryMapper.findById(1L)).thenReturn(existingCategory);
        when(categoryMapper.findByName("学习")).thenReturn(duplicateCategory);

        // Act & Assert
        DuplicateResourceException exception = assertThrows(
                DuplicateResourceException.class,
                () -> categoryService.updateCategory(1L, updateData)
        );
        assertEquals("分类名称已存在", exception.getMessage());
        verify(categoryMapper, times(1)).findById(1L);
        verify(categoryMapper, times(1)).findByName("学习");
        verify(categoryMapper, never()).update(any(Category.class));
    }

    @Test
    void updateCategory_WithSameName_ShouldUpdateSuccessfully() {
        // Arrange
        Category updateData = new Category();
        updateData.setName("工作"); // 保持相同的名称
        updateData.setColor("#00FF00"); // 只更新颜色

        when(categoryMapper.findById(1L)).thenReturn(testCategory);
        when(categoryMapper.findByName("工作")).thenReturn(testCategory);

        Category updatedCategory = new Category();
        updatedCategory.setId(1L);
        updatedCategory.setName("工作");
        updatedCategory.setColor("#00FF00");
        when(categoryMapper.findById(1L)).thenReturn(testCategory).thenReturn(updatedCategory);

        // Act
        Category result = categoryService.updateCategory(1L, updateData);

        // Assert
        assertNotNull(result);
        verify(categoryMapper, times(2)).findById(1L);
        verify(categoryMapper, times(1)).findByName("工作");
        verify(categoryMapper, times(1)).update(any(Category.class));
    }

    @Test
    void deleteCategory_WhenExists_ShouldDeleteSuccessfully() {
        // Arrange
        when(categoryMapper.findById(1L)).thenReturn(testCategory);

        // Act
        categoryService.deleteCategory(1L);

        // Assert
        verify(categoryMapper, times(1)).findById(1L);
        verify(categoryMapper, times(1)).deleteById(1L);
    }

    @Test
    void deleteCategory_WhenNotExists_ShouldThrowException() {
        // Arrange
        when(categoryMapper.findById(999L)).thenReturn(null);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> categoryService.deleteCategory(999L)
        );
        assertEquals("分类不存在", exception.getMessage());
        verify(categoryMapper, times(1)).findById(999L);
        verify(categoryMapper, never()).deleteById(anyLong());
    }
}
