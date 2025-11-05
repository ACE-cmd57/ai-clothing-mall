<template>
  <view class="aitryon-container">
    <!-- 自定义导航栏 -->
    <view class="custom-navbar">
      <view class="navbar-content">
        <view class="back-btn" @click="goBack">
          <image src="/static/fanhui.png" class="back-icon" mode="aspectFit"></image>
        </view>
        <text class="navbar-title">AI试衣</text>
        <view class="placeholder"></view>
      </view>
    </view>

    <view class="cloth-section">
      <!-- 上衣选择 -->
      <view class="cloth-item">
        <view class="cloth-title">
          <text class="title-text">上衣</text>
        </view>
        <picker :value="topIndex" :range="top_garment_urls" range-key="name" @change="onTopChange">
          <view class="picker-view">
            <text class="picker-text">{{ topSelectedName }}</text>
            <view class="iconfont icon-right picker-arrow"></view>
          </view>
        </picker>
        <image :src="top_garment_url" mode="aspectFit" class="cloth-image"></image>
      </view>

      <!-- 下装选择 -->
      <view class="cloth-item">
        <view class="cloth-title">
          <text class="title-text">下装</text>
        </view>
        <picker :value="bottomIndex" :range="bottom_garment_urls" range-key="name" @change="onBottomChange">
          <view class="picker-view">
            <text class="picker-text">{{ bottomSelectedName }}</text>
            <view class="iconfont icon-right picker-arrow"></view>
          </view>
        </picker>
        <image :src="bottom_garment_url" mode="aspectFit" class="cloth-image"></image>
      </view>

      <!-- 模特选择 -->
      <view class="cloth-item">
        <view class="cloth-title">
          <text class="title-text">模特</text>
        </view>
        <picker :value="personIndex" :range="person_image_urls" range-key="name" @change="onPersonChange">
          <view class="picker-view">
            <text class="picker-text">{{ personSelectedName }}</text>
            <view class="iconfont icon-right picker-arrow"></view>
          </view>
        </picker>
        <image :src="person_image_url" mode="aspectFit" class="cloth-image"></image>
      </view>

      <!-- 穿衣效果图 -->
      <view class="cloth-item result-item">
        <view class="cloth-title">
          <text class="title-text">穿衣效果图</text>
        </view>
        <view v-if="!image_url" class="placeholder-view">
          <text class="placeholder-text">点击"AI穿衣"生成效果图</text>
        </view>
        <image v-if="image_url" :src="image_url" mode="aspectFit" class="cloth-image result-image"></image>
      </view>
    </view>

    <!-- AI穿衣按钮 -->
    <view class="button-section">
      <button class="try-button" @click="tryCloth" :disabled="isProcessing">
        <text v-if="!isProcessing">AI穿衣</text>
        <text v-else>处理中...</text>
      </button>
    </view>

<!--    聊天区域
    <view class="chat-section">
      <view class="message-display">
        <text class="message-text">{{ currentMessages || '等待输入...' }}</text>
      </view>
      <view class="input-section">
        <textarea
          v-model="userInput"
          :placeholder="getPlaceholder()"
          class="input-textarea"
          :auto-height="true"
          :maxlength="500"
        ></textarea>
        <button class="send-button" @click="sendMessage" :disabled="!userInput.trim() || isSending">
          <text>发送</text>
        </button>
      </view>
    </view> -->
  </view>
</template>

<script>
import { chatAPI } from '@/services/api'
import { listProduct } from '@/api/app/product'
import config from '@/config'

