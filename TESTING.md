# 测试文档

本文档描述了Todolist应用的测试用例和如何运行它们。

## 测试覆盖

### 后端测试 (Java/Spring Boot)

#### 1. Service层单元测试
- **TodoServiceTest.java** - 待办事项服务层测试
  - ✅ 获取所有待办事项
  - ✅ 按条件过滤待办事项
  - ✅ 根据ID获取待办事项
  - ✅ 创建待办事项（包含默认值设置）
  - ✅ 更新待办事项
  - ✅ 删除待办事项
  - ✅ 切换完成状态
  - ✅ 资源不存在异常处理

- **CategoryServiceTest.java** - 分类服务层测试
  - ✅ 获取所有分类
  - ✅ 根据ID获取分类
  - ✅ 创建分类
  - ✅ 更新分类（包含重名检测）
  - ✅ 删除分类
  - ✅ 重复名称异常处理
  - ✅ 资源不存在异常处理

#### 2. Controller层单元测试
- **TodoControllerTest.java** - 待办事项控制器测试
  - ✅ GET /api/todos - 获取所有待办事项
  - ✅ GET /api/todos?filters - 按条件过滤
  - ✅ GET /api/todos/{id} - 获取单个待办事项
  - ✅ POST /api/todos - 创建待办事项
  - ✅ PUT /api/todos/{id} - 更新待办事项
  - ✅ PATCH /api/todos/{id}/toggle - 切换完成状态
  - ✅ DELETE /api/todos/{id} - 删除待办事项
  - ✅ 数据验证和错误处理

- **CategoryControllerTest.java** - 分类控制器测试
  - ✅ GET /api/categories - 获取所有分类
  - ✅ GET /api/categories/{id} - 获取单个分类
  - ✅ POST /api/categories - 创建分类
  - ✅ PUT /api/categories/{id} - 更新分类
  - ✅ DELETE /api/categories/{id} - 删除分类
  - ✅ 数据验证和错误处理

#### 3. 集成测试
- **TodoIntegrationTest.java** - 端到端集成测试
  - ✅ 完整的待办事项生命周期测试
  - ✅ 多条件过滤功能测试
  - ✅ 无分类待办事项创建测试
  - ✅ 边界情况和错误处理测试

### 前端测试 (Vue 3/Vitest)

#### 1. 组件测试
- **PriorityBadge.spec.js** - 优先级徽章组件测试
  - ✅ 高优先级渲染
  - ✅ 中优先级渲染
  - ✅ 低优先级渲染
  - ✅ 未知优先级处理
  - ✅ 缺失属性处理

- **TodoItem.spec.js** - 待办事项卡片组件测试
  - ✅ 待办信息正确渲染
  - ✅ 完成状态样式应用
  - ✅ 复选框切换事件
  - ✅ 编辑按钮点击事件
  - ✅ 删除按钮点击事件
  - ✅ 条件渲染（描述、截止日期、分类）
  - ✅ 子组件集成

#### 2. Store测试
- **todo.spec.js** - Todo状态管理测试
  - ✅ 初始状态验证
  - ✅ fetchTodos - 获取待办列表
  - ✅ createTodo - 创建待办事项
  - ✅ updateTodo - 更新待办事项
  - ✅ toggleTodo - 切换完成状态
  - ✅ deleteTodo - 删除待办事项
  - ✅ setFilters - 设置过滤条件
  - ✅ filteredTodos getter测试
  - ✅ 错误处理和加载状态

## 运行测试

### 后端测试

#### 前提条件
1. 安装Java 8或更高版本
2. 安装Maven

#### 运行所有测试
```bash
cd .worktrees/todolist-implementation/backend
mvn test
```

#### 运行特定测试类
```bash
# Service层测试
mvn test -Dtest=TodoServiceTest
mvn test -Dtest=CategoryServiceTest

# Controller层测试
mvn test -Dtest=TodoControllerTest
mvn test -Dtest=CategoryControllerTest

# 集成测试
mvn test -Dtest=TodoIntegrationTest
```

#### 生成测试报告
```bash
mvn test
# 报告位置: target/surefire-reports/
```

### 前端测试

#### 前提条件
1. 安装Node.js 16或更高版本
2. 安装依赖

```bash
cd .worktrees/todolist-implementation/frontend
npm install
```

#### 运行所有测试
```bash
npm test
```

#### 运行测试并显示UI界面
```bash
npm run test:ui
```

#### 生成测试覆盖率报告
```bash
npm run coverage
# 报告位置: coverage/index.html
```

#### 运行特定测试文件
```bash
# 组件测试
npm test PriorityBadge
npm test TodoItem

# Store测试
npm test todo.spec
```

#### 监听模式（开发时使用）
```bash
npm test -- --watch
```

## 测试配置

### 后端测试配置

#### 测试数据库
- 使用H2内存数据库进行测试
- 配置文件: `src/test/resources/application-test.properties`
- 数据库模式: `src/test/resources/schema.sql`

#### 依赖
- Spring Boot Test
- JUnit 5
- Mockito
- H2 Database

### 前端测试配置

#### 测试环境
- 测试框架: Vitest
- 组件测试工具: Vue Test Utils
- DOM环境: happy-dom

#### 配置文件
- `vitest.config.js` - Vitest配置
- Mock配置: 各测试文件中的vi.mock()

## 持续集成

建议在CI/CD流程中集成测试：

```yaml
# GitHub Actions 示例
- name: Backend Tests
  run: |
    cd backend
    mvn test

- name: Frontend Tests
  run: |
    cd frontend
    npm install
    npm test
```

## 测试最佳实践

1. **编写测试时**
   - 遵循AAA模式（Arrange, Act, Assert）
   - 每个测试用例只测试一个功能点
   - 使用描述性的测试名称

2. **运行测试前**
   - 确保所有依赖已安装
   - 检查数据库连接配置

3. **持续测试**
   - 提交代码前运行所有测试
   - 新增功能时同步编写测试
   - 定期更新测试用例

## 问题排查

### 后端测试问题

1. **数据库连接失败**
   - 检查H2依赖是否正确添加到pom.xml
   - 确认schema.sql文件存在

2. **测试无法运行**
   - 运行 `mvn clean install` 重新构建
   - 检查Java版本是否正确

### 前端测试问题

1. **依赖安装失败**
   - 清除缓存: `npm cache clean --force`
   - 删除node_modules和package-lock.json后重新安装

2. **测试运行失败**
   - 检查Node.js版本
   - 确认vitest.config.js配置正确
   - 查看具体错误信息

## 测试统计

### 后端
- Service层单元测试: 24个测试用例
- Controller层单元测试: 20个测试用例
- 集成测试: 5个测试场景

### 前端
- 组件测试: 18个测试用例
- Store测试: 14个测试用例

**总计: 81个测试用例**

## 更新历史

- 2024-02-11: 初始测试套件完成
  - 后端单元测试、集成测试
  - 前端组件测试、Store测试
