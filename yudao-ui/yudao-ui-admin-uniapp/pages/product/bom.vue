<template>
  <view class="page-container">
    <view class="nav-header">
      <view class="status-bar"></view>
      <view class="nav-bar">
        <view class="nav-arrow" hover-class="nav-arrow-hover" @click="goBack">
          <uni-icons type="left" size="20" color="#ffffff"></uni-icons>
        </view>
        <text class="nav-title">材料维护</text>
        <view class="nav-placeholder"></view>
      </view>
      <view class="header-wave">
        <view class="wave-fill"></view>
      </view>
    </view>

    <scroll-view class="scroll-body" scroll-y>
      <view class="content-area">
        <view class="product-info">
          <text class="product-label">产品：</text>
          <text class="product-name">{{ productName }}</text>
        </view>

        <view class="bom-list">
          <view class="bom-card" v-for="(item, index) in bomList" :key="index">
            <view class="card-top">
              <view class="card-top-left">
                <view class="material-icon-box" @click="openMaterialPicker(index)">
                  <text class="material-icon-text">材</text>
                </view>
                <view class="material-info">
                  <text class="material-name" @click="openMaterialPicker(index)">{{ getSelectedMaterialName(index) || '请选择材料' }}</text>
                  <view class="specs-row" v-if="getMaterialSpecs(item.materialId)">
                    <text class="specs-text">{{ getMaterialSpecs(item.materialId) }}</text>
                  </view>
                </view>
              </view>
              <view class="delete-btn" @click="handleRemoveItem(index)">
                <uni-icons type="trash" size="20" color="#ef4444"></uni-icons>
              </view>
            </view>

            <view class="card-form">
              <view class="form-row">
                <text class="form-label">单品用量</text>
                <view class="form-input-wrap">
                  <input
                    class="form-input"
                    type="digit"
                    v-model="item.unitQty"
                    placeholder="请输入用量"
                    placeholder-class="input-placeholder"
                  />
                  <text class="input-unit">{{ item.unitName || '单位' }}</text>
                </view>
              </view>

              <view class="form-row">
                <text class="form-label">备注</text>
                <input
                  class="form-input"
                  v-model="item.remark"
                  placeholder="选填"
                  placeholder-class="input-placeholder"
                />
              </view>
            </view>
          </view>
        </view>

        <view class="empty-state" v-if="bomList.length === 0 && !loading">
          <text class="empty-text">暂无材料，请添加</text>
        </view>

        <view class="add-btn-wrap">
          <view class="add-btn" @click="handleAddItem">
            <uni-icons type="plus" size="18" color="#3b82f6"></uni-icons>
            <text class="add-btn-text">添加材料</text>
          </view>
        </view>

        <view class="bottom-spacer"></view>
      </view>
    </scroll-view>

    <view class="footer-bar">
      <view class="footer-btn cancel-btn" @click="goBack">
        <text>取 消</text>
      </view>
      <view class="footer-btn submit-btn" @click="handleSubmit" :class="{ 'btn-disabled': submitting }">
        <text>保 存</text>
      </view>
    </view>

    <view class="modal-mask" v-if="showPicker" @click="showPicker = false"></view>
    <view class="picker-modal" v-if="showPicker">
      <view class="modal-header">
        <text class="modal-title">选择材料</text>
        <view class="modal-close" @click="showPicker = false">
          <svg class="icon-sm" fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
            <path d="M6 18L18 6M6 6l12 12" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
          </svg>
        </view>
      </view>

      <view class="modal-search-wrap">
        <view class="search-box">
          <svg class="icon-xs" fill="none" stroke="#94a3b8" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
            <path d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
          </svg>
          <input class="modal-search-input" v-model="searchKeyword" placeholder="输入材料名称搜索" />
        </view>
      </view>

      <scroll-view class="modal-content" scroll-y>
        <view
          v-for="mat in filteredMaterials"
          :key="mat.id"
          class="material-option"
          @click="selectMaterial(mat)"
        >
          <view class="option-info">
            <view class="option-top">
              <text class="option-name">{{ mat.name }}</text>
              <view class="type-tag" :class="mat.materialType === 1 ? 'tag-primary' : 'tag-muted'">
                <text class="type-tag-text">{{ mat.materialType === 1 ? '主材' : '辅材' }}</text>
              </view>
            </view>
            <view class="option-specs" v-if="getSpecList(mat).length > 0">
              <text class="option-spec" v-for="(spec, specIndex) in getSpecList(mat)" :key="specIndex">{{ spec }}</text>
            </view>
          </view>
          <view class="option-side">
            <text class="option-unit">{{ mat.unitName || '单位' }}</text>
            <svg class="icon-arrow" fill="none" stroke="#cbd5e1" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
              <path d="M9 5l7 7-7 7" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
            </svg>
          </view>
        </view>

        <view v-if="filteredMaterials.length === 0" class="no-result">未找到相关材料</view>
      </scroll-view>
    </view>
  </view>
