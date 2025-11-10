<template>
  <div class="app-container">
    <el-form :model="queryParams" label-width="100px" inline>
      <el-form-item label="统计周期">
        <el-select v-model="queryParams.type" placeholder="请选择">
          <el-option label="按日" value="day"/>
          <el-option label="按月" value="month"/>
          <el-option label="按年" value="year"/>
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="loadData">查询</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="userList" style="width: 100%">
      <el-table-column label="统计日期" align="center" prop="statsDate"/>
      <el-table-column label="登录次数" align="center" prop="loginCount"/>
      <el-table-column label="活跃用户数" align="center" prop="activeUserCount"/>
    </el-table>
  </div>
</template>

<script>
import { fetchUserReport } from '@/api/mall/statistics'

export default {
  data() {
    return {
      queryParams: { type: 'day' },
      userList: []
    }
  },
  created() {
    this.loadData()
  },
  methods: {
    loadData() {
      fetchUserReport(this.queryParams).then(res => {
        this.userList = res.data
      })
    }
  }
}
</script>