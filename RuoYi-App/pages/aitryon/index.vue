<template>
  <view class="aitryon-container">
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
      top_garment_url: 'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_clothes/03.jpg',
      bottom_garment_url: 'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_clothes/06.jpg',
      person_image_url: 'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_models/02.png',
      
      // 选项数组（带名称）
      top_garment_urls: [
        { name: '上衣1', url: 'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_clothes/03.jpg' },
        { name: '上衣2', url: 'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_clothes/04.png' },
        { name: '上衣3', url: 'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_clothes/02.jpg' },
        { name: '上衣4', url: 'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_clothes/05.webp' }
      ],
      bottom_garment_urls: [
        { name: '下装1', url: 'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_clothes/06.jpg' },
        { name: '下装2', url: 'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_clothes/07.webp' },
        { name: '下装3', url: 'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_clothes/08.jpg' },
        { name: '下装4', url: 'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_clothes/09.jpg' }
      ],
      person_image_urls: [
        { name: '模特1', url: 'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_models/02.png' },
        { name: '模特2', url: 'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_models/01.png' },
        { name: '模特3', url: 'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_models/03.png' }
      ]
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
  beforeDestroy() {
    if (this.intervalId) {
      clearInterval(this.intervalId)
    }
  },
  methods: {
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
