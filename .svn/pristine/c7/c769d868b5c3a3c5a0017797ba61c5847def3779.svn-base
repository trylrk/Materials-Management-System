<template>
  <ContentWrap>
    <el-form
      ref="queryFormRef"
      :inline="true"
      :model="queryParams"
      class="-mb-15px"
      label-width="80px"
    >
      <el-form-item label="产品名称" prop="name">
        <el-input
          v-model="queryParams.name"
          class="!w-240px"
          clearable
          placeholder="请输入产品名称"
          @keyup.enter="handleQuery"
        />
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
      <el-form-item>
        <el-button @click="handleQuery"><Icon class="mr-5px" icon="ep:search" /> 搜索</el-button>
        <el-button @click="resetQuery"><Icon class="mr-5px" icon="ep:refresh" /> 重置</el-button>
        <el-button
          type="primary"
          plain
          @click="openForm('create')"
          v-hasPermi="['wms:product:create']"
        >
          <Icon class="mr-5px" icon="ep:plus" /> 新增
        </el-button>
        <el-button
          type="success"
          plain
          @click="handleImport"
          v-hasPermi="['wms:product:import']"
        >
          <Icon class="mr-5px" icon="ep:upload" /> 导入
        </el-button>
        <el-button
          type="success"
          plain
          @click="handleExport"
          :loading="exportLoading"
          v-hasPermi="['wms:product:export']"
        >
          <Icon class="mr-5px" icon="ep:download" /> 导出
        </el-button>
        <el-button
          type="danger"
          plain
          :disabled="!selectedIds.length"
          @click="handleBatchDelete"
          v-hasPermi="['wms:product:delete']"
        >
          <Icon class="mr-5px" icon="ep:delete" /> 批量删除
        </el-button>
        <el-button
          type="success"
          plain
          :disabled="!selectedIds.length"
          @click="handleBatchEnable"
          v-hasPermi="['wms:product:update']"
        >
          <Icon class="mr-5px" icon="ep:check" /> 批量启用
        </el-button>
        <el-button
          type="warning"
          plain
          :disabled="!selectedIds.length"
          @click="handleBatchDisable"
          v-hasPermi="['wms:product:update']"
        >
          <Icon class="mr-5px" icon="ep:close" /> 批量禁用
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
      <el-table-column label="产品名称" align="center" prop="name" min-width="110" />
      <el-table-column label="规格" align="center" min-width="160">
        <template #default="{ row }">
          <span v-if="row.spec1">{{ row.spec1 }}</span>
          <span v-if="row.spec2"> * {{ row.spec2 }}</span>
          <span v-if="row.spec3"> * {{ row.spec3 }}</span>
          <span v-if="!row.spec1 && !row.spec2 && !row.spec3">-</span>
        </template>
      </el-table-column>
      <el-table-column label="单位" align="center" min-width="70">
        <template #default="{ row }">
          {{ getUnitName(row.unitId) }}
        </template>
      </el-table-column>
      <el-table-column label="总库存" align="center" min-width="80">
        <template #default="{ row }">
          {{ row.totalStock || 0 }}
        </template>
      </el-table-column>
      <el-table-column label="未分配" align="center" min-width="80">
        <template #default="{ row }">
          {{ row.unallocatedStock || 0 }}
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status" min-width="70">
        <template #default="{ row }">
          <el-tag v-if="row.status === 1" type="success">启用</el-tag>
          <el-tag v-else type="danger">禁用</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="更新时间" align="center" prop="updateTime" min-width="190">
        <template #default="{ row }">
          {{ formatDate(row.updateTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" fixed="right" min-width="360">
        <template #default="{ row }">
          <el-button
            link
            type="primary"
            @click="openForm('update', row.id)"
            v-hasPermi="['wms:product:update']"
          >
            编辑
          </el-button>
          <el-button
            link
            type="primary"
            @click="handleBom(row)"
            v-hasPermi="['wms:product:bom']"
          >
            材料维护
          </el-button>
          <el-button
            link
            type="primary"
            @click="handleStockDetail(row)"
          >
            库存明细
          </el-button>
          <el-button
            link
            type="danger"
            @click="handleDelete(row.id)"
            v-hasPermi="['wms:product:delete']"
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

    <ProductForm ref="formRef" @success="getList" />
    <ProductBom ref="bomRef" @success="getList" />
    <ProductTransfer ref="transferRef" @success="getList" />
    <ProductStockDetail ref="stockDetailRef" />
  </ContentWrap>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ProductVO, getProductPage, deleteProduct, batchDeleteProduct, updateProductStatus, exportProduct } from '@/api/wms/product'
import { getUnitSimpleList } from '@/api/wms/unit'
import ProductForm from './ProductForm.vue'
import ProductBom from './ProductBom.vue'
import ProductTransfer from './ProductTransfer.vue'
import ProductStockDetail from './ProductStockDetail.vue'
import download from '@/utils/download'
import { formatDate } from '@/utils/formatTime'

const message = useMessage()

const loading = ref(true)
const exportLoading = ref(false)
const list = ref<ProductVO[]>([])
const total = ref(0)
const selectedIds = ref<number[]>([])
const unitList = ref<any[]>([])

const getUnitName = (unitId: number | undefined) => {
  if (!unitId) return '-'
  const unit = unitList.value.find(item => item.id === unitId)
  return unit?.name || unit?.shortName || '-'
}

const getUnitList = async () => {
  try {
    const data = await getUnitSimpleList()
    unitList.value = data || []
  } catch {
    unitList.value = []
  }
}

const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  name: undefined,
  unitId: undefined,
  status: undefined
})

