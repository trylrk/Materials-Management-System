<template>
  <Dialog :title="dialogTitle" v-model="dialogVisible" width="600px">
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="100px"
      v-loading="formLoading"
    >
      <template v-if="formType === 'create'">
        <el-form-item label="工具名称" prop="toolName">
          <el-input v-model="formData.toolName" placeholder="请输入工具名称" class="spec-input" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="规格1" prop="spec1">
              <el-input v-model="formData.spec1" placeholder="请输入规格1" class="spec-input" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="规格2" prop="spec2">
              <el-input v-model="formData.spec2" placeholder="请输入规格2" class="spec-input" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="规格3" prop="spec3">
              <el-input v-model="formData.spec3" placeholder="请输入规格3" class="spec-input" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="工具单位" prop="unitId">
              <el-select v-model="formData.unitId" placeholder="请选择工具单位" class="!w-full">
                <el-option
                  v-for="unit in unitList"
                  :key="unit.id"
                  :label="unit.name"
                  :value="unit.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="总数" prop="stockNum">
              <el-input-number v-model="formData.stockNum" :min="0" controls-position="right" class="!w-full" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="formData.remark" placeholder="请输入备注" type="textarea" />
        </el-form-item>
      </template>
      <template v-else>
        <el-form-item label="工具名称">
          <span>{{ formData.toolName }}</span>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="规格1">
              <span>{{ formData.spec1 || '-' }}</span>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="规格2">
              <span>{{ formData.spec2 || '-' }}</span>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="规格3">
              <span>{{ formData.spec3 || '-' }}</span>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="工具单位">
              <span>{{ getUnitName(formData.unitId) }}</span>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="总数" prop="stockNum">
              <el-input-number v-model="formData.stockNum" :min="0" controls-position="right" class="!w-full" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注">
          <span>{{ formData.remark || '-' }}</span>
        </el-form-item>
      </template>
    </el-form>
    <template #footer>
      <el-button @click="submitForm" type="primary" :disabled="formLoading">确 定</el-button>
      <el-button @click="dialogVisible = false">取 消</el-button>
    </template>
  </Dialog>
</template>
<script setup lang="ts">
import { getUnitSimpleList } from '@/api/wms/unit'
import { ToolsApi, Tools } from '@/api/wms/tools'

defineOptions({ name: 'ToolsForm' })

const { t } = useI18n()
const message = useMessage()

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formLoading = ref(false)
const formType = ref('')
const formData = ref<Tools>({
  id: undefined,
  toolName: '',
  spec1: '',
  spec2: '',
  spec3: '',
  stockNum: 0,
  unitId: undefined,
  status: 1,
  remark: ''
})
const formRules = reactive({
  toolName: [{ required: true, message: '工具名称不能为空', trigger: 'blur' }],
  unitId: [{ required: true, message: '工具单位不能为空', trigger: 'change' }],
  stockNum: [{ required: true, message: '总数不能为空', trigger: 'change' }]
})
const formRef = ref()
const unitList = ref<any[]>([])

const getUnitName = (unitId: number) => {
  const unit = unitList.value.find(u => u.id === unitId)
  return unit ? unit.name : '-'
}

/** 打开弹窗 */
const open = async (type: string, id?: number) => {
  dialogVisible.value = true
  dialogTitle.value = t('action.' + type)
  formType.value = type
  resetForm()

  try {
    unitList.value = await getUnitSimpleList()
  } catch {
    unitList.value = []
  }

  if (id) {
    formLoading.value = true
    try {
      const data = await ToolsApi.getTools(id)
      formData.value = {
        ...data,
        unitId: data.unitId,
        stockNum: (data.stockNum || 0) + (data.borrowedNum || 0)
      }
    } finally {
      formLoading.value = false
    }
  }
}
defineExpose({ open })

const emit = defineEmits(['success'])
const submitForm = async () => {
  await formRef.value.validate()
  formLoading.value = true
  try {
    const data = formData.value as Tools
    if (formType.value === 'create') {
      await ToolsApi.createTools(data)
      message.success(t('common.createSuccess'))
    } else {
      await ToolsApi.updateTools(data)
      message.success(t('common.updateSuccess'))
    }
    dialogVisible.value = false
    emit('success')
  } catch {} finally {
    formLoading.value = false
  }
}

const resetForm = () => {
  formData.value = {
    id: undefined,
    toolName: '',
    spec1: '',
    spec2: '',
    spec3: '',
    stockNum: 0,
    unitId: undefined,
    status: 1,
    remark: ''
  }
}
</script>

<style lang="scss" scoped>
.spec-input {
  width: 100%;
}
</style>