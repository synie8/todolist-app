-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS todolist
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE todolist;

-- 分类表
CREATE TABLE IF NOT EXISTS categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '分类ID，主键自增',
    name VARCHAR(50) NOT NULL COMMENT '分类名称，唯一不能为空',
    color VARCHAR(20) DEFAULT NULL COMMENT '分类颜色代码，如 #409EFF',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='待办事项分类表';

-- 待办事项表
CREATE TABLE IF NOT EXISTS todos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '待办事项ID，主键自增',
    title VARCHAR(200) NOT NULL COMMENT '待办事项标题，不能为空',
    description TEXT DEFAULT NULL COMMENT '待办事项详细描述',
    completed BOOLEAN DEFAULT FALSE COMMENT '是否已完成，默认false',
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM' COMMENT '优先级：HIGH-高，MEDIUM-中，LOW-低',
    due_date DATE DEFAULT NULL COMMENT '截止日期',
    category_id BIGINT DEFAULT NULL COMMENT '关联的分类ID，外键',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_category_id (category_id),
    INDEX idx_completed (completed),
    INDEX idx_due_date (due_date),
    CONSTRAINT fk_category FOREIGN KEY (category_id)
        REFERENCES categories(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='待办事项表';

-- 插入测试数据
INSERT INTO categories (name, color) VALUES
('工作', '#409EFF'),
('生活', '#67C23A'),
('学习', '#E6A23C');

INSERT INTO todos (title, description, completed, priority, due_date, category_id) VALUES
('完成项目需求文档', '整理需求并编写文档', FALSE, 'HIGH', '2026-02-15', 1),
('购买日用品', '牙膏、洗发水、纸巾', FALSE, 'MEDIUM', '2026-02-12', 2),
('学习 Spring Boot', '阅读官方文档', FALSE, 'MEDIUM', '2026-02-20', 3);