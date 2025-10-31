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
      
      <view class="form-item" @click="editField('nickName', user.nickName)">
        <view class="item-left">
          <view class="item-icon bg-blue">
            <view class="iconfont icon-user"></view>
          </view>
          <text class="item-label">昵称</text>
        </view>
        <view class="item-right">
          <text class="item-value">{{ user.nickName || '未设置' }}</text>
          <view class="iconfont icon-right"></view>
        </view>
      </view>
      
      <view class="form-item" @click="editField('phonenumber', user.phonenumber)">
        <view class="item-left">
          <view class="item-icon bg-green">
            <image src="/static/phone.png" class="icon-img" mode="aspectFit"></image>
          </view>
          <text class="item-label">手机号</text>
        </view>
        <view class="item-right">
          <text class="item-value">{{ user.phonenumber || '未设置' }}</text>
          <view class="iconfont icon-right"></view>
        </view>
      </view>
      
      <view class="form-item" @click="editField('email', user.email)">
        <view class="item-left">
          <view class="item-icon bg-orange">
            <image src="/static/email.png" class="icon-img" mode="aspectFit"></image>
          </view>
          <text class="item-label">邮箱</text>
        </view>
        <view class="item-right">
          <text class="item-value">{{ user.email || '未设置' }}</text>
          <view class="iconfont icon-right"></view>
        </view>
      </view>
      
      <view class="form-item" @click="showSexPicker">
        <view class="item-left">
          <view class="item-icon bg-purple">
            <image src="/static/sex.png" class="icon-img" mode="aspectFit"></image>
          </view>
          <text class="item-label">性别</text>
        </view>
        <view class="item-right">
          <text class="item-value">{{ getSexText(user.sex) }}</text>
          <view class="iconfont icon-right"></view>
        </view>
      </view>
    </view>
    
    <!-- 编辑弹窗 -->
    <uni-popup ref="editPopup" type="bottom">
      <view class="edit-popup">
        <view class="popup-header">
          <text class="popup-title">编辑{{ editFieldName }}</text>
          <view class="popup-close" @click="closeEditPopup">
            <view class="iconfont icon-close"></view>
          </view>
        </view>
        <view class="popup-content">
          <input 
            v-model="editValue" 
            :placeholder="'请输入' + editFieldName"
            :type="editFieldType"
            class="edit-input"
            @confirm="saveEdit"
          />
        </view>
        <view class="popup-footer">
          <button class="cancel-btn" @click="closeEditPopup">取消</button>
          <button class="confirm-btn" @click="saveEdit">确定</button>
        </view>
      </view>
    </uni-popup>
    
    <!-- 性别选择弹窗 -->
    <uni-popup ref="sexPopup" type="bottom">
      <view class="sex-popup">
        <view class="popup-header">
          <text class="popup-title">选择性别</text>
          <view class="popup-close" @click="closeSexPopup">
            <view class="iconfont icon-close"></view>
          </view>
        </view>
        <view class="sex-options">
          <view 
            v-for="item in sexs" 
            :key="item.value" 
            class="sex-option"
            :class="{ active: user.sex === item.value }"
            @click="selectSex(item.value)"
          >
            <view class="sex-icon" :class="item.value === '0' ? 'bg-blue' : 'bg-pink'">
              <view class="iconfont" :class="item.value === '0' ? 'icon-nan' : 'icon-nv'"></view>
            </view>
            <text>{{ item.text }}</text>
            <view v-if="user.sex === item.value" class="iconfont icon-success selected-icon"></view>
          </view>
        </view>
      </view>
    </uni-popup>
  </view>
</template>

