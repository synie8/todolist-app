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