export default {
  name: 'AITryOn',
  data() {
    return {
      currentMessages: '',
      userInput: '',
      taskId: '',
      image_url: '',
      intervalId: undefined,
      taskNum: undefined,
      isProcessing: false,
      isSending: false,
      
      // 索引值
      topIndex: 0,
      bottomIndex: 0,
      personIndex: 0,
      
      // 实际URL值
      top_garment_url: '',
      bottom_garment_url: '',
      person_image_url: '',
      
      // 选项数组（带名称和URL，从数据库加载）
      top_garment_urls: [],
      bottom_garment_urls: [],
      person_image_urls: [],
      
      // 配置：分类ID映射（可根据实际分类调整）
      // 上衣分类ID（如：T恤、衬衫等上衣类别的ID）
      topCategoryIds: ['3'], // 默认T恤分类ID为3
      // 下装分类ID（如：裤子、裙子等下装类别的ID）
      bottomCategoryIds: ['4'], // 默认连衣裙分类ID为4，可根据实际情况调整
      // 模特分类ID（如果有专门分类，否则可以为空数组）
      modelCategoryIds: [] // 如果没有专门的模特分类，可以为空
    }
  },
  computed: {
    topSelectedName() {
      return this.top_garment_urls[this.topIndex] ? this.top_garment_urls[this.topIndex].name : '请选择上衣'
    },
    bottomSelectedName() {
      return this.bottom_garment_urls[this.bottomIndex] ? this.bottom_garment_urls[this.bottomIndex].name : '请选择下装'
    },
    personSelectedName() {
      return this.person_image_urls[this.personIndex] ? this.person_image_urls[this.personIndex].name : '请选择模特'
    }
  },
  onLoad() {
    // 页面加载时从数据库获取图片
    this.loadTryOnImages()
  },
  beforeDestroy() {
    if (this.intervalId) {
      clearInterval(this.intervalId)
    }
  },
  methods: {
    // 返回上一页
    goBack() {
      // 获取页面栈
      const pages = getCurrentPages()
      
      if (pages.length > 1) {
        // 有上一页，使用 navigateBack
        uni.navigateBack({
          fail: () => {
            // 如果返回失败，跳转到"我的"页面
            this.navigateToMine()
          }
        })
      } else {
        // 没有上一页，跳转到"我的"页面
        this.navigateToMine()
      }
    },
    
    // 跳转到"我的"页面
    navigateToMine() {
      // "我的"页面是 tabBar 页面，使用 switchTab
      uni.switchTab({
        url: '/pages/mine/index',
        fail: () => {
          // 如果 switchTab 失败，使用 redirectTo 作为备选
          uni.redirectTo({
            url: '/pages/mine/index'
          })
        }
      })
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
    
    // 从数据库加载试衣图片
    async loadTryOnImages() {
      uni.showLoading({ title: '加载中...' })
      
      try {
        // 并行加载上衣、下装和模特图片
        const [topProducts, bottomProducts, modelProducts] = await Promise.all([
          // 加载上衣商品（通过分类ID筛选）
          this.loadProductsByCategoryIds(this.topCategoryIds),
          // 加载下装商品（通过分类ID筛选）
          this.loadProductsByCategoryIds(this.bottomCategoryIds),
          // 加载模特（通过分类ID筛选，如果没有分类则使用默认模特）
          this.loadProductsByCategoryIds(this.modelCategoryIds)
        ])
        
        // 处理上衣数据
        this.top_garment_urls = topProducts.map(product => ({
          name: product.productName || '上衣',
          url: this.processImageUrl(product.neturl || product.thumb)
        }))
        
        // 处理下装数据
        this.bottom_garment_urls = bottomProducts.map(product => ({
          name: product.productName || '下装',
          url: this.processImageUrl(product.neturl || product.thumb)
        }))
        
        // 处理模特数据（如果没有数据，使用默认模特）
        if (modelProducts.length > 0) {
          this.person_image_urls = modelProducts.map(product => ({
            name: product.productName || '模特',
            url: this.processImageUrl(product.neturl || product.thumb)
          }))
        } else {
          // 如果没有模特分类，使用默认模特（可以保留原有逻辑或从数据库单独查询）
          this.person_image_urls = [
            { name: '模特1', url: 'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_models/02.png' },
            { name: '模特2', url: 'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_models/01.png' },
            { name: '模特3', url: 'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_models/03.png' }
          ]
        }
        
        // 设置默认选中的第一个选项
        if (this.top_garment_urls.length > 0) {
          this.topIndex = 0
          this.top_garment_url = this.top_garment_urls[0].url
        }
        if (this.bottom_garment_urls.length > 0) {
          this.bottomIndex = 0
          this.bottom_garment_url = this.bottom_garment_urls[0].url
        }
        if (this.person_image_urls.length > 0) {
          this.personIndex = 0
          this.person_image_url = this.person_image_urls[0].url
        }
        
        // 如果都没有数据，显示提示
        if (this.top_garment_urls.length === 0 && this.bottom_garment_urls.length === 0) {
          uni.showToast({
            title: '暂无商品数据',
            icon: 'none',
            duration: 2000
          })
        }
        
      } catch (error) {
        console.error('加载试衣图片失败:', error)
        uni.showToast({
          title: '加载失败，请重试',
          icon: 'none'
        })
        // 加载失败时使用默认数据（可选）
        this.initDefaultImages()
      } finally {
        uni.hideLoading()
      }
    },
    
    // 根据分类ID加载商品
    async loadProductsByCategoryIds(categoryIds) {
      if (!categoryIds || categoryIds.length === 0) {
        return []
      }
      
      try {
        // 并行查询所有分类的商品
        const promises = categoryIds.map(categoryId => 
          listProduct({
            categoryId: categoryId,
            status: 0, // 只获取上架的商品
            pageNum: 1,
            pageSize: 100 // 获取足够多的商品
          })
        )
        
        const results = await Promise.all(promises)
        
        // 合并所有结果
        let allProducts = []
        results.forEach(res => {
          const products = res.rows || res.data || []
          allProducts = allProducts.concat(products)
        })
        
        return allProducts
      } catch (error) {
        console.error('加载商品失败:', error)
        return []
      }
    },
    
    // 初始化默认图片（作为备用）
    initDefaultImages() {
      this.top_garment_urls = [
        { name: '上衣1', url: 'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_clothes/03.jpg' },
        { name: '上衣2', url: 'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_clothes/04.png' }
      ]
      this.bottom_garment_urls = [
        { name: '下装1', url: 'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_clothes/06.jpg' },
        { name: '下装2', url: 'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_clothes/07.webp' }
      ]
      this.person_image_urls = [
        { name: '模特1', url: 'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_models/02.png' },
        { name: '模特2', url: 'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_models/01.png' }
      ]
      
      if (this.top_garment_urls.length > 0) {
        this.top_garment_url = this.top_garment_urls[0].url
      }
      if (this.bottom_garment_urls.length > 0) {
        this.bottom_garment_url = this.bottom_garment_urls[0].url
      }
      if (this.person_image_urls.length > 0) {
        this.person_image_url = this.person_image_urls[0].url
      }
    },
    
    getPlaceholder() {
      return '输入消息，可上传图片、音频或视频...'
    },
    
    onTopChange(e) {
      this.topIndex = e.detail.value
      if (this.top_garment_urls[this.topIndex]) {
        this.top_garment_url = this.top_garment_urls[this.topIndex].url
      }
    },
    
    onBottomChange(e) {
      this.bottomIndex = e.detail.value
      if (this.bottom_garment_urls[this.bottomIndex]) {
        this.bottom_garment_url = this.bottom_garment_urls[this.bottomIndex].url
      }
    },
    
    onPersonChange(e) {
      this.personIndex = e.detail.value
      if (this.person_image_urls[this.personIndex]) {
        this.person_image_url = this.person_image_urls[this.personIndex].url
      }
    },
    
    async sendMessage() {
      const message = this.userInput.trim()
      if (!message) return
      
      this.isSending = true
      this.userInput = ''
      this.currentMessages = ''
      
      try {
        const reader = await chatAPI.sendMessage(message)
        const decoder = new TextDecoder('utf-8')
        let accumulatedContent = ''
        let flag = true
        
        while (flag) {
          const { done, value } = await reader.read()
          if (done) {
            flag = false
            break
          }
          accumulatedContent += decoder.decode(value)
          this.currentMessages = accumulatedContent
        }
      } catch (error) {
        console.error('发送消息失败:', error)
        if (error.status === 401 || error.message.includes('认证失败')) {
          uni.showModal({
            title: '提示',
            content: '认证失败，请先登录',
            showCancel: false,
            success: (modalRes) => {
              if (modalRes.confirm) {
                uni.reLaunch({
                  url: '/pages/login'
                })
              }
            }
          })
        } else {
          uni.showToast({
            title: error.message || '发送失败，请重试',
            icon: 'none'
          })
        }
      } finally {
        this.isSending = false
      }
    },
    
    tryCloth() {
      if (this.isProcessing) {
        return
      }
      
      this.isProcessing = true
      this.image_url = ''
      
      const cloth = {
        top_garment_url: this.top_garment_url,
        bottom_garment_url: this.bottom_garment_url,
        person_image_url: this.person_image_url
      }
      
      chatAPI.trycloth(cloth)
        .then(async res => {
          // 检查响应状态
          if (!res.ok) {
            if (res.status === 401) {
              // 认证失败
              const errorData = await res.json().catch(() => ({ msg: '认证失败，请重新登录' }))
              this.isProcessing = false
              uni.showModal({
                title: '提示',
                content: errorData.msg || '认证失败，请先登录',
                showCancel: false,
                success: (modalRes) => {
                  if (modalRes.confirm) {
                    uni.reLaunch({
                      url: '/pages/login'
                    })
                  }
                }
              })
              return
            }
            throw new Error(`HTTP error! status: ${res.status}`)
          }
          return res.json()
        })
        .then(res => {
          if (!res) return // 如果是401已经处理，直接返回
          
          console.log(res)
          if (res.code === 200) {
            console.log('Task ID:', res.data)
            this.taskId = res.data
            this.taskNum = 0
            uni.showToast({
              title: '开始生成，请稍候...',
              icon: 'none',
              duration: 2000
            })
            
            // 增加轮询次数到20次（最多100秒）
            this.intervalId = setInterval(() => {
              this.taskNum += 1
              if (this.taskNum > 20) {
                clearInterval(this.intervalId)
                this.isProcessing = false
                console.log('轮询超时')
                uni.showToast({
                  title: '生成超时，请重试',
                  icon: 'none'
                })
              } else {
                this.getCloth()
              }
            }, 5000)
          } else {
            this.isProcessing = false
            console.error('创建任务失败:', res.msg || res.message)
            uni.showToast({
              title: res.msg || res.message || '创建任务失败',
              icon: 'none'
            })
          }
        })
        .catch(err => {
          this.isProcessing = false
          console.error('请求失败:', err)
          uni.showToast({
            title: err.message || '请求失败，请重试',
            icon: 'none'
          })
        })
    },
    
    getCloth() {
      chatAPI.getcloth(this.taskId)
        .then(async res => {
          // 检查响应状态
          if (!res.ok) {
            if (res.status === 401) {
              // 认证失败，停止轮询
              this.isProcessing = false
              clearInterval(this.intervalId)
              const errorData = await res.json().catch(() => ({ msg: '认证失败，请重新登录' }))
              uni.showModal({
                title: '提示',
                content: errorData.msg || '认证失败，请先登录',
                showCancel: false,
                success: (modalRes) => {
                  if (modalRes.confirm) {
                    uni.reLaunch({
                      url: '/pages/login'
                    })
                  }
                }
              })
              return null
            }
            throw new Error(`HTTP error! status: ${res.status}`)
          }
          return res.json()
        })
        .then(res => {
          if (!res) return // 如果是401已经处理，直接返回
          
          console.log('任务状态查询结果:', res)
          if (!res || !res.code) {
            console.error('响应格式错误:', res)
            return
          }
          if (res.code === 200) {
            // 任务成功完成
            this.image_url = res.data
            this.isProcessing = false
            clearInterval(this.intervalId)
            console.log('图片URL:', res.data)
            uni.showToast({
              title: '生成成功',
              icon: 'success'
            })
          } else if (res.code === 202) {
            // 任务还在处理中，继续等待
            console.log(res.msg || res.message || '任务处理中，请稍候...')
          } else if (res.code === 500) {
            // 任务失败，停止轮询
            this.isProcessing = false
            clearInterval(this.intervalId)
            console.error('任务失败:', res.msg || res.message)
            uni.showToast({
              title: res.msg || res.message || '任务失败',
              icon: 'none'
            })
          } else {
            // 其他情况
            console.log('任务状态:', res.msg || res.message || '未知状态')
          }
        })
        .catch(err => {
          console.error('查询任务状态失败:', err)
          // 如果是在轮询过程中出错，可以考虑停止轮询
          if (this.taskNum > 10) {
            this.isProcessing = false
            clearInterval(this.intervalId)
            uni.showToast({
              title: '查询失败，请重试',
              icon: 'none'
            })
          }
        })
    }
  }
}
</script>

<style lang="scss" scoped>
.aitryon-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%);
  padding: 20rpx;
  padding-top: 120rpx;
  box-sizing: border-box;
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

