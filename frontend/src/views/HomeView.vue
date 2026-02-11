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
