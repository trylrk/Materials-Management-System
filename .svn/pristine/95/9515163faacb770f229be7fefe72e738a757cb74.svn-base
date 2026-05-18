<template>
  <ContentWrap>
    <el-form ref="queryFormRef" :inline="true" :model="queryParams" class="-mb-15px" label-width="80px">
      <el-form-item label="项目名称" prop="projectName">
        <el-input
          v-model="queryParams.projectName"
          class="!w-240px"
          clearable
          placeholder="请输入项目名称"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="项目编号" prop="projectCode">
        <el-input
          v-model="queryParams.projectCode"
          class="!w-240px"
          clearable
          placeholder="请输入项目编号"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="出库单号" prop="outNo">
        <el-input
          v-model="queryParams.outNo"
          class="!w-240px"
          clearable
          placeholder="请输入出库单号"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="业务状态" prop="bizStatus">
        <el-select v-model="queryParams.bizStatus" class="!w-240px" clearable placeholder="请选择业务状态">
          <el-option label="草稿" :value="0" />
          <el-option label="待审核" :value="1" />
          <el-option label="已审核" :value="2" />
          <el-option label="已驳回" :value="3" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery">
          <Icon class="mr-5px" icon="ep:search" />
          搜索
        </el-button>
        <el-button @click="handleReset">
          <Icon class="mr-5px" icon="ep:refresh" />
          重置
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list" :show-overflow-tooltip="true" :stripe="true">
      <el-table-column align="center" label="出库单号" min-width="180" prop="outNo" />
      <el-table-column align="center" label="项目名称" min-width="160" prop="projectName" />
      <el-table-column align="center" label="项目编号" min-width="140" prop="projectCode" />
      <el-table-column align="center" label="出库日期" min-width="170" prop="outDate">
        <template #default="{ row }">
          {{ row.outDate ? formatDate(row.outDate, 'YYYY-MM-DD HH:mm:ss') : '-' }}
        </template>
      </el-table-column>
      <el-table-column align="center" label="业务状态" min-width="100" prop="bizStatus">
        <template #default="{ row }">
          <el-tag :type="getStatusTag(row.bizStatus)">{{ getStatusLabel(row.bizStatus) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column align="center" label="出库明细" min-width="220">
        <template #default="{ row }">
          <span v-if="row.items && row.items.length">
            {{ row.items.map((item) => item.itemName).filter(Boolean).join('、') }}
          </span>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column align="center" label="创建人" min-width="100" prop="creatorName" />
      <el-table-column align="center" label="创建时间" min-width="170" prop="createTime">
        <template #default="{ row }">
          {{ row.createTime ? formatDate(row.createTime) : '-' }}
        </template>
      </el-table-column>
      <el-table-column
        v-if="hasReviewActionPerm"
        align="center"
        fixed="right"
        label="操作"
        width="120"
      >
        <template #default="{ row }">
          <el-button v-if="row.bizStatus === 1" link type="primary" @click="openReviewDialog(row.id!)">
            审核
          </el-button>
          <span v-else>-</span>
        </template>
      </el-table-column>
    </el-table>

    <Pagination
      v-model:page="queryParams.pageNo"
      v-model:limit="queryParams.pageSize"
      :total="total"
      @pagination="getList"
    />
  </ContentWrap>

  <ProjectOutReviewDialog ref="reviewDialogRef" @success="getList" />
</template>

<script setup lang="ts">
import { getProjectOutPage, type ProjectOutVO } from '@/api/wms/projectOut'
import { formatDate } from '@/utils/formatTime'
import { checkPermi } from '@/utils/permission'
import ProjectOutReviewDialog from './ProjectOutReviewDialog.vue'

defineOptions({ name: 'WmsProjectOutReview' })

const loading = ref(true)
const total = ref(0)
const list = ref<ProjectOutVO[]>([])
const queryFormRef = ref()
const reviewDialogRef = ref()
const hasApprovePerm = computed(() => checkPermi(['wms:projectOut:approve']))
const hasRejectPerm = computed(() => checkPermi(['wms:projectOut:reject']))
const hasReviewActionPerm = computed(() => hasApprovePerm.value || hasRejectPerm.value)

const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  projectName: undefined,
  projectCode: undefined,
  outNo: undefined,
  bizStatus: undefined
})

const getStatusTag = (status?: number) => {
  switch (status) {
    case 0:
      return 'info'
    case 1:
      return 'warning'
    case 2:
      return 'success'
    case 3:
      return 'danger'
    default:
      return 'info'
  }
}

const getStatusLabel = (status?: number) => {
  switch (status) {
    case 0:
      return '草稿'
    case 1:
      return '待审核'
    case 2:
      return '已审核'
    case 3:
      return '已驳回'
    default:
      return '未知'
  }
}

const getList = async () => {
  loading.value = true
  try {
    const data = await getProjectOutPage(queryParams)
    list.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.pageNo = 1
  getList()
}

const handleReset = () => {
  queryFormRef.value?.resetFields()
  handleQuery()
}

const openReviewDialog = (id: number) => {
  reviewDialogRef.value.open(id)
}

onMounted(() => {
  getList()
})
</script>
