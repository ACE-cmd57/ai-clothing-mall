<template>
  <view class="cart-container">
    <!-- 头部导航栏 - 玻璃效果 -->
    <view class="cart-header glass-effect">
      <view class="header-content">
        <text class="header-title">购物车</text>
        <view class="header-search glass-mini">
          <image class="search-icon" src="/static/images/cart/搜索.png" mode="aspectFit"></image>
          <input 
            class="search-input" 
            type="text" 
            v-model="searchKeyword"
            placeholder="搜索商品"
            @input="handleSearch"
            @confirm="handleSearchConfirm"
          />
          <text class="clear-icon" v-if="searchKeyword" @click="clearSearch">×</text>
        </view>
        <view class="header-edit glass-mini" @click="toggleEdit">
          <text>{{ isEdit ? '完成' : '编辑' }}</text>
        </view>
      </view>
    </view>

    <!-- 购物车列表 -->
    <view class="cart-content" v-if="filteredCartList.length > 0">
      <scroll-view scroll-y class="cart-scroll">
        <view class="cart-item glass-card" v-for="item in filteredCartList" :key="item.cartId">
          <!-- 选择框 - 简化为实心圆 -->
          <view class="item-check" @click="toggleSelect(item)">
            <view class="checkbox-simple" :class="{ checked: item.checked }"></view>
          </view>

          <!-- 商品信息卡片 -->
          <view class="item-content" @click="goToProductDetail(item)">
            <!-- 商品图片 -->
            <view class="item-image">
              <image :src="item.appProduct && item.appProduct.neturl ? item.appProduct.neturl : '/static/logo.png'" mode="aspectFill"></image>
              <!-- 商品角标 -->
              <view class="image-badge" v-if="item.isNew">新品</view>
            </view>

            <!-- 商品详情 -->
            <view class="item-info">
              <view class="info-name">{{ item.appProduct ? item.appProduct.productName : '商品名称' }}</view>
              <view class="info-sku" v-if="item.appProductSku && formatSkuSpec(item.appProductSku)">
                <text class="sku-label">规格</text>
                <text class="sku-value">{{ formatSkuSpec(item.appProductSku) }}</text>
              </view>
              <view class="info-bottom">
                <view class="price-box">
                  <text class="price-symbol">¥</text>
                  <text class="price-value">{{ item.price }}</text>
                </view>
                <!-- 数量控制 -->
                <view class="count-control glass-mini" v-if="!isEdit" @click.stop>
                  <image 
                    class="count-btn-img" 
                    :class="{ disabled: item.count <= 1 }"
                    src="/static/images/cart/减.png" 
                    mode="aspectFit"
                    @click="decreaseCount(item)"
                  ></image>
                  <input 
                    class="count-input" 
                    type="number" 
                    v-model="item.count" 
                    @blur="updateCount(item)"
                    @click.stop
                  />
                  <image 
                    class="count-btn-img" 
                    src="/static/images/cart/加.png" 
                    mode="aspectFit"
                    @click="increaseCount(item)"
                  ></image>
                </view>
              </view>
            </view>
          </view>

          <!-- 删除按钮(编辑模式) -->
          <view class="item-delete" v-if="isEdit" @click="deleteItem(item)">
            <image class="delete-icon" src="/static/images/cart/删除.png" mode="aspectFit"></image>
          </view>
        </view>
      </scroll-view>
    </view>

    <!-- 空购物车 -->
    <view class="cart-empty glass-card" v-else-if="cartList.length === 0">
      <view class="empty-icon">🛒</view>
      <text class="empty-text">购物车空空如也</text>
      <text class="empty-desc">快去挑选心仪的商品吧~</text>
      <view class="empty-btn glass-button" @click="goShopping">
        <text>去逛逛</text>
      </view>
    </view>

    <!-- 搜索无结果 -->
    <view class="cart-empty glass-card" v-else>
      <view class="empty-icon">🔍</view>
      <text class="empty-text">未找到相关商品</text>
      <text class="empty-desc">试试其他关键词吧~</text>
      <view class="empty-btn glass-button" @click="clearSearch">
        <text>清除搜索</text>
      </view>
    </view>

    <!-- 底部结算栏 - 玻璃效果 -->
    <view class="cart-footer glass-effect" v-if="cartList.length > 0">
      <view class="footer-left">
        <view class="all-check" @click="toggleSelectAll">
          <view class="checkbox-simple large" :class="{ checked: isAllChecked }"></view>
          <text class="all-text">全选</text>
        </view>
        <view class="total-info" v-if="!isEdit">
          <view class="total-row">
            <text class="total-label">合计：</text>
            <view class="total-amount">
              <text class="total-symbol">¥</text>
              <text class="total-price">{{ totalAmount }}</text>
            </view>
          </view>
          <text class="total-tip">已选{{ checkedCount }}件商品</text>
        </view>
      </view>
      <view class="footer-right">
        <view class="settle-btn" @click="handleSettle" :class="{ disabled: checkedCount === 0 }">
          <text v-if="!isEdit">去结算({{ checkedCount }})</text>
          <text v-else>删除</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { listCart, updateCart, delCart } from '@/api/app/cart'

