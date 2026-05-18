<template>
  <view class="page-container">
    <view class="nav-header">
      <view class="status-bar"></view>
      <view class="nav-bar">
        <view class="nav-arrow" hover-class="nav-arrow-hover" @click="handleBack">
          <text class="arrow-text">‹</text>
        </view>
        <text class="nav-title">工具列表</text>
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
            <view class="search-btn" hover-class="search-btn-hover" @click="handleSearch">
              <text class="search-btn-text">搜索</text>
            </view>
          </view>
        </view>

        <view class="list-stats" v-if="total > 0">
          <view class="stat-chip">
            <text class="stat-chip-label">共</text>
            <text class="stat-chip-value">{{ total }}</text>
            <text class="stat-chip-label">件工具</text>
          </view>
        </view>

        <view class="tool-list">
          <view
            class="tool-card"
            v-for="item in toolList"
            :key="item.id"
          >
            <view class="card-top">
              <view class="card-top-left">
                <view class="tool-icon-box" :class="Number(item.status) === 1 ? 'icon-active' : 'icon-inactive'">
                  <text class="tool-icon-text">🔧</text>
                </view>
                <view class="tool-info">
                  <text class="tool-name">{{ item.toolName }}</text>
                  <view class="specs-row" v-if="item.spec1 || item.spec2 || item.spec3">
                    <text class="specs-text">{{ [item.spec1, item.spec2, item.spec3].filter(s => s).join(' * ') }}</text>
                  </view>
                </view>
              </view>
              <view class="status-badge" :class="Number(item.status) === 1 ? 'badge-active' : 'badge-inactive'">
                <text class="status-badge-text">{{ Number(item.status) === 1 ? '启用' : '禁用' }}</text>
              </view>
            </view>

            <view class="card-stats">
              <view class="stat-block">
                <text class="stat-num">{{ (item.stockNum || 0) + (item.borrowedNum || 0) }}</text>
                <text class="stat-desc">总数</text>
              </view>
              <view class="stat-divider"></view>
              <view class="stat-block">
                <text class="stat-num num-borrowed">{{ item.borrowedNum || 0 }}</text>
                <text class="stat-desc">借出</text>
              </view>
              <view class="stat-divider"></view>
              <view class="stat-block">
                <text class="stat-num num-remain">{{ item.stockNum || 0 }}</text>
                <text class="stat-desc">剩余</text>
              </view>
            </view>

            <view class="card-actions">
              <view class="action-btn-primary" hover-class="action-btn-hover" @click="handleToggleStatus(item)" v-if="hasPerm(PERM.WMS_TOOL_UPDATE)">
                <text class="action-icon-text">{{ Number(item.status) === 1 ? '⛔' : '✓' }}</text>
                <text class="action-btn-text">{{ Number(item.status) === 1 ? '禁用' : '启用' }}</text>
              </view>
              <view class="action-btn-primary action-btn-blue" hover-class="action-btn-hover" @click="goToolForm(item.id)" v-if="hasPerm(PERM.WMS_TOOL_UPDATE)">
                <text class="action-icon-text">✏</text>
                <text class="action-btn-text">编辑</text>
              </view>
              <view class="action-btn-primary action-btn-red" hover-class="action-btn-hover" @click="handleDelete(item)" v-if="hasPerm(PERM.WMS_TOOL_DELETE)">
                <text class="action-icon-text">✕</text>
                <text class="action-btn-text">删除</text>
              </view>
            </view>
          </view>
        </view>

        <view class="empty-state" v-if="!loading && toolList.length === 0">
          <view class="empty-icon-wrap">
            <text class="empty-icon-text">🔧</text>
          </view>
          <text class="empty-title">暂无工具数据</text>
          <text class="empty-sub">点击右下角 + 添加新工具</text>
        </view>

        <view class="load-indicator" v-if="toolList.length > 0">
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

    <view class="fab" hover-class="fab-hover" @click="goToolForm()" v-if="hasPerm(PERM.WMS_TOOL_CREATE)">
      <text class="fab-text">+</text>
    </view>
  </view>
</template>

<script>
import { getToolsPage, updateTools, deleteTools } from '@/api/wms/tools.js'
import { hasPerm } from '@/utils/permission'
import PERM from '@/utils/perm'

