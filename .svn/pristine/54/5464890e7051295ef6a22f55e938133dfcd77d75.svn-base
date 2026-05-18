<template>
  <view class="page-container">
    <view class="nav-header">
      <view class="status-bar"></view>
      <view class="nav-bar">
        <view class="nav-arrow" hover-class="nav-arrow-hover" @click="goBack">
          <text class="arrow-text">‹</text>
        </view>
        <text class="nav-title">{{ isEdit ? '编辑产品' : '添加产品' }}</text>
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
              <text class="form-label">产品名称 <text class="required">*</text></text>
              <view class="input-box">
                <input class="form-input" v-model="formData.name" placeholder="请输入产品名称" placeholder-class="input-placeholder" />
              </view>
            </view>

            <view class="form-item">
              <text class="form-label">产品规格</text>
              <view class="input-box">
                <input class="form-input" v-model="formData.spec1" placeholder="请输入规格1" placeholder-class="input-placeholder" />
              </view>
            </view>

            <view class="form-item">
              <text class="form-label">规格2</text>
              <view class="input-box">
                <input class="form-input" v-model="formData.spec2" placeholder="请输入规格2" placeholder-class="input-placeholder" />
              </view>
            </view>

            <view class="form-item">
              <text class="form-label">规格3</text>
              <view class="input-box">
                <input class="form-input" v-model="formData.spec3" placeholder="请输入规格3" placeholder-class="input-placeholder" />
              </view>
            </view>

            <view class="form-item">
              <text class="form-label">单位 <text class="required">*</text></text>
              <picker :value="unitIndex" :range="unitList" range-key="name" @change="onUnitChange">
                <view class="picker-value">
                  <text class="picker-text" :class="{ 'picker-placeholder-text': !formData.unitId }">
                    {{ formData.unitId ? selectedUnitName : '请选择单位' }}
                  </text>
                  <svg class="icon-xs" fill="none" stroke="#94a3b8" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                    <path d="M9 5l7 7-7 7" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
                  </svg>
                </view>
              </picker>
            </view>

            <view class="form-item">
              <text class="form-label">总库存 <text class="required">*</text></text>
              <view class="input-box">
                <input class="form-input" type="digit" v-model="formData.stockQty" placeholder="请输入总库存数量" placeholder-class="input-placeholder" />
              </view>
            </view>

            <view class="form-item">
              <text class="form-label">备注</text>
              <textarea class="textarea-input" v-model="formData.remark" placeholder="请输入备注信息" placeholder-class="textarea-placeholder" />
            </view>
          </view>
        </view>
        <view class="bottom-spacer"></view>
      </view>
    </scroll-view>

    <view class="footer-bar">
      <view class="action-btn-group">
        <view class="btn-cancel" hover-class="btn-cancel-hover" @click="handleCancel">
          <text class="btn-cancel-text">取消</text>
        </view>
        <view class="btn-confirm" hover-class="btn-confirm-hover" @click="handleSubmit">
          <text class="btn-confirm-icon">✓</text>
          <text class="btn-confirm-text">{{ isEdit ? '确认修改' : '确认创建' }}</text>
        </view>
      </view>
    </view>

    <view class="modal-mask" v-if="showProjectModal" @click="closeProjectModal"></view>
    <view class="modal-body project-picker-modal" v-if="showProjectModal">
      <view class="modal-header">
        <text class="modal-title">选择项目</text>
        <view class="modal-close" @click="closeProjectModal">
          <svg class="icon-sm" fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
            <path d="M6 18L18 6M6 6l12 12" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
          </svg>
        </view>
      </view>
      <view class="search-box">
        <input class="modal-search-input" v-model="projectSearchKeyword" placeholder="输入项目名称搜索" />
      </view>
      <scroll-view scroll-y class="modal-scroll">
        <view class="project-option" v-for="(project, pIndex) in filteredProjects" :key="project.id" @click="selectProject(pIndex)">
          <view class="option-info">
            <text class="option-name">{{ project.name }}</text>
            <text class="option-code" v-if="project.code">{{ project.code }}</text>
          </view>
          <svg class="icon-arrow" fill="none" stroke="#cbd5e1" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
            <path d="M9 5l7 7-7 7" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
          </svg>
        </view>
        <view class="no-result" v-if="filteredProjects.length === 0">
          <text>暂无项目</text>
        </view>
      </scroll-view>
    </view>
  </view>
