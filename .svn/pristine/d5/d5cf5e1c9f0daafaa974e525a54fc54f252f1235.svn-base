<template>
	<view class="main-container">
		<!-- BEGIN: TopHeader (服务器版本) -->
		<view class="header-container">
			<view class="status-bar"></view>
			<header class="header">
				<view class="header-left">
					<view class="logo-box">
						<image class="logo-img" src="/static/menu-images/物资管理系统.png" mode="aspectFit"></image>
					</view>
					<view>
						<text class="header-title">物资管理系统</text>
						<text class="header-subtitle">工作台</text>
					</view>
				</view>
			</header>
		</view>
		<!-- END: TopHeader -->

		<scroll-view scroll-y class="scroll-body">
			<!-- BEGIN: ReminderSection (用户版本 - 轮播提醒功能) -->
			<view class="p-4">
				<view class="reminder-card shadow-sm">
					<view class="reminder-header">
						<view class="title-with-bar">
							<view class="orange-bar"></view>
							<text class="section-title">今日提醒</text>
							<text class="reminder-count">{{ reminderNeedCount }}</text>
						</view>
						<view class="header-actions">
							<view class="action-btn add-btn" @click="handleReminderAdd">
								<text class="icon-text">+</text>
								<text class="btn-text">新增</text>
							</view>
							<view class="action-btn more-btn" @click="handleMore">
								<text class="icon-text">···</text>
								<text class="btn-text">更多</text>
							</view>
						</view>
					</view>

					<view class="reminder-panel">
						<view v-if="reminderLoading" class="reminder-empty">
							<text class="reminder-empty-title">正在加载提醒</text>
							<text class="reminder-empty-sub">请稍候，正在同步最新提醒内容</text>
						</view>

						<view v-else-if="!currentReminder" class="reminder-empty">
							<text class="reminder-empty-title">今日暂无提醒</text>
							<text class="reminder-empty-sub">点击"新增"即可创建新的提醒</text>
						</view>

						<view
							v-else
							class="reminder-item"
							:class="currentReminder.cardClass"
							@touchstart="handleReminderTouchStart"
							@touchend="handleReminderTouchEnd"
						>
							<view class="reminder-main" @click="handleReminderClick(currentReminder)">
								<view class="reminder-top">
									<text class="reminder-content">{{ currentReminder.content }}</text>
									<text class="reminder-badge" :class="currentReminder.statusClass">
										{{ currentReminder.statusText }}
									</text>
								</view>
								<text class="reminder-deadline">截止时间 {{ currentReminder.deadlineDateText }}</text>
								<text class="reminder-preview">{{ currentReminder.previewText }}</text>
							</view>
							<view v-if="canRotate" class="reminder-dots">
								<view
									v-for="(item, index) in reminderRotationList"
									:key="index"
									class="reminder-dot"
									:class="{ active: index === reminderRotateIndex }"
								></view>
							</view>
						</view>
					</view>

					<text v-if="canRotate" class="reminder-tip">左右滑动可切换提醒，系统每 5 秒自动轮换一次</text>
				</view>
			</view>
			<!-- END: ReminderSection -->

			<!-- BEGIN: MainBodyGrid (服务器r98版本) -->
			<view class="px-4 space-y-6 pb-20">
				<!-- Module 1: Project Management -->
				<view v-if="hasProjectModulePerm" class="module-section">
					<view class="title-with-bar mb-3">
						<view class="primary-bar"></view>
						<text class="section-title uppercase">项目管理</text>
					</view>
					<view class="grid grid-cols-4 shadow-sm bg-white p-4-v rounded-8">
						<view v-if="hasPerm(PERM.WMS_PROJECT_LIST)" class="grid-item-v" @click="handleNav('项目列表')">
							<image class="menu-icon" src="/static/menu-images/项目列表.png" mode="aspectFit"></image>
							<text class="grid-label">项目列表</text>
						</view>
						<view v-if="hasPerm(PERM.WMS_MYPROJECT_LIST)" class="grid-item-v" @click="handleNav('我的项目')">
							<image class="menu-icon" src="/static/menu-images/我的项目.png" mode="aspectFit"></image>
							<text class="grid-label">我的项目</text>
						</view>
						<view v-if="hasPerm(PERM.WMS_PROJECT_OUT_LIST)" class="grid-item-v" @click="handleNav('出库审核')">
							<image class="menu-icon" src="/static/menu-images/出口审核.png" mode="aspectFit"></image>
							<text class="grid-label">出库审核</text>
						</view>
					</view>
				</view>

				<!-- Module 2: Product Warehouse -->
				<view class="module-section" v-if="hasAnyPerm([PERM.WMS_PRODUCT_LIST, PERM.WMS_INSTOCK_LIST, PERM.WMS_PRODUCT_CHECK_LIST, PERM.WMS_CHECK_LIST])">
					<view class="title-with-bar mb-3">
						<view class="primary-bar"></view>
						<text class="section-title uppercase">产品库管理</text>
					</view>
					<view class="grid grid-cols-4 shadow-sm bg-white p-4-v rounded-8">
						<view v-if="hasPerm(PERM.WMS_STOCK_LIST)" class="grid-item-v" @click="handleNav('库存管理')">
							<image class="menu-icon" src="/static/menu-images/产品列表.png" mode="aspectFit"></image>
							<text class="grid-label">产品列表</text>
						</view>
						<view v-if="hasPerm(PERM.WMS_INSTOCK_LIST)" class="grid-item-v" @click="handleNav('产品入库')">
							<image class="menu-icon" src="/static/menu-images/产品入库.png" mode="aspectFit"></image>
							<text class="grid-label">产品入库</text>
						</view>
						<view v-if="hasPerm(PERM.WMS_OUTSTOCK_CREATE)" class="grid-item-v" @click="handleNav('产品出库')">
							<image class="menu-icon" src="/static/menu-images/产品出库.png" mode="aspectFit"></image>
							<text class="grid-label">产品出库</text>
						</view>
						<view v-if="hasPerm(PERM.WMS_PRODUCT_CHECK_LIST)" class="grid-item-v" @click="handleNav('产品盘点')">
							<image class="menu-icon" src="/static/menu-images/产品盘点.png" mode="aspectFit"></image>
							<text class="grid-label">产品盘点</text>
						</view>
					</view>
				</view>

				<!-- Module 3: Material Warehouse -->
				<view v-if="hasMaterialModulePerm" class="module-section">
					<view class="title-with-bar mb-3">
						<view class="primary-bar"></view>
						<text class="section-title uppercase">材料库</text>
					</view>
					<view class="grid grid-cols-4 shadow-sm bg-white p-4-v rounded-8">
						<view v-if="hasPerm(PERM.WMS_MATERIAL_LIST)" class="grid-item-v" @click="handleNav('材料库存')">
							<image class="menu-icon" src="/static/menu-images/材料列表.png" mode="aspectFit"></image>
							<text class="grid-label">材料列表</text>
						</view>
						<view v-if="hasPerm(PERM.WMS_MATERIAL_IN_LIST)" class="grid-item-v" @click="handleNav('材料入库')">
							<image class="menu-icon" src="/static/menu-images/材料入库.png" mode="aspectFit"></image>
							<text class="grid-label">材料入库</text>
						</view>
						<view v-if="hasPerm(PERM.WMS_MATERIAL_OUT_LIST)" class="grid-item-v" @click="handleNav('材料出库')">
							<image class="menu-icon" src="/static/menu-images/材料出库.png" mode="aspectFit"></image>
							<text class="grid-label">材料出库</text>
						</view>
						<view v-if="hasPerm(PERM.WMS_MATERIAL_CHECK_LIST)" class="grid-item-v" @click="handleNav('材料盘点')">
							<image class="menu-icon" src="/static/menu-images/材料盘点.png" mode="aspectFit"></image>
							<text class="grid-label">材料盘点</text>
						</view>
					</view>
				</view>

				<!-- Module 4: Tool Management -->
				<view class="module-section" v-if="hasPerm(PERM.WMS_TOOL_LIST)">
					<view class="title-with-bar mb-3">
						<view class="primary-bar"></view>
						<text class="section-title uppercase">工具管理</text>
					</view>
					<view class="grid grid-cols-4 shadow-sm bg-white p-4-v rounded-8">
						<view class="grid-item-v" @click="handleNav('工具列表')">
							<image class="menu-icon" src="/static/menu-images/工具列表.png" mode="aspectFit"></image>
							<text class="grid-label">工具列表</text>
						</view>
						<view class="grid-item-v" @click="handleNav('工具借用记录')" v-if="hasPerm(PERM.WMS_TOOL_LOAN_LIST)">
							<image class="menu-icon" src="/static/menu-images/工具借用记录.png" mode="aspectFit"></image>
							<text class="grid-label">工具借用记录</text>
						</view>
					</view>
				</view>
			</view>
			<!-- END: MainBodyGrid -->
		</scroll-view>
	</view>
