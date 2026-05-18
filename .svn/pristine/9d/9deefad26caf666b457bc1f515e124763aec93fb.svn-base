<template>
  <ContentWrap>
    <el-form
      ref="queryFormRef"
      :inline="true"
      :model="queryParams"
      class="-mb-15px"
      label-width="68px"
    >
      <el-form-item label="关键词" prop="searchQuery">
        <el-input
          v-model="queryParams.searchQuery"
          class="!w-240px"
          clearable
          placeholder="项目名称或编号"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="项目状态" prop="projectStatus">
        <el-select v-model="queryParams.projectStatus" class="!w-240px" clearable placeholder="请选择项目状态">
          <el-option label="进行中" :value="0" />
          <el-option label="已结束" :value="1" />
        </el-select>
      </el-form-item>
      <el-form-item label="开始日期" prop="startTime">
        <el-date-picker
          v-model="queryParams.startTime"
          :default-time="[new Date('1 00:00:00'), new Date('1 23:59:59')]"
          class="!w-240px"
          end-placeholder="结束日期"
          start-placeholder="开始日期"
          type="daterange"
          value-format="YYYY-MM-DD HH:mm:ss"
        />
      </el-form-item>
      <el-form-item label="结束日期" prop="endTime">
        <el-date-picker
          v-model="queryParams.endTime"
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
          v-hasPermi="['wms:project:create']"
        >
          <Icon class="mr-5px" icon="ep:plus" /> 新增
        </el-button>
        <el-button
          type="success"
          plain
          @click="handleExport"
          :loading="exportLoading"
          v-hasPermi="['wms:project:export']"
        >
          <Icon class="mr-5px" icon="ep:download" /> 导出
        </el-button>
        <el-button
          type="warning"
          plain
          :disabled="!selectedIds.length"
          @click="handleBatchFinish"
          v-hasPermi="['wms:project:finish']"
        >
          批量结束
        </el-button>
        <el-button
          type="danger"
          plain
          :disabled="!selectedIds.length"
          @click="handleBatchDelete"
          v-hasPermi="['wms:project:delete']"
        >
          批量删除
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
      <el-table-column align="center" label="项目名称" prop="name" min-width="140" />
      <el-table-column align="center" label="项目编号" prop="code" width="120" />
      <el-table-column align="center" label="负责人" prop="managerName" width="120" />
      <el-table-column align="center" label="联系电话" prop="managerPhone" width="140" />
      <el-table-column align="center" label="状态" prop="projectStatus" width="100">
        <template #default="scope">
          <el-tag v-if="scope.row.projectStatus === 0" type="success">进行中</el-tag>
          <el-tag v-else type="info">已结束</el-tag>
        </template>
      </el-table-column>
      <el-table-column align="center" label="开始日期" prop="startTime" width="170" :show-overflow-tooltip="false">
        <template #default="{ row }">
          {{ row.startTime ? formatDate(row.startTime, 'YYYY-MM-DD HH:mm:ss') : '' }}
        </template>
      </el-table-column>
      <el-table-column align="center" label="结束日期" prop="endTime" width="170" :show-overflow-tooltip="false">
        <template #default="{ row }">
          {{ row.endTime ? formatDate(row.endTime, 'YYYY-MM-DD HH:mm:ss') : '' }}
        </template>
      </el-table-column>
      <el-table-column align="center" label="备注" prop="remark" min-width="160" />
      <el-table-column :formatter="dateFormatter" align="center" label="创建时间" prop="createTime" width="180" />
      <el-table-column
        v-if="hasRowActionPerm"
        align="center"
        fixed="right"
        label="操作"
        width="280"
      >
        <template #default="scope">
          <el-button
            v-hasPermi="['wms:project:update']"
            link
            type="primary"
            @click="openForm('update', scope.row.id)"
          >
            编辑
          </el-button>
          <el-button
            v-hasPermi="['wms:project:finish']"
            link
            type="primary"
            :disabled="scope.row.projectStatus === 1"
            @click="handleFinish(scope.row)"
          >
            结束项目
          </el-button>
          <el-button link type="primary" @click="openForm('detail', scope.row.id)" v-hasPermi="['wms:project:query']">
            查看详情
          </el-button>
          <el-button
            v-hasPermi="['wms:project:delete']"
            link
            type="danger"
            @click="handleDelete(scope.row.id)"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <Pagination
      v-model:limit="queryParams.pageSize"
      v-model:page="queryParams.pageNo"
      :total="total"
      @pagination="getList"
    />
  </ContentWrap>

  <ProjectForm ref="formRef" @success="getList" />