const queryFormRef = ref()
const formRef = ref()
const bomRef = ref()
const transferRef = ref()
const stockDetailRef = ref()

const handleQuery = () => {
  queryParams.pageNo = 1
  getList()
}

const getList = async () => {
  loading.value = true
  try {
    const data = await getProductPage(queryParams)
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

const handleSelectionChange = (rows: ProductVO[]) => {
  selectedIds.value = rows.map((row) => row.id!)
}

const openForm = (type: string, id?: number) => {
  formRef.value.open(type, id)
}

const handleDelete = async (id: number) => {
  await message.confirm('是否确认删除选中的数据?')
  await deleteProduct(id)
  message.success('删除成功')
  getList()
}

const handleBatchDelete = async () => {
  await message.confirm('是否确认删除选中的数据?')
  await batchDeleteProduct(selectedIds.value)
  message.success('删除成功')
  getList()
}

const handleBatchEnable = async () => {
  await message.confirm('是否确认启用选中的产品?')
  await Promise.all(selectedIds.value.map(id => updateProductStatus(id, 1)))
  message.success('启用成功')
  getList()
}

const handleBatchDisable = async () => {
  await message.confirm('是否确认禁用选中的产品?')
  await Promise.all(selectedIds.value.map(id => updateProductStatus(id, 0)))
  message.success('禁用成功')
  getList()
}

const handleBom = (row: ProductVO) => {
  bomRef.value.open(row.id!, row.name)
}

const handleTransfer = (row: ProductVO) => {
  transferRef.value.open(row)
}

const handleStockDetail = (row: ProductVO) => {
  stockDetailRef.value.open(row)
}

const handleImport = () => {
  message.info('导入功能开发中')
}

const handleExport = async () => {
  try {
    await message.exportConfirm()
    exportLoading.value = true
    const params: any = { pageNo: 1 }
    if (queryParams.name) params.name = queryParams.name
    if (queryParams.unitId) params.unitId = queryParams.unitId
    if (queryParams.status !== undefined) params.status = queryParams.status
    const data = await exportProduct(params)
    download.excel(data, '产品列表.xls')
  } catch {
  } finally {
    exportLoading.value = false
  }
}

onMounted(() => {
  getList()
  getUnitList()

  window.addEventListener('product-list-refresh', handleProductListRefresh)
})

onUnmounted(() => {
  window.removeEventListener('product-list-refresh', handleProductListRefresh)
})

const handleProductListRefresh = () => {
  getList()
}
</script>
