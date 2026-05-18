<template>
  <view class="page-container">
    <view class="header-box">
      <view class="status-bar"></view>
      <view class="header-content">
        <view class="nav-arrow" hover-class="nav-arrow-hover" @click="handleBack">
          <text class="arrow-text">‹</text>
        </view>
        <text class="header-title">出库明细</text>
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
                <text class="detail-label uppercase">出库单号</text>
                <text class="order-no">{{ item.outNo || '-' }}</text>
              </view>
              <view :class="['mini-status', getStatusClass(item.bizStatus)]">
                {{ getStatusLabel(item.bizStatus) }}
              </view>
            </view>

            <view class="project-info">
              <view class="project-row">
                <text class="project-name">{{ item.projectName || projectName || '-' }}</text>
                <text class="project-code">{{ item.projectCode || projectCode || '-' }}</text>
              </view>
              <view class="basic-grid">
                <view class="basic-item">
                  <text class="basic-label">出库日期</text>
                  <text class="basic-value">{{ formatDate(item.outDate, '{y}-{m}-{d}') }}</text>
                </view>
                <view class="basic-item">
                  <text class="basic-label">创建人</text>
                  <text class="basic-value">{{ item.creatorName || item.creator || '-' }}</text>
                </view>
                <view class="basic-item">
                  <text class="basic-label">创建时间</text>
                  <text class="basic-value">{{ formatDate(item.createTime) }}</text>
                </view>
                <view class="basic-item">
                  <text class="basic-label">审核人</text>
                  <text class="basic-value">{{ item.reviewerName || '-' }}</text>
                </view>
              </view>
            </view>

            <view class="detail-section">
              <text class="detail-label uppercase">出库明细</text>
              <view v-if="item.items && item.items.length" class="detail-list">
                <view v-for="detail in item.items" :key="detail.id" class="detail-row">
                  <view class="detail-row-main">
                    <view class="type-tag" :class="detail.itemType === 'product' ? 'tag-product' : 'tag-material'">
                      <text class="type-tag-text">{{ detail.itemType === 'product' ? '产品' : '材料' }}</text>
                    </view>
                    <view class="detail-texts">
                      <text class="detail-name">{{ detail.itemName || '-' }}</text>
                      <text class="detail-spec">{{ getSpecText(detail) }}</text>
                    </view>
                  </view>
                  <view class="detail-qty">
                    <text class="qty-value">{{ formatQty(detail.outQty) }}</text>
                    <text class="qty-unit">{{ detail.itemUnitName || '' }}</text>
                  </view>
                </view>
              </view>
              <text v-else class="summary-text">暂无出库明细</text>
            </view>

            <view class="remark-section">
              <text v-if="item.bizStatus === 2 || item.bizStatus === 3" class="remark-label">审核意见</text>
              <text v-if="item.bizStatus === 2 || item.bizStatus === 3" class="remark-value">{{ item.reviewComment || '无' }}</text>
              <text v-if="item.bizStatus === 2 || item.bizStatus === 3" class="remark-divider"></text>
              <text class="remark-label">备注</text>
              <text class="remark-value">{{ item.remark || '无' }}</text>
            </view>
          </view>
        </view>

        <view v-if="list.length === 0 && !loading" class="empty-placeholder">
          <text class="placeholder-msg">暂无出库明细数据</text>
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
  </view>
</template>

<script>
import { getProjectOutPage } from '@/api/wms/projectOut'
import { parseTime } from '@/utils/ruoyi'

