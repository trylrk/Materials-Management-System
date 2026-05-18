<template>
  <view class="page-container">
    <view class="nav-header">
      <view class="status-bar"></view>
      <view class="nav-bar">
        <view class="nav-arrow" hover-class="nav-arrow-hover" @click="handleBack">
          <text class="arrow-text">‹</text>
        </view>
        <text class="nav-title">产品入库</text>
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
              placeholder="搜索入库单号、产品明细..."
              placeholder-class="search-placeholder"
              @confirm="handleSearch"
            />
            <view class="search-btn" hover-class="search-btn-hover" @click="handleSearch">
              <text class="search-btn-text">搜索</text>
            </view>
          </view>
        </view>

        <view class="filter-tabs">
          <view
            class="tab-item"
            :class="{ active: currentType === 'all' }"
            @click="handleTypeChange('all')"
          >
            全部
          </view>
          <view
            class="tab-item"
            :class="{ active: currentType === 1 }"
            @click="handleTypeChange(1)"
          >
            采购入库
          </view>
          <view
            class="tab-item"
            :class="{ active: currentType === 2 }"
            @click="handleTypeChange(2)"
          >
            生产入库
          </view>
          <view
            class="tab-item"
            :class="{ active: currentType === 3 }"
            @click="handleTypeChange(3)"
          >
            退货入库
          </view>
        </view>

        <view class="list-stats" v-if="total > 0">
          <view class="stat-chip">
            <text class="stat-chip-label">共</text>
            <text class="stat-chip-value">{{ total }}</text>
            <text class="stat-chip-label">条记录</text>
          </view>
        </view>

        <view class="product-list">
          <view
            class="product-card"
            v-for="item in recordList"
            :key="item.id"
            hover-class="product-card-active"
            :hover-stop-propagation="true"
            @click="handleDetail(item)"
          >
            <view class="card-top">
              <view class="card-top-left">
                <view class="product-icon-box">
                  <text class="icon-text">📦</text>
                </view>
                <view class="product-info">
                  <text class="product-name">{{ item.inNo }}</text>
                  <text class="product-sub">{{ item.productNames || '-' }}</text>
                </view>
              </view>
              <view
                class="type-badge"
                :class="item.inType === 1 ? 'type-purchase' : (item.inType === 2 ? 'type-production' : (item.inType === 3 ? 'type-return' : ''))"
              >
                <text class="type-text">{{ getTypeLabel(item.inType) }}</text>
              </view>
              <view
                class="status-badge"
                :class="item.status === 0 ? 'status-draft' : (item.status === 1 ? 'status-confirmed' : 'status-canceled')"
              >
                <text class="status-text">{{ getStatusLabel(item.status) }}</text>
              </view>
            </view>

            <view class="card-footer">
              <view class="footer-left">
                <text class="date-icon-text">📅</text>
                <text class="date-text">{{ formatDate(item.createTime) }}</text>
              </view>
              <view class="action-group">
                <view
                  class="action-btn edit"
                  @click.stop="handleEdit(item)"
                  v-if="item.status === 0 && hasPermission('wms:productIn:update')"
                >
                  <text class="action-text">编辑</text>
                </view>
                <view
                  class="action-btn delete"
                  @click.stop="handleDelete(item)"
                  v-if="item.status === 0 && hasPermission('wms:productIn:delete')"
                >
                  <text class="action-text">删除</text>
                </view>
                <view class="action-btn" @click.stop="handleDetail(item)">
                  <text class="action-text">查看详情</text>
                  <text class="arrow-icon-text">›</text>
                </view>
              </view>
            </view>
          </view>
        </view>

        <view class="empty-state" v-if="!loading && recordList.length === 0">
          <view class="empty-icon-wrap">
            <text class="empty-icon-text">📥</text>
          </view>
          <text class="empty-title">暂无入库记录</text>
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
      v-if="hasPermission('wms:productIn:create')"
    >
      <text class="fab-text">+</text>
    </view>
  </view>
</template>

<script>
import { getProductInPage, deleteProductIn } from '@/api/wms/productIn'
import { hasPerm } from '@/utils/permission.js'

