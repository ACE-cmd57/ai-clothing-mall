<template>
  <view class="mine-container" :style="{height: `${windowHeight}px`}">
    <!-- 顶部个人信息栏 - 保持不变 -->
    <view class="header-section glass">
      <view class="flex padding justify-between">
        <view class="flex align-center">
          <view v-if="!avatar" class="cu-avatar xl round bg-white" @click="handleToLogin">
            <view class="iconfont icon-people text-gray icon"></view>
          </view>
          <image v-if="avatar" @click="handleToInfo" :src="avatar" class="cu-avatar xl round" mode="aspectFill">
          </image>
          <view v-if="!name" @click="handleToLogin" class="login-tip">
            点击登录
          </view>
          <view v-if="name" @click="handleToInfo" class="user-info">
            <view class="u_title">
              {{ name }}
            </view>
            <view class="u_subtitle">
              查看个人资料
            </view>
          </view>
        </view>
        <view @click="handleToSetting" class="flex align-center user-action glass">
          <text>设置</text>
          <view class="iconfont icon-right"></view>
        </view>
      </view>
    </view>

    <!-- 功能区域 -->
    <view class="content-section">
      <!-- 第一排按钮：订单状态 -->
      <view class="compact-card-section">
        <view class="compact-section-header">
          <text class="compact-title">订单状态</text>
        </view>
        <view class="compact-button-grid">
          <view class="compact-button-item" @click="handlePendingPayment">
            <view class="compact-icon-container">
              <!-- 替换为本地图片 -->
              <image src="/static/fukuan.png" mode="aspectFit" class="icon-image"></image>
              <view v-if="orderCounts.pending > 0" class="order-badge">{{ orderCounts.pending }}</view>
            </view>
            <text class="compact-button-text">待付款</text>
          </view>
          <view class="compact-button-item" @click="handlePendingShipment">
            <view class="compact-icon-container">
              <image src="/static/daifahuo.png" mode="aspectFit" class="icon-image"></image>
              <view v-if="orderCounts.shipped > 0" class="order-badge">{{ orderCounts.shipped }}</view>
            </view>
            <text class="compact-button-text">待发货</text>
          </view>
          <view class="compact-button-item" @click="handlePendingReceipt">
            <view class="compact-icon-container ">
              <image src="/static/daishouhuo.png" mode="aspectFit" class="icon-image"></image>
              <view v-if="orderCounts.received > 0" class="order-badge">{{ orderCounts.received }}</view>
            </view>
            <text class="compact-button-text">待收货</text>
          </view>
          <view class="compact-button-item" @click="handlePendingReview">
            <view class="compact-icon-container ">
              <image src="/static/daipinjia.png" mode="aspectFit" class="icon-image"></image>
              <view v-if="orderCounts.review > 0" class="order-badge">{{ orderCounts.review }}</view>
            </view>
            <text class="compact-button-text">待评价</text>
          </view>
        </view>
      </view>

      <!-- 第二排按钮：常用功能 -->
      <view class="compact-card-section">
        <view class="compact-section-header">
          <text class="compact-title">常用功能</text>
        </view>
        <view class="compact-button-grid">
          <view class="compact-button-item" @click="handleMyOrders">
            <view class="compact-icon-container ">
              <image src="/static/wodedingdan.png" mode="aspectFit" class="icon-image"></image>
            </view>
            <text class="compact-button-text">我的订单</text>
          </view>
          <view class="compact-button-item" @click="handleMember">
            <view class="compact-icon-container ">
              <image src="/static/qianbao.png" mode="aspectFit" class="icon-image"></image>
            </view>
            <text class="compact-button-text">钱包</text>
          </view>
          <view class="compact-button-item" @click="handleMessage">
            <view class="compact-icon-container ">
              <image src="/static/xiaoxi.png" mode="aspectFit" class="icon-image"></image>
            </view>
            <text class="compact-button-text">消息</text>
          </view>
          <view class="compact-button-item" @click="handleAITryOn">
            <view class="compact-icon-container">
              <image src="/static/images/tabbar/服装.png" mode="aspectFit" class="icon-image"></image>
            </view>
            <text class="compact-button-text">AI试衣</text>
          </view>
        </view>
      </view>

      <!-- 优化后的菜单列表 -->
      <view class="menu-list-section compact-card-section">
        <view class="natural-menu-list">
          <view class="natural-menu-item" @click="handleToEditInfo">
            <view class="menu-content">
              <view class="menu-icon-wrapper">
                <view class="natural-icon bg-soft-blue">
                  <view class="iconfont icon-user text-white"></view>
                </view>
              </view>
              <view class="menu-text-wrapper">
                <text class="natural-menu-text">编辑资料</text>
                <text class="natural-menu-desc">完善个人信息</text>
              </view>
            </view>
            <view class="menu-arrow">
              <view class="iconfont icon-arrow-right natural-arrow"></view>
            </view>
          </view>
          
          <view class="natural-menu-item" @click="handleHelp">
            <view class="menu-content">
              <view class="menu-icon-wrapper">
                <view class="natural-icon bg-soft-orange">
                  <view class="iconfont icon-help text-white"></view>
                </view>
              </view>
              <view class="menu-text-wrapper">
                <text class="natural-menu-text">常见问题</text>
                <text class="natural-menu-desc">使用指南与帮助</text>
              </view>
            </view>
            <view class="menu-arrow">
              <view class="iconfont icon-arrow-right natural-arrow"></view>
            </view>
          </view>
          
          <view class="natural-menu-item" @click="handleAbout">
            <view class="menu-content">
              <view class="menu-icon-wrapper">
                <view class="natural-icon bg-soft-red">
                  <view class="iconfont icon-aixin text-white"></view>
                </view>
              </view>
              <view class="menu-text-wrapper">
                <text class="natural-menu-text">关于我们</text>
                <text class="natural-menu-desc">了解产品与团队</text>
              </view>
            </view>
            <view class="menu-arrow">
              <view class="iconfont icon-arrow-right natural-arrow"></view>
            </view>
          </view>
          
          <view class="natural-menu-item" @click="handleToSetting">
            <view class="menu-content">
              <view class="menu-icon-wrapper">
                <view class="natural-icon bg-soft-purple">
                  <view class="iconfont icon-setting text-white"></view>
                </view>
              </view>
              <view class="menu-text-wrapper">
                <text class="natural-menu-text">应用设置</text>
                <text class="natural-menu-desc">个性化配置选项</text>
              </view>
            </view>
            <view class="menu-arrow">
              <view class="iconfont icon-arrow-right natural-arrow"></view>
            </view>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { getToken } from '@/utils/auth'
