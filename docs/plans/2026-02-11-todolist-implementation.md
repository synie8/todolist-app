# Todolist Web 应用实施计划

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**目标:** 构建一个功能完整的全栈待办事项管理应用，支持分类、优先级、截止日期、筛选和搜索功能。

**架构:** 前后端分离架构，Vue 3 前端通过 RESTful API 与 Spring Boot 后端交互，数据存储在 MySQL 数据库。后端使用 MyBatis 进行数据访问，前端使用 Pinia 进行状态管理和 Element Plus 作为 UI 组件库。

**技术栈:**
- 后端: Spring Boot 3.x, MyBatis, MySQL 8.x
- 前端: Vue 3, Vite, Pinia, Axios, Element Plus
- 构建工具: Maven (后端), npm/Vite (前端)

---

## 阶段一：后端项目初始化

### 任务 1: 创建 Spring Boot 项目结构

**文件:**
- 创建: `backend/pom.xml`
- 创建: `backend/src/main/java/com/example/todolist/TodolistApplication.java`
- 创建: `backend/src/main/resources/application.yml`

**步骤 1: 创建项目目录结构**

运行:
```bash
cd /e/logs/test/cc/.worktrees/todolist-implementation
mkdir -p backend/src/main/java/com/example/todolist
mkdir -p backend/src/main/resources
mkdir -p backend/src/test/java/com/example/todolist
```

预期: 目录创建成功

**步骤 2: 创建 pom.xml 配置文件**

创建 `backend/pom.xml`:
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.0</version>
        <relativePath/>
    </parent>

    <groupId>com.example</groupId>
    <artifactId>todolist</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>todolist</name>
    <description>Todolist application with Spring Boot</description>

    <properties>
        <java.version>17</java.version>
    </properties>

    <dependencies>
        <!-- Spring Boot Web -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>

        <!-- MyBatis -->
        <dependency>
            <groupId>org.mybatis.spring.boot</groupId>
            <artifactId>mybatis-spring-boot-starter</artifactId>
            <version>3.0.3</version>
        </dependency>

        <!-- MySQL Driver -->
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <scope>runtime</scope>
        </dependency>

        <!-- Validation -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>

        <!-- Lombok -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>

        <!-- Test -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

**步骤 3: 创建主应用类**

创建 `backend/src/main/java/com/example/todolist/TodolistApplication.java`:
```java
package com.example.todolist;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class TodolistApplication {
    public static void main(String[] args) {
        SpringApplication.run(TodolistApplication.class, args);
    }
}
```

**步骤 4: 创建基础配置文件**

创建 `backend/src/main/resources/application.yml`:
```yaml
spring:
  application:
    name: todolist
  datasource:
    url: jdbc:mysql://localhost:3306/todolist?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: root
    driver-class-name: com.mysql.cj.jdbc.Driver

mybatis:
  mapper-locations: classpath:mapper/*.xml
  type-aliases-package: com.example.todolist.entity
  configuration:
    map-underscore-to-camel-case: true

server:
  port: 8080

logging:
  level:
    com.example.todolist: debug
```

**步骤 5: 提交初始项目结构**

运行:
```bash
cd /e/logs/test/cc/.worktrees/todolist-implementation
git add backend/
git commit -m "feat: 初始化 Spring Boot 项目结构

添加 Maven 配置和主应用类

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

预期: 提交成功

---

### 任务 2: 创建数据库初始化脚本

**文件:**
- 创建: `backend/src/main/resources/schema.sql`

**步骤 1: 创建数据库表结构脚本**

创建 `backend/src/main/resources/schema.sql`:
```sql
-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS todolist
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE todolist;

-- 分类表
CREATE TABLE IF NOT EXISTS categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    color VARCHAR(20) DEFAULT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 待办事项表
CREATE TABLE IF NOT EXISTS todos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT DEFAULT NULL,
    completed BOOLEAN DEFAULT FALSE,
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    due_date DATE DEFAULT NULL,
    category_id BIGINT DEFAULT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_category_id (category_id),
    INDEX idx_completed (completed),
    INDEX idx_due_date (due_date),
    CONSTRAINT fk_category FOREIGN KEY (category_id)
        REFERENCES categories(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 插入测试数据
INSERT INTO categories (name, color) VALUES
('工作', '#409EFF'),
('生活', '#67C23A'),
('学习', '#E6A23C');

INSERT INTO todos (title, description, completed, priority, due_date, category_id) VALUES
('完成项目需求文档', '整理需求并编写文档', FALSE, 'HIGH', '2026-02-15', 1),
('购买日用品', '牙膏、洗发水、纸巾', FALSE, 'MEDIUM', '2026-02-12', 2),
('学习 Spring Boot', '阅读官方文档', FALSE, 'MEDIUM', '2026-02-20', 3);
```

**步骤 2: 创建 README 说明数据库设置**

创建 `backend/README.md`:
```markdown
# Todolist Backend

## 数据库设置

### 创建数据库

使用 MySQL 客户端或命令行运行：

\`\`\`bash
mysql -u root -p < src/main/resources/schema.sql
\`\`\`

或者手动创建：

\`\`\`sql
CREATE DATABASE todolist CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
\`\`\`

然后运行 schema.sql 中的表创建脚本。

### 配置数据库连接

修改 `src/main/resources/application.yml` 中的数据库连接信息：

\`\`\`yaml
spring:
  datasource:
    username: your_username
    password: your_password
\`\`\`

## 运行应用

\`\`\`bash
mvn spring-boot:run
\`\`\`

应用将在 http://localhost:8080 启动。
```

**步骤 3: 提交数据库脚本**

运行:
```bash
cd /e/logs/test/cc/.worktrees/todolist-implementation
git add backend/src/main/resources/schema.sql backend/README.md
git commit -m "feat: 添加数据库初始化脚本

创建 categories 和 todos 表结构，包含测试数据

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

预期: 提交成功

---

## 阶段二：后端实体和响应类

### 任务 3: 创建实体类

**文件:**
- 创建: `backend/src/main/java/com/example/todolist/entity/Category.java`
- 创建: `backend/src/main/java/com/example/todolist/entity/Todo.java`
- 创建: `backend/src/main/java/com/example/todolist/entity/Priority.java`

**步骤 1: 创建优先级枚举**

创建 `backend/src/main/java/com/example/todolist/entity/Priority.java`:
```java
package com.example.todolist.entity;

public enum Priority {
    HIGH,
    MEDIUM,
    LOW
}
```

**步骤 2: 创建分类实体类**

创建 `backend/src/main/java/com/example/todolist/entity/Category.java`:
```java
package com.example.todolist.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Category {
    private Long id;
    private String name;
    private String color;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

**步骤 3: 创建待办事项实体类**

创建 `backend/src/main/java/com/example/todolist/entity/Todo.java`:
```java
package com.example.todolist.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class Todo {
    private Long id;
    private String title;
    private String description;
    private Boolean completed;
    private Priority priority;
    private LocalDate dueDate;
    private Long categoryId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 关联查询时使用
    private Category category;
}
```

**步骤 4: 提交实体类**

运行:
```bash
cd /e/logs/test/cc/.worktrees/todolist-implementation
git add backend/src/main/java/com/example/todolist/entity/
git commit -m "feat: 创建实体类

添加 Category、Todo 和 Priority 实体

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

预期: 提交成功

---

### 任务 4: 创建 DTO 和统一响应类

**文件:**
- 创建: `backend/src/main/java/com/example/todolist/dto/ApiResponse.java`
- 创建: `backend/src/main/java/com/example/todolist/dto/CategoryDTO.java`
- 创建: `backend/src/main/java/com/example/todolist/dto/TodoDTO.java`

**步骤 1: 创建统一响应类**

创建 `backend/src/main/java/com/example/todolist/dto/ApiResponse.java`:
```java
package com.example.todolist.dto;

import lombok.Data;

@Data
public class ApiResponse<T> {
    private boolean success;
    private T data;
    private String message;

    public static <T> ApiResponse<T> success(T data) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setSuccess(true);
        response.setData(data);
        response.setMessage("操作成功");
        return response;
    }

    public static <T> ApiResponse<T> success(T data, String message) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setSuccess(true);
        response.setData(data);
        response.setMessage(message);
        return response;
    }

    public static <T> ApiResponse<T> error(String message) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setSuccess(false);
        response.setMessage(message);
        return response;
    }
}
```

**步骤 2: 创建分类 DTO**

创建 `backend/src/main/java/com/example/todolist/dto/CategoryDTO.java`:
```java
package com.example.todolist.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Data
public class CategoryDTO {
    @NotBlank(message = "分类名称不能为空")
    @Size(max = 50, message = "分类名称最多50个字符")
    private String name;