</template>

<script>
import { getProductBomList, saveProductBom } from '@/api/wms/product'
import { getMaterialSimpleList } from '@/api/wms/material'
import { PERM } from '@/utils/perm.js'

export default {
  data() {
    return {
      PERM,
      productId: null,
      productName: '',
      loading: false,
      submitting: false,
      bomList: [],
      materialOptions: [],
      materialPickerIndex: {},
      showPicker: false,
      searchKeyword: '',
      editIndex: -1
    }
  },
  computed: {
    filteredMaterials() {
      if (!this.searchKeyword) return this.materialOptions
      const kw = this.searchKeyword.toLowerCase()
      return this.materialOptions.filter(m =>
        (m.name && m.name.toLowerCase().includes(kw)) ||
        (m.spec1 && m.spec1.toLowerCase().includes(kw)) ||
        (m.spec2 && m.spec2.toLowerCase().includes(kw)) ||
        (m.spec3 && m.spec3.toLowerCase().includes(kw))
      )
    }
  },
  onLoad(options) {
    if (options.productId) {
      this.productId = Number(options.productId)
    }
    if (options.productName) {
      this.productName = decodeURIComponent(options.productName)
    }
    this.loadData()
  },
  methods: {
    goBack() {
      uni.navigateBack()
    },

    async loadData() {
      this.loading = true
      uni.showLoading({ title: '加载中...' })
      try {
        const [materialRes, bomRes] = await Promise.all([
          getMaterialSimpleList(),
          this.productId ? getProductBomList(this.productId) : Promise.resolve({ data: [] })
        ])

        this.materialOptions = materialRes.data || []

        const bomData = bomRes.data || []
        this.bomList = bomData.map(item => {
          const material = this.materialOptions.find(m => m.id === item.materialId)
          const idx = this.materialOptions.findIndex(m => m.id === item.materialId)
          this.$set(this.materialPickerIndex, this.bomList.length, idx >= 0 ? idx : 0)
          return {
            id: item.id,
            materialId: item.materialId,
            materialName: item.materialName,
            unitId: item.unitId,
            unitName: item.unitName || (material ? material.unitName : ''),
            unitQty: item.unitQty,
            remark: item.remark || ''
          }
        })
      } catch (error) {
        console.error('加载数据失败:', error)
        uni.showToast({ title: '加载失败', icon: 'none' })
      } finally {
        this.loading = false
        uni.hideLoading()
      }
    },

    getSelectedMaterialName(index) {
      const item = this.bomList[index]
      if (!item || !item.materialId) return ''
      const material = this.materialOptions.find(m => m.id === item.materialId)
      return material ? material.name : ''
    },

    getMaterialSpecs(materialId) {
      if (!materialId) return ''
      const material = this.materialOptions.find(m => m.id === materialId)
      if (!material) return ''
      const specs = []
      if (material.spec1) specs.push(material.spec1)
      if (material.spec2) specs.push(material.spec2)
      if (material.spec3) specs.push(material.spec3)
      return specs.length > 0 ? specs.join(' * ') : ''
    },

    openMaterialPicker(index) {
      this.editIndex = index
      this.searchKeyword = ''
      this.showPicker = true
    },

    selectMaterial(mat) {
      const item = this.bomList[this.editIndex]
      if (item) {
        item.materialId = mat.id
        item.materialName = mat.name
        item.unitId = mat.unitId
        item.unitName = mat.unitName
      }
      this.showPicker = false
    },

    getSpecList(mat) {
      const specs = []
      if (mat.spec1) specs.push(mat.spec1)
      if (mat.spec2) specs.push(mat.spec2)
      if (mat.spec3) specs.push(mat.spec3)
      return specs
    },

    handleAddItem() {
      this.bomList.push({
        id: null,
        materialId: null,
        materialName: '',
        unitId: null,
        unitName: '',
        unitQty: 1,
        remark: ''
      })
      const index = this.bomList.length - 1
      this.$set(this.materialPickerIndex, index, 0)
    },

    handleMaterialChange(e, index) {
      const idx = Number(e.detail.value)
      const material = this.materialOptions[idx]
      if (material) {
        this.$set(this.materialPickerIndex, index, idx)
        this.bomList[index].materialId = material.id
        this.bomList[index].materialName = material.name
        this.bomList[index].unitId = material.unitId
        this.bomList[index].unitName = material.unitName
      }
    },

    handleRemoveItem(index) {
      uni.showModal({
        title: '确认删除',
        content: '确定要删除该材料吗？',
        success: (res) => {
          if (res.confirm) {
            this.bomList.splice(index, 1)
          }
        }
      })
    },

    async handleSubmit() {
      if (!this.productId) {
        uni.showToast({ title: '产品信息缺失', icon: 'none' })
        return
      }

      if (this.bomList.length === 0) {
        uni.showToast({ title: '请至少添加一种材料', icon: 'none' })
        return
      }

      for (let i = 0; i < this.bomList.length; i++) {
        const item = this.bomList[i]
        if (!item.materialId) {
          uni.showToast({ title: `第${i + 1}行未选择材料`, icon: 'none' })
          return
        }
        if (!item.unitQty || Number(item.unitQty) <= 0) {
          uni.showToast({ title: `第${i + 1}行用量必须大于0`, icon: 'none' })
          return
        }
      }

      this.submitting = true
      uni.showLoading({ title: '保存中...' })
      try {
        await saveProductBom({
          productId: this.productId,
          items: this.bomList.map(item => ({
            id: item.id,
            materialId: item.materialId,
            unitId: item.unitId,
            unitQty: Number(item.unitQty),
            remark: item.remark
          }))
        })
        uni.showToast({ title: '保存成功', icon: 'success' })
        this.submitting = false
        uni.hideLoading()
      } catch (error) {
        console.error('保存失败:', error)
        const errorMsg = error && error.msg ? error.msg : '保存失败'
        uni.showToast({ title: errorMsg, icon: 'none' })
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
  min-height: 100vh;
  background-color: #f1f5f9;
  display: flex;
  flex-direction: column;
}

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
  padding: 24rpx 28rpx 120rpx;
}

.product-info {
  background: #ffffff;
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 20rpx;
  display: flex;
  align-items: center;
}

.product-label {
  font-size: 28rpx;
  color: #64748b;
}

.product-name {
  font-size: 28rpx;
  font-weight: 700;
  color: #0f172a;
}

.bom-list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.bom-card {
  background: #ffffff;
  border-radius: 24rpx;
  padding: 28rpx;
  box-shadow: 0 2rpx 16rpx rgba(0, 0, 0, 0.04);
}

.card-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 24rpx;
}

.card-top-left {
  display: flex;
  align-items: center;
  gap: 20rpx;
  flex: 1;
  min-width: 0;
}

.material-icon-box {
  width: 76rpx;
  height: 76rpx;
  border-radius: 22rpx;
  background: linear-gradient(135deg, #dbeafe, #bfdbfe);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.material-icon-text {
  font-size: 32rpx;
  font-weight: 700;
  color: #3b82f6;
}

.material-info {
  display: flex;
  flex-direction: column;
  gap: 6rpx;
  min-width: 0;
}

.material-name {
  font-size: 30rpx;
  font-weight: 700;
  color: #0f172a;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.specs-row {
  display: flex;
  align-items: center;
}

.specs-text {
  font-size: 24rpx;
  color: #94a3b8;
}

.delete-btn {
  width: 56rpx;
  height: 56rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.card-form {
  padding: 20rpx 24rpx;
  background: #f8fafc;
  border-radius: 16rpx;
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.form-row {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.form-label {
  font-size: 28rpx;
  color: #64748b;
  width: 120rpx;
  flex-shrink: 0;
}

.form-input-wrap {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.form-input {
  flex: 1;
  height: 72rpx;
  padding: 0 20rpx;
  background: #f8fafc;
  border-radius: 12rpx;
  font-size: 28rpx;
  color: #0f172a;
}

.input-placeholder {
  color: #94a3b8;
}

.input-unit {
  font-size: 26rpx;
  color: #64748b;
}

.empty-state {
  padding: 60rpx 0;
  display: flex;
  justify-content: center;
}

.empty-text {
  font-size: 28rpx;
  color: #94a3b8;
}

.add-btn-wrap {
  margin-top: 20rpx;
}

.add-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  height: 88rpx;
  background: #ffffff;
  border: 2rpx dashed #3b82f6;
  border-radius: 16rpx;
}

.add-btn-text {
  font-size: 28rpx;
  font-weight: 600;
  color: #3b82f6;
}

.bottom-spacer {
  height: 48rpx;
}

.footer-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 120rpx;
  padding: 0 28rpx 40rpx;
  display: flex;
  gap: 24rpx;
  background: #ffffff;
  box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.05);
}

.footer-btn {
  flex: 1;
  height: 88rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 16rpx;
  font-size: 32rpx;
  font-weight: 600;
}

.cancel-btn {
  background: #f1f5f9;
  color: #64748b;
}

.submit-btn {
  background: linear-gradient(135deg, #3b82f6, #2563eb);
  color: #ffffff;
}

.btn-disabled {
  opacity: 0.6;
}

.icon-xs { width: 28rpx; height: 28rpx; }
.icon-sm { width: 36rpx; height: 36rpx; }

.modal-mask {
  position: fixed;
  inset: 0;
  background-color: rgba(0, 0, 0, 0.5);
  z-index: 100;
}

.picker-modal {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  height: 78vh;
  background-color: #ffffff;
  border-radius: 32rpx 32rpx 0 0;
  z-index: 101;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  padding-bottom: var(--safe-area-inset-bottom);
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
  color: #64748b;
}

.modal-search-wrap {
  padding: 20rpx 28rpx 0;
}

.search-box {
  display: flex;
  align-items: center;
  gap: 12rpx;
  height: 80rpx;
  background-color: #f8fafc;
  border: 1rpx solid #e2e8f0;
  border-radius: 16rpx;
  padding: 0 24rpx;
}

.modal-search-input {
  flex: 1;
  font-size: 28rpx;
  color: #1e293b;
}

.modal-content {
  flex: 1;
  height: 0;
  min-height: 0;
  padding: 16rpx 28rpx;
  padding-bottom: calc(28rpx + env(safe-area-inset-bottom));
}

.material-option {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx;
  border-bottom: 1rpx solid #f1f5f9;
}

.material-option:last-child {
  border-bottom: none;
}

.option-info {
  flex: 1;
  min-width: 0;
}

.option-top {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-bottom: 8rpx;
}

.option-name {
  font-size: 28rpx;
  font-weight: 600;
  color: #0f172a;
}

.type-tag {
  padding: 2rpx 12rpx;
  border-radius: 8rpx;
  font-size: 20rpx;
}

.tag-primary {
  background-color: #dbeafe;
  color: #2563eb;
}

.tag-muted {
  background-color: #f1f5f9;
  color: #64748b;
}

.type-tag-text {
  font-size: 20rpx;
}

.option-specs {
  display: flex;
  flex-wrap: wrap;
  gap: 8rpx;
}

.option-spec {
  font-size: 22rpx;
  color: #94a3b8;
  background-color: #f8fafc;
  padding: 2rpx 12rpx;
  border-radius: 8rpx;
}

.option-side {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.option-unit {
  font-size: 24rpx;
  color: #64748b;
}

.icon-arrow {
  width: 32rpx;
  height: 32rpx;
}

.no-result {
  padding: 60rpx 0;
  text-align: center;
  font-size: 28rpx;
  color: #94a3b8;
}
</style>
