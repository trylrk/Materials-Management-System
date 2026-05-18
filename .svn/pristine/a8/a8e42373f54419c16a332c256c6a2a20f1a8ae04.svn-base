<template>
  <Dialog title="借用记录" v-model="visible" width="800px">
    <el-table :data="list" v-loading="loading" max-height="400">
      <el-table-column label="项目" align="center" prop="projectName" />
      <el-table-column label="工具名称" align="center" prop="toolName" />
      <el-table-column label="借用人" align="center" prop="borrowerName" />
      <el-table-column label="借出数量" align="center" prop="borrowNum" />
      <el-table-column label="借出时间" align="center" prop="borrowTime">
        <template #default="{ row }">
          {{ formatDate(row.borrowTime) }}
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center">
        <template #default="{ row }">
          <el-tag v-if="row.returned === 1" type="success">已归还</el-tag>
          <el-tag v-else type="warning">未归还</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="归还时间" align="center" prop="returnTime">
        <template #default="{ row }">
          {{ formatDate(row.returnTime) }}
        </template>
      </el-table-column>
      <template #empty>
        <el-empty v-if="!loading && list.length === 0" description="暂无借还记录" />
      </template>
    </el-table>
  </Dialog>
</template>

<script setup lang="ts">
import { Dialog } from '@/components/Dialog'
import { ElEmpty } from 'element-plus'
import { ToolBorrowApi } from '@/api/wms/toolborrow'
import { formatDate } from '@/utils/formatTime'

const visible = ref(false)
const loading = ref(false)
const list = ref<any[]>([])

const open = async (toolId: number) => {
  visible.value = true
  loading.value = true
  list.value = []
  try {
    const res = await ToolBorrowApi.getToolBorrowPage({ toolId, pageNo: 1, pageSize: 100 })
    list.value = (res.list || []).sort((a, b) => {
      if (a.returned !== b.returned) return a.returned - b.returned
      return new Date(b.borrowTime).getTime() - new Date(a.borrowTime).getTime()
    })
  } finally {
    loading.value = false
  }
}

defineExpose({ open })
</script>