    @Size(max = 20, message = "颜色代码最多20个字符")
    private String color;
}
```

**步骤 3: 创建待办事项 DTO**

创建 `backend/src/main/java/com/example/todolist/dto/TodoDTO.java`:
```java
package com.example.todolist.dto;

import com.example.todolist.entity.Priority;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

@Data
public class TodoDTO {
    @NotBlank(message = "标题不能为空")
    @Size(max = 200, message = "标题最多200个字符")
    private String title;

    private String description;
    private Boolean completed;
    private Priority priority;
    private LocalDate dueDate;
    private Long categoryId;
}
```

**步骤 4: 提交 DTO 类**

运行:
```bash
cd /e/logs/test/cc/.worktrees/todolist-implementation
git add backend/src/main/java/com/example/todolist/dto/
git commit -m "feat: 创建 DTO 和统一响应类

添加 ApiResponse、CategoryDTO 和 TodoDTO

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

预期: 提交成功

---

## 阶段三：分类管理功能

### 任务 5: 创建分类 Mapper

**文件:**
- 创建: `backend/src/main/java/com/example/todolist/mapper/CategoryMapper.java`
- 创建: `backend/src/main/resources/mapper/CategoryMapper.xml`

**步骤 1: 创建 Mapper 接口**

创建 `backend/src/main/java/com/example/todolist/mapper/CategoryMapper.java`:
```java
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
```

**步骤 2: 创建 Mapper XML 文件**

创建目录:
```bash
mkdir -p /e/logs/test/cc/.worktrees/todolist-implementation/backend/src/main/resources/mapper
```

创建 `backend/src/main/resources/mapper/CategoryMapper.xml`:
```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN"
"http://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="com.example.todolist.mapper.CategoryMapper">

    <resultMap id="CategoryResultMap" type="Category">
        <id property="id" column="id"/>
        <result property="name" column="name"/>
        <result property="color" column="color"/>
        <result property="createdAt" column="created_at"/>
        <result property="updatedAt" column="updated_at"/>
    </resultMap>

    <select id="findAll" resultMap="CategoryResultMap">
        SELECT id, name, color, created_at, updated_at
        FROM categories
        ORDER BY created_at DESC
    </select>

    <select id="findById" resultMap="CategoryResultMap">
        SELECT id, name, color, created_at, updated_at
        FROM categories
        WHERE id = #{id}
    </select>

    <select id="findByName" resultMap="CategoryResultMap">
        SELECT id, name, color, created_at, updated_at
        FROM categories
        WHERE name = #{name}
    </select>

    <insert id="insert" useGeneratedKeys="true" keyProperty="id">
        INSERT INTO categories (name, color)
        VALUES (#{name}, #{color})
    </insert>

    <update id="update">
        UPDATE categories
        SET name = #{name},
            color = #{color}
        WHERE id = #{id}
    </update>

    <delete id="deleteById">
        DELETE FROM categories
        WHERE id = #{id}
    </delete>

</mapper>
```

**步骤 3: 提交 Mapper 文件**

运行:
```bash
cd /e/logs/test/cc/.worktrees/todolist-implementation
git add backend/src/main/java/com/example/todolist/mapper/ backend/src/main/resources/mapper/
git commit -m "feat: 创建分类 Mapper

添加 CategoryMapper 接口和 XML 映射文件

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

预期: 提交成功

---

### 任务 6: 创建分类 Service

**文件:**
- 创建: `backend/src/main/java/com/example/todolist/service/CategoryService.java`
- 创建: `backend/src/main/java/com/example/todolist/service/impl/CategoryServiceImpl.java`

**步骤 1: 创建 Service 接口**

创建 `backend/src/main/java/com/example/todolist/service/CategoryService.java`:
```java
package com.example.todolist.service;

import com.example.todolist.entity.Category;
import java.util.List;

public interface CategoryService {
    List<Category> getAllCategories();
    Category getCategoryById(Long id);
    Category createCategory(Category category);
    Category updateCategory(Long id, Category category);
    void deleteCategory(Long id);
}
```

**步骤 2: 创建 Service 实现类**

创建 `backend/src/main/java/com/example/todolist/service/impl/CategoryServiceImpl.java`:
```java
package com.example.todolist.service.impl;

import com.example.todolist.entity.Category;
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
            throw new RuntimeException("分类不存在");
        }
        return category;
    }

    @Override
    @Transactional
    public Category createCategory(Category category) {
        // 检查名称是否已存在
        Category existing = categoryMapper.findByName(category.getName());
        if (existing != null) {
            throw new RuntimeException("分类名称已存在");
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
            throw new RuntimeException("分类不存在");
        }

        // 检查新名称是否与其他分类冲突
        Category duplicate = categoryMapper.findByName(category.getName());
        if (duplicate != null && !duplicate.getId().equals(id)) {
            throw new RuntimeException("分类名称已存在");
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
            throw new RuntimeException("分类不存在");
        }

        categoryMapper.deleteById(id);
    }
}
```

**步骤 3: 提交 Service 文件**

运行:
```bash
cd /e/logs/test/cc/.worktrees/todolist-implementation
git add backend/src/main/java/com/example/todolist/service/
git commit -m "feat: 创建分类 Service

