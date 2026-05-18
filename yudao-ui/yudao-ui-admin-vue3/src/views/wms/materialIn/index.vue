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
      <el-form-item label="入库状态" prop="bizStatus">
        <el-select v-model="queryParams.bizStatus" class="!w-240px" clearable placeholder="请选择记录状态">
          <el-option label="草稿" :value="0" />
          <el-option label="已确认" :value="1" />
          <el-option label="已作废" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item label="入库日期" prop="inDate">
        <el-date-picker
          v-model="queryParams.inDate"
          :default-time="[new Date('1 00:00:00'), new Date('1 23:59:59')]"
          class="!w-240px"
          end-placeholder="结束日期"
          start-placeholder="开始日期"
          type="daterange"
          value-format="YYYY-MM-DD HH:mm:ss"
        />
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon class="mr-5px" icon="ep:search" /> 搜索</el-button>
        <el-button @click="resetQuery"><Icon class="mr-5px" icon="ep:refresh" /> 重置</el-button>
        <el-button
          type="primary"
          plain
          @click="openForm('create')"
          v-hasPermi="['wms:materialIn:create']"
        >
          <Icon class="mr-5px" icon="ep:plus" /> 新增
        </el-button>
        <el-button
          type="success"
          plain
          @click="handleExportCsv"
          :loading="exportLoading"
          v-hasPermi="['wms:materialIn:export']"
        >
          <Icon class="mr-5px" icon="ep:download" /> 导出
        </el-button>
        <el-button
          type="success"
          plain
          :disabled="!canBatchConfirm"
          @click="handleBatchConfirm"
          v-hasPermi="['wms:materialIn:confirm']"
        >
          <Icon class="mr-5px" icon="ep:check" /> 批量确认
        </el-button>
        <el-button
          type="warning"
          plain
          :disabled="!canBatchCancel"
          @click="handleBatchCancel"
          v-hasPermi="['wms:materialIn:cancel']"
        >
          <Icon class="mr-5px" icon="ep:close" /> 批量作废
        </el-button>
        <el-button
          type="danger"
          plain
          :disabled="!canBatchDelete"
          @click="handleBatchDelete"
          v-hasPermi="['wms:materialIn:delete']"
        >
          <Icon class="mr-5px" icon="ep:delete" /> 批量删除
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
      <el-table-column label="入库单号" align="center" prop="inNo" min-width="160" />
      <el-table-column label="状态" align="center" prop="bizStatus" min-width="100">
        <template #default="{ row }">
          <el-tag v-if="row.bizStatus === 0" type="info">草稿</el-tag>
          <el-tag v-else-if="row.bizStatus === 1" type="success">已确认</el-tag>
          <el-tag v-else-if="row.bizStatus === 2" type="danger">已作废</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="入库日期" align="center" min-width="170">
        <template #default="{ row }">
          {{ formatDate(row.inDate, 'YYYY-MM-DD HH:mm:ss') }}
        </template>
      </el-table-column>
      <el-table-column label="入库明细" align="center" min-width="180" show-overflow-tooltip>
        <template #default="{ row }">
          <span v-if="row.items && row.items.length">
            {{ row.items.map(item => item.materialName).filter(Boolean).join('、') }}
          </span>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="操作人" align="center" min-width="95">
        <template #default="{ row }">
          {{ row.creatorName || row.creator || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="更新时间" align="center" prop="updateTime" min-width="160">
        <template #default="{ row }">
          {{ formatDate(row.updateTime) }}
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="remark" min-width="120" />
      <el-table-column
        v-if="hasAnyRowActionPerm"
        label="操作"
        align="center"
        fixed="right"
        min-width="280"
      >
        <template #default="{ row }">
          <el-button
            v-if="row.bizStatus === 0"
            link
            type="primary"
            @click="openForm('update', row.id)"
            v-hasPermi="['wms:materialIn:update']"
          >
            编辑
          </el-button>
          <el-button
            v-if="row.bizStatus === 0"
            link
            type="success"
            @click="handleConfirm(row)"
            v-hasPermi="['wms:materialIn:confirm']"
          >
            确认
          </el-button>
          <el-button
            v-if="row.bizStatus === 1"
            link
            type="danger"
            @click="handleCancel(row)"
            v-hasPermi="['wms:materialIn:cancel']"
          >
            作废
          </el-button>
          <el-button
            link
            type="primary"
            @click="openDetail(row)"
            v-hasPermi="['wms:materialIn:query']"
          >
            查看详情
          </el-button>
          <el-button
            v-if="row.bizStatus === 0"
            link
            type="danger"
            @click="handleDelete(row.id)"
            v-hasPermi="['wms:materialIn:delete']"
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

    <MaterialInForm ref="formRef" @success="getList" />
    <MaterialInDetail ref="detailRef" />
  </ContentWrap>
</template>

<script setup lang="ts">
import { getMaterialInPage, deleteMaterialIn, confirmMaterialIn, cancelMaterialIn, exportMaterialIn, batchConfirmMaterialIn, batchCancelMaterialIn, batchDeleteMaterialIn } from '@/api/wms/materialIn'
import MaterialInForm from './MaterialInForm.vue'
import MaterialInDetail from './MaterialInDetail.vue'
import download from '@/utils/download'
import { formatDate } from '@/utils/formatTime'
import { checkPermi } from '@/utils/permission'

const message = useMessage()

const loading = ref(true)
const exportLoading = ref(false)
const list = ref<any[]>([])
const total = ref(0)
const selectedRows = ref<any[]>([])
const hasAnyRowActionPerm = computed(
  () =>
    checkPermi(['wms:materialIn:update']) ||
    checkPermi(['wms:materialIn:confirm']) ||
    checkPermi(['wms:materialIn:cancel']) ||
    checkPermi(['wms:materialIn:query']) ||
    checkPermi(['wms:materialIn:delete'])
)

const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  inNo: undefined,
  bizStatus: undefined,
  inDate: undefined
})

