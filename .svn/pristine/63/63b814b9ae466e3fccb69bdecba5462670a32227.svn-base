<template>
  <view class="container">
    <!-- Header Section -->
    <view class="header">
      <view class="header-top">
        <text class="title">出库申请</text>
      </view>
    </view>

    <!-- Form Section -->
    <scroll-view class="form-container" scroll-y>
      <!-- Project Info -->
      <view class="section-card">
        <view class="section-title">
          <text class="title-text">项目信息</text>
        </view>
        <view class="form-item">
          <text class="form-label">项目名称</text>
          <text class="form-value">{{ projectName }}</text>
        </view>
        <view class="form-item">
          <text class="form-label">项目编号</text>
          <text class="form-value">{{ projectCode }}</text>
        </view>
      </view>

      <!-- Out Info -->
      <view class="section-card">
        <view class="section-title">
          <text class="title-text">出库信息</text>
        </view>
        <view class="form-item">
          <text class="form-label">出库类型</text>
          <picker :value="outTypeIndex" :range="outTypeOptions" @change="onOutTypeChange">
            <view class="picker-value">
              <text>{{ outTypeOptions[outTypeIndex] || '请选择' }}</text>
              <uni-icons type="right" size="14" color="#94a3b8"></uni-icons>
            </view>
          </picker>
        </view>
        <view class="form-item">
          <text class="form-label">申请时间</text>
          <picker mode="date" :value="applyDate" @change="onDateChange">
            <view class="picker-value">
              <text>{{ applyDate || '请选择' }}</text>
              <uni-icons type="right" size="14" color="#94a3b8"></uni-icons>
            </view>
          </picker>
        </view>
      </view>

      <!-- Product Items -->
      <view class="section-card">
        <view class="section-title">
          <text class="title-text">出库明细</text>
          <view class="add-btn" @click="handleAddItem">
            <uni-icons type="plus" size="12" color="#135bec"></uni-icons>
            <text class="add-text">添加产品</text>
          </view>
        </view>

        <view class="product-item" v-for="(item, index) in items" :key="index">
          <view class="product-header">
            <text class="product-title">产品 {{ index + 1 }}</text>
            <view class="delete-btn" @click="handleRemoveItem(index)">
              <uni-icons type="trash" size="14" color="#f43f5e"></uni-icons>
            </view>
          </view>
          <view class="form-item">
            <text class="form-label">产品</text>
            <picker :value="item.productIndex" :range="productOptions" :range-key="'name'" @change="(e) => onProductChange(e, index)">
              <view class="picker-value">
                <text>{{ item.productName || '请选择' }}</text>
                <uni-icons type="right" size="14" color="#94a3b8"></uni-icons>
              </view>
            </picker>
          </view>
          <view class="form-item">
            <text class="form-label">申请数量</text>
            <input 
              class="form-input" 
              type="digit" 
              v-model="item.applyQty" 
              placeholder="请输入数量"
              @input="(e) => onQtyInput(e, index)"
            />
          </view>
          <view class="form-item">
            <text class="form-label">备注</text>
            <input 
              class="form-input" 
              v-model="item.remark" 
              placeholder="请输入备注（选填）"
            />
          </view>
        </view>

        <view class="empty-items" v-if="items.length === 0">
          <text class="empty-text">暂无出库明细，请点击上方"添加产品"按钮</text>
        </view>
      </view>

      <!-- Remark -->
      <view class="section-card">
        <view class="section-title">
          <text class="title-text">备注</text>
        </view>
        <textarea 
          class="remark-textarea" 
          v-model="remark" 
          placeholder="请输入备注信息（选填）"
          :auto-height="true"
        />
      </view>

      <!-- Submit Button -->
      <view class="submit-section">
        <view class="submit-btn" @click="handleSubmit">
          <text class="submit-text">提交申请</text>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script>
import { getProductSimpleList } from '@/api/wms/product.js'
import { createProductOut } from '@/api/wms/productOut.js'

