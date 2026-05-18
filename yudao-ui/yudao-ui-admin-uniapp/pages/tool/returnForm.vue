<template>
  <view class="page-container">
    <view class="nav-header">
      <view class="status-bar"></view>
      <view class="nav-bar">
        <view class="nav-arrow" hover-class="nav-arrow-hover" @click="goBack">
          <text class="arrow-text">‹</text>
        </view>
        <text class="nav-title">工具归还</text>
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
              <text class="section-title">借用信息</text>
            </view>

            <view class="info-block">
              <view class="info-main">
                <view class="info-icon-box">
                  <svg class="icon-sm" fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                    <path d="M20 7l-8-4-8 4m16 0l-8 4m8-4v10l-8 4m0-10L4 7m8 4v10M4 7v10l8 4" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
                  </svg>
                </view>
                <view class="info-detail">
                  <text class="info-name">{{ detail.toolName || '-' }}</text>
                  <text class="info-sub">{{ formatTime(detail.borrowTime) }}</text>
                </view>
              </view>
            </view>

            <view class="info-grid">
              <view class="info-cell">
                <text class="info-label">借用人</text>
                <text class="info-value">{{ detail.borrowerName || '-' }}</text>
              </view>
              <view class="info-cell">
                <text class="info-label">借用项目</text>
                <text class="info-value">{{ detail.projectId || '-' }}</text>
              </view>
              <view class="info-cell">
                <text class="info-label">借用数量</text>
                <text class="info-value highlight">{{ detail.borrowNum || 0 }}</text>
              </view>
              <view class="info-cell">
                <text class="info-label">借用时间</text>
                <text class="info-value">{{ formatTime(detail.borrowTime) }}</text>
              </view>
            </view>
          </view>

          <view class="form-section">
            <view class="section-header">
              <view class="section-indicator indicator-emerald"></view>
              <text class="section-title">归还详情</text>
            </view>

            <view class="form-item">
              <text class="form-label">归还数量</text>
              <view class="readonly-box">
                <text class="readonly-text">{{ detail.borrowNum || 0 }}</text>
              </view>
            </view>

            <view class="form-item">
              <text class="form-label">备注说明</text>
              <view class="textarea-box">
                <textarea class="form-textarea" v-model="remark" placeholder="选填：描述工具状况或异常情况..." placeholder-class="input-placeholder" maxlength="200" />
              </view>
            </view>
          </view>
        </view>

        <view class="tips-card">
          <view class="tips-icon-box">
            <text class="tips-icon-text">⚠️</text>
          </view>
          <text class="tips-text">请务必核对工具完好情况后再提交。</text>
        </view>

        <view class="bottom-spacer"></view>
      </view>
    </scroll-view>

    <view class="footer-bar">
      <view class="submit-btn" hover-class="submit-btn-hover" @click="handleSubmit">
        <svg class="icon-sm" fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
          <path d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
        </svg>
        <text class="submit-text">确认归还</text>
      </view>
    </view>
  </view>
</template>

<script>
import { getToolBorrow, updateToolBorrow } from '@/api/wms/toolBorrow.js'

