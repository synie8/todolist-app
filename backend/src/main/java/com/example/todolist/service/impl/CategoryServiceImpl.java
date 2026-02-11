package com.example.todolist.service.impl;

import com.example.todolist.entity.Category;
import com.example.todolist.exception.DuplicateResourceException;
import com.example.todolist.exception.ResourceNotFoundException;
import com.example.todolist.mapper.CategoryMapper;
import com.example.todolist.service.CategoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;

    public CategoryServiceImpl(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    @Override
    public List<Category> getAllCategories() {
        return categoryMapper.findAll();
    }

    @Override
    public Category getCategoryById(Long id) {
        Category category = categoryMapper.findById(id);
        if (category == null) {
            throw new ResourceNotFoundException("分类不存在");
        }
        return category;
    }

    @Override
    @Transactional
    public Category createCategory(Category category) {
        // 检查名称是否已存在
        Category existing = categoryMapper.findByName(category.getName());
        if (existing != null) {
            throw new DuplicateResourceException("分类名称已存在");
        }

        categoryMapper.insert(category);
        return category;
    }

    @Override
    @Transactional
    public Category updateCategory(Long id, Category category) {
        // 检查分类是否存在
        Category existing = categoryMapper.findById(id);
        if (existing == null) {
            throw new ResourceNotFoundException("分类不存在");
        }

        // 检查新名称是否与其他分类冲突
        Category duplicate = categoryMapper.findByName(category.getName());
        if (duplicate != null && !duplicate.getId().equals(id)) {
            throw new DuplicateResourceException("分类名称已存在");
        }

        category.setId(id);
        categoryMapper.update(category);
        return categoryMapper.findById(id);
    }

    @Override
    @Transactional
    public void deleteCategory(Long id) {
        Category existing = categoryMapper.findById(id);
        if (existing == null) {
            throw new ResourceNotFoundException("分类不存在");
        }

        categoryMapper.deleteById(id);
    }
}