export default {
  name: 'Cart',
  data() {
    return {
      cartList: [],
      isEdit: false,
      loading: false,
      searchKeyword: '',
      queryParams: {
        pageNum: 1,
        pageSize: 100
      }
    }
  },
  computed: {
    filteredCartList() {
      if (!this.searchKeyword.trim()) {
        return this.cartList
      }
      const keyword = this.searchKeyword.toLowerCase().trim()
      return this.cartList.filter(item => {
        const productName = item.appProduct?.productName?.toLowerCase() || ''
        const skuSpec = this.formatSkuSpec(item.appProductSku).toLowerCase()
        return productName.includes(keyword) || skuSpec.includes(keyword)
      })
    },
    isAllChecked() {
      return this.filteredCartList.length > 0 && this.filteredCartList.every(item => item.checked)
    },
    checkedCount() {
      return this.filteredCartList.filter(item => item.checked).length
    },
    totalAmount() {
      return this.filteredCartList
        .filter(item => item.checked)
        .reduce((sum, item) => {
          return sum + parseFloat(item.price) * parseInt(item.count)
        }, 0)
        .toFixed(2)
    }
  },
  onShow() {
    this.getCartList()
  },
  methods: {
    getCartList() {
      this.loading = true
      listCart(this.queryParams).then(response => {
        this.cartList = (response.rows || []).map(item => ({
          ...item,
          checked: false,
          amount: (parseFloat(item.price) * parseInt(item.count)).toFixed(2)
        }))
        this.loading = false
      }).catch(() => {
        this.loading = false
      })
    },
    handleSearch(e) {
      this.searchKeyword = e.detail.value
    },
    handleSearchConfirm() {
      console.log('搜索:', this.searchKeyword)
    },
    clearSearch() {
      this.searchKeyword = ''
    },
    toggleEdit() {
      this.isEdit = !this.isEdit
      if (!this.isEdit) {
        this.cartList.forEach(item => {
          item.checked = false
        })
      }
    },
    toggleSelect(item) {
      item.checked = !item.checked
      this.$forceUpdate()
    },
    toggleSelectAll() {
      const checked = !this.isAllChecked
      this.filteredCartList.forEach(item => {
        item.checked = checked
      })
      this.$forceUpdate()
    },
    decreaseCount(item) {
      if (item.count <= 1) {
        return
      }
      item.count--
      item.amount = (parseFloat(item.price) * parseInt(item.count)).toFixed(2)
      this.updateCartItem(item)
    },
    increaseCount(item) {
      item.count++
      item.amount = (parseFloat(item.price) * parseInt(item.count)).toFixed(2)
      this.updateCartItem(item)
    },
    updateCount(item) {
      let count = parseInt(item.count)
      if (isNaN(count) || count < 1) {
        count = 1
      }
      item.count = count
      item.amount = (parseFloat(item.price) * parseInt(item.count)).toFixed(2)
      this.$forceUpdate()
      this.updateCartItem(item)
    },
    updateCartItem(item) {
      const data = {
        cartId: item.cartId,
        count: item.count,
        amount: item.amount
      }
      updateCart(data).then(() => {
        // 更新成功
      }).catch(() => {
        uni.showToast({
          title: '更新失败',
          icon: 'none'
        })
        this.getCartList()
      })
    },
    deleteItem(item) {
      uni.showModal({
        title: '提示',
        content: '确定要删除该商品吗?',
        success: (res) => {
          if (res.confirm) {
            this.deleteCartItems([item.cartId])
          }
        }
      })
    },
    deleteCartItems(cartIds) {
      const promises = cartIds.map(id => delCart(id))
      Promise.all(promises).then(() => {
        uni.showToast({
          title: '删除成功',
          icon: 'success'
        })
        this.getCartList()
      }).catch(() => {
        uni.showToast({
          title: '删除失败',
          icon: 'none'
        })
      })
    },
    handleSettle() {
      const checkedItems = this.filteredCartList.filter(item => item.checked)
      if (checkedItems.length === 0) {
        uni.showToast({
          title: this.isEdit ? '请选择要删除的商品' : '请选择要结算的商品',
          icon: 'none'
        })
        return
      }

      if (this.isEdit) {
        uni.showModal({
          title: '提示',
          content: `确定要删除选中的${checkedItems.length}件商品吗?`,
          success: (res) => {
            if (res.confirm) {
              const cartIds = checkedItems.map(item => item.cartId)
              this.deleteCartItems(cartIds)
            }
          }
        })
      } else {
        const cartIds = checkedItems.map(item => item.cartId).join(',')
        uni.navigateTo({
          url: `/pages/order/confirm?cartIds=${cartIds}`
        })
      }
    },
    goShopping() {
      uni.switchTab({
        url: '/pages/index'
      })
    },
    formatSkuSpec(sku) {
      if (!sku) {
        return ''
      }
      
      const parts = []
      
      if (sku.specInfo) {
        try {
          const specInfo = typeof sku.specInfo === 'string' ? JSON.parse(sku.specInfo) : sku.specInfo
          if (typeof specInfo === 'object') {
            if (specInfo.color) parts.push(String(specInfo.color))
            if (specInfo.size) parts.push(String(specInfo.size))
            if (specInfo.storage) parts.push(String(specInfo.storage))
            if (specInfo.memory) parts.push(String(specInfo.memory))
            Object.keys(specInfo).forEach(key => {
              if (!['color', 'size', 'storage', 'memory'].includes(key) && specInfo[key]) {
                parts.push(String(specInfo[key]))
              }
            })
            return parts.join(' / ')
          }
        } catch (e) {
          // 解析失败，使用直接字段
        }
      }
      
      if (sku.color) parts.push(String(sku.color))
      if (sku.size) parts.push(String(sku.size))
      
      return parts.length > 0 ? parts.join(' / ') : '暂无规格'
    },
    goToProductDetail(item) {
      if (item && item.productId) {
        uni.navigateTo({
          url: `/pages/productDetail/productDetail?id=${item.productId}`
        })
      }
    }
  }
}
</script>

