<template>
  <view class="orders-page">
    <!-- 自定义导航栏 -->
    <view class="custom-navbar">
      <view class="navbar-content">
        <view class="back-btn" @click="goBack">
          <image src="/static/fanhui.png" class="back-icon" mode="aspectFit"></image>
        </view>
        <text class="navbar-title">我的订单</text>
        <view class="placeholder"></view>
      </view>
    </view>

    <!-- 订单状态标签页 -->
    <view class="tabs-container">
      <scroll-view scroll-x class="tabs-scroll">
        <view class="tabs">
          <view 
            v-for="(tab, index) in tabs" 
            :key="index"
            class="tab-item"
            :class="{ active: activeTab === index }"
            @click="switchTab(index)"
          >
            <text class="tab-text">{{ tab.name }}</text>
            <view v-if="tab.count > 0" class="tab-badge">{{ tab.count }}</view>
            <view v-if="activeTab === index" class="tab-indicator"></view>
          </view>
        </view>
      </scroll-view>
    </view>

    <!-- 订单列表 -->
    <scroll-view 
      scroll-y 
      class="orders-container"
      @scrolltolower="loadMore"
      refresher-enabled
      refresher-background="#f5f5f5"
      :refresher-triggered="isRefreshing"
      @refresherrefresh="onRefresh"
      @refresherpulling="onPulling"
      @refresherrestore="onRestore"
    >
      <!-- 自定义下拉刷新提示 -->
      <view class="refresh-indicator" :class="{ 'refreshing': isRefreshing }" v-if="showRefreshTip">
        <text class="refresh-text">{{ isRefreshing ? '刷新中...' : '下拉刷新' }}</text>
      </view>
      <!-- 空状态 -->
      <view v-if="orderList.length === 0 && !isLoading" class="empty-state">
        <image src="/static/images/icon/empty-order.png" class="empty-icon" mode="aspectFit"></image>
        <text class="empty-text">暂无订单</text>
        <button class="go-shopping-btn" @click="goShopping">去逛逛</button>
      </view>

      <!-- 订单列表 -->
      <view v-else class="order-list">
        <view 
          v-for="order in orderList" 
          :key="order.id"
          class="order-item"
          @click="goToOrderDetail(order.id)"
        >
          <!-- 订单头部 -->
          <view class="order-header">
            <view class="order-info">
              <text class="order-number">订单号: {{ order.orderNo }}</text>
              <text class="order-time">{{ order.createTime }}</text>
            </view>
            <view class="order-status" :class="getStatusClass(order.status)">
              {{ order.statusText }}
            </view>
          </view>

          <!-- 商品列表 -->
          <view class="order-products">
            <view 
              v-for="(product, pIndex) in order.products" 
              :key="pIndex"
              class="product-item"
            >
              <image :src="product.image" class="product-image" mode="aspectFill"></image>
              <view class="product-info">
                <text class="product-name">{{ product.name }}</text>
                <text class="product-spec" v-if="product.spec && product.spec.trim() !== ''">规格：{{ product.spec }}</text>
                <view class="product-price-qty">
                  <text class="product-price">¥{{ product.price }}</text>
                  <text class="product-quantity">x{{ product.quantity }}</text>
                </view>
              </view>
            </view>
          </view>

          <!-- 订单底部 -->
          <view class="order-footer">
            <view class="footer-left">
              <text class="total-label">共{{ order.totalQuantity }}件商品</text>
              <view class="total-amount">
                <text class="total-text">合计:</text>
                <text class="total-price">¥{{ order.totalAmount }}</text>
              </view>
            </view>
            <view class="footer-right">
              <!-- 不同状态显示不同按钮 -->
              <button 
                v-if="order.status === 0"
                class="action-btn cancel-btn"
                @click.stop="cancelOrder(order.id)"
              >取消订单</button>
              <button 
                v-if="order.status === 0"
                class="action-btn primary-btn"
                @click.stop="payOrder(order.id)"
              >立即支付</button>
              
              <button 
                v-if="order.status === 2"
                class="action-btn primary-btn"
                @click.stop="confirmReceipt(order.id)"
              >确认收货</button>
              
              <button 
                v-if="order.status === 4"
                class="action-btn primary-btn"
                @click.stop="goToReview(order.id)"
              >去评价</button>
              
              <button 
                v-if="order.status === 3 || order.status === 5"
                class="action-btn"
                @click.stop="deleteOrder(order.id)"
              >删除订单</button>
              
              <button 
                v-if="order.status === 3"
                class="action-btn primary-btn"
                @click.stop="buyAgain(order)"
              >再来一单</button>
            </view>
          </view>
        </view>
      </view>

      <!-- 加载更多 -->
      <view v-if="isLoading" class="loading-more">
        <text class="loading-text">加载中...</text>
      </view>
      <view v-if="noMore && orderList.length > 0" class="no-more">
        <text class="no-more-text">没有更多订单了</text>
      </view>
    </scroll-view>

    <!-- 支付方式选择弹窗 -->
    <view v-if="showPaymentModal" class="payment-modal-overlay" @click="closePaymentModal">
      <view class="payment-modal" @click.stop>
        <view class="modal-header">
          <text class="modal-title">选择支付方式</text>
          <text class="modal-close" @click="closePaymentModal">✕</text>
        </view>
        
        <view class="payment-methods">
          <view 
            class="payment-item"
            :class="{ active: selectedPaymentMethod === 'wechat' }"
            @click="selectPaymentMethod('wechat')"
          >
            <view class="payment-icon wechat-icon">
              <text class="icon-text">微</text>
            </view>
            <view class="payment-info">
              <text class="payment-name">微信支付</text>
              <text class="payment-desc">推荐使用微信支付</text>
            </view>
            <view class="payment-radio">
              <view v-if="selectedPaymentMethod === 'wechat'" class="radio-checked"></view>
            </view>
          </view>
          
          <view 
            class="payment-item"
            :class="{ active: selectedPaymentMethod === 'alipay' }"
            @click="selectPaymentMethod('alipay')"
          >
            <view class="payment-icon alipay-icon">
              <text class="icon-text">支</text>
            </view>
            <view class="payment-info">
              <text class="payment-name">支付宝</text>
              <text class="payment-desc">安全便捷的支付方式</text>
            </view>
            <view class="payment-radio">
              <view v-if="selectedPaymentMethod === 'alipay'" class="radio-checked"></view>
            </view>
          </view>
        </view>
        
        <view class="modal-footer">
          <button class="cancel-btn" @click="closePaymentModal">取消</button>
          <button class="confirm-btn" @click="confirmPayment">确认支付</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { getToken } from '@/utils/auth'
