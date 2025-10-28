<template>
  <view class="product-detail-container">
    <!-- 商品图片轮播 -->
    <view class="image-slider">
      <swiper :indicator-dots="true" autoplay circular>
        <swiper-item v-for="(image, index) in productImages" :key="index">
          <image :src="image" class="product-image"></image>
        </swiper-item>
      </swiper>
    </view>
    
    <!-- 商品信息 -->
    <view class="product-info">
      <text class="product-price">¥{{ productDetail.price }}</text>
      <text class="product-name">{{ productDetail.name }}</text>
      <text class="product-sales">销量 {{ productDetail.sales }} | 库存 {{ productDetail.stock }}</text>
    </view>
    
    <!-- 商品规格选择 -->
    <view class="spec-section">
      <view class="spec-item">
        <text class="spec-label">颜色</text>
        <view class="spec-options">
          <view 
            v-for="color in productDetail.colors" 
            :key="color"
            class="spec-option"
            :class="{ active: selectedColor === color }"
            @click="selectedColor = color"
          >
            {{ color }}
          </view>
        </view>
      </view>
      
      <view class="spec-item">
        <text class="spec-label">尺码</text>
        <view class="spec-options">
          <view 
            v-for="size in productDetail.sizes" 
            :key="size"
            class="spec-option"
            :class="{ active: selectedSize === size }"
            @click="selectedSize = size"
          >
            {{ size }}
          </view>
        </view>
      </view>
    </view>
    
    <!-- 商品描述 -->
    <view class="product-desc">
      <text class="desc-title">商品描述</text>
      <text class="desc-content">{{ productDetail.description }}</text>
    </view>
    
    <!-- 底部操作栏 -->
    <view class="bottom-bar">
      <view class="bottom-left">
        <view class="icon-item">
          <image src="/static/images/icon/home.svg" class="bar-icon"></image>
          <text>首页</text>
        </view>
        <view class="icon-item" @click="goToCart">
          <image src="/static/images/icon/cart.svg" class="bar-icon"></image>
          <text>购物车</text>
        </view>
        <view class="icon-item" @click="goToMine">
          <image src="/static/images/icon/user.svg" class="bar-icon"></image>
          <text>我的</text>
        </view>
      </view>
      <view class="bottom-right">
        <button class="add-cart-btn" @click="addToCart">加入购物车</button>
        <button class="buy-now-btn" @click="buyNow">立即购买</button>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      productId: '',
      selectedColor: '',
      selectedSize: '',
      productDetail: {
        id: '',
        name: '商品详情加载中...',
        price: '0.00',
        sales: 0,
        stock: 0,
        description: '暂无商品描述',
        colors: [],
        sizes: []
      },
      productImages: [
        '/static/images/products/product1.svg',
        '/static/images/products/product2.svg',
        '/static/images/products/product3.svg'
      ]
    };
  },
  
  onLoad(options) {
    if (options.id) {
      this.productId = options.id;
      this.loadProductDetail();
    }
  },
  
  methods: {
    // 加载商品详情
    loadProductDetail() {
      // 模拟API请求延迟
      setTimeout(() => {
        // 模拟商品详情数据
        this.productDetail = {
          id: this.productId,
          name: '高品质时尚单品，舒适透气面料，简约大气设计，适合各种场合穿着',
          price: (Math.random() * 900 + 100).toFixed(2),
          sales: Math.floor(Math.random() * 1000),
          stock: Math.floor(Math.random() * 500),
          description: '本商品采用优质面料制作，舒适透气，手感柔软。简约时尚的设计风格，适合日常穿着和各种场合。精心的剪裁工艺，确保穿着效果完美。多种尺码可选，满足不同身材需求。',
          colors: ['红色', '蓝色', '白色'],
          sizes: ['S', 'M', 'L', 'XL']
        };
        
        // 默认选择第一个颜色和尺码
        if (this.productDetail.colors.length > 0) {
          this.selectedColor = this.productDetail.colors[0];
        }
        if (this.productDetail.sizes.length > 0) {
          this.selectedSize = this.productDetail.sizes[0];
        }
        
        // 设置页面标题
        uni.setNavigationBarTitle({
          title: '商品详情'
        });
      }, 500);
    },
    
    // 加入购物车
    addToCart() {
      if (!this.selectedColor || !this.selectedSize) {
        uni.showToast({
          title: '请选择规格',
          icon: 'none'
        });
        return;
      }
      
      uni.showToast({
        title: '已加入购物车',
        icon: 'success'
      });
    },
    
    // 立即购买
    buyNow() {
      if (!this.selectedColor || !this.selectedSize) {
        uni.showToast({
          title: '请选择规格',
          icon: 'none'
        });
        return;
      }
      
      uni.navigateTo({
        url: '/pages/order/confirm'
      });
    },
    
    // 跳转到购物车
    goToCart() {
      uni.switchTab({
        url: '/pages/cart/cart'
      });
    },
    
    // 跳转到个人中心
    goToMine() {
      uni.switchTab({
        url: '/pages/mine/index'
      });
    }
  }
};
</script>