添加 CategoryService 接口和实现类，包含业务逻辑验证

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

预期: 提交成功

---

### 任务 7: 创建分类 Controller

**文件:**
- 创建: `backend/src/main/java/com/example/todolist/controller/CategoryController.java`

**步骤 1: 创建 Controller 类**

创建 `backend/src/main/java/com/example/todolist/controller/CategoryController.java`:
```java
package com.example.todolist.controller;

import com.example.todolist.dto.ApiResponse;
import com.example.todolist.dto.CategoryDTO;
import com.example.todolist.entity.Category;
import com.example.todolist.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@CrossOrigin(origins = "*")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public ApiResponse<List<Category>> getAllCategories() {
        List<Category> categories = categoryService.getAllCategories();
        return ApiResponse.success(categories);
    }

    @GetMapping("/{id}")
    public ApiResponse<Category> getCategoryById(@PathVariable Long id) {
        Category category = categoryService.getCategoryById(id);
        return ApiResponse.success(category);
    }

    @PostMapping
    public ApiResponse<Category> createCategory(@Valid @RequestBody CategoryDTO categoryDTO) {
        Category category = new Category();
        category.setName(categoryDTO.getName());
        category.setColor(categoryDTO.getColor());

        Category created = categoryService.createCategory(category);
        return ApiResponse.success(created, "分类创建成功");
    }

    @PutMapping("/{id}")
    public ApiResponse<Category> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryDTO categoryDTO) {
        Category category = new Category();
        category.setName(categoryDTO.getName());
        category.setColor(categoryDTO.getColor());

        Category updated = categoryService.updateCategory(id, category);
        return ApiResponse.success(updated, "分类更新成功");
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ApiResponse.success(null, "分类删除成功");
    }
}
```

**步骤 2: 提交 Controller**

