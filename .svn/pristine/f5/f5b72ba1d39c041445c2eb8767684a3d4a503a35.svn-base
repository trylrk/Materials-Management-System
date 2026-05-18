<template>
  <view class="page-container">
    <view class="nav-header">
      <view class="status-bar"></view>
      <view class="nav-bar">
        <view class="nav-arrow" hover-class="nav-arrow-hover" @click="goBack">
          <text class="arrow-text">‹</text>
        </view>
        <text class="nav-title">库存明细</text>
        <view class="nav-placeholder"></view>
      </view>
      <view class="header-wave">
        <view class="wave-fill"></view>
      </view>
    </view>

    <scroll-view class="scroll-body" scroll-y>
      <view class="content-area">
        <view class="product-info-card">
          <view class="product-header">
            <view class="product-icon-box">
              <text class="product-icon-text">📦</text>
            </view>
            <view class="product-basic">
              <text class="product-name">{{ formData.name || '-' }}</text>
              <text class="product-spec">{{ formatSpec(formData) }}</text>
            </view>
          </view>
          <view class="product-stats">
            <view class="stat-item">
              <text class="stat-value">{{ formatStock(totalStock) }}</text>
              <text class="stat-label">总库存</text>
            </view>
            <view class="stat-divider"></view>
            <view class="stat-item">
              <text class="stat-value allocated">{{ formatStock(allocatedStock) }}</text>
              <text class="stat-label">已分配</text>
            </view>
            <view class="stat-divider"></view>
            <view class="stat-item">
              <text class="stat-value unallocated">{{ formatStock(unallocatedStock) }}</text>
              <text class="stat-label">未分配</text>
            </view>
          </view>
        </view>

        <view class="form-card" v-if="hasPermission()">
          <view class="form-section">
            <view class="section-header">
              <view class="section-indicator indicator-emerald"></view>
              <text class="section-title">库存设置</text>
            </view>

            <view class="form-item">
              <text class="form-label">总库存</text>
              <view class="input-box">
                <input class="form-input" type="digit" v-model="stockInput" placeholder="请输入总库存数量" @input="onStockInput" />
              </view>
            </view>

            <view class="form-item">
              <view class="allocation-toggle" @click="toggleAllocation">
                <text class="toggle-arrow" :class="{ 'arrow-rotated': showAllocation }">›</text>
                <text class="toggle-text">{{ showAllocation ? '收起项目分配' : '分配到具体项目' }}</text>
              </view>
            </view>

            <view class="allocation-section" v-if="showAllocation">
              <view class="allocation-header">
                <text class="allocation-title">项目分配</text>
                <view class="allocation-stats">
                  <view class="stat-item">
                    <text class="stat-label">总库存</text>
                    <text class="stat-value total">{{ parseFloat(stockInput || 0).toFixed(3) }}</text>
                  </view>
                  <view class="stat-item">
                    <text class="stat-label">已分配</text>
                    <text class="stat-value allocated">{{ allocatedStockSum.toFixed(3) }}</text>
                  </view>
                  <view class="stat-item">
                    <text class="stat-label">未分配</text>
                    <text class="stat-value unallocated">{{ unallocatedStock.toFixed(3) }}</text>
                  </view>
                </view>
              </view>

              <view class="project-item" v-for="(proj, index) in allocatedProjects" :key="index">
                <view class="project-info">
                  <view class="project-index">{{ index + 1 }}</view>
                  <text class="project-name">{{ proj.projectName }}</text>
                </view>
                <view class="project-stock-input" v-if="editingIndex !== index">
                  <text class="stock-display">{{ formatStock(proj.stockQty) }}</text>
                </view>
                <view class="project-stock-input" v-else>
                  <input class="stock-input" type="digit" v-model="proj.stockQty" placeholder="0" @input="onAllocationChange(index)" />
                </view>
                <view class="project-action" @click="toggleEdit(index)" v-if="hasPermission()">
                  <text v-if="editingIndex !== index" class="edit-btn">编辑</text>
                  <text v-else class="save-btn">保存</text>
                </view>
                <view class="project-delete" @click="confirmDeleteProject(index)" v-if="editingIndex !== index">
                  <text class="delete-btn">删除</text>
                </view>
                <view class="project-cancel" @click="cancelEdit(index)" v-else>
                  <text class="cancel-btn">取消</text>
                </view>
              </view>

              <view class="add-project-btn" @click="showProjectPicker" v-if="hasPermission() && unallocatedStock > 0">
                <svg class="icon-xs" fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                  <path d="M12 4v16m8-8H4" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
                </svg>
                <text>添加项目</text>
              </view>

              <view class="unallocated-info" v-if="parseFloat(stockInput || 0) > 0 && unallocatedStock > 0">
                <svg class="icon-xs" fill="none" stroke="#f59e0b" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                  <path d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-2.5L13.732 4c-.77-.833-1.964-.833-2.732 0L4.082 16.5c-.77.833.192 2.5 1.732 2.5z" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
                </svg>
                <text class="unallocated-hint">剩余 {{ unallocatedStock.toFixed(3) }} {{ selectedUnitName }} 将作为未分配库存</text>
              </view>
            </view>
          </view>
        </view>

        <view class="section-header" style="margin-top: 24rpx;">
          <text class="section-title">库存明细列表</text>
          <text class="section-count">共 {{ stockList.length }} 条</text>
        </view>

        <view class="stock-list">
          <view class="stock-card" v-for="(item, index) in stockList" :key="index">
            <view class="stock-project">
              <text class="project-name">{{ !item.projectId || item.projectId === 0 ? '未分配' : (item.projectName || '-') }}</text>
              <text class="project-code" v-if="item.projectCode">{{ item.projectCode }}</text>
            </view>
            <view class="stock-qty">
              <text class="qty-value">{{ formatStock(item.stockQty || 0) }}</text>
              <text class="qty-unit">{{ formData.unitName || '' }}</text>
            </view>
          </view>
          <view class="empty-state" v-if="!loading && stockList.length === 0">
            <text>暂无库存明细数据</text>
          </view>
        </view>

        <view class="bottom-spacer"></view>
        <view class="bottom-spacer"></view>
        <view class="bottom-spacer"></view>
      </view>
    </scroll-view>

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
import { getProduct, updateProduct, getProductStockList, getProjectSimpleList, saveProductStock, deleteProductStock } from '@/api/wms/product'
import { hasPerm } from '@/utils/permission'
import PERM from '@/utils/perm'

