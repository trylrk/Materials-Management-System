<template>
  <view class="page-container">
    <view class="nav-header">
      <view class="status-bar"></view>
      <view class="nav-bar">
        <view class="nav-arrow" hover-class="nav-arrow-hover" @click="handleBack">
          <text class="arrow-text">‹</text>
        </view>
        <text class="nav-title">出库审核</text>
        <view class="nav-placeholder"></view>
      </view>
      <view class="header-wave">
        <view class="wave-fill"></view>
      </view>
    </view>

    <scroll-view scroll-y class="detail-scroll" v-if="!loading">
      <view class="detail-content">
        <view class="status-header">
          <view :class="['status-large-tag', getStatusClass(detail.bizStatus)]">
            <text class="status-label">{{ getStatusLabel(detail.bizStatus) }}</text>
          </view>
          <text class="out-no-text">{{ detail.outNo || '-' }}</text>
        </view>

        <view class="info-group">
          <view class="group-title">出库明细 ({{ detail.items ? detail.items.length : 0 }})</view>
          <view v-if="detail.items && detail.items.length > 0">
            <view v-for="(item, index) in detail.items" :key="index" class="detail-item-card">
              <view class="item-head">
                <view class="item-title-wrap">
                  <view class="type-tag" :class="item.itemType === 'product' ? 'tag-product' : 'tag-material'">
                    <text class="type-tag-text">{{ item.itemType === 'product' ? '产品' : '材料' }}</text>
                  </view>
                  <text class="item-name">{{ item.itemName || '-' }}</text>
                </view>
                <view class="qty-box">
                  <text class="qty-label">出库</text>
                  <text class="qty-value">{{ formatQty(item.outQty) }}</text>
                  <text class="qty-unit">{{ item.itemUnitName || '' }}</text>
                </view>
              </view>
              <text class="item-spec">{{ getSpecText(item) }}</text>
              <view v-if="item.remark" class="item-remark">
                <text class="remark-label">备注:</text>
                <text class="remark-value">{{ item.remark }}</text>
              </view>
            </view>
          </view>
          <view v-else class="empty-items">暂无出库明细</view>
        </view>

        <view v-if="showAuditArea" class="info-group">
          <view class="group-title">审核意见</view>
          <view class="audit-card">
            <textarea
              class="audit-textarea"
              v-model="reviewComment"
              placeholder="请输入审核意见"
              placeholder-class="audit-placeholder"
              auto-height
            ></textarea>
          </view>
        </view>

        <view class="info-group">
          <view class="group-title">基本信息</view>
          <view class="info-card">
            <view class="info-item">
              <text class="label">项目名称</text>
              <text class="value">{{ detail.projectName || '-' }}</text>
            </view>
            <view class="info-item">
              <text class="label">项目编号</text>
              <text class="value">{{ detail.projectCode || '-' }}</text>
            </view>
            <view class="info-item">
              <text class="label">出库日期</text>
              <text class="value">{{ formatDate(detail.outDate, '{y}-{m}-{d}') }}</text>
            </view>
            <view class="info-item">
              <text class="label">创建人</text>
              <text class="value">{{ detail.creatorName || detail.creator || '-' }}</text>
            </view>
            <view class="info-item">
              <text class="label">创建时间</text>
              <text class="value">{{ formatDate(detail.createTime) }}</text>
            </view>
            <view class="info-item">
              <text class="label">审核人</text>
              <text class="value">{{ detail.reviewerName || '-' }}</text>
            </view>
            <view class="info-item">
              <text class="label">审核时间</text>
              <text class="value">{{ formatDate(detail.reviewTime) }}</text>
            </view>
            <view class="info-item vertical">
              <text class="label">审核意见</text>
              <text class="value remark-text">{{ detail.reviewComment || '无' }}</text>
            </view>
            <view class="info-item vertical">
              <text class="label">备注</text>
              <text class="value remark-text">{{ detail.remark || '无' }}</text>
            </view>
          </view>
        </view>

        <view class="bottom-spacer" :class="{ 'with-footer': showAuditArea }"></view>
      </view>
    </scroll-view>

    <view v-if="showAuditArea" class="footer-bar">
      <view class="action-btn-group">
        <view v-if="hasRejectPerm" class="btn-reject" hover-class="btn-reject-hover" @click="handleReject">
          <text class="btn-reject-text">驳回</text>
        </view>
        <view v-if="hasApprovePerm" class="btn-approve" hover-class="btn-approve-hover" @click="handleApprove">
          <text class="btn-approve-text">通过</text>
        </view>
      </view>
    </view>

    <view class="loading-overlay" v-if="loading">
      <view class="loader"></view>
      <text>加载中...</text>
    </view>

    <view v-if="actionLoading" class="action-loading-mask">
      <view class="action-loading-card">
        <view class="loader loader-light"></view>
        <text class="action-loading-text">{{ actionLoadingText }}</text>
      </view>
    </view>
  </view>
</template>

