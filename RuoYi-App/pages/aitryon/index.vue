<template>
  <view class="aitryon-container">
    <!-- 返回按钮 -->
    <view class="back-button" @click="goBack">
      <view class="back-icon">‹</view>
      <text class="back-text">返回</text>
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
        <view class="picker-view" @click="handleModelSelect">
          <text class="picker-text">{{ personSelectedName }}</text>
          <view class="iconfont icon-right picker-arrow"></view>
        </view>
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

    <!-- 模特选择弹窗 -->
    <view v-if="showModelPickerPopup" class="model-picker-popup" @click="closeModelPicker">
      <view class="model-picker-content" @click.stop>
        <view class="model-picker-header">
          <text class="model-picker-title">选择模特</text>
          <view class="model-picker-close" @click="closeModelPicker">
            <text class="iconfont icon-close">×</text>
          </view>
        </view>
        <view class="model-picker-body">
          <swiper 
            class="model-swiper" 
            :current="tempPersonIndex" 
            @change="onModelSwiperChange"
            :indicator-dots="true"
            :indicator-color="'rgba(0,0,0,0.3)'"
            :indicator-active-color="'#3c96f3'"
            :circular="true"
          >
            <swiper-item v-for="(model, index) in person_image_urls" :key="index" class="model-swiper-item">
              <view class="model-item-wrapper">
                <image :src="model.url" mode="aspectFill" class="model-preview-image"></image>
                <view class="model-item-name">{{ model.name }}</view>
              </view>
            </swiper-item>
          </swiper>
        </view>
        <view class="model-picker-footer">
          <button class="model-picker-confirm-btn" @click="confirmModelSelect">确定</button>
        </view>
      </view>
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
import { getAITryOnImages } from '@/api/app/product'
import { getUserProfile } from '@/api/system/user'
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
      isLoading: false,
      
      // 索引值
      topIndex: 0,
      bottomIndex: 0,
      personIndex: 0,
      
      // 实际URL值
      top_garment_url: '',
      bottom_garment_url: '',
      person_image_url: 'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_models/02.png',
      
      // 标记是否从商品详情页传入商品
      fromProductDetail: false,
      fromProductDetailType: null, // 'top' 或 'bottom' 或 null
      
      // 选项数组（带名称）
      top_garment_urls: [],
      bottom_garment_urls: [],
      person_image_urls: [
        { name: '模特1', url: 'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_models/02.png' },
        { name: '模特2', url: 'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_models/01.png' },
        { name: '模特3', url: 'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_models/03.png' }
      ],
      showModelPickerPopup: false, // 是否显示模特选择弹窗
      tempPersonIndex: 0 // 临时选中的模特索引（用于滑动选择）
    }
  },
  onLoad(options) {
    // 检查是否从商品详情页传入商品信息
    if (options.productId && options.productImage && options.productName) {
      // 从商品详情页传入，设置当前商品为默认
      this.handleProductFromDetail(options)
    } else {
      // 正常加载，获取所有商品图片
      this.loadProductImages()
    }
    
    // 如果传入了用户上传的模特照片，设置为当前模特
    if (options.modelImage) {
      const modelImage = decodeURIComponent(options.modelImage || '')
      if (modelImage) {
        // 将用户上传的照片添加到模特列表，并设置为当前选中的模特
        this.addCustomModel(modelImage, '我的照片')
      }
    } else {
      // 如果没有传入，尝试从用户信息中加载保存的模特照片
      this.loadSavedModelImage()
    }
  },
  computed: {
    topSelectedName() {
      return this.top_garment_urls.length > 0 && this.top_garment_urls[this.topIndex] 
        ? this.top_garment_urls[this.topIndex].name 
        : '请选择上衣'
    },
    bottomSelectedName() {
      return this.bottom_garment_urls.length > 0 && this.bottom_garment_urls[this.bottomIndex] 
        ? this.bottom_garment_urls[this.bottomIndex].name 
        : '请选择下装'
    },
    personSelectedName() {
      return this.person_image_urls[this.personIndex] ? this.person_image_urls[this.personIndex].name : '请选择模特'
    }
  },
  beforeDestroy() {
    if (this.intervalId) {
      clearInterval(this.intervalId)
    }
  },
  methods: {
    // 处理从商品详情页传入的商品信息
    // options.productImage: 商品图片（衣服图片）
    // options.modelImage: 用户上传的模特照片（可选）
    handleProductFromDetail(options) {
      const productImage = decodeURIComponent(options.productImage || '')
      const productName = decodeURIComponent(options.productName || '商品')
      const clothType = options.clothType || 'top' // 'top' 或 'bottom'
      
      // 如果传入了用户上传的模特照片，设置为当前模特
      if (options.modelImage) {
        const modelImage = decodeURIComponent(options.modelImage || '')
        if (modelImage) {
          this.addCustomModel(modelImage, '我的照片')
        }
      } else {
        // 如果没有传入，尝试从用户信息中加载保存的模特照片
        this.loadSavedModelImage()
      }
      
      // 处理图片URL
      const processedImageUrl = this.processImageUrl(productImage)
      
      // 创建商品对象
      const productItem = {
        productId: options.productId,
        name: productName,
        url: processedImageUrl
      }
      
      // 标记是从商品详情页传入的
      this.fromProductDetail = true
      this.fromProductDetailType = clothType
      
      // 根据clothType设置到对应的列表
      if (clothType === 'top') {
        // 设置为上衣，直接设置为第一个（因为列表是空的）
        this.top_garment_urls = [productItem]
        this.top_garment_url = processedImageUrl
        this.topIndex = 0
        // 下装保持为空，不设置内容
      } else {
        // 设置为下装，直接设置为第一个（因为列表是空的）
        this.bottom_garment_urls = [productItem]
        this.bottom_garment_url = processedImageUrl
        this.bottomIndex = 0
        // 上衣保持为空，不设置内容
      }
      
      // 加载其他商品图片（只填充未选择的类型，已选择的类型已有商品，不再填充）
      // 这样用户可以选择其他商品，但不会覆盖已传入的商品
      this.loadProductImages()
    },
    
    // 处理图片URL，支持多种路径格式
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
    
    // 加载商品图片列表
    async loadProductImages() {
      this.isLoading = true
      try {
        const res = await getAITryOnImages()
        const products = res.data || res || []
        
        if (products.length === 0) {
          uni.showToast({
            title: '暂无商品图片',
            icon: 'none'
          })
          // 使用默认图片
          this.top_garment_urls = [
            { name: '暂无商品', url: '/static/logo.png' }
          ]
          this.bottom_garment_urls = [
            { name: '暂无商品', url: '/static/logo.png' }
          ]
          this.top_garment_url = '/static/logo.png'
          this.bottom_garment_url = '/static/logo.png'
          return
        }
        
        // 处理商品数据，转换为前端需要的格式
        const processedProducts = products.map(product => {
          const imageUrl = this.processImageUrl(product.url)
          return {
            productId: product.productId,
            name: product.name || '商品',
            url: imageUrl,
            categoryId: product.categoryId
          }
        })
        
        // 根据商品名称判断是上衣还是下装
        // 如果商品名称包含"上衣"、"T恤"、"衬衫"、"外套"等关键词，归为上衣
        // 如果商品名称包含"下装"、"裤子"、"裙"等关键词，归为下装
        // 否则按照索引分割：前一半归为上衣，后一半归为下装
        const tops = []
        const bottoms = []
        
        processedProducts.forEach(product => {
          const name = product.name.toLowerCase()
          if (name.includes('上衣') || name.includes('t恤') || name.includes('衬衫') || 
              name.includes('外套') || name.includes('卫衣') || name.includes('毛衣') ||
              name.includes('夹克') || name.includes('西装')) {
            tops.push(product)
          } else if (name.includes('下装') || name.includes('裤子') || name.includes('裙') ||
                     name.includes('短裤') || name.includes('长裤') || name.includes('牛仔裤')) {
            bottoms.push(product)
          } else {
            // 无法判断的，先放到上衣列表
            tops.push(product)
          }
        })
        
        // 如果是从商品详情页传入的，不要自动分配商品到未选择的类型
        // 只有在正常加载（非商品详情页传入）时才进行自动分配
        if (!this.fromProductDetail) {
          // 如果上衣或下装为空，从另一个列表分配一些商品
          if (tops.length === 0 && bottoms.length > 0) {
            const half = Math.ceil(bottoms.length / 2)
            tops.push(...bottoms.slice(0, half))
          } else if (bottoms.length === 0 && tops.length > 0) {
            const half = Math.ceil(tops.length / 2)
            bottoms.push(...tops.slice(half))
          }
          
          // 如果都为空（理论上不会发生），使用默认图片
          if (tops.length === 0 && bottoms.length === 0) {
            tops.push({ name: '暂无商品', url: '/static/logo.png' })
            bottoms.push({ name: '暂无商品', url: '/static/logo.png' })
          }
        }
        
        // 处理上衣列表
        if (this.fromProductDetail && this.fromProductDetailType === 'top') {
          // 如果是从商品详情页传入的上衣，只追加其他上衣商品到列表，不替换当前选中的
          const currentTop = this.top_garment_urls[0]
          if (currentTop) {
            // 过滤掉已存在的商品，只追加新的上衣商品
            const otherTops = tops.filter(item => item.url !== currentTop.url)
            this.top_garment_urls = [currentTop, ...otherTops]
          } else {
            // 如果列表为空，使用加载的商品
            this.top_garment_urls = tops.length > 0 ? tops : []
            if (this.top_garment_urls.length > 0 && !this.top_garment_url) {
              this.top_garment_url = this.top_garment_urls[0].url
              this.topIndex = 0
            }
          }
          // 下装列表保持为空，不设置任何内容
          // bottoms 列表不会被填充到 bottom_garment_urls
        } else if (this.fromProductDetail && this.fromProductDetailType === 'bottom') {
          // 如果是从商品详情页传入的下装，上衣列表保持为空，不设置任何内容
          // tops 列表不会被填充到 top_garment_urls
          
          // 处理下装列表
          const currentBottom = this.bottom_garment_urls[0]
          if (currentBottom) {
            // 过滤掉已存在的商品，只追加新的下装商品
            const otherBottoms = bottoms.filter(item => item.url !== currentBottom.url)
            this.bottom_garment_urls = [currentBottom, ...otherBottoms]
          } else {
            // 如果列表为空，使用加载的商品
            this.bottom_garment_urls = bottoms.length > 0 ? bottoms : []
            if (this.bottom_garment_urls.length > 0 && !this.bottom_garment_url) {
              this.bottom_garment_url = this.bottom_garment_urls[0].url
              this.bottomIndex = 0
            }
          }
        } else {
          // 正常加载（非商品详情页传入），处理两个列表
          if (this.top_garment_urls.length > 0 && this.top_garment_url) {
            // 已经有商品（可能是用户手动选择的），追加新商品
            const existingTop = this.top_garment_urls.find(item => item.url === this.top_garment_url)
            if (!existingTop) {
              this.top_garment_urls = [this.top_garment_urls[0], ...tops]
            } else {
              const otherTops = tops.filter(item => item.url !== this.top_garment_url)
              this.top_garment_urls = [this.top_garment_urls[0], ...otherTops]
            }
          } else {
            // 没有商品，直接使用加载的商品
            this.top_garment_urls = tops.length > 0 ? tops : []
            if (this.top_garment_urls.length > 0 && !this.top_garment_url) {
              this.top_garment_url = this.top_garment_urls[0].url
              this.topIndex = 0
            }
          }
          
          if (this.bottom_garment_urls.length > 0 && this.bottom_garment_url) {
            // 已经有商品（可能是用户手动选择的），追加新商品
            const existingBottom = this.bottom_garment_urls.find(item => item.url === this.bottom_garment_url)
            if (!existingBottom) {
              this.bottom_garment_urls = [this.bottom_garment_urls[0], ...bottoms]
            } else {
              const otherBottoms = bottoms.filter(item => item.url !== this.bottom_garment_url)
              this.bottom_garment_urls = [this.bottom_garment_urls[0], ...otherBottoms]
            }
          } else {
            // 没有商品，直接使用加载的商品
            this.bottom_garment_urls = bottoms.length > 0 ? bottoms : []
            if (this.bottom_garment_urls.length > 0 && !this.bottom_garment_url) {
              this.bottom_garment_url = this.bottom_garment_urls[0].url
              this.bottomIndex = 0
            }
          }
        }
        
      } catch (error) {
        console.error('加载商品图片失败:', error)
        uni.showToast({
          title: '加载商品图片失败',
          icon: 'none'
        })
        // 使用默认图片
        this.top_garment_urls = [
          { name: '加载失败', url: '/static/logo.png' }
        ]
        this.bottom_garment_urls = [
          { name: '加载失败', url: '/static/logo.png' }
        ]
        this.top_garment_url = '/static/logo.png'
        this.bottom_garment_url = '/static/logo.png'
      } finally {
        this.isLoading = false
      }
    },
    
    goBack() {
      // 检查是否有上一页可以返回
      const pages = getCurrentPages()
      if (pages.length > 1) {
        // 有上一页，使用 navigateBack
        uni.navigateBack({
          delta: 1,
          fail: (err) => {
            console.error('返回失败:', err)
            // 如果返回失败，尝试跳转到首页
            this.fallbackToHome()
          }
        })
      } else {
        // 没有上一页，跳转到首页
        this.fallbackToHome()
      }
    },
    
    // 回退到首页（当无法返回时使用）
    fallbackToHome() {
      uni.switchTab({
        url: '/pages/index',
        fail: () => {
          // 如果 switchTab 也失败，尝试使用 navigateTo
          uni.navigateTo({
            url: '/pages/index',
            fail: () => {
              // 最后的回退方案：使用 reLaunch
              uni.reLaunch({
                url: '/pages/index'
              })
            }
          })
        }
      })
    },
    
    getPlaceholder() {
      return '输入消息，可上传图片、音频或视频...'
    },
    
    onTopChange(e) {
      this.topIndex = e.detail.value
      this.top_garment_url = this.top_garment_urls[this.topIndex].url
    },
    
    onBottomChange(e) {
      this.bottomIndex = e.detail.value
      this.bottom_garment_url = this.bottom_garment_urls[this.bottomIndex].url
    },
    
    onPersonChange(e) {
      this.personIndex = e.detail.value
      this.person_image_url = this.person_image_urls[this.personIndex].url
    },
    
    // 处理模特选择
    handleModelSelect() {
      uni.showActionSheet({
        itemList: ['立即上传图片', '相册选择', '从我的模特照片获取', '选择预设模特'],
        success: (res) => {
          if (res.tapIndex === 0) {
            // 立即上传图片（拍照）
            this.chooseImageFromCamera()
          } else if (res.tapIndex === 1) {
            // 相册选择
            this.chooseImageFromAlbum()
          } else if (res.tapIndex === 2) {
            // 从我的模特照片获取
            this.loadSavedModelImage(true)
          } else if (res.tapIndex === 3) {
            // 选择预设模特
            this.showModelPicker()
          }
        },
        fail: () => {
          // 用户取消选择
        }
      })
    },
    
    // 显示预设模特选择器
    showModelPicker() {
      // 显示图片滑动选择弹窗
      this.tempPersonIndex = this.personIndex
      this.showModelPickerPopup = true
    },
    
    // 关闭模特选择弹窗
    closeModelPicker() {
      this.showModelPickerPopup = false
    },
    
    // 滑动切换模特
    onModelSwiperChange(e) {
      this.tempPersonIndex = e.detail.current
    },
    
    // 确认选择模特
    confirmModelSelect() {
      this.personIndex = this.tempPersonIndex
      this.person_image_url = this.person_image_urls[this.personIndex].url
      this.closeModelPicker()
    },
    
    // 从相机选择图片
    chooseImageFromCamera() {
      uni.chooseImage({
        count: 1,
        sizeType: ['compressed'],
        sourceType: ['camera'],
        success: (res) => {
          const tempFilePath = res.tempFilePaths[0]
          this.addCustomModel(tempFilePath, '上传的照片')
        },
        fail: () => {
          uni.showToast({
            title: '取消拍照',
            icon: 'none'
          })
        }
      })
    },
    
    // 从相册选择图片
    chooseImageFromAlbum() {
      uni.chooseImage({
        count: 1,
        sizeType: ['compressed'],
        sourceType: ['album'],
        success: (res) => {
          const tempFilePath = res.tempFilePaths[0]
          this.addCustomModel(tempFilePath, '上传的照片')
        },
        fail: () => {
          uni.showToast({
            title: '取消选择',
            icon: 'none'
          })
        }
      })
    },
    
    // 添加自定义模特到列表
    addCustomModel(imageUrl, name = '我的照片') {
      // 检查是否已经存在相同的照片
      const existingIndex = this.person_image_urls.findIndex(m => m.url === imageUrl)
      if (existingIndex >= 0) {
        // 如果已存在，直接选中
        this.personIndex = existingIndex
        this.person_image_url = imageUrl
        return
      }
      
      // 添加到列表开头
      const customModel = {
        name: name,
        url: imageUrl
      }
      this.person_image_urls.unshift(customModel)
      // 设置为当前选中的模特
      this.person_image_url = imageUrl
      this.personIndex = 0
    },
    
    // 从用户信息中加载保存的模特照片
    async loadSavedModelImage(showToast = false) {
      try {
        // 先从store中获取
        const userInfo = this.$store.state.user
        if (userInfo && userInfo.modelImage) {
          let modelImage = userInfo.modelImage
          if (!modelImage.startsWith('http://') && !modelImage.startsWith('https://')) {
            modelImage = config.baseUrl + modelImage
          }
          this.addCustomModel(modelImage, '我的模特照片')
          if (showToast) {
            uni.showToast({
              title: '已加载我的模特照片',
              icon: 'success'
            })
          }
          return
        }
        
        // 如果store中没有，从API获取
        const response = await getUserProfile()
        if (response.data && response.data.modelImage) {
          let modelImage = response.data.modelImage
          if (!modelImage.startsWith('http://') && !modelImage.startsWith('https://')) {
            modelImage = config.baseUrl + modelImage
          }
          this.addCustomModel(modelImage, '我的模特照片')
          if (showToast) {
            uni.showToast({
              title: '已加载我的模特照片',
              icon: 'success'
            })
          }
        } else {
          if (showToast) {
            uni.showToast({
              title: '您还没有上传模特照片',
              icon: 'none'
            })
          }
        }
      } catch (error) {
        if (showToast) {
          uni.showToast({
            title: '获取模特照片失败',
            icon: 'none'
          })
        }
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
  box-sizing: border-box;
  position: relative;
}

.back-button {
  display: flex;
  align-items: center;
  margin-bottom: 20rpx;
  padding: 10rpx 20rpx;
  width: fit-content;
  cursor: pointer;
  transition: all 0.3s ease;
  
  &:active {
    opacity: 0.7;
  }
}

.back-icon {
  font-size: 48rpx;
  color: #2d3748;
  font-weight: bold;
  line-height: 1;
  margin-right: 8rpx;
}

.back-text {
  font-size: 28rpx;
  color: #2d3748;
  font-weight: 500;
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

/* 模特选择弹窗样式 */
.model-picker-popup {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

.model-picker-content {
  width: 90%;
  max-width: 600rpx;
  background: #ffffff;
  border-radius: 24rpx;
  overflow: hidden;
  animation: slideUp 0.3s ease;
}

@keyframes slideUp {
  from {
    transform: translateY(100rpx);
    opacity: 0;
  }
  to {
    transform: translateY(0);
    opacity: 1;
  }
}

.model-picker-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 30rpx 30rpx 20rpx;
  border-bottom: 1rpx solid #e2e8f0;
}

.model-picker-title {
  font-size: 36rpx;
  font-weight: 600;
  color: #2d3748;
}

.model-picker-close {
  width: 60rpx;
  height: 60rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: #f7fafc;
  color: #4a5568;
  font-size: 40rpx;
  line-height: 1;
  
  &:active {
    background: #e2e8f0;
  }
}

.model-picker-body {
  padding: 40rpx 20rpx;
  height: 600rpx;
}

.model-swiper {
  width: 100%;
  height: 100%;
}

.model-swiper-item {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20rpx;
}

.model-item-wrapper {
  width: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.model-preview-image {
  width: 100%;
  height: 480rpx;
  border-radius: 16rpx;
  background: #f7fafc;
  margin-bottom: 20rpx;
}

.model-item-name {
  font-size: 28rpx;
  color: #4a5568;
  font-weight: 500;
  text-align: center;
}

.model-picker-footer {
  padding: 20rpx 30rpx 30rpx;
  border-top: 1rpx solid #e2e8f0;
}

.model-picker-confirm-btn {
  width: 100%;
  height: 80rpx;
  line-height: 80rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #ffffff;
  border-radius: 40rpx;
  font-size: 32rpx;
  font-weight: 600;
  border: none;
  box-shadow: 0 8rpx 20rpx rgba(102, 126, 234, 0.3);
  
  &:active {
    opacity: 0.8;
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
