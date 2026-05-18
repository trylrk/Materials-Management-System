<template>
	<view class="main-container">
		<view class="header-box">
			<view class="status-bar"></view>
			<view class="header-content">
				<view class="nav-arrow" hover-class="nav-arrow-hover" @click="goBack">
					<text class="arrow-text">‹</text>
				</view>
				<text class="header-title">提醒列表</text>
				<view class="nav-placeholder"></view>
			</view>
			<view class="header-wave">
				<view class="wave-fill"></view>
			</view>
		</view>

		<view class="search-section">
			<view class="search-wrap">
				<view class="search-input-wrap">
					<text class="search-icon-text">🔍</text>
					<input
						v-model="query.content"
						class="header-search-input"
						placeholder="搜索提醒内容"
						confirm-type="search"
						@confirm="handleSearch"
					/>
				</view>
				<view class="search-btn primary-btn" @click="handleSearch">查询</view>
				<view class="search-btn plain-btn" @click="handleReset">重置</view>
			</view>
		</view>

		<view class="stats-wrap">
			<view class="stats-card">
				<view class="stats-item">
					<text class="stats-num">{{ statsTotal }}</text>
					<text class="stats-label">全部提醒</text>
				</view>
				<view class="stats-divider"></view>
				<view class="stats-item">
					<text class="stats-num text-orange">{{ activeCount }}</text>
					<text class="stats-label">未完成</text>
				</view>
				<view class="stats-divider"></view>
				<view class="stats-item">
					<text class="stats-num text-red">{{ expiredCount }}</text>
					<text class="stats-label">已完成</text>
				</view>
			</view>
		</view>

		<scroll-view
			scroll-y
			class="scroll-body"
			refresher-enabled
			:refresher-triggered="refreshing"
			@refresherrefresh="handleRefresh"
			@scrolltolower="loadMore"
		>
			<view class="list-wrap">
				<view v-if="loading && reminderList.length === 0" class="state-box">
					<text class="state-title">提醒加载中...</text>
					<text class="state-sub">正在获取最新提醒数据</text>
				</view>

				<view v-else-if="reminderList.length === 0" class="state-box empty-box">
					<view class="empty-icon">
						<svg class="icon-lg" fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
							<path d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
						</svg>
					</view>
					<text class="state-title">暂无提醒</text>
					<text class="state-sub">可以点击右上角新增提醒</text>
				</view>

				<view v-else class="reminder-list">
					<view
						v-for="item in reminderList"
						:key="item.id"
						class="reminder-card"
						:class="item.cardClass"
						@click="handleCardClick(item)"
					>
						<view class="reminder-head">
							<text class="reminder-content">{{ item.content }}</text>
							<text class="status-badge" :class="item.statusClass">{{ item.statusText }}</text>
						</view>
						<view class="meta-row">
							<text class="meta-label">截止时间</text>
							<text class="meta-value">{{ item.deadlineTimeText }}</text>
						</view>
						<view class="meta-row">
							<text class="meta-label">提前提醒</text>
							<text class="meta-value">{{ item.advanceDays === 0 ? '当日提醒' : `提前 ${item.advanceDays} 天开始提醒` }}</text>
						</view>
						<view class="meta-row">
							<text class="meta-label">提醒开始</text>
							<text class="meta-value">{{ item.remindStartText }}</text>
						</view>
						<view v-if="item.remark" class="remark-box">
							<text class="remark-label">备注</text>
							<text class="remark-text">{{ item.remark }}</text>
						</view>
						<view class="card-footer">
							<text class="update-text">更新时间：{{ item.updateTimeText }}</text>
							<view class="action-group">
								<view
									v-if="true"
									class="mini-btn edit-btn"
									@click.stop="handleEdit(item)"
								>
									编辑
								</view>
								<view
									v-if="true"
									class="mini-btn delete-btn"
									@click.stop="handleDelete(item)"
								>
									删除
								</view>
							</view>
						</view>
					</view>
				</view>

				<view v-if="loading && reminderList.length > 0" class="loadmore-box">
					<text class="loadmore-text">正在加载更多...</text>
				</view>
				<view v-else-if="!hasMore && reminderList.length > 0" class="loadmore-box">
					<text class="nomore-text">没有更多提醒了</text>
				</view>
			</view>
		</scroll-view>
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

function startOfDay(date) {
	const next = new Date(date)
	next.setHours(0, 0, 0, 0)
	return next
}

