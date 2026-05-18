<template>
  <view class="page-container">
    <view class="nav-header">
      <view class="status-bar"></view>
      <view class="nav-bar">
        <view class="nav-arrow" hover-class="nav-arrow-hover" @click="handleBack">
          <text class="arrow-text">‹</text>
        </view>
        <text class="nav-title">{{ isEdit ? '编辑入库单' : '新增入库单' }}</text>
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
              <text class="form-label">入库日期 <text class="required">*</text></text>
              <picker mode="date" :value="formData.inDate" @change="onDateChange">
                <view class="picker-value">
                  <text class="picker-text" :class="{ 'picker-placeholder-text': !formData.inDate }">
                    {{ formData.inDate || '请选择入库日期' }}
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
              <text class="section-title">材料列表</text>
              <view class="item-count-badge">
                <text>已添加 {{ formData.items.length }} 项</text>
              </view>
            </view>

            <view v-if="formData.items.length > 0" class="material-list">
              <view v-for="(item, index) in formData.items" :key="index" class="material-item">
                <view class="material-summary" @click="changeMaterial(index)">
                  <view class="material-info">
                    <view class="name-row">
                      <text class="material-name">{{ item.materialName || `材料 ${index + 1}` }}</text>
                      <view class="type-tag" :class="item.materialType === 1 ? 'tag-primary' : 'tag-muted'">
                        <text class="type-tag-text">{{ item.materialType === 1 ? '主材' : '辅材' }}</text>
                      </view>
                    </view>

                    <view class="spec-tags" v-if="getSpecList(item).length > 0">
                      <text class="spec-tag" v-for="(spec, specIndex) in getSpecList(item)" :key="specIndex">{{ spec }}</text>
                    </view>

                    <view class="material-qty">
                      <text class="qty-label">数量:</text>
                      <text class="qty-value">{{ item.inQty || 0 }}</text>
                      <text class="qty-unit">{{ item.materialUnitName || '单位' }}</text>
                    </view>
                  </view>

                  <view class="material-action">
                    <view class="delete-btn" @click.stop="removeItem(index)">
                      <svg class="icon-xs" fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                        <path d="M6 18L18 6M6 6l12 12" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
                      </svg>
                    </view>
                    <svg class="icon-arrow" fill="none" stroke="#94a3b8" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                      <path d="M9 5l7 7-7 7" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
                    </svg>
                  </view>
                </view>

                <view class="material-editor">
                  <view class="editor-row">
                    <text class="edit-label">入库数量</text>
                    <view class="qty-stepper">
                      <view class="step-btn" @click="adjustQty(index, -1)">-</view>
                      <input class="qty-input" type="digit" v-model="item.inQty" @blur="validateQty(index)" />
                      <view class="step-btn" @click="adjustQty(index, 1)">+</view>
                    </view>
                    <text class="unit-text">{{ item.materialUnitName || '单位' }}</text>
                  </view>

                  <view class="editor-row editor-row-vertical">
                    <text class="edit-label">备注</text>
                    <input class="remark-input" v-model="item.remark" placeholder="明细备注（选填）" />
                  </view>
                </view>
              </view>
            </view>

            <view v-else class="empty-items-card" @click="openMaterialPicker">
              <svg class="empty-icon" fill="none" stroke="#cbd5e1" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                <path d="M12 4v16m8-8H4" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
              </svg>
              <text class="empty-items-text">点击添加材料开始录入</text>
            </view>

            <view class="add-material-btn" @click="openMaterialPicker">
              <svg class="icon-xs" fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                <path d="M12 4v16m8-8H4" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
              </svg>
              <text>添加材料</text>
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
                auto-height
              ></textarea>
            </view>
          </view>
        </view>

        <view class="tips-card">
          <view class="tips-icon-box">
            <text class="tips-icon-text">ℹ️</text>
          </view>
          <text class="tips-text">请核对材料与数量信息，确认后再提交入库。</text>
        </view>

        <view class="bottom-spacer"></view>
      </view>
    </scroll-view>

    <view class="footer-bar">
      <view class="action-btn-group">
        <view class="btn-save" hover-class="btn-save-hover" @click="handleSave(false)">
          <text class="btn-save-text">保存草稿</text>
        </view>
        <view class="btn-confirm" hover-class="btn-confirm-hover" @click="handleSave(true)">
          <svg class="icon-sm" fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
            <path d="M5 13l4 4L19 7" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
          </svg>
          <text class="btn-confirm-text">确认入库</text>
        </view>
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
import { getMaterialIn, createMaterialIn, updateMaterialIn, confirmMaterialIn } from '@/api/wms/materialIn'
import { getMaterialSimpleList } from '@/api/wms/material'
import { parseTime } from '@/utils/ruoyi'

