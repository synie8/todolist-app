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
