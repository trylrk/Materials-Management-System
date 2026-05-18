<template>
  <Dialog :title="dialogTitle" v-model="dialogVisible" width="1000px">
    <el-form ref="formRef" :model="formData" :rules="formRules" label-width="120px" v-loading="formLoading">
      <el-row :gutter="10">
        <el-col :span="8">
          <el-form-item label="出库日期" prop="outDate">
            <el-date-picker
              v-model="formData.outDate"
              type="date"
              placeholder="选择出库日期"
              value-format="x"
              class="!w-full"
            />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="出库方式" prop="outMode">
            <el-select v-model="formData.outMode" placeholder="请选择" class="!w-full" @change="handleOutModeChange">
              <el-option label="单独出库" :value="1" />
              <el-option label="按产品领料" :value="2" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="项目" prop="projectId">
            <el-select v-model="formData.projectId" filterable clearable placeholder="选择关联项目（选填）" class="!w-full">
              <el-option
                v-for="item in projectOptions"
                :key="item.id"
                :label="item.name"
                :value="item.id"
              />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>

      <!-- 按产品领料模式下的额外输入 -->
      <el-row :gutter="10" v-if="formData.outMode === 2">
        <el-col :span="8">
          <el-form-item label="领料产品" prop="productId">
            <el-select
              v-model="formData.productId"
              filterable
              placeholder="请选择产品"
              class="!w-full"
              @change="handleProductChange"
            >
              <el-option
                v-for="item in productOptions"
                :key="item.id"
                :label="item.name"
                :value="item.id"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="产品数量" prop="productQty">
            <el-input-number
              v-model="formData.productQty"
              :min="1"
              :precision="0"
              class="!w-full"
              @change="handleProductQtyChange"
            />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <div class="mt-8px text-info text-sm">
            <Icon icon="ep:info-filled" class="mr-2px" />
            系统将根据产品BOM自动计算材料需求
          </div>
        </el-col>
      </el-row>

      <el-row>
        <el-col :span="24">
          <el-form-item label="备注" prop="remark">
            <el-input v-model="formData.remark" type="textarea" placeholder="请输入备注" />
          </el-form-item>
        </el-col>
      </el-row>

      <!-- 出库明细 -->
      <el-form-item label="出库明细">
        <div class="w-full">
          <el-button v-if="formData.outMode === 1" type="primary" size="small" @click="handleAddRow">
            <Icon class="mr-5px" icon="ep:plus" /> 添加材料
          </el-button>
          <el-button v-if="formData.outMode === 2" type="warning" size="small" @click="calculateBom" :loading="bomLoading">
            <Icon class="mr-5px" icon="ep:refresh" /> 重新计算BOM
          </el-button>
          
          <el-table :data="formData.items" class="mt-10px" border stripe>
            <el-table-column label="材料" prop="materialId" min-width="250">
              <template #default="{ row, $index }">
                <el-select
                  v-model="row.materialId"
                  filterable
                  placeholder="请选择材料"
                  class="w-full"
                  :disabled="formData.outMode === 2"
                  @change="(val) => handleMaterialChange(val, $index)"
                >
                  <el-option
                    v-for="item in materialOptions"
                    :key="item.id"
                    :label="getMaterialLabel(item)"
                    :value="item.id"
                  />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column label="出库数量" prop="outQty" width="180">
              <template #default="{ row }">
                <el-input-number
                  v-model="row.outQty"
                  :min="0.001"
                  :precision="3"
                  controls-position="right"
                  class="!w-full"
                />
              </template>
            </el-table-column>
            <el-table-column label="备注" prop="remark" min-width="150">
              <template #default="{ row }">
                <el-input v-model="row.remark" placeholder="备注" />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80" align="center" fixed="right">
              <template #default="{ $index }">
                <el-button link type="danger" @click="handleRemoveRow($index)">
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
      <el-button type="primary" @click="submitForm(false)" :loading="formLoading">保存草稿</el-button>
      <el-button v-if="hasConfirmPerm" type="success" @click="submitForm(true)" :loading="formLoading">保存并确认</el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts">
import { materialOutApi, MaterialOutVO } from '@/api/wms/materialOut'
import { getMaterialSimpleList } from '@/api/wms/material'
import { projectApi } from '@/api/wms/project'
import { getProductSimpleList, getProductBomList } from '@/api/wms/product'
import { checkPermi } from '@/utils/permission'

const message = useMessage()

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formLoading = ref(false)
const bomLoading = ref(false)
const formRef = ref()
const hasConfirmPerm = checkPermi(['wms:materialOut:confirm'])

const formData = ref<MaterialOutVO>({
  id: undefined,
  outNo: '',
  outDate: undefined,
  outMode: 1,
  projectId: undefined,
  productId: undefined,
  productQty: 1,
  remark: '',
  items: []
})

