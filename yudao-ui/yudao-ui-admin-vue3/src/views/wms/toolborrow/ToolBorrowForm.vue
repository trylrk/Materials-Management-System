<template>
  <Dialog :title="dialogTitle" v-model="dialogVisible" width="620px">
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="100px"
      v-loading="formLoading"
    >
      <el-form-item label="工具" prop="toolId">
        <el-select v-model="formData.toolId" filterable placeholder="请选择工具" class="!w-full" @change="handleToolChange">
          <el-option v-for="item in toolOptions" :key="item.id" :label="getToolLabel(item)" :value="item.id" />
        </el-select>
      </el-form-item>

      <el-form-item label="剩余数量">
        <span class="stock-display">{{ selectedToolStock !== null ? selectedToolStock : '-' }}</span>
      </el-form-item>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="借出数量" prop="borrowNum">
            <el-input-number v-model="formData.borrowNum" :min="1" controls-position="right" class="!w-full" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="借出时间" prop="borrowTime">
            <el-date-picker
              v-model="formData.borrowTime"
              type="datetime"
              value-format="YYYY-MM-DD HH:mm:ss"
              placeholder="选择借出时间"
              class="!w-full"
            />
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="所属项目" prop="projectId">
        <el-select v-model="formData.projectId" filterable placeholder="请选择所属项目" class="!w-full">
          <el-option v-for="item in projectOptions" :key="item.id" :label="item.name" :value="item.id" />
        </el-select>
      </el-form-item>

      <el-form-item label="备注" prop="remark">
        <el-input v-model="formData.remark" placeholder="请输入备注" type="textarea" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="submitForm" type="primary" :disabled="formLoading">确 定</el-button>
      <el-button @click="dialogVisible = false">取 消</el-button>
    </template>
  </Dialog>
</template>
<script setup lang="ts">
import { DICT_TYPE, getIntDictOptions } from '@/utils/dict'
import { ToolBorrowApi, ToolBorrow } from '@/api/wms/toolborrow'
import { ToolsApi, Tools } from '@/api/wms/tools'
import { projectApi } from '@/api/wms/project'
import dayjs from 'dayjs'

/** 工具借出归还 表单 */
defineOptions({ name: 'ToolBorrowForm' })

const { t } = useI18n() // 国际化
const message = useMessage() // 消息弹窗

const dialogVisible = ref(false) // 弹窗的是否展示
const dialogTitle = ref('') // 弹窗的标题
const formLoading = ref(false) // 表单的加载中：1）修改时的数据加载；2）提交的按钮禁用
const formType = ref('') // 表单的类型：create - 新增；update - 修改
const formData = ref<ToolBorrow>({
  id: undefined,
  toolId: undefined as unknown as number,
  toolName: '',
  borrowNum: 1,
  projectId: undefined,
  borrowTime: undefined,
  returned: 0,
  returnTime: undefined,
  remark: ''
})
const formRules = reactive({
  toolId: [{ required: true, message: '工具不能为空', trigger: 'change' }],
  borrowNum: [{ required: true, message: '借出数量不能为空', trigger: 'change' }],
  borrowTime: [{ required: true, message: '借出时间不能为空', trigger: 'change' }],
  projectId: [{ required: true, message: '所属项目不能为空', trigger: 'change' }]
})
const formRef = ref() // 表单 Ref

const toolOptions = ref<Tools[]>([])
const projectOptions = ref<any[]>([])
const selectedToolStock = ref<number | null>(null)

const getToolLabel = (item: Tools) => {
  const specs = [item.spec1, item.spec2, item.spec3].filter(Boolean).join('*')
  return specs ? `${item.toolName} (${specs})` : item.toolName
}

const handleToolChange = (toolId: number) => {
  const tool = toolOptions.value.find((item) => item.id === toolId)
  formData.value.toolName = tool?.toolName || ''
  selectedToolStock.value = tool ? (tool.stockNum || 0) - (tool.borrowedNum || 0) : null
}

const loadOptions = async () => {
  const [toolList, projectList] = await Promise.all([
    ToolsApi.getToolsSimpleList(),
    projectApi.getProjectSimpleList()
  ])
  toolOptions.value = (toolList || []).filter((tool) => tool.status === 1)
  projectOptions.value = projectList || []
}

/** 打开弹窗 */
const open = async (type: string, id?: number) => {
  dialogVisible.value = true
  dialogTitle.value = t('action.' + type)
  formType.value = type
  resetForm()

  await loadOptions()
  // 修改时，设置数据
  if (id) {
    formLoading.value = true
    try {
      formData.value = await ToolBorrowApi.getToolBorrow(id)
    } finally {
      formLoading.value = false
    }
  } else {
    const now = dayjs().format('YYYY-MM-DD HH:mm:ss')
    formData.value.borrowTime = now
  }
}
defineExpose({ open }) // 提供 open 方法，用于打开弹窗

/** 提交表单 */
const emit = defineEmits(['success']) // 定义 success 事件，用于操作成功后的回调
const submitForm = async () => {
  await formRef.value.validate()
  formLoading.value = true
  try {
    const data = formData.value as ToolBorrow
    if (formType.value === 'create') {
      await ToolBorrowApi.createToolBorrow(data)
      message.success(t('common.createSuccess'))
    } else {
      await ToolBorrowApi.updateToolBorrow(data)
      message.success(t('common.updateSuccess'))
    }
    dialogVisible.value = false
    emit('success')
  } finally {
    formLoading.value = false
  }
}

/** 重置表单 */
const resetForm = () => {
  formData.value = {
    id: undefined,
    toolId: undefined as unknown as number,
    toolName: '',
    borrowNum: 1,
    projectId: undefined,
    borrowTime: undefined,
    returned: 0,
    returnTime: undefined,
    remark: ''
  }
  selectedToolStock.value = null
  formRef.value?.resetFields()
}
</script>

<style lang="scss" scoped>
.stock-display {
  font-size: 16px;
  font-weight: 500;
  color: var(--el-color-success);
}
</style>
