<template>
  <Dialog title="材料入库详情" v-model="dialogVisible" width="800px">
    <div v-loading="loading">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="入库单号">{{ detailData.inNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="入库日期">{{ detailData.inDate ? formatDate(detailData.inDate, 'YYYY-MM-DD') : '-' }}</el-descriptions-item>
        <el-descriptions-item label="单据状态">
          <el-tag :type="getBizStatusTag(detailData.bizStatus)">{{ getBizStatusLabel(detailData.bizStatus) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建者">{{ detailData.creatorName || detailData.creator || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detailData.createTime ? formatDate(detailData.createTime) : '-' }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ detailData.updateTime ? formatDate(detailData.updateTime) : '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detailData.remark || '-' }}</el-descriptions-item>
      </el-descriptions>

      <el-divider>入库明细</el-divider>

      <el-table v-if="detailData.items && detailData.items.length" :data="detailData.items" border stripe>
        <el-table-column label="材料名称" prop="materialName" min-width="150" />
        <el-table-column label="规格" min-width="120">
          <template #default="{ row }">
            {{ row.materialSpec1 }} / {{ row.materialSpec2 }} / {{ row.materialSpec3 }}
          </template>
        </el-table-column>
        <el-table-column label="单位" prop="materialUnitName" align="center" min-width="80" />
        <el-table-column label="入库数量" prop="inQty" align="center" min-width="100" />
        <el-table-column label="备注" prop="remark" min-width="150" />
      </el-table>
      <el-empty v-else-if="!loading" description="暂无入库明细" />
    </div>

    <template #footer>
      <el-button @click="dialogVisible = false">关 闭</el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts">
import { getMaterialIn, MaterialInVO } from '@/api/wms/materialIn'
import { formatDate } from '@/utils/formatTime'

const dialogVisible = ref(false)
const loading = ref(false)
const detailData = ref<MaterialInVO>({
  id: undefined,
  inNo: '',
  inDate: undefined,
  remark: '',
  items: []
})

const getBizStatusLabel = (status?: number) => {
  const map: any = { 0: '草稿', 1: '已确认', 2: '已作废' }
  return status !== undefined ? (map[status] || '-') : '-'
}

const getBizStatusTag = (status?: number) => {
  const map: any = { 0: 'info', 1: 'success', 2: 'danger' }
  return status !== undefined ? (map[status] || 'info') : 'info'
}

/** 打开弹窗并加载详情 */
const open = async (row: any) => {
  dialogVisible.value = true
  if (!row.id) return
  
  loading.value = true
  try {
    detailData.value = await getMaterialIn(row.id)
  } finally {
    loading.value = false
  }
}

defineExpose({ open })
</script>

