<template>
  <view class="cart-page">
    <!-- 页面标题 -->
    <view class="page-header">
      <text class="page-title">购物车</text>
      <view class="header-actions">
        <view class="continue-shopping" @click="continueShopping">继续购物</view>
      </view>
    </view>

    <!-- 空购物车提示 -->
    <view v-if="cartItems.length === 0" class="empty-cart">
      <view class="empty-icon">
        <image src="/static/images/icon/cart.svg" mode="aspectFit"></image>
      </view>
      <text class="empty-title">您的购物车还是空的</text>
      <text class="empty-tip">快去挑选心仪的商品吧</text>
      <button class="browse-btn" @click="continueShopping">去逛逛</button>
    </view>

    <!-- 购物车内容 -->
    <view v-else class="cart-content">
      <!-- 购物车列表 -->
      <view class="cart-list">
        <view class="cart-item" v-for="item in cartItems" :key="item.id">
          <view class="item-select">
            <view 
              class="checkbox" 
              :class="{ checked: item.selected }" 
              @click="toggleSelect(item)"
            >
              <text v-if="item.selected" class="checkbox-icon">✓</text>
            </view>
          </view>
          <view class="item-image">
            <image :src="item.image" :alt="item.name" mode="aspectFill"></image>
          </view>
          <view class="item-info">
            <text class="item-name">{{ item.name }}</text>
            <text class="item-spec">规格: {{ item.spec }}</text>
            <text class="item-price">¥{{ item.price }}</text>
          </view>
          <view class="item-actions">
            <view class="quantity-control">
              <view 
                class="qty-btn" 
                :class="{ disabled: item.quantity <= 1 }"
                @click="decreaseQuantity(item)"
              >-</view>
              <text class="quantity">{{ item.quantity }}</text>
              <view 
                class="qty-btn" 
                @click="increaseQuantity(item)"
              >+</view>
            </view>
            <view class="delete-btn" @click="removeItem(item.id)">
              <text>删除</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 结算栏 -->
      <view class="cart-footer">
        <view class="select-all">
          <view 
            class="checkbox" 
            :class="{ checked: selectAll }" 
            @click="toggleSelectAll"
          >
            <text v-if="selectAll" class="checkbox-icon">✓</text>
          </view>
          <text class="select-all-text">全选</text>
        </view>
        <view class="total-info">
          <view class="total-price">
            合计: <text class="price">¥{{ totalPrice }}</text>
          </view>
          <view class="total-count">
            已选 {{ selectedCount }} 件商品
          </view>
        </view>
        <view class="checkout-btn">
          <button 
            class="checkout-button" 
            :disabled="selectedCount === 0"
            @click="submitOrder"
          >提交订单</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { getToken } from '@/utils/auth'

export default {
  name: 'Cart',
  onLoad() {
    // 核心功能 - 购物车需要登录验证
    if (!getToken()) {
      uni.showToast({
        title: '请先登录',
        icon: 'none',
        duration: 2000
      })
      setTimeout(() => {
        uni.navigateTo({
          url: '/pages/login'
        })
      }, 2000)
    }
  },
  data() {
    return {
      cartItems: [
        {
          id: 1,
          name: '简约纯棉T恤',
          price: 89.9,
          quantity: 1,
          image: '/static/images/products/product2.svg',
          spec: '白色/L',
          selected: true
        },
        {
          id: 2,
          name: '休闲牛仔裤',
          price: 159.9,
          quantity: 1,
          image: '/static/images/products/product3.svg',
          spec: '蓝色/32',
          selected: true
        },
        {
          id: 3,
          name: '时尚连帽卫衣',
          price: 129.9,
          quantity: 2,
          image: '/static/images/products/product1.svg',
          spec: '灰色/M',
          selected: false
        }
      ],
      selectAll: false,
      totalPrice: 0,
      selectedCount: 0
    }
  },
  created() {
    this.updateTotalPrice();
  },
  methods: {
    increaseQuantity(item) {
      item.quantity++;
      this.updateTotalPrice();
      uni.showToast({
        title: '数量已增加',
        icon: 'success',
        duration: 1500
      });
    },
    
    decreaseQuantity(item) {
      if (item.quantity > 1) {
        item.quantity--;
        this.updateTotalPrice();
        uni.showToast({
          title: '数量已减少',
          icon: 'success',
          duration: 1500
        });
      }
    },
    
    removeItem(id) {
      uni.showModal({
        title: '提示',
        content: '确定要删除这个商品吗?',
        success: (res) => {
          if (res.confirm) {
            this.cartItems = this.cartItems.filter(item => item.id !== id);
            this.updateTotalPrice();
            uni.showToast({
              title: '删除成功',
              icon: 'success',
              duration: 1500
            });
          }
        }
      });
    },
    
    toggleSelect(item) {
      item.selected = !item.selected;
      this.updateTotalPrice();
    },
    
    continueShopping() {
      uni.switchTab({
        url: '/pages/index/index'
      });
    },
    
    updateTotalPrice() {
      let total = 0;
      let count = 0;
      
      this.cartItems.forEach(item => {
        if (item.selected) {
          total += item.price * item.quantity;
          count += item.quantity;
        }
      });
      
      this.totalPrice = total.toFixed(2);
      this.selectedCount = count;
      this.selectAll = this.cartItems.length > 0 && this.cartItems.every(item => item.selected);
    },
    
    toggleSelectAll() {
      this.cartItems.forEach(item => {
        item.selected = this.selectAll;
      });
      this.updateTotalPrice();
    },
    
    submitOrder() {
      const selectedItems = this.cartItems.filter(item => item.selected);
      const orderData = {
        items: selectedItems,
        totalPrice: this.totalPrice,
        totalCount: this.selectedCount
      };
      
      // 在实际项目中，这里会保存订单数据到全局状态或本地存储
      try {
        uni.setStorageSync('orderData', JSON.stringify(orderData));
      } catch (e) {
        console.error('保存订单数据失败', e);
      }
      
      uni.navigateTo({
        url: '/pages/order/confirm'
      });
    }
  }
}
</script>