export default {
  data() {
    return {
      hasPerm: hasPerm,
      PERM: PERM,
      productId: null,
      formData: {
        name: '',
        spec1: '',
        spec2: '',
        spec3: '',
        unitName: ''
      },
      stockInput: '0',
      stockList: [],
      loading: false,
      totalStock: 0,
      allocatedStock: 0,
      unallocatedStock: 0,
      showAllocation: false,
      allocatedProjects: [],
      selectedProjects: [],
      submitting: false,
      editingIndex: null,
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
    selectedUnitName() {
      return this.formData.unitName || ''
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
    if (options.id) {
      this.productId = parseInt(options.id)
      this.loadData()
    }
  },
  methods: {
    goBack() {
      uni.navigateBack()
    },
    hasPermission() {
      return hasPerm(PERM.WMS_PRODUCT_TRANSFER)
    },
    formatSpec(product) {
      if (!product) return '-'
      const specs = []
      if (product.spec1) specs.push(product.spec1)
      if (product.spec2) specs.push(product.spec2)
      if (product.spec3) specs.push(product.spec3)
      return specs.length > 0 ? specs.join(' * ') : '-'
    },
    formatStock(value) {
      if (value === null || value === undefined) {
        return '0.000'
      }
      const num = Number(value)
      if (isNaN(num)) {
        return '0.000'
      }
      return num.toFixed(3)
    },
    async loadData() {
      if (!this.productId) return

      this.loading = true
      uni.showLoading({ title: '加载中...' })

      try {
        const [productRes, stockRes] = await Promise.all([
          getProduct(this.productId),
          getProductStockList(this.productId)
        ])

        this.formData = productRes.data || productRes || {}
        this.stockList = stockRes.data || stockRes || []

        this.stockInput = this.stockList.reduce((sum, item) => sum + (item.stockQty || 0), 0).toString()

        this.allocatedProjects = this.stockList
          .filter(s => s.projectId && s.projectId !== 0)
          .map(s => ({
            stockId: s.id,
            projectId: s.projectId,
            projectName: s.projectName || `项目${s.projectId}`,
            stockQty: Number(s.stockQty) || 0
          }))

        this.selectedProjects = this.allocatedProjects.map(p => p.projectId)

        this.calculateStats()

      } catch (error) {
        console.error('加载失败:', error)
        uni.showToast({ title: '加载失败', icon: 'none' })
      } finally {
        this.loading = false
        uni.hideLoading()
      }
    },
    calculateStats() {
      this.totalStock = parseFloat(this.stockInput) || 0
      this.allocatedStock = this.allocatedProjects.reduce((sum, proj) => sum + (parseFloat(proj.stockQty) || 0), 0)
      this.unallocatedStock = Math.max(0, this.totalStock - this.allocatedStock)
    },
    onStockInput(e) {
      this.stockInput = e.detail.value || '0'
      this.calculateStats()
    },
    toggleAllocation() {
      this.showAllocation = !this.showAllocation
    },
    onAllocationChange(index) {
      this.calculateStats()
    },
    async showProjectPicker() {
      try {
        const res = await getProjectSimpleList()
        const allProjects = res.data || res || []
        this.projectOptions = allProjects.filter(p => !this.selectedProjects.includes(p.id))
        if (this.projectOptions.length === 0) {
          uni.showToast({ title: '暂无可添加的项目', icon: 'none' })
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
      const newIndex = this.allocatedProjects.length
      this.selectedProjects.push(project.id)
      this.allocatedProjects.push({
        projectId: project.id,
        projectName: project.name,
        stockQty: ''
      })
      this.showProjectModal = false
      this.calculateStats()
      this.editingIndex = newIndex
    },
    removeProject(index) {
      if (this.editingIndex === index) {
        uni.showToast({ title: '请先取消编辑', icon: 'none' })
        return
      }
      const project = this.allocatedProjects[index]
      this.selectedProjects = this.selectedProjects.filter(id => id !== project.projectId)
      this.allocatedProjects.splice(index, 1)
      this.calculateStats()
    },
    confirmDeleteProject(index) {
      const proj = this.allocatedProjects[index]
      const stockQty = parseFloat(proj.stockQty) || 0
      const content = `确定要删除 "${proj.projectName}" 的库存明细吗？\n删除后 ${stockQty.toFixed(3)} 个将自动加回未分配库存（逻辑删除）`
      uni.showModal({
        title: '删除确认',
        content: content,
        confirmText: '确定',
        cancelText: '取消',
        success: async (res) => {
          if (res.confirm) {
            await this.deleteProject(index)
          }
        }
      })
    },
    async deleteProject(index) {
      const proj = this.allocatedProjects[index]
      if (!proj.stockId) {
        this.selectedProjects = this.selectedProjects.filter(id => id !== proj.projectId)
        this.allocatedProjects.splice(index, 1)
        this.calculateStats()
        return
      }

      uni.showLoading({ title: '删除中...' })
      try {
        await deleteProductStock(proj.stockId)
        await this.loadData()
        uni.showToast({ title: '删除成功', icon: 'success' })
      } catch (error) {
        console.error('删除失败:', error)
        uni.showToast({ title: '删除失败', icon: 'none' })
      } finally {
        uni.hideLoading()
      }
    },
    toggleEdit(index) {
      if (this.editingIndex === index) {
        this.saveProjectEdit(index)
      } else {
        this.editingIndex = index
      }
    },
    cancelEdit(index) {
      const proj = this.allocatedProjects[index]
      if (!proj.stockId) {
        this.selectedProjects = this.selectedProjects.filter(id => id !== proj.projectId)
        this.allocatedProjects.splice(index, 1)
        this.calculateStats()
        return
      }
      const original = this.stockList.find(s => s.id === proj.stockId)
      if (original) {
        proj.stockQty = original.stockQty || 0
      }
      this.editingIndex = null
      this.calculateStats()
    },
    async saveProjectEdit(index) {
      const proj = this.allocatedProjects[index]
      const stockQty = parseFloat(proj.stockQty) || 0
      const originalStock = this.stockList.find(s => s.id === proj.stockId)
      const originalQty = originalStock ? (originalStock.stockQty || 0) : 0

      if (stockQty > this.unallocatedStock + originalQty) {
        uni.showToast({ title: '分配数量不能超过未分配库存', icon: 'none' })
        return
      }

      const oldStockQty = proj.stockQty
      this.editingIndex = null

      uni.showLoading({ title: '保存中...' })
      try {
        await saveProductStock({
          id: proj.stockId,
          productId: this.productId,
          projectId: proj.projectId,
          stockQty: stockQty
        })
        await this.loadData()
        const isNew = !proj.stockId
        if (isNew) {
          uni.showToast({ title: `新增成功，已将 ${stockQty.toFixed(3)} 个分配到【${proj.projectName}】`, icon: 'success' })
        } else {
          uni.showToast({ title: '保存成功', icon: 'success' })
        }
      } catch (error) {
        console.error('保存失败:', error)
        proj.stockQty = oldStockQty
        this.editingIndex = index
        this.calculateStats()
        const errMsg = error?.message || error?.msg || '保存失败'
        uni.showToast({ title: errMsg, icon: 'none' })
      } finally {
        uni.hideLoading()
      }
    },
    async handleSubmit() {
      const totalStock = parseFloat(this.stockInput) || 0
      if (totalStock < 0) {
        uni.showToast({ title: '库存数量不能为负数', icon: 'none' })
        return
      }

      this.submitting = true
      uni.showLoading({ title: '保存中...' })
      try {
        await updateProduct({
          id: this.productId,
          stockQty: totalStock
        })

        for (const proj of this.allocatedProjects) {
          const allocatedQty = parseFloat(proj.stockQty) || 0
          await saveProductStock({
            id: proj.stockId,
            productId: this.productId,
            projectId: proj.projectId,
            stockQty: allocatedQty
          })
        }

        uni.showToast({ title: '保存成功', icon: 'success' })
        setTimeout(() => uni.navigateBack(), 1500)
      } catch (error) {
        console.error('保存失败:', error)
        uni.showToast({ title: '保存失败', icon: 'none' })
      } finally {
        this.submitting = false
        uni.hideLoading()
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.page-container {
  height: 100vh;
  background-color: #f1f5f9;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.icon-xs { width: 28rpx; height: 28rpx; }
.icon-sm { width: 36rpx; height: 36rpx; }
.icon-md { width: 56rpx; height: 56rpx; }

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
  overflow: hidden;
  box-sizing: border-box;
}

.content-area {
  padding: 24rpx 28rpx 0;
}

.product-info-card {
  background: #ffffff;
  border-radius: 24rpx;
  padding: 28rpx;
  box-shadow: 0 2rpx 16rpx rgba(0, 0, 0, 0.04);
  margin-bottom: 24rpx;
}

.product-header {
  display: flex;
  align-items: center;
  gap: 20rpx;
  margin-bottom: 24rpx;
}

.product-icon-box {
  width: 76rpx;
  height: 76rpx;
  border-radius: 22rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  background: linear-gradient(135deg, #dbeafe, #bfdbfe);
  color: #3b82f6;
}

.product-icon-text {
  font-size: 32rpx;
  font-weight: 700;
}

.product-basic {
  display: flex;
  flex-direction: column;
  gap: 6rpx;
  min-width: 0;
}

.product-name {
  font-size: 30rpx;
  font-weight: 700;
  color: #0f172a;
}

.product-spec {
  font-size: 24rpx;
  color: #94a3b8;
}

.product-stats {
  display: flex;
  align-items: center;
  background-color: #f8fafc;
  border-radius: 16rpx;
  padding: 20rpx 0;
}

.stat-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6rpx;
}

.stat-value {
  font-size: 32rpx;
  font-weight: 800;
  color: #0f172a;
}

.stat-value.allocated { color: #2563eb; }
.stat-value.unallocated { color: #f59e0b; }

.stat-label {
  font-size: 22rpx;
  color: #94a3b8;
  font-weight: 600;
}

.stat-divider {
  width: 1rpx;
  height: 48rpx;
  background-color: #e2e8f0;
}

.form-card {
  background: #ffffff;
  border-radius: 24rpx;
  padding: 28rpx;
  box-shadow: 0 2rpx 16rpx rgba(0, 0, 0, 0.04);
  margin-bottom: 24rpx;
}

.form-section {
  margin-bottom: 0;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16rpx;
}

.section-title {
  font-size: 30rpx;
  font-weight: 700;
  color: #0f172a;
}

.section-count {
  font-size: 24rpx;
  color: #94a3b8;
}

.section-indicator {
  width: 6rpx;
  height: 32rpx;
  border-radius: 3rpx;
  margin-right: 14rpx;
}

.indicator-emerald { background: linear-gradient(180deg, #059669, #34d399); }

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
  font-size: 32rpx;
  color: #1e293b;
  transition: transform 0.2s;
  line-height: 1;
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
  padding: 0 16rpx;
  height: 48rpx;
  background-color: #fee2e2;
  border-radius: 8rpx;
  display: flex;
  justify-content: center;
  align-items: center;
}

.delete-btn {
  font-size: 24rpx;
  color: #ef4444;
  font-weight: 600;
}

.stock-display {
  font-size: 28rpx;
  color: #2563eb;
  font-weight: 600;
  text-align: center;
  line-height: 64rpx;
}

.project-action {
  padding: 0 16rpx;
  height: 48rpx;
  background-color: #dbeafe;
  border-radius: 8rpx;
  display: flex;
  justify-content: center;
  align-items: center;
}

.edit-btn {
  font-size: 24rpx;
  color: #2563eb;
  font-weight: 600;
}

.save-btn {
  font-size: 22rpx;
  color: #2563eb;
  font-weight: 700;
}

.project-cancel {
  width: 56rpx;
  height: 56rpx;
  background-color: #f1f5f9;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
}

.cancel-btn {
  font-size: 20rpx;
  color: #64748b;
  font-weight: 600;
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

.stock-list {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.stock-card {
  background: #ffffff;
  border-radius: 16rpx;
  padding: 24rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.04);
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.stock-project {
  display: flex;
  flex-direction: column;
  gap: 4rpx;
}

.project-name {
  font-size: 28rpx;
  font-weight: 600;
  color: #0f172a;
}

.project-code {
  font-size: 22rpx;
  color: #94a3b8;
}

.stock-qty {
  display: flex;
  align-items: baseline;
}

.qty-value {
  font-size: 32rpx;
  font-weight: 800;
  color: #059669;
}

.qty-unit {
  font-size: 22rpx;
  color: #64748b;
  margin-left: 8rpx;
}

.empty-state {
  text-align: center;
  padding: 60rpx 0;
  color: #94a3b8;
  font-size: 28rpx;
}

.bottom-spacer {
  height: 40rpx;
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

.add-project-dialog {
  width: 600rpx;
  border-radius: 24rpx;
  background-color: #ffffff;
}

.dialog-content {
  padding: 30rpx;
}

.dialog-info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20rpx 0;
  border-bottom: 1rpx solid #f1f5f9;
}

.dialog-label {
  font-size: 28rpx;
  color: #64748b;
}

.dialog-value {
  font-size: 28rpx;
  color: #1e293b;
  font-weight: 500;
}

.text-primary {
  color: #2563eb;
}

.text-success {
  color: #16a34a;
}

.text-danger {
  color: #ef4444;
}

.dialog-form-item {
  padding: 30rpx 0;
}

.dialog-input {
  margin-top: 16rpx;
  height: 80rpx;
  background-color: #f8fafc;
  border: 1rpx solid #e2e8f0;
  border-radius: 12rpx;
  padding: 0 24rpx;
  font-size: 28rpx;
  width: 100%;
  box-sizing: border-box;
}

.dialog-hint {
  padding: 16rpx 0;
  font-size: 24rpx;
}

.dialog-footer {
  display: flex;
  border-top: 1rpx solid #f1f5f9;
}

.dialog-btn {
  flex: 1;
  height: 100rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 30rpx;
  font-weight: 500;
}

.dialog-btn.cancel-btn {
  color: #64748b;
  border-right: 1rpx solid #f1f5f9;
}

.dialog-btn.confirm-btn {
  color: #2563eb;
}
</style>