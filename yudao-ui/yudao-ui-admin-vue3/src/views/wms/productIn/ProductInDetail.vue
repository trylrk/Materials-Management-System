<template>
  <Dialog title="入库单详情" v-model="dialogVisible" width="800px">
    <el-descriptions :column="2" border>
      <el-descriptions-item label="入库单号">{{ detailData.inNo || '-' }}</el-descriptions-item>
      <el-descriptions-item label="入库日期">{{ detailData.inTime ? formatDate(detailData.inTime) : '-' }}</el-descriptions-item>
      <el-descriptions-item label="入库类型">
        <el-tag :type="getInTypeTag(detailData.inType)">{{ getInTypeLabel(detailData.inType) }}</el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="所属项目">{{ detailData.projectName || '未分配' }}</el-descriptions-item>
      <el-descriptions-item label="状态">
        <el-tag :type="getStatusTag(detailData.status)">{{ getStatusLabel(detailData.status) }}</el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="创建时间">{{ detailData.createTime ? formatDate(detailData.createTime) : '-' }}</el-descriptions-item>
      <el-descriptions-item label="备注" :span="2">{{ detailData.remark || '-' }}</el-descriptions-item>
    </el-descriptions>

    <el-divider>入库明细</el-divider>

    <el-table v-if="detailData.items && detailData.items.length" :data="detailData.items" border>
      <el-table-column label="产品名称" prop="productName" />
      <el-table-column label="规格" prop="spec1">
        <template #default="{ row }">
          {{ [row.spec1, row.spec2, row.spec3].filter(Boolean).join(' * ') || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="单位" prop="unitName" align="center" />
      <el-table-column label="入库数量" prop="inQty" align="center" />
      <el-table-column label="所属项目" prop="projectName">
        <template #default="{ row }">
          {{ row.projectName || '未分配' }}
        </template>
      </el-table-column>
      <el-table-column label="备注" prop="remark" />
    </el-table>
    <el-empty v-else description="暂无入库明细" />

    <template #footer>
      <el-button @click="dialogVisible = false">关 闭</el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts">
import { ProductInVO } from '@/api/wms/productIn'
import { formatDate } from '@/utils/formatTime'

const dialogVisible = ref(false)
const detailData = ref<ProductInVO>({
  items: []
})

const getInTypeLabel = (type?: number) => {
  const map: any = { 1: '采购入库', 2: '生产入库', 3: '退货入库' }
  return type !== undefined ? (map[type] || '-') : '-'
}

const getInTypeTag = (type?: number) => {
  const map: any = { 1: 'success', 2: 'primary', 3: 'warning' }
  return type !== undefined ? (map[type] || 'info') : 'info'
}

const getStatusLabel = (status?: number) => {
  const map: any = { 0: '草稿', 1: '已确认', 2: '已作废' }
  return status !== undefined ? (map[status] || '-') : '-'
}

const getStatusTag = (status?: number) => {
  const map: any = { 0: 'info', 1: 'success', 2: 'danger' }
  return status !== undefined ? (map[status] || 'info') : 'info'
}

const open = (row: ProductInVO) => {
  dialogVisible.value = true
  detailData.value = { ...row }
}

defineExpose({ open })
</script>
