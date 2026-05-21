<template>
  <view class="page-container">
    <view class="header-box">
      <view class="status-bar"></view>
      <view class="header-content">
        <view class="nav-arrow" hover-class="nav-arrow-hover" @click="handleBack">
          <text class="arrow-text">‹</text>
        </view>
        <text class="header-title">{{ isEdit ? '编辑项目' : '新增项目' }}</text>
        <view class="nav-placeholder"></view>
      </view>
      <view class="header-wave">
        <view class="wave-fill"></view>
      </view>
    </view>

    <scroll-view class="main-content" scroll-y>
      <view class="content-area">
        <view class="form-card">
          <view class="form-block">
            <view class="block-header">
              <view class="block-indicator"></view>
              <text class="block-title">基本信息</text>
            </view>

            <view class="form-section">
              <text class="section-label">项目名称</text>
              <view class="input-box">
                <input
                  class="custom-input"
                  v-model="formData.name"
                  :disabled="isFinishedProject"
                  placeholder="请输入项目名称"
                  placeholder-class="input-placeholder"
                />
              </view>
            </view>

            <view class="form-section">
              <text class="section-label">项目编号</text>
              <view class="input-box">
                <input
                  class="custom-input"
                  v-model="formData.code"
                  :disabled="isFinishedProject"
                  placeholder="请输入项目编号"
                  placeholder-class="input-placeholder"
                />
              </view>
            </view>
          </view>

          <view class="form-block">
            <view class="block-header">
              <view class="block-indicator"></view>
              <text class="block-title">负责人信息</text>
            </view>

            <view class="form-grid">
              <view class="form-section grid-item">
                <text class="section-label">项目负责人</text>
                <view class="input-box" @click="openManagerModal">
                  <view class="picker-content">
                    <text :class="['picker-text', !formData.managerName ? 'input-placeholder' : '']">
                      {{ formData.managerName || '请选择负责人' }}
                    </text>
                    <text class="arrow-icon-text">›</text>
                  </view>
                </view>
              </view>

              <view class="form-section grid-item">
                <text class="section-label">联系电话</text>
                <view class="input-box">
                  <input
                    class="custom-input"
                    v-model="formData.managerPhone"
                    placeholder="请输入电话号码"
                    type="number"
                    maxlength="11"
                    placeholder-class="input-placeholder"
                  />
                </view>
              </view>
            </view>
          </view>

          <view class="form-block">
            <view class="block-header">
              <view class="block-indicator"></view>
              <text class="block-title">时间安排</text>
            </view>

            <view class="form-grid">
              <view class="form-section grid-item">
                <text class="section-label">开始时间</text>
                <view class="input-box">
                  <picker mode="date" :value="formData.startTime" @change="onStartTimeChange" :disabled="isFinishedProject">
                    <view class="picker-content">
                      <text :class="['picker-text', !formData.startTime ? 'input-placeholder' : '']">
                        {{ formData.startTime || '请选择日期' }}
                      </text>
                      <uni-icons type="right" size="16" color="#94a3b8"></uni-icons>
                    </view>
                  </picker>
                </view>
              </view>

              <view class="form-section grid-item">
                <text class="section-label">结束时间</text>
                <view class="input-box">
                  <picker mode="date" :value="formData.endTime" @change="onEndTimeChange" :disabled="isFinishedProject">
                    <view class="picker-content">
                      <text :class="['picker-text', !formData.endTime ? 'input-placeholder' : '']">
                        {{ formData.endTime || '请选择日期' }}
                      </text>
                      <uni-icons type="right" size="16" color="#94a3b8"></uni-icons>
                    </view>
                  </picker>
                </view>
              </view>
            </view>
          </view>

          <view class="form-block">
            <view class="block-header">
              <view class="block-indicator"></view>
              <text class="block-title">备注信息</text>
            </view>

            <view v-if="isFinishedProject" class="finished-tip">
              <text>项目已结束，仅允许修改负责人 / 联系电话 / 备注</text>
            </view>

            <view class="form-section">
              <text class="section-label">备注</text>
              <view class="input-box textarea-box">
                <textarea
                  class="remark-textarea"
                  v-model="formData.remark"
                  maxlength="500"
                  auto-height
                  placeholder="请输入备注"
                  placeholder-class="input-placeholder"
                />
              </view>
            </view>
          </view>
        </view>

