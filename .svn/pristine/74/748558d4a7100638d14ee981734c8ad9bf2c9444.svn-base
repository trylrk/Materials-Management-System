<template>
  <Dialog v-model="dialogVisible" title="材料导入" width="400">
    <el-upload
      ref="uploadRef"
      v-model:file-list="fileList"
      :auto-upload="false"
      :disabled="formLoading"
      :limit="1"
      :on-exceed="handleExceed"
      accept=".xlsx, .xls"
      action="none"
      drag
    >
      <Icon icon="ep:upload" />
      <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
      <template #tip>
        <div class="el-upload__tip text-center">
          <div class="el-upload__tip">
            <el-checkbox v-model="updateSupport" />
            是否更新已经存在的材料数据
          </div>
          <span>仅允许导入 xls、xlsx 格式文件。</span>
          <el-link
            :underline="false"
            style="font-size: 12px; vertical-align: baseline"
            type="primary"
            @click="importTemplate"
          >
            下载模板
          </el-link>
        </div>
      </template>
    </el-upload>
    <template #footer>
      <el-button :disabled="formLoading" type="primary" @click="submitForm">确 定</el-button>
      <el-button @click="dialogVisible = false">取 消</el-button>
    </template>
  </Dialog>
</template>

<script lang="ts" setup>
import type { UploadUserFile } from 'element-plus'
import download from '@/utils/download'
import { handleImportMaterial, importMaterialTemplate } from '@/api/wms/material'

defineOptions({ name: 'WmsMaterialImportForm' })

const message = useMessage()

const dialogVisible = ref(false)
const formLoading = ref(false)
const uploadRef = ref()
const fileList = ref<UploadUserFile[]>([])
const updateSupport = ref(false)

const open = async () => {
  dialogVisible.value = true
  await resetForm()
}
defineExpose({ open })

const emits = defineEmits(['success'])

const submitForm = async () => {
  if (fileList.value.length === 0) {
    message.error('请上传需要导入的 Excel 文件')
    return
  }

  formLoading.value = true
  try {
    const formData = new FormData()
    formData.append('updateSupport', String(updateSupport.value))
    formData.append('file', fileList.value[0].raw as Blob)
    const res = await handleImportMaterial(formData)
    submitFormSuccess(res)
  } catch {
    submitFormError()
  } finally {
    formLoading.value = false
  }
}

const submitFormSuccess = (response: any) => {
  if (response.code !== 0) {
    message.error(response.msg)
    return
  }
  const data = response.data || {}
  let text = '导入成功。'
  text += `新增 ${data.createMaterialNames?.length || 0} 条；`
  text += `更新 ${data.updateMaterialNames?.length || 0} 条；`
  text += `失败 ${Object.keys(data.failureMaterialNames || {}).length} 条。`
  if (Object.keys(data.failureMaterialNames || {}).length > 0) {
    const details = Object.entries(data.failureMaterialNames)
      .map(([name, reason]) => `<${name}: ${reason}>`)
      .join('')
    text += details
  }
  message.alert(text)
  dialogVisible.value = false
  emits('success')
}

const submitFormError = () => {
  message.error('导入失败，请检查文件内容后重试')
}

const resetForm = async () => {
  fileList.value = []
  updateSupport.value = false
  formLoading.value = false
  await nextTick()
  uploadRef.value?.clearFiles()
}

const handleExceed = () => {
  message.error('一次只能上传一个 Excel 文件')
}

const importTemplate = async () => {
  const res = await importMaterialTemplate()
  download.excel(res, '材料导入模板.xls')
}
</script>
