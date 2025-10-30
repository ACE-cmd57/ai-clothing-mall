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
      <view class="filter-item" :class="{ active: sortType === 'default' }" @click="sortType = 'default'; page = 1; loadProducts();">
        综合 <text class="sort-icon">{{ sortType === 'default' ? '↓' : '' }}</text>
      </view>
      <view class="filter-item" :class="{ active: sortType === 'price' }" @click="handlePriceSort">
        价格 
        <text class="sort-icon">
          {{ sortType === 'price' ? (sortDirection === 'asc' ? '↑' : '↓') : '' }}
        </text>
      </view>
      <view class="filter-item" :class="{ active: sortType === 'sales' }" @click="sortType = 'sales'; sortDirection = 'desc'; page = 1; loadProducts();">
        销量 
        <text class="sort-icon">{{ sortType === 'sales' ? '↓' : '' }}</text>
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
          <image :src="product.image" :alt="product.title" @error="handleImageError($event, product)" class="product-img-el"></image>
          <view class="product-badge">热销</view>
        </view>
        <view class="product-info">
          <view class="product-title">{{ product.productName || product.title || product.name || '' }}</view>
          <view class="product-price">
            <text class="current-price"><text style="font-size: 10px;">到手价￥</text>{{ product.salePrice }}</text>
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
    async goBack() {
      try {
        // 尝试执行返回操作
        uni.navigateBack({
          delta: 1,
          fail: async () => {
            // 如果无法返回，则跳转到首页作为回退选项
            console.log('无法返回上一页，跳转到首页');
            await uni.switchTab({
              url: '/pages/index'
            });
          }
        });
      } catch (error) {
        console.error('返回操作失败:', error);
        // 出错时也跳转到首页
        uni.switchTab({
          url: '/pages/index'
        });
      }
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
      
      // 使用通用查询接口；若有分类ID则加入过滤参数
      if (this.categoryId) {
        queryParams.categoryId = this.categoryId;
      }
      if (this.keyword) {
        queryParams.name = this.keyword;
      }
      const apiCall = listProduct(queryParams);
      
      apiCall.then(response => {
        const { rows, total } = response;
        const newProducts = rows || [];
        
        // 处理商品数据，确保有image字段并修正图片路径
        const processedProducts = newProducts.map(prod => {
          const imageUrl = prod.mainImage || prod.thumb || '/static/logo.png';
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
  padding: 15rpx 20rpx;
  background: #fff;
  border-bottom: 1px solid #eee;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.search-box {
  display: flex;
  align-items: center;
  background: #f5f5f5;
  border-radius: 35rpx;
  padding: 0 30rpx;
  height: 70rpx;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.search-icon {
  font-size: 28rpx;
  margin-right: 15rpx;
}

.search-box input {
  flex: 1;
  height: 70rpx;
  font-size: 28rpx;
  color: #333;
  background: transparent;
  outline: none;
  border: none;
}

/* 顶部导航栏样式 */
.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx 30rpx;
  background: #FF6B6B;
  color: white;
  box-shadow: 0 2px 8px rgba(255, 107, 107, 0.2);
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
  background-color: #fff;
  border-bottom: 1px solid #eee;
  position: sticky;
  top: 0;
  z-index: 10;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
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
  top: 8px;
  right: 8px;
  background: #e44d3a;
  color: #fff;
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
  color: #333;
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
  color: #e44d3a !important;
  margin-right: 6px;
}
.original-price {
  font-size: 11px;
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
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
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
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  cursor: pointer;
}

.no-more {
  background-color: #fff;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
}

/* 响应式设计 */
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