<template>
  <view class="address-list-page">
    <!-- 自定义导航栏 -->
    <view class="custom-navbar">
      <view class="navbar-content">
        <view class="back-btn" @click="goBack">
          <image src="/static/fanhui.png" class="back-icon" mode="aspectFit"></image>
        </view>
        <text class="navbar-title">收货地址</text>
        <view class="placeholder"></view>
      </view>
    </view>

    <!-- 地址列表 -->
    <scroll-view class="address-list" scroll-y>
      <!-- 空状态 -->
      <view v-if="addressList.length === 0 && !isLoading" class="empty-state">
        <image src="/static/dizhi.png" class="empty-icon" mode="aspectFit"></image>
        <text class="empty-text">暂无收货地址</text>
        <text class="empty-hint">点击下方按钮添加新地址</text>
      </view>

      <!-- 地址卡片列表 -->
      <view v-else class="address-items">
        <view 
          v-for="(address, index) in addressList" 
          :key="address.id || index"
          class="address-card"
          :class="{ 
            'default-address': address.isDefault, 
            'selectable': mode === 'select',
            'selected': mode === 'select' && isAddressSelected(address)
          }"
          @click="mode === 'select' ? selectAddress(address) : null"
        >
          <!-- 地址头部：姓名 + 手机号 + 标签 -->
          <view class="address-header">
            <view class="user-info">
              <text class="user-name">{{ address.receiverName }}</text>
              <text class="user-phone">{{ address.phone }}</text>
            </view>
            <view class="tag-list">
              <text v-if="address.isDefault" class="tag default-tag">默认</text>
              <text v-if="address.tag" class="tag type-tag">{{ address.tag }}</text>
            </view>
          </view>

          <!-- 详细地址 -->
          <view class="address-detail">
            <text class="address-text">{{ address.fullAddress }}</text>
          </view>

          <!-- 底部操作栏 -->
          <view class="address-footer">
            <!-- 管理模式：显示完整操作 -->
            <template v-if="mode === 'manage'">
              <!-- 左侧：设为默认 -->
              <view class="default-checkbox" @click.stop="toggleDefault(address)">
                <view class="checkbox" :class="{ checked: address.isDefault }">
                  <text v-if="address.isDefault" class="check-icon">✓</text>
                </view>
                <text class="checkbox-label">已默认</text>
              </view>

              <!-- 右侧：操作按钮 -->
              <view class="action-buttons">
                <button class="action-btn delete-btn" @click.stop="deleteAddress(address)">删除</button>
                <button class="action-btn copy-btn" @click.stop="copyAddress(address)">复制</button>
                <button class="action-btn edit-btn" @click.stop="editAddress(address)">修改</button>
              </view>
            </template>
            
            <!-- 选择模式：只显示编辑按钮 -->
            <template v-else>
              <view class="select-mode-footer">
                <button class="edit-btn-select" @click.stop="editAddress(address)">编辑</button>
              </view>
            </template>
          </view>
        </view>
      </view>

      <!-- 加载中 -->
      <view v-if="isLoading" class="loading-view">
        <text class="loading-text">加载中...</text>
      </view>
    </scroll-view>

    <!-- 底部新增按钮 -->
    <view class="footer-btn-wrapper">
      <button class="add-address-btn" @click="addAddress">新增收货地址</button>
    </view>
  </view>
</template>

<script>
import { listAddress, delAddress, setDefaultAddress } from '@/api/app/address'
import { getToken } from '@/utils/auth'

