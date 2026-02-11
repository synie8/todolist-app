<template>
  <el-dialog
    :model-value="visible"
    :title="isEdit ? '编辑待办事项' : '新建待办事项'"
    width="600px"
    @close="handleClose"
  >
    <el-form
      ref="formRef"
      :model="formData"
      :rules="rules"
      label-width="80px"
    >
      <el-form-item label="标题" prop="title">
        <el-input
          v-model="formData.title"
          placeholder="请输入标题"
          maxlength="200"
          show-word-limit
        />
      </el-form-item>

      <el-form-item label="描述" prop="description">
        <el-input
          v-model="formData.description"
          type="textarea"
          :rows="4"
          placeholder="请输入描述（可选）"
        />
      </el-form-item>

      <el-form-item label="分类" prop="categoryId">
        <el-select
          v-model="formData.categoryId"
          placeholder="请选择分类"
          clearable
          style="width: 100%"
        >
          <el-option
            v-for="cat in categories"
            :key="cat.id"
            :label="cat.name"
            :value="cat.id"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="优先级" prop="priority">
        <el-radio-group v-model="formData.priority">
          <el-radio label="HIGH">高</el-radio>
          <el-radio label="MEDIUM">中</el-radio>
          <el-radio label="LOW">低</el-radio>
        </el-radio-group>
      </el-form-item>

      <el-form-item label="截止日期" prop="dueDate">
        <el-date-picker
          v-model="formData.dueDate"
          type="date"
          placeholder="选择日期"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD"
          style="width: 100%"
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" @click="handleSubmit">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, watch } from 'vue'

const props = defineProps({
  visible: Boolean,
  todo: Object,
  isEdit: Boolean,
  categories: Array
})

const emit = defineEmits(['close', 'submit'])

const formRef = ref(null)
const formData = ref({
  title: '',
  description: '',
  categoryId: null,
  priority: 'MEDIUM',
  dueDate: null,
  completed: false
})

const rules = {
  title: [
    { required: true, message: '请输入标题', trigger: 'blur' },
    { max: 200, message: '标题最多200个字符', trigger: 'blur' }
  ]
}

watch(() => props.visible, (val) => {
  if (val && props.todo) {
    formData.value = {
      title: props.todo.title,
      description: props.todo.description,
      categoryId: props.todo.categoryId,
      priority: props.todo.priority,
      dueDate: props.todo.dueDate,
      completed: props.todo.completed
    }
  } else if (val) {
    formData.value = {
      title: '',
      description: '',
      categoryId: null,
      priority: 'MEDIUM',
      dueDate: null,
      completed: false
    }
  }
})

const handleClose = () => {
  formRef.value?.resetFields()
  emit('close')
}

const handleSubmit = async () => {
  await formRef.value?.validate()
  emit('submit', formData.value)
  handleClose()
}
</script>