export default {
  data() {
    return {
      id: undefined,
      loading: false,
      detail: {},
      remark: ''
    }
  },
  async onLoad(options) {
    this.id = options && options.id
    if (!this.id) {
      uni.showToast({ title: '缺少归还记录', icon: 'none' })
      return
    }
    await this.loadDetail()
  },
  methods: {
    goBack() {
      uni.navigateBack()
    },
    formatTime(time) {
      if (!time) return '-'
      const date = new Date(time)
      if (isNaN(date.getTime())) return String(time)
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      const hour = String(date.getHours()).padStart(2, '0')
      const minute = String(date.getMinutes()).padStart(2, '0')
      return `${year}-${month}-${day} ${hour}:${minute}`
    },
    getNowDateTime() {
      const now = new Date()
      const year = now.getFullYear()
      const month = String(now.getMonth() + 1).padStart(2, '0')
      const day = String(now.getDate()).padStart(2, '0')
      const hour = String(now.getHours()).padStart(2, '0')
      const minute = String(now.getMinutes()).padStart(2, '0')
      const second = String(now.getSeconds()).padStart(2, '0')
      return `${year}-${month}-${day} ${hour}:${minute}:${second}`
    },
    normalizeDateTime(time) {
      if (!time) return undefined
      if (typeof time === 'string') return time.length === 16 ? `${time}:00` : time
      const date = new Date(time)
      if (isNaN(date.getTime())) return undefined
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      const hour = String(date.getHours()).padStart(2, '0')
      const minute = String(date.getMinutes()).padStart(2, '0')
      const second = String(date.getSeconds()).padStart(2, '0')
      return `${year}-${month}-${day} ${hour}:${minute}:${second}`
    },
    async loadDetail() {
      this.loading = true
      try {
        const res = await getToolBorrow(this.id)
        const data = res.data || res || {}
        this.detail = data
        this.remark = data.remark || ''
      } catch (error) {
        console.error('加载归还详情失败:', error)
        uni.showToast({ title: '加载失败', icon: 'none' })
      } finally {
        this.loading = false
      }
    },
    async handleSubmit() {
      if (!this.detail.id) {
        uni.showToast({ title: '记录不存在', icon: 'none' })
        return
      }
      try {
        await updateToolBorrow({
          id: this.detail.id,
          toolId: this.detail.toolId,
          toolName: this.detail.toolName,
          borrowNum: this.detail.borrowNum,
          projectId: this.detail.projectId || undefined,
          borrowTime: this.normalizeDateTime(this.detail.borrowTime),
          returned: 1,
          returnTime: this.getNowDateTime(),
          remark: this.remark || undefined
        })
        uni.showToast({ title: '归还成功', icon: 'success' })
        setTimeout(() => uni.navigateBack(), 900)
      } catch (error) {
        console.error('归还失败:', error)
        uni.showToast({ title: '归还失败', icon: 'none' })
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
.indicator-emerald { background: linear-gradient(180deg, #059669, #34d399); }

.section-title {
  font-size: 28rpx;
  font-weight: 700;
  color: #1e293b;
}

.info-block {
  background-color: #f8fafc;
  border-radius: 16rpx;
  padding: 20rpx 24rpx;
  margin-bottom: 20rpx;
}

.info-main {
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.info-icon-box {
  width: 64rpx;
  height: 64rpx;
  border-radius: 18rpx;
  background: linear-gradient(135deg, #e0f2fe, #bae6fd);
  color: #0284c7;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.info-detail {
  display: flex;
  flex-direction: column;
  gap: 4rpx;
}

.info-name {
  font-size: 30rpx;
  font-weight: 700;
  color: #0f172a;
}

.info-sub {
  font-size: 24rpx;
  color: #94a3b8;
}

.info-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.info-cell {
  width: calc(50% - 8rpx);
  display: flex;
  flex-direction: column;
  gap: 6rpx;
}

.info-label {
  font-size: 22rpx;
  color: #94a3b8;
  font-weight: 600;
}

.info-value {
  font-size: 26rpx;
  color: #475569;
  font-weight: 500;
}

.info-value.highlight {
  color: #0ea5e9;
  font-weight: 700;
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

.readonly-box {
  height: 80rpx;
  background-color: #f1f5f9;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  padding: 0 24rpx;
}

.readonly-text {
  font-size: 30rpx;
  font-weight: 700;
  color: #0f172a;
}

.textarea-box {
  background-color: #f8fafc;
  border: 1rpx solid #e2e8f0;
  border-radius: 16rpx;
  padding: 20rpx 24rpx;
}

.form-textarea {
  width: 100%;
  min-height: 160rpx;
  font-size: 28rpx;
  color: #1e293b;
}

.input-placeholder {
  color: #94a3b8;
  font-size: 28rpx;
}

.tips-card {
  margin-top: 24rpx;
  background: #fffbeb;
  border: 1rpx solid #fde68a;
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
  color: #92400e;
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
