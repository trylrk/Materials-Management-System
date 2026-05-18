<template>
  <Dialog title="材料盘点详情" v-model="dialogVisible" width="900px">
    <el-descriptions :column="2" border>
      <el-descriptions-item label="盘点单号">
        {{ detailData.checkNo || '-' }}
      </el-descriptions-item>
      <el-descriptions-item label="盘点时间">
        {{ formatDate(detailData.checkDate, 'YYYY-MM-DD') }}
      </el-descriptions-item>
      <el-descriptions-item label="状态">
        <el-tag v-if="detailData.bizStatus === 0" type="info">草稿</el-tag>
        <el-tag v-else-if="detailData.bizStatus === 1" type="success">已确认</el-tag>
        <el-tag v-else-if="detailData.bizStatus === 2" type="danger">已作废</el-tag>
        <el-tag v-else type="info">未知</el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="创建人">
        {{ detailData.creatorName || '-' }}
      </el-descriptions-item>
      <el-descriptions-item label="创建时间">
        {{ formatDate(detailData.createTime) }}
      </el-descriptions-item>
      <el-descriptions-item label="确认时间" v-if="detailData.bizStatus === 1">
        {{ formatDate(detailData.confirmTime) }}
      </el-descriptions-item>
      <el-descriptions-item label="作废时间" v-if="detailData.bizStatus === 2">
        {{ formatDate(detailData.cancelTime) }}
      </el-descriptions-item>
      <el-descriptions-item label="备注" :span="2">
        {{ detailData.remark || '-' }}
      </el-descriptions-item>
    </el-descriptions>

    <el-divider />

    <div class="mb-10px font-bold">盘点明细</div>
    <el-table :data="detailData.items" border stripe :show-overflow-tooltip="true">
      <el-table-column label="材料名称" align="center" prop="materialName" min-width="150" />
      <el-table-column label="规格" align="center" min-width="160">
        <template #default="{ row }">
          <span v-if="row.materialSpec1">{{ row.materialSpec1 }}</span>
          <span v-if="row.materialSpec2"> * {{ row.materialSpec2 }}</span>
          <span v-if="row.materialSpec3"> * {{ row.materialSpec3 }}</span>
          <span v-if="!row.materialSpec1 && !row.materialSpec2 && !row.materialSpec3">-</span>
        </template>
      </el-table-column>
      <el-table-column label="单位" align="center" prop="materialUnitName" min-width="80" />
      <el-table-column label="账面数量" align="center" prop="bookQty" min-width="100" />
      <el-table-column label="实际数量" align="center" prop="actualQty" min-width="100" />
      <el-table-column label="差异数量" align="center" prop="deltaQty" min-width="100">
        <template #default="{ row }">
          <span :class="getDiffClass(row.deltaQty)">
            {{ getDiffText(row.deltaQty) }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="remark" min-width="150">
        <template #default="{ row }">
          {{ row.remark || '-' }}
        </template>
      </el-table-column>
    </el-table>
  </Dialog>
</template>

<script setup lang="ts">
import { MaterialCheckVO, getMaterialCheck } from '@/api/wms/materialCheck'
import { formatDate } from '@/utils/formatTime'

const dialogVisible = ref(false)
const detailData = ref<MaterialCheckVO>({})
const detailLoading = ref(false)

const getDiffText = (diffQty: number | undefined) => {
  if (diffQty === undefined || diffQty === null) return '-'
  if (diffQty > 0) return `+${diffQty.toFixed(2)}`
  return diffQty.toFixed(2)
}

const getDiffClass = (diffQty: number | undefined) => {
  if (diffQty === undefined || diffQty === null) return ''
  if (diffQty > 0) return 'text-success'
  if (diffQty < 0) return 'text-danger'
  return ''
}

const open = async (row: MaterialCheckVO) => {
  dialogVisible.value = true
  detailLoading.value = true
  try {
    detailData.value = await getMaterialCheck(row.id as number)
  } finally {
    detailLoading.value = false
  }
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
