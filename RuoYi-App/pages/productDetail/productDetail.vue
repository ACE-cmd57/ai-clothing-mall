<template>
	<view class="product-detail-page">
		<!-- 顶部导航栏 -->
		<view class="page-header">
			<view class="back-button" :class="{ 'disabled': isNavigating }" @click="goBack">
				<text class="back-icon">◁</text>
			</view>
		</view>
		<view class="product-detail-container">
		<!-- 图片轮播 -->
		<view class="image-slider" v-if="productImages.length" :style="sliderStyle">
			<swiper 
				:indicator-dots="true" 
				:indicator-color="'rgba(255, 255, 255, 0.5)'"
				:indicator-active-color="'rgba(255, 255, 255, 0.9)'"
				autoplay 
				circular
				@change="onSwiperChange">
				<swiper-item v-for="(image, index) in productImages" :key="index">
					<image 
						:src="image" 
						class="product-image" 
						@click="previewImage(index)" 
						mode="aspectFit"
						@load="onImageLoad($event, index)"
						:style="getImageStyle(index)">
					</image>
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
					<image src="/static/images/tabbar/gwc.png" class="bar-icon"></image>
					<text>购物车</text>
				</view>
			</view>
			<view class="bottom-right">
				<button class="add-cart-btn" @click="addToCart">加入购物车</button>
				<button class="buy-now-btn" @click="buyNow">立即购买</button>
			</view>
		</view>
	</view>
	</view>
</template>