<!--        <view class="footer-area">
          <view class="cancel-btn" @click="handleBack">放弃编辑并返回</view>
        </view> -->
        <view class="bottom-spacer"></view>
      </view>
    </scroll-view>

    <view class="bottom-bar">
      <view class="bottom-action secondary" @click="handleBack">取消</view>
      <button class="bottom-action primary" @click="handleSave" :loading="saving">保存</button>
    </view>

    <view class="modal-mask" v-if="showManagerModal" @click="closeManagerModal"></view>
    <view class="modal-body manager-picker-modal" v-if="showManagerModal">
      <view class="modal-header">
        <text class="modal-title">选择负责人</text>
        <view class="modal-close" @click="closeManagerModal">
          <text class="close-icon-text">✕</text>
        </view>
      </view>
      <view class="search-box">
        <text class="search-icon-text">🔍</text>
        <input class="modal-search-input" v-model="managerSearchKeyword" placeholder="输入名称搜索" />
      </view>
      <scroll-view scroll-y class="modal-scroll">
        <view
          class="manager-option"
          v-for="user in filteredManagers"
          :key="user.id"
          @click="selectManager(user)"
        >
          <view class="option-info">
            <text class="option-name">{{ user.nickname }}</text>
            <text class="option-desc" v-if="user.mobile">{{ user.mobile }}</text>
          </view>
          <text class="option-arrow">›</text>
        </view>
        <view v-if="filteredManagers.length === 0" class="no-result">无匹配结果</view>
      </scroll-view>
    </view>
  </view>
</template>

<script>
import { getProject, createProject, updateProject } from '@/api/wms/project.js'
import { getSimpleUserList } from '@/api/system/user.js'

