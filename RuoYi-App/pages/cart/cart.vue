<template>
  <view class="cart-container">
    <!-- 头部 -->
    <view class="cart-header">
      <text class="header-title">购物车</text>
      <text class="header-edit" @click="toggleEdit">{{ isEdit ? '完成' : '编辑' }}</text>
    </view>

    <!-- 购物车列表 -->
    <view class="cart-content" v-if="cartList.length > 0">
      <scroll-view scroll-y class="cart-scroll">
        <view class="cart-item" v-for="item in cartList" :key="item.cartId">
          <!-- 选择框 -->
          <view class="item-check" @click="toggleSelect(item)">
            <view class="checkbox" :class="{ checked: item.checked }">
              <text class="icon" v-if="item.checked">✓</text>
            </view>
          </view>

          <!-- 商品图片 -->
          <view class="item-image" @click="goToProductDetail(item)">
            <image :src="item.appProduct && item.appProduct.neturl ? item.appProduct.neturl : '/static/logo.png'" mode="aspectFill"></image>
          </view>

          <!-- 商品信息 -->
          <view class="item-info" @click="goToProductDetail(item)">
            <view class="info-name">{{ item.appProduct ? item.appProduct.productName : '商品名称' }}</view>
            <view class="info-sku" v-if="item.appProductSku && formatSkuSpec(item.appProductSku)">
              规格：{{ formatSkuSpec(item.appProductSku) }}
            </view>
            <view class="info-sku" v-else-if="item.skuId">
              规格：暂无规格信息
            </view>
            <view class="info-bottom">
              <view class="price-box">
                <text class="price-symbol">¥</text>
                <text class="price-value">{{ item.price }}</text>
              </view>
              <!-- 数量控制 -->
              <view class="count-control" v-if="!isEdit">
                <view class="count-btn" @click="decreaseCount(item)" :class="{ disabled: item.count <= 1 }">
                  <text>-</text>
                </view>
                <input class="count-input" type="number" v-model="item.count" @blur="updateCount(item)" />
                <view class="count-btn" @click="increaseCount(item)">
                  <text>+</text>
                </view>
              </view>
            </view>
          </view>

          <!-- 删除按钮(编辑模式) -->
          <view class="item-delete" v-if="isEdit" @click="deleteItem(item)">
            <text>删除</text>
          </view>
        </view>
      </scroll-view>
    </view>

    <!-- 空购物车 -->
    <view class="cart-empty" v-else>
      <image src="/static/logo.png" mode="aspectFit" class="empty-image"></image>
      <text class="empty-text">购物车空空如也</text>
      <view class="empty-btn" @click="goShopping">
        <text>去逛逛</text>
      </view>
    </view>

    <!-- 底部结算栏 -->
    <view class="cart-footer" v-if="cartList.length > 0">
      <view class="footer-left">
        <view class="all-check" @click="toggleSelectAll">
          <view class="checkbox" :class="{ checked: isAllChecked }">
            <text class="icon" v-if="isAllChecked">✓</text>
          </view>
          <text class="all-text">全选</text>
        </view>
        <view class="total-info" v-if="!isEdit">
          <text class="total-label">合计：</text>
          <text class="total-symbol">¥</text>
          <text class="total-price">{{ totalAmount }}</text>
        </view>
      </view>
      <view class="footer-right">
        <view class="settle-btn" @click="handleSettle" :class="{ disabled: checkedCount === 0 }">
          <text v-if="!isEdit">结算({{ checkedCount }})</text>
          <text v-else>删除({{ checkedCount }})</text>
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
      queryParams: {
        pageNum: 1,
        pageSize: 100
      }
    }
  },
  computed: {
    // 是否全选
    isAllChecked() {
      return this.cartList.length > 0 && this.cartList.every(item => item.checked)
    },
    // 已选中数量
    checkedCount() {
      return this.cartList.filter(item => item.checked).length
    },
    // 总金额
    totalAmount() {
      return this.cartList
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
    // 获取购物车列表
    getCartList() {
      this.loading = true
      listCart(this.queryParams).then(response => {
        // 为每个商品添加选中状态
        this.cartList = (response.rows || []).map(item => ({
          ...item,
          checked: false,
          // 计算金额
          amount: (parseFloat(item.price) * parseInt(item.count)).toFixed(2)
        }))
        this.loading = false
      }).catch(() => {
        this.loading = false
      })
    },

    // 切换编辑模式
    toggleEdit() {
      this.isEdit = !this.isEdit
      // 退出编辑模式时保留选中状态（如果用户已经选择了商品，可以继续结算）
      // 如果需要清空选中状态，可以取消下面的注释
      // if (!this.isEdit) {
      //   this.cartList.forEach(item => {
      //     item.checked = false
      //   })
      // }
    },

    // 切换单个商品选中状态
    toggleSelect(item) {
      item.checked = !item.checked
      this.$forceUpdate()
    },

    // 全选/取消全选
    toggleSelectAll() {
      const checked = !this.isAllChecked
      this.cartList.forEach(item => {
        item.checked = checked
      })
      this.$forceUpdate()
      console.log('全选状态:', checked, '已选中数量:', this.checkedCount)
    },

    // 减少数量
    decreaseCount(item) {
      if (item.count <= 1) {
        return
      }
      item.count--
      item.amount = (parseFloat(item.price) * parseInt(item.count)).toFixed(2)
      this.updateCartItem(item)
    },

    // 增加数量
    increaseCount(item) {
      item.count++
      item.amount = (parseFloat(item.price) * parseInt(item.count)).toFixed(2)
      this.updateCartItem(item)
    },

    // 更新数量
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

    // 更新购物车项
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
        // 失败后重新加载
        this.getCartList()
      })
    },

    // 删除单个商品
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

    // 删除购物车项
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

    // 结算或批量删除
    handleSettle() {
      const checkedItems = this.cartList.filter(item => item.checked)
      if (checkedItems.length === 0) {
        uni.showToast({
          title: this.isEdit ? '请选择要删除的商品' : '请选择要结算的商品',
          icon: 'none'
        })
        return
      }

      if (this.isEdit) {
        // 批量删除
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
        // 去结算
        // 确保所有选中的商品都有有效的cartId
        const validCartIds = checkedItems
          .filter(item => item.cartId)
          .map(item => item.cartId)
        
        if (validCartIds.length === 0) {
          uni.showToast({
            title: '所选商品无效，请重新选择',
            icon: 'none'
          })
          return
        }
        
        const cartIds = validCartIds.join(',')
        console.log('跳转到订单确认页，购物车ID:', cartIds)
        uni.navigateTo({
          url: `/pages/order/confirm?cartIds=${cartIds}`,
          success: () => {
            console.log('跳转成功')
          },
          fail: (err) => {
            console.error('跳转失败:', err)
            uni.showToast({
              title: '跳转失败，请重试',
              icon: 'none'
            })
          }
        })
      }
    },

    // 去逛逛
    goShopping() {
      uni.switchTab({
        url: '/pages/index'
      })
    },
    
    // 格式化SKU规格信息
    formatSkuSpec(sku) {
      if (!sku) {
        return ''
      }
      
      const parts = []
      
      // 解析specInfo JSON
      if (sku.specInfo) {
        try {
          const specInfo = typeof sku.specInfo === 'string' ? JSON.parse(sku.specInfo) : sku.specInfo
          if (typeof specInfo === 'object') {
            if (specInfo.color) parts.push(String(specInfo.color))
            if (specInfo.size) parts.push(String(specInfo.size))
            if (specInfo.storage) parts.push(String(specInfo.storage))
            if (specInfo.memory) parts.push(String(specInfo.memory))
            // 添加其他可能的规格字段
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
      
      // 使用直接字段
      if (sku.color) parts.push(String(sku.color))
      if (sku.size) parts.push(String(sku.size))
      
      return parts.length > 0 ? parts.join(' / ') : '暂无规格'
    },
    
    // 跳转到商品详情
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

<style scoped>
.cart-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  display: flex;
  flex-direction: column;
}

/* 头部 */
.cart-header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: 44px;
  background-color: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 15px;
  border-bottom: 1px solid #e5e5e5;
  z-index: 100;
}

.header-title {
  font-size: 18px;
  font-weight: bold;
  color: #333;
}

.header-edit {
  font-size: 14px;
  color: #666;
}

/* 内容区 */
.cart-content {
  flex: 1;
  margin-top: 44px;
  margin-bottom: 50px;
}

.cart-scroll {
  height: 100%;
}

/* 购物车项 */
.cart-item {
  background-color: #fff;
  margin: 10px;
  border-radius: 8px;
  padding: 12px;
  display: flex;
  align-items: center;
  position: relative;
}

.item-check {
  margin-right: 10px;
}

.checkbox {
  width: 20px;
  height: 20px;
  border: 1px solid #ddd;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.checkbox.checked {
  background-color: #ff4444;
  border-color: #ff4444;
}

.checkbox .icon {
  color: #fff;
  font-size: 14px;
  font-weight: bold;
}

.item-image {
  width: 80px;
  height: 80px;
  border-radius: 6px;
  overflow: hidden;
  margin-right: 12px;
}

.item-image image {
  width: 100%;
  height: 100%;
}

.item-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  height: 80px;
}

