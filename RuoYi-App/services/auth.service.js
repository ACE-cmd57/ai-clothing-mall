import { login, logout, getInfo, getCodeImg } from '@/api/login'
import { setToken, removeToken } from '@/utils/auth'
import storage from '@/utils/storage'
import constant from '@/utils/constant'

class AuthService {
  constructor() {
    this.maxRetries = 3
    this.retryDelay = 1000
    this.loginAttempts = 0
    this.isRefreshing = false
  }

  /**
   * 用户登录
   * @param {Object} credentials - 登录凭证
   * @param {string} credentials.username - 用户名
   * @param {string} credentials.password - 密码
   * @param {string} credentials.code - 验证码
   * @param {string} credentials.uuid - 验证码UUID
   * @returns {Promise<Object>} 登录结果
   */
  async login(credentials) {
    try {
      // 输入验证
      this.validateCredentials(credentials)
      
      // 显示加载状态
      uni.showLoading({
        title: '登录中...',
        mask: true
      })

      // 尝试登录（带重试机制）
      const result = await this.retryLogin(credentials)
      
      // 处理登录成功
      await this.handleLoginSuccess(result)
      
      uni.hideLoading()
      
      return {
        success: true,
        message: '登录成功',
        data: result
      }
    } catch (error) {
      uni.hideLoading()
      
      // 处理登录失败
      return this.handleLoginError(error)
    }
  }

  /**
   * 验证登录凭证
   * @param {Object} credentials - 登录凭证
   */
  validateCredentials(credentials) {
    const { username, password } = credentials
    
    if (!username || username.trim().length < 3) {
      throw new Error('用户名长度不能少于3个字符')
    }
    
    if (!password || password.length < 6) {
      throw new Error('密码长度不能少于6个字符')
    }
    
    // 验证码验证由前端页面和后端共同完成，这里不做强制验证
    // 如果后端要求验证码，会在登录时返回相应的错误信息
  }

  /**
   * 带重试机制的登录
   * @param {Object} credentials - 登录凭证
   * @param {number} retryCount - 重试次数
   * @returns {Promise<Object>} 登录结果
   */
  async retryLogin(credentials, retryCount = 0) {
    try {
      const { username, password, code, uuid } = credentials
      const result = await login(username.trim(), password, code, uuid)
      
      // 重置登录尝试次数
      this.loginAttempts = 0
      
      return result
    } catch (error) {
      // 网络错误重试
      if (this.isNetworkError(error) && retryCount < this.maxRetries) {
        await this.delay(this.retryDelay * Math.pow(2, retryCount))
        return this.retryLogin(credentials, retryCount + 1)
      }
      
      throw error
    }
  }

  /**
   * 处理登录成功
   * @param {Object} result - 登录结果
   */
  async handleLoginSuccess(result) {
    // 保存token到本地存储（同步操作，确保立即生效）
    setToken(result.token)
    
    // 立即更新Vuex store中的token，确保后续请求能带上正确的token
    if (getApp().$store) {
      getApp().$store.commit('SET_TOKEN', result.token)
    }
    
    // 记录登录时间
    storage.set('lastLoginTime', new Date().toISOString())
    
    // 等待一小段时间确保token已经同步到所有地方（特别是request.js中的getToken()）
    await this.delay(100)
    
    // 获取用户信息并更新到Vuex store
    try {
      const userInfo = await this.getUserInfo()
      
      // 确保用户信息被更新到Vuex store
      if (getApp().$store) {
        getApp().$store.commit('SET_ID', userInfo.id)
        getApp().$store.commit('SET_NAME', userInfo.name)
        getApp().$store.commit('SET_AVATAR', userInfo.avatar)
        getApp().$store.commit('SET_ROLES', userInfo.roles)
        getApp().$store.commit('SET_PERMISSIONS', userInfo.permissions)
      }
    } catch (error) {
      console.warn('获取用户信息失败:', error)
      // 如果获取用户信息失败，不影响登录流程，用户信息可以稍后获取
    }
    
    // 记录登录统计
    this.recordLoginStats(true)
  }

  /**
   * 处理登录错误
   * @param {Error} error - 错误对象
   * @returns {Object} 错误处理结果
   */
  handleLoginError(error) {
    this.loginAttempts++
    
    let errorMessage = '登录失败，请重试'
    let errorCode = 'LOGIN_FAILED'
    
    if (error.message) {
      errorMessage = error.message
    } else if (error.code) {
      switch (error.code) {
        case 'USER_NOT_FOUND':
          errorMessage = '用户名或密码错误'
          errorCode = 'INVALID_CREDENTIALS'
          break
        case 'INVALID_CAPTCHA':
          errorMessage = '验证码错误'
          errorCode = 'INVALID_CAPTCHA'
          break
        case 'ACCOUNT_LOCKED':
          errorMessage = '账户已被锁定，请联系客服'
          errorCode = 'ACCOUNT_LOCKED'
          break
        case 'ACCOUNT_DISABLED':
          errorMessage = '账户已被禁用'
          errorCode = 'ACCOUNT_DISABLED'
          break
        default:
          errorMessage = error.msg || '登录失败，请重试'
      }
    }
    
    // 记录登录统计
    this.recordLoginStats(false, errorCode)
    
    return {
      success: false,
      message: errorMessage,
      code: errorCode,
      error: error
    }
  }

