<template>
  <ContentWrap>
    <el-form
      ref="queryFormRef"
      :inline="true"
      :model="queryParams"
      class="-mb-15px"
      label-width="80px"
    >
      <el-form-item label="盘点单号" prop="checkNo">
        <el-input
          v-model="queryParams.checkNo"
          class="!w-240px"
          clearable
          placeholder="请输入盘点单号/材料名称"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="状态" prop="bizStatus">
        <el-select v-model="queryParams.bizStatus" class="!w-240px" clearable placeholder="请选择状态">
          <el-option label="草稿" :value="0" />
          <el-option label="已确认" :value="1" />
          <el-option label="已作废" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item label="盘点日期" prop="checkDate">
        <el-date-picker
          v-model="queryParams.checkDate"
          value-format="YYYY-MM-DD HH:mm:ss"
          type="daterange"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          class="!w-240px"
        />
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery">
          <Icon icon="ep:search" class="mr-5px" /> 搜索
        </el-button>
        <el-button @click="resetQuery">
          <Icon icon="ep:refresh" class="mr-5px" /> 重置
        </el-button>
        <el-button
          type="primary"
          plain
          @click="openForm('create')"
          v-hasPermi="['wms:materialCheck:create']"
        >
          <Icon icon="ep:plus" class="mr-5px" /> 新增
        </el-button>
        <el-button
          type="success"
          plain
          @click="handleExportCsv"
          :loading="exportLoading"
          v-hasPermi="['wms:materialCheck:export']"
        >
          <Icon icon="ep:download" class="mr-5px" /> 导出
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table
      v-loading="loading"
      :data="list"
      :stripe="true"
      :show-overflow-tooltip="true"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="55" />
      <el-table-column label="盘点单号" align="center" prop="checkNo" min-width="170" />
      <el-table-column label="盘点日期" align="center" prop="checkDate" min-width="170">
        <template #default="{ row }">
          <span>{{ formatDate(row.checkDate, 'YYYY-MM-DD HH:mm:ss') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="bizStatus" min-width="100">
        <template #default="{ row }">
          <el-tag v-if="row.bizStatus === 0" type="info">草稿</el-tag>
          <el-tag v-else-if="row.bizStatus === 1" type="success">已确认</el-tag>
          <el-tag v-else-if="row.bizStatus === 2" type="danger">已作废</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建人" align="center" prop="creatorName" min-width="120" />
      <el-table-column label="创建时间" align="center" prop="createTime" min-width="170">
        <template #default="{ row }">
          <span>{{ formatDate(row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="remark" min-width="150" />
      <el-table-column v-if="hasAnyRowActionPerm" label="操作" align="center" fixed="right" min-width="260">
        <template #default="{ row }">
          <el-button
            link
            type="primary"
            @click="openForm('update', row.id)"
            v-hasPermi="['wms:materialCheck:update']"
            :disabled="row.bizStatus !== 0"
          >
            编辑
          </el-button>
          <el-button
            link
            type="success"
            @click="handleConfirm(row)"
            v-hasPermi="['wms:materialCheck:confirm']"
            :disabled="row.bizStatus !== 0"
          >
            确认
          </el-button>
          <el-button
            link
            type="danger"
            @click="handleCancel(row)"
            v-hasPermi="['wms:materialCheck:cancel']"
            :disabled="row.bizStatus !== 1"
          >
            作废
          </el-button>
          <el-button
            link
            type="primary"
            @click="openDetail(row)"
            v-hasPermi="['wms:materialCheck:query']"
          >
            详情
          </el-button>
          <el-button
            link
            type="danger"
            @click="handleDelete(row)"
            v-hasPermi="['wms:materialCheck:delete']"
            :disabled="row.bizStatus !== 0"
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

  <!-- 弹窗：表单 -->
  <MaterialCheckForm ref="formRef" @success="getList" />
  <!-- 弹窗：详情 -->
  <MaterialCheckDetail ref="detailRef" />
</template>

<script setup lang="ts">
import { formatDate } from '@/utils/formatTime'
import { checkPermi } from '@/utils/permission'
import { MaterialCheckVO, getMaterialCheckPage, confirmMaterialCheck, cancelMaterialCheck, deleteMaterialCheck } from '@/api/wms/materialCheck'
import MaterialCheckForm from './MaterialCheckForm.vue'
import MaterialCheckDetail from './MaterialCheckDetail.vue'

/** 材料盘点 列表 */
defineOptions({ name: 'MaterialCheck' })

const message = useMessage() // 消息弹窗
const { t } = useI18n() // 国际化

const loading = ref(true) // 列表的加载中
const list = ref<MaterialCheckVO[]>([]) // 列表的数据
const total = ref(0) // 列表的总页数
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  checkNo: undefined,
  bizStatus: undefined,
  checkDate: undefined
})
const queryFormRef = ref() // 搜索的表单
const exportLoading = ref(false) // 导出的加载中
const hasAnyRowActionPerm = computed(
  () =>
    checkPermi(['wms:materialCheck:query']) ||
    checkPermi(['wms:materialCheck:update']) ||
    checkPermi(['wms:materialCheck:confirm']) ||
    checkPermi(['wms:materialCheck:cancel']) ||
    checkPermi(['wms:materialCheck:delete'])
)

/** 多选框选中数据 */
const multipleSelection = ref<any[]>([])
const handleSelectionChange = (val: any[]) => {
  multipleSelection.value = val
}

/** 查询列表 */
const getList = async () => {
  loading.value = true
  try {
    const data = await getMaterialCheckPage(queryParams)
    list.value = data.list || []
    total.value = data.total
  } finally {
    loading.value = false
  }
}

/** 搜索按钮操作 */
const handleQuery = () => {
  queryParams.pageNo = 1
  getList()
}

/** 重置按钮操作 */
const resetQuery = () => {
  queryFormRef.value.resetFields()
  handleQuery()
}

/** 添加/修改操作 */
const formRef = ref()
const openForm = (type: string, id?: number) => {
  formRef.value.open(type, id)
}

/** 详情操作 */
const detailRef = ref()
const openDetail = (row: MaterialCheckVO) => {
  detailRef.value.open(row)
}

/** 确认操作 */
const handleConfirm = async (row: MaterialCheckVO) => {
  try {
    await message.confirm('是否确认该盘点单？该操作将同步更新实际库存并生成库存流水。')
    await confirmMaterialCheck(row.id!)
    message.success('确认成功')
    await getList()
  } catch {}
}

/** 作废操作 */
const handleCancel = async (row: MaterialCheckVO) => {
  try {
    await message.confirm('是否作废该盘点单？作废后不可恢复。')
    await cancelMaterialCheck(row.id!)
    message.success('作废成功')
    await getList()
  } catch {}
}

/** 删除按钮操作 */
const handleDelete = async (row: MaterialCheckVO) => {
  try {
    // 删除的二次确认
    await message.delConfirm()
    // 发起删除
    await deleteMaterialCheck(row.id!)
    message.success(t('common.delSuccess'))
    // 刷新列表
    await getList()
  } catch {}
}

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

const getBizStatusText = (bizStatus: unknown) => {
  const value = Number(bizStatus)
  if (value === 0) return '草稿'
  if (value === 1) return '已确认'
  if (value === 2) return '已作废'
  return ''
}

const exportHeaders = ['盘点单号', '盘点日期', '状态', '创建人', '创建时间', '备注']

const fetchAllMaterialChecksForExport = async () => {
  const pageSize = 100
  let pageNo = 1
  let totalCount = 0
  const rows: MaterialCheckVO[] = []

  do {
    const data = await getMaterialCheckPage({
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

const handleExportCsv = async () => {
  try {
    await message.exportConfirm()
    exportLoading.value = true
    const rows = await fetchAllMaterialChecksForExport()
    const csvRows = rows.map((row) =>
      [
        row.checkNo || '',
        row.checkDate ? formatDate(row.checkDate, 'YYYY-MM-DD HH:mm:ss') : '',
        getBizStatusText(row.bizStatus),
        row.creatorName || '',
        row.createTime ? formatDate(row.createTime) : '',
        row.remark || ''
      ]
        .map(escapeCsvCell)
        .join(',')
    )
    downloadCsv([exportHeaders.map(escapeCsvCell).join(','), ...csvRows].join('\n'), '材料盘点列表.csv')
  } catch {
  } finally {
    exportLoading.value = false
  }
}

/** 导出按钮操作 */
const handleExport = async () => {
  try {
    // 导出的二次确认
    await message.exportConfirm()
    // 发起导出
    exportLoading.value = true
    const params: any = { pageNo: 1 }
    if (queryParams.checkNo) params.checkNo = queryParams.checkNo
    if (queryParams.bizStatus !== undefined) params.bizStatus = queryParams.bizStatus
    if (queryParams.checkDate) params.checkDate = queryParams.checkDate
    // 如果有选中项，则只导出选中项
    if (multipleSelection.value.length > 0) {
      params.ids = multipleSelection.value.map((item) => item.id)
    }
    const data = await exportMaterialCheckExcel(params)
    download.excel(data, '材料盘点单.xls')
  } catch {
  } finally {
    exportLoading.value = false
  }
}

/** 初始化 **/
onMounted(() => {
  getList()
})
</script>