</template>
<script>
import request from '@/utils/request.js'
import { hasPerm, hasAnyPerm } from '@/utils/permission'
import PERM from '@/utils/perm'

const DAY_MS = 24 * 60 * 60 * 1000
const ROTATE_INTERVAL = 5000
const SWIPE_THRESHOLD = 40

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
	const current = toDate(date)
	if (!current) {
		return '--'
	}
	return `${current.getFullYear()}-${String(current.getMonth() + 1).padStart(2, '0')}-${String(current.getDate()).padStart(2, '0')}`
}

function getTouchX(event) {
	const touch = (event.touches && event.touches[0]) || (event.changedTouches && event.changedTouches[0])
	if (!touch) {
		return 0
	}
	return touch.clientX || touch.pageX || 0
}

export default {
	data() {
		return {
			hasPerm,
			hasAnyPerm,
			PERM,
			reminderLoading: false,
			reminderNeedCount: 0,
			reminderRotationList: [],
			reminderRotateIndex: 0,
			reminderTimer: null,
			reminderTouchStartX: 0,
			reminderSkipClick: false
		}
	},

	computed: {
		currentReminder() {
			return this.reminderRotationList[this.reminderRotateIndex] || null
		},
		canRotate() {
			return this.reminderRotationList.length > 1
		},
		hasProjectModulePerm() {
			return hasAnyPerm([PERM.WMS_PROJECT_LIST, PERM.WMS_MYPROJECT_LIST, PERM.WMS_PROJECT_OUT_LIST])
		},
		hasMaterialModulePerm() {
			return hasAnyPerm([
				PERM.WMS_MATERIAL_LIST,
				PERM.WMS_MATERIAL_IN_LIST,
				PERM.WMS_MATERIAL_OUT_LIST,
				PERM.WMS_MATERIAL_CHECK_LIST,
				PERM.WMS_CHECK_LIST
			])
		}
	},

	onShow() {
		this.fetchReminderPreview()
	},

	onHide() {
		this.clearReminderTimer()
	},

	onUnload() {
		this.clearReminderTimer()
	},

	methods: {
		// ==================== 提醒功能方法 (用户版本) ====================
		buildDashboardReminderPreview(item) {
			const deadlineDate = toDate(item.deadlineTime)
			const deadlineDay = deadlineDate ? startOfDay(deadlineDate) : null
			const today = startOfDay(new Date())
			const remindStartDate = toDate(item.remindStartTime) || deadlineDate
			const daysLeft = deadlineDay ? Math.round((deadlineDay.getTime() - today.getTime()) / DAY_MS) : 0
			return {
				...item,
				cardClass: 'reminder-active',
				statusClass: 'status-active',
				statusText: '提醒中',
				deadlineDateText: formatDate(deadlineDate),
				previewText: daysLeft <= 0 ? '今天截止，请尽快处理' : `距离截止还有 ${daysLeft} 天`,
				remindStartText: `从 ${formatDate(remindStartDate)} 开始提醒`
			}
		},
		clearReminderTimer() {
			if (this.reminderTimer) {
				clearInterval(this.reminderTimer)
				this.reminderTimer = null
			}
		},
		startReminderRotation() {
			this.clearReminderTimer()
			if (!this.canRotate) {
				return
			}
			this.reminderTimer = setInterval(() => {
				this.rotateReminder(1)
			}, ROTATE_INTERVAL)
		},
		rotateReminder(step = 1) {
			if (this.reminderRotationList.length <= 1) {
				return
			}
			const total = this.reminderRotationList.length
			this.reminderRotateIndex = (this.reminderRotateIndex + step + total) % total
		},
		rotateReminderByGesture(step) {
			this.rotateReminder(step)
			this.startReminderRotation()
		},
		handleReminderTouchStart(event) {
			this.reminderTouchStartX = getTouchX(event)
		},
		handleReminderTouchEnd(event) {
			if (!this.canRotate || !this.reminderTouchStartX) {
				this.reminderTouchStartX = 0
				return
			}
			const endX = getTouchX(event)
			const diffX = endX - this.reminderTouchStartX
			this.reminderTouchStartX = 0
			if (Math.abs(diffX) < SWIPE_THRESHOLD) {
				return
			}
			this.reminderSkipClick = true
			setTimeout(() => {
				this.reminderSkipClick = false
			}, 250)
			this.rotateReminderByGesture(diffX < 0 ? 1 : -1)
		},
		async fetchReminderPreview() {
			this.reminderLoading = true
			try {
				const response = await request({
					url: '/wms/reminder/dashboard',
					method: 'get',
					params: {
						pageNo: 1,
						pageSize: 10
					}
				})
				const pageData = response.data || response || {}
				const list = (pageData.list || []).slice(0, 10).map(item => this.buildDashboardReminderPreview(item))
				this.reminderNeedCount = Number(pageData.remindingCount || 0)
				this.reminderRotationList = list
				if (this.reminderRotateIndex >= list.length) {
					this.reminderRotateIndex = 0
				}
				if (list.length === 0) {
					this.reminderRotateIndex = 0
				}
				this.startReminderRotation()
			} catch (error) {
				console.error('获取首页提醒失败', error)
				this.reminderNeedCount = 0
				this.reminderRotationList = []
				this.reminderRotateIndex = 0
				this.clearReminderTimer()
			} finally {
				this.reminderLoading = false
			}
		},
		handleReminderClick(item) {
			if (this.reminderSkipClick) {
				this.reminderSkipClick = false
				return
			}
			if (!item || !item.id) {
				return
			}
			uni.navigateTo({
				url: `/pages/Remind/form?type=detail&id=${item.id}`
			})
		},
		handleReminderAdd() {
			uni.navigateTo({
				url: '/pages/Remind/form?type=add'
			})
		},
		handleMore() {
			uni.navigateTo({
				url: '/pages/Remind/Remind'
			})
		},

		// ==================== 导航方法 (服务器版本) ====================
		handleNav(title) {
			const permissionMap = {
				'项目列表': PERM.WMS_PROJECT_LIST,
				'我的项目': PERM.WMS_MYPROJECT_LIST,
				'出库审核': PERM.WMS_PROJECT_OUT_LIST,
				'申请出库': PERM.WMS_OUTSTOCK_CREATE,
				'确认出库': PERM.WMS_OUTSTOCK_AUDIT,
				'产品入库': PERM.WMS_INSTOCK_LIST,
				'产品出库': PERM.WMS_OUTSTOCK_CREATE,
				'库存管理': PERM.WMS_STOCK_LIST,
				'库存审计': PERM.WMS_STOCK_LIST,
				'产品盘点': PERM.WMS_PRODUCT_CHECK_LIST,
				'材料库存': PERM.WMS_MATERIAL_LIST,
				'材料入库': PERM.WMS_MATERIAL_IN_LIST,
				'材料出库': PERM.WMS_MATERIAL_OUT_LIST,
				'材料盘点': PERM.WMS_MATERIAL_CHECK_LIST,
				'库存盘点': PERM.WMS_CHECK_LIST,
				'借出': [PERM.WMS_TOOL_LOAN_CREATE, 'wms:toolLoan:create'],
				'归还': [PERM.WMS_TOOL_LOAN_RETURN, PERM.WMS_TOOL_LOAN_UPDATE, 'wms:toolLoan:return', 'wms:toolLoan:update'],
				'工具库查询': [PERM.WMS_TOOL_LIST, PERM.WMS_TOOL_QUERY, 'wms:tool:list', 'wms:tool:query', 'wms:tools:list', 'wms:tools:query'],
				'工具列表': [PERM.WMS_TOOL_LIST, PERM.WMS_TOOL_QUERY, 'wms:tool:list', 'wms:tool:query', 'wms:tools:list', 'wms:tools:query'],
				'工具归还': [PERM.WMS_TOOL_LOAN_RETURN, PERM.WMS_TOOL_LOAN_UPDATE, 'wms:toolLoan:return', 'wms:toolLoan:update', 'wms:tool-borrow:update', 'wms:tool:return'],
				'工具借用记录': [PERM.WMS_TOOL_LOAN_LIST, PERM.WMS_TOOL_LOAN_QUERY, PERM.WMS_TOOL_LOAN_RETURN, 'wms:toolLoan:list', 'wms:toolLoan:query', 'wms:toolLoan:return', 'wms:tool-borrow:list', 'wms:tool-borrow:query', 'wms:tool-borrow:update', 'wms:tool:return'],
			}
			const requiredPerm = permissionMap[title]
			if (requiredPerm) {
				const hasAuth = Array.isArray(requiredPerm) ? hasAnyPerm(requiredPerm) : hasPerm(requiredPerm)
				if (!hasAuth) {
					uni.showToast({
						title: '无权限访问',
						icon: 'none'
					})
					return
				}
			}

			const pageMap = {
				'项目列表': '/pages/project/list',
				'我的项目': '/pages/project/MyProject',
				'出库审核': '/pages/projectOut/index',
				'申请出库': '/pages/productOut/form',
				'确认出库': '/pages/productOut/list',
				'产品入库': '/pages/productIn/list',
				'产品出库': '/pages/product/stock',
				'库存管理': '/pages/product/stock',
				'产品盘点': '/pages/productCheck/list',
				'材料入库': '/pages/materialIn/index',
				'材料出库': '/pages/materialOut/index',
				'材料盘点': '/pages/materialCheck/index',
				'材料库存': '/pages/material/stock',
				'工具列表': '/pages/tool/list',
				'工具归还': '/pages/tool/returnForm',
				'工具借用记录': '/pages/tool/return',
				'工具库查询': '/pages/tool/list',
				'归还': '/pages/tool/return'
			}

			const page = pageMap[title]
			if (page) {
				uni.navigateTo({ url: page })
				return
			}

			if (typeof this.$modal !== 'undefined') {
				this.$modal.showToast(title + ' 建设中~')
			} else {
				uni.showToast({
					title: title + ' 建设中~',
					icon: 'none'
				})
			}
		}
	}
}
</script>
<style lang="scss" scoped>
.main-container {
	min-height: 100vh;
	background-color: #f8fafc;
	display: flex;
	flex-direction: column;
}

