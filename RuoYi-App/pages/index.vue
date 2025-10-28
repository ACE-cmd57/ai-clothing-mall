<template>
  <div class="app">
    <!-- 加载骨架屏 -->
    <div v-if="isLoading" class="loading-skeleton">
      <div class="skeleton-header"></div>
      <div class="skeleton-banner"></div>
      <div class="skeleton-categories">
        <div class="skeleton-category" v-for="n in 6" :key="n"></div>
      </div>
      <div class="skeleton-products">
        <div class="skeleton-product" v-for="n in 4" :key="n"></div>
      </div>
    </div>
    
    <!-- 主要内容 -->
    <div v-show="!isLoading">
    <!-- 顶部导航 -->
    <div class="top-bar glass">
      <div class="logo">蓝白<span>风尚</span></div>
      <div class="search-container">
        <div class="search-box">
          <i class="fas fa-search"></i>
          <input type="text" placeholder="搜索商品..." v-model="searchText" @keyup.enter="handleSearch">
        </div>
      </div>
      <div class="user-actions">
        <a href="#"><i class="far fa-heart"></i></a>
        <a href="#"><i class="fas fa-shopping-cart"></i></a>
      </div>
    </div>
    
    <!-- 轮播图 -->
    <div class="slider-container glass">
      <div class="slider" :style="{ transform: `translateX(-${currentSlide * 100}%)` }">
        <div 
          v-for="(slide, index) in slides" 
          :key="index" 
          class="slide"
        >
          <img :src="slide.image" :alt="slide.title">
          <div class="slide-content">
            <h2>{{ slide.title }}</h2>
            <p>{{ slide.description }}</p>
            <button>{{ slide.buttonText }}</button>
          </div>
        </div>
      </div>
      <div class="slider-controls">
        <div 
          v-for="(dot, index) in slides" 
          :key="index" 
          class="slider-dot"
          :class="{ active: currentSlide === index }"
          @click="showSlide(index)"
        ></div>
      </div>
    </div>
    
    <!-- 分类标题 -->
    <div class="section-title">
      分类
      <a @click="goToCategoryPage()">查看更多 <i class="fas fa-chevron-right"></i></a>
    </div>
    
    <!-- 单行横向分类区域 -->
    <div class="category-horizontal">
      <div 
        v-for="(category, index) in categories" 
        :key="index" 
        class="category-horizontal-item"
        @click="goToCategoryPage(category.name)"
      >
        <div class="category-content">
          <div class="category-name">{{ category.name }}</div>
        </div>
      </div>
    </div>
    
    <!-- 热门商品 -->
    <div class="section-title">
      热门商品
      <a href="#">查看更多 <i class="fas fa-chevron-right"></i></a>
    </div>
    
    <div class="product-grid">
      <div 
        v-for="(product, index) in featuredProducts" 
        :key="index" 
        class="product-card"
      >
        <div class="product-image">
          <img :src="product.image" :alt="product.title">
          <div class="product-badge">{{ product.badge }}</div>
        </div>
        <div class="product-info">
          <h3 class="product-title">{{ product.title }}</h3>
          <div class="product-price">
            <span class="current-price">{{ product.currentPrice }}</span>
            <span class="original-price">{{ product.originalPrice }}</span>
          </div>
          <div class="product-actions">
            <button class="add-to-cart" @click="addToCart(product)">加入购物车</button>
            <!-- <button 
              class="wishlist" 
              :class="{ active: product.isWishlisted }"
              @click="toggleWishlist(product, 'featuredProducts', index)"
            >
              {{ product.isWishlisted ? '♥' : '♡' }}
            </button> -->
          </div>
        </div>
      </div>
    </div>
    
    <!-- 新品上市 -->
    <div class="section-title">
      新品上市
      <a href="#">查看更多 <i class="fas fa-chevron-right"></i></a>
    </div>
    
    <div class="product-grid">
      <div 
        v-for="(product, index) in newProducts" 
        :key="index" 
        class="product-card"
      >
        <div class="product-image">
          <img :src="product.image" :alt="product.title">
          <div class="product-badge">{{ product.badge }}</div>
        </div>
        <div class="product-info">
          <h3 class="product-title">{{ product.title }}</h3>
          <div class="product-price">
            <span class="current-price">{{ product.currentPrice }}</span>
            <span class="original-price">{{ product.originalPrice }}</span>
          </div>
          <div class="product-actions">
            <button class="add-to-cart" @click="addToCart(product)">加入购物车</button>
            <!-- <button 
              class="wishlist" 
              :class="{ active: product.isWishlisted }"
              @click="toggleWishlist(product, 'newProducts', index)"
            >
              {{ product.isWishlisted ? '♥' : '♡' }}
            </button> -->
          </div>
        </div>
      </div>
    </div>
    
    </div> <!-- 主要内容结束 -->
  </div>
