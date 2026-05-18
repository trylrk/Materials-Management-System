<template>
  <Dialog title="库存明细" v-model="dialogVisible" width="900px">
    <div class="mb-15px">
      <el-descriptions :column="3" border>
        <el-descriptions-item label="产品名称">
          <span class="font-bold">{{ productData.name }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="规格">
          <span v-if="productData.spec1 || productData.spec2 || productData.spec3">
            <span v-if="productData.spec1">{{ productData.spec1 }}</span>
            <span v-if="productData.spec2"> * {{ productData.spec2 }}</span>
            <span v-if="productData.spec3"> * {{ productData.spec3 }}</span>
          </span>
          <span v-else>-</span>
        </el-descriptions-item>
        <el-descriptions-item label="总库存">
          <span class="text-primary font-bold text-lg">{{ productData.totalStock || 0 }}</span>
          {{ productData.unitName }}
        </el-descriptions-item>
      </el-descriptions>
    </div>

    <div class="mb-15px">
      <div class="flex justify-between items-center">
        <div class="text-sm text-gray-500">
          <span>明细合计：<span class="text-primary font-bold">{{ totalDetailStock }}</span> {{ productData.unitName }}</span>
          <span v-if="Math.abs(totalDetailStock - (productData.totalStock || 0)) > 0.001" class="text-danger ml-10px">
            （与总库存不一致）
          </span>
        </div>
        <div class="flex items-center gap-10px">
          <div class="text-sm text-gray-500">
            未分配库存：<span class="text-success font-bold">{{ currentUnallocatedStock }}</span> {{ productData.unitName }}
            <el-tooltip content="减少已分配项目的库存或删除项目时，库存会自动加回未分配" placement="top">
              <el-icon class="ml-5px cursor-pointer"><QuestionFilled /></el-icon>
            </el-tooltip>
          </div>
          <el-button
            v-if="currentUnallocatedStock > 0"
            type="primary"
            size="small"
            @click="handleAddDetail"
            v-hasPermi="['wms:product:transfer']"
          >
            <Icon class="mr-5px" icon="ep:plus" /> 新增分配
          </el-button>
        </div>
      </div>
    </div>

    <el-table :data="stockList" border style="width: 100%" v-loading="loading" class="mb-15px">
      <el-table-column label="序号" type="index" width="60" align="center" />
      <el-table-column label="所属项目" min-width="180">
        <template #default="{ row }">
          <el-tag v-if="!row.projectId || row.projectId === 0" type="info">未分配</el-tag>
          <span v-else>{{ row.projectName || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="项目编号" prop="projectCode" width="150" />
      <el-table-column label="库存数量" width="180" align="right">
        <template #default="{ row, $index }">
          <template v-if="editingIndex === $index">
            <el-input-number
              v-model="row.stockQty"
              :min="getMinStockQty(row, $index)"
              :max="getMaxStockQty(row, $index)"
              :precision="3"
              :controls="false"
              size="small"
              class="!w-120px"
              @change="handleStockQtyChange(row, $index)"
            />
          </template>
          <span v-else class="font-bold">{{ row.stockQty || 0 }}</span>
        </template>
      </el-table-column>
      <el-table-column label="单位" width="80" align="center">
        {{ productData.unitName || '-' }}
      </el-table-column>
      <el-table-column label="操作" width="150" align="center">
        <template #default="{ row, $index }">
          <template v-if="editingIndex === $index">
            <el-button type="success" size="small" link @click="handleSaveRow(row, $index)">保存</el-button>
            <el-button size="small" link @click="handleCancelEdit(row, $index)">取消</el-button>
          </template>
          <template v-else>
            <el-button
              v-if="row.projectId && row.projectId > 0"
              type="primary"
              size="small"
              link
              @click="handleEditRow(row, $index)"
              v-hasPermi="['wms:product:transfer']"
            >
              编辑
            </el-button>
            <el-button
              v-if="row.projectId && row.projectId > 0"
              type="danger"
              size="small"
              link
              @click="handleDeleteRow(row, $index)"
              v-hasPermi="['wms:product:transfer']"
            >
              删除
            </el-button>
            <span v-if="!row.projectId || row.projectId === 0" class="text-gray-400 text-sm">-</span>
          </template>
        </template>
      </el-table-column>
    </el-table>

    <el-alert
      v-if="editTips"
      :title="editTips"
      :type="editTipsType"
      :closable="false"
      show-icon
      class="mb-15px"
    />

    <template #footer>
      <div class="flex justify-between">
        <el-button @click="dialogVisible = false">关 闭</el-button>
      </div>
    </template>
  </Dialog>

  <!-- 新增分配弹窗 -->
  <Dialog title="新增分配" v-model="addDialogVisible" width="500px">
    <el-form ref="addFormRef" :model="addFormData" :rules="addFormRules" label-width="100px">
      <el-form-item label="产品名称">
        <span class="text-primary font-bold">{{ productData.name }}</span>
      </el-form-item>
      <el-form-item label="未分配库存">
        <span class="text-success font-bold">{{ currentUnallocatedStock }}</span>
        {{ productData.unitName }}
      </el-form-item>
      <el-form-item label="目标项目" prop="projectId">
        <el-select v-model="addFormData.projectId" placeholder="请选择目标项目" class="!w-full" filterable>
          <el-option
            v-for="project in availableProjects"
            :key="project.id"
            :label="project.name"
            :value="project.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="分配数量" prop="stockQty">
        <el-input-number
          v-model="addFormData.stockQty"
          :min="0"
          :max="currentUnallocatedStock"
          :precision="3"
          controls-position="right"
          class="!w-full"
          placeholder="最大可分配数量"
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="addDialogVisible = false">取 消</el-button>
      <el-button type="primary" @click="handleSubmitAddDetail" :loading="addLoading">确 定</el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts">
import { ProductVO, ProductStockItem, getProductStockList, saveProductStock, deleteProductStock } from '@/api/wms/product'
import { projectApi } from '@/api/wms/project'
import { QuestionFilled } from '@element-plus/icons-vue'

const message = useMessage()
const dialogVisible = ref(false)
const loading = ref(false)
const saving = ref(false)
const productData = ref<ProductVO>({} as ProductVO)
const stockList = ref<ProductStockItem[]>([])
const editingIndex = ref<number>(-1)
const originalData = ref<any[]>([])
const editTips = ref<string>('')
const editTipsType = ref<'warning' | 'info'>('warning')

const addDialogVisible = ref(false)
const addLoading = ref(false)
const addFormRef = ref()
const addFormData = ref({
  projectId: undefined as number | undefined,
  stockQty: 0 as number
})
const availableProjects = ref<any[]>([])

const addFormRules = reactive({
  projectId: [{ required: true, message: '目标项目不能为空', trigger: 'change' }],
  stockQty: [
    { required: true, message: '分配数量不能为空', trigger: 'blur' },
    {
      validator: (rule: any, value: any, callback: any) => {
        if (addFormData.value.stockQty > currentUnallocatedStock.value) {
          callback(new Error(`分配数量不能超过未分配库存（${currentUnallocatedStock.value}）`))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
})

const totalDetailStock = computed(() => {
  return stockList.value.reduce((sum, item) => sum + (item.stockQty || 0), 0)
})

const currentUnallocatedStock = computed(() => {
  const unallocated = stockList.value.find(item => !item.projectId || item.projectId === 0)
  return unallocated?.stockQty || 0
})

const getMinStockQty = (row: ProductStockItem, index: number) => {
  const unallocatedStock = currentUnallocatedStock.value
  const originalQty = originalData.value[index]?.stockQty || 0
  const increaseQty = (row.stockQty || 0) - originalQty

  if (increaseQty > 0) {
    return (row.stockQty || 0) - Math.min(unallocatedStock, increaseQty)
  }
  return 0
}

const getMaxStockQty = (row: ProductStockItem, index: number) => {
  const unallocatedStock = currentUnallocatedStock.value
  const originalQty = originalData.value[index]?.stockQty || 0
  const increaseQty = (row.stockQty || 0) - originalQty

  if (increaseQty > 0 && unallocatedStock > 0) {
    return originalQty + unallocatedStock
  }
  return undefined
}

const handleStockQtyChange = (row: ProductStockItem, index: number) => {
  updateEditTips(row, index)
}

const updateEditTips = (row: ProductStockItem, index: number) => {
  const unallocatedStock = currentUnallocatedStock.value
  const originalQty = originalData.value[index]?.stockQty || 0
  const currentQty = row.stockQty || 0
  const change = currentQty - originalQty

  if (change > 0) {
    if (unallocatedStock >= change) {
      editTips.value = `将从未分配库存减少 ${change.toFixed(3)} ${productData.value.unitName}`
      editTipsType.value = 'warning'
    } else {
      editTips.value = `未分配库存不足（当前 ${unallocatedStock.toFixed(3)}），最多只能增加 ${unallocatedStock.toFixed(3)} ${productData.value.unitName}`
      editTipsType.value = 'warning'
    }
  } else if (change < 0) {
    editTips.value = `将减少的 ${Math.abs(change).toFixed(3)} ${productData.value.unitName} 加回未分配库存`
    editTipsType.value = 'info'
  } else {
    editTips.value = ''
  }
}

const open = async (product: ProductVO) => {
  dialogVisible.value = true
  productData.value = product
  editingIndex.value = -1
  editTips.value = ''
  await getStockList(product.id!)
}

const getStockList = async (productId: number) => {
  loading.value = true
  try {
    const data = await getProductStockList(productId)
    stockList.value = data || []
    originalData.value = JSON.parse(JSON.stringify(data || []))
  } catch {
    stockList.value = []
    originalData.value = []
  } finally {
    loading.value = false
  }
}

const handleEditRow = (row: ProductStockItem, index: number) => {
  editingIndex.value = index
  editTips.value = ''
}

const handleCancelEdit = (row: ProductStockItem, index: number) => {
  const original = originalData.value[index]
  if (original) {
    row.stockQty = original.stockQty
  }
  editingIndex.value = -1
  editTips.value = ''
}

const handleSaveRow = async (row: ProductStockItem, index: number) => {
  const unallocatedStock = currentUnallocatedStock.value
  const originalQty = originalData.value[index]?.stockQty || 0
  const currentQty = row.stockQty || 0
  const change = currentQty - originalQty

  if (change > 0 && change > unallocatedStock) {
    message.error('未分配库存不足，无法增加库存')
    return
  }

  saving.value = true
  try {
    await saveProductStock({
      id: row.id,
      productId: productData.value.id!,
      projectId: row.projectId!,
      stockQty: currentQty
    })

    editingIndex.value = -1
    editTips.value = ''

    await getStockList(productData.value.id!)
    await refreshProductList()

    if (change > 0) {
      message.success(`保存成功，已从未分配库存扣除 ${change.toFixed(3)} ${productData.value.unitName}`)
    } else if (change < 0) {
      message.success(`保存成功，已将 ${Math.abs(change).toFixed(3)} ${productData.value.unitName} 加回未分配库存`)
    } else {
      message.success('保存成功')
    }
  } catch (error: any) {
    message.error(error.message || '保存失败')
  } finally {
    saving.value = false
  }
}

const handleDeleteRow = async (row: ProductStockItem, index: number) => {
  const deleteQty = row.stockQty || 0

  try {
    await message.confirm(
      `确定要删除 "${row.projectName || '该项目'}" 的库存明细吗？\n\n删除后 ${deleteQty.toFixed(3)} ${productData.value.unitName} 将自动加回未分配库存（逻辑删除）。`,
      '删除确认',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    saving.value = true
    try {
      await deleteProductStock(row.id!)

      await getStockList(productData.value.id!)
      await refreshProductList()

      message.success(`删除成功，${deleteQty.toFixed(3)} ${productData.value.unitName} 已加回未分配库存`)
    } catch (error: any) {
      message.error(error.message || '删除失败')
    } finally {
      saving.value = false
    }
  } catch {
    // 用户取消
  }
}

const handleAddDetail = async () => {
  addDialogVisible.value = true
  addFormData.value = {
    projectId: undefined,
    stockQty: 0
  } as any

  try {
    const data = await projectApi.getProjectSimpleList()
    availableProjects.value = data || []
  } catch {
    availableProjects.value = []
  }
}

const handleSubmitAddDetail = async () => {
  if (!addFormRef.value) return

  await addFormRef.value.validate(async (valid: boolean) => {
    if (!valid) return

    if (addFormData.value.stockQty > currentUnallocatedStock.value) {
      message.error('分配数量不能超过未分配库存')
      return
    }

    addLoading.value = true
    try {
      const addQty = addFormData.value.stockQty
      const selectedProject = availableProjects.value.find(p => p.id === addFormData.value.projectId)

      await saveProductStock({
        productId: productData.value.id!,
        projectId: addFormData.value.projectId,
        stockQty: addQty
      })

      addDialogVisible.value = false
      await getStockList(productData.value.id!)
      await refreshProductList()

      message.success(`新增成功，已将 ${addQty.toFixed(3)} ${productData.value.unitName} 分配到【${selectedProject?.name || '项目'}】`)
    } catch (error: any) {
      message.error(error.message || '新增失败')
    } finally {
      addLoading.value = false
    }
  })
}

const refreshProductList = async () => {
  const event = new CustomEvent('product-list-refresh')
  window.dispatchEvent(event)
}

defineExpose({ open })
</script>

<style scoped>
.cursor-pointer {
  cursor: pointer;
}
</style>
