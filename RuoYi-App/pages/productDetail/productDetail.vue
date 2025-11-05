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
		<view class="image-slider" v-if="productImages.length">
			<swiper 
				:indicator-dots="true" 
				:indicator-color="'rgba(255, 255, 255, 0.5)'"
				:indicator-active-color="'rgba(255, 255, 255, 0.9)'"
				autoplay 
				circular>
				<swiper-item v-for="(image, index) in productImages" :key="index">
					<image :src="image" class="product-image" @click="previewImages(index)" mode="scaleToFill"></image>
				</swiper-item>
			</swiper>
		</view>

		<!-- 商品信息 -->
		<view class="product-info">
			<text class="product-price">¥{{ selectedSku ? (selectedSku.salePrice || selectedSku.price || productDetail.price) : productDetail.price }}</text>
			<text class="product-name">{{ productDetail.name }}</text>
			<text class="product-sales">库存 {{ selectedSku ? (selectedSku.stock || 0) : productDetail.stock }}</text>
			
			<!-- 规格信息展示 -->
			<view class="specs-display" v-if="skuList.length > 0" @click="openSkuSelector">
				<scroll-view scroll-x class="specs-scroll">
					<view class="specs-list">
						<view 
							v-for="(spec, index) in displaySpecs" 
							:key="index"
							class="spec-item"
							:class="{ 'spec-item-selected': isSpecSelected(spec.key) }"
						>
							<text class="spec-value">{{ spec.value }}</text>
							<text class="spec-label">{{ spec.label }}</text>
						</view>
					</view>
				</scroll-view>
				<text class="specs-arrow">></text>
			</view>
		</view>

		<!-- 商品描述 -->
		<view class="product-desc">
			<text class="desc-title">商品描述</text>
			<text class="desc-content">{{ productDetail.description }}</text>
		</view>

		<!-- SKU选择器弹窗 -->
				<view class="sku-popup" v-if="showSkuSelector" @click="closeSkuSelector">
			<view class="sku-popup-content" @click.stop>
				<view class="sku-popup-header">
					<image :src="productImages[0] || '/static/logo.png'" class="sku-product-image" mode="scaleToFill"></image>
					<view class="sku-product-info">
						<text class="sku-product-price">¥{{ tempSelectedSku ? (tempSelectedSku.salePrice || tempSelectedSku.price || productDetail.price) : productDetail.price }}</text>
						<text class="sku-product-stock">库存：{{ tempSelectedSku ? (tempSelectedSku.stock || 0) : productDetail.stock }}</text>
					</view>
					<view class="sku-close" @click="closeSkuSelector">×</view>
				</view>
				
				<scroll-view scroll-y class="sku-popup-body">
					<!-- 颜色选择 -->
					<view class="sku-option" v-if="availableColors.length > 0">
						<text class="sku-option-title">颜色</text>
						<view class="sku-option-list">
							<view 
								v-for="(color, index) in availableColors" 
								:key="index"
								class="sku-option-item"
								:class="{ 'active': tempSelectedColor === color.value }"
								@click="tempSelectColor(color.value)">
								{{ color.label }}
							</view>
						</view>
					</view>
					
					<!-- 尺码选择 -->
					<view class="sku-option" v-if="availableSizes.length > 0">
						<text class="sku-option-title">尺码</text>
						<view class="sku-option-list">
							<view 
								v-for="(size, index) in availableSizes" 
								:key="index"
								class="sku-option-item"
								:class="{ 
									'active': tempSelectedSize === size.value,
									'disabled': !isTempSizeAvailable(size.value)
								}"
								@click="tempSelectSize(size.value)">
								{{ size.label }}
							</view>
						</view>
					</view>
					
					<!-- 购买数量 -->
					<view class="sku-option">
						<text class="sku-option-title">数量</text>
						<view class="quantity-selector">
							<view class="quantity-btn" @click="tempDecreaseQuantity">-</view>
							<input class="quantity-input" type="number" v-model.number="tempQuantity" @blur="tempUpdateQuantity" />
							<view class="quantity-btn" @click="tempIncreaseQuantity">+</view>
						</view>
					</view>
				</scroll-view>
				
				<view class="sku-popup-footer">
					<button class="sku-confirm-btn" @click="confirmSku" :disabled="!checkTempAllSpecsSelected() || !tempSelectedSku">
						{{ currentAction === 'buyNow' ? '立即购买' : '确定' }}
					</button>
				</view>
			</view>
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
				<view class="icon-item" @click="goToAITryOn">
					<image src="/static/images/icon/ai-try.svg" class="bar-icon"></image>
					<text>AI试衣</text>
				</view>
			</view>
			<view class="bottom-right">
				<button class="add-cart-btn" @click.stop="addToCart">加入购物车</button>
				<button class="buy-now-btn" @click.stop="buyNow">立即购买</button>
			</view>
		</view>
	</view>
	</view>
</template>