function formatDate(date) {
	if (!date) {
		return '--'
	}
	const current = toDate(date)
	return `${current.getFullYear()}-${String(current.getMonth() + 1).padStart(2, '0')}-${String(current.getDate()).padStart(2, '0')}`
}

function formatDateTime(date) {
	if (!date) {
		return '--'
	}
	const current = toDate(date)
	return `${formatDate(current)} ${String(current.getHours()).padStart(2, '0')}:${String(current.getMinutes()).padStart(2, '0')}`
}

export default {
	data() {
		return {
			loading: false,
			refreshing: false,
			pageNo: 1,
			pageSize: 10,
			listTotal: 0,
			statsTotal: 0,
			unfinishedCount: 0,
			completedCount: 0,
			hasMore: true,
			reminderList: [],
			query: {
				content: ''
			},
			firstShowDone: false
		}
	},

	computed: {
		activeCount() {
			return this.unfinishedCount
		},
		expiredCount() {
			return this.completedCount
		}
	},

	onLoad() {
		this.fetchReminderStats()
		this.fetchReminderList(true)
	},

	onShow() {
		if (this.firstShowDone) {
			this.fetchReminderStats()
			this.fetchReminderList(true)
			return
		}
		this.firstShowDone = true
	},

	methods: {
		normalizeReminder(raw) {
			const deadlineDate = toDate(raw.deadlineTime)
			const today = startOfDay(new Date())
			const deadlineDay = deadlineDate ? startOfDay(deadlineDate) : null
			const advanceDays = Number(raw.advanceDays || 0)
			const remindStartDate = deadlineDay ? new Date(deadlineDay.getTime() - advanceDays * DAY_MS) : null
			const daysLeft = deadlineDay ? Math.round((deadlineDay - today) / DAY_MS) : null
			const remindInDays = remindStartDate ? Math.round((startOfDay(remindStartDate) - today) / DAY_MS) : null
			const isActiveReminder = daysLeft !== null && daysLeft >= 0 && remindInDays !== null && remindInDays <= 0

			let statusText = '待提醒'
			let statusClass = 'status-pending'
			let cardClass = ''
			if (daysLeft !== null && daysLeft < 0) {
				statusText = '已完成'
				statusClass = 'status-overdue'
				cardClass = 'card-overdue'
			} else if (isActiveReminder) {
				statusText = '提醒中'
				statusClass = 'status-active'
				cardClass = 'card-active'
			} else if (remindInDays !== null) {
				statusText = remindInDays === 0 ? '当日提醒' : `${remindInDays} 天后提醒`
			}

			return {
				...raw,
				advanceDays,
				daysLeft,
				remindInDays,
				isActiveReminder,
				statusText,
				statusClass,
				cardClass,
				deadlineTimeText: formatDateTime(deadlineDate),
				remindStartText: formatDate(remindStartDate) ,
				updateTimeText: formatDateTime(raw.updateTime)
			}
		},

		async fetchReminderStats() {
			try {
				const response = await request({
					url: '/wms/reminder/page',
					method: 'get',
					params: {
						pageNo: 1,
						pageSize: 1
					}
				})
				const pageData = response.data || response || {}
				this.statsTotal = Number(pageData.total || 0)
				this.unfinishedCount = Number(pageData.unfinishedCount || 0)
				this.completedCount = Number(pageData.completedCount || 0)
			} catch (error) {
				console.error('获取提醒统计失败', error)
			}
		},

		async fetchReminderList(refresh = false) {
			if (this.loading) {
				return
			}
			if (refresh) {
				this.pageNo = 1
				this.hasMore = true
				this.refreshing = true
			}
			if (!this.hasMore && !refresh) {
				return
			}

			this.loading = true
			try {
				const response = await request({
					url: '/wms/reminder/page',
					method: 'get',
					params: {
						pageNo: this.pageNo,
						pageSize: this.pageSize,
						content: this.query.content || undefined
					}
				})
				const pageData = response.data || response || {}
				const list = pageData.list || pageData.records || []
				const total = Number(pageData.total || list.length || 0)
				const normalizedList = list.map(item => this.normalizeReminder(item))

				if (refresh) {
					this.reminderList = normalizedList
				} else {
					this.reminderList = this.reminderList.concat(normalizedList)
				}

				this.listTotal = total
				this.pageNo += 1
				this.hasMore = this.reminderList.length < this.listTotal
			} catch (error) {
				console.error('获取提醒列表失败', error)
				uni.showToast({
					title: '获取提醒列表失败',
					icon: 'none'
				})
			} finally {
				this.loading = false
				this.refreshing = false
			}
		},

		handleRefresh() {
			this.fetchReminderStats()
			this.fetchReminderList(true)
		},

		loadMore() {
			this.fetchReminderList(false)
		},

		handleSearch() {
			this.fetchReminderStats()
			this.fetchReminderList(true)
		},

		handleReset() {
			this.query.content = ''
			this.fetchReminderStats()
			this.fetchReminderList(true)
		},

		goBack() {
			uni.navigateBack()
		},

		handleAdd() {
			uni.navigateTo({
				url: '/pages/Remind/form?type=add'
			})
		},

		handleCardClick(item) {
			if (!item || !item.id) {
				return
			}
			uni.navigateTo({
				url: `/pages/Remind/form?type=detail&id=${item.id}`
			})
		},

		handleEdit(item) {
			uni.navigateTo({
				url: `/pages/Remind/form?type=edit&id=${item.id}`
			})
		},

		handleDelete(item) {
			uni.showModal({
				title: '删除提醒',
				content: '确认删除这条提醒吗？',
				success: async ({ confirm }) => {
					if (!confirm) {
						return
					}
					try {
						await request({
							url: '/wms/reminder/delete',
							method: 'delete',
							params: {
								id: item.id
							}
						})
						uni.showToast({
							title: '删除成功',
							icon: 'success'
						})
						this.fetchReminderStats()
						this.fetchReminderList(true)
					} catch (error) {
						console.error('删除提醒失败', error)
						uni.showToast({
							title: '删除提醒失败',
							icon: 'none'
						})
					}
				}
			})
		}
	}
}
</script>

