<template>
  <view class="page-container">
    <view class="header-box">
      <view class="status-bar"></view>
      <view class="header-content">
        <view class="nav-arrow" hover-class="nav-arrow-hover" @click="handleBack">
          <text class="arrow-text">‹</text>
        </view>
        <text class="header-title">出库审核</text>
        <view class="nav-placeholder"></view>
      </view>
      <view class="header-wave">
        <view class="wave-fill"></view>
      </view>

      <view class="search-section">
        <view class="search-input-wrap">
          <input
            class="header-search-input"
            type="text"
            v-model="queryParams.outNo"
            placeholder="搜索项目出库单号"
            @confirm="handleSearch"
          />
        </view>
      </view>

      <view class="tabs-area">
        <scroll-view scroll-x class="tabs-scroll" :show-scrollbar="false">
          <view class="tab-pill" :class="{ active: queryParams.bizStatus === undefined }" @click="handleTabChange(undefined)">全部</view>
          <view class="tab-pill" :class="{ active: queryParams.bizStatus === 0 }" @click="handleTabChange(0)">草稿</view>
          <view class="tab-pill" :class="{ active: queryParams.bizStatus === 1 }" @click="handleTabChange(1)">待审核</view>
          <view class="tab-pill" :class="{ active: queryParams.bizStatus === 2 }" @click="handleTabChange(2)">已审核</view>
          <view class="tab-pill" :class="{ active: queryParams.bizStatus === 3 }" @click="handleTabChange(3)">已驳回</view>
        </scroll-view>
      </view>
    </view>

    <scroll-view
      scroll-y
      class="list-main"
      @scrolltolower="loadMore"
      refresher-enabled
      :refresher-triggered="isRefreshing"
      @refresherrefresh="handleRefresh"
    >
      <view class="list-inner">
        <view
          v-for="item in list"
          :key="item.id"
          class="data-card"
          hover-class="card-hover"
          @click="handleDetail(item)"
        >
          <view class="card-body">
            <view class="order-header">
              <view class="meta-info">
                <text class="detail-label uppercase">项目出库单号</text>
                <text class="order-no">{{ item.outNo }}</text>
              </view>
              <view :class="['mini-status', getStatusClass(item.bizStatus)]">
                {{ getStatusLabel(item.bizStatus) }}
              </view>
            </view>

            <view class="project-info">
              <view class="project-row">
                <text class="project-name">{{ item.projectName || '-' }}</text>
                <text class="project-code">{{ item.projectCode || '-' }}</text>
              </view>
              <text class="summary-text">{{ getItemSummary(item) }}</text>
            </view>

            <view class="card-footer">
              <view class="footer-left">
                <text class="footer-time">{{ formatDate(item.createTime) }}</text>
              </view>
              <view class="footer-right" @click.stop>
                <view class="footer-btn btn-light" @click="handleDetail(item)">
                  <text>明细</text>
                </view>
                <view v-if="item.bizStatus === 0" class="footer-btn btn-light" @click="handleEdit(item)">
                  <text>编辑</text>
                </view>
                <view v-if="item.bizStatus === 0" class="footer-btn btn-primary" @click="handleSubmit(item)">
                  <text>提交</text>
                </view>
                <view v-if="item.bizStatus === 1 && hasAuditPerm" class="footer-btn btn-primary" @click="handleAudit(item)">
                  <text>审核</text>
                </view>
                <view v-if="item.bizStatus === 0" class="footer-btn btn-danger" @click="handleDelete(item)">
                  <text>删除</text>
                </view>
              </view>
            </view>
          </view>
        </view>

        <view v-if="list.length === 0 && !loading" class="empty-placeholder">
          <text class="placeholder-msg">暂无项目出库单数据</text>
        </view>

        <view class="load-indicator" v-if="loading">
          <view class="dot-loader"></view>
          <text>加载中...</text>
        </view>

        <view class="load-indicator" v-if="noMore && list.length > 0">
          <text>没有更多数据了</text>
        </view>
      </view>
    </scroll-view>

    <view v-if="actionLoading" class="action-loading-mask">
      <view class="action-loading-card">
        <view class="dot-loader"></view>
        <text class="action-loading-text">{{ actionLoadingText }}</text>
      </view>
    </view>
  </view>
</template>

<script>
import {
  deleteProjectOut,
  getProjectOutPage,
  submitProjectOut
} from '@/api/wms/projectOut'
import { hasAnyPerm } from '@/utils/permission'
import PERM from '@/utils/perm'
import { parseTime } from '@/utils/ruoyi'

