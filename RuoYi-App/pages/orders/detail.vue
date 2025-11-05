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
      <view 
        class="address-section card-section" 
        :class="{ clickable: canChangeAddress }" 
        @click="canChangeAddress && changeAddress()"
      >
        <view class="section-header">
          <text class="section-title">收货信息</text>
          <text v-if="canChangeAddress" class="change-btn">更换地址 ›</text>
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
              <text class="product-spec">{{ product.spec }}</text>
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

      <!-- 评价信息 (已评价状态显示) -->
      <view v-if="orderInfo.review && orderInfo.review.content" class="review-section card-section">
        <view class="section-header">
          <text class="section-title">我的评价</text>
          <text class="review-time">{{ orderInfo.review.createTime }}</text>
        </view>
        <view class="review-content">
          <!-- 评分 -->
          <view class="review-rating">
            <text 
              v-for="(star, index) in 5" 
              :key="index" 
              class="star-icon"
              :class="{ active: index < orderInfo.review.rating }"
            >★</text>
            <text class="rating-text">{{ orderInfo.review.rating }}分</text>
          </view>
          <!-- 评价内容 -->
          <view class="review-text">{{ orderInfo.review.content }}</view>
          <!-- 评价图片（仅在有图片时显示） -->
          <view v-if="orderInfo.review.images && orderInfo.review.images.length > 0" class="review-images">
            <text style="color: #999; font-size: 24rpx;">共{{ orderInfo.review.images.length }}张图片</text>
            <image 
              v-for="(img, index) in orderInfo.review.images" 
              :key="index"
              :src="img" 
              class="review-image"
              mode="aspectFill"
              @click="previewImage(img, orderInfo.review.images)"
              @error="handleImageError(img, index)"
              @load="handleImageLoad(img, index)"
            ></image>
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
  confirmReceipt as confirmReceiptApi,
  updateOrderAddress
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
        },
        review: null  // 评价信息
      },
      // 支付相关
      showPaymentModal: false,
      selectedPaymentMethod: '',
      // 来源标签页（用于返回时定位）
      fromTab: null,
      // 是否正在更新地址
      isUpdatingAddress: false
    }
  },
  computed: {
    // 是否可以更换地址（只有待付款和待发货状态可以更换）
    canChangeAddress() {
      return this.orderInfo.status === 0 || this.orderInfo.status === 1
    }
  },
  onLoad(options) {
    // 检查登录状态，未登录则跳转
    if (!this.checkLogin()) {
      return
    }
    
    // 支持两种参数名：id 和 orderId
    if (options.id || options.orderId) {
      this.orderId = options.id || options.orderId
      this.loadOrderDetail()
    } else {
      uni.showToast({
        title: '订单ID不能为空',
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
  onShow() {
    // 检查是否从地址列表返回并选择了新地址
    const selectedAddr = uni.getStorageSync('selectedAddress')
    if (selectedAddr && !this.isUpdatingAddress) {
      this.updateAddress(selectedAddr)
      uni.removeStorageSync('selectedAddress')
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
          try {
            const { setAllowLoginAccess } = require('@/permission');
            setAllowLoginAccess(true);
          } catch (error) {
            // 设置失败，静默处理
          }
          
          uni.reLaunch({
            url: '/pages/login'
          })
        }, 1500)
        return false
      }
      return true
    },
    
    // 处理图片URL
    processImageUrl(imageUrl) {
      if (!imageUrl || imageUrl === '/static/logo.png') {
        return '/static/logo.png'
      }
      
      if (imageUrl.startsWith('http://') || imageUrl.startsWith('https://')) {
        try {
          const url = new URL(imageUrl)
          const pathname = url.pathname.split('/').map(segment => encodeURIComponent(decodeURIComponent(segment))).join('/')
          const encodedUrl = url.origin + pathname + url.search + url.hash
          return encodedUrl
        } catch (e) {
          return imageUrl
        }
      }
      
      try {
        const fullPath = config.baseUrl + imageUrl
        const url = new URL(fullPath)
        const pathname = url.pathname.split('/').map(segment => encodeURIComponent(decodeURIComponent(segment))).join('/')
        const encodedUrl = url.origin + pathname
        return encodedUrl
      } catch (e) {
        const fullUrl = config.baseUrl + imageUrl
        return fullUrl
      }
    },
    
    // 格式化SKU规格显示
    formatSkuSpec(specStr) {
      if (!specStr) return ''
      
      try {
        // 如果是JSON字符串，解析它
        let specObj
        if (typeof specStr === 'string' && (specStr.startsWith('{') || specStr.startsWith('['))) {
          specObj = JSON.parse(specStr)
        } else if (typeof specStr === 'object') {
          specObj = specStr
        } else {
          // 如果已经是格式化的字符串，直接返回
          return specStr
        }
        
        // 字段映射（中文显示）
        const fieldMap = {
          'color': '颜色',
          'size': '尺码',
          'style': '款式',
          'material': '材质',
          '颜色': '颜色',
          '尺码': '尺码',
          '款式': '款式',
          '材质': '材质'
        }
        
        // 格式化为 "颜色:黑色,尺码:M"
        const parts = []
        for (const [key, value] of Object.entries(specObj)) {
          if (value) {
            const label = fieldMap[key] || key
            parts.push(`${label}:${value}`)
          }
        }
        
        return parts.length > 0 ? parts.join(',') : ''
      } catch (e) {
        // 解析失败，返回原字符串
        return specStr
      }
    },
    
    // 加载订单详情
    async loadOrderDetail() {
      uni.showLoading({ title: '加载中...' })
      
      try {
        const res = await getOrderDetail(this.orderId)
        
        let data = null
        if (res.code === 200) {
          data = res.data
        } else if (res.data) {
          data = res.data
        } else {
          data = res
        }
        
        if (!data) {
          throw new Error('订单数据为空')
        }
        
        let items = data.items || []
        if (!Array.isArray(items)) {
          items = []
        }
        
        const products = items.map(item => {
          // 处理不同的字段名
          const productImage = item.productImage || item.image || '/static/logo.png'
          const productName = item.productName || item.name || '未知商品'
          const skuSpec = item.skuSpec || item.spec || ''
          const unitPrice = item.unitPrice || item.price || '0.00'
          const quantity = item.quantity || item.count || 0
          
          return {
            image: this.processImageUrl(productImage),
            name: productName,
            spec: this.formatSkuSpec(skuSpec),
            price: unitPrice,
            quantity: quantity
          }
        })
        
        // 计算商品总金额
        const productAmount = products.reduce((sum, item) => {
          return sum + (parseFloat(item.price) * item.quantity)
        }, 0).toFixed(2)
        
        // 格式化时间
        const formatTime = (timeStr) => {
          if (!timeStr) return ''
          if (typeof timeStr === 'string') {
            return timeStr.replace('T', ' ').substring(0, 19)
          }
          return timeStr
        }
        
        // 处理订单信息
        this.orderInfo = {
          // 基本信息
          orderNo: data.orderNumber || data.orderNo || '',
          status: data.status !== undefined && data.status !== null ? data.status : 0,
          
          // 时间信息
          createTime: formatTime(data.orderTime || data.createTime || ''),
          payTime: formatTime(data.paymentTime || data.payTime || ''),
          
          // 支付信息
          payMethod: this.getPaymentMethodText(data.paymentMethod || data.payMethod || ''),
          
          // 金额信息
          totalAmount: data.totalAmount ? String(data.totalAmount) : '0.00',
          actualAmount: data.actualAmount ? String(data.actualAmount) : (data.totalAmount ? String(data.totalAmount) : '0.00'),
          productAmount: productAmount,
          shippingFee: '0.00',  // 运费，如果后端有此字段可以使用
          discount: '0.00',     // 优惠，如果后端有此字段可以使用
          
          // 收货地址
          address: {
            name: data.consigneeName || data.receiverName || '',
            phone: data.consigneePhone || data.receiverPhone || '',
            fullAddress: data.consigneeAddress || data.address || ''
          },
          
          // 商品列表
          products: products,
          
          // 物流信息
          logistics: {
            company: this.getExpressCompany(data.deliverNumber || data.trackingNumber || ''),
            trackingNo: data.deliverNumber || data.trackingNumber || '',
            latestStatus: '商品正在配送中',  // 如果后端有此字段可以使用
            updateTime: formatTime(data.sendTime || data.shipTime || '')
          },
          
          // 评价信息（已完成状态时可能有评价）
          review: null
        }
        
        // 如果有评价信息，处理评价数据
        if (data.review) {
          const reviewData = data.review
          
          let images = []
          if (reviewData.imageList) {
            if (typeof reviewData.imageList === 'string') {
              const trimmed = reviewData.imageList.trim()
              if (trimmed && trimmed !== '' && trimmed !== 'null') {
                try {
                  images = JSON.parse(trimmed)
                  if (!Array.isArray(images)) {
                    images = [images]
                  }
                } catch (e) {
                  images = trimmed.split(',').map(img => img.trim()).filter(img => img)
                }
              }
            } else if (Array.isArray(reviewData.imageList)) {
              images = reviewData.imageList
            }
          }
          
          if (Array.isArray(images) && images.length > 0) {
            images = images.filter(img => img && img.trim()).map(img => this.processImageUrl(img))
          } else {
            images = []
          }
          
          this.orderInfo.review = {
            rating: reviewData.rating || 5,
            content: reviewData.content || '',
            images: images,
            createTime: formatTime(reviewData.reviewTime || reviewData.createTime || '')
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
    
    // 根据快递单号前两位识别快递公司
    getExpressCompany(trackingNo) {
      if (!trackingNo || trackingNo.length < 2) {
        return '物流公司'
      }
      
      // 获取前两位并转为大写
      const prefix = trackingNo.substring(0, 2).toUpperCase()
      
      // 快递公司编码映射表
      const companyMap = {
        'SF': '顺丰速运',
        'YT': '圆通速递',
        'YD': '韵达快递',
        'ST': '申通快递',
        'ZT': '中通快递',
        'JD': '京东物流',
        'JT': '极兔速递',
        'DB': '德邦快递',
        'EM': 'EMS',
        'YZ': '邮政包裹'
      }
      
      return companyMap[prefix] || '物流公司'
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
      // 获取页面栈
      const pages = getCurrentPages()
      
      if (pages.length > 1) {
        // 有上一页，使用 navigateBack
        if (this.fromTab !== null) {
          // 如果有来源标签页信息，返回到订单列表页并定位到对应标签
          uni.navigateBack({
            success: () => {
              // 返回成功后，通过事件总线通知订单列表页切换到对应标签
              uni.$emit('switchOrderTab', this.fromTab)
            },
            fail: () => {
              // 如果返回失败，直接跳转到订单列表页
              this.navigateToOrderList()
            }
          })
        } else {
          // 否则直接返回
          uni.navigateBack({
            fail: () => {
              // 如果返回失败，直接跳转到订单列表页
              this.navigateToOrderList()
            }
          })
        }
      } else {
        // 没有上一页，直接跳转到订单列表页
        this.navigateToOrderList()
      }
    },
    
    // 跳转到订单列表页
    navigateToOrderList() {
      if (this.fromTab !== null) {
        uni.redirectTo({
          url: `/pages/orders/index?tab=${this.fromTab}`
        })
      } else {
        uni.redirectTo({
          url: '/pages/orders/index'
        })
      }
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
              uni.showToast({
                title: '订单已取消',
                icon: 'success'
              })
              setTimeout(() => {
                uni.navigateBack()
              }, 1500)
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
      // 跳转到评价页面，传递订单ID和来源页面标识
      uni.navigateTo({
        url: `/pages/orders/review?orderId=${this.orderId}&fromPage=detail`
      })
    },
    
    // 图片加载成功
    handleImageLoad(img, index) {
      // 图片加载成功
    },
    
    // 图片加载失败
    handleImageError(img, index) {
      // 图片加载失败，静默处理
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
    },
    
    // 更换地址
    changeAddress() {
      uni.navigateTo({
        url: '/pages/orders/addresslist?mode=select'
      })
    },
    
    // 更新订单地址
    async updateAddress(selectedAddr) {
      if (this.isUpdatingAddress) return
      
      this.isUpdatingAddress = true
      
      try {
        uni.showLoading({ title: '更新中...' })
        
        // 调用后端API更新订单地址（只传addressId）
        const res = await updateOrderAddress(this.orderId, {
          addressId: selectedAddr.addressId
        })
        
        uni.hideLoading()
        
        if (res.code === 200 || res.success) {
          // 更新本地orderInfo显示
          this.orderInfo.address = {
            name: selectedAddr.receiverName,
            phone: selectedAddr.phone,
            fullAddress: selectedAddr.fullAddress
          }
          
          uni.showToast({
            title: '地址更新成功',
            icon: 'success'
          })
        } else {
          throw new Error(res.msg || '更新失败')
        }
      } catch (error) {
        uni.hideLoading()
        uni.showToast({
          title: error.msg || error.message || '更新地址失败',
          icon: 'none'
        })
      } finally {
        this.isUpdatingAddress = false
      }
    },
    
    // 预览评价图片
    previewImage(current, images) {
      uni.previewImage({
        current: current,
        urls: images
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
.address-section.clickable {
  cursor: pointer;
  transition: all 0.3s;
}

.address-section.clickable:active {
  transform: scale(0.98);
  opacity: 0.9;
}

.change-btn {
  font-size: 26rpx;
  color: #2a6bc9;
  font-weight: 500;
}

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

/* 评价信息 */
.review-section {
  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}

.review-time {
  font-size: 24rpx;
  color: #999;
}

.review-content {
  padding: 20rpx;
  background: #f8f9fa;
  border-radius: 12rpx;
}

.review-rating {
  display: flex;
  align-items: center;
  margin-bottom: 20rpx;
}

.star-icon {
  font-size: 40rpx;
  color: #ddd;
  margin-right: 8rpx;
}

.star-icon.active {
  color: #FFB800;
}

.rating-text {
  font-size: 26rpx;
  color: #666;
  margin-left: 10rpx;
}

.review-text {
  font-size: 28rpx;
  color: #333;
  line-height: 1.6;
  margin-bottom: 20rpx;
}

.review-images {
  display: flex;
  flex-wrap: wrap;
  gap: 15rpx;
}

.review-image {
  width: 200rpx;
  height: 200rpx;
  border-radius: 12rpx;
  background: #f0f0f0;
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
