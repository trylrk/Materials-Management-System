<template>
	<view class="page-container">
		<view class="nav-header">
			<view class="status-bar"></view>
			<view class="nav-bar">
				<view class="nav-arrow" hover-class="nav-arrow-hover" @click="goBack">
					<text class="arrow-text">‹</text>
				</view>
				<text class="nav-title">{{ isDetail ? '提醒详情' : pageTitle }}</text>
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
							<text class="section-title">提醒内容</text>
						</view>

						<view class="form-item">
							<text class="form-label">提醒内容 <text class="required">*</text></text>
							<textarea
								v-model="form.content"
								class="textarea-input"
								:disabled="isDetail"
								placeholder="请输入提醒内容"
								placeholder-class="textarea-placeholder"
								maxlength="500"
								auto-height
							/>
							<text class="word-count">{{ form.content.length }}/500</text>
						</view>
					</view>

					<view class="form-section">
						<view class="section-header">
							<view class="section-indicator indicator-violet"></view>
							<text class="section-title">提醒设置</text>
						</view>

						<view class="form-item">
							<text class="form-label">截止日期 <text class="required">*</text></text>
							<picker mode="date" :value="form.deadlineDate" :start="minDate" :disabled="isDetail" @change="handleDateChange">
								<view class="picker-value">
									<text class="picker-text" :class="{ 'picker-placeholder-text': !form.deadlineDate }">
										{{ form.deadlineDate || '请选择截止日期' }}
									</text>
									<svg class="icon-xs" fill="none" stroke="#94a3b8" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
										<path d="M9 5l7 7-7 7" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
									</svg>
								</view>
							</picker>
						</view>

						<view v-if="shouldShowAdvanceDays()" class="form-item">
							<text class="form-label">提前提醒天数 <text class="required">*</text></text>
							<input
								v-model="form.advanceDays"
								class="input-box"
								:disabled="isDetail"
								type="number"
								placeholder="请输入提前提醒天数"
								@blur="normalizeAdvanceDays"
							/>
						</view>
					</view>

					<view class="form-section">
						<view class="section-header">
							<view class="section-indicator indicator-emerald"></view>
							<text class="section-title">备注信息</text>
						</view>

						<view class="form-item">
							<text class="form-label">备注</text>
							<textarea
								v-model="form.remark"
								class="textarea-input textarea-remark"
								:disabled="isDetail"
								placeholder="请输入备注"
								placeholder-class="textarea-placeholder"
								maxlength="500"
								auto-height
							/>
							<text class="word-count">{{ form.remark.length }}/500</text>
						</view>
					</view>
				</view>

				<view class="tips-card">
					<view class="tips-icon-box">
						<text class="tips-icon-text">ℹ️</text>
					</view>
					<view class="tips-content">
						<text class="tips-title">提醒说明</text>
						<text class="tips-text">{{ getPreviewText() }}</text>
					</view>
				</view>

				<view class="bottom-spacer"></view>
			</view>
		</scroll-view>

		<view class="footer-bar">
			<view class="action-btn-group" v-if="!isDetail">
				<view class="btn-save" hover-class="btn-save-hover" @click="goBack">
					<text class="btn-save-text">取消</text>
				</view>
				<view class="btn-confirm" hover-class="btn-confirm-hover" @click="handleSubmit">
					<text class="btn-confirm-icon">✓</text>
					<text class="btn-confirm-text">{{ saving ? '提交中...' : submitText }}</text>
				</view>
			</view>
			<view class="action-btn-group" v-else>
				<view class="btn-confirm single-btn" hover-class="btn-confirm-hover" @click="goBack">
					<text class="btn-confirm-text">返回</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
import request from '@/utils/request.js'

const DAY_MS = 24 * 60 * 60 * 1000

