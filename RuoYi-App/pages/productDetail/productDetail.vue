<template>
	<view class="product-detail-container">
		<!-- 图片轮播 -->
		<view class="image-slider" v-if="productImages.length">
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

		<!-- 商品描述 -->
		<view class="product-desc">
			<text class="desc-title">商品描述</text>
			<text class="desc-content">{{ productDetail.description }}</text>
		</view>

		<!-- 底部操作栏 -->
		<view class="bottom-bar">
			<view class="bottom-left">
				<view class="icon-item" @click="goHome">
					<image src="/static/images/icon/home.svg" class="bar-icon"></image>
					<text>首页</text>
				</view>
				<view class="icon-item" @click="goToCart">
					<image src="/static/images/icon/cart.svg" class="bar-icon"></image>
					<text>购物车</text>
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
	import { getProduct } from '@/api/app/product'
	export default {
		data() {
			return {
				productId: '',
				loading: false,
				productDetail: {
					id: '',
					name: '商品详情加载中...',
					price: '0.00',
					sales: 0,
					stock: 0,
					description: '暂无商品描述'
				},
				productImages: []
			}
		},
		onLoad(options) {
			if (options && options.id) {
				this.productId = options.id
				this.loadProductDetail()
			}
		},
		methods: {
			loadProductDetail() {
				if (this.loading) return
				this.loading = true
				getProduct(this.productId)
					.then(res => {
					const product = res.data || {}
					const rawPrice = (product.salePrice != null ? product.salePrice : (product.price != null ? product.price : (product.currentPrice != null ? product.currentPrice : (product.originalPrice != null ? product.originalPrice : 0))))
					const priceNumber = typeof rawPrice === 'string' ? parseFloat(String(rawPrice).replace(/[^\d.]/g, '')) : Number(rawPrice) || 0
					this.productDetail = {
						id: product.id || product.productId || '',
						name: product.name || product.productName || '商品名称',
						price: priceNumber.toFixed(2),
						sales: product.totalSales || product.sales || 0,
						stock: product.totalStock || product.stock || 0,
						description: product.description || '暂无商品描述'
					}
					// 处理图片（支持 images/neturl、mainImage/thumb）
					const imgs = product.images || product.neturl || ''
					if (imgs) {
						this.productImages = String(imgs)
							.split(',')
							.map(s => s.trim())
							.filter(Boolean)
					} else if (product.mainImage || product.thumb) {
						this.productImages = [product.mainImage || product.thumb]
						} else {
							this.productImages = ['/static/logo.png']
						}
						uni.setNavigationBarTitle({ title: this.productDetail.name || '商品详情' })
					})
					.catch(() => {
						uni.showToast({ title: '加载商品详情失败', icon: 'none' })
					})
					.finally(() => {
						this.loading = false
					})
			},
			addToCart() {
				uni.showToast({ title: '已加入购物车', icon: 'success' })
			},
			buyNow() {
				uni.showToast({ title: '跳转下单', icon: 'none' })
			},
			goHome() {
				uni.switchTab({ url: '/pages/index' })
			},
			goToCart() {
				uni.switchTab({ url: '/pages/cart/cart' })
			}
		}
	}
</script>

<style scoped>
.product-detail-container {
	padding-bottom: 120rpx;
}

.image-slider {
	width: 100%;
	height: 600rpx;
}

.product-image {
	width: 100%;
	height: 600rpx;
}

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
	display: block;
	margin-bottom: 10rpx;
}

.product-sales {
	font-size: 26rpx;
	color: #999;
}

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
