<template>
  <view class="page-container">
    <view class="nav-header">
      <view class="status-bar"></view>
      <view class="nav-bar">
        <view class="nav-arrow" hover-class="nav-arrow-hover" @click="goBack">
          <text class="arrow-text">‹</text>
        </view>
        <text class="nav-title">{{ isEdit ? '编辑入库' : '新增入库' }}</text>
        <view class="nav-placeholder"></view>
      </view>
      <view class="header-wave">
        <view class="wave-fill"></view>
      </view>
    </view>

    <scroll-view class="scroll-body" scroll-y>
      <view class="content-area">
        <view class="form-card">
          <view class="form-section">
            <view class="section-header">
              <view class="section-indicator indicator-sky"></view>
              <text class="section-title">基本信息</text>
            </view>

            <view class="form-item">
              <text class="form-label">入库单号</text>
              <view class="input-box input-disabled-box">
                <text class="input-text">{{ formData.inNo || '自动生成' }}</text>
              </view>
            </view>

            <view class="form-item">
              <text class="form-label">入库类型 <text class="required">*</text></text>
              <picker mode="selector" :value="inTypeIndex - 1" :range="inTypeOptions.slice(1)" @change="onInTypeChange">
                <view class="picker-value">
                  <text class="picker-text" :class="{ 'picker-placeholder-text': inTypeIndex === 0 }">
                    {{ inTypeIndex > 0 ? inTypeOptions[inTypeIndex] : '请选择入库类型' }}
                  </text>
                  <svg class="icon-xs" fill="none" stroke="#94a3b8" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                    <path d="M9 5l7 7-7 7" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
                  </svg>
                </view>
              </picker>
            </view>

            <view class="form-item">
              <text class="form-label">入库日期 <text class="required">*</text></text>
              <picker mode="date" @change="onDateChange">
                <view class="picker-value">
                  <text class="picker-text" :class="{ 'picker-placeholder-text': !formData.inTime }">
                    {{ formData.inTime || '请选择入库日期' }}
                  </text>
                  <svg class="icon-xs" fill="none" stroke="#94a3b8" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                    <path d="M9 5l7 7-7 7" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
                  </svg>
                </view>
              </picker>
            </view>
          </view>

          <view class="form-section">
            <view class="section-header">
              <view class="section-indicator indicator-violet"></view>
              <text class="section-title">产品列表</text>
              <view class="item-count-badge">
                <text>已添加 {{ formData.items.length }} 项</text>
              </view>
            </view>

            <view class="product-list">
              <view
                class="product-item"
                v-for="(item, index) in formData.items"
                :key="index"
                @click="openProductModal(index)"
              >
                <view class="product-header">
                  <view class="product-info">
                    <text class="product-name">{{ item.productName || '产品 ' + (index + 1) }}</text>
                    <view class="spec-tags" v-if="item.specs">
                      <text class="spec-tag" v-for="(spec, sIndex) in getSpecs(item)" :key="sIndex">{{ spec }}</text>
                    </view>
                  </view>
                  <view class="product-actions">
                    <view class="delete-btn" @click.stop="handleDeleteItem(index)">
                      <svg class="icon-xs" fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                        <path d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
                      </svg>
                    </view>
                  </view>
                </view>
                <view class="product-body">
                  <view class="product-qty">
                    <text class="qty-label">数量:</text>
                    <text class="qty-value">{{ item.inQty || 0 }}</text>
                  </view>
                  <view class="product-project">
                    <text class="project-label">项目:</text>
                    <text class="project-value">{{ getProjectName(item.projectId) || '未分配' }}</text>
                  </view>
                </view>
              </view>
            </view>

            <view class="add-product-btn" @click="handleAddItem">
              <text class="add-icon-text">+</text>
              <text>添加产品</text>
            </view>
          </view>

          <view class="form-section">
            <view class="section-header">
              <view class="section-indicator indicator-emerald"></view>
              <text class="section-title">备注信息</text>
            </view>

            <view class="form-item">
              <textarea
                class="textarea-input"
                v-model="formData.remark"
                placeholder="请输入备注信息（选填）"
                placeholder-class="textarea-placeholder"
              />
            </view>
          </view>
        </view>

        <view class="tips-card">
          <view class="tips-icon-box">
            <text class="tips-icon-text">💡</text>
          </view>
          <text class="tips-text">请核对入库信息，确认后即可完成入库。</text>
        </view>

        <view class="bottom-spacer"></view>
      </view>
    </scroll-view>

    <view class="footer-bar">
      <view class="action-btn-group">
        <view class="btn-save" hover-class="btn-save-hover" @click="handleSave">
          <text class="btn-save-text">保存草稿</text>
        </view>
        <view class="btn-confirm" hover-class="btn-confirm-hover" @click="handleConfirm" v-if="hasPerm(PERM.WMS_INSTOCK_CONFIRM)">
          <text class="btn-confirm-icon">✓</text>
          <text class="btn-confirm-text">确认入库</text>
        </view>
      </view>
    </view>

    <view class="modal-mask" v-if="showProductPicker" @click="showProductPicker = false"></view>
    <view class="modal-body product-picker-modal" v-if="showProductPicker">
      <view class="modal-header">
        <text class="modal-title">选择产品</text>
        <view class="modal-close" @click="showProductPicker = false">
          <svg class="icon-sm" fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
            <path d="M6 18L18 6M6 6l12 12" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
          </svg>
        </view>
      </view>
      <view class="search-box">
        <input class="modal-search-input" v-model="productSearchKeyword" placeholder="输入产品名称搜索" />
      </view>
      <scroll-view scroll-y class="modal-scroll">
        <view
          class="product-option"
          v-for="product in filteredProducts"
          :key="product.id"
          @click="selectProduct(product)"
        >
          <view class="option-info">
            <text class="option-name">{{ product.name }}</text>
            <view class="option-specs" v-if="product.spec1 || product.spec2 || product.spec3">
              <text class="option-spec" v-if="product.spec1">{{ product.spec1 }}</text>
              <text class="option-spec" v-if="product.spec2">{{ product.spec2 }}</text>
              <text class="option-spec" v-if="product.spec3">{{ product.spec3 }}</text>
            </view>
          </view>
          <svg class="icon-arrow" fill="none" stroke="#cbd5e1" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
            <path d="M9 5l7 7-7 7" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
          </svg>
        </view>
        <view v-if="filteredProducts.length === 0" class="no-result">未找到相关产品</view>
      </scroll-view>
      <view class="modal-footer">
        <view class="modal-btn" @click="showProductPicker = false">取消</view>
      </view>
    </view>

    <view class="modal-mask" v-if="showQtyModal" @click="closeQtyModal"></view>
    <view class="qty-modal" v-if="showQtyModal">
      <view class="modal-header">
        <text class="modal-title">编辑产品</text>
        <view class="modal-close" @click="closeQtyModal">
          <svg class="icon-sm" fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
            <path d="M6 18L18 6M6 6l12 12" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
          </svg>
        </view>
      </view>
      <view class="qty-modal-content">
        <view class="selected-product">
          <view class="product-info-row">
            <view class="product-name-col">
              <text class="product-name">{{ editingItem.productName }}</text>
              <view class="spec-tags" v-if="editingItem.specs">
                <text class="spec-tag" v-for="(spec, sIndex) in getSpecs(editingItem)" :key="sIndex">{{ spec }}</text>
              </view>
            </view>
            <view class="change-product-btn" @click="changeProduct">
              <text class="change-text">更换</text>
            </view>
          </view>
        </view>

        <view class="qty-edit-section">
          <text class="edit-label">入库数量</text>
          <view class="qty-input-row">
            <view class="qty-btn" @click="decreaseQty">
              <svg class="icon-xs" fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                <path d="M20 12H4" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
              </svg>
            </view>
            <input class="qty-input" type="number" v-model="editingItem.inQty" @blur="onQtyBlur" />
            <view class="qty-btn" @click="increaseQty">
              <svg class="icon-xs" fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                <path d="M12 4v16m8-8H4" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
              </svg>
            </view>
          </view>
        </view>

        <view class="qty-edit-section">
          <text class="edit-label">所属项目</text>
          <view class="picker-value" @click="openProjectPicker">
            <text class="picker-text" :class="{ 'picker-placeholder-text': editingItemProjectIndex < 0 }">
              {{ editingItemProjectIndex >= 0 ? projectOptions[editingItemProjectIndex].name : '请选择项目' }}
            </text>
            <svg class="icon-xs" fill="none" stroke="#94a3b8" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
              <path d="M9 5l7 7-7 7" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
            </svg>
          </view>
        </view>

        <view class="remark-section" v-if="inTypeIndex === 3">
          <text class="edit-label">退回原因 <text class="required">*</text></text>
          <input class="remark-input" v-model="editingItem.remark" placeholder="请输入退回原因" />
        </view>
        <view class="remark-section" v-else>
          <text class="edit-label">备注</text>
          <input class="remark-input" v-model="editingItem.remark" placeholder="选填" />
        </view>

        <view class="modal-actions">
          <view class="btn-cancel" @click="closeQtyModal">
            <text>取消</text>
          </view>
          <view class="btn-confirm-qty" @click="confirmEdit">
            <text>确定</text>
          </view>
        </view>
      </view>
    </view>

    <view class="modal-mask" v-if="showProjectPicker" @click="showProjectPicker = false"></view>
    <view class="modal-body product-picker-modal" v-if="showProjectPicker">
      <view class="modal-header">
        <text class="modal-title">选择项目</text>
        <view class="modal-close" @click="showProjectPicker = false">
          <svg class="icon-sm" fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
            <path d="M6 18L18 6M6 6l12 12" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
          </svg>
        </view>
      </view>
      <view class="search-box">
        <input class="modal-search-input" v-model="projectSearchKeyword" placeholder="输入项目名称搜索" />
      </view>
      <scroll-view scroll-y class="modal-scroll">
        <view
          class="product-option"
          v-for="project in filteredProjects"
          :key="project.id"
          @click="selectProjectForItem(project)"
        >
          <view class="option-info">
            <text class="option-name">{{ project.name }}</text>
            <text class="option-desc" v-if="project.code">{{ project.code }}</text>
          </view>
          <svg class="icon-arrow" fill="none" stroke="#cbd5e1" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
            <path d="M9 5l7 7-7 7" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
          </svg>
        </view>
        <view v-if="filteredProjects.length === 0" class="no-result">未找到相关项目</view>
      </scroll-view>
      <view class="modal-footer">
        <view class="modal-btn" @click="showProjectPicker = false">取消</view>
      </view>
    </view>
  </view>
