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
          placeholder="请输入盘点单号"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="盘点日期" prop="checkDate">
        <el-date-picker
          v-model="queryParams.checkDate"
          :default-time="[new Date('1 00:00:00'), new Date('1 23:59:59')]"
          class="!w-240px"
          end-placeholder="结束日期"
          start-placeholder="开始日期"
          type="daterange"
          value-format="YYYY-MM-DD HH:mm:ss"
        />
      </el-form-item>
      <el-form-item label="状态" prop="bizStatus">
        <el-select v-model="queryParams.bizStatus" class="!w-240px" clearable placeholder="请选择状态">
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
          v-hasPermi="['wms:productCheck:create']"
        >
          <Icon class="mr-5px" icon="ep:plus" /> 新增
        </el-button>
        <el-button
          type="success"
          plain
          @click="handleExport"
          :loading="exportLoading"
          v-hasPermi="['wms:productCheck:export']"
        >
          <Icon class="mr-5px" icon="ep:download" /> 导出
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
    >
      <el-table-column label="盘点单号" align="center" prop="checkNo" min-width="150" />
      <el-table-column label="盘点时间" align="center" prop="checkDate" min-width="160">
        <template #default="{ row }">
          <span>{{ formatDate(row.checkDate, 'YYYY-MM-DD HH:mm:ss') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="bizStatus" min-width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusTag(row.bizStatus)">{{ getStatusLabel(row.bizStatus) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="remark" min-width="120">
        <template #default="{ row }">
          <span>{{ row.remark || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="创建人" align="center" prop="creatorName" min-width="100">
        <template #default="{ row }">
          <span>{{ row.creatorName || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" align="center" prop="createTime" min-width="180">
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
            v-hasPermi="['wms:productCheck:update']"
            :disabled="row.bizStatus !== 0"
          >
            编辑
          </el-button>
          <el-button
            link
            type="success"
            @click="handleConfirm(row)"
            v-hasPermi="['wms:productCheck:confirm']"
            :disabled="row.bizStatus !== 0"
          >
            确认
          </el-button>
          <el-button
            link
            type="primary"
            @click="openDetail(row)"
            v-hasPermi="['wms:productCheck:query']"
          >
            详情
          </el-button>
          <el-button
            link
            type="danger"
            @click="handleDelete(row)"
            v-hasPermi="['wms:productCheck:delete']"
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

  <ProductCheckForm ref="formRef" @success="getList" />
  <ProductCheckDetail ref="detailRef" />
</template>

<script setup lang="ts">
import { ProductCheckVO, getProductCheckPage, confirmProductCheck, deleteProductCheck, exportProductCheckExcel } from '@/api/wms/productCheck'
import ProductCheckForm from './ProductCheckForm.vue'
import ProductCheckDetail from './ProductCheckDetail.vue'
import { formatDate } from '@/utils/formatTime'
import { projectApi } from '@/api/wms/project'
import download from '@/utils/download'

const message = useMessage()

const loading = ref(true)
const exportLoading = ref(false)
const list = ref<ProductCheckVO[]>([])
const total = ref(0)

const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  checkNo: undefined,
  checkDate: undefined,
  bizStatus: undefined
})

const queryFormRef = ref()
const formRef = ref()
const detailRef = ref()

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
    const data = await getProductCheckPage(queryParams)
    list.value = data.list
    total.value = data.total
  } catch (error) {
    console.error('获取盘点列表失败:', error)
    message.error('获取盘点列表失败')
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

const openDetail = (row: ProductCheckVO) => {
  detailRef.value.open(row)
}

const handleConfirm = async (row: ProductCheckVO) => {
  try {
    await message.confirm('是否确认该盘点单? 确认后将更新库存数据。')
    await confirmProductCheck(row.id!)
    message.success('确认成功')
    getList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('确认盘点失败:', error)
    }
  }
}



const handleDelete = async (row: ProductCheckVO) => {
  try {
    await message.confirm('是否删除该盘点单?')
    await deleteProductCheck(row.id!)
    message.success('删除成功')
    getList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除盘点失败:', error)
    }
  }
}

const handleExport = async () => {
  try {
    await message.exportConfirm()
    exportLoading.value = true
    const params: any = { pageNo: 1 }
    if (queryParams.checkNo) params.checkNo = queryParams.checkNo
    if (queryParams.checkTime) params.checkTime = queryParams.checkTime
    if (queryParams.status !== undefined) params.status = queryParams.status
    const data = await exportProductCheckExcel(params)
    download.excel(data, '产品盘点列表.xls')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('导出盘点列表失败:', error)
    }
  } finally {
    exportLoading.value = false
  }
}

onMounted(() => {
  getList()
})
</script>
