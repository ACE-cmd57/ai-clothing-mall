<template>
  <view 
    class="material-back-button" 
    @click="handleBackClick" 
    :style="buttonStyle"
    :class="{ 'is-pressed': isPressed, 'has-ripple': enableRipple }"
  >
    <view class="button-content">
      <text class="back-icon" :style="iconStyle">◁</text>
      <view v-if="enableRipple" class="ripple" :class="{ 'active': rippleActive }"></view>
    </view>
  </view>
</template>

<script>
export default {
  name: 'MaterialBackButton',
  props: {
    color: {
      type: String,
      default: '#2a6bc9'
    },
    size: {
      type: String,
      default: 'medium'
    },
    shadow: {
      type: Boolean,
      default: true
    },
    enableRipple: {
      type: Boolean,
      default: true
    },
    enableHaptic: {
      type: Boolean,
      default: true
    },
    customBackFunction: {
      type: Function,
      default: null
    },
    fallbackUrl: {
      type: String,
      default: '/pages/index'
    },
    animationType: {
      type: String,
      default: 'slide-out-right'
    },
    animationDuration: {
      type: Number,
      default: 300
    }
  },
  data() {
    return {
      isPressed: false,
      rippleActive: false
    };
  },
  computed: {
    buttonStyle() {
      const sizeMap = {
        small: '40rpx',
        medium: '56rpx',
        large: '72rpx'
      };
      
      const styles = {
        width: sizeMap[this.size] || sizeMap.medium,
        height: sizeMap[this.size] || sizeMap.medium,
        backgroundColor: 'rgba(128, 128, 128, 0.3)',
        borderRadius: '12rpx',
        position: 'fixed',
        top: '20rpx',
        left: '20rpx',
        zIndex: 999
      };
      
      if (this.shadow) {
        styles.boxShadow = '0 4px 12px rgba(0, 0, 0, 0.15)';
      }
      
      return styles;
    },
    
    iconStyle() {
      const sizeMap = {
        small: '18rpx',
        medium: '24rpx',
        large: '30rpx'
      };
      
      return {
        fontSize: sizeMap[this.size] || sizeMap.medium
      };
    }
  },
  methods: {
    async handleBackClick(event) {
      // 防止重复点击
      if (this.isPressed) return;
      
      this.isPressed = true;
      
      // 触觉反馈
      if (this.enableHaptic) {
        uni.vibrateShort();
      }
      
      // 涟漪效果
      if (this.enableRipple) {
        this.rippleActive = true;
        setTimeout(() => {
          this.rippleActive = false;
        }, 600);
      }
      
      // 记录返回操作
      this.recordBackAction();
      
      try {
        // 优先使用自定义返回逻辑
        if (this.customBackFunction) {
          await this.customBackFunction();
        } else if (this.$listeners.back) {
          this.$emit('back', event);
        } else {
          await this.performDefaultBack();
        }
      } catch (error) {
        console.error('返回操作失败:', error);
        // 如果自定义返回失败，使用默认返回
        await this.performDefaultBack();
      } finally {
        // 重置状态
        setTimeout(() => {
          this.isPressed = false;
        }, 300);
      }
    },
    
    async performDefaultBack() {
      // 获取页面栈信息
      const pages = getCurrentPages();
      const currentPage = pages[pages.length - 1];
      
      // 记录浏览路径
      this.recordNavigationPath('back', currentPage.route);
      
      // 执行返回操作
      uni.navigateBack({
        delta: 1,
        animationType: this.animationType,
        animationDuration: this.animationDuration,
        fail: async () => {
          // 如果无法返回，则跳转到指定页面
          // 检查是否是tabBar页面（常见的tabBar路径）
          const tabBarPaths = ['/pages/index', '/pages/cart/cart', '/pages/mine/mine', '/pages/category/index'];
          const isTabBarPage = tabBarPaths.some(path => this.fallbackUrl.includes(path)) || this.fallbackUrl.includes('tab');
          
          if (isTabBarPage || this.fallbackUrl.includes('tab')) {
            await uni.switchTab({
              url: this.fallbackUrl
            });
          } else {
            await uni.navigateTo({
              url: this.fallbackUrl
            });
          }
        }
      });
    },
    
    recordBackAction() {
      try {
        const backAction = {
          type: 'back_button_click',
          timestamp: new Date().toISOString(),
          page: getCurrentPages().pop().route,
          userAgent: navigator.userAgent
        };
        
        let navigationHistory = uni.getStorageSync('navigationHistory') || [];
        navigationHistory.push(backAction);
        
        // 限制历史记录数量
        if (navigationHistory.length > 50) {
          navigationHistory = navigationHistory.slice(-30);
        }
        
        uni.setStorageSync('navigationHistory', navigationHistory);
      } catch (error) {
        console.log('记录导航历史失败:', error);
      }
    },
    
    recordNavigationPath(action, page) {
      try {
        const pathRecord = {
          action: action,
          page: page,
          timestamp: new Date().toISOString(),
          referrer: document.referrer
        };
        
        let pathHistory = uni.getStorageSync('pathHistory') || [];
        pathHistory.push(pathRecord);
        
        if (pathHistory.length > 100) {
          pathHistory = pathHistory.slice(-50);
        }
        
        uni.setStorageSync('pathHistory', pathHistory);
      } catch (error) {
        console.log('记录路径失败:', error);
      }
    }
  }
}
</script>

<style scoped>
.material-back-button {
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
  position: fixed;
  top: 20rpx;
  left: 20rpx;
  z-index: 999;
  overflow: hidden;
  user-select: none;
  -webkit-tap-highlight-color: transparent;
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
}

.material-back-button:active {
  transform: scale(0.9);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2) !important;
}

.material-back-button::before {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  width: 0;
  height: 0;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.3);
  transform: translate(-50%, -50%);
  transition: width 0.6s, height 0.6s;
  z-index: 1;
}

.material-back-button.is-pressed::before {
  width: 100%;
  height: 100%;
}

.material-back-button:active::before {
  width: 100%;
  height: 100%;
}

.button-content {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  position: relative;
  z-index: 1;
}

.back-icon {
  color: #FFFFFF;
  font-size: 24rpx;
  font-weight: bold;
  line-height: 1;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.3);
  position: relative;
  z-index: 2;
  transition: transform 0.2s ease;
}

.material-back-button:hover .back-icon {
  transform: translateX(-2rpx);
}

.material-back-button.is-pressed {
  transform: scale(0.9);
}

.ripple {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.6);
  transform: scale(0);
  animation: ripple-animation 0.6s linear;
  z-index: 1;
}

@keyframes ripple-animation {
  to {
    transform: scale(4);
    opacity: 0;
  }
}

.material-back-button.has-ripple {
  overflow: hidden;
}

/* 不同尺寸的状态效果 */
.material-back-button.size-small {
  transition: all 0.2s ease;
}

.material-back-button.size-medium {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.material-back-button.size-large {
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

/* 禁用状态 */
.material-back-button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none !important;
}

.material-back-button:disabled::before {
  display: none;
}

/* 深色模式适配 */
@media (prefers-color-scheme: dark) {
  .material-back-button {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3) !important;
  }
  
  .material-back-button::before {
    background: rgba(255, 255, 255, 0.2);
  }
}
</style>