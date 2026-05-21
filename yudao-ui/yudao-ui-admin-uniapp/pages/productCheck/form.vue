<template>
  <view class="page-container">
    <view class="nav-header">
      <view class="status-bar"></view>
      <view class="nav-bar">
        <view class="nav-arrow" hover-class="nav-arrow-hover" @click="goBack">
          <text class="arrow-text">‹</text>
        </view>
        <text class="nav-title">{{ id ? (checkStatus === 0 ? '编辑盘点' : '盘点详情') : '新建盘点' }}</text>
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
              <text class="form-label">盘点编号</text>
              <view class="input-box input-disabled-box">
                <text class="input-text">{{ formData.checkNo || '自动生成' }}</text>
              </view>
            </view>

            <view class="form-item">
              <text class="form-label">盘点日期 <text class="required">*</text></text>
              <picker mode="date" @change="onDateChange" v-if="checkStatus === 0 && hasPermission('wms:productCheck:update')">
                <view class="picker-value">
                  <text class="picker-text" :class="{ 'picker-placeholder-text': !formData.checkDate }">
                    {{ formData.checkDate || '请选择日期' }}
                  </text>
                  <svg class="icon-xs" fill="none" stroke="#94a3b8" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                    <path d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
                  </svg>
                </view>
              </picker>
              <view class="input-box input-disabled-box" v-else>
                <text class="input-text">{{ formData.checkDate || '-' }}</text>
              </view>
            </view>

            <view class="form-item" v-if="formData.creatorName">
              <text class="form-label">盘点人</text>
              <view class="input-box input-disabled-box">
                <text class="input-text">{{ formData.creatorName }}</text>
              </view>
            </view>

            <view class="form-item">
              <text class="form-label">备注</text>
              <view class="input-box">
                <input class="form-input" type="text" v-model="formData.remark" placeholder="请输入备注" placeholder-class="input-placeholder" :disabled="!hasPermission('wms:productCheck:update')" />
              </view>
            </view>
          </view>

          <view class="form-section">
            <view class="section-header">
              <view class="section-indicator indicator-violet"></view>
              <text class="section-title">产品列表</text>
              <view class="item-count-badge" v-if="formData.items && formData.items.length > 0">
                <text>共 {{ formData.items.length }} 项</text>
              </view>
            </view>

            <view class="product-list">
              <view class="product-item" v-for="(item, index) in formData.items" :key="index">
                <view class="product-header">
                  <view class="product-info">
                    <text class="product-name">{{ item.productName }}</text>
                    <view class="spec-tags" v-if="item.spec1 || item.spec2 || item.spec3">
                      <text class="spec-tag" v-if="item.spec1">{{ item.spec1 }}</text>
                      <text class="spec-tag" v-if="item.spec2">{{ item.spec2 }}</text>
                      <text class="spec-tag" v-if="item.spec3">{{ item.spec3 }}</text>
                    </view>
                  </view>
                  <view class="product-actions">
                    <view class="delete-btn" @click="handleDeleteItem(index)" v-if="hasPermission('wms:productCheck:update')">
                      <text class="delete-icon-text">✕</text>
                    </view>
                  </view>
                </view>

                <view class="quantity-row">
                  <view class="quantity-item">
                    <text class="quantity-label">应有数量</text>
                    <text class="quantity-value">{{ item.bookQty || 0 }}</text>
                  </view>
                  <view class="quantity-item">
                    <text class="quantity-label">盘点数量</text>
                    <text class="quantity-value quantity-value-bold">{{ getItemActualQty(item, index) }}</text>
                  </view>
                  <view class="quantity-item">
                    <text class="quantity-label">差异数量</text>
                    <text class="quantity-value" :class="{'diff-positive':item.diffQty>0,'diff-negative':item.diffQty<0,'diff-normal':item.diffQty==0}">
                      {{ item.diffQty > 0 ? '+' : '' }}{{ item.diffQty || 0 }}
                    </text>
                  </view>
                </view>

                <view class="remark-row" v-if="hasPermission('wms:productCheck:update')">
                  <input class="remark-input-item" type="text" v-model="item.remark" placeholder="请输入备注" />
                </view>

                <view class="detail-toggle-row">
                  <view class="detail-toggle-btn" @click="toggleItemDetail(index)">
                    <text class="detail-toggle-text">{{ expandedItems.includes(index) ? '收起明细' : '查看明细' }}</text>
                    <text class="arrow-toggle-text" :class="{'rotate-180': expandedItems.includes(index)}">›</text>
                  </view>
                </view>

                <view class="stock-detail-section" v-if="expandedItems.includes(index) && item.productId">
                  <view class="stock-detail-loading" v-if="loadingStockDetail[index]">
                    <text>加载中...</text>
                  </view>
                  <view class="stock-detail-list" v-else-if="stockDetailData[index] && stockDetailData[index].length > 0">
                    <view class="stock-detail-header">
                      <text class="stock-detail-header-text">所属项目</text>
                      <text class="stock-detail-header-text">账面库存</text>
                      <text class="stock-detail-header-text">实际数量</text>
                      <text class="stock-detail-header-text">差异数量</text>
                    </view>
                    <view class="stock-detail-item" v-for="(stock, sIndex) in stockDetailData[index]" :key="sIndex">
                      <view class="stock-detail-project">
                        <text class="stock-detail-project-name">{{ !stock.projectId || stock.projectId === 0 ? '未分配' : stock.projectName }}</text>
                      </view>
                      <view class="stock-detail-qty stock-detail-qty-readonly">
                        <text class="stock-detail-qty-value">{{ stock.stockQty || 0 }}</text>
                      </view>
                      <view class="stock-detail-qty stock-detail-qty-input">
                        <view class="qty-stepper" v-if="hasPermission('wms:productCheck:update')">
                          <view class="qty-btn qty-btn-minus" @click="decrementStockQty(item, index, sIndex)" :class="{ 'qty-btn-disabled': !hasPermission('wms:productCheck:update') }">
                            <text class="qty-btn-text">−</text>
                          </view>
                        </view>
                        <input class="stock-detail-input" type="digit" :value="stock.actualQty" @input="onStockActualQtyInput(item, index, sIndex, $event)" :disabled="!hasPermission('wms:productCheck:update')" />
                        <view class="qty-stepper" v-if="hasPermission('wms:productCheck:update')">
                          <view class="qty-btn qty-btn-plus" @click="incrementStockQty(item, index, sIndex)" :class="{ 'qty-btn-disabled': !hasPermission('wms:productCheck:update') }">
                            <text class="qty-btn-text">+</text>
                          </view>
                        </view>
                      </view>
                      <view class="stock-detail-qty">
                        <text 
                          class="stock-detail-qty-value" 
                          :class="{
                            'diff-positive': stock.diffQty > 0,
                            'diff-negative': stock.diffQty < 0,
                            'diff-normal': stock.diffQty == 0
                          }"
                        >{{ getStockDiffText(stock) }}</text>
                      </view>

                    </view>
                  </view>
                  <view class="stock-detail-empty" v-else>
                    <text>暂无数据</text>
                  </view>
                </view>
              </view>
            </view>

            <view class="empty-products" v-if="formData.items && formData.items.length === 0">
              <view class="empty-icon-wrapper">
                <text class="empty-icon-text">📦</text>
              </view>
              <text class="empty-text">点击下方添加产品</text>
            </view>

            <view class="add-product-btn" @click="handleAddProduct" v-if="hasPermission('wms:productCheck:update')">
              <text class="add-icon-text">+</text>
              <text>添加产品</text>
            </view>
          </view>
        </view>

        <view class="bottom-spacer"></view>
      </view>
    </scroll-view>

    <view class="footer-bar" v-if="hasPermission('wms:productCheck:update')">
      <view class="action-btn-group">
        <view class="btn-save" hover-class="btn-save-hover" @click="handleSave">
          <text class="btn-save-text">保存草稿</text>
        </view>
        <view class="btn-confirm" hover-class="btn-confirm-hover" @click="handleConfirm" v-if="hasPermission('wms:productCheck:confirm')">
          <text class="btn-confirm-icon">✓</text>
          <text class="btn-confirm-text">确认提交</text>
        </view>
      </view>
    </view>

    <view class="modal-mask" v-if="showProductModal" @click="closeProductModal"></view>
    <view class="modal-body product-picker-modal" v-if="showProductModal">
      <view class="modal-header">
        <text class="modal-title">选择产品</text>
        <view class="modal-close" @click="closeProductModal">
          <svg class="icon-sm" fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
            <path d="M6 18L18 6M6 6l12 12" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
          </svg>
        </view>
      </view>
      <view class="search-box">
        <input class="modal-search-input" v-model="productSearchKeyword" placeholder="输入产品名称搜索" />
      </view>
      <scroll-view scroll-y class="modal-scroll">
        <view class="product-option" v-for="(product, pIndex) in filteredProducts" :key="product.id" @click="selectProduct(pIndex)">
          <view class="option-info">
            <text class="option-name">{{ product.name }}</text>
            <view class="option-specs" v-if="product.spec1 || product.spec2 || product.spec3">
              <text class="option-spec" v-if="product.spec1">{{ product.spec1 }}</text>
              <text class="option-spec" v-if="product.spec2">{{ product.spec2 }}</text>
              <text class="option-spec" v-if="product.spec3">{{ product.spec3 }}</text>
            </view>
          </view>
          <text class="option-arrow">›</text>
        </view>
      </scroll-view>
    </view>
  </view>
