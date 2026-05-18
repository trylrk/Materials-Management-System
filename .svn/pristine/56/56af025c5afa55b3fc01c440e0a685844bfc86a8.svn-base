<template>
  <view class="page-container">
    <view class="nav-header">
      <view class="status-bar"></view>
      <view class="nav-bar">
        <view class="nav-arrow" hover-class="nav-arrow-hover" @click="handleBack">
          <text class="arrow-text">‹</text>
        </view>
        <text class="nav-title">工具借用记录</text>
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
              placeholder="搜索工具名称"
              placeholder-class="search-placeholder"
              @confirm="handleSearch"
            />
            <picker mode="selector" :value="returnedIndex" :range="returnedOptions" range-key="label" @change="onReturnedChange">
              <view class="picker-value">
                <text>{{ selectedReturnedLabel }}</text>
                <text class="picker-arrow">›</text>
              </view>
            </picker>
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
            v-for="item in borrowList"
            :key="item.id"
            hover-class="record-card-hover"
          >
            <view class="card-top">
              <view class="card-top-left">
                <view class="tool-icon-box" :class="Number(item.returned) === 1 ? 'icon-returned' : 'icon-borrowing'">
                  <text class="icon-text">🔧</text>
                </view>
                <view class="tool-info">
                  <text class="tool-name">{{ item.toolName || ('工具#' + item.toolId) }}</text>
                  <text class="tool-sub">借用数量：{{ item.borrowNum || 0 }}</text>
                </view>
              </view>
              <view class="status-badge" :class="Number(item.returned) === 1 ? 'badge-returned' : 'badge-borrowing'">
                <text class="status-badge-text">{{ Number(item.returned) === 1 ? '已归还' : '未归还' }}</text>
              </view>
            </view>

            <view class="card-meta">
              <view class="meta-row">
                <view class="meta-item">
                  <text class="meta-label">项目</text>
                  <text class="meta-value">{{ getProjectName(item.projectId) }}</text>
                </view>
                <view class="meta-item">
                  <text class="meta-label">借用人</text>
                  <text class="meta-value">{{ userName }}</text>
                </view>
              </view>
              <view class="meta-row">
                <view class="meta-item">
                  <text class="meta-label">借用时间</text>
                  <text class="meta-value">{{ formatTime(item.borrowTime) }}</text>
                </view>
                <view class="meta-item" v-if="Number(item.returned) === 1">
                  <text class="meta-label">归还时间</text>
                  <text class="meta-value">{{ formatTime(item.returnTime) }}</text>
                </view>
              </view>
              <view class="meta-row" v-if="item.remark">
                <view class="meta-item meta-full">
                  <text class="meta-label">备注</text>
                  <text class="meta-value">{{ item.remark }}</text>
                </view>
              </view>
            </view>

            <view class="card-footer" v-if="Number(item.returned) !== 1">
              <view class="return-btn" hover-class="return-btn-hover" @click="goReturn(item)" v-if="hasPerm(PERM.WMS_TOOL_LOAN_RETURN)">
                <text class="return-icon-text">↩</text>
                <text class="return-btn-text">归还</text>
              </view>
            </view>
          </view>
        </view>

        <view class="empty-state" v-if="!loading && borrowList.length === 0">
          <view class="empty-icon-wrap">
            <text class="empty-icon-text">📋</text>
          </view>
          <text class="empty-title">暂无借还记录</text>
          <text class="empty-sub">点击右下角 + 新建借用</text>
        </view>

        <view class="load-indicator" v-if="borrowList.length > 0">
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

    <view class="fab" hover-class="fab-hover" @click="goBorrow" v-if="hasPerm(PERM.WMS_TOOL_LOAN_CREATE)">
      <text class="fab-text">+</text>
    </view>
  </view>
</template>

<script>
import { getToolBorrowPage } from '@/api/wms/toolBorrow.js'
import { getProjectSimpleList } from '@/api/wms/project.js'
import store from '@/store'
import { hasPerm } from '@/utils/permission'
import PERM from '@/utils/perm'