<script>
import { approveProjectOut, getProjectOut, rejectProjectOut } from '@/api/wms/projectOut'
import { hasAnyPerm, hasPerm } from '@/utils/permission'
import PERM from '@/utils/perm'
import { parseTime } from '@/utils/ruoyi'

export default {
  data() {
    return {
      id: null,
      detail: {},
      loading: true,
      isAuditMode: false,
      reviewComment: '',
      actionLoading: false,
      actionLoadingText: '处理中...'
    }
  },
  computed: {
    showAuditArea() {
      return this.isAuditMode && Number(this.detail.bizStatus) === 1 && this.hasAnyAuditPerm
    },
    hasApprovePerm() {
      return hasPerm(PERM.WMS_PROJECT_OUT_APPROVE)
    },
    hasRejectPerm() {
      return hasPerm(PERM.WMS_PROJECT_OUT_REJECT)
    },
    hasAnyAuditPerm() {
      return hasAnyPerm([PERM.WMS_PROJECT_OUT_APPROVE, PERM.WMS_PROJECT_OUT_REJECT])
    }
  },
  onLoad(options) {
    if (!options.id) {
      uni.showToast({ title: '缺少单据ID', icon: 'none' })
      setTimeout(() => {
        uni.navigateBack()
      }, 1200)
      return
    }
    this.id = Number(options.id)
    this.isAuditMode = options.mode === 'audit'
    this.fetchDetail()
  },
  methods: {
    handleBack() {
      uni.navigateBack()
    },
    async fetchDetail() {
      this.loading = true
      try {
        const res = await getProjectOut(this.id)
        this.detail = res.data || res || {}
      } catch (error) {
        uni.showToast({ title: '获取详情失败', icon: 'none' })
      } finally {
        this.loading = false
      }
    },
    async handleApprove() {
      if (!this.showAuditArea) {
        return
      }
      const confirmed = await this.showConfirm('审核通过', `确认通过项目出库单 ${this.detail.outNo || ''} 吗？`)
      if (!confirmed) {
        return
      }
      this.setActionLoading(true, '审核中...')
      try {
        await approveProjectOut({
          id: this.id,
          reviewComment: (this.reviewComment || '').trim()
        })
        uni.showToast({ title: '审核通过成功', icon: 'success' })
        uni.setStorageSync('refreshProjectOutList', true)
        setTimeout(() => {
          uni.navigateBack()
        }, 1200)
      } catch (error) {
        uni.showToast({ title: (error && error.msg) || '审核失败', icon: 'none' })
      } finally {
        this.setActionLoading(false)
      }
    },
    async handleReject() {
      if (!this.showAuditArea) {
        return
      }
      const comment = (this.reviewComment || '').trim()
      if (!comment) {
        uni.showToast({ title: '请输入审核意见', icon: 'none' })
        return
      }
      const confirmed = await this.showConfirm('驳回确认', `确认驳回项目出库单 ${this.detail.outNo || ''} 吗？`)
      if (!confirmed) {
        return
      }
      this.setActionLoading(true, '驳回中...')
      try {
        await rejectProjectOut({
          id: this.id,
          reviewComment: comment
        })
        uni.showToast({ title: '驳回成功', icon: 'success' })
        uni.setStorageSync('refreshProjectOutList', true)
        setTimeout(() => {
          uni.navigateBack()
        }, 1200)
      } catch (error) {
        uni.showToast({ title: (error && error.msg) || '驳回失败', icon: 'none' })
      } finally {
        this.setActionLoading(false)
      }
    },
    setActionLoading(loading, text = '处理中...') {
      this.actionLoading = loading
      this.actionLoadingText = text
    },
    formatDate(date, format = '{y}-{m}-{d} {h}:{i}') {
      if (!date) {
        return '-'
      }
      return parseTime(date, format)
    },
    formatQty(value) {
      if (value === undefined || value === null || value === '') {
        return '0'
      }
      return String(value)
    },
    getSpecText(item) {
      const specs = [item.itemSpec1, item.itemSpec2, item.itemSpec3].filter(Boolean)
      return specs.length ? `规格: ${specs.join(' / ')}` : '规格: 无'
    },
    getStatusLabel(status) {
      const map = { 0: '草稿', 1: '待审核', 2: '已审核', 3: '已驳回' }
      return map[status] || '未知'
    },
    getStatusClass(status) {
      const map = {
        0: 'status-draft',
        1: 'status-pending',
        2: 'status-approved',
        3: 'status-rejected'
      }
      return map[status] || ''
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
  background: #f1f5f9;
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

.nav-arrow,
.nav-placeholder {
  width: 72rpx;
  height: 72rpx;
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

.nav-title {
  font-size: 36rpx;
  font-weight: 800;
  color: #ffffff;
  letter-spacing: 0.02em;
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
  padding: 28rpx 28rpx 0;
}

.status-header {
  background: #ffffff;
  border-radius: 28rpx;
  padding: 36rpx 24rpx;
  box-shadow: 0 12rpx 30rpx rgba(15, 23, 42, 0.06);
  margin-bottom: 32rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.status-large-tag {
  display: flex;
  align-items: center;
  padding: 16rpx 40rpx;
  border-radius: 100rpx;
  margin-bottom: 24rpx;
}

.status-label {
  font-size: 32rpx;
  font-weight: 800;
}

.status-draft { background-color: #f1f5f9; color: #475569; }
.status-pending { background-color: #fef3c7; color: #b45309; }
.status-approved { background-color: #dcfce7; color: #166534; }
.status-rejected { background-color: #fee2e2; color: #991b1b; }

.out-no-text {
  font-size: 36rpx;
  font-weight: 800;
  color: #0f172a;
  text-align: center;
  word-break: break-all;
}

.info-group {
  margin-bottom: 32rpx;
}

.group-title {
  font-size: 28rpx;
  font-weight: 800;
  color: #64748b;
  margin-bottom: 20rpx;
  margin-left: 8rpx;
  letter-spacing: 0.08em;
}

.detail-item-card,
.info-card,
.audit-card {
  background: #ffffff;
  border: 1rpx solid #e2e8f0;
  border-radius: 24rpx;
  box-shadow: 0 12rpx 30rpx rgba(15, 23, 42, 0.06);
}

.detail-item-card {
  padding: 24rpx;
  margin-bottom: 20rpx;
}

.item-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16rpx;
}

.item-title-wrap {
  flex: 1;
  min-width: 0;
}

.type-tag {
  display: inline-flex;
  padding: 4rpx 12rpx;
  border-radius: 999rpx;
  margin-bottom: 10rpx;
}

.tag-product {
  background: #dbeafe;
}

.tag-material {
  background: #e0f2fe;
}

.type-tag-text {
  font-size: 20rpx;
  font-weight: 700;
  color: #2563eb;
}

.item-name {
  display: block;
  font-size: 30rpx;
  font-weight: 800;
  color: #1e293b;
  line-height: 1.5;
}

.item-spec {
  display: block;
  margin-top: 12rpx;
  font-size: 24rpx;
  color: #64748b;
  line-height: 1.6;
}

.qty-box {
  margin-top: 4rpx;
  padding: 18rpx;
  background: #f8fafc;
  border-radius: 18rpx;
  display: flex;
  align-items: baseline;
  gap: 6rpx;
}

.qty-label {
  font-size: 22rpx;
  color: #64748b;
}

.qty-value {
  font-size: 38rpx;
  font-weight: 800;
  color: #2563eb;
}

.qty-unit {
  font-size: 22rpx;
  color: #64748b;
}

.item-remark {
  display: flex;
  gap: 12rpx;
  padding-top: 16rpx;
  margin-top: 16rpx;
  border-top: 1rpx solid #f1f5f9;
}

.remark-label {
  font-size: 22rpx;
  color: #94a3b8;
}

.remark-value {
  flex: 1;
  font-size: 22rpx;
  color: #64748b;
  line-height: 1.6;
}

.empty-items {
  padding: 60rpx;
  text-align: center;
  color: #94a3b8;
  font-size: 26rpx;
  background: #ffffff;
  border-radius: 24rpx;
}

.info-card {
  padding: 32rpx;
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

.remark-text {
  text-align: left;
  line-height: 1.6;
  color: #475569;
  font-weight: 500;
}

.audit-card {
  padding: 24rpx;
}

.audit-textarea {
  width: 100%;
  min-height: 180rpx;
  background: #f8fafc;
  border: 1rpx solid #e2e8f0;
  border-radius: 16rpx;
  padding: 20rpx;
  box-sizing: border-box;
  font-size: 28rpx;
  color: #1e293b;
}

.audit-placeholder {
  color: #94a3b8;
  font-size: 28rpx;
}

.bottom-spacer {
  height: 60rpx;
}

.bottom-spacer.with-footer {
  height: 180rpx;
}

.footer-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  padding: 16rpx 28rpx;
  padding-bottom: calc(16rpx + env(safe-area-inset-bottom));
  background: #ffffff;
  border-top: 1rpx solid #f1f5f9;
  z-index: 50;
}

.action-btn-group {
  display: flex;
  gap: 20rpx;
}

.btn-reject,
.btn-approve {
  flex: 1;
  height: 88rpx;
  border-radius: 44rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.btn-reject {
  background: #fee2e2;
}

.btn-reject-hover {
  opacity: 0.85;
}

.btn-reject-text {
  font-size: 30rpx;
  font-weight: 700;
  color: #dc2626;
}

.btn-approve {
  background: linear-gradient(135deg, #0ea5e9, #2563eb);
}

.btn-approve-hover {
  opacity: 0.85;
}

.btn-approve-text {
  font-size: 30rpx;
  font-weight: 700;
  color: #ffffff;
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

.loader-light {
  border-color: rgba(255, 255, 255, 0.2);
  border-top-color: #ffffff;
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

@keyframes spin {
  to { transform: rotate(360deg); }
}
</style>
