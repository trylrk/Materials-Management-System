<template>
  <view class="page-container">
    <view class="nav-header">
      <view class="status-bar"></view>
      <view class="nav-bar">
        <view class="nav-arrow" hover-class="nav-arrow-hover" @click="goBack">
          <text class="arrow-text">‹</text>
        </view>
        <text class="nav-title">工具借用申请</text>
        <view class="nav-placeholder"></view>
      </view>
      <view class="header-wave">
        <view class="wave-fill"></view>
      </view>
    </view>

    <scroll-view class="scroll-body" scroll-y>
      <view class="content-area">
        <view class="form-card">
          <view class="form-section">
            <view class="section-header">
              <view class="section-indicator indicator-sky"></view>
              <text class="section-title">基本信息</text>
            </view>

            <view class="form-item">
              <text class="form-label">选择工具</text>
              <picker :value="toolIndex" :range="toolOptions" range-key="label" @change="onToolChange">
                <view class="picker-value">
                  <text class="picker-text">{{ selectedToolLabel || '请选择工具' }}</text>
                  <svg class="icon-xs" fill="none" stroke="#94a3b8" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                    <path d="M9 5l7 7-7 7" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
                  </svg>
                </view>
              </picker>
            </view>

            <view class="form-item">
              <text class="form-label">选择项目</text>
              <view class="picker-value" @click="openProjectPicker">
                <text class="picker-text">{{ selectedProjectName || '请选择所属项目' }}</text>
                <svg class="icon-xs" fill="none" stroke="#94a3b8" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                  <path d="M9 5l7 7-7 7" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
                </svg>
              </view>
            </view>
          </view>

          <view class="form-section">
            <view class="section-header">
              <view class="section-indicator indicator-emerald"></view>
              <text class="section-title">借用详情</text>
            </view>

            <view class="grid-row">
              <view class="grid-item">
                <text class="form-label">现有数量</text>
                <view class="readonly-box">
                  <text class="readonly-text">{{ selectedToolStock }}</text>
                </view>
              </view>
              <view class="grid-item">
                <text class="form-label">借用数量</text>
                <view class="input-box">
                  <input class="form-input" type="number" v-model="borrowNum" placeholder="输入数量" placeholder-class="input-placeholder" />
                </view>
              </view>
            </view>

            <view class="form-item">
              <text class="form-label">借用日期</text>
              <picker mode="date" :value="borrowDate" @change="onBorrowDateChange">
                <view class="picker-value">
                  <text class="picker-text">{{ borrowDate || '请选择日期' }}</text>
                  <svg class="icon-xs" fill="none" stroke="#94a3b8" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                    <path d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
                  </svg>
                </view>
              </picker>
            </view>

            <view class="form-item">
              <text class="form-label">备注说明</text>
              <view class="input-box">
                <input class="form-input" v-model="remark" placeholder="选填：描述借用说明" placeholder-class="input-placeholder" />
              </view>
            </view>
          </view>
        </view>

        <view class="tips-card">
          <view class="tips-icon-box">
            <text class="tips-icon-text">ℹ️</text>
          </view>
          <text class="tips-text">请核对借用信息，提交后将进入借用流程。</text>
        </view>

        <view class="bottom-spacer"></view>
      </view>
    </scroll-view>

    <view class="footer-bar">
      <view class="submit-btn" hover-class="submit-btn-hover" @click="handleSubmit" v-if="hasPerm(PERM.WMS_TOOL_LOAN_CREATE)">
        <svg class="icon-sm" fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
          <path d="M5 13l4 4L19 7" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
        </svg>
        <text class="submit-text">确定申请</text>
      </view>
    </view>

    <view class="modal-mask" v-if="showProjectPicker" @click="showProjectPicker = false"></view>
    <view class="modal-body product-picker-modal" v-if="showProjectPicker">
      <view class="modal-header">
        <text class="modal-title">选择项目</text>
        <view class="modal-close" @click="showProjectPicker = false">
          <svg class="icon-sm" fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
            <path d="M6 18L18 6M6 6l12 12" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
          </svg>
        </view>
      </view>
      <view class="search-box">
        <input class="modal-search-input" v-model="projectSearchKeyword" placeholder="输入项目名称搜索" />
      </view>
      <scroll-view scroll-y class="modal-scroll">
        <view
          class="product-option"
          v-for="project in filteredProjects"
          :key="project.id"
          @click="selectProject(project)"
        >
          <view class="option-info">
            <text class="option-name">{{ project.name }}</text>
            <text class="option-desc" v-if="project.code">{{ project.code }}</text>
          </view>
          <svg class="icon-arrow" fill="none" stroke="#cbd5e1" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
            <path d="M9 5l7 7-7 7" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
          </svg>
        </view>
        <view v-if="filteredProjects.length === 0" class="no-result">未找到相关项目</view>
      </scroll-view>
      <view class="modal-footer">
        <view class="modal-btn" @click="showProjectPicker = false">取消</view>
      </view>
    </view>
  </view>