export default {
  data() {
    return {
      hasPerm: hasPerm,
      PERM: PERM,
      searchQuery: '',
      borrowList: [],
      loading: false,
      isRefreshing: false,
      noMore: false,
      pageNo: 1,
      pageSize: 10,
      total: 0,
      projectOptions: [],
      userName: '',
      returnedOptions: [
        { label: '全部', value: undefined },
        { label: '未归还', value: 0 },
        { label: '已归还', value: 1 }
      ],
      returnedIndex: 0,
      selectedReturnedLabel: '全部',
      returned: undefined
    }
  },
  onShow() {
    this.loadProjectOptions()
    this.loadUserInfo()
    this.onRefresh()
  },
  methods: {
    handleBack() {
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
    loadUserInfo() {
      const userInfo = store.state.user
      this.userName = userInfo.name || userInfo.nickname || '-'
    },
    getProjectName(projectId) {
      if (!projectId) return '-'
      const project = this.projectOptions.find(p => String(p.id) === String(projectId))
      return project ? project.name : '-'
    },
    async loadProjectOptions() {
      try {
        const res = await getProjectSimpleList()
        const projects = res.data || res || []
        this.projectOptions = projects
      } catch (error) {
        console.error('加载项目列表失败:', error)
      }
    },
    goBorrow() {
      uni.navigateTo({ url: '/pages/tool/borrow' })
    },
    goReturn(item) {
      uni.navigateTo({ url: `/pages/tool/returnForm?id=${item.id}` })
    },
    onReturnedChange(e) {
      this.returnedIndex = e.detail.value
      this.selectedReturnedLabel = this.returnedOptions[e.detail.value].label
      this.returned = this.returnedOptions[e.detail.value].value
    },
    async loadData() {
      if (this.loading) return
      this.loading = true
      try {
        const params = {
          pageNo: this.pageNo,
          pageSize: this.pageSize,
          toolName: this.searchQuery || undefined,
          returned: this.returned
        }
        const res = await getToolBorrowPage(params)
        const data = res.data || res || {}
        const list = data.list || data.rows || []
        if (this.pageNo === 1) {
          this.borrowList = list
        } else {
          this.borrowList = this.borrowList.concat(list)
        }
        this.borrowList = this.borrowList.sort((a, b) => {
          if (a.returned !== b.returned) return a.returned - b.returned
          return new Date(b.borrowTime).getTime() - new Date(a.borrowTime).getTime()
        })
        this.total = data.total || 0
        this.noMore = this.borrowList.length >= this.total
      } catch (error) {
        console.error('加载借还记录失败:', error)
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
    handleReset() {
      this.searchQuery = ''
      this.returnedIndex = 0
      this.selectedReturnedLabel = '全部'
      this.returned = undefined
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

.icon-xs { width: 28rpx; height: 28rpx; }
.icon-sm { width: 36rpx; height: 36rpx; }
.icon-md { width: 56rpx; height: 56rpx; }
.icon-text { font-size: 40rpx; line-height: 1; }
.return-icon-text { font-size: 32rpx; color: #ffffff; line-height: 1; }
.empty-icon-text { font-size: 80rpx; line-height: 1; }
.picker-arrow { font-size: 50rpx; color: #94a3b8; line-height: 1; }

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

.picker-value {
  display: flex;
  align-items: center;
  padding: 12rpx 20rpx;
  background-color: #ffffff;
  border: 2rpx solid #e2e8f0;
  border-radius: 16rpx;
  gap: 8rpx;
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

.record-card-hover {
  opacity: 0.85;
  transform: scale(0.98);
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

.tool-icon-box {
  width: 76rpx;
  height: 76rpx;
  border-radius: 22rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.icon-borrowing {
  background: linear-gradient(135deg, #e0f2fe, #bae6fd);
  color: #0284c7;
}

.icon-returned {
  background: linear-gradient(135deg, #f1f5f9, #e2e8f0);
  color: #94a3b8;
}

.tool-info {
  display: flex;
  flex-direction: column;
  gap: 4rpx;
  min-width: 0;
}

.tool-name {
  font-size: 30rpx;
  font-weight: 700;
  color: #0f172a;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.tool-sub {
  font-size: 24rpx;
  color: #94a3b8;
}

.status-badge {
  padding: 6rpx 20rpx;
  border-radius: 999rpx;
  flex-shrink: 0;
}

.badge-borrowing {
  background: #dbeafe;
}

.badge-returned {
  background: #f1f5f9;
}

.status-badge-text {
  font-size: 22rpx;
  font-weight: 600;
}

.badge-borrowing .status-badge-text {
  color: #1d4ed8;
}

.badge-returned .status-badge-text {
  color: #64748b;
}

.card-meta {
  padding-top: 20rpx;
  border-top: 1rpx solid #f1f5f9;
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.meta-row {
  display: flex;
  gap: 24rpx;
}

.meta-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4rpx;
}

.meta-full {
  flex: auto;
}

.meta-label {
  font-size: 22rpx;
  color: #94a3b8;
  font-weight: 600;
}

.meta-value {
  font-size: 26rpx;
  color: #475569;
  font-weight: 500;
}

.card-footer {
  margin-top: 20rpx;
  padding-top: 20rpx;
  border-top: 1rpx solid #f1f5f9;
  display: flex;
  justify-content: flex-end;
}

.return-btn {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 14rpx 32rpx;
  background: linear-gradient(135deg, #0ea5e9, #2563eb);
  border-radius: 999rpx;
}

.return-btn-hover {
  opacity: 0.8;
  transform: scale(0.96);
}

.return-btn-text {
  font-size: 26rpx;
  font-weight: 600;
  color: #ffffff;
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
</style>
