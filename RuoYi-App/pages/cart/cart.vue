<template>
  <div class="cart-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>购物车</h2>
      <div class="header-actions">
        <el-button type="text" @click="$router.push('/')">继续购物</el-button>
      </div>
    </div>

    <!-- 空购物车提示 -->
    <div v-if="cartItems.length === 0" class="empty-cart">
      <div class="empty-icon">
        <i class="el-icon-shopping-cart-2"></i>
      </div>
      <p>您的购物车还是空的</p>
      <p class="empty-tip">快去挑选心仪的商品吧</p>
      <el-button type="primary" @click="$router.push('/')" class="browse-btn">去逛逛</el-button>
    </div>

    <!-- 购物车内容 -->
    <div v-else class="cart-content">
      <!-- 购物车列表 -->
      <div class="cart-list">
        <transition-group name="cart-item" tag="div">
          <div class="cart-item" v-for="item in cartItems" :key="item.id">
            <div class="item-select">
              <el-checkbox v-model="item.selected" @change="updateTotalPrice"></el-checkbox>
            </div>
            <div class="item-image">
              <img :src="item.image" :alt="item.name" />
            </div>
            <div class="item-info">
              <h3 class="item-name">{{ item.name }}</h3>
              <p class="item-spec">规格: {{ item.spec }}</p>
              <div class="item-price">¥{{ item.price }}</div>
            </div>
            <div class="item-actions">
              <div class="quantity-control">
                <el-button 
                  size="mini" 
                  :disabled="item.quantity <= 1"
                  @click="decreaseQuantity(item)"
                  class="qty-btn"
                >-</el-button>
                <span class="quantity">{{ item.quantity }}</span>
                <el-button 
                  size="mini" 
                  @click="increaseQuantity(item)"
                  class="qty-btn"
                >+</el-button>
              </div>
              <el-button 
                type="text" 
                class="delete-btn" 
                @click="removeItem(item.id)"
              >
                <i class="el-icon-delete"></i>删除
              </el-button>
            </div>
          </div>
        </transition-group>
      </div>

      <!-- 结算栏 -->
      <div class="cart-footer">
        <div class="select-all">
          <el-checkbox v-model="selectAll" @change="toggleSelectAll">全选</el-checkbox>
        </div>
        <div class="total-info">
          <div class="total-price">
            合计: <span class="price">¥{{ totalPrice }}</span>
          </div>
          <div class="total-count">
            已选 {{ selectedCount }} 件商品
          </div>
        </div>
        <div class="checkout-btn">
          <el-button 
            type="primary" 
            :disabled="selectedCount === 0"
            @click="submitOrder"
            class="checkout-button"
          >提交订单</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'Cart',
  data() {
    return {
      cartItems: [
        {
          id: 1,
          name: '简约纯棉T恤',
          price: 89.9,
          quantity: 1,
          image: 'https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?auto=format&fit=crop&w=150&h=150',
          spec: '白色/L',
          selected: true
        },
        {
          id: 2,
          name: '休闲牛仔裤',
          price: 159.9,
          quantity: 1,
          image: 'https://images.unsplash.com/photo-1541099649105-f69ad21f3246?auto=format&fit=crop&w=150&h=150',
          spec: '蓝色/32',
          selected: true
        },
        {
          id: 3,
          name: '时尚连帽卫衣',
          price: 129.9,
          quantity: 2,
          image: 'https://images.unsplash.com/photo-1523381210434-271e8be1f52b?auto=format&fit=crop&w=150&h=150',
          spec: '灰色/M',
          selected: false
        },
        {
          id: 4,
          name: '百搭休闲鞋',
          price: 199.9,
          quantity: 1,
          image: 'https://images.unsplash.com/photo-1549298916-b41d501d3772?auto=format&fit=crop&w=150&h=150',
          spec: '白色/42',
          selected: true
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
      this.$message.success('数量已增加');
    },
    
    decreaseQuantity(item) {
      if (item.quantity > 1) {
        item.quantity--;
        this.updateTotalPrice();
        this.$message.success('数量已减少');
      }
    },
    
    removeItem(id) {
      this.$confirm('确定要删除这个商品吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
        customClass: 'delete-confirm'
      }).then(() => {
        this.cartItems = this.cartItems.filter(item => item.id !== id);
        this.updateTotalPrice();
        this.$message({
          type: 'success',
          message: '删除成功!'
        });
      }).catch(() => {});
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
      
      this.$router.push({
        path: '/order',
        query: {
          orderData: JSON.stringify(orderData)
        }
      });
    }
  }
}
</script>

<style scoped>
/* 设计变量 - 统一设计系统 */
:root {
  --primary-color: #673ab7; /* 主色调 - 紫色提升质感 */
  --secondary-color: #ff9800; /* 辅助色 - 橙色用于重要操作 */
  --success-color: #4caf50; /* 成功色 */
  --warning-color: #ff5722; /* 警告色 */
  --text-primary: #333333; /* 主要文字色 */
  --text-secondary: #666666; /* 次要文字色 */
  --text-light: #999999; /* 浅色文字 */
  --border-color: #e0e0e0; /* 边框色 */
  --bg-light: #f8f9fa; /* 浅背景 */
  --bg-white: #ffffff; /* 白色背景 */
  --shadow-light: 0 2px 12px 0 rgba(0, 0, 0, 0.1); /* 轻阴影 */
  --shadow-medium: 0 4px 20px 0 rgba(0, 0, 0, 0.15); /* 中等阴影 */
  --border-radius: 8px; /* 圆角大小 */
  --transition: all 0.3s ease; /* 过渡动画 */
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

.page-header h2 {
  margin: 0;
  font-size: 24px;
  color: var(--text-primary);
  font-weight: 600;
}

.header-actions .el-button {
  color: var(--primary-color);
  font-weight: 500;
}

/* 空购物车状态美化 */
.empty-cart {
  text-align: center;
  padding: 80px 20px;
  background-color: var(--bg-white);
  border-radius: var(--border-radius);
  box-shadow: var(--shadow-light);
}

.empty-icon {
  font-size: 100px;
  color: #e0e0e0;
  margin-bottom: 24px;
  opacity: 0.7;
}

.empty-cart p {
  color: var(--text-secondary);
  margin-bottom: 12px;
  font-size: 16px;
}

.empty-tip {
  font-size: 14px !important;
  color: var(--text-light) !important;
  margin-bottom: 32px !important;
}

.browse-btn {
  padding: 12px 36px;
  font-size: 16px;
  border-radius: 24px;
  background: var(--primary-color);
  border: none;
  transition: var(--transition);
}

.browse-btn:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-medium);
}