</template>

<script>
import { createProduct, updateProduct, getProduct, getProductStockList, getProjectSimpleList, saveProductStock } from '@/api/wms/product'
import { getUnitSimpleList } from '@/api/wms/unit'
import { hasPerm } from '@/utils/permission'
import PERM from '@/utils/perm'

export default {
  data() {
    return {
      hasPerm: hasPerm,
      PERM: PERM,
      isEdit: false,
      productId: null,
      formData: {
        name: '',
        spec1: '',
        spec2: '',
        spec3: '',
        unitId: null,
        remark: '',
        stockQty: 0
      },
      stockInput: '',
      unitList: [],
      showAllocation: false,
      allocatedProjects: [],
      selectedProjects: [],
      submitting: false,
      showProjectModal: false,
      projectSearchKeyword: '',
      projectOptions: []
    }
  },
  computed: {
    filteredProjects() {
      if (!this.projectSearchKeyword) return this.projectOptions
      const keyword = this.projectSearchKeyword.toLowerCase()
      return this.projectOptions.filter(p =>
        p.name.toLowerCase().includes(keyword)
      )
    },
    unitIndex() {
      if (!this.formData.unitId) return -1
      return this.unitList.findIndex(u => u.id === this.formData.unitId)
    },
    selectedUnitName() {
      const unit = this.unitList.find(u => u.id === this.formData.unitId)
      return unit ? unit.name : ''
    },
    allocatedStockSum() {
      return this.allocatedProjects.reduce((sum, proj) => {
        return sum + (parseFloat(proj.stockQty) || 0)
      }, 0)
    },
    unallocatedStock() {
      const total = parseFloat(this.stockInput) || 0
      const allocated = this.allocatedStockSum
      return Math.max(0, total - allocated)
    }
  },
  onLoad(options) {
    this.loadUnits()
    if (options.id) {
      this.productId = options.id
      this.isEdit = true
      this.loadProduct(options.id)
    }
  },
  methods: {
    goBack() {
      uni.navigateBack()
    },
    async loadUnits() {
      try {
        const res = await getUnitSimpleList()
        this.unitList = res.data || res || []
      } catch (error) {
        console.error('加载单位列表失败:', error)
        uni.showToast({ title: '加载单位失败', icon: 'none' })
      }
    },

    onUnitChange(e) {
      const index = e.detail.value
      if (index >= 0 && this.unitList[index]) {
        this.formData.unitId = this.unitList[index].id
      }
    },

    onStockInput(e) {
      this.stockInput = e.detail.value || '0'
      this.onAllocationChange()
    },

    toggleAllocation() {
      this.showAllocation = !this.showAllocation
    },

    onAllocationChange(index) {
      const total = parseFloat(this.stockInput) || 0
      const allocated = this.allocatedStockSum
      if (allocated > total) {
        uni.showToast({ title: '分配库存不能超过总库存', icon: 'none' })
      }
    },

    async showProjectPicker() {
      try {
        const res = await getProjectSimpleList()
        this.projectOptions = res.data || res || []
        if (this.projectOptions.length === 0) {
          uni.showToast({ title: '暂无可分配的项目', icon: 'none' })
          return
        }
        this.projectSearchKeyword = ''
        this.showProjectModal = true
      } catch (error) {
        console.error('加载项目列表失败:', error)
        uni.showToast({ title: '加载项目失败', icon: 'none' })
      }
    },

    closeProjectModal() {
      this.showProjectModal = false
      this.projectSearchKeyword = ''
    },

    selectProject(pIndex) {
      const project = this.filteredProjects[pIndex]
      if (!project) return
      if (this.selectedProjects.includes(project.id)) {
        uni.showToast({ title: '该项目已添加', icon: 'none' })
        return
      }
      this.selectedProjects.push(project.id)
      this.allocatedProjects.push({
        projectId: project.id,
        projectName: project.name,
        stockQty: ''
      })
      this.showProjectModal = false
      uni.showToast({ title: '添加成功', icon: 'success' })
    },

    removeProject(index) {
      const project = this.allocatedProjects[index]
      this.selectedProjects = this.selectedProjects.filter(id => id !== project.projectId)
      this.allocatedProjects.splice(index, 1)
    },

    async handleSubmit() {
      if (!this.formData.name) {
        uni.showToast({ title: '请输入产品名称', icon: 'none' })
        return
      }
      if (!this.formData.unitId) {
        uni.showToast({ title: '请选择单位', icon: 'none' })
        return
      }
      const stockQty = parseFloat(this.formData.stockQty) || 0
      if (stockQty < 0) {
        uni.showToast({ title: '库存数量不能为负数', icon: 'none' })
        return
      }
      this.submitting = true
      try {
        const productData = {
          name: this.formData.name,
          unitId: this.formData.unitId,
          spec1: this.formData.spec1,
          spec2: this.formData.spec2,
          spec3: this.formData.spec3,
          remark: this.formData.remark,
          stockQty: stockQty
        }
        if (this.isEdit) {
          productData.id = this.productId
          await updateProduct(productData)
          for (const proj of this.allocatedProjects) {
            const allocatedQty = parseFloat(proj.stockQty) || 0
            if (allocatedQty > 0) {
              await saveProductStock({
                id: proj.stockId,
                productId: this.productId,
                projectId: proj.projectId,
                stockQty: allocatedQty
              })
            }
          }
          uni.showToast({ title: '修改成功', icon: 'success' })
        } else {
          const res = await createProduct(productData)
          const productId = res.data || res
          for (const proj of this.allocatedProjects) {
            const allocatedQty = parseFloat(proj.stockQty) || 0
            if (allocatedQty > 0) {
              await saveProductStock({
                productId: productId,
                projectId: proj.projectId,
                stockQty: allocatedQty
              })
            }
          }
          uni.showToast({ title: '创建成功', icon: 'success' })
        }
        setTimeout(() => uni.navigateBack(), 1500)
      } catch (error) {
        console.error('操作失败:', error)
        let errorMsg = this.isEdit ? '修改失败' : '创建失败'
        if (error.code === 100230000) {
          errorMsg = '产品名称已存在'
        } else if (error.message) {
          errorMsg = error.message
        }
        uni.showToast({ title: errorMsg, icon: 'none', duration: 2000 })
      } finally {
        this.submitting = false
      }
    },

    async loadProduct(id) {
      try {
        const res = await getProduct(id)
        const product = res.data || res
        if (product) {
          this.formData.name = product.name || ''
          this.formData.spec1 = product.spec1 || ''
          this.formData.spec2 = product.spec2 || ''
          this.formData.spec3 = product.spec3 || ''
          this.formData.unitId = product.unitId || null
          this.formData.remark = product.remark || ''
          this.formData.stockQty = product.totalStock || 0

          const stockRes = await getProductStockList(id)
          const stockList = stockRes.data || stockRes || []
          const allocatedStocks = stockList.filter(s => s.projectId && s.projectId > 0)
          this.allocatedProjects = allocatedStocks.map(s => ({
            stockId: s.id,
            projectId: s.projectId,
            projectName: s.projectName || `项目${s.projectId}`,
            stockQty: Number(s.stockQty) || 0
          }))
        }
      } catch (error) {
        console.error('加载产品失败:', error)
        uni.showToast({ title: '加载产品失败', icon: 'none' })
      }
    },

    handleCancel() {
      uni.navigateBack()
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
.btn-confirm-icon { font-size: 36rpx; color: #ffffff; line-height: 1; }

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
.indicator-emerald { background: linear-gradient(180deg, #059669, #34d399); }

.section-title {
  font-size: 28rpx;
  font-weight: 700;
  color: #1e293b;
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

.form-input {
  flex: 1;
  font-size: 28rpx;
  color: #1e293b;
}

.input-placeholder {
  color: #94a3b8;
  font-size: 28rpx;
}

.spec-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.spec-box {
  flex: 1;
}

.spec-separator {
  color: #94a3b8;
  font-size: 24rpx;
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

.allocation-toggle {
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding: 20rpx;
  background-color: #eff6ff;
  border: 1rpx solid #bfdbfe;
  border-radius: 16rpx;
}

.toggle-arrow {
  transition: transform 0.2s;
}

.arrow-rotated {
  transform: rotate(90deg);
}

.toggle-text {
  font-size: 28rpx;
  color: #2563eb;
  font-weight: 600;
}

.allocation-section {
  margin-top: 24rpx;
  padding: 24rpx;
  background-color: #f8fafc;
  border-radius: 16rpx;
}

.allocation-header {
  margin-bottom: 20rpx;
}

.allocation-title {
  font-size: 28rpx;
  font-weight: 700;
  color: #1e293b;
  display: block;
  margin-bottom: 16rpx;
}

.allocation-stats {
  display: flex;
  gap: 16rpx;
}

.stat-item {
  flex: 1;
  background-color: #ffffff;
  border-radius: 12rpx;
  padding: 16rpx;
  text-align: center;
}

.stat-label {
  display: block;
  font-size: 22rpx;
  color: #64748b;
  margin-bottom: 8rpx;
}

.stat-value {
  font-size: 28rpx;
  font-weight: 700;
}

.stat-value.total { color: #1e293b; }
.stat-value.allocated { color: #2563eb; }
.stat-value.unallocated { color: #f59e0b; }

.project-item {
  display: flex;
  align-items: center;
  gap: 16rpx;
  padding: 20rpx;
  background-color: #ffffff;
  border: 1rpx solid #e2e8f0;
  border-radius: 16rpx;
  margin-bottom: 12rpx;
}

.project-info {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.project-index {
  width: 48rpx;
  height: 48rpx;
  background: linear-gradient(135deg, #0ea5e9, #2563eb);
  color: #fff;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 24rpx;
  font-weight: 600;
}

.project-name {
  flex: 1;
  font-size: 28rpx;
  color: #334155;
}

.project-stock-input {
  width: 160rpx;
}

.stock-input {
  width: 100%;
  height: 64rpx;
  padding: 0 16rpx;
  background-color: #f8fafc;
  border: 1rpx solid #e2e8f0;
  border-radius: 12rpx;
  font-size: 28rpx;
  text-align: center;
  color: #2563eb;
  font-weight: 600;
  box-sizing: border-box;
}

.project-delete {
  width: 56rpx;
  height: 56rpx;
  background-color: #fee2e2;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
}

.project-delete svg {
  color: #ef4444;
}

.add-project-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  padding: 20rpx;
  border: 2rpx dashed #e2e8f0;
  border-radius: 16rpx;
  margin-top: 16rpx;
}

.add-project-btn text {
  font-size: 28rpx;
  font-weight: 600;
  color: #2563eb;
}

.add-project-btn svg {
  color: #2563eb;
}

.unallocated-info {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-top: 20rpx;
  padding: 20rpx;
  background-color: #fef3c7;
  border-radius: 12rpx;
}

.unallocated-hint {
  flex: 1;
  font-size: 24rpx;
  color: #92400e;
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

.btn-cancel {
  flex: 1;
  height: 88rpx;
  background-color: #f1f5f9;
  border-radius: 44rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.btn-cancel-hover {
  opacity: 0.8;
}

.btn-cancel-text {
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

.project-picker-modal {
  display: flex;
  flex-direction: column;
  padding-bottom: var(--safe-area-inset-bottom);
  overflow: hidden;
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

.modal-search-input {
  flex: 1;
  font-size: 28rpx;
}

.modal-scroll {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  max-height: 60vh;
}

.project-option {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx 32rpx;
  border-bottom: 1rpx solid #f1f5f9;
}

.project-option:active {
  background-color: #f8fafc;
}

.option-info {
  flex: 1;
  min-width: 0;
}

.option-name {
  font-size: 28rpx;
  color: #1e293b;
  font-weight: 500;
}

.option-code {
  font-size: 24rpx;
  color: #94a3b8;
  margin-left: 12rpx;
}

.icon-arrow {
  width: 32rpx;
  height: 32rpx;
  flex-shrink: 0;
}

.no-result {
  padding: 100rpx 0;
  text-align: center;
  color: #94a3b8;
  font-size: 28rpx;
}
</style>