运行:
```bash
cd /e/logs/test/cc/.worktrees/todolist-implementation
git add backend/src/main/java/com/example/todolist/controller/
git commit -m "feat: 创建分类 Controller

实现分类管理的 REST API 端点

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

预期: 提交成功

---

## 阶段四：待办事项管理功能

### 任务 8: 创建待办事项 Mapper

**文件:**
- 创建: `backend/src/main/java/com/example/todolist/mapper/TodoMapper.java`
- 创建: `backend/src/main/resources/mapper/TodoMapper.xml`

**步骤 1: 创建 Mapper 接口**

创建 `backend/src/main/java/com/example/todolist/mapper/TodoMapper.java`:
```java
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
```

**步骤 2: 创建 Mapper XML 文件**

创建 `backend/src/main/resources/mapper/TodoMapper.xml`:
```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN"
"http://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="com.example.todolist.mapper.TodoMapper">

    <resultMap id="TodoResultMap" type="Todo">
        <id property="id" column="id"/>
        <result property="title" column="title"/>
        <result property="description" column="description"/>
        <result property="completed" column="completed"/>
        <result property="priority" column="priority"/>
        <result property="dueDate" column="due_date"/>
        <result property="categoryId" column="category_id"/>
        <result property="createdAt" column="created_at"/>
        <result property="updatedAt" column="updated_at"/>
        <association property="category" javaType="Category">
            <id property="id" column="cat_id"/>
            <result property="name" column="cat_name"/>
            <result property="color" column="cat_color"/>
        </association>
    </resultMap>

    <select id="findAll" resultMap="TodoResultMap">
        SELECT
            t.id, t.title, t.description, t.completed, t.priority,
            t.due_date, t.category_id, t.created_at, t.updated_at,
            c.id as cat_id, c.name as cat_name, c.color as cat_color
        FROM todos t
        LEFT JOIN categories c ON t.category_id = c.id
        <where>
            <if test="categoryId != null">
                AND t.category_id = #{categoryId}
            </if>
            <if test="completed != null">
                AND t.completed = #{completed}
            </if>
            <if test="priority != null and priority != ''">
                AND t.priority = #{priority}
            </if>
            <if test="search != null and search != ''">
                AND t.title LIKE CONCAT('%', #{search}, '%')
            </if>
        </where>
        <choose>
            <when test="sort == 'dueDate'">
                ORDER BY t.due_date
                <if test="order == 'desc'">DESC</if>
                <if test="order != 'desc'">ASC</if>
            </when>
            <when test="sort == 'priority'">
                ORDER BY
                    CASE t.priority
                        WHEN 'HIGH' THEN 1
                        WHEN 'MEDIUM' THEN 2
                        WHEN 'LOW' THEN 3
                    END
                <if test="order == 'desc'">DESC</if>
                <if test="order != 'desc'">ASC</if>
            </when>
            <otherwise>
                ORDER BY t.created_at
                <if test="order == 'asc'">ASC</if>
                <if test="order != 'asc'">DESC</if>
            </otherwise>
        </choose>
    </select>

    <select id="findById" resultMap="TodoResultMap">
        SELECT
            t.id, t.title, t.description, t.completed, t.priority,
            t.due_date, t.category_id, t.created_at, t.updated_at,
            c.id as cat_id, c.name as cat_name, c.color as cat_color
        FROM todos t
        LEFT JOIN categories c ON t.category_id = c.id
        WHERE t.id = #{id}
    </select>

    <insert id="insert" useGeneratedKeys="true" keyProperty="id">
        INSERT INTO todos (title, description, completed, priority, due_date, category_id)
        VALUES (#{title}, #{description}, #{completed}, #{priority}, #{dueDate}, #{categoryId})
    </insert>

    <update id="update">
        UPDATE todos
        SET title = #{title},
            description = #{description},
            completed = #{completed},
            priority = #{priority},
            due_date = #{dueDate},
            category_id = #{categoryId}
        WHERE id = #{id}
    </update>

    <update id="toggleComplete">
        UPDATE todos
        SET completed = #{completed}
        WHERE id = #{id}
    </update>

    <delete id="deleteById">
        DELETE FROM todos
        WHERE id = #{id}
    </delete>

</mapper>
```

**步骤 3: 提交 Mapper 文件**

运行:
```bash
cd /e/logs/test/cc/.worktrees/todolist-implementation
git add backend/src/main/java/com/example/todolist/mapper/TodoMapper.java backend/src/main/resources/mapper/TodoMapper.xml
git commit -m "feat: 创建待办事项 Mapper

添加 TodoMapper 接口和 XML 映射，支持动态查询和排序

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

预期: 提交成功

---

### 任务 9: 创建待办事项 Service

**文件:**
- 创建: `backend/src/main/java/com/example/todolist/service/TodoService.java`
- 创建: `backend/src/main/java/com/example/todolist/service/impl/TodoServiceImpl.java`

**步骤 1: 创建 Service 接口**

创建 `backend/src/main/java/com/example/todolist/service/TodoService.java`:
```java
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
```

**步骤 2: 创建 Service 实现类**

创建 `backend/src/main/java/com/example/todolist/service/impl/TodoServiceImpl.java`:
```java
package com.example.todolist.service.impl;

import com.example.todolist.entity.Todo;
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
            throw new RuntimeException("待办事项不存在");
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
            throw new RuntimeException("待办事项不存在");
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
            throw new RuntimeException("待办事项不存在");
        }

        todoMapper.deleteById(id);
    }

    @Override
    @Transactional
    public Todo toggleComplete(Long id) {
        Todo existing = todoMapper.findById(id);
        if (existing == null) {
            throw new RuntimeException("待办事项不存在");
        }

        boolean newStatus = !existing.getCompleted();
        todoMapper.toggleComplete(id, newStatus);
        return todoMapper.findById(id);
    }
}
```

**步骤 3: 提交 Service 文件**

运行:
```bash
cd /e/logs/test/cc/.worktrees/todolist-implementation
git add backend/src/main/java/com/example/todolist/service/TodoService.java backend/src/main/java/com/example/todolist/service/impl/TodoServiceImpl.java
git commit -m "feat: 创建待办事项 Service

添加 TodoService 接口和实现类，包含业务逻辑

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

预期: 提交成功

---

### 任务 10: 创建待办事项 Controller

**文件:**
- 创建: `backend/src/main/java/com/example/todolist/controller/TodoController.java`

**步骤 1: 创建 Controller 类**

创建 `backend/src/main/java/com/example/todolist/controller/TodoController.java`:
```java
package com.example.todolist.controller;

import com.example.todolist.dto.ApiResponse;
import com.example.todolist.dto.TodoDTO;
import com.example.todolist.entity.Todo;
import com.example.todolist.service.TodoService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/todos")
@CrossOrigin(origins = "*")
public class TodoController {

    private final TodoService todoService;

    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }

    @GetMapping
    public ApiResponse<List<Todo>> getAllTodos(
            @RequestParam(required = false) Long category,
            @RequestParam(required = false) Boolean completed,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String search,
            @RequestParam(required = false, defaultValue = "createdAt") String sort,
            @RequestParam(required = false, defaultValue = "desc") String order) {
        List<Todo> todos = todoService.getAllTodos(category, completed, priority, search, sort, order);
        return ApiResponse.success(todos);
    }

    @GetMapping("/{id}")
    public ApiResponse<Todo> getTodoById(@PathVariable Long id) {
        Todo todo = todoService.getTodoById(id);
        return ApiResponse.success(todo);
    }

    @PostMapping
    public ApiResponse<Todo> createTodo(@Valid @RequestBody TodoDTO todoDTO) {
        Todo todo = new Todo();
        todo.setTitle(todoDTO.getTitle());
        todo.setDescription(todoDTO.getDescription());
        todo.setCompleted(todoDTO.getCompleted());
        todo.setPriority(todoDTO.getPriority());
        todo.setDueDate(todoDTO.getDueDate());
        todo.setCategoryId(todoDTO.getCategoryId());

        Todo created = todoService.createTodo(todo);
        return ApiResponse.success(created, "待办事项创建成功");
    }

    @PutMapping("/{id}")
    public ApiResponse<Todo> updateTodo(
            @PathVariable Long id,
            @Valid @RequestBody TodoDTO todoDTO) {
        Todo todo = new Todo();
        todo.setTitle(todoDTO.getTitle());
        todo.setDescription(todoDTO.getDescription());
        todo.setCompleted(todoDTO.getCompleted());
        todo.setPriority(todoDTO.getPriority());
        todo.setDueDate(todoDTO.getDueDate());
        todo.setCategoryId(todoDTO.getCategoryId());

        Todo updated = todoService.updateTodo(id, todo);
        return ApiResponse.success(updated, "待办事项更新成功");
    }

    @PatchMapping("/{id}/toggle")
    public ApiResponse<Todo> toggleComplete(@PathVariable Long id) {
        Todo updated = todoService.toggleComplete(id);
        return ApiResponse.success(updated, "状态切换成功");
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteTodo(@PathVariable Long id) {
        todoService.deleteTodo(id);
        return ApiResponse.success(null, "待办事项删除成功");
    }
}
```

**步骤 2: 提交 Controller**

运行:
```bash
cd /e/logs/test/cc/.worktrees/todolist-implementation
git add backend/src/main/java/com/example/todolist/controller/TodoController.java
git commit -m "feat: 创建待办事项 Controller

实现待办事项管理的 REST API，支持 CRUD 和筛选排序

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

预期: 提交成功

---

## 阶段五：全局异常处理

### 任务 11: 创建全局异常处理器

**文件:**
- 创建: `backend/src/main/java/com/example/todolist/exception/ResourceNotFoundException.java`
- 创建: `backend/src/main/java/com/example/todolist/exception/DuplicateResourceException.java`
- 创建: `backend/src/main/java/com/example/todolist/exception/GlobalExceptionHandler.java`

**步骤 1: 创建自定义异常类**

创建 `backend/src/main/java/com/example/todolist/exception/ResourceNotFoundException.java`:
```java
package com.example.todolist.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
```

创建 `backend/src/main/java/com/example/todolist/exception/DuplicateResourceException.java`:
```java
package com.example.todolist.exception;

public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}
```

**步骤 2: 创建全局异常处理器**

创建 `backend/src/main/java/com/example/todolist/exception/GlobalExceptionHandler.java`:
```java
package com.example.todolist.exception;

import com.example.todolist.dto.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiResponse<Void> handleResourceNotFound(ResourceNotFoundException ex) {
        return ApiResponse.error(ex.getMessage());
    }

    @ExceptionHandler(DuplicateResourceException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiResponse<Void> handleDuplicateResource(DuplicateResourceException ex) {
        return ApiResponse.error(ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Map<String, String>> handleValidationExceptions(
            MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        ApiResponse<Map<String, String>> response = new ApiResponse<>();
        response.setSuccess(false);
        response.setMessage("数据验证失败");
        response.setData(errors);
        return response;
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiResponse<Void> handleGenericException(Exception ex) {
        return ApiResponse.error("服务器内部错误: " + ex.getMessage());
    }
}
```

**步骤 3: 更新 Service 使用自定义异常**

修改 `backend/src/main/java/com/example/todolist/service/impl/CategoryServiceImpl.java`，将 `RuntimeException` 替换为自定义异常：

```java
// 在文件顶部添加导入
import com.example.todolist.exception.ResourceNotFoundException;
import com.example.todolist.exception.DuplicateResourceException;

// 替换异常抛出
throw new ResourceNotFoundException("分类不存在");
throw new DuplicateResourceException("分类名称已存在");
```

修改 `backend/src/main/java/com/example/todolist/service/impl/TodoServiceImpl.java`：

```java
// 在文件顶部添加导入
import com.example.todolist.exception.ResourceNotFoundException;

// 替换异常抛出
throw new ResourceNotFoundException("待办事项不存在");
```

**步骤 4: 提交异常处理**

运行:
```bash
cd /e/logs/test/cc/.worktrees/todolist-implementation
git add backend/src/main/java/com/example/todolist/exception/ backend/src/main/java/com/example/todolist/service/impl/
git commit -m "feat: 添加全局异常处理

创建自定义异常和全局异常处理器，统一错误响应格式

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

预期: 提交成功

---

## 阶段六：前端项目初始化

### 任务 12: 创建 Vue 项目

**文件:**
- 创建: `frontend/` 目录及 Vue 项目结构

**步骤 1: 使用 Vite 创建 Vue 项目**

运行:
```bash
cd /e/logs/test/cc/.worktrees/todolist-implementation
npm create vite@latest frontend -- --template vue
```

预期: 项目创建成功

**步骤 2: 安装依赖**

运行:
```bash
cd /e/logs/test/cc/.worktrees/todolist-implementation/frontend
npm install
npm install vue-router pinia axios element-plus @element-plus/icons-vue
```

预期: 依赖安装成功

**步骤 3: 提交初始前端项目**

运行:
```bash
cd /e/logs/test/cc/.worktrees/todolist-implementation
git add frontend/
git commit -m "feat: 初始化 Vue 前端项目

使用 Vite 创建项目，安装 Router、Pinia、Axios 和 Element Plus

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

预期: 提交成功

---

### 任务 13: 配置前端基础设施

**文件:**
- 修改: `frontend/vite.config.js`
- 创建: `frontend/src/api/axios.js`
- 创建: `frontend/src/router/index.js`
- 创建: `frontend/src/stores/category.js`
- 创建: `frontend/src/stores/todo.js`

**步骤 1: 配置 Vite 代理**

修改 `frontend/vite.config.js`:
```javascript
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
```

**步骤 2: 配置 Axios**

创建 `frontend/src/api/axios.js`:
```javascript
import axios from 'axios'
import { ElMessage } from 'element-plus'

const instance = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器
instance.interceptors.request.use(
  config => {
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
instance.interceptors.response.use(
  response => {
    const res = response.data
    if (!res.success) {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  error => {
    if (error.response) {
      ElMessage.error(error.response.data.message || '服务器错误')
    } else if (error.request) {
      ElMessage.error('网络连接失败，请检查网络')
    } else {
      ElMessage.error('请求失败')
    }
    return Promise.reject(error)
  }
)

export default instance
```

**步骤 3: 配置路由**

创建 `frontend/src/router/index.js`:
```javascript
import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/HomeView.vue')
  },
  {
    path: '/categories',
    name: 'Categories',
    component: () => import('../views/CategoryView.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
```

**步骤 4: 创建分类 Store**

创建 `frontend/src/stores/category.js`:
```javascript
import { defineStore } from 'pinia'
import axios from '../api/axios'

export const useCategoryStore = defineStore('category', {
  state: () => ({
    categories: [],
    loading: false
  }),

  actions: {
    async fetchCategories() {
      this.loading = true
      try {
        const response = await axios.get('/categories')
        this.categories = response.data
      } finally {
        this.loading = false
      }
    },

    async createCategory(category) {
      const response = await axios.post('/categories', category)
      await this.fetchCategories()
      return response.data
    },

    async updateCategory(id, category) {
      const response = await axios.put(`/categories/${id}`, category)
      await this.fetchCategories()
      return response.data
    },

    async deleteCategory(id) {
      await axios.delete(`/categories/${id}`)
      await this.fetchCategories()
    }
  }
})
```

**步骤 5: 创建待办事项 Store**

创建 `frontend/src/stores/todo.js`:
```javascript
import { defineStore } from 'pinia'
import axios from '../api/axios'

export const useTodoStore = defineStore('todo', {
  state: () => ({
    todos: [],
    loading: false,
    filters: {
      category: null,
      completed: null,
      priority: null,
      search: '',
      sort: 'createdAt',
      order: 'desc'
    }
  }),

  getters: {
    filteredTodos: (state) => state.todos
  },

  actions: {
    async fetchTodos() {
      this.loading = true
      try {
        const params = {}
        if (this.filters.category) params.category = this.filters.category
        if (this.filters.completed !== null) params.completed = this.filters.completed
        if (this.filters.priority) params.priority = this.filters.priority
        if (this.filters.search) params.search = this.filters.search
        params.sort = this.filters.sort
        params.order = this.filters.order

        const response = await axios.get('/todos', { params })
        this.todos = response.data
      } finally {
        this.loading = false
      }
    },

    async createTodo(todo) {
      const response = await axios.post('/todos', todo)
      await this.fetchTodos()
      return response.data
    },

    async updateTodo(id, todo) {
      const response = await axios.put(`/todos/${id}`, todo)
      await this.fetchTodos()
      return response.data
    },

    async toggleTodo(id) {
      await axios.patch(`/todos/${id}/toggle`)
      await this.fetchTodos()
    },

    async deleteTodo(id) {
      await axios.delete(`/todos/${id}`)
      await this.fetchTodos()
    },

    setFilters(filters) {
      this.filters = { ...this.filters, ...filters }
      this.fetchTodos()
    }
  }
})
```

**步骤 6: 提交配置文件**

运行:
```bash
cd /e/logs/test/cc/.worktrees/todolist-implementation
git add frontend/vite.config.js frontend/src/api/ frontend/src/router/ frontend/src/stores/
git commit -m "feat: 配置前端基础设施

添加 Vite 代理、Axios 拦截器、路由和 Pinia stores

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

预期: 提交成功

---

### 任务 14: 修改主入口文件

**文件:**
- 修改: `frontend/src/main.js`

**步骤 1: 更新 main.js**

修改 `frontend/src/main.js`:
```javascript
import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import router from './router'
import App from './App.vue'

const app = createApp(App)
const pinia = createPinia()

// 注册所有图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

app.use(pinia)
app.use(router)
app.use(ElementPlus)
app.mount('#app')
```

**步骤 2: 提交主入口文件**

运行:
```bash
cd /e/logs/test/cc/.worktrees/todolist-implementation
git add frontend/src/main.js
git commit -m "feat: 配置前端主入口

集成 Pinia、Router 和 Element Plus

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

预期: 提交成功

---

## 阶段七：前端组件开发

### 任务 15: 创建布局组件

**文件:**
- 创建: `frontend/src/components/AppLayout.vue`
- 创建: `frontend/src/components/AppHeader.vue`
- 修改: `frontend/src/App.vue`

**步骤 1: 创建 AppHeader 组件**

创建 `frontend/src/components/AppHeader.vue`:
```vue
<template>
  <el-header class="app-header">
    <div class="header-content">
      <h1 class="title">待办事项管理</h1>
      <el-menu
        mode="horizontal"
        :default-active="activeIndex"
        class="header-menu"
        router
      >
        <el-menu-item index="/">待办事项</el-menu-item>
        <el-menu-item index="/categories">分类管理</el-menu-item>
      </el-menu>
    </div>
  </el-header>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const activeIndex = computed(() => route.path)
</script>

<style scoped>
.app-header {
  background: #409eff;
  color: white;
  display: flex;
  align-items: center;
  padding: 0 20px;
}

.header-content {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.title {
  margin: 0;
  font-size: 24px;
  color: white;
}

.header-menu {
  background: transparent;
  border: none;
}

.header-menu :deep(.el-menu-item) {
  color: white;
  border-bottom: 2px solid transparent;
}

.header-menu :deep(.el-menu-item:hover),
.header-menu :deep(.el-menu-item.is-active) {
  background: rgba(255, 255, 255, 0.1);
  border-bottom-color: white;
  color: white;
}
</style>
```

**步骤 2: 创建 AppLayout 组件**

创建 `frontend/src/components/AppLayout.vue`:
```vue
<template>
  <el-container class="app-container">
    <app-header />
    <el-main class="app-main">
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup>
import AppHeader from './AppHeader.vue'
</script>

<style scoped>
.app-container {
  height: 100vh;
}

.app-main {
  background: #f5f5f5;
  padding: 20px;
}
</style>
```

**步骤 3: 更新 App.vue**

修改 `frontend/src/App.vue`:
```vue
<template>
  <app-layout />
</template>

<script setup>
import AppLayout from './components/AppLayout.vue'
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

#app {
  font-family: Avenir, Helvetica, Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}
</style>
```

**步骤 4: 提交布局组件**

运行:
```bash
cd /e/logs/test/cc/.worktrees/todolist-implementation
git add frontend/src/components/ frontend/src/App.vue
git commit -m "feat: 创建布局组件

添加 AppHeader 和 AppLayout 组件

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

预期: 提交成功

---

### 任务 16: 创建分类管理页面

**文件:**
- 创建: `frontend/src/views/CategoryView.vue`
- 创建: `frontend/src/components/CategoryForm.vue`

**步骤 1: 创建分类表单组件**

创建 `frontend/src/components/CategoryForm.vue`:
```vue
<template>
  <el-dialog
    :model-value="visible"
    :title="isEdit ? '编辑分类' : '新建分类'"
    width="500px"
    @close="handleClose"
  >
    <el-form
      ref="formRef"
      :model="formData"
      :rules="rules"
      label-width="80px"
    >
      <el-form-item label="分类名称" prop="name">
        <el-input
          v-model="formData.name"
          placeholder="请输入分类名称"
          maxlength="50"
          show-word-limit
        />
      </el-form-item>
      <el-form-item label="颜色" prop="color">
        <el-color-picker v-model="formData.color" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" @click="handleSubmit">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, watch } from 'vue'

const props = defineProps({
  visible: Boolean,
  category: Object,
  isEdit: Boolean
})

const emit = defineEmits(['close', 'submit'])

const formRef = ref(null)
const formData = ref({
  name: '',
  color: '#409EFF'
})

const rules = {
  name: [
    { required: true, message: '请输入分类名称', trigger: 'blur' },
    { max: 50, message: '分类名称最多50个字符', trigger: 'blur' }
  ]
}

watch(() => props.visible, (val) => {
  if (val && props.category) {
    formData.value = { ...props.category }
  } else if (val) {
    formData.value = { name: '', color: '#409EFF' }
  }
})

const handleClose = () => {
  formRef.value?.resetFields()
  emit('close')
}

const handleSubmit = async () => {
  await formRef.value?.validate()
  emit('submit', formData.value)
  handleClose()
}
</script>
```

**步骤 2: 创建分类管理视图**

创建 `frontend/src/views/CategoryView.vue`:
```vue
<template>
  <div class="category-view">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>分类管理</span>
          <el-button type="primary" @click="handleCreate">
            <el-icon><Plus /></el-icon>
            新建分类
          </el-button>
        </div>
      </template>

      <el-table
        v-loading="categoryStore.loading"
        :data="categoryStore.categories"
        style="width: 100%"
      >
        <el-table-column prop="name" label="分类名称" />
        <el-table-column label="颜色" width="100">
          <template #default="{ row }">
            <div class="color-display" :style="{ background: row.color }"></div>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button
              size="small"
              type="danger"
              @click="handleDelete(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <category-form
      :visible="dialogVisible"
      :category="currentCategory"
      :is-edit="isEdit"
      @close="dialogVisible = false"
      @submit="handleSubmit"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { useCategoryStore } from '../stores/category'
import CategoryForm from '../components/CategoryForm.vue'

const categoryStore = useCategoryStore()
const dialogVisible = ref(false)
const currentCategory = ref(null)
const isEdit = ref(false)

onMounted(() => {
  categoryStore.fetchCategories()
})

const handleCreate = () => {
  currentCategory.value = null
  isEdit.value = false
  dialogVisible.value = true
}

const handleEdit = (category) => {
  currentCategory.value = category
  isEdit.value = true
  dialogVisible.value = true
}

const handleDelete = async (category) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除分类"${category.name}"吗？该分类下的待办事项将不再关联此分类。`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    await categoryStore.deleteCategory(category.id)
    ElMessage.success('删除成功')
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const handleSubmit = async (data) => {
  try {
    if (isEdit.value) {
      await categoryStore.updateCategory(currentCategory.value.id, data)
      ElMessage.success('更新成功')
    } else {
      await categoryStore.createCategory(data)
      ElMessage.success('创建成功')
    }
  } catch (error) {
    console.error(error)
  }
}
</script>

<style scoped>
.category-view {
  max-width: 1200px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.color-display {
  width: 40px;
  height: 24px;
  border-radius: 4px;
  border: 1px solid #ddd;
}
</style>
```

**步骤 3: 提交分类管理页面**

运行:
```bash
cd /e/logs/test/cc/.worktrees/todolist-implementation
git add frontend/src/views/CategoryView.vue frontend/src/components/CategoryForm.vue
git commit -m "feat: 创建分类管理页面

实现分类的 CRUD 功能和 UI

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

预期: 提交成功

---

### 任务 17: 创建待办事项组件（第一部分）

**文件:**
- 创建: `frontend/src/components/PriorityBadge.vue`
- 创建: `frontend/src/components/TodoFilter.vue`

**步骤 1: 创建优先级标签组件**

创建 `frontend/src/components/PriorityBadge.vue`:
```vue
<template>
  <el-tag :type="tagType" size="small">
    {{ priorityText }}
  </el-tag>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  priority: String
})

