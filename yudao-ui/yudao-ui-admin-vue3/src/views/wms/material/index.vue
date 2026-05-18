<template>
  <ContentWrap>
    <el-form
      ref="queryFormRef"
      :inline="true"
      :model="queryParams"
      class="-mb-15px"
      label-width="80px"
    >
      <el-form-item label="材料名称" prop="name">
        <el-input
          v-model="queryParams.name"
          class="!w-240px"
          clearable
          placeholder="请输入材料名称"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="材料类型" prop="materialType">
        <el-select v-model="queryParams.materialType" class="!w-240px" clearable placeholder="请选择类型">
          <el-option label="主材" :value="1" />
          <el-option label="辅材" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item label="单位" prop="unitId">
        <el-select v-model="queryParams.unitId" class="!w-240px" clearable placeholder="请选择单位">
          <el-option v-for="unit in unitList" :key="unit.id" :label="unit.name" :value="unit.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" class="!w-240px" clearable placeholder="请选择状态">
          <el-option label="启用" :value="1" />
          <el-option label="禁用" :value="0" />
        </el-select>
      </el-form-item>
      <el-form-item label="创建时间" prop="createTime">
        <el-date-picker
          v-model="queryParams.createTime"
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
          v-hasPermi="['wms:material:create']"
        >
          <Icon class="mr-5px" icon="ep:plus" /> 新增
        </el-button>
        <el-button
          type="success"
          plain
          @click="handleImport"
          v-hasPermi="['wms:material:create']"
        >
          <Icon class="mr-5px" icon="ep:upload" /> 导入
        </el-button>
        <el-button
          type="success"
          plain
          @click="handleExportCsv"
          :loading="exportLoading"
          v-hasPermi="['wms:material:export']"
        >
          <Icon class="mr-5px" icon="ep:download" /> 导出
        </el-button>
        <el-button
          type="success"
          plain
          :disabled="!selectedIds.length"
          @click="handleBatchEnable"
          v-hasPermi="['wms:material:update']"
        >
          <Icon class="mr-5px" icon="ep:check" /> 批量启用
        </el-button>
        <el-button
          type="warning"
          plain
          :disabled="!selectedIds.length"
          @click="handleBatchDisable"
          v-hasPermi="['wms:material:update']"
        >
          <Icon class="mr-5px" icon="ep:close" /> 批量禁用
        </el-button>
        <el-button
          type="danger"
          plain
          :disabled="!selectedIds.length"
          @click="handleBatchDelete"
          v-hasPermi="['wms:material:delete']"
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
      <el-table-column label="材料名称" align="center" prop="name" min-width="120" />
      <el-table-column label="材料类型" align="center" min-width="80">
        <template #default="{ row }">
          <el-tag v-if="row.materialType === 1" type="primary">主材</el-tag>
          <el-tag v-else type="info">辅材</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="规格" align="center" min-width="160">
        <template #default="{ row }">
          <span v-if="row.spec1">{{ row.spec1 }}</span>
          <span v-if="row.spec2"> * {{ row.spec2 }}</span>
          <span v-if="row.spec3"> * {{ row.spec3 }}</span>
          <span v-if="!row.spec1 && !row.spec2 && !row.spec3">-</span>
        </template>
      </el-table-column>
      <el-table-column label="单位" align="center" prop="unitName" min-width="70" />
      <el-table-column label="库存数量" align="center" min-width="90">
        <template #default="{ row }">
          {{ row.stockQty ?? 0 }}
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status" min-width="70">
        <template #default="{ row }">
          <el-tag v-if="row.status === 1" type="success">启用</el-tag>
          <el-tag v-else type="danger">禁用</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" align="center" prop="createTime" min-width="190">
        <template #default="{ row }">
          {{ formatDate(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="更新时间" align="center" prop="updateTime" min-width="190">
        <template #default="{ row }">
          {{ formatDate(row.updateTime) }}
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="remark" min-width="120" />
      <el-table-column
        v-if="hasRowActionPerm"
        label="操作"
        align="center"
        fixed="right"
        min-width="200"
      >
        <template #default="{ row }">
          <el-button
            link
            type="primary"
            @click="openForm('update', row.id)"
            v-hasPermi="['wms:material:update']"
          >
            编辑
          </el-button>
          <!-- <el-button
            link
            type="primary"
            @click="handleStockRecord(row)"
          >
            库存流水
          </el-button> -->
          <el-button
            link
            type="danger"
            @click="handleDelete(row.id)"
            v-hasPermi="['wms:material:delete']"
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

    <MaterialImportForm ref="importFormRef" @success="getList" />
    <MaterialForm ref="formRef" @success="getList" />
  </ContentWrap>
</template>

<script setup lang="ts">
import { MaterialVO, getMaterialPage, deleteMaterial, batchDeleteMaterial, batchUpdateMaterialStatus, exportMaterial } from '@/api/wms/material'
import { getUnitSimpleList } from '@/api/wms/unit'
import MaterialForm from './MaterialForm.vue'
import MaterialImportForm from './MaterialImportForm.vue'
import { formatDate } from '@/utils/formatTime'
import { checkPermi } from '@/utils/permission'

const message = useMessage()

const loading = ref(true)
const exportLoading = ref(false)
const list = ref<MaterialVO[]>([])
const total = ref(0)
const selectedIds = ref<number[]>([])
const unitList = ref<any[]>([])
const hasRowActionPerm = computed(
  () => checkPermi(['wms:material:update']) || checkPermi(['wms:material:delete'])
)

const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  name: undefined,
  materialType: undefined,
  unitId: undefined,
  status: undefined,
  createTime: undefined
})

const queryFormRef = ref()
const formRef = ref()
const importFormRef = ref()

/** 加载单位列表 */
const getUnitList = async () => {
  try {
    const data = await getUnitSimpleList()
    unitList.value = data || []
  } catch {
    unitList.value = []
  }
}

/** 搜索 */
const handleQuery = () => {
  queryParams.pageNo = 1
  getList()
}

/** 获取列表 */
const getList = async () => {
  loading.value = true
  try {
    const data = await getMaterialPage(queryParams)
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
const handleSelectionChange = (rows: MaterialVO[]) => {
  selectedIds.value = rows.map((row) => row.id!)
}

/** 打开新增/编辑表单 */
const openForm = (type: string, id?: number) => {
  formRef.value.open(type, id)
}

/** 导入 */
const handleImport = () => {
  importFormRef.value.open()
}

/** 删除 */
const handleDelete = async (id: number) => {
  await message.confirm('是否确认删除选中的数据?')
  await deleteMaterial(id)
  message.success('删除成功')
  getList()
}

/** 批量删除 */
const handleBatchDelete = async () => {
  await message.confirm('是否确认删除选中的数据?')
  await batchDeleteMaterial(selectedIds.value)
  message.success('删除成功')
  getList()
}

/** 批量启用 */
const handleBatchEnable = async () => {
  await message.confirm('是否确认启用选中的材料?')
  await batchUpdateMaterialStatus(selectedIds.value, 1)
  message.success('启用成功')
  getList()
}

/** 批量禁用 */
const handleBatchDisable = async () => {
  await message.confirm('是否确认禁用选中的材料?')
  await batchUpdateMaterialStatus(selectedIds.value, 0)
  message.success('禁用成功')
  getList()
}

/** 查看库存流水 */
const handleStockRecord = (row: MaterialVO) => {
  // TODO: 跳转到库存流水页面或弹窗，待库存流水模块实现后补充
  message.info(`材料【${row.name}】的库存流水功能开发中`)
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

const getMaterialTypeText = (row: MaterialVO) => {
  return Number(row.materialType) === 1 ? '主材' : '辅材'
}

const getSpecText = (row: MaterialVO) => {
  const specs = [row.spec1, row.spec2, row.spec3].filter(Boolean)
  return specs.length ? specs.join(' * ') : '-'
}

const getStatusText = (row: MaterialVO) => {
  return Number(row.status) === 1 ? '启用' : '禁用'
}

const exportHeaders = ['材料名称', '材料类型', '规格', '单位', '库存数量', '状态', '创建时间', '更新时间', '备注']

const fetchAllMaterialsForExport = async () => {
  const pageSize = 100
  let pageNo = 1
  let totalCount = 0
  const rows: MaterialVO[] = []

  do {
    const data = await getMaterialPage({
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
    const rows = await fetchAllMaterialsForExport()
    const headers = ['材料名称', '材料类型', '规格', '单位', '库存数量', '状态', '更新时间', '备注']
    const csvRows = rows.map((row) =>
      [
        row.name || '',
        getMaterialTypeText(row),
        getSpecText(row),
        row.unitName || '',
        row.stockQty ?? 0,
        getStatusText(row),
        row.createTime ? formatDate(row.createTime) : '',
        row.updateTime ? formatDate(row.updateTime) : '',
        row.remark || ''
      ]
        .map(escapeCsvCell)
        .join(',')
    )
    downloadCsv([headers.map(escapeCsvCell).join(','), ...csvRows].join('\n'), '材料列表.csv')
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
    if (queryParams.name) params.name = queryParams.name
    if (queryParams.materialType) params.materialType = queryParams.materialType
    if (queryParams.unitId) params.unitId = queryParams.unitId
    if (queryParams.status !== undefined) params.status = queryParams.status
    const data = await exportMaterial(params)
    download.excel(data, '材料管理.xls')
  } catch {
  } finally {
    exportLoading.value = false
  }
}

const handleExportCsv = async () => {
  try {
    await message.exportConfirm()
    exportLoading.value = true
    const rows = await fetchAllMaterialsForExport()
    const csvRows = rows.map((row) =>
      [
        row.name || '',
        getMaterialTypeText(row),
        getSpecText(row),
        row.unitName || '',
        row.stockQty ?? 0,
        getStatusText(row),
        row.createTime ? formatDate(row.createTime) : '',
        row.updateTime ? formatDate(row.updateTime) : '',
        row.remark || ''
      ]
        .map(escapeCsvCell)
        .join(',')
    )
    downloadCsv(
      [exportHeaders.map(escapeCsvCell).join(','), ...csvRows].join('\n'),
      '材料列表.csv'
    )
  } catch {
  } finally {
    exportLoading.value = false
  }
}

onMounted(() => {
  getList()
  getUnitList()
})
</script>
