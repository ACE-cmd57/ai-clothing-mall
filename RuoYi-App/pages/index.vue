<template>
  <div class="app">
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
      <a href="#">查看更多 <i class="fas fa-chevron-right"></i></a>
    </div>
    
    <!-- 分类按钮区域 - 4x1水平布局 -->
    <div class="category-horizontal glass">
      <div 
        v-for="(category, index) in categories" 
        :key="index" 
        class="category-horizontal-item"
        :class="{ active: activeCategory === index }"
        @click="setActiveCategory(index)"
      >
        <img :src="category.bgImage" :alt="category.name">
        <div class="category-content">
          <i :class="category.icon" class="category-icon"></i>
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
  </div>
</template>

<script>
export default {
  name: 'FashionMall',
  data() {
    return {
      searchText: '',
      currentSlide: 0,
      activeCategory: 0,
      categories: [
        { 
          name: '男装', 
          icon: 'fas fa-tshirt',
          bgImage: 'https://images.unsplash.com/photo-1617137968427-85924c800a22?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80'
        },
        { 
          name: '女装', 
          icon: 'fas fa-female',
          bgImage: 'https://images.unsplash.com/photo-1581044777550-4cfa60707c03?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80'
        },
        { 
          name: '裤子', 
          icon: 'fas fa-socks',
          bgImage: 'https://images.unsplash.com/photo-1541099649105-0249ba5b3675?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80'
        },
        { 
          name: '裙子', 
          icon: 'fas fa-skirt',
          bgImage: 'https://images.unsplash.com/photo-1539008835657-9e8e9680c956?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=80'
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
    addToCart(product) {
      alert(`已将 ${product.title} 加入购物车`);
    },
    toggleWishlist(product, productType, index) {
      const newProduct = {...product, isWishlisted: !product.isWishlisted};
      
      if (productType === 'featuredProducts') {
        this.featuredProducts.splice(index, 1, newProduct);
      } else if (productType === 'newProducts') {
        this.newProducts.splice(index, 1, newProduct);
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
  background: var(--bg-light);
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
  background: rgba(255, 255, 255, 0.7);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.8);
  border-radius: 25px;
  padding: 8px 15px;
  align-items: center;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
}

.search-box i {
  color: var(--primary-blue);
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
  background: var(--white);
  color: var(--primary-blue);
  border: none;
  padding: 8px 15px;
  border-radius: 18px;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-weight: 600;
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
  padding: 15px 15px 10px;
  font-size: 18px;
  font-weight: bold;
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: var(--text-dark);
}

.section-title a {
  font-size: 13px;
  color: var(--primary-blue);
  text-decoration: none;
  font-weight: 500;
}

/* 分类按钮区域 - 4x1水平布局 */
.category-horizontal {
  display: flex;
  gap: 15px;
  padding: 15px;
  margin: 0 15px;
  border-radius: 12px;
  overflow-x: auto;
  -ms-overflow-style: none;
  scrollbar-width: none;
  background: var(--white);
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.05);
}

.category-horizontal::-webkit-scrollbar {
  display: none;
}

.category-horizontal-item {
  flex: 1;
  min-width: 140px; /* 减少宽度 */
  height: 110px; /* 增加高度使更方正 */
  display: flex;
  flex-direction: column;
  border-radius: 12px;
  overflow: hidden;
  position: relative;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.1);
}

.category-horizontal-item img {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.category-horizontal-item:hover img {
  transform: scale(1.05);
}

.category-content {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  padding: 10px;
  text-align: center;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(5px);
  -webkit-backdrop-filter: blur(5px);
  z-index: 2;
}

.category-icon {
  font-size: 22px; /* 增大图标 */
  margin-bottom: 5px;
  color: var(--primary-blue);
}

.category-name {
  font-size: 16px; /* 增大文字 */
  font-weight: bold;
  color: var(--text-dark);
  text-shadow: 0 1px 2px rgba(255, 255, 255, 0.8);
  letter-spacing: 0.5px; /* 增加字间距 */
}

.category-horizontal-item.active {
  transform: translateY(-3px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.15);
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
  background: var(--primary-blue);
  color: var(--white);
  border: none;
  padding: 6px 12px;
  border-radius: 5px;
  cursor: pointer;
  font-size: 11px;
  flex: 1;
  margin-right: 6px;
  transition: all 0.3s ease;
  font-weight: 600;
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
    gap: 10px;
    padding: 12px;
  }
  
  .category-horizontal-item {
    min-width: 120px;
    height: 100px;
  }
  
  .category-icon {
    font-size: 20px;
  }
  
  .category-name {
    font-size: 14px;
  }
}

@media (max-width: 480px) {
  .category-horizontal-item {
    min-width: 100px;
    height: 90px;
  }
  
  .category-icon {
    font-size: 18px;
  }
  
  .category-name {
    font-size: 12px;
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
