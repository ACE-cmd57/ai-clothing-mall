<template>
  <view class="order-confirm-page">
    <!-- 自定义导航栏 -->
    <view class="custom-navbar">
      <view class="navbar-content">
        <view class="back-btn" @click="goBack">
          <text class="back-icon">◁</text>
        </view>
        <text class="navbar-title">确认订单</text>
        <view class="placeholder"></view>
      </view>
    </view>

    <scroll-view scroll-y class="content-scroll">
      <!-- 收货地址 -->
      <view class="address-section" @click="selectAddress">
        <view v-if="selectedAddress" class="address-info">
          <view class="address-header">
            <text class="receiver-name">{{ selectedAddress.receiverName }}</text>
            <text class="receiver-phone">{{ selectedAddress.phone }}</text>
          </view>
          <text class="address-detail">{{ selectedAddress.fullAddress }}</text>
        </view>
        <view v-else class="address-empty">
          <text class="add-address-text">+ 添加收货地址</text>
        </view>
        <text class="arrow-icon">></text>
      </view>

      <!-- 商品列表 -->
      <view class="products-section">
        <view class="section-title">商品信息</view>
        <view class="product-list">
          <view v-for="(item, index) in orderItems" :key="index" class="product-item">
            <image :src="item.image || '/static/logo.png'" class="product-image" mode="aspectFill"></image>
            <view class="product-info">
              <text class="product-name">{{ item.name || item.productName }}</text>
              <text class="product-spec" v-if="item.spec">{{ item.spec }}</text>
              <view class="product-price-row">
                <text class="product-price">¥{{ item.price }}</text>
                <text class="product-count">x{{ item.count || item.quantity }}</text>
              </view>
            </view>
          </view>
        </view>
      </view>

      <!-- 订单信息 -->
      <view class="order-info-section">
        <view class="info-row">
          <text class="info-label">商品合计</text>
          <text class="info-value">¥{{ totalAmount.toFixed(2) }}</text>
        </view>
        <view class="info-row">
          <text class="info-label">运费</text>
          <text class="info-value">免运费</text>
        </view>
        <view class="info-row total-row">
          <text class="info-label">实付金额</text>
          <text class="info-value total-amount">¥{{ totalAmount.toFixed(2) }}</text>
        </view>
      </view>
    </scroll-view>

    <!-- 底部提交栏 -->
    <view class="bottom-bar">
      <view class="total-info">
        <text class="total-label">合计：</text>
        <text class="total-price">¥{{ totalAmount.toFixed(2) }}</text>
      </view>
      <button class="submit-btn" @click="submitOrder" :disabled="isSubmitting || !selectedAddress">
        {{ isSubmitting ? '提交中...' : '提交订单' }}
      </button>
    </view>
  </view>
</template>

<script>
import { createOrder } from '@/api/app/order'
import { listCart, getCart } from '@/api/app/cart'
import { getProduct } from '@/api/app/product'
import { listAddress } from '@/api/app/address'
import { getToken } from '@/utils/auth'
import config from '@/config'

