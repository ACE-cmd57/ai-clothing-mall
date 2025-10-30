<template>
  <view class="category-container">
    <!-- 顶部导航栏 -->
    <view class="top-nav">
      <!-- Material Design 返回按钮 -->
      <MaterialBackButton 
        color="rgba(255, 107, 107, 1)" 
        size="medium" 
        :enableRipple="true"
        :enableHaptic="true"
        animationType="slide-out-right"
        :animationDuration="300"
        fallbackUrl="/pages/index"
        @back="handleBackNavigation"
      />
      
      <!-- 顶部搜索框 -->
      <view class="search-header">
        <view class="search-box">
          <uni-icons type="search" size="18" color="#999"></uni-icons>
          <input type="text" placeholder="搜索商品" v-model="searchQuery" @confirm="handleSearch" />
        </view>
      </view>
    </view>
    
    <!-- 主内容区域 -->
    <view class="main-content">
      <!-- 左侧一级分类列表 -->
      <view class="left-category">
        <view 
          v-for="(category, index) in categoryList" 
          :key="category.id"
          class="category-item"
          :class="{ active: currentIndex === index }"
          @click="selectCategory(index, category)"
        >
          {{ category.name }}
        </view>
      </view>
      
      <!-- 右侧二级分类列表 -->
      <view class="right-category">
        <view class="right-header">
          <text class="title">{{ selectedCategory.name || '请选择分类' }}</text>
        </view>
        
        <view class="subcategory-list">
          <view 
            v-for="subcategory in selectedCategory.subcategories || []" 
            :key="subcategory.id"
            class="subcategory-item"
            @click="goToProductList(subcategory)"
          >
            <view class="subcategory-image-container">
              <image 
                :src="subcategory.image || ''" 
                class="subcategory-image"
                @error="handleImageError($event, subcategory)"
                mode="aspectFill"
              ></image>
            </view>
            <text class="subcategory-name">{{ subcategory.name }}</text>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 底部导航栏 -->
    <view class="bottom-nav">
      <view class="nav-item" @click="goToHome">
        <image class="nav-icon" src="/static/images/tabbar/home.png"></image>
        <text class="nav-text">首页</text>
      </view>
      <view class="nav-item" @click="goToCart">
        <image class="nav-icon" src="/static/images/tabbar/gwc.png"></image>
        <text class="nav-text">购物车</text>
      </view>
      <view class="nav-item" @click="goToProfile">
        <image class="nav-icon" src="/static/images/tabbar/mine.png"></image>
        <text class="nav-text">个人中心</text>
      </view>
    </view>
  </view>
</template>

<script>
import MaterialBackButton from '@/components/MaterialBackButton.vue'
import { listCategory } from '@/api/app/category'

