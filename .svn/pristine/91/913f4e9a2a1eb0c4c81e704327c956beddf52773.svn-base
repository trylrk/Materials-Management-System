<template>
  <ContentWrap>
    <el-form
      ref="queryFormRef"
      :inline="true"
      :model="queryParams"
      class="-mb-15px"
      label-width="68px"
    >
      <el-form-item label="单位名称" prop="name">
        <el-input
          v-model="queryParams.name"
          class="!w-240px"
          clearable
          placeholder="请输入单位名称"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" class="!w-240px" clearable placeholder="请选择状态">
          <el-option :key="0" label="启用" :value="0" />
          <el-option :key="1" label="禁用" :value="1" />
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
          v-hasPermi="['wms:unit:create']"
        >
          <Icon class="mr-5px" icon="ep:plus" /> 新增
        </el-button>
        <el-button
          type="success"
          plain
          @click="handleExport"
          :loading="exportLoading"
          v-hasPermi="['wms:unit:export']"
        >
          <Icon class="mr-5px" icon="ep:download" /> 导出
        </el-button>
        <el-button
          type="warning"
          plain
          :disabled="!selectedIds.length"
          @click="handleBatchUpdateStatus(0)"
          v-hasPermi="['wms:unit:update']"
        >
          批量启用
        </el-button>
        <el-button
          type="info"
          plain
          :disabled="!selectedIds.length"
          @click="handleBatchUpdateStatus(1)"
          v-hasPermi="['wms:unit:update']"
        >
          批量禁用
        </el-button>
        <el-button
          type="danger"
          plain
          :disabled="!selectedIds.length"
          @click="handleBatchDelete"
          v-hasPermi="['wms:unit:delete']"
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
      <el-table-column align="center" label="单位名称" prop="name" />
      <el-table-column align="center" label="单位简称" prop="shortName" />
      <el-table-column align="center" label="状态" prop="status" width="100px">
        <template #default="scope">
          <el-tag v-if="scope.row.status === 0" type="success">启用</el-tag>
          <el-tag v-else type="danger">禁用</el-tag>
        </template>
      </el-table-column>
      <el-table-column align="center" label="备注" prop="remark" />
      <el-table-column align="center" label="创建人" prop="creatorName" width="100px" />
      <el-table-column
        :formatter="dateFormatter"
        align="center"
        label="创建时间"
        prop="createTime"
        width="180px"
      />
      <el-table-column align="center" label="更新人" prop="updaterName" width="100px" />
      <el-table-column
        :formatter="dateFormatter"
        align="center"
        label="更新时间"
        prop="updateTime"
        width="180px"
      />
      <el-table-column align="center" fixed="right" label="操作" width="160px">
        <template #default="scope">
          <el-button link type="primary" @click="openForm('update', scope.row.id)" v-hasPermi="['wms:unit:update']">
            编辑
          </el-button>
          <el-button
            link
            type="primary"
            @click="handleToggleStatus(scope.row)"
            v-hasPermi="['wms:unit:update']"
          >
            {{ scope.row.status === 0 ? '禁用' : '启用' }}
          </el-button>
          <el-button link type="danger" @click="handleDelete(scope.row.id)" v-hasPermi="['wms:unit:delete']">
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

  <UnitForm ref="formRef" @success="getList" />
</template>
<script lang="ts" setup>
import { DICT_TYPE, getIntDictOptions } from '@/utils/dict'
import { dateFormatter } from '@/utils/formatTime'
import download from '@/utils/download'
import * as UnitApi from '@/api/wms/unit'
import UnitForm from './UnitForm.vue'

defineOptions({ name: 'WmsUnit' })

const { t } = useI18n()
const message = useMessage()

const loading = ref(true)
const total = ref(0)
const list = ref<UnitApi.UnitVO[]>([])
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  name: undefined,
  status: undefined,
  createTime: []
})
const queryFormRef = ref()
const exportLoading = ref(false)

const selectedIds = ref<number[]>([])
const handleSelectionChange = (rows: any[]) => {
  selectedIds.value = rows.map((row) => row.id)
}

const getList = async () => {
  loading.value = true
  try {
    const data = await UnitApi.getUnitPage(queryParams)
    list.value = data.list
    total.value = data.total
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
    await UnitApi.deleteUnit(id)
    message.success(t('common.delSuccess'))
    await getList()
  } catch {}
}

const handleToggleStatus = async (row: any) => {
  const newStatus = row.status === 0 ? 1 : 0
  await UnitApi.updateUnitStatus(row.id, newStatus)
  message.success(t('common.updateSuccess'))
  await getList()
}

const handleBatchUpdateStatus = async (status: number) => {
  await UnitApi.batchUpdateUnitStatus(selectedIds.value, status)
  message.success(t('common.updateSuccess'))
  await getList()
}

const handleBatchDelete = async () => {
  try {
    await message.delConfirm()
    await UnitApi.batchDeleteUnit(selectedIds.value)
    message.success(t('common.delSuccess'))
    await getList()
  } catch {}
}

const handleExport = async () => {
  try {
    await message.exportConfirm()
    exportLoading.value = true
    const params: any = { pageNo: 1 }
    if (queryParams.name) params.name = queryParams.name
    if (queryParams.status !== undefined) params.status = queryParams.status
    const data = await UnitApi.exportUnit(params)
    download.excel(data, '单位管理.xls')
  } catch {
  } finally {
    exportLoading.value = false
  }
}

onMounted(() => {
  getList()
})
</script>
