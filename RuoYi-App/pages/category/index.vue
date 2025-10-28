<template>
  <view class="category-container">
    <!-- 顶部导航栏 -->
    <view class="top-nav">
      <!-- Material Design 返回按钮 -->
      <MaterialBackButton 
        color="rgba(255, 107, 107, 0.3)" 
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
          <text class="search-icon">🔍</text>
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
            <image :src="subcategory.image" class="subcategory-image"></image>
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

export default {
  components: {
    MaterialBackButton
  },
  data() {
    return {
      searchQuery: '',
      currentIndex: 0,
      categoryList: [
        {
          id: 1,
          name: '女装',
          subcategories: [
            { id: 11, name: '连衣裙', image: '/static/images/category/dress.svg' },
            { id: 12, name: 'T恤', image: '/static/images/category/tshirt.svg' },
            { id: 13, name: '牛仔裤', image: '/static/images/category/jeans.svg' },
            { id: 14, name: '外套', image: '/static/images/category/coat.svg' }
          ]
        },
        {
          id: 2,
          name: '男装',
          subcategories: [
            { id: 21, name: '衬衫', image: '/static/images/category/tshirt.svg' },
            { id: 22, name: '卫衣', image: '/static/images/category/coat.svg' },
            { id: 23, name: '休闲裤', image: '/static/images/category/jeans.svg' },
            { id: 24, name: '西装', image: '/static/images/category/coat.svg' }
          ]
        },
        {
          id: 3,
          name: '童装',
          subcategories: [
            { id: 31, name: '婴儿装', image: '/static/images/category/tshirt.svg' },
            { id: 32, name: '男童', image: '/static/images/category/tshirt.svg' },
            { id: 33, name: '女童', image: '/static/images/category/dress.svg' },
            { id: 34, name: '校服', image: '/static/images/category/coat.svg' }
          ]
        },
        {
          id: 4,
          name: '鞋靴',
          subcategories: [
            { id: 41, name: '运动鞋', image: '/static/images/category/jeans.svg' },
            { id: 42, name: '高跟鞋', image: '/static/images/category/dress.svg' },
            { id: 43, name: '靴子', image: '/static/images/category/coat.svg' },
            { id: 44, name: '拖鞋', image: '/static/images/category/tshirt.svg' }
          ]
        },
        {
          id: 5,
          name: '配饰',
          subcategories: [
            { id: 51, name: '包包', image: '/static/images/category/coat.svg' },
            { id: 52, name: '手表', image: '/static/images/category/tshirt.svg' },
            { id: 53, name: '项链', image: '/static/images/category/dress.svg' },
            { id: 54, name: '帽子', image: '/static/images/category/jeans.svg' }
          ]
        }
      ],
      selectedCategory: {}
    };
  },
  
  onLoad(options) {
    // 记录页面访问
    this.recordPageVisit('category', options);
    
    // 默认选中第一个分类
    if (this.categoryList.length > 0) {
      this.selectedCategory = this.categoryList[0];
    }
    
    // 如果有目标分类参数，自动选中对应分类
    if (options && options.targetCategory) {
      const targetCategory = decodeURIComponent(options.targetCategory);
      const categoryIndex = this.categoryList.findIndex(cat => cat.name === targetCategory);
      if (categoryIndex !== -1) {
        this.selectCategory(categoryIndex, this.categoryList[categoryIndex]);
      }
    }
  },
  
  methods: {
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
    handleBackNavigation() {
      // 增强的返回处理
      this.recordNavigationAction('back_from_category');
      
      // 尝试返回上一页
      uni.navigateBack({
        delta: 1,
        animationType: 'slide-out-right',
        animationDuration: 300,
        fail: () => {
          // 如果无法返回，跳转到首页
          uni.switchTab({
            url: '/pages/index',
            success: () => {
              this.recordNavigationAction('fallback_to_home');
            }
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

<style scoped>
/* 全局容器 */
.category-container {
  min-height: 100vh;
  background: var(--brand-bg-secondary);
  padding-bottom: 120rpx;
  position: relative;
  overflow-x: hidden;
}

/* 顶部导航栏 */
.top-nav {
  display: flex;
  align-items: center;
  padding: 20rpx 30rpx;
  background: var(--brand-primary);
  color: white;
  box-shadow: var(--brand-shadow-light);
  position: sticky;
  top: 0;
  z-index: 100;
}

.back-button {
  font-size: 36rpx;
  margin-right: 20rpx;
  cursor: pointer;
  transition: transform var(--brand-transition-fast) ease;
}

.back-button:active {
  transform: scale(0.95);
}

.nav-title {
  font-size: 32rpx;
  font-weight: 600;
  flex-grow: 1;
  text-align: center;
  margin-right: 56rpx; /* 为返回按钮留出空间 */
}

/* 搜索区域 */
.search-header {
  padding: 20rpx 30rpx;
  background: var(--brand-bg-primary);
  box-shadow: var(--brand-shadow-light);
}

.search-box {
  display: flex;
  align-items: center;
  height: 70rpx;
  background: white;
  border-radius: 35rpx;
  padding: 0 30rpx;
  box-shadow: var(--brand-shadow-light);
}

.search-icon {
  font-size: 28rpx;
  color: var(--brand-text-tertiary);
  margin-right: 15rpx;
}

.search-input {
  flex-grow: 1;
  border: none;
  outline: none;
  font-size: 28rpx;
  color: var(--brand-text-primary);
  background: transparent;
}

.search-input::placeholder {
  color: var(--brand-text-tertiary);
}

/* 主内容区域 */
.main-content {
  display: flex;
  height: calc(100vh - 200rpx);
  overflow: hidden;
}

/* 左侧分类列表 */
.left-category {
  width: 25%;
  background-color: var(--brand-bg-primary);
  border-right: 1rpx solid var(--brand-border-light);
  overflow-y: auto;
  box-shadow: 2rpx 0 10rpx rgba(0, 0, 0, 0.05);
}

.category-item {
  padding: 30rpx 0;
  text-align: center;
  font-size: 28rpx;
  color: var(--brand-text-secondary);
  cursor: pointer;
  position: relative;
  transition: all var(--brand-transition-normal) cubic-bezier(0.4, 0, 0.2, 1);
  border-bottom: 1rpx solid var(--brand-border-light);
}

.category-item:last-child {
  border-bottom: none;
}

.category-item:hover {
  background-color: rgba(255, 107, 107, 0.05);
}

.category-item.active {
  color: var(--brand-primary-start);
  font-weight: 600;
  background-color: rgba(255, 107, 107, 0.08);
}

.category-item.active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 6rpx;
  height: 60%;
  background: var(--brand-primary);
  border-radius: 0 3rpx 3rpx 0;
  box-shadow: 0 0 10rpx rgba(255, 107, 107, 0.3);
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

/* 右侧分类样式 */
.right-category {
  width: 75%;
  padding: 30rpx;
  overflow-y: auto;
  background: var(--brand-bg-primary);
}

.right-header {
  margin-bottom: 30rpx;
  padding: 20rpx 0;
  border-bottom: 1rpx solid var(--brand-border-light);
}

.title {
  font-size: 32rpx;
  font-weight: 600;
  color: var(--brand-primary-start);
  position: relative;
  padding-left: 20rpx;
}

.title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 4rpx;
  height: 80%;
  background: var(--brand-primary);
  border-radius: 2rpx;
}

.subcategory-list {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  padding-top: 20rpx;
}

.subcategory-item {
  width: 30%;
  margin-bottom: 40rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20rpx 10rpx;
  border-radius: var(--brand-radius-medium);
  transition: all var(--brand-transition-normal) cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
  position: relative;
  overflow: hidden;
  box-shadow: var(--brand-shadow-light);
}

.subcategory-item:hover {
  transform: translateY(-5rpx);
  box-shadow: var(--brand-shadow-medium);
  background: linear-gradient(135deg, var(--brand-bg-primary) 0%, var(--brand-bg-secondary) 100%);
}

.subcategory-item:active {
  transform: translateY(-2rpx);
}

.subcategory-item::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(45deg, transparent 30%, rgba(255, 107, 107, 0.05) 50%, transparent 70%);
  opacity: 0;
  transition: opacity var(--brand-transition-normal) ease;
  pointer-events: none;
}

.subcategory-item:hover::before {
  opacity: 1;
}

.subcategory-image {
  width: 120rpx;
  height: 120rpx;
  border-radius: var(--brand-radius-medium);
  margin-bottom: 20rpx;
  background: linear-gradient(135deg, var(--brand-gray-1) 0%, var(--brand-gray-2) 100%);
  box-shadow: var(--brand-shadow-light);
  transition: all var(--brand-transition-normal) ease;
  object-fit: cover;
}

.subcategory-item:hover .subcategory-image {
  transform: scale(1.05);
  box-shadow: var(--brand-shadow-medium);
}

.subcategory-name {
  font-size: 26rpx;
  color: var(--brand-text-primary);
  text-align: center;
  font-weight: 500;
  transition: color var(--brand-transition-normal) ease;
  line-height: 1.4;
}

.subcategory-item:hover .subcategory-name {
  color: var(--brand-primary-start);
}

.subcategory-name {
  font-size: 26rpx;
  color: var(--brand-text-primary);
  text-align: center;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
}

/* 底部导航栏样式 */
.bottom-nav {
  display: flex;
  justify-content: space-around;
  align-items: center;
  background: var(--brand-bg-primary);
  border-top: 1rpx solid var(--brand-border-light);
  padding: 15rpx 0;
  box-shadow: 0 -2px 10rpx rgba(0, 0, 0, 0.05);
  backdrop-filter: blur(10px);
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
  padding: 10rpx 0;
  transition: all var(--brand-transition-normal) cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
  position: relative;
  border-radius: var(--brand-radius-medium);
  margin: 0 10rpx;
}

.nav-item:hover {
  background: linear-gradient(135deg, var(--brand-gray-1) 0%, var(--brand-gray-2) 100%);
  transform: translateY(-2rpx);
}

.nav-item:active {
  transform: translateY(0);
}

.nav-icon {
  width: 44rpx;
  height: 44rpx;
  margin-bottom: 8rpx;
  transition: all var(--brand-transition-normal) ease;
  filter: drop-shadow(0 2px 4rpx rgba(0, 0, 0, 0.1));
}

.nav-item:hover .nav-icon {
  transform: scale(1.1);
  filter: drop-shadow(0 4px 8rpx rgba(255, 107, 107, 0.2));
}

.nav-text {
  font-size: 24rpx;
  color: var(--brand-text-secondary);
  font-weight: 500;
  transition: all var(--brand-transition-normal) ease;
  line-height: 1.2;
}

.nav-item:hover .nav-text {
  color: var(--brand-primary-start);
  font-weight: 600;
}

/* 为底部导航栏留出空间 */
.category-container {
  padding-bottom: 120rpx;
}
/* 响应式设计 */
@media screen and (max-width: 768px) {
  .left-category {
    width: 30%;
  }
  
  .right-category {
    width: 70%;
  }
  
  .subcategory-item {
    width: 45%;
  }
}

@media screen and (max-width: 480px) {
  .top-nav {
    padding: 10rpx 15rpx;
  }
  
  .search-header {
    padding: 0 15rpx;
    margin-left: 15rpx;
  }
  
  .search-box {
    height: 60rpx;
    padding: 0 20rpx;
  }
  
  .category-item {
    padding: 25rpx 0;
    font-size: 26rpx;
  }
  
  .subcategory-item {
    width: 48%;
    margin-bottom: 30rpx;
    padding: 15rpx 8rpx;
  }
  
  .subcategory-image {
    width: 100rpx;
    height: 100rpx;
  }
  
  .nav-text {
    font-size: 22rpx;
  }
}

/* 深色模式支持 */
@media (prefers-color-scheme: dark) {
  .category-container {
    background-color: #1a1a1a;
  }
  
  .top-nav {
    background: linear-gradient(135deg, #2d3748 0%, #1a202c 100%);
    border-bottom-color: rgba(255, 255, 255, 0.1);
  }
  
  .left-category {
    background-color: #2d3748;
    border-right-color: rgba(255, 255, 255, 0.1);
  }
  
  .category-item {
    color: #e2e8f0;
    border-bottom-color: rgba(255, 255, 255, 0.1);
  }
  
  .category-item.active {
    color: #63b3ed;
    background-color: rgba(99, 179, 237, 0.1);
  }
  
  .category-item.active::before {
    background: linear-gradient(135deg, #63b3ed 0%, #4299e1 100%);
  }
  
  .right-category {
    background: linear-gradient(135deg, #2d3748 0%, #1a202c 100%);
  }
  
  .title {
    color: #63b3ed;
  }
  
  .title::before {
    background: linear-gradient(135deg, #63b3ed 0%, #4299e1 100%);
  }
  
  .subcategory-item:hover {
    background: linear-gradient(135deg, #2d3748 0%, rgba(99, 179, 237, 0.1) 100%);
  }
  
  .subcategory-name {
    color: #e2e8f0;
  }
  
  .subcategory-item:hover .subcategory-name {
    color: #63b3ed;
  }
  
  .bottom-nav {
    background: linear-gradient(135deg, #2d3748 0%, #1a202c 100%);
    border-top-color: rgba(255, 255, 255, 0.1);
  }
  
  .nav-text {
    color: #a0aec0;
  }
  
  .nav-item:hover {
    background: linear-gradient(135deg, rgba(99, 179, 237, 0.1) 0%, rgba(66, 153, 225, 0.1) 100%);
  }
  
  .nav-item:hover .nav-text {
    color: #63b3ed;
  }
}

/* 性能优化 */
.subcategory-item {
  will-change: transform;
}

.subcategory-image {
  will-change: transform, box-shadow;
}

.nav-item {
  will-change: transform, background-color;
}

/* 减少动画对性能的影响 */
@media (prefers-reduced-motion: reduce) {
  * {
    animation-duration: 0.01ms !important;
    animation-iteration-count: 1 !important;
    transition-duration: 0.01ms !important;
  }
}
</style>