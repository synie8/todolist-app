package com.example.todolist.mapper;

import com.example.todolist.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface CategoryMapper {
    List<Category> findAll();
    Category findById(Long id);
    int insert(Category category);
    int update(Category category);
    int deleteById(Long id);
    Category findByName(String name);
}