</template>

<script lang="ts" setup>
import { dateFormatter, formatDate } from '@/utils/formatTime'
import { checkPermi } from '@/utils/permission'
import { projectApi } from '@/api/wms/project'
import ProjectForm from './ProjectForm.vue'

defineOptions({ name: 'WmsProject' })

const { t } = useI18n()
const message = useMessage()

const loading = ref(true)
const total = ref(0)
const list = ref<any[]>([])
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  searchQuery: undefined,
  projectStatus: undefined,
  startTime: [],
  endTime: []
})

interface ProjectPageParams {
  pageNo: number
  pageSize: number
  projectStatus?: number
  startTime?: string[]
  endTime?: string[]
  name?: string
  code?: string
}

const buildQueryParams = (): ProjectPageParams => {
  const params: ProjectPageParams = {
    pageNo: queryParams.pageNo,
    pageSize: queryParams.pageSize,
    projectStatus: queryParams.projectStatus,
    startTime: queryParams.startTime,
    endTime: queryParams.endTime
  }

  if (queryParams.searchQuery) {
    params.name = queryParams.searchQuery
    params.code = queryParams.searchQuery
  }

  return params
}
const queryFormRef = ref()
const exportLoading = ref(false)
const hasRowActionPerm = computed(
  () =>
    checkPermi(['wms:project:update']) ||
    checkPermi(['wms:project:finish']) ||
    checkPermi(['wms:project:delete']) ||
    checkPermi(['wms:project:query'])
)

const selectedIds = ref<number[]>([])
const handleSelectionChange = (rows: any[]) => {
  selectedIds.value = rows.map((row) => row.id)
}

const getList = async () => {
  loading.value = true
  try {
    const res = await projectApi.getProjectPage(buildQueryParams())
    list.value = res.list || []
    total.value = res.total || 0
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.pageNo = 1
  getList()
}

const resetQuery = () => {
  queryFormRef.value.resetFields()
  handleQuery()
}

const formRef = ref()
const openForm = (type: string, id?: number) => {
  formRef.value.open(type, id)
}

const handleDelete = async (id: number) => {
  try {
    await message.delConfirm()
    await projectApi.deleteProject(id)
    message.success(t('common.delSuccess'))
    await getList()
  } catch {}
}

const handleFinish = async (row: any) => {
  try {
    await message.confirm('确认要结束“' + row.name + '”项目吗？')
    await projectApi.finishProject(row.id)
    message.success(t('common.updateSuccess'))
    await getList()
  } catch {}
}

const handleBatchFinish = async () => {
  try {
    await message.confirm('确认要批量结束选中的项目吗？')
    await projectApi.finishProjectBatch(selectedIds.value)
    message.success(t('common.updateSuccess'))
    await getList()
  } catch {}
}

const handleBatchDelete = async () => {
  try {
    await message.delConfirm()
    await projectApi.deleteProjectBatch(selectedIds.value)
    message.success(t('common.delSuccess'))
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

const fetchAllProjectsForExport = async () => {
  const pageSize = 100
  let pageNo = 1
  let total = 0
  const rows: any[] = []

  do {
    const res = await projectApi.getProjectPage({
      ...buildQueryParams(),
      pageNo,
      pageSize
    })
    const currentList = res.list || []
    total = res.total || 0
    rows.push(...currentList)
    if (currentList.length < pageSize) {
      break
    }
    pageNo += 1
  } while (rows.length < total)

  return rows
}

const handleExport = async () => {
  try {
    await message.exportConfirm()
    exportLoading.value = true
    const rows = await fetchAllProjectsForExport()
    const headers = ['项目名称', '项目编号', '负责人', '联系电话', '状态', '开始日期', '结束日期', '备注', '创建时间']
    const csvRows = rows.map((row) =>
      [
        row.name,
        row.code,
        row.managerName,
        row.managerPhone,
        row.projectStatus === 0 ? '进行中' : '已结束',
        row.startTime ? formatDate(row.startTime, 'YYYY-MM-DD HH:mm:ss') : '',
        row.endTime ? formatDate(row.endTime, 'YYYY-MM-DD HH:mm:ss') : '',
        row.remark || '',
        row.createTime ? formatDate(row.createTime) : ''
      ]
        .map(escapeCsvCell)
        .join(',')
    )
    downloadCsv([headers.map(escapeCsvCell).join(','), ...csvRows].join('\n'), '项目列表.csv')
  } catch {
  } finally {
    exportLoading.value = false
  }
}

onMounted(() => {
  getList()
})
</script>
