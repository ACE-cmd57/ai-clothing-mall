<template>
  <view class="category-container">
    <!-- 顶部导航栏 -->
    <view class="top-nav">
      <!-- 返回按钮 -->
      <view class="detail-back-button" @click="handleBackNavigation">
        <text class="detail-back-icon">◁</text>
      </view>
      
      <!-- 顶部搜索框 -->
      <view class="search-header">
        <view class="search-box">
          <input type="text" placeholder="搜索商品..." v-model="searchQuery" @keyup.enter="handleSearch" />
          <image 
            src="/static/images/tabbar/AI查询.png" 
            class="ai-search-icon"
            @click="goToAIMessage"
          ></image>
          <button class="search-btn" @click="handleSearch">搜索</button>
        </view>
      </view>
    </view>
    
    <!-- 主内容区域 -->
    <view class="main-content">
      <!-- 左侧一级分类列表 -->
      <view class="left-category">
        <view 
          v-for="(category, index) in categoryList" 
          :key="category.id"
          class="category-item"
          :class="{ active: currentIndex === index }"
          @click="selectCategory(index, category)"
        >
          {{ category.name }}
        </view>
      </view>
      
      <!-- 右侧二级分类列表 -->
      <view class="right-category">
        <view class="right-header">
          <text class="title">{{ selectedCategory.name || '请选择分类' }}</text>
        </view>
        
        <view class="subcategory-list">
          <view 
            v-for="subcategory in selectedCategory.subcategories || []" 
            :key="subcategory.id"
            class="subcategory-item"
            @click="goToProductList(subcategory)"
          >
            <view class="subcategory-image-container">
              <image 
                :src="subcategory.image || '/static/logo.png'" 
                class="subcategory-image"
                @error="handleImageError($event, subcategory)"
                @load="handleImageLoad($event, subcategory)"
                mode="aspectFill"
                lazy-load
              ></image>
            </view>
            <text class="subcategory-name">{{ subcategory.name }}</text>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 底部导航栏 -->
    <view class="bottom-nav">
      <view class="nav-item" @click="goToHome">
        <image class="nav-icon" src="/static/images/tabbar/home.png"></image>
        <text class="nav-text">首页</text>
      </view>
      <view class="nav-item" @click="goToCart">
        <image class="nav-icon" src="/static/images/tabbar/gwc.png"></image>
        <text class="nav-text">购物车</text>
      </view>
      <view class="nav-item" @click="goToProfile">
        <image class="nav-icon" src="/static/images/tabbar/mine.png"></image>
        <text class="nav-text">个人中心</text>
      </view>
    </view>
  </view>
</template>

<script>
import { listCategory } from '@/api/app/category'
import config from '@/config'

