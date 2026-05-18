<template>
  <Dialog title="出库审核" v-model="dialogVisible" width="1100px">
    <el-form label-width="110px" v-loading="loading">
      <el-row :gutter="20">
        <el-col :span="8">
          <el-form-item label="出库单号">
            <el-input :model-value="detailData.outNo || ''" disabled />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="出库日期">
            <el-input :model-value="formatDateText(detailData.outDate)" disabled />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="项目名称">
            <el-input :model-value="detailData.projectName || ''" disabled />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="8">
          <el-form-item label="项目编号">
            <el-input :model-value="detailData.projectCode || ''" disabled />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="创建人">
            <el-input :model-value="detailData.creatorName || detailData.creator || ''" disabled />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="创建时间">
            <el-input
              :model-value="formatDateText(detailData.createTime, 'YYYY-MM-DD HH:mm:ss')"
              disabled
            />
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="备注">
        <el-input :model-value="detailData.remark || ''" type="textarea" :rows="2" disabled />
      </el-form-item>

      <el-form-item label="出库明细">
        <div class="w-full">
          <el-table :data="detailData.items || []" border stripe>
            <el-table-column label="类型" align="center" width="100">
              <template #default="{ row }">
                <el-tag :type="row.itemType === 'product' ? 'primary' : 'success'">
                  {{ row.itemType === 'product' ? '产品' : '材料' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="名称" prop="itemName" min-width="180" />
            <el-table-column label="规格" min-width="180">
              <template #default="{ row }">
                {{ [row.itemSpec1, row.itemSpec2, row.itemSpec3].filter(Boolean).join(' * ') || '-' }}
              </template>
            </el-table-column>
            <el-table-column label="单位" prop="itemUnitName" width="100" />
            <el-table-column label="出库数量" align="center" width="120">
              <template #default="{ row }">
                {{ row.outQty ?? '-' }}
              </template>
            </el-table-column>
            <el-table-column label="备注" prop="remark" min-width="180" show-overflow-tooltip />
          </el-table>
        </div>
      </el-form-item>

      <el-form-item label="审核意见">
        <el-input
          v-model="reviewComment"
          type="textarea"
          :rows="4"
          placeholder="请输入审核意见"
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button
        v-if="hasApprovePerm"
        type="success"
        :loading="actionLoading"
        @click="handleApprove"
      >
        通过
      </el-button>
      <el-button
        v-if="hasRejectPerm"
        type="danger"
        :loading="actionLoading"
        @click="handleReject"
      >
        驳回
      </el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts">
import { ElMessage } from 'element-plus'
import {
  approveProjectOut,
  getProjectOut,
  rejectProjectOut,
  type ProjectOutVO
} from '@/api/wms/projectOut'
import { formatDate } from '@/utils/formatTime'
import { checkPermi } from '@/utils/permission'

const emit = defineEmits(['success'])
const message = useMessage()

const dialogVisible = ref(false)
const loading = ref(false)
const actionLoading = ref(false)
const currentId = ref<number>()
const reviewComment = ref('')
const detailData = ref<Partial<ProjectOutVO>>({})
const hasApprovePerm = computed(() => checkPermi(['wms:projectOut:approve']))
const hasRejectPerm = computed(() => checkPermi(['wms:projectOut:reject']))

const formatDateText = (value?: string | number | Date, pattern = 'YYYY-MM-DD') => {
  return value ? formatDate(value, pattern) : ''
}

const open = async (id: number) => {
  dialogVisible.value = true
  currentId.value = id
  reviewComment.value = ''
  detailData.value = {}
  loading.value = true
  try {
    detailData.value = await getProjectOut(id)
  } finally {
    loading.value = false
  }
}

const handleApprove = async () => {
  if (!currentId.value) return
  actionLoading.value = true
  try {
    await approveProjectOut({
      id: currentId.value,
      reviewComment: reviewComment.value.trim()
    })
    ElMessage.success('审核通过成功')
    dialogVisible.value = false
    emit('success')
  } finally {
    actionLoading.value = false
  }
}

const handleReject = async () => {
  if (!currentId.value) return
  const comment = reviewComment.value.trim()
  if (!comment) {
    message.warning('驳回时请输入审核意见')
    return
  }
  actionLoading.value = true
  try {
    await rejectProjectOut({
      id: currentId.value,
      reviewComment: comment
    })
    ElMessage.success('驳回成功')
    dialogVisible.value = false
    emit('success')
  } finally {
    actionLoading.value = false
  }
}

defineExpose({ open })
</script>
