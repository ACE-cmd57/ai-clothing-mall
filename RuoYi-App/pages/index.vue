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
      <div class="logo">AI<span>时尚服装</span></div>
      <div class="search-container">
        <div class="search-box">
          <input type="text" placeholder="搜索商品..." v-model="searchText" @keyup.enter="handleSearch">
			<image 
				src="/static/images/tabbar/AI查询.png" 
				style="height:40rpx; width: 40rpx; padding: 4rpx; cursor: pointer;" 
				@click="goToAIMessage"
			></image>
			<button @click="handleSearch" style="background-color: orangered; height:50rpx; width: 80rpx; color: white; font-size:20rpx;">搜索</button>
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
<!--          <div class="slide-content">
            <h2>{{ slide.title }}</h2>
            <p>{{ slide.description }}</p>
            <button>{{ slide.buttonText }}</button>
          </div> -->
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
        @click="goToCategoryPage(category)"
      >
        <div class="category-content">
          <div class="category-name">{{ category.name }}</div>
        </div>
      </div>
    </div>
    
    <!-- 热门商品（分页刷新） -->
    <div class="section-title">
      热门商品
      <a class="change-batch" @click.stop="changeHotBatch" :class="{ 'refreshing': isRefreshingHot }">
        <i class="fas fa-sync-alt" :class="{ 'rotating': isRefreshingHot }"></i> 换一批
      </a>
    </div>
    <div class="product-grid">
      <div 
        v-for="(product, index) in newProducts" 
        :key="index" 
        class="product-card"
        @click="goToProductDetail(product.id)"
      >
        <div class="product-image">
          <img :src="product.image" :alt="product.title" @error="onImgError($event)">
          <div class="product-badge">{{ product.badge }}</div>
        </div>
		
        <div class="product-info">
          <h4 class="product-title">{{ product.title }}</h4>
          <div class="product-price">
            <span class="current-price"><span style="font-size: 20rpx;">到手价￥</span>{{ product.salePrice }}</span>
            <span class="original-price" v-if="product.oldPrice">{{ product.oldPrice }}</span>
          </div>
        </div>
      </div>
    </div>
    
    </div> <!-- 主要内容结束 -->
    
    <!-- AI换衣浮动图标 -->
    <view 
      class="ai-tryon-float" 
      v-if="showAITryOnIcon"
      :style="{ right: aiIconPosition.right + 'rpx', bottom: aiIconPosition.bottom + 'rpx' }"
      @touchstart="onAiIconTouchStart"
      @touchmove="onAiIconTouchMove"
      @touchend="onAiIconTouchEnd"
    >
      <view class="ai-float-close" @click.stop="closeAITryOnIcon">×</view>
      <view class="ai-float-content" @click="goToAITryOn">
        <view class="ai-float-icon-wrapper">
          <image src="/static/AI.png" class="ai-float-icon" mode="aspectFit"></image>
        </view>
        <view class="ai-float-text">AI换衣</view>
      </view>
    </view>
  </div>
</template>

<script>
import { getToken } from '@/utils/auth'
import { listProduct } from '@/api/app/product'
import { listCategory } from '@/api/app/category'