.scroll-body {
	flex: 1;
	height: 0;
}

/* Header Styles */
.header-container {
	background-color: #fff;
	border-bottom: 1rpx solid #f1f5f9;
	position: sticky;
	top: 0;
	z-index: 50;
}

.status-bar {
	height: var(--status-bar-height);
	width: 100%;
}

.header {
	padding: 24rpx 32rpx;
	display: flex;
	align-items: center;
	justify-content: space-between;
}

.header-left {
	display: flex;
	align-items: center;
	gap: 16rpx;
}

.logo-box {
	width: 64rpx;
	height: 64rpx;
	border-radius: 18rpx;
	display: flex;
	align-items: center;
	justify-content: center;
}

.logo-img {
	width: 56rpx;
	height: 56rpx;
}

.header-title {
	display: block;
	font-size: 36rpx;
	font-weight: 700;
	color: #1e293b;
}

.header-subtitle {
	display: block;
	margin-top: 4rpx;
	font-size: 22rpx;
	color: #94a3b8;
}

.h-5 { width: 40rpx; height: 40rpx; }
.w-5 { width: 40rpx; height: 40rpx; }
.h-4 { width: 32rpx; height: 32rpx; }
.w-4 { width: 32rpx; height: 32rpx; }
.h-6 { width: 48rpx; height: 48rpx; }
.w-6 { width: 48rpx; height: 48rpx; }

