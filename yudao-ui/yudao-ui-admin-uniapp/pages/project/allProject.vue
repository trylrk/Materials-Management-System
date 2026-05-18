<template>
  <view class="container">
    <!-- Header Section -->
    <view class="header">
      <view class="header-top">
        <text class="title">项目列表</text>
        <view class="add-btn" @click="handleAdd">
          <uni-icons type="plus" size="16" color="#fff"></uni-icons>
          <text class="add-text">添加项目</text>
        </view>
      </view>

      <!-- Search Bar -->
      <view class="search-bar">
        <view class="search-icon-wrap">
          <uni-icons type="search" size="16" color="#94a3b8"></uni-icons>
        </view>
        <input
          class="search-input"
          v-model="searchQuery"
          placeholder="搜索项目名称或ID..."
          placeholder-class="search-placeholder"
          @confirm="handleSearch"
        />
      </view>
    </view>

    <!-- Project List -->
    <scroll-view
      class="list-container"
      scroll-y
      @scrolltolower="loadMore"
      :refresher-enabled="true"
      @refresherrefresh="onRefresh"
      :refresher-triggered="isRefreshing"
    >
      <view class="project-card" v-for="item in projectList" :key="item.id">
        <!-- Card Header -->
        <view class="card-header">
          <view class="title-wrap">
            <text class="project-name">{{ item.name }}</text>
            <text class="project-code">编号: {{ item.code }}</text>
          </view>
          <view :class="['status-badge', item.projectStatus === 1 ? 'status-finished' : 'status-progress']">
            <text class="status-text">{{ item.projectStatus === 1 ? '已结束' : '进行中' }}</text>
          </view>
        </view>

        <!-- Card Body -->
        <view class="card-body">
          <view class="info-row">
            <view class="info-item">
              <text class="info-label">负责人</text>
              <text class="info-value">{{ item.managerName || '-' }}</text>
            </view>
            <view class="info-item">
              <text class="info-label">联系电话</text>
              <text class="info-value">{{ item.managerPhone || '-' }}</text>
            </view>
          </view>
        </view>

        <!-- Card Footer -->
        <view class="card-footer">
          <view class="action-btn btn-delete" @click="handleDelete(item)">
            <uni-icons type="trash" size="14" color="#f43f5e"></uni-icons>
            <text class="btn-text">删除</text>
          </view>
          <view class="action-btn btn-edit" @click="handleEdit(item)">
            <uni-icons type="compose" size="14" color="#135bec"></uni-icons>
            <text class="btn-text">编辑</text>
          </view>
        </view>
      </view>

      <!-- Empty State -->
      <view class="empty-state" v-if="!loading && projectList.length === 0">
        <text class="empty-text">暂无项目数据</text>
      </view>

      <!-- Loading More -->
      <view class="loading-more" v-if="projectList.length > 0">
        <text class="loading-text" v-if="loading">加载中...</text>
        <text class="loading-text" v-else-if="noMore">没有更多了</text>
      </view>
    </scroll-view>
  </view>
</template>

<script>
import { getProjectPage, deleteProject } from '@/api/wms/project.js'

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
  onShow() {
    this.onRefresh()
  },
  methods: {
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
        console.error('加载项目列表失败:', error)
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
        console.error('删除项目失败:', error)
        uni.showToast({
          title: '删除失败',
          icon: 'none'
        })
      }
    },

    formatTime(time) {
      if (!time) return ''
      const date = new Date(time)
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      return `${year}-${month}-${day}`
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
  padding: 120rpx 32rpx 32rpx;
  box-shadow: 0 1px 2px 0 rgba(0, 0, 0, 0.05);
  position: sticky;
  top: 0;
  z-index: 50;
}

.header-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32rpx;
}

.title {
  font-size: 40rpx;
  font-weight: 700;
  color: #1e293b;
}

.add-btn {
  display: flex;
  align-items: center;
  padding: 16rpx 24rpx;
  background-color: #135bec;
  border-radius: 8rpx;
}

.add-text {
  font-size: 26rpx;
  color: #ffffff;
  font-weight: 500;
  margin-left: 8rpx;
}

.search-bar {
  position: relative;
  display: flex;
  align-items: center;

  .search-icon-wrap {
    position: absolute;
    left: 24rpx;
    z-index: 1;
  }

  .search-input {
    flex: 1;
    height: 72rpx;
    background-color: #f1f5f9;
    border-radius: 16rpx;
    padding: 0 24rpx 0 64rpx;
    font-size: 28rpx;
    color: #334155;
  }

  .search-placeholder {
    color: #94a3b8;
  }
}

.list-container {
  flex: 1;
  padding: 24rpx 32rpx;
}

.project-card {
  background-color: #ffffff;
  border-radius: 16rpx;
  padding: 32rpx;
  margin-bottom: 24rpx;
  box-shadow: 0 1px 3px 0 rgba(0, 0, 0, 0.1);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 24rpx;
  padding-bottom: 24rpx;
  border-bottom: 1rpx solid #f8fafc;
}

.title-wrap {
  flex: 1;
  margin-right: 16rpx;

  .project-name {
    display: block;
    font-size: 32rpx;
    font-weight: 600;
    color: #1e293b;
    margin-bottom: 8rpx;
  }

  .project-code {
    font-size: 24rpx;
    color: #64748b;
  }
}

.status-badge {
  padding: 8rpx 16rpx;
  border-radius: 8rpx;
  flex-shrink: 0;

  .status-text {
    font-size: 22rpx;
    font-weight: 500;
  }

  &.status-progress {
    background-color: #dbeafe;
    .status-text {
      color: #1d4ed8;
    }
  }

  &.status-finished {
    background-color: #f1f5f9;
    .status-text {
      color: #475569;
    }
  }
}

.card-body {
  margin-bottom: 24rpx;
}

.info-row {
  display: flex;
  justify-content: space-between;
}

.info-item {
  flex: 1;

  .info-label {
    display: block;
    font-size: 24rpx;
    color: #94a3b8;
    margin-bottom: 8rpx;
  }

  .info-value {
    display: block;
    font-size: 28rpx;
    color: #334155;
    font-weight: 500;
  }
}

.card-footer {
  display: flex;
  justify-content: flex-end;
  padding-top: 24rpx;
  border-top: 1rpx solid #f8fafc;
}

.action-btn {
  display: flex;
  align-items: center;
  padding: 12rpx 24rpx;
  border-radius: 8rpx;
  margin-left: 16rpx;

  &:first-child {
    margin-left: 0;
  }

  .btn-text {
    font-size: 24rpx;
    font-weight: 500;
    margin-left: 6rpx;
  }

  &.btn-delete {
    background-color: #fef2f2;
    .btn-text {
      color: #f43f5e;
    }
  }

  &.btn-edit {
    background-color: #eff6ff;
    .btn-text {
      color: #135bec;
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