</template>

<script>
import { getToken } from '@/utils/auth'

export default {
  name: 'FashionMall',
  data() {
    return {
      searchText: '',
      currentSlide: 0,
      activeCategory: 0,
      isLoading: true,
      categories: [
        { 
          name: '男装', 
          subtitle: '商务休闲 潮流时尚',
          icon: 'fas fa-tshirt',
          bgImage: 'https://images.unsplash.com/photo-1617137968427-85924c800a22?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80',
          color: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
        },
        { 
          name: '女装', 
          subtitle: '优雅气质 魅力绽放',
          icon: 'fas fa-female',
          bgImage: 'https://images.unsplash.com/photo-1581044777550-4cfa60707c03?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80',
          color: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)'
        },
        { 
          name: '裤装', 
          subtitle: '舒适百搭 修身显瘦',
          icon: 'fas fa-socks',
          bgImage: 'https://images.unsplash.com/photo-1541099649105-0249ba5b3675?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80',
          color: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)'
        },
        { 
          name: '裙装', 
          subtitle: '浪漫飘逸 女神范',
          icon: 'fas fa-skirt',
          bgImage: 'https://images.unsplash.com/photo-1539008835657-9e8e9680c956?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80',
          color: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)'
        },
        { 
          name: '鞋靴', 
          subtitle: '舒适行走 时尚步伐',
          icon: 'fas fa-shoe-prints',
          bgImage: 'https://images.unsplash.com/photo-1549298916-b41d501d3772?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80',
          color: 'linear-gradient(135deg, #a8edea 0%, #fed6e3 100%)'
        },
        { 
          name: '配饰', 
          subtitle: '精致点缀 完美搭配',
          icon: 'fas fa-gem',
          bgImage: 'https://images.unsplash.com/photo-1584917865442-de89df76afd3?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80',
          color: 'linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%)'
        }
      ],
      slides: [
        {
          image: 'https://images.unsplash.com/photo-1441984904996-e0b6ba687e04?ixlib=rb-1.2.1&auto=format&fit=crop&w=800&q=80',
          title: '夏季新品上市',
          description: '精选优质面料，舒适透气',
          buttonText: '立即购买'
        },
        {
          image: 'https://images.unsplash.com/photo-1523381210434-271e8be1f52b?ixlib=rb-1.2.1&auto=format&fit=crop&w=800&q=80',
          title: '限时特惠',
          description: '全场低至5折，多买多优惠',
          buttonText: '查看详情'
        },
        {
          image: 'https://images.unsplash.com/photo-1485231183945-fffde7cb39d1?ixlib=rb-1.2.1&auto=format&fit=crop&w=800&q=80',
          title: '设计师合作款',
          description: '独家设计，展现个性魅力',
          buttonText: '探索更多'
        }
      ],
      featuredProducts: [
        {
          image: 'https://images.unsplash.com/photo-1525507119028-ed4c629a60a3?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80',
          title: '优雅气质连衣裙 夏季新款',
          currentPrice: '¥299',
          originalPrice: '¥399',
          badge: '热销',
          isWishlisted: false
        },
        {
          image: 'https://images.unsplash.com/photo-1586790170083-2f9ceadc732d?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80',
          title: '男士休闲衬衫 商务百搭',
          currentPrice: '¥189',
          originalPrice: '¥249',
          badge: '新品',
          isWishlisted: false
        },
        {
          image: 'https://images.unsplash.com/photo-1549298916-b41d501d3772?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80',
          title: '时尚运动鞋 轻便舒适',
          currentPrice: '¥359',
          originalPrice: '¥499',
          badge: '特惠',
          isWishlisted: false
        },
        {
          image: 'https://images.unsplash.com/photo-1584917865442-de89df76afd3?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80',
          title: '时尚手提包 大容量设计',
          currentPrice: '¥199',
          originalPrice: '¥269',
          badge: '热销',
          isWishlisted: false
        }
      ],
      newProducts: [
        {
          image: 'https://images.unsplash.com/photo-1505022610485-0249ba5b3675?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80',
          title: '修身牛仔裤 百搭款式',
          currentPrice: '¥159',
          originalPrice: '¥199',
          badge: '新品',
          isWishlisted: false
        },
        {
          image: 'https://images.unsplash.com/photo-1588099768531-a72d4a198538?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80',
          title: '休闲连帽卫衣 秋季新款',
          currentPrice: '¥129',
          originalPrice: '¥169',
          badge: '特惠',
          isWishlisted: false
        },
        {
          image: 'https://images.unsplash.com/photo-1523275335684-37898b6baf30?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80',
          title: '时尚腕表 商务休闲',
          currentPrice: '¥459',
          originalPrice: '¥599',
          badge: '新品',
          isWishlisted: false
        },
        {
          image: 'https://images.unsplash.com/photo-1544441893-675973e31985?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80',
          title: '时尚太阳镜 防紫外线',
          currentPrice: '¥129',
          originalPrice: '¥199',
          badge: '热销',
          isWishlisted: false
        }
      ]
    }
  },
  mounted() {
    // 页面加载完成处理
    this.initializePage();
    
    // 自动轮播
    this.autoSlide = setInterval(() => {
      this.showSlide((this.currentSlide + 1) % this.slides.length);
    }, 5000);
  },
  beforeDestroy() {
    // 清除定时器
    if (this.autoSlide) {
      clearInterval(this.autoSlide);
    }
  },
  methods: {
    handleSearch() {
      if (this.searchText.trim() !== '') {
        alert(`搜索: ${this.searchText}`);
      }
    },
    showSlide(n) {
      this.currentSlide = n;
    },
    setActiveCategory(index) {
      this.activeCategory = index;
    },
    goToCategoryPage(categoryName) {
      // 添加点击反馈动画
      uni.vibrateShort();
      
      // 显示加载状态
      uni.showLoading({
        title: '加载中...',
        mask: true
      });
      
      // 记录用户行为
      this.recordUserAction('category_click', categoryName);
      
      // 延迟跳转以显示加载状态
      setTimeout(() => {
        uni.hideLoading();
        
        // 跳转到商品分类页面，如果指定了分类名称则传递参数
        if (categoryName) {
          uni.navigateTo({
            url: `/pages/category/index?targetCategory=${encodeURIComponent(categoryName)}`,
            animationType: 'slide-in-right',
            animationDuration: 300
          });
        } else {
          uni.navigateTo({
            url: '/pages/category/index',
            animationType: 'slide-in-right',
            animationDuration: 300
          });
        }
      }, 300);
    },
    addToCart(product) {
      // 添加点击反馈
      uni.vibrateShort();
      
      // 记录用户行为
      this.recordUserAction('add_to_cart', {
        product: product.title,
        price: product.currentPrice
      });
      
      // 检查用户是否已登录
      if (!getToken()) {
        // 未登录，保存当前操作并引导到登录页面
        uni.setStorageSync('pendingAction', {
          type: 'addToCart',
          product: product,
          timestamp: new Date().toISOString()
        });
        
        // 显示提示信息
        uni.showToast({
          title: '请先登录',
          icon: 'none',
          duration: 2000
        });
        
        setTimeout(() => {
          uni.navigateTo({
            url: '/pages/login',
            animationType: 'slide-in-bottom',
            animationDuration: 300
          });
        }, 500);
        
        return;
      }
      
      // 已登录，执行添加到购物车操作
      uni.showToast({
        title: '已加入购物车',
        icon: 'success',
        duration: 1500
      });
      
      // 这里可以调用实际的购物车API
      console.log('添加到购物车:', product);
    },
    toggleWishlist(product, productType, index) {
      const newProduct = {...product, isWishlisted: !product.isWishlisted};
      
      if (productType === 'featuredProducts') {
        this.featuredProducts.splice(index, 1, newProduct);
      } else if (productType === 'newProducts') {
        this.newProducts.splice(index, 1, newProduct);
      }
    },
    
    // 页面初始化
    async initializePage() {
      try {
        // 模拟数据加载
        await this.loadPageData();
        
        // 添加页面加载动画
        this.animatePageElements();
        
        // 设置加载完成状态
        this.isLoading = false;
        
      } catch (error) {
        console.error('页面初始化失败:', error);
        this.isLoading = false;
        
        // 显示错误提示
        uni.showToast({
          title: '加载失败，请重试',
          icon: 'none',
          duration: 2000
        });
      }
    },
    
    // 模拟数据加载
    async loadPageData() {
      // 模拟API调用延迟
      return new Promise(resolve => {
        setTimeout(() => {
          // 这里可以加载实际的数据
          resolve();
        }, 800);
      });
    },
    
    // 页面元素动画
    animatePageElements() {
      // 添加渐入动画
      const elements = document.querySelectorAll('.category-card, .product-card');
      elements.forEach((element, index) => {
        element.style.opacity = '0';
        element.style.transform = 'translateY(20px)';
        
        setTimeout(() => {
          element.style.transition = 'all 0.6s ease';
          element.style.opacity = '1';
          element.style.transform = 'translateY(0)';
        }, index * 100);
      });
    },
    
    // 记录用户行为
    recordUserAction(action, data) {
      try {
        const actionLog = {
          action: action,
          data: data,
          timestamp: new Date().toISOString(),
          userAgent: navigator.userAgent,
          url: window.location.href
        };
        
        // 存储到本地，后续可以发送到服务器
        let userActions = uni.getStorageSync('userActions') || [];
        userActions.push(actionLog);
        
        // 限制存储数量，避免过大
        if (userActions.length > 100) {
          userActions = userActions.slice(-50);
        }
        
        uni.setStorageSync('userActions', userActions);
      } catch (error) {
        console.log('记录用户行为失败:', error);
      }
    }
  }
}
</script>

