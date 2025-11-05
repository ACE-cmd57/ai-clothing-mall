<template>
  <view class="review-page">
    <!-- 自定义导航栏 -->
    <view class="custom-navbar">
      <view class="navbar-content">
        <view class="back-btn" @click="goBack">
          <image src="/static/fanhui.png" class="back-icon" mode="aspectFit"></image>
        </view>
        <text class="navbar-title">发表评价</text>
        <view class="placeholder"></view>
      </view>
    </view>

    <scroll-view scroll-y class="content-scroll">
      <!-- 商品信息 -->
      <view class="product-info" v-if="productInfo">
        <image :src="productInfo.image" class="product-image" mode="aspectFill"></image>
        <view class="product-detail">
          <text class="product-name">{{ productInfo.name }}</text>
          <text class="product-spec" v-if="productInfo.spec">{{ productInfo.spec }}</text>
        </view>
      </view>

      <!-- 图片上传区域 -->
      <view class="upload-section">
        <view class="image-list">
          <!-- 已上传的图片 -->
          <view 
            v-for="(img, index) in imageList" 
            :key="index" 
            class="image-item"
          >
            <image :src="img" class="upload-image" mode="aspectFill"></image>
            <view class="delete-btn" @click="deleteImage(index)">
              <text class="delete-icon">×</text>
            </view>
          </view>
          
          <!-- 添加图片按钮 -->
          <view 
            v-if="imageList.length < 9" 
            class="upload-btn" 
            @click="chooseImage"
          >
            <text class="camera-icon">📷</text>
            <text class="upload-text">添加图片</text>
          </view>
        </view>
        <text class="upload-tip">最多上传9张图片</text>
      </view>

      <!-- 综合评分 -->
      <view class="rating-section">
        <text class="rating-label">综合评分</text>
        <view class="stars">
          <text 
            v-for="(star, index) in 5" 
            :key="index"
            class="star"
            :class="{ active: index < rating }"
            @click="setRating(index + 1)"
          >★</text>
        </view>
        <text class="rating-text">{{ ratingText }}</text>
      </view>

      <!-- 评价内容 -->
      <view class="content-section">
        <textarea 
          v-model="content"
          placeholder="多多描述商品和使用感受，更受欢迎哦"
          class="content-input"
          :maxlength="500"
          :auto-height="false"
          placeholder-class="placeholder-text"
        />
        <text class="char-count">{{ content.length }}/500</text>
      </view>

      <!-- 底部占位 -->
      <view class="bottom-placeholder"></view>
    </scroll-view>

    <!-- 提交按钮 -->
    <view class="submit-section">
      <button 
        class="submit-btn" 
        @click="submitReview"
        :disabled="isSubmitting"
      >
        {{ isSubmitting ? '提交中...' : '提交评价' }}
      </button>
    </view>
  </view>
</template>

<script>
import { getToken } from '@/utils/auth'
import config from '@/config'
import { getOrderDetail, reviewOrder } from '@/api/app/order'

