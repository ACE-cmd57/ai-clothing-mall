<template>
  <view class="ai-message-container">
    <!-- 顶部标题栏 -->
    <view class="header-bar">
      <view class="header-left">
        <MaterialBackButton 
          color="rgba(102, 126, 234, 1)" 
          size="medium" 
          :enableRipple="true"
          :enableHaptic="true"
          animationType="slide-out-right"
          :animationDuration="300"
          fallbackUrl="/pages/index"
          @back="handleBackNavigation"
        />
      </view>
      <view class="header-center">
        <text class="header-title">AI智能助手</text>
      </view>
      <view class="header-right"></view>
    </view>

    <!-- 消息列表区域 -->
    <scroll-view 
      class="message-list" 
      scroll-y="true" 
      :scroll-top="scrollTop"
      :scroll-with-animation="true"
      @scrolltoupper="onScrollToUpper"
    >
      <view class="message-wrapper">
        <!-- 欢迎消息 -->
        <view class="message-item assistant-message" v-if="messages.length === 0">
          <view class="message-avatar">
            <image src="/static/images/tabbar/AI查询.png" mode="aspectFit" class="avatar-image"></image>
          </view>
          <view class="message-content">
            <view class="message-bubble assistant-bubble">
              <text class="message-text">您好！我是AI智能助手，可以帮您解答关于服装时尚、商品推荐、购物咨询等问题。有什么我可以帮您的吗？</text>
            </view>
          </view>
        </view>

        <!-- 消息列表 -->
        <view 
          v-for="(message, index) in messages" 
          :key="index" 
          class="message-item"
          :class="message.role === 'user' ? 'user-message' : 'assistant-message'"
        >
          <!-- AI助手头像（左侧） -->
          <view class="message-avatar" v-if="message.role === 'assistant'">
            <image src="/static/images/tabbar/AI查询.png" mode="aspectFit" class="avatar-image"></image>
          </view>
          
          <!-- 用户头像（右侧，使用row-reverse后会显示在右侧） -->
          <view class="message-avatar" v-if="message.role === 'user'">
            <image :src="userAvatar" class="avatar-image" mode="aspectFill"></image>
          </view>
          
          <!-- 消息内容 -->
          <view class="message-content">
            <view 
              class="message-bubble" 
              :class="message.role === 'user' ? 'user-bubble' : 'assistant-bubble'"
            >
              <text class="message-text">{{ message.content }}</text>
            </view>
          </view>
        </view>

        <!-- 加载中提示 -->
        <view class="message-item assistant-message" v-if="isSending">
          <view class="message-avatar">
            <image src="/static/images/tabbar/AI查询.png" mode="aspectFit" class="avatar-image"></image>
          </view>
          <view class="message-content">
            <view class="message-bubble assistant-bubble">
              <view class="typing-indicator">
                <view class="typing-dot"></view>
                <view class="typing-dot"></view>
                <view class="typing-dot"></view>
              </view>
            </view>
          </view>
        </view>
      </view>
    </scroll-view>

    <!-- 底部输入区域 -->
    <view class="input-bar">
      <view class="input-wrapper">
        <textarea
          v-model="userInput"
          placeholder="输入您的问题..."
          class="input-textarea"
          :auto-height="true"
          :maxlength="500"
          :adjust-position="true"
          :cursor-spacing="20"
          @focus="onInputFocus"
          @blur="onInputBlur"
        ></textarea>
        <button 
          class="send-button" 
          @click="sendMessage" 
          :disabled="!userInput.trim() || isSending"
          :class="{ 'disabled': !userInput.trim() || isSending }"
        >
          <text v-if="!isSending">发送</text>
          <text v-else>发送中</text>
        </button>
      </view>
    </view>
  </view>
</template>

<script>
import { chatAPI } from '@/services/api'
import MaterialBackButton from '@/components/MaterialBackButton.vue'
import { getToken } from '@/utils/auth'

