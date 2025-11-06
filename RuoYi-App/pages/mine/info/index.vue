<template>
  <view class="profile-container">
    <!-- 返回按钮 -->
    <view class="back-button" @click="handleBack">
      <image src="/static/fanhui.png" class="back-icon" mode="aspectFit"></image>
    </view>
    
    <!-- 头部背景 -->
    <view class="header-bg glass"></view>
    
    <!-- 头像区域 -->
    <view class="avatar-section">
      <view class="avatar-wrapper" @click="handleChooseAvatar">
        <image :src="avatarUrl" class="avatar-img" mode="aspectFill"></image>
        <view class="avatar-mask">
          <view class="iconfont icon-camera"></view>
          <text class="avatar-tip">更换头像</text>
        </view>
      </view>
      <text class="avatar-hint">点击更换头像</text>
    </view>
    
    <!-- 个人信息表单 -->
    <view class="form-section glass">
      <view class="section-title">
        <view class="title-icon"></view>
        <text>基本信息</text>
      </view>
      
      <view class="form-item">
        <view class="item-left">
          <view class="item-icon bg-blue">
            <view class="iconfont icon-user"></view>
          </view>
          <text class="item-label">昵称</text>
        </view>
        <view class="item-right">
          <input 
            v-model="user.nickName" 
            placeholder="请输入昵称"
            class="form-input"
            @blur="handleFieldBlur('nickName')"
            @confirm="handleFieldConfirm('nickName')"
          />
        </view>
      </view>
      
      <view class="form-item">
        <view class="item-left">
          <view class="item-icon bg-green">
            <image src="/static/phone.png" class="icon-img" mode="aspectFit"></image>
          </view>
          <text class="item-label">手机号</text>
        </view>
        <view class="item-right">
          <input 
            v-model="user.phonenumber" 
            placeholder="请输入手机号"
            type="number"
            maxlength="11"
            class="form-input"
            @blur="handleFieldBlur('phonenumber')"
            @confirm="handleFieldConfirm('phonenumber')"
          />
        </view>
      </view>
      
      <view class="form-item">
        <view class="item-left">
          <view class="item-icon bg-orange">
            <image src="/static/email.png" class="icon-img" mode="aspectFit"></image>
          </view>
          <text class="item-label">邮箱</text>
        </view>
        <view class="item-right">
          <input 
            v-model="user.email" 
            placeholder="请输入邮箱"
            type="text"
            class="form-input"
            @blur="handleFieldBlur('email')"
            @confirm="handleFieldConfirm('email')"
          />
        </view>
      </view>
      
      <view class="form-item">
        <view class="item-left">
          <view class="item-icon bg-purple">
            <image src="/static/sex.png" class="icon-img" mode="aspectFit"></image>
          </view>
          <text class="item-label">性别</text>
        </view>
        <view class="item-right">
          <picker 
            :value="sexIndex" 
            :range="sexs" 
            range-key="text"
            @change="onSexChange"
          >
            <view class="picker-view">
              <text class="picker-text">{{ getSexText(user.sex) }}</text>
              <view class="iconfont icon-right"></view>
            </view>
          </picker>
        </view>
      </view>
      
      <view class="form-item" @click="handleChooseModelImage">
        <view class="item-left">
          <view class="item-icon bg-pink">
            <view class="iconfont icon-camera">
				<image src="/static/model.png" class="icon-img" mode="aspectFit"></image>
			</view>
          </view>
          <text class="item-label">模特照片</text>
        </view>
        <view class="item-right">
          <view class="model-image-wrapper">
            <image 
              v-if="modelImageUrl" 
              :src="modelImageUrl" 
              class="model-image-preview" 
              mode="aspectFill"
            ></image>
            <text v-else class="model-image-placeholder">点击上传</text>
            <view class="iconfont icon-right"></view>
          </view>
        </view>
      </view>
    </view>
    
  </view>
</template>

<script>
import { getUserProfile, updateUserProfile, uploadAvatar, uploadModelImage } from "@/api/system/user"
import config from '@/config'

