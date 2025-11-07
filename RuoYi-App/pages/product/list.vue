<template>
  <view class="product-list-container">
    <!-- 顶部导航栏 -->
    <view class="page-header" :class="{ 'from-category': categoryId }">
      <view class="detail-back-button" @click="goBack">
        <text class="detail-back-icon">◁</text>
      </view>
      
      <!-- 搜索框 -->
      <view class="search-container">
        <view class="search-box">
          <input type="text" :placeholder="(keyword || categoryName) ? (keyword || categoryName) : '搜索商品...'" :value="searchQuery || keyword || categoryName || ''" @input="onSearchInput" @keyup.enter="handleSearch" />
          <image 
            src="/static/images/tabbar/AI查询.png" 
            class="ai-search-icon"
            @click="goToAIMessage"
          ></image>
          <button class="search-btn" @click="handleSearch">搜索</button>
        </view>
      </view>
    </view>
    
    <!-- 筛选和排序栏 -->
    <view class="filter-bar">
      <view class="filter-item" :class="{ active: sortType === 'default' }" @click="sortType = 'default'; page = 1; loadProducts();">
        综合 <text class="sort-icon">{{ sortType === 'default' ? '↓' : '' }}</text>
      </view>
      <view class="filter-item" :class="{ active: sortType === 'price' }" @click="handlePriceSort">
        价格 
        <text class="sort-icon">
          {{ sortType === 'price' ? (sortDirection === 'asc' ? '↑' : '↓') : '' }}
        </text>
      </view>
      <view class="filter-item" :class="{ active: sortType === 'newest' }" @click="sortType = 'newest'; sortDirection = 'desc'; page = 1; loadProducts();">
        新品 
        <text class="sort-icon">{{ sortType === 'newest' ? '↓' : '' }}</text>
      </view>
    </view>
    
    <!-- 商品列表 -->
    <view class="product-list" v-if="productList.length > 0">
      <view 
        v-for="(product, index) in productList" 
        :key="product.id || index"
        class="product-card"
        @click="goToProductDetail(product.id)"
      >
        <view class="product-image">
          <image :src="product.image" :alt="product.title" @error="handleImageError($event, product)" class="product-img-el" mode="scaleToFill"></image>
          <view class="product-badge">热销</view>
        </view>
        <view class="product-info">
          <view class="product-title">{{ product.productName || product.title || product.name || '' }}</view>
          <view class="product-price">
            <text class="current-price"><text style="font-size: 20rpx;">到手价￥</text>{{ product.salePrice }}</text>
            <text class="original-price" v-if="product.oldPrice">{{ product.oldPrice }}</text>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 空状态 -->
    <view v-else class="empty-state">
      <text>暂无商品</text>
    </view>
    
    <!-- 加载更多 -->
    <view v-if="hasMore" class="load-more" @click="loadMore">
      <text>{{ loading ? '加载中...' : '点击加载更多' }}</text>
    </view>
    <view v-else class="no-more">
      <text>没有更多商品了</text>
    </view>
  </view>
</template>

<script>
import { listProduct } from '@/api/app/product'
import { getToken } from '@/utils/auth'
import config from '@/config'
const baseUrl = config.baseUrl

