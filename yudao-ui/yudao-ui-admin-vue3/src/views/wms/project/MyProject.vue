<template>
  <ContentWrap>
    <el-form
      ref="queryFormRef"
      :inline="true"
      :model="queryParams"
      class="-mb-15px"
      label-width="68px"
    >
      <el-form-item label="项目名称" prop="name">
        <el-input
          v-model="queryParams.name"
          class="!w-240px"
          clearable
          placeholder="请输入项目名称"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="项目编号" prop="code">
        <el-input
          v-model="queryParams.code"
          class="!w-240px"
          clearable
          placeholder="请输入项目编号"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="项目状态" prop="projectStatus">
        <el-select v-model="queryParams.projectStatus" class="!w-240px" clearable placeholder="请选择项目状态">
          <el-option label="进行中" :value="0" />
          <el-option label="已结束" :value="1" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon class="mr-5px" icon="ep:search" /> 搜索</el-button>
        <el-button @click="handleReset"><Icon class="mr-5px" icon="ep:refresh" /> 重置</el-button>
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
      <el-table-column align="center" label="项目名称" min-width="140" prop="name" />
      <el-table-column align="center" label="项目编号" min-width="150" prop="code" />
      <el-table-column align="center" label="负责人" min-width="100" prop="managerName" />
      <el-table-column align="center" label="联系电话" min-width="120" prop="managerPhone" />
      <el-table-column align="center" label="状态" min-width="100" prop="projectStatus">
        <template #default="{ row }">
          <el-tag v-if="row.projectStatus === 0" type="success">进行中</el-tag>
          <el-tag v-else type="info">已结束</el-tag>
        </template>
      </el-table-column>
      <el-table-column align="center" label="开始时间" min-width="160" prop="startTime">
        <template #default="{ row }">
          {{ row.startTime ? formatDate(row.startTime) : '-' }}
        </template>
      </el-table-column>
      <el-table-column align="center" label="结束时间" min-width="160" prop="endTime">
        <template #default="{ row }">
          {{ row.endTime ? formatDate(row.endTime) : '-' }}
        </template>
      </el-table-column>
      <el-table-column align="center" label="备注" min-width="160" prop="remark" />
      <el-table-column
        v-if="hasMyProjectSubmitPerm"
        align="center"
        fixed="right"
        label="操作"
        min-width="220"
      >
        <template #default="{ row }">
          <el-button
            link
            type="primary"
            @click="handleProjectOut(row)"
          >
            项目出库
          </el-button>
          <el-button
            link
            type="primary"
            @click="handleProductOut(row)"
            v-hasPermi="['wms:product-out:create']"
          >
            出库申请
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

  <ProjectOutForm ref="projectOutFormRef" @success="getList" />
</template>

<script lang="ts" setup>
import { projectApi } from '@/api/wms/project'
import { formatDate } from '@/utils/formatTime'
import { checkPermi } from '@/utils/permission'
import ProjectOutForm from './projectOut/ProjectOutForm.vue'

defineOptions({ name: 'MyProject' })

const router = useRouter()
const projectOutFormRef = ref()
const hasMyProjectSubmitPerm = computed(() => checkPermi(['wms:project:my-project:submit']))
const loading = ref(true)
const total = ref(0)
const list = ref<any[]>([])
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  name: undefined,
  code: undefined,
  projectStatus: undefined
})

const queryFormRef = ref()

const getList = async () => {
  loading.value = true
  try {
    const res = await projectApi.getMyProjectPage(queryParams)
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

const handleReset = () => {
  queryFormRef.value?.resetFields()
  handleQuery()
}

const handleProductOut = (row: any) => {
  router.push({
    path: '/wms/product-out/form',
    query: {
      projectId: row.id,
      projectName: row.name,
      projectCode: row.code
    }
  })
}

const handleProjectOut = (row: any) => {
  projectOutFormRef.value.open('create', {
    projectId: row.id,
    projectName: row.name,
    projectCode: row.code
  })
}

onMounted(() => {
  getList()
})
</script>