<style lang="scss" scoped>
/* 全局变量 */
:root {
  --primary-color: #ff4444;
  --glass-bg: rgba(255, 255, 255, 0.92);
  --glass-border: rgba(255, 255, 255, 0.98);
  --glass-shadow: 0 8px 32px rgba(0, 0, 0, 0.05);
}

/* 玻璃效果 */
.glass-effect {
  background: var(--glass-bg);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border: 1px solid var(--glass-border);
  box-shadow: var(--glass-shadow);
}

.glass-mini {
  background: rgba(255, 255, 255, 0.7);
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
  border: 1px solid rgba(255, 255, 255, 0.9);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.glass-card {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.8);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
}

.glass-button {
  background: rgba(51, 51, 51, 0.9);
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.cart-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%);
  display: flex;
  flex-direction: column;
  position: relative;
  overflow: hidden;
}

/* 头部样式 */
.cart-header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  padding: 8px 15px;
  z-index: 100;
}

.header-content {
  display: flex;
  align-items: center;
  gap: 10px;
}

.header-title {
  font-size: 17px;
  font-weight: 600;
  color: #333333;
  flex-shrink: 0;
}

.header-search {
  flex: 1;
  display: flex;
  align-items: center;
  border-radius: 16px;
  padding: 6px 12px;
  height: 32px;
  transition: all 0.3s ease;
  
  &:active {
    background: rgba(255, 255, 255, 0.85);
  }
}

