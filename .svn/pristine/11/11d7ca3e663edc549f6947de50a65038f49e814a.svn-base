<template>
  <ContentWrap>
    <!-- 搜索工作栏 -->
    <el-form
      class="-mb-15px"
      :model="queryParams"
      ref="queryFormRef"
      :inline="true"
      label-width="80px"
    >
      <el-form-item label="出库单号" prop="outNo">
        <el-input
          v-model="queryParams.outNo"
          placeholder="请输入出库单号"
          clearable
          @keyup.enter="handleQuery"
          class="!w-240px"
        />
      </el-form-item>
      <el-form-item label="出库方式" prop="outMode">
        <el-select v-model="queryParams.outMode" placeholder="请选择" clearable class="!w-240px">
          <el-option label="单独出库" :value="1" />
          <el-option label="按产品领料" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item label="出库日期" prop="outDate">
        <el-date-picker
          v-model="queryParams.outDate"
          value-format="YYYY-MM-DD HH:mm:ss"
          type="daterange"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          class="!w-240px"
        />
      </el-form-item>
      <el-form-item label="业务状态" prop="bizStatus">
        <el-select v-model="queryParams.bizStatus" placeholder="请选择" clearable class="!w-240px">
          <el-option label="草稿" :value="0" />
          <el-option label="已确认" :value="1" />
          <el-option label="已作废" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon icon="ep:search" class="mr-5px" /> 搜索</el-button>
        <el-button @click="resetQuery"><Icon icon="ep:refresh" class="mr-5px" /> 重置</el-button>
        <el-button
          type="primary"
          plain
          @click="openForm('create')"
          v-hasPermi="['wms:materialOut:create']"
        >
          <Icon icon="ep:plus" class="mr-5px" /> 新增
        </el-button>
        <el-button
          type="success"
          plain
          @click="handleExport"
          :loading="exportLoading"
          v-hasPermi="['wms:materialOut:export']"
        >
          <Icon icon="ep:download" class="mr-5px" /> 导出
        </el-button>
        <el-button
          type="danger"
          plain
          @click="handleBatchDelete"
          :disabled="multipleSelection.length === 0"
          v-hasPermi="['wms:materialOut:delete']"
        >
          <Icon icon="ep:delete" class="mr-5px" /> 批量删除
        </el-button>
        <el-button
          type="success"
          plain
          @click="handleBatchConfirm"
          :disabled="multipleSelection.length === 0"
          v-hasPermi="['wms:materialOut:confirm']"
        >
          <Icon icon="ep:check" class="mr-5px" /> 批量确认
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <!-- 列表 -->
  <ContentWrap>
    <el-table
      v-loading="loading"
      :data="list"
      :stripe="true"
      :show-overflow-tooltip="true"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="55" />
      <el-table-column label="出库单号" align="center" prop="outNo" min-width="200" />
      <el-table-column label="出库日期" align="center" prop="outDate" width="170">
        <template #default="scope">
          <span>{{ formatDate(scope.row.outDate, 'YYYY-MM-DD HH:mm:ss') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="出库方式" align="center" prop="outMode" width="120">
        <template #default="scope">
          <el-tag v-if="scope.row.outMode === 2" type="warning">按产品领料</el-tag>
          <el-tag v-else type="info">单独出库</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="项目" align="center" prop="projectName" min-width="150" />
      <el-table-column label="业务状态" align="center" prop="bizStatus" width="100">
        <template #default="scope">
          <el-tag v-if="scope.row.bizStatus === 0" type="info">草稿</el-tag>
          <el-tag v-else-if="scope.row.bizStatus === 1" type="success">已确认</el-tag>
          <el-tag v-else-if="scope.row.bizStatus === 2" type="danger">已作废</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="出库明细" align="center" min-width="200" show-overflow-tooltip>
        <template #default="{ row }">
          <span v-if="row.items && row.items.length">
            {{ row.items.map(item => item.materialName).filter(Boolean).join('、') }}
          </span>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="remark" min-width="150" />
      <el-table-column label="创建人" align="center" prop="creatorName" width="100" />
      <el-table-column label="创建时间" align="center" prop="createTime" width="180">
        <template #default="scope">
          <span>{{ formatDate(scope.row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column v-if="hasAnyRowActionPerm" label="操作" align="center" fixed="right" width="220">
        <template #default="scope">
          <el-button
            link
            type="primary"
            @click="handleDetail(scope.row.id)"
            v-hasPermi="['wms:materialOut:query']"
          >
            详情
          </el-button>
          <el-button
            link
            type="primary"
            @click="openForm('update', scope.row.id)"
            v-if="scope.row.bizStatus === 0"
            v-hasPermi="['wms:materialOut:update']"
          >
            编辑
          </el-button>
          <el-button
            link
            type="success"
            @click="handleConfirm(scope.row.id)"
            v-if="scope.row.bizStatus === 0"
            v-hasPermi="['wms:materialOut:confirm']"
          >
            确认
          </el-button>
          <el-button
            link
            type="danger"
            @click="cancelMaterialOut(scope.row.id)"
            v-if="scope.row.bizStatus === 1"
            v-hasPermi="['wms:materialOut:cancel']"
          >
            作废
          </el-button>
          <el-button
            link
            type="danger"
            @click="handleDelete(scope.row.id)"
            v-if="scope.row.bizStatus === 0"
            v-hasPermi="['wms:materialOut:delete']"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <!-- 分页 -->
    <Pagination
      :total="total"
      v-model:page="queryParams.pageNo"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />
  </ContentWrap>

  <!-- 表单弹窗：新增/修改 -->
  <MaterialOutForm ref="formRef" @success="getList" />
  <!-- 详情弹窗 -->
  <MaterialOutDetail ref="detailRef" />
</template>

<script setup lang="ts">
import { formatDate } from '@/utils/formatTime'
import download from '@/utils/download'
import { checkPermi } from '@/utils/permission'
import { materialOutApi } from '@/api/wms/materialOut'
import MaterialOutForm from './MaterialOutForm.vue'
import MaterialOutDetail from './MaterialOutDetail.vue'

defineOptions({ name: 'WmsMaterialOut' })

const message = useMessage() // 消息弹窗
const { t } = useI18n() // 国际化

const loading = ref(true) // 列表的加载中
const list = ref([]) // 列表的数据
const total = ref(0) // 列表的总页数
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  outNo: undefined,
  outMode: undefined,
  outDate: [],
  bizStatus: undefined
})
const queryFormRef = ref() // 搜索表单
const exportLoading = ref(false) // 导出的加载中
const hasAnyRowActionPerm = computed(
  () =>
    checkPermi(['wms:materialOut:query']) ||
    checkPermi(['wms:materialOut:update']) ||
    checkPermi(['wms:materialOut:confirm']) ||
    checkPermi(['wms:materialOut:cancel']) ||
    checkPermi(['wms:materialOut:delete'])
)

/** 查询列表 */
const getList = async () => {
  loading.value = true
  try {
    const data = await materialOutApi.getMaterialOutPage(queryParams)
    list.value = data.list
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
const handleDetail = (id: number) => {
  detailRef.value.open(id)
}

/** 删除按钮操作 */
const handleDelete = async (id: number) => {
  try {
    // 删除的二次确认
    await message.delConfirm()
    // 发起删除
    await materialOutApi.deleteMaterialOut(id)
    message.success(t('common.delSuccess'))
    // 刷新列表
    await getList()
  } catch {}
}

/** 确认出库 */
const handleConfirm = async (id: number) => {
  try {
    await message.confirm('确定要确认该出库单吗？确认后将正式扣减库存', '提示')
    await materialOutApi.confirmMaterialOut(id)
    message.success('单据已确认出库')
    await getList()
  } catch {}
}

/** 作废单据 */
const cancelMaterialOut = async (id: number) => {
  try {
    await message.confirm('确定要作废该出库单吗？作废后将补回已扣减的库存', '警告')
    await materialOutApi.cancelMaterialOut(id)
    message.success('单据已作废')
    await getList()
  } catch {}
}

/** 导出按钮操作 */
const handleExport = async () => {
  try {
    // 导出的二次确认
    await message.exportConfirm()
    // 发起导出
    exportLoading.value = true
    const params: any = { pageNo: 1 }
    if (queryParams.outNo) params.outNo = queryParams.outNo
    if (queryParams.outMode) params.outMode = queryParams.outMode
    if (queryParams.bizStatus !== undefined) params.bizStatus = queryParams.bizStatus
    if (queryParams.outDate) params.outDate = queryParams.outDate
    // 如果有选中项，则只导出选中项
    if (multipleSelection.value.length > 0) {
      params.ids = multipleSelection.value.map((item) => item.id)
    }
    const data = await materialOutApi.exportMaterialOut(params)
    download.excel(data, '材料出库单.xls')
  } catch {
  } finally {
    exportLoading.value = false
  }
}

/** 多选框选中数据 */
const multipleSelection = ref<any[]>([])
const handleSelectionChange = (val: any[]) => {
  multipleSelection.value = val
}

/** 批量删除 */
const handleBatchDelete = async () => {
  const ids = multipleSelection.value.map((item) => item.id)
  if (multipleSelection.value.some((item) => item.bizStatus !== 0)) {
    return message.error('只有草稿状态的单据才允许删除')
  }
  try {
    await message.delConfirm()
    await materialOutApi.batchDeleteMaterialOut(ids)
    message.success(t('common.delSuccess'))
    await getList()
  } catch {}
}

/** 批量确认 */
const handleBatchConfirm = async () => {
  const ids = multipleSelection.value.map((item) => item.id)
  if (multipleSelection.value.some((item) => item.bizStatus !== 0)) {
    return message.error('只有草稿状态的单据才允许批量确认')
  }
  try {
    await message.confirm('确定要批量确认这些出库单吗？')
    await materialOutApi.batchConfirmMaterialOut(ids)
    message.success('批量确认成功')
    await getList()
  } catch {}
}

/** 初始化 **/
onMounted(() => {
  getList()
})
</script>