function toDate(value) {
	if (value === undefined || value === null || value === '') {
		return null
	}
	if (value instanceof Date) {
		return Number.isNaN(value.getTime()) ? null : value
	}
	if (typeof value === 'number') {
		const date = new Date(value < 1000000000000 ? value * 1000 : value)
		return Number.isNaN(date.getTime()) ? null : date
	}
	if (typeof value === 'string') {
		const normalized = value.replace('T', ' ').replace(/\.\d+$/, '').replace(/-/g, '/')
		const date = new Date(normalized)
		return Number.isNaN(date.getTime()) ? null : date
	}
	const date = new Date(value)
	return Number.isNaN(date.getTime()) ? null : date
}

function formatDate(date) {
	const current = toDate(date)
	if (!current) {
		return ''
	}
	return `${current.getFullYear()}-${String(current.getMonth() + 1).padStart(2, '0')}-${String(current.getDate()).padStart(2, '0')}`
}

export default {
	data() {
		return {
			id: undefined,
			isEdit: false,
			isDetail: false,
			saving: false,
			loadingDetail: false,
			form: {
				content: '',
				deadlineDate: '',
				advanceDays: '0',
				remark: ''
			},
			advanceOptions: [0, 1, 3, 7, 15, 30],
			minDate: formatDate(new Date())
		}
	},

	computed: {
		pageTitle() {
			return this.isEdit ? '编辑提醒' : '新增提醒'
		},
		submitText() {
			return this.isEdit ? '保存修改' : '创建提醒'
		},
		previewText() {
			if (!this.form.deadlineDate) {
				return '请选择截止日期后查看提醒时间。'
			}
			const deadlineDate = toDate(this.form.deadlineDate)
			const advanceDays = Number(this.form.advanceDays || 0)
			const remindStartDate = new Date(deadlineDate.getTime() - advanceDays * DAY_MS)
			return `该提醒会在 ${formatDate(remindStartDate)} 开始提醒，截止时间为 ${this.form.deadlineDate}。`
		}
	},

	onLoad(options) {
		const { type, id } = options || {}
		this.form.deadlineDate = this.minDate
		if ((type === 'edit' || type === 'detail') && id) {
			this.isEdit = true
			this.isDetail = type === 'detail'
			this.id = Number(id)
			this.loadDetail()
		}
	},

	methods: {
		getPageTitle() {
			if (this.isDetail) {
				return '提醒详情'
			}
			return this.isEdit ? '编辑提醒' : '新增提醒'
		},

		getSubmitText() {
			return this.isEdit ? '保存修改' : '创建提醒'
		},

		shouldShowAdvanceDays() {
			return Boolean(this.form.deadlineDate) && this.form.deadlineDate !== this.minDate
		},

		getPreviewText() {
			if (!this.form.deadlineDate) {
				return '请选择截止日期后查看提醒说明'
			}
			const deadlineDate = toDate(this.form.deadlineDate)
			const advanceDays = Number(this.form.advanceDays || 0)
			const remindStartDate = new Date(deadlineDate.getTime() - advanceDays * DAY_MS)
			return `从 ${formatDate(remindStartDate)} 开始进行提醒，截止日期为 ${this.form.deadlineDate}`
		},

		handleDateChange(event) {
			const selectedDate = event.detail.value
			if (selectedDate && selectedDate < this.minDate) {
				uni.showToast({
					title: '截止日期不能早于今天',
					icon: 'none'
				})
				this.form.deadlineDate = this.minDate
			} else {
				this.form.deadlineDate = selectedDate
			}
			if (this.form.deadlineDate === this.minDate) {
				this.form.advanceDays = '0'
			}
		},

		selectAdvanceDays(value) {
			this.form.advanceDays = String(value)
		},

		normalizeAdvanceDays() {
			const parsedValue = Number(this.form.advanceDays)
			if (Number.isNaN(parsedValue) || parsedValue < 0) {
				this.form.advanceDays = '0'
				return
			}
			this.form.advanceDays = String(Math.floor(parsedValue))
		},

		// 编辑场景下先拉详情，避免前端字段和后端字段不一致。
		async loadDetail() {
			this.loadingDetail = true
			try {
				const response = await request({
					url: '/wms/reminder/get',
					method: 'get',
					params: {
						id: this.id
					}
				})
				const data = response.data || response || {}
				this.form = {
					content: data.content || '',
					deadlineDate: formatDate(data.deadlineTime),
					advanceDays: String(Number(data.advanceDays || 0)),
					remark: data.remark || ''
				}
			} catch (error) {
				console.error('获取提醒详情失败', error)
				uni.showToast({
					title: '获取提醒详情失败',
					icon: 'none'
				})
			} finally {
				this.loadingDetail = false
			}
		},

		validateForm() {
			if (!this.form.content.trim()) {
				uni.showToast({
					title: '请输入提醒内容',
					icon: 'none'
				})
				return false
			}
			if (!this.form.deadlineDate) {
				uni.showToast({
					title: '请选择截止日期',
					icon: 'none'
				})
				return false
			}
			this.normalizeAdvanceDays()
			const advanceDays = Number(this.form.advanceDays || 0)
			if (!Number.isInteger(advanceDays) || advanceDays < 0) {
				uni.showToast({
					title: '提醒天数必须是大于等于 0 的整数',
					icon: 'none'
				})
				return false
			}
			const deadlineDate = toDate(this.form.deadlineDate)
			const remindStartDate = new Date(deadlineDate.getTime() - advanceDays * DAY_MS)
			const today = toDate(this.minDate)
			if (remindStartDate.getTime() < today.getTime()) {
				uni.showToast({
					title: '截止日期减去提醒天数不能早于今天',
					icon: 'none'
				})
				return false
			}
			return true
		},

		async handleSubmit() {
			if (this.isDetail) {
				return
			}
			if (!this.validateForm()) {
				return
			}

			this.saving = true
			try {
				// 页面上只维护日期，提交时统一转换成后端需要的 datetime 字符串。
				const payload = {
					content: this.form.content.trim(),
					deadlineTime: `${this.form.deadlineDate} 00:00:00`,
					advanceDays: Number(this.form.advanceDays || 0),
					remark: this.form.remark.trim()
				}

				if (this.isEdit) {
					payload.id = this.id
				}

				await request({
					url: this.isEdit ? '/wms/reminder/update' : '/wms/reminder/create',
					method: this.isEdit ? 'put' : 'post',
					data: payload
				})

				uni.showToast({
					title: this.isEdit ? '修改成功' : '新增成功',
					icon: 'success'
				})

				setTimeout(() => {
					if (this.isEdit) {
						uni.navigateBack()
						return
					}
					this.redirectToListPage()
				}, 500)
			} catch (error) {
				console.error('保存提醒失败', error)
				uni.showToast({
					title: '保存提醒失败',
					icon: 'none'
				})
			} finally {
				this.saving = false
			}
		},

		redirectToListPage() {
			const pages = getCurrentPages()
			const previousPage = pages[pages.length - 2]
			if (previousPage && previousPage.route === 'pages/Remind/Remind') {
				uni.navigateBack()
				return
			}
			uni.redirectTo({
				url: '/pages/Remind/Remind'
			})
		},

		goBack() {
			uni.navigateBack()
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

.icon-xs {
	width: 28rpx;
	height: 28rpx;
}

.icon-sm {
	width: 36rpx;
	height: 36rpx;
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
	opacity: 0.7;
}

.arrow-text {
	font-size: 48rpx;
	font-weight: 400;
	color: #ffffff;
	line-height: 1;
}

.nav-title {
	font-size: 34rpx;
	font-weight: 700;
	color: #ffffff;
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

.indicator-sky {
	background: linear-gradient(180deg, #0ea5e9, #38bdf8);
}

.indicator-violet {
	background: linear-gradient(180deg, #7c3aed, #a78bfa);
}

.indicator-emerald {
	background: linear-gradient(180deg, #059669, #34d399);
}

.section-title {
	font-size: 28rpx;
	font-weight: 700;
	color: #1e293b;
}

.form-item {
	margin-bottom: 24rpx;
	position: relative;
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

.required {
	color: #ef4444;
}

.picker-value,
.input-box {
	height: 80rpx;
	background-color: #f8fafc;
	border: 1rpx solid #e2e8f0;
	border-radius: 16rpx;
	padding: 0 24rpx;
	display: flex;
	align-items: center;
	justify-content: space-between;
	box-sizing: border-box;
	font-size: 28rpx;
	color: #1e293b;
}

.input-box {
	width: 100%;
}

.picker-text {
	font-size: 28rpx;
	color: #1e293b;
}

.picker-placeholder-text {
	color: #94a3b8;
}

.textarea-input {
	width: 100%;
	min-height: 220rpx;
	background-color: #f8fafc;
	border: 1rpx solid #e2e8f0;
	border-radius: 16rpx;
	padding: 20rpx 24rpx 52rpx;
	font-size: 28rpx;
	color: #1e293b;
	box-sizing: border-box;
	line-height: 1.6;
}

.textarea-remark {
	min-height: 180rpx;
}

.textarea-placeholder {
	color: #94a3b8;
}

.word-count {
	position: absolute;
	right: 16rpx;
	bottom: 14rpx;
	font-size: 22rpx;
	color: #94a3b8;
	background: rgba(248, 250, 252, 0.94);
	padding: 4rpx 12rpx;
	border-radius: 999rpx;
}

.tips-card {
	margin-top: 24rpx;
	background: rgba(255, 255, 255, 0.92);
	border: 1rpx solid #dbeafe;
	border-radius: 24rpx;
	padding: 24rpx;
	display: flex;
	gap: 16rpx;
	align-items: flex-start;
}

.tips-icon-box {
	width: 48rpx;
	height: 48rpx;
	border-radius: 16rpx;
	background: #dbeafe;
	display: flex;
	align-items: center;
	justify-content: center;
	flex-shrink: 0;
}

.tips-icon-text {
	font-size: 28rpx;
}

.tips-content {
	flex: 1;
}

.tips-title {
	display: block;
	font-size: 28rpx;
	font-weight: 700;
	color: #2563eb;
	margin-bottom: 8rpx;
}

.tips-text {
	display: block;
	font-size: 24rpx;
	line-height: 1.6;
	color: #475569;
}

.bottom-spacer {
	height: 180rpx;
}

.footer-bar {
	padding: 24rpx 28rpx calc(24rpx + var(--safe-area-inset-bottom));
	background: rgba(255, 255, 255, 0.96);
	box-shadow: 0 -12rpx 32rpx rgba(15, 23, 42, 0.08);
	backdrop-filter: blur(14px);
}

.action-btn-group {
	display: flex;
	gap: 20rpx;
}

.btn-save,
.btn-confirm {
	flex: 1;
	height: 92rpx;
	border-radius: 999rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	gap: 12rpx;
	font-size: 30rpx;
	font-weight: 700;
}

.btn-save {
	background: #ffffff;
	border: 2rpx solid #e2e8f0;
	color: #64748b;
	box-shadow: 0 6rpx 18rpx rgba(15, 23, 42, 0.05);
}

.btn-confirm {
	background: linear-gradient(135deg, #0ea5e9, #2563eb);
	color: #ffffff;
	box-shadow: 0 12rpx 28rpx rgba(37, 99, 235, 0.26);
}

.single-btn {
	flex: none;
	width: 100%;
}

.btn-save-hover,
.btn-confirm-hover {
	opacity: 0.92;
}

.btn-save-text,
.btn-confirm-text {
	font-size: 30rpx;
	font-weight: 700;
}

.btn-confirm-icon {
	font-size: 28rpx;
	margin-right: 8rpx;
}
</style>
