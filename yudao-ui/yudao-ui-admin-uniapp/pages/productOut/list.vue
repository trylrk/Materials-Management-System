<template>
  <view class="container">
    <!-- Header Section -->
    <view class="header">
      <view class="header-top">
        <text class="title">确认出库</text>
      </view>
    </view>

    <!-- 出库单列表 -->
    <scroll-view 
      class="list-container" 
      scroll-y 
      @scrolltolower="loadMore"
      :refresher-enabled="true"
      @refresherrefresh="onRefresh"
      :refresher-triggered="isRefreshing"
    >
      <view class="out-card" v-for="item in outList" :key="item.id">
        <!-- Card Header -->
        <view class="card-header">
          <view class="header-left">
            <text class="out-no">出库单号: {{ item.outNo }}</text>
            <view :class="['status-badge', getStatusClass(item.status)]">
              <text class="status-text">{{ getStatusText(item.status) }}</text>
            </view>
          </view>
          <text class="create-time">{{ formatTime(item.createTime) }}</text>
        </view>

        <!-- Card Body -->
        <view class="card-body">
          <view class="info-item">
            <text class="info-label">关联项目</text>
            <text class="info-value">{{ item.projectName || '-' }}</text>
          </view>
          <view class="info-item">
            <text class="info-label">申请人</text>
            <text class="info-value">{{ item.creatorName || '-' }}</text>
          </view>
          <view class="info-item">
            <text class="info-label">出库数量</text>
            <text class="info-value">{{ item.totalQuantity || 0 }} 件</text>
          </view>
          <view class="info-item" v-if="item.remark">
            <text class="info-label">备注</text>
            <text class="info-value">{{ item.remark }}</text>
          </view>
        </view>

        <!-- Card Footer (Actions) -->
        <view class="card-footer">
          <view class="action-btn btn-detail" @click="handleDetail(item)">
            <text class="btn-text">查看详情</text>
          </view>
          <view class="action-btn btn-confirm" @click="handleConfirm(item)" v-if="item.status === 0">
            <text class="btn-text">确认出库</text>
          </view>
        </view>
      </view>

      <!-- Empty State -->
      <view class="empty-state" v-if="!loading && outList.length === 0">
        <text class="empty-text">暂无待确认的出库单</text>
      </view>

      <!-- Loading More -->
      <view class="loading-more" v-if="outList.length > 0">
        <text class="loading-text" v-if="loading">加载中...</text>
        <text class="loading-text" v-else-if="noMore">没有更多了</text>
      </view>
    </scroll-view>
  </view>
</template>

<script>
import { getProductOutPendingPage, confirmProductOut } from '@/api/wms/productOut.js'

export default {
  data() {
    return {
      outList: [],
      loading: false,
      isRefreshing: false,
      noMore: false,
      pageNum: 1,
      pageSize: 10
    }
  },
  onShow() {
    this.onRefresh()
  },
  methods: {
    async loadOutList() {
      if (this.loading) return
      this.loading = true
      
      try {
        const params = {
          pageNo: this.pageNum,
          pageSize: this.pageSize
        }
        
        const res = await getProductOutPendingPage(params)
        const data = res.data || res || {}
        const list = data.list || data.rows || []
        const total = data.total || 0
        
        if (this.pageNum === 1) {
          this.outList = list
        } else {
          this.outList = [...this.outList, ...list]
        }
        
        this.noMore = this.outList.length >= total
      } catch (error) {
        console.error('加载出库单列表失败:', error)
        uni.showToast({
          title: '加载失败',
          icon: 'none'
        })
      } finally {
        this.loading = false
        this.isRefreshing = false
      }
    },
    
    onRefresh() {
      this.isRefreshing = true
      this.pageNum = 1
      this.noMore = false
      this.loadOutList()
    },
    
    loadMore() {
      if (!this.noMore && !this.loading) {
        this.pageNum++
        this.loadOutList()
      }
    },
    
    handleDetail(item) {
      uni.navigateTo({
        url: `/pages/productOut/form?id=${item.id}&mode=detail`
      })
    },
    
    async handleConfirm(item) {
      const res = await new Promise((resolve) => {
        uni.showModal({
          title: '确认出库',
          content: `确定要确认出库单"${item.outNo}"吗？`,
          confirmColor: '#10b981',
          success: (e) => {
            resolve(e.confirm)
          }
        })
      })
      
      if (!res) return
      
      try {
        await confirmProductOut(item.id)
        uni.showToast({
          title: '确认成功',
          icon: 'success'
        })
        this.onRefresh()
      } catch (error) {
        console.error('确认出库失败:', error)
        uni.showToast({
          title: '确认失败',
          icon: 'none'
        })
      }
    },
    
    getStatusClass(status) {
      const classMap = {
        0: 'status-pending',
        1: 'status-confirmed',
        2: 'status-completed',
        3: 'status-rejected'
      }
      return classMap[status] || 'status-pending'
    },
    
    getStatusText(status) {
      const textMap = {
        0: '待确认',
        1: '已确认',
        2: '已完成',
        3: '已驳回'
      }
      return textMap[status] || '未知'
    },
    
    formatTime(time) {
      if (!time) return ''
      const date = new Date(time)
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      const hour = String(date.getHours()).padStart(2, '0')
      const minute = String(date.getMinutes()).padStart(2, '0')
      return `${year}-${month}-${day} ${hour}:${minute}`
    }
  }
}
</script>