import config from '@/config'
import { 
  getOrderList, 
  cancelOrder as cancelOrderApi, 
  confirmReceipt as confirmReceiptApi,
  deleteOrder as deleteOrderApi 
} from '@/api/app/order'

export default {
  name: 'Orders',
  data() {
    return {
      activeTab: 0,
      tabs: [
        { name: '全部', status: -1, count: 0 },
        { name: '待付款', status: 0, count: 0 },
        { name: '待发货', status: 1, count: 0 },
        { name: '待收货', status: 2, count: 0 },
        { name: '已完成', status: 3, count: 0 },
        { name: '待评价', status: 4, count: 0 }
      ],
      orderList: [],
      isLoading: false,
      isRefreshing: false,
      showRefreshTip: false,
      noMore: false,
      page: 1,
      pageSize: 10,
      // 支付相关
      showPaymentModal: false,
      currentOrderId: null,
      selectedPaymentMethod: '',
      // 是否首次加载
      isFirstLoad: true
    }
  },
  onLoad(options) {
    // 检查登录状态，未登录则跳转
    if (!this.checkLogin()) {
      return
    }
    
    // 支持两种参数传递方式：tab 和 status
    if (options.tab !== undefined) {
      // 方式1: 直接传递 tab 索引
      this.activeTab = parseInt(options.tab) || 0
    } else if (options.status !== undefined) {
      // 方式2: 传递订单状态，自动找到对应的 tab
      const status = parseInt(options.status)
      const tabIndex = this.tabs.findIndex(tab => tab.status === status)
      if (tabIndex !== -1) {
        this.activeTab = tabIndex
      }
    }
    this.loadOrders()
  },
  onShow() {
    // 监听从详情页返回时切换标签的事件
    uni.$on('switchOrderTab', this.handleSwitchTab)
    
    // 从详情页返回时刷新订单列表（跳过首次加载）
    if (!this.isFirstLoad) {
      this.page = 1
      this.orderList = []
      this.noMore = false
      this.loadOrders()
    }
    this.isFirstLoad = false
  },
  onUnload() {
    // 页面卸载时移除事件监听
    uni.$off('switchOrderTab', this.handleSwitchTab)
  },
  methods: {
    // 处理图片URL
    processImageUrl(imageUrl) {
      if (!imageUrl || imageUrl === '/static/logo.png') {
        return '/static/logo.png'
      }
      // 如果已经是完整的HTTP/HTTPS链接（网络图片），直接返回
      if (imageUrl.startsWith('http://') || imageUrl.startsWith('https://')) {
        return imageUrl
      }
      // 如果是相对路径，拼接基础URL
      return config.baseUrl + imageUrl
    },
    
    // 返回上一页
    goBack() {
      // 检查是否有上一页可以返回
      const pages = getCurrentPages()
      if (pages.length > 1) {
        // 有上一页，使用 navigateBack
        uni.navigateBack({
          delta: 1,
          fail: (err) => {
            console.error('返回失败:', err)
            // 如果返回失败，尝试跳转到个人中心（通常是订单列表的入口）
            this.fallbackToMine()
          }
        })
      } else {
        // 没有上一页，跳转到个人中心
        this.fallbackToMine()
      }
    },
    
    // 回退到个人中心（当无法返回时使用）
    fallbackToMine() {
      uni.switchTab({
        url: '/pages/mine/index',
        fail: () => {
          // 如果 switchTab 也失败，尝试跳转到首页
          uni.switchTab({
            url: '/pages/index',
            fail: () => {
              // 最后的回退方案：使用 navigateTo 跳转到个人中心
              uni.navigateTo({
                url: '/pages/mine/index'
              })
            }
          })
        }
      })
    },
    
    // 检查登录状态
    checkLogin() {
      if (!getToken()) {
        uni.showToast({
          title: '请先登录',
          icon: 'none',
          duration: 1500
        })
        setTimeout(() => {
          // 设置登录授权标志
          try {
            const { setAllowLoginAccess } = require('@/permission');
            setAllowLoginAccess(true);
          } catch (error) {
            console.warn('设置登录授权失败:', error);
          }
          
          // 跳转到登录页面
          uni.reLaunch({
            url: '/pages/login'
          })
        }, 1500)
        return false
      }
      return true
    },
    
    // 切换标签
    switchTab(index) {
      this.activeTab = index
      this.page = 1
      this.orderList = []
      this.noMore = false
      this.loadOrders()
    },
    
    // 处理从详情页返回时切换标签的事件
    handleSwitchTab(tabIndex) {
      if (tabIndex !== this.activeTab) {
        this.switchTab(tabIndex)
      }
    },
    
    // 加载订单列表
    async loadOrders() {
      if (this.isLoading || this.noMore) return
      
      this.isLoading = true
      
      try {
        const status = this.tabs[this.activeTab].status
        const params = {
          pageNum: this.page,
          pageSize: this.pageSize
        }
        
        // 只有当 status 不为 -1 时才添加 status 参数
        if (status !== -1) {
          params.status = status
        }
        
        const res = await getOrderList(params)
        const rawOrders = res.rows || res.data || []
        
        // 将后端返回的 OrderVO 映射为前端需要的格式
        const orders = rawOrders.map(order => {
          const statusMap = {
            0: '待付款',
            1: '待发货',
            2: '待收货',
            3: '已完成',
            4: '待评价',
            5: '已取消'
          }
          
          return {
            id: order.orderId,
            orderNo: order.orderNumber,
            createTime: order.orderTime,
            status: order.status,
            statusText: statusMap[order.status] || '未知',
            totalQuantity: order.totalCount || 0,
            totalAmount: order.actualAmount || order.totalAmount || '0.00',
            products: (order.items && order.items.length > 0) 
              ? order.items.map(item => {
                  // 处理商品图片URL（如果是多个图片，取第一个）
                  let imageUrl = item.productImage || order.productImage || '/static/logo.png'
                  if (imageUrl && imageUrl.includes(',')) {
                    imageUrl = imageUrl.split(',')[0].trim()
                  }
                  
                  // 尝试多种可能的字段名
                  const skuSpecValue = item.skuSpec || item.specInfo || item.spec || ''
                  const formattedSpec = this.formatSkuSpec(skuSpecValue)
                  
                  return {
                    image: this.processImageUrl(imageUrl),
                    name: item.productName || order.productName || '未知商品',
                    spec: formattedSpec,
                    price: item.price || item.unitPrice || '0.00',
                    quantity: item.quantity || item.count || 0
                  }
                })
              : [{
                  image: this.processImageUrl(order.productImage || '/static/logo.png'),
                  name: order.productName || '未知商品',
                  spec: this.formatSkuSpec(order.skuSpec || order.productDesc || ''),
                  price: order.actualAmount || order.totalAmount || '0.00',
                  quantity: order.totalCount || 0
                }]
          }
        })
        
        // 判断是否还有更多数据
        if (orders.length < this.pageSize) {
          this.noMore = true
        }
        
        // 只在第一页时更新标签上的数量徽章（避免加载更多时重复更新）
        if (this.page === 1 && res.extra && res.extra.statusCounts) {
          this.updateTabCounts(res.extra.statusCounts)
        }
        
        // 处理订单列表数据
        if (orders.length === 0) {
          this.noMore = true
        } else {
          this.orderList = [...this.orderList, ...orders]
        }
        
      } catch (error) {
        console.error('加载订单失败:', error)
        uni.showToast({
          title: '加载失败，请重试',
          icon: 'none'
        })
      } finally {
        this.isLoading = false
        // 延迟关闭刷新状态，让用户看到刷新完成的动画
        setTimeout(() => {
          this.isRefreshing = false
          this.showRefreshTip = false
        }, 300)
      }
    },
    
    // 格式化SKU规格信息
    formatSkuSpec(skuSpec) {
      if (!skuSpec || skuSpec === '') {
        return ''
      }
      
      // 如果是JSON字符串，解析并格式化
      try {
        const specObj = typeof skuSpec === 'string' ? JSON.parse(skuSpec) : skuSpec
        if (typeof specObj === 'object') {
          const parts = []
          if (specObj.color) parts.push(String(specObj.color))
          if (specObj.size) parts.push(String(specObj.size))
          if (specObj.storage) parts.push(String(specObj.storage))
          if (specObj.memory) parts.push(String(specObj.memory))
          // 添加其他可能的规格字段
          Object.keys(specObj).forEach(key => {
            if (!['color', 'size', 'storage', 'memory'].includes(key) && specObj[key]) {
              parts.push(String(specObj[key]))
            }
          })
          return parts.join(' / ')
        }
      } catch (e) {
        // 如果不是JSON，直接返回字符串
      }
      
      // 如果不是JSON格式，直接返回
      return String(skuSpec)
    },
    
    // 更新标签数量
    updateTabCounts(statusCounts) {
      if (!statusCounts) return
      
      this.tabs.forEach(tab => {
        if (tab.status === -1) {
          // 全部订单数量 = 所有状态的订单数量之和
          tab.count = Object.values(statusCounts).reduce((sum, count) => sum + count, 0)
        } else {
          // 各状态订单数量
          tab.count = statusCounts[tab.status] || 0
        }
      })
    },
    
    // 获取状态样式类
    getStatusClass(status) {
      const classMap = {
        0: 'status-pending',
        1: 'status-processing',
        2: 'status-shipping',
        3: 'status-received',
        4: 'status-completed',
        5: 'status-cancelled'
      }
      return classMap[status] || ''
    },
    
    // 下拉中
    onPulling(e) {
      // 显示下拉提示
      if (e.detail.deltaY > 45) {
        this.showRefreshTip = true
      }
    },
    
    // 下拉刷新
    onRefresh() {
      this.isRefreshing = true
      this.showRefreshTip = true
      this.page = 1
      this.orderList = []
      this.noMore = false
      this.loadOrders()
    },
    
    // 恢复原状
    onRestore() {
      this.showRefreshTip = false
    },
    
    // 加载更多
    loadMore() {
      if (!this.noMore && !this.isLoading) {
        this.page++
        this.loadOrders()
      }
    },
    
    // 跳转到订单详情（携带当前标签页信息，方便返回时定位）
    goToOrderDetail(orderId) {
      uni.navigateTo({
        url: `/pages/orders/detail?id=${orderId}&fromTab=${this.activeTab}`
      })
    },
    
    // 取消订单
    cancelOrder(orderId) {
      uni.showModal({
        title: '提示',
        content: '确定要取消该订单吗？',
        success: async (res) => {
          if (res.confirm) {
            try {
              uni.showLoading({ title: '取消中...' })
              await cancelOrderApi(orderId)
              uni.hideLoading()
              uni.showToast({
                title: '订单已取消',
                icon: 'success'
              })
              // 刷新列表
              this.onRefresh()
            } catch (error) {
              uni.hideLoading()
              uni.showToast({
                title: '取消失败',
                icon: 'none'
              })
            }
          }
        }
      })
    },
    
    // 支付订单
    payOrder(orderId) {
      this.currentOrderId = orderId
      this.showPaymentModal = true
    },
    
    // 关闭支付弹窗
    closePaymentModal() {
      this.showPaymentModal = false
      this.selectedPaymentMethod = ''
    },
    
    // 选择支付方式
    selectPaymentMethod(method) {
      this.selectedPaymentMethod = method
    },
    
    // 确认支付
    async confirmPayment() {
      if (!this.selectedPaymentMethod) {
        uni.showToast({
          title: '请选择支付方式',
          icon: 'none'
        })
        return
      }
      
      try {
        uni.showLoading({ title: '支付中...' })
        
        // 将英文支付方式转换为中文
        const paymentMethodMap = {
          'wechat': '微信',
          'alipay': '支付宝'
        }
        const paymentMethodChinese = paymentMethodMap[this.selectedPaymentMethod]
        
        // 调用支付接口
        const { payOrder } = require('@/api/app/order')
        await payOrder(this.currentOrderId, paymentMethodChinese)
        
        uni.hideLoading()
        this.showPaymentModal = false
        this.selectedPaymentMethod = ''
        
        uni.showToast({
          title: '支付成功',
          icon: 'success',
          duration: 2000
        })
        
        // 刷新订单列表
        setTimeout(() => {
          this.onRefresh()
        }, 2000)
        
      } catch (error) {
        uni.hideLoading()
        uni.showToast({
          title: error.msg || '支付失败',
          icon: 'none'
        })
      }
    },
    
    // 确认收货
    confirmReceipt(orderId) {
      uni.showModal({
        title: '确认收货',
        content: '确认已收到商品吗？',
        success: async (res) => {
          if (res.confirm) {
            try {
              uni.showLoading({ title: '确认中...' })
              await confirmReceiptApi(orderId)
              uni.hideLoading()
              uni.showToast({
                title: '收货成功',
                icon: 'success'
              })
              // 刷新列表
              this.onRefresh()
            } catch (error) {
              uni.hideLoading()
              uni.showToast({
                title: '操作失败',
                icon: 'none'
              })
            }
          }
        }
      })
    },
    
    // 去评价
    goToReview(orderId) {
      uni.showToast({
        title: '跳转评价页面',
        icon: 'none'
      })
      // TODO: 跳转到评价页面
    },
    
    // 删除订单
    deleteOrder(orderId) {
      uni.showModal({
        title: '提示',
        content: '确定要删除该订单吗？',
        success: async (res) => {
          if (res.confirm) {
            try {
              uni.showLoading({ title: '删除中...' })
              await deleteOrderApi(orderId)
              uni.hideLoading()
              uni.showToast({
                title: '订单已删除',
                icon: 'success'
              })
              // 刷新列表
              this.onRefresh()
            } catch (error) {
              uni.hideLoading()
              uni.showToast({
                title: '删除失败',
                icon: 'none'
              })
            }
          }
        }
      })
    },
    
    // 再来一单
    buyAgain(order) {
      uni.showToast({
        title: '已添加到购物车',
        icon: 'success'
      })
      // TODO: 将订单商品添加到购物车
    },
    
    // 去购物
    goShopping() {
      uni.switchTab({
        url: '/pages/index'
      })
    }
  }
}
</script>