export default {
  data() {
    return {
      hasPerm: hasPerm,
      PERM: PERM,
      searchQuery: '',
      toolList: [],
      loading: false,
      isRefreshing: false,
      noMore: false,
      pageNo: 1,
      pageSize: 10,
      total: 0
    }
  },
  onShow() {
    this.onRefresh()
  },
  methods: {
    handleBack() {
      uni.navigateBack()
    },
    goToolForm(id) {
      const query = id ? `?id=${id}` : ''
      uni.navigateTo({ url: `/pages/tool/toolForm${query}` })
    },
    async handleToggleStatus(item) {
      const newStatus = Number(item.status) === 1 ? 0 : 1
      const tips = newStatus === 1 ? '启用成功' : '禁用成功'
      try {
        await updateTools({ id: item.id, status: newStatus })
        item.status = newStatus
        uni.showToast({ title: tips, icon: 'success' })
      } catch (error) {
        console.error('更新状态失败:', error)
        uni.showToast({ title: '操作失败', icon: 'none' })
      }
    },
    async handleDelete(item) {
      if (Number(item.borrowedNum || 0) > 0) {
        uni.showToast({ title: '仍有未归还数量，无法删除', icon: 'none' })
        return
      }
      uni.showModal({
        title: '确认删除',
        content: `确定要删除工具"${item.toolName}"吗？`,
        success: async (res) => {
          if (res.confirm) {
            try {
              await deleteTools(item.id)
              const index = this.toolList.findIndex(t => t.id === item.id)
              if (index !== -1) {
                this.toolList.splice(index, 1)
              }
              this.total = Math.max(0, this.total - 1)
              uni.showToast({ title: '删除成功', icon: 'success' })
            } catch (error) {
              console.error('删除失败:', error)
              uni.showToast({ title: '删除失败', icon: 'none' })
            }
          }
        }
      })
    },
    async loadData() {
      if (this.loading) return
      this.loading = true
      try {
        const params = {
          pageNo: this.pageNo,
          pageSize: this.pageSize,
          toolName: this.searchQuery || undefined
        }
        const res = await getToolsPage(params)
        const data = res.data || res || {}
        const list = data.list || data.rows || []
        if (this.pageNo === 1) {
          this.toolList = list
        } else {
          this.toolList = this.toolList.concat(list)
        }
        this.total = data.total || 0
        this.noMore = this.toolList.length >= this.total
      } catch (error) {
        console.error('加载工具列表失败:', error)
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
.tool-icon-text { font-size: 40rpx; line-height: 1; }
.action-icon-text { font-size: 28rpx; color: #ffffff; line-height: 1; margin-right: 8rpx; }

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

.tool-list {
  margin-top: 20rpx;
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.tool-card {
  background: #ffffff;
  border-radius: 24rpx;
  padding: 28rpx;
  box-shadow: 0 2rpx 16rpx rgba(0, 0, 0, 0.04);
}

.card-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 24rpx;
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

.tool-icon-img {
  width: 56rpx;
  height: 56rpx;
}

.icon-active {
  background: linear-gradient(135deg, #d1fae5, #a7f3d0);
  color: #059669;
}

.icon-inactive {
  background: linear-gradient(135deg, #f1f5f9, #e2e8f0);
  color: #94a3b8;
}

.tool-info {
  display: flex;
  flex-direction: column;
  gap: 6rpx;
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

.specs-row {
  display: flex;
  align-items: center;
}

.specs-text {
  font-size: 24rpx;
  color: #94a3b8;
}

.status-badge {
  padding: 6rpx 20rpx;
  border-radius: 999rpx;
  flex-shrink: 0;
}

.badge-active { background: #dcfce7; }
.badge-inactive { background: #f1f5f9; }

.status-badge-text {
  font-size: 22rpx;
  font-weight: 600;
}

.badge-active .status-badge-text { color: #166534; }
.badge-inactive .status-badge-text { color: #64748b; }

.card-stats {
  display: flex;
  align-items: center;
  background-color: #f8fafc;
  border-radius: 16rpx;
  padding: 20rpx 0;
  margin-bottom: 20rpx;
}

.stat-block {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6rpx;
}

.stat-num {
  font-size: 32rpx;
  font-weight: 800;
  color: #0f172a;
}

.num-borrowed { color: #0ea5e9; }
.num-remain { color: #059669; }

.stat-desc {
  font-size: 22rpx;
  color: #94a3b8;
  font-weight: 600;
}

.stat-divider {
  width: 1rpx;
  height: 48rpx;
  background-color: #e2e8f0;
}

.card-actions {
  display: flex;
  align-items: center;
  gap: 16rpx;
  padding-top: 20rpx;
  border-top: 1rpx solid #f1f5f9;
}

.action-btn-primary {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  padding: 16rpx 0;
  border-radius: 999rpx;
  background: linear-gradient(135deg, #f59e0b, #d97706);
}

.action-btn-blue {
  background: linear-gradient(135deg, #0ea5e9, #2563eb);
}

.action-btn-red {
  background: linear-gradient(135deg, #ef4444, #dc2626);
}

.action-btn-hover {
  opacity: 0.8;
  transform: scale(0.96);
}

.action-btn-text {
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