export default {
  data() {
    return {
      projectId: null,
      isEdit: false,
      saving: false,
      formData: {
        id: null,
        name: '',
        code: '',
        managerName: '',
        managerId: null,
        managerPhone: '',
        projectStatus: 0,
        startTime: '',
        endTime: '',
        remark: ''
      },
      originalFormData: null,
      userList: [],
      userIndex: -1,
      showManagerModal: false,
      managerSearchKeyword: ''
    }
  },
  computed: {
    isFinishedProject() {
      return this.isEdit && Number(this.formData.projectStatus) === 1
    },
    filteredManagers() {
      if (!this.managerSearchKeyword) return this.userList
      const keyword = this.managerSearchKeyword.toLowerCase()
      return this.userList.filter(u =>
        u.nickname.toLowerCase().includes(keyword)
      )
    }
  },
  onLoad(options) {
    this.originalFormData = null
    if (options.id) {
      this.projectId = parseInt(options.id)
      this.isEdit = true
      this.loadProjectDetail()
    }
    this.loadUserList()
  },
  methods: {
    async loadUserList() {
      try {
        const res = await getSimpleUserList()
        this.userList = res.data || res || []
      } catch (error) {
        console.error('加载用户列表失败:', error)
      }
    },

    async loadProjectDetail() {
      try {
        uni.showLoading({ title: '加载中...' })
        const res = await getProject(this.projectId)
        const data = res.data || res

        this.formData = {
          id: data.id,
          name: data.name || '',
          code: data.code || '',
          managerName: data.managerName || '',
          managerId: data.managerId || null,
          managerPhone: data.managerPhone || '',
          projectStatus: data.projectStatus || 0,
          startTime: data.startTime ? this.formatDateToString(data.startTime) : '',
          endTime: data.endTime ? this.formatDateToString(data.endTime) : '',
          remark: data.remark || ''
        }
        this.originalFormData = {
          id: data.id,
          name: data.name || '',
          code: data.code || '',
          managerName: data.managerName || '',
          managerId: data.managerId || null,
          managerPhone: data.managerPhone || '',
          projectStatus: data.projectStatus || 0,
          startTime: data.startTime || null,
          endTime: data.endTime || null,
          remark: data.remark || ''
        }

        if (Number(this.formData.projectStatus) === 1) {
          uni.showToast({
            title: '项目已结束，仅允许修改负责人/联系电话/备注',
            icon: 'none'
          })
        }

        if (this.userList.length > 0 && this.formData.managerName) {
          const idx = this.userList.findIndex((u) => u.nickname === this.formData.managerName)
          if (idx !== -1) {
            this.userIndex = idx
          }
        }
      } catch (error) {
        console.error('加载项目详情失败:', error)
      } finally {
        uni.hideLoading()
      }
    },

    openManagerModal() {
      if (this.isFinishedProject) return
      this.managerSearchKeyword = ''
      this.showManagerModal = true
    },

    closeManagerModal() {
      this.showManagerModal = false
    },

    selectManager(user) {
      this.formData.managerName = user.nickname
      this.formData.managerId = user.id
      if (user.mobile && !this.formData.managerPhone) {
        this.formData.managerPhone = user.mobile
      }
      this.closeManagerModal()
    },

    formatDateToString(timestamp) {
      if (!timestamp) return ''
      const date = new Date(timestamp)
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      return `${year}-${month}-${day}`
    },

    onStartTimeChange(e) {
      this.formData.startTime = e.detail.value
    },

    onEndTimeChange(e) {
      this.formData.endTime = e.detail.value
    },

    validateForm() {
      if (!this.formData.name) {
        uni.showToast({ title: '请输入项目名称', icon: 'none' })
        return false
      }
      if (!this.formData.code) {
        uni.showToast({ title: '请输入项目编号', icon: 'none' })
        return false
      }
      if (!this.formData.managerName) {
        uni.showToast({ title: '请选择负责人', icon: 'none' })
        return false
      }
      if (!this.formData.managerPhone) {
        uni.showToast({ title: '请输入联系电话', icon: 'none' })
        return false
      }
      const phoneReg = /^1[3-9]\d{9}$/
      if (!phoneReg.test(this.formData.managerPhone)) {
        uni.showToast({ title: '请输入正确的手机号', icon: 'none' })
        return false
      }
      return true
    },

    async handleSave() {
      if (!this.validateForm()) return
      if (this.saving) return

      this.saving = true

      try {
        const submitData = { ...this.formData }

        if (this.isFinishedProject && this.originalFormData) {
          submitData.name = this.originalFormData.name
          submitData.code = this.originalFormData.code
          submitData.projectStatus = this.originalFormData.projectStatus
          submitData.startTime = this.originalFormData.startTime
          submitData.endTime = this.originalFormData.endTime
          if (!submitData.managerId) {
            submitData.managerId = this.originalFormData.managerId
          }
        } else {
          if (submitData.startTime) {
            submitData.startTime = new Date(submitData.startTime + ' 00:00:00').getTime()
          } else {
            submitData.startTime = null
          }

          if (submitData.endTime) {
            submitData.endTime = new Date(submitData.endTime + ' 23:59:59').getTime()
          } else {
            submitData.endTime = null
          }
        }

        if (!this.isEdit) {
          delete submitData.id
        }

        if (this.isEdit) {
          await updateProject(submitData)
          uni.showToast({ title: '更新成功', icon: 'success' })
        } else {
          await createProject(submitData)
          uni.showToast({ title: '创建成功', icon: 'success' })
        }

        setTimeout(() => {
          uni.navigateBack({ delta: 1 })
        }, 1500)
      } catch (error) {
        console.error('保存失败:', error)
      } finally {
        this.saving = false
      }
    },

    handleBack() {
      const pages = getCurrentPages()
      if (pages.length > 1) {
        uni.navigateBack({ delta: 1 })
      } else {
        uni.reLaunch({ url: '/pages/index' })
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.page-container {
  min-height: 100vh;
  background: #f1f5f9;
  display: flex;
  flex-direction: column;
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
  padding: 20rpx 28rpx 16rpx;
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
  background: #f1f5f9;
  border-radius: 50% 50% 0 0;
}

.main-content {
  flex: 1;
  height: 0;
}

.content-area {
  padding: 24rpx 28rpx 64rpx;
}

.form-card {
  background: #ffffff;
  border-radius: 24rpx;
  padding: 28rpx;
  box-shadow: 0 12rpx 30rpx rgba(15, 23, 42, 0.06);
}

.form-block {
  margin-bottom: 32rpx;
}

.form-block:last-child {
  margin-bottom: 0;
}

.block-header {
  display: flex;
  align-items: center;
  gap: 14rpx;
  margin-bottom: 24rpx;
}

.block-indicator {
  width: 6rpx;
  height: 30rpx;
  border-radius: 3rpx;
  background: linear-gradient(180deg, #0ea5e9, #2563eb);
}

.block-title {
  font-size: 28rpx;
  font-weight: 700;
  color: #1e293b;
}

.form-section {
  margin-bottom: 24rpx;
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.form-section:last-child {
  margin-bottom: 0;
}

.section-label {
  font-size: 26rpx;
  font-weight: 600;
  color: #475569;
  margin-left: 8rpx;
}

.form-grid {
  display: flex;
  gap: 20rpx;
  align-items: flex-start;
}

.grid-item {
  flex: 1;
  width: 0;
}

.input-box {
  width: 100%;
}

.textarea-box {
  min-height: 160rpx;
}

.custom-input,
.picker-content {
  width: 100%;
  min-height: 88rpx;
  background: #f8fafc;
  border: 1rpx solid #e2e8f0;
  border-radius: 18rpx;
  padding: 0 24rpx;
  font-size: 28rpx;
  color: #0f172a;
  box-sizing: border-box;
  display: flex;
  align-items: center;
}

.remark-textarea {
  width: 100%;
  min-height: 160rpx;
  background: #f8fafc;
  border: 1rpx solid #e2e8f0;
  border-radius: 18rpx;
  padding: 20rpx 24rpx;
  font-size: 28rpx;
  color: #0f172a;
  box-sizing: border-box;
  line-height: 1.6;
}

.picker-content {
  justify-content: space-between;
}

.finished-tip {
  margin-bottom: 20rpx;
  padding: 20rpx 24rpx;
  background: #eff6ff;
  border: 1rpx solid #bfdbfe;
  border-radius: 16rpx;
  font-size: 24rpx;
  color: #2563eb;
  line-height: 1.6;
}

input[disabled],
textarea[disabled] {
  color: #94a3b8;
}

.picker-text {
  flex: 1;
  font-size: 28rpx;
  color: #0f172a;
}

.input-placeholder {
  color: #94a3b8;
}

.footer-area {
  padding: 28rpx 0 0;
}

.bottom-spacer {
  height: 160rpx;
}

.cancel-btn {
  width: 100%;
  height: 88rpx;
  line-height: 88rpx;
  text-align: center;
  font-size: 28rpx;
  font-weight: 600;
  color: #ef4444;
  background: #ffffff;
  border: 1rpx solid #fecaca;
  border-radius: 44rpx;
  box-shadow: 0 10rpx 24rpx rgba(15, 23, 42, 0.05);
}

.bottom-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  gap: 20rpx;
  padding: 16rpx 28rpx;
  padding-bottom: calc(16rpx + env(safe-area-inset-bottom));
  background: #ffffff;
  border-top: 1rpx solid #e2e8f0;
  z-index: 100;
}

.bottom-action {
  flex: 1;
  height: 88rpx;
  line-height: 88rpx;
  text-align: center;
  border-radius: 44rpx;
  font-size: 30rpx;
  font-weight: 700;
}

.bottom-action.secondary {
  background: #f1f5f9;
  color: #64748b;
}

.bottom-action.primary {
  margin: 0;
  background: linear-gradient(135deg, #0ea5e9, #2563eb);
  color: #ffffff;
}

.bottom-action.primary::after {
  border: none;
}

@media (max-width: 640px) {
  .form-grid {
    flex-direction: column;
    gap: 0;
  }

  .grid-item {
    width: 100%;
  }
}

.modal-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  z-index: 1000;
}

.modal-body {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  max-height: 80vh;
  background-color: #ffffff;
  border-radius: 32rpx 32rpx 0 0;
  z-index: 1001;
  display: flex;
  flex-direction: column;
}

.manager-picker-modal {
  padding-bottom: env(safe-area-inset-bottom);
}

.modal-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 32rpx;
  border-bottom: 2rpx solid #f1f5f9;
}

.modal-title {
  font-size: 32rpx;
  font-weight: 700;
  color: #1e293b;
}

.modal-close {
  padding: 8rpx;
}

.close-icon-text {
  font-size: 36rpx;
  color: #94a3b8;
  font-weight: 400;
}

.search-box {
  display: flex;
  align-items: center;
  padding: 24rpx 32rpx;
  gap: 16rpx;
}

.search-icon-text {
  font-size: 32rpx;
  flex-shrink: 0;
}

.modal-search-input {
  flex: 1;
  height: 72rpx;
  background-color: #f8fafc;
  border: 2rpx solid #e2e8f0;
  border-radius: 16rpx;
  padding: 0 24rpx;
  font-size: 28rpx;
  color: #1e293b;
  box-sizing: border-box;
}

.modal-scroll {
  flex: 1;
  max-height: 60vh;
}

.manager-option {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 28rpx 32rpx;
  border-bottom: 2rpx solid #f1f5f9;
}

.manager-option:active {
  background-color: #f8fafc;
}

.option-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.option-name {
  font-size: 28rpx;
  color: #1e293b;
  font-weight: 500;
}

.option-desc {
  font-size: 24rpx;
  color: #94a3b8;
}

.option-arrow {
  font-size: 40rpx;
  color: #94a3b8;
  line-height: 1;
}

.no-result {
  padding: 60rpx 32rpx;
  text-align: center;
  color: #94a3b8;
  font-size: 28rpx;
}

.arrow-icon-text {
  font-size: 40rpx;
  color: #94a3b8;
  line-height: 1;
}
</style>
