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

    <!-- Content -->
    <scroll-view scroll-y class="detail-scroll" v-if="!loading">
      <view class="detail-content">
        <!-- Status Header -->
        <view class="status-header">
          <view :class="['status-large-tag', getStatusClass(detail.bizStatus)]">

            <text class="status-label">{{ getStatusLabel(detail.bizStatus) }}</text>
          </view>
          <text class="in-no-text">{{ detail.inNo }}</text>
        </view>

        <!-- Items Section -->
        <view class="info-group">
          <view class="group-title">材料明细 ({{ detail.items ? detail.items.length : 0 }})</view>
          <view v-if="detail.items && detail.items.length > 0">
            <view v-for="(item, index) in detail.items" :key="index" class="material-item-card">
              <view class="item-main">
                <view class="item-name-box">
                  <text class="item-name">{{ item.materialName }}</text>
                  <text class="item-specs">{{ getSpecText(item) }}</text>
                </view>
                <view class="item-qty-box">
                  <text class="item-qty">{{ item.inQty }}</text>
                  <text class="item-unit">{{ item.materialUnitName || '' }}</text>
                </view>
              </view>
              <view class="item-remark" v-if="item.remark">
                <text class="remark-icon">备注:</text>
                <text class="remark-val">{{ item.remark }}</text>
              </view>
            </view>
          </view>
          <view v-else class="empty-items">暂无材料明细</view>
        </view>

        <!-- Info Section -->
        <view class="info-group">
          <view class="group-title">基本信息</view>
          <view class="info-card">
            <view class="info-item">
              <text class="label">入库日期</text>
              <text class="value">{{ formatDate(detail.inDate, '{y}-{m}-{d}') }}</text>
            </view>
            <view class="info-item">
              <text class="label">创建人</text>
              <text class="value">{{ detail.creatorName || detail.creator || '-' }}</text>
            </view>
            <view class="info-item">
              <text class="label">创建时间</text>
              <text class="value">{{ formatDate(detail.createTime) }}</text>
            </view>
            <view class="info-item vertical">
              <text class="label">备注</text>
              <text class="value remark-text">{{ detail.remark || '无' }}</text>
            </view>
          </view>
        </view>
      </view>
    </scroll-view>

    <!-- Footer Actions -->
    <view class="footer-actions" v-if="!loading && hasFooterActions">
      <view class="actions-inner">
        <!-- Draft Actions -->
        <template v-if="detail.bizStatus === 0">
          <view v-if="hasDeletePerm" class="btn btn-outline danger" @click="handleDelete">删除</view>
          <view v-if="hasUpdatePerm" class="btn btn-outline primary" @click="handleEdit">编辑修改</view>
          <view v-if="hasConfirmPerm" class="btn btn-solid primary" @click="handleConfirm">确认入库</view>
        </template>
        
        <!-- Confirmed Actions -->
        <template v-if="detail.bizStatus === 1 && hasCancelPerm">
          <view class="btn btn-outline danger full" @click="handleCancel">作废单据</view>
        </template>
        
        <!-- Cancelled Actions -->
        <template v-if="detail.bizStatus === 2">
          <view v-if="hasDeletePerm" class="btn btn-outline secondary full" @click="handleDelete">删除记录</view>
        </template>
      </view>
    </view>

    <!-- Loading Overlay -->
    <view class="loading-overlay" v-if="loading">
      <view class="loader"></view>
      <text>正在加载详情...</text>
    </view>
  </view>
</template>

<script>
import { getMaterialIn, confirmMaterialIn, cancelMaterialIn, deleteMaterialIn } from '@/api/wms/materialIn'
import { hasPerm } from '@/utils/permission'
import PERM from '@/utils/perm'
import { parseTime } from '@/utils/ruoyi'

