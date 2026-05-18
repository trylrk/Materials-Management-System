<template>
  <view class="page-container">
    <view class="nav-header">
      <view class="status-bar"></view>
      <view class="nav-bar">
        <view class="nav-arrow" hover-class="nav-arrow-hover" @click="handleBack">
          <text class="arrow-text">‹</text>
        </view>
        <text class="nav-title">{{ isEdit ? '编辑项目出库' : '项目出库' }}</text>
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
              <text class="section-title">项目信息</text>
            </view>

            <view class="info-grid">
              <view class="info-item">
                <text class="info-label">项目名称</text>
                <text class="info-value">{{ projectName || '-' }}</text>
              </view>
              <view class="info-item">
                <text class="info-label">项目编号</text>
                <text class="info-value">{{ projectCode || '-' }}</text>
              </view>
            </view>

            <view class="form-item">
              <text class="form-label">出库日期 <text class="required">*</text></text>
              <picker mode="date" :value="formData.outDate" @change="onDateChange">
                <view class="picker-value">
                  <text class="picker-text" :class="{ 'picker-placeholder-text': !formData.outDate }">
                    {{ formData.outDate || '请选择出库日期' }}
                  </text>
                  <svg class="icon-xs" fill="none" stroke="#94a3b8" viewBox="0 0 24 24">
                    <path d="M9 5l7 7-7 7" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
                  </svg>
                </view>
              </picker>
            </view>
          </view>

          <view class="form-section">
            <view class="section-header">
              <view class="section-indicator indicator-violet"></view>
              <text class="section-title">出库明细</text>
              <view class="item-count-badge">
                <text>共 {{ formData.items.length }} 项</text>
              </view>
            </view>

            <view class="action-row">
              <view class="action-pill" @click="openProductPicker">
                <text>添加产品</text>
              </view>
              <view class="action-pill secondary" @click="openMaterialPicker">
                <text>添加辅材</text>
              </view>
            </view>

            <view v-if="formData.items.length > 0" class="item-list">
              <view v-for="(item, index) in formData.items" :key="item.itemKey" class="item-card">
                <view class="item-summary">
                  <view class="item-main">
                    <view class="name-row">
                      <view class="type-tag" :class="item.itemType === 'product' ? 'tag-product' : 'tag-material'">
                        <text class="type-tag-text">{{ item.itemType === 'product' ? '产品' : '辅材' }}</text>
                      </view>
                      <text class="item-name">{{ item.itemName || ('物资 ' + (index + 1)) }}</text>
                    </view>
                    <text class="spec-text">{{ getSpecText(item) }}</text>
                  </view>

                  <view class="item-side">
                    <text class="stock-text">库存 {{ formatQty(item.stockQty) }}</text>
                    <view class="delete-btn" @click="removeItem(index)">
                      <svg class="icon-xs" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path d="M6 18L18 6M6 6l12 12" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
                      </svg>
                    </view>
                  </view>
                </view>

                <view class="item-editor">
                  <view class="editor-row">
                    <text class="edit-label">出库数量</text>
                    <view class="qty-stepper">
                      <view class="step-btn" @click="adjustQty(index, -1)">-</view>
                      <input class="qty-input" type="digit" :value="item.outQty" @input="onQtyInput($event, index)" @blur="normalizeQty(index)" />
                      <view class="step-btn" @click="adjustQty(index, 1)">+</view>
                    </view>
                    <text class="unit-text">{{ item.itemUnitName || '单位' }}</text>
                  </view>

                  <view class="editor-row editor-row-vertical">
                    <text class="edit-label">备注</text>
                    <input class="remark-input" :value="item.remark" placeholder="明细备注（选填）" @input="onRemarkInput($event, index)" />
                  </view>
                </view>
              </view>
            </view>

            <view v-else class="empty-items-card">
              <svg class="empty-icon" fill="none" stroke="#cbd5e1" viewBox="0 0 24 24">
                <path d="M12 4v16m8-8H4" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
              </svg>
              <text class="empty-items-text">点击上方按钮添加产品或辅材</text>
            </view>
          </view>

          <view class="form-section">
            <view class="section-header">
              <view class="section-indicator indicator-emerald"></view>
              <text class="section-title">备注信息</text>
            </view>

            <textarea
              class="textarea-input"
              v-model="formData.remark"
              placeholder="请输入出库备注信息（选填）"
              placeholder-class="textarea-placeholder"
              auto-height
            ></textarea>
          </view>
        </view>

        <view class="tips-card">
          <view class="tips-icon-box">
            <svg class="icon-xs" fill="none" stroke="#2563eb" viewBox="0 0 24 24">
              <path d="M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
            </svg>
          </view>
          <text class="tips-text">产品库存显示的是未分配库存，材料只能选择辅材。</text>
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
          <svg class="icon-sm" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path d="M5 13l4 4L19 7" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
          </svg>
          <text class="btn-confirm-text">提交审核</text>
        </view>
      </view>
    </view>

    <view class="modal-mask" v-if="showPicker" @click="closePicker"></view>
    <view class="picker-modal" v-if="showPicker">
      <view class="modal-header">
        <text class="modal-title">{{ pickerTitle }}</text>
        <view class="modal-close" @click="closePicker">
          <svg class="icon-sm" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path d="M6 18L18 6M6 6l12 12" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
          </svg>
        </view>
      </view>

      <view class="modal-search-wrap">
        <view class="search-box">
          <svg class="icon-xs" fill="none" stroke="#94a3b8" viewBox="0 0 24 24">
            <path d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
          </svg>
          <input class="modal-search-input" v-model="searchKeyword" placeholder="输入名称或规格搜索" />
        </view>
      </view>

      <scroll-view class="modal-content" scroll-y enable-flex :show-scrollbar="false">
        <view v-for="opt in filteredOptions" :key="opt.id" class="option-item" @click="handleSelect(opt)">
          <view class="option-info">
            <view class="option-name-row">
              <view v-if="pickerType === 'material'" class="type-tag tag-material">
                <text class="type-tag-text">辅材</text>
              </view>
              <view v-if="pickerType === 'product'" class="type-tag tag-product">
                <text class="type-tag-text">产品</text>
              </view>
              <text class="option-name">{{ opt.name }}</text>
            </view>
            <text class="option-spec-text">{{ getOptionSpecText(opt) }}</text>
          </view>
          <view class="option-side">
            <text class="option-stock">库存 {{ formatQty(getOptionStock(opt)) }}</text>
            <svg class="icon-arrow" fill="none" stroke="#cbd5e1" viewBox="0 0 24 24">
              <path d="M9 5l7 7-7 7" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
            </svg>
          </view>
        </view>

        <view v-if="filteredOptions.length === 0" class="no-result">无匹配结果</view>
      </scroll-view>
    </view>

    <view v-if="pageLoading" class="action-loading-mask">
      <view class="action-loading-card">
        <view class="dot-loader"></view>
        <text class="action-loading-text">{{ pageLoadingText }}</text>
      </view>
    </view>
  </view>