const tagType = computed(() => {
  const types = {
    HIGH: 'danger',
    MEDIUM: 'warning',
    LOW: 'info'
  }
  return types[props.priority] || 'info'
})

const priorityText = computed(() => {
  const texts = {
    HIGH: '高',
    MEDIUM: '中',
    LOW: '低'
  }
  return texts[props.priority] || props.priority
})
</script>
```

**步骤 2: 创建筛选工具栏组件**

创建 `frontend/src/components/TodoFilter.vue`:
```vue
<template>
  <el-card class="filter-card">
    <el-form :inline="true">
      <el-form-item label="搜索">
        <el-input
          v-model="localFilters.search"
          placeholder="搜索标题"
          clearable
          @input="handleFilterChange"
          style="width: 200px"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
      </el-form-item>

      <el-form-item label="分类">
        <el-select
          v-model="localFilters.category"
          placeholder="全部分类"
          clearable
          @change="handleFilterChange"
          style="width: 150px"
        >
          <el-option
            v-for="cat in categories"
            :key="cat.id"
            :label="cat.name"
            :value="cat.id"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="优先级">
        <el-select
          v-model="localFilters.priority"
          placeholder="全部优先级"
          clearable
          @change="handleFilterChange"
          style="width: 120px"
        >
          <el-option label="高" value="HIGH" />
          <el-option label="中" value="MEDIUM" />
          <el-option label="低" value="LOW" />
        </el-select>
      </el-form-item>

      <el-form-item label="状态">
        <el-select
          v-model="localFilters.completed"
          placeholder="全部状态"
          clearable
          @change="handleFilterChange"
          style="width: 120px"
        >
          <el-option label="未完成" :value="false" />
          <el-option label="已完成" :value="true" />
        </el-select>
      </el-form-item>

      <el-form-item label="排序">
        <el-select
          v-model="localFilters.sort"
          @change="handleFilterChange"
          style="width: 120px"
        >
          <el-option label="创建时间" value="createdAt" />
          <el-option label="截止日期" value="dueDate" />
          <el-option label="优先级" value="priority" />
        </el-select>
      </el-form-item>

      <el-form-item>
        <el-button-group>
          <el-button
            :type="localFilters.order === 'asc' ? 'primary' : ''"
            @click="handleOrderChange('asc')"
          >
            <el-icon><SortUp /></el-icon>
          </el-button>
          <el-button
            :type="localFilters.order === 'desc' ? 'primary' : ''"
            @click="handleOrderChange('desc')"
          >
            <el-icon><SortDown /></el-icon>
          </el-button>
        </el-button-group>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script setup>