<script>
	import { getProduct } from '@/api/app/product'
	import { getToken } from '@/utils/auth'
	import { setAllowLoginAccess } from '@/permission'
	import { listCart, addCart, updateCart, delCart } from '@/api/app/cart'
	import config from '@/config'
	export default {
		data() {
			return {
				productId: '',
				loading: false,
				isNavigating: false, // 是否正在导航中，防止重复点击
				currentImageIndex: 0, // 当前显示的图片索引
				imageAspects: [], // 存储每张图片的宽高比 [width/height]
				containerHeight: '100vw', // 容器高度，默认正方形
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
		computed: {
			// 计算容器的样式，根据图片比例动态调整高度
			sliderStyle() {
				return {
					height: this.containerHeight
				}
			}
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
								// 返回成功，状态会在页面销毁时重置
								console.log('返回上一页成功');
							},
							fail: (err) => {
								console.error('返回上一页失败:', err);
								// 返回失败，重置状态并跳转到首页
								this.isNavigating = false;
								uni.switchTab({
									url: '/pages/index',
									fail: () => {
										// 如果 switchTab 也失败，使用 reLaunch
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
			loadProductDetail() {
				if (this.loading) return
				this.loading = true
				getProduct(this.productId)
					.then(res => {
					const product = res.data || {}
					const rawPrice = (product.price != null ? product.price : (product.currentPrice != null ? product.currentPrice : (product.originalPrice != null ? product.originalPrice : 0)))
					const priceNumber = typeof rawPrice === 'string' ? parseFloat(String(rawPrice).replace(/[^\d.]/g, '')) : Number(rawPrice) || 0
					this.productDetail = {
						id: product.id || product.productId || '',
						name: product.name || product.productName || '商品名称',
						price: priceNumber.toFixed(2),
						sales: product.sales || product.totalSales || 0,
						stock: product.stock || product.totalStock || 0,
						description: product.description || '暂无商品描述'
					}
					// 处理图片（支持 images/neturl、mainImage/thumb）
					const imgs = product.images || product.neturl || ''
					let imageList = []
					
					if (imgs) {
						// 如果是多个图片（逗号分隔），拆分成数组
						imageList = String(imgs)
							.split(',')
							.map(s => s.trim())
							.filter(Boolean)
					} else if (product.mainImage || product.thumb) {
						// 单个图片
						imageList = [product.mainImage || product.thumb]
					} else {
						// 没有图片，使用默认占位图
						imageList = ['/static/logo.png']
					}
					
					/**
					 * 处理图片路径：支持多种路径类型
					 * 1. http:// 或 https:// 开头的完整URL - 直接使用（支持外部图片、CDN等）
					 * 2. /profile/ 路径 - 后端上传的文件，需要拼接baseUrl
					 * 3. /static/ 路径 - 前端静态资源，uni-app自动处理
					 * 4. 相对路径 - 添加/前缀
					 */
					// 初始化图片比例数组
					this.imageAspects = new Array(imageList.length).fill(1)
					
					this.productImages = imageList.map(imgUrl => {
						if (!imgUrl || String(imgUrl).trim() === '' || String(imgUrl).trim() === 'null') {
							return '/static/logo.png'
						}
						
						let processedUrl = String(imgUrl).trim()
						
						// 1. 如果是完整URL（http:// 或 https://），直接使用，支持外部图片服务器
						if (processedUrl.startsWith('http://') || processedUrl.startsWith('https://')) {
							// 保持原样，直接使用完整URL（支持CDN、外部图片等）
							// 示例：https://cdn.example.com/images/product.jpg
							return processedUrl
						}
						// 2. 如果是 /profile/ 路径（后端上传的文件），需要拼接baseUrl
						else if (processedUrl.startsWith('/profile/')) {
							const baseUrl = config.baseUrl || 'http://localhost:8080'
							return baseUrl + processedUrl
							// 示例：/profile/upload/2025/tshirt.jpg -> http://localhost:8080/profile/upload/2025/tshirt.jpg
						}
						// 3. 如果是 /static/ 路径（前端静态资源），保持原样
						else if (processedUrl.startsWith('/static/')) {
							// 保持原样，uni-app会自动处理前端静态资源
							return processedUrl
						}
						// 4. 如果是相对路径，添加/前缀
						else if (!processedUrl.startsWith('/')) {
							return '/' + processedUrl
						}
						// 其他情况保持原样
						return processedUrl
					})
					
					// 设置页面标题
					uni.setNavigationBarTitle({ title: this.productDetail.name || '商品详情' })
					
					// 如果有图片，等待第一张图片加载后更新容器高度
					if (this.productImages.length > 0) {
						// 默认先设置为正方形
						this.containerHeight = '100vw'
						// 使用 nextTick 确保DOM更新后再获取图片信息
						this.$nextTick(() => {
							// 可以尝试获取第一张图片的信息
							this.tryGetImageInfo(0)
						})
					}
					})
					.catch(() => {
						uni.showToast({ title: '加载商品详情失败', icon: 'none' })
					})
					.finally(() => {
						this.loading = false
					})
			},
			addToCart() {
				// 检查用户是否已登录
				if (!getToken()) {
					// 未登录，保存当前操作并引导到登录页面
					uni.setStorageSync('pendingAction', {
						type: 'addToCart',
						product: {
							id: this.productDetail.id,
							name: this.productDetail.name,
							price: this.productDetail.price,
							image: this.productImages[0] || '/static/logo.png'
						},
						fromPage: '/pages/productDetail/productDetail',
						productId: this.productId,
						timestamp: new Date().toISOString()
					});
					
					// 显示提示信息
					uni.showToast({
						title: '请先登录',
						icon: 'none',
						duration: 2000
					});
					
					// 设置登录授权标志并跳转到登录页
					setTimeout(() => {
						setAllowLoginAccess(true);
						uni.navigateTo({
							url: '/pages/login',
							animationType: 'slide-in-bottom',
							animationDuration: 300
						});
					}, 500);
					
					return;
				}
				
				// 已登录，执行添加到购物车操作
				uni.showLoading({
					title: '添加中...',
					mask: true
				});
				
				// 构造购物车数据(匹配后端 AppMallCart 实体)
				const price = parseFloat(this.productDetail.price) || 0;
				const count = 1; // 默认数量为1
				const cartData = {
					productId: this.productDetail.id,
					skuId: null, // 如果没有SKU可以为null
					count: count,
					price: price,
					amount: price * count
				};
				
				// 调用添加购物车API
				addCart(cartData).then(res => {
					uni.hideLoading();
					if (res.code === 200) {
						uni.showToast({ 
							title: '已加入购物车', 
							icon: 'success',
							duration: 1500
						});
						console.log('添加到购物车成功:', cartData);
					} else {
						uni.showToast({
							title: res.msg || '加入购物车失败',
							icon: 'none',
							duration: 2000
						});
					}
				}).catch(err => {
					uni.hideLoading();
					console.error('添加购物车失败:', err);
					
					// 根据错误类型显示不同提示
					let errorMsg = '加入购物车失败';
					if (err.code === 401 || err.code === 403) {
						errorMsg = '登录已过期,请重新登录';
					} else if (err.msg) {
						errorMsg = err.msg;
					}
					
					uni.showToast({
						title: errorMsg,
						icon: 'none',
						duration: 2000
					});
				});
			},
			buyNow() {
				// 检查用户是否已登录
				if (!getToken()) {
					// 未登录，保存当前操作并引导到登录页面
					uni.setStorageSync('pendingAction', {
						type: 'checkout',
						product: {
							id: this.productDetail.id,
							name: this.productDetail.name,
							price: this.productDetail.price,
							image: this.productImages[0] || '/static/logo.png'
						},
						fromPage: '/pages/productDetail/productDetail',
						productId: this.productId,
						timestamp: new Date().toISOString()
					});
					
					// 显示提示信息
					uni.showToast({
						title: '请先登录',
						icon: 'none',
						duration: 2000
					});
					
					// 设置登录授权标志并跳转到登录页
					setTimeout(() => {
						setAllowLoginAccess(true);
						uni.navigateTo({
							url: '/pages/login',
							animationType: 'slide-in-bottom',
							animationDuration: 300
						});
					}, 500);
					
					return;
				}
				
				// 已登录，执行立即购买操作
				// 跳转到订单确认页面
				uni.navigateTo({
					url: `/pages/order/confirm?productId=${this.productDetail.id}&count=1`
				});
			},
			goHome() {
				uni.switchTab({ url: '/pages/index' })
			},
			goToCart() {
				uni.switchTab({ url: '/pages/cart/cart' })
			},
			
			// 轮播图切换时更新当前图片索引
			onSwiperChange(e) {
				this.currentImageIndex = e.detail.current
				// 切换图片时，根据当前图片比例调整容器高度
				this.updateContainerHeight()
			},
			
			// 图片加载完成时获取图片尺寸
			onImageLoad(e, index) {
				// uni-app 的 @load 事件返回 width 和 height
				const width = e.detail.width
				const height = e.detail.height
				
				if (width && height && width > 0 && height > 0) {
					// 计算宽高比（宽/高）
					const aspect = width / height
					// 确保数组长度足够
					while (this.imageAspects.length <= index) {
						this.imageAspects.push(1) // 默认正方形
					}
					this.imageAspects[index] = aspect
					
					// 更新容器高度（使用当前显示的图片比例）
					if (index === this.currentImageIndex || (index === 0 && this.currentImageIndex === 0)) {
						this.updateContainerHeight()
					}
				}
			},
			
			// 尝试通过 uni.getImageInfo 获取图片信息（备用方案）
			async tryGetImageInfo(index) {
				if (index >= this.productImages.length) return
				
				try {
					const res = await uni.getImageInfo({
						src: this.productImages[index]
					})
					
					if (res.width && res.height) {
						const aspect = res.width / res.height
						if (this.imageAspects.length <= index) {
							while (this.imageAspects.length <= index) {
								this.imageAspects.push(1)
							}
						}
						this.imageAspects[index] = aspect
						
						// 如果是第一张图片或当前显示的图片，更新容器
						if (index === this.currentImageIndex || (index === 0 && this.currentImageIndex === 0)) {
							this.updateContainerHeight()
						}
					}
				} catch (err) {
					console.warn('获取图片信息失败:', err)
				}
			},
			
			// 更新容器高度，根据当前图片的宽高比
			updateContainerHeight() {
				if (this.imageAspects.length === 0 || this.productImages.length === 0) {
					this.containerHeight = '100vw' // 默认正方形
					return
				}
				
				const currentAspect = this.imageAspects[this.currentImageIndex] || this.imageAspects[0] || 1
				
				// 获取屏幕宽度（单位：px）
				const systemInfo = uni.getSystemInfoSync()
				const screenWidth = systemInfo.windowWidth || 375 // 默认值
				
				// 计算容器高度：高度 = 宽度 / 宽高比
				// 使用 vw 单位，这样更灵活
				const heightVw = 100 / currentAspect
				
				this.containerHeight = `${heightVw}vw`
			},
			
			// 获取图片样式（确保图片完整显示并充满容器）
			getImageStyle(index) {
				return {
					width: '100%',
					height: '100%',
					objectFit: 'contain' // 完整显示图片，保持比例
				}
			},
			
			// 预览图片
			previewImage(index) {
				// 使用传入的索引，如果没有传入则使用当前显示的图片索引
				const currentIndex = index !== undefined ? index : this.currentImageIndex
				
				// 调用uni-app的图片预览API
				uni.previewImage({
					urls: this.productImages, // 图片地址列表
					current: currentIndex, // 当前显示的图片索引
					longPressActions: {
						itemList: ['保存图片'],
						success: (data) => {
							// 保存图片功能
							if (data.tapIndex === 0) {
								uni.saveImageToPhotosAlbum({
									filePath: this.productImages[currentIndex],
									success: () => {
										uni.showToast({
											title: '保存成功',
											icon: 'success'
										})
									},
									fail: (err) => {
										console.error('保存图片失败:', err)
										uni.showToast({
											title: '保存失败',
											icon: 'none'
										})
									}
								})
							}
						}
					}
				})
			}
		}
	}
</script>

<style scoped>
.product-detail-page {
	min-height: 100vh;
	background-color: #f5f5f5;
}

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

.product-detail-container {
	padding-bottom: 120rpx;
}

.image-slider {
	width: 100%;
	position: relative;
	overflow: hidden;
	background: #f5f5f5;
	transition: height 0.3s ease; /* 高度变化时平滑过渡 */
}

.image-slider swiper {
	width: 100%;
	height: 100%;
}

.product-image {
	width: 100%;
	height: 100%;
	object-fit: contain; /* 完整显示图片，保持比例并充满容器 */
	background: #fff;
	cursor: pointer; /* 显示可点击样式 */
}

/* 轮播指示点样式 - 确保在图片底部 */
.image-slider /deep/ .uni-swiper-dots,
.image-slider >>> .uni-swiper-dots {
	bottom: 20rpx !important;
	left: 0 !important;
	right: 0 !important;
	display: flex !important;
	justify-content: center !important;
	align-items: center !important;
	z-index: 10 !important;
	position: absolute !important;
}

.image-slider /deep/ .uni-swiper-dot,
.image-slider >>> .uni-swiper-dot {
	width: 16rpx !important;
	height: 16rpx !important;
	border-radius: 50% !important;
	margin: 0 8rpx !important;
	transition: all 0.3s !important;
}

.image-slider /deep/ .uni-swiper-dot-active,
.image-slider >>> .uni-swiper-dot-active {
	width: 32rpx !important;
	height: 16rpx !important;
	border-radius: 8rpx !important;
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
