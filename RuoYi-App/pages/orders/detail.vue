<template>
  <view class="order-detail-page">
    <!-- 自定义导航栏 -->
    <view class="custom-navbar">
      <view class="navbar-content">
        <view class="back-btn" @click="goBack">
          <image src="/static/fanhui.png" class="back-icon" mode="aspectFit"></image>
        </view>
        <text class="navbar-title">订单详情</text>
        <view class="placeholder"></view>
      </view>
    </view>

    <scroll-view scroll-y class="content-scroll">
      <!-- 订单状态 -->
      <view class="status-section">
        <text class="status-text">{{ orderInfo.statusText }}</text>
        <text v-if="orderInfo.statusDesc" class="status-desc">{{ orderInfo.statusDesc }}</text>
      </view>

      <!-- 物流信息 (待收货状态显示) -->
      <view v-if="orderInfo.status === 2" class="logistics-section card-section">
        <view class="section-header">
          <text class="section-title">物流信息</text>
          <view class="view-more" @click="viewLogistics">
            <text>查看物流</text>
            <text class="iconfont icon-right"></text>
          </view>
        </view>
        <view class="logistics-info">
          <view class="logistics-company">
            <text class="company-name">{{ orderInfo.logistics.company }}</text>
            <text class="tracking-number">{{ orderInfo.logistics.trackingNo }}</text>
          </view>
          <view class="logistics-latest">
            {{ orderInfo.logistics.latestStatus }}
          </view>
          <view class="logistics-time">{{ orderInfo.logistics.updateTime }}</view>
        </view>
      </view>

      <!-- 收货地址 -->
      <view class="address-section card-section">
        <view class="section-header">
          <text class="section-title">收货信息</text>
        </view>
        <view class="address-content">
          <view class="address-header">
            <text class="receiver-name">{{ orderInfo.address.name }}</text>
            <text class="receiver-phone">{{ orderInfo.address.phone }}</text>
          </view>
          <view class="address-detail">
            {{ orderInfo.address.fullAddress }}
          </view>
        </view>
      </view>

      <!-- 商品信息 -->
      <view class="products-section card-section">
        <view class="section-header">
          <text class="section-title">商品信息</text>
        </view>
        <view class="products-list">
          <view 
            v-for="(product, index) in orderInfo.products" 
            :key="index"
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
      </view>

      <!-- 费用明细 -->
      <view class="cost-section card-section">
        <view class="section-header">
          <text class="section-title">费用明细</text>
        </view>
        <view class="cost-list">
          <view class="cost-item">
            <text class="cost-label">商品金额</text>
            <text class="cost-value">¥{{ orderInfo.productAmount }}</text>
          </view>
          <view class="cost-item">
            <text class="cost-label">运费</text>
            <text class="cost-value">¥{{ orderInfo.shippingFee }}</text>
          </view>
          <view class="cost-item">
            <text class="cost-label">优惠</text>
            <text class="cost-value discount">-¥{{ orderInfo.discount }}</text>
          </view>
          <view class="cost-item total">
            <text class="cost-label">实付款</text>
            <text class="cost-value total-price">¥{{ orderInfo.totalAmount }}</text>
          </view>
        </view>
      </view>

      <!-- 订单信息 -->
      <view class="info-section card-section">
        <view class="section-header">
          <text class="section-title">订单信息</text>
        </view>
        <view class="info-list">
          <view class="info-item">
            <text class="info-label">订单号</text>
            <view class="info-value-wrapper">
              <text class="info-value">{{ orderInfo.orderNo }}</text>
              <text class="copy-btn" @click="copyOrderNo">复制</text>
            </view>
          </view>
          <view class="info-item">
            <text class="info-label">创建时间</text>
            <text class="info-value">{{ orderInfo.createTime }}</text>
          </view>
          <view class="info-item" v-if="orderInfo.payTime">
            <text class="info-label">支付时间</text>
            <text class="info-value">{{ orderInfo.payTime }}</text>
          </view>
          <view class="info-item" v-if="orderInfo.payMethod">
            <text class="info-label">支付方式</text>
            <text class="info-value">{{ orderInfo.payMethod }}</text>
          </view>
        </view>
      </view>

      <!-- 底部占位 -->
      <view class="bottom-placeholder"></view>
    </scroll-view>

    <!-- 底部操作栏 -->
    <view class="bottom-actions">
      <view class="actions-left">
        <button class="action-btn outline-btn" @click="contactService">
          <text class="iconfont icon-kefu"></text>
          <text>联系客服</text>
        </button>
      </view>
      <view class="actions-right">
        <!-- 根据订单状态显示不同按钮 -->
        <button 
          v-if="orderInfo.status === 0"
          class="action-btn outline-btn"
          @click="cancelOrder"
        >取消订单</button>
        <button 
          v-if="orderInfo.status === 0"
          class="action-btn primary-btn"
          @click="payOrder"
        >立即支付</button>
        
        <button 
          v-if="orderInfo.status === 2"
          class="action-btn primary-btn"
          @click="confirmReceipt"
        >确认收货</button>
        
        <button 
          v-if="orderInfo.status === 4"
          class="action-btn primary-btn"
          @click="goToReview"
        >去评价</button>
        
        <button 
          v-if="orderInfo.status === 3"
          class="action-btn primary-btn"
          @click="buyAgain"
        >再来一单</button>
      </view>
    </view>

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
import config from '@/config'
import { getToken } from '@/utils/auth'
import { 
  getOrderDetail, 
  cancelOrder as cancelOrderApi, 
  confirmReceipt as confirmReceiptApi 
} from '@/api/app/order'

