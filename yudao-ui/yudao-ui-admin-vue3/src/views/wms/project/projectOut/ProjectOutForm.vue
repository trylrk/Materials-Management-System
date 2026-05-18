<template>
  <Dialog :title="dialogTitle" v-model="dialogVisible" width="1100px">
    <el-form ref="formRef" :model="formData" :rules="formRules" label-width="110px" v-loading="formLoading">
      <el-row :gutter="20">
        <el-col :span="8">
          <el-form-item label="出库日期" prop="outDate">
            <el-date-picker
              v-model="formData.outDate"
              type="date"
              value-format="x"
              placeholder="请选择出库日期"
              class="!w-full"
            />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="项目名称">
            <el-input :model-value="projectName" disabled />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="项目编号">
            <el-input :model-value="projectCode" disabled />
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="备注" prop="remark">
        <el-input v-model="formData.remark" type="textarea" placeholder="请输入备注信息" />
      </el-form-item>

      <el-form-item label="出库明细">
        <div class="w-full">
          <el-button type="primary" @click="handleAddRow">
            <Icon icon="ep:plus" class="mr-5px" />
            添加明细
          </el-button>

          <el-table :data="formData.items" class="mt-10px" border stripe>
            <el-table-column label="物资类型" width="100">
              <template #default="{ row, $index }">
                <el-select
                  v-model="row.itemType"
                  placeholder="请选择类型"
                  class="!w-full"
                  @change="() => handleItemTypeChange($index)"
                >
                  <el-option label="产品" value="product" />
                  <el-option label="材料" value="material" />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column label="物资" min-width="200">
              <template #default="{ row, $index }">
                <el-select
                  v-model="row.itemId"
                  filterable
                  placeholder="请选择物资"
                  class="!w-full"
                  @change="(val: number) => handleItemChange(val, $index)"
                >
                  <el-option
                    v-for="item in getSelectableOptions(row.itemType)"
                    :key="`${row.itemType}-${item.id}`"
                    :label="getItemLabel(item)"
                    :value="item.id"
                  />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column label="规格" min-width="150">
              <template #default="{ row }">
                {{ getSpecText(row) }}
              </template>
            </el-table-column>
            <el-table-column label="单位" width="70">
              <template #default="{ row }">
                {{ row.itemUnitName || '-' }}
              </template>
            </el-table-column>
            <el-table-column label="当前库存" width="100" align="center">
              <template #default="{ row }">
                {{ row.stockQty ?? '-' }}
              </template>
            </el-table-column>
            <el-table-column label="出库数量" width="130">
              <template #default="{ row }">
                <el-input-number
                  v-model="row.outQty"
                  :min="0.001"
                  :precision="3"
                  controls-position="right"
                  class="!w-full"
                />
              </template>
            </el-table-column>
            <el-table-column label="备注" min-width="120">
              <template #default="{ row }">
                <el-input v-model="row.remark" placeholder="备注" />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="70" align="center" fixed="right">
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
      <el-button @click="dialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitForm(false)" :loading="formLoading">保存草稿</el-button>
      <el-button type="success" @click="submitForm(true)" :loading="formLoading">提交审核</el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts">
import { getMaterialSimpleList, type MaterialVO } from '@/api/wms/material'
import { type ProductVO } from '@/api/wms/product'
import {
  createProjectOut,
  getProjectOutPageByProject,
  projectOutApi,
  submitProjectOut,
  updateProjectOut,
  type ProjectOutItemVO,
  type ProjectOutSaveReqVO,
  type ProjectOutVO
} from '@/api/wms/projectOut'

type ProjectOutFormType = 'create' | 'update'
type SelectableItem = (ProductVO | MaterialVO) & { stockQty?: number }
type FormItem = ProjectOutItemVO & { stockQty?: number }

const message = useMessage()
const emit = defineEmits(['success'])

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formLoading = ref(false)
const formRef = ref()
const formType = ref<ProjectOutFormType>('create')
const productOptions = ref<SelectableItem[]>([])
const materialOptions = ref<SelectableItem[]>([])
const projectName = ref('')
const projectCode = ref('')