export default {
  data() {
    return {
      projectId: null,
      projectName: '',
      projectCode: '',
      list: [],
      loading: false,
      isRefreshing: false,
      noMore: false,
      queryParams: {
        pageNo: 1,
        pageSize: 10,
        projectId: undefined,
        outNo: '',
        bizStatus: undefined
      },
      total: 0
    }
  },
  onLoad(options) {
    this.projectId = Number(options.projectId || 0)
    this.projectName = decodeURIComponent(options.projectName || '')
    this.projectCode = decodeURIComponent(options.projectCode || '')
    if (!this.projectId) {
      uni.showToast({ title: '缺少项目ID', icon: 'none' })
      setTimeout(() => uni.navigateBack(), 1200)
      return
    }
    this.queryParams.projectId = this.projectId
    this.handleSearch()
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
    getSpecText(item) {
      const specs = [item.itemSpec1, item.itemSpec2, item.itemSpec3].filter(Boolean)
      return specs.length ? `规格: ${specs.join(' / ')}` : '规格: 无'
    },
    formatQty(value) {
      if (value === undefined || value === null || value === '') {
        return '0'
      }
      return String(value)
    },
    formatDate(date, format = '{y}-{m}-{d} {h}:{i}') {
      if (!date) {
        return '-'
      }
      return parseTime(date, format)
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
  padding: 12rpx 28rpx 20rpx;
  background: #f1f5f9;
}

.search-input-wrap {
  display: flex;
  align-items: center;
  height: 88rpx;
  padding: 0 24rpx;
  background: #ffffff;
  border: 1rpx solid #e2e8f0;
  border-radius: 24rpx;
  box-shadow: 0 8rpx 24rpx rgba(15, 23, 42, 0.05);
}

.header-search-input {
  flex: 1;
  font-size: 28rpx;
  color: #0f172a;
}

.tabs-area {
  padding: 0 28rpx 20rpx;
  background: #f1f5f9;
}

.tabs-scroll {
  white-space: nowrap;
}

.tab-pill {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 128rpx;
  height: 68rpx;
  margin-right: 16rpx;
  padding: 0 28rpx;
  border-radius: 999rpx;
  background: #ffffff;
  color: #64748b;
  font-size: 24rpx;
  font-weight: 600;
  box-shadow: 0 8rpx 22rpx rgba(15, 23, 42, 0.05);
}

.tab-pill.active {
  background: linear-gradient(135deg, #2563eb 0%, #0ea5e9 100%);
  color: #ffffff;
}

.list-main {
  flex: 1;
  height: 0;
}

.list-inner {
  padding: 28rpx;
  display: flex;
  flex-direction: column;
  gap: 28rpx;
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
  display: flex;
  flex-direction: column;
  gap: 22rpx;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 20rpx;
}

.meta-info {
  flex: 1;
  min-width: 0;
}

.detail-label {
  display: block;
  margin-bottom: 8rpx;
  font-size: 20rpx;
  font-weight: 700;
  color: #94a3b8;
  letter-spacing: 0.08em;
}

.uppercase {
  text-transform: uppercase;
}

.order-no {
  display: block;
  font-size: 32rpx;
  font-weight: 700;
  color: #0f172a;
  word-break: break-all;
}

.mini-status {
  flex-shrink: 0;
  padding: 8rpx 18rpx;
  border-radius: 10rpx;
  font-size: 20rpx;
  font-weight: 700;
}

.s-draft {
  background: #e2e8f0;
  color: #475569;
}

.s-pending {
  background: #fef3c7;
  color: #b45309;
}

.s-approved {
  background: #dcfce7;
  color: #166534;
}

.s-rejected {
  background: #fee2e2;
  color: #b91c1c;
}

.project-info,
.detail-section,
.remark-section {
  padding: 20rpx;
  border-radius: 18rpx;
  background: #f8fafc;
}

.project-row {
  display: flex;
  flex-direction: column;
  gap: 8rpx;
  margin-bottom: 18rpx;
}

.project-name {
  font-size: 30rpx;
  font-weight: 700;
  color: #0f172a;
  word-break: break-all;
}

.project-code {
  font-size: 24rpx;
  color: #64748b;
  word-break: break-all;
}

.basic-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18rpx 20rpx;
}

.basic-item {
  min-width: 0;
}

.basic-label {
  display: block;
  margin-bottom: 8rpx;
  font-size: 22rpx;
  color: #94a3b8;
}

.basic-value {
  display: block;
  font-size: 24rpx;
  color: #334155;
  font-weight: 600;
  word-break: break-all;
}

.detail-list {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.detail-row {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 18rpx;
  padding: 18rpx 0;
  border-top: 1rpx solid #e2e8f0;
}

.detail-row:first-child {
  border-top: none;
  padding-top: 0;
}

.detail-row:last-child {
  padding-bottom: 0;
}

.detail-row-main {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: flex-start;
  gap: 14rpx;
}

.type-tag {
  flex-shrink: 0;
  padding: 8rpx 14rpx;
  border-radius: 999rpx;
}

.tag-product {
  background: #dbeafe;
}

.tag-material {
  background: #dcfce7;
}

.type-tag-text {
  font-size: 20rpx;
  font-weight: 700;
  color: #1d4ed8;
}

.tag-material .type-tag-text {
  color: #15803d;
}

.detail-texts {
  flex: 1;
  min-width: 0;
}

.detail-name {
  display: block;
  font-size: 26rpx;
  font-weight: 700;
  color: #0f172a;
  word-break: break-all;
}

.detail-spec {
  display: block;
  margin-top: 8rpx;
  font-size: 22rpx;
  color: #64748b;
  word-break: break-all;
}

.detail-qty {
  flex-shrink: 0;
  display: flex;
  align-items: baseline;
  gap: 6rpx;
}

.qty-value {
  font-size: 28rpx;
  font-weight: 800;
  color: #2563eb;
}

.qty-unit {
  font-size: 22rpx;
  color: #64748b;
}

.summary-text,
.remark-value {
  font-size: 24rpx;
  line-height: 1.6;
  color: #475569;
  word-break: break-all;
}

.remark-label {
  display: block;
  margin-bottom: 10rpx;
  font-size: 22rpx;
  color: #94a3b8;
}

.remark-divider {
  display: block;
  height: 1rpx;
  margin: 16rpx 0;
  background: #e2e8f0;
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
  margin-bottom: 12rpx;
  border: 4rpx solid #f1f5f9;
  border-top-color: #2563eb;
  border-radius: 50%;
  animation: rotate 1s linear infinite;
}

@keyframes rotate {
  to {
    transform: rotate(360deg);
  }
}
</style>
