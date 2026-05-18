<template>
  <Dialog v-model="dialogVisible" :title="dialogTitle" width="720">
    <el-form
      ref="formRef"
      v-loading="formLoading"
      :model="formData"
      :rules="formRules"
      label-width="90px"
    >
      <el-form-item label="项目名称" prop="name">
        <el-input v-model="formData.name" placeholder="请输入项目名称" :disabled="lockedFields" />
      </el-form-item>
      <el-form-item label="项目编号" prop="code">
        <el-input v-model="formData.code" placeholder="请输入项目编号" :disabled="lockedFields" />
      </el-form-item>
      <el-form-item label="负责人" prop="managerName">
        <el-input v-model="formData.managerName" placeholder="请选择项目负责人" :disabled="disabled" readonly>
          <template #append>
            <el-button :disabled="disabled" @click="openUserSelect">选择</el-button>
          </template>
        </el-input>
      </el-form-item>
      <el-form-item label="联系电话" prop="managerPhone">
        <el-input v-model="formData.managerPhone" placeholder="请输入联系电话" :disabled="disabled" />
      </el-form-item>
      <el-form-item label="项目状态" prop="projectStatus">
        <el-radio-group v-model="formData.projectStatus" :disabled="lockedFields">
          <el-radio :value="0">进行中</el-radio>
          <el-radio :value="1">已结束</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="开始时间" prop="startTime">
        <el-date-picker
          v-model="formData.startTime"
          type="datetime"
          value-format="x"
          placeholder="请选择开始时间"
          class="!w-1/1"
          :disabled="lockedFields"
        />
      </el-form-item>
      <el-form-item label="结束时间" prop="endTime">
        <el-date-picker
          v-model="formData.endTime"
          type="datetime"
          value-format="x"
          placeholder="请选择结束时间"
          class="!w-1/1"
          :disabled="lockedFields"
        />
      </el-form-item>
      <el-form-item label="备注" prop="remark">
        <el-input v-model="formData.remark" placeholder="请输入备注" type="textarea" :disabled="disabled" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button v-if="!disabled" :disabled="formLoading" type="primary" @click="submitForm">确 定</el-button>
      <el-button @click="dialogVisible = false">取 消</el-button>
    </template>
  </Dialog>
  <UserSelectForm ref="userSelectFormRef" @confirm="handleUserSelectConfirm" />
</template>
<script lang="ts" setup>
import { projectApi, type ProjectVO } from '@/api/wms/project'
import UserSelectForm from '@/components/UserSelectForm/index.vue'

defineOptions({ name: 'WmsProjectForm' })

const { t } = useI18n()
const message = useMessage()

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formLoading = ref(false)
const formType = ref('')
const originalProjectStatus = ref<number | undefined>(undefined)
const formData = ref<ProjectVO>({
  id: undefined,
  name: '',
  code: '',
  managerName: '',
  managerId: undefined,
  managerPhone: '',
  projectStatus: 0,
  startTime: undefined,
  endTime: undefined,
  remark: ''
})
const formRules = reactive({
  name: [{ required: true, message: '项目名称不能为空', trigger: 'blur' }],
  code: [{ required: true, message: '项目编号不能为空', trigger: 'blur' }],
  managerName: [{ required: true, message: '项目负责人不能为空', trigger: 'blur' }],
  managerPhone: [{ required: true, message: '联系电话不能为空', trigger: 'blur' }]
})
const formRef = ref()
const disabled = computed(() => formType.value === 'detail')
const lockedFields = computed(() => disabled.value || (formType.value === 'update' && originalProjectStatus.value === 1))
const userSelectFormRef = ref()

const open = async (type: string, id?: number) => {
  dialogVisible.value = true
  dialogTitle.value = t('action.' + type)
  formType.value = type
  resetForm()
  if (id) {
    formLoading.value = true
    try {
      const res = await projectApi.getProject(id)
      formData.value = res
      originalProjectStatus.value = res.projectStatus
    } finally {
      formLoading.value = false
    }
  } else {
    originalProjectStatus.value = undefined
  }
}
defineExpose({ open })

const openUserSelect = () => {
  userSelectFormRef.value.open(0)
}

const handleUserSelectConfirm = (_id: any, userList: any[]) => {
  const user = userList?.[0]
  if (!user) return
  formData.value.managerName = user.nickname
  formData.value.managerId = user.id
  formData.value.managerPhone = user.mobile
}

const emit = defineEmits(['success'])
const submitForm = async () => {
  const valid = await formRef.value.validate()
  if (!valid) return
  if (formData.value.startTime && formData.value.endTime) {
    if (new Date(formData.value.startTime).getTime() > new Date(formData.value.endTime).getTime()) {
      message.error('开始时间不能晚于结束时间')
      return
    }
  }
  formLoading.value = true
  try {
    const data = formData.value
    if (formType.value === 'create') {
      await projectApi.createProject(data)
      message.success(t('common.createSuccess'))
    } else {
      await projectApi.updateProject(data)
      message.success(t('common.updateSuccess'))
    }
    dialogVisible.value = false
    emit('success')
  } catch (error: any) {
    console.error('提交表单失败:', error)
    message.error(error?.message || error?.msg || '提交失败，请重试')
  } finally {
    formLoading.value = false
  }
}

const resetForm = () => {
  formData.value = {
    id: undefined,
    name: '',
    code: '',
    managerName: '',
    managerId: undefined,
    managerPhone: '',
    projectStatus: 0,
    startTime: undefined,
    endTime: undefined,
    remark: ''
  } as ProjectVO
  formRef.value?.resetFields()
}
</script>
