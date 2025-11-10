<template>
  <div class="app-container">
    <!-- 查询表单 -->
    <el-form :model="queryParams" label-width="100px" inline>
      <el-form-item label="统计周期">
        <el-select v-model="queryParams.type" placeholder="请选择" @change="loadData">
          <el-option label="按日" value="day" />
          <el-option label="按月" value="month" />
          <el-option label="按年" value="year" />
        </el-select>
      </el-form-item>

      <el-form-item label="开始时间">
        <el-date-picker
          v-model="queryParams.startDate"
          type="date"
          format="yyyy-MM-dd"
          value-format="yyyy-MM-dd"
          @change="loadData"
        />
      </el-form-item>

      <el-form-item label="结束时间">
        <el-date-picker
          v-model="queryParams.endDate"
          type="date"
          format="yyyy-MM-dd"
          value-format="yyyy-MM-dd"
          @change="loadData"
        />
      </el-form-item>

      <el-form-item label="图表类型">
        <el-select v-model="chartType" placeholder="请选择" @change="renderChart">
          <el-option label="销售额 & 订单数" value="default" />
          <el-option label="销售额 & SKU销量" value="sales_sku" />
        </el-select>
      </el-form-item>

      <el-form-item>
        <el-button type="primary" @click="loadData">查询</el-button>
      </el-form-item>
    </el-form>

    <!-- 图表区域 -->
    <div ref="chart" style="height: 350px; width: 100%; margin-top: 16px;"></div>

    <!-- 表格区域 -->
    <el-table
      :data="salesList"
      style="width: 100%; margin-top: 24px;"
      v-loading="loading"
    >
      <el-table-column label="统计日期" align="center" prop="statsDate">
        <template #default="scope">
          <span v-if="queryParams.type === 'year'">{{ scope.row.statsDate }}年</span>
          <span v-else-if="queryParams.type === 'month'">{{ scope.row.statsDate }}</span>
          <span v-else>{{ parseTime(scope.row.statsDate, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="订单总数" align="center" prop="orderCount" />
      <el-table-column label="总销售额" align="center" prop="totalSalesAmount">
        <template #default="scope">
          ¥{{ parseFloat(scope.row.totalSalesAmount || 0).toFixed(2) }}
        </template>
      </el-table-column>
      <el-table-column label="SKU总销量" align="center" prop="skuTotalQuantity" />
      <el-table-column label="平均每单销售额" align="center" prop="avgOrderAmount">
        <template #default="scope">
          ¥{{ parseFloat(scope.row.avgOrderAmount || 0).toFixed(2) }}
        </template>
      </el-table-column>
      <!-- 可选：平均每单商品数（如需启用请取消注释） -->
      <!--
      <el-table-column label="平均每单商品数" align="center" prop="avgSkuPerOrder">
        <template #default="scope">
          {{ parseFloat(scope.row.avgSkuPerOrder || 0).toFixed(2) }}
        </template>
      </el-table-column>
      -->
    </el-table>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import { fetchSalesReport } from '@/api/mall/statistics'
import { parseTime } from '@/utils'

export default {
  name: 'SalesReport',
  data() {
    return {
      queryParams: {
        type: 'day',
        startDate: '',
        endDate: ''
      },
      chartType: 'default',
      chartInstance: null,
      salesList: [],
      rawData: [],
      loading: false
    }
  },
  mounted() {
    this.initChart()
    this.loadData()
    window.addEventListener('resize', this.handleResize)
  },
  beforeUnmount() {
    window.removeEventListener('resize', this.handleResize)
    if (this.chartInstance) {
      this.chartInstance.dispose()
    }
  },
  methods: {
    parseTime,

    initChart() {
      this.chartInstance = echarts.init(this.$refs.chart)
    },

    handleResize() {
      this.chartInstance?.resize()
    },

    async loadData() {
      // 清理空参数
      const params = { ...this.queryParams }
      if (!params.startDate) delete params.startDate
      if (!params.endDate) delete params.endDate

      this.loading = true
      try {
        const res = await fetchSalesReport(params)
        this.rawData = res.data || []
        this.salesList = [...this.rawData]
        this.renderChart()
      } catch (err) {
        console.error('销售数据加载失败:', err)
        this.$message.error('销售数据加载失败')
        this.rawData = []
        this.salesList = []
        this.renderChart()
      } finally {
        this.loading = false
      }
    },

    renderChart() {
      const data = this.rawData
      const dates = data.map(d => d.statsDate)

      let xAxisFormatter = '{value}'
      if (this.queryParams.type === 'year') {
        xAxisFormatter = '{value}年'
      }

      this.chartInstance?.showLoading({
        text: '加载中...',
        color: '#409EFF',
        textColor: '#666',
        maskColor: 'rgba(255, 250, 250, 0.8)'
      })

      let option = {
        backgroundColor: 'transparent',
        tooltip: {
          trigger: 'axis',
          axisPointer: { type: 'cross' },
          backgroundColor: 'rgba(50, 50, 50, 0.85)',
          borderColor: '#333',
          textStyle: { color: '#fff', fontSize: 12 },
          extraCssText: 'box-shadow: 0 0 10px rgba(0,0,0,0.2);'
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
        yAxis: [],
        series: [],
        legend: { bottom: 10, itemWidth: 12, itemHeight: 4, textStyle: { fontSize: 12 } }
      }

      if (data.length === 0) {
        this.chartInstance?.hideLoading()
        this.chartInstance?.setOption({
          title: {
            text: '暂无销售数据',
            left: 'center',
            top: 'center',
            textStyle: { color: '#999', fontSize: 16 }
          },
          xAxis: { show: false },
          yAxis: [{ show: false }, { show: false }],
          series: []
        }, true)
        return
      }

      if (this.chartType === 'default') {
        const amounts = data.map(d => parseFloat((d.totalSalesAmount || 0).toFixed(2)))
        const counts = data.map(d => d.orderCount || 0)

        option.legend.data = ['销售额', '订单数']
        option.yAxis = [
          {
            type: 'value',
            name: '金额（元）',
            position: 'left',
            axisLine: { show: true, lineStyle: { color: '#409EFF' } },
            axisLabel: { fontSize: 12 },
            splitLine: { show: true, lineStyle: { color: '#eee' } }
          },
          {
            type: 'value',
            name: '订单数',
            position: 'right',
            axisLine: { show: true, lineStyle: { color: '#67C23A' } },
            axisLabel: { fontSize: 12 },
            splitLine: { show: false }
          }
        ]
        option.series = [
          {
            name: '销售额',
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
            yAxisIndex: 0,
            data: amounts
          },
          {
            name: '订单数',
            type: 'bar',
            barWidth: '30%',
            itemStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: '#67C23A' },
                { offset: 1, color: '#4CAF50' }
              ])
            },
            yAxisIndex: 1,
            data: counts
          }
        ]
      } else if (this.chartType === 'sales_sku') {
        const amounts = data.map(d => parseFloat((d.totalSalesAmount || 0).toFixed(2)))
        const skuQty = data.map(d => d.skuTotalQuantity || 0)

        option.legend.data = ['销售额', 'SKU销量']
        option.yAxis = [
          {
            type: 'value',
            name: '金额（元）',
            position: 'left',
            axisLine: { show: true, lineStyle: { color: '#409EFF' } },
            axisLabel: { fontSize: 12 },
            splitLine: { show: true, lineStyle: { color: '#eee' } }
          },
          {
            type: 'value',
            name: 'SKU销量',
            position: 'right',
            axisLine: { show: true, lineStyle: { color: '#F56C6C' } },
            axisLabel: { fontSize: 12 },
            splitLine: { show: false }
          }
        ]
        option.series = [
          {
            name: '销售额',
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
            yAxisIndex: 0,
            data: amounts
          },
          {
            name: 'SKU销量',
            type: 'bar',
            barWidth: '30%',
            itemStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: '#F56C6C' },
                { offset: 1, color: '#E6A23C' }
              ])
            },
            yAxisIndex: 1,
            data: skuQty
          }
        ]
      }

      this.chartInstance?.hideLoading()
      this.chartInstance?.setOption(option, true)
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