<style scoped>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  font-family: 'Helvetica Neue', Arial, sans-serif;
  -webkit-tap-highlight-color: transparent;
}

:root {
  --brand-bg-primary: #ffffff;
  --brand-bg-secondary: #f5f5f5;
  --brand-shadow-light: 0 2rpx 10rpx rgba(0,0,0,0.1);
  --primary-blue: #2a6bc9;
  --dark-blue: #1a4a8c;
  --light-blue: #e6f0ff;
  --accent-blue: #3d8af7;
  --white: #ffffff;
  --bg-light: #f8fafc;
  --text-dark: #333333;
  --text-light: #666666;
  --price-red: #e44d3a;
  --glass-bg: rgba(255, 255, 255, 0.85);
  --glass-border: rgba(255, 255, 255, 0.95);
  --glass-shadow: 0 8px 32px rgba(0, 0, 0, 0.08);
}

body {
  background: var(--brand-bg-secondary);
  color: var(--text-dark);
  line-height: 1.6;
  min-height: 100vh;
  overflow-x: hidden;
  -webkit-font-smoothing: antialiased;
}

.app {
  padding-bottom: 20px;
}

/* 毛玻璃效果通用样式 */
.glass {
  background: var(--glass-bg);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border: 1px solid var(--glass-border);
  box-shadow: var(--glass-shadow);
}