<style lang="scss" scoped>
.container {
  min-height: 100vh;
  background-color: #f8fafc;
  display: flex;
  flex-direction: column;
}

.header {
  background-color: #ffffff;
  padding: 40rpx 32rpx 32rpx;
  box-shadow: 0 1px 2px 0 rgba(0, 0, 0, 0.05);
  position: sticky;
  top: 0;
  z-index: 50;
}

.header-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title {
  font-size: 40rpx;
  font-weight: 700;
  color: #1e293b;
}

.list-container {
  flex: 1;
  padding: 24rpx 32rpx;
}

.out-card {
  background-color: #ffffff;
  border-radius: 16rpx;
  padding: 32rpx;
  margin-bottom: 24rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 24rpx;
  padding-bottom: 24rpx;
  border-bottom: 1rpx solid #f1f5f9;
}

.header-left {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 16rpx;
}

.out-no {
  font-size: 28rpx;
  font-weight: 600;
  color: #1e293b;
}

.status-badge {
  padding: 6rpx 16rpx;
  border-radius: 6rpx;
  font-size: 24rpx;

  &.status-pending {
    background-color: #fff7ed;
    color: #ea580c;
  }

  &.status-confirmed {
    background-color: #eff6ff;
    color: #2563eb;
  }

  &.status-completed {
    background-color: #ecfdf5;
    color: #059669;
  }

  &.status-rejected {
    background-color: #fef2f2;
    color: #dc2626;
  }

  .status-text {
    font-weight: 500;
  }
}

.create-time {
  font-size: 24rpx;
  color: #94a3b8;
}

.card-body {
  margin-bottom: 24rpx;
}

.info-item {
  display: flex;
  align-items: flex-start;
  margin-bottom: 16rpx;

  &:last-child {
    margin-bottom: 0;
  }

  .info-label {
    width: 140rpx;
    font-size: 26rpx;
    color: #64748b;
    flex-shrink: 0;
  }

  .info-value {
    flex: 1;
    font-size: 26rpx;
    color: #334155;
  }
}

.card-footer {
  display: flex;
  justify-content: flex-end;
  padding-top: 24rpx;
  border-top: 1rpx solid #f1f5f9;
}

.action-btn {
  padding: 16rpx 32rpx;
  border-radius: 8rpx;
  margin-left: 16rpx;

  &:first-child {
    margin-left: 0;
  }

  .btn-text {
    font-size: 26rpx;
    font-weight: 500;
  }

  &.btn-detail {
    background-color: #f8fafc;
    .btn-text {
      color: #64748b;
    }
  }

  &.btn-confirm {
    background-color: #10b981;
    .btn-text {
      color: #ffffff;
    }
  }
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 120rpx 0;

  .empty-text {
    font-size: 28rpx;
    color: #94a3b8;
  }
}

.loading-more {
  display: flex;
  justify-content: center;
  padding: 32rpx 0;

  .loading-text {
    font-size: 24rpx;
    color: #94a3b8;
  }
}
</style>
