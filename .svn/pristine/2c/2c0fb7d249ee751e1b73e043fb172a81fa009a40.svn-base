<template>
  <view class="page-container">
    <view class="nav-header">
      <view class="status-bar"></view>
      <view class="nav-bar">
        <view class="nav-arrow" hover-class="nav-arrow-hover" @click="goBack">
          <text class="arrow-text">‹</text>
        </view>
        <text class="nav-title">{{ isEdit ? '编辑工具' : '新增工具' }}</text>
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
              <text class="form-label">工具名称</text>
              <view class="input-box" :class="{ 'input-disabled-box': isEdit }">
                <input class="form-input" :class="{ 'input-disabled': isEdit }" v-model="formData.toolName" placeholder="请输入工具名称" placeholder-class="input-placeholder" :disabled="isEdit" />
              </view>
            </view>

            <view class="form-item">
              <text class="form-label">工具单位</text>
              <picker :value="unitIndex" :range="unitOptions" range-key="name" @change="onUnitChange" :disabled="isEdit">
                <view class="picker-value" :class="{ 'picker-disabled': isEdit }">
                  <text class="picker-text">{{ selectedUnitName || '请选择单位' }}</text>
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
              <text class="section-title">规格参数</text>
            </view>

            <view class="form-item">
              <text class="form-label">规格1</text>
              <view class="input-box" :class="{ 'input-disabled-box': isEdit }">
                <input class="form-input" :class="{ 'input-disabled': isEdit }" v-model="formData.spec1" placeholder="请输入规格1" placeholder-class="input-placeholder" :disabled="isEdit" />
              </view>
            </view>

            <view class="form-item">
              <text class="form-label">规格2</text>
              <view class="input-box" :class="{ 'input-disabled-box': isEdit }">
                <input class="form-input" :class="{ 'input-disabled': isEdit }" v-model="formData.spec2" placeholder="请输入规格2" placeholder-class="input-placeholder" :disabled="isEdit" />
              </view>
            </view>

            <view class="form-item">
              <text class="form-label">规格3</text>
              <view class="input-box" :class="{ 'input-disabled-box': isEdit }">
                <input class="form-input" :class="{ 'input-disabled': isEdit }" v-model="formData.spec3" placeholder="请输入规格3" placeholder-class="input-placeholder" :disabled="isEdit" />
              </view>
            </view>
          </view>

          <view class="form-section">
            <view class="section-header">
              <view class="section-indicator indicator-emerald"></view>
              <text class="section-title">库存信息</text>
            </view>

            <view class="form-item">
              <text class="form-label">总数</text>
              <view class="input-box">
                <input class="form-input" type="number" v-model="formData.stockNum" placeholder="请输入总数" placeholder-class="input-placeholder" />
              </view>
            </view>

            <view class="form-item" v-if="!isEdit">
              <text class="form-label">备注</text>
              <view class="input-box">
                <input class="form-input" v-model="formData.remark" placeholder="选填：备注信息" placeholder-class="input-placeholder" />
              </view>
            </view>
          </view>
        </view>

        <view class="tips-card" v-if="!isEdit">
          <view class="tips-icon-box">
            <text class="tips-icon-text">ℹ️</text>
          </view>
          <text class="tips-text">请核对工具信息，提交后即可创建。</text>
        </view>
        <view class="tips-card" v-else>
          <view class="tips-icon-box">
            <text class="tips-icon-text">⚠️</text>
          </view>
          <text class="tips-text">编辑模式下只能修改总数。</text>
        </view>

        <view class="bottom-spacer"></view>
      </view>
    </scroll-view>

    <view class="footer-bar">
      <view class="submit-btn" hover-class="submit-btn-hover" @click="handleSubmit">
        <svg class="icon-sm" fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
          <path d="M5 13l4 4L19 7" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
        </svg>
        <text class="submit-text">确定</text>
      </view>
    </view>
  </view>
</template>

<script>
import { createTools, updateTools, getTools } from '@/api/wms/tools.js'
import { getUnitSimpleList } from '@/api/wms/unit.js'

