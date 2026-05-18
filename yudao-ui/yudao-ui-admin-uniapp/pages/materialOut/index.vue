<template>
  <view class="page-container">
    <view class="nav-header">
      <view class="status-bar"></view>
      <view class="nav-bar">
        <view class="nav-arrow" hover-class="nav-arrow-hover" @click="handleBack">
          <text class="arrow-text">‹</text>
        </view>
        <text class="nav-title">材料出库</text>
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
      @refresherrefresh="handleRefresh"
    >
      <view class="content-area">
        <view class="search-card">
          <view class="search-inner">
            <view class="search-icon-box">
              <text class="search-icon-text">🔍</text>
            </view>
            <input
              class="search-input"
              v-model="queryParams.outNo"
              placeholder="搜索材料出库单号、材料明细"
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
            :class="{ active: queryParams.bizStatus === undefined }"
            @click="handleTabChange(undefined)"
          >
            全部
          </view>
          <view
            class="tab-item"
            :class="{ active: queryParams.bizStatus === 0 }"
            @click="handleTabChange(0)"
          >
            草稿
          </view>
          <view
            class="tab-item"
            :class="{ active: queryParams.bizStatus === 1 }"
            @click="handleTabChange(1)"
          >
            完成
          </view>
          <view
            class="tab-item"
            :class="{ active: queryParams.bizStatus === 2 }"
            @click="handleTabChange(2)"
          >
            作废
          </view>
        </view>

        <view class="list-stats" v-if="total > 0">
          <view class="stat-chip">
            <text class="stat-chip-label">共</text>
            <text class="stat-chip-value">{{ total }}</text>
            <text class="stat-chip-label">条记录</text>
          </view>
        </view>

        <view class="data-list">
          <view
            v-for="item in list"
            :key="item.id"
            class="data-card"
            @click="handleDetail(item)"
            hover-class="card-hover"
          >
            <view class="card-top">
              <view class="card-top-left">
                <view class="material-icon-box" :class="[getStatusIconClass(item.bizStatus)]">
                  <text class="material-icon-text">📤</text>
                </view>
                <view class="card-info">
                  <text class="card-title">{{ item.outNo }}</text>
                  <text class="card-sub">{{ item.materialName || '加载中...' }}</text>
                </view>
              </view>
              <view class="status-badge" :class="[getStatusBadgeClass(item.bizStatus)]">
                <text class="status-badge-text">{{ getStatusLabel(item.bizStatus) }}</text>
              </view>
            </view>
            <view class="card-middle" v-if="item.projectName">
              <text class="middle-label">项目：</text>
              <text class="middle-value">{{ item.projectName }}</text>
            </view>
            <view class="card-footer">
              <text class="card-time">{{ formatDate(item.createTime) }}</text>
              <text class="card-detail-text">查看详情 ›</text>
            </view>
          </view>
        </view>

        <view class="empty-state" v-if="!loading && list.length === 0">
          <view class="empty-icon-wrap">
            <text class="empty-icon-text">📤</text>
          </view>
          <text class="empty-title">暂无出库记录</text>
          <text class="empty-sub">点击右下角 + 添加新记录</text>
        </view>

        <view class="load-indicator" v-if="list.length > 0">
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

    <view class="fab" hover-class="fab-hover" @click="handleAdd" v-if="hasAddPerm">
      <text class="fab-text">+</text>
    </view>
  </view>
</template>

<script>
import { getMaterialOutPage, getMaterialOut } from '@/api/wms/materialOut'
import { hasPerm } from '@/utils/permission'
import PERM from '@/utils/perm'
import { parseTime } from '@/utils/ruoyi'