const queryFormRef = ref()
const formRef = ref()

/** 搜索 */
const handleQuery = () => {
  queryParams.pageNo = 1
  getList()
}

/** 获取列表 */
const getList = async () => {
  loading.value = true
  try {
    const data = await getMaterialInPage(queryParams)
    list.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

/** 重置 */
const resetQuery = () => {
  queryFormRef.value?.resetFields()
  handleQuery()
}

/** 多选变化 */
const handleSelectionChange = (rows: any[]) => {
  selectedRows.value = rows
}

const selectedIds = computed(() => selectedRows.value.map(row => Number(row.id)).filter(id => !Number.isNaN(id)))
const getBizStatus = (row: any) => Number(row?.bizStatus)

/** 批量删除按钮可用条件：所有选中项均为草稿 */
const canBatchDelete = computed(() => {
  return selectedRows.value.length > 0 && selectedRows.value.every(row => getBizStatus(row) === 0)
})

/** 批量确认按钮可用条件：所有选中项均为草稿 */
const canBatchConfirm = computed(() => {
  return selectedRows.value.length > 0 && selectedRows.value.every(row => getBizStatus(row) === 0)
})

/** 批量作废按钮可用条件：所有选中项均为已确认 */
const canBatchCancel = computed(() => {
  return selectedRows.value.length > 0 && selectedRows.value.every(row => getBizStatus(row) === 1)
})

/** 打开新增/编辑/详情表单 */
const openForm = (type: string, id?: number) => {
  formRef.value.open(type, id)
}

const detailRef = ref()
/** 打开详情 */
const openDetail = (row: any) => {
  detailRef.value.open(row)
}

/** 删除 */
const handleDelete = async (id: number) => {
  await message.confirm('是否确认删除该入库单？')
  await deleteMaterialIn(id)
  message.success('删除成功')
  getList()
}

/** 批量删除 */
const handleBatchDelete = async () => {
  await message.confirm('是否确认批量删除所选的入库单？')
  await batchDeleteMaterialIn(selectedIds.value)
  message.success('删除成功')
  getList()
}

/** 确认入库 */
const handleConfirm = async (row: any) => {
  await message.confirm(`是否确认单号为 ${row.inNo} 的入库记录吗？确认后库存将会增加。`)
  await confirmMaterialIn(row.id)
  message.success('已确认入库')
  getList()
}

/** 作废入库 */
const handleCancel = async (row: any) => {
  await message.confirm(`确认要作废单号为 ${row.inNo} 的入库单吗？作废后将会扣减已入库库存，请确保库存充足。`)
  await cancelMaterialIn(row.id)
  message.success('单据已作废')
  getList()
}

/** 批量确认 */
const handleBatchConfirm = async () => {
  await message.confirm('是否确认批量确认所选的入库记录？')
  await batchConfirmMaterialIn(selectedIds.value)
  message.success('批量确认成功')
  getList()
}

/** 批量作废 */
const handleBatchCancel = async () => {
  await message.confirm('是否确认批量作废所选的材料入库单？')
  await batchCancelMaterialIn(selectedIds.value)
  message.success('批量作废成功')
  getList()
}

/** 导出 */
const downloadCsv = (content: string, fileName: string) => {
  const blob = new Blob(['\uFEFF' + content], { type: 'text/csv;charset=utf-8;' })
  const url = window.URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = fileName
  link.click()
  window.URL.revokeObjectURL(url)
}

const escapeCsvCell = (value: unknown) => {
  const text = value === undefined || value === null ? '' : String(value)
  return `"${text.replace(/"/g, '""')}"`
}

const getStatusText = (status: unknown) => {
  const value = Number(status)
  if (value === 0) return '草稿'
  if (value === 1) return '已确认'
  if (value === 2) return '已作废'
  return ''
}

const getItemNamesText = (row: any) => {
  if (!row?.items || !row.items.length) return '-'
  const names = row.items.map((item: any) => item.materialName).filter(Boolean)
  return names.length ? names.join('、') : '-'
}

const exportHeaders = ['入库单号', '状态', '入库日期', '入库明细', '操作人', '更新时间', '备注']

const fetchAllMaterialInsForExport = async () => {
  const pageSize = 100
  let pageNo = 1
  let totalCount = 0
  const rows: any[] = []

  do {
    const data = await getMaterialInPage({
      ...queryParams,
      pageNo,
      pageSize
    })
    const currentList = data.list || []
    totalCount = data.total || 0
    rows.push(...currentList)
    if (currentList.length < pageSize) {
      break
    }
    pageNo += 1
  } while (rows.length < totalCount)

  return rows
}

const handleExportCsvLegacy = async () => {
  try {
    await message.exportConfirm()
    exportLoading.value = true
    const rows = await fetchAllMaterialInsForExport()
    const headers = ['入库单号', '状态', '入库日期', '材料明细', '创建人', '更新时间', '备注']
    const csvRows = rows.map((row) =>
      [
        row.inNo || '',
        getStatusText(row.bizStatus),
        row.inDate ? formatDate(row.inDate, 'YYYY-MM-DD HH:mm:ss') : '',
        getItemNamesText(row),
        row.creatorName || row.creator || '-',
        row.updateTime ? formatDate(row.updateTime) : '',
        row.remark || ''
      ]
        .map(escapeCsvCell)
        .join(',')
    )
    downloadCsv([headers.map(escapeCsvCell).join(','), ...csvRows].join('\n'), '材料入库列表.csv')
  } catch {
  } finally {
    exportLoading.value = false
  }
}

const handleExport = async () => {
  try {
    await message.exportConfirm()
    exportLoading.value = true
    const params: any = { pageNo: 1 }
    if (queryParams.inNo) params.inNo = queryParams.inNo
    if (queryParams.bizStatus !== undefined) params.bizStatus = queryParams.bizStatus
    if (queryParams.inDate) params.inDate = queryParams.inDate
    // 如果有选中项，则只导出选中项
    if (selectedIds.value.length > 0) {
      params.ids = selectedIds.value
    }
    const data = await exportMaterialIn(params)
    download.excel(data, '材料入库数据.xls')
  } catch {
  } finally {
    exportLoading.value = false
  }
}

const handleExportCsv = async () => {
  try {
    await message.exportConfirm()
    exportLoading.value = true
    const rows = await fetchAllMaterialInsForExport()
    const csvRows = rows.map((row) =>
      [
        row.inNo || '',
        getStatusText(row.bizStatus),
        row.inDate ? formatDate(row.inDate, 'YYYY-MM-DD HH:mm:ss') : '',
        getItemNamesText(row),
        row.creatorName || row.creator || '-',
        row.updateTime ? formatDate(row.updateTime) : '',
        row.remark || ''
      ]
        .map(escapeCsvCell)
        .join(',')
    )
    downloadCsv(
      [exportHeaders.map(escapeCsvCell).join(','), ...csvRows].join('\n'),
      '材料入库列表.csv'
    )
  } catch {
  } finally {
    exportLoading.value = false
  }
}

onMounted(() => {
  getList()
})
</script>
