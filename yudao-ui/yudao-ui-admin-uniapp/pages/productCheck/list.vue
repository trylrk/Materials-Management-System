<template>
  <view class="page-container">
    <view class="nav-header">
      <view class="status-bar"></view>
      <view class="nav-bar">
        <view class="nav-arrow" hover-class="nav-arrow-hover" @click="handleBack">
          <text class="arrow-text">‹</text>
        </view>
        <text class="nav-title">产品盘点</text>
        <view class="nav-placeholder"></view>
      </view>
      <view class="header-wave">
        <view class="wave-fill"></view>
      </view>
    </view>

    <scroll-view
      class="scroll-body"
      scroll-y
      @scrolltolower="loadMore"
      lower-threshold="200"
    >
      <view class="content-area">
        <view class="search-card">
          <view class="search-inner">
            <view class="search-icon-box">
              <text class="search-icon-text">🔍</text>
            </view>
            <input
              class="search-input"
              v-model="searchQuery"
              placeholder="搜索盘点单号或日期"
              placeholder-class="search-placeholder"
              @confirm="handleSearch"
            />
            <view class="search-btn" hover-class="search-btn-hover" @click="handleSearch">
              <text class="search-btn-text">搜索</text>
            </view>
          </view>
        </view>

        <view class="list-stats" v-if="total > 0">
          <view class="stat-chip">
            <text class="stat-chip-label">共</text>
            <text class="stat-chip-value">{{ total }}</text>
            <text class="stat-chip-label">条记录</text>
          </view>
        </view>

        <view class="record-list">
          <view
            class="record-card"
            v-for="item in recordList"
            :key="item.id"
            hover-class="record-card-active"
            :hover-stop-propagation="true"
            @click="handleDetail(item)"
          >
            <view class="card-top">
              <view class="card-top-left">
                <view class="check-icon-box" :class="item.bizStatus === 0 ? 'status-progress' : item.bizStatus === 1 ? 'status-completed' : 'status-cancelled'">
                  <text class="icon-text">📋</text>
                </view>
                <view class="record-info">
                  <text class="record-no">{{ item.checkNo }}</text>
                  <text class="record-date">{{ formatDate(item.checkDate) }}</text>
                </view>
              </view>
              <view class="status-badge" :class="item.bizStatus === 0 ? 'status-progress' : item.bizStatus === 1 ? 'status-completed' : 'status-cancelled'">
                <text class="status-text">{{ getStatusLabel(item.bizStatus) }}</text>
              </view>
            </view>

            <view class="card-footer">
              <view class="footer-left">
                <text class="checker-icon-text">👤</text>
                <text class="checker-name">{{ item.creatorName || '-' }}</text>
              </view>
              <view class="action-group">
                <text class="action-text">查看详情</text>
                <text class="arrow-icon-text">›</text>
              </view>
            </view>
          </view>
        </view>

        <view class="empty-state" v-if="!loading && recordList.length === 0">
          <view class="empty-icon-wrap">
            <text class="empty-icon-text">📋</text>
          </view>
          <text class="empty-title">暂无盘点记录</text>
          <text class="empty-sub">点击右下角 + 添加新记录</text>
        </view>

        <view class="load-indicator" v-if="recordList.length > 0">
          <view class="loading-dots" v-if="loading">
            <view class="dot"></view>
            <view class="dot"></view>
            <view class="dot"></view>
          </view>
          <text class="load-text" v-if="loading">加载中...</text>
          <text class="load-text" v-else-if="noMore">— 已加载全部 —</text>
        </view>

        <view class="bottom-spacer"></view>
        <view class="bottom-spacer"></view>
        <view class="bottom-spacer"></view>
      </view>
    </scroll-view>

    <view
      class="fab"
      @click="handleAdd"
      hover-class="fab-hover"
      v-if="hasPermission('wms:productCheck:create')"
    >
      <text class="fab-text">+</text>
    </view>
  </view>
</template>

<script>
import { getProductCheckPage, confirmProductCheck, cancelProductCheck } from '@/api/wms/productCheck'
import { hasPerm } from '@/utils/permission.js'

