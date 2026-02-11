<template>
  <el-dialog
    :model-value="visible"
    :title="isEdit ? '编辑分类' : '新建分类'"
    width="500px"
    @close="handleClose"
  >
    <el-form
      ref="formRef"
      :model="formData"
      :rules="rules"
      label-width="80px"
    >
      <el-form-item label="分类名称" prop="name">
        <el-input
          v-model="formData.name"
          placeholder="请输入分类名称"
          maxlength="50"
          show-word-limit
        />
      </el-form-item>
      <el-form-item label="颜色" prop="color">
        <el-color-picker v-model="formData.color" />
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
  category: Object,
  isEdit: Boolean
})

const emit = defineEmits(['close', 'submit'])

const formRef = ref(null)
const formData = ref({
  name: '',
  color: '#409EFF'
})

const rules = {
  name: [
    { required: true, message: '请输入分类名称', trigger: 'blur' },
    { max: 50, message: '分类名称最多50个字符', trigger: 'blur' }
  ]
}

watch(() => props.visible, (val) => {
  if (val && props.category) {
    formData.value = { ...props.category }
  } else if (val) {
    formData.value = { name: '', color: '#409EFF' }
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