</template>

<script>
import { getProductCheck, createProductCheck, updateProductCheck, confirmProductCheck } from '@/api/wms/productCheck'
import { getProductSimpleList, getProductStockDetail } from '@/api/wms/product'
import { hasPerm } from '@/utils/permission.js'
import store from '@/store/index.js'

export default {
  data() {
    return {
      id: null,
      isEdit: false,
      checkStatus: null,
      productOptions: [],
      showProductModal: false,
      productSearchKeyword: '',
      currentEditIndex: -1,
      expandedItems: [],
      stockDetailData: {},
      loadingStockDetail: {},
      formData: {
        checkNo: '',
        checkDate: '',
        creatorName: '',
        remark: '',
        items: []
      }
    }
  },
  computed: {
    filteredProducts() {
      if (!this.productSearchKeyword) return this.productOptions
      const keyword = this.productSearchKeyword.toLowerCase()
      return this.productOptions.filter(p =>
        p.name.toLowerCase().includes(keyword)
      )
    }
  },
  onLoad(options) {
    if (options.id) {
      this.id = parseInt(options.id)
      this.isEdit = true
      this.loadData()
    } else {
      this.initForm()
    }
    this.loadProducts()
    this.loadUserInfo()
  },
  methods: {
    goBack() {
      uni.navigateBack()
    },
    hasPermission(permission) {
      if (permission === 'wms:productCheck:update') {
        if (!this.id) {
          return hasPerm('wms:productCheck:create')
        }
        return this.checkStatus === 0 && hasPerm('wms:productCheck:update')
      }
      return hasPerm(permission)
    },
    initForm() {
      this.checkStatus = 0
      const now = new Date()
      const hours = String(now.getHours()).padStart(2, '0')
      const minutes = String(now.getMinutes()).padStart(2, '0')
      const seconds = String(now.getSeconds()).padStart(2, '0')
      this.formData.checkDate = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')} ${hours}:${minutes}:${seconds}`
      this.formData.remark = ''
      this.formData.items = []
    },
    loadUserInfo() {
      const userInfo = store.getters?.userInfo
      if (userInfo) {
        this.formData.creatorName = userInfo.nickname || userInfo.name || '未知'
      }
    },
    async loadProducts() {
      try {
        const res = await getProductSimpleList()
        const data = res.data || res
        this.productOptions = Array.isArray(data) ? data : []
      } catch (error) {
        console.error('加载产品失败:', error)
        uni.showToast({ title: '加载产品失败', icon: 'none' })
      }
    },
    async loadData() {
      try {
        uni.showLoading({ title: '加载中...' })
        const res = await getProductCheck(this.id)
        const data = res.data || res
        this.checkStatus = data.bizStatus
        this.formData = {
          checkNo: data.checkNo,
          checkDate: data.checkDate ? this.formatDate(data.checkDate) : '',
          creatorName: data.creatorName,
          remark: data.remark || '',
          items: (data.items || []).map((item, index) => ({
            productId: item.productId,
            productName: item.productName,
            spec1: item.spec1,
            spec2: item.spec2,
            spec3: item.spec3,
            unitName: item.unitName,
            bookQty: item.bookQty || 0,
            actualQty: item.actualQty || 0,
            remark: item.remark || '',
            diffQty: (item.actualQty || 0) - (item.bookQty || 0),
            stockDetails: item.stockDetails || []
          }))
        }
        this.expandedItems = []
      } catch (error) {
        console.error('加载失败:', error)
        uni.showToast({ title: '加载失败', icon: 'none' })
      } finally {
        uni.hideLoading()
      }
    },
    formatDate(date) {
      if (!date) return ''
      const d = new Date(date)
      const hours = String(d.getHours()).padStart(2, '0')
      const minutes = String(d.getMinutes()).padStart(2, '0')
      const seconds = String(d.getSeconds()).padStart(2, '0')
      return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${hours}:${minutes}:${seconds}`
    },
    onDateChange(e) {
      const date = e.detail.value
      const now = new Date()
      const hours = String(now.getHours()).padStart(2, '0')
      const minutes = String(now.getMinutes()).padStart(2, '0')
      const seconds = String(now.getSeconds()).padStart(2, '0')
      this.formData.checkDate = `${date} ${hours}:${minutes}:${seconds}`
    },
    async handleAddProduct() {
      if (this.productOptions.length === 0) {
        uni.showToast({ title: '暂无可用产品', icon: 'none' })
        return
      }
      const selectedProductIds = this.formData.items.map(item => item.productId).filter(id => id)
      const availableProducts = this.productOptions.filter(p => !selectedProductIds.includes(p.id))
      if (availableProducts.length === 0) {
        uni.showToast({ title: '所有产品已添加', icon: 'none' })
        return
      }
      this.currentEditIndex = this.formData.items.length
      this.formData.items.push({
        productId: null,
        productName: '',
        spec1: '',
        spec2: '',
        spec3: '',
        unitName: '',
        bookQty: 0,
        actualQty: 0,
        remark: '',
        diffQty: 0
      })
      this.showProductModal = true
    },
    closeProductModal() {
      this.showProductModal = false
      if (this.currentEditIndex >= 0 && this.formData.items[this.currentEditIndex] && !this.formData.items[this.currentEditIndex].productId) {
        this.formData.items.splice(this.currentEditIndex, 1)
      }
      this.currentEditIndex = -1
    },
    selectProduct(pIndex) {
      const product = this.productOptions[pIndex]
      const isDuplicate = this.formData.items.some((item, idx) => {
        return item.productId === product.id && idx !== this.currentEditIndex
      })
      if (isDuplicate) {
        uni.showToast({ title: '该产品已添加，请勿重复添加', icon: 'none' })
        return
      }
      if (this.currentEditIndex >= 0) {
        this.formData.items[this.currentEditIndex] = {
          productId: product.id,
          productName: product.name,
          spec1: product.spec1 || '',
          spec2: product.spec2 || '',
          spec3: product.spec3 || '',
          unitName: product.unitName || '',
          bookQty: product.stockQty || 0,
          actualQty: product.stockQty || 0,
          remark: '',
          diffQty: 0
        }
        this.showProductModal = false
        this.currentEditIndex = -1
        uni.showToast({ title: '添加成功', icon: 'success' })
      }
    },
    onActualQtyInput(item, index) {
      const actualQty = parseFloat(item.actualQty) || 0
      const bookQty = parseFloat(item.bookQty) || 0
      const diffQty = actualQty - bookQty
      this.$set(this.formData.items, index, { ...item, diffQty })
    },
    getItemActualQty(item, index) {
      const stockList = this.stockDetailData[index]
      if (!stockList || !Array.isArray(stockList) || stockList.length === 0) {
        return item.actualQty || 0
      }
      const total = stockList.reduce((sum, stock) => sum + (parseFloat(stock.actualQty) || 0), 0)
      return total
    },
    onStockActualQtyInput(item, index, sIndex, event) {
      const value = event.detail.value
      const stockList = this.stockDetailData[index]
      if (stockList && stockList[sIndex]) {
        stockList[sIndex].actualQty = parseFloat(value) || 0
        this.$set(this.stockDetailData, index, [...stockList])
      }
      this.updateItemDiff(item, index)
    },
    updateItemDiff(item, index) {
      const stockList = this.stockDetailData[index]
      if (!stockList || !Array.isArray(stockList) || stockList.length === 0) {
        return
      }
      const totalActualQty = stockList.reduce((sum, stock) => sum + (parseFloat(stock.actualQty) || 0), 0)
      const bookQty = parseFloat(item.bookQty) || 0
      const diffQty = totalActualQty - bookQty
      this.$set(this.formData.items, index, { ...item, actualQty: totalActualQty, diffQty })
    },
    getStockDiffText(stock) {
      const diff = (parseFloat(stock.actualQty) || 0) - (parseFloat(stock.stockQty) || 0)
      if (diff > 0) return `+${diff.toFixed(2)}`
      return diff.toFixed(2)
    },
    getStockDiffClass(stock) {
      const diff = (parseFloat(stock.actualQty) || 0) - (parseFloat(stock.stockQty) || 0)
      if (diff > 0) return 'diff-positive'
      if (diff < 0) return 'diff-negative'
      return 'diff-zero'
    },
    incrementStockQty(item, index, sIndex) {
      if (!this.hasPermission('wms:productCheck:update')) return
      const stockList = this.stockDetailData[index]
      if (stockList && stockList[sIndex]) {
        stockList[sIndex].actualQty = (parseFloat(stockList[sIndex].actualQty) || 0) + 1
        this.$set(this.stockDetailData, index, [...stockList])
        this.updateItemDiff(item, index)
      }
    },
    decrementStockQty(item, index, sIndex) {
      if (!this.hasPermission('wms:productCheck:update')) return
      const stockList = this.stockDetailData[index]
      if (stockList && stockList[sIndex]) {
        const current = parseFloat(stockList[sIndex].actualQty) || 0
        if (current > 0) {
          stockList[sIndex].actualQty = current - 1
          this.$set(this.stockDetailData, index, [...stockList])
          this.updateItemDiff(item, index)
        }
      }
    },
    getDiffClass(diff) {
      if (diff > 0) return 'diff-positive'
      if (diff < 0) return 'diff-negative'
      return 'diff-zero'
    },
    handleDeleteItem(index) {
      uni.showModal({
        title: '提示',
        content: '确定要删除该产品吗？',
        success: (res) => {
          if (res.confirm) {
            this.formData.items.splice(index, 1)
            this.expandedItems = this.expandedItems.filter(i => i !== index)
            delete this.stockDetailData[index]
            delete this.loadingStockDetail[index]
          }
        }
      })
    },
    async toggleItemDetail(index) {
      const item = this.formData.items[index]
      if (!item?.productId) {
        uni.showToast({ title: '请先选择产品', icon: 'none' })
        return
      }

      const idx = this.expandedItems.indexOf(index)
      if (idx >= 0) {
        this.expandedItems.splice(idx, 1)
      } else {
        this.expandedItems.push(index)
        if (!this.stockDetailData[index]) {
          if (item.stockDetails && item.stockDetails.length > 0) {
            this.$set(this.stockDetailData, index, item.stockDetails)
          } else {
            this.$set(this.loadingStockDetail, index, true)
            try {
              const res = await getProductStockDetail(item.productId)
              const data = res.data || res
              const stockList = (data || []).map(stock => ({
                ...stock,
                actualQty: stock.actualQty !== undefined ? stock.actualQty : (stock.stockQty || 0)
              }))
              this.$set(this.stockDetailData, index, stockList)
            } catch (error) {
              console.error('加载库存明细失败:', error)
              this.$set(this.stockDetailData, index, [])
            } finally {
              this.$set(this.loadingStockDetail, index, false)
            }
          }
        }
      }
    },
    async handleSave() {
      await this.submitForm(false)
    },
    async handleConfirm() {
      await this.submitForm(true)
    },
    async submitForm(confirm) {
      if (!this.formData.checkDate) {
        uni.showToast({ title: '请选择盘点日期', icon: 'none' })
        return
      }
      if (!this.formData.items || this.formData.items.length === 0) {
        uni.showToast({ title: '请添加盘点产品', icon: 'none' })
        return
      }
      for (let i = 0; i < this.formData.items.length; i++) {
        const item = this.formData.items[i]
        if (!item.productId) {
          uni.showToast({ title: `第${i + 1}行请选择产品`, icon: 'none' })
          return
        }
        if (item.actualQty < 0) {
          uni.showToast({ title: `第${i + 1}行实际数量必须大于等于0`, icon: 'none' })
          return
        }
      }
      try {
        uni.showLoading({ title: '提交中...' })
        const data = {
          checkDate: this.formData.checkDate,
          remark: this.formData.remark || '',
          items: this.formData.items.map((item, index) => {
            const stockList = this.stockDetailData[index]
            const stockDetails = (stockList && Array.isArray(stockList)) ? stockList.map(stock => ({
              projectId: stock.projectId,
              projectName: stock.projectName || '',
              stockQty: stock.stockQty || 0,
              actualQty: stock.actualQty || 0
            })) : []
            return {
              productId: item.productId,
              bookQty: item.bookQty || 0,
              actualQty: item.actualQty,
              remark: item.remark || '',
              stockDetails: stockDetails
            }
          })
        }
        if (this.id) {
          data.id = this.id
          await updateProductCheck(data)
        } else {
          const res = await createProductCheck(data)
          data.id = res?.data || res
        }
        if (confirm) {
          await confirmProductCheck(data.id)
          uni.showToast({ title: '确认成功', icon: 'success' })
        } else {
          uni.showToast({ title: '提交成功', icon: 'success' })
        }
        setTimeout(() => uni.navigateBack(), 1500)
      } catch (error) {
        console.error('提交失败:', error)
        uni.showToast({ title: '提交失败', icon: 'none' })
      } finally {
        uni.hideLoading()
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
.icon-md { width: 48rpx; height: 48rpx; }
.empty-icon-text { font-size: 80rpx; line-height: 1; }
.add-icon-text { font-size: 36rpx; color: #2563eb; line-height: 1; font-weight: 600; }
.btn-confirm-icon { font-size: 36rpx; color: #ffffff; line-height: 1; }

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
  font-size: 36rpx;
  font-weight: 800;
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
.indicator-violet { background: linear-gradient(180deg, #7c3aed, #a78bfa); }

.section-title {
  font-size: 28rpx;
  font-weight: 700;
  color: #1e293b;
}

.item-count-badge {
  margin-left: auto;
  padding: 4rpx 16rpx;
  background: linear-gradient(135deg, #0ea5e9, #2563eb);
  border-radius: 999rpx;
}

.item-count-badge text {
  font-size: 22rpx;
  font-weight: 600;
  color: #ffffff;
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

.required {
  color: #ef4444;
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

.input-disabled-box {
  background-color: #f1f5f9;
  border-color: #f1f5f9;
}

.input-text {
  font-size: 28rpx;
  color: #94a3b8;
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

.picker-placeholder-text {
  color: #94a3b8;
}

.product-list {
  margin-bottom: 20rpx;
}

.product-item {
  background-color: #f8fafc;
  border: 1rpx solid #e2e8f0;
  border-radius: 16rpx;
  padding: 20rpx;
  margin-bottom: 12rpx;
}

.product-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 16rpx;
}

.product-info {
  flex: 1;
}

.product-name {
  font-size: 28rpx;
  font-weight: 600;
  color: #1e293b;
  display: block;
  margin-bottom: 8rpx;
}

.spec-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8rpx;
}

.spec-tag {
  padding: 4rpx 12rpx;
  background-color: #e2e8f0;
  border-radius: 8rpx;
  font-size: 22rpx;
  color: #64748b;
}

.product-actions {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.delete-btn {
  width: 48rpx;
  height: 48rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #fee2e2;
  border-radius: 50%;
}

.delete-btn svg {
  color: #ef4444;
}

.quantity-row {
  display: flex;
  gap: 16rpx;
}

.quantity-item {
  flex: 1;
  text-align: center;
}

.quantity-label {
  display: block;
  font-size: 22rpx;
  color: #94a3b8;
  margin-bottom: 8rpx;
}

.quantity-value {
  font-size: 32rpx;
  font-weight: 700;
  color: #1e293b;
}

.quantity-input {
  font-size: 32rpx;
  font-weight: 700;
  color: #1e293b;
  height: 60rpx;
  line-height: 60rpx;
  border: 2rpx solid #e2e8f0;
  border-radius: 12rpx;
  padding: 0 16rpx;
  background-color: #ffffff;
  text-align: center;
}

.quantity-input:disabled {
  background-color: #f8fafc;
  color: #94a3b8;
}

.diff-positive { color: #22c55e; }
.diff-negative { color: #ef4444; }
.diff-zero { color: #64748b; }

.remark-row {
  margin-top: 16rpx;
}

.remark-input-item {
  width: 100%;
  height: 64rpx;
  background-color: #ffffff;
  border: 1rpx solid #e2e8f0;
  border-radius: 12rpx;
  padding: 0 16rpx;
  font-size: 26rpx;
  color: #1e293b;
  box-sizing: border-box;
}

.empty-products {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 48rpx 0;
}

.empty-icon-wrapper {
  width: 96rpx;
  height: 96rpx;
  background-color: #f1f5f9;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 16rpx;
}

.empty-text {
  font-size: 26rpx;
  color: #94a3b8;
}

.add-product-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  padding: 20rpx;
  border: 2rpx dashed #e2e8f0;
  border-radius: 16rpx;
  background-color: #f8fafc;
}

.add-product-btn text {
  font-size: 28rpx;
  font-weight: 600;
  color: #2563eb;
}

.add-product-btn svg {
  color: #2563eb;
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

.action-btn-group {
  display: flex;
  gap: 20rpx;
}

.btn-save {
  flex: 1;
  height: 88rpx;
  background-color: #f1f5f9;
  border-radius: 44rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.btn-save-hover {
  opacity: 0.8;
}

.btn-save-text {
  font-size: 30rpx;
  font-weight: 700;
  color: #64748b;
}

.btn-confirm {
  flex: 1;
  height: 88rpx;
  background: linear-gradient(135deg, #0ea5e9, #2563eb);
  border-radius: 44rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
}

.btn-confirm-hover {
  opacity: 0.85;
  transform: scale(0.98);
}

.btn-confirm-text {
  font-size: 30rpx;
  font-weight: 700;
  color: #ffffff;
}

.btn-confirm svg {
  color: #ffffff;
}

.modal-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  backdrop-filter: blur(4px);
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
}

.modal-scroll {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
}

.no-result {
  padding: 100rpx 0;
  text-align: center;
  color: #94a3b8;
  font-size: 28rpx;
}

.modal-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 28rpx;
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
}

.modal-close svg {
  color: #64748b;
}

.modal-content {
  flex: 1;
  padding: 16rpx 28rpx;
  padding-bottom: calc(28rpx + env(safe-area-inset-bottom));
}

.product-option {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx;
  border-bottom: 1rpx solid #f1f5f9;
}

.product-option:last-child {
  border-bottom: none;
}

.option-info {
  flex: 1;
}

.option-name {
  font-size: 28rpx;
  font-weight: 600;
  color: #1e293b;
  display: block;
  margin-bottom: 8rpx;
}

.option-specs {
  display: flex;
  gap: 8rpx;
}

.option-spec {
  padding: 4rpx 12rpx;
  background-color: #f1f5f9;
  border-radius: 8rpx;
  font-size: 22rpx;
  color: #64748b;
}

.icon-arrow {
  width: 32rpx;
  height: 32rpx;
}

.option-arrow {
  font-size: 40rpx;
  color: #94a3b8;
  line-height: 1;
}

.rotate-180 {
  transform: rotate(180deg);
}

.detail-toggle-row {
  padding: 16rpx 0;
  border-top: 1rpx solid #f1f5f9;
}

.detail-toggle-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 12rpx;
  background-color: #f8fafc;
  border-radius: 8rpx;
}

.detail-toggle-text {
  font-size: 24rpx;
  color: #3b82f6;
  margin-right: 8rpx;
}

.arrow-toggle-text {
  font-size: 28rpx;
  color: #3b82f6;
  line-height: 1;
  transition: transform 0.2s;
}

.arrow-toggle-text.rotate-180 {
  transform: rotate(90deg);
}

.stock-detail-section {
  padding: 16rpx;
  background-color: #f8fafc;
  border-radius: 8rpx;
  margin-top: 12rpx;
}

.stock-detail-loading,
.stock-detail-empty {
  text-align: center;
  padding: 24rpx;
  color: #94a3b8;
  font-size: 24rpx;
}

.stock-detail-list {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.stock-detail-header {
  display: flex;
  justify-content: space-between;
  padding: 8rpx 16rpx;
  background-color: #f1f5f9;
  border-radius: 8rpx;
}

.stock-detail-header-text {
  font-size: 22rpx;
  color: #64748b;
  font-weight: 600;
  text-align: center;
}

.stock-detail-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16rpx;
  background-color: #ffffff;
  border-radius: 8rpx;
  border: 1rpx solid #e2e8f0;
}

.stock-detail-project {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.stock-detail-project-name {
  font-size: 24rpx;
  color: #1e293b;
}

.stock-detail-project-code {
  font-size: 22rpx;
  color: #94a3b8;
  margin-top: 4rpx;
}

.stock-detail-qty {
  display: flex;
  align-items: baseline;
  justify-content: center;
  min-width: 120rpx;
}

.stock-detail-qty-readonly {
  padding-right: 20rpx;
}

.stock-detail-qty-input {
  justify-content: center;
}

.stock-detail-qty-value {
  font-size: 26rpx;
  font-weight: bold;
  color: #3b82f6;
}

.stock-detail-unit {
  font-size: 22rpx;
  color: #64748b;
  margin-left: 8rpx;
}

.stock-detail-input {
  width: 100rpx;
  height: 52rpx;
  font-size: 26rpx;
  font-weight: bold;
  color: #1e293b;
  text-align: center;
  border: 1rpx solid #e2e8f0;
  border-radius: 8rpx;
  padding: 0 8rpx;
  background-color: #ffffff;
}

.stock-detail-input:disabled {
  background-color: #f8fafc;
  color: #94a3b8;
}

.diff-positive { color: #22c55e; }
.diff-negative { color: #ef4444; }
.diff-zero { color: #64748b; }

.quantity-value-bold { font-weight: 700; }

.qty-stepper {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
}

.qty-btn {
  width: 44rpx;
  height: 44rpx;
  border-radius: 50%;
  background-color: #3b82f6;
  display: flex;
  align-items: center;
  justify-content: center;
}

.qty-btn-minus {
  background-color: #f1f5f9;
  border: 1rpx solid #e2e8f0;
}

.qty-btn-plus {
  background-color: #3b82f6;
}

.qty-btn-text {
  font-size: 28rpx;
  font-weight: bold;
  color: #ffffff;
  line-height: 1;
}

.qty-btn-minus .qty-btn-text {
  color: #64748b;
}

.qty-btn-disabled {
  opacity: 0.5;
}

.qty-value {
  font-size: 26rpx;
  font-weight: bold;
  color: #1e293b;
  min-width: 60rpx;
  text-align: center;
}
</style>