export default {
  data() {
    return {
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
      total: 0,
      actionLoading: false,
      actionLoadingText: '处理中...'
    }
  },
  computed: {
    hasAuditPerm() {
      return hasAnyPerm([PERM.WMS_PROJECT_OUT_APPROVE, PERM.WMS_PROJECT_OUT_REJECT])
    }
  },
  onLoad() {
    this.handleSearch()
  },
  onShow() {
    if (uni.getStorageSync('refreshProjectOutList')) {
      uni.removeStorageSync('refreshProjectOutList')
      this.handleSearch()
    }
  },
  methods: {
    sortPendingFirst(rows) {
      return (rows || [])
        .map((item, index) => ({ item, index }))
        .sort((a, b) => {
          const aPriority = a.item.bizStatus === 1 ? 0 : 1
          const bPriority = b.item.bizStatus === 1 ? 0 : 1
          return aPriority - bPriority || a.index - b.index
        })
        .map(({ item }) => item)
    },
    handleBack() {
      uni.navigateBack()
    },
    async loadData() {
      if (this.loading) {
        return
      }
      this.loading = true
      try {
        const res = await getProjectOutPage(this.queryParams)
        const data = res.data || res || {}
        const newList = this.sortPendingFirst(data.list || [])
        if (this.queryParams.pageNo === 1) {
          this.list = newList
        } else {
          this.list = this.list.concat(newList)
        }
        this.total = data.total || 0
        this.noMore = this.list.length >= this.total
      } catch (error) {
        uni.showToast({ title: '加载失败', icon: 'none' })
      } finally {
        this.loading = false
        this.isRefreshing = false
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
      this.handleSearch()
    },
    loadMore() {
      if (this.noMore || this.loading) {
        return
      }
      this.queryParams.pageNo += 1
      this.loadData()
    },
    handleTabChange(status) {
      this.queryParams.bizStatus = status
      this.handleSearch()
    },
    handleDetail(item) {
      uni.navigateTo({
        url: `/pages/projectOut/detail?id=${item.id}`
      })
    },
    handleAudit(item) {
      uni.navigateTo({
        url: `/pages/projectOut/detail?id=${item.id}&mode=audit`
      })
    },
    handleEdit(item) {
      uni.navigateTo({
        url: `/pages/projectOut/form?id=${item.id}`
      })
    },
    async handleSubmit(item) {
      const confirmed = await this.showConfirm('提交审核', `确认提交项目出库单 ${item.outNo} 吗？`)
      if (!confirmed) {
        return
      }
      this.setActionLoading(true, '提交中...')
      try {
        await submitProjectOut(item.id)
        uni.showToast({ title: '提交成功', icon: 'success' })
        this.handleSearch()
      } catch (error) {
        uni.showToast({ title: (error && error.msg) || '提交失败', icon: 'none' })
      } finally {
        this.setActionLoading(false)
      }
    },
    async handleDelete(item) {
      const confirmed = await this.showConfirm('删除确认', `确认删除项目出库单 ${item.outNo} 吗？`)
      if (!confirmed) {
        return
      }
      this.setActionLoading(true, '删除中...')
      try {
        await deleteProjectOut(item.id)
        uni.showToast({ title: '删除成功', icon: 'success' })
        this.handleSearch()
      } catch (error) {
        uni.showToast({ title: (error && error.msg) || '删除失败', icon: 'none' })
      } finally {
        this.setActionLoading(false)
      }
    },
    setActionLoading(loading, text = '处理中...') {
      this.actionLoading = loading
      this.actionLoadingText = text
    },
    getStatusLabel(status) {
      const map = { 0: '草稿', 1: '待审核', 2: '已审核', 3: '已驳回' }
      return map[status] || '未知'
    },
    getStatusClass(status) {
      const map = {
        0: 's-draft',
        1: 's-pending',
        2: 's-approved',
        3: 's-rejected'
      }
      return map[status] || ''
    },
    getItemSummary(item) {
      if (!item.items || !item.items.length) {
        return '暂无出库明细'
      }
      return item.items.map((detail) => detail.itemName).filter(Boolean).join('、')
    },
    formatDate(date) {
      if (!date) {
        return '-'
      }
      return parseTime(date, '{y}-{m}-{d} {h}:{i}')
    },
    showConfirm(title, content) {
      return new Promise((resolve) => {
        uni.showModal({
          title,
          content,
          success: (res) => {
            resolve(res.confirm)
          }
        })
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.page-container {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background-color: #f1f5f9;
}

.header-box {
  background: linear-gradient(135deg, #0ea5e9 0%, #2563eb 100%);
  box-shadow: 0 12rpx 32rpx rgba(37, 99, 235, 0.22);
  z-index: 1000;
}

.status-bar {
  height: var(--status-bar-height);
  width: 100%;
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx 32rpx 16rpx;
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

.nav-placeholder {
  width: 72rpx;
}

.header-title {
  flex: 1;
  text-align: center;
  font-size: 34rpx;
  font-weight: 700;
  color: #ffffff;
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

.search-section {
  padding: 12rpx 28rpx 8rpx;
  background: #f1f5f9;
}

.search-input-wrap {
  display: flex;
  align-items: center;
  height: 88rpx;
  background: #ffffff;
  border-radius: 24rpx;
  padding: 0 24rpx;
  border: 1rpx solid #e2e8f0;
  box-shadow: 0 8rpx 24rpx rgba(15, 23, 42, 0.05);
}

.header-search-input {
  flex: 1;
  font-size: 28rpx;
  color: #1e293b;
}

.header-search-input::placeholder {
  color: #94a3b8;
}

.tabs-area {
  padding: 12rpx 28rpx 24rpx;
  background: #f1f5f9;
}

.tabs-scroll {
  white-space: nowrap;
  width: 100%;
}

.tab-pill {
  display: inline-block;
  margin-right: 16rpx;
  padding: 14rpx 28rpx;
  border-radius: 999rpx;
  background: #e2e8f0;
  color: #64748b;
  font-size: 24rpx;
  font-weight: 700;
}

.tab-pill.active {
  background: #ffffff;
  color: #2563eb;
  box-shadow: inset 0 0 0 2rpx rgba(37, 99, 235, 0.14);
}

.list-main {
  flex: 1;
  height: 0;
}

.list-inner {
  padding: 28rpx 28rpx 170rpx;
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.data-card {
  background: #ffffff;
  border-radius: 24rpx;
  box-shadow: 0 12rpx 30rpx rgba(15, 23, 42, 0.06);
  overflow: hidden;
}

.card-hover {
  transform: scale(0.98);
}

.card-body {
  padding: 28rpx;
}

.detail-label {
  font-size: 20rpx;
  font-weight: 700;
  color: #94a3b8;
  letter-spacing: 0.1em;
  margin-bottom: 8rpx;
  display: block;
}

.uppercase {
  text-transform: uppercase;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 20rpx;
}

.order-no {
  font-size: 32rpx;
  font-weight: 700;
  color: #0f172a;
  word-break: break-all;
}

.mini-status {
  padding: 6rpx 16rpx;
  border-radius: 10rpx;
  font-size: 20rpx;
  font-weight: 700;
  flex-shrink: 0;
}

.mini-status.s-draft { background-color: #f1f5f9; color: #64748b; }
.mini-status.s-pending { background-color: #fef3c7; color: #b45309; }
.mini-status.s-approved { background-color: #dcfce7; color: #166534; }
.mini-status.s-rejected { background-color: #fee2e2; color: #991b1b; }

.project-info {
  margin-top: 20rpx;
  padding: 20rpx;
  border-radius: 18rpx;
  background: #f8fafc;
}

.project-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 20rpx;
  margin-bottom: 10rpx;
}

.project-name {
  flex: 1;
  min-width: 0;
  font-size: 28rpx;
  font-weight: 700;
  color: #1e293b;
}

.project-code {
  font-size: 22rpx;
  color: #64748b;
}

.summary-text {
  display: block;
  font-size: 24rpx;
  color: #475569;
  line-height: 1.6;
  word-break: break-all;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 16rpx;
  padding-top: 24rpx;
}

.footer-left {
  display: flex;
  align-items: center;
}

.footer-time {
  font-size: 22rpx;
  font-weight: 500;
  color: #94a3b8;
}

.footer-right {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 12rpx;
}

.footer-btn {
  min-width: 92rpx;
  height: 56rpx;
  padding: 0 18rpx;
  border-radius: 999rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.footer-btn text {
  font-size: 22rpx;
  font-weight: 700;
}

.btn-light {
  background: #eff6ff;
}

.btn-light text {
  color: #2563eb;
}

.btn-primary {
  background: linear-gradient(135deg, #0ea5e9, #2563eb);
}

.btn-primary text {
  color: #ffffff;
}

.btn-danger {
  background: #fee2e2;
}

.btn-danger text {
  color: #dc2626;
}

.empty-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 88rpx 32rpx;
  background: #ffffff;
  border-radius: 24rpx;
  box-shadow: 0 10rpx 24rpx rgba(15, 23, 42, 0.05);
}

.placeholder-msg {
  font-size: 26rpx;
  color: #94a3b8;
}

.load-indicator {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40rpx;
  color: #94a3b8;
  font-size: 24rpx;
}

.dot-loader {
  width: 40rpx;
  height: 40rpx;
  border: 4rpx solid #f1f5f9;
  border-top-color: #2563eb;
  border-radius: 50%;
  animation: rotate 1s linear infinite;
  margin-bottom: 12rpx;
}

@keyframes rotate {
  to { transform: rotate(360deg); }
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

.action-loading-text {
  font-size: 24rpx;
  color: #ffffff;
}
</style>