/* 购物车内容区域美化 */
.cart-content {
  background-color: var(--bg-white);
  border-radius: var(--border-radius);
  overflow: hidden;
  box-shadow: var(--shadow-light);
}

/* 购物车项动画效果 */
.cart-item-enter-active, .cart-item-leave-active {
  transition: var(--transition);
  transform-origin: center top;
}

.cart-item-enter, .cart-item-leave-to {
  opacity: 0;
  transform: translateX(30px);
}

.cart-item-leave-active {
  position: absolute;
  width: calc(100% - 30px);
}

.cart-item {
  display: flex;
  padding: 20px;
  border-bottom: 1px solid var(--border-color);
  align-items: center;
  transition: var(--transition);
  position: relative;
}

.cart-item:hover {
  background-color: rgba(103, 58, 183, 0.02);
  transform: translateY(-1px);
}

.cart-item:last-child {
  border-bottom: none;
}

.item-select {
  width: 40px;
  display: flex;
  justify-content: center;
  margin-right: 12px;
}

.item-image {
  width: 100px;
  height: 100px;
  margin-right: 20px;
  border-radius: var(--border-radius);
  overflow: hidden;
  flex-shrink: 0;
  background: var(--bg-light);
  border: 1px solid var(--border-color);
}

.item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: var(--transition);
}

.cart-item:hover .item-image img {
  transform: scale(1.05);
}

.item-info {
  flex: 1;
  min-width: 0;
  margin-right: 20px;
}

.item-name {
  margin: 0 0 8px 0;
  font-size: 16px;
  color: var(--text-primary);
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.item-spec {
  margin: 0 0 12px 0;
  font-size: 14px;
  color: var(--text-light);
}

.item-price {
  font-size: 18px;
  color: var(--warning-color);
  font-weight: 700;
}

.item-actions {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 12px;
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
  width: 32px;
  height: 32px;
  padding: 0;
  display: flex;
  justify-content: center;
  align-items: center;
  border: none;
  background: transparent;
  transition: var(--transition);
}

.qty-btn:hover:not(:disabled) {
  background: var(--primary-color);
  color: white;
}

.quantity {
  margin: 0 12px;
  min-width: 30px;
  text-align: center;
  font-weight: 600;
  color: var(--text-primary);
}

.delete-btn {
  color: var(--text-light);
  transition: var(--transition);
  display: flex;
  align-items: center;
  gap: 4px;
}

.delete-btn:hover {
  color: var(--warning-color);
  transform: scale(1.05);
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
  gap: 4px;
}

.total-price {
  font-size: 20px;
  font-weight: 700;
  color: var(--warning-color);
}

.total-count {
  font-size: 13px;
  color: var(--text-light);
}

.checkout-button {
  padding: 12px 32px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 24px;
  background: var(--primary-color);
  border: none;
  transition: var(--transition);
  min-width: 140px;
}

.checkout-button:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: var(--shadow-medium);
  background: var(--primary-color);
}

.checkout-button:disabled {
  background-color: #cccccc;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

/* 响应式设计优化 */
@media (max-width: 768px) {
  .cart-page {
    padding: 12px;
  }
  
  .page-header {
    flex-direction: column;
    gap: 12px;
    align-items: flex-start;
    padding: 16px;
  }
  
  .cart-item {
    flex-wrap: wrap;
    padding: 16px;
    gap: 12px;
  }
  
  .item-select {
    order: 1;
    margin-right: 0;
  }
  
  .item-image {
    order: 2;
    width: 80px;
    height: 80px;
    margin-right: 12px;
  }
  
  .item-info {
    order: 3;
    flex: 1;
    min-width: calc(100% - 132px);
    margin-right: 0;
  }
  
  .item-actions {
    order: 4;
    flex-direction: row;
    width: 100%;
    justify-content: space-between;
    margin-top: 12px;
  }
  
  .cart-footer {
    flex-wrap: wrap;
    padding: 16px;
    gap: 12px;
  }
  
  .select-all {
    order: 1;
  }
  
  .total-info {
    order: 3;
    width: 100%;
    align-items: center;
    margin: 8px 0;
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
    font-size: 20px;
  }
  
  .empty-cart {
    padding: 60px 16px;
  }
  
  .empty-icon {
    font-size: 80px;
  }
  
  .cart-item {
    padding: 12px;
  }
  
  .item-image {
    width: 70px;
    height: 70px;
  }
  
  .item-name {
    font-size: 14px;
  }
  
  .item-price {
    font-size: 16px;
  }
  
  .qty-btn {
    width: 28px;
    height: 28px;
  }
  
  .quantity {
    margin: 0 8px;
  }
  
  .delete-btn {
    font-size: 13px;
  }
  
  .checkout-button {
    padding: 10px 20px;
    font-size: 14px;
  }
}
</style>
