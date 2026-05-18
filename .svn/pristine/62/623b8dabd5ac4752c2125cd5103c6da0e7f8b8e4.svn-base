<template>
  <Dialog :title="dialogTitle" v-model="dialogVisible" width="1000px">
    <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px" v-loading="formLoading">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="盘点日期" prop="checkDate">
            <el-date-picker
              v-model="formData.checkDate"
              type="date"
              placeholder="选择盘点日期"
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

      <!-- 盘点明细 -->
      <el-form-item label="盘点明细">
        <div class="w-full">
          <el-button type="primary" plain size="small" @click="handleAddRow" class="mb-10px">
            <Icon class="mr-5px" icon="ep:plus" /> 添加材料
          </el-button>
          <el-table :data="formData.items" border stripe :show-overflow-tooltip="true">
            <el-table-column label="材料" min-width="250">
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
            <el-table-column label="账面库存" prop="bookQty" width="120" align="center">
              <template #default="{ row }">
                <span>{{ row.bookQty ?? 0 }}</span>
              </template>
            </el-table-column>
            <el-table-column label="实际库存" prop="actualQty" width="160" align="center">
              <template #default="{ row }">
                <el-input-number
                  v-model="row.actualQty"
                  :min="0"
                  :precision="2"
                  controls-position="right"
                  class="!w-full"
                />
              </template>
            </el-table-column>
            <el-table-column label="差异数量" width="110" align="center">
              <template #default="{ row }">
                <span :class="getDiffClass(calculateDiff(row))">
                  {{ getDiffText(calculateDiff(row)) }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="备注" prop="remark" min-width="150">
              <template #default="{ row }">
                <el-input v-model="row.remark" placeholder="请输入备注" />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80" align="center" fixed="right">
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
      <el-button type="primary" plain @click="submitForm(false)" :loading="formLoading">保存草稿</el-button>
      <el-button v-if="hasConfirmPerm" type="success" plain @click="submitForm(true)" :loading="formLoading">保存并确认</el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts">
import { createMaterialCheck, updateMaterialCheck, getMaterialCheck, confirmMaterialCheck, MaterialCheckSaveVO } from '@/api/wms/materialCheck'
import { getMaterialSimpleList } from '@/api/wms/material'
import { checkPermi } from '@/utils/permission'

const message = useMessage()

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formLoading = ref(false)
const formRef = ref()
const hasConfirmPerm = checkPermi(['wms:materialCheck:confirm'])

const formData = ref<MaterialCheckSaveVO>({
  id: undefined,
  checkNo: '',
  checkDate: new Date().getTime(),
  remark: '',
  items: []
})

const formRules = reactive({
  checkDate: [{ required: true, message: '盘点日期不能为空', trigger: 'change' }]
})

const materialOptions = ref<any[]>([])
const emit = defineEmits(['success'])

/** 生成材料选项的显示标签 */
const getMaterialLabel = (item: any) => {
  let label = item.name || ''
  const specs = [item.spec1, item.spec2, item.spec3].filter(Boolean).join('*')
  if (specs) label += ` (${specs})`
  if (item.unitName) label += ` / ${item.unitName}`
  if (item.stockQty !== undefined) label += ` [库存:${item.stockQty}]`
  return label
}

/** 加载材料下拉列表 */
const loadMaterialOptions = async () => {
  try {
    const data = await getMaterialSimpleList()
    materialOptions.value = data || []
  } catch {
    console.error('获取材料列表失败')
  }
}

/** 打开弹窗 */
const open = async (type: string, id?: number) => {
  dialogVisible.value = true
  dialogTitle.value = type === 'create' ? '新增材料盘点' : '编辑材料盘点'
  resetForm()

  await loadMaterialOptions()

  if (id) {
    formLoading.value = true
    try {
      const data = await getMaterialCheck(id)
      formData.value = {
        ...data,
        checkDate: data.checkDate ? new Date(data.checkDate).getTime() : new Date().getTime()
      }
    } finally {
      formLoading.value = false
    }
  }
}

/** 添加行 */
const handleAddRow = () => {
  formData.value.items.push({
    materialId: undefined,
    bookQty: 0,
    actualQty: 0,
    remark: ''
  } as any)
}

/** 删除行 */
const handleRemoveRow = (index: number) => {
  formData.value.items.splice(index, 1)
}

/** 计算差异 */
const calculateDiff = (row: any) => {
  return (row.actualQty || 0) - (row.bookQty || 0)
}

const getDiffText = (diff: number) => {
  if (diff > 0) return `+${diff.toFixed(2)}`
  return diff.toFixed(2)
}

const getDiffClass = (diff: number) => {
  if (diff > 0) return 'text-success'
  if (diff < 0) return 'text-danger'
  return ''
}

/** 选择材料后自动填入账面库存 */
const handleMaterialChange = (val: number, index: number) => {
  if (!val) return
  
  // 校验重复
  const count = formData.value.items.filter(item => item.materialId === val).length
  if (count > 1) {
    message.warning('该材料已选择，请勿重复添加')
    formData.value.items[index].materialId = undefined
    return
  }

  const material = materialOptions.value.find(item => item.id === val)
  if (material) {
    formData.value.items[index].bookQty = material.stockQty || 0
    formData.value.items[index].actualQty = material.stockQty || 0
  }
}

/** 提交表单 */
const submitForm = async (isConfirm: boolean) => {
  await formRef.value?.validate()

  if (formData.value.items.length === 0) {
    return message.error('盘点明细不能为空')
  }

  for (let i = 0; i < formData.value.items.length; i++) {
    const item = formData.value.items[i]
    if (!item.materialId) {
      return message.error(`第 ${i + 1} 行请选择材料`)
    }
  }

  formLoading.value = true
  try {
    const data = { ...formData.value }
    let finalId = data.id
    
    if (!finalId) {
      finalId = await createMaterialCheck(data)
    } else {
      await updateMaterialCheck(data)
    }

    if (isConfirm) {
      await confirmMaterialCheck(finalId as number)
      message.success('保存并确认成功')
    } else {
      message.success('保存成功')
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
    checkNo: '',
    checkDate: new Date().getTime(),
    remark: '',
    items: []
  }
  formRef.value?.resetFields()
}

defineExpose({ open })
</script>

<style scoped>
.text-success {
  color: var(--el-color-success);
}
.text-danger {
  color: var(--el-color-danger);
}
</style>
