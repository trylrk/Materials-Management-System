<template>
  <Dialog title="材料维护" v-model="dialogVisible" width="800px">
    <div class="mb-4">
      <span class="text-slate-500">产品：</span>
      <span class="text-primary font-bold">{{ productData.name }}</span>
    </div>

    <el-button type="primary" size="small" @click="handleAddItem" class="mb-4">
      <Icon class="mr-5px" icon="ep:plus" /> 添加材料
    </el-button>

    <el-table :data="bomList" border class="mb-4" v-loading="formLoading">
      <el-table-column label="材料信息" prop="materialId" min-width="380">
        <template #default="{ row }">
          <el-select
            v-model="row.materialId"
            filterable
            placeholder="请选择材料"
            class="!w-full"
            @change="(val) => handleMaterialChange(val, row)"
          >
            <el-option
              v-for="item in materialOptions"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            >
              <div class="flex flex-col py-2">  <!-- 增加内边距 -->
                <div class="flex justify-between items-center h-6">  <!-- 调整高度 -->
                  <span class="font-bold text-sm">{{ item.name }}</span>
                  <div class="text-xs text-gray-500 mt-1 leading-relaxed break-all">
                    规格: {{ [item.spec1, item.spec2, item.spec3].filter(Boolean).join(' / ') || '-' }}
                  </div>
                  <el-tag size="small" type="info" effect="plain">{{ item.unitName }}</el-tag>
                </div>
              </div>
            </el-option>
          </el-select>
        </template>
      </el-table-column>
      <el-table-column label="单品用量" prop="unitQty" width="150">
        <template #default="{ row }">
          <el-input-number v-model="row.unitQty" :min="0.001" :precision="3" controls-position="right" class="!w-full" />
        </template>
      </el-table-column>
      <el-table-column label="备注" prop="remark">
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

    <template #footer>
      <el-button @click="dialogVisible = false">取 消</el-button>
      <el-button type="primary" @click="submitForm" :loading="formLoading">保 存</el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts">
import { getProductBomList, saveProductBom, BomItem as ProductBomItem } from '@/api/wms/product'
import { getMaterialSimpleList, MaterialVO } from '@/api/wms/material'

interface ProductVO {
  id: number | undefined
  name: string
}

interface BomItem extends ProductBomItem {
  spec1?: string
  spec2?: string
  spec3?: string
}

const message = useMessage()

const dialogVisible = ref(false)
const formLoading = ref(false)
const productData = ref<ProductVO>({ id: undefined, name: '' })
const bomList = ref<BomItem[]>([])
const materialOptions = ref<MaterialVO[]>([])

const emit = defineEmits(['success'])

/** 加载材料选项 */
const loadMaterialOptions = async () => {
  if (materialOptions.value.length > 0) return
  try {
    const data = await getMaterialSimpleList()
    materialOptions.value = data || []
  } catch (error) {
    console.error('加载材料列表失败:', error)
  }
}

/** 加载已有 BOM 数据 */
const loadBomData = async (productId: number) => {
  try {
    const data = await getProductBomList(productId)
    bomList.value = data || []
  } catch (error) {
    console.error('加载 BOM 失败:', error)
  }
}

/** 打开弹窗 */
const open = async (id: number, name: string) => {
  dialogVisible.value = true
  productData.value = { id, name }
  bomList.value = []
  
  // 并行加载数据
  if (id) {
    formLoading.value = true
    await Promise.all([
      loadMaterialOptions(),
      loadBomData(id)
    ])
    formLoading.value = false
  }
}

/** 添加一行 */
const handleAddItem = () => {
  bomList.value.push({
    materialId: undefined as any,
    unitId: undefined as any,
    unitQty: 1,
    remark: ''
  })
}

/** 材料选择变更 */
const handleMaterialChange = (val: number, row: BomItem) => {
  const material = materialOptions.value.find(m => m.id === val)
  if (material) {
    row.materialName = material.name
    row.unitId = material.unitId
    row.unitName = material.unitName
    row.spec1 = material.spec1
    row.spec2 = material.spec2
    row.spec3 = material.spec3
  }
}

const handleRemoveItem = (index: number) => {
  bomList.value.splice(index, 1)
}

/** 保存提交 */
const submitForm = async () => {
  if (!productData.value.id) return
  
  if (bomList.value.length === 0) {
    message.error('请至少添加一种材料')
    return
  }

  // 校验数据
  for (let i = 0; i < bomList.value.length; i++) {
    const item = bomList.value[i]
    if (!item.materialId) {
      message.error(`第${i + 1}行未选择材料`)
      return
    }
    if (!item.unitQty || item.unitQty <= 0) {
      message.error(`材料 [${item.materialName}] 的用量必须大于0`)
      return
    }
  }

  formLoading.value = true
  try {
    await saveProductBom({
      productId: productData.value.id,
      items: bomList.value as any[]
    })
    message.success('保存成功')
    dialogVisible.value = false
    emit('success')
  } catch (error) {
    console.error('保存失败:', error)
  } finally {
    formLoading.value = false
  }
}

defineExpose({ open })
</script>
