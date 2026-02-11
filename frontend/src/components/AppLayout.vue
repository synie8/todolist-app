<template>
  <el-container class="app-container">
    <el-aside width="200px" class="app-aside">
      <div class="logo">
        <h2>TodoList</h2>
      </div>
      <el-menu
        :default-active="activeIndex"
        class="sidebar-menu"
        router
        :default-openeds="['1']"
      >
        <el-sub-menu index="1">
          <template #title>
            <el-icon><Management /></el-icon>
            <span>待办事项管理</span>
          </template>
          <el-menu-item index="/">
            <el-icon><Document /></el-icon>
            <span>待办事项</span>
          </el-menu-item>
          <el-menu-item index="/categories">
            <el-icon><Folder /></el-icon>
            <span>分类管理</span>
          </el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="app-header">
        <h1 class="title">{{ pageTitle }}</h1>
      </el-header>
      <el-main class="app-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { Management, Document, Folder } from '@element-plus/icons-vue'

const route = useRoute()
const activeIndex = computed(() => route.path)
const pageTitle = computed(() => {
  return route.path === '/categories' ? '分类管理' : '待办事项'
})
</script>

<style scoped>
.app-container {
  height: 100vh;
}

.app-aside {
  background: #304156;
  color: #fff;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #1f2d3d;
}

.logo h2 {
  margin: 0;
  color: #fff;
  font-size: 20px;
}

.sidebar-menu {
  border-right: none;
  background: #304156;
}

.sidebar-menu :deep(.el-sub-menu__title) {
  color: #bfcbd9;
}

.sidebar-menu :deep(.el-sub-menu__title:hover) {
  background: #263445;
  color: #fff;
}

.sidebar-menu :deep(.el-menu-item) {
  color: #bfcbd9;
}

.sidebar-menu :deep(.el-menu-item:hover),
.sidebar-menu :deep(.el-menu-item.is-active) {
  background: #263445;
  color: #409eff;
}

.app-header {
  background: #fff;
  border-bottom: 1px solid #e6e6e6;
  display: flex;
  align-items: center;
  padding: 0 20px;
}

.title {
  margin: 0;
  font-size: 20px;
  color: #303133;
}

.app-main {
  background: #f5f5f5;
  padding: 20px;
}
</style>