  /**
   * 获取用户信息
   * @returns {Promise<Object>} 用户信息
   */
  async getUserInfo() {
    try {
      const result = await getInfo()
      
      // 处理用户信息
      const userInfo = this.processUserInfo(result)
      
      // 保存用户信息到存储
      this.saveUserInfo(userInfo)
      
      return userInfo
    } catch (error) {
      console.error('获取用户信息失败:', error)
      throw error
    }
  }

  /**
   * 处理用户信息
   * @param {Object} result - API返回结果
   * @returns {Object} 处理后的用户信息
   */
  processUserInfo(result) {
    const user = result.user || {}
    const roles = result.roles || ['ROLE_DEFAULT']
    const permissions = result.permissions || []
    
    return {
      id: user.userId || '',
      name: user.userName || '',
      avatar: this.processAvatar(user.avatar),
      roles: roles,
      permissions: permissions,
      email: user.email || '',
      phone: user.phonenumber || '',
      dept: user.dept || {},
      createTime: user.createTime || ''
    }
  }

  /**
   * 处理头像URL
   * @param {string} avatar - 头像路径
   * @returns {string} 处理后的头像URL
   */
  processAvatar(avatar) {
    if (!avatar) return '/static/images/profile.jpg'
    
    // 检查是否是HTTP链接
    if (avatar.startsWith('http')) {
      return avatar
    }
    
    // 拼接基础URL
    const baseUrl = process.env.VUE_APP_BASE_API || 'https://vue.ruoyi.vip/prod-api'|| 'http://b946a955.natappfree.cc/'
    return baseUrl + avatar
  }

  /**
   * 保存用户信息
   * @param {Object} userInfo - 用户信息
   */
  saveUserInfo(userInfo) {
    const constants = {
      id: 'sys_user_id',
      name: 'sys_user_name',
      avatar: 'sys_user_avatar',
      roles: 'sys_user_roles',
      permissions: 'sys_user_permissions'
    }
    
    storage.set(constants.id, userInfo.id)
    storage.set(constants.name, userInfo.name)
    storage.set(constants.avatar, userInfo.avatar)
    storage.set(constants.roles, JSON.stringify(userInfo.roles))
    storage.set(constants.permissions, JSON.stringify(userInfo.permissions))
  }

  /**
   * 用户登出
   * @returns {Promise<Object>} 登出结果
   */
  async logout() {
    try {
      uni.showLoading({
        title: '退出中...',
        mask: true
      })
      
      // 调用登出API
      await logout()
      
      // 清理本地数据
      this.clearAuthData()
      
      uni.hideLoading()
      
      return {
        success: true,
        message: '退出成功'
      }
    } catch (error) {
      uni.hideLoading()
      console.error('登出失败:', error)
      
      // 即使API调用失败，也清理本地数据
      this.clearAuthData()
      
      return {
        success: true,
        message: '退出成功'
      }
    }
  }

  /**
   * 清理认证数据
   */
  clearAuthData() {
    removeToken()
    storage.clean()
    
    // 清理待处理操作
    uni.removeStorageSync('pendingAction')
  }

  /**
   * 获取验证码
   * @returns {Promise<Object>} 验证码信息
   */
  async getCaptcha() {
    try {
      const result = await getCodeImg()
      
      return {
        enabled: result.captchaEnabled !== false,
        image: result.img ? 'data:image/gif;base64,' + result.img : '',
        uuid: result.uuid || ''
      }
    } catch (error) {
      console.error('获取验证码失败:', error)
      throw error
    }
  }

  /**
   * 检查登录状态
   * @returns {boolean} 是否已登录
   */
  isAuthenticated() {
    const token = getToken()
    return !!token
  }

  /**
   * 检查网络错误
   * @param {Error} error - 错误对象
   * @returns {boolean} 是否为网络错误
   */
  isNetworkError(error) {
    return error.code === 'NETWORK_ERROR' || 
           error.message?.includes('network') ||
           error.message?.includes('Network')
  }

  /**
   * 延迟函数
   * @param {number} ms - 延迟毫秒数
   * @returns {Promise} 延迟Promise
   */
  delay(ms) {
    return new Promise(resolve => setTimeout(resolve, ms))
  }

  /**
   * 记录登录统计
   * @param {boolean} success - 是否成功
   * @param {string} errorCode - 错误代码
   */
  recordLoginStats(success, errorCode = '') {
    const stats = {
      timestamp: new Date().toISOString(),
      success: success,
      errorCode: errorCode,
      attempts: this.loginAttempts
    }
    
    // 保存到本地存储用于分析
    const loginStats = uni.getStorageSync('loginStats') || []
    loginStats.push(stats)
    
    // 只保留最近100条记录
    if (loginStats.length > 100) {
      loginStats.splice(0, loginStats.length - 100)
    }
    
    uni.setStorageSync('loginStats', loginStats)
  }

  /**
   * 刷新token
   * @returns {Promise<boolean>} 是否刷新成功
   */
  async refreshToken() {
    if (this.isRefreshing) {
      return false
    }
    
    this.isRefreshing = true
    
    try {
      // 这里可以实现token刷新逻辑
      // 例如调用刷新token的API
      console.log('Token刷新逻辑待实现')
      return true
    } catch (error) {
      console.error('Token刷新失败:', error)
      return false
    } finally {
      this.isRefreshing = false
    }
  }
}

// 创建单例实例
const authService = new AuthService()

export default authService