export default {
  components: {
    MaterialBackButton
  },
  name: 'AIMessage',
  data() {
    return {
      messages: [],
      userInput: '',
      isSending: false,
      scrollTop: 0
    }
  },
  computed: {
    // 获取用户头像
    userAvatar() {
      return this.$store.state.user.avatar || '/static/images/profile.jpg'
    }
  },
  onLoad() {
    // 页面加载时检查登录状态
    this.checkLoginStatus()
  },
  onShow() {
    // 页面显示时检查登录状态并滚动到底部
    this.checkLoginStatus()
    this.$nextTick(() => {
      this.scrollToBottom()
    })
  },
  methods: {
    /**
     * 检查登录状态
     */
    checkLoginStatus() {
      if (!getToken()) {
        // 未登录，跳转到登录页
        uni.showModal({
          title: '提示',
          content: '使用AI助手功能需要先登录',
          showCancel: true,
          cancelText: '取消',
          confirmText: '去登录',
          success: (res) => {
            if (res.confirm) {
              // 保存当前页面路径，登录后可以返回
              uni.setStorageSync('pendingPage', '/pages/aimessage/index')
              uni.navigateTo({
                url: '/pages/login'
              })
            } else {
              // 用户取消登录，返回上一页或首页
              this.handleBackNavigation()
            }
          }
        })
        return false
      }
      return true
    },
    
    /**
     * 发送消息
     */
    async sendMessage() {
      // 检查登录状态
      if (!this.checkLoginStatus()) {
        return
      }
      
      if (!this.userInput.trim() || this.isSending) {
        return
      }

      const userMessage = this.userInput.trim()
      this.userInput = ''
      
      // 添加用户消息到列表
      this.messages.push({
        role: 'user',
        content: userMessage,
        timestamp: Date.now()
      })

      // 滚动到底部
      this.scrollToBottom()

      // 设置发送状态
      this.isSending = true

      try {
        // 调用AI接口
        const reader = await chatAPI.sendMessage(userMessage)
        const decoder = new TextDecoder('utf-8')
        let assistantMessage = ''
        let accumulatedContent = ''

        // 添加助手消息占位符
        this.messages.push({
          role: 'assistant',
          content: '',
          timestamp: Date.now()
        })

        // 读取流式响应（SSE格式）
        let buffer = ''
        let hasReceivedData = false
        
        while (true) {
          const { done, value } = await reader.read()
          
          if (done) {
            // 处理剩余的buffer
            if (buffer.trim()) {
              const lines = buffer.split('\n')
              for (const line of lines) {
                const trimmedLine = line.trim()
                if (trimmedLine.startsWith('data: ') || trimmedLine.startsWith('data:')) {
                  let data = trimmedLine.startsWith('data: ') 
                    ? trimmedLine.substring(6).trim() 
                    : trimmedLine.substring(5).trim()
                  if (data && data !== '[DONE]') {
                    accumulatedContent += data
                    hasReceivedData = true
                  }
                }
              }
              // 最后更新一次
              if (hasReceivedData && this.messages.length > 0) {
                const lastMessage = this.messages[this.messages.length - 1]
                if (lastMessage.role === 'assistant') {
                  lastMessage.content = accumulatedContent
                  this.$forceUpdate()
                  this.scrollToBottom()
                }
              }
            }
            
            // 如果没有收到任何数据，显示错误提示
            if (!hasReceivedData && accumulatedContent === '') {
              console.warn('未收到AI响应数据')
              if (this.messages.length > 0) {
                const lastMessage = this.messages[this.messages.length - 1]
                if (lastMessage.role === 'assistant' && lastMessage.content === '') {
                  lastMessage.content = '抱歉，AI助手暂时无法响应，请稍后再试。'
                  this.$forceUpdate()
                  this.scrollToBottom()
                }
              }
            }
            break
          }

          // 解码数据并添加到buffer
          const chunk = decoder.decode(value, { stream: true })
          buffer += chunk
          
          // 按行处理SSE数据
          const lines = buffer.split('\n')
          // 保留最后一行（可能不完整）
          buffer = lines.pop() || ''
          
          // 处理完整的行
          for (const line of lines) {
            const trimmedLine = line.trim()
            
            // 兼容 "data: " 和 "data:" 两种格式（SSE标准格式）
            if (trimmedLine.startsWith('data: ') || trimmedLine.startsWith('data:')) {
              // 提取data后面的内容
              let data = trimmedLine.startsWith('data: ') 
                ? trimmedLine.substring(6).trim() 
                : trimmedLine.substring(5).trim()
              
              if (data && data !== '[DONE]') {
                // 检查是否是错误信息（以"错误:"开头）
                if (data.startsWith('错误: ')) {
                  accumulatedContent = data
                  hasReceivedData = true
                } else {
                  // 后端发送的是纯文本内容，直接累积
                  accumulatedContent += data
                  hasReceivedData = true
                }
                
                // 每次收到数据都更新UI（实现流式显示效果）
                if (this.messages.length > 0) {
                  const lastMessage = this.messages[this.messages.length - 1]
                  if (lastMessage.role === 'assistant') {
                    lastMessage.content = accumulatedContent
                    // 触发视图更新
                    this.$forceUpdate()
                    // 滚动到底部
                    this.scrollToBottom()
                  }
                }
              } else if (data === '[DONE]') {
                // 收到完成标记
                break
              }
            }
          }
        }
      } catch (error) {
        console.error('发送消息失败:', error)
        
        // 显示错误提示
        uni.showToast({
          title: error.status === 401 ? '请先登录' : '发送失败，请重试',
          icon: 'none',
          duration: 2000
        })

        // 移除最后一条空消息
        if (this.messages.length > 0 && this.messages[this.messages.length - 1].content === '') {
          this.messages.pop()
        }

        // 如果是401错误，跳转到登录页
        if (error.status === 401) {
          setTimeout(() => {
            uni.navigateTo({
              url: '/pages/login'
            })
          }, 1000)
        }
      } finally {
        this.isSending = false
      }
    },

    /**
     * 滚动到底部
     */
    scrollToBottom() {
      this.$nextTick(() => {
        // 设置一个很大的值，确保滚动到底部
        this.scrollTop = 99999
      })
    },

    /**
     * 滚动到顶部
     */
    onScrollToUpper() {
      console.log('滚动到顶部')
    },

    /**
     * 输入框获得焦点
     */
    onInputFocus() {
      // 延迟滚动到底部，等待键盘弹出
      setTimeout(() => {
        this.scrollToBottom()
      }, 300)
    },

    /**
     * 输入框失去焦点
     */
    onInputBlur() {
      // 输入框失焦时的处理
    },

    /**
     * 处理返回导航（MaterialBackButton触发）
     */
    handleBackNavigation() {
      // 检查页面栈，判断是否可以返回
      const pages = getCurrentPages()
      
      // 如果页面栈只有1个或更少，说明没有上一页（可能是刷新后），直接跳转到首页
      if (pages.length <= 1) {
        // 跳转到首页（使用switchTab，因为index是tabBar页面）
        uni.switchTab({
          url: '/pages/index',
          fail: () => {
            // 如果switchTab失败（可能在某些环境下），使用reLaunch
            uni.reLaunch({
              url: '/pages/index'
            })
          }
        })
        return
      }
      
      // 有上一页，执行返回操作
      uni.navigateBack({
        delta: 1,
        fail: () => {
          // 如果无法返回，跳转到首页（使用switchTab，因为index是tabBar页面）
          uni.switchTab({
            url: '/pages/index',
            fail: () => {
              // 如果switchTab也失败，使用reLaunch
              uni.reLaunch({
                url: '/pages/index'
              })
            }
          })
        }
      })
    },

  }
}
</script>

