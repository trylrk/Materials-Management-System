<template>
  <view class="page-container">
    <view class="nav-header">
      <view class="status-bar"></view>
      <view class="nav-bar">
        <view class="nav-arrow" hover-class="nav-arrow-hover" @click="handleBack">
          <text class="arrow-text">‹</text>
        </view>
        <text class="nav-title">{{ isEdit ? '编辑出库单' : '新增出库单' }}</text>
        <view class="nav-placeholder"></view>
      </view>
      <view class="header-wave">
        <view class="wave-fill"></view>
      </view>
    </view>

    <scroll-view class="scroll-body" scroll-y>
      <view class="content-area">
        <view class="selector-panel">
          <view class="selector-card" :class="{ active: formData.outMode === 1 }" @click="switchMode(1)">
            <text class="selector-title">单独出库</text>
            <text class="selector-desc">手动添加材料明细</text>
          </view>
          <view class="selector-card" :class="{ active: formData.outMode === 2 }" @click="switchMode(2)">
            <text class="selector-title">按产品领料</text>
            <text class="selector-desc">根据产品 BOM 自动计算</text>
          </view>
        </view>

        <view class="form-card">
          <view class="form-section">
            <view class="section-header">
              <view class="section-indicator indicator-sky"></view>
              <text class="section-title">基本信息</text>
            </view>

            <view class="form-item">
              <text class="form-label">出库日期 <text class="required">*</text></text>
              <picker mode="date" :value="formData.outDate" @change="onDateChange">
                <view class="picker-value">
                  <text class="picker-text" :class="{ 'picker-placeholder-text': !formData.outDate }">
                    {{ formData.outDate || '请选择出库日期' }}
                  </text>
                  <svg class="icon-xs" fill="none" stroke="#94a3b8" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                    <path d="M9 5l7 7-7 7" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
                  </svg>
                </view>
              </picker>
            </view>

            <view class="form-item" v-if="formData.outMode === 2">
              <text class="form-label">产品选择 <text class="required">*</text></text>
              <view class="picker-value" @click="openProductPicker">
                <text class="picker-text" :class="{ 'picker-placeholder-text': !formData.productId }">
                  {{ formData.productName || '点击选择产品' }}
                </text>
                <svg class="icon-xs" fill="none" stroke="#94a3b8" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                  <path d="M9 5l7 7-7 7" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
                </svg>
              </view>
            </view>

            <view class="form-item" v-if="formData.outMode === 2">
              <text class="form-label">产品数量 <text class="required">*</text></text>
              <view class="qty-pill">
                <input class="pill-qty-input" type="digit" v-model="formData.productQty" @blur="onProductQtyChange" />
                <text class="pill-unit-text">{{ formData.productUnitName || '单位' }}</text>
              </view>
            </view>

            <view class="form-item">
              <text class="form-label">所属项目</text>
              <view class="picker-value" @click="openProjectPicker">
                <text class="picker-text" :class="{ 'picker-placeholder-text': !formData.projectId }">
                  {{ formData.projectName || '选择关联项目（选填）' }}
                </text>
                <svg class="icon-xs" fill="none" stroke="#94a3b8" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                  <path d="M9 5l7 7-7 7" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
                </svg>
              </view>
            </view>
          </view>

          <view class="form-section">
            <view class="section-header">
              <view class="section-indicator indicator-violet"></view>
              <text class="section-title">材料明细</text>
              <view class="item-count-badge">
                <text>已添加 {{ formData.items.length }} 项</text>
              </view>
            </view>

            <view class="action-row">
              <view v-if="formData.outMode === 1" class="action-pill" @click="openMaterialPicker">
                <text>添加材料</text>
              </view>
              <view v-if="formData.outMode === 2 && formData.productId" class="action-pill" @click="refreshBOM">
                <text>重新计算 BOM</text>
              </view>
            </view>

            <view v-if="formData.items.length > 0" class="material-list">
              <view v-for="(item, index) in formData.items" :key="index" class="material-item">
                <view class="material-summary">
                  <view class="material-info">
                    <view class="name-row">
                      <text class="material-name">{{ item.materialName || `材料 ${index + 1}` }}</text>
                    </view>

                    <view class="spec-tags" v-if="getSpecList(item).length > 0">
                      <text class="spec-tag" v-for="(spec, specIndex) in getSpecList(item)" :key="specIndex">{{ spec }}</text>
                    </view>

                    <view class="material-qty">
                      <text class="qty-label">数量:</text>
                      <text class="qty-value">{{ item.outQty || 0 }}</text>
                      <text class="qty-unit">{{ item.materialUnitName || '单位' }}</text>
                    </view>
                  </view>

                  <view class="material-action">
                    <view class="delete-btn" @click="removeItem(index)">
                      <svg class="icon-xs" fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                        <path d="M6 18L18 6M6 6l12 12" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
                      </svg>
                    </view>
                  </view>
                </view>

                <view class="material-editor">
                  <view class="editor-row">
                    <text class="edit-label">出库数量</text>
                    <view class="qty-stepper">
                      <view class="step-btn" @click="adjustQty(index, -1)">-</view>
                      <input class="qty-input" type="digit" v-model="item.outQty" @blur="validateQty(index)" />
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

            <view v-else class="empty-items-card" @click="formData.outMode === 1 ? openMaterialPicker() : null">
              <svg class="empty-icon" fill="none" stroke="#cbd5e1" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                <path d="M12 4v16m8-8H4" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
              </svg>
              <text class="empty-items-text">
                {{ formData.outMode === 1 ? '点击添加材料开始录入' : '选择产品后自动加载材料清单' }}
              </text>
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
                placeholder="请输入出库备注信息（选填）"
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
          <text class="tips-text">请核对出库方式、材料与数量信息，确认后再提交出库。</text>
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
          <text class="btn-confirm-text">通过并确认</text>
        </view>
      </view>
    </view>

    <view class="modal-mask" v-if="showPicker" @click="showPicker = false"></view>
    <view class="picker-modal" v-if="showPicker">
      <view class="modal-header">
        <text class="modal-title">{{ pickerTitle }}</text>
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
          <input class="modal-search-input" v-model="searchKeyword" placeholder="输入名称搜索" />
        </view>
      </view>

      <scroll-view class="modal-content" scroll-y>
        <view
          v-for="opt in filteredOptions"
          :key="opt.id"
          class="option-item"
          @click="handleSelect(opt)"
        >
          <view class="option-info">
            <text class="option-name">{{ opt.name }}</text>
            <view class="option-specs" v-if="getOptionSpecs(opt).length > 0">
              <text class="option-spec" v-for="(spec, specIndex) in getOptionSpecs(opt)" :key="specIndex">{{ spec }}</text>
            </view>
            <text v-else class="option-desc">{{ getOptDesc(opt) }}</text>
          </view>
          <view class="option-side">
            <text class="option-unit">{{ opt.unitName || opt.managerName || '' }}</text>
            <svg class="icon-arrow" fill="none" stroke="#cbd5e1" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
              <path d="M9 5l7 7-7 7" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
            </svg>
          </view>
        </view>

        <view v-if="filteredOptions.length === 0" class="no-result">无匹配结果</view>
      </scroll-view>
    </view>
  </view>