</template>

<script>
import {
  createProjectOut,
  getProjectOut,
  getProjectOutPageByProject,
  submitProjectOut,
  updateProjectOut
} from '@/api/wms/projectOut'
import { getMaterialSimpleList } from '@/api/wms/material'
import { parseTime } from '@/utils/ruoyi'

const PRODUCT_PAGE_SIZE = 100

function buildDateText(value) {
  if (!value) {
    return parseTime(new Date(), '{y}-{m}-{d}')
  }
  return parseTime(value, '{y}-{m}-{d}')
}

export default {
  data() {
    return {
      id: null,
      isEdit: false,
      projectId: null,
      projectName: '',
      projectCode: '',
      formData: {
        outDate: buildDateText(),
        remark: '',
        items: []
      },
      showPicker: false,
      pickerType: 'product',
      searchKeyword: '',
      productOptions: [],
      materialOptions: [],
      nextItemKey: 1,
      submitting: false,
      pageLoading: false,
      pageLoadingText: '加载中...'
    }
  },
  computed: {
    pickerTitle() {
      return this.pickerType === 'product' ? '选择产品' : '选择辅材'
    },
    filteredOptions() {
      const source = this.pickerType === 'product' ? this.productOptions : this.materialOptions
      if (!this.searchKeyword) {
        return source
      }
      const keyword = this.searchKeyword.toLowerCase()
      return source.filter((item) => {
        return [
          item.name,
          item.spec1,
          item.spec2,
          item.spec3
        ].some((value) => value && String(value).toLowerCase().indexOf(keyword) !== -1)
      })
    }
  },
  async onLoad(options) {
    if (options.id) {
      this.id = Number(options.id)
      this.isEdit = true
      await this.fetchDetail()
      return
    }

    this.projectId = options.projectId ? Number(options.projectId) : null
    this.projectName = options.projectName ? decodeURIComponent(options.projectName) : ''
    this.projectCode = options.projectCode ? decodeURIComponent(options.projectCode) : ''
    if (!this.projectId) {
      uni.showToast({ title: '缺少项目参数', icon: 'none' })
      setTimeout(() => {
        uni.navigateBack()
      }, 1200)
      return
    }
    await this.loadOptions(this.projectId)
  },
  methods: {
    handleBack() {
      uni.navigateBack()
    },
    createItemKey(prefix = 'item') {
      const key = `${prefix}_${Date.now()}_${this.nextItemKey}`
      this.nextItemKey += 1
      return key
    },
    onDateChange(event) {
      this.formData.outDate = event.detail.value
    },
    async fetchDetail() {
      try {
        const res = await getProjectOut(this.id)
        const data = res.data || res || {}
        this.projectId = data.projectId
        this.projectName = data.projectName || ''
        this.projectCode = data.projectCode || ''
        this.formData = {
          outDate: buildDateText(data.outDate),
          remark: data.remark || '',
          items: (data.items || []).map((item) => ({
            id: item.id,
            itemKey: item.id ? `detail_${item.id}` : this.createItemKey('detail'),
            itemType: item.itemType,
            itemId: item.itemId,
            itemName: item.itemName,
            itemSpec1: item.itemSpec1,
            itemSpec2: item.itemSpec2,
            itemSpec3: item.itemSpec3,
            itemUnitName: item.itemUnitName,
            stockQty: '',
            outQty: item.outQty != null ? String(item.outQty) : '1',
            remark: item.remark || ''
          }))
        }
        if (this.projectId) {
          await this.loadOptions(this.projectId)
          this.fillItemStocks()
        }
      } catch (error) {
        uni.showToast({ title: '加载详情失败', icon: 'none' })
      }
    },
    async loadOptions(projectId) {
      try {
        this.setPageLoading(true, '加载中...')
        const [products, materialRes] = await Promise.all([
          this.loadProjectProducts(projectId),
          getMaterialSimpleList()
        ])
        const materialData = materialRes.data || materialRes || []
        this.productOptions = products
        this.materialOptions = materialData.filter((item) => Number(item.materialType) === 2)
      } catch (error) {
        uni.showToast({ title: '加载选项失败', icon: 'none' })
      } finally {
        this.setPageLoading(false)
      }
    },
    async loadProjectProducts(projectId) {
      let pageNo = 1
      let total = 0
      let result = []

      do {
        // const res = await getProductStockListByProject({
        //   pageNo,
        //   pageSize: PRODUCT_PAGE_SIZE,
        //   projectId
        // })
        const res = await getProjectOutPageByProject({
          pageNo,
          pageSize: PRODUCT_PAGE_SIZE,
          projectId
        })
        console.log('产品列表API返回:', JSON.stringify(res.data || res))
        const data = res.data || res || {}
        const list = data.list || data.rows || []
        console.log('产品列表数据:', JSON.stringify(list.map(item => ({ id: item.id, name: item.name, projectStock: item.projectStock, unallocatedStock: item.unallocatedStock }))))
        total = data.total || 0
        result = result.concat(list.map((item) => ({
          ...item,
          id: item.id,
          name: item.name,
          stockQty: item.projectStock
        })))
        if (list.length < PRODUCT_PAGE_SIZE) {
          break
        }
        pageNo += 1
      } while (result.length < total)

      return result
    },
    fillItemStocks() {
      this.formData.items = this.formData.items.map((item) => {
        const source = this.findSourceOption(item.itemType, item.itemId)
        if (!source) {
          return item
        }
        return {
          ...item,
          itemName: source.name || item.itemName,
          itemSpec1: source.spec1 || item.itemSpec1,
          itemSpec2: source.spec2 || item.itemSpec2,
          itemSpec3: source.spec3 || item.itemSpec3,
          itemUnitName: source.unitName || item.itemUnitName,
          stockQty: this.getOptionStock(source)
        }
      })
    },
    openProductPicker() {
      this.pickerType = 'product'
      this.searchKeyword = ''
      this.showPicker = true
    },
    openMaterialPicker() {
      this.pickerType = 'material'
      this.searchKeyword = ''
      this.showPicker = true
    },
    closePicker() {
      this.showPicker = false
    },
    handleSelect(option) {
      console.log('handleSelect option:', JSON.stringify(option))
      const itemType = this.pickerType === 'product' ? 'product' : 'material'
      const duplicate = this.formData.items.some((item) => item.itemType === itemType && item.itemId === option.id)
      if (duplicate) {
        uni.showToast({ title: '该物资已存在', icon: 'none' })
        return
      }
      this.formData.items.push({
        itemKey: this.createItemKey(itemType),
        itemType,
        itemId: option.id,
        itemName: option.name,
        itemSpec1: option.spec1,
        itemSpec2: option.spec2,
        itemSpec3: option.spec3,
        itemUnitName: option.unitName,
        stockQty: this.getOptionStock(option),
        outQty: '1',
        remark: ''
      })
      console.log('push item, stockQty:', this.getOptionStock(option), 'option:', JSON.stringify(option))
      this.closePicker()
    },
    removeItem(index) {
      this.formData.items.splice(index, 1)
    },
    onQtyInput(event, index) {
      this.formData.items[index].outQty = event.detail.value
    },
    onRemarkInput(event, index) {
      this.formData.items[index].remark = event.detail.value
    },
    adjustQty(index, delta) {
      const current = parseFloat(this.formData.items[index].outQty) || 0
      const next = current + delta
      this.formData.items[index].outQty = next > 0 ? String(next) : '0'
    },
    normalizeQty(index) {
      const current = parseFloat(this.formData.items[index].outQty)
      if (Number.isNaN(current) || current <= 0) {
        this.formData.items[index].outQty = '0'
        return
      }
      this.formData.items[index].outQty = String(current)
    },
    getOptionStock(option) {
      console.log('getOptionStock 参数:', JSON.stringify(option))
      if (!option) {
        return ''
      }
      if (option.projectStock != null && option.projectStock !== '') {
        console.log('返回 projectStock:', option.projectStock)
        return option.projectStock
      }
      if (option.stockQty != null && option.stockQty !== '') {
        console.log('返回 stockQty:', option.stockQty)
        return option.stockQty
      }
      if (option.unallocatedStock != null && option.unallocatedStock !== '') {
        console.log('返回 unallocatedStock:', option.unallocatedStock)
        return option.unallocatedStock
      }
      console.log('返回空字符串')
      return ''
    },
    findSourceOption(itemType, itemId) {
      const source = itemType === 'product' ? this.productOptions : this.materialOptions
      return source.find((item) => item.id === itemId)
    },
    getSpecText(item) {
      const specs = [item.itemSpec1, item.itemSpec2, item.itemSpec3].filter(Boolean)
      return specs.length ? `规格: ${specs.join(' / ')}` : '规格: 无'
    },
    getOptionSpecText(item) {
      const specs = [item.spec1, item.spec2, item.spec3].filter(Boolean)
      return specs.length ? `规格: ${specs.join(' / ')}` : '规格: 无'
    },
    formatQty(value) {
      if (value === undefined || value === null || value === '') {
        return '--'
      }
      return String(value)
    },
    validateForm() {
      if (!this.projectId) {
        uni.showToast({ title: '项目不能为空', icon: 'none' })
        return false
      }
      if (!this.formData.outDate) {
        uni.showToast({ title: '请选择出库日期', icon: 'none' })
        return false
      }
      if (!this.formData.items.length) {
        uni.showToast({ title: '请添加出库明细', icon: 'none' })
        return false
      }
      for (let index = 0; index < this.formData.items.length; index += 1) {
        const item = this.formData.items[index]
        const qty = parseFloat(item.outQty)
        if (!item.itemId) {
          uni.showToast({ title: `第${index + 1}项物资无效`, icon: 'none' })
          return false
        }
        if (Number.isNaN(qty) || qty <= 0) {
          uni.showToast({ title: `第${index + 1}项数量不正确`, icon: 'none' })
          return false
        }
      }
      return true
    },
    async handleSave(submitReview) {
      if (this.submitting) {
        return
      }
      if (!this.validateForm()) {
        return
      }

      this.submitting = true
      this.setPageLoading(true, '提交中...')
      try {
        const submitData = {
          id: this.id,
          projectId: this.projectId,
          outDate: new Date(this.formData.outDate.replace(/-/g, '/') + ' 00:00:00').getTime(),
          remark: this.formData.remark,
          items: this.formData.items.map((item) => ({
            id: item.id,
            itemType: item.itemType,
            itemId: item.itemId,
            outQty: parseFloat(item.outQty),
            remark: item.remark
          }))
        }

        let currentId = this.id
        if (this.isEdit) {
          await updateProjectOut(submitData)
        } else {
          const createRes = await createProjectOut(submitData)
          currentId = createRes.data || createRes
        }

        if (submitReview) {
          await submitProjectOut(currentId)
          uni.showToast({ title: '已提交审核', icon: 'success' })
        } else {
          uni.showToast({ title: '保存成功', icon: 'success' })
        }

        uni.setStorageSync('refreshProjectOutList', true)
        setTimeout(() => {
          uni.navigateBack()
        }, 1200)
      } catch (error) {
        uni.showToast({ title: (error && error.msg) || '提交失败', icon: 'none' })
      } finally {
        this.submitting = false
        this.setPageLoading(false)
      }
    },
    setPageLoading(loading, text = '加载中...') {
      this.pageLoading = loading
      this.pageLoadingText = text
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

.nav-arrow,
.nav-placeholder {
  width: 72rpx;
  height: 72rpx;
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
  font-size: 48rpx;
  font-weight: 400;
  color: #ffffff;
  line-height: 1;
}

.nav-title {
  font-size: 36rpx;
  font-weight: 800;
  color: #ffffff;
  letter-spacing: 0.02em;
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

.info-grid {
  display: flex;
  gap: 16rpx;
  margin-bottom: 24rpx;
}

.info-item {
  flex: 1;
  padding: 20rpx 24rpx;
  border-radius: 18rpx;
  background: #f8fafc;
}

.info-label {
  display: block;
  font-size: 22rpx;
  color: #94a3b8;
  margin-bottom: 8rpx;
}

.info-value {
  display: block;
  font-size: 28rpx;
  font-weight: 700;
  color: #1e293b;
  word-break: break-all;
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

.action-pill.secondary {
  background: linear-gradient(135deg, #38bdf8, #0ea5e9);
}

.action-pill text {
  font-size: 24rpx;
  color: #ffffff;
}

.item-list {
  margin-bottom: 20rpx;
}

.item-card {
  background-color: #f8fafc;
  border: 1rpx solid #e2e8f0;
  border-radius: 16rpx;
  padding: 20rpx;
  margin-bottom: 16rpx;
}

.item-summary {
  display: flex;
  justify-content: space-between;
  gap: 20rpx;
}

.item-main {
  flex: 1;
  min-width: 0;
}

.name-row {
  display: flex;
  align-items: center;
  gap: 10rpx;
  margin-bottom: 10rpx;
}

.type-tag {
  padding: 4rpx 12rpx;
  border-radius: 999rpx;
  flex-shrink: 0;
}

.tag-product {
  background: #dbeafe;
}

.tag-material {
  background: #e0f2fe;
}

.type-tag-text {
  font-size: 20rpx;
  font-weight: 700;
  color: #2563eb;
}

.item-name {
  flex: 1;
  min-width: 0;
  font-size: 28rpx;
  font-weight: 700;
  color: #1e293b;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.spec-text {
  display: block;
  font-size: 24rpx;
  color: #64748b;
  line-height: 1.5;
}

.item-side {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 16rpx;
  flex-shrink: 0;
}

.stock-text {
  font-size: 24rpx;
  font-weight: 700;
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
  color: #ef4444;
}

.item-editor {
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
  height: 220rpx;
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
  box-sizing: border-box;
  padding-bottom: env(safe-area-inset-bottom);
}

.modal-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 28rpx;
  border-bottom: 1rpx solid #f1f5f9;
  flex-shrink: 0;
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
  flex-shrink: 0;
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
  box-sizing: border-box;
}

.option-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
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

.option-name-row {
  display: flex;
  align-items: center;
  gap: 10rpx;
  margin-bottom: 8rpx;
}

.option-name {
  flex: 1;
  min-width: 0;
  font-size: 28rpx;
  font-weight: 600;
  color: #1e293b;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.option-spec-text {
  font-size: 24rpx;
  color: #64748b;
  line-height: 1.5;
}

.option-side {
  display: flex;
  align-items: center;
  gap: 12rpx;
  flex-shrink: 0;
}

.option-stock {
  font-size: 24rpx;
  font-weight: 600;
  color: #0ea5e9;
}

.icon-arrow {
  width: 32rpx;
  height: 32rpx;
}

.no-result {
  padding: 100rpx 0;
  text-align: center;
  color: #94a3b8;
  font-size: 28rpx;
}

.action-loading-mask {
  position: fixed;
  inset: 0;
  background: rgba(15, 23, 42, 0.18);
  z-index: 120;
  display: flex;
  align-items: center;
  justify-content: center;
}

.action-loading-card {
  min-width: 220rpx;
  padding: 28rpx 32rpx;
  border-radius: 24rpx;
  background: rgba(15, 23, 42, 0.82);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16rpx;
}

.dot-loader {
  width: 40rpx;
  height: 40rpx;
  border: 4rpx solid rgba(255, 255, 255, 0.2);
  border-top-color: #ffffff;
  border-radius: 50%;
  animation: rotate 1s linear infinite;
}

.action-loading-text {
  font-size: 24rpx;
  color: #ffffff;
}

@keyframes rotate {
  to { transform: rotate(360deg); }
}
</style>