<style scoped>
.product-detail-container {
  padding-bottom: 120rpx;
}

/* 图片轮播样式 */
.image-slider {
  width: 100%;
  height: 600rpx;
}

.product-image {
  width: 100%;
  height: 600rpx;
}

/* 商品信息样式 */
.product-info {
  padding: 30rpx;
  background-color: #fff;
  margin-bottom: 20rpx;
}

.product-price {
  font-size: 40rpx;
  color: #ff6600;
  font-weight: bold;
  display: block;
  margin-bottom: 15rpx;
}

.product-name {
  font-size: 32rpx;
  color: #333;
  line-height: 48rpx;
  margin-bottom: 15rpx;
  display: block;
}

.product-sales {
  font-size: 26rpx;
  color: #999;
}

/* 商品规格选择样式 */
.spec-section {
  padding: 30rpx;
  background-color: #fff;
  margin-bottom: 20rpx;
}

.spec-item {
  display: flex;
  margin-bottom: 20rpx;
}

.spec-item:last-child {
  margin-bottom: 0;
}

.spec-label {
  font-size: 28rpx;
  color: #666;
  width: 100rpx;
  display: flex;
  align-items: center;
}

.spec-options {
  flex: 1;
  display: flex;
  flex-wrap: wrap;
}

.spec-option {
  font-size: 26rpx;
  color: #666;
  padding: 8rpx 20rpx;
  border: 1rpx solid #ddd;
  border-radius: 6rpx;
  margin-right: 20rpx;
  margin-bottom: 10rpx;
}

.spec-option.active {
  color: #ff6600;
  border-color: #ff6600;
  background-color: #fff9f5;
}

/* 商品描述样式 */
.product-desc {
  padding: 30rpx;
  background-color: #fff;
}

.desc-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 20rpx;
  display: block;
}

.desc-content {
  font-size: 28rpx;
  color: #666;
  line-height: 48rpx;
}

/* 底部操作栏样式 */
.bottom-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 120rpx;
  background-color: #fff;
  border-top: 1rpx solid #f0f0f0;
  display: flex;
  align-items: center;
  padding: 0 20rpx;
  z-index: 100;
}

.bottom-left {
  display: flex;
  align-items: center;
  width: 30%;
}

.icon-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-right: 30rpx;
}

.bar-icon {
  width: 40rpx;
  height: 40rpx;
  margin-bottom: 10rpx;
}

.bottom-right {
  display: flex;
  align-items: center;
  width: 70%;
  justify-content: flex-end;
}

.add-cart-btn,
.buy-now-btn {
  height: 80rpx;
  line-height: 80rpx;
  padding: 0 30rpx;
  margin-left: 20rpx;
  font-size: 28rpx;
  border-radius: 40rpx;
  border: none;
}

.add-cart-btn {
  background-color: #ff9500;
  color: #fff;
}

.buy-now-btn {
  background-color: #ff6600;
  color: #fff;
}
</style>