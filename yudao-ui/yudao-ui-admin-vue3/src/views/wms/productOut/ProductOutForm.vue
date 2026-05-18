<template>
  <Dialog :title="dialogTitle" v-model="dialogVisible" width="900px">
    <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="项目名称" prop="projectId">
            <el-select v-model="formData.projectId" placeholder="请选择项目" class="!w-full" filterable>
              <el-option v-for="project in projectList" :key="project.id" :label="project.name" :value="project.id" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="出库类型" prop="outType">
            <el-select v-model="formData.outType" placeholder="请选择出库类型" class="!w-full">
              <el-option label="项目出库" :value="1" />
              <el-option label="其他出库" :value="2" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="申请时间" prop="applyTime">
            <el-date-picker
              v-model="formData.applyTime"
              type="datetime"
              placeholder="请选择申请时间"
              class="!w-full"
              value-format="YYYY-MM-DD HH:mm:ss"
            />
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="备注" prop="remark">
        <el-input v-model="formData.remark" type="textarea" placeholder="请输入备注" />
      </el-form-item>

      <el-form-item label="出库明细">
        <div class="w-full">
          <el-button type="primary" size="small" @click="handleAddItem">
            <Icon class="mr-5px" icon="ep:plus" /> 添加产品
          </el-button>
          <el-table :data="formData.items" class="mt-10px" border>
            <el-table-column label="产品" prop="productId" min-width="200">
              <template #default="{ row, $index }">
                <el-select v-model="row.productId" placeholder="请选择产品" filterable @change="handleProductChange(row, $index)">
                  <el-option v-for="product in productList" :key="product.id" :label="product.name" :value="product.id" />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column label="账面库存" prop="bookQty" align="center" width="100">
              <template #default="{ row }">
                <span>{{ row.bookQty || 0 }}</span>
              </template>
            </el-table-column>
            <el-table-column label="申请数量" prop="applyQty" width="150">
              <template #default="{ row }">
                <el-input-number v-model="row.applyQty" :min="1" controls-position="right" />
              </template>
            </el-table-column>
            <el-table-column label="备注" prop="remark" min-width="150">
              <template #default="{ row }">
                <el-input v-model="row.remark" placeholder="备注" />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80" align="center">
              <template #default="{ $index }">
                <el-button link type="danger" @click="handleRemoveItem($index)">
                  <Icon icon="ep:delete" />
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="dialogVisible = false">取 消</el-button>
      <el-button type="primary" @click="submitForm" :loading="formLoading">保 存</el-button>
    </template>
  </Dialog>
</template>

<script lang="ts" setup>
import { ProductOutVO, ProductOutSaveVO, createProductOut, updateProductOut, getProductOut } from '@/api/wms/productOut'
import { projectApi } from '@/api/wms/project'
import { getProductSimpleList } from '@/api/wms/product'

const message = useMessage()

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formLoading = ref(false)
const formRef = ref()
const projectList = ref<any[]>([])
const productList = ref<any[]>([])
const formType = ref('')

const formData = ref<ProductOutSaveVO>({
  id: undefined,
  projectId: undefined,
  outType: 1,
  applyTime: new Date().toLocaleString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' }).replace(/\//g, '-'),
  remark: '',
  items: []
})

const formRules = reactive({
  projectId: [{ required: true, message: '项目不能为空', trigger: 'change' }],
  outType: [{ required: true, message: '出库类型不能为空', trigger: 'change' }],
  applyTime: [{ required: true, message: '申请时间不能为空', trigger: 'change' }]
})

const open = async (type: string, id?: number) => {
  dialogVisible.value = true
  formType.value = type
  dialogTitle.value = type === 'create' ? '新增出库申请' : type === 'update' ? '编辑出库申请' : '出库申请详情'

  try {
    const [projectData, productData] = await Promise.all([
      projectApi.getProjectSimpleList(),
      getProductSimpleList()
    ])
    projectList.value = projectData
    productList.value = productData
  } catch {
    //
  }

  if (id) {
    formLoading.value = true
    try {
      const data = await getProductOut(id)
      formData.value = {
        id: data.id,
        projectId: data.projectId,
        outType: data.outType,
        applyTime: data.applyTime,
        remark: data.remark,
        items: data.items?.map((item: any) => ({
          productId: item.productId,
          applyQty: item.applyQty,
          remark: item.remark
        })) || []
      }
    } finally {
      formLoading.value = false
    }
  } else {
    formData.value = {
      id: undefined,
      projectId: undefined,
      outType: 1,
      applyTime: new Date().toLocaleString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' }).replace(/\//g, '-'),
      remark: '',
      items: []
    }
  }
}

const handleAddItem = () => {
  if (!formData.value.items) {
    formData.value.items = []
  }
  formData.value.items.push({
    productId: undefined,
    applyQty: 1,
    remark: ''
  })
}

const handleRemoveItem = (index: number) => {
  formData.value.items?.splice(index, 1)
}

const handleProductChange = (row: any, index: number) => {
  const selectedProducts = formData.value.items?.map(item => item.productId).filter(id => id !== undefined)
  if (selectedProducts.filter(p => p === row.productId).length > 1) {
    message.warning('该产品已选择，请选择其他产品')
    row.productId = undefined
  }
}

const submitForm = async () => {
  if (!formData.value.items || formData.value.items.length === 0) {
    message.error('出库明细不能为空')
    return
  }

  for (let i = 0; i < formData.value.items.length; i++) {
    const item = formData.value.items[i]
    if (!item.productId) {
      message.error(`第${i + 1}行产品不能为空`)
      return
    }
    if (!item.applyQty || item.applyQty <= 0) {
      message.error(`第${i + 1}行申请数量必须大于0`)
      return
    }
  }

  formLoading.value = true
  try {
    const data = { ...formData.value }
    if (data.id) {
      await updateProductOut(data)
      message.success('更新成功')
    } else {
      await createProductOut(data)
      message.success('新增成功')
    }
    dialogVisible.value = false
    emit('success')
  } finally {
    formLoading.value = false
  }
}

const emit = defineEmits(['success'])

defineExpose({ open })
</script>
