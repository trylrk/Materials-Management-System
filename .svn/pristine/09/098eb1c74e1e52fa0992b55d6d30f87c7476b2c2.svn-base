<template>
  <div class="product-stock-detail-simple">
    <el-table :data="stockList" border style="width: 100%" v-loading="loading" size="small">
      <el-table-column label="序号" type="index" width="60" align="center" />
      <el-table-column label="所属项目" min-width="150">
        <template #default="{ row }">
          <el-tag v-if="!row.projectId || row.projectId === 0" type="info">未分配</el-tag>
          <span v-else>{{ row.projectName || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="项目编号" prop="projectCode" min-width="120" />
      <el-table-column label="库存数量" prop="stockQty" min-width="100" align="right">
        <template #default="{ row }">
          <span class="font-bold">{{ row.stockQty || 0 }}</span>
        </template>
      </el-table-column>
      <el-table-column label="实际数量" prop="actualQty" min-width="120" align="center">
        <template #default="{ row }">
          <el-input-number
            v-model="row.actualQty"
            :min="0"
            :precision="2"
            controls-position="right"
            size="small"
            class="!w-full"
            @change="handleActualQtyChange(row)"
          />
        </template>
      </el-table-column>
      <el-table-column label="差异数量" width="100" align="center">
        <template #default="{ row }">
          <span :class="getDiffClass((row.actualQty || 0) - (row.stockQty || 0))">
            {{ getDiffText((row.actualQty || 0) - (row.stockQty || 0)) }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="单位" width="70" align="center">
        {{ productUnitName || '-' }}
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup lang="ts">
import { getProductStockDetail, ProductStockItem } from '@/api/wms/product'
import { ProductVO } from '@/api/wms/product'

const props = defineProps<{
  product: ProductVO
}>()

const emit = defineEmits(['update'])

const loading = ref(false)
const stockList = ref<ProductStockItem[]>([])
const productUnitName = computed(() => props.product?.unitName || '')

const loadStockList = async () => {
  if (!props.product?.id) return

  loading.value = true
  try {
    const data = await getProductStockDetail(props.product.id)
    stockList.value = (data || []).map((item: ProductStockItem) => {
      const stockQty = item.stockQty ?? 0
      return {
        ...item,
        stockQty,
        actualQty: item.actualQty !== undefined ? item.actualQty : stockQty
      }
    })
  } catch {
    stockList.value = []
  } finally {
    loading.value = false
  }
}

watch(() => props.product?.id, () => {
  loadStockList()
}, { immediate: true })

const handleActualQtyChange = (row: ProductStockItem) => {
  if (row.actualQty === undefined || row.actualQty === null) {
    row.actualQty = row.stockQty || 0
  }
  emit('update')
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

const getTotalActualQty = () => {
  return stockList.value.reduce((sum, item) => sum + (item.actualQty || 0), 0)
}

defineExpose({ stockList, getTotalActualQty })
</script>

<style scoped>
.product-stock-detail-simple {
  padding: 10px;
  background-color: #f5f7fa;
  border-radius: 4px;
}
.text-success {
  color: var(--el-color-success);
}
.text-danger {
  color: var(--el-color-danger);
}
</style>