export default {
  name: 'OrderDetail',
  data() {
    return {
      orderId: '',
      orderInfo: {
        orderNo: '',
        status: 0,
        statusText: '',
        statusDesc: '',
        createTime: '',
        payTime: '',
        payMethod: '',
        totalAmount: '0.00',
        productAmount: '0.00',
        shippingFee: '0.00',
        discount: '0.00',
        address: {
          name: '',
          phone: '',
          fullAddress: ''
        },
        products: [],
        logistics: {
          company: '',
          trackingNo: '',
          latestStatus: '',
          updateTime: ''
        }
      },
      // 支付相关
      showPaymentModal: false,
      selectedPaymentMethod: '',
      // 来源标签页（用于返回时定位）
      fromTab: null
    }
  },
  onLoad(options) {
    // 检查登录状态，未登录则跳转
    if (!this.checkLogin()) {
      return
    }
    
    // 支持 id 和 orderId 两种参数名
    const orderId = options.id || options.orderId
    if (orderId) {
      this.orderId = orderId
      this.loadOrderDetail()
    } else {
      uni.showToast({
        title: '订单ID不存在',
        icon: 'none'
      })
      setTimeout(() => {
        uni.navigateBack()
      }, 1500)
    }
    // 保存来源标签页信息，用于返回时定位
    if (options.fromTab !== undefined) {
      this.fromTab = parseInt(options.fromTab)
    }
  },
  methods: {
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
    
    // 加载订单详情
    async loadOrderDetail() {
      if (!this.orderId) {
        uni.showToast({
          title: '订单ID不存在',
          icon: 'none'
        })
        return
      }
      
      uni.showLoading({ title: '加载中...' })
      
      try {
        console.log('加载订单详情，订单ID:', this.orderId)
        const res = await getOrderDetail(this.orderId)
        console.log('订单详情接口返回:', res)
        
        const data = res.data || res
        console.log('订单详情数据:', data)
        
        // 处理商品列表数据，映射字段名并处理图片URL
        console.log('订单商品列表原始数据:', data.items)
        const products = (data.items && data.items.length > 0) 
          ? data.items.map(item => {
              console.log('处理商品项:', item)
              // 处理商品图片URL（如果是多个图片，取第一个）
              let imageUrl = item.productImage || '/static/logo.png'
              if (imageUrl && imageUrl.includes(',')) {
                imageUrl = imageUrl.split(',')[0].trim()
              }
              
              // 尝试多种可能的字段名
              const skuSpecValue = item.skuSpec || item.specInfo || item.spec || ''
              const formattedSpec = this.formatSkuSpec(skuSpecValue)
              
              return {
                image: this.processImageUrl(imageUrl),
                name: item.productName || '未知商品',
                spec: formattedSpec,
                price: item.unitPrice || item.price || '0.00',
                quantity: item.quantity || item.count || 0
              }
            })
          : []
        
        // 计算商品总金额
        const productAmount = products.reduce((sum, item) => {
          return sum + (parseFloat(item.price) * item.quantity)
        }, 0).toFixed(2)
        
        // 处理订单信息
        this.orderInfo = {
          // 基本信息
          orderNo: data.orderNumber || '',
          status: data.status || 0,
          
          // 时间信息
          createTime: data.orderTime || '',
          payTime: data.paymentTime || '',
          
          // 支付信息
          payMethod: this.getPaymentMethodText(data.paymentMethod),
          
          // 金额信息
          totalAmount: data.totalAmount || '0.00',
          actualAmount: data.actualAmount || data.totalAmount || '0.00',
          productAmount: productAmount,
          shippingFee: '0.00',  // 运费，如果后端有此字段可以使用
          discount: '0.00',     // 优惠，如果后端有此字段可以使用
          
          // 收货地址
          address: {
            name: data.consigneeName || '',
            phone: data.consigneePhone || '',
            fullAddress: data.consigneeAddress || ''
          },
          
          // 商品列表
          products: products,
          
          // 物流信息
          logistics: {
            company: '顺丰速运',  // 如果后端有此字段可以使用
            trackingNo: data.deliverNumber || '',
            latestStatus: '商品正在配送中',  // 如果后端有此字段可以使用
            updateTime: data.sendTime || ''
          }
        }
        
        // 生成状态文本
        const statusMap = {
          0: '待付款',
          1: '待发货',
          2: '待收货',
          3: '已完成',
          4: '待评价',
          5: '已取消'
        }
        this.orderInfo.statusText = statusMap[this.orderInfo.status] || '未知状态'
        
        // 生成状态描述
        const descMap = {
          0: '请尽快完成支付',
          1: '商家正在备货中，请耐心等待',
          2: '商品正在配送中，请耐心等待',
          3: '感谢您的购买',
          4: '订单已完成，期待您的评价',
          5: '订单已取消'
        }
        this.orderInfo.statusDesc = descMap[this.orderInfo.status] || ''
        
      } catch (error) {
        console.error('加载订单详情失败:', error)
        uni.showToast({
          title: '加载失败',
          icon: 'none'
        })
        
        // 加载失败后返回上一页
        setTimeout(() => {
          uni.navigateBack()
        }, 1500)
      } finally {
        uni.hideLoading()
      }
    },
    
    // 获取支付方式文本
    getPaymentMethodText(method) {
      if (!method) return ''
      const methodMap = {
        'wechat': '微信支付',
        'alipay': '支付宝',
        'balance': '余额支付',
        'bank': '银行卡支付'
      }
      return methodMap[method] || method
    },
    
    // 获取状态图标类
    getStatusIconClass(status) {
      const classMap = {
        0: 'icon-pending',
        1: 'icon-processing',
        2: 'icon-shipping',
        3: 'icon-received',
        4: 'icon-completed',
        5: 'icon-cancelled'
      }
      return classMap[status] || ''
    },
    
    // 获取状态图标
    getStatusIcon(status) {
      const iconMap = {
        0: 'icon-fukuan',
        1: 'icon-daifahuo',
        2: 'icon-logistics',
        3: 'icon-daipinjia',
        4: 'icon-success',
        5: 'icon-close'
      }
      return iconMap[status] || 'icon-info'
    },
    
    // 返回
    // 返回订单列表页（如果有来源标签页，则返回到对应的标签页）
    goBack() {
      // 检查是否有上一页可以返回
      const pages = getCurrentPages()
      if (pages.length > 1) {
        // 有上一页，使用 navigateBack
        if (this.fromTab !== null) {
          // 如果有来源标签页信息，返回到订单列表页并定位到对应标签
          uni.navigateBack({
            delta: 1,
            success: () => {
              // 返回成功后，通过事件总线通知订单列表页切换到对应标签
              setTimeout(() => {
                uni.$emit('switchOrderTab', this.fromTab)
              }, 100)
            },
            fail: (err) => {
              console.error('返回失败:', err)
              // 如果返回失败，尝试跳转到订单列表页
              this.fallbackToOrderList()
            }
          })
        } else {
          // 否则直接返回
          uni.navigateBack({
            delta: 1,
            fail: (err) => {
              console.error('返回失败:', err)
              // 如果返回失败，尝试跳转到订单列表页
              this.fallbackToOrderList()
            }
          })
        }
      } else {
        // 没有上一页，跳转到订单列表页
        this.fallbackToOrderList()
      }
    },
    
    // 回退到订单列表页（当无法返回时使用）
    fallbackToOrderList() {
      uni.redirectTo({
        url: '/pages/orders/index',
        fail: () => {
          // 如果 redirectTo 也失败，尝试使用 switchTab（如果订单列表是 tabBar）
          uni.switchTab({
            url: '/pages/mine/index',
            fail: () => {
              // 最后的回退方案：跳转到首页
              uni.switchTab({
                url: '/pages/index'
              })
            }
          })
        }
      })
    },
    
    // 查看物流
    viewLogistics() {
      uni.showToast({
        title: '查看物流详情',
        icon: 'none'
      })
      // TODO: 跳转到物流详情页
    },
    
    // 复制订单号
    copyOrderNo() {
      uni.setClipboardData({
        data: this.orderInfo.orderNo,
        success: () => {
          uni.showToast({
            title: '已复制订单号',
            icon: 'success'
          })
        }
      })
    },
    
    // 联系客服
    contactService() {
      uni.showToast({
        title: '联系客服',
        icon: 'none'
      })
      // TODO: 打开客服对话
    },
    
    // 取消订单
    cancelOrder() {
      uni.showModal({
        title: '取消订单',
        content: '确定要取消该订单吗？',
        success: async (res) => {
          if (res.confirm) {
            try {
              uni.showLoading({ title: '取消中...' })
              await cancelOrderApi(this.orderId)
              uni.hideLoading()
              
              // 重新加载订单详情，更新订单状态
              await this.loadOrderDetail()
              
              uni.showToast({
                title: '订单已取消',
                icon: 'success',
                duration: 2000
              })
              
              // 延迟返回，使用 goBack 方法确保正确处理来源标签页
              setTimeout(() => {
                this.goBack()
              }, 2000)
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
    payOrder() {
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
        await payOrder(this.orderId, paymentMethodChinese)
        
        uni.hideLoading()
        this.showPaymentModal = false
        this.selectedPaymentMethod = ''
        
        uni.showToast({
          title: '支付成功',
          icon: 'success',
          duration: 2000
        })
        
        // 重新加载订单详情
        setTimeout(() => {
          this.loadOrderDetail()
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
    confirmReceipt() {
      uni.showModal({
        title: '确认收货',
        content: '确认已收到商品吗？',
        success: async (res) => {
          if (res.confirm) {
            try {
              uni.showLoading({ title: '确认中...' })
              await confirmReceiptApi(this.orderId)
              uni.hideLoading()
              uni.showToast({
                title: '收货成功',
                icon: 'success'
              })
              // 重新加载订单详情
              this.loadOrderDetail()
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
    goToReview() {
      // 跳转到评价页面，传递订单ID
      uni.navigateTo({
        url: `/pages/review/index?orderId=${this.orderId}`
      })
    },
    
    // 再来一单
    buyAgain() {
      if (!this.orderInfo.products || this.orderInfo.products.length === 0) {
        uni.showToast({
          title: '订单没有商品',
          icon: 'none'
        })
        return
      }
      
      // 提示用户
      uni.showModal({
        title: '再来一单',
        content: `将订单中的${this.orderInfo.products.length}件商品加入购物车？`,
        success: (res) => {
          if (res.confirm) {
            // TODO: 调用购物车API添加商品
            // 这里需要根据实际的购物车API实现
            uni.showToast({
              title: '已添加到购物车',
              icon: 'success'
            })
            
            // 延迟跳转到购物车
            setTimeout(() => {
              uni.switchTab({
                url: '/pages/cart/cart'
              })
            }, 1500)
          }
        }
      })
    }
  }
}
</script>

<style scoped lang="scss">
.order-detail-page {
  min-height: 100vh;
  background: #f5f5f5;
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
  width: 60rpx;
  height: 60rpx;
  display: flex;
  align-items: center;
  justify-content: center;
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

/* 内容滚动区 */
.content-scroll {
  margin-top: 120rpx;
  height: calc(100vh - 240rpx);
}

/* 订单状态 */
.status-section {
  background: linear-gradient(135deg, #2a6bc9 0%, #1a4a8c 100%);
  padding: 50rpx 30rpx;
  text-align: center;
  color: #fff;
}

.status-text {
  display: block;
  font-size: 40rpx;
  font-weight: 600;
  margin-bottom: 15rpx;
}

.status-desc {
  font-size: 26rpx;
  opacity: 0.9;
}

/* 卡片样式 */
.card-section {
  background: #fff;
  margin: 20rpx;
  border-radius: 16rpx;
  padding: 30rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30rpx;
}

.section-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #333;
}

.view-more {
  display: flex;
  align-items: center;
  font-size: 26rpx;
  color: #999;
}

/* 物流信息 */
.logistics-info {
  padding: 20rpx;
  background: #f8f9fa;
  border-radius: 12rpx;
}

.logistics-company {
  display: flex;
  justify-content: space-between;
  margin-bottom: 15rpx;
}

.company-name {
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
}

.tracking-number {
  font-size: 24rpx;
  color: #999;
}

.logistics-latest {
  font-size: 26rpx;
  color: #666;
  line-height: 1.6;
  margin-bottom: 10rpx;
}

.logistics-time {
  font-size: 24rpx;
  color: #999;
}

/* 收货地址 */
.address-content {
  padding: 20rpx;
  background: #f8f9fa;
  border-radius: 12rpx;
}

.address-header {
  display: flex;
  align-items: center;
  margin-bottom: 15rpx;
}

.receiver-name {
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
  margin-right: 20rpx;
}

.receiver-phone {
  font-size: 26rpx;
  color: #666;
}

.address-detail {
  font-size: 26rpx;
  color: #666;
  line-height: 1.6;
}

/* 商品列表 */
.product-item {
  display: flex;
  padding: 20rpx 0;
  border-bottom: 1rpx solid #f0f0f0;
}

.product-item:last-child {
  border-bottom: none;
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
  margin-top: 10rpx;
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

/* 费用明细 */
.cost-item {
  display: flex;
  justify-content: space-between;
  padding: 15rpx 0;
  font-size: 26rpx;
}

.cost-label {
  color: #666;
}

.cost-value {
  color: #333;
}

.cost-value.discount {
  color: #ff4d4f;
}

.cost-item.total {
  border-top: 1rpx solid #f0f0f0;
  padding-top: 20rpx;
  margin-top: 10rpx;
}

.cost-item.total .cost-label {
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
}

.total-price {
  font-size: 32rpx !important;
  color: #ff4d4f !important;
  font-weight: 600;
}

/* 订单信息 */
.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15rpx 0;
  font-size: 26rpx;
}

.info-label {
  color: #666;
}

.info-value-wrapper {
  display: flex;
  align-items: center;
}

.info-value {
  color: #333;
}

.copy-btn {
  margin-left: 20rpx;
  padding: 4rpx 16rpx;
  background: #2a6bc9;
  color: #fff;
  border-radius: 20rpx;
  font-size: 22rpx;
}

/* 底部占位 */
.bottom-placeholder {
  height: 120rpx;
}

/* 底部操作栏 */
.bottom-actions {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: #fff;
  padding: 20rpx 30rpx;
  box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.05);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.actions-right {
  display: flex;
  gap: 20rpx;
}

.action-btn {
  padding: 2rpx 30rpx;
  border-radius: 4rpx;
  font-size: 26rpx;
  display: flex;
  align-items: center;
  gap: 10rpx;
}

.outline-btn {
  background: #fff;
  color: #666;
  border: 1rpx solid #ddd;
}

.primary-btn {
  background: linear-gradient(135deg, #2a6bc9 0%, #1a4a8c 100%);
  color: #fff;
  border: none;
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
  font-size: 28rpx;
  font-weight: 600;
  border: none;
}

.modal-footer .cancel-btn {
  background: #f5f5f5;
  color: #666;
}

.modal-footer .confirm-btn {
  background: linear-gradient(135deg, #2a6bc9 0%, #1a4a8c 100%);
  color: #fff;
}
</style>
