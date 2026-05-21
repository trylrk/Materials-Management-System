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

      <el-form-item label="盘点明细">
        <div class="w-full">
          <el-button type="primary" plain size="small" @click="handleAddRow" class="mb-10px">
            <Icon class="mr-5px" icon="ep:plus" /> 添加产品
          </el-button>
          <el-table :data="formData.items" border stripe :show-overflow-tooltip="true" :row-key="(row: any) => row.productId" :expand-row-keys="expandedRowKeys" @expand-change="handleExpandChange">
            <el-table-column type="expand" width="1">
              <template #default="{ row }">
                <div v-if="expandedRowKeys.includes(row.productId) && row.productId" class="p-10px bg-gray-light">
                  <ProductStockDetailSimple
                    :ref="(el) => setStockDetailRef(row.productId, el)"
                    :product="getProductById(row.productId)"
                    @update="() => updateRowActualQty(row)"
                  />
                </div>
              </template>
            </el-table-column>
            <el-table-column label="产品" min-width="180">
              <template #default="{ row, $index }">
                <el-select
                  v-model="row.productId"
                  filterable
                  placeholder="请选择产品"
                  class="w-full"
                  @change="(val) => handleProductChange(val, $index)"
                >
                  <el-option
                    v-for="item in productOptions"
                    :key="item.id"
                    :label="getProductLabel(item)"
                    :value="item.id"
                  />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column label="账面库存" prop="bookQty" width="80" align="center">
              <template #default="{ row }">
                <span>{{ row.bookQty ?? 0 }}</span>
              </template>
            </el-table-column>
            <el-table-column label="实际库存" prop="actualQty" width="100" align="center">
              <template #default="{ row }">
                <span class="font-bold">{{ getActualQtySum(row) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="差异数量" width="80" align="center">
              <template #default="{ row }">
                <span :class="getDiffClass(calculateDiff(row))">
                  {{ getDiffText(calculateDiff(row)) }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="备注" prop="remark" min-width="100">
              <template #default="{ row }">
                <el-input v-model="row.remark" placeholder="请输入备注" />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120" align="center" fixed="right">
              <template #default="{ $index }">
                <el-button link type="primary" @click="toggleItemDetail($index)">
                  <Icon :icon="expandedRowKeys.includes(formData.items[$index]?.productId) ? 'ep:arrow-up' : 'ep:view'" />
                  {{ expandedRowKeys.includes(formData.items[$index]?.productId) ? '收起' : '明细' }}
                </el-button>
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
      <el-button type="success" plain @click="submitForm(true)" :loading="formLoading" v-hasPermi="['wms:productCheck:confirm']">保存并确认</el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts">
import { ProductCheckVO, ProductCheckItemVO, ProductCheckSaveVO, createProductCheck, updateProductCheck, getProductCheck, confirmProductCheck } from '@/api/wms/productCheck'
import { getProductSimpleList } from '@/api/wms/product'
import ProductStockDetailSimple from '@/views/wms/product/ProductStockDetailSimple.vue'

const message = useMessage()

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formLoading = ref(false)
const formRef = ref()
const productOptions = ref<any[]>([])
const expandedRowKeys = ref<(string | number)[]>([])

const formData = ref<ProductCheckSaveVO>({
  id: undefined,
  checkDate: undefined,
  remark: '',
  items: []
})

const formRules = reactive({
  checkDate: [{ required: true, message: '盘点日期不能为空', trigger: 'change' }]
})

const emit = defineEmits(['success'])

const stockDetailRefs = ref<Map<number, any>>(new Map())

const setStockDetailRef = (productId: number, el: any) => {
  if (el) {
    stockDetailRefs.value.set(productId, el)
  } else {
    stockDetailRefs.value.delete(productId)
  }
}

const getActualQtySum = (row: any) => {
  const ref = stockDetailRefs.value.get(row.productId)
  if (ref && ref.stockList) {
    const list = ref.stockList.value || ref.stockList
    if (Array.isArray(list)) {
      return list.reduce((sum: number, item: any) => sum + (item.actualQty || 0), 0)
    }
  }
  return row.actualQty || 0
}

const updateRowActualQty = (row: any) => {
  const ref = stockDetailRefs.value.get(row.productId)
  if (ref && ref.stockList) {
    const list = ref.stockList.value || ref.stockList
    if (Array.isArray(list)) {
      row.actualQty = list.reduce((sum: number, item: any) => sum + (item.actualQty || 0), 0)
    }
  }
}

const getProductLabel = (item: any) => {
  let label = item.name || ''
  const specs = [item.spec1, item.spec2, item.spec3].filter(Boolean).join('*')
  if (specs) label += ` (${specs})`
  if (item.unitName) label += ` / ${item.unitName}`
  if (item.stockQty !== undefined) label += ` [库存:${item.stockQty}]`
  return label
}

const getProductById = (productId: number) => {
  return productOptions.value.find(item => item.id === productId) || {}
}

const open = async (type: string, id?: number) => {
  dialogVisible.value = true
  dialogTitle.value = type === 'create' ? '新增产品盘点' : '编辑产品盘点'
  resetForm()

  await loadProductOptions()

  if (id) {
    formLoading.value = true
    try {
      const data = await getProductCheck(id)
      formData.value = {
        ...data,
        checkDate: data.checkDate ? new Date(data.checkDate).getTime() : new Date().getTime()
      }
    } finally {
      formLoading.value = false
    }
  }
}

const loadProductOptions = async () => {
  try {
    const data = await getProductSimpleList()
    productOptions.value = data || []
  } catch {
    console.error('获取产品列表失败')
  }
}

const handleAddRow = () => {
  formData.value.items.push({
    productId: undefined,
    bookQty: 0,
    actualQty: 0,
    remark: ''
  } as any)
}

const handleRemoveRow = (index: number) => {
  const row = formData.value.items[index]
  formData.value.items.splice(index, 1)
  if (row?.productId) {
    expandedRowKeys.value = expandedRowKeys.value.filter(key => key !== row.productId)
  }
}

const toggleItemDetail = (index: number) => {
  const row = formData.value.items[index]
  if (!row?.productId) return

  const productId = row.productId
  if (expandedRowKeys.value.includes(productId)) {
    expandedRowKeys.value = expandedRowKeys.value.filter(key => key !== productId)
  } else {
    expandedRowKeys.value.push(productId)
  }
}

const handleExpandChange = (row: any, expanded: boolean) => {
  if (!row?.productId) return

  if (expanded && !expandedRowKeys.value.includes(row.productId)) {
    expandedRowKeys.value.push(row.productId)
  } else if (!expanded) {
    expandedRowKeys.value = expandedRowKeys.value.filter(key => key !== row.productId)
  }
}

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

const handleProductChange = (val: number, index: number) => {
  if (!val) return

  const count = formData.value.items.filter(item => item.productId === val).length
  if (count > 1) {
    message.warning('该产品已选择，请勿重复添加')
    formData.value.items[index].productId = undefined
    return
  }

  const product = productOptions.value.find(item => item.id === val)
  if (product) {
    formData.value.items[index].bookQty = product.stockQty || 0
    formData.value.items[index].actualQty = product.stockQty || 0
  }
}

const submitForm = async (isConfirm: boolean) => {
  await formRef.value?.validate()

  if (formData.value.items.length === 0) {
    return message.error('盘点明细不能为空')
  }

  for (let i = 0; i < formData.value.items.length; i++) {
    const item = formData.value.items[i]
    if (!item.productId) {
      return message.error(`第 ${i + 1} 行请选择产品`)
    }

    const ref = stockDetailRefs.value.get(item.productId)
    if (ref && ref.stockList) {
      const list = ref.stockList.value || ref.stockList
      if (Array.isArray(list)) {
        item.stockDetails = list.map((stockItem: any) => ({
          projectId: stockItem.projectId,
          projectName: stockItem.projectName,
          stockQty: stockItem.stockQty,
          actualQty: stockItem.actualQty
        }))
        item.actualQty = list.reduce((sum: number, stockItem: any) => sum + (stockItem.actualQty || 0), 0)
      }
    }
  }

  formLoading.value = true
  try {
    const data = { ...formData.value }
    let finalId = data.id

    if (!finalId) {
      finalId = await createProductCheck(data)
    } else {
      await updateProductCheck(data)
    }

    if (isConfirm) {
      await confirmProductCheck(finalId as number)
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

const resetForm = () => {
  formData.value = {
    id: undefined,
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
