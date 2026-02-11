package com.example.todolist.mapper;

import com.example.todolist.entity.Todo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TodoMapper {
    List<Todo> findAll(@Param("categoryId") Long categoryId,
                       @Param("completed") Boolean completed,
                       @Param("priority") String priority,
                       @Param("search") String search,
                       @Param("sort") String sort,
                       @Param("order") String order);

    Todo findById(Long id);
    int insert(Todo todo);
    int update(Todo todo);
    int deleteById(Long id);
    int toggleComplete(@Param("id") Long id, @Param("completed") Boolean completed);
}