export default {
  data() {
    return {
      isEdit: false,
      toolId: null,
      formData: {
        toolName: '',
        unitId: null,
        spec1: '',
        spec2: '',
        spec3: '',
        stockNum: '',
        remark: ''
      },
      borrowedNum: 0,
      unitOptions: [],
      unitIndex: 0,
      selectedUnitName: ''
    }
  },
  async onLoad(options) {
    if (options && options.id) {
      this.isEdit = true
      this.toolId = Number(options.id)
    }
    await this.loadUnitOptions()
    if (this.isEdit) {
      await this.loadToolDetail()
    }
  },
  methods: {
    goBack() {
      uni.navigateBack()
    },
    async loadUnitOptions() {
      try {
        const res = await getUnitSimpleList()
        this.unitOptions = res.data || []
      } catch (e) {
        console.error('加载单位列表失败', e)
      }
    },
    async loadToolDetail() {
      try {
        const res = await getTools(this.toolId)
        const data = res.data || res || {}
        this.formData.toolName = data.toolName || ''
        this.formData.unitId = data.unitId || null
        this.formData.spec1 = data.spec1 || ''
        this.formData.spec2 = data.spec2 || ''
        this.formData.spec3 = data.spec3 || ''
        this.borrowedNum = Number(data.borrowedNum || 0)
        this.formData.stockNum = this.borrowedNum + Number(data.stockNum || 0)
        this.formData.remark = data.remark || ''
        if (data.unitId) {
          const idx = this.unitOptions.findIndex(u => u.id === data.unitId)
          if (idx !== -1) {
            this.unitIndex = idx
            this.selectedUnitName = this.unitOptions[idx].name
          }
        }
      } catch (e) {
        console.error('加载工具详情失败', e)
        uni.showToast({ title: '加载失败', icon: 'none' })
      }
    },
    onUnitChange(e) {
      const idx = Number(e.detail.value)
      this.unitIndex = idx
      const unit = this.unitOptions[idx]
      if (unit) {
        this.formData.unitId = unit.id
        this.selectedUnitName = unit.name
      }
    },
    async handleSubmit() {
      if (!this.isEdit) {
        if (!this.formData.toolName || !this.formData.toolName.trim()) {
          uni.showToast({ title: '请输入工具名称', icon: 'none' })
          return
        }
        if (!this.formData.unitId) {
          uni.showToast({ title: '请选择工具单位', icon: 'none' })
          return
        }
        if (!this.formData.stockNum || Number(this.formData.stockNum) < 0) {
          uni.showToast({ title: '请输入有效的总数', icon: 'none' })
          return
        }
        try {
          await createTools(this.formData)
          uni.showToast({ title: '创建成功', icon: 'success' })
          setTimeout(() => uni.navigateBack(), 900)
        } catch (error) {
          console.error('创建失败:', error)
          const errorMsg = error?.msg || '创建失败'
          uni.showToast({ title: errorMsg, icon: 'none' })
        }
      } else {
        if (!this.formData.stockNum || Number(this.formData.stockNum) < 0) {
          uni.showToast({ title: '请输入有效的总数', icon: 'none' })
          return
        }
        try {
          await updateTools({
            id: this.toolId,
            stockNum: Number(this.formData.stockNum) - this.borrowedNum
          })
          uni.showToast({ title: '修改成功', icon: 'success' })
          setTimeout(() => uni.navigateBack(), 900)
        } catch (error) {
          console.error('修改失败:', error)
          uni.showToast({ title: '修改失败', icon: 'none' })
        }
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

.input-disabled-box {
  background-color: #f1f5f9;
  border-color: #f1f5f9;
}

.form-input {
  flex: 1;
  font-size: 28rpx;
  color: #1e293b;
}

.input-disabled {
  color: #94a3b8 !important;
  opacity: 0.7;
}

.input-placeholder {
  color: #94a3b8;
  font-size: 28rpx;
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

.picker-disabled {
  background-color: #f1f5f9 !important;
  border-color: #f1f5f9 !important;
  opacity: 0.7;
}

.picker-text {
  font-size: 28rpx;
  color: #1e293b;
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

.submit-btn {
  height: 88rpx;
  background: linear-gradient(135deg, #0ea5e9, #2563eb);
  border-radius: 44rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  color: #ffffff;
}

.submit-btn-hover {
  opacity: 0.85;
  transform: scale(0.98);
}

.submit-text {
  font-size: 30rpx;
  font-weight: 700;
  color: #ffffff;
}
</style>