import { getOrderList } from '@/api/app/order'

export default {
  data() {
    return {
      // name会通过计算属性获取，这里不再需要
      orderCounts: {
        pending: 0,    // 待付款
        shipped: 0,    // 待发货
        received: 0,   // 待收货
        review: 0      // 待评价
      }
    }
  },
  computed: {
    name() {
      return this.$store.state.user.name
    },
    avatar() {
      return this.$store.state.user.avatar
    },
    windowHeight() {
      return uni.getSystemInfoSync().windowHeight - 50
    }
  },
  // 监听store中用户信息变化
  watch: {
    '$store.state.user.name': function(newName) {
      // 当用户名变化时，可以执行一些逻辑
      console.log('用户名更新:', newName)
    },
    '$store.state.user.avatar': function(newAvatar) {
      // 当头像变化时，可以执行一些逻辑
      console.log('头像更新:', newAvatar)
    }
  },
  // 页面显示时检查登录状态并更新用户信息
  onShow() {
    // 主动获取用户信息以确保状态最新
    if (this.$store.state.user.token) {
      this.$store.dispatch('GetInfo').catch(error => {
        console.warn('获取用户信息失败:', error)
      })
      // 加载订单数量统计
      this.loadOrderCounts()
    }
  },
  methods: {
    // 加载订单数量统计
    async loadOrderCounts() {
      try {
        // 检查是否已登录
        const token = uni.getStorageSync('token') || this.$store.state.user.token
        if (!token) {
          // 未登录，不加载订单数量
          return
        }
        
        // 并行请求各状态订单数量，使用 Promise.allSettled 确保即使某个请求失败也不影响其他请求
        const [pendingRes, shippedRes, receivedRes, reviewRes] = await Promise.allSettled([
          getOrderList({ pageNum: 1, pageSize: 1, status: 0 }).catch(() => ({ total: 0 })), // 待付款
          getOrderList({ pageNum: 1, pageSize: 1, status: 1 }).catch(() => ({ total: 0 })), // 待发货
          getOrderList({ pageNum: 1, pageSize: 1, status: 2 }).catch(() => ({ total: 0 })), // 待收货
          getOrderList({ pageNum: 1, pageSize: 1, status: 4 }).catch(() => ({ total: 0 }))  // 待评价
        ])
        
        // 处理每个请求的结果
        this.orderCounts.pending = pendingRes.status === 'fulfilled' ? (pendingRes.value?.total || 0) : 0
        this.orderCounts.shipped = shippedRes.status === 'fulfilled' ? (shippedRes.value?.total || 0) : 0
        this.orderCounts.received = receivedRes.status === 'fulfilled' ? (receivedRes.value?.total || 0) : 0
        this.orderCounts.review = reviewRes.status === 'fulfilled' ? (reviewRes.value?.total || 0) : 0
      } catch (error) {
        // 静默失败，不影响页面正常使用
        console.warn('加载订单数量失败:', error)
        // 重置为0，避免显示错误数据
        this.orderCounts = {
          pending: 0,
          shipped: 0,
          received: 0,
          review: 0
        }
      }
    },
    
    handleToInfo() {
      this.$tab.navigateTo('/pages/mine/info/index')
    },
    handleToEditInfo() {
      this.$tab.navigateTo('/pages/mine/info/edit')
    },
    handleToSetting() {
      this.$tab.navigateTo('/pages/mine/setting/index')
    },
    handleToLogin() {
      // 修复登录跳转问题
      try {
        // 关键点：必须先导入并设置登录授权标志
        const { setAllowLoginAccess } = require('@/permission');
        setAllowLoginAccess(true);
        
        console.log('已设置登录授权，准备跳转...');
        
        // 直接使用uni.reLaunch进行跳转
        uni.reLaunch({
          url: '/pages/login',
          success: () => {
            console.log('登录页面跳转成功');
          },
          fail: (err) => {
            console.error('登录页面跳转失败:', err);
            // 提供备用跳转方式
            uni.showModal({
              title: '提示',
              content: '跳转失败，尝试备用方式',
              success: (res) => {
                if (res.confirm) {
                  uni.navigateTo({ 
                    url: '/pages/login',
                    fail: (err2) => {
                      console.error('备用跳转也失败:', err2);
                      uni.showToast({ title: '无法跳转到登录页面', icon: 'none' });
                    }
                  });
                }
              }
            });
          }
        });
      } catch (error) {
        console.error('登录跳转异常:', error);
        uni.showToast({ title: '系统异常，请稍后重试', icon: 'none' });
      }
    },
    handleToAvatar() {
      this.$tab.navigateTo('/pages/mine/avatar/index')
    },
    handleHelp() {
      this.$tab.navigateTo('/pages/mine/help/index')
    },
    handleAbout() {
      this.$tab.navigateTo('/pages/mine/about/index')
    },
	handleAITryOn() {
	  this.$tab.navigateTo('/pages/aitryon/index')
	},
    
    // 检查订单相关操作的登录状态
    checkOrderLogin() {
      if (!getToken()) {
        uni.showToast({
          title: '请先登录',
          icon: 'none',
          duration: 1500
        })
        setTimeout(() => {
          this.handleToLogin()
        }, 1500)
        return false
      }
      return true
    },
    
    // 第一排按钮方法 - 带状态跳转到订单页面
    handlePendingPayment() {
      if (!this.checkOrderLogin()) return
      // 跳转到待付款订单 (status=0)
      uni.navigateTo({
        url: '/pages/orders/index?status=0'
      })
    },
    handlePendingShipment() {
      if (!this.checkOrderLogin()) return
      // 跳转到待发货订单 (status=1)
      uni.navigateTo({
        url: '/pages/orders/index?status=1'
      })
    },
    handlePendingReceipt() {
      if (!this.checkOrderLogin()) return
      // 跳转到待收货订单 (status=2)
      uni.navigateTo({
        url: '/pages/orders/index?status=2'
      })
    },
    handlePendingReview() {
      if (!this.checkOrderLogin()) return
      // 跳转到待评价订单 (status=4)
      uni.navigateTo({
        url: '/pages/orders/index?status=4'
      })
    },
    
    // 第二排新增按钮方法
    handleMyOrders() {
      if (!this.checkOrderLogin()) return
      // 跳转到我的订单 (全部订单)
      uni.navigateTo({
        url: '/pages/orders/index'
      })
    },
    handleMember() {
      this.$modal.showToast('跳转到钱包')
    },
    handleMessage() {
      this.$modal.showToast('跳转到消息中心')
    }
  }
}
</script>