export default {
  data() {
    return {
      searchQuery: '',
      currentIndex: 0,
      categoryList: [],
      selectedCategory: {},
      loading: false
    };
  },
  
  onLoad(options) {
    // 记录页面访问
    this.recordPageVisit('category', options);
    
    // 加载分类数据
    this.loadCategories();
    
    // 如果有目标分类参数，自动选中对应分类
    if (options && options.targetCategory) {
      this.targetCategory = decodeURIComponent(options.targetCategory);
    }
    if (options && options.targetCategoryId) {
      this.targetCategoryId = decodeURIComponent(options.targetCategoryId);
    }
  },
  
  methods: {
    // 加载分类数据
    async loadCategories() {
      if (this.loading) return;
      
      this.loading = true;
      listCategory().then(response => {
        const cats = response.data || response.rows || [];
        // 统一规范字段，包含图片URL
        const normalized = cats.map(item => {
          // 调试：打印原始数据
          // console.log('分类原始数据:', item);
          
          /**
           * 图片路径处理说明：
           * 
           * 1. 后端上传路径配置（application.yml）：
           *    ruoyi.profile: D:/ruoyi/uploadPath
           * 
           * 2. 后端静态资源配置（ResourcesConfig.java）：
           *    - 访问URL前缀：/profile/**
           *    - 实际存储路径：file:D:/ruoyi/uploadPath/
           *    示例：访问 /profile/upload/category/image.jpg 
           *         实际文件：D:/ruoyi/uploadPath/upload/category/image.jpg
           * 
           * 3. 图片上传接口：
           *    - 单个上传：POST /common/upload
           *    - 多个上传：POST /common/uploads
           *    - 返回的fileName格式：/profile/upload/yyyyMMdd/文件名.扩展名
           * 
           * 4. 图片访问方式：
           *    - 完整URL：http://localhost:8080/profile/upload/category/image.jpg
           *    - 相对路径：/profile/upload/category/image.jpg
           *    - 静态资源：/static/images/category/image.jpg（前端静态资源目录）
           * 
           * 5. 数据库存储格式：
           *    - 推荐：/profile/upload/category/image.jpg（通过上传接口获取）
           *    - 或者：/static/images/category/image.jpg（前端静态资源）
           */
          
          // 处理图片URL：如果是相对路径且以/static开头，确保路径正确
          let imageUrl = item.categoryImageUrl || item.image || item.imageUrl || null;
          if (imageUrl) {
            /**
             * 图片路径处理逻辑（按优先级）：
             * 1. http:// 或 https:// 开头的完整URL - 直接使用（支持外部图片、CDN等）
             * 2. /profile/ 路径 - 后端上传的文件，需要拼接baseUrl
             * 3. /static/ 路径 - 前端静态资源，uni-app自动处理
             * 4. 相对路径 - 添加/前缀
             */
            // 1. 如果是完整URL（http:// 或 https://），直接使用，支持外部图片服务器
            if (imageUrl.startsWith('http://') || imageUrl.startsWith('https://')) {
              // 保持原样，直接使用完整URL（支持CDN、外部图片等）
              // 示例：https://cdn.example.com/images/category.jpg
            } 
            // 2. /profile/ 路径（后端上传的文件，映射到服务器文件系统）
            // 示例：/profile/upload/20250101/image.jpg
            // 前端需要拼接baseUrl才能访问：http://localhost:8080/profile/upload/...
            else if (imageUrl.startsWith('/profile/')) {
              // 在uni-app中，/profile/路径需要拼接baseUrl才能访问后端服务器上的文件
              // 因为这是后端服务器的资源路径，不是前端静态资源
              const baseUrl = config.baseUrl || 'http://localhost:8080';
              imageUrl = baseUrl + imageUrl; // 拼接完整URL
            }
            // 3. /static/ 路径（前端静态资源目录，uni-app会自动处理）
            // 示例：/static/images/category/image.jpg
            else if (imageUrl.startsWith('/static/')) {
              // 保持原样，uni-app会自动映射到项目根目录的static文件夹
            }
            // 4. 相对路径（不以/开头），添加/前缀
            // 示例：static/images/category/image.jpg -> /static/images/category/image.jpg
            else if (!imageUrl.startsWith('/')) {
              imageUrl = '/' + imageUrl;
            }
            // 5. 其他以/开头的路径，保持原样
          }
          return {
            id: item.categoryId || item.id,
            name: item.categoryName || item.name,
            parentId: item.parentId || item.parent_id || item.pid || null,
            image: imageUrl,
            subcategories: item.subcategories || item.children || []
          };
        });
        // 若后端未返回树结构，则基于 parentId 组装二级分类
        const hasProvidedTree = normalized.some(c => c.subcategories && c.subcategories.length > 0);
        if (hasProvidedTree) {
          this.categoryList = normalized.map(({ id, name, image, subcategories }) => {
            // 处理子分类的图片URL
            const processedSubcategories = subcategories.map(sub => {
              let subImage = sub.categoryImageUrl || sub.image || sub.imageUrl || null;
              if (subImage) {
                if (subImage.startsWith('http://') || subImage.startsWith('https://')) {
                  // 完整URL，保持原样
                } else if (subImage.startsWith('/profile/')) {
                  // /profile/路径需要拼接baseUrl
                  const baseUrl = config.baseUrl || 'http://localhost:8080';
                  subImage = baseUrl + subImage;
                } else if (subImage.startsWith('/static/')) {
                  // /static/路径，保持原样
                } else if (!subImage.startsWith('/')) {
                  subImage = '/' + subImage;
                }
              }
              return {
                ...sub,
                image: subImage
              };
            });
            return { 
              id, 
              name, 
              image,
              subcategories: processedSubcategories
            };
          });
        } else {
          // 基于 parentId 组装树形结构
          const idToNode = {};
          // 第一遍：创建所有节点，包含图片信息
          normalized.forEach(c => {
            // 处理图片URL：确保路径格式正确
            let imageUrl = c.image;
            if (imageUrl) {
              // 去除前后空格
              imageUrl = imageUrl.trim();
              // 处理不同类型的路径
              if (imageUrl.startsWith('http://') || imageUrl.startsWith('https://')) {
                // 完整URL，保持原样
              } else if (imageUrl.startsWith('/profile/')) {
                // /profile/路径需要拼接baseUrl
                const baseUrl = config.baseUrl || 'http://localhost:8080';
                imageUrl = baseUrl + imageUrl;
              } else if (!imageUrl.startsWith('/')) {
                // 如果不是以/开头，添加/
                imageUrl = '/' + imageUrl;
              }
            }
            // 创建节点对象，确保包含所有必要的字段
            idToNode[c.id] = { 
              id: c.id, 
              name: c.name, 
              image: imageUrl || null,  // 确保即使为空也保留字段
              subcategories: [] 
            }; 
          });
          // 第二遍：建立父子关系
          const roots = [];
          normalized.forEach(c => {
            if (c.parentId && idToNode[c.parentId]) {
              // 将子节点添加到父节点的 subcategories
              // 注意：这里 push 的是引用，所以子节点的 image 已经被正确设置
              idToNode[c.parentId].subcategories.push(idToNode[c.id]);
            } else {
              // 根节点
              roots.push(idToNode[c.id]);
            }
          });
          this.categoryList = roots.length > 0 ? roots : Object.values(idToNode);
        }
        // 为子分类设置图片，优先使用数据库返回的图片URL，如果没有则使用默认占位图
        this.categoryList.forEach(category => {
          if (category.subcategories) {
            category.subcategories.forEach(sub => {
              // 如果数据库中没有图片URL，使用默认占位图
              // 更严格的检查：包括null、undefined、空字符串、'null'字符串等情况
              if (!sub.image || String(sub.image).trim() === '' || String(sub.image).trim() === 'null' || sub.image === null) {
                sub.image = '/static/logo.png';
              } else {
                // 确保图片路径格式正确：去除前后空格
                sub.image = String(sub.image).trim();
                // 处理不同类型的路径
                if (sub.image.startsWith('http://') || sub.image.startsWith('https://')) {
                  // 完整URL，保持原样
                } else if (sub.image.startsWith('/profile/')) {
                  // /profile/路径需要拼接baseUrl才能访问后端服务器
                  const baseUrl = config.baseUrl || 'http://localhost:8080';
                  sub.image = baseUrl + sub.image;
                } else if (sub.image.startsWith('/static/')) {
                  // /static/路径，保持原样（uni-app会自动处理）
                } else if (!sub.image.startsWith('/')) {
                  // 相对路径，添加/前缀
                  sub.image = '/' + sub.image;
                }
              }
            });
          }
        });
        // 默认选中 & 精确跳转
        if (this.categoryList.length > 0) {
          // 先按 id 匹配
          if (this.targetCategoryId) {
            const idxById = this.categoryList.findIndex(cat => String(cat.id || '') === String(this.targetCategoryId));
            if (idxById !== -1) {
              this.selectCategory(idxById, this.categoryList[idxById]);
            } else {
              // 再按名称匹配
              if (this.targetCategory) {
                const idxByName = this.categoryList.findIndex(cat => cat.name === this.targetCategory);
                if (idxByName !== -1) {
                  this.selectCategory(idxByName, this.categoryList[idxByName]);
                } else {
                  this.selectedCategory = this.categoryList[0];
                }
              } else {
                this.selectedCategory = this.categoryList[0];
              }
            }
          } else if (this.targetCategory) {
            const idxByName = this.categoryList.findIndex(cat => cat.name === this.targetCategory);
            if (idxByName !== -1) {
              this.selectCategory(idxByName, this.categoryList[idxByName]);
            } else {
              this.selectedCategory = this.categoryList[0];
            }
          } else {
            this.selectedCategory = this.categoryList[0];
          }
        }
        this.loading = false;
      }).catch(error => {
        console.error('加载分类失败:', error);
        this.loading = false;
        
        // 检查是否为认证错误
        if (error === '无效的会话，或者会话已过期，请重新登录。' || error.code === 401) {
          // 显示更明确的提示并引导用户登录
          uni.showModal({
            title: '需要登录',
            content: '访问分类需要先登录账户',
            confirmText: '去登录',
            cancelText: '取消',
            success: (res) => {
              if (res.confirm) {
                // 设置登录授权标志并跳转到登录页
                const { setAllowLoginAccess } = require('@/permission');
                setAllowLoginAccess(true);
                
                // 保存当前页面信息，登录成功后可以返回
                uni.setStorageSync('pendingAction', {
                  type: 'returnToCategory',
                  data: {}
                });
                
                uni.reLaunch({ url: '/pages/login' });
              }
            }
          });
        } else {
          // 其他错误情况
          uni.showToast({
            title: '加载分类失败，请重试',
            icon: 'none'
          });
        }
      });
    },
    
    selectCategory(index, category) {
      this.currentIndex = index;
      this.selectedCategory = category;
    },
    
    goToProductList(subcategory) {
      // 跳转到商品列表页面，并传递分类参数
      uni.navigateTo({
        url: `/pages/product/list?categoryId=${subcategory.id}&categoryName=${encodeURIComponent(subcategory.name)}`
      });
    },
    
    // 处理搜索
    handleSearch() {
      if (this.searchQuery.trim() !== '') {
        // 跳转到商品列表页面，并传递搜索关键词
        uni.navigateTo({
          url: `/pages/product/list?keyword=${encodeURIComponent(this.searchQuery.trim())}`,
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
    
    // 跳转到AI智能对话页面
    goToAIMessage() {
      uni.navigateTo({
        url: '/pages/aimessage/index',
        animationType: 'slide-in-right',
        animationDuration: 300
      });
    },
    
    // 底部导航方法
    goToHome() {
      uni.switchTab({
        url: '/pages/index'
      });
    },
    goToCart() {
      uni.switchTab({
        url: '/pages/cart/cart'
      });
    },
    goToProfile() {
      uni.switchTab({
        url: '/pages/mine/index'
      });
    },
    
    // 处理图片加载成功
    handleImageLoad(e, subcategory) {
      // 图片加载成功
    },
    
    // 处理图片加载失败
    handleImageError(e, subcategory) {
      // 图片加载失败时回退到占位图
      if (e && e.target) {
        const currentSrc = e.target.src;
        const originalImage = subcategory.image || '';
        
        // 如果当前src不是logo，且尝试的路径确实存在，可能是路径解析问题
        // 在uni-app中，某些平台可能需要使用相对路径或特殊格式
        if (currentSrc && currentSrc !== '/static/logo.png' && currentSrc.indexOf('logo.png') === -1) {
          // 如果原始路径以/static/开头，尝试直接使用（在H5平台应该可以）
          // 但在小程序平台可能需要使用@/static/或者相对路径
          // 这里统一使用logo作为占位图
          e.target.src = '/static/logo.png';
        }
      }
    },
    handleBackNavigation() {
      // 增强的返回处理
      this.recordNavigationAction('back_from_category');
      
      try {
        // 获取当前页面栈，检查是否有上一页
        const pages = getCurrentPages();
        console.log('当前页面栈长度:', pages.length);
        
        if (pages.length > 1) {
          // 尝试返回上一页
          uni.navigateBack({
            delta: 1,
            animationType: 'slide-out-right',
            animationDuration: 300,
            fail: (err) => {
              console.error('返回上一页失败:', err);
              // 如果无法返回，跳转到首页
              this.switchToHome();
            }
          });
        } else {
          console.log('页面栈长度不足，直接跳转到首页');
          // 页面栈中只有当前页面，直接跳转到首页
          this.switchToHome();
        }
      } catch (error) {
        console.error('返回处理异常:', error);
        // 出现异常时也跳转到首页
        this.switchToHome();
      }
    },
    
    // 跳转到首页的方法，抽取为独立函数便于重用
    switchToHome() {
      uni.switchTab({
        url: '/pages/index',
        success: () => {
          this.recordNavigationAction('fallback_to_home');
        },
        fail: (err) => {
          console.error('跳转到首页失败:', err);
          // 最后兜底方案，使用reLaunch确保能跳转到首页
          uni.reLaunch({
            url: '/pages/index'
          });
        }
      });
    },
    
    recordPageVisit(pageType, options) {
      try {
        const visitRecord = {
          type: 'page_visit',
          page: pageType,
          options: options || {},
          timestamp: new Date().toISOString(),
          userAgent: navigator.userAgent,
          referrer: document.referrer
        };
        
        let pageVisits = uni.getStorageSync('pageVisits') || [];
        pageVisits.push(visitRecord);
        
        // 限制记录数量
        if (pageVisits.length > 100) {
          pageVisits = pageVisits.slice(-50);
        }
        
        uni.setStorageSync('pageVisits', pageVisits);
      } catch (error) {
        console.log('记录页面访问失败:', error);
      }
    },
    
    recordNavigationAction(action) {
      try {
        const navigationRecord = {
          action: action,
          page: 'category',
          timestamp: new Date().toISOString(),
          currentCategory: this.selectedCategory.name || 'none'
        };
        
        let navigationActions = uni.getStorageSync('navigationActions') || [];
        navigationActions.push(navigationRecord);
        
        if (navigationActions.length > 50) {
          navigationActions = navigationActions.slice(-30);
        }
        
        uni.setStorageSync('navigationActions', navigationActions);
      } catch (error) {
        console.log('记录导航操作失败:', error);
      }
    }
  }
};
</script>

<style lang="scss" scoped>
.category-container {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background-color: #f5f5f5;
}

.top-nav {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  padding: 20rpx 30rpx;
  background-color: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  z-index: 10;
  position: relative;
}

.search-header {
  width: 100%;
  display: flex;
  justify-content: flex-end;
  margin-left: 0;
}

.search-box {
  display: flex;
  align-items: center;
  background: var(--brand-bg-primary, rgba(255, 255, 255, 0.9));
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border: 1px solid var(--brand-border-light, rgba(0, 0, 0, 0.1));
  border-radius: 30px;
  padding: 8px 15px;
  box-shadow: var(--brand-shadow-light, 0 2px 8px rgba(0, 0, 0, 0.05));
  transition: all 0.3s ease;
  width: 85%; /* 设置搜索框宽度为100%以完全展开 */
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

.detail-back-button {
  position: absolute;
  left: 30rpx;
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
  z-index: 10;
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

.main-content {
  display: flex;
  flex: 1;
  overflow: hidden;
}

.left-category {
  width: 90px;
  background-color: #f5f5f5;
  overflow-y: auto;
}

.category-item {
  position: relative;
  padding: 16px 8px;
  text-align: center;
  font-size: 14px;
  color: #666;
  transition: all 0.3s;
  background-color: #f5f5f5;
}

.category-item.active {
  color: #FF6B6B;
  background-color: #fff;
  font-weight: 500;
}

.active-indicator {
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 3px;
  height: 18px;
  background-color: #FF6B6B;
  border-radius: 0 3px 3px 0;
}

/* 分类项动画 */
.category-item {
  animation: slideInLeft 0.5s ease forwards;
  opacity: 0;
  transform: translateX(-20rpx);
}

.category-item:nth-child(1) { animation-delay: 0.1s; }
.category-item:nth-child(2) { animation-delay: 0.15s; }
.category-item:nth-child(3) { animation-delay: 0.2s; }
.category-item:nth-child(4) { animation-delay: 0.25s; }
.category-item:nth-child(5) { animation-delay: 0.3s; }

@keyframes slideInLeft {
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.right-category {
  flex: 1;
  background-color: #fff;
  overflow-y: auto;
  padding: 16px;
}

.right-header {
  margin-bottom: 16px;
}

.title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.subcategory-list {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.subcategory-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  transition: transform 0.2s;
}

.subcategory-item:active {
  transform: scale(0.95);
}

.subcategory-image-container {
  width: 80px;
  height: 80px;
  border-radius: 12px;
  overflow: hidden;
  margin-bottom: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.subcategory-image {
  width: 100%;
  height: 100%;
}

.subcategory-name {
  font-size: 12px;
  color: #666;
  text-align: center;
  line-height: 1.4;
}

/* 底部导航栏样式 */
.bottom-nav {
  display: flex;
  justify-content: space-around;
  align-items: center;
  background: #fff;
  border-top: 1px solid #eee;
  padding: 10px 0;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 999;
}

.nav-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 5px 0;
  cursor: pointer;
}

.nav-icon {
  width: 24px;
  height: 24px;
  margin-bottom: 4px;
}

.nav-text {
  font-size: 12px;
  color: #666;
  line-height: 1.2;
}

/* 为底部导航栏留出空间 */
.category-container {
  padding-bottom: 60px;
}

/* 响应式设计 */
@media screen and (max-width: 480px) {
  .top-nav {
    padding: 8px 12px;
  }
  
  .search-box {
    padding: 6px 12px;
  }
  
  .search-box input {
    font-size: 13px;
  }
  
  .category-item {
    padding: 14px 6px;
    font-size: 13px;
  }
  
  .right-category {
    padding: 12px;
  }
  
  .subcategory-image-container {
    width: 70px;
    height: 70px;
  }
  
  .subcategory-name {
    font-size: 11px;
  }
}
</style>