/* Utilities */
.p-4 { padding: 32rpx; }
.px-4 { padding-left: 32rpx; padding-right: 32rpx; }
.mb-3 { margin-bottom: 24rpx; }
.mr-0-5 { margin-right: 4rpx; }
.space-y-6 { 
	& > view + view {
		margin-top: 48rpx;
	}
}
.pb-20 { padding-bottom: 160rpx; }

/* Section Title with Bar */
.title-with-bar {
	display: flex;
	align-items: center;
	gap: 16rpx;
}

.orange-bar {
	width: 4rpx;
	height: 32rpx;
	background-color: #f97316;
	border-radius: 9999rpx;
}

.primary-bar {
	width: 4rpx;
	height: 32rpx;
	background-color: #135bec;
	border-radius: 9999rpx;
}

.section-title {
	font-size: 28rpx;
	font-weight: bold;
	color: #1e293b;
	letter-spacing: 0.05em;
}

.reminder-count {
	min-width: 36rpx;
	height: 36rpx;
	padding: 0 12rpx;
	border-radius: 999rpx;
	background: #fff7ed;
	color: #ea580c;
	font-size: 22rpx;
	font-weight: 700;
	display: flex;
	align-items: center;
	justify-content: center;
}

.uppercase { text-transform: uppercase; }

