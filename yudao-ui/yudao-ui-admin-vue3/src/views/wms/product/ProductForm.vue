<template>
  <Dialog :title="dialogTitle" v-model="dialogVisible" width="600px">
    <el-form
      ref="formRef"
      v-loading="formLoading"
      :model="formData"
      :rules="formRules"
      label-width="100px"
    >
      <el-form-item label="产品名称" prop="name">
        <el-input v-model="formData.name" placeholder="请输入产品名称" />
      </el-form-item>

      <el-form-item label="单位" prop="unitId">
        <el-select v-model="formData.unitId" placeholder="请选择单位" class="!w-full">
          <el-option v-for="unit in unitList" :key="unit.id" :label="unit.name" :value="unit.id" />
        </el-select>
      </el-form-item>

      <el-form-item label="规格1" prop="spec1">
        <el-input v-model="formData.spec1" placeholder="规格1" />
      </el-form-item>
      <el-form-item label="规格2" prop="spec2">
        <el-input v-model="formData.spec2" placeholder="规格2" />
      </el-form-item>
      <el-form-item label="规格3" prop="spec3">
        <el-input v-model="formData.spec3" placeholder="规格3" />
      </el-form-item>

      <el-form-item label="备注" prop="remark">
        <el-input v-model="formData.remark" type="textarea" placeholder="请输入备注" />
      </el-form-item>

      <el-form-item label="总库存" prop="stockQty">
        <el-input-number
          v-model="formData.stockQty"
          :min="0"
          :precision="3"
          controls-position="right"
          class="!w-full"
        />
        <div v-if="isEditMode" class="mt-5px">
          <div class="text-xs text-gray-500 mb-5px">
            <span>已分配库存：</span>
            <span class="text-primary font-bold">{{ allocatedStockSum.toFixed(3) }}</span>
            {{ productData.unitName }}
            <span class="text-gray-400 ml-10px">(不可修改)</span>
          </div>
          <div v-if="formData.stockQty > originalTotalStock" class="text-xs text-success">
            <Icon icon="ep:plus" class="mr-5px" />
            将增加 {{ (formData.stockQty - originalTotalStock).toFixed(3) }} 到未分配库存
          </div>
          <div v-else-if="formData.stockQty < originalTotalStock" class="text-xs text-warning">
            <Icon icon="ep:minus" class="mr-5px" />
            将从未分配库存扣除 {{ (originalTotalStock - formData.stockQty).toFixed(3) }}
          </div>
          <div v-if="stockWarning" class="text-xs text-danger mt-5px">
            <Icon icon="ep:warning" class="mr-5px" />
            {{ stockWarning }}
          </div>
        </div>
      </el-form-item>
      <el-form-item label="产品图片" prop="picture">
        <UploadImg v-model="formData.picture" :width="'120px'" :height="'120px'" />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="dialogVisible = false">取 消</el-button>
      <el-button type="primary" @click="submitForm" :loading="formLoading">确 定</el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, defineEmits, defineExpose } from 'vue'
import { ProductVO, ProductStockItem, createProduct, updateProduct, getProduct, getProductStockList } from '@/api/wms/product'
import { getUnitSimpleList } from '@/api/wms/unit'
import { UploadImg } from '@/components/UploadFile'

const message = useMessage()

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formLoading = ref(false)
const formRef = ref()
const formData = ref<ProductVO>({
  id: undefined,
  name: '',
  unitId: undefined,
  spec1: '',
  spec2: '',
  spec3: '',
  picture: '',
  remark: '',
  status: 1,
  stockQty: 0
} as ProductVO)

const formRules = reactive({
  name: [{ required: true, message: '产品名称不能为空', trigger: 'blur' }],
  unitId: [{ required: true, message: '单位不能为空', trigger: 'change' }],
  stockQty: [
    { required: true, message: '总库存不能为空', trigger: 'blur' },
    {
      validator: (rule: any, value: any, callback: any) => {
        if (isEditMode.value) {
          if (formData.value.stockQty < allocatedStockSum.value) {
            callback(new Error(`总库存不能小于已分配库存（${allocatedStockSum.value.toFixed(3)}）`))
          } else {
            callback()
          }
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
})

const unitList = ref<any[]>([])
const originalTotalStock = ref<number>(0)
const isEditMode = ref(false)
const allocatedStockSum = ref<number>(0)
const productData = ref<ProductVO>({} as ProductVO)
const emit = defineEmits(['success'])

const stockWarning = computed(() => {
  if (!isEditMode.value || formData.value.stockQty === undefined) return ''

  const newTotal = formData.value.stockQty || 0
  const allocated = allocatedStockSum.value

  if (newTotal < allocated) {
    return `总库存不能小于已分配库存（${allocated.toFixed(3)}）`
  } else if (newTotal === allocated) {
    return `总库存等于已分配库存，未分配库存将为 0`
  }
  return ''
})

const loadAllocatedStock = async (productId: number) => {
  try {
    const stockList = await getProductStockList(productId)
    allocatedStockSum.value = stockList
      .filter((item: ProductStockItem) => item.projectId && item.projectId > 0)
      .reduce((sum: number, item: ProductStockItem) => sum + (item.stockQty || 0), 0)
  } catch {
    allocatedStockSum.value = 0
  }
}

const open = async (type: string, id?: number) => {
  dialogVisible.value = true
  dialogTitle.value = type === 'create' ? '新增产品' : '编辑产品'
  isEditMode.value = type === 'update'
  originalTotalStock.value = 0
  allocatedStockSum.value = 0

  try {
    const data = await getUnitSimpleList()
    unitList.value = data || []
  } catch {
    console.error('获取单位列表失败')
  }

  if (id) {
    formLoading.value = true
    try {
      const data = await getProduct(id)
      productData.value = data
      originalTotalStock.value = data.totalStock || 0
      formData.value = {
        id: data.id,
        name: data.name,
        unitId: data.unitId,
        spec1: data.spec1,
        spec2: data.spec2,
        spec3: data.spec3,
        picture: data.picture,
        remark: data.remark,
        status: data.status,
        stockQty: data.totalStock || 0
      } as ProductVO

      await loadAllocatedStock(id)
    } finally {
      formLoading.value = false
    }
  } else {
    productData.value = { unitName: '' } as ProductVO
    formData.value = {
      id: undefined,
      name: '',
      unitId: undefined,
      spec1: '',
      spec2: '',
      spec3: '',
      picture: '',
      remark: '',
      status: 1,
      stockQty: 0
    }
  }
}

const submitForm = async () => {
  if (isEditMode.value && formData.value.stockQty < allocatedStockSum.value) {
    message.error(`总库存不能小于已分配库存（${allocatedStockSum.value.toFixed(3)}）`)
    return
  }

  formLoading.value = true
  try {
    const data = { ...formData.value }
    if (data.id) {
      await updateProduct(data)

      if (formData.value.stockQty > originalTotalStock.value) {
        message.success(`更新成功，已增加 ${(formData.value.stockQty - originalTotalStock.value).toFixed(3)} 到未分配库存`)
      } else if (formData.value.stockQty < originalTotalStock.value) {
        message.success(`更新成功，已从未分配库存扣除 ${(originalTotalStock.value - formData.value.stockQty).toFixed(3)}`)
      } else {
        message.success('更新成功')
      }
    } else {
      await createProduct(data)
      message.success('新增成功')
    }
    dialogVisible.value = false
    emit('success')
  } finally {
    formLoading.value = false
  }
}

defineExpose({ open })
</script>
