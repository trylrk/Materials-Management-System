<template>
  <Dialog :title="dialogTitle" v-model="dialogVisible" width="900px">
    <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="入库日期" prop="inDate">
            <el-date-picker
              v-model="formData.inDate"
              type="datetime"
              placeholder="选择入库日期"
              value-format="x"
              class="!w-full"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="备注" prop="remark">
            <el-input v-model="formData.remark" placeholder="请输入备注" />
          </el-form-item>
        </el-col>
      </el-row>

      <!-- 入库明细 -->
      <el-form-item label="入库明细">
        <div class="w-full">
          <el-button type="primary" size="small" @click="handleAddRow">
            <Icon class="mr-5px" icon="ep:plus" /> 添加材料
          </el-button>
          <el-table :data="formData.items" class="mt-10px" border>
            <el-table-column label="材料" prop="materialId" width="200">
              <template #default="{ row, $index }">
                <el-select
                  v-model="row.materialId"
                  filterable
                  placeholder="请选择材料"
                  class="w-full"
                  @change="(val) => handleMaterialChange(val, $index)"
                >
                  <el-option
                    v-for="item in materialOptions"
                    :key="item.id"
                    :label="getMaterialLabel(item)"
                    :value="item.id"
                  />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column label="入库数量" prop="inQty" width="200">
              <template #default="{ row }">
                <el-input-number
                  v-model="row.inQty"
                  :min="0.000"
                  :precision="3"
                  controls-position="right"
                />
              </template>
            </el-table-column>
            <el-table-column label="备注" prop="remark" width="200">
              <template #default="{ row }">
                <el-input v-model="row.remark" placeholder="备注" />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="140" align="center">
              <template #default="{ $index }">
                <el-button link type="danger" @click="handleRemoveRow($index)">
                  <Icon icon="ep:delete" />
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="dialogVisible = false">取 消</el-button>
      <el-button type="primary" @click="submitForm(false)" :loading="formLoading">保存草稿</el-button>
      <el-button v-if="hasConfirmPerm" type="success" @click="submitForm(true)" :loading="formLoading">保存并确认</el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts">
import { createMaterialIn, updateMaterialIn, getMaterialIn, confirmMaterialIn, MaterialInVO } from '@/api/wms/materialIn'
import { getMaterialSimpleList } from '@/api/wms/material'
import { checkPermi } from '@/utils/permission'

const message = useMessage()

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formLoading = ref(false)
const formRef = ref()
const hasConfirmPerm = checkPermi(['wms:materialIn:confirm'])

const formData = ref<MaterialInVO>({
  id: undefined,
  inNo: '',
  inDate: undefined,
  remark: '',
  items: []
})

const formRules = reactive({
  inDate: [{ required: true, message: '入库日期不能为空', trigger: 'change' }]
})

const materialOptions = ref<any[]>([])
const emit = defineEmits(['success'])

/** 生成材料选项的显示标签（名称 + 规格 + 单位） */
const getMaterialLabel = (item: any) => {
  let label = item.name || ''
  const specs = [item.spec1, item.spec2, item.spec3].filter(Boolean).join('*')
  if (specs) {
    label += ` (${specs})`
  }
  if (item.unitName) {
    label += ` / ${item.unitName}`
  }
  return label
}

/** 加载材料下拉列表（使用精简接口，无分页限制） */
const loadMaterialOptions = async () => {
  try {
    const data = await getMaterialSimpleList()
    materialOptions.value = data || []
  } catch {
    console.error('获取材料列表失败')
    materialOptions.value = []
  }
}

/** 打开弹窗 */
const open = async (type: string, id?: number) => {
  dialogVisible.value = true
  dialogTitle.value = type === 'create' ? '新增入库草稿' : '编辑入库草稿'
  resetForm()

  // 加载材料选项
  await loadMaterialOptions()

  // 编辑模式：加载已有数据
  if (id) {
    formLoading.value = true
    try {
      const data = await getMaterialIn(id)
      formData.value = {
        ...data,
        inDate: data.inDate ? new Date(data.inDate).getTime() : undefined
      }
      if (!formData.value.items) {
        formData.value.items = []
      }
    } finally {
      formLoading.value = false
    }
  } else {
    // 新增模式：默认入库日期为今天
    formData.value.inDate = new Date().getTime()
  }
}

/** 添加一行明细 */
const handleAddRow = () => {
  formData.value.items.push({
    id: undefined,
    materialId: undefined,
    inQty: undefined,
    remark: ''
  })
}

/** 删除一行明细 */
const handleRemoveRow = (index: number) => {
  formData.value.items.splice(index, 1)
}

/** 材料选择变化时校验重复 */
const handleMaterialChange = (val: number, index: number) => {
  if (!val) return
  // 校验是否已选择过该材料
  const selectedMaterials = formData.value.items?.map(item => item.materialId).filter(id => id !== undefined)
  if (selectedMaterials && selectedMaterials.filter(p => p === val).length > 1) {
    message.warning('该材料已选择，请选择其他材料')
    formData.value.items[index].materialId = undefined
  }
}

/** 提交表单 */
const submitForm = async (isConfirm: boolean) => {
  await formRef.value?.validate()

  if (!formData.value.items || formData.value.items.length === 0) {
    return message.error('入库明细不能为空')
  }

  // 检查明细的材料和数量
  for (let i = 0; i < formData.value.items.length; i++) {
    const item = formData.value.items[i]
    if (!item.materialId) {
      return message.error(`第 ${i + 1} 行请选择材料`)
    }
    if (!item.inQty || item.inQty <= 0) {
      return message.error(`第 ${i + 1} 行请输入正确的数量`)
    }
  }

  formLoading.value = true
  try {
    const data = { ...formData.value }
    let finalId = data.id
    if (!finalId) {
      finalId = await createMaterialIn(data)
      message.success('新增成功')
    } else {
      await updateMaterialIn(data)
      message.success('更新成功')
    }

    // 如果是保存并确认
    if (isConfirm) {
      await confirmMaterialIn(finalId as number)
      message.success('单据已确认入库')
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
    inNo: '',
    inDate: undefined,
    remark: '',
    items: []
  }
  formRef.value?.resetFields()
}

defineExpose({ open })
</script>