const formData = ref<ProjectOutVO>({
  id: undefined,
  outDate: undefined,
  projectId: undefined,
  remark: '',
  items: []
})

const formRules = reactive({
  outDate: [{ required: true, message: '出库日期不能为空', trigger: 'change' }]
})

const getItemLabel = (item: SelectableItem) => {
  const specs = [item.spec1, item.spec2, item.spec3].filter(Boolean).join(' * ')
  let label = item.name || ''
  if (specs) label += `（${specs}）`
  if (item.unitName) label += ` / ${item.unitName}`
  return label
}

const getSpecText = (item: Partial<FormItem>) => {
  return [item.itemSpec1, item.itemSpec2, item.itemSpec3].filter(Boolean).join(' * ') || '-'
}

const createEmptyRow = (): FormItem => ({
  id: undefined,
  itemType: 'product',
  itemId: undefined,
  itemName: '',
  itemSpec1: '',
  itemSpec2: '',
  itemSpec3: '',
  itemUnitName: '',
  stockQty: undefined,
  outQty: undefined,
  remark: ''
})

const getSelectableOptions = (itemType?: string) => {
  return itemType === 'material' ? materialOptions.value : productOptions.value
}

const getItemStockQty = (item: SelectableItem) => {
  if (item.stockQty !== undefined && item.stockQty !== null) {
    return item.stockQty
  }
  if ('projectStock' in item && item.projectStock !== undefined && item.projectStock !== null) {
    return item.projectStock
  }
  if ('unallocatedStock' in item && item.unallocatedStock !== undefined && item.unallocatedStock !== null) {
    return item.unallocatedStock
  }
  return undefined
}

const loadProjectProducts = async (projectId: number) => {
  const pageSize = 100
  let pageNo = 1
  let total = 0
  const result: SelectableItem[] = []

  do {
    // const pageData = await getProductStockListByProject({ pageNo, pageSize, projectId })
    const pageData = await getProjectOutPageByProject({ pageNo, pageSize, projectId })
    const currentList = pageData?.list || []
    total = pageData?.total || 0
    result.push(
      ...currentList.map((item) => ({
        ...item,
        stockQty: item.projectStock ?? item.stockQty ?? item.unallocatedStock
      }))
    )
    if (currentList.length < pageSize) {
      break
    }
    pageNo++
  } while (result.length < total)

  return result
}

const loadOptions = async (projectId: number) => {
  const [projectProducts, materialList] = await Promise.all([
    loadProjectProducts(projectId),
    getMaterialSimpleList()
  ])
  productOptions.value = projectProducts
  materialOptions.value = (materialList || []).filter((item: MaterialVO) => item.materialType === 2)
}

const fillRowFromItem = (row: FormItem, item: SelectableItem) => {
  row.itemName = item.name
  row.itemSpec1 = item.spec1
  row.itemSpec2 = item.spec2
  row.itemSpec3 = item.spec3
  row.itemUnitName = item.unitName
  row.stockQty = getItemStockQty(item)
}

const handleAddRow = () => {
  formData.value.items = formData.value.items || []
  formData.value.items.push(createEmptyRow())
}

const handleRemoveRow = (index: number) => {
  formData.value.items?.splice(index, 1)
}

const handleItemTypeChange = (index: number) => {
  const row = (formData.value.items || [])[index] as FormItem
  if (!row) return
  row.itemId = undefined
  row.itemName = ''
  row.itemSpec1 = ''
  row.itemSpec2 = ''
  row.itemSpec3 = ''
  row.itemUnitName = ''
  row.stockQty = undefined
}