import { ref, watch } from 'vue'

const props = defineProps({
  filters: Object,
  categories: Array
})

const emit = defineEmits(['update:filters'])

const localFilters = ref({ ...props.filters })

watch(() => props.filters, (val) => {
  localFilters.value = { ...val }
}, { deep: true })

const handleFilterChange = () => {
  emit('update:filters', localFilters.value)
}

const handleOrderChange = (order) => {
  localFilters.value.order = order
  handleFilterChange()
}
</script>

<style scoped>
.filter-card {
  margin-bottom: 20px;
}
</style>
```

**步骤 3: 提交组件**

运行:
```bash
cd /e/logs/test/cc/.worktrees/todolist-implementation
git add frontend/src/components/PriorityBadge.vue frontend/src/components/TodoFilter.vue
git commit -m "feat: 创建待办事项辅助组件

添加优先级标签和筛选工具栏组件

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

预期: 提交成功

---

### 任务 18: 创建待办事项组件（第二部分）

**文件:**
- 创建: `frontend/src/components/TodoItem.vue`
- 创建: `frontend/src/components/TodoForm.vue`

**步骤 1: 创建待办事项卡片组件**

创建 `frontend/src/components/TodoItem.vue`:
```vue
<template>
  <el-card class="todo-item" :class="{ completed: todo.completed }">
    <div class="todo-content">
      <el-checkbox
        :model-value="todo.completed"
        @change="$emit('toggle', todo.id)"
        class="todo-checkbox"
      />

      <div class="todo-main">
        <div class="todo-header">
          <h3 class="todo-title">{{ todo.title }}</h3>
          <div class="todo-badges">
            <priority-badge :priority="todo.priority" />
            <el-tag v-if="todo.category" size="small" :color="todo.category.color">
              {{ todo.category.name }}
            </el-tag>
          </div>
        </div>

        <p v-if="todo.description" class="todo-description">
          {{ todo.description }}
        </p>

        <div class="todo-footer">
          <span v-if="todo.dueDate" class="due-date">
            <el-icon><Calendar /></el-icon>
            {{ todo.dueDate }}
          </span>
        </div>
      </div>

      <div class="todo-actions">
        <el-button
          size="small"
          :icon="Edit"
          @click="$emit('edit', todo)"
        />
        <el-button
          size="small"
          type="danger"
          :icon="Delete"
          @click="$emit('delete', todo)"
        />
      </div>
    </div>
  </el-card>
</template>

<script setup>
import { Edit, Delete } from '@element-plus/icons-vue'
import PriorityBadge from './PriorityBadge.vue'

defineProps({
  todo: Object
})

defineEmits(['toggle', 'edit', 'delete'])
</script>

<style scoped>
.todo-item {
  margin-bottom: 12px;
  transition: all 0.3s;
}

.todo-item.completed {
  opacity: 0.6;
}

.todo-item.completed .todo-title {
  text-decoration: line-through;
}

.todo-content {
  display: flex;
  gap: 12px;
  align-items: flex-start;
}

.todo-checkbox {
  margin-top: 4px;
}

.todo-main {
  flex: 1;
}

.todo-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.todo-title {
  margin: 0;
  font-size: 16px;
  font-weight: 500;
}

.todo-badges {
  display: flex;
  gap: 8px;
}

.todo-description {
  color: #666;
  margin: 8px 0;
  font-size: 14px;
}

.todo-footer {
  display: flex;
  gap: 12px;
  font-size: 13px;
  color: #999;
}

.due-date {
  display: flex;
  align-items: center;
  gap: 4px;
}

.todo-actions {
  display: flex;
  gap: 8px;
}
</style>
```

