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
      <el-form-item label="单号" prop="loanNo">
        <el-input
          v-model="queryParams.loanNo"
          placeholder="请输入单号"
          clearable
          @keyup.enter="handleQuery"
          class="!w-240px"
        />
      </el-form-item>
      <el-form-item label="所属项目" prop="projectId">
        <el-select
          v-model="queryParams.projectId"
          clearable
          placeholder="请选择项目"
          class="!w-240px"
        >
          <el-option
            v-for="project in projectList"
            :key="project.id"
            :label="project.name"
            :value="project.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="工具名称" prop="toolName">
        <el-input
          v-model="queryParams.toolName"
          placeholder="请输入工具名称"
          clearable
          @keyup.enter="handleQuery"
          class="!w-240px"
        />
      </el-form-item>
      <br />
      <el-form-item label="借出日期" prop="borrowTime">
        <el-date-picker
          v-model="queryParams.borrowTime"
          value-format="YYYY-MM-DD HH:mm:ss"
          type="daterange"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          :default-time="[new Date('1 00:00:00'), new Date('1 23:59:59')]"
          class="!w-220px"
        />
      </el-form-item>
      <el-form-item label="借用人" prop="borrowerName">
        <el-tree-select
          v-model="queryParams.borrowerName"
          :data="userTreeData"
          :props="{ label: 'name', children: 'children', value: 'id' }"
          check-strictly
          clearable
          placeholder="请选择借用人"
          class="!w-240px"
        />
      </el-form-item>
      <el-form-item label="是否归还" prop="returned">
        <el-select v-model="queryParams.returned" placeholder="请选择" clearable class="!w-120px">
          <el-option label="是" :value="1" />
          <el-option label="否" :value="0" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon icon="ep:search" class="mr-5px" /> 搜索</el-button>
        <el-button @click="resetQuery"><Icon icon="ep:refresh" class="mr-5px" /> 重置</el-button>
        <el-button type="primary" plain @click="openForm('create')" v-hasPermi="['wms:toolLoan:create']">
          <Icon icon="ep:plus" class="mr-5px" /> 新增
        </el-button>
        <el-button type="success" plain @click="handleExport" :loading="exportLoading" v-hasPermi="['wms:toolLoan:export']">
          <Icon icon="ep:download" class="mr-5px" /> 导出
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <!-- 列表 -->
  <ContentWrap>
    <el-table
      row-key="id"
      v-loading="loading"
      :data="list"
      :stripe="true"
      :show-overflow-tooltip="true"
    >
      <el-table-column label="单号" align="center" prop="loanNo" width="150" />
      <el-table-column label="所属项目" align="center" prop="projectName" />
      <el-table-column label="工具名称" align="center" prop="toolName" width="120" />
      <el-table-column label="借用人" align="center" prop="borrowerName" width="100" />
      <el-table-column label="借用数量" align="center" prop="borrowNum" width="90" />
      <el-table-column
        label="借出时间"
        align="center"
        prop="borrowTime"
        :formatter="dateFormatter"
        width="180px"
      />
      <el-table-column label="是否归还" align="center" prop="returned">
        <template #default="scope">
          <el-tag :type="scope.row.returned === 1 ? 'success' : 'danger'">
            {{ scope.row.returned === 1 ? '是' : '否' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column
        label="归还时间"
        align="center"
        prop="returnTime"
        :formatter="dateFormatter"
        width="180px"
      />
      <el-table-column label="操作" align="center" min-width="150px">
        <template #default="scope">
          <el-button
            link
            type="success"
            @click="handleReturn(scope.row)"
            v-hasPermi="['wms:toolLoan:return']"
            :disabled="scope.row.returned === 1"
          >
            归还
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

  <!-- 表单弹窗：添加/修改 -->
  <ToolBorrowForm ref="formRef" @success="getList" />
  <!-- 归还弹窗 -->
  <ToolReturnDialog ref="returnDialogRef" @success="getList" />
</template>

<script setup lang="ts">
import { DICT_TYPE, getIntDictOptions } from '@/utils/dict'
import { dateFormatter } from '@/utils/formatTime'
import download from '@/utils/download'
import { isEmpty } from '@/utils/is'
import { ToolBorrowApi, ToolBorrow } from '@/api/wms/toolborrow'
import { projectApi } from '@/api/wms/project'
import { getSimpleDeptList } from '@/api/system/dept'
import { getSimpleUserList } from '@/api/system/user'
import ToolBorrowForm from './ToolBorrowForm.vue'
import ToolReturnDialog from './ToolReturnDialog.vue'

/** 工具借出归还 列表 */
defineOptions({ name: 'ToolBorrow' })

const message = useMessage()
const { t } = useI18n()

const loading = ref(true)
const list = ref<ToolBorrow[]>([])
const total = ref(0)
const exportLoading = ref(false)
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  loanNo: undefined,
  projectId: undefined,
  toolName: undefined,
  borrowTime: [],
  borrowerName: undefined,
  returned: undefined
})
const queryFormRef = ref()
const projectList = ref<any[]>([])
const formRef = ref()
const returnDialogRef = ref()
const userTreeData = ref<any[]>([])

/** 加载用户树形数据（部门+人员） */
const loadUserTreeData = async () => {
  try {
    const [deptList, userList] = await Promise.all([getSimpleDeptList(), getSimpleUserList()])

    // 构建树形结构
    const tree = deptList.map((dept) => ({
      id: `dept_${dept.id}`,
      name: dept.name,
      children: userList
        .filter((user) => user.deptId === dept.id)
        .map((user) => ({
          id: user.nickname || user.username,
          name: user.nickname || user.username
        }))
    }))
    userTreeData.value = tree
  } catch (e) {
    console.error('加载用户树失败', e)
  }
}

/** 归还按钮操作 */
const handleReturn = (row: ToolBorrow) => {
  returnDialogRef.value.open(row)
}

/** 查询列表 */
const getList = async () => {
  loading.value = true
  try {
    const params = {
      pageNo: queryParams.pageNo,
      pageSize: queryParams.pageSize,
      loanNo: queryParams.loanNo,
      projectId: queryParams.projectId,
      toolName: queryParams.toolName,
      borrowerName: queryParams.borrowerName,
      borrowTime: queryParams.borrowTime,
      returned: queryParams.returned
    }
    const data = await ToolBorrowApi.getToolBorrowPage(params)
    list.value = (data.list || []).sort((a, b) => {
      if (a.returned !== b.returned) return a.returned - b.returned
      return new Date(b.borrowTime).getTime() - new Date(a.borrowTime).getTime()
    })
    total.value = data.total
  } catch (e) {
    console.error('加载列表失败', e)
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
const openForm = (type: string, id?: number) => {
  formRef.value.open(type, id)
}

/** 删除按钮操作 */
const handleDelete = async (id: number) => {
  try {
    await message.delConfirm()
    await ToolBorrowApi.deleteToolBorrow(id)
    message.success(t('common.delSuccess'))
    await getList()
  } catch {}
}

/** 导出按钮操作 */
const handleExport = async () => {
  try {
    await message.exportConfirm()
    exportLoading.value = true
    const data = await ToolBorrowApi.exportToolBorrow(queryParams)
    download.excel(data, '工具借用记录.xls')
  } catch {
  } finally {
    exportLoading.value = false
  }
}

/** 初始化 **/
onMounted(async () => {
  try {
    projectList.value = await projectApi.getProjectSimpleList()
    await loadUserTreeData()
  } catch (e) {
    console.error('加载项目列表失败', e)
  }
  getList()
})
</script>
