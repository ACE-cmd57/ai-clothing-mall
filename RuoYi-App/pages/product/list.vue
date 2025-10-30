<template>
  <view class="product-list-container">
    <!-- 顶部导航栏 -->
    <view class="page-header">
      <view class="back-button" @click="goBack">
        <text class="back-icon">◁</text>
      </view>
      <text class="page-title">{{ categoryName || '商品列表' }}</text>
      <view class="header-right"></view>
    </view>
    
    <!-- 搜索框 -->
    <view class="search-container">
      <view class="search-box">
        <text class="search-icon">🔍</text>
        <input type="text" placeholder="搜索商品" v-model="searchQuery" @confirm="handleSearch" />
      </view>
    </view>
    
    <!-- 筛选和排序栏 -->
    <view class="filter-bar">
      <view class="filter-item" @click="sortType = 'default'; page = 1; loadProducts();">
        综合 <text class="sort-icon">{{ sortType === 'default' ? '↓' : '' }}</text>
      </view>
      <view class="filter-item" @click="handlePriceSort">
        价格 
        <text class="sort-icon">
          {{ sortType === 'price' ? (sortDirection === 'asc' ? '↑' : '↓') : '' }}
        </text>
      </view>
      <view class="filter-item" @click="sortType = 'sales'; sortDirection = 'desc'; page = 1; loadProducts();">
        销量 
        <text class="sort-icon">{{ sortType === 'sales' ? '↓' : '' }}</text>
      </view>
      <view class="filter-item" @click="sortType = 'newest'; sortDirection = 'desc'; page = 1; loadProducts();">
        新品 
        <text class="sort-icon">{{ sortType === 'newest' ? '↓' : '' }}</text>
      </view>
    </view>
    
    <!-- 商品列表 -->
    <view class="product-list" v-if="productList.length > 0">
      <view 
        v-for="product in productList" 
        :key="product.id"
        class="product-item"
        @click="goToProductDetail(product.id)"
      >
        <image :src="product.image" class="product-image"></image>
        <view class="product-info">
          <text class="product-name">{{ product.name }}</text>
          <text class="product-price">¥{{ product.price }}</text>
          <text class="product-sales">销量 {{ product.sales }}</text>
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
import { listProduct, getProductsByCategoryId } from '@/api/app/product'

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
    // 加载商品数据
    this.loadProducts();
  },
  
  methods: {
    // 返回上一页
    goBack() {
      uni.navigateBack()
    },
    
    // 处理搜索
    handleSearch() {
      if (this.searchQuery.trim()) {
        // 重新加载商品列表，使用搜索关键词
        this.keyword = this.searchQuery;
        this.page = 1;
        this.productList = [];
        this.loadProducts();
      }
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
      
      // 如果有分类ID，使用分类查询接口
      let apiCall;
      if (this.categoryId) {
        apiCall = getProductsByCategoryId(this.categoryId, queryParams);
      } else {
        // 否则使用通用查询接口
        if (this.keyword) {
          queryParams.name = this.keyword;
        }
        apiCall = listProduct(queryParams);
      }
      
      apiCall.then(response => {
        const { rows, total } = response;
        const newProducts = rows || [];
        
        // 处理商品数据，确保有image字段
        const processedProducts = newProducts.map(product => ({
          ...product,
          image: product.mainImage || '/static/logo.png',
          price: product.price || 0
        }));
        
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
        
        // 判断是否是认证错误
        if (error.response && error.response.status === 401) {
          uni.showToast({
            title: '登录已过期，请重新登录',
            icon: 'none',
            duration: 2000,
            success: () => {
              // 清除本地存储的token和用户信息
              try {
                uni.removeStorageSync('App-Token');
                uni.removeStorageSync('userInfo');
              } catch (e) {
                // 静默处理，避免影响用户体验
              }
              
              // 延迟跳转登录页
              setTimeout(() => {
                uni.navigateTo({
                  url: '/pages/login/login'
                });
              }, 1500);
            }
          });
        } else {
          // 其他错误显示通用提示
          uni.showToast({
            title: '加载商品失败，请重试',
            icon: 'none'
          });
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
      
      // 设置销量排序
      setSalesSort() {
        this.sortType = 'sales';
        this.sortDirection = 'desc'; // 销量默认降序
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
      uni.navigateTo({
        url: `/pages/productDetail/productDetail?id=${productId}`
      });
    }
  }
};
</script>

<style scoped>
.product-list-container {
  padding-bottom: 20rpx;
  background: var(--brand-bg-secondary);
  min-height: 100vh;
}

/* 搜索框样式 */
.search-container {
  padding: 15rpx 20rpx;
  background: var(--brand-bg-primary);
  border-bottom: 1rpx solid var(--brand-border-light);
  box-shadow: var(--brand-shadow-light);
}

.search-box {
  display: flex;
  align-items: center;
  background: var(--brand-bg-secondary);
  border-radius: 35rpx;
  padding: 0 30rpx;
  height: 70rpx;
  box-shadow: var(--brand-shadow-light);
}

.search-icon {
  font-size: 28rpx;
  color: var(--brand-text-tertiary);
  margin-right: 15rpx;
}

.search-box input {
  flex: 1;
  height: 70rpx;
  font-size: 28rpx;
  color: var(--brand-text-primary);
  background: transparent;
  outline: none;
  border: none;
}

.search-box input::placeholder {
  color: var(--brand-text-tertiary);
}

/* 顶部导航栏样式 */
.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx 30rpx;
  background: var(--brand-primary);
  color: white;
  box-shadow: var(--brand-shadow-light);
  position: sticky;
  top: 0;
  z-index: 100;
}

.back-button {
  width: 44rpx;
  height: 44rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: transform var(--brand-transition-fast) ease;
}

.back-button:active {
  transform: scale(0.95);
}

.back-icon {
  font-size: 36rpx;
  color: white;
}

.page-title {
  flex: 1;
  text-align: center;
  font-size: 32rpx;
  font-weight: 600;
  color: white;
  margin-right: 56rpx; /* 为返回按钮留出空间 */
}

.header-right {
  width: 44rpx;
}

/* 筛选栏样式 */
.filter-bar {
  display: flex;
  justify-content: space-around;
  align-items: center;
  padding: 20rpx 0;
  background-color: var(--brand-bg-primary);
  border-bottom: 1rpx solid var(--brand-border-light);
  position: sticky;
  top: 0;
  z-index: 10;
  box-shadow: var(--brand-shadow-light);
}

.filter-item {
  display: flex;
  align-items: center;
  font-size: 28rpx;
  color: var(--brand-text-secondary);
  padding: 15rpx 20rpx;
  border-radius: var(--brand-radius-small);
  transition: all var(--brand-transition-normal) ease;
  cursor: pointer;
}

.filter-item.active {
  color: var(--brand-primary-start);
  font-weight: 600;
  background-color: rgba(255, 107, 107, 0.08);
}

.sort-icon {
  margin-left: 8rpx;
  font-size: 24rpx;
  color: var(--brand-text-tertiary);
}

/* 商品列表样式 */
.product-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20rpx;
  padding: 20rpx;
  background-color: var(--brand-bg-secondary);
  min-height: calc(100vh - 200rpx);
}

.product-item {
  background-color: var(--brand-bg-primary);
  border-radius: var(--brand-radius-large);
  overflow: hidden;
  box-shadow: var(--brand-shadow-light);
  transition: all var(--brand-transition-normal) ease;
  cursor: pointer;
  display: flex;
  flex-direction: column;
  height: 100%;
}

.product-item:hover {
  transform: translateY(-5rpx);
  box-shadow: var(--brand-shadow-medium);
}

.product-image {
  width: 100%;
  height: 300rpx;
  background: linear-gradient(135deg, var(--brand-gray-1) 0%, var(--brand-gray-2) 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--brand-text-tertiary);
  font-size: 24rpx;
}

.product-info {
  padding: 20rpx;
  flex-grow: 1;
  display: flex;
  flex-direction: column;
}

.product-name {
  font-size: 28rpx;
  color: var(--brand-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  margin-bottom: 10rpx;
  line-height: 1.4;
  flex-grow: 1;
}

.product-price {
  font-size: 32rpx;
  color: var(--brand-primary-start);
  font-weight: bold;
  margin-bottom: 10rpx;
  display: block;
}

.product-sales {
  font-size: 24rpx;
  color: var(--brand-text-secondary);
}

/* 空状态样式 */
.empty-state {
  text-align: center;
  padding: 100rpx 0;
  color: var(--brand-text-secondary);
  background: var(--brand-bg-primary);
  margin: 20rpx;
  border-radius: var(--brand-radius-medium);
  box-shadow: var(--brand-shadow-light);
}

/* 加载更多样式 */
.load-more,
.no-more {
  text-align: center;
  padding: 20rpx 0;
  color: var(--brand-text-secondary);
  font-size: 26rpx;
  margin: 20rpx;
  border-radius: var(--brand-radius-medium);
}

.load-more {
  background-color: var(--brand-bg-primary);
  box-shadow: var(--brand-shadow-light);
  transition: all var(--brand-transition-normal) ease;
  cursor: pointer;
}

.load-more:active {
  background-color: var(--brand-gray-2);
}

.no-more {
  background-color: var(--brand-bg-primary);
  box-shadow: var(--brand-shadow-light);
}

/* 响应式设计 */
@media screen and (max-width: 768px) {
  .search-box {
    height: 60rpx;
    padding: 0 20rpx;
  }
  
  .search-box input {
    height: 60rpx;
    font-size: 26rpx;
  }
  
  .filter-item {
    font-size: 26rpx;
    padding: 12rpx 15rpx;
  }
  
  .product-name {
    font-size: 26rpx;
  }
  
  .product-price {
    font-size: 30rpx;
  }
  
  .product-list {
    grid-template-columns: repeat(2, 1fr);
    gap: 15rpx;
    padding: 15rpx;
  }
  
  .product-image {
    height: 280rpx;
  }
}

@media screen and (max-width: 480px) {
  .page-header {
    padding: 15rpx 20rpx;
  }
  
  .page-title {
    font-size: 30rpx;
  }
  
  .search-container {
    padding: 10rpx 15rpx;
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
  
  .filter-bar {
    padding: 15rpx 0;
  }
}

@media screen and (min-width: 1024px) {
  .product-list {
    grid-template-columns: repeat(2, 1fr);
    gap: 20rpx;
    padding: 20rpx;
  }
  
  .product-image {
    height: 320rpx;
  }
  
  .product-info {
    padding: 20rpx;
  }
}

@media screen and (min-width: 1200px) {
  .product-list {
    grid-template-columns: repeat(2, 1fr);
    gap: 20rpx;
    padding: 20rpx;
  }
  
  .product-image {
    height: 350rpx;
  }
}
</style>