**步骤 2: 创建待办事项表单组件**

创建 `frontend/src/components/TodoForm.vue`:
```vue
<template>
  <el-dialog
    :model-value="visible"
    :title="isEdit ? '编辑待办事项' : '新建待办事项'"
    width="600px"
    @close="handleClose"
  >
    <el-form
      ref="formRef"
      :model="formData"
      :rules="rules"
      label-width="80px"
    >
      <el-form-item label="标题" prop="title">
        <el-input
          v-model="formData.title"
          placeholder="请输入标题"
          maxlength="200"
          show-word-limit
        />
      </el-form-item>

      <el-form-item label="描述" prop="description">
        <el-input
          v-model="formData.description"
          type="textarea"
          :rows="4"
          placeholder="请输入描述（可选）"
        />
      </el-form-item>

      <el-form-item label="分类" prop="categoryId">
        <el-select
          v-model="formData.categoryId"
          placeholder="请选择分类"
          clearable
          style="width: 100%"
        >
          <el-option
            v-for="cat in categories"
            :key="cat.id"
            :label="cat.name"
            :value="cat.id"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="优先级" prop="priority">
        <el-radio-group v-model="formData.priority">
          <el-radio label="HIGH">高</el-radio>
          <el-radio label="MEDIUM">中</el-radio>
          <el-radio label="LOW">低</el-radio>
        </el-radio-group>
      </el-form-item>

      <el-form-item label="截止日期" prop="dueDate">
        <el-date-picker
          v-model="formData.dueDate"
          type="date"
          placeholder="选择日期"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD"
          style="width: 100%"
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" @click="handleSubmit">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, watch } from 'vue'

const props = defineProps({
  visible: Boolean,
  todo: Object,
  isEdit: Boolean,
  categories: Array
})

const emit = defineEmits(['close', 'submit'])

const formRef = ref(null)
const formData = ref({
  title: '',
  description: '',
  categoryId: null,
  priority: 'MEDIUM',
  dueDate: null,
  completed: false
})

const rules = {
  title: [
    { required: true, message: '请输入标题', trigger: 'blur' },
    { max: 200, message: '标题最多200个字符', trigger: 'blur' }
  ]
}

watch(() => props.visible, (val) => {
  if (val && props.todo) {
    formData.value = {
      title: props.todo.title,
      description: props.todo.description,
      categoryId: props.todo.categoryId,
      priority: props.todo.priority,
      dueDate: props.todo.dueDate,
      completed: props.todo.completed
    }
  } else if (val) {
    formData.value = {
      title: '',
      description: '',
      categoryId: null,
      priority: 'MEDIUM',
      dueDate: null,
      completed: false
    }
  }
})

const handleClose = () => {
  formRef.value?.resetFields()
  emit('close')
}

const handleSubmit = async () => {
  await formRef.value?.validate()
  emit('submit', formData.value)
  handleClose()
}
</script>
```