</template>

<script>
import { createProductIn, updateProductIn, getProductIn, confirmProductIn } from '@/api/wms/productIn'
import { getProductSimpleList, getProjectSimpleList } from '@/api/wms/product'
import { hasPerm } from '@/utils/permission'
import PERM from '@/utils/perm'

export default {
  data() {
    return {
      hasPerm: hasPerm,
      PERM: PERM,
      id: null,
      isEdit: false,
      inTypeOptions: ['请选择', '采购入库', '生产入库', '退货入库'],
      inTypeIndex: 1,
      projectOptions: [],
      productOptions: [],
      formData: {
        inNo: '',
        inTime: '',
        inType: 1,
        remark: '',
        items: []
      },
      showQtyModal: false,
      showProductPicker: false,
      showProjectPicker: false,
      pickerMode: 'add',
      productSearchKeyword: '',
      projectSearchKeyword: '',
      currentEditIndex: -1,
      editingItemProjectIndex: -1,
      editingItem: {
        productId: null,
        productName: '',
        specs: '',
        inQty: 1,
        remark: '',
        projectId: 0,
        spec1: '',
        spec2: '',
        spec3: ''
      }
    }
  },
  computed: {
    filteredProducts() {
      if (!this.productSearchKeyword) return this.productOptions
      const kw = this.productSearchKeyword.toLowerCase()
      return this.productOptions.filter(p =>
        (p.name && p.name.toLowerCase().includes(kw)) ||
        (p.spec1 && p.spec1.toLowerCase().includes(kw)) ||
        (p.spec2 && p.spec2.toLowerCase().includes(kw)) ||
        (p.spec3 && p.spec3.toLowerCase().includes(kw))
      )
    },
    filteredProjects() {
      if (!this.projectSearchKeyword) return this.projectOptions
      const kw = this.projectSearchKeyword.toLowerCase()
      return this.projectOptions.filter(p =>
        (p.name && p.name.toLowerCase().includes(kw)) ||
        (p.code && p.code.toLowerCase().includes(kw))
      )
    }
  },
  onLoad(options) {
    if (options.id) {
      this.id = options.id
      this.isEdit = true
      this.loadData()
    } else {
      this.initForm()
    }
    this.loadProducts()
    this.loadProjects()
  },
  methods: {
    goBack() {
      uni.navigateBack()
    },
    initForm() {
      const now = new Date()
      this.formData.inTime = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`
      this.formData.inType = 1
      this.inTypeIndex = 1
      this.formData.items = []
    },

    addFirstItem() {
      if (this.formData.items.length === 0) {
        this.formData.items.push({
          productId: null,
          productName: '',
          specs: '',
          inQty: 1,
          remark: '',
          spec1: '',
          spec2: '',
          spec3: ''
        })
      }
    },

    async loadData() {
      try {
        uni.showLoading({ title: '加载中...' })
        const res = await getProductIn(this.id)
        const data = res.data || res
        this.formData = {
          inNo: data.inNo,
          inTime: data.inTime,
          inType: data.inType,
          remark: data.remark || '',
          items: data.items || []
        }
        this.inTypeIndex = data.inType || 1
      } catch (e) {
        console.error('加载失败', e)
        uni.showToast({ title: '加载失败', icon: 'none' })
      } finally {
        uni.hideLoading()
      }
    },

    async loadProducts() {
      try {
        const res = await getProductSimpleList()
        this.productOptions = res.data || []
      } catch (e) {
        console.error('加载产品列表失败', e)
      }
    },

    async loadProjects() {
      try {
        const res = await getProjectSimpleList()
        this.projectOptions = res.data || []
      } catch (e) {
        console.error('加载项目列表失败', e)
      }
    },

    onInTypeChange(e) {
      const index = Number(e.detail.value) + 1
      this.inTypeIndex = index
      this.formData.inType = index
    },

    onDateChange(e) {
      this.formData.inTime = e.detail.value
    },

    getSpecs(item) {
      const specs = []
      if (item.spec1) specs.push(item.spec1)
      if (item.spec2) specs.push(item.spec2)
      if (item.spec3) specs.push(item.spec3)
      return specs
    },

    getProjectName(projectId) {
      if (!projectId) return ''
      const project = this.projectOptions.find(p => p.id === projectId)
      return project ? project.name : ''
    },

    handleAddItem() {
      this.pickerMode = 'add'
      this.productSearchKeyword = ''
      this.showProductPicker = true
    },

    openProductPicker() {
      this.pickerMode = 'change'
      this.productSearchKeyword = ''
      this.showProductPicker = true
    },

    handleDeleteItem(index) {
      uni.showModal({
        title: '提示',
        content: '确定要删除该产品吗？',
        success: (res) => {
          if (res.confirm) {
            this.formData.items.splice(index, 1)
          }
        }
      })
    },

    openProductModal(index) {
      this.currentEditIndex = index
      const item = this.formData.items[index]
      const projectId = item.projectId || 0
      const pIndex = this.projectOptions.findIndex(p => p.id === projectId)
      this.editingItemProjectIndex = pIndex >= 0 ? pIndex : -1
      this.editingItem = {
        productId: item.productId,
        productName: item.productName,
        specs: item.specs,
        inQty: item.inQty || 1,
        remark: item.remark || '',
        projectId: projectId,
        spec1: item.spec1 || '',
        spec2: item.spec2 || '',
        spec3: item.spec3 || ''
      }
      this.showQtyModal = true
    },

    onEditingItemProjectChange(e) {
      const index = Number(e.detail.value)
      this.editingItemProjectIndex = index
      this.editingItem.projectId = this.projectOptions[index]?.id || 0
    },

    closeQtyModal() {
      this.showQtyModal = false
    },

    selectProduct(product) {
      if (this.pickerMode === 'add') {
        const exists = this.formData.items.some(item => item.productId === product.id)
        if (exists) {
          uni.showToast({ title: '该产品已在列表中', icon: 'none' })
          return
        }
        this.formData.items.push({
          productId: product.id,
          productName: product.name,
          spec1: product.spec1 || '',
          spec2: product.spec2 || '',
          spec3: product.spec3 || '',
          specs: [product.spec1, product.spec2, product.spec3].filter(s => s).join(' * '),
          inQty: 1,
          remark: '',
          projectId: 0
        })
      } else {
        const item = this.formData.items[this.currentEditIndex]
        item.productId = product.id
        item.productName = product.name
        item.spec1 = product.spec1 || ''
        item.spec2 = product.spec2 || ''
        item.spec3 = product.spec3 || ''
        item.specs = [product.spec1, product.spec2, product.spec3].filter(s => s).join(' * ')
        this.editingItem.productId = product.id
        this.editingItem.productName = product.name
        this.editingItem.spec1 = product.spec1 || ''
        this.editingItem.spec2 = product.spec2 || ''
        this.editingItem.spec3 = product.spec3 || ''
        this.editingItem.specs = [product.spec1, product.spec2, product.spec3].filter(s => s).join(' * ')
      }
      this.showProductPicker = false
    },

    changeProduct() {
      this.closeQtyModal()
      this.openProductPicker()
    },

    openProjectPicker() {
      this.projectSearchKeyword = ''
      this.showProjectPicker = true
    },

    selectProjectForItem(project) {
      this.editingItem.projectId = project.id
      const idx = this.projectOptions.findIndex(p => p.id === project.id)
      this.editingItemProjectIndex = idx >= 0 ? idx : -1
      this.showProjectPicker = false
    },

    openProductPickerByIndex(index) {
      this.currentEditIndex = index
      this.pickerMode = 'change'
      this.productSearchKeyword = ''
      this.showProductPicker = true
    },

    decreaseQty() {
      if (this.editingItem.inQty > 1) {
        this.editingItem.inQty--
      }
    },

    increaseQty() {
      this.editingItem.inQty++
    },

    onQtyBlur() {
      if (!this.editingItem.inQty || this.editingItem.inQty < 1) {
        this.editingItem.inQty = 1
      }
    },

    confirmEdit() {
      if (!this.editingItem.productId) {
        uni.showToast({ title: '请选择产品', icon: 'none' })
        return
      }
      if (!this.editingItem.inQty || this.editingItem.inQty < 1) {
        uni.showToast({ title: '请输入有效的数量', icon: 'none' })
        return
      }
      if (this.inTypeIndex === 3 && !this.editingItem.remark) {
        uni.showToast({ title: '请输入退回原因', icon: 'none' })
        return
      }
      const item = this.formData.items[this.currentEditIndex]
      item.productId = this.editingItem.productId
      item.productName = this.editingItem.productName
      item.specs = this.editingItem.specs
      item.inQty = this.editingItem.inQty
      item.remark = this.editingItem.remark
      item.projectId = this.editingItem.projectId
      item.spec1 = this.editingItem.spec1
      item.spec2 = this.editingItem.spec2
      item.spec3 = this.editingItem.spec3
      this.closeQtyModal()
    },

    handleSave() {
      if (!this.validateForm()) return
      this.submitForm(false)
    },

    handleConfirm() {
      if (!this.validateForm()) return
      this.submitForm(true)
    },

    validateForm() {
      const hasValidItem = this.formData.items.some(item => item.productId && item.inQty > 0)
      if (!hasValidItem) {
        uni.showToast({ title: '请添加至少一个有效产品', icon: 'none' })
        return false
      }
      if (this.inTypeIndex === 3) {
        const hasRemark = this.formData.items.some(item => item.productId && item.remark)
        if (!hasRemark) {
          uni.showToast({ title: '退货入库必须填写退回原因', icon: 'none' })
          return false
        }
      }
      return true
    },

    async submitForm(isConfirm) {
      try {
        uni.showLoading({ title: '提交中...' })
        const submitData = {
          inType: this.formData.inType,
          inTime: this.formData.inTime,
          remark: this.formData.remark,
          items: this.formData.items.filter(item => item.productId).map(item => ({
            productId: item.productId,
            inQty: item.inQty,
            remark: item.remark,
            projectId: item.projectId || 0
          }))
        }
        if (this.isEdit) {
          await updateProductIn({ id: this.id, ...submitData })
          if (isConfirm) {
            await confirmProductIn(this.id)
            uni.showToast({ title: '入库成功', icon: 'success' })
          } else {
            uni.showToast({ title: '修改成功', icon: 'success' })
          }
        } else {
          if (isConfirm) {
            const res = await createProductIn(submitData)
            const id = res?.data || res
            await confirmProductIn(id)
            uni.showToast({ title: '入库成功', icon: 'success' })
          } else {
            await createProductIn(submitData)
            uni.showToast({ title: '保存成功', icon: 'success' })
          }
        }
        setTimeout(() => uni.navigateBack(), 900)
      } catch (e) {
        console.error('提交失败', e)
        uni.showToast({ title: e?.msg || '提交失败', icon: 'none' })
      } finally {
        uni.hideLoading()
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.page-container {
  min-height: 100vh;
  background-color: #f1f5f9;
  display: flex;
  flex-direction: column;
}

.icon-xs { width: 28rpx; height: 28rpx; }
.icon-sm { width: 36rpx; height: 36rpx; }
.tips-icon-text { font-size: 32rpx; line-height: 1; }
.btn-confirm-icon { font-size: 36rpx; color: #ffffff; line-height: 1; }
.add-icon-text { font-size: 36rpx; color: #2563eb; line-height: 1; font-weight: 600; }

.nav-header {
  background: linear-gradient(135deg, #0ea5e9 0%, #2563eb 100%);
  position: sticky;
  top: 0;
  z-index: 50;
}

.status-bar {
  height: var(--status-bar-height);
  width: 100%;
}

.nav-bar {
  padding: 28rpx 36rpx 20rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.nav-arrow {
  width: 72rpx;
  height: 72rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.nav-arrow-hover {
  opacity: 0.7;
}

.arrow-text {
  font-size: 52rpx;
  font-weight: 300;
  color: #ffffff;
  line-height: 1;
  margin-top: -4rpx;
}

.nav-title {
  font-size: 36rpx;
  font-weight: 800;
  color: #ffffff;
  letter-spacing: 0.02em;
}

.nav-placeholder {
  width: 72rpx;
}

.header-wave {
  height: 24rpx;
  position: relative;
  overflow: hidden;
}

.wave-fill {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  height: 48rpx;
  background-color: #f1f5f9;
  border-radius: 50% 50% 0 0;
}

.scroll-body {
  flex: 1;
  height: 0;
}

.content-area {
  padding: 24rpx 28rpx 0;
}

.form-card {
  background: #ffffff;
  border-radius: 24rpx;
  padding: 28rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.05);
}

.form-section {
  margin-bottom: 32rpx;
}

.form-section:last-child {
  margin-bottom: 0;
}

.section-header {
  display: flex;
  align-items: center;
  gap: 14rpx;
  margin-bottom: 24rpx;
}

.section-indicator {
  width: 6rpx;
  height: 32rpx;
  border-radius: 3rpx;
}

.indicator-sky { background: linear-gradient(180deg, #0ea5e9, #38bdf8); }
.indicator-violet { background: linear-gradient(180deg, #7c3aed, #a78bfa); }
.indicator-emerald { background: linear-gradient(180deg, #059669, #34d399); }

.section-title {
  font-size: 28rpx;
  font-weight: 700;
  color: #1e293b;
}

.item-count-badge {
  margin-left: auto;
  padding: 4rpx 16rpx;
  background: linear-gradient(135deg, #0ea5e9, #2563eb);
  border-radius: 999rpx;
}

.item-count-badge text {
  font-size: 22rpx;
  font-weight: 600;
  color: #ffffff;
}

.form-item {
  margin-bottom: 24rpx;
}

.form-item:last-child {
  margin-bottom: 0;
}

.form-label {
  font-size: 26rpx;
  color: #64748b;
  font-weight: 600;
  display: block;
  margin-bottom: 12rpx;
}

.required {
  color: #ef4444;
}

.input-box {
  height: 80rpx;
  background-color: #f8fafc;
  border: 1rpx solid #e2e8f0;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  padding: 0 24rpx;
}

.input-disabled-box {
  background-color: #f1f5f9;
  border-color: #f1f5f9;
}

.input-text {
  font-size: 28rpx;
  color: #94a3b8;
}

.picker-value {
  height: 80rpx;
  background-color: #f8fafc;
  border: 1rpx solid #e2e8f0;
  border-radius: 16rpx;
  padding: 0 24rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.picker-text {
  font-size: 28rpx;
  color: #1e293b;
}

.picker-placeholder-text {
  color: #94a3b8;
}

.product-list {
  margin-bottom: 20rpx;
}

.product-item {
  display: flex;
  flex-direction: column;
  background-color: #f8fafc;
  border: 1rpx solid #e2e8f0;
  border-radius: 16rpx;
  padding: 20rpx;
  margin-bottom: 12rpx;
}

.product-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 16rpx;
}

.product-info {
  flex: 1;
  min-width: 0;
}

.product-actions {
  flex-shrink: 0;
}

.product-body {
  display: flex;
  align-items: center;
  gap: 24rpx;
}

.product-name {
  font-size: 28rpx;
  font-weight: 600;
  color: #1e293b;
  display: block;
  margin-bottom: 8rpx;
}

.spec-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8rpx;
  margin-bottom: 8rpx;
}

.spec-tag {
  padding: 4rpx 12rpx;
  background-color: #e2e8f0;
  border-radius: 8rpx;
  font-size: 22rpx;
  color: #64748b;
}

.product-qty {
  display: flex;
  align-items: center;
  gap: 8rpx;
}

.product-project {
  display: flex;
  align-items: center;
  gap: 8rpx;
  margin-top: 8rpx;
}

.project-label {
  font-size: 24rpx;
  color: #94a3b8;
}

.project-value {
  font-size: 24rpx;
  font-weight: 600;
  color: #10b981;
}

.qty-label {
  font-size: 24rpx;
  color: #94a3b8;
}

.qty-value {
  font-size: 24rpx;
  font-weight: 600;
  color: #0ea5e9;
}

.delete-btn {
  width: 48rpx;
  height: 48rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #fee2e2;
  border-radius: 50%;
}

.delete-btn svg {
  color: #ef4444;
}

.icon-arrow {
  width: 32rpx;
  height: 32rpx;
}

.add-product-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  padding: 20rpx;
  border: 2rpx dashed #e2e8f0;
  border-radius: 16rpx;
  background-color: #f8fafc;
}

.add-product-btn text {
  font-size: 28rpx;
  font-weight: 600;
  color: #2563eb;
}

.add-product-btn svg {
  color: #2563eb;
}

.textarea-input {
  width: 100%;
  min-height: 160rpx;
  background-color: #f8fafc;
  border: 1rpx solid #e2e8f0;
  border-radius: 16rpx;
  padding: 20rpx;
  font-size: 28rpx;
  color: #1e293b;
  box-sizing: border-box;
}

.textarea-placeholder {
  color: #94a3b8;
  font-size: 28rpx;
}

.tips-card {
  margin-top: 24rpx;
  background: #eff6ff;
  border: 1rpx solid #bfdbfe;
  border-radius: 20rpx;
  padding: 24rpx;
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.tips-icon-box {
  width: 48rpx;
  height: 48rpx;
  background-color: #ffffff;
  border-radius: 12rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.tips-text {
  flex: 1;
  font-size: 24rpx;
  color: #2563eb;
  line-height: 1.6;
}

.bottom-spacer {
  height: 160rpx;
}

.footer-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  padding: 16rpx 28rpx;
  padding-bottom: calc(16rpx + env(safe-area-inset-bottom));
  background: #ffffff;
  border-top: 1rpx solid #f1f5f9;
  z-index: 50;
}

.action-btn-group {
  display: flex;
  gap: 20rpx;
}

.btn-save {
  flex: 1;
  height: 88rpx;
  background-color: #f1f5f9;
  border-radius: 44rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.btn-save-hover {
  opacity: 0.8;
}

.btn-save-text {
  font-size: 30rpx;
  font-weight: 700;
  color: #64748b;
}

.btn-confirm {
  flex: 2;
  height: 88rpx;
  background: linear-gradient(135deg, #0ea5e9, #2563eb);
  border-radius: 44rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
}

.btn-confirm-hover {
  opacity: 0.85;
  transform: scale(0.98);
}

.btn-confirm-text {
  font-size: 30rpx;
  font-weight: 700;
  color: #ffffff;
}

.btn-confirm svg {
  color: #ffffff;
}

.modal-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  backdrop-filter: blur(4px);
  z-index: 100;
}

.modal-body {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: #ffffff;
  border-radius: 48rpx 48rpx 0 0;
  max-height: 85vh;
  z-index: 101;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.product-picker-modal {
  display: flex;
  flex-direction: column;
  padding-bottom: var(--safe-area-inset-bottom);
  overflow: hidden;
}

.search-box {
  display: flex;
  align-items: center;
  height: 88rpx;
  background-color: #f1f5f9;
  border-radius: 20rpx;
  padding: 0 24rpx;
  margin: 24rpx 32rpx;
  gap: 16rpx;
}

.material-symbols-outlined {
  color: #94a3b8;
  font-size: 40rpx;
}

.modal-search-input {
  flex: 1;
  font-size: 28rpx;
}

.modal-scroll {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
}

.no-result {
  padding: 100rpx 0;
  text-align: center;
  color: #94a3b8;
  font-size: 28rpx;
}

.modal-footer {
  padding: 30rpx 40rpx;
}

.modal-btn {
  height: 88rpx;
  background-color: #f1f5f9;
  border-radius: 44rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28rpx;
  font-weight: 600;
  color: #64748b;
}

.product-modal {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  max-height: 70vh;
  background-color: #ffffff;
  border-radius: 32rpx 32rpx 0 0;
  z-index: 101;
  display: flex;
  flex-direction: column;
}

.modal-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 28rpx;
  border-bottom: 1rpx solid #f1f5f9;
}

.modal-title {
  font-size: 32rpx;
  font-weight: 700;
  color: #1e293b;
}

.modal-close {
  width: 64rpx;
  height: 64rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.modal-close svg {
  color: #64748b;
}

.modal-content {
  flex: 1;
  padding: 16rpx 28rpx;
  padding-bottom: calc(28rpx + env(safe-area-inset-bottom));
}

.product-option {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx;
  border-bottom: 1rpx solid #f1f5f9;
}

.product-option:last-child {
  border-bottom: none;
}

.option-info {
  flex: 1;
}

.option-name {
  font-size: 28rpx;
  font-weight: 600;
  color: #1e293b;
  display: block;
  margin-bottom: 8rpx;
}

.option-specs {
  display: flex;
  gap: 8rpx;
}

.option-spec {
  padding: 4rpx 12rpx;
  background-color: #f1f5f9;
  border-radius: 8rpx;
  font-size: 22rpx;
  color: #64748b;
}

.qty-modal {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  max-height: 80vh;
  background-color: #ffffff;
  border-radius: 32rpx 32rpx 0 0;
  z-index: 101;
  display: flex;
  flex-direction: column;
}

.qty-modal-content {
  padding: 28rpx;
  padding-bottom: calc(28rpx + env(safe-area-inset-bottom));
}

.selected-product {
  margin-bottom: 28rpx;
}

.product-info-row {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
}

.product-name-col {
  flex: 1;
}

.change-product-btn {
  padding: 8rpx 20rpx;
  background-color: #eff6ff;
  border-radius: 8rpx;
}

.change-text {
  font-size: 24rpx;
  font-weight: 600;
  color: #2563eb;
}

.qty-edit-section {
  margin-bottom: 28rpx;
}

.edit-label {
  font-size: 26rpx;
  font-weight: 600;
  color: #64748b;
  display: block;
  margin-bottom: 16rpx;
}

.qty-input-row {
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.qty-btn {
  width: 64rpx;
  height: 64rpx;
  background-color: #f1f5f9;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.qty-btn svg {
  color: #64748b;
}

.qty-input {
  flex: 1;
  height: 80rpx;
  background-color: #f8fafc;
  border: 1rpx solid #e2e8f0;
  border-radius: 16rpx;
  text-align: center;
  font-size: 32rpx;
  font-weight: 700;
  color: #1e293b;
}

.remark-section {
  margin-bottom: 28rpx;
}

.remark-input {
  width: 100%;
  height: 80rpx;
  background-color: #f8fafc;
  border: 1rpx solid #e2e8f0;
  border-radius: 16rpx;
  padding: 0 24rpx;
  font-size: 28rpx;
  color: #1e293b;
  box-sizing: border-box;
}

.modal-actions {
  display: flex;
  gap: 20rpx;
}

.btn-cancel {
  flex: 1;
  height: 88rpx;
  background-color: #f1f5f9;
  border-radius: 44rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.btn-cancel text {
  font-size: 30rpx;
  font-weight: 700;
  color: #64748b;
}

.btn-confirm-qty {
  flex: 1;
  height: 88rpx;
  background: linear-gradient(135deg, #0ea5e9, #2563eb);
  border-radius: 44rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.btn-confirm-qty text {
  font-size: 30rpx;
  font-weight: 700;
  color: #ffffff;
}
</style>
