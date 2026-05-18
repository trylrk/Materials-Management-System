<template>
  <view class="page-container">
    <view class="nav-header">
      <view class="status-bar"></view>
      <view class="nav-bar">
        <view class="nav-arrow" hover-class="nav-arrow-hover" @click="handleBack">
          <text class="arrow-text">‹</text>
        </view>
        <text class="nav-title">入库详情</text>
        <view class="nav-placeholder"></view>
      </view>
      <view class="header-wave">
        <view class="wave-fill"></view>
      </view>
    </view>

    <scroll-view class="scroll-body" scroll-y v-if="!loading">
      <!-- Basic Info Card -->
      <view class="info-card">
        <view class="card-header">
          <text class="card-title">基本信息</text>
        </view>
        <view class="card-body">
          <view class="info-row">
            <text class="info-label">入库单号</text>
            <text class="info-value">{{ detailData.inNo || '-' }}</text>
          </view>
          <view class="info-row">
            <text class="info-label">入库类型</text>
            <view
              class="type-badge"
              :class="detailData.inType === 1 ? 'type-purchase' : (detailData.inType === 2 ? 'type-production' : (detailData.inType === 3 ? 'type-return' : ''))"
            >
              <text class="type-text">{{ getTypeLabel(detailData.inType) }}</text>
            </view>
          </view>
          <view class="info-row">
            <text class="info-label">所属项目</text>
            <text class="info-value">{{ detailData.projectName || '-' }}</text>
          </view>
          <view class="info-row">
            <text class="info-label">入库日期</text>
            <text class="info-value">{{ formatDateOnly(detailData.inTime) || '-' }}</text>
          </view>
          <view class="info-row">
            <text class="info-label">状态</text>
            <view
              class="status-badge"
              :class="detailData.status === 0 ? 'status-pending' : (detailData.status === 1 ? 'status-confirmed' : (detailData.status === 2 ? 'status-cancelled' : ''))"
            >
              <text class="status-text">{{ detailData.statusName || '-' }}</text>
            </view>
          </view>
          <view class="info-row" v-if="detailData.applyUser">
            <text class="info-label">申请人</text>
            <text class="info-value">{{ detailData.applyUser }}</text>
          </view>
          <view class="info-row" v-if="detailData.confirmUser">
            <text class="info-label">确认人</text>
            <text class="info-value">{{ detailData.confirmUser }}</text>
          </view>
          <view class="info-row" v-if="detailData.confirmTime">
            <text class="info-label">确认时间</text>
            <text class="info-value">{{ formatDate(detailData.confirmTime) }}</text>
          </view>
          <view class="info-row" v-if="detailData.confirmRemark">
            <text class="info-label">确认备注</text>
            <text class="info-value">{{ detailData.confirmRemark }}</text>
          </view>
          <view class="info-row" v-if="detailData.remark">
            <text class="info-label">备注</text>
            <text class="info-value">{{ detailData.remark }}</text>
          </view>
          <view class="info-row">
            <text class="info-label">创建时间</text>
            <text class="info-value">{{ formatDate(detailData.createTime) || '-' }}</text>
          </view>
        </view>
      </view>

      <!-- Items Card -->
      <view class="info-card" v-if="detailData.items && detailData.items.length">
        <view class="card-header">
          <text class="card-title">入库明细</text>
          <text class="card-subtitle" v-if="detailData.projectName">{{ detailData.projectName }}</text>
        </view>
        <view class="card-body">
          <view class="item-list">
            <view class="item-row" v-for="(item, index) in detailData.items" :key="index">
              <view class="item-header">
                <text class="item-title">{{ item.productName || '产品' + (index + 1) }}</text>
                <text class="item-qty">x {{ item.inQty }}{{ item.unitName || '' }}</text>
              </view>
              <view class="item-specs" v-if="item.spec1 || item.spec2 || item.spec3">
                <text class="spec-text">
                  {{ [item.spec1, item.spec2, item.spec3].filter(s => s).join(' / ') }}
                </text>
              </view>
              <view class="item-project" v-if="item.projectName">
                <text class="project-label">项目：</text>
                <text class="project-value">{{ item.projectName }}</text>
              </view>
              <view class="item-detail" v-if="item.remark">
                <text class="detail-label">备注：</text>
                <text class="detail-value">{{ item.remark }}</text>
              </view>
            </view>
          </view>
        </view>
      </view>

      <!-- Empty Items State -->
      <view class="empty-items" v-else>
        <text class="empty-text">暂无入库明细</text>
      </view>
    </scroll-view>

    <!-- Loading State -->
    <view class="loading-state" v-if="loading">
      <text class="loading-text">加载中...</text>
    </view>

  </view>
</template>

<script>
import { getProductIn } from '@/api/wms/productIn'