<style lang="scss" scoped>
.main-container {
	min-height: 100vh;
	background: #f1f5f9;
	display: flex;
	flex-direction: column;
}

.header-box {
	background: linear-gradient(135deg, #0ea5e9 0%, #2563eb 100%);
	box-shadow: 0 12rpx 32rpx rgba(37, 99, 235, 0.22);
	z-index: 20;
}

.status-bar {
	height: var(--status-bar-height);
	width: 100%;
}

.header-content {
	padding: 20rpx 32rpx 16rpx;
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

.search-section {
	padding: 12rpx 28rpx 8rpx;
	background: #f1f5f9;
}

.search-wrap {
	display: flex;
	align-items: center;
	gap: 16rpx;
}

.search-input-wrap {
	flex: 1;
	height: 88rpx;
	background: #ffffff;
	border-radius: 24rpx;
	padding: 0 24rpx;
	border: 1rpx solid #e2e8f0;
	box-shadow: 0 8rpx 24rpx rgba(15, 23, 42, 0.05);
	display: flex;
	align-items: center;
	gap: 16rpx;
}

.search-icon {
	color: #94a3b8;
	flex-shrink: 0;
}

.search-icon-text {
	font-size: 32rpx;
	color: #94a3b8;
	flex-shrink: 0;
}

.header-search-input {
	flex: 1;
	font-size: 28rpx;
	color: #0f172a;
}

.header-search-input::placeholder {
	color: #94a3b8;
}

.search-btn {
	height: 80rpx;
	padding: 0 28rpx;
	border-radius: 18rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 26rpx;
	font-weight: 700;
}

.primary-btn {
	background: #2563eb;
	color: #fff;
	box-shadow: 0 10rpx 24rpx rgba(37, 99, 235, 0.24);
}

.plain-btn {
	background: #ffffff;
	color: #475569;
	box-shadow: 0 8rpx 20rpx rgba(15, 23, 42, 0.05);
}

.stats-wrap {
	padding: 12rpx 28rpx 24rpx;
	background: #f1f5f9;
}

.stats-card {
	background: #ffffff;
	border-radius: 24rpx;
	padding: 26rpx 20rpx;
	display: flex;
	align-items: center;
	justify-content: space-between;
	box-shadow: 0 12rpx 30rpx rgba(15, 23, 42, 0.06);
}

.stats-item {
	flex: 1;
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 8rpx;
}

.stats-num {
	font-size: 36rpx;
	font-weight: 800;
	color: #2563eb;
}

.stats-label {
	font-size: 22rpx;
	color: #64748b;
	font-weight: 600;
}

.stats-divider {
	width: 2rpx;
	height: 56rpx;
	background: #e2e8f0;
}

.text-orange {
	color: #f97316;
}

.text-red {
	color: #ef4444;
}

.scroll-body {
	flex: 1;
	height: 0;
}

.list-wrap {
	padding: 0 32rpx 48rpx;
}

.state-box {
	padding: 120rpx 40rpx;
	background: #fff;
	border-radius: 20rpx;
	display: flex;
	flex-direction: column;
	align-items: center;
	text-align: center;
}

.empty-box {
	color: #94a3b8;
}

.empty-icon {
	margin-bottom: 24rpx;
	color: #cbd5e1;
}

.state-title {
	font-size: 32rpx;
	font-weight: 600;
	color: #334155;
}

.state-sub {
	margin-top: 12rpx;
	font-size: 24rpx;
	color: #94a3b8;
}

.reminder-list {
	display: flex;
	flex-direction: column;
	gap: 24rpx;
}

.reminder-card {
	background: #fff;
	border-radius: 20rpx;
	padding: 28rpx;
	box-shadow: 0 10rpx 30rpx rgba(15, 23, 42, 0.04);
	border-left: 8rpx solid #dbeafe;
}

.card-active {
	border-left-color: #f59e0b;
	background: linear-gradient(180deg, #fff 0%, #fffbeb 100%);
}

.card-overdue {
	border-left-color: #ef4444;
	background: linear-gradient(180deg, #fff 0%, #fef2f2 100%);
}

.reminder-head {
	display: flex;
	align-items: flex-start;
	justify-content: space-between;
	gap: 16rpx;
}

.reminder-content {
	flex: 1;
	font-size: 30rpx;
	font-weight: 600;
	color: #0f172a;
	line-height: 1.5;
	display: -webkit-box;
	-webkit-line-clamp: 2;
	-webkit-box-orient: vertical;
	overflow: hidden;
	text-overflow: ellipsis;
	word-break: break-all;
	max-height: 90rpx;
}

.status-badge {
	flex-shrink: 0;
	padding: 8rpx 18rpx;
	border-radius: 999rpx;
	font-size: 22rpx;
	font-weight: 600;
	background: #eff6ff;
	color: #2563eb;
}

.status-active {
	background: #fff7ed;
	color: #ea580c;
}

.status-overdue {
	background: #fee2e2;
	color: #dc2626;
}

.meta-row {
	margin-top: 18rpx;
	display: flex;
	align-items: center;
	justify-content: space-between;
	gap: 24rpx;
}

.meta-label {
	font-size: 24rpx;
	color: #94a3b8;
}

.meta-value {
	flex: 1;
	text-align: right;
	font-size: 24rpx;
	color: #334155;
}

.remark-box {
	margin-top: 20rpx;
	padding: 20rpx;
	border-radius: 16rpx;
	background: #f8fafc;
}

.remark-label {
	font-size: 22rpx;
	color: #94a3b8;
}

.remark-text {
	margin-top: 8rpx;
	font-size: 24rpx;
	color: #475569;
	line-height: 1.6;
}

.card-footer {
	margin-top: 24rpx;
	display: flex;
	align-items: center;
	justify-content: space-between;
	gap: 20rpx;
}

.update-text {
	flex: 1;
	font-size: 22rpx;
	color: #94a3b8;
}

.action-group {
	display: flex;
	align-items: center;
	gap: 12rpx;
}

.mini-btn {
	padding: 10rpx 22rpx;
	border-radius: 999rpx;
	font-size: 24rpx;
	font-weight: 600;
}

.edit-btn {
	background: rgba(19, 91, 236, 0.1);
	color: #135bec;
}

.delete-btn {
	background: rgba(239, 68, 68, 0.12);
	color: #dc2626;
}

.loadmore-box {
	padding: 28rpx 0 8rpx;
	display: flex;
	justify-content: center;
}

.loadmore-text,
.nomore-text {
	font-size: 24rpx;
	color: #94a3b8;
}

.icon-sm {
	width: 32rpx;
	height: 32rpx;
}

.icon-md {
	width: 40rpx;
	height: 40rpx;
}

.icon-lg {
	width: 96rpx;
	height: 96rpx;
}

.text-subtle {
	color: #94a3b8;
}
</style>
