<template>
  <view class="container">
    <!-- 顶部导航 -->
    <view class="header">
      <view class="header-left">
        <view class="logo">
          <uni-icons type="shop" size="20" color="#fff"></uni-icons>
        </view>
        <text class="header-title">物资管理</text>
      </view>
    </view>

    <!-- 项目管理模块 -->
    <view class="module-section">
      <view class="section-title">
        <view class="title-bar"></view>
        <text class="title-text">项目管理</text>
      </view>
      <view class="grid-container">
        <view class="grid-item" @click="goToPage('/pages/project/allProject')">
          <view class="grid-icon bg-blue-50 text-blue-600">
            <uni-icons type="calendar" size="24"></uni-icons>
          </view>
          <text class="grid-text">项目列表</text>
        </view>
        <view class="grid-item" @click="goToPage('/pages/project/MyProject')">
          <view class="grid-icon bg-indigo-50 text-indigo-600">
            <uni-icons type="person-filled" size="24"></uni-icons>
          </view>
          <text class="grid-text">我的项目</text>
        </view>
        <view class="grid-item" @click="goToPage('/pages/productOut/form')">
          <view class="grid-icon bg-sky-50 text-sky-600">
            <uni-icons type="paperplane" size="24"></uni-icons>
          </view>
          <text class="grid-text">申请出库</text>
        </view>
        <view class="grid-item" @click="goToPage('/pages/productOut/list')">
          <view class="grid-icon bg-orange-50 text-orange-600">
            <uni-icons type="checkbox" size="24"></uni-icons>
          </view>
          <text class="grid-text">确认出库</text>
          <view class="badge" v-if="pendingOutCount > 0">
            <text class="badge-text">{{ pendingOutCount > 99 ? '99+' : pendingOutCount }}</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 产品库模块 -->
    <view class="module-section">
      <view class="section-title">
        <view class="title-bar"></view>
        <text class="title-text">产品库</text>
      </view>
      <view class="grid-container">
        <view class="grid-item" @click="goToPage('/pages/productIn/list')">
          <view class="grid-icon bg-emerald-50 text-emerald-600">
            <uni-icons type="download" size="24"></uni-icons>
          </view>
          <text class="grid-text">产品入库</text>
        </view>
        <view class="grid-item" @click="goToPage('/pages/productOut/form')">
          <view class="grid-icon bg-rose-50 text-rose-600">
            <uni-icons type="upload" size="24"></uni-icons>
          </view>
          <text class="grid-text">产品出库</text>
        </view>
        <view class="grid-item" @click="goToPage('/pages/product/stock')">
          <view class="grid-icon bg-violet-50 text-violet-600">
            <uni-icons type="wallet" size="24"></uni-icons>
          </view>
          <text class="grid-text">库存管理</text>
        </view>
        <view class="grid-item" @click="goToPage('/pages/productCheck/list')">
          <view class="grid-icon bg-amber-50 text-amber-600">
            <uni-icons type="search" size="24"></uni-icons>
          </view>
          <text class="grid-text">产品盘点</text>
        </view>
      </view>
    </view>

    <!-- 材料库模块 -->
    <view class="module-section">
      <view class="section-title">
        <view class="title-bar"></view>
        <text class="title-text">材料库</text>
      </view>
      <view class="grid-container">
        <view class="grid-item" @click="goToPage('/pages/productIn/form?type=material')">
          <view class="grid-icon bg-teal-50 text-teal-600">
            <uni-icons type="download" size="24"></uni-icons>
          </view>
          <text class="grid-text">材料入库</text>
        </view>
        <view class="grid-item" @click="goToPage('/pages/productOut/form?type=raw')">
          <view class="grid-icon bg-pink-50 text-pink-600">
            <uni-icons type="upload" size="24"></uni-icons>
          </view>
          <text class="grid-text">原材料出库</text>
        </view>
        <view class="grid-item" @click="goToPage('/pages/productOut/form?type=auxiliary')">
          <view class="grid-icon bg-fuchsia-50 text-fuchsia-600">
            <uni-icons type="star" size="24"></uni-icons>
          </view>
          <text class="grid-text">辅料出库</text>
        </view>
        <view class="grid-item" @click="goToPage('/pages/product/stock?type=check')">
          <view class="grid-icon bg-cyan-50 text-cyan-600">
            <uni-icons type="search" size="24"></uni-icons>
          </view>
          <text class="grid-text">库存盘点</text>
        </view>
      </view>
    </view>

    <!-- 工具管理模块 -->
    <view class="module-section">
      <view class="section-title">
        <view class="title-bar"></view>
        <text class="title-text">工具管理</text>
      </view>
      <view class="grid-container">
        <view class="grid-item" @click="goToPage('/pages/tool/borrow')">
          <view class="grid-icon bg-orange-50 text-orange-600">
            <uni-icons type="plus" size="24"></uni-icons>
          </view>
          <text class="grid-text">借出</text>
        </view>
        <view class="grid-item" @click="goToPage('/pages/tool/return')">
          <view class="grid-icon bg-lime-50 text-lime-600">
            <uni-icons type="arrow-up" size="24"></uni-icons>
          </view>
          <text class="grid-text">归还</text>
        </view>
        <view class="grid-item" @click="goToPage('/pages/tool/list')">
          <view class="grid-icon bg-slate-100 text-slate-600">
            <uni-icons type="hammer" size="24"></uni-icons>
          </view>
          <text class="grid-text">工具库查询</text>
        </view>
        <view class="grid-item"></view>
      </view>
    </view>
  </view>