.cloth-section {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
  margin-bottom: 30rpx;
}

.cloth-item {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 16rpx;
  padding: 20rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.08);
}

.cloth-title {
  margin-bottom: 15rpx;
}

.title-text {
  font-size: 32rpx;
  font-weight: 600;
  color: #2d3748;
}

.picker-view {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx;
  background: #f7fafc;
  border-radius: 12rpx;
  margin-bottom: 15rpx;
  border: 1px solid #e2e8f0;
}

.picker-text {
  font-size: 28rpx;
  color: #4a5568;
  flex: 1;
}

.picker-arrow {
  font-size: 24rpx;
  color: #a0aec0;
}

.cloth-image {
  width: 100%;
  height: 400rpx;
  border-radius: 12rpx;
  background: #f7fafc;
}

.result-item {
  .placeholder-view {
    width: 100%;
    height: 400rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #f7fafc;
    border-radius: 12rpx;
    border: 2rpx dashed #cbd5e0;
  }
  
  .placeholder-text {
    font-size: 28rpx;
    color: #a0aec0;
  }
  
  .result-image {
    border: 2rpx solid #3c96f3;
  }
}

.button-section {
  margin-bottom: 30rpx;
  display: flex;
  justify-content: center;
}

.try-button {
  width: 400rpx;
  height: 80rpx;
  line-height: 80rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #ffffff;
  border-radius: 40rpx;
  font-size: 32rpx;
  font-weight: 600;
  border: none;
  box-shadow: 0 8rpx 20rpx rgba(102, 126, 234, 0.3);
  
  &[disabled] {
    background: #cbd5e0;
    color: #a0aec0;
    box-shadow: none;
  }
}