<style lang="scss" scoped>
.ai-message-container {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
}

/* 顶部标题栏 */
.header-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 88rpx;
  padding: 0 30rpx;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20rpx);
  border-bottom: 1rpx solid rgba(0, 0, 0, 0.05);
  position: sticky;
  top: 0;
  z-index: 100;

  .header-left {
    width: 80rpx;
    display: flex;
    align-items: center;
    justify-content: flex-start;
  }

  .header-center {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: center;

    .header-title {
      font-size: 36rpx;
      font-weight: 600;
      color: #333;
    }
  }

  .header-right {
    width: 60rpx;
  }
}

/* 消息列表区域 */
.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 30rpx 30rpx 20rpx;

  .message-wrapper {
    display: flex;
    flex-direction: column;
    gap: 30rpx;
  }
}

/* 消息项 */
.message-item {
  display: flex;
  align-items: flex-start;
  gap: 20rpx;
  animation: fadeIn 0.3s ease-in;

  &.user-message {
    flex-direction: row-reverse;
  }

  &.assistant-message {
    flex-direction: row;
  }
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(20rpx);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 头像 */
.message-avatar {
  width: 64rpx;
  height: 64rpx;
  flex-shrink: 0;
  border-radius: 50%;
  overflow: hidden;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.1);

  .avatar-image {
    width: 100%;
    height: 100%;
    border-radius: 50%;
    display: block;
  }
}

