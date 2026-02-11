# Todolist Web 应用设计文档

**创建日期**: 2026-02-11
**项目类型**: 全栈 Web 应用

## 一、整体架构设计

### 技术栈
- **前端**: Vue 3 + Vite + Vue Router + Pinia + Axios + Element Plus
- **后端**: Spring Boot 3.x + MyBatis + Spring Web
- **数据库**: MySQL 8.x
- **API 风格**: RESTful

### 项目结构
```
todolist-app/
├── frontend/          # Vue 前端项目
│   ├── src/
│   ├── public/
│   └── package.json
├── backend/           # Spring Boot 后端项目
│   ├── src/main/java/
│   ├── src/main/resources/
│   └── pom.xml
└── docs/             # 文档目录
```

### 开发环境端口
- 前端开发服务器: http://localhost:5173
- 后端 API 服务器: http://localhost:8080
- MySQL 数据库: localhost:3306

### 前后端交互
前端通过 Axios 调用后端 REST API，后端返回 JSON 格式数据。开发时前端配置代理解决跨域问题，生产环境使用 Nginx 反向代理。

## 二、数据库设计

### 分类表 (categories)
| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键，自增 |
| name | VARCHAR(50) | 分类名称，不能为空，唯一 |
| color | VARCHAR(20) | 分类颜色标识，可选 |
| created_at | DATETIME | 创建时间 |
| updated_at | DATETIME | 更新时间 |

### 待办事项表 (todos)
| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键，自增 |
| title | VARCHAR(200) | 标题，不能为空 |
| description | TEXT | 详细描述，可选 |
| completed | BOOLEAN | 是否完成，默认 false |
| priority | VARCHAR(20) | 优先级: HIGH/MEDIUM/LOW |
| due_date | DATE | 截止日期，可选 |
| category_id | BIGINT | 外键关联 categories.id，可选 |
| created_at | DATETIME | 创建时间 |
| updated_at | DATETIME | 更新时间 |

### 关系说明
- 一个分类可以包含多个待办事项（一对多）
- 待办事项可以没有分类（category_id 为 null）
- 删除分类时，该分类下的待办事项的 category_id 设置为 null（不删除待办事项）

### 索引设计
- categories 表: name 字段唯一索引
- todos 表: category_id 字段索引、completed 字段索引、due_date 字段索引

## 三、后端 API 设计

### 分类管理 API (/api/categories)
```
GET    /api/categories           # 获取所有分类列表
GET    /api/categories/{id}      # 获取单个分类详情
POST   /api/categories           # 创建新分类
PUT    /api/categories/{id}      # 更新分类信息
DELETE /api/categories/{id}      # 删除分类
```

### 待办事项管理 API (/api/todos)
```
GET    /api/todos                # 获取所有待办事项（支持筛选和排序）
GET    /api/todos/{id}           # 获取单个待办事项详情
POST   /api/todos                # 创建新待办事项
PUT    /api/todos/{id}           # 更新待办事项
PATCH  /api/todos/{id}/toggle    # 切换完成状态
DELETE /api/todos/{id}           # 删除待办事项
```

### 查询参数 (GET /api/todos)
- `category` - 按分类筛选
- `completed` - 按完成状态筛选 (true/false)
- `priority` - 按优先级筛选 (HIGH/MEDIUM/LOW)
- `search` - 按标题搜索
- `sort` - 排序字段 (dueDate/priority/createdAt)
- `order` - 排序方向 (asc/desc)

### 统一响应格式
```json
{
  "success": true,
  "data": {...},
  "message": "操作成功"
}
```

## 四、后端技术实现

### 项目结构
```
backend/
├── src/main/java/com/example/todolist/
│   ├── controller/       # 控制器层
│   ├── service/          # 业务逻辑层
│   ├── mapper/           # MyBatis Mapper 接口
│   ├── entity/           # 实体类（POJO）
│   ├── dto/              # 数据传输对象
│   └── TodolistApplication.java
├── src/main/resources/
│   ├── mapper/           # MyBatis XML 映射文件
│   │   ├── CategoryMapper.xml
│   │   └── TodoMapper.xml
│   ├── application.yml   # 配置文件
│   └── schema.sql        # 数据库初始化脚本
└── pom.xml
```

### MyBatis 配置要点
- 使用 MyBatis-Spring-Boot-Starter
- XML 方式编写 SQL 映射（更灵活）
- 支持动态 SQL（用于复杂的筛选和搜索）
- 配置驼峰命名自动映射（created_at → createdAt）

## 五、前端组件设计

### 页面路由结构
```
/                    # 主页面（待办事项列表）
/categories          # 分类管理页面
```

### 核心组件划分

#### 布局组件
- `AppHeader.vue` - 顶部导航栏（应用标题、导航链接）
- `AppLayout.vue` - 主布局容器

#### 待办事项相关组件
- `TodoList.vue` - 待办事项列表容器
- `TodoItem.vue` - 单个待办事项卡片
- `TodoForm.vue` - 添加/编辑待办事项表单（弹窗）
- `TodoFilter.vue` - 筛选和搜索工具栏

#### 分类管理组件
- `CategoryList.vue` - 分类列表
- `CategoryForm.vue` - 添加/编辑分类表单