const formRules = reactive({
  outDate: [{ required: true, message: '出库日期不能为空', trigger: 'change' }],
  outMode: [{ required: true, message: '出库方式不能为空', trigger: 'change' }],
  productId: [{ required: true, message: '领料产品不能为空', trigger: 'change' }],
  productQty: [{ required: true, message: '领料数量不能为空', trigger: 'blur' }]
})

const materialOptions = ref<any[]>([])
const projectOptions = ref<any[]>([])
const productOptions = ref<any[]>([])
const emit = defineEmits(['success'])

/** 生成材料显示标签 */
const getMaterialLabel = (item: any) => {
  let label = item.name || ''
  const specs = [item.spec1, item.spec2, item.spec3].filter(Boolean).join('*')
  if (specs) label += ` (${specs})`
  if (item.unitName) label += ` / ${item.unitName}`
  return label
}

/** 加载基础数据集 */
const loadOptions = async () => {
  const [materials, projects, products] = await Promise.all([
    getMaterialSimpleList(),
    projectApi.getProjectSimpleList(),
    getProductSimpleList()
  ])
  materialOptions.value = materials || []
  projectOptions.value = projects || []
  productOptions.value = products || []
}

/** 打开弹窗 */
const open = async (type: string, id?: number) => {
  dialogVisible.value = true
  dialogTitle.value = type === 'create' ? '新增出库单' : '编辑出库单'
  resetForm()
  
  formLoading.value = true
  try {
    await loadOptions()
    if (id) {
      const data = await materialOutApi.getMaterialOut(id)
      formData.value = {
        ...data,
        outDate: data.outDate ? new Date(data.outDate).getTime() : undefined
      }
      if (!formData.value.items) formData.value.items = []
    } else {
      formData.value.outDate = new Date().getTime()
      formData.value.outMode = 1
    }
  } finally {
    formLoading.value = false
  }
}

/** 切换模式逻辑 */
const handleOutModeChange = (val: number) => {
  if (val === 2) {
    formData.value.items = []
  }
}

/** 产品变更逻辑 */
const handleProductChange = () => {
  calculateBom()
}

/** 数量变更逻辑 */
const handleProductQtyChange = () => {
  if (formData.value.outMode === 2) {
    calculateBom()
  }
}

/** 计算 BOM 明细 */
const calculateBom = async () => {
  const { productId, productQty } = formData.value
  if (!productId || !productQty) return
  
  bomLoading.value = true
  try {
    const bomItems = await getProductBomList(productId)
    if (!bomItems || bomItems.length === 0) {
      message.warning('该产品未维护BOM清单，无法自动计算')
      formData.value.items = []
      return
    }
    
    formData.value.items = bomItems.map((bom: any) => ({
      materialId: bom.materialId,
      outQty: (bom.unitQty || 0) * productQty,
      remark: `BOM自动生成(${bom.unitQty}/pcs)`
    }))
  } finally {
    bomLoading.value = false
  }
}

/** 添加行 */
const handleAddRow = () => {
  formData.value.items.push({
    id: undefined,
    materialId: undefined,
    outQty: undefined,
    remark: ''
  })
}

/** 删除行 */
const handleRemoveRow = (index: number) => {
  formData.value.items.splice(index, 1)
}

/** 重复检查 */
const handleMaterialChange = (val: number, index: number) => {
  if (!val) return
  const counts = formData.value.items.filter(i => i.materialId === val).length
  if (counts > 1) {
    message.warning('该材料已存在，请勿重复添加')
    formData.value.items[index].materialId = undefined
  }
}

/** 提交表单 */
const submitForm = async (isConfirm: boolean) => {
  await formRef.value?.validate()
  
  if (formData.value.items.length === 0) {
    return message.error('请添加出库明细')
  }
  
  // 校验明细
  for (let i = 0; i < formData.value.items.length; i++) {
    const item = formData.value.items[i]
    if (!item.materialId) return message.error(`第${i + 1}行请选择材料`)
    if (!item.outQty || item.outQty <= 0) return message.error(`第${i + 1}行请输入有效的出库数量`)
  }

  formLoading.value = true
  try {
    const data = { ...formData.value }
    let finalId = data.id
    if (!finalId) {
      finalId = await materialOutApi.createMaterialOut(data)
      message.success('新增成功')
    } else {
      await materialOutApi.updateMaterialOut(data)
      message.success('更新成功')
    }

    if (isConfirm) {
      await materialOutApi.confirmMaterialOut(finalId as number)
      message.success('单据已确认出库')
    }

    dialogVisible.value = false
    emit('success')
  } finally {
    formLoading.value = false
  }
}

const resetForm = () => {
  formData.value = {
    id: undefined,
    outNo: '',
    outDate: undefined,
    outMode: 1,
    projectId: undefined,
    productId: undefined,
    productQty: 1,
    remark: '',
    items: []
  }
  formRef.value?.resetFields()
}

defineExpose({ open })
</script>