/* 顶部导航 */
.top-bar {
  padding: 12px 15px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  position: sticky;
  top: 0;
  z-index: 1000;
}

.top-bar.glass {
  background: var(--glass-bg);
  backdrop-filter: blur(15px);
  -webkit-backdrop-filter: blur(15px);
}

.logo {
  font-size: 20px;
  font-weight: bold;
  color: var(--primary-blue);
  flex-shrink: 0;
}

.logo span {
  color: var(--text-dark);
}

.search-container {
  flex: 1;
  margin: 0 10px;
}

.search-box {
  display: flex;
  background: var(--brand-bg-primary);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border: 1px solid var(--brand-border-light);
  border-radius: 25px;
  padding: 8px 15px;
  align-items: center;
  box-shadow: var(--brand-shadow-light);
  transition: all var(--brand-transition-normal) ease;
}

.search-box i {
  color: var(--brand-primary-start);
  margin-right: 8px;
  opacity: 0.8;
  font-size: 14px;
}

.search-box input {
    flex: 1;
    border: none;
    background: transparent;
    outline: none;
    font-size: 14px;
    color: var(--text-dark);
  }

.search-box input::placeholder {
  color: var(--text-light);
  font-size: 14px;
}

.user-actions {
  display: flex;
  gap: 15px;
  flex-shrink: 0;
}

