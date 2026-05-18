<template>
  <ContentWrap>
    <!-- 搜索工作栏 -->
    <el-form
      class="-mb-15px"
      :model="queryParams"
      ref="queryFormRef"
      :inline="true"
      label-width="68px"
    >
      <el-form-item label="工具名称" prop="toolName">
        <el-input
          v-model="queryParams.toolName"
          placeholder="请输入工具名称"
          clearable
          @keyup.enter="handleQuery"
          class="!w-240px"
        />
      </el-form-item>
      <el-form-item label="工具单位" prop="unitId">
        <el-select v-model="queryParams.unitId" placeholder="请选择工具单位" clearable class="!w-240px">
          <el-option
            v-for="unit in unitList"
            :key="unit.id"
            :label="unit.name"
            :value="unit.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon icon="ep:search" class="mr-5px" /> 搜索</el-button>
        <el-button @click="resetQuery"><Icon icon="ep:refresh" class="mr-5px" /> 重置</el-button>
        <el-button
          type="primary"
          plain
          @click="openForm('create')"
          v-hasPermi="['wms:tool:create']"
        >
          <Icon icon="ep:plus" class="mr-5px" /> 新增
        </el-button>
        <el-button
          type="success"
          plain
          @click="handleImport"
          v-hasPermi="['wms:tool:import']"
        >
          <Icon icon="ep:upload" class="mr-5px" /> 导入
        </el-button>
        <el-button
          type="success"
          plain
          @click="handleExport"
          :loading="exportLoading"
          v-hasPermi="['wms:tool:export']"
        >
          <Icon icon="ep:download" class="mr-5px" /> 导出
        </el-button>
        <el-button
            type="danger"
            plain
            :disabled="isEmpty(checkedIds)"
            @click="handleDeleteBatch"
            v-hasPermi="['wms:tool:delete']"
        >
          <Icon icon="ep:delete" class="mr-5px" /> 批量删除
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <!-- 列表 -->
  <ContentWrap>
    <el-table
        style="width: 100%"
        row-key="id"
        v-loading="loading"
        :data="list"
        :stripe="true"
        :show-overflow-tooltip="true"
        @selection-change="handleRowCheckboxChange"
    >
    <el-table-column type="selection" width="55" />
      <el-table-column label="工具名称" align="center" prop="toolName" min-width="120" show-overflow-tooltip />
      <el-table-column label="规格" align="center" min-width="160">
        <template #default="{ row }">
          <span v-if="row.spec1">{{ row.spec1 }}</span>
          <span v-if="row.spec2"> * {{ row.spec2 }}</span>
          <span v-if="row.spec3"> * {{ row.spec3 }}</span>
          <span v-if="!row.spec1 && !row.spec2 && !row.spec3">-</span>
        </template>
      </el-table-column>
      <el-table-column label="总数" align="center" min-width="80">
        <template #default="{ row }">
          {{ (row.stockNum || 0) + (row.borrowedNum || 0) }}
        </template>
      </el-table-column>
      <el-table-column label="已借出" align="center" prop="borrowedNum" min-width="80" />
      <el-table-column label="剩余" align="center" prop="stockNum" min-width="80" />
      <el-table-column label="工具单位" align="center" min-width="90">
        <template #default="scope">
          <span>{{ getUnitName(scope.row.unitId) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status" min-width="80">
        <template #default="scope">
          <el-tag v-if="scope.row.status === 1" type="success">启用</el-tag>
          <el-tag v-else type="danger">禁用</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="更新时间" align="center" prop="updateTime" min-width="180">
        <template #default="scope">
          <span>{{ scope.row.updateTime || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="remark" min-width="120" show-overflow-tooltip />
      <el-table-column label="操作" align="center" fixed="right" min-width="280">
        <template #default="scope">
          <div class="action-buttons">
            <el-button
              link
              :type="scope.row.status === 1 ? 'danger' : 'success'"
              @click="handleToggleStatus(scope.row)"
              v-hasPermi="['wms:tool:update']"
            >
              {{ scope.row.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-button
              link
              type="primary"
              @click="openForm('update', scope.row.id)"
              v-hasPermi="['wms:tool:update']"
            >
              编辑
            </el-button>
            <el-button
              link
              type="warning"
              @click="openLoanDialog(scope.row)"
              v-hasPermi="['wms:tool:query']"
            >
              借用记录
            </el-button>
            <el-button
              link
              type="danger"
              @click="handleDelete(scope.row.id)"
              v-hasPermi="['wms:tool:delete']"
            >
              删除
            </el-button>
          </div>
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

  <!-- 表单弹窗：添加/修改 -->
  <ToolsForm ref="formRef" @success="getList" />
  <ToolLoanDialog ref="loanDialogRef" />
  <ToolsImportForm ref="importFormRef" @success="getList" />
</template>

<script setup lang="ts">
import { DICT_TYPE } from '@/utils/dict'
import { isEmpty } from '@/utils/is'
import download from '@/utils/download'
import { ToolsApi, Tools } from '@/api/wms/tools'
import { getUnitSimpleList } from '@/api/wms/unit'
import ToolsForm from './ToolsForm.vue'
import ToolLoanDialog from './ToolLoanDialog.vue'
import ToolsImportForm from './ToolsImportForm.vue'

/** 工具 列表 */
defineOptions({ name: 'Tools' })

const message = useMessage() // 消息弹窗
const { t } = useI18n() // 国际化

const loading = ref(true) // 列表的加载中
const list = ref<Tools[]>([]) // 列表的数据
const total = ref(0) // 列表的总页数
const unitList = ref<any[]>([]) // 单位列表
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  toolName: undefined,
  spec1: undefined,
  spec2: undefined,
  spec3: undefined,
  unitId: undefined,
  picUrl: undefined
})
const queryFormRef = ref() // 搜索的表单
const exportLoading = ref(false) // 导出的加载中

/** 获取单位名称 */
const getUnitName = (unitId) => {
  if (!unitId) return '-'
  const unit = unitList.value.find(u => u.id === unitId)
  return unit ? unit.name : '-'
}

/** 查询列表 */
const getList = async () => {
  loading.value = true
  try {
    const data = await ToolsApi.getToolsPage(queryParams)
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

/** 查看借还记录 */
const loanDialogRef = ref()
const openLoanDialog = (row: Tools) => {
  loanDialogRef.value.open(row.id)
}

/** 状态切换 */
const handleToggleStatus = async (row: any) => {
  try {
    const newStatus = row.status === 1 ? 0 : 1
    const tips = newStatus === 1 ? '启用' : '禁用'
    await ToolsApi.updateTools({ id: row.id, status: newStatus })
    message.success(tips + '成功')
    await getList()
  } catch {}
}

/** 删除按钮操作 */
const handleDelete = async (id: number) => {
  try {
    // 删除的二次确认
    await message.delConfirm()
    // 发起删除
    await ToolsApi.deleteTools(id)
    message.success(t('common.delSuccess'))
    // 刷新列表
    await getList()
  } catch {}
}

/** 批量删除工具 */
const handleDeleteBatch = async () => {
  try {
    // 删除的二次确认
    await message.delConfirm()
    await ToolsApi.deleteToolsList(checkedIds.value);
    message.success(t('common.delSuccess'))
    await getList();
  } catch {}
}

const checkedIds = ref<number[]>([])
const handleRowCheckboxChange = (records: Tools[]) => {
  checkedIds.value = records.map((item) => item.id);
}

/** 导出按钮操作 */
const handleExport = async () => {
  try {
    // 导出的二次确认
    await message.exportConfirm()
    // 发起导出
    exportLoading.value = true
    const data = await ToolsApi.exportTools(queryParams)
    download.excel(data, '工具列表.xls')
  } catch {
  } finally {
    exportLoading.value = false
  }
}

/** 导入按钮操作 */
const importFormRef = ref()
const handleImport = () => {
  importFormRef.value.open()
}

/** 初始化 **/
onMounted(async () => {
  await loadUnitList()
  getList()
})

const loadUnitList = async () => {
  unitList.value = await getUnitSimpleList()
}
</script>
<style scoped>
.action-buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}
</style>