export default {
  data() {
    return {
      searchQuery: '',
      categoryId: '',
      categoryName: '',
      keyword: '',
      productList: [],
      page: 1,
      pageSize: 10,
      total: 0,
      hasMore: true,
      loading: false,
      isNavigating: false, // 是否正在导航中，防止重复点击
      showFilterPanel: false,
      showSortOptions: false,
      showFilterOptions: false,
      activeFilter: 'all',
      sortType: 'default',
      sortDirection: 'asc',
      filterOptions: {
        colors: [],
        sizes: [],
        minPrice: '',
        maxPrice: ''
      }
    };
  },
  
  onLoad(options) {
    // 获取从上一个页面传递的分类参数
    if (options.categoryId) {
      this.categoryId = options.categoryId;
    }
    if (options.categoryName) {
      this.categoryName = decodeURIComponent(options.categoryName);
      // 设置页面标题
      uni.setNavigationBarTitle({
        title: this.categoryName
      });
    }
    // 获取搜索关键词
    if (options.keyword) {
      this.keyword = decodeURIComponent(options.keyword);
      this.searchQuery = this.keyword;
    }
    // 如果没有关键词也没有分类，显示默认提示
    if (!this.keyword && !this.categoryId) {
      this.searchQuery = '';
    }
    // 加载商品数据
    this.loadProducts();
  },
  
  methods: {
    // 返回上一页
    goBack() {
      // 如果正在导航中，忽略本次点击
      if (this.isNavigating) {
        console.log('正在返回中，忽略重复点击');
        return;
      }
      
      // 设置导航状态，防止重复点击
      this.isNavigating = true;
      
      // 获取页面栈
      const pages = getCurrentPages();
      
      try {
        // 如果页面栈中有上一页，则返回
        if (pages.length > 1) {
          uni.navigateBack({
            delta: 1,
            success: () => {
              console.log('返回上一页成功');
            },
            fail: (err) => {
              console.error('返回上一页失败:', err);
              // 返回失败，重置状态并跳转到首页
              this.isNavigating = false;
              uni.switchTab({
                url: '/pages/index',
                fail: () => {
                  uni.reLaunch({
                    url: '/pages/index'
                  });
                }
              });
            },
            complete: () => {
              // 延迟重置状态，确保页面跳转完成
              setTimeout(() => {
                this.isNavigating = false;
              }, 500);
            }
          });
        } else {
          // 没有上一页，直接跳转到首页
          console.log('没有上一页，跳转到首页');
          this.isNavigating = false;
          uni.switchTab({
            url: '/pages/index',
            fail: () => {
              uni.reLaunch({
                url: '/pages/index'
              });
            }
          });
        }
      } catch (error) {
        console.error('返回操作异常:', error);
        // 出错时重置状态并跳转到首页
        this.isNavigating = false;
        uni.switchTab({
          url: '/pages/index',
          fail: () => {
            uni.reLaunch({
              url: '/pages/index'
            });
          }
        });
      }
    },
    
    // 处理搜索
    handleSearch() {
      if (this.searchQuery.trim() !== '') {
        // 重新加载商品列表，使用搜索关键词
        this.keyword = this.searchQuery.trim();
        this.page = 1;
        this.productList = [];
        this.loadProducts();
      } else {
        uni.showToast({
          title: '请输入搜索关键词',
          icon: 'none',
          duration: 1500
        });
      }
    },
    
    // 跳转到AI智能对话页面
    goToAIMessage() {
      uni.navigateTo({
        url: '/pages/aimessage/index',
        animationType: 'slide-in-right',
        animationDuration: 300
      });
    },
    
    // 搜索输入处理
    onSearchInput(e) {
      this.searchQuery = e.detail.value;
    },
    
    // 加载商品数据
    loadProducts() {
      if (this.loading) return;
      
      this.loading = true;
      
      // 构建查询参数
      const queryParams = {
        pageNum: this.page,
        pageSize: this.pageSize
      };
      
      // 使用通用查询接口；若有分类ID则加入过滤参数
      if (this.categoryId) {
        queryParams.categoryId = this.categoryId;
      }
      if (this.keyword) {
        // 后端使用 productName 字段进行模糊查询
        queryParams.productName = this.keyword;
      }
      
      // 添加状态过滤，只查询上架商品（status = 0）
      queryParams.status = 0;
      
      // 添加排序参数
      if (this.sortType === 'price') {
        // 价格排序：orderBy=salePrice, orderType=asc/desc
        queryParams.orderBy = 'salePrice';
        queryParams.orderType = this.sortDirection === 'asc' ? 'asc' : 'desc';
      } else if (this.sortType === 'newest') {
        // 新品排序：按创建时间降序
        queryParams.orderBy = 'createTime';
        queryParams.orderType = 'desc';
      }
      // default 不添加排序参数，使用默认排序
      
      console.log('加载商品参数:', queryParams);
      const apiCall = listProduct(queryParams);
      
      apiCall.then(response => {
        const { rows, total } = response;
        let newProducts = rows || [];
        
        // 如果后端不支持排序，在前端进行排序
        if (this.sortType === 'price' && newProducts.length > 0) {
          newProducts = [...newProducts].sort((a, b) => {
            const priceA = parseFloat(a.salePrice || 0);
            const priceB = parseFloat(b.salePrice || 0);
            if (this.sortDirection === 'asc') {
              return priceA - priceB;
            } else {
              return priceB - priceA;
            }
          });
        } else if (this.sortType === 'newest' && newProducts.length > 0) {
          newProducts = [...newProducts].sort((a, b) => {
            const timeA = new Date(a.createTime || 0).getTime();
            const timeB = new Date(b.createTime || 0).getTime();
            return timeB - timeA; // 降序
          });
        }
        
        // 处理商品数据，确保有image字段并修正图片路径
        const processedProducts = newProducts.map(prod => {
          // 获取图片URL，支持多种字段名
          let imageUrl = prod.mainImage || prod.thumb || prod.image || prod.images || null;
          
          // 如果没有图片，使用默认占位图
          if (!imageUrl || String(imageUrl).trim() === '' || String(imageUrl).trim() === 'null') {
            imageUrl = '/static/logo.png';
          } else {
            // 处理图片路径格式，支持多种路径类型
            imageUrl = String(imageUrl).trim();
            
            /**
             * 图片路径处理逻辑（按优先级）：
             * 1. http:// 或 https:// 开头的完整URL - 直接使用（支持外部图片）
             * 2. /profile/ 路径 - 后端上传的文件，需要拼接baseUrl
             * 3. /static/ 路径 - 前端静态资源，uni-app自动处理
             * 4. 相对路径 - 添加/前缀
             */
            
            // 1. 如果是完整URL（http:// 或 https://），直接使用，支持外部图片服务器
            if (imageUrl.startsWith('http://') || imageUrl.startsWith('https://')) {
              // 保持原样，直接使用完整URL（支持CDN、外部图片等）
              // 示例：https://example.com/images/product.jpg
            }
            // 2. 如果是 /profile/ 路径（后端上传的文件），需要拼接baseUrl
            else if (imageUrl.startsWith('/profile/')) {
              const baseUrl = config.baseUrl || 'http://localhost:8080';
              imageUrl = baseUrl + imageUrl;
              // 示例：/profile/upload/2025/tshirt.jpg -> http://localhost:8080/profile/upload/2025/tshirt.jpg
            }
            // 3. 如果是 /static/ 路径（前端静态资源），保持原样
            else if (imageUrl.startsWith('/static/')) {
              // 保持原样，uni-app会自动处理前端静态资源
              // 示例：/static/images/product.jpg
            }
            // 4. 如果是相对路径，添加/前缀
            else if (!imageUrl.startsWith('/')) {
              imageUrl = '/' + imageUrl;
              // 示例：static/images/product.jpg -> /static/images/product.jpg
            }
          }
          
          return {
            id: prod.id || prod.productId || '',
            image: imageUrl,
            productName: prod.productName || prod.name || prod.title || '',
            title: prod.productName || prod.name || prod.title || '',
            salePrice: prod.salePrice != null ? `¥${Number(prod.salePrice).toFixed(2)}` : '',
            oldPrice: prod.oldPrice != null && Number(prod.oldPrice) > 0 ? `¥${Number(prod.oldPrice).toFixed(2)}` : '',
            badge: '热销',
            ...prod
          };
        });
        
        if (this.page === 1) {
          this.productList = processedProducts;
        } else {
          this.productList = [...this.productList, ...processedProducts];
        }
        
        this.total = total || 0;
        // 判断是否还有更多数据
        this.hasMore = this.productList.length < this.total;
        this.loading = false;
      }).catch(error => {
        this.loading = false;
        console.error('加载商品失败:', error);
        console.error('错误详情:', {
          message: error.message || error,
          categoryId: this.categoryId,
          keyword: this.keyword,
          page: this.page
        });
        
        // 判断是否是认证错误（401）
        if (error === '无效的会话，或者会话已过期，请重新登录。' || 
            (error.response && error.response.status === 401)) {
          // 匿名访问失败，静默处理，不提示登录
          console.warn('匿名访问商品列表被拒绝');
          // 显示空列表而不是错误提示
          this.productList = [];
          this.hasMore = false;
        } else {
          // 其他错误显示通用提示，但提供更友好的错误信息
          const errorMsg = error.message || error || '加载商品失败，请重试';
          console.error('商品加载错误:', errorMsg);
          
          uni.showToast({
            title: errorMsg.length > 20 ? '加载商品失败，请重试' : errorMsg,
            icon: 'none',
            duration: 2000
          });
          
          // 如果第一页加载失败，显示空状态
          if (this.page === 1) {
            this.productList = [];
            this.hasMore = false;
          }
        }
      });
    },
    
    // 显示筛选面板
    showFilter(filterType) {
      this.activeFilter = filterType;
      this.showFilterPanel = true;
    },
    
    // 隐藏筛选面板
    hideFilter() {
      this.showFilterPanel = false;
    },
    
    // 点击排序按钮时的处理
    handleSortClick() {
      this.showSortOptions = !this.showSortOptions;
      this.showFilterOptions = false;
    },
    
    // 设置价格排序
      setPriceSort(order) {
        this.sortType = 'price';
        this.sortDirection = order;
        this.page = 1;
        this.loadProducts();
        this.showSortOptions = false;
      },
      
      
      // 设置新品排序
      setNewestSort() {
        this.sortType = 'newest';
        this.sortDirection = 'desc'; // 新品默认降序
        this.page = 1;
        this.loadProducts();
        this.showSortOptions = false;
      },
      
      // 重置筛选
      resetFilter() {
        this.sortType = 'default';
        this.sortDirection = 'asc';
        this.filterOptions.colors = [];
        this.filterOptions.sizes = [];
        this.filterOptions.minPrice = '';
        this.filterOptions.maxPrice = '';
        this.page = 1;
        this.loadProducts();
        this.showFilterOptions = false;
      },
    
    // 加载更多
    loadMore() {
      if (this.hasMore && !this.loading) {
        this.page++;
        this.loadProducts();
      }
    },
    
    // 处理价格排序
    handlePriceSort() {
      if (this.sortType === 'price') {
        this.sortDirection = this.sortDirection === 'asc' ? 'desc' : 'asc';
      } else {
        this.sortType = 'price';
        this.sortDirection = 'asc'; // 默认升序
      }
      this.page = 1;
      this.loadProducts();
    },
    
    // 跳转到商品详情
    goToProductDetail(productId) {
      // 先检查登录状态
      if (!getToken()) {
        // 未登录，保存商品ID并跳转到登录页
        const { setAllowLoginAccess } = require('@/permission')
        uni.setStorageSync('pendingProductDetail', {
          productId: productId,
          fromPage: '/pages/product/list'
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
        url: `/pages/productDetail/productDetail?id=${productId}`
      });
    },
    
    // 处理图片加载失败
    handleImageError(event, product) {
      console.log('图片加载失败:', product.image);
      // 设置默认图片
      event.target.src = '/static/logo.png';
    }
  }
};
</script>

<style scoped>
.product-list-container {
  padding-bottom: 20rpx;
  background: #f5f5f5;
  min-height: 100vh;
}

/* 搜索框样式 */
.search-container {
  flex: 1;
  margin-left: 100rpx; /* 为返回按钮留出空间 */
  padding: 0;
}

.search-box {
  display: flex;
  align-items: center;
  background: var(--brand-bg-primary, rgba(255, 255, 255, 0.9));
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border: 1px solid var(--brand-border-light, rgba(0, 0, 0, 0.1));
  border-radius: 25px;
  padding: 8px 15px;
  box-shadow: var(--brand-shadow-light, 0 2px 8px rgba(0, 0, 0, 0.05));
  transition: all 0.3s ease;
}

.search-box input {
  flex: 1;
  border: none;
  background: transparent;
  outline: none;
  font-size: 28rpx;
  color: var(--text-dark, #333);
}

.search-box input::placeholder {
  color: var(--text-light, #999);
  font-size: 28rpx;
}

.ai-search-icon {
  height: 40rpx;
  width: 40rpx;
  padding: 4rpx;
  cursor: pointer;
  flex-shrink: 0;
}

.search-btn {
  background-color: orangered;
  height: 50rpx;
  width: 100rpx;
  color: white;
  font-size: 20rpx;
  font-weight: bold;
  border: none;
  border-radius: 8rpx;
  cursor: pointer;
  flex-shrink: 0;
  margin-left: 8rpx;
}

/* 顶部导航栏样式 */
.page-header {
  display: flex;
  align-items: center;
  padding: 20rpx 30rpx;
  padding-left: 100rpx; /* 为返回按钮留出空间 */
  background: transparent;
  position: sticky;
  top: 0;
  z-index: 100;
}

.page-header.from-category {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.page-header.from-category .search-box input {
  color: #333;
}

.page-header.from-category .search-box input::placeholder {
  color: #999;
}

.detail-back-button {
  background-color: rgba(128, 128, 128, 0.9);
  backdrop-filter: blur(10rpx);
  -webkit-backdrop-filter: blur(10rpx);
  border-radius: 8rpx;
  padding: 10rpx 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
  cursor: pointer;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.detail-back-button:active {
  background-color: rgba(80, 80, 80, 0.95);
  transform: scale(0.95);
}

.detail-back-icon {
  font-size: 20rpx;
  color: rgba(255, 255, 255, 0.8);
  font-weight: 500;
  line-height: 1;
  transition: color 0.3s;
}

.detail-back-button:active .detail-back-icon {
  color: #fff;
}


/* 筛选栏样式 */
.filter-bar {
  display: flex;
  justify-content: space-around;
  align-items: center;
  padding: 20rpx 0;
  background-color: #fff;
  border-bottom: 2rpx solid #eee;
  position: sticky;
  top: 0;
  z-index: 10;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.05);
}

.filter-item {
  display: flex;
  align-items: center;
  font-size: 28rpx;
  color: #666;
  padding: 15rpx 20rpx;
  cursor: pointer;
}

.filter-item.active {
  color: #FF6B6B;
  font-weight: 600;
}

.sort-icon {
  margin-left: 8rpx;
  font-size: 24rpx;
}

/* 首页风格商品卡样式移植 */
.product-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 24rpx;
  padding: 0 30rpx;
  margin-bottom: 40rpx;
}
.product-card {
  background: var(--glass-bg);
  backdrop-filter: blur(20rpx);
  -webkit-backdrop-filter: blur(20rpx);
  border: 2rpx solid var(--glass-border);
  border-radius: 24rpx;
  overflow: hidden;
  box-shadow: 0 8rpx 20rpx rgba(0, 0, 0, 0.05);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}
.product-card:hover {
  transform: translateY(-6rpx);
  box-shadow: 0 16rpx 40rpx rgba(0, 0, 0, 0.1);
}
.product-image {
  position: relative;
  height: 300rpx;
  overflow: hidden;
}
.product-img-el {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s;
}
.product-card:hover .product-img-el {
  transform: scale(1.05);
}
.product-badge {
  position: absolute;
  top: 16rpx;
  right: 16rpx;
  background: #e44d3a;
  color: #fff;
  padding: 6rpx 16rpx;
  border-radius: 6rpx;
  font-size: 18rpx;
  font-weight: 600;
  backdrop-filter: blur(10rpx);
  -webkit-backdrop-filter: blur(10rpx);
}
.product-info {
  padding: 24rpx;
}
.product-title {
  margin-top: 12rpx;
  margin-bottom: 12rpx;
  color: #333;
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
  margin-bottom: 20rpx;
}
.current-price {
  font-size: 28rpx;
  font-weight: bold;
  color: #e44d3a !important;
  margin-right: 12rpx;
}
.original-price {
  font-size: 22rpx;
  color: #666;
  text-decoration: line-through;
}

/* 空状态样式 */
.empty-state {
  text-align: center;
  padding: 100rpx 0;
  color: #999;
  background: #fff;
  margin: 20rpx;
  border-radius: 12rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.05);
}

/* 加载更多样式 */
.load-more,
.no-more {
  text-align: center;
  padding: 20rpx 0;
  color: #999;
  font-size: 26rpx;
  margin: 20rpx;
  border-radius: 12rpx;
}

.load-more {
  background-color: #fff;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.05);
  cursor: pointer;
}

.no-more {
  background-color: #fff;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.05);
}

/* 响应式设计 */
@media screen and (max-width: 480px) {
  .page-header {
    padding: 15rpx 20rpx;
  }
  
  .search-container {
    margin-left: 80rpx;
  }
  
  .search-box {
    height: 60rpx;
    padding: 0 20rpx;
  }
  
  .search-box input {
    height: 60rpx;
    font-size: 26rpx;
  }
  
  .filter-bar {
    padding: 15rpx 0;
  }
  
  .filter-item {
    font-size: 26rpx;
  }
  
  .product-list {
    grid-template-columns: repeat(2, 1fr);
    gap: 15rpx;
    padding: 15rpx;
  }
  
  .product-image {
    height: 250rpx;
  }
  
  .product-info {
    padding: 15rpx;
  }
  
  .product-name {
    font-size: 26rpx;
  }
  
  .product-price {
    font-size: 30rpx;
  }
}
</style>