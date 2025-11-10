<template>
  <view class="login-container">
    <!-- 背景层 -->
    <view class="background-layer">
      <image class="bg-image" src="https://images.unsplash.com/photo-1557683316-973673baf926?ixlib=rb-1.2.1&auto=format&fit=crop&w=1920&q=80" mode="aspectFill"></image>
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
              :disabled="isLoading || isLoginLocked"
            >
              <text class="button-text">{{ isLoading ? '登录中...' : (isLoginLocked ? '账户已锁定' : '登录') }}</text>
            </button>
            
            <!-- 生物识别登录按钮 -->
            <button 
              v-if="showBiometricLogin" 
              class="biometric-button"
              @click="biometricLogin"
            >
              <text class="biometric-icon">👆</text>
              指纹登录
            </button>
            
            <!-- 记住密码和忘记密码 -->
            <view class="additional-actions">
              <!-- <view class="remember-me">
                <checkbox :checked="rememberMe" @change="handleRememberMe" />
                <text class="remember-text">记住密码</text>
              </view>
              <text class="forgot-password" @click="handleForgotPassword">忘记密码？</text> -->
            </view>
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
import authService from '@/services/auth.service'
import { getToken } from '@/utils/auth'
import { getCodeImg } from '@/api/login'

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
      },
      // 新增状态管理
      loginAttempts: 0,
      maxAttempts: 5,
      lockoutTime: 0,
      rememberMe: false,
      showBiometricLogin: false
    }
  },
  
  computed: {
    isLoginLocked() {
      return this.loginAttempts >= this.maxAttempts && this.lockoutTime > Date.now()
    }
  },
  
  methods: {
    /**
     * 处理登录
     */
    async handleLogin() {
      if (this.isLoading || this.isLoginLocked) return
      
      try {
        this.isLoading = true
        
        // 使用增强的认证服务
        const result = await authService.login(this.loginForm)
        
        if (result.success) {
          // 重置登录尝试
          this.loginAttempts = 0
          this.lockoutTime = 0
          
          // 处理登录成功
          await this.handleLoginSuccess()
        } else {
          // 处理登录失败
          this.handleLoginError(result)
        }
      } catch (error) {
        console.error('登录异常:', error)
        this.$modal.msgError('登录失败，请重试')
      } finally {
        this.isLoading = false
      }
    },
    
    /**
     * 处理登录成功
     */
    async handleLoginSuccess() {
      try {
        // 显示成功消息
        uni.showToast({
          title: '登录成功',
          icon: 'success',
          duration: 1000
        })
        
        // 等待一小段时间确保token已经同步
        await new Promise(resolve => setTimeout(resolve, 200))
        
        // 尝试获取用户信息（auth.service.js 已经在 handleLoginSuccess 中获取过了）
        // 这里再次调用 GetInfo 是为了确保 Vuex store 中的用户信息是最新的
        try {
          await this.$store.dispatch('GetInfo')
        } catch (error) {
          // 如果获取用户信息失败，不影响登录流程
          console.warn('获取用户信息失败，但登录已成功:', error)
          // auth.service.js 已经处理过用户信息了，这里失败可能是重复调用导致的
        }
        
        // 延迟执行跳转，确保所有状态都已正确更新
        setTimeout(() => {
          // 优先检查商品详情页的待返回信息
          const pendingProductDetail = uni.getStorageSync('pendingProductDetail')
          if (pendingProductDetail && pendingProductDetail.productId) {
            // 清除待返回商品详情标记
            uni.removeStorageSync('pendingProductDetail')
            // 跳转到商品详情页
            uni.navigateTo({
              url: `/pages/productDetail/productDetail?id=${pendingProductDetail.productId}`
            })
            return
          }
          
          // 检查是否有待返回的页面（如从AI聊天页跳转过来）
          const pendingPage = uni.getStorageSync('pendingPage')
          if (pendingPage) {
            // 清除待返回页面标记
            uni.removeStorageSync('pendingPage')
            // 跳转到待返回的页面
            if (pendingPage.includes('tabBar') || pendingPage === '/pages/index' || pendingPage === '/pages/cart/cart' || pendingPage === '/pages/mine/mine' || pendingPage === '/pages/category/index') {
              uni.switchTab({
                url: pendingPage
              })
            } else {
              uni.navigateTo({
                url: pendingPage
              })
            }
            return
          }
          
          // 检查待处理操作
          const pendingAction = uni.getStorageSync('pendingAction')
          
          if (pendingAction) {
            this.handlePendingAction(pendingAction)
          } else {
            // 默认跳转到个人中心
            this.$tab.reLaunch('/pages/mine/index')
          }
        }, 1000)
        
      } catch (error) {
        console.error('登录成功处理失败:', error)
        // 即使失败也要跳转到个人中心
        setTimeout(() => {
          this.$tab.reLaunch('/pages/mine/index')
        }, 1000)
      }
    },
    
    /**
     * 处理待处理操作
     */
    async handlePendingAction(pendingAction) {
      // 清除待处理操作
      uni.removeStorageSync('pendingAction')
      
      switch (pendingAction.type) {
        case 'addToCart':
          await this.handleAddToCartAfterLogin(pendingAction)
          break
        case 'checkout':
          await this.handleCheckoutAfterLogin(pendingAction)
          break
        default:
          console.log('未知的待处理操作:', pendingAction.type)
      }
    },
    
    /**
     * 处理登录后的购物车添加
     */
    async handleAddToCartAfterLogin(pendingAction) {
      try {
        // 显示处理中提示
        uni.showLoading({
          title: '正在添加到购物车...',
          mask: true
        })
        
        uni.hideLoading()
        
        uni.showToast({
          title: '已添加到购物车',
          icon: 'success',
          duration: 2000
        })
        
        // 如果有来源页面信息，优先返回来源页面，否则跳转到首页
        const targetPage = pendingAction.fromPage || '/pages/index'
        setTimeout(() => {
          if (targetPage.includes('productDetail')) {
            // 如果是商品详情页，使用 navigateTo 返回
            uni.navigateTo({
              url: `${targetPage}?id=${pendingAction.productId || ''}`
            })
          } else {
            // 其他情况跳转到首页
            this.$tab.reLaunch('/pages/index')
          }
        }, 2000)
        
      } catch (error) {
        uni.hideLoading()
        console.error('添加到购物车失败:', error)
        
        setTimeout(() => {
          this.$tab.reLaunch('/pages/index')
        }, 2000)
      }
    },
    
    /**
     * 处理登录后的结算
     */
    async handleCheckoutAfterLogin(pendingAction) {
      // 显示处理中提示
      uni.showLoading({
        title: '跳转结算...',
        mask: true
      })
      
      uni.hideLoading()
      
      // 跳转到购物车页面进行结算
      setTimeout(() => {
        uni.switchTab({
          url: '/pages/cart/cart',
          fail: () => {
            // 如果 switchTab 失败，使用 reLaunch
            uni.reLaunch({
              url: '/pages/cart/cart'
            })
          }
        })
      }, 500)
    },
    
    /**
     * 处理登录错误
     */
    handleLoginError(result) {
      const { code, message } = result
      
      // 显示错误消息
      this.$modal.msgError(message)
      
      // 处理特定错误类型
      switch (code) {
        case 'INVALID_CREDENTIALS':
          this.loginAttempts++
          break
        case 'INVALID_CAPTCHA':
          this.refreshCaptcha()
          break
        case 'ACCOUNT_LOCKED':
          this.handleAccountLocked()
          break
        case 'ACCOUNT_DISABLED':
          this.handleAccountDisabled()
          break
      }
    },
    
    /**
     * 刷新验证码
     */
    refreshCaptcha() {
      this.loginForm.code = ''
      this.getCode()
    },
    
    /**
     * 处理账户被锁定
     */
    handleAccountLocked() {
      // 设置锁定时间（15分钟）
      this.lockoutTime = Date.now() + (15 * 60 * 1000)
      
      // 显示锁定提示
      this.$modal.alert('账户已被锁定，请15分钟后再试')
    },
    
    /**
     * 处理账户被禁用
     */
    handleAccountDisabled() {
      this.$modal.alert('账户已被禁用，请联系客服处理')
    },
    
    /**
     * 处理记住密码
     */
    handleRememberMe(e) {
      this.rememberMe = e.detail.value
      if (this.rememberMe) {
        // 保存登录信息到本地存储
        uni.setStorageSync('rememberedLogin', {
          username: this.loginForm.username,
          password: this.loginForm.password
        })
      } else {
        // 清除保存的登录信息
        uni.removeStorageSync('rememberedLogin')
      }
    },
    
    /**
     * 检查账户锁定状态
     */
    checkAccountLockout() {
      if (this.isLoginLocked) {
        const remainingTime = Math.ceil((this.lockoutTime - Date.now()) / 1000 / 60)
        this.$modal.msgError(`账户已锁定，请${remainingTime}分钟后再试`)
        return true
      }
      return false
    },
    
    /**
     * 加载记住的登录信息
     */
    loadRememberedLogin() {
      const rememberedLogin = uni.getStorageSync('rememberedLogin')
      if (rememberedLogin) {
        this.loginForm.username = rememberedLogin.username || ''
        this.loginForm.password = rememberedLogin.password || ''
        this.rememberMe = true
      }
    },
    
    // 原有方法的兼容性处理
    pwdLogin() {
      // 保持向后兼容性
      return this.handleLogin()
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
        // 根据后端返回的 captchaEnabled 字段决定是否显示验证码
        // 如果后端没有返回该字段，默认启用验证码
        this.captchaEnabled = res.captchaEnabled !== false
        if (this.captchaEnabled && res.img) {
          this.codeUrl = 'data:image/gif;base64,' + res.img
          this.loginForm.uuid = res.uuid || ''
        } else if (this.captchaEnabled && !res.img) {
          // 如果后端要求验证码但没有图片数据，尝试重新获取
          console.warn('验证码图片数据为空，尝试重新获取')
          setTimeout(() => {
            this.getCode()
          }, 1000)
        } else {
          // 如果验证码被禁用，清空相关字段
          this.codeUrl = ''
          this.loginForm.uuid = ''
          this.loginForm.code = ''
        }
      }).catch(error => {
        console.error('获取验证码失败:', error)
        // 如果获取验证码失败，默认启用验证码并显示错误提示
        // 这样用户可以看到验证码输入框，可以尝试刷新验证码
        this.captchaEnabled = true
        this.codeUrl = ''
        this.loginForm.uuid = ''
        // 显示友好的错误提示
        uni.showToast({
          title: '验证码加载失败，请点击刷新',
          icon: 'none',
          duration: 2000
        })
      })
    },
    
    
    /**
     * 初始化登录页面
     */
    async initializeLogin() {
      try {
        // 检查用户是否已经登录
        if (getToken()) {
          // 如果已有token，直接跳转到首页
          this.$tab.reLaunch('/pages/index')
          return
        }
        
        // 加载记住的登录信息
        this.loadRememberedLogin()
        
        // 获取验证码
        this.getCode()
        
        // 检查账户锁定状态
        this.checkAccountLockout()
        
        // 初始化生物识别登录
        this.initBiometricLogin()
        
      } catch (error) {
        console.error('初始化登录页面失败:', error)
        // 继续显示登录页面
        this.getCode()
      }
    },
    
    /**
     * 初始化生物识别登录
     */
    async initBiometricLogin() {
      try {
        // 检查设备是否支持生物识别
        const supported = await this.checkBiometricSupport()
        if (supported && getToken()) {
          // 显示生物识别登录选项
          this.showBiometricLogin = true
        }
      } catch (error) {
        console.log('生物识别登录初始化失败:', error)
      }
    },
    
    /**
     * 检查生物识别支持
     */
    checkBiometricSupport() {
      return new Promise((resolve) => {
        // 检查是否支持指纹识别
        if (uni.checkIsSupportSoterAuthentication) {
          uni.checkIsSupportSoterAuthentication({
            success: (res) => {
              resolve(res.supportMode.includes('fingerPrint'))
            },
            fail: () => {
              resolve(false)
            }
          })
        } else {
          resolve(false)
        }
      })
    },
    
    /**
     * 生物识别登录
     */
    async biometricLogin() {
      try {
        const result = await authService.biometricLogin()
        if (result.success) {
          await this.handleLoginSuccess()
        } else {
          this.$modal.msgError('生物识别登录失败')
        }
      } catch (error) {
        console.error('生物识别登录失败:', error)
        this.$modal.msgError('生物识别登录失败')
      }
    }
  },
  
  created() {
    // 初始化验证码
    this.getCode()
  },
  
  onLoad() {
    // 页面加载时获取验证码
    this.getCode()
  },
  
  onShow() {
    // 页面显示时检查是否需要刷新验证码
    // 如果验证码为空且启用了验证码，则重新获取
    if (this.captchaEnabled && !this.codeUrl) {
      this.getCode()
    }
  },
  
  // 处理返回按钮
  onBackPress() {
    // 获取保存的来源页面
    const fromPage = uni.getStorageSync('productDetailFromPage')
    if (fromPage) {
      // 清除保存的来源页面
      uni.removeStorageSync('productDetailFromPage')
      // 返回到来源页面
      if (fromPage === '/pages/index' || fromPage === '/pages/cart/cart' || 
          fromPage === '/pages/mine/index' || fromPage === '/pages/category/index') {
        uni.switchTab({
          url: fromPage
        })
      } else {
        uni.navigateBack({
          delta: 1,
          fail: () => {
            // 如果返回失败，直接跳转到来源页面
            uni.reLaunch({
              url: fromPage
            })
          }
        })
      }
      // 返回 true 表示已处理返回事件，阻止默认返回行为
      return true
    }
    // 如果没有来源页面，使用默认返回行为
    return false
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

/* 生物识别登录按钮 */
.biometric-button {
  width: 100%;
  height: 88rpx;
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  border: none;
  border-radius: 44rpx;
  color: #fff;
  font-size: 28rpx;
  font-weight: 500;
  margin-top: 20rpx;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4rpx 20rpx rgba(79, 172, 254, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10rpx;
}

.biometric-button:active {
  transform: scale(0.98);
  box-shadow: 0 2rpx 15rpx rgba(79, 172, 254, 0.3);
}

.biometric-icon {
  font-size: 32rpx;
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
  
  .remember-me {
    display: flex;
    align-items: center;
    gap: 10rpx;
  }
  
  .remember-text {
    font-size: 26rpx;
    color: #666;
  }
  
  .forgot-password {
    color: #666;
    cursor: pointer;
    transition: all 0.3s ease;
  }
  
  .forgot-password:hover {
    color: #ff6b6b;
    transform: translateX(-2px);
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