**步骤 3: 提交组件**

运行:
```bash
cd /e/logs/test/cc/.worktrees/todolist-implementation
git add frontend/src/components/TodoItem.vue frontend/src/components/TodoForm.vue
git commit -m "feat: 创建待办事项卡片和表单组件

实现待办事项的显示和编辑 UI

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

预期: 提交成功

---

### 任务 19: 创建待办事项主页面

**文件:**
- 创建: `frontend/src/views/HomeView.vue`

**步骤 1: 创建主页面组件**

创建 `frontend/src/views/HomeView.vue`:
```vue
<template>
  <div class="home-view">
    <todo-filter
      :filters="todoStore.filters"
      :categories="categoryStore.categories"
      @update:filters="todoStore.setFilters"
    />

    <el-card>
      <template #header>
        <div class="card-header">
          <span>待办事项列表</span>
          <el-button type="primary" @click="handleCreate">
            <el-icon><Plus /></el-icon>
            新建待办事项
          </el-button>
        </div>
      </template>

      <div v-loading="todoStore.loading">
        <el-empty
          v-if="todoStore.todos.length === 0"
          description="暂无待办事项"
        />

        <div v-else class="todo-list">
          <todo-item
            v-for="todo in todoStore.todos"
            :key="todo.id"
            :todo="todo"
            @toggle="handleToggle"
            @edit="handleEdit"
            @delete="handleDelete"
          />
        </div>
      </div>
    </el-card>

    <todo-form
      :visible="dialogVisible"
      :todo="currentTodo"
      :is-edit="isEdit"
      :categories="categoryStore.categories"
      @close="dialogVisible = false"
      @submit="handleSubmit"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { useTodoStore } from '../stores/todo'
import { useCategoryStore } from '../stores/category'
import TodoFilter from '../components/TodoFilter.vue'
import TodoItem from '../components/TodoItem.vue'
import TodoForm from '../components/TodoForm.vue'

const todoStore = useTodoStore()
const categoryStore = useCategoryStore()
const dialogVisible = ref(false)
const currentTodo = ref(null)
const isEdit = ref(false)

onMounted(() => {
  categoryStore.fetchCategories()
  todoStore.fetchTodos()
})

const handleCreate = () => {
  currentTodo.value = null
  isEdit.value = false
  dialogVisible.value = true
}

const handleEdit = (todo) => {
  currentTodo.value = todo
  isEdit.value = true
  dialogVisible.value = true
}

const handleToggle = async (id) => {
  try {
    await todoStore.toggleTodo(id)
  } catch (error) {
    console.error(error)
  }
}

const handleDelete = async (todo) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除待办事项"${todo.title}"吗？`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    await todoStore.deleteTodo(todo.id)
    ElMessage.success('删除成功')
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const handleSubmit = async (data) => {
  try {
    if (isEdit.value) {
      await todoStore.updateTodo(currentTodo.value.id, data)
      ElMessage.success('更新成功')
    } else {
      await todoStore.createTodo(data)
      ElMessage.success('创建成功')
    }
  } catch (error) {
    console.error(error)
  }
}
</script>

<style scoped>
.home-view {
  max-width: 1200px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.todo-list {
  display: flex;
  flex-direction: column;
}
</style>
```

**步骤 2: 提交主页面**

运行:
```bash
cd /e/logs/test/cc/.worktrees/todolist-implementation
git add frontend/src/views/HomeView.vue
git commit -m "feat: 创建待办事项主页面

集成所有待办事项相关组件，实现完整的 CRUD 功能

Co-Authored-By: Claude Opus 4.6 <noreply@anthropic.com>"
```

预期: 提交成功

---

## 总结

实施计划已完成！包含以下主要阶段：

**后端（任务 1-11）:**
- Spring Boot 项目初始化
- 数据库设计和初始化
- 实体类和 DTO
- 分类管理功能（Mapper、Service、Controller）
- 待办事项管理功能（Mapper、Service、Controller）
- 全局异常处理

**前端（任务 12-19）:**
- Vue 项目初始化
- 基础设施配置（Axios、Router、Pinia）
- 布局组件
- 分类管理页面
- 待办事项相关组件
- 待办事项主页面

所有任务都遵循 TDD 原则的精神，虽然没有编写自动化测试，但每个步骤都包含了验证步骤。每个任务完成后都有独立的 git 提交，确保代码的可追溯性。