</template>

<script>
import { hasPerm } from '@/utils/permission.js'

export default {
  data() {
    return {
      pendingOutCount: 0
    }
  },
  computed: {
    hasProductCheckPermission() {
      return hasPerm('wms:productCheck:query')
    }
  },
  onShow() {
    this.loadPendingCount()
  },
  methods: {
    goToPage(url) {
      uni.navigateTo({
        url: url
      })
    },
    async loadPendingCount() {
      // 待实现的获取待确认出库数量
      // const res = await getPendingOutCount()
      // this.pendingOutCount = res.data || 0
    }
  }
}
</script>

<style lang="scss" scoped>
.container {
  min-height: 100vh;
  background-color: #f8fafc;
  padding-bottom: 120rpx;
}

.header {
  background-color: #ffffff;
  padding: 24rpx 32rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
  position: sticky;
  top: 0;
  z-index: 50;
  border-bottom: 1rpx solid #f1f5f9;
}

.header-left {
  display: flex;
  align-items: center;
}

.logo {
  width: 64rpx;
  height: 64rpx;
  background-color: #135bec;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16rpx;
}

.header-title {
  font-size: 32rpx;
  font-weight: 700;
  color: #1e293b;
}

.module-section {
  padding: 24rpx 32rpx;
}

.section-title {
  display: flex;
  align-items: center;
  margin-bottom: 24rpx;
}

.title-bar {
  width: 4rpx;
  height: 32rpx;
  background-color: #135bec;
  border-radius: 2px;
  margin-right: 16rpx;
}

.title-text {
  font-size: 28rpx;
  font-weight: 700;
  color: #1e293b;
  text-transform: uppercase;
  letter-spacing: 1px;
}

.grid-container {
  background-color: #ffffff;
  border-radius: 16rpx;
  padding: 32rpx;
  display: flex;
  flex-wrap: wrap;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
}

.grid-item {
  width: 25%;
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
  margin-bottom: 24rpx;
}

.grid-icon {
  width: 96rpx;
  height: 96rpx;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 16rpx;
}

.grid-text {
  font-size: 24rpx;
  color: #475569;
  text-align: center;
}

.badge {
  position: absolute;
  top: -8rpx;
  right: 20rpx;
  min-width: 32rpx;
  height: 32rpx;
  background-color: #ef4444;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 8rpx;
}

.badge-text {
  font-size: 20rpx;
  color: #ffffff;
  font-weight: 700;
}

/* 背景颜色类 */
.bg-blue-50 { background-color: #eff6ff; }
.text-blue-600 { color: #2563eb; }

.bg-indigo-50 { background-color: #eef2ff; }
.text-indigo-600 { color: #4f46e5; }

.bg-sky-50 { background-color: #f0f9ff; }
.text-sky-600 { color: #0284c7; }

.bg-orange-50 { background-color: #fff7ed; }
.text-orange-600 { color: #ea580c; }

.bg-violet-50 { background-color: #f5f3ff; }
.text-violet-600 { color: #7c3aed; }

.bg-amber-50 { background-color: #fffbeb; }
.text-amber-600 { color: #d97706; }

.bg-emerald-50 { background-color: #ecfdf5; }
.text-emerald-600 { color: #059669; }

.bg-rose-50 { background-color: #fff1f2; }
.text-rose-600 { color: #e11d48; }

.bg-teal-50 { background-color: #f0fdfa; }
.text-teal-600 { color: #0d9488; }

.bg-pink-50 { background-color: #fdf2f8; }
.text-pink-600 { color: #db2777; }

.bg-fuchsia-50 { background-color: #fdf4ff; }
.text-fuchsia-600 { color: #c026d3; }

.bg-cyan-50 { background-color: #ecfeff; }
.text-cyan-600 { color: #0891b2; }

.bg-lime-50 { background-color: #f7fee7; }
.text-lime-600 { color: #65a30d; }

.bg-slate-100 { background-color: #f1f5f9; }
.text-slate-600 { color: #475569; }
</style>