/* ==================== Reminder Section (用户版本轮播样式) ==================== */
.reminder-card {
	background: linear-gradient(180deg, #ffffff 0%, #fff9f1 100%);
	border-radius: 24rpx;
	padding: 32rpx;
	border: 1rpx solid #f1f5f9;
}

.reminder-header {
	display: flex;
	justify-content: space-between;
	align-items: center;
	margin-bottom: 24rpx;
}

.reminder-panel {
	margin-top: 24rpx;
	height: 232rpx;
}

.reminder-empty {
	height: 232rpx;
	border-radius: 20rpx;
	background: #ffffff;
	border: 1rpx dashed #cbd5e1;
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	text-align: center;
	padding: 0 32rpx;
	box-sizing: border-box;
}

.reminder-empty-title {
	font-size: 28rpx;
	font-weight: 600;
	color: #334155;
}

.reminder-empty-sub {
	margin-top: 8rpx;
	font-size: 22rpx;
	color: #94a3b8;
}

.reminder-item {
	height: 232rpx;
	border-radius: 20rpx;
	border: 1rpx solid #fed7aa;
	background: rgba(255, 247, 237, 0.92);
	padding: 24rpx 24rpx 32rpx 24rpx;  /* 底部 padding 从 24rpx 增加到 32rpx */
	box-sizing: border-box;
	display: flex;
	flex-direction: column;
	justify-content: space-between;
}

.reminder-main {
	flex: 1;
	display: flex;
	flex-direction: column;
	justify-content: space-between;
	min-height: 0;  /* 确保 flex 子项正确收缩 */
}

.reminder-top {
	display: flex;
	align-items: flex-start;
	justify-content: space-between;
	gap: 16rpx;
}

.reminder-content {
	flex: 1;
	font-size: 30rpx;
	font-weight: 700;
	color: #0f172a;
	line-height: 1.45;
	min-height: 88rpx;
	max-height: 88rpx;
	display: -webkit-box;
	-webkit-line-clamp: 2;
	-webkit-box-orient: vertical;
	overflow: hidden;
	text-overflow: ellipsis;
	word-break: break-all;
}

.reminder-badge {
	flex-shrink: 0;
	padding: 6rpx 18rpx;
	border-radius: 999rpx;
	font-size: 22rpx;
	font-weight: 600;
}

.status-active {
	background: #ffedd5;
	color: #ea580c;
}

.reminder-deadline {
	margin-top: 18rpx;
	font-size: 24rpx;
	color: #475569;
}

.reminder-preview {
	margin-top: 12rpx;
	font-size: 22rpx;
	color: #64748b;
}

.reminder-dots {
	display: flex;
	justify-content: center;
	gap: 10rpx;
	margin-top: 24rpx;  /* 从 18rpx 增加到 24rpx */
}

.reminder-dot {
	width: 12rpx;
	height: 12rpx;
	border-radius: 50%;
	background: rgba(148, 163, 184, 0.35);
}

.reminder-dot.active {
	background: #f97316;
}

.reminder-tip {
	margin-top: 16rpx;
	font-size: 22rpx;
	color: #94a3b8;
}

.header-actions {
	display: flex;
	align-items: center;
	gap: 16rpx;
}

.action-btn {
	display: flex;
	align-items: center;
	gap: 6rpx;
	padding: 10rpx 18rpx;
	border-radius: 999rpx;
	font-size: 24rpx;
	font-weight: 500;

	&:active {
		opacity: 0.7;
	}
}

.icon-text {
	font-size: 32rpx;
	font-weight: 700;
}

.add-btn {
	color: #135bec;
	background-color: rgba(19, 91, 236, 0.08);
}

.more-btn {
	color: #64748b;
	background-color: rgba(100, 116, 139, 0.08);
}

/* Grid Layout */
.grid {
	display: flex;
	flex-wrap: wrap;
}

.grid-cols-4 {
	.grid-item-v {
		width: 25%;
	}
}

.p-4-v { padding: 32rpx; }

.rounded-8 { border-radius: 18rpx; }

.grid-item-v {
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 16rpx;
	margin-bottom: 24rpx;
}

.menu-icon {
	width: 80rpx;
	height: 80rpx;
}

.icon-wrapper {
	width: 96rpx;
	height: 96rpx;
	border-radius: 18rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	
	/* Grid Colors */
	&.bg-blue-50 { background-color: #eff6ff; }
	&.text-blue-600 { color: #2563eb; }
	
	&.bg-indigo-50 { background-color: #eef2ff; }
	&.text-indigo-600 { color: #4f46e5; }
	
	&.bg-sky-50 { background-color: #f0f9ff; }
	&.text-sky-600 { color: #0284c7; }
	
	&.bg-orange-50 { background-color: #fff7ed; }
	&.text-orange-600 { color: #ea580c; }
	
	&.bg-emerald-50 { background-color: #ecfdf5; }
	&.text-emerald-600 { color: #059669; }
	
	&.bg-rose-50 { background-color: #fff1f2; }
	&.text-rose-600 { color: #e11d48; }
	
	&.bg-violet-50 { background-color: #f5f3ff; }
	&.text-violet-600 { color: #7c3aed; }
	
	&.bg-amber-50 { background-color: #fffbeb; }
	&.text-amber-600 { color: #d97706; }
	
	&.bg-teal-50 { background-color: #f0fdfa; }
	&.text-teal-600 { color: #0d9488; }
	
	&.bg-cyan-50 { background-color: #ecfeff; }
	&.text-cyan-600 { color: #0891b2; }
	
	&.bg-lime-50 { background-color: #f7fee7; }
	&.text-lime-600 { color: #65a30d; }
	
	&.bg-slate-100-v { background-color: #f1f5f9; }
	&.text-slate-600 { color: #475569; }
}

.grid-label {
	font-size: 24rpx;
	color: #475569;
	font-weight: 500;
	text-align: center;
	line-height: 1.3;
}

.badge-v {
	position: absolute;
	top: -8rpx;
	right: -8rpx;
	background-color: #ef4444;
	color: #fff;
	font-size: 20rpx;
	font-weight: bold;
	height: 32rpx;
	min-width: 32rpx;
	padding: 0 4rpx;
	border-radius: 9999rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	border: 4rpx solid #fff;
}

.shadow-sm {
	box-shadow: 0 12rpx 30rpx rgba(15, 23, 42, 0.05);
}

.bg-white { background-color: #fff; }
</style>