<style scoped>
/* 设计变量 - 统一设计系统 */
  :root {
    --brand-primary: #ff6600; /* 主色调 - 橙色更适合购物场景 */
    --brand-secondary: #ff9800; /* 辅助色 - 橙色用于重要操作 */
    --brand-success: #4caf50; /* 成功色 */
    --brand-warning: #ff5722; /* 警告色 */
    --brand-text-primary: #333333; /* 主要文字色 */
    --brand-text-secondary: #666666; /* 次要文字色 */
    --brand-text-light: #999999; /* 浅色文字 */
    --brand-border: #e0e0e0; /* 边框色 */
    --brand-bg-light: #f8f9fa; /* 浅背景 */
    --brand-bg-white: #ffffff; /* 白色背景 */
    --brand-shadow-light: 0 2px 12px 0 rgba(0, 0, 0, 0.1); /* 轻阴影 */
    --brand-shadow-medium: 0 4px 20px 0 rgba(0, 0, 0, 0.15); /* 中等阴影 */
    --brand-radius: 8px; /* 圆角大小 */
    --brand-transition: all 0.3s ease; /* 过渡动画 */
  }

.cart-page {
  padding: 20px;
  background-color: #f5f5f5;
  min-height: 100vh;
  max-width: 1200px;
  margin: 0 auto;
}

/* 页面标题区域优化 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding: 16px 24px;
  background: var(--bg-white);
  border-radius: var(--border-radius);
  box-shadow: var(--shadow-light);
}

.page-title {
    font-size: 36rpx;
    color: var(--text-primary);
    font-weight: 700;
  }

.continue-shopping {
  color: var(--brand-primary);
  font-weight: 500;
  font-size: 28rpx;
}

/* 空购物车状态美化 */
.empty-cart {
    text-align: center;
    padding: 160rpx 40rpx;
    background-color: var(--bg-white);
    border-radius: var(--border-radius);
    box-shadow: var(--shadow-light);
  }

.empty-icon {
    width: 160rpx;
    height: 160rpx;
    margin: 0 auto 48rpx;
  }

.empty-icon image {
  width: 100%;
  height: 100%;
  opacity: 0.5;
}

.empty-title {
    color: var(--text-secondary);
    margin-bottom: 24rpx;
    font-size: 32rpx;
    display: block;
  }

.empty-tip {
    font-size: 28rpx;
    color: var(--text-light);
    margin-bottom: 64rpx;
    display: block;
  }

.browse-btn {
    padding: 24rpx 72rpx;
    font-size: 32rpx;
    border-radius: 48rpx;
    background: var(--brand-primary);
    border: none;
    transition: var(--transition);
  }

.browse-btn:active {
  transform: translateY(-2px);
  box-shadow: var(--shadow-medium);
}

/* 购物车内容区域美化 */
.cart-content {
  background-color: var(--bg-white);
  border-radius: var(--border-radius);
  overflow: hidden;
  box-shadow: var(--shadow-light);
  padding-bottom: 300rpx;
}

/* 购物车项动画效果 */
.cart-item {
  transition: var(--transition);
}

.cart-item {
  display: flex;
  padding: 24rpx;
  border-bottom: 1px solid var(--border-color);
  align-items: center;
  transition: var(--transition);
  position: relative;
}

.cart-item:active {
  background-color: rgba(103, 58, 183, 0.02);
  transform: translateY(-1px);
}

.cart-item:last-child {
  border-bottom: none;
}

.item-select {
  width: 60rpx;
  display: flex;
  justify-content: center;
  margin-right: 12px;
  align-items: center;
}

.checkbox {
  width: 32rpx;
  height: 32rpx;
  border: 1px solid var(--border-color);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: var(--transition);
}

.checkbox.checked {
  background-color: var(--primary-color);
  border-color: var(--primary-color);
}

.checkbox-icon {
  color: white;
  font-size: 20rpx;
  font-weight: bold;
}

.item-image {
    width: 160rpx;
    height: 160rpx;
    margin-right: 24rpx;
    border-radius: var(--border-radius);
    overflow: hidden;
    flex-shrink: 0;
    background: var(--bg-light);
    border: 1px solid var(--border-color);
  }
  
  .item-image image {
    width: 100%;
    height: 100%;
    object-fit: cover;
    transition: var(--transition);
  }