#### 通用组件
- `PriorityBadge.vue` - 优先级标签显示
- `ConfirmDialog.vue` - 确认删除对话框

### 状态管理 (Pinia)
- `useTodoStore` - 管理待办事项数据和操作
- `useCategoryStore` - 管理分类数据和操作

### UI 库
使用 Element Plus 提供现成的表单、按钮、对话框等组件，加速开发。

## 六、核心功能流程

### 待办事项主页面交互流程

#### 1. 页面加载
- 加载所有分类列表（用于筛选器）
- 加载待办事项列表（默认显示所有未完成的）
- 显示筛选工具栏：分类下拉框、优先级选择、完成状态切换、搜索框

#### 2. 添加待办事项
- 点击"添加"按钮 → 弹出表单对话框
- 填写：标题（必填）、描述、选择分类、优先级、截止日期
- 提交后关闭对话框，列表自动刷新

#### 3. 编辑待办事项
- 点击待办事项卡片的编辑图标 → 弹出预填充的表单
- 修改信息后提交，列表更新

#### 4. 快速操作
- 点击复选框 → 切换完成/未完成状态
- 点击删除图标 → 弹出确认对话框 → 确认后删除

#### 5. 筛选和搜索
- 选择分类 → 只显示该分类的待办事项
- 选择优先级 → 只显示该优先级的待办事项
- 输入搜索关键词 → 实时搜索标题匹配的项目
- 可组合多个筛选条件

#### 6. 排序
- 支持按截止日期、优先级、创建时间排序
- 点击排序按钮切换升序/降序

## 七、错误处理和用户体验

### 后端错误处理

#### 全局异常处理器
- 捕获所有异常并返回统一格式
- 资源不存在 → 404 错误
- 数据验证失败 → 400 错误（返回具体验证信息）
- 数据库约束冲突（如分类名重复）→ 409 错误
- 服务器内部错误 → 500 错误

#### 数据验证
- 待办事项标题不能为空，最大 200 字符
- 分类名称不能为空，最大 50 字符，唯一
- 优先级只能是 HIGH/MEDIUM/LOW
- 截止日期格式验证

### 前端错误处理

#### 请求拦截器
- 显示加载状态（Loading）
- 请求失败时显示友好的错误提示消息
- 网络错误 → "网络连接失败，请检查网络"
- 服务器错误 → "服务器错误，请稍后重试"

#### 用户体验优化
- 操作成功时显示成功提示（Toast）
- 删除操作前弹出确认对话框
- 表单验证实时提示
- 数据加载时显示骨架屏或加载动画
- 空状态提示（如：暂无待办事项时显示友好的空状态图）

#### 数据持久化
- 所有操作立即保存到后端数据库
- 前端使用 Pinia 缓存数据，减少重复请求

## 八、部署方案

### 开发环境配置

#### 前端开发
- 使用 Vite 开发服务器（热重载）
- 配置代理转发 `/api` 请求到后端 `http://localhost:8080`
- 环境变量配置 API 地址

#### 后端开发
- 本地运行 MySQL 数据库
- Spring Boot 开发配置：端口 8080，启用 CORS
- 使用 application-dev.yml 配置开发环境参数

### 生产环境部署（传统服务器）

#### 前端
- `npm run build` 打包
- 部署到 Nginx 静态文件服务

#### 后端
- `mvn package` 打包成 JAR
- 使用 `java -jar` 运行

#### Nginx 配置
- 静态文件服务（前端）
- `/api` 反向代理到后端

#### 数据库
- MySQL 独立部署
- 使用 schema.sql 初始化数据库结构

#### 环境变量配置
- 数据库连接信息
- API 基础路径
- CORS 允许的前端域名

## 九、开发流程

### 第一阶段：后端开发
1. 创建 Spring Boot 项目，添加 MyBatis 依赖
2. 配置 MyBatis 和 MySQL 连接
3. 创建实体类（Category、Todo）
4. 创建 Mapper 接口和 XML 映射文件
5. 创建 Service 层业务逻辑
6. 创建 Controller 层 REST API
7. 配置全局异常处理和 CORS
8. 使用 Postman 测试所有 API 接口

### 第二阶段：前端开发
1. 创建 Vue 3 + Vite 项目
2. 安装依赖（Vue Router、Pinia、Axios、Element Plus）
3. 配置路由和状态管理
4. 开发分类管理功能
5. 开发待办事项 CRUD 功能
6. 实现筛选、搜索、排序功能
7. 优化 UI 和用户体验

### 第三阶段：集成测试和部署
1. 前后端联调测试
2. 修复 bug 和优化性能
3. 准备生产环境配置
4. 部署到服务器
5. 验证生产环境功能

### 测试要点
- 后端单元测试（Service 层）
- API 集成测试
- 前端组件测试（可选）
- 手动端到端测试

## 十、技术亮点

- Vue 3 组合式 API + 现代化构建工具 Vite
- Spring Boot 3.x + MyBatis 灵活的数据访问层
- RESTful API 设计规范
- MySQL 关系型数据库
- 前后端分离架构
- 完整的 CRUD 功能
- 分类管理、优先级、截止日期
- 筛选、搜索、排序功能
- 统一的错误处理
- 良好的用户体验设计
