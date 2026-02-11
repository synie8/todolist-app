# Todolist Backend

## 数据库设置

### 创建数据库

使用 MySQL 客户端或命令行运行：

```bash
mysql -u root -p < src/main/resources/schema.sql
```

或者手动创建：

```sql
CREATE DATABASE todolist CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

然后运行 schema.sql 中的表创建脚本。

### 配置数据库连接

修改 `src/main/resources/application.yml` 中的数据库连接信息：

```yaml
spring:
  datasource:
    username: your_username
    password: your_password
```

## 运行应用

```bash
mvn spring-boot:run
```

应用将在 http://localhost:8080 启动。