<script>
import { getUserProfile, updateUserProfile, uploadAvatar } from "@/api/system/user"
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
      editFieldKey: '',
      editFieldName: '',
      editFieldType: 'text',
      editValue: '',
      sexs: [
        { text: '男', value: "0" },
        { text: '女', value: "1" }
      ]
    }
  },
  onLoad() {
    this.getUser()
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
        this.avatarUrl = this.$store.state.user.avatar || '/static/logo.png'
      })
    },
    
    // 获取性别文本
    getSexText(sex) {
      const item = this.sexs.find(s => s.value === sex)
      return item ? item.text : '未设置'
    },
    
    // 编辑字段
    editField(key, value) {
      this.editFieldKey = key
      this.editValue = value || ''
      
      const fieldMap = {
        nickName: { name: '昵称', type: 'text' },
        phonenumber: { name: '手机号', type: 'number' },
        email: { name: '邮箱', type: 'text' }
      }
      
      this.editFieldName = fieldMap[key].name
      this.editFieldType = fieldMap[key].type
      this.$refs.editPopup.open()
    },
    
    // 保存编辑
    saveEdit() {
      if (!this.editValue) {
        this.$modal.showToast(this.editFieldName + '不能为空')
        return
      }
      
      // 验证手机号
      if (this.editFieldKey === 'phonenumber') {
        const phoneReg = /^1[3|4|5|6|7|8|9][0-9]\d{8}$/
        if (!phoneReg.test(this.editValue)) {
          this.$modal.showToast('请输入正确的手机号码')
          return
        }
      }
      
      // 验证邮箱
      if (this.editFieldKey === 'email') {
        const emailReg = /^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\.[a-zA-Z0-9_-]+)+$/
        if (!emailReg.test(this.editValue)) {
          this.$modal.showToast('请输入正确的邮箱地址')
          return
        }
      }
      
      this.user[this.editFieldKey] = this.editValue
      this.submitUpdate()
      this.closeEditPopup()
    },
    
    // 关闭编辑弹窗
    closeEditPopup() {
      this.$refs.editPopup.close()
      this.editValue = ''
    },
    
    // 显示性别选择器
    showSexPicker() {
      this.$refs.sexPopup.open()
    },
    
    // 选择性别
    selectSex(value) {
      this.user.sex = value
      this.submitUpdate()
      this.closeSexPopup()
    },
    
    // 关闭性别选择弹窗
    closeSexPopup() {
      this.$refs.sexPopup.close()
    },
    
    // 提交更新
    submitUpdate() {
      updateUserProfile(this.user).then(response => {
        this.$modal.msgSuccess("修改成功")
        // 更新store中的用户信息
        this.$store.dispatch('GetInfo')
      }).catch(error => {
        this.$modal.showToast('修改失败，请重试')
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

/* 编辑弹窗 */
.edit-popup, .sex-popup {
  background: #fff;
  border-radius: 20px 20px 0 0;
  padding-bottom: env(safe-area-inset-bottom);
}

.popup-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.popup-title {
  font-size: 17px;
  font-weight: 600;
  color: #2d3748;
}

.popup-close {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: #f7fafc;
  cursor: pointer;
  transition: all 0.3s ease;
  
  &:active {
    background: #e2e8f0;
    transform: scale(0.9);
  }
  
  .iconfont {
    font-size: 16px;
    color: #718096;
  }
}

.popup-content {
  padding: 20px;
}

.edit-input {
  width: 100%;
  height: 48px;
  padding: 0 16px;
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  font-size: 15px;
  transition: all 0.3s ease;
  
  &:focus {
    border-color: #667eea;
    background: #f7fafc;
  }
}

.popup-footer {
  display: flex;
  gap: 12px;
  padding: 0 20px 20px;
}

.cancel-btn, .confirm-btn {
  flex: 1;
  height: 48px;
  border-radius: 12px;
  font-size: 15px;
  font-weight: 600;
  border: none;
  cursor: pointer;
  transition: all 0.3s ease;
}

.cancel-btn {
  background: #f0f2f5;
  color: #718096;
  
  &:active {
    background: #e2e5e9;
  }
}

.confirm-btn {
  background: linear-gradient(135deg, #a8b5d1, #8a9ab5);
  color: #fff;
  
  &:active {
    opacity: 0.8;
  }
}

/* 性别选择 */
.sex-options {
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.sex-option {
  display: flex;
  align-items: center;
  padding: 16px;
  border-radius: 12px;
  background: #f7fafc;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
  
  &.active {
    background: rgba(168, 181, 209, 0.1);
    border: 2px solid #a8b5d1;
  }
  
  &:active {
    transform: scale(0.98);
  }
}

.sex-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
  
  .iconfont {
    font-size: 24px;
    color: #fff;
  }
}

.selected-icon {
  margin-left: auto;
  font-size: 20px;
  color: #a8b5d1;
}

/* 颜色定义 */
.bg-blue { background: linear-gradient(135deg, #93afd1, #7a9bc4); }
.bg-green { background: linear-gradient(135deg, #8dc8a8, #6fb894); }
.bg-orange { background: linear-gradient(135deg, #e8a87c, #d69366); }
.bg-purple { background: linear-gradient(135deg, #b8b5d1, #9e9abe); }
.bg-pink { background: linear-gradient(135deg, #e5a9b4, #d89aa5); }
</style>
