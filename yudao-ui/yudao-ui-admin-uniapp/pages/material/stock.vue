<template>
  <view class="page-container">
    <view class="nav-header">
      <view class="status-bar"></view>
      <view class="nav-bar">
        <view class="nav-arrow" hover-class="nav-arrow-hover" @click="goBack">
          <text class="arrow-text">‹</text>
        </view>
        <text class="nav-title">材料列表</text>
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
      refresher-enabled
      :refresher-triggered="isRefreshing"
      @refresherrefresh="onRefresh"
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
              placeholder="搜索材料名称"
              placeholder-class="search-placeholder"
              confirm-type="search"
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

        <view class="material-list">
          <view
            v-for="item in materialList"
            :key="item.id"
            class="material-card"
            :class="{ 'card-zero-stock': isZeroStock(item) }"
          >
            <view class="card-top">
              <view class="card-top-left">
                <view class="material-icon-box" :class="isZeroStock(item) ? 'icon-inactive' : 'icon-active'">
                  <text class="material-icon-text">🧱</text>
                </view>
                <view class="material-info">
                  <view class="name-row">
                    <view class="name-row-left">
                      <view class="type-tag" :class="item.materialType === 1 ? 'tag-primary' : 'tag-muted'">
                        <text class="tag-text">{{ item.materialType === 1 ? '主材' : '辅材' }}</text>
                      </view>
                      <text class="material-name" :class="{ 'name-muted': isZeroStock(item) }">{{ item.name }}</text>
                    </view>
                  </view>
                  <view class="spec-row">
                    <text class="spec-text" :class="{ 'spec-muted': isZeroStock(item) }">规格: {{ formatSpec(item) }}</text>
                  </view>
                </view>
              </view>
              <view class="stock-info">
                <text class="stock-label">库存</text>
                <text class="stock-qty" :class="{ 'stock-qty-zero': isZeroStock(item) }">
                  {{ formatStockDisplay(item.stockQty) }}
                </text>
              </view>
            </view>
          </view>
        </view>

        <view class="empty-state" v-if="!loading && materialList.length === 0">
          <view class="empty-icon-wrap">
            <text class="empty-icon-text">🧱</text>
          </view>
          <text class="empty-title">暂无材料数据</text>
          <text class="empty-sub">可通过顶部搜索框筛选材料库存</text>
        </view>

        <view class="load-indicator" v-if="materialList.length > 0">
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
  </view>
</template>

<script>
import { getMaterialPage } from '@/api/wms/material'

export default {
  data() {
    return {
      searchQuery: '',
      materialList: [],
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
  methods: {
    goBack() {
      const pages = getCurrentPages()
      if (pages.length > 1) {
        uni.navigateBack()
      } else {
        uni.reLaunch({
          url: '/pages/index'
        })
      }
    },

    formatSpec(item) {
      const specs = []
      if (item.spec1) specs.push(item.spec1)
      if (item.spec2) specs.push(item.spec2)
      if (item.spec3) specs.push(item.spec3)
      return specs.length > 0 ? specs.join(' * ') : '-'
    },

    isZeroStock(item) {
      return !item.stockQty || Number(item.stockQty) === 0
    },

    formatStockDisplay(value) {
      if (value === null || value === undefined) return '0'
      const num = Number(value)
      if (Number.isNaN(num)) return '0'
      if (Number.isInteger(num)) return num.toLocaleString()
      return parseFloat(num.toFixed(3)).toLocaleString()
    },

    async loadData() {
      if (this.loading) return
      this.loading = true

      try {
        const params = {
          pageNo: this.pageNo,
          pageSize: this.pageSize,
          status: 1
        }
        if (this.searchQuery) {
          params.name = this.searchQuery
        }

        const res = await getMaterialPage(params)
        const data = res.data || res || {}
        const list = data.list || data.rows || []

        if (this.pageNo === 1) {
          this.materialList = list
        } else {
          this.materialList = this.materialList.concat(list)
        }

        this.total = data.total || 0
        this.noMore = this.materialList.length >= this.total
      } catch (error) {
        console.error('加载材料列表失败:', error)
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

.material-list {
  margin-top: 20rpx;
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.material-card {
  background: #ffffff;
  border-radius: 24rpx;
  padding: 28rpx;
  box-shadow: 0 2rpx 16rpx rgba(0, 0, 0, 0.04);
}

.card-zero-stock {
  opacity: 0.72;
}

.card-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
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
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.material-icon-text {
  font-size: 40rpx;
}

.icon-active {
  background: linear-gradient(135deg, #fef3c7, #fde68a);
}

.icon-inactive {
  background: linear-gradient(135deg, #f1f5f9, #e2e8f0);
}

.material-info {
  display: flex;
  flex-direction: column;
  gap: 8rpx;
  min-width: 0;
  flex: 1;
}

.name-row {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 20rpx;
}

.name-row-left {
  display: flex;
  align-items: center;
  gap: 12rpx;
  min-width: 0;
  flex: 1;
}

.type-tag {
  padding: 6rpx 18rpx;
  border-radius: 999rpx;
  flex-shrink: 0;
}

.tag-primary {
  background: #dbeafe;
}

.tag-muted {
  background: #f1f5f9;
}

.tag-text {
  font-size: 22rpx;
  font-weight: 600;
}

.tag-primary .tag-text {
  color: #1d4ed8;
}

.tag-muted .tag-text {
  color: #64748b;
}

.material-name {
  font-size: 30rpx;
  font-weight: 700;
  color: #0f172a;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.name-muted {
  color: #64748b;
}

.spec-row {
  display: flex;
  align-items: center;
  padding-left: 0;
  min-width: 0;
}

.spec-text {
  font-size: 24rpx;
  color: #94a3b8;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.spec-muted {
  color: #cbd5e1;
}

.stock-info {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4rpx;
  flex-shrink: 0;
}

.stock-label {
  font-size: 22rpx;
  color: #94a3b8;
}

.stock-qty {
  font-size: 32rpx;
  font-weight: 800;
  color: #0ea5e9;
}

.stock-qty-zero {
  color: #94a3b8;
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

.empty-icon-text {
  font-size: 48rpx;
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

.load-text {
  font-size: 24rpx;
  color: #94a3b8;
}

.loading-dots {
  display: flex;
  gap: 8rpx;
  .dot {
    width: 8rpx;
    height: 8rpx;
    background: #94a3b8;
    border-radius: 50%;
    animation: bounce 1.4s ease-in-out infinite;
    &:nth-child(1) { animation-delay: 0s; }
    &:nth-child(2) { animation-delay: 0.2s; }
    &:nth-child(3) { animation-delay: 0.4s; }
  }
}

@keyframes bounce {
  0%, 80%, 100% { transform: scale(0.6); opacity: 0.5; }
  40% { transform: scale(1); opacity: 1; }
}

.bottom-spacer {
  height: 100rpx;
}
</style>