</template>

<script>
import { getToolsSimpleList } from '@/api/wms/tools.js'
import { createToolBorrow } from '@/api/wms/toolBorrow.js'
import { getProjectSimpleList } from '@/api/wms/project.js'
import { hasPerm, hasAnyPerm } from '@/utils/permission'
import PERM from '@/utils/perm'

export default {
  data() {
    return {
      hasPerm: hasPerm,
      hasAnyPerm: hasAnyPerm,
      PERM: PERM,
      toolOptions: [],
      toolIndex: 0,
      selectedToolId: null,
      selectedToolLabel: '',
      selectedToolName: '',
      selectedToolStock: 0,
      projectOptions: [],
      projectIndex: 0,
      selectedProjectId: null,
      selectedProjectName: '',
      showProjectPicker: false,
      projectSearchKeyword: '',
      borrowNum: '1',
      borrowDate: '',
      remark: ''
    }
  },
  computed: {
    filteredProjects() {
      if (!this.projectSearchKeyword) return this.projectOptions
      const kw = this.projectSearchKeyword.toLowerCase()
      return this.projectOptions.filter(p =>
        (p.name && p.name.toLowerCase().includes(kw)) ||
        (p.code && p.code.toLowerCase().includes(kw))
      )
    }
  },
  async onLoad(options) {
    this.borrowDate = this.getCurrentDate()
    await this.loadOptions()
    if (options && options.toolId) {
      const idx = this.toolOptions.findIndex(t => String(t.id) === String(options.toolId))
      if (idx >= 0) {
        this.toolIndex = idx
        const tool = this.toolOptions[idx]
        this.selectedToolId = tool.id
        this.selectedToolName = tool.toolName
        this.selectedToolLabel = tool.label
        this.selectedToolStock = Number(tool.stockNum || 0)
      }
    }
  },
  methods: {
    goBack() {
      uni.navigateBack()
    },
    getCurrentDate() {
      const now = new Date()
      const year = now.getFullYear()
      const month = String(now.getMonth() + 1).padStart(2, '0')
      const day = String(now.getDate()).padStart(2, '0')
      return `${year}-${month}-${day}`
    },
    getToolLabel(item) {
      const specs = [item.spec1, item.spec2, item.spec3].filter(Boolean).join('*')
      return specs ? `${item.toolName} (${specs})` : item.toolName
    },
    async loadOptions() {
      try {
        const [toolRes, projectRes] = await Promise.all([
          getToolsSimpleList(),
          getProjectSimpleList()
        ])
        const tools = toolRes.data || toolRes || []
        const projects = projectRes.data || projectRes || []
        const enabledTools = tools.filter(t => Number(t.status) !== 0)
        this.toolOptions = enabledTools.map(item => ({
          id: item.id,
          toolName: item.toolName,
          stockNum: Number(item.stockNum || 0),
          status: item.status,
          label: this.getToolLabel(item)
        }))
        this.projectOptions = projects
        if (this.toolOptions.length > 0) {
          const first = this.toolOptions[0]
          this.toolIndex = 0
          this.selectedToolId = first.id
          this.selectedToolName = first.toolName
          this.selectedToolLabel = first.label
          this.selectedToolStock = Number(first.stockNum || 0)
        }
        this.projectIndex = 0
        this.selectedProjectId = null
        this.selectedProjectName = ''
      } catch (error) {
        console.error('加载下拉数据失败:', error)
        uni.showToast({ title: '加载数据失败', icon: 'none' })
      }
    },
    onToolChange(e) {
      const index = Number(e.detail.value)
      const tool = this.toolOptions[index]
      if (!tool) return
      this.toolIndex = index
      this.selectedToolId = tool.id
      this.selectedToolName = tool.toolName
      this.selectedToolLabel = tool.label
      this.selectedToolStock = Number(tool.stockNum || 0)
    },
    openProjectPicker() {
      this.projectSearchKeyword = ''
      this.showProjectPicker = true
    },
    selectProject(project) {
      this.selectedProjectId = project.id
      this.selectedProjectName = project.name || ''
      const idx = this.projectOptions.findIndex(p => p.id === project.id)
      this.projectIndex = idx >= 0 ? idx : 0
      this.showProjectPicker = false
    },
    onBorrowDateChange(e) {
      this.borrowDate = e.detail.value
    },
    async handleSubmit() {
      const hasCreatePerm = hasAnyPerm([
        PERM.WMS_TOOL_LOAN_CREATE,
        'wms:toolLoan:create',
        'wms:tool-borrow:create',
        'wms:toolBorrow:create'
      ])
      if (!hasCreatePerm) {
        uni.showToast({ title: '无借用权限，请联系管理员分配', icon: 'none' })
        return
      }
      if (!this.selectedToolId) {
        uni.showToast({ title: '请选择工具', icon: 'none' })
        return
      }
      if (!this.selectedProjectId) {
        uni.showToast({ title: '请选择所属项目', icon: 'none' })
        return
      }
      const num = Number(this.borrowNum)
      if (!num || num <= 0) {
        uni.showToast({ title: '请输入有效借用数量', icon: 'none' })
        return
      }
      if (num > Number(this.selectedToolStock || 0)) {
        uni.showToast({ title: `借用数量不能超过库存(${this.selectedToolStock})`, icon: 'none' })
        return
      }
      try {
        await createToolBorrow({
          toolId: this.selectedToolId,
          toolName: this.selectedToolName,
          borrowNum: num,
          projectId: this.selectedProjectId || undefined,
          returned: 0,
          remark: this.remark || undefined
        })
        uni.showToast({ title: '借用成功', icon: 'success' })
        setTimeout(() => uni.navigateBack(), 900)
      } catch (error) {
        console.error('借用失败:', error)
      }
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

.icon-xs { width: 28rpx; height: 28rpx; }
.icon-sm { width: 36rpx; height: 36rpx; }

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
  font-size: 34rpx;
  font-weight: 700;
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
}

.content-area {
  padding: 24rpx 28rpx 0;
}

.form-card {
  background: #ffffff;
  border-radius: 24rpx;
  padding: 28rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.05);
}

.form-section {
  margin-bottom: 32rpx;
}

.form-section:last-child {
  margin-bottom: 0;
}

.section-header {
  display: flex;
  align-items: center;
  gap: 14rpx;
  margin-bottom: 24rpx;
}

.section-indicator {
  width: 6rpx;
  height: 32rpx;
  border-radius: 3rpx;
}

.indicator-sky { background: linear-gradient(180deg, #0ea5e9, #38bdf8); }
.indicator-emerald { background: linear-gradient(180deg, #059669, #34d399); }
.indicator-amber { background: linear-gradient(180deg, #ea580c, #fb923c); }
.indicator-violet { background: linear-gradient(180deg, #7c3aed, #a78bfa); }

.section-title {
  font-size: 28rpx;
  font-weight: 700;
  color: #1e293b;
}

.form-item {
  margin-bottom: 24rpx;
}

.form-item:last-child {
  margin-bottom: 0;
}

.form-label {
  font-size: 26rpx;
  color: #64748b;
  font-weight: 600;
  display: block;
  margin-bottom: 12rpx;
}

.picker-value {
  height: 80rpx;
  background-color: #f8fafc;
  border: 1rpx solid #e2e8f0;
  border-radius: 16rpx;
  padding: 0 24rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.picker-text {
  font-size: 28rpx;
  color: #1e293b;
}

.grid-row {
  display: flex;
  gap: 20rpx;
  margin-bottom: 24rpx;
}

.grid-item {
  flex: 1;
}

.readonly-box {
  height: 80rpx;
  background-color: #f1f5f9;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  padding: 0 24rpx;
}

.readonly-text {
  font-size: 30rpx;
  font-weight: 700;
  color: #0f172a;
}

.input-box {
  height: 80rpx;
  background-color: #f8fafc;
  border: 1rpx solid #e2e8f0;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  padding: 0 24rpx;
}

.form-input {
  flex: 1;
  font-size: 28rpx;
  color: #1e293b;
}

.input-placeholder {
  color: #94a3b8;
  font-size: 28rpx;
}

.tips-card {
  margin-top: 24rpx;
  background: #eff6ff;
  border: 1rpx solid #bfdbfe;
  border-radius: 20rpx;
  padding: 24rpx;
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.tips-icon-box {
  width: 48rpx;
  height: 48rpx;
  background-color: #ffffff;
  border-radius: 12rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.tips-icon-text {
  font-size: 28rpx;
}

.tips-text {
  flex: 1;
  font-size: 24rpx;
  color: #2563eb;
  line-height: 1.6;
}

.bottom-spacer {
  height: 160rpx;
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

.submit-btn {
  height: 88rpx;
  background: linear-gradient(135deg, #0ea5e9, #2563eb);
  border-radius: 44rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  color: #ffffff;
}

.submit-btn-hover {
  opacity: 0.85;
  transform: scale(0.98);
}

.submit-text {
  font-size: 30rpx;
  font-weight: 700;
  color: #ffffff;
}

.modal-mask {
  position: fixed;
  inset: 0;
  background-color: rgba(0, 0, 0, 0.5);
  z-index: 100;
}

.modal-body {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: #ffffff;
  border-radius: 48rpx 48rpx 0 0;
  max-height: 85vh;
  z-index: 101;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.product-picker-modal {
  display: flex;
  flex-direction: column;
  padding-bottom: var(--safe-area-inset-bottom);
  overflow: hidden;
}

.search-box {
  display: flex;
  align-items: center;
  height: 88rpx;
  background-color: #f1f5f9;
  border-radius: 20rpx;
  padding: 0 24rpx;
  margin: 24rpx 32rpx;
  gap: 16rpx;
}

.modal-search-input {
  flex: 1;
  font-size: 28rpx;
  color: #1e293b;
}

.modal-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 28rpx 32rpx;
  border-bottom: 1rpx solid #f1f5f9;
}

.modal-title {
  font-size: 32rpx;
  font-weight: 700;
  color: #1e293b;
}

.modal-close {
  width: 64rpx;
  height: 64rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #64748b;
}

.modal-scroll {
  flex: 1;
  height: 0;
  min-height: 0;
  padding: 0 32rpx;
}

.product-option {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 28rpx 0;
  border-bottom: 1rpx solid #f1f5f9;
}

.option-info {
  flex: 1;
  min-width: 0;
}

.option-name {
  font-size: 28rpx;
  font-weight: 600;
  color: #0f172a;
  margin-bottom: 6rpx;
}

.option-desc {
  font-size: 24rpx;
  color: #94a3b8;
}

.option-side {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.option-unit {
  font-size: 24rpx;
  color: #64748b;
}

.icon-arrow {
  width: 32rpx;
  height: 32rpx;
}

.no-result {
  padding: 80rpx 0;
  text-align: center;
  font-size: 28rpx;
  color: #94a3b8;
}

.modal-footer {
  padding: 20rpx 32rpx;
  border-top: 1rpx solid #f1f5f9;
}

.modal-btn {
  height: 80rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f1f5f9;
  border-radius: 16rpx;
  font-size: 28rpx;
  color: #64748b;
}
</style>