<script>
	import { getProduct } from '@/api/app/product'
	import { listSku } from '@/api/app/sku'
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
				productDetail: {
					id: '',
				name: '商品详情加载中...',
				price: '0.00',
				stock: 0,
				description: '暂无商品描述'
				},
				productImages: [],
				// SKU相关
				skuList: [], // 商品SKU列表
				showSkuSelector: false, // 是否显示SKU选择器
				selectedSku: null, // 选中的SKU（持久化，用于展示）
				selectedColor: null, // 选中的颜色（持久化，用于展示）
				selectedSize: null, // 选中的尺码（持久化，用于展示）
				tempSelectedColor: null, // 临时选中的颜色（仅在弹窗内使用）
				tempSelectedSize: null, // 临时选中的尺码（仅在弹窗内使用）
				tempSelectedSku: null, // 临时选中的SKU（仅在弹窗内使用）
				availableColors: [], // 可用的颜色列表
				availableSizes: [], // 可用的尺码列表
				quantity: 1, // 购买数量
				tempQuantity: 1, // 临时购买数量（仅在弹窗内使用）
				currentAction: null, // 当前操作类型：'addToCart' 或 'buyNow'
				displaySpecs: [] // 展示的规格信息列表
			}
		},
		onLoad(options) {
			// 检查登录状态（防止通过其他方式直接访问，如分享链接、小程序码等）
			if (!this.checkLogin()) {
				return
			}
			
			if (options && options.id) {
				this.productId = options.id
				this.loadProductDetail()
			}
		},
		onShow() {
			// 页面显示时也检查登录状态（处理从登录页返回或其他情况）
			if (!this.checkLogin()) {
				return
			}
			
			// 如果已经加载过商品ID，但商品详情为空，重新加载
			if (this.productId && (!this.productDetail || !this.productDetail.id)) {
				this.loadProductDetail()
			}
		},
		methods: {
			// 检查登录状态
			checkLogin() {
				if (!getToken()) {
					uni.showToast({
						title: '请先登录',
						icon: 'none',
						duration: 1500
					})
					setTimeout(() => {
						// 保存当前页面路径，登录后可以返回
						const pages = getCurrentPages()
						const currentPage = pages[pages.length - 1]
						const currentRoute = '/' + currentPage.route
						const currentOptions = currentPage.options || {}
						
						// 保存商品ID，登录后可以重新加载
						if (currentOptions.id) {
							uni.setStorageSync('pendingProductDetail', {
								productId: currentOptions.id,
								fromPage: currentRoute
							})
						}
						
						// 设置登录授权标志
						setAllowLoginAccess(true)
						
						// 跳转到登录页面
						uni.reLaunch({
							url: '/pages/login'
						})
					}, 1500)
					return false
				}
				return true
			},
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
						uni.setNavigationBarTitle({ title: this.productDetail.name || '商品详情' })
						
						// 加载商品SKU列表
						this.loadProductSkuList()
					})
					.catch(() => {
						uni.showToast({ title: '加载商品详情失败', icon: 'none' })
					})
					.finally(() => {
						this.loading = false
					})
			},
			// 加载商品SKU列表
			loadProductSkuList() {
				listSku({ productId: this.productId, status: 1 })
					.then(res => {
						console.log('SKU列表API响应:', res)
						if (res && res.code === 200 && res.rows) {
							this.skuList = res.rows.filter(sku => sku.status === 1) // 只显示启用的SKU
							console.log('加载到的SKU列表:', this.skuList)
							this.processSkuOptions()
							
							// 如果只有一个SKU，自动选中
							if (this.skuList.length === 1) {
								const firstSku = this.skuList[0]
								this.selectedSku = firstSku
								
								// 解析SKU的规格信息
								let specInfo = {}
								if (firstSku.specInfo) {
									try {
										specInfo = typeof firstSku.specInfo === 'string' ? JSON.parse(firstSku.specInfo) : firstSku.specInfo
									} catch (e) {
										console.error('解析SKU规格信息失败:', e)
									}
								}
								this.selectedColor = specInfo.color || firstSku.color
								this.selectedSize = specInfo.size || firstSku.size
								console.log('自动选中SKU:', this.selectedSku)
							}
						} else if (res && res.code !== 200) {
							console.warn('SKU列表API返回错误:', res.msg || res.message)
						}
					})
					.catch(err => {
						console.error('加载SKU列表失败:', err)
						// 如果加载SKU失败，不影响商品详情页的显示，只是没有SKU选择功能
					})
			},
			// 处理SKU选项（提取颜色和尺码）
			processSkuOptions() {
				const colorSet = new Set()
				const sizeSet = new Set()
				const specMap = new Map() // 用于存储所有规格维度的第一个值
				
				// 规格名称映射（中文显示名称）
				const specLabelMap = {
					color: '颜色',
					size: '尺码',
					storage: '存储',
					memory: '内存',
					thickness: '厚度',
					fit: '版型',
					style: '风格',
					downContent: '含绒量',
					down_content: '含绒量',
					'含绒量': '含绒量',
					'厚度': '厚度',
					'版型': '版型',
					'风格': '风格'
				}
				
				this.skuList.forEach(sku => {
					// 解析specInfo JSON
					let specInfo = {}
					if (sku.specInfo) {
						try {
							specInfo = typeof sku.specInfo === 'string' ? JSON.parse(sku.specInfo) : sku.specInfo
						} catch (e) {
							console.error('解析specInfo失败:', e)
						}
					}
					
					// 提取颜色（优先使用specInfo中的color，其次使用color字段）
					const color = specInfo.color || sku.color
					if (color) {
						colorSet.add(color)
						if (!specMap.has('color')) {
							specMap.set('color', color)
						}
					}
					
					// 提取尺码（优先使用specInfo中的size，其次使用size字段）
					const size = specInfo.size || sku.size
					if (size) {
						sizeSet.add(size)
						if (!specMap.has('size')) {
							specMap.set('size', size)
						}
					}
					
					// 提取其他规格字段（包括中文键名）
					Object.keys(specInfo).forEach(key => {
						if (key !== 'color' && key !== 'size' && specInfo[key] !== null && specInfo[key] !== undefined && specInfo[key] !== '') {
							if (!specMap.has(key)) {
								specMap.set(key, specInfo[key])
							}
						}
					})
				})
				
				// 转换为选项数组
				this.availableColors = Array.from(colorSet).map(color => ({
					label: String(color),
					value: color
				}))
				
				this.availableSizes = Array.from(sizeSet).map(size => ({
					label: String(size),
					value: size
				}))
				
				// 生成展示规格列表
				this.displaySpecs = Array.from(specMap.entries()).map(([key, value]) => {
					// 获取已选中的值
					let selectedValue = null
					if (key === 'color') {
						selectedValue = this.selectedColor
					} else if (key === 'size') {
						selectedValue = this.selectedSize
					} else if (this.selectedSku && this.selectedSku.specInfo) {
						try {
							const specInfo = typeof this.selectedSku.specInfo === 'string' 
								? JSON.parse(this.selectedSku.specInfo) 
								: this.selectedSku.specInfo
							selectedValue = specInfo[key]
						} catch (e) {
							// 忽略解析错误
						}
					}
					
					return {
						key: key,
						label: specLabelMap[key] || key,
						value: selectedValue ? String(selectedValue) : String(value),
						defaultValue: String(value)
					}
				})
				
				// 确保规格列表更新后触发视图更新
				this.$forceUpdate()
			},
			
			// 检查规格是否已选中
			isSpecSelected(specKey) {
				if (specKey === 'color') {
					return !!this.selectedColor
				} else if (specKey === 'size') {
					return !!this.selectedSize
				} else if (this.selectedSku && this.selectedSku.specInfo) {
					try {
						const specInfo = typeof this.selectedSku.specInfo === 'string' 
							? JSON.parse(this.selectedSku.specInfo) 
							: this.selectedSku.specInfo
						return !!specInfo[specKey]
					} catch (e) {
						return false
					}
				}
				return false
			},
			
			// 预览图片
			previewImages(currentIndex) {
				if (!this.productImages || this.productImages.length === 0) {
					return
				}
				
				// 确保索引在有效范围内
				const index = Math.max(0, Math.min(currentIndex || 0, this.productImages.length - 1))
				
				// uni.previewImage 的 current 参数可以是数字或字符串（图片URL）
				// 使用数字索引更可靠
				uni.previewImage({
					urls: this.productImages,
					current: index,
					success: () => {
						console.log('图片预览成功，当前图片索引:', index)
					},
					fail: (err) => {
						console.error('图片预览失败:', err)
						uni.showToast({
							title: '预览失败',
							icon: 'none'
						})
					}
				})
			},
			// 打开SKU选择器
			openSkuSelector() {
				// 将当前选择复制到临时变量（如果当前没有选择，则临时变量也为null）
				this.tempSelectedColor = this.selectedColor
				this.tempSelectedSize = this.selectedSize
				this.tempSelectedSku = this.selectedSku
				this.tempQuantity = this.quantity || 1
				// 如果当前没有选择，确保临时选择也为空
				if (!this.tempSelectedColor && !this.tempSelectedSize) {
					this.tempSelectedSku = null
				} else {
					// 更新临时SKU（基于临时选择）
					this.updateTempSelectedSku()
				}
				this.showSkuSelector = true
			},
			
			// 关闭SKU选择器（不保存选择）
			closeSkuSelector() {
				// 清空临时选择
				this.tempSelectedColor = null
				this.tempSelectedSize = null
				this.tempSelectedSku = null
				this.tempQuantity = 1
				this.showSkuSelector = false
				this.currentAction = null
			},
			
			// 临时选择颜色（支持取消选择）
			tempSelectColor(color) {
				// 如果点击已选中的颜色，则取消选择
				if (this.tempSelectedColor === color) {
					this.tempSelectedColor = null
					// 取消颜色后，尺码也需要清空（因为尺码可能依赖于颜色）
					this.tempSelectedSize = null
				} else {
					this.tempSelectedColor = color
				}
				this.updateTempSelectedSku()
			},
			// 临时选择尺码（支持取消选择）
			tempSelectSize(size) {
				// 如果尺码不可用，不允许选择
				if (!this.isTempSizeAvailable(size)) {
					return
				}
				// 如果点击已选中的尺码，则取消选择
				if (this.tempSelectedSize === size) {
					this.tempSelectedSize = null
				} else {
					this.tempSelectedSize = size
				}
				this.updateTempSelectedSku()
			},
			
			// 临时减少数量
			tempDecreaseQuantity() {
				if (this.tempQuantity > 1) {
					this.tempQuantity--
				}
			},
			// 临时增加数量
			tempIncreaseQuantity() {
				const maxStock = this.tempSelectedSku ? (this.tempSelectedSku.stock || 0) : (this.productDetail.stock || 0)
				if (this.tempQuantity < maxStock) {
					this.tempQuantity++
				} else {
					uni.showToast({
						title: `库存不足，最多可购买${maxStock}件`,
						icon: 'none'
					})
				}
			},
			// 临时更新数量（手动输入时）
			tempUpdateQuantity() {
				let quantity = parseInt(this.tempQuantity)
				if (isNaN(quantity) || quantity < 1) {
					quantity = 1
				}
				const maxStock = this.tempSelectedSku ? (this.tempSelectedSku.stock || 0) : (this.productDetail.stock || 0)
				if (quantity > maxStock) {
					quantity = maxStock
					uni.showToast({
						title: `库存不足，最多可购买${maxStock}件`,
						icon: 'none'
					})
				}
				this.tempQuantity = quantity
			},
			
			// 检查临时尺码是否可用
			isTempSizeAvailable(size) {
				if (!this.tempSelectedColor) {
					return true // 如果没选颜色，所有尺码都显示
				}
				// 检查是否有对应的SKU（颜色+尺码）
				const normalizeValue = (val) => val !== null && val !== undefined ? String(val) : null
				const selectedColorStr = normalizeValue(this.tempSelectedColor)
				const sizeStr = normalizeValue(size)
				
				return this.skuList.some(sku => {
					let specInfo = {}
					if (sku.specInfo) {
						try {
							specInfo = typeof sku.specInfo === 'string' ? JSON.parse(sku.specInfo) : sku.specInfo
						} catch (e) {
							// 忽略解析错误
						}
					}
					const color = specInfo.color || sku.color
					const skuSize = specInfo.size || sku.size
					const colorStr = normalizeValue(color)
					const skuSizeStr = normalizeValue(skuSize)
					return colorStr === selectedColorStr && skuSizeStr === sizeStr && sku.stock > 0
				})
			},
			
			// 检查临时是否所有规格维度都已选择
			checkTempAllSpecsSelected() {
				// 如果有颜色选项，必须选择颜色
				if (this.availableColors.length > 0 && !this.tempSelectedColor) {
					return false
				}
				// 如果有尺码选项，必须选择尺码
				if (this.availableSizes.length > 0 && !this.tempSelectedSize) {
					return false
				}
				return true
			},
			
			// 更新临时选中的SKU
			updateTempSelectedSku() {
				// 如果还有规格维度未选择，不匹配SKU
				if (!this.checkTempAllSpecsSelected()) {
					this.tempSelectedSku = null
					return
				}
				
				// 如果所有规格维度都已选择，查找匹配的SKU
				const matchedSku = this.skuList.find(sku => {
					let specInfo = {}
					if (sku.specInfo) {
						try {
							specInfo = typeof sku.specInfo === 'string' ? JSON.parse(sku.specInfo) : sku.specInfo
						} catch (e) {
							// 忽略解析错误
						}
					}
					
					const color = specInfo.color || sku.color
					const size = specInfo.size || sku.size
					
					// 转换为字符串进行比较，支持数字和字符串类型
					const normalizeValue = (val) => val !== null && val !== undefined ? String(val) : null
					const selectedColorStr = normalizeValue(this.tempSelectedColor)
					const selectedSizeStr = normalizeValue(this.tempSelectedSize)
					const colorStr = normalizeValue(color)
					const sizeStr = normalizeValue(size)
					
					// 必须同时匹配所有已选择的规格维度
					let match = true
					if (this.availableColors.length > 0) {
						match = match && (colorStr === selectedColorStr)
					}
					if (this.availableSizes.length > 0) {
						match = match && (sizeStr === selectedSizeStr)
					}
					
					return match
				})
				
				this.tempSelectedSku = matchedSku || null
			},
			// 检查尺码是否可用
			isSizeAvailable(size) {
				if (!this.selectedColor) {
					return true // 如果没选颜色，所有尺码都显示
				}
				// 检查是否有对应的SKU（颜色+尺码）
				const normalizeValue = (val) => val !== null && val !== undefined ? String(val) : null
				const selectedColorStr = normalizeValue(this.selectedColor)
				const sizeStr = normalizeValue(size)
				
				return this.skuList.some(sku => {
					let specInfo = {}
					if (sku.specInfo) {
						try {
							specInfo = typeof sku.specInfo === 'string' ? JSON.parse(sku.specInfo) : sku.specInfo
						} catch (e) {
							// 忽略解析错误
						}
					}
					const color = specInfo.color || sku.color
					const skuSize = specInfo.size || sku.size
					const colorStr = normalizeValue(color)
					const skuSizeStr = normalizeValue(skuSize)
					return colorStr === selectedColorStr && skuSizeStr === sizeStr && sku.stock > 0
				})
			},
			// 检查是否所有规格维度都已选择
			checkAllSpecsSelected() {
				// 如果有颜色选项，必须选择颜色
				if (this.availableColors.length > 0 && !this.selectedColor) {
					return false
				}
				// 如果有尺码选项，必须选择尺码
				if (this.availableSizes.length > 0 && !this.selectedSize) {
					return false
				}
				return true
			},
			// 更新选中的SKU
			updateSelectedSku() {
				// 如果还有规格维度未选择，不匹配SKU
				if (!this.checkAllSpecsSelected()) {
					this.selectedSku = null
					// 更新展示规格的显示值
					this.updateDisplaySpecs()
					return
				}
				
				// 如果所有规格维度都已选择，查找匹配的SKU
				const matchedSku = this.skuList.find(sku => {
					let specInfo = {}
					if (sku.specInfo) {
						try {
							specInfo = typeof sku.specInfo === 'string' ? JSON.parse(sku.specInfo) : sku.specInfo
						} catch (e) {
							// 忽略解析错误
						}
					}
					
					const color = specInfo.color || sku.color
					const size = specInfo.size || sku.size
					
					// 转换为字符串进行比较，支持数字和字符串类型
					const normalizeValue = (val) => val !== null && val !== undefined ? String(val) : null
					const selectedColorStr = normalizeValue(this.selectedColor)
					const selectedSizeStr = normalizeValue(this.selectedSize)
					const colorStr = normalizeValue(color)
					const sizeStr = normalizeValue(size)
					
					// 必须同时匹配所有已选择的规格维度
					let match = true
					if (this.availableColors.length > 0) {
						match = match && (colorStr === selectedColorStr)
					}
					if (this.availableSizes.length > 0) {
						match = match && (sizeStr === selectedSizeStr)
					}
					
					return match
				})
				
				this.selectedSku = matchedSku || null
				// 更新展示规格的显示值
				this.updateDisplaySpecs()
			},
			
			// 更新展示规格的显示值
			updateDisplaySpecs() {
				this.displaySpecs.forEach(spec => {
					if (spec.key === 'color') {
						// 如果选择了颜色，显示选中的值，否则显示默认值
						spec.value = this.selectedColor ? String(this.selectedColor) : spec.defaultValue
					} else if (spec.key === 'size') {
						// 如果选择了尺码，显示选中的值，否则显示默认值
						spec.value = this.selectedSize ? String(this.selectedSize) : spec.defaultValue
					} else if (this.selectedSku && this.selectedSku.specInfo) {
						// 其他规格字段，如果已选中SKU，显示SKU中的值
						try {
							const specInfo = typeof this.selectedSku.specInfo === 'string' 
								? JSON.parse(this.selectedSku.specInfo) 
								: this.selectedSku.specInfo
							if (specInfo[spec.key]) {
								spec.value = String(specInfo[spec.key])
							} else {
								spec.value = spec.defaultValue
							}
						} catch (e) {
							// 忽略解析错误
							spec.value = spec.defaultValue
						}
					} else {
						// 如果没有选中，显示默认值
						spec.value = spec.defaultValue
					}
				})
				// 确保视图更新
				this.$forceUpdate()
			},
			// 确认SKU选择
			confirmSku() {
				// 检查临时是否所有规格维度都已选择
				if (!this.checkTempAllSpecsSelected()) {
					let missingSpecs = []
					if (this.availableColors.length > 0 && !this.tempSelectedColor) {
						missingSpecs.push('颜色')
					}
					if (this.availableSizes.length > 0 && !this.tempSelectedSize) {
						missingSpecs.push('尺码')
					}
					uni.showToast({ 
						title: `请选择${missingSpecs.join('和')}`, 
						icon: 'none' 
					})
					return
				}
				
				if (!this.tempSelectedSku) {
					uni.showToast({ title: '请选择完整的规格', icon: 'none' })
					return
				}
				if (this.tempSelectedSku.stock <= 0) {
					uni.showToast({ title: '该规格库存不足', icon: 'none' })
					return
				}
				
				// 将临时选择应用到实际选择
				this.selectedColor = this.tempSelectedColor
				this.selectedSize = this.tempSelectedSize
				this.selectedSku = this.tempSelectedSku
				this.quantity = this.tempQuantity
				
				// 更新展示规格
				this.updateDisplaySpecs()
				
				// 关闭SKU选择弹窗
				this.showSkuSelector = false
				
				// 如果有当前操作意图，直接执行对应操作
				if (this.currentAction === 'buyNow') {
					// 立即购买：直接执行购买逻辑
					this.executeBuyNow()
				} else if (this.currentAction === 'addToCart') {
					// 加入购物车：直接执行加入购物车逻辑
					this.executeAddToCart()
				}
				
				// 清除操作意图和临时选择
				this.currentAction = null
				this.tempSelectedColor = null
				this.tempSelectedSize = null
				this.tempSelectedSku = null
				this.tempQuantity = 1
			},
			// 获取已选SKU的文本描述
			getSelectedSkuText() {
				if (!this.selectedSku) {
					return ''
				}
				const parts = []
				
				// 解析SKU的规格信息
				let specInfo = {}
				if (this.selectedSku.specInfo) {
					try {
						specInfo = typeof this.selectedSku.specInfo === 'string' ? JSON.parse(this.selectedSku.specInfo) : this.selectedSku.specInfo
					} catch (e) {
						// 忽略解析错误
					}
				}
				
				// 优先使用specInfo中的值，其次使用直接字段
				const color = specInfo.color || this.selectedSku.color || this.selectedColor
				const size = specInfo.size || this.selectedSku.size || this.selectedSize
				
				if (color) {
					parts.push(String(color))
				}
				if (size) {
					parts.push(String(size))
				}
				return parts.join(' / ')
			},
			// 减少数量
			decreaseQuantity() {
				if (this.quantity > 1) {
					this.quantity--
				}
			},
			// 增加数量
			increaseQuantity() {
				const maxStock = this.selectedSku ? (this.selectedSku.stock || 0) : (this.productDetail.stock || 0)
				if (this.quantity < maxStock) {
					this.quantity++
				} else {
					uni.showToast({ title: '库存不足', icon: 'none' })
				}
			},
			addToCart() {
				console.log('addToCart 被调用')
				
				// 检查商品数据是否已加载
				if (!this.productDetail || !this.productDetail.id) {
					uni.showToast({ 
						title: '商品信息加载中，请稍候', 
						icon: 'none' 
					})
					return
				}
				
					// 检查是否有SKU需要选择（只有当商品有SKU时）
				if (this.skuList.length > 0) {
					// 检查是否所有规格维度都已选择
					if (!this.checkAllSpecsSelected()) {
						// 设置操作意图并打开SKU选择器
						this.currentAction = 'addToCart'
						this.openSkuSelector()
						let missingSpecs = []
						if (this.availableColors.length > 0 && !this.selectedColor) {
							missingSpecs.push('颜色')
						}
						if (this.availableSizes.length > 0 && !this.selectedSize) {
							missingSpecs.push('尺码')
						}
						uni.showToast({ 
							title: `请选择${missingSpecs.join('和')}`, 
							icon: 'none' 
						})
						return
					}
					
					// 检查是否匹配到SKU
					if (!this.selectedSku) {
						// 设置操作意图并打开SKU选择器
						this.currentAction = 'addToCart'
						this.openSkuSelector()
						uni.showToast({ title: '请选择完整的规格', icon: 'none' })
						return
					}
					
					// 检查库存
					if (this.selectedSku.stock <= 0) {
						uni.showToast({ title: '该规格库存不足', icon: 'none' })
						return
					}
				} else {
					// 如果没有SKU列表，检查商品库存
					if (this.productDetail.stock <= 0) {
						uni.showToast({ title: '商品库存不足', icon: 'none' })
						return
					}
				}
				
				// 直接执行加入购物车操作
				this.executeAddToCart()
			},
			
			// 执行加入购物车操作（内部方法）
			executeAddToCart() {
				
				// 检查用户是否已登录
				if (!getToken()) {
					// 未登录，保存当前操作并引导到登录页面
					uni.setStorageSync('pendingAction', {
						type: 'addToCart',
						product: {
							id: this.productDetail.id,
							name: this.productDetail.name,
							price: this.selectedSku ? (this.selectedSku.salePrice || this.selectedSku.price || this.productDetail.price) : this.productDetail.price,
							image: this.productImages[0] || '/static/logo.png',
							skuId: this.selectedSku ? this.selectedSku.skuId : null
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
				
				// 使用选中的SKU价格，如果没有SKU则使用商品价格
				const price = this.selectedSku 
					? (parseFloat(this.selectedSku.salePrice) || parseFloat(this.selectedSku.price) || parseFloat(this.productDetail.price))
					: parseFloat(this.productDetail.price) || 0;
				const count = this.quantity || 1;
				
				// 构造购物车数据(匹配后端 AppMallCart 实体)
				const cartData = {
					productId: this.productDetail.id || this.productId,
					skuId: this.selectedSku ? this.selectedSku.skuId : null,
					count: count,
					price: price,
					amount: price * count
				};
				
				console.log('准备添加购物车，数据:', cartData)
				
				// 调用添加购物车API
				addCart(cartData).then(res => {
					console.log('添加购物车API响应:', res)
					uni.hideLoading();
					
					// 检查响应格式，支持多种可能的响应结构
					const code = res.code || res.statusCode || (res.data && res.data.code) || 200
					const msg = res.msg || res.message || (res.data && res.data.msg) || '操作成功'
					
					// 如果code是200，或者响应中没有code但也没有错误，认为成功
					if (code === 200 || (!res.code && !res.msg)) {
						uni.showToast({ 
							title: '已加入购物车', 
							icon: 'success',
							duration: 1500
						});
						console.log('添加到购物车成功:', cartData);
						
						// 提示后跳转到购物车
						setTimeout(() => {
							uni.switchTab({
								url: '/pages/cart/cart',
								fail: () => {
									// 如果switchTab失败，使用reLaunch
									uni.reLaunch({
										url: '/pages/cart/cart'
									});
								}
							});
						}, 1500);
					} else {
						uni.showToast({
							title: msg || '加入购物车失败',
							icon: 'none',
							duration: 2000
						});
					}
				}).catch(err => {
					uni.hideLoading();
					console.error('添加购物车失败:', err);
					
					// 根据错误类型显示不同提示
					let errorMsg = '加入购物车失败';
					if (err && typeof err === 'string') {
						errorMsg = err;
					} else if (err && err.code === 401 || (err && err.statusCode === 401)) {
						errorMsg = '登录已过期,请重新登录';
					} else if (err && err.msg) {
						errorMsg = err.msg;
					} else if (err && err.message) {
						errorMsg = err.message;
					}
					
					uni.showToast({
						title: errorMsg,
						icon: 'none',
						duration: 2000
					});
				});
			},
			buyNow() {
				console.log('buyNow 被调用')
				
				// 检查商品数据是否已加载
				if (!this.productDetail || !this.productDetail.id) {
					uni.showToast({ 
						title: '商品信息加载中，请稍候', 
						icon: 'none' 
					})
					return
				}
				
					// 检查是否有SKU需要选择（只有当商品有SKU时）
				if (this.skuList.length > 0) {
					// 检查是否所有规格维度都已选择
					if (!this.checkAllSpecsSelected()) {
						// 设置操作意图为立即购买，并打开SKU选择器
						this.currentAction = 'buyNow'
						this.openSkuSelector()
						let missingSpecs = []
						if (this.availableColors.length > 0 && !this.selectedColor) {
							missingSpecs.push('颜色')
						}
						if (this.availableSizes.length > 0 && !this.selectedSize) {
							missingSpecs.push('尺码')
						}
						uni.showToast({ 
							title: `请选择${missingSpecs.join('和')}`, 
							icon: 'none' 
						})
						return
					}
					
					// 检查是否匹配到SKU
					if (!this.selectedSku) {
						// 设置操作意图为立即购买，并打开SKU选择器
						this.currentAction = 'buyNow'
						this.openSkuSelector()
						uni.showToast({ title: '请选择完整的规格', icon: 'none' })
						return
					}
					
					// 检查库存
					if (this.selectedSku.stock <= 0) {
						uni.showToast({ title: '该规格库存不足', icon: 'none' })
						return
					}
				} else {
					// 如果没有SKU列表，检查商品库存
					if (this.productDetail.stock <= 0) {
						uni.showToast({ title: '商品库存不足', icon: 'none' })
						return
					}
				}
				
				// 直接执行立即购买操作
				this.executeBuyNow()
			},
			
			// 执行立即购买操作（内部方法）
			executeBuyNow() {
				// 检查用户是否已登录
				if (!getToken()) {
					// 未登录，保存当前操作并引导到登录页面
					uni.setStorageSync('pendingAction', {
						type: 'checkout',
						product: {
							id: this.productDetail.id,
							name: this.productDetail.name,
							price: this.selectedSku ? (this.selectedSku.salePrice || this.selectedSku.price || this.productDetail.price) : this.productDetail.price,
							image: this.productImages[0] || '/static/logo.png',
							skuId: this.selectedSku ? this.selectedSku.skuId : null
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
				
				// 已登录，跳转到订单确认页面
				const count = this.quantity || 1
				const skuId = this.selectedSku ? this.selectedSku.skuId : null
				
				// 构建跳转URL
				let url = `/pages/order/confirm?productId=${this.productId}&count=${count}`
				if (skuId) {
					url += `&skuId=${skuId}`
				}
				
				console.log('立即购买，跳转到:', url)
				
				uni.navigateTo({
					url: url,
					success: () => {
						console.log('跳转订单确认页面成功')
					},
					fail: (err) => {
						console.error('跳转订单确认页面失败:', err)
						uni.showToast({
							title: '跳转失败，请重试',
							icon: 'none'
						})
					}
				});
			},
			goHome() {
				uni.switchTab({ url: '/pages/index' })
			},
			goToCart() {
				uni.switchTab({ url: '/pages/cart/cart' })
			},
			// 跳转到AI试衣页面，并传递当前商品信息
			goToAITryOn() {
				// 获取当前商品的图片URL
				const productImage = this.productImages && this.productImages.length > 0 
					? this.productImages[0] 
					: '/static/logo.png'
				
				// 获取商品名称
				const productName = this.productDetail.name || '商品'
				
				// 判断是上衣还是下装（根据商品名称关键词）
				const name = productName.toLowerCase()
				let clothType = 'top' // 默认上衣
				if (name.includes('下装') || name.includes('裤子') || name.includes('裙') ||
					name.includes('短裤') || name.includes('长裤') || name.includes('牛仔裤')) {
					clothType = 'bottom'
				}
				
				// 构建跳转URL，传递商品信息
				const url = `/pages/aitryon/index?productId=${this.productId}&productImage=${encodeURIComponent(productImage)}&productName=${encodeURIComponent(productName)}&clothType=${clothType}`
				
				uni.navigateTo({
					url: url,
					success: () => {
						console.log('跳转到AI试衣页面成功，商品信息:', {
							productId: this.productId,
							productImage: productImage,
							productName: productName,
							clothType: clothType
						})
					},
					fail: (err) => {
						console.error('跳转到AI试衣页面失败:', err)
						uni.showToast({
							title: '跳转失败，请重试',
							icon: 'none'
						})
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
	height: 600rpx;
	position: relative;
}

.image-slider swiper {
	width: 100%;
	height: 100%;
}

.product-image {
	width: 100%;
	height: 600rpx;
	display: block;
	cursor: pointer;
	transition: opacity 0.3s;
}

.product-image:active {
	opacity: 0.9;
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
	margin-bottom: 15rpx;
	display: block;
}

/* 规格信息展示 */
.specs-display {
	display: flex;
	align-items: center;
	padding: 20rpx 0;
	margin-top: 15rpx;
	border-top: 1rpx solid #f0f0f0;
	position: relative;
}

.specs-scroll {
	width: 100%;
	white-space: nowrap;
}

.specs-list {
	display: flex;
	align-items: center;
	gap: 20rpx;
	padding-right: 60rpx;
}

.spec-item {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	min-width: 120rpx;
	padding: 12rpx 20rpx;
	border-radius: 8rpx;
	transition: all 0.3s;
	cursor: pointer;
	position: relative;
}

.spec-item:active {
	opacity: 0.7;
	transform: scale(0.98);
}

.spec-item-selected {
	background-color: #fff5f5;
	position: relative;
}

.spec-item-selected::after {
	content: '';
	position: absolute;
	bottom: 0;
	left: 50%;
	transform: translateX(-50%);
	width: 60%;
	height: 4rpx;
	background-color: #ff6b9d;
	border-radius: 2rpx;
}

.spec-value {
	font-size: 28rpx;
	font-weight: 500;
	color: #333;
	margin-bottom: 6rpx;
	line-height: 1.2;
}

.spec-item-selected .spec-value {
	color: #ff6b9d;
	font-weight: 600;
}

.spec-label {
	font-size: 22rpx;
	color: #999;
	line-height: 1.2;
}

.specs-arrow {
	font-size: 28rpx;
	color: #999;
	position: absolute;
	right: 0;
	top: 50%;
	transform: translateY(-50%);
	background-color: #fff;
	padding-left: 10rpx;
	cursor: pointer;
	transition: all 0.3s;
}

.specs-arrow:active {
	opacity: 0.7;
	transform: translateY(-50%) scale(0.95);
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
	padding: 0 10rpx;
	z-index: 100;
}

.bottom-left {
	display: flex;
	align-items: center;
	width: auto;
	min-width: 200rpx;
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
	flex: 1;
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

/* SKU选择器弹窗 */
.sku-popup {
	position: fixed;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background-color: rgba(0, 0, 0, 0.5);
	z-index: 1000;
	display: flex;
	align-items: flex-end;
}

.sku-popup-content {
	width: 100%;
	background-color: #fff;
	border-radius: 30rpx 30rpx 0 0;
	max-height: 80vh;
	display: flex;
	flex-direction: column;
}

.sku-popup-header {
	display: flex;
	align-items: center;
	padding: 30rpx;
	border-bottom: 1rpx solid #f0f0f0;
	position: relative;
}

.sku-product-image {
	width: 120rpx;
	height: 120rpx;
	border-radius: 10rpx;
	margin-right: 20rpx;
}

.sku-product-info {
	flex: 1;
	display: flex;
	flex-direction: column;
}

.sku-product-price {
	font-size: 36rpx;
	color: #ff6600;
	font-weight: bold;
	margin-bottom: 10rpx;
}

.sku-product-stock {
	font-size: 24rpx;
	color: #999;
}

.sku-close {
	width: 60rpx;
	height: 60rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 48rpx;
	color: #999;
}

.sku-popup-body {
	flex: 1;
	overflow-y: auto;
	padding: 30rpx;
}

.sku-option {
	margin-bottom: 40rpx;
}

.sku-option-title {
	font-size: 28rpx;
	color: #333;
	font-weight: bold;
	margin-bottom: 20rpx;
	display: block;
}

.sku-option-list {
	display: flex;
	flex-wrap: wrap;
	gap: 20rpx;
}

.sku-option-item {
	padding: 15rpx 30rpx;
	border: 2rpx solid #e0e0e0;
	border-radius: 10rpx;
	font-size: 26rpx;
	color: #333;
	background-color: #fff;
	transition: all 0.3s;
}

.sku-option-item.active {
	border-color: #ff6600;
	color: #ff6600;
	background-color: #fff5f0;
}

.sku-option-item.disabled {
	opacity: 0.5;
	color: #999;
	border-color: #e0e0e0;
}

.quantity-selector {
	display: flex;
	align-items: center;
}

.quantity-btn {
	width: 60rpx;
	height: 60rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	border: 2rpx solid #e0e0e0;
	border-radius: 10rpx;
	font-size: 32rpx;
	color: #333;
	background-color: #fff;
}

.quantity-input {
	width: 60rpx;
	height: 60rpx;
	text-align: center;
	font-size: 28rpx;
	color: #333;
	margin: 0 10rpx;
	border: none;
	outline: none;
	background-color: transparent;
	padding: 0;
}

.sku-popup-footer {
	padding: 30rpx;
	border-top: 1rpx solid #f0f0f0;
}

.sku-confirm-btn {
	width: 100%;
	height: 88rpx;
	line-height: 88rpx;
	background-color: #ff6600;
	color: #fff;
	border-radius: 44rpx;
	font-size: 32rpx;
	border: none;
}

.sku-confirm-btn[disabled] {
	background-color: #ccc;
	color: #999;
}
</style>
