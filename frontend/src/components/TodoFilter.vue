<template>
  <el-card class="filter-card">
    <el-form :inline="true">
      <el-form-item label="搜索">
        <el-input
          v-model="localFilters.search"
          placeholder="搜索标题"
          clearable
          @input="handleFilterChange"
          style="width: 200px"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
      </el-form-item>

      <el-form-item label="分类">
        <el-select
          v-model="localFilters.category"
          placeholder="全部分类"
          clearable
          @change="handleFilterChange"
          style="width: 150px"
        >
          <el-option
            v-for="cat in categories"
            :key="cat.id"
            :label="cat.name"
            :value="cat.id"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="优先级">
        <el-select
          v-model="localFilters.priority"
          placeholder="全部优先级"
          clearable
          @change="handleFilterChange"
          style="width: 120px"
        >
          <el-option label="高" value="HIGH" />
          <el-option label="中" value="MEDIUM" />
          <el-option label="低" value="LOW" />
        </el-select>
      </el-form-item>

      <el-form-item label="状态">
        <el-select
          v-model="localFilters.completed"
          placeholder="全部状态"
          clearable
          @change="handleFilterChange"
          style="width: 120px"
        >
          <el-option label="未完成" :value="false" />
          <el-option label="已完成" :value="true" />
        </el-select>
      </el-form-item>

      <el-form-item label="排序">
        <el-select
          v-model="localFilters.sort"
          @change="handleFilterChange"
          style="width: 120px"
        >
          <el-option label="创建时间" value="createdAt" />
          <el-option label="截止日期" value="dueDate" />
          <el-option label="优先级" value="priority" />
        </el-select>
      </el-form-item>

      <el-form-item>
        <el-button-group>
          <el-button
            :type="localFilters.order === 'asc' ? 'primary' : ''"
            @click="handleOrderChange('asc')"
          >
            <el-icon><SortUp /></el-icon>
          </el-button>
          <el-button
            :type="localFilters.order === 'desc' ? 'primary' : ''"
            @click="handleOrderChange('desc')"
          >
            <el-icon><SortDown /></el-icon>
          </el-button>
        </el-button-group>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script setup>
import { ref, watch } from 'vue'

const props = defineProps({
  filters: Object,
  categories: Array
})

const emit = defineEmits(['update:filters'])

const localFilters = ref({ ...props.filters })

watch(() => props.filters, (val) => {
  localFilters.value = { ...val }
}, { deep: true })

const handleFilterChange = () => {
  emit('update:filters', localFilters.value)
}

const handleOrderChange = (order) => {
  localFilters.value.order = order
  handleFilterChange()
}
</script>

<style scoped>
.filter-card {
  margin-bottom: 20px;
}
</style>
