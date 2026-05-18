<template>
  <Dialog title="材料出库单详情" v-model="dialogVisible" width="900px">
    <el-descriptions :column="3" border v-loading="loading">
      <el-descriptions-item label="出库单号">{{ detailData.outNo }}</el-descriptions-item>
      <el-descriptions-item label="出库日期">
        {{ formatDate(detailData.outDate) }}
      </el-descriptions-item>
      <el-descriptions-item label="出库方式">
        <el-tag :type="detailData.outMode === 2 ? 'warning' : 'info'">
          {{ detailData.outMode === 2 ? '按产品领料' : '单独出库' }}
        </el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="项目名称">{{ detailData.projectName }}</el-descriptions-item>
      <el-descriptions-item label="业务状态">
        <el-tag v-if="detailData.bizStatus === 0" type="info">草稿</el-tag>
        <el-tag v-else-if="detailData.bizStatus === 1" type="success">已确认</el-tag>
        <el-tag v-else-if="detailData.bizStatus === 2" type="danger">已作废</el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="单据状态">
        <el-tag :type="detailData.status === 1 ? 'success' : 'danger'">
          {{ detailData.status === 1 ? '启用' : '禁用' }}
        </el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="备注" :span="3">{{ detailData.remark || '-' }}</el-descriptions-item>
      <el-descriptions-item label="创建人">{{ detailData.creatorName }}</el-descriptions-item>
      <el-descriptions-item label="创建时间">{{ formatDate(detailData.createTime) }}</el-descriptions-item>
      <el-descriptions-item label="最后更新">{{ formatDate(detailData.updateTime) }}</el-descriptions-item>
    </el-descriptions>

    <h3 class="mt-20px mb-10px">出库明细</h3>
    <el-table :data="detailData.items" border stripe>
      <el-table-column label="材料名称" prop="materialName" min-width="150" />
      <el-table-column label="规格" min-width="150">
        <template #default="{ row }">
          {{ [row.materialSpec1, row.materialSpec2, row.materialSpec3].filter(Boolean).join(' * ') || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="出库数量" prop="outQty" width="120">
        <template #default="{ row }"> {{ row.outQty }} {{ row.materialUnitName }} </template>
      </el-table-column>
      <el-table-column label="备注" prop="remark" min-width="150" show-overflow-tooltip />
    </el-table>

    <template #footer>
      <el-button @click="dialogVisible = false">关 闭</el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts">
import { materialOutApi, MaterialOutVO } from '@/api/wms/materialOut'
import { formatDate } from '@/utils/formatTime'

const dialogVisible = ref(false)
const loading = ref(false)
const detailData = ref<Partial<MaterialOutVO>>({})

/** 打开弹窗 */
const open = async (id: number) => {
  dialogVisible.value = true
  loading.value = true
  try {
    detailData.value = await materialOutApi.getMaterialOut(id)
  } finally {
    loading.value = false
  }
}

defineExpose({ open })
</script>