export default {
  data() {
    return {
      orderId: '',
      productId: '',
      productInfo: null,
      rating: 5, // 默认5星
      content: '',
      imageList: [],
      isSubmitting: false,
      fromPage: '' // 记录来源页面
    }
  },
  computed: {
    ratingText() {
      const texts = ['很差', '较差', '一般', '满意', '很好']
      return texts[this.rating - 1] || ''
    }
  },
  onLoad(options) {
    // 检查登录状态
    if (!getToken()) {
      uni.showToast({
        title: '请先登录',
        icon: 'none'
      })
      setTimeout(() => {
        uni.navigateBack()
      }, 1500)
      return
    }

    // 获取订单ID
    if (options.orderId) {
      this.orderId = options.orderId
      this.loadOrderInfo()
    } else {
      uni.showToast({
        title: '订单信息缺失',
        icon: 'none'
      })
      setTimeout(() => {
        uni.navigateBack()
      }, 1500)
      return
    }
    
    // 记录来源页面
    if (options.fromPage) {
      this.fromPage = options.fromPage
    }
  },
  methods: {
    // 返回
    goBack() {
      uni.navigateBack()
    },
    
    // 格式化SKU规格显示
    formatSkuSpec(specStr) {
      if (!specStr) return '默认规格'
      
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
        
        return parts.length > 0 ? parts.join(',') : '默认规格'
      } catch (e) {
        // 解析失败，返回原字符串
        return specStr || '默认规格'
      }
    },

    // 加载订单信息
    async loadOrderInfo() {
      try {
        uni.showLoading({ title: '加载中...' })
        const res = await getOrderDetail(this.orderId)
        
        if (res.code === 200 && res.data) {
          const orderData = res.data
          
          // 获取第一个商品信息（items字段是订单明细列表）
          if (orderData.items && orderData.items.length > 0) {
            const firstItem = orderData.items[0]
            this.productId = firstItem.productId
            this.productInfo = {
              image: this.processImageUrl(firstItem.productImage),
              name: firstItem.productName,
              spec: this.formatSkuSpec(firstItem.skuSpec)
            }
          } else {
            // 如果没有商品信息，使用默认数据
            this.productInfo = {
              image: '/static/logo.png',
              name: '商品名称',
              spec: '默认规格'
            }
          }
        }
        
        uni.hideLoading()
      } catch (error) {
        uni.hideLoading()
        uni.showToast({
          title: '加载订单信息失败',
          icon: 'none'
        })
      }
    },
    
    // 处理图片URL
    processImageUrl(imageUrl) {
      if (!imageUrl) {
        return '/static/logo.png'
      }
      if (imageUrl.startsWith('http')) {
        return imageUrl
      }
      return config.baseUrl + imageUrl
    },

    // 设置评分
    setRating(rating) {
      this.rating = rating
    },

    // 选择图片
    chooseImage() {
      const remainCount = 9 - this.imageList.length
      uni.chooseImage({
        count: remainCount,
        sizeType: ['compressed'],
        sourceType: ['album', 'camera'],
        success: (res) => {
          this.imageList = this.imageList.concat(res.tempFilePaths)
        }
      })
    },

    // 删除图片
    deleteImage(index) {
      uni.showModal({
        title: '提示',
        content: '确定要删除这张图片吗？',
        success: (res) => {
          if (res.confirm) {
            this.imageList.splice(index, 1)
          }
        }
      })
    },

    // 上传图片到服务器
    async uploadImages() {
      if (this.imageList.length === 0) {
        return []
      }

      const uploadPromises = this.imageList.map((imagePath, index) => {
        return new Promise((resolve, reject) => {
          uni.uploadFile({
            url: config.baseUrl + '/common/upload',
            filePath: imagePath,
            name: 'file',
            header: {
              'Authorization': 'Bearer ' + getToken()
            },
            success: (res) => {
              try {
                const data = typeof res.data === 'string' ? JSON.parse(res.data) : res.data
                let fileUrl = data.url || data.fileName || data.data || data.imgUrl || data.path
                
                if (!fileUrl && data.msg && typeof data.msg === 'string' && data.msg.includes('upload')) {
                  let filePath = data.msg.replace(/\\/g, '/')
                  const uploadPattern = /upload\/\d{4}/
                  const match = filePath.match(uploadPattern)
                  
                  if (match) {
                    const uploadIndex = filePath.indexOf(match[0])
                    filePath = filePath.substring(uploadIndex)
                    fileUrl = '/profile/' + filePath
                  } else {
                    const lastUploadIndex = filePath.lastIndexOf('upload/')
                    if (lastUploadIndex >= 0) {
                      filePath = filePath.substring(lastUploadIndex)
                      fileUrl = '/profile/' + filePath
                    }
                  }
                }
                
                if (fileUrl) {
                  if (!fileUrl.startsWith('http')) {
                    fileUrl = config.baseUrl + fileUrl
                  }
                  resolve(fileUrl)
                  return
                }
                
                if (data.code === 500 || (data.code !== 200 && data.code !== '200')) {
                  reject(new Error(data.msg || '上传失败'))
                } else {
                  reject(new Error('未获取到文件URL'))
                }
              } catch (e) {
                reject(new Error('解析上传结果失败: ' + e.message))
              }
            },
            fail: (err) => {
              reject(err)
            }
          })
        })
      })

      try {
        const uploadedUrls = await Promise.all(uploadPromises)
        return uploadedUrls
      } catch (error) {
        throw error
      }
    },

    // 提交评价
    async submitReview() {
      // 验证
      if (!this.content.trim()) {
        uni.showToast({
          title: '请输入评价内容',
          icon: 'none'
        })
        return
      }

      if (this.content.trim().length < 10) {
        uni.showToast({
          title: '评价内容至少10个字',
          icon: 'none'
        })
        return
      }

      this.isSubmitting = true

      try {
        uni.showLoading({ title: '提交中...' })

        // 上传图片
        let imageUrls = []
        if (this.imageList.length > 0) {
          try {
            uni.showLoading({ title: `上传图片中(0/${this.imageList.length})...` })
            imageUrls = await this.uploadImages()
          } catch (error) {
            // 图片上传失败，自动继续提交（不带图片）
            imageUrls = []
            uni.showLoading({ title: '提交评价中...' })
          }
        }

        // 提交评价
        const reviewData = {
          rating: this.rating,
          content: this.content.trim(),
          imageList: imageUrls.length > 0 ? JSON.stringify(imageUrls) : null
        }

        const res = await reviewOrder(this.orderId, reviewData)

        uni.hideLoading()

        if (res.code === 200) {
          uni.showToast({
            title: '评价成功',
            icon: 'success',
            duration: 1500
          })
          
          // 缩短延迟，快速返回
          setTimeout(() => {
            this.navigateBackToSource()
          }, 1500)
        } else {
          throw new Error(res.msg || '提交失败')
        }
      } catch (error) {
        uni.hideLoading()
        uni.showToast({
          title: error.msg || error.message || '提交失败',
          icon: 'none',
          duration: 2000
        })
      } finally {
        this.isSubmitting = false
      }
    },
    
    // 返回到来源页面
    navigateBackToSource() {
      // 根据来源页面决定返回路径
      if (this.fromPage === 'detail') {
        // 从订单详情页来的，返回到详情页
        uni.navigateBack()
      } else if (this.fromPage === 'list') {
        // 从订单列表页来的，返回到列表页（可能需要跳过详情页）
        const pages = getCurrentPages()
        // 查找订单列表页在页面栈中的位置
        let orderListIndex = -1
        for (let i = pages.length - 1; i >= 0; i--) {
          if (pages[i].route === 'pages/orders/index') {
            orderListIndex = i
            break
          }
        }
        if (orderListIndex >= 0) {
          // 计算需要返回几层
          const delta = pages.length - 1 - orderListIndex
          uni.navigateBack({ delta })
        } else {
          // 找不到订单列表页，就返回上一页
          uni.navigateBack()
        }
      } else {
        // 默认返回上一页
        uni.navigateBack()
      }
    }
  }
}
</script>