<style lang="scss" scoped>
page {
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%);
  overflow: hidden;
}

:root {
  --primary-blue: #3c96f3;
  --light-blue: #e6f0ff;
  --glass-bg: rgba(255, 255, 255, 0.92);
  --glass-border: rgba(255, 255, 255, 0.98);
  --glass-shadow: 0 8px 32px rgba(0, 0, 0, 0.05);
}

.glass {
  background: var(--glass-bg);
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
  border: 1px solid var(--glass-border);
  box-shadow: var(--glass-shadow);
}

.mine-container {
  width: 100%;
  height: 100%;
  position: relative;
  overflow: hidden;
  padding: 15px;
  
  .header-section {
    padding: 20px;
    margin-bottom: 20px;
    position: relative;
    overflow: hidden;
    z-index: 2;
    
    .login-tip {
      font-size: 18px;
      margin-left: 15px;
      font-weight: bold;
      letter-spacing: 1px;
      color: #3c96f3;
    }

    .cu-avatar {
      width: 70px;
      height: 70px;
      border: 3px solid rgba(255, 255, 255, 0.8);
      box-shadow: 0 4px 10px rgba(0, 0, 0, 0.05);
      z-index: 2;
      border-radius: 50%;
      overflow: hidden;
      
      image {
        width: 100%;
        height: 100%;
        border-radius: 50%;
        display: block;
      }
      
      .icon {
        font-size: 40px;
        color: #a0aec0;
      }
    }

    .user-info {
      margin-left: 15px;
      z-index: 2;
      
      .u_title {
        font-size: 20px;
        font-weight: bold;
        margin-bottom: 5px;
        color: #2d3748;
      }
      
      .u_subtitle {
        font-size: 13px;
        color: #718096;
      }
    }
    
    .user-action {
      background: rgba(255, 255, 255, 0.7);
      padding: 8px 15px;
      border-radius: 20px;
      font-size: 14px;
      transition: all 0.3s;
      z-index: 2;
      color: #3c96f3;
      box-shadow: 0 2px 5px rgba(0, 0, 0, 0.05);
      
      &:active {
        background: rgba(255, 255, 255, 0.9);
        transform: scale(0.95);
      }
    }
  }

  .content-section {
    position: relative;
    top: -40px;
    padding: 0;
    z-index: 3;
    
    /* 紧凑卡片区域 - 保持不变 */
    .compact-card-section {
      background: rgba(255, 255, 255, 0.95);
      backdrop-filter: blur(10px);
      border: 1px solid rgba(255, 255, 255, 0.8);
      border-radius: 12px;
      box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
      margin-bottom: 12px;
      padding: 10px;
      transition: all 0.3s ease;
      
      &:active {
        transform: scale(0.98);
      }
      
      .compact-section-header {
        margin-bottom: 8px;
        padding: 0 5px;
        
        .compact-title {
          font-size: 14px;
          font-weight: 600;
          color: #2d3748;
          display: flex;
          align-items: center;
          
          &::before {
            content: '';
            width: 3px;
            height: 12px;
            background: linear-gradient(135deg, #667eea, #764ba2);
            border-radius: 2px;
            margin-right: 6px;
          }
        }
      }
      
      .compact-button-grid {
        display: grid;
        grid-template-columns: repeat(4, 1fr);
        gap: 6px;
        
        .compact-button-item {
          display: flex;
          flex-direction: column;
          align-items: center;
          padding: 8px 2px;
          transition: all 0.3s ease;
          border-radius: 8px;
          
          &:active {
            background: rgba(0, 0, 0, 0.03);
            transform: scale(0.95);
          }
          
          .compact-icon-container {
            width: 38px;
            height: 38px;
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            margin-bottom: 5px;
            position: relative;
            // box-shadow: 0 3px 8px rgba(0, 0, 0, 0.12);
            // transition: transform 0.3s ease;
          }
          
          .order-badge {
            position: absolute;
            top: -4px;
            right: -4px;
            min-width: 16px;
            height: 16px;
            padding: 0 4px;
            background: #ff4d4f;
            color: #fff;
            font-size: 10px;
            line-height: 16px;
            text-align: center;
            border-radius: 8px;
            font-weight: 500;
            box-shadow: 0 2px 4px rgba(255, 77, 79, 0.3);
            z-index: 10;
          }
          
          .compact-button-text {
            font-size: 11px;
            font-weight: 500;
            color: #4a5568;
            text-align: center;
            line-height: 1.2;
            max-width: 100%;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
          }
        }
      }
    }
    
    /* 优化后的自然风格菜单列表 */
    .menu-list-section {
      .natural-menu-list {
        border-radius: 10px;
        overflow: hidden;
        
        .natural-menu-item {
          display: flex;
          align-items: center;
          justify-content: space-between;
          padding: 16px 12px;
          background: rgba(255, 255, 255, 0.6);
          margin-bottom: 8px;
          border-radius: 10px;
          transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
          border: 1px solid rgba(255, 255, 255, 0.8);
          position: relative;
          overflow: hidden;
          
          &:last-child {
            margin-bottom: 0;
          }
          
          &::before {
            content: '';
            position: absolute;
            top: 0;
            left: -100%;
            width: 100%;
            height: 100%;
            background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.4), transparent);
            transition: left 0.6s ease;
          }
          
          &:active {
            background: rgba(255, 255, 255, 0.8);
            transform: translateY(1px);
            box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
            
            &::before {
              left: 100%;
            }
          }
          
          .menu-content {
            display: flex;
            align-items: center;
            flex: 1;
          }
          
          .menu-icon-wrapper {
            margin-right: 15px;
          }
          
          .natural-icon {
            width: 44px;
            height: 44px;
            border-radius: 12px;
            display: flex;
            align-items: center;
            justify-content: center;
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
            transition: all 0.3s ease;
          }
          
          .menu-text-wrapper {
            display: flex;
            flex-direction: column;
          }
          
          .natural-menu-text {
            font-size: 16px;
            font-weight: 600;
            color: #2d3748;
            margin-bottom: 2px;
            line-height: 1.2;
          }
          
          .natural-menu-desc {
            font-size: 12px;
            color: #718096;
            line-height: 1.2;
            opacity: 0.8;
          }
          
          .menu-arrow {
            .natural-arrow {
              font-size: 14px;
              color: #cbd5e0;
              transition: all 0.3s ease;
            }
          }
          
          &:hover .natural-arrow {
            color: #4a5568;
            transform: translateX(2px);
          }
        }
      }
    }
  }
}