.item-info {
  flex: 1;
  min-width: 0;
  margin-right: 20px;
}

.item-name {
    margin: 0 0 8rpx 0;
    font-size: 28rpx;
    color: var(--text-primary);
    font-weight: 600;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }
  
  .item-spec {
    margin: 0 0 12rpx 0;
    font-size: 24rpx;
    color: var(--text-light);
  }
  
  .item-price {
    font-size: 32rpx;
    color: var(--brand-warning);
    font-weight: 700;
  }

.item-actions {
    display: flex;
    flex-direction: column;
    align-items: flex-end;
    gap: 12rpx;
  }

.quantity-control {
  display: flex;
  align-items: center;
  border: 1px solid var(--border-color);
  border-radius: 20px;
  overflow: hidden;
  background: var(--bg-light);
}

.qty-btn {
  width: 56rpx;
  height: 56rpx;
  padding: 0;
  display: flex;
  justify-content: center;
  align-items: center;
  border: none;
  background: transparent;
  transition: var(--transition);
}

.qty-btn:active {
  background: var(--brand-primary);
  color: white;
}

.quantity {
  margin: 0 20rpx;
  min-width: 40rpx;
  text-align: center;
  font-weight: 600;
  color: var(--text-primary);
}

.delete-btn {
  padding: 8rpx 16rpx;
  background: transparent;
  color: var(--text-light);
  border: 1px solid var(--border-color);
  border-radius: var(--border-radius);
  font-size: 24rpx;
  transition: var(--transition);
  display: flex;
  align-items: center;
  gap: 4rpx;
}

.delete-btn:active {
  background: var(--bg-light);
  color: var(--brand-warning);
  border-color: var(--warning-color);
}

/* 结算栏美化 */
.cart-footer {
  display: flex;
  align-items: center;
  padding: 20px 24px;
  background-color: var(--bg-white);
  position: sticky;
  bottom: 0;
  border-top: 1px solid var(--border-color);
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
  gap: 16px;
}

.select-all {
  flex-shrink: 0;
}

.total-info {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  margin-right: auto;
  gap: 8rpx;
}

.total-price {
    font-size: 36rpx;
    font-weight: 700;
    color: var(--warning-color);
  }

  .total-count {
    font-size: 26rpx;
    color: var(--text-light);
  }

.checkout-button {
  padding: 16rpx 28rpx;
  font-size: 28rpx;
  font-weight: 600;
  border-radius: 24px;
  background: var(--brand-primary);
  border: none;
  transition: var(--transition);
  min-width: 140rpx;
}

.checkout-button:active {
  transform: translateY(-2px);
  box-shadow: var(--shadow-medium);
  background: var(--primary-color);
}

.checkout-button:disabled {
  background-color: #cccccc;
  transform: none;
  box-shadow: none;
}

/* 响应式设计优化 */
@media (max-width: 768px) {
  .cart-page {
    padding: 24rpx;
  }
  
  .page-header {
    flex-direction: column;
    gap: 24rpx;
    align-items: flex-start;
    padding: 32rpx;
  }
  
  .cart-item {
    flex-wrap: wrap;
    padding: 32rpx;
    gap: 24rpx;
  }
  
  .item-select {
    order: 1;
    margin-right: 0;
  }
  
  .item-image {
    order: 2;
    width: 160rpx;
    height: 160rpx;
    margin-right: 24rpx;
  }
  
  .item-info {
    order: 3;
    flex: 1;
    min-width: calc(100% - 264rpx);
    margin-right: 0;
  }
  
  .item-actions {
    order: 4;
    flex-direction: row;
    width: 100%;
    justify-content: space-between;
    margin-top: 24rpx;
  }
  
  .cart-footer {
    flex-wrap: wrap;
    padding: 32rpx;
    gap: 24rpx;
  }
  
  .select-all {
    order: 1;
  }
  
  .total-info {
    order: 3;
    width: 100%;
    align-items: center;
    margin: 16rpx 0;
  }
  
  .checkout-btn {
    order: 2;
    flex: 1;
    text-align: right;
  }
  
  .checkout-button {
    width: 100%;
    min-width: auto;
  }
}

/* 小屏幕手机优化 */
@media (max-width: 480px) {
  .page-header h2 {
    font-size: 36rpx;
  }
  
  .empty-cart {
    padding: 120rpx 32rpx;
  }
  
  .cart-item {
    padding: 24rpx;
  }
  
  .item-image {
    width: 140rpx;
    height: 140rpx;
  }
  
  .item-name {
    font-size: 28rpx;
  }
  
  .item-price {
    font-size: 32rpx;
  }
  
  .qty-btn {
    width: 56rpx;
    height: 56rpx;
  }
  
  .quantity {
    margin: 0 16rpx;
  }
  
  .delete-btn {
    font-size: 26rpx;
  }
  
  .checkout-button {
    padding: 20rpx 40rpx;
    font-size: 28rpx;
  }
}
</style>
