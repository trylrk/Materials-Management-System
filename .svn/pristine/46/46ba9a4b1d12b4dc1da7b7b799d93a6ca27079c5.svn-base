<template>
  <view class="page-container">
    <view class="nav-header">
      <view class="status-bar"></view>
      <view class="nav-bar">
        <view class="nav-arrow" hover-class="nav-arrow-hover" @click="handleBack">
          <text class="arrow-text">‹</text>
        </view>
        <text class="nav-title">产品列表</text>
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
              placeholder="搜索产品名称"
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
            <text class="stat-chip-label">件产品</text>
          </view>
        </view>

        <view class="product-list">
          <view
            class="product-card"
            v-for="product in productList"
            :key="product.id"
          >
            <view class="card-top">
              <view class="card-top-left">
                <view class="product-icon-box" :class="product.totalStock > 0 ? 'icon-active' : 'icon-inactive'">
                  <text class="product-icon-text">📦</text>
                </view>
                <view class="product-info">
                  <text class="product-name">{{ product.name }}</text>
                  <text class="product-sub">{{ formatSpec(product) }}</text>
                </view>
              </view>
              <view class="stock-badge" :class="product.totalStock > 0 ? 'badge-active' : 'badge-inactive'">
                <text class="stock-badge-text">{{ product.totalStock > 0 ? '有库存' : '无库存' }}</text>
              </view>
            </view>

            <view class="card-stats">
              <view class="stat-block">
                <text class="stat-num">{{ formatStock(product.totalStock) }}</text>
                <text class="stat-desc">总库存</text>
              </view>
              <view class="stat-divider"></view>
              <view class="stat-block">
                <text class="stat-num num-allocated">{{ getAllocatedStock(product) }}</text>
                <text class="stat-desc">已分配</text>
              </view>
              <view class="stat-divider"></view>
              <view class="stat-block">
                <text class="stat-num num-unallocated">{{ formatStock(product.unallocatedStock || 0) }}</text>
                <text class="stat-desc">未分配</text>
              </view>
            </view>

            <view class="card-actions">
              <view class="action-btn-primary action-btn-blue" hover-class="action-btn-hover" @click="handleDetail(product)">
                <svg width="16" height="16" fill="none" stroke="#ffffff" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                  <path d="M9 7h6m0 10V3m0 14a9 9 0 110-18 9 9 0 010 18z" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
                </svg>
                <text class="action-btn-text">库存明细</text>
              </view>
              <view class="action-btn-primary action-btn-green" hover-class="action-btn-hover" @click="handleMaterial(product)" v-if="hasPerm(PERM.WMS_PRODUCT_BOM)">
                <svg width="16" height="16" fill="none" stroke="#ffffff" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                  <path d="M20 7l-8-4-8 4m16 0l-8 4m8-4v10l-8 4m0-10L4 7m8 4v10M4 7v10l8 4" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
                </svg>
                <text class="action-btn-text">材料维护</text>
              </view>
              <view class="action-btn-primary action-btn-orange" hover-class="action-btn-hover" @click="handleEdit(product)" v-if="hasPerm(PERM.WMS_PRODUCT_UPDATE)">
                <svg width="16" height="16" fill="none" stroke="#ffffff" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                  <path d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
                </svg>
                <text class="action-btn-text">编辑</text>
              </view>
              <view class="action-btn-primary action-btn-red" hover-class="action-btn-hover" @click="handleDelete(product)" v-if="hasPerm(PERM.WMS_PRODUCT_DELETE)">
                <svg width="16" height="16" fill="none" stroke="#ffffff" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                  <path d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
                </svg>
                <text class="action-btn-text">删除</text>
              </view>
            </view>
          </view>
        </view>

        <view class="empty-state" v-if="!loading && productList.length === 0">
          <view class="empty-icon-wrap">
            <text class="empty-icon-text">📦</text>
          </view>
          <text class="empty-title">暂无产品数据</text>
          <text class="empty-sub">点击右下角 + 添加新产品</text>
        </view>

        <view class="load-indicator" v-if="productList.length > 0">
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
      v-if="hasPerm(PERM.WMS_PRODUCT_CREATE)"
    >
      <text class="fab-text">+</text>
    </view>
  </view>
</template>

<script>
import { getProductPage, getProductStockList, getProductUnallocatedStock, deleteProduct } from '@/api/wms/product'
import { hasPerm } from '@/utils/permission'
import PERM from '@/utils/perm'

