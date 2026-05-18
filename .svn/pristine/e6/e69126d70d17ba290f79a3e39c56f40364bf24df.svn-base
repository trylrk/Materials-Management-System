<template>
  <view class="page-container">
    <view class="nav-header">
      <view class="status-bar"></view>
      <view class="nav-bar">
        <view class="nav-arrow" hover-class="nav-arrow-hover" @click="handleBack">
          <text class="arrow-text">‹</text>
        </view>
        <text class="nav-title">出库详情</text>
        <view class="nav-placeholder"></view>
      </view>
      <view class="header-wave">
        <view class="wave-fill"></view>
      </view>
    </view>

    <scroll-view scroll-y class="detail-scroll" v-if="!loading">
      <view class="detail-content">
        <view class="status-header">
          <view :class="['status-large-tag', getStatusClass(details.bizStatus)]">
            <text class="status-label">{{ getStatusLabel(details.bizStatus) }}</text>
          </view>
          <text class="in-no-text">{{ details.outNo }}</text>
        </view>

        <view class="info-group">
          <view class="group-title">材料明细 ({{ details.items ? details.items.length : 0 }})</view>
          <view v-if="details.items && details.items.length > 0">
            <view v-for="(item, index) in details.items" :key="index" class="material-item-card">
              <view class="item-top">
                <view class="item-name-box">
                  <text class="item-name">{{ item.materialName }}</text>
                  <view class="item-spec-row">
                    <text class="spec-label">规格:</text>
                    <text class="item-specs">{{ getSpecText(item) }}</text>
                  </view>
                </view>
                <view class="item-qty-panel">
                  <text class="qty-label">出库数量</text>
                  <view class="item-qty-box">
                    <text class="item-qty">{{ item.outQty }}</text>
                    <text class="item-unit">{{ item.materialUnitName || '' }}</text>
                  </view>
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

        <view class="info-group">
          <view class="group-title">基本信息</view>
          <view class="info-card">
            <view class="info-item">
              <text class="label">出库日期</text>
              <text class="value">{{ formatDate(details.outDate) }}</text>
            </view>
            <view class="info-item">
              <text class="label">出库方式</text>
              <text class="value">{{ details.outMode === 1 ? '单独出库' : '按产品领料' }}</text>
            </view>
            <view class="info-item" v-if="details.projectName">
              <text class="label">项目名称</text>
              <text class="value">{{ details.projectName }}</text>
            </view>
            <view class="info-item" v-if="details.productName">
              <text class="label">关联产品</text>
              <text class="value">{{ details.productName }} ({{ details.productQty || 0 }} {{ details.productUnitName || '' }})</text>
            </view>
            <view class="info-item">
              <text class="label">创建人</text>
              <text class="value">{{ details.creatorName || '-' }}</text>
            </view>
            <view class="info-item">
              <text class="label">创建时间</text>
              <text class="value">{{ formatFullDate(details.createTime) }}</text>
            </view>
            <view class="info-item" v-if="details.bizStatus === 1">
              <text class="label">确认人</text>
              <text class="value">{{ details.updaterName || '-' }}</text>
            </view>
            <view class="info-item" v-if="details.bizStatus === 1">
              <text class="label">确认时间</text>
              <text class="value">{{ formatFullDate(details.confirmTime) }}</text>
            </view>
            <view class="info-item" v-if="details.bizStatus === 2">
              <text class="label">作废说明</text>
              <text class="value danger-text">{{ details.cancelReason || '系统作废/手动作废' }}</text>
            </view>
            <view class="info-item vertical">
              <text class="label">备注</text>
              <text class="value remark-text">{{ details.remark || '无备注' }}</text>
            </view>
          </view>
        </view>
      </view>
    </scroll-view>

    <view class="footer-actions" v-if="!loading && hasFooterActions">
      <view class="actions-inner">
        <template v-if="details.bizStatus === 0">
          <view v-if="hasDeletePerm" class="btn btn-outline danger" @click="handleDelete">删除</view>
          <view v-if="hasUpdatePerm" class="btn btn-outline primary" @click="handleEdit">编辑修改</view>
          <view v-if="hasConfirmPerm" class="btn btn-solid primary" @click="handleConfirm">确认出库</view>
        </template>

        <template v-if="details.bizStatus === 1">
          <view v-if="hasCancelPerm" class="btn btn-solid danger full" @click="handleCancel">作废单据</view>
        </template>
      </view>
    </view>

    <view class="loading-overlay" v-if="loading">
      <view class="loader"></view>
      <text>正在加载详情...</text>
    </view>
  </view>
</template>

