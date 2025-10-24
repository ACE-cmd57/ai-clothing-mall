<template>
  <view class="login-container">
    <!-- 背景层 -->
    <view class="background-layer">
      <image class="bg-image" src="https://example.com/background.jpg" mode="aspectFill"></image>
      <view class="bg-overlay"></view>
    </view>
    
    <!-- 内容层 -->
    <view class="content-layer">
      <!-- Logo和标题 -->
      <view class="header-section">
        <view class="logo-box">
          <!-- <image class="logo" :src="globalConfig.appInfo.logo" mode="aspectFit"></image> -->
          <text class="app-name">登录</text>
        </view>
        <text class="welcome-text">欢迎回来，请登录您的账户</text>
      </view>

      <!-- 登录表单 -->
      <view class="form-section">
        <view class="form-card">
          <!-- 输入框组 -->
          <view class="input-group">
            <view class="input-item">
              <view class="iconfont icon-user input-icon"></view>
              <input 
                v-model="loginForm.username" 
                class="custom-input" 
                type="text" 
                placeholder="请输入账号" 
                maxlength="30"
                placeholder-class="placeholder-style"
              />
            </view>
            
            <view class="input-item">
              <view class="iconfont icon-password input-icon"></view>
              <input 
                v-model="loginForm.password" 
                type="password" 
                class="custom-input" 
                placeholder="请输入密码" 
                maxlength="20"
                placeholder-class="placeholder-style"
              />
            </view>
            
            <view class="input-item captcha-item" v-if="captchaEnabled">
              <view class="iconfont icon-code input-icon"></view>
              <input 
                v-model="loginForm.code" 
                type="number" 
                class="custom-input captcha-input" 
                placeholder="请输入验证码" 
                maxlength="4"
                placeholder-class="placeholder-style"
              />
              <view class="captcha-image" @click="getCode">
                <image :src="codeUrl" class="captcha-img" mode="aspectFit"></image>
              </view>
            </view>
          </view>

          <!-- 操作按钮 -->
          <view class="action-group">
            <button 
              @click="handleLogin" 
              class="login-button"
              :class="{'button-loading': isLoading}"
              :disabled="isLoading"
            >
              <text class="button-text">{{ isLoading ? '登录中...' : '登录' }}</text>
            </button>
            
          </view>

          <!-- 注册链接 -->
          <view class="register-section" v-if="register">
            <text class="register-text">没有账号？</text>
            <text class="register-link" @click="handleUserRegister">立即注册</text>
          </view>

          <!-- 协议 -->
          <view class="agreement-section">
            <text class="agreement-text">登录即代表同意</text>
            <text class="agreement-link" @click="handleUserAgrement">《用户协议》</text>
            <text class="agreement-link" @click="handlePrivacy">《隐私协议》</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { getCodeImg } from '@/api/login'
import { getToken } from '@/utils/auth'

export default {
  data() {
    return {
      isLoading: false,
      codeUrl: "",
      captchaEnabled: true,
      register: true,
      globalConfig: getApp().globalData.config,
      loginForm: {
        username: "admin",
        password: "admin123",
        code: "",
        uuid: ""
      }
    }
  },
  // 其他方法保持不变，增加加载状态处理
  methods: {
    async handleLogin() {
      if (this.isLoading) return;
      
      // 验证逻辑
      if (!this.loginForm.username) {
        this.$modal.msgError("请输入账号")
        return
      }
      if (!this.loginForm.password) {
        this.$modal.msgError("请输入密码")
        return
      }
      if (!this.loginForm.code && this.captchaEnabled) {
        this.$modal.msgError("请输入验证码")
        return
      }

      this.isLoading = true
      this.$modal.loading("登录中，请耐心等待...")
      
      try {
        await this.pwdLogin()
      } catch (error) {
        console.error('登录失败:', error)
      } finally {
        this.isLoading = false
      }
    },
    
    async pwdLogin() {
      try {
        await this.$store.dispatch('Login', this.loginForm)
        this.$modal.closeLoading()
        this.loginSuccess()
      } catch (error) {
        this.$modal.closeLoading()
        if (this.captchaEnabled) {
          this.getCode()
        }
        throw error
      }
    },
    
    // 其他原有方法保持不变...
    handleUserRegister() {
      this.$tab.redirectTo(`/pages/register`)
    },
    
    handleForgotPassword() {
      this.$tab.redirectTo(`/pages/forgot-password`)
    },
    
    handlePrivacy() {
      const site = this.globalConfig.appInfo.agreements[0]
      this.$tab.navigateTo(`/pages/common/webview/index?title=${site.title}&url=${site.url}`)
    },
    
    handleUserAgrement() {
      const site = this.globalConfig.appInfo.agreements[1]
      this.$tab.navigateTo(`/pages/common/webview/index?title=${site.title}&url=${site.url}`)
    },
    
    getCode() {
      getCodeImg().then(res => {
        this.captchaEnabled = res.captchaEnabled === undefined ? true : res.captchaEnabled
        if (this.captchaEnabled) {
          this.codeUrl = 'data:image/gif;base64,' + res.img
          this.loginForm.uuid = res.uuid
        }
      })
    },
    
    loginSuccess() {
      this.$store.dispatch('GetInfo').then(res => {
        this.$tab.reLaunch('/pages/index')
      })
    }
  },
  
  created() {
    this.getCode()
  },
  
  onLoad() {
    if (getToken()) {
      this.$tab.reLaunch('/pages/index')
    }
  }
}
</script>