export default {
  data() {
    return {
      id: null,
      loading: true,
      detailData: {}
    }
  },
  onLoad(options) {
    if (options.id) {
      this.id = options.id
      this.loadDetail()
    }
  },
  methods: {
    handleBack() {
      uni.navigateBack()
    },
    
    async loadDetail() {
      try {
        uni.showLoading({ title: '加载中...' })
        const res = await getProductIn(this.id)
        this.detailData = res.data || res
      } catch (error) {
        console.error('加载详情失败:', error)
        uni.showToast({ title: '加载详情失败', icon: 'none' })
      } finally {
        this.loading = false
        uni.hideLoading()
      }
    },
    
    handleEdit() {
      uni.navigateTo({
        url: `/pages/productIn/form?id=${this.id}`
      })
    },
    
    getTypeLabel(type) {
      const map = { 1: '采购入库', 2: '生产入库', 3: '退货入库' }
      return map[type] || '-'
    },
    
    getTypeClass(type) {
      const map = { 
        1: 'type-purchase', 
        2: 'type-production', 
        3: 'type-return' 
      }
      return map[type] || ''
    },
    
    getStatusClass(status) {
      const map = { 
        0: 'status-pending', 
        1: 'status-confirmed', 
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
      const hours = String(d.getHours()).padStart(2, '0')
      const minutes = String(d.getMinutes()).padStart(2, '0')
      return `${year}-${month}-${day} ${hours}:${minutes}`
    },
    
    formatDateOnly(date) {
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
  min-height: 100vh;
  background-color: #f1f5f9;
  display: flex;
  flex-direction: column;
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

.content {
  padding: 24rpx 28rpx 100rpx;
}



.info-card {
  background-color: #ffffff;
  border-radius: 16rpx;
  margin-bottom: 30rpx;
  overflow: hidden;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
  
  .card-header {
    padding: 30rpx;
    border-bottom: 1rpx solid #f1f5f9;
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    .card-title {
      font-size: 30rpx;
      font-weight: 600;
      color: #0f172a;
    }
    
    .card-subtitle {
      font-size: 26rpx;
      color: #64748b;
      background-color: #f1f5f9;
      padding: 8rpx 16rpx;
      border-radius: 8rpx;
    }
  }
  
  .card-body {
    padding: 20rpx 30rpx 30rpx;
  }
}

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20rpx 0;
  border-bottom: 1rpx solid #f8fafc;
  
  &:last-child {
    border-bottom: none;
  }
  
  .info-label {
    font-size: 28rpx;
    color: #64748b;
    flex-shrink: 0;
  }
  
  .info-value {
    font-size: 28rpx;
    color: #0f172a;
    text-align: right;
    flex: 1;
    margin-left: 20rpx;
    word-break: break-all;
    
    &.total-amount {
      color: #ef4444;
      font-weight: 600;
      font-size: 32rpx;
    }
  }
}

.type-badge {
  padding: 6rpx 16rpx;
  border-radius: 8rpx;
  font-size: 24rpx;
  
  .type-text {
    color: #ffffff;
  }
  
  &.type-purchase {
    background-color: #3b82f6;
  }
  
  &.type-production {
    background-color: #10b981;
  }
  
  &.type-return {
    background-color: #f59e0b;
  }
}

.status-badge {
  padding: 6rpx 16rpx;
  border-radius: 8rpx;
  font-size: 24rpx;
  
  .status-text {
    color: #ffffff;
  }
  
  &.status-pending {
    background-color: #f59e0b;
  }
  
  &.status-confirmed {
    background-color: #10b981;
  }
  
  &.status-cancelled {
    background-color: #ef4444;
  }
}

.item-list {
  .item-row {
    padding: 20rpx;
    background-color: #f8fafc;
    border-radius: 12rpx;
    margin-bottom: 20rpx;
    
    &:last-child {
      margin-bottom: 0;
    }
    
    .item-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      .item-title {
        font-size: 28rpx;
        font-weight: 500;
        color: #0f172a;
      }
      
      .item-qty {
        font-size: 28rpx;
        font-weight: 600;
        color: #2563eb;
      }
    }
    
    .item-detail {
      margin-top: 12rpx;

      .detail-label {
        font-size: 24rpx;
        color: #64748b;
      }

      .detail-value {
        font-size: 24rpx;
        color: #475569;
      }
    }

    .item-project {
      margin-top: 12rpx;
      display: flex;
      align-items: center;

      .project-label {
        font-size: 24rpx;
        color: #64748b;
      }

      .project-value {
        font-size: 24rpx;
        color: #059669;
        font-weight: 500;
      }
    }
  }
}

.item-specs {
  margin-top: 10rpx;
  
  .spec-text {
    font-size: 24rpx;
    color: #64748b;
  }
}

.item-price {
  margin-top: 10rpx;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  
  .price-label {
    font-size: 24rpx;
    color: #64748b;
  }
  
  .price-value {
    font-size: 26rpx;
    color: #ef4444;
    font-weight: 500;
  }
  
  .price-total {
    font-size: 24rpx;
    color: #64748b;
    margin-left: 12rpx;
  }
}

.empty-items {
  background-color: #ffffff;
  border-radius: 16rpx;
  padding: 60rpx 30rpx;
  text-align: center;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
  
  .empty-text {
    font-size: 28rpx;
    color: #94a3b8;
  }
}

.loading-state {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 60vh;
  
  .loading-text {
    font-size: 28rpx;
    color: #64748b;
  }
}

.edit-btn {
  position: fixed;
  right: 30rpx;
  bottom: 60rpx;
  display: flex;
  align-items: center;
  padding: 24rpx 40rpx;
  background-color: #2563eb;
  border-radius: 50rpx;
  box-shadow: 0 4rpx 20rpx rgba(37, 99, 235, 0.4);
  
  .edit-text {
    margin-left: 12rpx;
    font-size: 28rpx;
    font-weight: 500;
    color: #ffffff;
  }
}
</style>