<script>
import { getMaterialOut, deleteMaterialOut, confirmMaterialOut, cancelMaterialOut } from '@/api/wms/materialOut'
import { hasPerm } from '@/utils/permission'
import PERM from '@/utils/perm'
import { parseTime } from '@/utils/ruoyi'

export default {
  data() {
    return {
      id: null,
      details: {},
      loading: false,
      PERM: PERM
    }
  },
  computed: {
    hasUpdatePerm() {
      return hasPerm(PERM.WMS_MATERIAL_OUT_UPDATE)
    },
    hasDeletePerm() {
      return hasPerm(PERM.WMS_MATERIAL_OUT_DELETE)
    },
    hasConfirmPerm() {
      return hasPerm(PERM.WMS_MATERIAL_OUT_CONFIRM)
    },
    hasCancelPerm() {
      return hasPerm(PERM.WMS_MATERIAL_OUT_CANCEL)
    },
    hasFooterActions() {
      if (!this.details.id) return false
      if (Number(this.details.bizStatus) === 0) {
        return this.hasDeletePerm || this.hasUpdatePerm || this.hasConfirmPerm
      }
      if (Number(this.details.bizStatus) === 1) {
        return this.hasCancelPerm
      }
      return false
    }
  },
  onLoad(options) {
    if (options.id) {
      this.id = options.id
      this.fetchDetail()
    }
  },
  methods: {
    hasPerm,
    handleBack() {
      uni.navigateBack()
    },
    async fetchDetail() {
      this.loading = true
      try {
        const res = await getMaterialOut(this.id)
        this.details = res.data || res
      } catch (e) {
        uni.showToast({ title: '加载失败', icon: 'none' })
      } finally {
        this.loading = false
      }
    },
    handleEdit() {
      uni.navigateTo({ url: `./form?id=${this.id}` })
    },
    handleDelete() {
      uni.showModal({
        title: '提示',
        content: '确定要删除该出库单吗？',
        success: async (res) => {
          if (res.confirm) {
            try {
              await deleteMaterialOut(this.id)
              uni.showToast({ title: '删除成功', icon: 'success' })
              uni.setStorageSync('refreshMaterialOutList', true)
              setTimeout(() => uni.navigateBack(), 1000)
            } catch (e) {}
          }
        }
      })
    },
    handleConfirm() {
      uni.showModal({
        title: '确认出库',
        content: '确认后将正式扣减库存，是否继续？',
        success: async (res) => {
          if (res.confirm) {
            try {
              await confirmMaterialOut(this.id)
              uni.showToast({ title: '出库成功', icon: 'success' })
              this.fetchDetail()
              uni.setStorageSync('refreshMaterialOutList', true)
            } catch (e) {}
          }
        }
      })
    },
    handleCancel() {
      uni.showModal({
        title: '作废提示',
        content: '作废后库存将原路冲回，确定继续吗？',
        success: async (res) => {
          if (res.confirm) {
            try {
              await cancelMaterialOut(this.id)
              uni.showToast({ title: '已作废', icon: 'success' })
              this.fetchDetail()
              uni.setStorageSync('refreshMaterialOutList', true)
            } catch (e) {}
          }
        }
      })
    },
    getStatusLabel(status) {
      const map = { 0: '草稿', 1: '出库完成', 2: '已作废' }
      return map[status] || '未知'
    },
    getStatusClass(status) {
      const map = { 0: 'status-draft', 1: 'status-confirmed', 2: 'status-cancelled' }
      return map[status] || ''
    },
    getSpecText(item) {
      const specs = [item.materialSpec1, item.materialSpec2, item.materialSpec3].filter(Boolean)
      return specs.length > 0 ? specs.join(' / ') : '无规格'
    },
    formatDate(date) {
      if (!date) return '-'
      return parseTime(date, '{y}-{m}-{d}')
    },
    formatFullDate(date) {
      if (!date) return '-'
      return parseTime(date, '{y}-{m}-{d} {h}:{i}')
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

.detail-scroll {
  flex: 1;
  height: 0;
}

.detail-content {
  padding: 28rpx 28rpx 180rpx;
}

.status-header {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 32rpx;
  background: #ffffff;
  border-radius: 28rpx;
  padding: 36rpx 24rpx;
  box-shadow: 0 12rpx 30rpx rgba(15, 23, 42, 0.06);
}

.status-large-tag {
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding: 16rpx 40rpx;
  border-radius: 100rpx;
  margin-bottom: 24rpx;
}

.status-label {
  font-size: 32rpx;
  font-weight: 800;
}

.status-draft {
  background-color: #f1f5f9;
  color: #475569;
}

.status-confirmed {
  background-color: #dcfce7;
  color: #166534;
}

.status-cancelled {
  background-color: #fee2e2;
  color: #991b1b;
}

.in-no-text {
  font-size: 36rpx;
  font-weight: 800;
  color: #0f172a;
  letter-spacing: -0.02em;
}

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
  border-radius: 24rpx;
  padding: 32rpx;
  border: 1rpx solid #e2e8f0;
  box-shadow: 0 12rpx 30rpx rgba(15, 23, 42, 0.06);
}

.info-item {
  display: flex;
  justify-content: space-between;
  padding: 24rpx 0;
  border-bottom: 1rpx solid #f1f5f9;
}

.info-item:last-child {
  border-bottom: none;
}

.info-item.vertical {
  flex-direction: column;
  align-items: flex-start;
  gap: 12rpx;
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

.info-item.vertical .value {
  text-align: left;
}

.remark-text {
  line-height: 1.6;
  color: #475569;
  font-weight: 500;
}

.danger-text {
  color: #dc2626;
}

.material-item-card {
  background-color: #ffffff;
  border-radius: 24rpx;
  padding: 24rpx;
  border: 1rpx solid #e2e8f0;
  margin-bottom: 20rpx;
  box-shadow: 0 12rpx 30rpx rgba(15, 23, 42, 0.06);
}

.item-top {
  display: flex;
  justify-content: space-between;
  align-items: stretch;
  gap: 24rpx;
}

.item-name-box {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 10rpx;
}

.item-name {
  font-size: 28rpx;
  font-weight: 800;
  color: #1e293b;
  line-height: 1.5;
  word-break: break-all;
}

.item-spec-row {
  display: flex;
  align-items: flex-start;
  gap: 8rpx;
}

.spec-label {
  font-size: 22rpx;
  color: #94a3b8;
  font-weight: 600;
  flex-shrink: 0;
}

.item-specs {
  font-size: 22rpx;
  color: #94a3b8;
  font-weight: 500;
  line-height: 1.5;
  word-break: break-all;
}

.item-qty-panel {
  width: 184rpx;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: flex-end;
  gap: 10rpx;
}

.qty-label {
  font-size: 22rpx;
  color: #94a3b8;
  text-align: right;
  font-weight: 600;
}

.item-qty-box {
  display: flex;
  align-items: baseline;
  justify-content: flex-end;
  gap: 4rpx;
}

.item-qty {
  font-size: 40rpx;
  font-weight: 800;
  color: #2563eb;
}

.item-unit {
  font-size: 24rpx;
  font-weight: 700;
  color: #64748b;
}

.item-remark {
  display: flex;
  align-items: flex-start;
  gap: 12rpx;
  margin-top: 20rpx;
  padding-top: 16rpx;
  border-top: 1rpx solid #f1f5f9;
  font-size: 22rpx;
}

.remark-icon {
  color: #94a3b8;
  font-weight: 500;
}

.remark-val {
  color: #64748b;
  line-height: 1.6;
  word-break: break-all;
  flex: 1;
}

.empty-items {
  padding: 60rpx;
  text-align: center;
  color: #94a3b8;
  font-size: 26rpx;
}

.footer-actions {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: rgba(255, 255, 255, 0.96);
  backdrop-filter: blur(14px);
  padding: 30rpx 32rpx calc(30rpx + var(--safe-area-inset-bottom));
  box-shadow: 0 -12rpx 32rpx rgba(15, 23, 42, 0.08);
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
  border-radius: 999rpx;
  font-size: 28rpx;
  font-weight: 700;
  transition: all 0.2s;
  flex: 1;
}

.btn:active {
  transform: scale(0.96);
}

.btn.btn-outline {
  background-color: #ffffff;
  border: 3rpx solid #e2e8f0;
  box-shadow: 0 6rpx 18rpx rgba(15, 23, 42, 0.05);
}

.btn.btn-outline.danger {
  color: #ef4444;
  border-color: #fee2e2;
}

.btn.btn-outline.primary {
  color: #2563eb;
  border-color: #dbeafe;
}

.btn.btn-outline.secondary {
  color: #64748b;
  border-color: #f1f5f9;
}

.btn.btn-solid.primary {
  background: linear-gradient(135deg, #0ea5e9, #2563eb);
  color: #ffffff;
  box-shadow: 0 12rpx 28rpx rgba(37, 99, 235, 0.26);
}

.btn.btn-solid.danger {
  background-color: #f43f5e;
  color: #ffffff;
  box-shadow: 0 12rpx 28rpx rgba(239, 68, 68, 0.22);
}

.btn.full {
  width: 100%;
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
  to {
    transform: rotate(360deg);
  }
}
</style>