export default {
  data() {
    return {
      id: null,
      isEdit: false,
      formData: {
        inDate: null,
        remark: '',
        items: []
      },
      materialOptions: [],
      searchKeyword: '',
      showPicker: false,
      pickerMode: 'add',
      editIndex: -1,
      submitting: false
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
    this.formData.inDate = parseTime(new Date(), '{y}-{m}-{d}')

    if (options.id) {
      this.id = options.id
      this.isEdit = true
      this.fetchDetail()
    }
    this.fetchMaterials()
  },
  methods: {
    handleBack() {
      if (this.formData.items.length > 0 || this.formData.remark) {
        uni.showModal({
          title: '退出编辑',
          content: '当前内容尚未保存，确认退出吗？',
          success: (res) => {
            if (res.confirm) uni.navigateBack()
          }
        })
      } else {
        uni.navigateBack()
      }
    },

    async fetchDetail() {
      try {
        const res = await getMaterialIn(this.id)
        const data = res.data || res
        this.formData = {
          inDate: parseTime(data.inDate, '{y}-{m}-{d}'),
          remark: data.remark || '',
          items: (data.items || []).map(item => ({
            ...item,
            inQty: item.inQty != null ? item.inQty.toString() : '1'
          }))
        }
      } catch (e) {
        uni.showToast({ title: '加载失败', icon: 'none' })
      }
    },

    async fetchMaterials() {
      try {
        const res = await getMaterialSimpleList()
        this.materialOptions = res.data || []
      } catch (e) {
        console.error(e)
      }
    },

    onDateChange(e) {
      this.formData.inDate = e.detail.value
    },

    getSpecList(item) {
      return [
        item.spec1 || item.materialSpec1,
        item.spec2 || item.materialSpec2,
        item.spec3 || item.materialSpec3
      ].filter(Boolean)
    },

    getSpecText(item) {
      const specs = this.getSpecList(item)
      return specs.length > 0 ? specs.join(' / ') : '无规格'
    },

    openMaterialPicker() {
      this.pickerMode = 'add'
      this.editIndex = -1
      this.searchKeyword = ''
      this.showPicker = true
    },

    changeMaterial(index) {
      this.pickerMode = 'change'
      this.editIndex = index
      this.searchKeyword = ''
      this.showPicker = true
    },

    selectMaterial(mat) {
      if (this.pickerMode === 'add') {
        const exists = this.formData.items.some(item => item.materialId === mat.id)
        if (exists) {
          uni.showToast({ title: '该材料已在列表中', icon: 'none' })
          return
        }
        this.formData.items.push({
          materialId: mat.id,
          materialName: mat.name,
          materialType: mat.materialType,
          materialSpec1: mat.spec1,
          materialSpec2: mat.spec2,
          materialSpec3: mat.spec3,
          materialUnitName: mat.unitName,
          inQty: '1',
          remark: ''
        })
      } else {
        const item = this.formData.items[this.editIndex]
        item.materialId = mat.id
        item.materialName = mat.name
        item.materialType = mat.materialType
        item.materialSpec1 = mat.spec1
        item.materialSpec2 = mat.spec2
        item.materialSpec3 = mat.spec3
        item.materialUnitName = mat.unitName
      }
      this.showPicker = false
    },

    removeItem(index) {
      this.formData.items.splice(index, 1)
    },

    adjustQty(index, delta) {
      const item = this.formData.items[index]
      let qty = parseFloat(item.inQty) || 0
      qty = Math.max(0, qty + delta)
      item.inQty = qty.toString()
    },

    validateQty(index) {
      const item = this.formData.items[index]
      const qty = parseFloat(item.inQty)
      if (Number.isNaN(qty) || qty < 0) {
        item.inQty = '0'
      } else {
        item.inQty = qty.toString()
      }
    },

    async handleSave(isConfirm) {
      if (this.submitting) return

      if (!this.formData.inDate) {
        uni.showToast({ title: '请选择入库日期', icon: 'none' })
        return
      }
      if (this.formData.items.length === 0) {
        uni.showToast({ title: '请至少添加一种材料', icon: 'none' })
        return
      }
      for (const item of this.formData.items) {
        if (parseFloat(item.inQty) <= 0) {
          uni.showToast({ title: `材料[${item.materialName}]的数量必须大于0`, icon: 'none' })
          return
        }
      }

      this.submitting = true
      uni.showLoading({ title: '正在提交...', mask: true })

      try {
        const timestamp = new Date(this.formData.inDate.replace(/-/g, '/') + ' 00:00:00').getTime()
        const submitData = {
          ...this.formData,
          inDate: timestamp,
          items: this.formData.items.map(it => ({
            id: it.id,
            materialId: it.materialId,
            inQty: parseFloat(it.inQty),
            remark: it.remark
          }))
        }

        let resId = this.id
        if (this.isEdit) {
          submitData.id = this.id
          await updateMaterialIn(submitData)
        } else {
          const res = await createMaterialIn(submitData)
          resId = res.data || res
        }

        if (isConfirm) {
          await confirmMaterialIn(resId)
          uni.hideLoading()
          uni.showToast({ title: '入库成功', icon: 'success' })
        } else {
          uni.hideLoading()
          uni.showToast({ title: '保存成功', icon: 'success' })
        }

        uni.setStorageSync('refreshMaterialInList', true)
        setTimeout(() => {
          uni.navigateBack()
        }, 1500)
      } catch (e) {
        uni.hideLoading()
        console.error('提交失败:', e)
        uni.showToast({ title: e?.msg || '提交失败', icon: 'none' })
      } finally {
        this.submitting = false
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

.material-list {
  margin-bottom: 20rpx;
}

.material-item {
  background-color: #f8fafc;
  border: 1rpx solid #e2e8f0;
  border-radius: 16rpx;
  padding: 20rpx;
  margin-bottom: 16rpx;
}

.material-summary {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
}

.material-info {
  flex: 1;
  min-width: 0;
}

.name-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-bottom: 10rpx;
}

.material-name {
  font-size: 28rpx;
  font-weight: 600;
  color: #1e293b;
  max-width: 360rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.type-tag {
  padding: 4rpx 12rpx;
  border-radius: 999rpx;
}

.tag-primary {
  background-color: #dbeafe;
}

.tag-muted {
  background-color: #f1f5f9;
}

.type-tag-text {
  font-size: 20rpx;
  font-weight: 700;
}

.tag-primary .type-tag-text {
  color: #2563eb;
}

.tag-muted .type-tag-text {
  color: #64748b;
}

.spec-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8rpx;
  margin-bottom: 10rpx;
}

.spec-tag {
  padding: 4rpx 12rpx;
  background-color: #e2e8f0;
  border-radius: 8rpx;
  font-size: 22rpx;
  color: #64748b;
}

.material-qty {
  display: flex;
  align-items: center;
  gap: 8rpx;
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

.qty-unit {
  font-size: 24rpx;
  color: #94a3b8;
}

.material-action {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-left: 20rpx;
}

.delete-btn {
  width: 48rpx;
  height: 48rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #fee2e2;
  border-radius: 50%;
  color: #ef4444;
  flex-shrink: 0;
}

.icon-arrow {
  width: 32rpx;
  height: 32rpx;
  flex-shrink: 0;
}

.material-editor {
  margin-top: 20rpx;
  padding-top: 20rpx;
  border-top: 1rpx solid #e2e8f0;
}

.editor-row {
  display: flex;
  align-items: center;
  gap: 20rpx;
  margin-bottom: 20rpx;
}

.editor-row:last-child {
  margin-bottom: 0;
}

.editor-row-vertical {
  align-items: flex-start;
  flex-direction: column;
  gap: 12rpx;
}

.edit-label {
  font-size: 26rpx;
  font-weight: 600;
  color: #64748b;
  min-width: 104rpx;
}

.qty-stepper {
  display: flex;
  align-items: center;
  background-color: #f1f5f9;
  border-radius: 16rpx;
  overflow: hidden;
  border: 1rpx solid #e2e8f0;
}

.step-btn {
  width: 64rpx;
  height: 64rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36rpx;
  color: #475569;
  background-color: #e2e8f0;
}

.qty-input {
  width: 120rpx;
  height: 64rpx;
  text-align: center;
  font-size: 30rpx;
  font-weight: 700;
  color: #1e293b;
  background-color: #ffffff;
}

.unit-text {
  font-size: 24rpx;
  color: #94a3b8;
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

.empty-items-card {
  height: 240rpx;
  background-color: #f8fafc;
  border: 2rpx dashed #e2e8f0;
  border-radius: 16rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 14rpx;
  margin-bottom: 20rpx;
}

.empty-icon {
  width: 56rpx;
  height: 56rpx;
}

.empty-items-text {
  font-size: 26rpx;
  color: #94a3b8;
}

.add-material-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  padding: 20rpx;
  border: 2rpx dashed #e2e8f0;
  border-radius: 16rpx;
  background-color: #f8fafc;
  color: #2563eb;
}

.add-material-btn text {
  font-size: 28rpx;
  font-weight: 600;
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

.tips-icon-text {
  font-size: 28rpx;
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
  color: #ffffff;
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
  color: #1e293b;
  max-width: 320rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.option-specs {
  display: flex;
  flex-wrap: wrap;
  gap: 8rpx;
}

.option-spec {
  padding: 4rpx 12rpx;
  background-color: #f1f5f9;
  border-radius: 8rpx;
  font-size: 22rpx;
  color: #64748b;
}

.option-side {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-left: 16rpx;
}

.option-unit {
  font-size: 24rpx;
  font-weight: 600;
  color: #64748b;
  background-color: #f1f5f9;
  padding: 6rpx 14rpx;
  border-radius: 999rpx;
}

.no-result {
  padding: 100rpx 0;
  text-align: center;
  color: #94a3b8;
  font-size: 28rpx;
}
</style>