export default {
  data() {
    return {
      user: {
        nickName: "",
        phonenumber: "",
        email: "",
        sex: ""
      },
      avatarUrl: '',
      modelImageUrl: '', // 模特照片URL
      originalUser: {}, // 保存原始用户数据，用于比较是否有变化
      sexs: [
        { text: '男', value: "0" },
        { text: '女', value: "1" }
      ]
    }
  },
  onLoad() {
    this.getUser()
  },
  computed: {
    // 获取性别索引
    sexIndex() {
      if (!this.sexs || !Array.isArray(this.sexs) || this.sexs.length === 0) {
        return 0
      }
      const index = this.sexs.findIndex(s => s.value === this.user.sex)
      return index >= 0 ? index : 0
    }
  },
  methods: {
    // 返回上一页
    handleBack() {
      uni.navigateBack()
    },
    
    // 获取用户信息
    getUser() {
      getUserProfile().then(response => {
        this.user = response.data
        // 保存原始数据用于比较
        this.originalUser = JSON.parse(JSON.stringify(response.data))
        this.avatarUrl = this.$store.state.user.avatar || '/static/logo.png'
        // 获取模特照片
        if (response.data.modelImage) {
          // 如果 modelImage 是相对路径，拼接 baseUrl
          if (response.data.modelImage.startsWith('http://') || response.data.modelImage.startsWith('https://')) {
            this.modelImageUrl = response.data.modelImage
          } else {
            this.modelImageUrl = config.baseUrl + response.data.modelImage
          }
        } else {
          this.modelImageUrl = ''
        }
        // 确保 originalUser 中也包含 modelImage
        if (response.data.modelImage) {
          this.originalUser.modelImage = response.data.modelImage
        }
      })
    },
    
    // 获取性别文本
    getSexText(sex) {
      if (!this.sexs || !Array.isArray(this.sexs) || this.sexs.length === 0) {
        return '未设置'
      }
      const item = this.sexs.find(s => s.value === sex)
      return item ? item.text : '未设置'
    },
    
    // 性别选择改变
    onSexChange(e) {
      if (!this.sexs || !Array.isArray(this.sexs) || this.sexs.length === 0) {
        return
      }
      const index = parseInt(e.detail.value)
      const selectedSex = this.sexs[index]
      if (selectedSex && selectedSex.value !== this.user.sex) {
        this.user.sex = selectedSex.value
        this.validateAndSave('sex')
      }
    },
    
    // 输入框失去焦点时保存
    handleFieldBlur(key) {
      this.validateAndSave(key)
    },
    
    // 输入框确认时保存
    handleFieldConfirm(key) {
      this.validateAndSave(key)
    },
    
    // 验证并保存字段
    validateAndSave(key) {
      const value = this.user[key]
      const originalValue = this.originalUser[key]
      
      // 如果值没有变化，不保存
      if (value === originalValue) {
        return
      }
      
      // 验证手机号
      if (key === 'phonenumber' && value) {
        const phoneReg = /^1[3|4|5|6|7|8|9][0-9]\d{8}$/
        if (!phoneReg.test(value)) {
          this.$modal.showToast('请输入正确的手机号码')
          // 恢复原值
          this.user[key] = originalValue
          return
        }
      }
      
      // 验证邮箱
      if (key === 'email' && value) {
        const emailReg = /^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\.[a-zA-Z0-9_-]+)+$/
        if (!emailReg.test(value)) {
          this.$modal.showToast('请输入正确的邮箱地址')
          // 恢复原值
          this.user[key] = originalValue
          return
        }
      }
      
      // 值有变化且验证通过，保存
      this.submitUpdate()
    },
    
    // 提交更新
    submitUpdate() {
      updateUserProfile(this.user).then(response => {
        this.$modal.msgSuccess("修改成功")
        // 更新原始数据
        this.originalUser = JSON.parse(JSON.stringify(this.user))
        // 如果更新了 modelImage，也要更新 modelImageUrl
        if (this.user.modelImage) {
          if (this.user.modelImage.startsWith('http://') || this.user.modelImage.startsWith('https://')) {
            this.modelImageUrl = this.user.modelImage
          } else {
            this.modelImageUrl = config.baseUrl + this.user.modelImage
          }
        }
        // 更新store中的用户信息
        this.$store.dispatch('GetInfo')
      }).catch(error => {
        this.$modal.showToast('修改失败，请重试')
        // 恢复原值
        this.getUser()
      })
    },
    
    // 选择头像
    handleChooseAvatar() {
      const that = this
      uni.chooseImage({
        count: 1,
        sizeType: ['compressed'],
        sourceType: ['album', 'camera'],
        success: (res) => {
          const tempFilePath = res.tempFilePaths[0]
          that.uploadAvatar(tempFilePath)
        }
      })
    },
    
    // 上传头像
    uploadAvatar(filePath) {
      uni.showLoading({ title: '上传中...' })
      
      const data = { name: 'avatarfile', filePath: filePath }
      uploadAvatar(data).then(response => {
        const avatarUrl = config.baseUrl + response.imgUrl
        this.avatarUrl = avatarUrl
        this.$store.commit('SET_AVATAR', avatarUrl)
        uni.hideLoading()
        this.$modal.msgSuccess('头像上传成功')
      }).catch(error => {
        uni.hideLoading()
        this.$modal.showToast('头像上传失败')
      })
    },
    
    // 选择模特照片
    handleChooseModelImage() {
      uni.chooseImage({
        count: 1,
        sizeType: ['compressed'],
        sourceType: ['album', 'camera'],
        success: (res) => {
          const tempFilePath = res.tempFilePaths[0]
          this.uploadModelImage(tempFilePath)
        }
      })
    },
    
    // 上传模特照片
    uploadModelImage(filePath) {
      uni.showLoading({ title: '上传中...' })
      
      // 使用模特照片上传接口上传图片
      const data = { name: 'modelfile', filePath: filePath }
      uploadModelImage(data).then(response => {
        const modelImageUrl = config.baseUrl + response.imgUrl
        // 更新用户信息中的 modelImage 字段
        this.user.modelImage = response.imgUrl
        this.modelImageUrl = modelImageUrl
        // 保存到数据库
        this.submitUpdate()
        uni.hideLoading()
        this.$modal.msgSuccess('模特照片上传成功')
      }).catch(error => {
        uni.hideLoading()
        this.$modal.showToast('模特照片上传失败')
      })
    }
  }
}
</script>