.chat-section {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 16rpx;
  padding: 20rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.08);
}

.message-display {
  min-height: 200rpx;
  max-height: 400rpx;
  padding: 20rpx;
  background: #f7fafc;
  border-radius: 12rpx;
  margin-bottom: 20rpx;
  overflow-y: auto;
}

.message-text {
  font-size: 28rpx;
  color: #2d3748;
  line-height: 1.6;
  word-wrap: break-word;
  white-space: pre-wrap;
}

.input-section {
  display: flex;
  flex-direction: column;
  gap: 15rpx;
}

.input-textarea {
  width: 100%;
  min-height: 200rpx;
  padding: 20rpx;
  background: #ffffff;
  border: 2rpx solid #e2e8f0;
  border-radius: 12rpx;
  font-size: 28rpx;
  color: #2d3748;
  box-sizing: border-box;
}

.send-button {
  width: 100%;
  height: 80rpx;
  line-height: 80rpx;
  background: linear-gradient(135deg, #3c96f3 0%, #00f2fe 100%);
  color: #ffffff;
  border-radius: 12rpx;
  font-size: 30rpx;
  font-weight: 600;
  border: none;
  
  &[disabled] {
    background: #cbd5e0;
    color: #a0aec0;
  }
}

/* 响应式调整 */
@media screen and (min-width: 768px) {
  .cloth-section {
    flex-direction: row;
    flex-wrap: wrap;
  }
  
  .cloth-item {
    flex: 1;
    min-width: 300rpx;
    max-width: 48%;
  }
}
</style>