export default {
  data() {
    return {
      projectId: null,
      projectName: '',
      projectCode: '',
      outType: 1,
      outTypeIndex: 0,
      outTypeOptions: ['项目出库', '其他出库'],
      applyDate: '',
      remark: '',
      items: [],
      productList: [],
      productOptions: []
    }
  },
  onLoad(options) {
    if (options.projectId) {
      this.projectId = parseInt(options.projectId)
    }
    if (options.projectName) {
      this.projectName = decodeURIComponent(options.projectName)
    }
    if (options.projectCode) {
      this.projectCode = decodeURIComponent(options.projectCode)
    }
    this.applyDate = this.getCurrentDate()
    this.loadProductList()
  },
  methods: {
    async loadProductList() {
      try {
        const res = await getProductSimpleList()
        const list = res.data || res || []
        this.productList = list
        this.productOptions = list.map(item => ({
          id: item.id,
          name: item.name
        }))
      } catch (error) {
        console.error('加载产品列表失败:', error)
        uni.showToast({
          title: '加载产品失败',
          icon: 'none'
        })
      }
    },
    
    onOutTypeChange(e) {
      this.outTypeIndex = e.detail.value
      this.outType = this.outTypeIndex + 1
    },
    
    onDateChange(e) {
      this.applyDate = e.detail.value
    },
    
    onProductChange(e, index) {
      const productIndex = e.detail.value
      const product = this.productList[productIndex]
      if (product) {
        this.items[index].productId = product.id
        this.items[index].productName = product.name
        this.items[index].productIndex = productIndex
      }
    },
    
    onQtyInput(e, index) {
      this.items[index].applyQty = e.detail.value
    },
    
    handleAddItem() {
      this.items.push({
        productId: null,
        productName: '',
        productIndex: 0,
        applyQty: '',
        remark: ''
      })
    },
    
    handleRemoveItem(index) {
      this.items.splice(index, 1)
    },
    
    getCurrentDate() {
      const now = new Date()
      const year = now.getFullYear()
      const month = String(now.getMonth() + 1).padStart(2, '0')
      const day = String(now.getDate()).padStart(2, '0')
      return `${year}-${month}-${day}`
    },
    
    async handleSubmit() {
      if (!this.projectId) {
        uni.showToast({ title: '请选择项目', icon: 'none' })
        return
      }
      
      if (this.items.length === 0) {
        uni.showToast({ title: '请添加出库明细', icon: 'none' })
        return
      }
      
      for (let i = 0; i < this.items.length; i++) {
        const item = this.items[i]
        if (!item.productId) {
          uni.showToast({ title: `第${i + 1}行请选择产品`, icon: 'none' })
          return
        }
        if (!item.applyQty || parseFloat(item.applyQty) <= 0) {
          uni.showToast({ title: `第${i + 1}行请输入有效数量`, icon: 'none' })
          return
        }
      }
      
      try {
        const applyTime = this.applyDate + ' 00:00:00'
        const data = {
          projectId: this.projectId,
          outType: this.outType,
          applyTime: new Date(applyTime).getTime(),
          remark: this.remark,
          items: this.items.map(item => ({
            productId: item.productId,
            applyQty: parseFloat(item.applyQty),
            remark: item.remark
          }))
        }
        
        await createProductOut(data)
        uni.showToast({
          title: '提交成功',
          icon: 'success'
        })
        
        setTimeout(() => {
          uni.navigateBack()
        }, 1500)
      } catch (error) {
        console.error('提交失败:', error)
        uni.showToast({
          title: '提交失败',
          icon: 'none'
        })
      }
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
  padding: 40rpx 32rpx 32rpx;
  box-shadow: 0 1px 2px 0 rgba(0, 0, 0, 0.05);
  position: sticky;
  top: 0;
  z-index: 50;
}

.header-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title {
  font-size: 40rpx;
  font-weight: 700;
  color: #1e293b;
}

.form-container {
  flex: 1;
  padding: 32rpx;
}

.section-card {
  background-color: #ffffff;
  border-radius: 16rpx;
  padding: 32rpx;
  margin-bottom: 24rpx;
  box-shadow: 0 1px 2px 0 rgba(0, 0, 0, 0.05);
}

.section-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24rpx;
  padding-bottom: 16rpx;
  border-bottom: 1px solid #f1f5f9;
  
  .title-text {
    font-size: 32rpx;
    font-weight: 600;
    color: #1e293b;
  }
  
  .add-btn {
    display: flex;
    align-items: center;
    padding: 8rpx 16rpx;
    background-color: #eff6ff;
    border-radius: 8rpx;
    
    .add-text {
      font-size: 24rpx;
      color: #135bec;
      margin-left: 8rpx;
    }
  }
}

.form-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16rpx 0;
  border-bottom: 1px solid #f8fafc;
  
  &:last-child {
    border-bottom: none;
  }
  
  .form-label {
    font-size: 28rpx;
    color: #64748b;
    flex-shrink: 0;
  }
  
  .form-value {
    font-size: 28rpx;
    color: #1e293b;
    text-align: right;
  }
  
  .picker-value {
    display: flex;
    align-items: center;
    justify-content: flex-end;
    font-size: 28rpx;
    color: #1e293b;
    
    text {
      margin-right: 8rpx;
    }
  }
  
  .form-input {
    flex: 1;
    font-size: 28rpx;
    color: #1e293b;
    text-align: right;
  }
}

.product-item {
  background-color: #f8fafc;
  border-radius: 12rpx;
  padding: 24rpx;
  margin-bottom: 16rpx;
  
  &:last-child {
    margin-bottom: 0;
  }
  
  .product-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16rpx;
    
    .product-title {
      font-size: 28rpx;
      font-weight: 600;
      color: #1e293b;
    }
    
    .delete-btn {
      padding: 8rpx;
    }
  }
}

.empty-items {
  padding: 48rpx 0;
  text-align: center;
  
  .empty-text {
    font-size: 28rpx;
    color: #94a3b8;
  }
}

.remark-textarea {
  width: 100%;
  min-height: 120rpx;
  font-size: 28rpx;
  color: #1e293b;
  padding: 16rpx;
  background-color: #f8fafc;
  border-radius: 12rpx;
  box-sizing: border-box;
}

.submit-section {
  padding: 32rpx 0 48rpx;
  
  .submit-btn {
    height: 88rpx;
    background: linear-gradient(135deg, #135bec 0%, #3b82f6 100%);
    border-radius: 16rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    
    &:active {
      opacity: 0.9;
      transform: scale(0.98);
    }
    
    .submit-text {
      font-size: 32rpx;
      font-weight: 600;
      color: #ffffff;
    }
  }
}
</style>