export default {
  name: 'FashionMall',
  data() {
    return {
      searchText: '',
      currentSlide: 0,
      activeCategory: 0,
      isLoading: true,
      categories: [],
      slides: [
	    { 
		  image: 'https://f.bmcx.com/file/wannianrili/jieri/shuangshiyi.png',
	    },
        {
          image: 'https://images.unsplash.com/photo-1441984904996-e0b6ba687e04?ixlib=rb-1.2.1&auto=format&fit=crop&w=800&q=80',
        },
        {
          image: 'https://images.unsplash.com/photo-1523381210434-271e8be1f52b?ixlib=rb-1.2.1&auto=format&fit=crop&w=800&q=80',
        },
        
      ],
      featuredProducts: [], // 改为空数组，通过接口动态获取
      newProducts: [],
      hotPage: 1,
      hotPageSize: 10,
      allHotProducts: [], // 保存所有已获取的热门商品数据
      hotProductTotal: 0, // 热门商品总数
      hotProductIndex: 0, // 当前循环获取的起始索引
      isRefreshingHot: false, // 是否正在刷新热门商品
      showAITryOnIcon: true, // 是否显示AI换衣图标
      aiIconPosition: {
        right: 20, // 距离右边的距离（rpx）
        bottom: 200 // 距离底部的距离（rpx）
      },
      aiIconDrag: {
        isDragging: false, // 是否正在拖动
        startX: 0, // 触摸开始的X坐标
        startY: 0, // 触摸开始的Y坐标
        startRight: 0, // 拖动开始时的right值
        startBottom: 0 // 拖动开始时的bottom值
      }
    }
  },
  mounted() {
    // 检查是否已关闭AI换衣图标
    const closed = uni.getStorageSync('aiTryOnIconClosed')
    if (closed) {
      this.showAITryOnIcon = false
    }
    
    // 恢复图标位置
    const savedPosition = uni.getStorageSync('aiTryOnIconPosition')
    if (savedPosition) {
      this.aiIconPosition = savedPosition
    }
    
    this.initializePage();
    this.loadHotProducts();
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
        // 跳转到商品列表页面，并传递搜索关键词
        uni.navigateTo({
          url: `/pages/product/list?keyword=${encodeURIComponent(this.searchText.trim())}`,
          animationType: 'slide-in-right',
          animationDuration: 300
        });
      } else {
        uni.showToast({
          title: '请输入搜索关键词',
          icon: 'none',
          duration: 1500
        });
      }
    },
    /**
     * 跳转到AI智能对话页面
     */
    // 跳转到AI换衣页面
    goToAITryOn() {
      // 如果正在拖动，不执行跳转
      if (this.aiIconDrag.isDragging) {
        return
      }
      uni.navigateTo({
        url: '/pages/aitryon/index'
      })
    },
    
    // 关闭AI换衣图标
    closeAITryOnIcon() {
      this.showAITryOnIcon = false
      // 保存关闭状态到本地存储
      uni.setStorageSync('aiTryOnIconClosed', true)
    },
    
    // AI图标拖动开始
    onAiIconTouchStart(e) {
      // 阻止事件冒泡和默认行为，防止页面滚动
      e.stopPropagation()
      e.preventDefault()
      
      if (e.touches.length > 0) {
        const touch = e.touches[0]
        this.aiIconDrag.isDragging = false
        this.aiIconDrag.startX = touch.clientX
        this.aiIconDrag.startY = touch.clientY
        this.aiIconDrag.startRight = this.aiIconPosition.right
        this.aiIconDrag.startBottom = this.aiIconPosition.bottom
      }
    },
    
    // AI图标拖动中
    onAiIconTouchMove(e) {
      // 阻止事件冒泡和默认行为，防止页面滚动
      e.stopPropagation()
      e.preventDefault()
      
      if (e.touches.length > 0) {
        const touch = e.touches[0]
        // 计算触摸点移动的距离（px）
        const deltaX = touch.clientX - this.aiIconDrag.startX
        const deltaY = touch.clientY - this.aiIconDrag.startY
        
        // 如果移动距离超过5px，认为是拖动
        if (Math.abs(deltaX) > 5 || Math.abs(deltaY) > 5) {
          this.aiIconDrag.isDragging = true
        }
        
        if (this.aiIconDrag.isDragging) {
          // 获取系统信息，计算屏幕尺寸
          const systemInfo = uni.getSystemInfoSync()
          const windowWidth = systemInfo.windowWidth
          const windowHeight = systemInfo.windowHeight
          
          // 将px转换为rpx（通常1rpx = windowWidth / 750）
          const rpxRatio = windowWidth / 750
          
          // 计算新位置（px转rpx）
          // right: 向右拖动时（deltaX为正），right减少（负数），所以是减号
          // bottom: 向下拖动时（deltaY为正），bottom减少（负数），所以是减号
          let newRight = this.aiIconDrag.startRight - (deltaX / rpxRatio)
          let newBottom = this.aiIconDrag.startBottom - (deltaY / rpxRatio)
          
          // 允许拖动到屏幕外，但保留最小边距，确保至少部分可见
          const iconWidth = 90 // 图标宽度90rpx
          const iconHeight = 90 // 图标高度90rpx
          const minVisible = 30 // 至少保留30rpx可见
          
          // 允许部分移出屏幕，但至少保留一小部分可见
          const maxRight = (windowWidth / rpxRatio) + iconWidth - minVisible
          const maxBottom = (windowHeight / rpxRatio) + iconHeight - minVisible
          const minRight = -iconWidth + minVisible
          const minBottom = -iconHeight + minVisible
          
          newRight = Math.max(minRight, Math.min(newRight, maxRight))
          newBottom = Math.max(minBottom, Math.min(newBottom, maxBottom))
          
          this.aiIconPosition.right = newRight
          this.aiIconPosition.bottom = newBottom
        }
      }
    },
    
    // AI图标拖动结束
    onAiIconTouchEnd(e) {
      // 阻止事件冒泡，防止触发页面点击事件
      e.stopPropagation()
      
      if (this.aiIconDrag.isDragging) {
        // 阻止默认行为
        e.preventDefault()
        // 保存位置到本地存储
        uni.setStorageSync('aiTryOnIconPosition', this.aiIconPosition)
        // 延迟重置拖动状态，避免触发点击事件
        setTimeout(() => {
          this.aiIconDrag.isDragging = false
        }, 100)
      } else {
        this.aiIconDrag.isDragging = false
      }
    },
    
    goToAIMessage() {
      uni.navigateTo({
        url: '/pages/aimessage/index',
        animationType: 'slide-in-right',
        animationDuration: 300
      });
    },
    async fetchCategories() {
      try {
        const res = await listCategory();
        const list = (res && (res.rows || res.data)) || [];
        this.categories = list.map(item => ({
          id: item.categoryId || item.id,
          name: item.categoryName || item.name
        }));
      } catch (e) {
        this.categories = [];
      }
    },
    showSlide(n) {
      this.currentSlide = n;
    },
    setActiveCategory(index) {
      this.activeCategory = index;
    },
    goToCategoryPage(category) {
      // 添加点击反馈动画
      uni.vibrateShort();
      
      // 显示加载状态
      uni.showLoading({
        title: '加载中...',
        mask: true
      });
      
      // 记录用户行为
      this.recordUserAction('category_click', category && category.name);
      
      // 延迟跳转以显示加载状态
      setTimeout(() => {
        uni.hideLoading();
        
        // 跳转到商品分类页面，如果指定了分类名称则传递参数
        if (category && (category.name || category.id)) {
          const targetName = encodeURIComponent(category.name || '');
          const targetId = encodeURIComponent(category.id || '');
          uni.navigateTo({
            url: `/pages/category/index?targetCategory=${targetName}&targetCategoryId=${targetId}`,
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
        // 分类：接口获取
        await this.fetchCategories();
        // 热门商品: 调用listProduct按新品倒序，取前4条
        const query = { pageNum: 1, pageSize: 4, sortType: 'newest', sortDirection: 'desc' };
        const { rows } = await listProduct(query);
        this.featuredProducts = (rows || []).map(prod => {
          const rawPrice = prod.price != null ? prod.price : (prod.currentPrice != null ? prod.currentPrice : 0)
          const rawOri = prod.originalPrice != null ? prod.originalPrice : ''
          const priceNum = typeof rawPrice === 'string' ? parseFloat(String(rawPrice).replace(/[^\d.]/g, '')) : Number(rawPrice) || 0
          const oriNum = typeof rawOri === 'string' ? parseFloat(String(rawOri).replace(/[^\d.]/g, '')) : Number(rawOri)
          return {
            id: prod.id,
            image: prod.mainImage || '/static/logo.png',
            title: prod.name,
            currentPrice: `¥${priceNum.toFixed(2)}`,
            originalPrice: isNaN(oriNum) ? '' : `¥${oriNum.toFixed(2)}`,
            badge: '热销',
            ...prod
          }
        });

        // 新品等其它初始化
        await this.loadPageData();
        this.animatePageElements();
        this.isLoading = false;
      } catch (error) {
        this.isLoading = false;
        uni.showToast({
          title: '加载失败，请重试', icon: 'none', duration: 2000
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
        element.style.transform = 'translateY(20rpx)';
        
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
      }
    },
    // 商品卡点击跳转详情
    goToProductDetail(id) {
      // 先检查登录状态
      if (!getToken()) {
        // 未登录，保存商品ID并跳转到登录页
        const { setAllowLoginAccess } = require('@/permission')
        uni.setStorageSync('pendingProductDetail', {
          productId: id,
          fromPage: '/pages/index'
        })
        
        uni.showToast({
          title: '请先登录',
          icon: 'none',
          duration: 1500
        })
        
        setTimeout(() => {
          setAllowLoginAccess(true)
          uni.navigateTo({
            url: '/pages/login'
          })
        }, 1500)
        return
      }
      
      // 已登录，正常跳转
      uni.navigateTo({
        url: `/pages/productDetail/productDetail?id=${id}`
      });
    },
    async loadHotProducts() {
      try {
        // 如果 allHotProducts 为空，说明是首次加载，需要从API获取数据
        if (this.allHotProducts.length === 0) {
          // 获取第一页数据，pageSize 设置为较大的值以确保获取足够的数据
          const query = { pageNum: 1, pageSize: 100, sortType: 'newest', sortDirection: 'desc', status: 0 };
          const response = await listProduct(query);
          const { rows, total } = response || {};
          
          // 转换并保存所有商品数据
          this.allHotProducts = (rows || []).map(prod => {
            const rawPrice = prod.price != null ? prod.price : (prod.currentPrice != null ? prod.currentPrice : 0)
            const rawOri = prod.originalPrice != null ? prod.originalPrice : ''
            const priceNum = typeof rawPrice === 'string' ? parseFloat(String(rawPrice).replace(/[^\d.]/g, '')) : Number(rawPrice) || 0
            const oriNum = typeof rawOri === 'string' ? parseFloat(String(rawOri).replace(/[^\d.]/g, '')) : Number(rawOri)
            return {
              id: prod.id || prod.productId || '',
              image: prod.mainImage || prod.thumb || '/static/logo.png',
              title: prod.productName || prod.name || prod.title || '',
              salePrice: prod.salePrice != null ? `¥${Number(prod.salePrice).toFixed(2)}` : 
                        (priceNum > 0 ? `¥${priceNum.toFixed(2)}` : ''),
              oldPrice: prod.oldPrice != null && Number(prod.oldPrice) > 0 ? `¥${Number(prod.oldPrice).toFixed(2)}` : 
                       (oriNum > 0 && oriNum > priceNum ? `¥${oriNum.toFixed(2)}` : ''),
              badge: '热销',
              ...prod
            }
          });
          
          this.hotProductTotal = total || this.allHotProducts.length;
        }
        
        // 从已保存的数据中循环获取 hotPageSize 条数据
        this.getHotProductsFromCache();
        
      } catch (error) {
        uni.showToast({ title: '热门商品加载失败', icon: 'none'});
        // 如果API失败，尝试从缓存中获取
        if (this.allHotProducts.length > 0) {
          this.getHotProductsFromCache();
        }
        throw error; // 重新抛出错误，以便调用者处理
      }
    },
    
    // 从缓存数据中循环获取热门商品
    getHotProductsFromCache() {
      if (this.allHotProducts.length === 0) {
        this.newProducts = [];
        return;
      }
      
      const result = [];
      // 确保索引是有效的，使用当前保存的索引
      const currentIndex = Number(this.hotProductIndex) || 0;
      const totalProducts = this.allHotProducts.length;
      const pageSize = this.hotPageSize;
      const startIndex = currentIndex % totalProducts;
      
      // 循环获取 hotPageSize 条数据
      for (let i = 0; i < pageSize && i < totalProducts; i++) {
        const index = (startIndex + i) % totalProducts;
        result.push(this.allHotProducts[index]);
      }
      
      this.newProducts = result;
      
      // 更新下一次的起始索引
      let nextIndex;
      if (totalProducts <= pageSize) {
        // 如果总数小于等于每批数量，每次移动1个位置，避免重复
        nextIndex = (startIndex + 1) % totalProducts;
      } else {
        // 正常情况，移动hotPageSize个位置
        nextIndex = (startIndex + pageSize) % totalProducts;
      }
      
      // 直接赋值更新索引
      this.hotProductIndex = nextIndex;
      
      // 强制Vue更新视图
      this.$forceUpdate();
    },
    onImgError(e) {
      if (e && e.target && e.target.src !== '/static/logo.png') {
        e.target.src = '/static/logo.png';
      }
    },
    changeHotBatch() {
      // 防止重复点击
      if (this.isRefreshingHot) {
        return;
      }
      
      this.isRefreshingHot = true;
      
      // 换一批：从缓存数据中获取下一批数据（循环获取）
      // 如果缓存为空，先加载数据
      if (this.allHotProducts.length === 0) {
        this.loadHotProducts().finally(() => {
          this.isRefreshingHot = false;
        });
      } else {
        // 直接从缓存中获取下一批数据
        this.getHotProductsFromCache();
        // 添加短暂延迟，让用户看到刷新效果
        setTimeout(() => {
          this.isRefreshingHot = false;
        }, 300);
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
  padding-bottom: 40rpx;
}

/* 毛玻璃效果通用样式 */
.glass {
  background: var(--glass-bg);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border: 1rpx solid var(--glass-border);
  box-shadow: var(--glass-shadow);
}

/* 顶部导航 */
.top-bar {
  padding: 24rpx 30rpx;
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
  font-size: 40rpx;
  font-weight: bold;
  color: var(--primary-blue);
  flex-shrink: 0;
}

.logo span {
  color: var(--text-dark);
}

.search-container {
  flex: 1;
  margin: 0 20rpx;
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

.search-box .search-icon {
  width: 40rpx;
  height: 40rpx;
  margin-left: 16rpx;
  cursor: pointer;
  opacity: 0.7;
  transition: all 0.3s ease;
  flex-shrink: 0;
}

.search-box .search-icon:hover {
  opacity: 1;
  transform: scale(1.1);
}

.search-box .search-icon:active {
  transform: scale(0.95);
}

.search-box input {
    flex: 1;
    border: none;
    background: transparent;
    outline: none;
    font-size: 28rpx;
    color: var(--text-dark);
  }

.search-box input::placeholder {
  color: var(--text-light);
  font-size: 28rpx;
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
  font-size: 0.85rem;
  color: #999;
  text-decoration: none;
  transition: color 0.3s ease;
  display: flex;
  align-items: center;
  gap: 3px;
  cursor: pointer;
}

.section-title a:hover {
  color: var(--primary-blue);
}

.section-title a i {
  font-size: 0.7rem;
  transition: transform 0.3s ease;
}

.section-title a:hover i.fa-sync-alt {
  transform: rotate(180deg);
}

.change-batch {
  cursor: pointer;
  user-select: none;
  transition: all 0.3s ease;
}

.change-batch:active {
  opacity: 0.7;
}

.change-batch i.rotating {
  animation: rotate 0.8s linear infinite;
}

@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

.change-batch.refreshing {
  pointer-events: none;
  opacity: 0.6;
}

/* 横向分类 */
.category-horizontal {
  display: flex;
  overflow-x: auto;
  padding: 0 15px 20px;
  gap: 6px;
  scrollbar-width: none;
}

.category-horizontal::-webkit-scrollbar {
  display: none;
}

.category-horizontal-item {
  flex: 0 0 auto;
  background: rgba(255, 255, 255, 0.9) !important;
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border: 1px solid rgba(42, 107, 201, 0.15) !important;
  border-radius: 10px !important;
  padding: 4px 10px !important;
  cursor: pointer;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04) !important;
  transition: all 0.3s ease;
  white-space: nowrap;
  min-width: auto !important;
  height: auto !important;
  display: flex !important;
  align-items: center !important;
  justify-content: center !important;
}

.category-horizontal-item:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 5px rgba(42, 107, 201, 0.12);
  border-color: rgba(42, 107, 201, 0.3);
  background: rgba(255, 255, 255, 1);
}

.category-horizontal-item:active {
  transform: translateY(0);
}

.category-content {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
}

.category-name {
  font-size: 15px !important;
  font-weight: 500;
  color: var(--text-dark);
  text-align: center;
  transition: color 0.3s ease;
  line-height: 1.3 !important;
  display: flex !important;
  align-items: center !important;
  justify-content: center !important;
  gap: 4px !important;
}

.category-horizontal-item:hover .category-name {
  color: var(--primary-blue);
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
/* 默认移动端样式 (376px-767px) */
@media (min-width: 376px) and (max-width: 767px) {
  .category-horizontal {
    justify-content: flex-start;
  }
  
  .category-horizontal-item {
    padding: 4px 10px !important;
    border-radius: 10px !important;
  }
  
  .category-name {
    font-size: 15px !important;
    line-height: 1.3 !important;
    display: flex !important;
    align-items: center !important;
    justify-content: center !important;
    gap: 4px !important;
  }
}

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
  
  /* 横向分类响应式 */
  .category-horizontal {
    justify-content: flex-start;
  }
  
  .category-horizontal-item {
    padding: 5px 12px !important;
  }
  
  .category-name {
    font-size: 16px !important;
    line-height: 1.3 !important;
    display: flex !important;
    align-items: center !important;
    justify-content: center !important;
    gap: 4px !important;
  }
}

@media (min-width: 1024px) {
  .category-grid {
    grid-template-columns: repeat(3, 1fr);
  }
  
  .category-modern {
    padding: 30px 20px;
  }
  
  /* 横向分类响应式 */
  .category-horizontal {
    justify-content: flex-start;
  }
  
  .category-horizontal-item {
    padding: 6px 14px !important;
  }
  
  .category-name {
    font-size: 17px !important;
    line-height: 1.3 !important;
    display: flex !important;
    align-items: center !important;
    justify-content: center !important;
    gap: 4px !important;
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
  
  /* 横向分类小屏幕优化 */
  .category-horizontal {
    gap: 4px;
    padding: 0 12px 15px;
  }
  
  .category-horizontal-item {
    padding: 3px 8px !important;
    border-radius: 8px !important;
  }
  
  .category-name {
    font-size: 14px !important;
    line-height: 1.2 !important;
    display: flex !important;
    align-items: center !important;
    justify-content: center !important;
    gap: 3px !important;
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
  height: 360rpx;
  overflow: hidden;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: fill;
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
  background-color: #e44d3a !important; /* 兜底，确保为红色 */
  color: #ffffff !important; /* 文本强制白色，与分类页一致 */
  padding: 3px 8px;
  border-radius: 3px;
  font-size: 9px;
  font-weight: 600;
  backdrop-filter: blur(5px);
  -webkit-backdrop-filter: blur(5px);
}

/* .product-info {
  padding: 24rpx;
} */

.product-title {
  font-size: 23rpx;
  margin: 0;
  padding: 8rpx 0;
  color: var(--text-dark);
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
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
  color: #e44d3a !important;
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
  
  
  .current-price {
    font-size: 12px;
  }
}

/* AI换衣浮动图标 */
.ai-tryon-float {
  position: fixed;
  width: 90rpx;
  height: 90rpx;
  z-index: 999;
  opacity: 0.85;
  touch-action: none; /* 禁止触摸操作触发默认行为 */
  -webkit-touch-callout: none; /* 禁止长按弹出菜单 */
  user-select: none; /* 禁止文本选择 */
}

.ai-float-content {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4rpx 12rpx rgba(102, 126, 234, 0.3);
  cursor: pointer;
  transition: all 0.3s ease;
  animation: floatAnimation 3s ease-in-out infinite;
  position: relative;
}

.ai-float-content:active {
  transform: scale(0.95);
}

.ai-float-icon-wrapper {
  width: 45rpx;
  height: 45rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 2rpx;
}

.ai-float-icon {
  width: 45rpx;
  height: 45rpx;
}

.ai-float-close {
  position: absolute;
  top: -4rpx;
  right: -4rpx;
  width: 28rpx;
  height: 28rpx;
  background: rgba(128, 128, 128, 0.7);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 20rpx;
  font-weight: bold;
  line-height: 1;
  box-shadow: 0 2rpx 6rpx rgba(128, 128, 128, 0.3);
  z-index: 1000;
  cursor: pointer;
  transition: all 0.2s ease;
}

.ai-float-close:active {
  transform: scale(0.9);
  background: rgba(100, 100, 100, 0.8);
}

.ai-float-text {
  font-size: 18rpx;
  color: white;
  font-weight: 500;
  margin-top: 2rpx;
  text-align: center;
  line-height: 1.2;
}

@keyframes floatAnimation {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-8rpx);
  }
}
</style>
