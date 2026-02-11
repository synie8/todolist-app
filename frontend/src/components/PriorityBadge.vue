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