<style lang="scss" scoped>
.login-container {
  min-height: 100vh;
  position: relative;
  overflow: hidden;
}

/* 背景层样式 */
.background-layer {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  
  .bg-image {
    width: 100%;
    height: 100%;
    filter: blur(2px);
    transform: scale(1.1);
  }
  
  .bg-overlay {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background: linear-gradient(135deg, rgba(24, 144, 255, 0.9) 0%, rgba(102, 77, 255, 0.8) 100%);
  }
}

/* 内容层样式 */
.content-layer {
  position: relative;
  z-index: 2;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  padding: 40rpx 30rpx;
}

/* 头部区域 */
.header-section {
  text-align: center;
  margin-top: 160rpx;
  margin-bottom: 80rpx; /* 可以减小这个值，例如改为 40rpx 或 60rpx，使标题更靠近表单 */
  
  .logo-box {
    display: flex;
    align-items: center;
    justify-content: center;
    margin-bottom: 30rpx;
    
    .logo {
      width: 120rpx;
      height: 120rpx;
      border-radius: 24rpx;
      box-shadow: 0 8rpx 32rpx rgba(0, 0, 0, 0.1);
    }
    
    .app-name {
      font-size: 48rpx;
      font-weight: 600;
      color: #ffffff;
      margin-left: 24rpx;
      text-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.2);
    }
  }
  
  .welcome-text {
    font-size: 32rpx;
    color: rgba(255, 255, 255, 0.9);
    text-shadow: 0 1rpx 4rpx rgba(0, 0, 0, 0.1);
  }
}

/* 表单区域 */
.form-section {
  flex: 1;
  display: flex;
  align-items: flex-start;
  
  .form-card {
    background: rgba(255, 255, 255, 0.85); /* 调整为85%透明度 */
    border-radius: 32rpx;
    padding: 60rpx 48rpx;
    box-shadow: 0 20rpx 60rpx rgba(0, 0, 0, 0.15);
    width: 100%;
    backdrop-filter: blur(20rpx);
    border: 1rpx solid rgba(255, 255, 255, 0.2); /* 添加半透明边框增强质感 */
  }
}

/* 输入框组 */
.input-group {
  margin-bottom: 60rpx;
}

.input-item {
  display: flex;
  align-items: center;
  background: #f8f9fa;
  border-radius: 25rpx;
  padding: 28rpx 32rpx;
  margin-bottom: 32rpx;
  border: 2rpx solid transparent;
  transition: all 0.3s ease;
  
  &:focus-within {
    border-color: #1890ff;
    background: #ffffff;
    box-shadow: 0 4rpx 16rpx rgba(24, 144, 255, 0.15);
    transform: translateY(-2rpx);
  }
  
  .input-icon {
    font-size: 40rpx;
    color: #666;
    margin-right: 24rpx;
    width: 48rpx;
    text-align: center;
  }
  
  .custom-input {
    flex: 1;
    font-size: 32rpx;
    color: #333;
    height: 48rpx;
    line-height: 48rpx;
  }
}

/* 验证码输入框特殊样式 */
.captcha-item {
  position: relative;
  padding-right: 240rpx;
  
  .captcha-input {
    margin-right: 24rpx;
  }
  
  .captcha-image {
    position: absolute;
    right: 20rpx;
    top: 50%;
    transform: translateY(-50%);
    width: 200rpx;
    height: 80rpx;
    border-radius: 16rpx;
    overflow: hidden;
    cursor: pointer;
    
    .captcha-img {
      width: 100%;
      height: 100%;
    }
  }
}

/* 占位符样式 */
.placeholder-style {
  color: #999;
  font-size: 30rpx;
}

/* 操作按钮组 */
.action-group {
  margin-bottom: 48rpx;
}

.login-button {
  background: linear-gradient(135deg, #1890ff 0%, #0056b3 100%);
  border: none;
  border-radius: 50rpx;
  height: 96rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36rpx;
  color: #ffffff;
  font-weight: 500;
  box-shadow: 0 8rpx 24rpx rgba(24, 144, 255, 0.3);
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
  
  &::after {
    border: none;
  }
  
  &:active {
    transform: scale(0.98);
    box-shadow: 0 4rpx 16rpx rgba(24, 144, 255, 0.4);
  }
  
  &:disabled {
    background: #ccc;
    box-shadow: none;
    transform: none;
  }
}

.button-loading {
  opacity: 0.8;
}

.additional-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 32rpx;
  font-size: 28rpx;
  
  .remember-password {
    color: #666;
    
    .checkbox-label {
      display: flex;
      align-items: center;
    }
  }
  
  .forgot-password {
    color: #1890ff;
    text-decoration: none;
  }
}

/* 注册区域 */
.register-section {
  text-align: center;
  margin-bottom: 40rpx;
  padding-top: 40rpx;
  border-top: 1rpx solid #f0f0f0;
  
  .register-text {
    color: #666;
    font-size: 28rpx;
    margin-right: 16rpx;
  }
  
  .register-link {
    color: #1890ff;
    font-size: 28rpx;
    font-weight: 500;
  }
}

/* 协议区域 */
.agreement-section {
  text-align: center;
  font-size: 24rpx;
  color: #999;
  line-height: 1.6;
  
  .agreement-link {
    color: #1890ff;
    margin: 0 8rpx;
  }
}

/* 响应式适配 */
@media (max-height: 600px) {
  .header-section {
    margin-top: 40rpx;
    margin-bottom: 40rpx;
  }
  
  .form-card {
    padding: 40rpx 32rpx;
  }
}
</style>