.user-actions a {
  color: var(--text-dark);
  text-decoration: none;
  font-size: 16px;
}

/* 轮播图 */
.slider-container {
  position: relative;
  margin: 0 15px 15px;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
}

.slider {
  display: flex;
  transition: transform 0.5s ease;
}

.slide {
  min-width: 100%;
  position: relative;
}

.slide img {
  width: 100%;
  display: block;
  height: 180px;
  object-fit: cover;
}

.slide-content {
  position: absolute;
  bottom: 15px;
  left: 15px;
  right: 15px;
  color: var(--white);
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.7);
  background: rgba(0, 0, 0, 0.4);
  backdrop-filter: blur(5px);
  -webkit-backdrop-filter: blur(5px);
  padding: 10px 15px;
  border-radius: 10px;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.slide-content h2 {
  font-size: 18px;
  margin-bottom: 5px;
}

.slide-content p {
  font-size: 12px;
  margin-bottom: 10px;
  opacity: 0.9;
}

.slide-content button {
  background: var(--brand-primary);
  color: white;
  border: none;
  padding: 8px 15px;
  border-radius: 18px;
  font-size: 12px;
  cursor: pointer;
  transition: all var(--brand-transition-normal) ease;
  font-weight: 600;
  box-shadow: var(--brand-shadow-light);
}

.slide-content button:hover {
  background: var(--light-blue);
}

.slider-controls {
  position: absolute;
  bottom: 10px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 6px;
}

.slider-dot {
  width: 6px;
  height: 6px;
  background: rgba(255, 255, 255, 0.5);
  border-radius: 50%;
  cursor: pointer;
  transition: all 0.3s ease;
}

.slider-dot.active {
  background: var(--white);
  transform: scale(1.2);
}

/* 分类标题 */
.section-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 1.2rem;
  font-weight: 600;
  color: #333;
  margin-bottom: 15px;
  padding: 0 15px;
}

.section-title a {
  font-size: 0.9rem;
  color: #666;
  text-decoration: none;
}

.section-title a:hover {
  color: #ff6b35;
}

/* 横向分类 */
.category-horizontal {
  display: flex;
  overflow-x: auto;
  padding: 0 20px 20px;
  gap: 20px;
  scrollbar-width: none; /* Firefox */
}

.category-horizontal::-webkit-scrollbar {
  display: none; /* Chrome Safari */
}