const handleItemChange = (value: number, index: number) => {
  const row = (formData.value.items || [])[index] as FormItem
  if (!row) return
  const options = getSelectableOptions(row.itemType)
  const selected = options.find((item) => item.id === value)
  if (!selected) return

  const duplicateCount = (formData.value.items || []).filter(
    (item, itemIndex) =>
      itemIndex !== index && item.itemType === row.itemType && item.itemId === value
  ).length
  if (duplicateCount > 0) {
    row.itemId = undefined
    message.warning('同一项目出库单中不能重复选择相同物资')
    return
  }

  fillRowFromItem(row, selected)
}

const buildSubmitData = (): ProjectOutSaveReqVO => {
  return {
    id: formData.value.id,
    outDate: formData.value.outDate,
    projectId: formData.value.projectId,
    remark: formData.value.remark,
    items: (formData.value.items || []).map((item) => ({
      id: item.id,
      itemType: item.itemType as 'product' | 'material',
      itemId: item.itemId,
      outQty: item.outQty,
      remark: item.remark
    }))
  }
}

const validateItems = () => {
  if (!formData.value.projectId) {
    message.error('项目不能为空')
    return false
  }
  if (!formData.value.items || formData.value.items.length === 0) {
    message.error('请至少添加一条出库明细')
    return false
  }
  for (let index = 0; index < formData.value.items.length; index++) {
    const item = formData.value.items[index] as FormItem
    if (!item.itemType) {
      message.error(`第 ${index + 1} 行请选择物资类型`)
      return false
    }
    if (!item.itemId) {
      message.error(`第 ${index + 1} 行请选择物资`)
      return false
    }
    if (!item.outQty || item.outQty <= 0) {
      message.error(`第 ${index + 1} 行请输入正确的出库数量`)
      return false
    }
  }
  return true
}

const submitForm = async (submitReview: boolean) => {
  await formRef.value?.validate()
  if (!validateItems()) return

  formLoading.value = true
  try {
    const data = buildSubmitData()
    let currentId = formData.value.id
    if (!currentId) {
      currentId = await createProjectOut(data)
      message.success('新增成功')
    } else {
      await updateProjectOut(data)
      message.success('更新成功')
    }
    if (submitReview && currentId) {
      await submitProjectOut(currentId)
      message.success('已提交审核')
    }
    dialogVisible.value = false
    emit('success')
  } finally {
    formLoading.value = false
  }
}

const resetForm = () => {
  formData.value = {
    id: undefined,
    outDate: undefined,
    projectId: undefined,
    remark: '',
    items: []
  }
  projectName.value = ''
  projectCode.value = ''
  productOptions.value = []
  materialOptions.value = []
  formRef.value?.resetFields()
}

const open = async (
  type: ProjectOutFormType,
  options?: { id?: number; projectId?: number; projectName?: string; projectCode?: string }
) => {
  dialogVisible.value = true
  dialogTitle.value = type === 'create' ? '项目出库' : '编辑项目出库'
  formType.value = type
  resetForm()

  formLoading.value = true
  try {
    if (type === 'create') {
      formData.value.outDate = new Date().getTime()
      formData.value.projectId = options?.projectId
      projectName.value = options?.projectName || ''
      projectCode.value = options?.projectCode || ''
      if (options?.projectId) {
        await loadOptions(options.projectId)
      }
      handleAddRow()
      return
    }

    if (!options?.id) return
    const data = await projectOutApi.getProjectOut(options.id)
    formData.value = {
      ...data,
      outDate: data.outDate ? new Date(data.outDate).getTime() : undefined,
      items: (data.items || []).map((item: ProjectOutItemVO) => ({
        ...item,
        stockQty: undefined
      }))
    }
    projectName.value = data.projectName || options?.projectName || ''
    projectCode.value = data.projectCode || options?.projectCode || ''
    if (formData.value.projectId) {
      await loadOptions(formData.value.projectId)
      ;(formData.value.items || []).forEach((item) => {
        const source = getSelectableOptions(item.itemType).find((option) => option.id === item.itemId)
        if (source) {
          fillRowFromItem(item as FormItem, source)
        }
      })
    }
  } finally {
    formLoading.value = false
  }
}

defineExpose({ open })
</script>
