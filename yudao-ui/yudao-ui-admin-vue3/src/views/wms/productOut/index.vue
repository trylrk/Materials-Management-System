<template>
  <ContentWrap>
    <div class="mb-5px flex items-center justify-between">
      <el-form
        ref="queryFormRef"
        :inline="true"
        :model="queryParams"
        class="-mb-15px"
        label-width="68px"
      >
        <el-form-item label="项目名称" prop="projectName">
          <el-input
            v-model="queryParams.projectName"
            class="!w-240px"
            placeholder="请输入项目名称"
          />
        </el-form-item>
        <el-form-item label="项目编号" prop="projectCode">
          <el-input
            v-model="queryParams.projectCode"
            class="!w-240px"
            placeholder="请输入项目编号"
          />
        </el-form-item>
        <el-form-item label="出库单号" prop="outNo">
          <el-input
            v-model="queryParams.outNo"
            class="!w-240px"
            placeholder="请输入出库单号"
          />
        </el-form-item>
        <el-form-item label="出库状态" prop="outStatus">
          <el-select v-model="queryParams.outStatus" class="!w-240px" placeholder="请选择状态">
            <el-option label="全部" :value="undefined" />
            <el-option label="草稿" :value="0" />
            <el-option label="已提交" :value="1" />
            <el-option label="已审核" :value="2" />
            <el-option label="出库中" :value="3" />
            <el-option label="出库完成" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button @click="handleQuery()">
            <Icon class="mr-5px" icon="ep:search" />
            搜索
          </el-button>
          <el-button @click="handleReset()">
            <Icon class="mr-5px" icon="ep:refresh" />
            重置
          </el-button>
        </el-form-item>
      </el-form>
      <div class="flex gap-10px">
        <el-button
          v-hasPermi="['wms:product-out:create']"
          type="primary"
          @click="openForm('create')"
        >
          <Icon class="mr-5px" icon="ep:plus" />
          新增出库
        </el-button>
      </div>
    </div>

    <el-table v-loading="loading" :data="list" class="mt-20px">
      <el-table-column align="center" label="出库单号" min-width="150" prop="outNo" />
      <el-table-column align="center" label="项目名称" min-width="180" prop="projectName" />
      <el-table-column align="center" label="项目编号" min-width="150" prop="projectCode" />
      <el-table-column align="center" label="出库类型" min-width="100" prop="outTypeText" />
      <el-table-column align="center" label="出库状态" min-width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.outStatus)">
            {{ row.outStatusText }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column align="center" label="申请时间" min-width="160" prop="applyTime">
        <template #default="{ row }">
          {{ formatDate(row.applyTime) }}
        </template>
      </el-table-column>
      <el-table-column align="center" label="申请数量" min-width="100" prop="totalApplyQty">
        <template #default="{ row }">
          {{ calculateTotalApplyQty(row.items) }}
        </template>
      </el-table-column>
      <el-table-column align="center" label="创建时间" min-width="160" prop="createTime">
        <template #default="{ row }">
          {{ formatDate(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column align="center" fixed="right" label="操作" width="180">
        <template #default="{ row }">
          <el-button link type="primary" @click="openForm('detail', row.id)">
            详情
          </el-button>
          <el-button
            v-hasPermi="['wms:product-out:update']"
            link
            type="primary"
            @click="openForm('update', row.id)"
            :disabled="row.outStatus !== 0"
          >
            编辑
          </el-button>
          <el-button
            v-hasPermi="['wms:product-out:delete']"
            link
            type="danger"
            @click="handleDelete(row.id)"
            :disabled="row.outStatus !== 0"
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

    <ProductOutForm ref="formRef" @success="getList" />
  </ContentWrap>
</template>

<script lang="ts" setup>
import { ProductOutVO, getProductOutPage, deleteProductOut } from '@/api/wms/productOut'
import ProductOutForm from './ProductOutForm.vue'

defineOptions({ name: 'WmsProductOut' })

const message = useMessage()
const loading = ref(true)
const total = ref(0)
const list = ref<ProductOutVO[]>([])
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  projectName: undefined,
  projectCode: undefined,
  outNo: undefined,
  outStatus: undefined
})

const formRef = ref()

const getList = async () => {
  loading.value = true
  try {
    const data = await getProductOutPage(queryParams)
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
  queryParams.pageNo = 1
  queryParams.projectName = undefined
  queryParams.projectCode = undefined
  queryParams.outNo = undefined
  queryParams.outStatus = undefined
  getList()
}

const openForm = (type: string, id?: number) => {
  formRef.value.open(type, id)
}

const handleDelete = async (id: number) => {
  try {
    await message.delConfirm('是否确认删除？')
    await deleteProductOut(id)
    message.success('删除成功')
    getList()
  } catch {}
}

const getStatusType = (status: number) => {
  switch (status) {
    case 0:
      return 'info'
    case 1:
      return 'warning'
    case 2:
      return 'primary'
    case 3:
      return 'warning'
    case 4:
      return 'success'
    default:
      return 'info'
  }
}

const formatDate = (date: any) => {
  if (!date) return ''
  const d = new Date(date)
  return d.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const calculateTotalApplyQty = (items: any[]) => {
  if (!items || items.length === 0) return 0
  return items.reduce((sum, item) => sum + (item.applyQty || 0), 0)
}

onMounted(() => {
  getList()
})
</script>