export default {
  name: 'OrderConfirm',
  data() {
    return {
      // 来源类型：'cart' 从购物车结算，'product' 从商品详情立即购买
      sourceType: 'cart',
      cartIds: '', // 购物车ID列表，逗号分隔
      cartIdArray: [], // 购物车ID数组，用于提交订单
      productId: '', // 商品ID（立即购买时使用）
      productCount: 1, // 商品数量（立即购买时使用）
      
      // 订单商品列表
      orderItems: [],
      
      // 收货地址
      selectedAddress: null,
      
      // 提交状态
      isSubmitting: false
    }
  },
  computed: {
    totalAmount() {
      return this.orderItems.reduce((sum, item) => {
        const price = parseFloat(item.price) || 0
        const count = parseInt(item.count || item.quantity) || 1
        return sum + price * count
      }, 0)
    },
    totalCount() {
      return this.orderItems.reduce((sum, item) => {
        return sum + (parseInt(item.count || item.quantity) || 1)
      }, 0)
    }
  },
  onLoad(options) {
    // 获取页面参数
    if (options.cartIds) {
      // 从购物车结算
      this.sourceType = 'cart'
      this.cartIds = options.cartIds
      this.loadCartItems()
    } else if (options.productId) {
      // 从商品详情立即购买
      this.sourceType = 'product'
      this.productId = options.productId
      this.productCount = parseInt(options.count || 1)
      this.loadProductItem()
    }
    
    // 加载默认地址
    this.loadDefaultAddress()
  },
  onShow() {
    // 从地址列表页面返回时，检查是否选择了地址
    const selectedAddr = uni.getStorageSync('selectedAddress')
    if (selectedAddr) {
      this.selectedAddress = selectedAddr
      // 清除缓存
      uni.removeStorageSync('selectedAddress')
    }
  },
  methods: {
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
    
    // 从购物车加载商品
    async loadCartItems() {
      try {
        uni.showLoading({ title: '加载中...' })
        
        const cartIdArray = this.cartIds.split(',').filter(id => id).map(id => parseInt(id))
        if (cartIdArray.length === 0) {
          uni.showToast({ title: '请选择商品', icon: 'none' })
          setTimeout(() => {
            uni.navigateBack()
          }, 1500)
          return
        }
        
        // 保存cartId数组，用于提交订单时删除购物车
        this.cartIdArray = cartIdArray
        
        // 获取购物车商品详情
        const cartItems = []
        for (const cartId of cartIdArray) {
          try {
            const res = await getCart(cartId)
            if (res && res.data) {
              const data = res.data
              // 从嵌套对象中获取商品信息
              const appProduct = data.appProduct || data.appMallProduct || {}
              const appProductSku = data.appProductSku || data.appMallProductSku || {}
              
              // 获取SKU规格信息（优先使用specInfo字段）
              let spec = ''
              if (appProductSku.specInfo) {
                // 如果有specInfo字段，直接使用
                spec = appProductSku.specInfo
              } else if (appProductSku.color || appProductSku.size) {
                // 兜底方案：手动组合color和size
                const parts = []
                if (appProductSku.color) parts.push(appProductSku.color)
                if (appProductSku.size) parts.push(appProductSku.size)
                spec = parts.join(',')
              }
              
              // 处理图片URL
              let imageUrl = appProduct.neturl || '/static/logo.png'
              if (imageUrl && imageUrl !== '/static/logo.png') {
                imageUrl = this.processImageUrl(imageUrl)
              }
              
              cartItems.push({
                productId: data.productId,
                skuId: data.skuId,
                price: data.price, // 购物车中的价格
                count: data.count,
                name: appProduct.productName || '商品',
                image: imageUrl,
                spec: this.formatSkuSpec(spec)
              })
            }
          } catch (e) {
            // 获取购物车商品失败，跳过该商品
          }
        }
        
        this.orderItems = cartItems
        uni.hideLoading()
      } catch (error) {
        uni.hideLoading()
        uni.showToast({ title: '加载失败', icon: 'none' })
      }
    },
    
    // 从商品详情加载商品（立即购买）
    async loadProductItem() {
      try {
        uni.showLoading({ title: '加载中...' })
        
        const res = await getProduct(this.productId)
        if (res && res.data) {
          const product = res.data
          this.orderItems = [{
            productId: product.id || product.productId,
            skuId: null,
            price: product.price || 0,
            count: this.productCount,
            name: product.name || product.productName || '商品',
            image: product.mainImage || product.neturl || '/static/logo.png',
            spec: ''
          }]
        }
        
        uni.hideLoading()
      } catch (error) {
        uni.hideLoading()
        uni.showToast({ title: '加载失败', icon: 'none' })
        setTimeout(() => {
          uni.navigateBack()
        }, 1500)
      }
    },
    
    // 加载默认地址
    async loadDefaultAddress() {
      try {
        // 调用地址列表API，获取默认地址
        const res = await listAddress({ isDefault: 1 })
        
        if (res && res.code === 200 && res.rows && res.rows.length > 0) {
          const defaultAddr = res.rows[0]
          this.selectedAddress = {
            addressId: defaultAddr.adressId,  // 注意：字段名为 adressId
            receiverName: defaultAddr.receiverName,
            phone: defaultAddr.phone,
            province: defaultAddr.province || '',
            city: defaultAddr.city || '',
            district: defaultAddr.district || '',
            region: defaultAddr.region,
            detailAddress: defaultAddr.detailAddress,
            fullAddress: `${defaultAddr.region} ${defaultAddr.detailAddress}`
          }
        } else {
          // 如果没有默认地址，获取第一个地址
          const allRes = await listAddress({})
          if (allRes && allRes.code === 200 && allRes.rows && allRes.rows.length > 0) {
            const firstAddr = allRes.rows[0]
            this.selectedAddress = {
              addressId: firstAddr.adressId,
              receiverName: firstAddr.receiverName,
              phone: firstAddr.phone,
              province: firstAddr.province || '',
              city: firstAddr.city || '',
              district: firstAddr.district || '',
              region: firstAddr.region,
              detailAddress: firstAddr.detailAddress,
              fullAddress: `${firstAddr.region} ${firstAddr.detailAddress}`
            }
          }
        }
      } catch (error) {
        // 加载失败，不显示地址
        this.selectedAddress = null
      }
    },
    
    // 选择收货地址
    selectAddress() {
      // 跳转到地址列表页面
      uni.navigateTo({
        url: '/pages/orders/addresslist?mode=select'
      })
    },
    
    // 提交订单
    async submitOrder() {
      if (!this.selectedAddress) {
        uni.showToast({ title: '请选择收货地址', icon: 'none' })
        return
      }
      
      if (this.orderItems.length === 0) {
        uni.showToast({ title: '请选择商品', icon: 'none' })
        return
      }
      
      if (this.isSubmitting) {
        return
      }
      
      this.isSubmitting = true
      
      try {
        uni.showLoading({ title: '提交中...', mask: true })
        
        // 构造订单数据
        const orderData = {
          addressId: this.selectedAddress.addressId,
          totalCount: this.totalCount,
          totalAmount: this.totalAmount,
          paymentMethod: '微信支付', // 默认支付方式
          orderItems: this.orderItems.map(item => ({
            productId: item.productId,
            skuId: item.skuId || null,
            price: parseFloat(item.price) || 0,
            count: parseInt(item.count || item.quantity) || 1,
            amount: (parseFloat(item.price) || 0) * (parseInt(item.count || item.quantity) || 1)
          }))
        }
        
        // 如果是从购物车结算，传递cartIds用于删除购物车商品
        if (this.sourceType === 'cart' && this.cartIdArray && this.cartIdArray.length > 0) {
          orderData.cartIds = this.cartIdArray
        }
        
        // 调用创建订单API
        const res = await createOrder(orderData)
        
        uni.hideLoading()
        
        if (res && res.code === 200) {
          uni.showToast({ 
            title: '订单创建成功', 
            icon: 'success',
            duration: 2000
          })
          
          // 跳转到订单详情页
          setTimeout(() => {
            // 从返回的数据中获取订单ID
            const orderId = res.data || res.orderId || (res.data && res.data.orderId)
            if (orderId) {
              uni.redirectTo({
                url: `/pages/orders/detail?orderId=${orderId}`
              })
            } else {
              // 如果没有返回订单ID，跳转到订单列表
              uni.redirectTo({
                url: '/pages/orders/index'
              })
            }
          }, 2000)
        } else {
          throw new Error(res.msg || res.message || '创建订单失败')
        }
        
      } catch (error) {
        uni.hideLoading()
        uni.showToast({ 
          title: error.message || '提交订单失败，请重试', 
          icon: 'none',
          duration: 2000
        })
        this.isSubmitting = false
      }
    },
    
    // 处理图片URL，支持多种路径格式
    processImageUrl(imageUrl) {
      if (!imageUrl || String(imageUrl).trim() === '' || String(imageUrl).trim() === 'null') {
        return '/static/logo.png'
      }
      
      let processedUrl = String(imageUrl).trim()
      
      // 如果是完整URL（http:// 或 https://），直接使用
      if (processedUrl.startsWith('http://') || processedUrl.startsWith('https://')) {
        return processedUrl
      }
      // 如果是 /profile/ 路径（后端上传的文件），需要拼接baseUrl
      else if (processedUrl.startsWith('/profile/')) {
        const baseUrl = config.baseUrl || 'http://localhost:8080'
        return baseUrl + processedUrl
      }
      // 如果是 /static/ 路径（前端静态资源），保持原样
      else if (processedUrl.startsWith('/static/')) {
        return processedUrl
      }
      // 如果是相对路径，添加/前缀
      else if (!processedUrl.startsWith('/')) {
        return '/' + processedUrl
      }
      // 其他情况保持原样
      return processedUrl
    },
    
    // 返回
    goBack() {
      uni.navigateBack()
    }
  }
}
</script>

