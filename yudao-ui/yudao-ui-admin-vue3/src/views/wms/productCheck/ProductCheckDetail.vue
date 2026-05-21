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
    <el-table :data="detailData.items" border :show-overflow-tooltip="true" :row-key="(row: any) => row.id" :expand-row-keys="expandedRowKeys" @expand-change="handleExpandChange" class="detail-table">
      <el-table-column type="expand" width="40">
        <template #default="{ row }">
          <div v-if="expandedRowKeys.includes(row.id) && row.stockDetails && row.stockDetails.length > 0" class="p-10px bg-gray-light">
            <el-table :data="row.stockDetails" border size="small" class="sub-table">
              <el-table-column label="所属项目" min-width="100">
                <template #default="{ row: detailRow }">
                  <el-tag v-if="!detailRow.projectId || detailRow.projectId === 0" type="info">未分配</el-tag>
                  <span v-else>{{ detailRow.projectName || '-' }}</span>
                </template>
              </el-table-column>
              <el-table-column label="账面库存" prop="stockQty" width="80" align="right">
                <template #default="{ row: detailRow }">
                  <span class="font-bold">{{ detailRow.stockQty || 0 }}</span>
                </template>
              </el-table-column>
              <el-table-column label="实际数量" prop="actualQty" width="70" align="center">
                <template #default="{ row: detailRow }">
                  {{ detailRow.actualQty ?? 0 }}
                </template>
              </el-table-column>
              <el-table-column label="差异数量" width="70" align="center">
                <template #default="{ row: detailRow }">
                  <span :class="getDetailDiffClass((detailRow.actualQty || 0) - (detailRow.stockQty || 0))">
                    {{ getDetailDiffText((detailRow.actualQty || 0) - (detailRow.stockQty || 0)) }}
                  </span>
                </template>
              </el-table-column>
            </el-table>
          </div>
          <div v-else-if="expandedRowKeys.includes(row.id)" class="p-10px bg-gray-light text-gray-400">
            暂无明细数据
          </div>
        </template>
      </el-table-column>
      <el-table-column label="产品名称" align="center" prop="productName" min-width="100" />
      <el-table-column label="规格" align="center" width="90">
        <template #default="{ row }">
          <span v-if="row.spec1">{{ row.spec1 }}</span>
          <span v-if="row.spec2"> * {{ row.spec2 }}</span>
          <span v-if="row.spec3"> * {{ row.spec3 }}</span>
          <span v-if="!row.spec1 && !row.spec2 && !row.spec3">-</span>
        </template>
      </el-table-column>
      <el-table-column label="单位" align="center" prop="unitName" width="60" />
      <el-table-column label="账面数量" align="center" prop="bookQty" width="70" />
      <el-table-column label="实际数量" align="center" prop="actualQty" width="70" />
      <el-table-column label="差异数量" align="center" prop="deltaQty" width="70">
        <template #default="{ row }">
          <span :class="getDiffClass(row.deltaQty)">
            {{ getDiffText(row.deltaQty) }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="remark" width="70">
        <template #default="{ row }">
          {{ row.remark || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="80" align="center" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="toggleItemDetail(row)">
            <Icon :icon="expandedRowKeys.includes(row.id) ? 'ep:arrow-up' : 'ep:view'" />
            {{ expandedRowKeys.includes(row.id) ? '收起' : '明细' }}
          </el-button>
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
const expandedRowKeys = ref<number[]>([])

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

const getDetailDiffText = (diff: number) => {
  if (diff > 0) return `+${diff.toFixed(2)}`
  return diff.toFixed(2)
}

const getDetailDiffClass = (diff: number) => {
  if (diff > 0) return 'text-success'
  if (diff < 0) return 'text-danger'
  return ''
}

const toggleItemDetail = (row: any) => {
  if (!row?.id) return

  if (expandedRowKeys.value.includes(row.id)) {
    expandedRowKeys.value = expandedRowKeys.value.filter(key => key !== row.id)
  } else {
    expandedRowKeys.value.push(row.id)
  }
}

const handleExpandChange = (row: any, expanded: boolean) => {
  if (!row?.id) return

  if (expanded && !expandedRowKeys.value.includes(row.id)) {
    expandedRowKeys.value.push(row.id)
  } else if (!expanded) {
    expandedRowKeys.value = expandedRowKeys.value.filter(key => key !== row.id)
  }
}

const open = (row: ProductCheckVO) => {
  dialogVisible.value = true
  detailData.value = { ...row }
  expandedRowKeys.value = []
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
:deep(.detail-table) {
  table-layout: fixed;
  width: 100% !important;
}
:deep(.detail-table .el-table__header-wrapper) {
  width: 100% !important;
}
:deep(.detail-table .el-table__body-wrapper) {
  overflow-x: hidden !important;
}
:deep(.sub-table) {
  table-layout: fixed;
}
</style>