.category-horizontal-item {
  flex: 0 0 auto;
  background: linear-gradient(135deg, var(--brand-bg-primary) 0%, var(--brand-bg-secondary) 100%);
  border-radius: var(--brand-radius-large);
  padding: 12px 24px;
  cursor: pointer;
  box-shadow: var(--brand-shadow-light);
  transition: all var(--brand-transition-normal) ease;
  white-space: nowrap;
  min-width: 140px;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.category-horizontal-item:hover {
  transform: translateY(-3px);
  box-shadow: var(--brand-shadow-medium);
  background: linear-gradient(135deg, var(--brand-primary-start) 0%, var(--brand-primary-end) 100%);
}

.category-horizontal-item:hover .category-name {
  color: white;
}

.category-horizontal-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.category-content {
  display: flex;
  align-items: center;
  justify-content: center;
}

.category-name {
  font-size: 1.1rem;
  font-weight: 600;
  color: var(--brand-text-primary);
  text-align: center;
  transition: all var(--brand-transition-normal) ease;
}

/* 现代分类卡片样式 */
.category-modern {
  padding: 20px 15px;
  background: var(--brand-bg-secondary);
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
  max-width: 1200px;
  margin: 0 auto;
}

.category-card {
  position: relative;
  border-radius: var(--brand-radius-large);
  overflow: hidden;
  cursor: pointer;
  transition: all var(--brand-transition-normal) ease;
  box-shadow: var(--brand-shadow-light);
  background: var(--brand-bg-primary);
  height: 140px;
}

.category-card:hover {
  transform: translateY(-5px);
  box-shadow: var(--brand-shadow-heavy);
}

.category-card.active {
  transform: translateY(-3px);
  box-shadow: var(--brand-shadow-heavy);
}

.category-card-inner {
  display: flex;
  align-items: center;
  padding: 20px;
  height: 100%;
  position: relative;
  background: linear-gradient(135deg, rgba(255,255,255,0.9) 0%, rgba(255,255,255,0.7) 100%);
}

.category-icon-wrapper {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 15px;
  background: var(--brand-primary);
  box-shadow: var(--brand-shadow-light);
  transition: all var(--brand-transition-normal) ease;
}

.category-card:hover .category-icon-wrapper {
  transform: scale(1.1);
  box-shadow: var(--brand-shadow-medium);
}

.category-icon {
  font-size: 24px;
  color: white;
  transition: transform var(--brand-transition-normal) ease;
}

.category-card:hover .category-icon {
  transform: rotate(10deg) scale(1.2);
}

.category-info {
  flex: 1;
}

.category-title {
  font-size: 18px;
  font-weight: 700;
  color: var(--text-dark);
  margin-bottom: 5px;
  transition: color var(--brand-transition-normal) ease;
}

.category-subtitle {
  font-size: 12px;
  color: var(--text-light);
  font-weight: 500;
  opacity: 0.8;
}

.category-overlay {
  position: absolute;
  top: 0;
  right: 0;
  width: 80px;
  height: 100%;
  background: linear-gradient(90deg, transparent 0%, rgba(255,255,255,0.3) 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: all var(--brand-transition-normal) ease;
}

.category-card:hover .category-overlay {
  opacity: 1;
  transform: translateX(-10px);
}

.explore-text {
  font-size: 11px;
  color: var(--brand-primary);
  font-weight: 600;
  margin-right: 5px;
}

.category-overlay .fa-arrow-right {
  color: var(--brand-primary);
  font-size: 14px;
  transition: transform var(--brand-transition-normal) ease;
}

.category-card:hover .category-overlay .fa-arrow-right {
  transform: translateX(5px);
}

/* 响应式设计 */
@media (min-width: 768px) {
  .category-grid {
    grid-template-columns: repeat(3, 1fr);
    gap: 20px;
  }
  
  .category-card {
    height: 160px;
  }
  
  .category-title {
    font-size: 20px;
  }
  
  .category-subtitle {
    font-size: 13px;
  }
}

@media (min-width: 1024px) {
  .category-grid {
    grid-template-columns: repeat(3, 1fr);
  }
  
  .category-modern {
    padding: 30px 20px;
  }
}

@media (max-width: 375px) {
  .category-grid {
    gap: 12px;
  }
  
  .category-card {
    height: 120px;
  }
  
  .category-card-inner {
    padding: 15px;
  }
  
  .category-icon-wrapper {
    width: 50px;
    height: 50px;
    margin-right: 12px;
  }
  
  .category-icon {
    font-size: 20px;
  }
  
  .category-title {
    font-size: 16px;
  }
  
  .category-subtitle {
    font-size: 11px;
  }
}

/* 骨架屏样式 */
.loading-skeleton {
  padding: 0 15px;
  background: var(--brand-bg-secondary);
}

.skeleton-header {
  height: 60px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  margin-bottom: 20px;
  border-radius: var(--brand-radius-medium);
}

.skeleton-banner {
  height: 200px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  margin-bottom: 30px;
  border-radius: var(--brand-radius-large);
}

.skeleton-categories {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
  margin-bottom: 30px;
}

.skeleton-category {
  height: 140px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  border-radius: var(--brand-radius-large);
}

.skeleton-products {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  margin-bottom: 20px;
}

.skeleton-product {
  height: 280px;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  border-radius: var(--brand-radius-medium);
}

@keyframes skeleton-loading {
  0% {
    background-position: 200% 0;
  }
  100% {
    background-position: -200% 0;
  }
}

/* 商品区域 */
.product-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  padding: 0 15px;
  margin-bottom: 20px;
}

.product-card {
  background: var(--glass-bg);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border: 1px solid var(--glass-border);
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.05);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.product-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
}