export default {
  data() {
    return {
      id: null,
      detail: {},
      loading: true,
      showMoreActions: false
    }
  },
  computed: {
    hasUpdatePerm() {
      return hasPerm(PERM.WMS_MATERIAL_IN_UPDATE)
    },
    hasDeletePerm() {
      return hasPerm(PERM.WMS_MATERIAL_IN_DELETE)
    },
    hasConfirmPerm() {
      return hasPerm(PERM.WMS_MATERIAL_IN_CONFIRM)
    },
    hasCancelPerm() {
      return hasPerm(PERM.WMS_MATERIAL_IN_CANCEL)
    },
    hasFooterActions() {
      if (Number(this.detail.bizStatus) === 0) {
        return this.hasDeletePerm || this.hasUpdatePerm || this.hasConfirmPerm
      }
      if (Number(this.detail.bizStatus) === 1) {
        return this.hasCancelPerm
      }
      if (Number(this.detail.bizStatus) === 2) {
        return this.hasDeletePerm
      }
      return false
    }
  },
  onLoad(options) {
    if (options.id) {
      this.id = options.id
      this.fetchDetail()
    } else {
      uni.showToast({ title: '参数错误', icon: 'none' })
      setTimeout(() => uni.navigateBack(), 1500)
    }
  },
  methods: {
    handleBack() {
      uni.navigateBack()
    },
    async fetchDetail() {
      this.loading = true
      try {
        const res = await getMaterialIn(this.id)
        this.detail = res.data || res
      } catch (e) {
        console.error(e)
        uni.showToast({ title: '获取详情失败', icon: 'none' })
      } finally {
        this.loading = false
      }
    },
    formatDate(date, format = '{y}-{m}-{d} {h}:{i}') {
      if (!date) return '-'
      return parseTime(date, format)
    },
    getSpecText(item) {
      const specs = [item.materialSpec1, item.materialSpec2, item.materialSpec3].filter(Boolean)
      return specs.length > 0 ? specs.join(' / ') : '无规格'
    },
    getStatusLabel(status) {
      const map = { 0: '草稿', 1: '入库完成', 2: '已作废' }
      return map[status] || '未知'
    },
    getStatusClass(status) {
      const map = { 0: 'status-draft', 1: 'status-confirmed', 2: 'status-cancelled' }
      return map[status] || ''
    },
    getStatusIcon(status) {
      const map = { 0: 'edit_note', 1: 'check_circle', 2: 'cancel' }
      return map[status] || 'help'
    },
    handleEdit() {
      uni.navigateTo({
        url: `./form?id=${this.id}`
      })
    },
    async handleConfirm() {
      const confirmed = await this.asyncShowModal('确认入库', '确认后将增加对应库存，是否继续？')
      if (!confirmed) return
      
      uni.showLoading({ title: '正在提交...' })
      try {
        await confirmMaterialIn(this.id)
        uni.showToast({ title: '入库成功', icon: 'success' })
        uni.setStorageSync('refreshMaterialInList', true)
        this.fetchDetail()
      } catch (e) {
        console.error(e)
      } finally {
        uni.hideLoading()
      }
    },
    // async handleCancel() {
    //   const confirmed = await this.asyncShowModal('作废单据', '作废后库存将回滚，且单据不可逆，是否继续？')
    //   if (!confirmed) return
    //   
    //   uni.showLoading({ title: '正在处理...' })
    //   try {
    //     await cancelMaterialIn(this.id)
    //     uni.showToast({ title: '已作废', icon: 'success' })
    //     uni.setStorageSync('refreshMaterialInList', true)
    //     this.fetchDetail()
    //   } catch (e) {
    //     console.error(e)
    //   } finally {
    //     uni.hideLoading()
    //   }
    // },
    async handleCancel() {
      const confirmed = await this.asyncShowModal('作废单据', '作废后将回滚对应库存，且单据不可逆，是否继续？')
      if (!confirmed) return

      uni.showLoading({ title: '处理中...' })
      try {
        await cancelMaterialIn(this.id)
        uni.showToast({ title: '已作废', icon: 'success' })
        uni.setStorageSync('refreshMaterialInList', true)
        this.fetchDetail()
      } catch (e) {
        console.error(e)
      } finally {
        uni.hideLoading()
      }
    },
    async handleDelete() {
      const confirmed = await this.asyncShowModal('删除单据', '确认删除该入库记录吗？此操作不可恢复。')
      if (!confirmed) return
      
      uni.showLoading({ title: '正在删除...' })
      try {
        await deleteMaterialIn(this.id)
        uni.showToast({ title: '删除成功', icon: 'success' })
        uni.setStorageSync('refreshMaterialInList', true)
        setTimeout(() => uni.navigateBack(), 1500)
      } catch (e) {
        console.error(e)
      } finally {
        uni.hideLoading()
      }
    },
    asyncShowModal(title, content) {
      return new Promise((resolve) => {
        uni.showModal({
          title,
          content,
          success: (res) => resolve(res.confirm)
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
  background-color: #f8fafc;
}

/* Header Styles */
.header-box {
  background-color: #ffffff;
  border-bottom: 1rpx solid #e2e8f0;
  z-index: 100;
}

.status-bar {
  height: var(--status-bar-height);
  width: 100%;
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx 32rpx;
}

.back-btn, .more-btn {
  width: 80rpx;
  height: 80rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  color: #0f172a;
}

.header-title {
  flex: 1;
  text-align: center;
  font-size: 34rpx;
  font-weight: 700;
  color: #0f172a;
}

/* Scroll Content */
.detail-scroll {
  flex: 1;
  height: 0;
}

.detail-content {
  padding: 40rpx 32rpx 180rpx;
}

.status-header {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 60rpx;
}

.status-large-tag {
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding: 16rpx 40rpx;
  border-radius: 100rpx;
  margin-bottom: 24rpx;

  .status-icon {
    font-size: 40rpx;
  }
  
  .status-label {
    font-size: 32rpx;
    font-weight: 800;
  }
}

.status-draft { background-color: #f1f5f9; color: #475569; }
.status-confirmed { background-color: #dcfce7; color: #166534; }
.status-cancelled { background-color: #fee2e2; color: #991b1b; }

.in-no-text {
  font-size: 36rpx;
  font-weight: 800;
  color: #0f172a;
  letter-spacing: -0.02em;
}

/* Info Group */
.info-group {
  margin-bottom: 48rpx;
}

.group-title {
  font-size: 28rpx;
  font-weight: 800;
  color: #64748b;
  margin-bottom: 20rpx;
  margin-left: 8rpx;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.info-card {
  background-color: #ffffff;
  border-radius: 32rpx;
  padding: 32rpx;
  border: 1rpx solid #e2e8f0;
}

.info-item {
  display: flex;
  justify-content: space-between;
  padding: 24rpx 0;
  border-bottom: 1rpx solid #f1f5f9;
  
  &:last-child {
    border-bottom: none;
  }
  
  &.vertical {
    flex-direction: column;
    align-items: flex-start;
    gap: 12rpx;
    
    .value {
      text-align: left;
    }
  }

  .label {
    font-size: 26rpx;
    color: #94a3b8;
    font-weight: 500;
  }
  
  .value {
    font-size: 26rpx;
    color: #1e293b;
    font-weight: 700;
    text-align: right;
  }
  
  .remark-text {
    line-height: 1.6;
    color: #475569;
    font-weight: 500;
  }
}

/* Material Items */
.material-item-card {
  background-color: #ffffff;
  border-radius: 24rpx;
  padding: 24rpx;
  border: 1rpx solid #e2e8f0;
  margin-bottom: 20rpx;
  
  .item-main {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 16rpx;
  }
  
  .item-name-box {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 8rpx;
  }
  
  .item-name {
    font-size: 28rpx;
    font-weight: 800;
    color: #1e293b;
  }
  
  .item-specs {
    font-size: 22rpx;
    color: #94a3b8;
    font-weight: 500;
  }
  
  .item-qty-box {
    display: flex;
    align-items: baseline;
    gap: 4rpx;
    background-color: #f1f5f9;
    padding: 8rpx 20rpx;
    border-radius: 12rpx;
  }
  
  .item-qty {
    font-size: 32rpx;
    font-weight: 800;
    color: #2563eb;
  }
  
  .item-unit {
    font-size: 20rpx;
    font-weight: 700;
    color: #64748b;
  }
  
  .item-remark {
    display: flex;
    align-items: center;
    gap: 12rpx;
    padding-top: 16rpx;
    border-top: 1rpx solid #f1f5f9;
    font-size: 22rpx;
    
    .remark-icon {
      color: #94a3b8;
      font-weight: 500;
    }
    
    .remark-val {
      color: #64748b;
    }
  }
}

.empty-items {
  padding: 60rpx;
  text-align: center;
  color: #94a3b8;
  font-size: 26rpx;
}

/* Footer Actions */
.footer-actions {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background-color: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(10px);
  padding: 30rpx 32rpx calc(30rpx + var(--safe-area-inset-bottom));
  border-top: 1rpx solid #e2e8f0;
}

.actions-inner {
  display: flex;
  gap: 24rpx;
}

.btn {
  height: 88rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 24rpx;
  font-size: 28rpx;
  font-weight: 700;
  transition: all 0.2s;
  flex: 1;
  
  &:active {
    transform: scale(0.96);
  }
  
  &.btn-outline {
    background-color: #ffffff;
    border: 3rpx solid #e2e8f0;
    
    &.danger { color: #ef4444; border-color: #fee2e2; }
    &.primary { color: #2563eb; border-color: #dbeafe; }
    &.secondary { color: #64748b; border-color: #f1f5f9; }
  }
  
  &.btn-solid {
    &.primary {
      background-color: #2563eb;
      color: #ffffff;
      box-shadow: 0 4rpx 12rpx rgba(37, 99, 235, 0.2);
    }
  }
  
  &.full { width: 100%; }
}

.loading-overlay {
  position: absolute;
  inset: 0;
  background-color: #ffffff;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 24rpx;
  color: #64748b;
  font-size: 26rpx;
}

.loader {
  width: 48rpx;
  height: 48rpx;
  border: 4rpx solid #e2e8f0;
  border-top-color: #2563eb;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}
/* tool/list style reference overrides */
.page-container {
  background: #f1f5f9;
}

.header-box {
  background: linear-gradient(135deg, #0ea5e9 0%, #2563eb 100%);
  border-bottom: none;
  box-shadow: 0 12rpx 30rpx rgba(37, 99, 235, 0.22);
}

.detail-content {
  padding: 28rpx 28rpx 180rpx;
}

.group-title {
  margin-left: 8rpx;
  color: #64748b;
  letter-spacing: 0.08em;
}

.status-header {
  background: #ffffff;
  border-radius: 28rpx;
  padding: 36rpx 24rpx;
  box-shadow: 0 12rpx 30rpx rgba(15, 23, 42, 0.06);
  margin-bottom: 32rpx;
}

.in-no-text {
  color: #0f172a;
}

.info-card,
.material-item-card {
  background: #ffffff;
  border: 1rpx solid #e2e8f0;
  border-radius: 24rpx;
  box-shadow: 0 12rpx 30rpx rgba(15, 23, 42, 0.06);
}

.item-qty-box {
  margin-top: 20rpx;
  padding: 18rpx;
  background: #f8fafc;
  border-radius: 18rpx;
}

.footer-actions {
  background: rgba(255, 255, 255, 0.96);
  border-top: none;
  box-shadow: 0 -12rpx 32rpx rgba(15, 23, 42, 0.08);
  backdrop-filter: blur(14px);
}

.btn {
  border-radius: 999rpx;
}

.btn-outline {
  background: #ffffff;
  box-shadow: 0 6rpx 18rpx rgba(15, 23, 42, 0.05);
}

.btn-solid.primary {
  background: linear-gradient(135deg, #0ea5e9, #2563eb);
  box-shadow: 0 12rpx 28rpx rgba(37, 99, 235, 0.26);
}

.nav-header {
  background: linear-gradient(135deg, #0ea5e9 0%, #2563eb 100%);
  position: sticky;
  top: 0;
  z-index: 50;
  flex-shrink: 0;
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
  opacity: 0.75;
}

.nav-arrow-icon {
  width: 36rpx;
  height: 36rpx;
  stroke: #ffffff;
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
  height: 72rpx;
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
</style>
