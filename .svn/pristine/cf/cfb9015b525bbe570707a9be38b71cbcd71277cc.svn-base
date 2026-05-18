<template>
  <ContentWrap>
    <el-form
      ref="formRef"
      v-loading="formLoading"
      :model="formData"
      :rules="formRules"
      label-width="120px"
    >
      <el-form-item label="系统名称" prop="systemName">
        <el-input v-model="formData.systemName" placeholder="请输入系统名称" />
      </el-form-item>
      <el-form-item label="系统 Logo" prop="logoUrl">
        <UploadImg v-model="formData.logoUrl" />
      </el-form-item>
      <el-form-item label="登录页左侧图" prop="loginBoxImgUrl">
        <UploadImg v-model="formData.loginBoxImgUrl" />
      </el-form-item>
      <el-form-item label="登录页背景图" prop="loginBgImgUrl">
        <UploadImg v-model="formData.loginBgImgUrl" />
      </el-form-item>
      <el-form-item>
        <el-button :loading="formLoading" type="primary" @click="submitForm">保存</el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>
</template>

<script lang="ts" setup>
import * as SystemSettingsApi from '@/api/system/settings'
import { useAppStore } from '@/store/modules/app'

defineOptions({ name: 'SystemSettings' })

const message = useMessage()
const appStore = useAppStore()

const formLoading = ref(false)
const formRef = ref()
const formData = ref<SystemSettingsApi.SystemSettingsVO>({
  systemName: '',
  logoUrl: '',
  loginBoxImgUrl: '',
  loginBgImgUrl: ''
})
const formRules = reactive({})

const getConfig = async () => {
  formLoading.value = true
  try {
    const data = await SystemSettingsApi.getSystemSettings()
    formData.value = data
    appStore.setSystemSettings(data)
  } finally {
    formLoading.value = false
  }
}

const submitForm = async () => {
  if (formLoading.value) return
  if (!formRef) return
  const valid = await formRef.value.validate()
  if (!valid) return
  formLoading.value = true
  try {
    await SystemSettingsApi.updateSystemSettings(formData.value)
    message.success('保存成功')
    appStore.setSystemSettings(formData.value)
  } finally {
    formLoading.value = false
  }
}

onMounted(() => {
  getConfig()
})
</script>
