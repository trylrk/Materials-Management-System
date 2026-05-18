<template>
  <ContentWrap>
    <el-form
      ref="queryFormRef"
      :inline="true"
      :model="queryParams"
      class="-mb-15px"
      label-width="80px"
    >
      <el-form-item label="入库单号" prop="inNo">
        <el-input
          v-model="queryParams.inNo"
          class="!w-240px"
          clearable
          placeholder="请输入入库单号"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="入库日期" prop="inTime">
        <el-date-picker
          v-model="queryParams.inTime"
          :default-time="[new Date('1 00:00:00'), new Date('1 23:59:59')]"
          class="!w-240px"
          end-placeholder="结束日期"
          start-placeholder="开始日期"
          type="daterange"
          value-format="YYYY-MM-DD HH:mm:ss"
        />
      </el-form-item>
      <el-form-item label="入库类型" prop="inType">
        <el-select v-model="queryParams.inType" class="!w-240px" clearable placeholder="请选择入库类型">
          <el-option label="采购入库" :value="1" />
          <el-option label="生产入库" :value="2" />
          <el-option label="退货入库" :value="3" />
        </el-select>
      </el-form-item>
      <el-form-item label="所属项目" prop="projectId">
        <el-select v-model="queryParams.projectId" class="!w-240px" clearable placeholder="请选择项目">
          <el-option label="未分配" :value="0" />
          <el-option
            v-for="project in projectList"
            :key="project.id"
            :label="project.name"
            :value="project.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" class="!w-240px" clearable placeholder="请选择状态">
          <el-option label="草稿" :value="0" />
          <el-option label="已确认" :value="1" />
          <el-option label="已作废" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery">
          <Icon class="mr-5px" icon="ep:search" /> 搜索
        </el-button>
        <el-button @click="resetQuery">
          <Icon class="mr-5px" icon="ep:refresh" /> 重置
        </el-button>
        <el-button
          type="primary"
          plain
          @click="openForm('create')"
          v-hasPermi="['wms:productIn:create']"
        >
          <Icon class="mr-5px" icon="ep:plus" /> 新增
        </el-button>
        <el-button
          type="success"
          plain
          @click="handleExport"
          :loading="exportLoading"
          v-hasPermi="['wms:productIn:export']"
        >
          <Icon class="mr-5px" icon="ep:download" /> 导出
        </el-button>
        <el-button
          type="warning"
          plain
          :disabled="!selectedIds.length"
          @click="handleBatchConfirm"
          v-hasPermi="['wms:productIn:confirm']"
        >
          <Icon class="mr-5px" icon="ep:check" /> 批量确认
        </el-button>
        <el-button
          type="danger"
          plain
          :disabled="!selectedIds.length"
          @click="handleBatchCancel"
          v-hasPermi="['wms:productIn:cancel']"
        >
          <Icon class="mr-5px" icon="ep:close" /> 批量作废
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table
      v-loading="loading"
      :data="list"
      :show-overflow-tooltip="true"
      :stripe="true"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="55" />
      <el-table-column label="入库单号" align="center" prop="inNo" min-width="100" />
      <el-table-column label="入库日期" align="center" prop="inTime" min-width="100">
        <template #default="{ row }">
          <span>{{ formatDate(row.inTime, 'YYYY-MM-DD') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="入库类型" align="center" prop="inType" min-width="100">
        <template #default="{ row }">
          <el-tag :type="getInTypeTag(row.inType)" :disable-transitions="true" class="!whitespace-nowrap">{{ getInTypeLabel(row.inType) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="所属项目" align="center" prop="projectName" min-width="100">
        <template #default="{ row }">
          {{ row.projectName || '未分配' }}
        </template>
      </el-table-column>
      <el-table-column label="入库明细" align="center" prop="productNames" min-width="100">
        <template #default="{ row }">
          <span>{{ row.productNames || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status" min-width="80">
        <template #default="{ row }">
          <el-tag :type="getStatusTag(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" align="center" prop="createTime" min-width="140">
        <template #default="{ row }">
          <span>{{ formatDate(row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" fixed="right" min-width="280">
        <template #default="{ row }">
          <el-button
            link
            type="primary"
            @click="openForm('update', row.id)"
            v-hasPermi="['wms:productIn:update']"
            :disabled="row.status !== 0"
          >
            编辑
          </el-button>
          <el-button
            link
            type="success"
            @click="handleConfirm(row)"
            v-hasPermi="['wms:productIn:confirm']"
            :disabled="row.status !== 0"
          >
            确认
          </el-button>
          <el-button
            link
            type="danger"
            @click="handleCancel(row)"
            v-hasPermi="['wms:productIn:cancel']"
            :disabled="row.status !== 1"
          >
            作废
          </el-button>
          <el-button
            link
            type="primary"
            @click="openDetail(row)"
            v-hasPermi="['wms:productIn:query']"
          >
            查看
          </el-button>
          <el-button
            link
            type="danger"
            @click="handleDelete(row)"
            v-hasPermi="['wms:productIn:delete']"
            v-if="row.status === 0"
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

    <ProductInForm ref="formRef" @success="getList" />
    <ProductInDetail ref="detailRef" />
</template>

<script setup lang="ts">
import { ProductInVO, getProductInPage, confirmProductIn, cancelProductIn, batchConfirmProductIn, batchCancelProductIn, deleteProductIn, exportProductInExcel } from '@/api/wms/productIn'
import ProductInForm from './ProductInForm.vue'
import ProductInDetail from './ProductInDetail.vue'
import { formatDate } from '@/utils/formatTime'
import { projectApi } from '@/api/wms/project'
import download from '@/utils/download'

const message = useMessage()

const loading = ref(true)
const exportLoading = ref(false)
const list = ref<ProductInVO[]>([])
const total = ref(0)
const selectedIds = ref<number[]>([])
const projectList = ref<any[]>([])

const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  inNo: undefined,
  inTime: undefined,
  inType: undefined,
  projectId: undefined,
  status: undefined
})

const queryFormRef = ref()
const formRef = ref()
const detailRef = ref()

const getInTypeLabel = (type: number) => {
  const map: any = { 1: '采购入库', 2: '生产入库', 3: '退货入库' }
  return map[type] || '-'
}

const getInTypeTag = (type: number) => {
  const map: any = { 1: 'success', 2: 'primary', 3: 'warning' }
  return map[type] || 'info'
}

const getStatusLabel = (status: number) => {
  const map: any = { 0: '草稿', 1: '已确认', 2: '已作废' }
  return map[status] || '-'
}

const getStatusTag = (status: number) => {
  const map: any = { 0: 'info', 1: 'success', 2: 'danger' }
  return map[status] || 'info'
}

const handleQuery = () => {
  queryParams.pageNo = 1
  getList()
}

const getList = async () => {
  loading.value = true
  try {
    const data = await getProductInPage(queryParams)
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

const resetQuery = () => {
  queryFormRef.value?.resetFields()
  handleQuery()
}

const openForm = (type: string, id?: number) => {
  formRef.value.open(type, id)
}

const openDetail = (row: ProductInVO) => {
  detailRef.value.open(row)
}

const handleConfirm = async (row: ProductInVO) => {
  try {
    await message.confirm('是否确认该入库单?')
    await confirmProductIn(row.id!)
    message.success('确认成功')
    getList()
  } catch {
    //
  }
}

const handleCancel = async (row: ProductInVO) => {
  try {
    await message.confirm('是否作废该入库单?')
    await cancelProductIn(row.id!)
    message.success('作废成功')
    getList()
  } catch {
    //
  }
}

const handleDelete = async (row: ProductInVO) => {
  try {
    await message.confirm('是否删除该入库单?')
    await deleteProductIn(row.id!)
    message.success('删除成功')
    getList()
  } catch {
    //
  }
}

const handleBatchConfirm = async () => {
  try {
    await message.confirm('是否批量确认选中的入库单?')
    await batchConfirmProductIn(selectedIds.value)
    message.success('批量确认成功')
    getList()
  } catch {
    //
  }
}

const handleBatchCancel = async () => {
  try {
    await message.confirm('是否批量作废选中的入库单?')
    await batchCancelProductIn(selectedIds.value)
    message.success('批量作废成功')
    getList()
  } catch {
    //
  }
}

const handleExport = async () => {
  try {
    await message.exportConfirm()
    exportLoading.value = true
    const params: any = { pageNo: 1 }
    if (queryParams.inNo) params.inNo = queryParams.inNo
    if (queryParams.inTime) params.inTime = queryParams.inTime
    if (queryParams.inType !== undefined) params.inType = queryParams.inType
    if (queryParams.projectId) params.projectId = queryParams.projectId
    if (queryParams.status !== undefined) params.status = queryParams.status
    const data = await exportProductInExcel(params)
    download.excel(data, '产品入库列表.xls')
  } catch {
  } finally {
    exportLoading.value = false
  }
}

const handleSelectionChange = (rows: ProductInVO[]) => {
  selectedIds.value = rows.map((item) => item.id!)
}

const getProjectList = async () => {
  try {
    const res = await projectApi.getProjectSimpleList()
    projectList.value = res?.data || res || []
  } catch {
    projectList.value = []
  }
}

onMounted(() => {
  getList()
  getProjectList()
})
</script>
