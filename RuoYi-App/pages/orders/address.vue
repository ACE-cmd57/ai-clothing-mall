<template>
  <view class="address-page">
    <!-- 自定义导航栏 -->
    <view class="custom-navbar">
      <view class="navbar-content">
        <view class="back-btn" @click="goBack">
          <image src="/static/fanhui.png" class="back-icon" mode="aspectFit"></image>
        </view>
        <text class="navbar-title">{{ isEdit ? '编辑收货地址' : '新增收货地址' }}</text>
        <view class="placeholder"></view>
      </view>
    </view>

    <!-- 表单内容 -->
    <view class="form-container">
      <!-- 收货人 -->
      <view class="form-item">
        <text class="label required">收货人</text>
        <view class="input-wrapper">
          <input 
            type="text" 
            v-model="formData.receiverName" 
            placeholder="请填写收货人姓名" 
            class="input-field"
            :class="{ error: errors.receiverName }"
            maxlength="20"
            @blur="validateReceiverName"
          />
        </view>
      </view>
      <view v-if="errors.receiverName" class="error-tip">
        <text class="error-text">{{ errors.receiverName }}</text>
      </view>

      <!-- 手机号 -->
      <view class="form-item">
        <text class="label required">手机号</text>
        <input 
          type="number" 
          v-model="formData.phone" 
          placeholder="请填写收货人手机号" 
          class="input-field"
          :class="{ error: errors.phone }"
          maxlength="11"
          @blur="validatePhone"
        />
      </view>
      <view v-if="errors.phone" class="error-tip">
        <text class="error-text">{{ errors.phone }}</text>
      </view>

      <!-- 地区选择 -->
      <view class="form-item region-item">
        <text class="label required">所在地区</text>
        <view class="region-picker" :class="{ error: errors.region }" @click="openCityPicker">
          <view class="region-display">
            <text v-if="formData.region" class="region-text">{{ formData.region }}</text>
            <text v-if="!formData.region" class="region-placeholder">请选择省、市、区</text>
          </view>
          <text class="arrow">›</text>
        </view>
      </view>
      <view v-if="errors.region" class="error-tip">
        <text class="error-text">{{ errors.region }}</text>
      </view>
      
      <!-- piaoyi-cityPicker 组件 -->
      <piaoyi-cityPicker
        :visible="showCityPicker"
        :column="3"
        :mask-close-able="true"
        :default-value="defaultRegion"
        @confirm="onCityConfirm"
        @cancel="onCityCancel"
      ></piaoyi-cityPicker>

      <!-- 详细地址 -->
      <view class="form-item address-item">
        <text class="label required">详细地址</text>
        <textarea 
          v-model="formData.detailAddress" 
          placeholder="如：XX小区X栋X单元XXX室" 
          class="address-textarea"
          :class="{ error: errors.detailAddress }"
          maxlength="200"
          :auto-height="true"
          @blur="validateDetailAddress"
        ></textarea>
      </view>
      <view v-if="errors.detailAddress" class="error-tip">
        <text class="error-text">{{ errors.detailAddress }}</text>
      </view>

      <!-- 设为默认地址 -->
      <view class="default-switch">
        <view class="switch-label">
          <text class="label-text">设为默认地址</text>
          <text class="hint-text">每个用户只能有一个默认地址</text>
        </view>
        <view class="custom-switch" :class="{ active: formData.isDefault }" @click="toggleDefault">
          <view class="switch-slider"></view>
        </view>
      </view>

      <!-- 地址标签 -->
      <view class="tag-section">
        <text class="section-title">标签（选填）</text>
        <view class="tag-list">
          <!-- 所有标签（包括自定义） -->
          <view 
            v-for="(tag, index) in allTags" 
            :key="index"
            class="tag-item"
            :class="{ 
              active: formData.tag === tag && tag !== '自定义',
              'custom-tag-item': isCustomTag(tag)
            }"
            @click="selectTag(tag)"
          >
            <text class="tag-text">{{ tag }}</text>
            <text v-if="isCustomTag(tag)" class="tag-close" @click.stop="removeCustomTag(tag)">×</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 自定义标签弹窗 -->
    <view v-if="showCustomTagModal" class="modal-overlay" catchtouchmove="true">
      <view class="modal-mask" @tap="closeCustomTagModal">
        <view class="modal-dialog" @tap.stop>
          <view class="modal-header">
            <text class="modal-title">自定义标签</text>
          </view>
          <view class="modal-body">
            <textarea 
              v-model="customTag" 
              placeholder="请输入标签名称（最多6个字）" 
              class="modal-textarea"
              maxlength="6"
              :auto-height="false"
              :show-confirm-bar="false"
              :cursor-spacing="20"
              :focus="showCustomTagModal"
            />
            <text class="modal-hint">{{ customTag.length }}/6</text>
          </view>
          <view class="modal-footer">
            <button class="modal-btn-new cancel-btn-new" @tap="cancelCustomTag">取消</button>
            <button class="modal-btn-new confirm-btn-new" @tap="confirmCustomTag">确定</button>
          </view>
        </view>
      </view>
    </view>

    <!-- 底部确认按钮 -->
    <view class="footer">
      <button 
        class="confirm-btn" 
        :class="{ disabled: isSubmitting || !isFormValid }"
        :disabled="isSubmitting || !isFormValid"
        @click="handleSubmit"
      >
        <text v-if="isSubmitting">保存中...</text>
        <text v-else>{{ isEdit ? '保存' : '新增地址' }}</text>
      </button>
    </view>
    
    <!-- 成功提示动画 -->
    <view v-if="showSuccessAnim" class="success-overlay">
      <view class="success-box">
        <view class="success-icon">✓</view>
        <text class="success-text">{{ isEdit ? '保存成功' : '新增成功' }}</text>
      </view>
    </view>
	</view>