.product-image {
  position: relative;
  height: 150px;
  overflow: hidden;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s;
}

.product-card:hover .product-image img {
  transform: scale(1.05);
}

.product-badge {
  position: absolute;
  top: 8px;
  right: 8px;
  background: var(--price-red);
  color: var(--white);
  padding: 3px 8px;
  border-radius: 3px;
  font-size: 9px;
  font-weight: 600;
  backdrop-filter: blur(5px);
  -webkit-backdrop-filter: blur(5px);
}

.product-info {
  padding: 12px;
}

.product-title {
  font-size: 13px;
  margin-bottom: 6px;
  color: var(--text-dark);
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  height: 36px;
  line-height: 1.4;
}

.product-price {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}

.current-price {
  font-size: 14px;
  font-weight: bold;
  color: var(--price-red);
  margin-right: 6px;
}

.original-price {
  font-size: 11px;
  color: var(--text-light);
  text-decoration: line-through;
}

.product-actions {
  display: flex;
  justify-content: space-between;
}

.add-to-cart {
  background: var(--brand-primary);
  color: white;
  border: none;
  padding: 6px 12px;
  border-radius: var(--brand-radius-small);
  cursor: pointer;
  font-size: 11px;
  flex: 1;
  margin-right: 6px;
  transition: all var(--brand-transition-normal) ease;
  font-weight: 600;
  box-shadow: var(--brand-shadow-light);
}

.add-to-cart:hover {
  background: var(--dark-blue);
}

.wishlist {
  background: var(--glass-bg);
  backdrop-filter: blur(5px);
  -webkit-backdrop-filter: blur(5px);
  border: 1px solid var(--glass-border);
  color: var(--text-light);
  padding: 6px 10px;
  border-radius: 5px;
  cursor: pointer;
  font-size: 11px;
  transition: all 0.3s ease;
}

.wishlist:hover, .wishlist.active {
  border-color: var(--price-red);
  color: var(--price-red);
}

/* 响应式调整 */
@media (max-width: 768px) {
  .category-horizontal {
    gap: 15px;
    padding: 0 15px 15px;
  }
  
  .category-horizontal-item {
    min-width: 120px;
    height: 70px;
    padding: 10px 20px;
  }
  
  .category-name {
    font-size: 1rem;
  }
}

@media (max-width: 480px) {
  .category-horizontal {
    gap: 12px;
    padding: 0 12px 15px;
  }
  
  .category-horizontal-item {
    min-width: 100px;
    height: 60px;
    padding: 8px 16px;
  }
  
  .category-name {
    font-size: 0.9rem;
  }
  
  /* 确保在480px以下屏幕商品网格保持两列布局 */
  .product-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 10px;
    padding: 0 10px;
  }
  
  .product-image {
    height: 130px;
  }
  
  .product-title {
    font-size: 12px;
    height: 32px;
  }
  
  .current-price {
    font-size: 13px;
  }
}

@media (max-width: 360px) {
  .category-horizontal {
    gap: 10px;
    padding: 0 10px 12px;
  }
  
  .category-horizontal-item {
    min-width: 90px;
    height: 55px;
    padding: 6px 12px;
  }
  
  .category-name {
    font-size: 0.85rem;
  }
  
  /* 确保在480px以下屏幕商品网格保持两列布局 */
  .product-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 10px;
    padding: 0 10px;
  }
  
  .product-image {
    height: 130px;
  }
  
  .product-title {
    font-size: 12px;
    height: 32px;
  }
  
  .current-price {
    font-size: 13px;
  }
}

@media (max-width: 360px) {
  .section-title {
    font-size: 16px;
  }
  
  .top-bar {
    padding: 10px 12px;
  }
  
  .logo {
    font-size: 18px;
  }
  
  .search-box input {
    font-size: 12px;
  }
  
  /* 确保在360px以下屏幕商品网格保持两列布局 */
  .product-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 8px;
  }
  
  .product-image {
    height: 120px;
  }
  
  .product-title {
    font-size: 11px;
    height: 30px;
  }
  
  .current-price {
    font-size: 12px;
  }
}
</style>