export default {
  data() {
    return {
      searchQuery: '',
      currentType: 'all',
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
    this.handleRefresh()
  },
  methods: {
    handleBack() {
      uni.navigateBack()
    },
    hasPermission(permission) {
      return hasPerm(permission)
    },
    handleRefresh() {
      this.pageNo = 1
      this.noMore = false
      this.loadData()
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
          params.inNo = this.searchQuery
        }
        if (this.currentType !== 'all') {
          params.inType = this.currentType
        }

        const res = await getProductInPage(params)
        const data = res.data || res

        if (this.pageNo === 1) {
          this.recordList = data.list || data.rows || []
        } else {
          this.recordList = this.recordList.concat(data.list || data.rows || [])
        }

        this.total = data.total || 0
        this.noMore = this.recordList.length >= this.total
      } catch (error) {
        console.error('加载失败:', error)
        uni.showToast({
          title: '加载失败',
          icon: 'none'
        })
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

    handleTypeChange(type) {
      this.currentType = type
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
      uni.navigateTo({
        url: '/pages/productIn/form'
      })
    },

    handleEdit(item) {
      uni.navigateTo({
        url: `/pages/productIn/form?id=${item.id}`
      })
    },

    handleDelete(item) {
      uni.showModal({
        title: '删除确认',
        content: '是否删除该入库单?',
        confirmText: '确定',
        cancelText: '取消',
        success: async (res) => {
          if (res.confirm) {
            try {
              uni.showLoading({ title: '删除中...' })
              await deleteProductIn(item.id)
              uni.showToast({ title: '删除成功', icon: 'success' })
              this.handleRefresh()
            } catch (error) {
              console.error('删除失败:', error)
              uni.showToast({ title: '删除失败', icon: 'none' })
            } finally {
              uni.hideLoading()
            }
          }
        }
      })
    },

    handleDetail(item) {
      uni.navigateTo({
        url: `/pages/productIn/detail?id=${item.id}`
      })
    },

    getTypeLabel(type) {
      const map = { 1: '采购入库', 2: '生产入库', 3: '退货入库' }
      return map[type] || '-'
    },

    getStatusLabel(status) {
      const map = { 0: '草稿', 1: '已确认', 2: '已作废' }
      return map[status] || '-'
    },

    formatDate(date) {
      if (!date) return '-'
      const d = new Date(date)
      const year = d.getFullYear()
      const month = String(d.getMonth() + 1).padStart(2, '0')
      const day = String(d.getDate()).padStart(2, '0')
      const hours = String(d.getHours()).padStart(2, '0')
      const minutes = String(d.getMinutes()).padStart(2, '0')
      return `${year}-${month}-${day} ${hours}:${minutes}`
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
.icon-text { font-size: 40rpx; line-height: 1; }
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

.filter-tabs {
  display: flex;
  gap: 16rpx;
  margin-top: 20rpx;
  overflow-x: auto;
}

.filter-tabs::-webkit-scrollbar {
  display: none;
}

.tab-item {
  padding: 12rpx 32rpx;
  border-radius: 9999px;
  font-size: 24rpx;
  font-weight: 500;
  background-color: #f1f5f9;
  color: #64748b;
  white-space: nowrap;
  transition: all 0.2s;
}

.tab-item.active {
  background: linear-gradient(135deg, #0ea5e9, #2563eb);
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

.product-list {
  margin-top: 20rpx;
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.product-card {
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

.product-icon-box {
  width: 76rpx;
  height: 76rpx;
  border-radius: 22rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  background: linear-gradient(135deg, #dbeafe, #bfdbfe);
  color: #2563eb;
}

.product-info {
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

.product-sub {
  font-size: 24rpx;
  color: #94a3b8;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.type-badge {
  padding: 6rpx 20rpx;
  border-radius: 999rpx;
  flex-shrink: 0;
}

.type-purchase { background: #dcfce7; }
.type-production { background: #fef3c7; }
.type-return { background: #ede9fe; }

.type-text {
  font-size: 22rpx;
  font-weight: 600;
}

.type-purchase .type-text { color: #166534; }
.type-production .type-text { color: #92400e; }
.type-return .type-text { color: #6b21a8; }

.status-badge {
  padding: 6rpx 20rpx;
  border-radius: 999rpx;
  flex-shrink: 0;
}

.status-draft { background: #f1f5f9; }
.status-confirmed { background: #dbeafe; }
.status-canceled { background: #fee2e2; }

.status-text {
  font-size: 22rpx;
  font-weight: 600;
}

.status-draft .status-text { color: #64748b; }
.status-confirmed .status-text { color: #1d4ed8; }
.status-canceled .status-text { color: #dc2626; }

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

.date-icon-text {
  font-size: 26rpx;
  line-height: 1;
}

.date-text {
  font-size: 24rpx;
  color: #94a3b8;
}

.action-group {
  display: flex;
  align-items: center;
  gap: 24rpx;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 4rpx;
}

.action-btn.edit {
  color: #2563eb;
}

.action-btn.delete {
  color: #ef4444;
}

.delete .action-text {
  color: #ef4444;
}

.action-text {
  font-size: 24rpx;
  font-weight: 500;
  color: #64748b;
}

.edit .action-text {
  color: #2563eb;
}

.arrow-icon-text {
  font-size: 32rpx;
  color: #94a3b8;
  line-height: 1;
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

.product-card-active {
  opacity: 0.9;
  transform: scale(0.98);
}
</style>
