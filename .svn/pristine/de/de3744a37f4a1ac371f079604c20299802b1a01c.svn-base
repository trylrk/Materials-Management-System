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
      <el-table-column align="center" label="业务状态" min-width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusTag(row.bizStatus)">{{ getStatusLabel(row.bizStatus) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column align="center" label="明细数量" min-width="100">
        <template #default="{ row }">
          {{ row.items?.length || 0 }}
        </template>
      </el-table-column>
      <el-table-column
        v-if="hasAnyRowActionPerm"
        align="center"
        fixed="right"
        label="操作"
        width="220"
      >
        <template #default="{ row }">
          <el-button v-if="hasQueryFullPerm" link type="primary" @click="openDetailDialog(row.id!)">查看明细</el-button>
          <el-button
            v-if="hasUpdatePerm && row.bizStatus === 0"
            link
            type="primary"
            @click="openEditDialog(row.id!)"
          >
            编辑
          </el-button>
          <el-button
            v-if="hasDeletePerm && row.bizStatus === 0"
            link
            type="danger"
            @click="handleDelete(row.id!)"
          >
            删除
          </el-button>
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

  <Dialog title="出库明细" v-model="detailVisible" width="1100px">
    <el-form label-width="110px" v-loading="detailLoading">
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
          <el-form-item label="业务状态">
            <el-input :model-value="getStatusLabel(detailData.bizStatus)" disabled />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="8">
          <el-form-item label="项目名称">
            <el-input :model-value="detailData.projectName || ''" disabled />
          </el-form-item>
        </el-col>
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
      </el-row>

      <el-row :gutter="20">
        <el-col :span="8">
          <el-form-item label="审核人">
            <el-input :model-value="detailData.reviewerName || ''" disabled />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="审核时间">
            <el-input
              :model-value="formatDateText(detailData.reviewTime, 'YYYY-MM-DD HH:mm:ss')"
              disabled
            />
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

      <el-form-item label="审核意见">
        <el-input :model-value="detailData.reviewComment || ''" type="textarea" :rows="2" disabled />
      </el-form-item>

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
    </el-form>

    <template #footer>
      <el-button @click="detailVisible = false">关闭</el-button>
    </template>
  </Dialog>

  <ProjectOutForm ref="formRef" @success="getList" />
</template>

<script setup lang="ts">
import { useRoute } from 'vue-router'
import { deleteProjectOut, getMyProjectOutPage, getProjectOut, type ProjectOutVO } from '@/api/wms/projectOut'
import { formatDate } from '@/utils/formatTime'
import { checkPermi } from '@/utils/permission'
import ProjectOutForm from './ProjectOutForm.vue'

defineOptions({ name: 'WmsProjectOutDetail' })

const message = useMessage()
const route = useRoute()
const loading = ref(false)
const detailLoading = ref(false)
const detailVisible = ref(false)
const total = ref(0)
const list = ref<ProjectOutVO[]>([])
const detailData = ref<Partial<ProjectOutVO>>({})
const queryFormRef = ref()
const formRef = ref()
const hasQueryFullPerm = computed(() => checkPermi(['wms:projectOutDetail:query-full']))
const hasUpdatePerm = computed(() => checkPermi(['wms:projectOut:update']))
const hasDeletePerm = computed(() => checkPermi(['wms:projectOut:delete']))
const hasAnyRowActionPerm = computed(
  () => hasQueryFullPerm.value || hasUpdatePerm.value || hasDeletePerm.value
)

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

const formatDateText = (value?: string | number | Date, pattern = 'YYYY-MM-DD') => {
  return value ? formatDate(value, pattern) : ''
}

const getList = async () => {
  loading.value = true
  try {
    const data = await getMyProjectOutPage(queryParams)
    list.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

const openDetailDialog = async (id: number) => {
  detailVisible.value = true
  detailLoading.value = true
  detailData.value = {}
  try {
    detailData.value = await getProjectOut(id)
  } finally {
    detailLoading.value = false
  }
}

const openEditDialog = (id: number) => {
  formRef.value?.open('update', { id })
}

const handleDelete = async (id: number) => {
  try {
    await message.delConfirm()
    await deleteProjectOut(id)
    message.success('删除成功')
    if (detailVisible.value && detailData.value.id === id) {
      detailVisible.value = false
    }
    await getList()
  } catch {}
}

const handleQuery = () => {
  queryParams.pageNo = 1
  getList()
}

const handleReset = () => {
  queryFormRef.value?.resetFields()
  handleQuery()
}

onMounted(async () => {
  await getList()
  const routeId = Number(route.query.id)
  if (routeId) {
    await openDetailDialog(routeId)
  }
})
</script>