<style scoped>
.order-confirm-page {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 60px;
}

/* 自定义导航栏 */
.custom-navbar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: 44px;
  background-color: #fff;
  border-bottom: 1px solid #e5e5e5;
  z-index: 100;
}

.navbar-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 100%;
  padding: 0 15px;
}

.back-btn {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.back-icon {
  font-size: 24px;
  color: #333;
}

.navbar-title {
  font-size: 18px;
  font-weight: bold;
  color: #333;
}

.placeholder {
  width: 40px;
}

/* 内容区域 */
.content-scroll {
  margin-top: 44px;
  height: calc(100vh - 44px - 60px);
}

/* 收货地址 */
.address-section {
  background-color: #fff;
  padding: 20px 15px;
  margin-bottom: 10px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  position: relative;
}

.address-info {
  flex: 1;
}

.address-header {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
}

.receiver-name {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-right: 15px;
}

.receiver-phone {
  font-size: 14px;
  color: #666;
}

.address-detail {
  font-size: 14px;
  color: #666;
  line-height: 20px;
}

.address-empty {
  flex: 1;
  text-align: center;
}

.add-address-text {
  font-size: 16px;
  color: #999;
}

.arrow-icon {
  font-size: 18px;
  color: #999;
  margin-left: 10px;
}

/* 商品列表 */
.products-section {
  background-color: #fff;
  margin-bottom: 10px;
}

.section-title {
  padding: 15px;
  font-size: 16px;
  font-weight: bold;
  color: #333;
  border-bottom: 1px solid #f0f0f0;
}

.product-list {
  padding: 0 15px;
}

.product-item {
  display: flex;
  padding: 15px 0;
  border-bottom: 1px solid #f0f0f0;
}

.product-item:last-child {
  border-bottom: none;
}

.product-image {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  margin-right: 12px;
  background-color: #f5f5f5;
}

.product-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.product-name {
  font-size: 14px;
  color: #333;
  line-height: 20px;
  margin-bottom: 5px;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
}

.product-spec {
  font-size: 12px;
  color: #999;
  margin-bottom: 8px;
}

.product-price-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.product-price {
  font-size: 16px;
  font-weight: bold;
  color: #ff4444;
}

.product-count {
  font-size: 14px;
  color: #666;
}

/* 订单信息 */
.order-info-section {
  background-color: #fff;
  padding: 15px;
}

.info-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 0;
}

.info-label {
  font-size: 14px;
  color: #666;
}

.info-value {
  font-size: 14px;
  color: #333;
}

.total-row {
  margin-top: 10px;
  padding-top: 15px;
  border-top: 1px solid #f0f0f0;
}

.total-amount {
  font-size: 18px;
  font-weight: bold;
  color: #ff4444;
}

/* 底部提交栏 */
.bottom-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 60px;
  background-color: #fff;
  border-top: 1px solid #e5e5e5;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 15px;
  z-index: 100;
}

.total-info {
  display: flex;
  align-items: baseline;
}

.total-label {
  font-size: 14px;
  color: #666;
  margin-right: 5px;
}

.total-price {
  font-size: 20px;
  font-weight: bold;
  color: #ff4444;
}

.submit-btn {
  height: 44px;
  line-height: 44px;
  padding: 0 30px;
  background-color: #ff4444;
  color: #fff;
  border-radius: 22px;
  font-size: 16px;
  border: none;
}

.submit-btn[disabled] {
  background-color: #ffcccc;
  color: #fff;
}
</style>

