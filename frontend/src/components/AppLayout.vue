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
