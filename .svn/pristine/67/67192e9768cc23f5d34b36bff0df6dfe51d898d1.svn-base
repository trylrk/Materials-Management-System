<template>
  <view class="page-container">
    <view class="header-box">
      <view class="status-bar"></view>
      <view class="header-content">
        <view class="nav-arrow" hover-class="nav-arrow-hover" @click="handleBack">
          <text class="arrow-text">‹</text>
        </view>
        <text class="header-title">项目列表</text>
        <view class="nav-placeholder"></view>
      </view>
      <view class="header-wave">
        <view class="wave-fill"></view>
      </view>
    </view>

    <scroll-view
      class="list-main"
      scroll-y
      @scrolltolower="loadMore"
      refresher-enabled
      :refresher-triggered="isRefreshing"
      @refresherrefresh="onRefresh"
    >
      <view class="list-inner">
        <view
          v-for="item in projectList"
          :key="item.id"
          class="data-card"
          hover-class="card-hover"
          :hover-stop-propagation="true"
        >
          <view class="card-body">
            <view class="order-header">
              <view class="meta-info">
                <text class="detail-label">项目名称</text>
                <text class="project-name">{{ item.name || '-' }}</text>
                <text class="project-code">编号：{{ item.code || '-' }}</text>
              </view>
              <view :class="['mini-status', item.projectStatus === 1 ? 's-finished' : 's-progress']">
                {{ item.projectStatus === 1 ? '已结束' : '进行中' }}
              </view>
            </view>

            <view class="info-panel">
              <view class="info-row">
                <text class="info-label">负责人</text>
                <text class="info-value">{{ item.managerName || '-' }}</text>
              </view>
              <view class="info-row">
                <text class="info-label">联系电话</text>
                <text class="info-value">{{ item.managerPhone || '-' }}</text>
              </view>
            </view>

            <view v-if="hasRowActionPerm" class="card-footer">
              <view
                v-if="hasDeletePerm"
                class="action-btn btn-delete"
                @click.stop="handleDelete(item)"
                hover-class="btn-delete-active"
                :hover-stop-propagation="true"
              >
                <text class="btn-text btn-text-delete">删除</text>
              </view>
              <view
                v-if="hasUpdatePerm"
                class="action-btn btn-edit"
                @click.stop="handleEdit(item)"
                hover-class="btn-edit-active"
                :hover-stop-propagation="true"
              >
                <text class="btn-text">编辑</text>
              </view>
            </view>
          </view>
        </view>

        <view v-if="!loading && projectList.length === 0" class="empty-placeholder">
          <text class="placeholder-msg">暂无项目数据</text>
        </view>

        <view v-if="loading" class="load-indicator">
          <view class="dot-loader"></view>
          <text>加载中...</text>
        </view>

        <view v-else-if="noMore && projectList.length > 0" class="load-indicator">
          <text>没有更多了</text>
        </view>
      </view>
    </scroll-view>

    <view v-if="hasCreatePerm" class="fab" @click="handleAdd" hover-class="fab-hover">
      <text class="fab-text">+</text>
    </view>
  </view>
</template>

<script>
import { getProjectPage, deleteProject } from '@/api/wms/project.js'
import { hasPerm } from '@/utils/permission.js'
import PERM from '@/utils/perm.js'

