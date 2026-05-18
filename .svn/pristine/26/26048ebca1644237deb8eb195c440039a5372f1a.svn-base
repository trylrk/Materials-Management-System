<template>
  <Dialog title="分配库存到项目" v-model="dialogVisible" width="500px">
    <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
      <el-form-item label="产品名称">
        <span class="text-primary font-bold">{{ productData.name }}</span>
      </el-form-item>
      <el-form-item label="未分配库存">
        <span class="text-success font-bold text-lg">{{ productData.unallocatedStock || 0 }}</span>
        <span class="text-slate-500 ml-1">{{ productData.unitName }}</span>
      </el-form-item>
      <el-form-item label="目标项目" prop="targetProjectId">
        <el-select v-model="formData.targetProjectId" placeholder="请选择目标项目" class="!w-full">
          <el-option v-for="project in projectList" :key="project.id" :label="project.name" :value="project.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="分配数量" prop="transferQty">
        <template v-if="productData.unallocatedStock && productData.unallocatedStock > 0">
          <el-input-number
            v-model="formData.transferQty"
            :min="0"
            :max="productData.unallocatedStock"
            :precision="3"
            controls-position="right"
            class="!w-full"
            placeholder="最大可分配数量"
          />
        </template>
        <template v-else>
          <el-input-number
            v-model="formData.transferQty"
            :min="0"
            :max="0"
            :disabled="true"
            controls-position="right"
            class="!w-full"
            placeholder="无可分配库存"
          />
        </template>
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="dialogVisible = false">取 消</el-button>
      <el-button type="primary" @click="submitForm" :loading="formLoading" :disabled="!productData.unallocatedStock">确 定</el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts">
import { ProductVO, ProductTransferReqVO, transferProductStock } from '@/api/wms/product'
import { projectApi } from '@/api/wms/project'

const message = useMessage()

const dialogVisible = ref(false)
const formLoading = ref(false)
const formRef = ref()
const productData = ref<ProductVO>({} as ProductVO)
const projectList = ref<any[]>([])

const formData = ref<ProductTransferReqVO>({
  productId: undefined,
  targetProjectId: undefined,
  transferQty: 0
} as any)

const formRules = reactive({
  targetProjectId: [{ required: true, message: '目标项目不能为空', trigger: 'change' }],
  transferQty: [{ required: true, message: '分配数量不能为空', trigger: 'blur' }]
})

const emit = defineEmits(['success'])

const open = async (product: ProductVO) => {
  dialogVisible.value = true
  formData.value = {
    productId: product.id!,
    targetProjectId: undefined,
    transferQty: 0
  } as any

  try {
    const data = await projectApi.getProjectSimpleList()
    projectList.value = data
  } catch {
    //
  }
}

const submitForm = async () => {
  formLoading.value = true
  try {
    await transferProductStock(formData.value)
    message.success('分配成功')
    dialogVisible.value = false
    emit('success')
  } finally {
    formLoading.value = false
  }
}

defineExpose({ open })
</script>