</template>

<script>
import { getMaterialOut, createMaterialOut, updateMaterialOut, confirmMaterialOut } from '@/api/wms/materialOut'
import { getMaterialSimpleList } from '@/api/wms/material'
import { getProductSimpleList, getProductBomList, getProjectSimpleList } from '@/api/wms/product'
import { parseTime } from '@/utils/ruoyi'

export default {
  data() {
    return {
      id: null,
      isEdit: false,
      formData: {
        outDate: parseTime(new Date(), '{y}-{m}-{d}'),
        outMode: 1,
        remark: '',
        projectId: null,
        projectName: '',
        productId: null,
        productName: '',
        productQty: '1',
        productUnitName: '',
        items: []
      },
      showPicker: false,
      pickerType: 'material',
      searchKeyword: '',
      materialOptions: [],
      productOptions: [],
      projectOptions: [],
      submitting: false
    }
  },
  computed: {
    filteredOptions() {
      let source = []
      if (this.pickerType === 'material') source = this.materialOptions
      else if (this.pickerType === 'product') source = this.productOptions
      else if (this.pickerType === 'project') source = this.projectOptions

      if (!this.searchKeyword) return source
      const kw = this.searchKeyword.toLowerCase()
      return source.filter(it =>
        (it.name && it.name.toLowerCase().includes(kw)) ||
        (it.spec1 && it.spec1.toLowerCase().includes(kw)) ||
        (it.spec2 && it.spec2.toLowerCase().includes(kw)) ||
        (it.spec3 && it.spec3.toLowerCase().includes(kw)) ||
        (it.code && it.code.toLowerCase().includes(kw))
      )
    },
    pickerTitle() {
      if (this.pickerType === 'material') return '选择材料'
      if (this.pickerType === 'product') return '选择产品'
      return '选择项目'
    }
  },
  onLoad(options) {
    if (options.id) {
      this.id = options.id
      this.isEdit = true
      this.fetchDetail()
    }
    this.prefetchData()
  },
  methods: {
    handleBack() {
      if (this.formData.items.length > 0 || this.formData.remark) {
        uni.showModal({
          title: '提示',
          content: '修改内容尚未保存，确定退出？',
          success: (res) => {
            if (res.confirm) uni.navigateBack()
          }
        })
      } else {
        uni.navigateBack()
      }
    },

    async prefetchData() {
      try {
        const [mRes, pRes, projRes] = await Promise.all([
          getMaterialSimpleList(),
          getProductSimpleList(),
          getProjectSimpleList()
        ])
        this.materialOptions = mRes.data || []
        this.productOptions = pRes.data || []
        this.projectOptions = projRes.data || []
      } catch (e) {
        console.error(e)
      }
    },

    async fetchDetail() {
      try {
        const res = await getMaterialOut(this.id)
        const data = res.data || res
        this.formData = {
          ...data,
          outDate: parseTime(data.outDate, '{y}-{m}-{d}'),
          productQty: data.productQty ? data.productQty.toString() : '1',
          productUnitName: data.productUnitName || '',
          items: (data.items || []).map(it => ({
            ...it,
            outQty: it.outQty != null ? it.outQty.toString() : '0'
          }))
        }
      } catch (e) {
        uni.showToast({ title: '加载失败', icon: 'none' })
      }
    },

    onDateChange(e) {
      this.formData.outDate = e.detail.value
    },

    switchMode(mode) {
      if (this.formData.outMode === mode) return
      if (this.formData.items.length > 0) {
        uni.showModal({
          title: '切换出库方式',
          content: '切换方式将清空当前已添加的材料明细，是否继续？',
          success: (res) => {
            if (res.confirm) this.doSwitchMode(mode)
          }
        })
      } else {
        this.doSwitchMode(mode)
      }
    },

    doSwitchMode(mode) {
      this.formData.outMode = mode
      this.formData.items = []
      this.formData.productId = null
      this.formData.productName = ''
      this.formData.productQty = '1'
      this.formData.productUnitName = ''
    },

    openMaterialPicker() {
      this.pickerType = 'material'
      this.searchKeyword = ''
      this.showPicker = true
    },

    openProductPicker() {
      this.pickerType = 'product'
      this.searchKeyword = ''
      this.showPicker = true
    },

    openProjectPicker() {
      this.pickerType = 'project'
      this.searchKeyword = ''
      this.showPicker = true
    },

    handleSelect(it) {
      if (this.pickerType === 'material') {
        const exists = this.formData.items.some(i => i.materialId === it.id)
        if (exists) {
          uni.showToast({ title: '已在列表中', icon: 'none' })
          return
        }
        this.formData.items.push({
          materialId: it.id,
          materialName: it.name,
          materialType: it.materialType,
          materialSpec1: it.spec1,
          materialSpec2: it.spec2,
          materialSpec3: it.spec3,
          materialUnitName: it.unitName,
          outQty: '1',
          remark: ''
        })
      } else if (this.pickerType === 'product') {
        this.formData.productId = it.id
        this.formData.productName = it.name
        this.formData.productUnitName = it.unitName
        this.refreshBOM()
      } else if (this.pickerType === 'project') {
        this.formData.projectId = it.id
        this.formData.projectName = it.name
      }
      this.showPicker = false
    },

    async refreshBOM() {
      if (!this.formData.productId) return
      uni.showLoading({ title: '计算 BOM...' })
      try {
        const res = await getProductBomList(this.formData.productId)
        const bomList = res.data || []
        const pQty = parseFloat(this.formData.productQty) || 0

        this.formData.items = bomList.map(bom => {
          const unitQty = Number(bom.unitQty ?? bom.usageQty ?? 0)
          return {
            materialId: bom.materialId,
            materialName: bom.materialName || bom.name,
            materialType: bom.materialType,
            materialSpec1: bom.materialSpec1,
            materialSpec2: bom.materialSpec2,
            materialSpec3: bom.materialSpec3,
            materialUnitName: bom.materialUnitName || bom.unitName || '',
            outQty: (unitQty * pQty).toFixed(2),
            remark: `BOM 自动计算: ${unitQty} x ${pQty}`
          }
        })
      } catch (e) {
        uni.showToast({ title: 'BOM 加载失败', icon: 'none' })
      } finally {
        uni.hideLoading()
      }
    },

    onProductQtyChange() {
      let qty = parseFloat(this.formData.productQty)
      if (Number.isNaN(qty) || qty <= 0) qty = 1
      this.formData.productQty = qty.toString()
      if (this.formData.outMode === 2) {
        this.refreshBOM()
      }
    },

    removeItem(index) {
      this.formData.items.splice(index, 1)
    },

    adjustQty(index, delta) {
      const item = this.formData.items[index]
      const qty = parseFloat(item.outQty) || 0
      item.outQty = Math.max(0, qty + delta).toString()
    },

    getSpecList(item) {
      return [item.materialSpec1 || item.spec1, item.materialSpec2 || item.spec2, item.materialSpec3 || item.spec3].filter(Boolean)
    },

    getOptionSpecs(it) {
      if (this.pickerType === 'project') return []
      return [it.spec1, it.spec2, it.spec3].filter(Boolean)
    },

    getOptDesc(it) {
      if (this.pickerType === 'project') {
        return it.code || '项目详情'
      }
      return '标准规格'
    },

    validateQty(index) {
      const item = this.formData.items[index]
      const qty = parseFloat(item.outQty)
      if (Number.isNaN(qty) || qty < 0) item.outQty = '0'
      else item.outQty = qty.toString()
    },

    async handleSave(isConfirm) {
      if (this.submitting) return

      if (!this.formData.outDate) {
        uni.showToast({ title: '请选择日期', icon: 'none' })
        return
      }
      if (this.formData.outMode === 2 && !this.formData.productId) {
        uni.showToast({ title: '请选择产品', icon: 'none' })
        return
      }
      if (this.formData.items.length === 0) {
        uni.showToast({ title: '请添加材料明细', icon: 'none' })
        return
      }

      this.submitting = true
      uni.showLoading({ title: '提交中...', mask: true })

      try {
        const timestamp = new Date(this.formData.outDate.replace(/-/g, '/') + ' 00:00:00').getTime()
        const submitData = {
          ...this.formData,
          outDate: timestamp,
          productQty: parseFloat(this.formData.productQty),
          items: this.formData.items.map(it => ({
            ...it,
            outQty: parseFloat(it.outQty)
          }))
        }

        let targetId = this.id
        if (this.isEdit) {
          await updateMaterialOut(submitData)
        } else {
          const res = await createMaterialOut(submitData)
          targetId = res.data || res
        }

        if (isConfirm) {
          await confirmMaterialOut(targetId)
          uni.showToast({ title: '出库成功', icon: 'success' })
        } else {
          uni.showToast({ title: '保存成功', icon: 'success' })
        }

        uni.setStorageSync('refreshMaterialOutList', true)
        setTimeout(() => uni.navigateBack(), 1500)
      } catch (e) {
        console.error('提交失败:', e)
        uni.showToast({ title: e?.msg || '提交失败', icon: 'none' })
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

.icon-xs { width: 28rpx; height: 28rpx; }
.icon-sm { width: 36rpx; height: 36rpx; }

.nav-header {
  background: linear-gradient(135deg, #0ea5e9 0%, #2563eb 100%);
  position: sticky;
  top: 0;
  z-index: 50;
  flex-shrink: 0;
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

.selector-panel {
  display: flex;
  gap: 16rpx;
  margin-bottom: 20rpx;
}

.selector-card {
  flex: 1;
  background: #ffffff;
  border-radius: 24rpx;
  padding: 24rpx 20rpx;
  border: 1rpx solid #e2e8f0;
  box-shadow: 0 6rpx 18rpx rgba(15, 23, 42, 0.05);
  display: flex;
  flex-direction: column;
  gap: 8rpx;
  align-items: center;
  justify-content: center;
  min-height: 144rpx;
}

.selector-card.active {
  background: linear-gradient(135deg, #0ea5e9, #2563eb);
  border-color: transparent;
  box-shadow: 0 12rpx 28rpx rgba(37, 99, 235, 0.26);
}

.selector-title {
  font-size: 28rpx;
  font-weight: 800;
  color: #1e293b;
}

.selector-desc {
  font-size: 22rpx;
  color: #94a3b8;
  text-align: center;
  line-height: 1.5;
}

.selector-card.active .selector-title {
  color: #ffffff;
}

.selector-card.active .selector-desc {
  color: rgba(255, 255, 255, 0.9);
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

.qty-pill {
  display: inline-flex;
  align-items: center;
  gap: 12rpx;
  background: #f8fafc;
  border: 1rpx solid #e2e8f0;
  border-radius: 18rpx;
  padding: 0 20rpx;
  height: 80rpx;
}

.pill-qty-input {
  width: 100rpx;
  text-align: center;
  font-size: 28rpx;
  font-weight: 700;
  color: #0ea5e9;
}

.pill-unit-text {
  font-size: 24rpx;
  color: #94a3b8;
}

.action-row {
  display: flex;
  gap: 16rpx;
  margin-bottom: 20rpx;
}

.action-pill {
  padding: 12rpx 24rpx;
  border-radius: 999rpx;
  background: linear-gradient(135deg, #0ea5e9, #2563eb);
  color: #ffffff;
  font-weight: 700;
  box-shadow: 0 10rpx 24rpx rgba(37, 99, 235, 0.24);
}

.action-pill text {
  font-size: 24rpx;
  color: #ffffff;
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
  max-width: 420rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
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
  background-color: rgba(15, 23, 42, 0.45);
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

.option-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx;
  border-bottom: 1rpx solid #f1f5f9;
}

.option-item:last-child {
  border-bottom: none;
}

.option-info {
  flex: 1;
  min-width: 0;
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

.option-desc {
  font-size: 22rpx;
  color: #94a3b8;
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