</template>

<script>
import piaoyiCityPicker from '@/uni_modules/piaoyi-cityPicker/components/piaoyi-cityPicker/piaoyi-cityPicker.vue'
import { getAddress, addAddress, updateAddress } from '@/api/app/address'
import { getToken } from '@/utils/auth'

	export default {
  components: {
    piaoyiCityPicker
  },
  
		data() {
			return {
      isEdit: false, // 是否为编辑模式
      addressId: null, // 地址ID（编辑时使用）
      
      // 表单数据
      formData: {
        receiverName: '',
        phone: '',
        region: '',
        province: '',
        city: '',
        district: '',
        detailAddress: '',
        isDefault: false,
        tag: ''
      },
      
      // 表单验证错误
      errors: {
        receiverName: '',
        phone: '',
        region: '',
        detailAddress: ''
      },
      
      // 城市选择器
      showCityPicker: false,
      defaultRegion: '', // 默认地区编码或数组
      
      // 地址标签
      tags: ['学校', '家', '公司', '购物', '秒送/外卖'],
      customTags: [], // 用户自定义的标签列表
      showCustomTagModal: false, // 显示自定义标签弹窗
      customTag: '', // 自定义标签内容
      
      // 提交状态
      isSubmitting: false,
      showSuccessAnim: false
    }
  },
  
  computed: {
    // 表单是否有效
    isFormValid() {
      return this.formData.receiverName.trim() !== '' &&
             this.formData.phone.trim() !== '' &&
             this.formData.region.trim() !== '' &&
             this.formData.detailAddress.trim() !== '' &&
             !this.errors.receiverName &&
             !this.errors.phone &&
             !this.errors.region &&
             !this.errors.detailAddress
    },
    
    // 所有标签（预设 + 自定义 + "自定义"按钮）
    allTags() {
      return [...this.tags, ...this.customTags, '自定义']
    }
  },
  
  onLoad(options) {
    // 加载自定义标签
    this.loadCustomTags()
    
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
    
    // 如果有addressId，则为编辑模式
    if (options.id) {
      this.isEdit = true
      this.addressId = options.id
      this.loadAddressData(options.id)
    }
  },
  
		methods: {
    // 返回上一页
    goBack() {
      uni.navigateBack({
        delta: 1
      })
    },
    
    // 加载地址数据（编辑模式）
    async loadAddressData(id) {
      try {
        uni.showLoading({
          title: '加载中...'
        })
        
        const res = await getAddress(id)
        
        uni.hideLoading()
        
        if (res.code === 200 && res.data) {
          const data = res.data
          // 解析region字段（格式如："浙江省 杭州市 西湖区"）
          const regionParts = (data.region || '').split(' ')
          
          this.formData = {
            receiverName: data.receiverName || '',
            phone: data.phone || '',
            region: data.region || '',
            province: regionParts[0] || '',
            city: regionParts[1] || '',
            district: regionParts[2] || '',
            detailAddress: data.detailAddress || '',
            isDefault: data.isDefault === 1,
            tag: data.addressLabel || ''
          }
        } else {
          uni.showToast({
            title: res.msg || '加载失败',
            icon: 'none'
          })
        }
      } catch (error) {
        uni.hideLoading()
        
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
            title: '加载失败',
            icon: 'none'
          })
        }
      }
    },
    
    // 选择联系人
    selectContact() {
      uni.showToast({
        title: '选择联系人功能开发中',
        icon: 'none'
      })
    },
    
    // 打开城市选择器
    openCityPicker() {
      // 如果已有选择的地区，可以设置为默认值
      if (this.formData.province && this.formData.city && this.formData.district) {
        this.defaultRegion = [this.formData.province, this.formData.city, this.formData.district]
      }
      this.showCityPicker = true
    },
    
    // 城市选择确认
    onCityConfirm(val) {
      if (!val) {
        this.showCityPicker = false
        return
      }
      
      // 直接使用组件提供的省市区字段
      if (val.provinceName && val.cityName && val.areaName) {
        this.formData.province = val.provinceName
        this.formData.city = val.cityName
        this.formData.district = val.areaName
        this.formData.region = `${val.provinceName} ${val.cityName} ${val.areaName}`
      } else if (val.name) {
        // 如果没有分开的字段，使用完整名称
        this.formData.region = val.name
      } else {
        uni.showToast({
          title: '地区数据异常',
          icon: 'none'
        })
      }
      
      this.showCityPicker = false
    },
    
    // 城市选择取消
    onCityCancel() {
      this.showCityPicker = false
      
      // 清除地区错误
      this.errors.region = ''
    },
    
    // 默认地址开关
    // 切换默认地址状态
    toggleDefault() {
      const newValue = !this.formData.isDefault
      
      // 如果是设置为默认地址，显示确认提示
      if (newValue) {
        uni.showModal({
          title: '提示',
          content: '设置为默认地址后，您的其他默认地址将自动取消。确定继续吗？',
          success: (res) => {
            if (res.confirm) {
              this.formData.isDefault = true
            }
            // 用户取消时不做任何操作，保持当前状态
          }
        })
      } else {
        this.formData.isDefault = false
      }
    },
    
    // 判断是否为自定义标签
    isCustomTag(tag) {
      return this.customTags.includes(tag)
    },
    
    // 选择标签
    selectTag(tag) {
      if (tag === '自定义') {
        // 点击"自定义"按钮，打开弹窗，输入框为空
        this.customTag = ''
        this.showCustomTagModal = true
      } else {
        if (this.formData.tag === tag) {
          this.formData.tag = '' // 取消选择
        } else {
          this.formData.tag = tag
        }
      }
    },
    
    // 确认自定义标签
    confirmCustomTag() {
      const newTag = this.customTag.trim()
      if (newTag) {
        // 检查是否已存在
        if (this.customTags.includes(newTag)) {
          uni.showToast({
            title: '该标签已存在',
            icon: 'none'
          })
          return
        }
        
        // 添加到自定义标签列表
        this.customTags.push(newTag)
        // 保存到本地存储
        this.saveCustomTags()
        // 关闭弹窗
        this.showCustomTagModal = false
        this.customTag = ''
        
        uni.showToast({
          title: '标签添加成功',
          icon: 'success',
          duration: 1500
        })
      } else {
        uni.showToast({
          title: '请输入标签内容',
          icon: 'none'
        })
      }
    },
    
    // 取消自定义标签
    cancelCustomTag() {
      this.showCustomTagModal = false
      this.customTag = ''
    },
    
    // 关闭自定义标签弹窗（点击遮罩）
    closeCustomTagModal() {
      this.showCustomTagModal = false
      this.customTag = ''
    },
    
    // 删除自定义标签
    removeCustomTag(tag) {
      // 从自定义标签列表中删除
      const index = this.customTags.indexOf(tag)
      if (index > -1) {
        this.customTags.splice(index, 1)
        // 保存到本地存储
        this.saveCustomTags()
      }
      // 如果当前选中的是被删除的标签，清空选择
      if (this.formData.tag === tag) {
        this.formData.tag = ''
      }
    },
    
    // 保存自定义标签到本地存储
    saveCustomTags() {
      try {
        uni.setStorageSync('customAddressTags', this.customTags)
      } catch (e) {
        // 保存失败，静默处理
      }
    },
    
    // 从本地存储加载自定义标签
    loadCustomTags() {
      try {
        const tags = uni.getStorageSync('customAddressTags')
        if (tags && Array.isArray(tags)) {
          this.customTags = tags
        }
      } catch (e) {
        // 加载失败，静默处理
      }
    },
    
    // 验证收货人
    validateReceiverName() {
      const name = this.formData.receiverName.trim()
      if (!name) {
        this.errors.receiverName = '请填写收货人姓名'
      } else if (name.length < 2) {
        this.errors.receiverName = '姓名至少2个字符'
      } else if (name.length > 20) {
        this.errors.receiverName = '姓名不能超过20个字符'
      } else {
        this.errors.receiverName = ''
      }
    },
    
    // 验证手机号
    validatePhone() {
      const phone = this.formData.phone.trim()
      const phoneReg = /^1[3-9]\d{9}$/
      if (!phone) {
        this.errors.phone = '请填写手机号'
      } else if (!phoneReg.test(phone)) {
        this.errors.phone = '请填写正确的手机号'
      } else {
        this.errors.phone = ''
      }
    },
    
    // 验证详细地址
    validateDetailAddress() {
      const address = this.formData.detailAddress.trim()
      if (!address) {
        this.errors.detailAddress = '请填写详细地址'
      } else if (address.length < 5) {
        this.errors.detailAddress = '详细地址至少5个字符'
      } else {
        this.errors.detailAddress = ''
      }
    },
    
    // 表单验证
    validateForm() {
      if (!this.formData.receiverName.trim()) {
        uni.showToast({
          title: '请填写收货人姓名',
          icon: 'none'
        })
        return false
      }
      
      if (!this.formData.phone.trim()) {
        uni.showToast({
          title: '请填写手机号',
          icon: 'none'
        })
        return false
      }
      
      // 验证手机号格式
      const phoneReg = /^1[3-9]\d{9}$/
      if (!phoneReg.test(this.formData.phone)) {
        uni.showToast({
          title: '请填写正确的手机号',
          icon: 'none'
        })
        return false
      }
      
      if (!this.formData.region) {
        uni.showToast({
          title: '请选择所在地区',
          icon: 'none'
        })
        return false
      }
      
      if (!this.formData.detailAddress.trim()) {
        uni.showToast({
          title: '请填写详细地址',
          icon: 'none'
        })
        return false
      }
      
      return true
    },
    
    // 提交表单
    async handleSubmit() {
      // 执行所有验证
      this.validateReceiverName()
      this.validatePhone()
      this.validateDetailAddress()
      
      // 验证地区
      if (!this.formData.region) {
        this.errors.region = '请选择所在地区'
      } else {
        this.errors.region = ''
      }
      
      // 检查是否有错误
      if (!this.isFormValid) {
        uni.showToast({
          title: '请完善表单信息',
          icon: 'none'
        })
        return
      }
      
      // 设置提交状态
      this.isSubmitting = true
      
      try {
        // 构造提交数据
        const submitData = {
          receiverName: this.formData.receiverName.trim(),
          phone: this.formData.phone.trim(),
          region: this.formData.region,
          province: this.formData.province,
          city: this.formData.city,
          district: this.formData.district,
          detailAddress: this.formData.detailAddress.trim(),
          isDefault: this.formData.isDefault ? 1 : 0,
          addressLabel: this.formData.tag,
          status: 1 // 地址状态：1-正常
        }
        
        // 如果是编辑模式，添加地址ID
        if (this.isEdit && this.addressId) {
          submitData.adressId = this.addressId  // 注意：字段名为 adressId (拼写错误但要匹配数据库)
        }
        
        // 调用API
        const res = this.isEdit 
          ? await updateAddress(submitData) 
          : await addAddress(submitData)
        
        if (res.code === 200) {
          // 显示成功动画
          this.showSuccessAnim = true
          
          // 跳转到地址列表页面
          setTimeout(() => {
            this.isSubmitting = false
            this.showSuccessAnim = false
            
            // 如果是编辑模式，返回上一页；如果是新增模式，跳转到地址列表
            if (this.isEdit) {
              uni.navigateBack({
                delta: 1
              })
            } else {
              uni.redirectTo({
                url: '/pages/orders/addresslist'
              })
            }
          }, 1500)
        } else {
          this.isSubmitting = false
          uni.showToast({
            title: res.msg || '操作失败',
            icon: 'none'
          })
        }
      } catch (error) {
        this.isSubmitting = false
        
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
            title: error.msg || '操作失败，请重试',
            icon: 'none'
          })
        }
      }
    }
		}
	}