.info-name {
  font-size: 14px;
  color: #333;
  line-height: 20px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.info-sku {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
  line-height: 16px;
  min-height: 16px;
}

.info-bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.price-box {
  display: flex;
  align-items: baseline;
}

.price-symbol {
  font-size: 12px;
  color: #ff4444;
}

.price-value {
  font-size: 18px;
  font-weight: bold;
  color: #ff4444;
}

/* 数量控制 */
.count-control {
  display: flex;
  align-items: center;
  border: 1px solid #e5e5e5;
  border-radius: 4px;
  overflow: hidden;
}

.count-btn {
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f5f5;
  color: #333;
  font-size: 16px;
}

.count-btn.disabled {
  color: #ccc;
}

.count-input {
  width: 40px;
  height: 28px;
  text-align: center;
  font-size: 14px;
  border-left: 1px solid #e5e5e5;
  border-right: 1px solid #e5e5e5;
}

.item-delete {
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%);
  padding: 6px 12px;
  background-color: #ff4444;
  color: #fff;
  font-size: 12px;
  border-radius: 4px;
}

/* 空购物车 */
.cart-empty {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 0;
}

.empty-image {
  width: 200px;
  height: 200px;
  margin-bottom: 20px;
}

.empty-text {
  font-size: 14px;
  color: #999;
  margin-bottom: 30px;
}

.empty-btn {
  padding: 10px 40px;
  background-color: #ff4444;
  color: #fff;
  border-radius: 20px;
  font-size: 14px;
}

/* 底部结算栏 */
.cart-footer {
  position: fixed;
  bottom: 50px;
  left: 0;
  right: 0;
  height: 50px;
  background-color: #fff;
  border-top: 1px solid #e5e5e5;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 15px;
  z-index: 100;
}

.footer-left {
  display: flex;
  align-items: center;
  flex: 1;
}

.all-check {
  display: flex;
  align-items: center;
  margin-right: 15px;
}

.all-text {
  font-size: 14px;
  color: #333;
  margin-left: 6px;
}

.total-info {
  display: flex;
  align-items: baseline;
}

.total-label {
  font-size: 12px;
  color: #666;
}

.total-symbol {
  font-size: 12px;
  color: #ff4444;
  margin-left: 4px;
}

.total-price {
  font-size: 20px;
  font-weight: bold;
  color: #ff4444;
}

.settle-btn {
  padding: 8px 24px;
  background-color: #ff4444;
  color: #fff;
  border-radius: 20px;
  font-size: 14px;
}

.settle-btn.disabled {
  background-color: #ccc;
  color: #999;
  cursor: not-allowed;
}
</style>