export default {
  components: {
    MaterialBackButton
  },
  data() {
    return {
      searchQuery: '',
      currentIndex: 0,
      categoryList: [],
      selectedCategory: {},
      loading: false
    };
  },
  
  onLoad(options) {
    // 记录页面访问
    this.recordPageVisit('category', options);
    
    // 加载分类数据
    this.loadCategories();
    
    // 如果有目标分类参数，自动选中对应分类
    if (options && options.targetCategory) {
      this.targetCategory = decodeURIComponent(options.targetCategory);
    }
    if (options && options.targetCategoryId) {
      this.targetCategoryId = decodeURIComponent(options.targetCategoryId);
    }
  },
  
  methods: {
    // 加载分类数据
    async loadCategories() {
      if (this.loading) return;
      
      this.loading = true;
      listCategory().then(response => {
        const cats = response.data || response.rows || [];
        // 统一规范字段
        const normalized = cats.map(item => ({
          id: item.categoryId || item.id,
          name: item.categoryName || item.name,
          parentId: item.parentId || item.parent_id || item.pid || null,
          subcategories: item.subcategories || item.children || []
        }));
        // 若后端未返回树结构，则基于 parentId 组装二级分类
        const hasProvidedTree = normalized.some(c => c.subcategories && c.subcategories.length > 0);
        if (hasProvidedTree) {
          this.categoryList = normalized.map(({ id, name, subcategories }) => ({ id, name, subcategories }));
        } else {
          const idToNode = {};
          normalized.forEach(c => { idToNode[c.id] = { id: c.id, name: c.name, subcategories: [] }; });
          const roots = [];
          normalized.forEach(c => {
            if (c.parentId && idToNode[c.parentId]) {
              idToNode[c.parentId].subcategories.push(idToNode[c.id]);
            } else {
              roots.push(idToNode[c.id]);
            }
          });
          this.categoryList = roots.length > 0 ? roots : Object.values(idToNode);
        }
        // 为子分类添加默认图片路径（临时展示用）
        this.categoryList.forEach(category => {
          if (category.subcategories) {
            category.subcategories.forEach(sub => {
              const safeFileName = encodeURIComponent(sub.name.replace(/\s+/g, '_'));
              sub.image = `/static/images/category/${safeFileName}.jpg`;
              if (!sub.image) sub.image = '';
            });
          }
        });
        // 默认选中 & 精确跳转
        if (this.categoryList.length > 0) {
          // 先按 id 匹配
          if (this.targetCategoryId) {
            const idxById = this.categoryList.findIndex(cat => String(cat.id || '') === String(this.targetCategoryId));
            if (idxById !== -1) {
              this.selectCategory(idxById, this.categoryList[idxById]);
            } else {
              // 再按名称匹配
              if (this.targetCategory) {
                const idxByName = this.categoryList.findIndex(cat => cat.name === this.targetCategory);
                if (idxByName !== -1) {
                  this.selectCategory(idxByName, this.categoryList[idxByName]);
                } else {
                  this.selectedCategory = this.categoryList[0];
                }
              } else {
                this.selectedCategory = this.categoryList[0];
              }
            }
          } else if (this.targetCategory) {
            const idxByName = this.categoryList.findIndex(cat => cat.name === this.targetCategory);
            if (idxByName !== -1) {
              this.selectCategory(idxByName, this.categoryList[idxByName]);
            } else {
              this.selectedCategory = this.categoryList[0];
            }
          } else {
            this.selectedCategory = this.categoryList[0];
          }
        }
        this.loading = false;
      }).catch(error => {
        console.error('加载分类失败:', error);
        this.loading = false;
        
        // 检查是否为认证错误
        if (error === '无效的会话，或者会话已过期，请重新登录。' || error.code === 401) {
          // 显示更明确的提示并引导用户登录
          uni.showModal({
            title: '需要登录',
            content: '访问分类需要先登录账户',
            confirmText: '去登录',
            cancelText: '取消',
            success: (res) => {
              if (res.confirm) {
                // 设置登录授权标志并跳转到登录页
                const { setAllowLoginAccess } = require('@/permission');
                setAllowLoginAccess(true);
                
                // 保存当前页面信息，登录成功后可以返回
                uni.setStorageSync('pendingAction', {
                  type: 'returnToCategory',
                  data: {}
                });
                
                uni.reLaunch({ url: '/pages/login' });
              }
            }
          });
        } else {
          // 其他错误情况
          uni.showToast({
            title: '加载分类失败，请重试',
            icon: 'none'
          });
        }
      });
    },
    
    selectCategory(index, category) {
      this.currentIndex = index;
      this.selectedCategory = category;
    },
    
    goToProductList(subcategory) {
      // 跳转到商品列表页面，并传递分类参数
      uni.navigateTo({
        url: `/pages/product/list?categoryId=${subcategory.id}&categoryName=${encodeURIComponent(subcategory.name)}`
      });
    },
    
    // 处理搜索
    handleSearch() {
      if (this.searchQuery.trim()) {
        // 跳转到商品列表页面，传递搜索关键词
        uni.navigateTo({
          url: `/pages/product/list?keyword=${encodeURIComponent(this.searchQuery)}&categoryName=搜索结果`
        });
      }
    },
    
    // 底部导航方法
    goToHome() {
      uni.switchTab({
        url: '/pages/index'
      });
    },
    goToCart() {
      uni.switchTab({
        url: '/pages/cart/cart'
      });
    },
    goToProfile() {
      uni.switchTab({
        url: '/pages/mine/index'
      });
    },
    
    // 处理图片加载失败
    handleImageError(e, subcategory) {
      console.log('图片加载失败:', subcategory.name);
      // 图片加载失败时回退到占位图
      if (e && e.target && e.target.src !== '/static/logo.png') {
        e.target.src = '/static/logo.png';
      }
    },
    handleBackNavigation() {
      // 增强的返回处理
      this.recordNavigationAction('back_from_category');
      
      try {
        // 获取当前页面栈，检查是否有上一页
        const pages = getCurrentPages();
        console.log('当前页面栈长度:', pages.length);
        
        if (pages.length > 1) {
          // 尝试返回上一页
          uni.navigateBack({
            delta: 1,
            animationType: 'slide-out-right',
            animationDuration: 300,
            fail: (err) => {
              console.error('返回上一页失败:', err);
              // 如果无法返回，跳转到首页
              this.switchToHome();
            }
          });
        } else {
          console.log('页面栈长度不足，直接跳转到首页');
          // 页面栈中只有当前页面，直接跳转到首页
          this.switchToHome();
        }
      } catch (error) {
        console.error('返回处理异常:', error);
        // 出现异常时也跳转到首页
        this.switchToHome();
      }
    },
    
    // 跳转到首页的方法，抽取为独立函数便于重用
    switchToHome() {
      uni.switchTab({
        url: '/pages/index',
        success: () => {
          this.recordNavigationAction('fallback_to_home');
        },
        fail: (err) => {
          console.error('跳转到首页失败:', err);
          // 最后兜底方案，使用reLaunch确保能跳转到首页
          uni.reLaunch({
            url: '/pages/index'
          });
        }
      });
    },
    
    recordPageVisit(pageType, options) {
      try {
        const visitRecord = {
          type: 'page_visit',
          page: pageType,
          options: options || {},
          timestamp: new Date().toISOString(),
          userAgent: navigator.userAgent,
          referrer: document.referrer
        };
        
        let pageVisits = uni.getStorageSync('pageVisits') || [];
        pageVisits.push(visitRecord);
        
        // 限制记录数量
        if (pageVisits.length > 100) {
          pageVisits = pageVisits.slice(-50);
        }
        
        uni.setStorageSync('pageVisits', pageVisits);
      } catch (error) {
        console.log('记录页面访问失败:', error);
      }
    },
    
    recordNavigationAction(action) {
      try {
        const navigationRecord = {
          action: action,
          page: 'category',
          timestamp: new Date().toISOString(),
          currentCategory: this.selectedCategory.name || 'none'
        };
        
        let navigationActions = uni.getStorageSync('navigationActions') || [];
        navigationActions.push(navigationRecord);
        
        if (navigationActions.length > 50) {
          navigationActions = navigationActions.slice(-30);
        }
        
        uni.setStorageSync('navigationActions', navigationActions);
      } catch (error) {
        console.log('记录导航操作失败:', error);
      }
    }
  }
};
</script>