export default {
  data() {
    return {
      hasPerm: hasPerm,
      PERM: PERM,
      list: [],
      loading: false,
      isRefreshing: false,
      noMore: false,
      queryParams: {
        pageNo: 1,
        pageSize: 10,
        outNo: '',
        bizStatus: undefined
      },
      total: 0
    }
  },
  computed: {
    hasAddPerm() {
      return hasPerm(PERM.WMS_MATERIAL_OUT_CREATE)
    }
  },
  onLoad() {
    this.loadData()
  },
  onShow() {
    if (uni.getStorageSync('refreshMaterialOutList')) {
      uni.removeStorageSync('refreshMaterialOutList')
      this.loadData()
    }
  },
  methods: {
    handleBack() {
      uni.navigateBack()
    },
    async loadData() {
      if (this.loading) return
      this.loading = true
      try {
        const res = await getMaterialOutPage(this.queryParams)
        const data = res.data || res
        const newList = data.list || []

        if (this.queryParams.pageNo === 1) {
          this.list = newList.map(it => ({ ...it, materialName: '' }))
        } else {
          this.list = [...this.list, ...newList.map(it => ({ ...it, materialName: '' }))]
        }

        newList.forEach(item => {
          this.resolveMaterialName(item)
        })

        this.total = data.total || 0
        this.noMore = this.list.length >= this.total
      } catch (e) {
        console.error('加载失败:', e)
        uni.showToast({ title: '加载失败', icon: 'none' })
      } finally {
        this.loading = false
        this.isRefreshing = false
      }
    },
    async resolveMaterialName(item) {
      try {
        const res = await getMaterialOut(item.id)
        const details = res.data || res
        const listItem = this.list.find(li => li.id === item.id)
        if (!listItem) return

        if (details.items && details.items.length > 0) {
          const names = details.items.map(it => it.materialName).filter(Boolean)
          listItem.materialName = names.join(', ')
        } else {
          listItem.materialName = '无明细'
        }
      } catch (e) {
        const listItem = this.list.find(li => li.id === item.id)
        if (listItem) listItem.materialName = '获取失败'
      }
    },
    handleSearch() {
      this.queryParams.pageNo = 1
      this.list = []
      this.noMore = false
      this.loadData()
    },
    handleRefresh() {
      this.isRefreshing = true
      this.queryParams.pageNo = 1
      this.noMore = false
      this.loadData()
    },
    loadMore() {
      if (this.noMore || this.loading) return
      this.queryParams.pageNo++
      this.loadData()
    },
    handleTabChange(status) {
      this.queryParams.bizStatus = status
      this.handleSearch()
    },
    handleDetail(item) {
      uni.navigateTo({ url: `./detail?id=${item.id}` })
    },
    handleAdd() {
      uni.navigateTo({ url: `./form` })
    },
    getStatusLabel(status) {
      const map = { 0: '草稿', 1: '完成', 2: '已作废' }
      return map[status] || '未知'
    },
    getStatusIconClass(status) {
      const map = { 0: 'icon-draft', 1: 'icon-confirmed', 2: 'icon-cancelled' }
      return map[status] || ''
    },
    getStatusBadgeClass(status) {
      const map = { 0: 'badge-draft', 1: 'badge-confirmed', 2: 'badge-cancelled' }
      return map[status] || ''
    },
    formatDate(date) {
      if (!date) return '-'
      return parseTime(date, '{y}-{m}-{d} {h}:{i}')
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
  background-color: #ffffff;
  color: #64748b;
  white-space: nowrap;
}

.tab-item.active {
  background: linear-gradient(135deg, #0ea5e9, #2563eb);
  color: #ffffff;
  box-shadow: 0 4rpx 12rpx rgba(14, 165, 233, 0.3);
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

.data-list {
  display: flex;
  flex-direction: column;
  width: 100%;
  margin-top: 20rpx;
  overflow: visible;
}

.data-card {
  display: block;
  position: relative;
  width: 100%;
  background-color: #ffffff;
  border-radius: 24rpx;
  padding: 28rpx;
  box-shadow: 0 2rpx 16rpx rgba(0, 0, 0, 0.04);
  box-sizing: border-box;
  margin-bottom: 20rpx;
  min-height: 100rpx;
  overflow: hidden;
  z-index: 1;
}

.data-card:last-child {
  margin-bottom: 0;
}

.card-hover {
  opacity: 0.9;
  transform: scale(0.98);
}

.card-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 16rpx;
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

.icon-draft {
  background: linear-gradient(135deg, #f1f5f9, #e2e8f0);
}

.icon-confirmed {
  background: linear-gradient(135deg, #d1fae5, #a7f3d0);
}

.icon-cancelled {
  background: linear-gradient(135deg, #fee2e2, #fecaca);
}

.card-info {
  display: flex;
  flex-direction: column;
  gap: 6rpx;
  min-width: 0;
  flex: 1;
}

.card-title {
  font-size: 30rpx;
  font-weight: 700;
  color: #0f172a;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-sub {
  font-size: 24rpx;
  color: #64748b;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-middle {
  display: flex;
  align-items: center;
  padding: 12rpx 16rpx;
  background: #f8fafc;
  border-radius: 12rpx;
  margin-bottom: 16rpx;
}

.middle-label {
  font-size: 22rpx;
  color: #94a3b8;
}

.middle-value {
  font-size: 24rpx;
  color: #475569;
  font-weight: 500;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.status-badge {
  padding: 6rpx 20rpx;
  border-radius: 999rpx;
  flex-shrink: 0;
}

.badge-draft { background: #f1f5f9; }
.badge-confirmed { background: #dcfce7; }
.badge-cancelled { background: #fee2e2; }

.status-badge-text {
  font-size: 22rpx;
  font-weight: 600;
}

.badge-draft .status-badge-text { color: #64748b; }
.badge-confirmed .status-badge-text { color: #166534; }
.badge-cancelled .status-badge-text { color: #991b1b; }

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 20rpx;
  border-top: 1rpx solid #f8fafc;
}

.card-time {
  font-size: 22rpx;
  color: #94a3b8;
}

.card-detail-text {
  font-size: 24rpx;
  font-weight: 600;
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
  z-index: 1000;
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
</style>