<style scoped lang="scss">
.review-page {
  min-height: 100vh;
  background: #F5F5F5;
}

/* 自定义导航栏 */
.custom-navbar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  background: #FFF;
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
  padding: 20rpx;
}

/* 商品信息 */
.product-info {
  background: #FFF;
  padding: 24rpx;
  border-radius: 16rpx;
  display: flex;
  margin-bottom: 20rpx;
}

.product-image {
  width: 120rpx;
  height: 120rpx;
  border-radius: 12rpx;
  flex-shrink: 0;
}

.product-detail {
  flex: 1;
  margin-left: 20rpx;
  display: flex;
  flex-direction: column;
}

.product-name {
  font-size: 28rpx;
  color: #333;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.product-spec {
  font-size: 24rpx;
  color: #999;
  margin-top: 8rpx;
}

/* 图片上传区域 */
.upload-section {
  background: #FFF;
  padding: 24rpx;
  border-radius: 16rpx;
  margin-bottom: 20rpx;
}

.image-list {
  display: flex;
  flex-wrap: wrap;
  gap: 20rpx;
}

.image-item {
  position: relative;
  width: 200rpx;
  height: 200rpx;
}

.upload-image {
  width: 100%;
  height: 100%;
  border-radius: 12rpx;
}

.delete-btn {
  position: absolute;
  top: -10rpx;
  right: -10rpx;
  width: 48rpx;
  height: 48rpx;
  background: rgba(0, 0, 0, 0.6);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.delete-icon {
  color: #FFF;
  font-size: 40rpx;
  line-height: 40rpx;
  font-weight: 300;
}

.upload-btn {
  width: 200rpx;
  height: 200rpx;
  border: 2rpx dashed #DDD;
  border-radius: 12rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #FAFAFA;
}

.camera-icon {
  font-size: 80rpx;
  margin-bottom: 10rpx;
}

.upload-text {
  font-size: 24rpx;
  color: #999;
}

.upload-tip {
  font-size: 24rpx;
  color: #999;
  margin-top: 20rpx;
  display: block;
}

/* 评分区域 */
.rating-section {
  background: #FFF;
  padding: 24rpx;
  border-radius: 16rpx;
  margin-bottom: 20rpx;
  display: flex;
  align-items: center;
}

.rating-label {
  font-size: 28rpx;
  color: #333;
  font-weight: 500;
  margin-right: 30rpx;
}

.stars {
  display: flex;
  gap: 10rpx;
  margin-right: 20rpx;
}

.star {
  font-size: 60rpx;
  color: #E5E5E5;
  transition: color 0.3s;
}

.star.active {
  color: #FFB800;
}

.rating-text {
  font-size: 28rpx;
  color: #FFB800;
  font-weight: 500;
}

/* 评价内容 */
.content-section {
  background: #FFF;
  padding: 24rpx;
  border-radius: 16rpx;
  margin-bottom: 20rpx;
}

.content-input {
  width: 100%;
  min-height: 300rpx;
  font-size: 28rpx;
  color: #333;
  line-height: 1.6;
  padding: 20rpx;
  background: #F8F8F8;
  border-radius: 12rpx;
  box-sizing: border-box;
}

.placeholder-text {
  color: #CCC;
}

.char-count {
  display: block;
  text-align: right;
  font-size: 24rpx;
  color: #999;
  margin-top: 10rpx;
}

/* 底部占位 */
.bottom-placeholder {
  height: 120rpx;
}

/* 提交按钮 */
.submit-section {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 20rpx;
  background: #FFF;
  box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.05);
}

.submit-btn {
  width: 100%;
  height: 88rpx;
  background: linear-gradient(135deg, #FF6B6B 0%, #FF4444 100%);
  color: #FFF;
  font-size: 32rpx;
  font-weight: 600;
  border-radius: 50rpx;
  border: none;
  box-shadow: 0 4rpx 12rpx rgba(255, 68, 68, 0.3);
  transition: all 0.3s;
}

.submit-btn:active {
  background: linear-gradient(135deg, #FF5252 0%, #FF3333 100%);
  box-shadow: 0 2rpx 8rpx rgba(255, 68, 68, 0.4);
  transform: translateY(2rpx);
}

.submit-btn[disabled] {
  background: #CCC;
  box-shadow: none;
}
</style>