<style lang="scss" scoped>
page {
  background: #f8f9fa;
}

.profile-container {
  min-height: 100vh;
  padding-bottom: 30px;
  position: relative;
}

/* 返回按钮 */
.back-button {
  position: absolute;
  top: 15px;
  left: 15px;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 100;
  cursor: pointer;
  transition: all 0.3s ease;
  
  &:active {
    opacity: 0.6;
    transform: scale(0.9);
  }
}

.back-icon {
  width: 24px;
  height: 24px;
}

/* 毛玻璃效果 */
.glass {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.8);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.04);
}

/* 头部背景 */
.header-bg {
  height: 200px;
  background: linear-gradient(135deg, #a8b5d1 0%, #b8c5db 100%);
  border-radius: 0 0 30px 30px;
}

/* 头像区域 */
.avatar-section {
  position: absolute;
  top: 80px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  z-index: 10;
}

.avatar-wrapper {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  overflow: hidden;
  border: 4px solid #fff;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
  position: relative;
  cursor: pointer;
  transition: all 0.3s ease;
  
  &:active {
    transform: scale(0.95);
  }
}

.avatar-img {
  width: 100%;
  height: 100%;
  display: block;
}

.avatar-mask {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
  
  .iconfont {
    font-size: 32px;
    color: #fff;
    margin-bottom: 5px;
  }
}

.avatar-wrapper:active .avatar-mask {
  opacity: 1;
}

.avatar-tip {
  font-size: 12px;
  color: #fff;
}

.avatar-hint {
  margin-top: 10px;
  font-size: 13px;
  color: #718096;
}

/* 表单区域 */
.form-section {
  margin: 90px 15px 0;
  border-radius: 16px;
  padding: 20px 0;
}

.section-title {
  display: flex;
  align-items: center;
  padding: 0 20px 15px;
  font-size: 16px;
  font-weight: 600;
  color: #2d3748;
  
  .title-icon {
    width: 4px;
    height: 16px;
    background: linear-gradient(135deg, #a8b5d1, #8a9ab5);
    border-radius: 2px;
    margin-right: 8px;
  }
}

.form-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  border-bottom: 1px solid rgba(0, 0, 0, 0.05);
  transition: background 0.3s ease;
  cursor: pointer;
  
  &:last-child {
    border-bottom: none;
  }
  
  &:active {
    background: rgba(0, 0, 0, 0.03);
  }
}

.item-left {
  display: flex;
  align-items: center;
  flex: 1;
}

.item-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
  
  .iconfont {
    font-size: 20px;
    color: #fff;
  }
  
  .icon-img {
    width: 20px;
    height: 20px;
  }
}

.item-label {
  font-size: 15px;
  color: #2d3748;
  font-weight: 500;
}

.item-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.item-value {
  font-size: 14px;
  color: #718096;
  max-width: 200px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-right .iconfont {
  font-size: 14px;
  color: #cbd5e0;
}

.form-input {
  flex: 1;
  text-align: right;
  font-size: 14px;
  color: #333;
  padding: 0;
  border: none;
  background: transparent;
  min-width: 0;
}

.form-input::placeholder {
  color: #cbd5e0;
}

/* Picker选择器 */
.picker-view {
  display: flex;
  align-items: center;
  gap: 8px;
}

.picker-text {
  font-size: 14px;
  color: #333;
}

/* 模特照片 */
.model-image-wrapper {
  display: flex;
  align-items: center;
  gap: 8px;
}

.model-image-preview {
  width: 60rpx;
  height: 60rpx;
  border-radius: 8rpx;
  background-color: #f0f0f0;
}

.model-image-placeholder {
  font-size: 14px;
  color: #cbd5e0;
}

/* 颜色定义 */
.bg-blue { background: linear-gradient(135deg, #93afd1, #7a9bc4); }
.bg-green { background: linear-gradient(135deg, #8dc8a8, #6fb894); }
.bg-orange { background: linear-gradient(135deg, #e8a87c, #d69366); }
.bg-purple { background: linear-gradient(135deg, #b8b5d1, #9e9abe); }
.bg-pink { background: linear-gradient(135deg, #e5a9b4, #d89aa5); }
</style>
