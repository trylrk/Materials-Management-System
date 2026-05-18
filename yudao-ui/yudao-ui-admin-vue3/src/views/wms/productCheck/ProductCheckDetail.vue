<template>
  <Dialog title="盘点详情" v-model="dialogVisible" width="900px">
    <el-descriptions :column="2" border>
      <el-descriptions-item label="盘点单号">
        {{ detailData.checkNo || '-' }}
      </el-descriptions-item>
      <el-descriptions-item label="盘点时间">
        {{ formatDate(detailData.checkDate, 'YYYY-MM-DD') }}
      </el-descriptions-item>
      <el-descriptions-item label="所属项目">
        {{ detailData.projectName || '-' }}
      </el-descriptions-item>
      <el-descriptions-item label="状态">
        <el-tag :type="getStatusTag(detailData.bizStatus)">
          {{ getStatusLabel(detailData.bizStatus) }}
        </el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="创建人">
        {{ detailData.creatorName || '-' }}
      </el-descriptions-item>
      <el-descriptions-item label="创建时间">
        {{ formatDate(detailData.createTime) }}
      </el-descriptions-item>
      <el-descriptions-item label="备注" :span="2">
        {{ detailData.remark || '-' }}
      </el-descriptions-item>
    </el-descriptions>

    <el-divider />

    <div class="mb-10px font-bold">盘点明细</div>
    <el-table :data="detailData.items" border stripe>
      <el-table-column label="产品名称" align="center" prop="productName" min-width="150" />
      <el-table-column label="规格" align="center" min-width="160">
        <template #default="{ row }">
          <span v-if="row.spec1">{{ row.spec1 }}</span>
          <span v-if="row.spec2"> * {{ row.spec2 }}</span>
          <span v-if="row.spec3"> * {{ row.spec3 }}</span>
          <span v-if="!row.spec1 && !row.spec2 && !row.spec3">-</span>
        </template>
      </el-table-column>
      <el-table-column label="单位" align="center" prop="unitName" min-width="80" />
      <el-table-column label="账面数量" align="center" prop="bookQty" min-width="100" />
      <el-table-column label="实际数量" align="center" prop="actualQty" min-width="100" />
      <el-table-column label="差异数量" align="center" prop="diffQty" min-width="100">
        <template #default="{ row }">
          <span :class="getDiffClass(row.diffQty)">
            {{ getDiffText(row.diffQty) }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="remark" min-width="120">
        <template #default="{ row }">
          {{ row.remark || '-' }}
        </template>
      </el-table-column>
    </el-table>
  </Dialog>
</template>

<script setup lang="ts">
import { ProductCheckVO } from '@/api/wms/productCheck'
import { formatDate } from '@/utils/formatTime'

const dialogVisible = ref(false)
const detailData = ref<ProductCheckVO>({})

const getStatusLabel = (status: number | undefined) => {
  const map: any = { 0: '草稿', 1: '已确认', 2: '已作废' }
  if (status === undefined) return '-'
  return map[status] || '-'
}

const getStatusTag = (status: number | undefined) => {
  const map: any = { 0: 'info', 1: 'success', 2: 'danger' }
  if (status === undefined) return 'info'
  return map[status] || 'info'
}

const getDiffText = (diffQty: number | undefined) => {
  if (diffQty === undefined || diffQty === null) return '-'
  if (diffQty > 0) return `+${diffQty}`
  return diffQty.toString()
}

const getDiffClass = (diffQty: number | undefined) => {
  if (diffQty === undefined || diffQty === null) return ''
  if (diffQty > 0) return 'text-success'
  if (diffQty < 0) return 'text-danger'
  return ''
}

const open = (row: ProductCheckVO) => {
  dialogVisible.value = true
  detailData.value = { ...row }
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
