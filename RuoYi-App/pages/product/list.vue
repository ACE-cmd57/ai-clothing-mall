<template>
  <view class="product-list-container">
    <!-- 顶部导航栏 -->
    <view class="page-header">
      <view class="back-button" :class="{ 'disabled': isNavigating }" @click="goBack">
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
      <view class="filter-item" :class="{ active: sortType === 'default' }" @click="handleSort('default')">
        综合 <text class="sort-icon">{{ sortType === 'default' ? '↓' : '' }}</text>
      </view>
      <view class="filter-item" :class="{ active: sortType === 'price' }" @click="handlePriceSort">
        价格 
        <text class="sort-icon">
          {{ sortType === 'price' ? (sortDirection === 'asc' ? '↑' : '↓') : '' }}
        </text>
      </view>
      <view class="filter-item" :class="{ active: sortType === 'sales' }" @click="handleSort('sales')">
        销量 
        <text class="sort-icon">{{ sortType === 'sales' ? (sortDirection === 'desc' ? '↓' : '↑') : '' }}</text>
      </view>
      <view class="filter-item" :class="{ active: sortType === 'newest' }" @click="handleSort('newest')">
        新品 
        <text class="sort-icon">{{ sortType === 'newest' ? (sortDirection === 'desc' ? '↓' : '↑') : '' }}</text>
      </view>
    </view>
    
    <!-- 价格筛选面板 -->
    <view v-if="showPriceFilter" class="price-filter-panel">
      <view class="price-inputs">
        <input 
          type="number" 
          placeholder="最低价格" 
          v-model="filterOptions.minPrice" 
          class="price-input"
        />
        <text class="price-separator">-</text>
        <input 
          type="number" 
          placeholder="最高价格" 
          v-model="filterOptions.maxPrice" 
          class="price-input"
        />
      </view>
      <view class="price-actions">
        <button class="reset-btn" @click="resetPriceFilter">重置</button>
        <button class="apply-btn" @click="applyPriceFilter">确定</button>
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
      showPriceFilter: false,
      activeFilter: 'all',
      sortType: 'default',
      sortDirection: 'desc',
      filterOptions: {
        colors: [],
        sizes: [],
        minPrice: '',
        maxPrice: ''
      },
      // 原始商品列表（未筛选的）
      rawProductList: []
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
      // 如果正在导航中，忽略本次点击
      if (this.isNavigating) {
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
            fail: (err) => {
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
      this.keyword = this.searchQuery.trim();
      this.page = 1;
      this.rawProductList = [];
      this.productList = [];
      this.loadProducts();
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
      
      // 尝试传递排序参数（如果后端支持）
      if (this.sortType !== 'default') {
        queryParams.sortType = this.sortType;
        queryParams.sortDirection = this.sortDirection;
      }
      
      const apiCall = listProduct(queryParams);
      
      apiCall.then(response => {
        const { rows, total } = response;
        const newProducts = rows || [];
        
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
          this.rawProductList = processedProducts;
        } else {
          this.rawProductList = [...this.rawProductList, ...processedProducts];
        }
        
        this.total = total || 0;
        // 判断是否还有更多数据
        this.hasMore = this.rawProductList.length < this.total;
        
        // 应用筛选和排序
        this.applyFilters();
        
        this.loading = false;
      }).catch(error => {
        this.loading = false;
        
        // 判断是否是认证错误（401）
        if (error === '无效的会话，或者会话已过期，请重新登录。' || 
            (error.response && error.response.status === 401)) {
          // 匿名访问失败，静默处理，不提示登录
          // 显示空列表而不是错误提示
          this.rawProductList = [];
          this.productList = [];
          this.hasMore = false;
        } else {
          // 其他错误显示通用提示
          uni.showToast({
            title: '加载商品失败，请重试',
            icon: 'none',
            duration: 2000
          });
          
          // 如果第一页加载失败，显示空状态
          if (this.page === 1) {
            this.rawProductList = [];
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
      // 如果有价格筛选，不支持加载更多（需要重新查询）
      if (this.filterOptions.minPrice || this.filterOptions.maxPrice) {
        uni.showToast({
          title: '筛选状态下请先重置筛选条件',
          icon: 'none'
        });
        return;
      }
      
      if (this.hasMore && !this.loading) {
        this.page++;
        this.loadProducts();
      }
    },
    
    // 处理排序
    handleSort(type) {
      if (this.sortType === type) {
        // 同一类型切换排序方向
        this.sortDirection = this.sortDirection === 'asc' ? 'desc' : 'asc';
      } else {
        // 切换排序类型
        this.sortType = type;
        if (type === 'sales' || type === 'newest') {
          this.sortDirection = 'desc';
        } else {
          this.sortDirection = 'asc';
        }
      }
      this.page = 1;
      this.rawProductList = [];
      this.loadProducts();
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
      this.rawProductList = [];
      this.loadProducts();
    },
    
    // 切换价格筛选面板
    togglePriceFilter() {
      this.showPriceFilter = !this.showPriceFilter;
    },
    
    // 重置价格筛选
    resetPriceFilter() {
      this.filterOptions.minPrice = '';
      this.filterOptions.maxPrice = '';
      this.applyFilters();
    },
    
    // 应用价格筛选
    applyPriceFilter() {
      this.showPriceFilter = false;
      this.applyFilters();
    },
    
    // 提取商品价格数值
    extractPrice(product) {
      // 优先使用 salePrice 字段（可能是数字或格式化字符串）
      if (product.salePrice != null) {
        if (typeof product.salePrice === 'number') {
          return product.salePrice;
        }
        // 如果是字符串，提取数字部分
        const priceStr = String(product.salePrice).replace(/[^\d.]/g, '');
        const price = parseFloat(priceStr);
        if (!isNaN(price)) {
          return price;
        }
      }
      // 尝试从其他字段获取价格
      if (product.price != null) {
        if (typeof product.price === 'number') {
          return product.price;
        }
        const priceStr = String(product.price).replace(/[^\d.]/g, '');
        const price = parseFloat(priceStr);
        if (!isNaN(price)) {
          return price;
        }
      }
      return 0;
    },
    
    // 应用所有筛选和排序
    applyFilters() {
      let filtered = [...this.rawProductList];
      
      // 1. 价格范围筛选
      if (this.filterOptions.minPrice || this.filterOptions.maxPrice) {
        filtered = filtered.filter(product => {
          const price = this.extractPrice(product);
          const min = this.filterOptions.minPrice ? parseFloat(this.filterOptions.minPrice) : 0;
          const max = this.filterOptions.maxPrice ? parseFloat(this.filterOptions.maxPrice) : Infinity;
          return price >= min && price <= max;
        });
      }
      
      // 2. 排序
      filtered.sort((a, b) => {
        let compareValue = 0;
        
        if (this.sortType === 'price') {
          // 按价格排序
          const priceA = this.extractPrice(a);
          const priceB = this.extractPrice(b);
          compareValue = priceA - priceB;
        } else if (this.sortType === 'sales') {
          // 按销量排序
          const salesA = parseFloat(a.totalSales) || 0;
          const salesB = parseFloat(b.totalSales) || 0;
          compareValue = salesA - salesB;
        } else if (this.sortType === 'newest') {
          // 按创建时间排序
          const timeA = new Date(a.createTime || 0).getTime();
          const timeB = new Date(b.createTime || 0).getTime();
          compareValue = timeA - timeB;
        } else {
          // 综合排序（默认）：按创建时间倒序
          const timeA = new Date(a.createTime || 0).getTime();
          const timeB = new Date(b.createTime || 0).getTime();
          compareValue = timeB - timeA; // 默认降序
        }
        
        // 根据排序方向返回结果
        return this.sortDirection === 'asc' ? compareValue : -compareValue;
      });
      
      this.productList = filtered;
    },
    
    // 跳转到商品详情
    goToProductDetail(productId) {
      uni.navigateTo({
        url: `/pages/productDetail/productDetail?id=${productId}`
      });
    },
    
    // 处理图片加载失败
    handleImageError(event, product) {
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
  border-bottom: 2rpx solid #eee;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.05);
}

.search-box {
  display: flex;
  align-items: center;
  background: #f5f5f5;
  border-radius: 35rpx;
  padding: 0 30rpx;
  height: 70rpx;
  box-shadow: 0 2rpx 6rpx rgba(0, 0, 0, 0.05);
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
  box-shadow: 0 4rpx 16rpx rgba(255, 107, 107, 0.2);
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
  transition: opacity 0.3s;
}

.back-button.disabled {
  opacity: 0.5;
  pointer-events: none;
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

.sort-icon,
.filter-icon {
  margin-left: 8rpx;
  font-size: 24rpx;
}

/* 价格筛选面板 */
.price-filter-panel {
  padding: 20rpx 30rpx;
  background: #f9f9f9;
  border-top: 1rpx solid #eee;
  border-bottom: 2rpx solid #eee;
}

.price-inputs {
  display: flex;
  align-items: center;
  gap: 20rpx;
  margin-bottom: 20rpx;
}

.price-input {
  flex: 1;
  padding: 15rpx 20rpx;
  background: #fff;
  border: 1rpx solid #ddd;
  border-radius: 8rpx;
  font-size: 26rpx;
}

.price-separator {
  font-size: 28rpx;
  color: #666;
}

.price-actions {
  display: flex;
  gap: 20rpx;
}

.price-actions button {
  flex: 1;
  padding: 20rpx;
  border-radius: 8rpx;
  font-size: 28rpx;
  border: none;
}

.reset-btn {
  background: #f5f5f5;
  color: #666;
}

.apply-btn {
  background: #FF6B6B;
  color: #fff;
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
  width: 100%;
  height: 0;
  padding-bottom: 100%; /* 保持正方形比例 */
  overflow: hidden;
  background: #f5f5f5;
}
.product-img-el {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover; /* 充满容器显示，保持图片比例 */
  transition: transform 0.5s;
  background: #fff;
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
    padding-bottom: 100%; /* 保持正方形比例 */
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