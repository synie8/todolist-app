<template>
  <div class="category-view">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>分类管理</span>
          <el-button type="primary" @click="handleCreate">
            <el-icon><Plus /></el-icon>
            新建分类
          </el-button>
        </div>
      </template>

      <el-table
        v-loading="categoryStore.loading"
        :data="categoryStore.categories"
        style="width: 100%"
      >
        <el-table-column prop="name" label="分类名称" />
        <el-table-column label="颜色" width="100">
          <template #default="{ row }">
            <div class="color-display" :style="{ background: row.color }"></div>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button
              size="small"
              type="danger"
              @click="handleDelete(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <category-form
      :visible="dialogVisible"
      :category="currentCategory"
      :is-edit="isEdit"
      @close="dialogVisible = false"
      @submit="handleSubmit"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { useCategoryStore } from '../stores/category'
import CategoryForm from '../components/CategoryForm.vue'

const categoryStore = useCategoryStore()
const dialogVisible = ref(false)
const currentCategory = ref(null)
const isEdit = ref(false)

onMounted(() => {
  categoryStore.fetchCategories()
})

const handleCreate = () => {
  currentCategory.value = null
  isEdit.value = false
  dialogVisible.value = true
}

const handleEdit = (category) => {
  currentCategory.value = category
  isEdit.value = true
  dialogVisible.value = true
}

const handleDelete = async (category) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除分类"${category.name}"吗？该分类下的待办事项将不再关联此分类。`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    await categoryStore.deleteCategory(category.id)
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
      await categoryStore.updateCategory(currentCategory.value.id, data)
      ElMessage.success('更新成功')
    } else {
      await categoryStore.createCategory(data)
      ElMessage.success('创建成功')
    }
  } catch (error) {
    console.error(error)
  }
}
</script>

<style scoped>
.category-view {
  max-width: 1200px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.color-display {
  width: 40px;
  height: 24px;
  border-radius: 4px;
  border: 1px solid #ddd;
}
</style>
