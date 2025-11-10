<template>
  <div class="app-container">
    <!-- 查询表单 -->
    <el-form :model="queryParams" label-width="100px" inline>
      <el-form-item label="统计周期">
        <el-select v-model="queryParams.type" placeholder="请选择" @change="loadData">
          <el-option label="按日" value="day"/>
          <el-option label="按月" value="month"/>
          <el-option label="按年" value="year"/>
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="loadData">查询</el-button>
      </el-form-item>
    </el-form>

    <!-- 图表区域 -->
    <div ref="chart" style="height: 350px; width: 100%; margin-top: 16px;"></div>

    <!-- 表格区域 -->
    <el-table :data="userList" style="width: 100%; margin-top: 24px;" v-loading="loading">
      <el-table-column label="统计日期" align="center" prop="statsDate">
        <template #default="scope">
          <span v-if="queryParams.type === 'year'">{{ scope.row.statsDate }}年</span>
          <span v-else-if="queryParams.type === 'month'">{{ scope.row.statsDate }}</span>
          <span v-else>{{ parseTime(scope.row.statsDate, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="登录次数" align="center" prop="loginCount"/>
      <el-table-column label="活跃用户数" align="center" prop="activeUserCount"/>
    </el-table>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import { fetchUserReport } from '@/api/mall/statistics'

export default {
  data() {
    return {
      queryParams: { type: 'day' },
      chartInstance: null,
      userList: [],
      loading: false
    }
  },
  mounted() {
    this.initChart()
    this.loadData()
    window.addEventListener('resize', this.handleResize)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.handleResize)
    if (this.chartInstance) {
      this.chartInstance.dispose()
    }
  },
  methods: {
    parseTime(time, format) {
      // 实现一个简单的日期格式化函数
      const date = new Date(time)
      const y = date.getFullYear()
      let m = date.getMonth() + 1
      let d = date.getDate()
      m = m < 10 ? '0' + m : m
      d = d < 10 ? '0' + d : d
      return format.replace('{y}', y).replace('{m}', m).replace('{d}', d)
    },
    initChart() {
      this.chartInstance = echarts.init(this.$refs.chart)
    },
    handleResize() {
      this.chartInstance?.resize()
    },
    loadData() {
      this.loading = true
      fetchUserReport(this.queryParams)
        .then(res => {
          const data = res.data || []
          this.userList = data

          if (data.length > 0) {
            const dates = data.map(d => d.statsDate)
            const loginCounts = data.map(d => d.loginCount || 0)
            const activeUsers = data.map(d => d.activeUserCount || 0)

            let xAxisFormatter = '{value}'
            if (this.queryParams.type === 'year') {
              xAxisFormatter = '{value}年'
            }

            this.chartInstance.showLoading({
              text: '加载中...',
              color: '#409EFF',
              textColor: '#666',
              maskColor: 'rgba(255, 255, 255, 0.8)'
            })

            this.chartInstance.setOption({
              backgroundColor: 'transparent',
              tooltip: {
                trigger: 'axis',
                axisPointer: {
                  type: 'cross',
                  label: {
                    backgroundColor: '#6a7985'
                  }
                },
                backgroundColor: 'rgba(50, 50, 50, 0.85)',
                borderColor: '#333',
                textStyle: { color: '#fff', fontSize: 12 },
                extraCssText: 'box-shadow: 0 0 10px rgba(0,0,0,0.2);'
              },
              legend: {
                data: ['登录次数', '活跃用户'],
                bottom: 10,
                itemWidth: 12,
                itemHeight: 4,
                textStyle: { fontSize: 12 }
              },
              grid: {
                left: '3%',
                right: '4%',
                bottom: '15%',
                top: '15%',
                containLabel: true
              },
              xAxis: {
                type: 'category',
                data: dates,
                axisTick: { alignWithLabel: true },
                axisLine: { lineStyle: { color: '#ccc' } },
                axisLabel: {
                  fontSize: 12,
                  rotate: this.queryParams.type === 'day' && dates.length > 7 ? 30 : 0,
                  formatter: xAxisFormatter
                }
              },
              yAxis: {
                type: 'value',
                name: '人数',
                nameLocation: 'middle',
                nameGap: 30,
                axisLine: { show: true, lineStyle: { color: '#999' } },
                axisTick: { show: false },
                splitLine: { lineStyle: { color: '#eee' } },
                axisLabel: { fontSize: 12 }
              },
              series: [
                {
                  name: '登录次数',
                  type: 'line',
                  smooth: true,
                  symbol: 'circle',
                  symbolSize: 6,
                  lineStyle: { width: 2, color: '#409EFF' },
                  itemStyle: { color: '#409EFF' },
                  areaStyle: {
                    color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                      { offset: 0, color: 'rgba(64, 158, 255, 0.2)' },
                      { offset: 1, color: 'rgba(64, 158, 255, 0.0)' }
                    ])
                  },
                  data: loginCounts
                },
                {
                  name: '活跃用户',
                  type: 'bar',
                  barWidth: '30%',
                  itemStyle: {
                    color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                      { offset: 0, color: '#67C23A' },
                      { offset: 1, color: '#4CAF50' }
                    ])
                  },
                  data: activeUsers
                }
              ]
            }, true)
              this.chartInstance.hideLoading()
          } else {
            this.chartInstance.hideLoading()
            this.chartInstance.setOption({
              title: {
                text: '暂无数据',
                left: 'center',
                top: 'center',
                textStyle: { color: '#999', fontSize: 16 }
              },
              xAxis: { show: false },
              yAxis: { show: false },
              series: []
            })
          }
        })
        .catch(err => {
          console.error('用户图表加载失败:', err)

          this.chartInstance.hideLoading()
          this.$message.error('用户数据加载失败')
          this.chartInstance.setOption({ series: [], xAxis: { data: [] } }, true)
        })
        .finally(() => {
          this.loading = false
        })
    }
  }
}
</script>

<style scoped>
.app-container {
  background: #fff;
  padding: 20px;
  border-radius: 4px;
}
</style>