export default {
  data() {
    return {
      isLoading: false,
      addressList: [],
      mode: 'manage' // 'manage' 管理模式 | 'select' 选择模式
    }
  },
  
  onLoad(options) {
    // 判断是否为选择模式
    if (options.mode === 'select') {
      this.mode = 'select'
    }
    this.loadAddressList()
  },
  
  onShow() {
    // 从新增/编辑页面返回时刷新列表
    this.loadAddressList()
    // 如果是选择模式，检查是否需要更新选中的地址
    if (this.mode === 'select') {
      this.updateSelectedAddressIfNeeded()
    }
  },
  
  methods: {
    // 判断地址是否被选中
    isAddressSelected(address) {
      const selectedAddress = uni.getStorageSync('selectedAddress')
      if (!selectedAddress || !selectedAddress.addressId) {
        return false
      }
      return selectedAddress.addressId === address.id
    },
    // 选择地址（选择模式下使用）
    selectAddress(address) {
      // 保存选中的地址到缓存
      uni.setStorageSync('selectedAddress', {
        addressId: address.id,
        receiverName: address.receiverName,
        phone: address.phone,
        province: address.province,
        city: address.city,
        district: address.district,
        detailAddress: address.detailAddress,
        fullAddress: address.fullAddress
      })
      
      // 返回到商品详情页面
      uni.navigateBack({
        delta: 1
      })
    },
    
    // 返回上一页
    goBack() {
      uni.navigateBack({
        delta: 1,
        fail: () => {
          // 如果返回失败，跳转到"我的"页面
          uni.switchTab({
            url: '/pages/mine/index'
          })
        }
      })
    },
    
    // 加载地址列表
    async loadAddressList() {
      // 检查登录状态
      if (!getToken()) {
        uni.showToast({
          title: '请先登录',
          icon: 'none'
        })
        setTimeout(() => {
          uni.navigateTo({
            url: '/pages/login'
          })
        }, 1500)
        return
      }
      
      this.isLoading = true
      
      try {
        const res = await listAddress({})
        
        if (res.code === 200) {
          // 处理地址数据
          this.addressList = (res.rows || []).map(item => {
            // 优先使用后端返回的province, city, district字段，若无则从region中提取
            const province = item.province || this.extractProvince(item.region)
            const city = item.city || this.extractCity(item.region)
            const district = item.district || this.extractDistrict(item.region)
            const region = item.region || `${province} ${city} ${district}`.trim()
            
            return {
              id: item.adressId,  // 注意：数据库字段拼写为 adress_id
              receiverName: item.receiverName,
              phone: item.phone,
              province: province,
              city: city,
              district: district,
              detailAddress: item.detailAddress,
              fullAddress: `${region} ${item.detailAddress}`,
              isDefault: item.isDefault === 1,
              tag: item.addressLabel || ''
            }
          })
          
          // 确保默认地址在第一位（后端已排序，这里作为二次保障）
          this.sortAddressList()
        } else {
          uni.showToast({
            title: res.msg || '加载失败',
            icon: 'none'
          })
        }
        
        this.isLoading = false
      } catch (error) {
        this.isLoading = false
        
        // 如果是401错误，跳转到登录页
        if (error.statusCode === 401 || error.status === 401) {
          uni.showToast({
            title: '请先登录',
            icon: 'none'
          })
          setTimeout(() => {
            uni.navigateTo({
              url: '/pages/login'
            })
          }, 1500)
        } else {
          uni.showToast({
            title: '加载失败，请重试',
            icon: 'none'
          })
        }
      }
    },
    
    // 从region字段提取省份
    extractProvince(region) {
      if (!region) return ''
      const parts = region.split(' ')
      return parts[0] || ''
    },
    
    // 从region字段提取城市
    extractCity(region) {
      if (!region) return ''
      const parts = region.split(' ')
      return parts[1] || ''
    },
    
    // 从region字段提取区县
    extractDistrict(region) {
      if (!region) return ''
      const parts = region.split(' ')
      return parts[2] || ''
    },
    
    // 对地址列表排序：默认地址在前
    sortAddressList() {
      this.addressList.sort((a, b) => {
        // 默认地址排在前面
        if (a.isDefault && !b.isDefault) return -1
        if (!a.isDefault && b.isDefault) return 1
        // 都是默认或都不是默认，保持原顺序
        return 0
      })
    },
    
    // 切换默认地址
    toggleDefault(address) {
      if (address.isDefault) {
        uni.showToast({
          title: '当前已是默认地址',
          icon: 'none'
        })
        return
      }
      
      uni.showModal({
        title: '设置默认地址',
        content: '设置为默认地址后，您的其他默认地址将自动取消。确定继续吗？',
        success: async (res) => {
          if (res.confirm) {
            try {
              uni.showLoading({
                title: '设置中...'
              })
              
              const result = await setDefaultAddress(address.id)
              
              uni.hideLoading()
              
              if (result.code === 200) {
                // 更新本地数据：取消所有默认地址
                this.addressList.forEach(item => {
                  item.isDefault = false
                })
                // 设置当前地址为默认
                address.isDefault = true
                
                // 将默认地址移到列表第一位
                this.sortAddressList()
                
                uni.showToast({
                  title: '设置成功',
                  icon: 'success'
                })
              } else {
                uni.showToast({
                  title: result.msg || '设置失败',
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
        }
      })
    },
    
    // 删除地址
    deleteAddress(address) {
      uni.showModal({
        title: '提示',
        content: '确定要删除这个地址吗？',
        success: async (res) => {
          if (res.confirm) {
            try {
              uni.showLoading({
                title: '删除中...'
              })
              
              const result = await delAddress(address.id)
              
              uni.hideLoading()
              
              if (result.code === 200) {
                // 从列表中移除
                const index = this.addressList.findIndex(item => item.id === address.id)
                if (index > -1) {
                  this.addressList.splice(index, 1)
                }
                
                uni.showToast({
                  title: '删除成功',
                  icon: 'success'
                })
              } else {
                uni.showToast({
                  title: result.msg || '删除失败',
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
    
    // 复制地址
    copyAddress(address) {
      const copyText = `${address.receiverName} ${address.phone}\n${address.fullAddress}`
      
      // #ifdef H5
      // H5环境使用 Clipboard API
      if (navigator.clipboard) {
        navigator.clipboard.writeText(copyText).then(() => {
          uni.showToast({
            title: '地址已复制',
            icon: 'success'
          })
        }).catch(() => {
          uni.showToast({
            title: '复制失败',
            icon: 'none'
          })
        })
      } else {
        // 降级方案
        const textarea = document.createElement('textarea')
        textarea.value = copyText
        document.body.appendChild(textarea)
        textarea.select()
        document.execCommand('copy')
        document.body.removeChild(textarea)
        uni.showToast({
          title: '地址已复制',
          icon: 'success'
        })
      }
      // #endif
      
      // #ifndef H5
      // 小程序和 App 环境使用 uni.setClipboardData
      uni.setClipboardData({
        data: copyText,
        success: () => {
          uni.showToast({
            title: '地址已复制',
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
    
    // 编辑地址
    editAddress(address) {
      // 保存当前编辑的地址ID，用于编辑后更新选中地址
      if (this.mode === 'select') {
        uni.setStorageSync('editingAddressId', address.id)
      }
      uni.navigateTo({
        url: `/pages/orders/address?id=${address.id}`
      })
    },
    // 更新选中的地址（如果编辑的是当前选中的地址）
    updateSelectedAddressIfNeeded() {
      const editingAddressId = uni.getStorageSync('editingAddressId')
      const selectedAddress = uni.getStorageSync('selectedAddress')
      
      // 如果编辑的地址是当前选中的地址，需要更新缓存
      if (editingAddressId && selectedAddress && selectedAddress.addressId === editingAddressId) {
        // 从地址列表中查找更新后的地址信息
        const updatedAddress = this.addressList.find(addr => addr.id === editingAddressId)
        if (updatedAddress) {
          uni.setStorageSync('selectedAddress', {
            addressId: updatedAddress.id,
            receiverName: updatedAddress.receiverName,
            phone: updatedAddress.phone,
            province: updatedAddress.province,
            city: updatedAddress.city,
            district: updatedAddress.district,
            detailAddress: updatedAddress.detailAddress,
            fullAddress: updatedAddress.fullAddress
          })
        }
      }
      
      // 清除编辑标记
      uni.removeStorageSync('editingAddressId')
    },
    
    // 新增地址
    addAddress() {
      uni.navigateTo({
        url: '/pages/orders/address'
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.address-list-page {
  min-height: 100vh;
  background: #f5f5f5;
  display: flex;
  flex-direction: column;
}

/* 自定义导航栏 */
.custom-navbar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  background: #fff;
  border-bottom: 1rpx solid #e5e5e5;
}

.navbar-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 88rpx;
  padding: 0 30rpx;
}

.back-btn {
  width: 80rpx;
  height: 60rpx;
  display: flex;
  align-items: center;
  justify-content: flex-start;
  cursor: pointer;
}

.back-icon {
  width: 40rpx;
  height: 40rpx;
}

.navbar-title {
  font-size: 36rpx;
  font-weight: 500;
  color: #333;
  flex: 1;
  text-align: center;
}

.placeholder {
  width: 80rpx;
}

/* 地址列表容器 */
.address-list {
  flex: 1;
  margin-top: 88rpx;
  padding: 20rpx;
  padding-bottom: 160rpx;
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 200rpx 0;
}

.empty-icon {
  width: 200rpx;
  height: 200rpx;
  margin-bottom: 40rpx;
  opacity: 0.3;
}

.empty-text {
  font-size: 32rpx;
  color: #999;
  margin-bottom: 20rpx;
}

.empty-hint {
  font-size: 28rpx;
  color: #ccc;
}

/* 地址卡片 */
.address-items {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.address-card {
  background: #fff;
  border-radius: 16rpx;
  padding: 30rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.06);
  position: relative;
  transition: all 0.3s ease;
}

/* 选择模式：添加点击效果 */
.address-card.selectable {
  cursor: pointer;
}

.address-card.selectable:active {
  transform: scale(0.98);
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.08);
}

/* 选中状态的地址卡片：浅红色边框 */
.address-card.selectable.selected {
  border: 2rpx solid #ff6b9d;
  box-shadow: 0 2rpx 12rpx rgba(255, 107, 157, 0.2);
}

/* 默认地址卡片：添加特殊样式 */
.address-card.default-address {
  border: 2rpx solid #FF4444;
  box-shadow: 0 4rpx 16rpx rgba(255, 68, 68, 0.15);
}

/* 默认地址且选中状态：保持红色边框，但添加选中效果 */
.address-card.default-address.selected {
  border: 2rpx solid #ff6b9d;
  box-shadow: 0 4rpx 16rpx rgba(255, 107, 157, 0.25);
}

/* 默认地址卡片：左上角标识 */
.address-card.default-address::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 0;
  height: 0;
  border-top: 40rpx solid #FF4444;
  border-right: 40rpx solid transparent;
  border-radius: 16rpx 0 0 0;
}

/* 地址头部 */
.address-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20rpx;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.user-name {
  font-size: 34rpx;
  font-weight: 600;
  color: #333;
}

.user-phone {
  font-size: 30rpx;
  margin-top: 10rpx;
  color: #666;
}

.tag-list {
  display: flex;
  gap: 10rpx;
}

.tag {
  padding: 6rpx 16rpx;
  border-radius: 6rpx;
  font-size: 24rpx;
  line-height: 1;
}

.default-tag {
  background: #ff4444;
  color: #fff;
  border: 1rpx solid #ff4444;
}

.type-tag {
  background: #fff;
  color: #666;
  border: 1rpx solid #e5e5e5;
}

/* 详细地址 */
.address-detail {
  margin-bottom: 30rpx;
}

.address-text {
  font-size: 28rpx;
  color: #666;
  line-height: 1.6;
}

/* 底部操作栏 */
.address-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 20rpx;
  border-top: 1rpx solid #f0f0f0;
}

.default-checkbox {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.checkbox {
  width: 36rpx;
  height: 36rpx;
  border: 2rpx solid #ddd;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
  
  &.checked {
    background: #ff4444;
    border-color: #ff4444;
  }
}

.check-icon {
  color: #fff;
  font-size: 24rpx;
  font-weight: bold;
}

.checkbox-label {
  font-size: 28rpx;
  color: #666;
}

/* 操作按钮 */
.action-buttons {
  display: flex;
  gap: 20rpx;
}

.action-btn {
  padding: 12rpx 24rpx;
  font-size: 28rpx;
  border-radius: 8rpx;
  border: none;
  line-height: 1;
  
  &.delete-btn {
    background: #fff;
    color: #666;
    border: 1rpx solid #e5e5e5;
  }
  
  &.copy-btn {
    background: #fff;
    color: #666;
    border: 1rpx solid #e5e5e5;
  }
  
  &.edit-btn {
    background: #fff;
    color: #666;
    border: 1rpx solid #e5e5e5;
  }
}

/* 选择模式下的编辑按钮 */
.select-mode-footer {
  display: flex;
  justify-content: flex-end;
  width: 100%;
}

.edit-btn-select {
  padding: 12rpx 32rpx;
  font-size: 28rpx;
  border-radius: 8rpx;
  border: none;
  background: #ff4444;
  color: #fff;
  line-height: 1;
}

/* 加载中 */
.loading-view {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60rpx 0;
}

.loading-text {
  font-size: 28rpx;
  color: #999;
}

/* 底部按钮 */
.footer-btn-wrapper {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 20rpx 30rpx;
  padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
  background: #fff;
  box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.05);
  z-index: 100;
}

.add-address-btn {
  width: 100%;
  height: 88rpx;
  background: linear-gradient(135deg, #FF4444 0%, #FF6B6B 100%);
  color: #fff;
  font-size: 32rpx;
  font-weight: 500;
  border-radius: 44rpx;
  border: none;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>
