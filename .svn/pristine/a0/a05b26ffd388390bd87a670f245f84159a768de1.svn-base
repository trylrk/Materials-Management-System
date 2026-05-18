<template>
  <Dialog title="归还工具" v-model="dialogVisible" width="500px">
    <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px" v-loading="formLoading">
      <el-form-item label="工具名称">
        <el-input v-model="formData.toolName" disabled />
      </el-form-item>
      <el-form-item label="借用数量">
        <el-input v-model="formData.borrowNum" disabled />
      </el-form-item>
      <el-form-item label="归还数量">
        <el-input v-model="formData.borrowNum" disabled />
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model="formData.remark" placeholder="请输入备注" type="textarea" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取 消</el-button>
      <el-button type="primary" @click="submitForm" :disabled="formLoading">确 定</el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts">
import { ToolBorrowApi, ToolBorrow } from '@/api/wms/toolborrow'

defineOptions({ name: 'ToolReturnDialog' })

const { t } = useI18n()
const message = useMessage()

const dialogVisible = ref(false)
const formLoading = ref(false)
const formRef = ref()
const formData = ref({
  id: undefined as number | undefined,
  toolId: undefined as number | undefined,
  toolName: '',
  borrowNum: 0,
  returnNum: 1,
  remark: ''
})
const formRules = reactive({
  returnNum: [{ required: true, message: '归还数量不能为空', trigger: 'change' }]
})

const open = async (row: ToolBorrow) => {
  dialogVisible.value = true
  resetForm()
  formData.value.id = row.id
  formData.value.toolId = row.toolId
  formData.value.toolName = row.toolName || ''
  formData.value.borrowNum = row.borrowNum || 0
  formData.value.returnNum = row.borrowNum || 1
}
defineExpose({ open })

const resetForm = () => {
  formData.value = {
    id: undefined,
    toolId: undefined,
    toolName: '',
    borrowNum: 0,
    returnNum: 1,
    remark: ''
  }
  formRef.value?.resetFields()
}

const emit = defineEmits(['success'])
const submitForm = async () => {
  formLoading.value = true
  try {
    const now = new Date()
    const returnTime = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')} ${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}:${String(now.getSeconds()).padStart(2, '0')}`
    await ToolBorrowApi.updateToolBorrow({
      id: formData.value.id,
      toolId: formData.value.toolId,
      toolName: formData.value.toolName,
      borrowNum: formData.value.borrowNum,
      returned: 1,
      returnTime: returnTime,
      remark: formData.value.remark || undefined
    })
    message.success(t('common.updateSuccess'))
    dialogVisible.value = false
    emit('success')
  } finally {
    formLoading.value = false
  }
}
</script>