.search-icon {
  width: 16px;
  height: 16px;
  margin-right: 6px;
  flex-shrink: 0;
  opacity: 0.6;
}

.search-input {
  flex: 1;
  font-size: 13px;
  color: #333333;
  background: transparent;
  border: none;
  height: 100%;
}

.search-input::placeholder {
  color: #999999;
}

.clear-icon {
  width: 18px;
  height: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #666666;
  font-size: 18px;
  flex-shrink: 0;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.08);
  line-height: 1;
}

.header-edit {
  font-size: 14px;
  color: #333333;
  padding: 6px 14px;
  border-radius: 16px;
  flex-shrink: 0;
  font-weight: 500;
  transition: all 0.3s ease;
  
  &:active {
    background: rgba(255, 255, 255, 0.85);
    transform: scale(0.95);
  }
}

/* 内容区 */
.cart-content {
  flex: 1;
  margin-top: 52px;
  margin-bottom: 50px;
  padding: 12px 0;
}

.cart-scroll {
  height: 100%;
}

/* 购物车项 */
.cart-item {
  margin: 0 12px 12px;
  border-radius: 12px;
  padding: 12px;
  display: flex;
  align-items: stretch;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
  
  &:active {
    transform: scale(0.98);
  }
}

.item-check {
  margin-right: 12px;
  display: flex;
  align-items: center;
}

/* 简化的选择框 - 空心圆设计 */
.checkbox-simple {
  width: 20px;
  height: 20px;
  border: 2px solid #ddd;
  border-radius: 50%;
  transition: all 0.25s ease;
  background: #fff;
  position: relative;
}

.checkbox-simple.large {
  width: 22px;
  height: 22px;
  border-width: 2px;
}

/* 选中状态 - 红色边框 + 内部小实心圆 */
.checkbox-simple.checked {
  border-color: #ff4444;
  border-width: 2px;
}

