<template>
  <Dialog :title="dialogTitle" v-model="dialogVisible" width="600px">
    <el-form
      ref="formRef"
      v-loading="formLoading"
      :model="formData"
      :rules="formRules"
      label-width="100px"
    >
      <el-form-item label="材料名称" prop="name">
        <el-input v-model="formData.name" placeholder="请输入材料名称" />
      </el-form-item>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="材料类型" prop="materialType">
            <el-select v-model="formData.materialType" placeholder="请选择类型" class="!w-full">
              <el-option label="主材" :value="1" />
              <el-option label="辅材" :value="2" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="单位" prop="unitId">
            <el-select v-model="formData.unitId" placeholder="请选择单位" class="!w-full">
              <el-option v-for="unit in unitList" :key="unit.id" :label="unit.name" :value="unit.id" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="8">
          <el-form-item label="规格1" prop="spec1">
            <el-input v-model="formData.spec1" placeholder="规格1" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="规格2" prop="spec2">
            <el-input v-model="formData.spec2" placeholder="规格2" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="规格3" prop="spec3">
            <el-input v-model="formData.spec3" placeholder="规格3" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="材料图片" prop="imageUrl">
        <UploadImg v-model="formData.imageUrl" :width="'120px'" :height="'120px'" />
      </el-form-item>

      <el-form-item label="初始库存" prop="stockQty" v-if="!formData.id">
        <el-input-number v-model="formData.stockQty" :min="0" :precision="3" :step="1" placeholder="请输入初始库存" class="!w-full" />
      </el-form-item>

      <el-form-item label="备注" prop="remark">
        <el-input v-model="formData.remark" type="textarea" placeholder="请输入备注" />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="dialogVisible = false">取 消</el-button>
      <el-button type="primary" @click="submitForm" :loading="formLoading">确 定</el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts">
import { MaterialVO, createMaterial, updateMaterial, getMaterial } from '@/api/wms/material'
import { getUnitSimpleList } from '@/api/wms/unit'
import { UploadImg } from '@/components/UploadFile'

const message = useMessage()

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formLoading = ref(false)
const formRef = ref()
const formData = ref<MaterialVO>({
  id: undefined,
  name: '',
  materialType: 1,
  spec1: '',
  spec2: '',
  spec3: '',
  unitId: undefined as any,
  stockQty: undefined,
  imageUrl: '',
  remark: '',
  status: 1
} as MaterialVO)

const formRules = reactive({
  name: [{ required: true, message: '材料名称不能为空', trigger: 'blur' }],
  materialType: [{ required: true, message: '材料类型不能为空', trigger: 'change' }],
  unitId: [{ required: true, message: '单位不能为空', trigger: 'change' }]
})

const unitList = ref<any[]>([])
const emit = defineEmits(['success'])

/** 打开弹窗 */
const open = async (type: string, id?: number) => {
  dialogVisible.value = true
  dialogTitle.value = type === 'create' ? '新增材料' : '编辑材料'

  // 加载单位列表
  try {
    const data = await getUnitSimpleList()
    unitList.value = data || []
  } catch {
    console.error('获取单位列表失败')
  }

  // 编辑模式：加载已有数据
  if (id) {
    formLoading.value = true
    try {
      const data = await getMaterial(id)
      formData.value = {
        id: data.id,
        name: data.name,
        materialType: data.materialType,
        spec1: data.spec1,
        spec2: data.spec2,
        spec3: data.spec3,
        unitId: data.unitId,
        imageUrl: data.imageUrl,
        remark: data.remark,
        status: data.status
      } as MaterialVO
    } finally {
      formLoading.value = false
    }
  } else {
    // 新增模式：重置表单
    formData.value = {
      id: undefined,
      name: '',
      materialType: 1,
      spec1: '',
      spec2: '',
      spec3: '',
      unitId: undefined as any,
      stockQty: undefined,
      imageUrl: '',
      remark: '',
      status: 1
    } as MaterialVO
  }
}

/** 提交表单 */
const submitForm = async () => {
  await formRef.value?.validate()
  formLoading.value = true
  try {
    const data = { ...formData.value }
    if (data.id) {
      await updateMaterial(data)
      message.success('更新成功')
    } else {
      await createMaterial(data)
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