<style lang="scss" scoped>
.category-container {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background-color: #f5f5f5;
}

.top-nav {
  display: flex;
  align-items: center;
  padding: 10px 16px;
  background-color: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  z-index: 10;
}

.search-header {
  flex: 1;
  margin-left: 12px;
}

.search-box {
  display: flex;
  align-items: center;
  background-color: #f5f5f5;
  border-radius: 20px;
  padding: 8px 16px;
}

.search-box input {
  flex: 1;
  margin-left: 8px;
  font-size: 14px;
  color: #333;
}

.main-content {
  display: flex;
  flex: 1;
  overflow: hidden;
}

.left-category {
  width: 90px;
  background-color: #f5f5f5;
  overflow-y: auto;
}

.category-item {
  position: relative;
  padding: 16px 8px;
  text-align: center;
  font-size: 14px;
  color: #666;
  transition: all 0.3s;
  background-color: #f5f5f5;
}

.category-item.active {
  color: #FF6B6B;
  background-color: #fff;
  font-weight: 500;
}

.active-indicator {
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 3px;
  height: 18px;
  background-color: #FF6B6B;
  border-radius: 0 3px 3px 0;
}

/* 分类项动画 */
.category-item {
  animation: slideInLeft 0.5s ease forwards;
  opacity: 0;
  transform: translateX(-20rpx);
}

.category-item:nth-child(1) { animation-delay: 0.1s; }
.category-item:nth-child(2) { animation-delay: 0.15s; }
.category-item:nth-child(3) { animation-delay: 0.2s; }
.category-item:nth-child(4) { animation-delay: 0.25s; }
.category-item:nth-child(5) { animation-delay: 0.3s; }

@keyframes slideInLeft {
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.right-category {
  flex: 1;
  background-color: #fff;
  overflow-y: auto;
  padding: 16px;
}

.right-header {
  margin-bottom: 16px;
}

.title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.subcategory-list {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.subcategory-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  transition: transform 0.2s;
}

.subcategory-item:active {
  transform: scale(0.95);
}

.subcategory-image-container {
  width: 80px;
  height: 80px;
  border-radius: 12px;
  overflow: hidden;
  margin-bottom: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.subcategory-image {
  width: 100%;
  height: 100%;
}

.subcategory-name {
  font-size: 12px;
  color: #666;
  text-align: center;
  line-height: 1.4;
}

/* 底部导航栏样式 */
.bottom-nav {
  display: flex;
  justify-content: space-around;
  align-items: center;
  background: #fff;
  border-top: 1px solid #eee;
  padding: 10px 0;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 999;
}

.nav-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 5px 0;
  cursor: pointer;
}

.nav-icon {
  width: 24px;
  height: 24px;
  margin-bottom: 4px;
}

.nav-text {
  font-size: 12px;
  color: #666;
  line-height: 1.2;
}

/* 为底部导航栏留出空间 */
.category-container {
  padding-bottom: 60px;
}

/* 响应式设计 */
@media screen and (max-width: 480px) {
  .top-nav {
    padding: 8px 12px;
  }
  
  .search-box {
    padding: 6px 12px;
  }
  
  .search-box input {
    font-size: 13px;
  }
  
  .category-item {
    padding: 14px 6px;
    font-size: 13px;
  }
  
  .right-category {
    padding: 12px;
  }
  
  .subcategory-image-container {
    width: 70px;
    height: 70px;
  }
  
  .subcategory-name {
    font-size: 11px;
  }
}
</style>