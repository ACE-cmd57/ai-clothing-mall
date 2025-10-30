import { getToken } from '@/utils/auth'

// 登录页面
const loginPage = "/pages/login"
  
// 页面白名单 - 移除登录页面，单独控制
const whiteList = [
  '/pages/register', 
  '/pages/common/webview/index', 
  '/pages/index', 
  '/pages/category/index',
  '/pages/product/detail',
  '/pages/product/list',
  '/pages/search/index',
  '/pages/cart/cart',  // 允许未登录用户访问购物车页面
  '/pages/mine/index'   // 允许未登录用户访问个人中心页面
]

// 全局变量，用于标记是否允许访问登录页面
let allowLoginAccess = false

// 提供给外部设置登录授权的方法
export function setAllowLoginAccess(value) {
  allowLoginAccess = value
}

// 检查地址白名单
function checkWhite(url) {
  const path = url.split('?')[0]
  return whiteList.indexOf(path) !== -1
}

// 页面跳转验证拦截器
let list = ["navigateTo", "redirectTo", "reLaunch", "switchTab"]
list.forEach(item => {
  uni.addInterceptor(item, {
    invoke(to) {
      const path = to.url.split('?')[0]
      
      // 如果用户已登录，不允许访问登录页面
      if (getToken()) {
        if (path === loginPage) {
          uni.reLaunch({ url: "/" })
          return false
        }
        return true
      } else {
        // 如果访问的是登录页面，检查是否有授权标记
        if (path === loginPage) {
          if (allowLoginAccess) {
            // 允许访问后重置标记，确保只能访问一次
            allowLoginAccess = false
            return true
          } else {
            // 未授权访问登录页面，提示用户并跳转回首页
            uni.showToast({
              title: '请从个人中心进入登录页面',
              icon: 'none',
              duration: 2000
            })
            uni.reLaunch({
              url: '/pages/index'
            })
            return false
          }
        }
        
        // 检查白名单
        if (checkWhite(path)) {
          return true
        }
        
        // 提示用户需要登录，并跳转至个人中心页面
        uni.showToast({
          title: '请先登录',
          icon: 'none',
          duration: 2000
        })
        
        // 跳转到个人中心页面，用户可以在那里点击登录按钮
        uni.switchTab({
          url: '/pages/mine/index'
        })
        return false
      }
    },
    fail(err) {
      console.log(err)
    }
  })
})

// 添加页面加载拦截器，防止通过刷新或直接输入URL访问登录页面
uni.addInterceptor('onLoad', {
  invoke(e) {
    const pages = getCurrentPages()
    const currentPage = pages[pages.length - 1]
    const path = currentPage.route
    
    // 如果当前页面是登录页面
    if (path === 'pages/login') {
      // 如果用户已经登录，直接跳转到首页
      if (getToken()) {
        uni.reLaunch({
          url: '/pages/index'
        })
        return false
      }
      
      // 如果未授权访问登录页面
      if (!allowLoginAccess && !getToken()) {
        uni.showToast({
          title: '请从个人中心进入登录页面',
          icon: 'none',
          duration: 2000
        })
        
        setTimeout(() => {
          uni.reLaunch({
            url: '/pages/index'
          })
        }, 2000)
        return false
      }
      
      // 允许访问后重置标记
      allowLoginAccess = false
    }
  }
})