<style scoped lang="scss">
.orders-page {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 20rpx;
}

/* 自定义导航栏 */
.custom-navbar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  background: #fff;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);
}

.navbar-content {
  padding: 30rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.back-btn {
  width: 80rpx;
  height: 60rpx;
  display: flex;
  align-items: center;
  justify-content: flex-start;
  cursor: pointer;
}

.back-icon {
  width: 40rpx;
  height: 40rpx;
}

.navbar-title {
  font-size: 36rpx;
  font-weight: 600;
  color: #333;
  flex: 1;
  text-align: center;
}

.placeholder {
  width: 60rpx;
}

/* 下拉刷新指示器 */
.refresh-indicator {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 30rpx 0 15rpx;
  background: #f5f5f5;
}

.refresh-text {
  font-size: 26rpx;
  color: #666;
}

.refresh-indicator.refreshing .refresh-text {
  color: #1890ff;
}

/* 标签页 */
.tabs-container {
  position: fixed;
  top: 100rpx;
  left: 0;
  right: 0;
  z-index: 999;
  background: #fff;
  border-bottom: 1rpx solid #eee;
}

.tabs-scroll {
  white-space: nowrap;
}

.tabs {
  display: flex;
  padding: 0 20rpx;
}

.tab-item {
  position: relative;
  flex-shrink: 0;
  padding: 25rpx 30rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.tab-text {
  font-size: 28rpx;
  color: #666;
  transition: all 0.3s;
}

.tab-item.active .tab-text {
  color: #2a6bc9;
  font-weight: 600;
  font-size: 30rpx;
}

.tab-badge {
  position: absolute;
  top: 18rpx;
  right: 10rpx;
  background: #ff4d4f;
  color: #fff;
  font-size: 20rpx;
  padding: 2rpx 8rpx;
  border-radius: 20rpx;
  min-width: 32rpx;
  text-align: center;
}

.tab-indicator {
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 40rpx;
  height: 6rpx;
  background: #2a6bc9;
  border-radius: 3rpx;
}

/* 订单容器 */
.orders-container {
  margin-top: 190rpx;
  height: calc(100vh - 190rpx);
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 200rpx 0;
}

.empty-icon {
  width: 300rpx;
  height: 300rpx;
  opacity: 0.5;
}

.empty-text {
  margin-top: 30rpx;
  font-size: 28rpx;
  color: #999;
}

.go-shopping-btn {
  margin-top: 50rpx;
  background: linear-gradient(135deg, #2a6bc9 0%, #1a4a8c 100%);
  color: #fff;
  border: none;
  padding: 20rpx 60rpx;
  border-radius: 50rpx;
  font-size: 28rpx;
}

/* 订单列表 */
.order-list {
  padding: 20rpx;
}

.order-item {
  background: #fff;
  border-radius: 16rpx;
  margin-bottom: 20rpx;
  overflow: hidden;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
}

/* 订单头部 */
.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx 30rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.order-info {
  flex: 1;
}

.order-number {
  display: block;
  font-size: 26rpx;
  color: #333;
  font-weight: 500;
  margin-bottom: 8rpx;
}

.order-time {
  font-size: 22rpx;
  color: #999;
}

.order-status {
  font-size: 26rpx;
  font-weight: 600;
  padding: 8rpx 20rpx;
  border-radius: 20rpx;
}

.status-pending {
  color: #ff4d4f;
  background: #fff1f0;
}

.status-processing {
  color: #fa8c16;
  background: #fff7e6;
}

.status-shipping {
  color: #1890ff;
  background: #e6f7ff;
}

.status-received {
  color: #52c41a;
  background: #f6ffed;
}

.status-completed {
  color: #999;
  background: #f5f5f5;
}

.status-cancelled {
  color: #999;
  background: #f5f5f5;
}

/* 商品列表 */
.order-products {
  padding: 20rpx 30rpx;
}

.product-item {
  display: flex;
  margin-bottom: 20rpx;
}

.product-item:last-child {
  margin-bottom: 0;
}

.product-image {
  width: 160rpx;
  height: 160rpx;
  border-radius: 12rpx;
  flex-shrink: 0;
}

.product-info {
  flex: 1;
  margin-left: 20rpx;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.product-name {
  font-size: 28rpx;
  color: #333;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
}

.product-spec {
  font-size: 24rpx;
  color: #999;
  margin-top: 8rpx;
}

.product-price-qty {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 8rpx;
}

.product-price {
  font-size: 28rpx;
  color: #ff4d4f;
  font-weight: 600;
}

.product-quantity {
  font-size: 24rpx;
  color: #999;
}

/* 订单底部 */
.order-footer {
  padding: 20rpx 30rpx;
  border-top: 1rpx solid #f0f0f0;
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
}

.footer-left {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.total-label {
  font-size: 24rpx;
  color: #666;
}

.total-amount {
  display: flex;
  align-items: baseline;
  gap: 8rpx;
}

.total-text {
  font-size: 24rpx;
  color: #666;
}

.total-price {
  font-size: 32rpx;
  color: #ff4d4f;
  font-weight: 600;
}

.footer-right {
  display: flex;
  align-items: center;
  gap: 20rpx;
  flex-shrink: 0;
}

.action-btn {
  padding: 2rpx 24rpx;
  border-radius: 4rpx;
  font-size: 24rpx;
  border: 1rpx solid #ddd;
  background: #fff;
  color: #666;
}

.cancel-btn {
  color: #999;
}

.primary-btn {
  background: linear-gradient(135deg, #2a6bc9 0%, #1a4a8c 100%);
  color: #fff;
  border: none;
}

/* 加载状态 */
.loading-more, .no-more {
  text-align: center;
  padding: 30rpx 0;
}

.loading-text, .no-more-text {
  font-size: 24rpx;
  color: #999;
}

/* 支付弹窗样式 */
.payment-modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 9999;
  display: flex;
  align-items: flex-end;
  justify-content: center;
}

.payment-modal {
  width: 100%;
  background: #fff;
  border-radius: 32rpx 32rpx 0 0;
  animation: slideUp 0.3s ease-out;
}

@keyframes slideUp {
  from {
    transform: translateY(100%);
  }
  to {
    transform: translateY(0);
  }
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 40rpx 30rpx 30rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.modal-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #333;
}

.modal-close {
  font-size: 40rpx;
  color: #999;
  cursor: pointer;
  width: 60rpx;
  height: 60rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.payment-methods {
  padding: 30rpx;
}

.payment-item {
  display: flex;
  align-items: center;
  padding: 30rpx;
  border: 2rpx solid #e5e5e5;
  border-radius: 16rpx;
  margin-bottom: 20rpx;
  cursor: pointer;
  transition: all 0.3s;
}

.payment-item:last-child {
  margin-bottom: 0;
}

.payment-item.active {
  border-color: #2a6bc9;
  background: #f0f7ff;
}

.payment-icon {
  width: 80rpx;
  height: 80rpx;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20rpx;
  flex-shrink: 0;
}

.wechat-icon {
  background: #09BB07;
}

.alipay-icon {
  background: #1677FF;
}

.icon-text {
  font-size: 40rpx;
  font-weight: bold;
  color: #fff;
}

.payment-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.payment-name {
  font-size: 28rpx;
  color: #333;
  font-weight: 600;
  margin-bottom: 8rpx;
}

.payment-desc {
  font-size: 24rpx;
  color: #999;
}

.payment-radio {
  width: 40rpx;
  height: 40rpx;
  border: 2rpx solid #ddd;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.payment-item.active .payment-radio {
  border-color: #2a6bc9;
}

.radio-checked {
  width: 24rpx;
  height: 24rpx;
  background: #2a6bc9;
  border-radius: 50%;
}

.modal-footer {
  display: flex;
  gap: 20rpx;
  padding: 20rpx 30rpx 40rpx;
}

.modal-footer button {
  flex: 1;
  height: 88rpx;
  border-radius: 4rpx;
  font-size: 32rpx;
  font-weight: 600;
  border: none;
}

.cancel-btn {
  background: #f5f5f5;
  color: #666;
}

.confirm-btn {
  background: linear-gradient(135deg, #2a6bc9 0%, #1a4a8c 100%);
  color: #fff;
}
</style>