/* 响应式调整 */
@media (max-width: 768px) {
  .compact-card-section {
    margin-bottom: 10px;
    padding: 8px;
    
    .compact-button-grid {
      gap: 5px;
      
      .compact-button-item {
        padding: 6px 1px;
        
        .compact-icon-container {
          width: 35px;
          height: 35px;
          margin-bottom: 4px;
        }
        
        .compact-button-text {
          font-size: 10px;
        }
      }
    }
  }
  
  .natural-menu-item {
    padding: 14px 10px !important;
    
    .natural-icon {
      width: 40px !important;
      height: 40px !important;
    }
    
    .natural-menu-text {
      font-size: 15px !important;
    }
    
    .natural-menu-desc {
      font-size: 11px !important;
    }
  }
}

@media (max-width: 480px) {
  .compact-button-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 8px;
  }
}

/* 颜色定义 - 新增柔和色调 */
.bg-orange { background: linear-gradient(135deg, #ffb347, #ffcc33); }
.bg-blue { background: linear-gradient(135deg, #4facfe, #00f2fe); }
.bg-green { background: linear-gradient(135deg, #43e97b, #38f9d7); }
.bg-purple { background: linear-gradient(135deg, #a6c0fe, #f68084); }
.bg-red { background: linear-gradient(135deg, #ff9a9e, #fad0c4); }
.bg-pink { background: linear-gradient(135deg, #ffafbd, #ffc3a0); }
.bg-mauve { background: linear-gradient(135deg, #d8bfd8, #dda0dd); }
.bg-cyan { background: linear-gradient(135deg, #a1c4fd, #c2e9fb); }

/* 新增柔和色调 */
.bg-soft-blue { background: linear-gradient(135deg, #93c5fd, #60a5fa); }
.bg-soft-orange { background: linear-gradient(135deg, #fdba74, #f59e0b); }
.bg-soft-red { background: linear-gradient(135deg, #fca5a5, #ef4444); }
.bg-soft-purple { background: linear-gradient(135deg, #c4b5fd, #8b5cf6); }

.icon-image {
  width: 100%;
  height: 100%;
  border-radius: 50%;
}
</style>