export default {
  data() {
    return {
      searchQuery: '',
      projectList: [],
      loading: false,
      isRefreshing: false,
      noMore: false,
      pageNum: 1,
      pageSize: 10
    }
  },
  computed: {
    hasCreatePerm() {
      return hasPerm(PERM.WMS_PROJECT_CREATE)
    },
    hasUpdatePerm() {
      return hasPerm(PERM.WMS_PROJECT_UPDATE)
    },
    hasDeletePerm() {
      return hasPerm(PERM.WMS_PROJECT_DELETE)
    },
    hasRowActionPerm() {
      return this.hasUpdatePerm || this.hasDeletePerm
    }
  },
  onShow() {
    this.onRefresh()
  },
  methods: {
    handleBack() {
      uni.navigateBack()
    },

    async loadProjectList() {
      if (this.loading) return
      this.loading = true

      try {
        const params = {
          pageNo: this.pageNum,
          pageSize: this.pageSize,
          name: this.searchQuery || undefined,
          code: this.searchQuery || undefined
        }

        const res = await getProjectPage(params)
        const data = res.data || res || {}
        const list = data.list || data.rows || []
        const total = data.total || 0

        if (this.pageNum === 1) {
          this.projectList = list
        } else {
          this.projectList = [...this.projectList, ...list]
        }

        this.noMore = this.projectList.length >= total
      } catch (error) {
        uni.showToast({
          title: '加载失败',
          icon: 'none'
        })
      } finally {
        this.loading = false
        this.isRefreshing = false
      }
    },

    handleSearch() {
      this.pageNum = 1
      this.noMore = false
      this.loadProjectList()
    },

    onRefresh() {
      this.isRefreshing = true
      this.pageNum = 1
      this.noMore = false
      this.loadProjectList()
    },

    loadMore() {
      if (!this.noMore && !this.loading) {
        this.pageNum++
        this.loadProjectList()
      }
    },

    handleAdd() {
      uni.navigateTo({
        url: '/pages/project/form'
      })
    },

    handleEdit(item) {
      uni.navigateTo({
        url: `/pages/project/form?id=${item.id}`
      })
    },

    async handleDelete(item) {
      const res = await new Promise((resolve) => {
        uni.showModal({
          title: '确认删除',
          content: `确定要删除项目"${item.name}"吗？`,
          confirmColor: '#f43f5e',
          success: (e) => {
            resolve(e.confirm)
          }
        })
      })

      if (!res) return

      try {
        await deleteProject(item.id)
        uni.showToast({
          title: '删除成功',
          icon: 'success'
        })
        this.onRefresh()
      } catch (error) {
        uni.showToast({
          title: '删除失败',
          icon: 'none'
        })
      }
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

.header-search-input {
  flex: 1;
  font-size: 28rpx;
  color: #0f172a;
}

.list-main {
  flex: 1;
  height: 0;
}

.list-inner {
  padding: 28rpx 28rpx 170rpx;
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
  gap: 24rpx;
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

.project-name {
  display: block;
  font-size: 32rpx;
  font-weight: 700;
  color: #0f172a;
  line-height: 1.4;
  word-break: break-all;
}

.project-code {
  display: block;
  margin-top: 8rpx;
  font-size: 24rpx;
  color: #64748b;
  word-break: break-all;
}

.mini-status {
  flex-shrink: 0;
  padding: 8rpx 18rpx;
  border-radius: 10rpx;
  font-size: 20rpx;
  font-weight: 700;
}

.s-progress {
  background: #dbeafe;
  color: #1d4ed8;
}

.s-finished {
  background: #e2e8f0;
  color: #475569;
}

.info-panel {
  padding: 20rpx;
  border-radius: 18rpx;
  background: #f8fafc;
}

.info-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24rpx;
}

.info-row + .info-row {
  margin-top: 16rpx;
}

.info-label {
  flex-shrink: 0;
  font-size: 24rpx;
  color: #94a3b8;
}

.info-value {
  flex: 1;
  text-align: right;
  font-size: 28rpx;
  font-weight: 500;
  color: #334155;
  word-break: break-all;
}

.card-footer {
  display: flex;
  justify-content: flex-end;
  gap: 20rpx;
  padding-top: 24rpx;
  border-top: 1rpx solid #f8fafc;
}

.action-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 140rpx;
  padding: 16rpx 28rpx;
  border-radius: 999rpx;
}

.btn-delete {
  background: #fff1f2;
}

.btn-delete-active {
  opacity: 0.9;
}

.btn-edit {
  background: #eff6ff;
}

.btn-edit-active {
  opacity: 0.9;
}

.btn-text {
  font-size: 24rpx;
  font-weight: 700;
  color: #2563eb;
}

.btn-text-delete {
  color: #f43f5e;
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

.fab {
  position: fixed;
  right: 36rpx;
  bottom: 140rpx;
  width: 100rpx;
  height: 100rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #0ea5e9, #2563eb);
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
  margin-top: 2rpx;
}

@keyframes rotate {
  to {
    transform: rotate(360deg);
  }
}
</style>
