<script>
  import config from './config'
  import { getToken } from '@/utils/auth'

  export default {
    onLaunch: function() {
      this.initApp()
    },
    methods: {
      // 初始化应用
      initApp() {
        // 初始化应用配置
        this.initConfig()
        // 检查用户登录状态，但默认不强制登录
        // 移除了平台条件编译，确保所有平台都遵循相同逻辑
        this.checkLogin()
      },
      initConfig() {
        this.globalData.config = config
      },
      checkLogin() {
        // 不再强制未登录用户跳转到登录页
        // 而是默认进入首页，只有在访问核心功能时才要求登录
        if (!getToken()) {
          // 保持在当前页面或默认进入首页
          // 这里不需要主动跳转，因为pages.json中默认页面就是首页
        }
      }
    }
  }
</script>

<style lang="scss">
  @import '@/static/scss/index.scss';
  @import '@/static/scss/brand-colors.scss';
</style>
