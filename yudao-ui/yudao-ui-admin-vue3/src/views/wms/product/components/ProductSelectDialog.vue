<template>
  <Dialog v-model="dialogVisible" title="选择产品" width="70%">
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
        <el-form-item>
          <el-button @click="handleQuery"><Icon class="mr-5px" icon="ep:search" /> 搜索</el-button>
          <el-button @click="resetQuery"><Icon class="mr-5px" icon="ep:refresh" /> 重置</el-button>
        </el-form-item>
      </el-form>
    </ContentWrap>

    <ContentWrap>
      <el-table v-loading="loading" :data="list" show-overflow-tooltip @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" />
        <el-table-column label="产品名称" align="center" prop="name" min-width="120" />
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
        <el-table-column label="库存" align="center" min-width="80">
          <template #default="{ row }">
            {{ row.stockQty ?? 0 }}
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

    <template #footer>
      <el-button @click="dialogVisible = false">取 消</el-button>
      <el-button type="primary" @click="handleConfirm">确 定</el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts" name="ProductSelectDialog">
import { getProductPage } from '@/api/wms/product'
import { getUnitSimpleList } from '@/api/wms/unit'

const dialogVisible = ref(false)
const loading = ref(true)
const queryFormRef = ref()
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  name: undefined,
  unitId: undefined
})
const total = ref(0)
const list = ref<any[]>([])
const selectedProducts = ref<any[]>([])
const unitList = ref<any[]>([])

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

const getUnitListData = async () => {
  try {
    const data = await getUnitSimpleList()
    unitList.value = data
  } catch (error) {
    console.error('获取单位列表失败:', error)
  }
}

const getUnitName = (unitId: number) => {
  const unit = unitList.value.find((u: any) => u.id === unitId)
  return unit ? unit.name : '-'
}

const handleQuery = () => {
  queryParams.pageNo = 1
  getList()
}

const resetQuery = () => {
  queryFormRef.value?.resetFields()
  handleQuery()
}

const handleSelectionChange = (selection: any[]) => {
  selectedProducts.value = selection
}

const handleConfirm = () => {
  if (selectedProducts.value.length === 0) {
    useMessage().warning('请选择至少一个产品')
    return
  }
  emit('confirm', selectedProducts.value)
  dialogVisible.value = false
}

const open = () => {
  dialogVisible.value = true
  queryParams.pageNo = 1
  queryParams.name = undefined
  queryParams.unitId = undefined
  selectedProducts.value = []
  getList()
  getUnitListData()
}

const emit = defineEmits(['confirm'])

defineExpose({ open })
</script>