.checkbox-simple.checked::after {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 10px;
  height: 10px;
  background: linear-gradient(135deg, #ff6b6b 0%, #ff4444 100%);
  border-radius: 50%;
  box-shadow: 0 2px 6px rgba(255, 68, 68, 0.3);
}

.checkbox-simple.large.checked::after {
  width: 12px;
  height: 12px;
}

.item-content {
  flex: 1;
  display: flex;
  gap: 12px;
}

.item-image {
  width: 90px;
  height: 90px;
  border-radius: 8px;
  overflow: hidden;
  position: relative;
  flex-shrink: 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.item-image image {
  width: 100%;
  height: 100%;
}

.image-badge {
  position: absolute;
  top: 4px;
  left: 4px;
  background: linear-gradient(135deg, #ff6b6b 0%, #ff8e53 100%);
  color: #fff;
  font-size: 10px;
  padding: 2px 6px;
  border-radius: 4px;
  font-weight: bold;
}

.item-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  min-height: 90px;
}

.info-name {
  font-size: 15px;
  color: #333;
  line-height: 21px;
  font-weight: 500;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  margin-bottom: 4px;
}

.info-sku {
  display: flex;
  align-items: center;
  gap: 6px;
  margin: 4px 0;
}

.sku-label {
  font-size: 11px;
  color: #999;
  background: rgba(245, 245, 245, 0.8);
  padding: 2px 6px;
  border-radius: 4px;
  backdrop-filter: blur(4px);
}

.sku-value {
  font-size: 12px;
  color: #666;
}

.info-bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: auto;
}

.price-box {
  display: flex;
  align-items: baseline;
  gap: 2px;
}

.price-symbol {
  font-size: 14px;
  color: #ff4444;
  font-weight: bold;
}

.price-value {
  font-size: 20px;
  font-weight: bold;
  color: #ff4444;
  font-family: 'DIN Alternate', sans-serif;
}

/* 数量控制 */
.count-control {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 4px 8px;
  border-radius: 20px;
}

.count-btn-img {
  width: 24px;
  height: 24px;
  flex-shrink: 0;
  transition: transform 0.2s ease;
}

.count-btn-img:active {
  transform: scale(0.9);
}

.count-btn-img.disabled {
  opacity: 0.3;
}

.count-input {
  width: 40px;
  height: 26px;
  text-align: center;
  font-size: 14px;
  font-weight: 500;
  border: none;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(4px);
  border-radius: 6px;
  color: #333;
}

/* 删除按钮 */
.item-delete {
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%);
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.delete-icon {
  width: 24px;
  height: 24px;
}

/* 空购物车 */
.cart-empty {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  margin: 52px 12px 0;
  border-radius: 12px;
}

.empty-icon {
  font-size: 80px;
  margin-bottom: 20px;
  opacity: 0.5;
}

.empty-text {
  font-size: 16px;
  color: #666;
  font-weight: 500;
  margin-bottom: 8px;
}

.empty-desc {
  font-size: 13px;
  color: #999;
  margin-bottom: 30px;
}

.empty-btn {
  padding: 12px 48px;
  color: #fff;
  border-radius: 24px;
  font-size: 15px;
  font-weight: 500;
  transition: all 0.3s ease;
  
  &:active {
    transform: scale(0.95);
  }
}

/* 底部结算栏 - 不透明纯白背景 */
.cart-footer {
  position: fixed;
  bottom: 50px;
  left: 0;
  right: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 15px;
  z-index: 100;
  background: #ffffff;
  border-top: 1px solid #f0f0f0;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
}

.footer-left {
  display: flex;
  align-items: center;
  flex: 1;
  gap: 15px;
}

.all-check {
  display: flex;
  align-items: center;
  gap: 8px;
}

.all-text {
  font-size: 14px;
  color: #333;
  font-weight: 500;
}

.total-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.total-row {
  display: flex;
  align-items: baseline;
  gap: 4px;
}

.total-label {
  font-size: 12px;
  color: #666;
}

.total-amount {
  display: flex;
  align-items: baseline;
}

.total-symbol {
  font-size: 14px;
  color: #ff4444;
  font-weight: bold;
}

.total-price {
  font-size: 22px;
  font-weight: bold;
  color: #ff4444;
  font-family: 'DIN Alternate', sans-serif;
}

.total-tip {
  font-size: 11px;
  color: #999;
}

/* 结算按钮 */
.settle-btn {
  padding: 10px 26px;
  background: linear-gradient(135deg, #ff6b6b 0%, #ff4444 100%);
  color: #ffffff;
  border-radius: 24px;
  font-size: 15px;
  font-weight: 500;
  box-shadow: 0 4px 12px rgba(255, 68, 68, 0.3);
  transition: all 0.3s ease;
  
  &:active {
    transform: scale(0.95);
  }
}

.settle-btn.disabled {
  background: rgba(224, 224, 224, 0.8);
  color: #999;
  box-shadow: none;
}
</style>