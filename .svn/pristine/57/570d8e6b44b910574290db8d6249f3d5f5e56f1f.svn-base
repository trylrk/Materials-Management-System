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

const loading = ref(false)
const stockList = ref<ProductStockItem[]>([])
const productUnitName = computed(() => props.product?.unitName || '')

const loadStockList = async () => {
  if (!props.product?.id) return

  loading.value = true
  try {
    const data = await getProductStockDetail(props.product.id)
    stockList.value = data || []
  } catch {
    stockList.value = []
  } finally {
    loading.value = false
  }
}

watch(() => props.product?.id, () => {
  loadStockList()
}, { immediate: true })
</script>

<style scoped>
.product-stock-detail-simple {
  padding: 10px;
  background-color: #f5f7fa;
  border-radius: 4px;
}
</style>