export default {
  data() {
    return {
      hasPerm: hasPerm,
      PERM: PERM,
      searchQuery: '',
      productList: [],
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
    this.onRefresh()
  },
  methods: {
    handleBack() {
      uni.navigateBack()
    },
    formatSpec(product) {
      const specs = []
      if (product.spec1) specs.push(product.spec1)
      if (product.spec2) specs.push(product.spec2)
      if (product.spec3) specs.push(product.spec3)
      return specs.length > 0 ? specs.join(' * ') : '-'
    },

    getAllocatedStock(product) {
      if (!product.allocatedProjects || product.allocatedProjects.length === 0) {
        return '0.000'
      }
      const total = product.allocatedProjects.reduce((sum, p) => sum + (p.stockQty || 0), 0)
      return this.formatStock(total)
    },

    formatStock(value) {
      if (value === null || value === undefined) {
        return '0.000'
      }
      const num = Number(value)
      if (isNaN(num)) {
        return '0.000'
      }
      return num.toFixed(3)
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
          params.name = this.searchQuery
        }

        const res = await getProductPage(params)
        const data = res.data || res

        let list = data.list || data.rows || []

        if (this.pageNo === 1) {
          this.productList = list
        } else {
          this.productList = this.productList.concat(list)
        }

        await this.loadStockDetails(this.pageNo === 1 ? this.productList : list)

        this.total = data.total || 0
        this.noMore = this.productList.length >= this.total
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

    async loadStockDetails(productList) {
      if (!productList || productList.length === 0) return

      try {
        const promises = productList.map(async (product) => {
          try {
            const [stockRes, unallocatedRes] = await Promise.all([
              getProductStockList(product.id),
              getProductUnallocatedStock(product.id)
            ])

            const stockList = stockRes.data || stockRes || []
            const unallocatedStock = unallocatedRes.data || unallocatedRes || 0

            const allocatedStocks = stockList.filter(s => s.projectId && s.projectId > 0)

            product.allocatedProjects = allocatedStocks.map(s => ({
              projectId: s.projectId,
              projectName: s.projectName || `项目${s.projectId}`,
              projectCode: s.projectCode || '',
              stockQty: s.stockQty || 0
            }))

            product.unallocatedStock = unallocatedStock

          } catch (error) {
            console.error('加载库存详情失败:', error)
            product.unallocatedStock = 0
            product.allocatedProjects = []
          }
        })

        await Promise.all(promises)
      } catch (error) {
        console.error('批量加载库存详情失败:', error)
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
      uni.navigateTo({
        url: '/pages/product/create'
      })
    },

    handleDetail(product) {
      uni.navigateTo({
        url: `/pages/product/detail?id=${product.id}`
      })
    },

    handleEdit(product) {
      uni.navigateTo({
        url: `/pages/product/create?id=${product.id}`
      })
    },

    handleDelete(product) {
      if (product.totalStock > 0) {
        uni.showToast({ title: '产品库存不为0，无法删除', icon: 'none' })
        return
      }
      uni.showModal({
        title: '删除确认',
        content: `确定要删除产品 "${product.name}" 吗？`,
        confirmText: '确定',
        cancelText: '取消',
        success: async (res) => {
          if (res.confirm) {
            try {
              uni.showLoading({ title: '删除中...' })
              await deleteProduct(product.id)
              uni.showToast({ title: '删除成功', icon: 'success' })
              this.onRefresh()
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

    handleMaterial(product) {
      uni.navigateTo({
        url: `/pages/product/bom?productId=${product.id}&productName=${encodeURIComponent(product.name)}`
      })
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
}

.product-icon-text {
  font-size: 32rpx;
  font-weight: 700;
  color: #3b82f6;
}

.icon-active {
  background: linear-gradient(135deg, #dbeafe, #bfdbfe);
}

.icon-inactive {
  background: linear-gradient(135deg, #f1f5f9, #e2e8f0);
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
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-sub {
  font-size: 24rpx;
  color: #94a3b8;
}

.stock-badge {
  padding: 6rpx 20rpx;
  border-radius: 999rpx;
  flex-shrink: 0;
}

.badge-active { background: #dcfce7; }
.badge-inactive { background: #f1f5f9; }

.stock-badge-text {
  font-size: 22rpx;
  font-weight: 600;
}

.badge-active .stock-badge-text { color: #166534; }
.badge-inactive .stock-badge-text { color: #64748b; }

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

.num-allocated { color: #2563eb; }
.num-unallocated { color: #f59e0b; }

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

.action-btn-orange {
  background: linear-gradient(135deg, #f59e0b, #d97706);
}

.action-btn-red {
  background: linear-gradient(135deg, #ef4444, #dc2626);
}

.action-btn-green {
  background: linear-gradient(135deg, #10b981, #059669);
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

.product-card-active {
  opacity: 0.9;
  transform: scale(0.98);
}
</style>
