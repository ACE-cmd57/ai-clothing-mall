<template>
	<view class="product-detail-page">
		<!-- 顶部导航栏 -->
		<view class="page-header">
			<view class="detail-back-button" @click="goBack">
				<text class="detail-back-icon">◁</text>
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
				circular
				@change="onSwiperChange">
				<swiper-item v-for="(image, index) in productImages" :key="index">
					<image :src="image" class="product-image" @click="previewImages(index)" mode="scaleToFill"></image>
				</swiper-item>
			</swiper>
			<!-- 图片右下角操作按钮 -->
			<view class="image-actions">
				<view class="action-btn" :class="{ 'active': activeAction === 'gallery' }" @click="handleGalleryClick">
					<text class="action-text">图集 {{ currentImageIndex + 1 }}/{{ productImages.length }}</text>
				</view>
				<view class="action-btn" :class="{ 'active': activeAction === 'aitryon' }" @click="handleAITryOnClick">
					<text class="action-text">AI试衣</text>
				</view>
			</view>
		</view>

		<!-- 商品信息 -->
		<view class="product-info">
			<view class="price-row">
				<view class="price-left">
			<text class="product-price">¥{{ selectedSku ? (selectedSku.salePrice || selectedSku.price || productDetail.price) : productDetail.price }}</text>
					<text class="original-price" v-if="productDetail.originalPrice">¥{{ productDetail.originalPrice }}</text>
				</view>
				<text class="sold-count">已售100+</text>
			</view>
			<text class="product-name">{{ productDetail.name }}</text>
			<text class="product-sales">库存 {{ selectedSku ? (selectedSku.stock || 0) : productDetail.stock }}</text>
			
			<!-- 规格信息展示 -->
			<view class="specs-display" v-if="skuList.length > 0" @click="openSkuSelector">
				<scroll-view scroll-x class="specs-scroll" show-scrollbar="false">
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

		<!-- 配送信息 -->
		<view class="delivery-info">
			<view class="info-item" @click="handleDeliveryClick">
				<view class="info-left">
					<text class="info-icon">🚚</text>
					<view class="info-content">  
						<view class="delivery-main">
							<text class="delivery-tag">{{ getDeliveryTag() }}</text>
							<text class="delivery-text">
								<text class="delivery-time">{{ getCutoffTime() }}</text>前付款,预计{{ getDeliveryDate() }}
							</text>
						</view>
						<view class="delivery-detail">
							<text class="delivery-address" v-if="userAddress">
								{{ getFullAddress(userAddress) }}
							</text>
							<text class="delivery-address" v-else>请选择收货地址</text>
							<text class="delivery-separator" v-if="userAddress">|</text>
							<text class="delivery-fee" v-if="userAddress">59元免基础运费</text>
						</view>
						<view class="delivery-logistics">
							<text class="logistics-name">AI商城物流</text>
							<text class="logistics-desc">
								<text class="logistics-tag">{{ getDeliveryTag() }}</text>・部分收货
							</text>
						</view>
					</view>
				</view>
				<text class="info-arrow">></text>
			</view>
		</view>

		<!-- 服务保障 -->
		<view class="service-guarantee">
			<view class="info-item" @click="handleServiceClick">
				<view class="info-left">
					<text class="info-icon">🛡️</text>
					<scroll-view scroll-x class="service-scroll-view" show-scrollbar="false">
						<view class="service-content">
							<text class="service-item">免费上门退换</text>
							<text class="service-dot">・</text>
							<text class="service-item">上门换新</text>
							<text class="service-dot">・</text>
							<text class="service-item">闪电退款</text>
							<text class="service-dot">・</text>
							<text class="service-item">7天价保</text>
							<text class="service-info-icon">ℹ️</text>
							<text class="service-dot">・</text>
							<text class="service-item">供应商售后</text>
							<text class="service-dot">・</text>
							<text class="service-item">买一试三</text>
						</view>
					</scroll-view>
				</view>
				<text class="info-arrow">></text>
			</view>
		</view>

		<!-- 促销优惠 -->
		<view class="promotion-offer">
			<view class="info-item" @click="handlePromotionClick">
				<view class="info-left">
					<text class="info-icon">%</text>
					<view class="promotion-content">
						<text class="promotion-title">双11</text>
						<text class="promotion-tag">无门槛立减金</text>
					</view>
				</view>
				<text class="info-arrow">></text>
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

		<!-- 地址编辑弹窗 -->
		<view class="address-edit-popup" v-if="showAddressEditPopup" @click="closeAddressEditPopup">
			<view class="address-edit-popup-content" @click.stop>
				<view class="address-edit-popup-header">
					<text class="address-edit-popup-title">编辑收货地址</text>
					<view class="address-edit-popup-close" @click="closeAddressEditPopup">×</view>
				</view>
				<scroll-view scroll-y class="address-edit-popup-body">
					<view v-if="addressList.length === 0" class="address-empty">
						<text class="address-empty-text">暂无收货地址</text>
					</view>
					<view 
						class="address-edit-popup-item" 
						v-for="(address, index) in addressList" 
						:key="address.id || address.adressId || index"
					>
						<view class="address-item-main" @click="editAddressItem(address)">
							<view class="address-edit-popup-icon">📍</view>
							<view class="address-edit-popup-text">
								<text class="address-edit-popup-item-title">
									{{ address.receiverName }} {{ address.phone }}
									<text v-if="address.isDefault === 1" class="address-default-tag">默认</text>
								</text>
								<text class="address-edit-popup-item-desc">{{ getFullAddress(address) }}</text>
							</view>
							<text class="address-edit-popup-arrow">></text>
						</view>
						<view class="address-item-footer">
							<view class="address-default-checkbox" @click.stop="toggleDefaultAddress(address)">
								<view class="checkbox-square" :class="{ checked: address.isDefault === 1 }">
									<text v-if="address.isDefault === 1" class="check-icon">✓</text>
								</view>
								<text class="checkbox-label">{{ address.isDefault === 1 ? '已默认' : '设为购物默认' }}</text>
							</view>
							<view class="address-item-actions">
								<button class="address-action-btn" @click.stop="deleteAddressItem(address)">删除</button>
								<button class="address-action-btn" @click.stop="copyAddress(address)">复制</button>
								<button class="address-action-btn" @click.stop="editAddressItem(address)">修改</button>
							</view>
						</view>
					</view>
				</scroll-view>
				<view class="address-edit-popup-footer">
					<button class="add-address-btn" @click.stop="addNewAddress">新增收货地址</button>
				</view>
			</view>
		</view>

		<!-- 模特图片预览 -->
		<view class="model-preview-popup" v-if="showModelPreview" @click="closeModelPreview">
			<view class="model-preview-content" @click.stop>
				<view class="model-preview-close" @click="closeModelPreview">×</view>
				<image 
					:src="previewModelUrl" 
					mode="aspectFit" 
					class="model-preview-image"
				></image>
			</view>
		</view>
		
		<!-- AI试衣弹窗 -->
		<view class="aitryon-popup" v-if="showAITryOnPopup" @click="closeAITryOnPopup">
			<view class="aitryon-popup-content" @click.stop>
				<view class="aitryon-popup-header">
					<text class="aitryon-popup-title">选择模特</text>
					<view class="aitryon-popup-close" @click="closeAITryOnPopup">
						<text>×</text>
					</view>
				</view>
				<view class="aitryon-popup-body">
					<!-- 生成错误提示 -->
					<view v-if="generateError" class="aitryon-error-tip">
						<text class="aitryon-error-text">{{ generateError }}</text>
					</view>
					<!-- 模特滑动选择 -->
					<view class="aitryon-swiper-wrapper" :class="{ 'disabled': isGenerating }">
						<swiper 
							v-if="aitryonModelList && aitryonModelList.length > 0"
							class="aitryon-model-swiper" 
							:current="tempSelectedModelIndex" 
							@change="onAITryOnModelSwiperChange"
							:indicator-dots="true"
							:indicator-color="'rgba(0,0,0,0.3)'"
							:indicator-active-color="'#ff4444'"
							:circular="aitryonModelList.length > 1"
							:disabled="isGenerating"
						>
					<swiper-item v-for="(model, index) in aitryonModelList" :key="index" class="aitryon-swiper-item">
						<view class="aitryon-model-wrapper">
							<view class="aitryon-model-image-container" @click="previewModelImage(index)">
								<image 
									:src="model.url" 
									mode="aspectFit" 
									class="aitryon-model-image"
									@error="handleModelImageError"
								></image>
							</view>
							<view class="aitryon-model-name">{{ model.name }}</view>
						</view>
					</swiper-item>
					</swiper>
					<!-- 生成中提示 -->
					<view v-if="isGenerating" class="aitryon-generating-mask">
						<view class="aitryon-generating-content">
							<view class="aitryon-generating-icon">⏳</view>
							<text class="aitryon-generating-text">请稍后，正在生成...</text>
						</view>
					</view>
					</view>
					
					<!-- 功能按钮 -->
					<view class="aitryon-actions" :class="{ 'disabled': isGenerating }">
						<view class="aitryon-action-btn" :class="{ 'disabled': isGenerating }" @click="handleAITryOnUpload">
							<view class="aitryon-action-icon">📷</view>
							<text class="aitryon-action-text">立即上传</text>
						</view>
						<view class="aitryon-action-btn" :class="{ 'disabled': isGenerating }" @click="handleAITryOnAlbum">
							<view class="aitryon-action-icon">🖼️</view>
							<text class="aitryon-action-text">相册选择</text>
						</view>
						<view class="aitryon-action-btn" :class="{ 'disabled': isGenerating }" @click="handleAITryOnMyModel">
							<view class="aitryon-action-icon">👤</view>
							<text class="aitryon-action-text">我的模特</text>
						</view>
					</view>
				</view>
				<view class="aitryon-popup-footer">
					<button class="aitryon-generate-btn" :class="{ 'disabled': isGenerating }" :disabled="isGenerating" @click="confirmAITryOn">
						<text v-if="!isGenerating">立即生成</text>
						<text v-else>生成中...</text>
					</button>
				</view>
			</view>
		</view>
		
		<!-- 服务保障弹窗 -->
		<view class="service-popup" v-if="showServicePopup" @click="closeServicePopup">
			<view class="service-popup-content" @click.stop>
				<view class="service-popup-header">
					<text class="service-popup-title">安心保障</text>
					<view class="service-popup-close" @click="closeServicePopup">×</view>
				</view>
				<scroll-view scroll-y class="service-popup-body">
					<view class="service-popup-item">
						<view class="service-popup-icon">✓</view>
						<view class="service-popup-text">
							<text class="service-popup-item-title">免费上门退换</text>
							<text class="service-popup-item-desc">售后时效内申请退换货,选择上门取件优先AI商城城城城物流服务,无需支付退换货运费;选择自寄,售后完成后补首重运费。</text>
						</view>
						<text class="service-popup-arrow">></text>
					</view>
					<view class="service-popup-item">
						<view class="service-popup-icon">✓</view>
						<view class="service-popup-text">
							<text class="service-popup-item-title">上门换新</text>
							<text class="service-popup-item-desc">售后换货时,一次上门取旧送新,先发出新商品,快递员上门配送新商品的同时取回原商品。</text>
						</view>
						<text class="service-popup-arrow">></text>
					</view>
					<view class="service-popup-item">
						<view class="service-popup-icon">✓</view>
						<view class="service-popup-text">
							<text class="service-popup-item-title">闪电退款</text>
							<text class="service-popup-item-desc">AI商城优质用户提交售后申请退货时,满足相关条件可立即退款</text>
						</view>
						<text class="service-popup-arrow">></text>
					</view>
					<view class="service-popup-item">
						<view class="service-popup-icon">✓</view>
						<view class="service-popup-text">
							<text class="service-popup-item-title">7天价保</text>
							<text class="service-popup-item-desc">在下单或签收7天内,商品出现降价可享受价保服务(商品在消费者下单后因参与百亿补贴、政府补贴等活动导致降价不支持价保),可点击">"了解详细规则</text>
						</view>
						<text class="service-popup-arrow">></text>
					</view>
					<view class="service-popup-item">
						<view class="service-popup-icon">✓</view>
						<view class="service-popup-text">
							<text class="service-popup-item-title">供应商售后</text>
							<text class="service-popup-item-desc">由AI商城指定供应商提供售后服务</text>
						</view>
						<text class="service-popup-arrow">></text>
					</view>
					<view class="service-popup-item">
						<view class="service-popup-icon">✓</view>
						<view class="service-popup-text">
							<text class="service-popup-item-title">买一试三</text>
							<text class="service-popup-item-desc">购买多款世友"买一"商品,可享受买一试三服务</text>
						</view>
						<text class="service-popup-arrow">></text>
					</view>
				</scroll-view>
				<view class="service-popup-footer">
					<button class="service-add-cart-btn" @click.stop="handleServiceAddToCart">加入购物车</button>
					<button class="service-buy-now-btn" @click.stop="handleServiceBuyNow">到手价¥{{ selectedSku ? (selectedSku.salePrice || selectedSku.price || productDetail.price) : productDetail.price }} 立即购买</button>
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
	import { listAddress, getAddress, addAddress, updateAddress, delAddress, setDefaultAddress } from '@/api/app/address'
	import { getUserProfile } from '@/api/system/user'
	import config from '@/config'
	import { chatAPI } from '@/services/api'
	export default {
		data() {
			return {
				productId: '',
				loading: false,
				isNavigating: false, // 是否正在导航中，防止重复点击
				currentImageIndex: 0, // 当前图片索引
				activeAction: null, // 当前激活的操作按钮
				productDetail: {
					id: '',
				name: '商品详情加载中...',
				price: '0.00',
				originalPrice: null, // 原价
				stock: 0,
				description: '暂无商品描述'
				},
				productImages: [],
				// SKU相关
				skuList: [], // 商品SKU列表
				showSkuSelector: false, // 是否显示SKU选择器
				showServicePopup: false, // 是否显示服务保障弹窗
				showAITryOnPopup: false, // 是否显示AI试衣弹窗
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
				displaySpecs: [], // 展示的规格信息列表
				userAddress: null, // 用户默认地址
				addressList: [], // 用户地址列表
				// 地址编辑弹窗相关
				showAddressEditPopup: false, // 是否显示地址编辑弹窗（地址列表）
				// AI试衣弹窗相关
				aitryonModelList: [
					{ name: '模特1', url: 'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_models/02.png' },
					{ name: '模特2', url: 'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_models/01.png' },
					{ name: '模特3', url: 'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_models/03.png' }
				],
				tempSelectedModelIndex: 0, // 临时选中的模特索引
				tempSelectedModelUrl: '', // 临时选中的模特URL
				isGenerating: false, // 是否正在生成AI试衣图片
				generateTaskId: '', // 生成任务ID
				generateTaskNum: 0, // 轮询次数
				generateIntervalId: null, // 轮询定时器
				showModelPreview: false, // 是否显示模特图片预览
				previewModelIndex: 0, // 预览的模特索引
				previewModelUrl: '', // 预览的模特URL
				generateError: '' // 生成错误信息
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
			// 加载用户地址
			this.loadUserAddress()
			// 初始化AI试衣模特列表，尝试加载用户保存的模特照片
			this.initAITryOnModelList()
		},
		onShow() {
			// 检查是否是从登录页返回的
			const pages = getCurrentPages()
			if (pages.length > 0) {
				const currentPage = pages[pages.length - 1]
				const prevPage = pages.length > 1 ? pages[pages.length - 2] : null
				
				// 如果上一页是登录页，说明是从登录页返回的
				if (prevPage && prevPage.route === 'pages/login') {
					// 获取保存的来源页面
					const fromPage = uni.getStorageSync('productDetailFromPage')
					if (fromPage && fromPage !== '/pages/productDetail/productDetail') {
						// 清除保存的来源页面
						uni.removeStorageSync('productDetailFromPage')
						// 返回到来源页面
						setTimeout(() => {
							if (fromPage === '/pages/index' || fromPage === '/pages/cart/cart' || fromPage === '/pages/mine/index' || fromPage === '/pages/category/index') {
								uni.switchTab({
									url: fromPage
								})
							} else {
								uni.navigateBack({
									delta: 1,
									fail: () => {
										// 如果返回失败，跳转到来源页面
										uni.reLaunch({
											url: fromPage
										})
									}
								})
							}
						}, 100)
						return
					}
				}
			}
			
			// 页面显示时也检查登录状态（处理从登录页返回或其他情况）
			if (!this.checkLogin()) {
				return
			}
			
			// 如果已经加载过商品ID，但商品详情为空，重新加载
			if (this.productId && (!this.productDetail || !this.productDetail.id)) {
				this.loadProductDetail()
			}
			// 重新加载用户地址（可能从地址选择页面返回）
			this.loadUserAddress()
			// 如果地址编辑弹窗是打开的，重新加载地址列表
			if (this.showAddressEditPopup) {
				this.loadAddressList()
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
						
						// 获取来源页面（上一页）
						let fromPage = '/pages/index' // 默认返回首页
						if (pages.length > 1) {
							const prevPage = pages[pages.length - 2]
							fromPage = '/' + prevPage.route
							// 如果是tabBar页面，需要特殊处理
							if (prevPage.route === 'pages/index' || prevPage.route === 'pages/cart/cart' || 
								prevPage.route === 'pages/mine/index' || prevPage.route === 'pages/category/index') {
								fromPage = '/' + prevPage.route
							}
						}
						
						// 保存来源页面，用于返回时使用
						uni.setStorageSync('productDetailFromPage', fromPage)
						
						// 保存商品ID，登录后可以重新加载
						if (currentOptions.id) {
							uni.setStorageSync('pendingProductDetail', {
								productId: currentOptions.id,
								fromPage: currentRoute
							})
						}
						
						// 设置登录授权标志
						setAllowLoginAccess(true)
						
						// 使用 navigateTo 而不是 reLaunch，保留页面栈
						uni.navigateTo({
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
					return;
				}
				
				// 设置导航状态，防止重复点击
				this.isNavigating = true;
				
				// 获取页面栈
				const pages = getCurrentPages();
				
				try {
					// 检查上一页是否是登录页
					if (pages.length > 1) {
						const prevPage = pages[pages.length - 2]
						// 如果上一页是登录页，返回到保存的来源页面
						if (prevPage && prevPage.route === 'pages/login') {
							const fromPage = uni.getStorageSync('productDetailFromPage') || '/pages/index'
							uni.removeStorageSync('productDetailFromPage')
							this.isNavigating = false;
							
							// 返回到来源页面
							if (fromPage === '/pages/index' || fromPage === '/pages/cart/cart' || 
								fromPage === '/pages/mine/index' || fromPage === '/pages/category/index') {
								uni.switchTab({
									url: fromPage,
									complete: () => {
										setTimeout(() => {
											this.isNavigating = false;
										}, 500);
									}
								});
							} else {
								// 先返回登录页，再返回到来源页面
								uni.navigateBack({
									delta: 1,
									success: () => {
										// 登录页会自动处理返回逻辑
										setTimeout(() => {
											this.isNavigating = false;
										}, 500);
									},
									fail: () => {
										// 如果返回失败，直接跳转到来源页面
										uni.reLaunch({
											url: fromPage,
											complete: () => {
												setTimeout(() => {
													this.isNavigating = false;
												}, 500);
											}
										});
									}
								});
							}
							return;
						}
					}
					
					// 如果页面栈中有上一页，则返回
					if (pages.length > 1) {
						uni.navigateBack({
							delta: 1,
							success: () => {
								// 返回成功，状态会在页面销毁时重置
							},
							fail: (err) => {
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
						// 没有上一页，检查是否有保存的来源页面
						const fromPage = uni.getStorageSync('productDetailFromPage')
						if (fromPage) {
							uni.removeStorageSync('productDetailFromPage')
							this.isNavigating = false;
							
							if (fromPage === '/pages/index' || fromPage === '/pages/cart/cart' || 
								fromPage === '/pages/mine/index' || fromPage === '/pages/category/index') {
								uni.switchTab({
									url: fromPage,
									complete: () => {
										setTimeout(() => {
											this.isNavigating = false;
										}, 500);
									}
								});
							} else {
								uni.reLaunch({
									url: fromPage,
									complete: () => {
										setTimeout(() => {
											this.isNavigating = false;
										}, 500);
									}
								});
							}
						} else {
							// 没有上一页，直接跳转到首页
							this.isNavigating = false;
							uni.switchTab({
								url: '/pages/index',
								fail: () => {
									uni.reLaunch({
										url: '/pages/index'
									});
								},
								complete: () => {
									setTimeout(() => {
										this.isNavigating = false;
									}, 500);
								}
							});
						}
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
						},
						complete: () => {
							setTimeout(() => {
								this.isNavigating = false;
							}, 500);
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
					
					// 处理原价
					let originalPrice = null
					// 尝试多种可能的字段名
					const originalPriceValue = product.originalPrice || product.marketPrice || product.listPrice || product.oldPrice
					if (originalPriceValue != null && originalPriceValue !== '') {
						const originalPriceNum = typeof originalPriceValue === 'string' ? parseFloat(String(originalPriceValue).replace(/[^\d.]/g, '')) : Number(originalPriceValue) || 0
						if (originalPriceNum > priceNumber && originalPriceNum > 0) {
							originalPrice = originalPriceNum.toFixed(2)
						}
					}
					
					// 如果没有原价，尝试从价格计算一个（仅用于测试，实际应该从后端获取）
					if (!originalPrice && priceNumber > 0) {
						// 临时测试：设置一个默认的原价（比如现价的1.5倍）
						// 如果后端有数据，请注释掉下面这行
						originalPrice = (priceNumber * 1.5).toFixed(2)
					}
					
					this.productDetail = {
						id: product.id || product.productId || '',
						name: product.name || product.productName || '商品名称',
						price: priceNumber.toFixed(2),
						originalPrice: originalPrice,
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
						if (res && res.code === 200 && res.rows) {
							this.skuList = res.rows.filter(sku => sku.status === 1) // 只显示启用的SKU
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
										// 忽略解析错误
									}
								}
								this.selectedColor = specInfo.color || firstSku.color
								this.selectedSize = specInfo.size || firstSku.size
							}
						}
					})
					.catch(err => {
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
							// 忽略解析错误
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
			
			// 轮播图切换事件
			onSwiperChange(e) {
				this.currentImageIndex = e.detail.current || 0
			},
			// 处理图集点击
			handleGalleryClick() {
				this.activeAction = 'gallery'
				this.previewImages(this.currentImageIndex)
				setTimeout(() => {
					this.activeAction = null
				}, 300)
			},
			// 处理AI试衣点击
			handleAITryOnClick() {
				this.activeAction = 'aitryon'
				// 显示AI试衣弹窗
				if (this.aitryonModelList && this.aitryonModelList.length > 0) {
					this.tempSelectedModelIndex = 0
					this.tempSelectedModelUrl = this.aitryonModelList[0].url
				} else {
					this.tempSelectedModelIndex = 0
					this.tempSelectedModelUrl = ''
				}
				this.showAITryOnPopup = true
				setTimeout(() => {
					this.activeAction = null
				}, 300)
			},
			// 从相机拍照
			chooseImageFromCamera() {
				uni.chooseImage({
					count: 1,
					sourceType: ['camera'],
					success: (res) => {
						if (res.tempFilePaths && res.tempFilePaths.length > 0) {
							this.goToAITryOnWithImage(res.tempFilePaths[0])
						}
					},
					fail: (err) => {
						uni.showToast({
							title: '拍照失败',
							icon: 'none'
						})
					}
				})
			},
			// 从相册选择
			chooseImageFromAlbum() {
				uni.chooseImage({
					count: 1,
					sourceType: ['album'],
					success: (res) => {
						if (res.tempFilePaths && res.tempFilePaths.length > 0) {
							this.goToAITryOnWithImage(res.tempFilePaths[0])
						}
					},
					fail: (err) => {
						uni.showToast({
							title: '选择图片失败',
							icon: 'none'
						})
					}
				})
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
					fail: () => {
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
				
				// 调用添加购物车API
				addCart(cartData).then(res => {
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
				
				uni.navigateTo({
					url: url,
					fail: () => {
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
			// 带图片跳转到AI试衣页面
			// userImage: 用户上传的模特照片（用于试衣的模特），如果为空则使用用户保存的 modelImage
			// productImage: 商品图片（衣服图片）
			goToAITryOnWithImage(userImage) {
				// 获取当前商品的图片URL（衣服图片）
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
				
				// 如果没有传入 userImage，尝试从用户信息中获取 modelImage
				let modelImage = userImage
				if (!modelImage) {
					// 从 store 中获取用户信息
					const userInfo = this.$store.state.user
					if (userInfo && userInfo.modelImage) {
						// 如果 modelImage 是相对路径，拼接 baseUrl
						if (userInfo.modelImage.startsWith('http://') || userInfo.modelImage.startsWith('https://')) {
							modelImage = userInfo.modelImage
						} else {
							modelImage = config.baseUrl + userInfo.modelImage
						}
					}
				}
				
				// 构建跳转URL，传递商品信息（衣服）和用户选择的模特照片
				// modelImage: 用户上传的模特照片（优先使用传入的，否则使用用户保存的）
				// productImage: 商品图片（衣服）
				let url = `/pages/aitryon/index?productId=${this.productId}&productImage=${encodeURIComponent(productImage)}&productName=${encodeURIComponent(productName)}&clothType=${clothType}`
				if (modelImage) {
					url += `&modelImage=${encodeURIComponent(modelImage)}`
				}
				
				uni.navigateTo({
					url: url,
					fail: () => {
						uni.showToast({
							title: '跳转失败，请重试',
							icon: 'none'
						})
					}
				})
			},
			// 跳转到AI试衣页面（底部操作栏使用，保持原有逻辑）
			goToAITryOn() {
				// 显示AI试衣弹窗
				if (this.aitryonModelList && this.aitryonModelList.length > 0) {
					this.tempSelectedModelIndex = 0
					this.tempSelectedModelUrl = this.aitryonModelList[0].url
				} else {
					this.tempSelectedModelIndex = 0
					this.tempSelectedModelUrl = ''
				}
				this.showAITryOnPopup = true
			},
			// 使用已保存的模特照片
			useSavedModelImage() {
				// 从 store 中获取用户信息
				const userInfo = this.$store.state.user
				if (userInfo && userInfo.modelImage) {
					// 如果 modelImage 是相对路径，拼接 baseUrl
					let modelImage = userInfo.modelImage
					if (!modelImage.startsWith('http://') && !modelImage.startsWith('https://')) {
						modelImage = config.baseUrl + modelImage
					}
					this.goToAITryOnWithImage(modelImage)
				} else {
					// 如果没有保存的模特照片，尝试从 API 获取
					getUserProfile().then(response => {
						if (response.data && response.data.modelImage) {
							let modelImage = response.data.modelImage
							if (!modelImage.startsWith('http://') && !modelImage.startsWith('https://')) {
								modelImage = config.baseUrl + modelImage
							}
							this.goToAITryOnWithImage(modelImage)
						} else {
							uni.showToast({
								title: '请先上传模特照片',
								icon: 'none'
							})
						}
					}).catch(() => {
						uni.showToast({
							title: '获取模特照片失败',
							icon: 'none'
						})
					})
				}
			},
			// 关闭AI试衣弹窗
			closeAITryOnPopup() {
				if (this.isGenerating) {
					uni.showToast({
						title: '生成中，请稍候...',
						icon: 'none'
					})
					return
				}
				// 清理定时器
				if (this.generateIntervalId) {
					clearInterval(this.generateIntervalId)
					this.generateIntervalId = null
				}
				this.showAITryOnPopup = false
			},
			
			// AI试衣弹窗中滑动切换模特
			onAITryOnModelSwiperChange(e) {
				if (this.isGenerating) {
					return // 生成中不允许切换
				}
				this.tempSelectedModelIndex = e.detail.current
				if (this.aitryonModelList[this.tempSelectedModelIndex]) {
					this.tempSelectedModelUrl = this.aitryonModelList[this.tempSelectedModelIndex].url
				}
			},
			
			// AI试衣弹窗中上传图片
			handleAITryOnUpload() {
				if (this.isGenerating) {
					return
				}
				uni.chooseImage({
					count: 1,
					sourceType: ['camera'],
					success: (res) => {
						if (res.tempFilePaths && res.tempFilePaths.length > 0) {
							this.replaceMyModelImage(res.tempFilePaths[0])
						}
					},
					fail: () => {
						uni.showToast({
							title: '取消拍照',
							icon: 'none'
						})
					}
				})
			},
			
			// AI试衣弹窗中从相册选择
			handleAITryOnAlbum() {
				if (this.isGenerating) {
					return
				}
				uni.chooseImage({
					count: 1,
					sourceType: ['album'],
					success: (res) => {
						if (res.tempFilePaths && res.tempFilePaths.length > 0) {
							this.replaceMyModelImage(res.tempFilePaths[0])
						}
					},
					fail: () => {
						uni.showToast({
							title: '取消选择',
							icon: 'none'
						})
					}
				})
			},
			
			// AI试衣弹窗中从我的模特照片获取
			handleAITryOnMyModel() {
				if (this.isGenerating) {
					return
				}
				// 从 store 中获取用户信息
				const userInfo = this.$store.state.user
				if (userInfo && userInfo.modelImage) {
					let modelImage = userInfo.modelImage
					if (!modelImage.startsWith('http://') && !modelImage.startsWith('https://')) {
						modelImage = config.baseUrl + modelImage
					}
					this.addModelToAITryOnList(modelImage, '我的模特照片')
				} else {
					// 如果没有保存的模特照片，尝试从 API 获取
					getUserProfile().then(response => {
						if (response.data && response.data.modelImage) {
							let modelImage = response.data.modelImage
							if (!modelImage.startsWith('http://') && !modelImage.startsWith('https://')) {
								modelImage = config.baseUrl + modelImage
							}
							this.addModelToAITryOnList(modelImage, '我的模特照片')
						} else {
							uni.showToast({
								title: '请先上传模特照片',
								icon: 'none'
							})
						}
					}).catch(() => {
						uni.showToast({
							title: '获取模特照片失败',
							icon: 'none'
						})
					})
				}
			},
			
			// 添加模特到AI试衣列表
			addModelToAITryOnList(imageUrl, name = '我的照片') {
				// 检查是否已经存在相同的照片
				const existingIndex = this.aitryonModelList.findIndex(m => m.url === imageUrl)
				if (existingIndex >= 0) {
					// 如果已存在，直接选中
					this.tempSelectedModelIndex = existingIndex
					this.tempSelectedModelUrl = imageUrl
					return
				}
				
				// 添加到列表开头
				const customModel = {
					name: name,
					url: imageUrl
				}
				this.aitryonModelList.unshift(customModel)
				// 设置为当前选中的模特
				this.tempSelectedModelIndex = 0
				this.tempSelectedModelUrl = imageUrl
			},
			
			// 替换"我的模特照片"
			replaceMyModelImage(imageUrl) {
				// 查找"我的模特照片"的索引
				const myModelIndex = this.aitryonModelList.findIndex(m => m.name === '我的模特照片')
				
				if (myModelIndex >= 0) {
					// 如果存在"我的模特照片"，替换它
					this.aitryonModelList[myModelIndex].url = imageUrl
					// 如果当前选中的是"我的模特照片"，更新选中的URL
					if (this.tempSelectedModelIndex === myModelIndex) {
						this.tempSelectedModelUrl = imageUrl
					}
					// 切换到"我的模特照片"
					this.tempSelectedModelIndex = myModelIndex
					this.tempSelectedModelUrl = imageUrl
				} else {
					// 如果不存在"我的模特照片"，添加到列表开头
					this.aitryonModelList.unshift({
						name: '我的模特照片',
						url: imageUrl
					})
					this.tempSelectedModelIndex = 0
					this.tempSelectedModelUrl = imageUrl
				}
			},
			
			// 预览模特图片
			previewModelImage(index) {
				if (this.isGenerating) {
					return
				}
				
				if (!this.aitryonModelList || this.aitryonModelList.length === 0) {
					return
				}
				
				if (this.aitryonModelList[index]) {
					this.previewModelIndex = index
					this.previewModelUrl = this.aitryonModelList[index].url
					this.showModelPreview = true
				}
			},
			
			// 关闭模特图片预览
			closeModelPreview() {
				this.showModelPreview = false
				this.previewModelIndex = 0
				this.previewModelUrl = ''
			},
			
			// 确认AI试衣并生成
			confirmAITryOn() {
				if (this.isGenerating) {
					return
				}
				
				if (!this.tempSelectedModelUrl) {
					uni.showToast({
						title: '请选择模特',
						icon: 'none'
					})
					return
				}
				
				// 获取商品图片
				const productImage = this.productImages && this.productImages.length > 0 
					? this.productImages[0] 
					: '/static/logo.png'
				
				// 判断是上衣还是下装
				const productName = this.productDetail.name || '商品'
				const name = productName.toLowerCase()
				let clothType = 'top' // 默认上衣
				if (name.includes('下装') || name.includes('裤子') || name.includes('裙') ||
					name.includes('短裤') || name.includes('长裤') || name.includes('牛仔裤')) {
					clothType = 'bottom'
				}
				
				// 开始生成
				this.startGenerate(productImage, this.tempSelectedModelUrl, clothType)
			},
			
			// 开始生成AI试衣图片
			startGenerate(productImage, modelImage, clothType) {
				this.isGenerating = true
				this.generateTaskNum = 0
				this.generateError = '' // 清除之前的错误提示
				
				// 构建请求参数
				const cloth = {
					top_garment_url: clothType === 'top' ? productImage : '',
					bottom_garment_url: clothType === 'bottom' ? productImage : '',
					person_image_url: modelImage
				}
				
				// 调用生成API
				chatAPI.trycloth(cloth)
					.then(async res => {
						// 检查响应状态
						if (!res.ok) {
							if (res.status === 401) {
								// 认证失败
								const errorData = await res.json().catch(() => ({ msg: '认证失败，请重新登录' }))
								this.isGenerating = false
								uni.showModal({
									title: '提示',
									content: errorData.msg || '认证失败，请先登录',
									showCancel: false,
									success: (modalRes) => {
										if (modalRes.confirm) {
											uni.reLaunch({
												url: '/pages/login'
											})
										}
									}
								})
								return
							}
							throw new Error(`HTTP error! status: ${res.status}`)
						}
						return res.json()
					})
					.then(res => {
						if (!res) return // 如果是401已经处理，直接返回
						
						if (res.code === 200) {
							this.generateTaskId = res.data
							this.generateTaskNum = 0
							uni.showToast({
								title: '开始生成，请稍候...',
								icon: 'none',
								duration: 2000
							})
							
							// 开始轮询获取结果
							this.generateIntervalId = setInterval(() => {
								this.generateTaskNum += 1
								if (this.generateTaskNum > 20) {
									// 超时
									clearInterval(this.generateIntervalId)
									this.isGenerating = false
									this.generateError = '该图片不符合要求'
									// 3秒后自动清除错误提示
									setTimeout(() => {
										this.generateError = ''
									}, 3000)
								} else {
									this.checkGenerateResult()
								}
							}, 5000)
						} else {
							this.isGenerating = false
							this.generateError = '该图片不符合要求'
							// 3秒后自动清除错误提示
							setTimeout(() => {
								this.generateError = ''
							}, 3000)
						}
					})
					.catch(err => {
						this.isGenerating = false
						this.generateError = '该图片不符合要求'
						// 3秒后自动清除错误提示
						setTimeout(() => {
							this.generateError = ''
						}, 3000)
					})
			},
			
			// 检查生成结果
			checkGenerateResult() {
				chatAPI.getcloth(this.generateTaskId)
					.then(async res => {
						// 检查响应状态
						if (!res.ok) {
							if (res.status === 401) {
								// 认证失败
								const errorData = await res.json().catch(() => ({ msg: '认证失败，请重新登录' }))
								this.isGenerating = false
								clearInterval(this.generateIntervalId)
								uni.showModal({
									title: '提示',
									content: errorData.msg || '认证失败，请先登录',
									showCancel: false,
									success: (modalRes) => {
										if (modalRes.confirm) {
											uni.reLaunch({
												url: '/pages/login'
											})
										}
									}
								})
								return
							}
							throw new Error(`HTTP error! status: ${res.status}`)
						}
						return res.json()
					})
					.then(res => {
						if (!res) return // 如果是401已经处理，直接返回
						
						if (res.code === 200) {
							// 生成成功
							const generatedImageUrl = res.data
							this.isGenerating = false
							clearInterval(this.generateIntervalId)
							
							// 替换当前选中的模特图片
							if (this.aitryonModelList[this.tempSelectedModelIndex]) {
								this.aitryonModelList[this.tempSelectedModelIndex].url = generatedImageUrl
								this.aitryonModelList[this.tempSelectedModelIndex].name = '生成效果'
								this.tempSelectedModelUrl = generatedImageUrl
							}
							
							// 清除错误提示
							this.generateError = ''
							
							uni.showToast({
								title: '生成成功',
								icon: 'success'
							})
						} else if (res.code === 202) {
							// 任务还在处理中，继续等待
						} else if (res.code === 500) {
							// 任务失败
							this.isGenerating = false
							clearInterval(this.generateIntervalId)
							this.generateError = '该图片不符合要求'
							// 3秒后自动清除错误提示
							setTimeout(() => {
								this.generateError = ''
							}, 3000)
						}
					})
					.catch(err => {
						// 如果是在轮询过程中出错，可以考虑停止轮询
						if (this.generateTaskNum > 10) {
							this.isGenerating = false
							clearInterval(this.generateIntervalId)
							this.generateError = '该图片不符合要求'
							// 3秒后自动清除错误提示
							setTimeout(() => {
								this.generateError = ''
							}, 3000)
						}
					})
			},
			
			// 选择预设模特（保留原有方法，可能其他地方会用到）
			choosePresetModel() {
				// 显示AI试衣弹窗
				if (this.aitryonModelList && this.aitryonModelList.length > 0) {
					this.tempSelectedModelIndex = 0
					this.tempSelectedModelUrl = this.aitryonModelList[0].url
				} else {
					this.tempSelectedModelIndex = 0
					this.tempSelectedModelUrl = ''
				}
				this.showAITryOnPopup = true
			},
			// 初始化AI试衣模特列表
			async initAITryOnModelList() {
				try {
					// 确保aitryonModelList已初始化
					if (!this.aitryonModelList || this.aitryonModelList.length === 0) {
						this.aitryonModelList = [
							{ name: '模特1', url: 'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_models/02.png' },
							{ name: '模特2', url: 'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_models/01.png' },
							{ name: '模特3', url: 'https://bailian-bmp-prod.oss-cn-beijing.aliyuncs.com/public/img_to_img/ai_tryon/tryon_models/03.png' }
						]
					}
					// 尝试从用户信息中加载保存的模特照片
					const userInfo = this.$store.state.user
					if (userInfo && userInfo.modelImage) {
						let modelImage = userInfo.modelImage
						if (!modelImage.startsWith('http://') && !modelImage.startsWith('https://')) {
							modelImage = config.baseUrl + modelImage
						}
						// 检查是否已存在
						const existingIndex = this.aitryonModelList.findIndex(m => m.url === modelImage)
						if (existingIndex < 0) {
							this.aitryonModelList.unshift({ name: '我的模特照片', url: modelImage })
						}
					} else {
						// 如果store中没有，从API获取
						const response = await getUserProfile()
						if (response.data && response.data.modelImage) {
							let modelImage = response.data.modelImage
							if (!modelImage.startsWith('http://') && !modelImage.startsWith('https://')) {
								modelImage = config.baseUrl + modelImage
							}
							const existingIndex = this.aitryonModelList.findIndex(m => m.url === modelImage)
							if (existingIndex < 0) {
								this.aitryonModelList.unshift({ name: '我的模特照片', url: modelImage })
							}
						}
					}
				} catch (error) {
					// 静默失败，不影响页面正常使用
				}
			},
			// 处理模特图片加载错误
			handleModelImageError(e) {
				// 图片加载失败时的处理
			},
			
			// 加载用户地址
			loadUserAddress() {
				// 检查是否已登录
				if (!getToken()) {
					return
				}
				
				// 优先检查缓存中是否有选中的地址（从地址选择页面返回）
				const selectedAddress = uni.getStorageSync('selectedAddress')
				if (selectedAddress && selectedAddress.addressId) {
					// 使用选中的地址
					this.userAddress = {
						adressId: selectedAddress.addressId,
						receiverName: selectedAddress.receiverName,
						phone: selectedAddress.phone,
						province: selectedAddress.province,
						city: selectedAddress.city,
						district: selectedAddress.district,
						detailAddress: selectedAddress.detailAddress,
						region: selectedAddress.fullAddress ? selectedAddress.fullAddress.replace(selectedAddress.detailAddress || '', '') : ''
					}
					return
				}
				
				// 如果没有选中的地址，获取默认地址
				listAddress({ isDefault: 1 })
					.then(res => {
						if (res && res.code === 200 && res.rows && res.rows.length > 0) {
							// 获取默认地址
							this.userAddress = res.rows[0]
						} else {
							// 如果没有默认地址，获取第一个地址
							listAddress({})
								.then(res2 => {
									if (res2 && res2.code === 200 && res2.rows && res2.rows.length > 0) {
										this.userAddress = res2.rows[0]
									} else {
										this.userAddress = null
									}
								})
								.catch(() => {
									this.userAddress = null
								})
						}
					})
					.catch(() => {
						this.userAddress = null
					})
			},
			// 获取完整地址
			getFullAddress(address) {
				if (!address) return ''
				
				// 优先使用province、city、district字段
				if (address.province || address.city || address.district) {
					return `${address.province || ''}${address.city || ''}${address.district || ''}${address.detailAddress || ''}`
				}
				
				// 如果没有这些字段，使用region字段
				if (address.region) {
					return `${address.region}${address.detailAddress || ''}`
				}
				
				// 最后使用detailAddress
				return address.detailAddress || ''
			},
			// 获取截止时间（动态显示当前时间或17:00）
			getCutoffTime() {
				const now = new Date()
				const hour = now.getHours()
				const minute = now.getMinutes()
				
				// 如果当前时间在17:00之前，显示17:00
				if (hour < 17) {
					return '17:00'
				} else {
					// 如果当前时间在17:00之后，显示明天的17:00
					return '明日17:00'
				}
			},
			// 获取配送标签（明日达/后日达）
			getDeliveryTag() {
				const now = new Date()
				const hour = now.getHours()
				
				// 如果当前时间在17:00之前，预计明天送达
				if (hour < 17) {
					return '明日达'
				} else {
					// 如果当前时间在17:00之后，预计后天送达
					return '后日达'
				}
			},
			// 获取预计送达日期
			getDeliveryDate() {
				const now = new Date()
				const hour = now.getHours()
				let deliveryDate = new Date()
				
				// 如果当前时间在17:00之前，预计明天送达
				if (hour < 17) {
					deliveryDate.setDate(now.getDate() + 1)
				} else {
					// 如果当前时间在17:00之后，预计后天送达
					deliveryDate.setDate(now.getDate() + 2)
				}
				
				// 格式化日期为"X月XX日送达"
				const month = deliveryDate.getMonth() + 1
				const day = deliveryDate.getDate()
				
				// 处理跨年情况
				const currentYear = now.getFullYear()
				const deliveryYear = deliveryDate.getFullYear()
				if (deliveryYear > currentYear) {
					return `${deliveryYear}年${month}月${day}日送达`
				}
				
				return `${month}月${day}日送达`
			},
			// 处理配送信息点击
			handleDeliveryClick() {
				// 打开地址编辑弹窗（显示地址列表）
				this.openAddressEditPopup()
			},
			// 打开地址编辑弹窗（显示地址列表）
			async openAddressEditPopup() {
				// 加载地址列表
				await this.loadAddressList()
				this.showAddressEditPopup = true
			},
			// 关闭地址编辑弹窗
			closeAddressEditPopup() {
				this.showAddressEditPopup = false
			},
			// 加载地址列表
			async loadAddressList() {
				try {
					const res = await listAddress({})
					if (res && res.code === 200 && res.rows) {
						this.addressList = res.rows
					} else {
						this.addressList = []
					}
				} catch (error) {
					this.addressList = []
				}
			},
			// 编辑地址项
			editAddressItem(address) {
				// 关闭地址列表弹窗
				this.showAddressEditPopup = false
				
				// 跳转到地址编辑页面
				const addressId = address.id || address.adressId
				uni.navigateTo({
					url: `/pages/orders/address?id=${addressId}`
				})
			},
			// 复制地址
			copyAddress(address) {
				const fullAddress = this.getFullAddress(address)
				const addressText = `${address.receiverName} ${address.phone} ${fullAddress}`
				
				// #ifdef H5
				// H5平台使用clipboard API
				if (navigator.clipboard) {
					navigator.clipboard.writeText(addressText).then(() => {
						uni.showToast({
							title: '已复制到剪贴板',
							icon: 'success'
						})
					}).catch(() => {
						uni.showToast({
							title: '复制失败',
							icon: 'none'
						})
					})
				} else {
					// 降级方案：创建临时input元素
					const input = document.createElement('input')
					input.value = addressText
					document.body.appendChild(input)
					input.select()
					document.execCommand('copy')
					document.body.removeChild(input)
					uni.showToast({
						title: '已复制到剪贴板',
						icon: 'success'
					})
				}
				// #endif
				
				// #ifndef H5
				// 小程序平台使用uni.setClipboardData
				uni.setClipboardData({
					data: addressText,
					success: () => {
						uni.showToast({
							title: '已复制到剪贴板',
							icon: 'success'
						})
					},
					fail: () => {
						uni.showToast({
							title: '复制失败',
							icon: 'none'
						})
					}
				})
				// #endif
			},
			// 设为默认地址
			async toggleDefaultAddress(address) {
				const addressId = address.id || address.adressId
				const isCurrentlyDefault = address.isDefault === 1
				
				// 如果已经是默认地址，直接取消默认
				if (isCurrentlyDefault) {
					await this.updateAddressDefaultStatus(addressId, 0)
				} else {
					// 设置为默认地址
					try {
						uni.showLoading({
							title: '设置中...'
						})
						
						const setRes = await setDefaultAddress(addressId)
						
						uni.hideLoading()
						
						if (setRes && setRes.code === 200) {
							uni.showToast({
								title: '设置成功',
								icon: 'success'
							})
							
							// 重新加载地址列表和当前使用的地址
							await this.loadAddressList()
							await this.loadUserAddress()
						} else {
							uni.showToast({
								title: setRes.msg || '设置失败',
								icon: 'none'
							})
						}
					} catch (error) {
						uni.hideLoading()
						uni.showToast({
							title: '设置失败',
							icon: 'none'
						})
					}
				}
			},
			// 更新地址的默认状态
			async updateAddressDefaultStatus(addressId, isDefault) {
				try {
					uni.showLoading({
						title: isDefault ? '设置中...' : '取消中...'
					})
					
					// 先获取地址信息
					const addressRes = await getAddress(addressId)
					if (!addressRes || addressRes.code !== 200 || !addressRes.data) {
						uni.hideLoading()
						uni.showToast({
							title: '获取地址信息失败',
							icon: 'none'
						})
						return
					}
					
					const addressData = addressRes.data
					
					// 更新地址的默认状态
					const updateData = {
						adressId: addressId,
						receiverName: addressData.receiverName,
						phone: addressData.phone,
						region: addressData.region,
						province: addressData.province,
						city: addressData.city,
						district: addressData.district,
						detailAddress: addressData.detailAddress,
						isDefault: isDefault,
						status: addressData.status || 1
					}
					
					const updateRes = await updateAddress(updateData)
					
					uni.hideLoading()
					
					if (updateRes && updateRes.code === 200) {
						uni.showToast({
							title: isDefault ? '设置成功' : '已取消默认',
							icon: 'success'
						})
						
						// 重新加载地址列表和当前使用的地址
						await this.loadAddressList()
						await this.loadUserAddress()
					} else {
						uni.showToast({
							title: updateRes.msg || '操作失败',
							icon: 'none'
						})
					}
				} catch (error) {
					uni.hideLoading()
					uni.showToast({
						title: '操作失败',
						icon: 'none'
					})
				}
			},
			// 新增收货地址
			addNewAddress() {
				// 关闭地址编辑弹窗
				this.showAddressEditPopup = false
				// 跳转到新增地址页面
				uni.navigateTo({
					url: '/pages/orders/address'
				})
			},
			// 删除地址
			deleteAddressItem(address) {
				uni.showModal({
					title: '提示',
					content: '确定要删除这个收货地址吗？',
					success: async (res) => {
						if (res.confirm) {
							try {
								uni.showLoading({
									title: '删除中...'
								})
								
								const addressId = address.id || address.adressId
								const delRes = await delAddress(addressId)
								
								uni.hideLoading()
								
								if (delRes && delRes.code === 200) {
									uni.showToast({
										title: '删除成功',
										icon: 'success'
									})
									
									// 重新加载地址列表和当前使用的地址
									await this.loadAddressList()
									await this.loadUserAddress()
								} else {
									uni.showToast({
										title: delRes.msg || '删除失败',
										icon: 'none'
									})
								}
							} catch (error) {
								uni.hideLoading()
								uni.showToast({
									title: '删除失败',
									icon: 'none'
								})
							}
						}
					}
				})
			},
			// 处理服务保障点击
			handleServiceClick() {
				this.showServicePopup = true
			},
			// 关闭服务保障弹窗
			closeServicePopup() {
				this.showServicePopup = false
			},
			// 服务保障弹窗中点击加入购物车
			handleServiceAddToCart() {
				this.showServicePopup = false
				setTimeout(() => {
					this.addToCart()
				}, 300)
			},
			// 服务保障弹窗中点击立即购买
			handleServiceBuyNow() {
				this.showServicePopup = false
				setTimeout(() => {
					this.buyNow()
				}, 300)
			},
			// 处理促销优惠点击
			handlePromotionClick() {
				uni.showToast({
					title: '促销优惠',
					icon: 'none'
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
	justify-content: flex-start;
	padding: 20rpx 30rpx;
	background: transparent;
	position: fixed;
	top: 0;
	left: 0;
	right: 0;
	z-index: 100;
	pointer-events: none; /* 让背景可点击 */
}

.page-header > * {
	pointer-events: auto; /* 按钮可点击 */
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

/* 图片右下角操作按钮 */
.image-actions {
	position: absolute;
	bottom: 30rpx;
	right: 30rpx;
	display: flex;
	flex-direction: row;
	gap: 0;
	z-index: 20;
	background-color: rgba(128, 128, 128, 0.9);
	backdrop-filter: blur(10rpx);
	border-radius: 8rpx;
	padding: 0;
	overflow: hidden;
}

.action-btn {
	background-color: transparent;
	border: none;
	padding: 10rpx 16rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	transition: all 0.3s;
	position: relative;
}

.action-btn:not(:last-child)::after {
	content: '';
	position: absolute;
	right: 0;
	top: 50%;
	transform: translateY(-50%);
	width: 1rpx;
	height: 60%;
	background-color: rgba(0, 0, 0, 0.2);
}

.action-btn:active {
	background-color: rgba(0, 0, 0, 0.1);
}

.action-btn.active {
	background-color: rgba(80, 80, 80, 0.95);
}

.action-text {
	font-size: 20rpx;
	color: rgba(255, 255, 255, 0.8);
	font-weight: 500;
	white-space: nowrap;
	transition: color 0.3s;
}

.action-btn.active .action-text {
	color: #fff;
}

.product-info {
	padding: 30rpx;
	background-color: #fff;
	margin-bottom: 20rpx;
}

.price-row {
	display: flex;
	align-items: center;
	justify-content: space-between;
	margin-bottom: 15rpx;
}

.price-left {
	display: flex;
	align-items: center;
	flex: 1;
}

.product-price {
	font-size: 40rpx;
	color: #ff6600;
	font-weight: bold;
	margin-right: 20rpx;
}

.original-price {
	font-size: 24rpx;
	color: #999;
	text-decoration: line-through;
}

.sold-count {
	font-size: 24rpx;
	color: #999;
	white-space: nowrap;
}

.product-name {
	font-size: 32rpx;
	color: #333;
	font-weight: bold;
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
	flex: 1;
	width: 0;
	white-space: nowrap;
}

.specs-list {
	display: inline-flex;
	align-items: center;
	gap: 20rpx;
	padding-right: 60rpx;
	white-space: nowrap;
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

/* 配送信息、服务保障、促销优惠 */
.delivery-info,
.service-guarantee,
.promotion-offer {
	background-color: #fff;
	margin-bottom: 20rpx;
	padding: 0 30rpx;
}

.info-item {
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 24rpx 0;
	border-bottom: 1rpx solid #f0f0f0;
}

.info-item:last-child {
	border-bottom: none;
}

.info-left {
	display: flex;
	align-items: center;
	flex: 1;
	min-width: 0;
}

.info-icon {
	font-size: 36rpx;
	margin-right: 20rpx;
	color: #666;
	width: 40rpx;
	text-align: center;
}

.info-content {
	flex: 1;
	display: flex;
	flex-direction: column;
}

.info-arrow {
	font-size: 28rpx;
	color: #999;
	margin-left: 20rpx;
}

/* 配送信息样式 */
.delivery-main {
	display: flex;
	align-items: center;
	margin-bottom: 8rpx;
	flex-wrap: wrap;
}

.delivery-tag {
	font-size: 26rpx;
	color: #ff6600;
	font-weight: 500;
	margin-right: 10rpx;
}

.delivery-text {
	font-size: 26rpx;
	color: #333;
}

.delivery-time {
	color: #ff6600;
}

.delivery-date {
	font-size: 26rpx;
	color: #ff6600;
	margin-left: 4rpx;
}

.delivery-detail {
	display: flex;
	align-items: center;
	margin-bottom: 8rpx;
	font-size: 24rpx;
	color: #333;
}

.delivery-address {
	color: #333;
}

.delivery-separator {
	color: #e0e0e0;
	margin: 0 10rpx;
}

.delivery-fee {
	color: #ff6600;
}

.delivery-logistics {
	display: flex;
	align-items: center;
	font-size: 24rpx;
}

.logistics-name {
	color: #ff6600;
	margin-right: 8rpx;
}

.logistics-desc {
	color: #333;
}

.logistics-desc .logistics-tag {
	color: #ff6600;
}

/* 服务保障样式 */
.service-scroll-view {
	flex: 1;
	width: 0;
	white-space: nowrap;
}

.service-content {
	display: inline-flex;
	align-items: center;
	font-size: 26rpx;
	white-space: nowrap;
	padding-right: 20rpx;
}

.service-item {
	color: #333;
}

.service-dot {
	color: #999;
	margin: 0 8rpx;
}

.service-info-icon {
	font-size: 20rpx;
	color: #999;
	margin-left: 4rpx;
	width: 24rpx;
	height: 24rpx;
	display: inline-flex;
	align-items: center;
	justify-content: center;
	border-radius: 50%;
	background-color: #f0f0f0;
}

/* 促销优惠样式 */
.promotion-content {
	display: flex;
	align-items: center;
}

.promotion-title {
	font-size: 28rpx;
	color: #ff6600;
	font-weight: bold;
	margin-right: 12rpx;
}

.promotion-tag {
	font-size: 24rpx;
	color: #ff6600;
	background-color: #fff5f0;
	padding: 4rpx 12rpx;
	border-radius: 4rpx;
	border: 1rpx solid #ff6600;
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
	z-index: 999;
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

/* 服务保障弹窗 */
.service-popup {
	position: fixed;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background-color: rgba(0, 0, 0, 0.5);
	z-index: 999;
	display: flex;
	align-items: flex-end;
}

.service-popup-content {
	width: 100%;
	background-color: #fff;
	border-radius: 30rpx 30rpx 0 0;
	max-height: 80vh;
	display: flex;
	flex-direction: column;
}

.service-popup-header {
	display: flex;
	align-items: center;
	justify-content: center;
	padding: 30rpx;
	border-bottom: 1rpx solid #f0f0f0;
	position: relative;
}

.service-popup-title {
	font-size: 36rpx;
	font-weight: bold;
	color: #333;
}

.service-popup-close {
	position: absolute;
	right: 30rpx;
	width: 60rpx;
	height: 60rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 48rpx;
	color: #999;
}

.service-popup-body {
	flex: 1;
	overflow-y: auto;
	padding: 0;
}

.service-popup-item {
	display: flex;
	align-items: flex-start;
	padding: 30rpx;
	border-bottom: 1rpx solid #f0f0f0;
}

.service-popup-item:last-child {
	border-bottom: none;
}

.service-popup-icon {
	width: 48rpx;
	height: 48rpx;
	border-radius: 50%;
	background-color: #ff6600;
	color: #fff;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 28rpx;
	font-weight: bold;
	margin-right: 20rpx;
	flex-shrink: 0;
}

.service-popup-text {
	flex: 1;
	display: flex;
	flex-direction: column;
}

.service-popup-item-title {
	font-size: 30rpx;
	font-weight: bold;
	color: #333;
	margin-bottom: 12rpx;
	display: block;
}

.service-popup-item-desc {
	font-size: 26rpx;
	color: #666;
	line-height: 40rpx;
	display: block;
}

.service-popup-arrow {
	font-size: 28rpx;
	color: #999;
	margin-left: 20rpx;
	flex-shrink: 0;
}

.service-popup-footer {
	display: flex;
	align-items: center;
	padding: 20rpx 30rpx;
	border-top: 1rpx solid #f0f0f0;
	background-color: #fff;
	gap: 20rpx;
}

.service-add-cart-btn,
.service-buy-now-btn {
	flex: 1;
	height: 88rpx;
	line-height: 88rpx;
	border-radius: 44rpx;
	font-size: 28rpx;
	border: none;
	text-align: center;
}

.service-add-cart-btn {
	background-color: #ff9500;
	color: #fff;
}

.service-buy-now-btn {
	background-color: #ff6600;
	color: #fff;
}

/* 地址编辑弹窗（地址列表） */
.address-edit-popup {
	position: fixed;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background-color: rgba(0, 0, 0, 0.5);
	z-index: 999;
	display: flex;
	align-items: flex-end;
}

.address-edit-popup-content {
	width: 100%;
	background-color: #fff;
	border-radius: 30rpx 30rpx 0 0;
	max-height: 80vh;
	height: 80vh;
	display: flex;
	flex-direction: column;
}

.address-edit-popup-header {
	display: flex;
	align-items: center;
	justify-content: center;
	padding: 30rpx;
	border-bottom: 1rpx solid #f0f0f0;
	position: relative;
}

.address-edit-popup-title {
	font-size: 36rpx;
	font-weight: bold;
	color: #333;
}

.address-edit-popup-close {
	position: absolute;
	right: 30rpx;
	width: 60rpx;
	height: 60rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 48rpx;
	color: #999;
}

.address-edit-popup-body {
	flex: 1;
	overflow-y: auto;
	padding: 0;
}

.address-edit-popup-item {
	padding: 30rpx;
	border-bottom: 1rpx solid #f0f0f0;
}

.address-edit-popup-item:last-child {
	border-bottom: none;
}

.address-item-main {
	display: flex;
	align-items: flex-start;
	margin-bottom: 0;
}

.address-edit-popup-icon {
	width: 48rpx;
	height: 48rpx;
	border-radius: 50%;
	background-color: #ff6600;
	color: #fff;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 28rpx;
	margin-right: 20rpx;
	flex-shrink: 0;
}

.address-edit-popup-text {
	flex: 1;
	display: flex;
	flex-direction: column;
}

.address-edit-popup-item-title {
	font-size: 30rpx;
	font-weight: bold;
	color: #333;
	margin-bottom: 12rpx;
	display: block;
}

.address-default-tag {
	font-size: 22rpx;
	color: #ff6600;
	background-color: #fff5f0;
	padding: 4rpx 12rpx;
	border-radius: 4rpx;
	margin-left: 12rpx;
	font-weight: normal;
}

.address-edit-popup-item-desc {
	font-size: 26rpx;
	color: #666;
	line-height: 40rpx;
	display: block;
}

.address-edit-popup-arrow {
	font-size: 28rpx;
	color: #999;
	margin-left: 20rpx;
	flex-shrink: 0;
}

.address-empty {
	display: flex;
	align-items: center;
	justify-content: center;
	padding: 100rpx 30rpx;
}

.address-empty-text {
	font-size: 28rpx;
	color: #999;
}

.address-item-footer {
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding-top: 20rpx;
	margin-top: 20rpx;
	border-top: 1rpx solid #f0f0f0;
}

.address-default-checkbox {
	display: flex;
	align-items: center;
	gap: 12rpx;
}

.checkbox-square {
	width: 40rpx;
	height: 40rpx;
	border: 2rpx solid #ddd;
	border-radius: 4rpx;
	background-color: #fff;
	display: flex;
	align-items: center;
	justify-content: center;
	transition: all 0.3s;
	flex-shrink: 0;
}

.checkbox-square.checked {
	background-color: #ff6600;
	border-color: #ff6600;
}

.check-icon {
	color: #fff;
	font-size: 24rpx;
	font-weight: bold;
}

.checkbox-label {
	font-size: 26rpx;
	color: #333;
}

.address-item-actions {
	display: flex;
	align-items: center;
	gap: 20rpx;
}

.address-action-btn {
	padding: 10rpx 20rpx;
	font-size: 24rpx;
	border-radius: 6rpx;
	border: none;
	line-height: 1;
	background-color: #f5f5f5;
	color: #333;
}

.address-edit-popup-footer {
	padding: 20rpx 30rpx;
	border-top: 1rpx solid #f0f0f0;
	background-color: #fff;
}

.add-address-btn {
	width: 100%;
	height: 88rpx;
	line-height: 88rpx;
	background-color: #ff4444;
	color: #fff;
	border-radius: 0;
	font-size: 32rpx;
	border: none;
	text-align: center;
}

/* AI试衣弹窗样式 */
.aitryon-popup {
	position: fixed;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background: rgba(0, 0, 0, 0.6);
	display: flex;
	align-items: center;
	justify-content: center;
	z-index: 9999;
	animation: fadeIn 0.3s ease;
}

.model-preview-popup {
	z-index: 10000;
}

@keyframes fadeIn {
	from {
		opacity: 0;
	}
	to {
		opacity: 1;
	}
}

.aitryon-popup-content {
	width: 90%;
	max-width: 700rpx;
	background: #ffffff;
	border-radius: 24rpx;
	overflow: hidden;
	display: flex;
	flex-direction: column;
	max-height: 90vh;
	animation: slideUp 0.3s ease;
}

@keyframes slideUp {
	from {
		transform: translateY(100rpx);
		opacity: 0;
	}
	to {
		transform: translateY(0);
		opacity: 1;
	}
}

.aitryon-popup-header {
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 30rpx 30rpx 20rpx;
	border-bottom: 1rpx solid #e2e8f0;
}

.aitryon-popup-title {
	font-size: 36rpx;
	font-weight: 600;
	color: #2d3748;
}

.aitryon-popup-close {
	width: 60rpx;
	height: 60rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	border-radius: 50%;
	background: #f7fafc;
	color: #4a5568;
	font-size: 48rpx;
	line-height: 1;
}

.aitryon-popup-close:active {
	background: #e2e8f0;
}

.aitryon-popup-body {
	flex: 1;
	display: flex;
	flex-direction: column;
	padding: 30rpx 20rpx;
	overflow: hidden;
	box-sizing: border-box;
	position: relative;
}

.aitryon-error-tip {
	width: 100%;
	padding: 20rpx;
	margin-bottom: 20rpx;
	background: #fff5f5;
	border: 1rpx solid #fc8181;
	border-radius: 12rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	animation: slideDown 0.3s ease;
}

@keyframes slideDown {
	from {
		opacity: 0;
		transform: translateY(-20rpx);
	}
	to {
		opacity: 1;
		transform: translateY(0);
	}
}

.aitryon-error-text {
	font-size: 28rpx;
	color: #e53e3e;
	font-weight: 500;
	text-align: center;
}

.aitryon-swiper-wrapper {
	width: 100%;
	height: 600rpx;
	flex-shrink: 0;
	position: relative;
}

.aitryon-model-swiper {
	width: 100%;
	height: 100%;
}

.aitryon-swiper-item {
	display: flex;
	align-items: center;
	justify-content: center;
	padding: 20rpx;
	box-sizing: border-box;
}

.aitryon-model-wrapper {
	width: 100%;
	height: 100%;
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	box-sizing: border-box;
}

.aitryon-model-image-container {
	width: 100%;
	height: 520rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	border-radius: 16rpx;
	background: #f7fafc;
	overflow: hidden;
	position: relative;
	cursor: pointer;
}

.aitryon-model-image-container:active {
	opacity: 0.8;
}

.aitryon-model-image {
	width: 100%;
	height: 100%;
	border-radius: 16rpx;
	background: transparent;
	flex-shrink: 0;
	object-fit: contain;
	display: block;
}

.aitryon-model-name {
	font-size: 28rpx;
	color: #4a5568;
	font-weight: 500;
	text-align: center;
	margin-top: 20rpx;
}

.aitryon-generating-mask {
	position: absolute;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background: rgba(255, 255, 255, 0.95);
	display: flex;
	align-items: center;
	justify-content: center;
	z-index: 100;
	border-radius: 16rpx;
}

.aitryon-generating-content {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
}

.aitryon-generating-icon {
	font-size: 80rpx;
	margin-bottom: 20rpx;
	animation: rotate 2s linear infinite;
}

@keyframes rotate {
	from {
		transform: rotate(0deg);
	}
	to {
		transform: rotate(360deg);
	}
}

.aitryon-generating-text {
	font-size: 32rpx;
	color: #4a5568;
	font-weight: 500;
}

.aitryon-swiper-wrapper.disabled {
	pointer-events: none;
	opacity: 0.6;
}

.aitryon-actions.disabled {
	pointer-events: none;
	opacity: 0.6;
}

.aitryon-action-btn.disabled {
	pointer-events: none;
	opacity: 0.6;
}

.aitryon-generate-btn.disabled {
	opacity: 0.6;
	pointer-events: none;
}

/* 模特图片预览弹窗 */
.model-preview-popup {
	position: fixed;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0;
	background: rgba(0, 0, 0, 0.8);
	display: flex;
	align-items: center;
	justify-content: center;
	z-index: 10000;
	animation: fadeIn 0.3s ease;
}

.model-preview-content {
	width: 90%;
	max-width: 750rpx;
	height: 80vh;
	position: relative;
	display: flex;
	align-items: center;
	justify-content: center;
}

.model-preview-close {
	position: absolute;
	top: -60rpx;
	right: 0;
	width: 60rpx;
	height: 60rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	border-radius: 50%;
	background: rgba(255, 255, 255, 0.9);
	color: #2d3748;
	font-size: 48rpx;
	line-height: 1;
	z-index: 10001;
}

.model-preview-close:active {
	background: rgba(255, 255, 255, 0.7);
}

.model-preview-image {
	width: 100%;
	height: 100%;
	max-width: 100%;
	max-height: 100%;
	object-fit: contain;
}

.aitryon-actions {
	display: flex;
	justify-content: space-around;
	gap: 20rpx;
	margin-top: 30rpx;
	padding-top: 30rpx;
	border-top: 1rpx solid #e2e8f0;
}

.aitryon-action-btn {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding: 20rpx;
	border-radius: 12rpx;
	background: #f7fafc;
	flex: 1;
	transition: all 0.3s ease;
}

.aitryon-action-btn:active {
	background: #e2e8f0;
	transform: scale(0.95);
}

.aitryon-action-icon {
	font-size: 48rpx;
	margin-bottom: 10rpx;
}

.aitryon-action-text {
	font-size: 24rpx;
	color: #4a5568;
}

.aitryon-popup-footer {
	padding: 20rpx 30rpx 30rpx;
	border-top: 1rpx solid #e2e8f0;
}

.aitryon-generate-btn {
	width: 100%;
	height: 88rpx;
	line-height: 88rpx;
	background: #ff4444;
	color: #ffffff;
	border-radius: 0;
	font-size: 32rpx;
	font-weight: 600;
	border: none;
	text-align: center;
}

.aitryon-generate-btn:active {
	opacity: 0.8;
}

</style>