</script>

<style lang="scss" scoped>
.address-page {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 120rpx;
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

/* 表单容器 */
.form-container {
  margin-top: 88rpx;
  padding: 20rpx 0;
}

/* 表单项 */
.form-item {
  background: #fff;
  padding: 30rpx;
  margin-bottom: 20rpx;
  display: flex;
  align-items: center;
}

.label {
  font-size: 32rpx;
  color: #333;
  width: 160rpx;
  flex-shrink: 0;
}

.label.required::before {
  content: '*';
  color: #FF4444;
  margin-right: 4rpx;
}

.input-wrapper {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.input-field {
  flex: 1;
  font-size: 32rpx;
  color: #333;
  border: none;
  outline: none;
}

.input-field.error {
  color: #FF4444;
}

/* 错误提示 */
.error-tip {
  background: #FFF3F3;
  padding: 15rpx 30rpx;
  margin-bottom: 20rpx;
}

.error-text {
  font-size: 28rpx;
  color: #FF4444;
}

.contact-icon {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding-left: 20rpx;
}

.icon {
  width: 32rpx;
  height: 32rpx;
}

.icon-text {
  font-size: 28rpx;
  color: #999;
}

/* 地区选择 */
.region-item {
  align-items: center;
}

.region-picker {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10rpx 0;
  transition: all 0.3s ease;
}

.region-picker.error {
  border-bottom: 2rpx solid #FF4444;
}

.region-display {
  flex: 1;
  display: flex;
  align-items: center;
}

.region-text {
  font-size: 32rpx;
  color: #333;
}

.region-placeholder {
  font-size: 32rpx;
  color: #999;
}

.arrow {
  font-size: 40rpx;
  color: #999;
  font-weight: 300;
}

/* 详细地址 */
.address-item {
  align-items: flex-start;
}

.address-textarea {
  flex: 1;
  font-size: 32rpx;
  color: #333;
  min-height: 100rpx;
  line-height: 1.6;
  border: none;
  outline: none;
}

.address-textarea.error {
  color: #FF4444;
}

/* 默认地址开关 */
.default-switch {
  background: #fff;
  padding: 30rpx;
  margin-bottom: 20rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.switch-label {
  flex: 1;
}

.label-text {
  font-size: 32rpx;
  color: #333;
  display: block;
  margin-bottom: 10rpx;
}

.hint-text {
  font-size: 24rpx;
  color: #999;
}

/* 自定义开关 */
.custom-switch {
  position: relative;
  width: 100rpx;
  height: 60rpx;
  background: #E5E5E5;
  border-radius: 60rpx;
  transition: background-color 0.3s;
  cursor: pointer;
}

.custom-switch.active {
  background: #FF4444;
}

.switch-slider {
  position: absolute;
  top: 6rpx;
  left: 6rpx;
  width: 48rpx;
  height: 48rpx;
  background: #FFFFFF;
  border-radius: 50%;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.15);
  transition: transform 0.3s;
}

.custom-switch.active .switch-slider {
  transform: translateX(40rpx);
}

/* 标签选择 */
.tag-section {
  background: #fff;
  padding: 30rpx;
}

.section-title {
  font-size: 32rpx;
  color: #333;
  display: block;
  margin-bottom: 30rpx;
}

.tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: 20rpx;
}

.tag-item {
  padding: 16rpx 32rpx;
  background: #f5f5f5;
  border-radius: 8rpx;
  border: 2rpx solid transparent;
  
  &.active {
    background: #fff;
    border-color: #FF4444;
    
    .tag-text {
      color: #FF4444;
    }
  }
}

.tag-text {
  font-size: 28rpx;
  color: #666;
}

/* 自定义标签 */
.custom-tag-item {
  position: relative;
  padding-right: 56rpx;
  
  /* 未选中时：浅灰背景 + 浅色边框 */
  background: #F8F8F8;
  border-color: #E0E0E0;
  
  .tag-text {
    color: #666;
  }
  
  /* 选中时：与普通标签一致 */
  &.active {
    background: #FFF;
    border-color: #FF4444;
    
    .tag-text {
      color: #FF4444;
    }
  }
}

.tag-close {
  position: absolute;
  right: 12rpx;
  top: 50%;
  transform: translateY(-50%);
  width: 32rpx;
  height: 32rpx;
  line-height: 28rpx;
  text-align: center;
  font-size: 40rpx;
  color: #999;
  font-weight: 300;
  background: rgba(0, 0, 0, 0.05);
  border-radius: 50%;
  transition: all 0.3s;
}

.custom-tag-item.active .tag-close {
  color: #FF4444;
  background: rgba(255, 68, 68, 0.1);
}

/* 自定义标签弹窗 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 9999;
}

.modal-mask {
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
}

.modal-dialog {
  width: 600rpx;
  background: #fff;
  border-radius: 24rpx;
  overflow: hidden;
  animation: modalSlideIn 0.3s ease-out;
}

@keyframes modalSlideIn {
  from {
    transform: translateY(-50rpx);
    opacity: 0;
  }
  to {
    transform: translateY(0);
    opacity: 1;
  }
}

.modal-header {
  padding: 40rpx 30rpx 30rpx;
  border-bottom: 1rpx solid #E5E5E5;
}

.modal-title {
  font-size: 36rpx;
  font-weight: 600;
  color: #333;
  text-align: center;
  display: block;
}

.modal-body {
  padding: 40rpx 30rpx;
}

.modal-textarea {
  width: 100%;
  min-height: 80rpx;
  max-height: 80rpx;
  background: #F5F5F5;
  border-radius: 12rpx;
  padding: 20rpx;
  font-size: 32rpx;
  color: #333;
  box-sizing: border-box;
  border: 2rpx solid transparent;
  transition: border-color 0.3s;
  line-height: 40rpx;
}

.modal-textarea:focus {
  border-color: #FF4444;
  background: #FFF;
}

.modal-hint {
  display: block;
  margin-top: 16rpx;
  font-size: 24rpx;
  color: #999;
  text-align: right;
}

.modal-footer {
  padding: 30rpx;
  display: flex;
  gap: 20rpx;
}

.modal-btn-new {
  flex: 1;
  height: 88rpx;
  line-height: 88rpx;
  font-size: 32rpx;
  border: none;
  border-radius: 50rpx;
  padding: 0;
  transition: all 0.3s;
  
  &::after {
    border: none;
  }
}

.cancel-btn-new {
  background: #F5F5F5;
  color: #666;
  
  &:active {
    background: #E5E5E5;
  }
}

.confirm-btn-new {
  background: linear-gradient(135deg, #FF6B6B 0%, #FF4444 100%);
  color: #FFFFFF;
  font-weight: 600;
  box-shadow: 0 4rpx 12rpx rgba(255, 68, 68, 0.3);
  
  &:active {
    background: linear-gradient(135deg, #FF5252 0%, #FF3333 100%);
    box-shadow: 0 2rpx 8rpx rgba(255, 68, 68, 0.4);
    transform: translateY(2rpx);
  }
}

/* 底部按钮 */
.footer {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 20rpx 30rpx;
  padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
  background: #fff;
  box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.05);
}

.confirm-btn {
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
  transition: all 0.3s ease;
}

.confirm-btn.disabled {
  background: #ddd;
  color: #999;
  opacity: 0.6;
  cursor: not-allowed;
}

/* 成功提示动画 */
.success-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
  animation: fadeIn 0.3s ease;
}

.success-box {
  background: #fff;
  border-radius: 16rpx;
  padding: 60rpx 80rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 30rpx;
  animation: scaleIn 0.3s ease;
}

.success-icon {
  width: 100rpx;
  height: 100rpx;
  border-radius: 50%;
  background: #4CAF50;
  color: #fff;
  font-size: 60rpx;
  font-weight: bold;
  display: flex;
  align-items: center;
  justify-content: center;
  animation: bounce 0.6s ease;
}

.success-text {
  font-size: 32rpx;
  color: #333;
  font-weight: 500;
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

@keyframes scaleIn {
  from {
    transform: scale(0.8);
    opacity: 0;
  }
  to {
    transform: scale(1);
    opacity: 1;
  }
}

@keyframes bounce {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.1);
  }
}
</style>