export default {
  data() {
    return {
      searchQuery: '',
      recordList: [],
      loading: false,
      isRefreshing: false,
      noMore: false,
      pageNo: 1,
      pageSize: 10,
      total: 0
    }
  },
  onLoad() {
    this.loadData()
  },
  onShow() {
    this.loadData()
  },
  methods: {
    handleBack() {
      uni.navigateBack()
    },
    hasPermission(permission) {
      return hasPerm(permission)
    },

    async loadData() {
      if (this.loading) return
      this.loading = true

      try {
        const params = {
          pageNo: this.pageNo,
          pageSize: this.pageSize
        }

        if (this.searchQuery) {
          params.checkNo = this.searchQuery
        }

        const res = await getProductCheckPage(params)
        const data = res.data || res

        const list = data.list || data.rows || []

        if (this.pageNo === 1) {
          this.recordList = list
        } else {
          this.recordList = this.recordList.concat(list)
        }

        this.total = data.total || 0
        this.noMore = this.recordList.length >= this.total
      } catch (error) {
        console.error('加载失败:', error)
        uni.showToast({ title: '加载失败', icon: 'none' })
      } finally {
        this.loading = false
        this.isRefreshing = false
      }
    },

    handleSearch() {
      this.pageNo = 1
      this.noMore = false
      this.loadData()
    },

    onRefresh() {
      this.isRefreshing = true
      this.pageNo = 1
      this.noMore = false
      this.loadData()
    },

    loadMore() {
      if (this.noMore || this.loading) return
      this.pageNo++
      this.loadData()
    },

    handleAdd() {
      uni.navigateTo({ url: '/pages/productCheck/form' })
    },

    handleDetail(item) {
      uni.navigateTo({ url: `/pages/productCheck/form?id=${item.id}` })
    },

    getStatusLabel(status) {
      const map = {
        0: '草稿',
        1: '已完成',
        2: '已作废'
      }
      return map[status] || '-'
    },

    getStatusClass(status) {
      const map = {
        0: 'status-progress',
        1: 'status-completed',
        2: 'status-cancelled'
      }
      return map[status] || ''
    },

    formatDate(date) {
      if (!date) return '-'
      const d = new Date(date)
      const year = d.getFullYear()
      const month = String(d.getMonth() + 1).padStart(2, '0')
      const day = String(d.getDate()).padStart(2, '0')
      return `${year}-${month}-${day}`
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
.icon-text { font-size: 40rpx; line-height: 1; }
.checker-icon-text { font-size: 26rpx; line-height: 1; }
.arrow-icon-text { font-size: 32rpx; color: #94a3b8; line-height: 1; }
.empty-icon-text { font-size: 80rpx; line-height: 1; }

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

.search-card {
  background: #ffffff;
  border-radius: 24rpx;
  padding: 24rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.05);
}

.search-inner {
  display: flex;
  align-items: center;
  height: 76rpx;
  background-color: #f1f5f9;
  border-radius: 20rpx;
  padding: 0 24rpx;
  gap: 16rpx;
}

.search-icon-box {
  display: flex;
  align-items: center;
  justify-content: center;
}

.search-icon-text {
  font-size: 32rpx;
}

.search-input {
  flex: 1;
  font-size: 28rpx;
  color: #1e293b;
}

.search-placeholder {
  color: #94a3b8;
  font-size: 28rpx;
}

.search-btn {
  padding: 14rpx 28rpx;
  background: linear-gradient(135deg, #0ea5e9, #2563eb);
  border-radius: 14rpx;
}

.search-btn-hover {
  opacity: 0.8;
  transform: scale(0.96);
}

.search-btn-text {
  font-size: 26rpx;
  font-weight: 600;
  color: #ffffff;
}

.list-stats {
  margin-top: 20rpx;
  padding: 0 8rpx;
}

.stat-chip {
  display: flex;
  align-items: center;
  gap: 4rpx;
}

.stat-chip-label {
  font-size: 24rpx;
  color: #94a3b8;
}

.stat-chip-value {
  font-size: 28rpx;
  font-weight: 700;
  color: #0ea5e9;
}

.record-list {
  margin-top: 20rpx;
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.record-card {
  background: #ffffff;
  border-radius: 24rpx;
  padding: 28rpx;
  box-shadow: 0 2rpx 16rpx rgba(0, 0, 0, 0.04);
}

.card-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 20rpx;
}

.card-top-left {
  display: flex;
  align-items: center;
  gap: 20rpx;
  flex: 1;
  min-width: 0;
}

.check-icon-box {
  width: 76rpx;
  height: 76rpx;
  border-radius: 22rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.check-icon-box.status-progress {
  background: linear-gradient(135deg, #fef3c7, #fde68a);
  color: #d97706;
}

.check-icon-box.status-completed {
  background: linear-gradient(135deg, #dcfce7, #bbf7d0);
  color: #059669;
}

.check-icon-box.status-cancelled {
  background: linear-gradient(135deg, #f1f5f9, #e2e8f0);
  color: #94a3b8;
}

.record-info {
  display: flex;
  flex-direction: column;
  gap: 6rpx;
  min-width: 0;
}

.record-no {
  font-size: 30rpx;
  font-weight: 700;
  color: #0f172a;
}

.record-date {
  font-size: 24rpx;
  color: #94a3b8;
}

.status-badge {
  padding: 6rpx 20rpx;
  border-radius: 999rpx;
  flex-shrink: 0;
}

.status-badge.status-progress { background: #fef3c7; }
.status-badge.status-completed { background: #dcfce7; }
.status-badge.status-cancelled { background: #f1f5f9; }

.status-text {
  font-size: 22rpx;
  font-weight: 600;
}

.status-progress .status-text { color: #d97706; }
.status-completed .status-text { color: #059669; }
.status-cancelled .status-text { color: #64748b; }

.card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 20rpx;
  border-top: 1rpx solid #f1f5f9;
}

.footer-left {
  display: flex;
  align-items: center;
  gap: 8rpx;
}

.checker-name {
  font-size: 24rpx;
  color: #64748b;
}

.action-group {
  display: flex;
  align-items: center;
  gap: 4rpx;
}

.action-text {
  font-size: 24rpx;
  font-weight: 500;
  color: #2563eb;
}

.arrow-icon {
  width: 32rpx;
  height: 32rpx;
  color: #2563eb;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 100rpx 0 40rpx;
  gap: 12rpx;
}

.empty-icon-wrap {
  width: 96rpx;
  height: 96rpx;
  background-color: #f8fafc;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 12rpx;
}

.empty-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #334155;
}

.empty-sub {
  font-size: 24rpx;
  color: #94a3b8;
}

.load-indicator {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 32rpx 0;
  gap: 16rpx;
}

.loading-dots {
  display: flex;
  gap: 12rpx;
}

.dot {
  width: 14rpx;
  height: 14rpx;
  border-radius: 50%;
  background-color: #cbd5e1;
  animation: dotPulse 1.4s ease-in-out infinite;
}

.dot:nth-child(2) { animation-delay: 0.2s; }
.dot:nth-child(3) { animation-delay: 0.4s; }

@keyframes dotPulse {
  0%, 80%, 100% {
    opacity: 0.3;
    transform: scale(0.8);
  }
  40% {
    opacity: 1;
    transform: scale(1.2);
  }
}

.load-text {
  font-size: 24rpx;
  color: #94a3b8;
}

.bottom-spacer {
  height: 160rpx;
}

.fab {
  position: fixed;
  right: 36rpx;
  bottom: 140rpx;
  width: 100rpx;
  height: 100rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #0ea5e9, #2563eb);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 12rpx 32rpx rgba(14, 165, 233, 0.4);
  z-index: 50;
}

.fab-hover {
  opacity: 0.85;
  transform: scale(0.95);
}

.fab-text {
  font-size: 52rpx;
  font-weight: 300;
  color: #ffffff;
  line-height: 1;
  margin-top: -4rpx;
}

.record-card-active {
  opacity: 0.9;
  transform: scale(0.98);
}
</style>