/* 消息内容 */
.message-content {
  flex: 1;
  max-width: 70%;
}

.message-bubble {
  padding: 24rpx 32rpx;
  border-radius: 24rpx;
  word-wrap: break-word;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.08);

  .message-text {
    font-size: 32rpx;
    line-height: 1.6;
    color: #333;
  }

  &.user-bubble {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-bottom-right-radius: 8rpx;

    .message-text {
      color: #fff;
    }
  }

  &.assistant-bubble {
    background: #fff;
    border-bottom-left-radius: 8rpx;

    .message-text {
      color: #333;
    }
  }
}

/* 输入中指示器 */
.typing-indicator {
  display: flex;
  gap: 12rpx;
  padding: 12rpx 0;

  .typing-dot {
    width: 12rpx;
    height: 12rpx;
    border-radius: 50%;
    background: #999;
    animation: typing 1.4s infinite ease-in-out;

    &:nth-child(2) {
      animation-delay: 0.2s;
    }

    &:nth-child(3) {
      animation-delay: 0.4s;
    }
  }
}

@keyframes typing {
  0%, 60%, 100% {
    transform: translateY(0);
    opacity: 0.7;
  }
  30% {
    transform: translateY(-20rpx);
    opacity: 1;
  }
}

/* 底部输入栏 */
.input-bar {
  padding: 24rpx 30rpx;
  padding-bottom: calc(24rpx + env(safe-area-inset-bottom));
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20rpx);
  border-top: 1rpx solid rgba(0, 0, 0, 0.05);

  .input-wrapper {
    display: flex;
    align-items: flex-end;
    gap: 20rpx;
    background: #f5f7fa;
    border-radius: 50rpx;
    padding: 16rpx 24rpx;

    .input-textarea {
      flex: 1;
      min-height: 60rpx;
      max-height: 200rpx;
      font-size: 32rpx;
      color: #333;
      background: transparent;
      border: none;
      padding: 0;
      line-height: 1.6;
    }

    .send-button {
      height: 60rpx;
      padding: 0 32rpx;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: #fff;
      border: none;
      border-radius: 30rpx;
      font-size: 28rpx;
      font-weight: 500;
      display: flex;
      align-items: center;
      justify-content: center;
      box-shadow: 0 4rpx 12rpx rgba(102, 126, 234, 0.3);
      transition: all 0.3s ease;

      &:active {
        transform: scale(0.95);
      }

      &.disabled {
        background: #ccc;
        box-shadow: none;
        opacity: 0.6;
      }
    }
  }
}

/* 响应式适配 */
@media (max-width: 750rpx) {
  .message-content {
    max-width: 75%;
  }
}
</style>

