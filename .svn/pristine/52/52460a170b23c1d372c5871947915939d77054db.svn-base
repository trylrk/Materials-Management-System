<template>
  <Dialog :title="dialogTitle" v-model="dialogVisible" width="900px">
    <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="入库日期" prop="inTime">
            <el-date-picker
              v-model="formData.inTime"
              type="date"
              placeholder="请选择入库日期"
              class="!w-full"
              value-format="YYYY-MM-DD"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="入库类型" prop="inType">
            <el-select v-model="formData.inType" placeholder="请选择入库类型" class="!w-full">
              <el-option label="采购入库" :value="1" />
              <el-option label="生产入库" :value="2" />
              <el-option label="退货入库" :value="3" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="备注" prop="remark">
        <el-input v-model="formData.remark" type="textarea" placeholder="请输入备注" />
      </el-form-item>

      <el-form-item label="入库明细">
        <div class="w-full">
          <el-button type="primary" size="small" @click="handleAddItem">
            <Icon class="mr-5px" icon="ep:plus" /> 添加产品
          </el-button>
          <el-table :data="formData.items" class="mt-10px" border show-overflow-tooltip>
            <el-table-column label="产品" prop="productId" min-width="160">
              <template #default="{ row, $index }">
                <el-select v-model="row.productId" placeholder="请选择产品" filterable @change="handleProductChange(row, $index)">
                  <el-option v-for="product in productList" :key="product.id" :label="product.name" :value="product.id">
                    <span style="float: left">{{ product.name }}</span>
                    <span style="float: right; color: var(--el-text-color-secondary); font-size: 13px">
                      {{ [product.spec1, product.spec2, product.spec3].filter(Boolean).join(' * ') }}
                      <template v-if="product.unitName"> | {{ product.unitName }}</template>
                    </span>
                  </el-option>
                </el-select>
              </template>
            </el-table-column>
            <el-table-column label="规格" min-width="100">
              <template #default="{ row }">
                <span>{{ getProductSpecs(row.productId) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="单位" min-width="60">
              <template #default="{ row }">
                <span>{{ getProductUnit(row.productId) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="入库数量" prop="inQty" width="120">
              <template #default="{ row }">
                <el-input-number v-model="row.inQty" :min="1" controls-position="right" :controls="false" class="!w-full" />
              </template>
            </el-table-column>
            <el-table-column label="所属项目" prop="projectId" min-width="140">
              <template #default="{ row }">
                <el-select v-model="row.projectId" placeholder="请选择项目" clearable>
                  <el-option label="未分配" :value="0" />
                  <el-option v-for="project in projectList" :key="project.id" :label="project.name" :value="project.id" />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column label="备注" prop="remark" min-width="100">
              <template #default="{ row }">
                <el-input v-model="row.remark" placeholder="备注" />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="60" align="center">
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
      <el-button type="primary" @click="submitForm('save')" :loading="formLoading">保存草稿</el-button>
      <el-button type="success" @click="submitForm('confirm')" :loading="formLoading" v-hasPermi="['wms:productIn:confirm']">保存并确认</el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts">
import { ProductInVO, ProductInItemVO, ProductInSaveVO, createProductIn, updateProductIn, getProductIn, confirmProductIn } from '@/api/wms/productIn'
import { projectApi } from '@/api/wms/project'
import { getProductSimpleList } from '@/api/wms/product'
import { formatDate } from '@/utils/formatTime'
import dayjs from 'dayjs'

const message = useMessage()

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formLoading = ref(false)
const formRef = ref()
const projectList = ref<any[]>([])
const productList = ref<any[]>([])

const formData = ref<ProductInSaveVO>({
  id: undefined,
  inTime: undefined,
  inType: 1,
  projectId: 0,
  remark: '',
  items: []
})

const formRules = reactive({
  inTime: [{ required: true, message: '入库日期不能为空', trigger: 'change' }],
  inType: [{ required: true, message: '入库类型不能为空', trigger: 'change' }]
})

const emit = defineEmits(['success'])

const open = async (type: string, id?: number) => {
  dialogVisible.value = true
  dialogTitle.value = type === 'create' ? '新增产品入库' : '编辑产品入库'

  await Promise.all([
    loadProjectList(),
    loadProductList()
  ])

  if (id) {
    formLoading.value = true
    try {
      const data = await getProductIn(id)
      formData.value = {
        id: data.id,
        inTime: data.inTime ? formatDate(data.inTime, 'YYYY-MM-DD') : undefined,
        inType: data.inType,
        projectId: data.projectId,
        remark: data.remark,
        items: data.items?.map((item: any) => ({
          id: item.id,
          productId: item.productId,
          projectId: item.projectId,
          inQty: item.inQty,
          remark: item.remark
        })) || []
      }
    } finally {
      formLoading.value = false
    }
  } else {
    formData.value = {
      id: undefined,
      inTime: formatDate(new Date(), 'YYYY-MM-DD'),
      inType: 1,
      projectId: 0,
      remark: '',
      items: []
    }
  }
}

const loadProjectList = async () => {
  try {
    const res = await projectApi.getProjectSimpleList()
    projectList.value = res?.data || res || []
  } catch {
    projectList.value = []
  }
}

const loadProductList = async () => {
  try {
    const data = await getProductSimpleList()
    productList.value = data || []
  } catch {
    productList.value = []
  }
}

const handleAddItem = () => {
  if (!formData.value.items) {
    formData.value.items = []
  }
  formData.value.items.push({
    productId: undefined,
    projectId: 0,
    inQty: 1,
    remark: ''
  })
}

const handleRemoveItem = (index: number) => {
  formData.value.items?.splice(index, 1)
}

const handleProductChange = (row: ProductInItemVO, index: number) => {
  if (!row.productId) return
  const selectedProducts = formData.value.items?.map(item => item.productId).filter(id => id !== undefined)
  if (selectedProducts && selectedProducts.filter(p => p === row.productId).length > 1) {
    message.warning('该产品已选择，请选择其他产品')
    row.productId = undefined
  }
}

const getProductSpecs = (productId: number | undefined) => {
  if (!productId) return ''
  const product = productList.value.find(p => p.id === productId)
  if (!product) return ''
  return [product.spec1, product.spec2, product.spec3].filter(Boolean).join(' * ')
}

const getProductUnit = (productId: number | undefined) => {
  if (!productId) return ''
  const product = productList.value.find(p => p.id === productId)
  return product?.unitName || ''
}

const submitForm = async (action: string) => {
  if (!formData.value.items || formData.value.items.length === 0) {
    message.error('入库明细不能为空')
    return
  }

  for (let i = 0; i < formData.value.items.length; i++) {
    const item = formData.value.items[i]
    if (!item.productId) {
      message.error(`第${i + 1}行产品不能为空`)
      return
    }
    if (!item.inQty || item.inQty <= 0) {
      message.error(`第${i + 1}行入库数量必须大于0`)
      return
    }
  }

  formLoading.value = true
  try {
    const submitData = {
      ...formData.value,
      inTime: formData.value.inTime ? dayjs(formData.value.inTime).format('YYYY-MM-DD') : undefined
    }

    let recordId = submitData.id
    if (recordId) {
      await updateProductIn(submitData)
      message.success('更新成功')
    } else {
      recordId = await createProductIn(submitData)
      message.success('新增成功')
    }

    if (action === 'confirm' && recordId) {
      await confirmProductIn(recordId)
      message.success('已保存并确认入库')
    }

    dialogVisible.value = false
    emit('success')
  } finally {
    formLoading.value = false
  }
}

defineExpose({ open })
</script>
