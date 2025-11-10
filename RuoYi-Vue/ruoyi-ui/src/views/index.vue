<template>
  <div class="app-container home">
    <el-row :gutter="20">
      <!-- 数据统计卡片 -->
      <el-col :span="24" class="card-item">
        <el-card>
          <div slot="header" class="clearfix">
            <span>数据概览</span>
          </div>
          <div class="data-overview">
            <el-row :gutter="20">
              <el-col :span="6">
                <div class="data-card">
                  <div class="data-icon" style="background-color: #409EFF;">
                    <i class="el-icon-shopping-bag-1"></i>
                  </div>
                  <div class="data-info">
                    <div class="data-title">商品总数</div>
                    <div class="data-value">{{ mallInfo.productCount || 0 }}</div>
                  </div>
                </div>
              </el-col>
              <el-col :span="6">
                <div class="data-card">
                  <div class="data-icon" style="background-color: #67C23A;">
                    <i class="el-icon-s-order"></i>
                  </div>
                  <div class="data-info">
                    <div class="data-title">订单总数</div>
                    <div class="data-value">{{ mallInfo.orderCount || 0 }}</div>
                  </div>
                </div>
              </el-col>
              <!-- <el-col :span="6">
                <div class="data-card">
                  <div class="data-icon" style="background-color: #E6A23C;">
                    <i class="el-icon-user"></i>
                  </div>
                  <div class="data-info">
                    <div class="data-title">用户总数</div>
                    <div class="data-value">{{ mallInfo.userCount || 0 }}</div>
                  </div>
                </div>
              </el-col> -->
              <el-col :span="6">
                <div class="data-card">
                  <div class="data-icon" style="background-color: #F56C6C;">
                    <i class="el-icon-collection"></i>
                  </div>
                  <div class="data-info">
                    <div class="data-title">分类总数</div>
                    <div class="data-value">{{ mallInfo.categoryCount || 0 }}</div>
                  </div>
                </div>
              </el-col>
            </el-row>
          </div>
        </el-card>
      </el-col>

      <!-- 第二行：销售统计 + 最新订单 -->
      <el-col :span="16" class="card-item">
        <el-card>
          <div slot="header" class="clearfix">
            <span>销售统计</span>
          </div>
          <div ref="salesChart" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="8" class="card-item">
        <el-card>
          <div slot="header" class="clearfix">
            <span>最新订单</span>
          </div>
          <div class="latest-orders">
            <el-table :data="latestOrders" style="width: 100%">
              <el-table-column prop="orderNumber" label="订单号" show-overflow-tooltip>
                <template slot-scope="scope">
                  <el-link type="primary" :underline="false">{{ scope.row.orderNumber }}</el-link>
                </template>
              </el-table-column>
              <el-table-column prop="totalAmount" label="金额" width="80">
                <template slot-scope="scope">
                  ¥{{ scope.row.totalAmount }}
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="80">
                <template slot-scope="scope">
                  <el-tag :type="getOrderStatusType(scope.row.status)">
                    {{ getOrderStatusText(scope.row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-card>
      </el-col>

      <!-- 第三行：用户活跃度（单独一行） -->
      <el-col :span="24" class="card-item">
        <el-card>
          <div slot="header" class="clearfix">
            <span>用户活跃度</span>
          </div>
          <div ref="userChart" class="chart-container"></div>
        </el-card>
      </el-col>

      <!-- 第四行：订单状态统计（按月） -->
      <el-col :span="24" class="card-item">
        <el-card>
          <div slot="header" class="clearfix">
            <span>订单状态统计（按月）</span>
          </div>
          <div ref="statusChart" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import { listOrder } from "@/api/mall/order";
import { listProduct } from "@/api/mall/product";
import { listCategory } from "@/api/mall/category";
import { fetchSalesReport, getOrderStatusByPeriod, fetchUserReport } from "@/api/mall/statistics";

export default {
  name: "Index",
  data() {
    return {
      version: "3.8.3",
      mallInfo: {
        productCount: 0,
        orderCount: 0,
        categoryCount: 0,
        userCount: 0
      },
      latestOrders: [],
      salesChartInstance: null,
      statusChartInstance: null,
      userChartInstance: null,
      statusMap: {
        0: "待付款",
        1: "待发货",
        2: "待收货",
        3: "已完成",
        4: "待评价",
        5: "已取消"
      },
      statusOrder: [0, 1, 2, 3, 4, 5]
    };
  },
  mounted() {
    this.initCharts();
    this.loadData();
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.handleResize);
    this.disposeCharts();
  },
  methods: {
    disposeCharts() {
      [this.salesChartInstance, this.statusChartInstance, this.userChartInstance].forEach(chart => {
        if (chart) chart.dispose();
      });
    },
    initCharts() {
      this.salesChartInstance = echarts.init(this.$refs.salesChart);
      this.statusChartInstance = echarts.init(this.$refs.statusChart);
      this.userChartInstance = echarts.init(this.$refs.userChart);
      window.addEventListener('resize', this.handleResize);
    },
    handleResize() {
      this.salesChartInstance?.resize();
      this.statusChartInstance?.resize();
      this.userChartInstance?.resize();
    },
    loadData() {
      this.loadMallInfo();
      this.loadLatestOrders();
      this.loadSalesChart();
      this.loadStatusChart(); // 按月
      this.loadUserChart();
    },
    loadMallInfo() {
      listProduct({ pageSize: 1 }).then(response => {
        this.mallInfo.productCount = response.total;
      });
      listOrder({ pageSize: 1 }).then(response => {
        this.mallInfo.orderCount = response.total;
      });
      listCategory({ pageSize: 1 }).then(response => {
        this.mallInfo.categoryCount = response.total;
      });
      this.mallInfo.userCount = 0;
    },
    loadLatestOrders() {
      listOrder({
        pageSize: 5,
        orderByColumn: "order_time",
        isAsc: "desc"
      }).then(response => {
        this.latestOrders = response.rows || [];
      });
    },
    loadSalesChart() {
      this.salesChartInstance.showLoading({ text: '加载中...' });
      const queryParams = { type: 'day' };
      fetchSalesReport(queryParams)
        .then(res => {
          const data = res.data || [];
          const dates = data.map(d => d.statsDate);
          const amounts = data.map(d => parseFloat((d.totalSalesAmount || 0).toFixed(2)));
          const counts = data.map(d => d.orderCount || 0);

          if (data.length === 0) {
            this.salesChartInstance.hideLoading();
            this.salesChartInstance.setOption({
              title: { text: '暂无销售数据', left: 'center', top: 'center', textStyle: { color: '#999' } },
              xAxis: { show: false }, yAxis: [{ show: false }, { show: false }], series: []
            }, true);
            return;
          }

          this.salesChartInstance.hideLoading();
          this.salesChartInstance.setOption({
            backgroundColor: 'transparent',
            tooltip: { trigger: 'axis', axisPointer: { type: 'cross' } },
            grid: { left: '3%', right: '4%', bottom: '15%', top: '15%', containLabel: true },
            xAxis: {
              type: 'category',
              data: dates,
              axisLabel: { fontSize: 12, rotate: dates.length > 7 ? 30 : 0 }
            },
            yAxis: [
              { type: 'value', name: '金额（元）', position: 'left', splitLine: { show: true } },
              { type: 'value', name: '订单数', position: 'right', splitLine: { show: false } }
            ],
            series: [
              {
                name: '销售额',
                type: 'line',
                smooth: true,
                symbol: 'circle',
                lineStyle: { width: 2, color: '#409EFF' },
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
            ],
            legend: { bottom: 10, textStyle: { fontSize: 12 } }
          }, true);
        })
        .catch(err => {
          console.error('销售图表加载失败:', err);
          this.salesChartInstance.hideLoading();
          this.$message.error('销售数据加载失败');
        });
    },
    loadStatusChart() {
      // ✅ 改为按月统计
      this.statusChartInstance.showLoading({ text: '加载中...' });
      const now = new Date();
      const year = now.getFullYear();
      const month = String(now.getMonth() + 1).padStart(2, '0');
      const period = `${year}-${month}`; // 如 "2025-10"

      getOrderStatusByPeriod({ type: "month", date: period })
        .then(response => {
          const rawData = response.data || [];
          const statusCounts = {};
          this.statusOrder.forEach(status => statusCounts[status] = 0);
          rawData.forEach(item => {
            if (statusCounts.hasOwnProperty(item.status)) {
              statusCounts[item.status] = item.count;
            }
          });

          const categories = this.statusOrder.map(s => this.statusMap[s]);
          const counts = this.statusOrder.map(s => statusCounts[s]);

          this.statusChartInstance.hideLoading();
          this.statusChartInstance.setOption({
            title: { text: '订单状态分布（按月）', left: "center" },
            tooltip: { trigger: "axis", axisPointer: { type: "shadow" } },
            grid: { left: "15%", right: "10%", bottom: "15%", containLabel: true },
            xAxis: { type: "value", name: "订单数量" },
            yAxis: {
              type: "category",
              data: categories,
              axisLabel: { fontSize: 12 }
            },
            series: [{
              name: "订单数",
              type: "bar",
              data: counts,
              label: { show: true, position: "right", fontSize: 12 },
              itemStyle: { color: "#409EFF" }
            }]
          }, true);
        })
        .catch(err => {
          console.error('订单状态图表加载失败:', err);
          this.statusChartInstance.hideLoading();
          this.$message.error('订单状态数据加载失败');
        });
    },
    loadUserChart() {
      this.userChartInstance.showLoading({ text: '加载中...' });
      fetchUserReport({ type: 'day' })
        .then(res => {
          const data = res.data || [];
          const dates = data.map(d => d.statsDate);
          const loginCounts = data.map(d => d.loginCount || 0);
          const activeUsers = data.map(d => d.activeUserCount || 0);

          if (data.length === 0) {
            this.userChartInstance.hideLoading();
            this.userChartInstance.setOption({
              title: { text: '暂无数据', left: 'center', top: 'center', textStyle: { color: '#999' } },
              xAxis: { show: false }, yAxis: { show: false }, series: []
            });
            return;
          }

          this.userChartInstance.hideLoading();
          this.userChartInstance.setOption({
            backgroundColor: 'transparent',
            tooltip: { trigger: 'axis' },
            legend: { data: ['登录次数', '活跃用户'], bottom: 10, textStyle: { fontSize: 12 } },
            grid: { left: '3%', right: '4%', bottom: '15%', top: '15%', containLabel: true },
            xAxis: {
              type: 'category',
              data: dates,
              axisLabel: { fontSize: 12, rotate: dates.length > 7 ? 30 : 0 }
            },
            yAxis: { type: 'value', name: '人数', nameGap: 30 },
            series: [
              {
                name: '登录次数',
                type: 'line',
                smooth: true,
                symbol: 'circle',
                lineStyle: { width: 2, color: '#409EFF' },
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
          }, true);
        })
        .catch(err => {
          console.error('用户图表加载失败:', err);
          this.userChartInstance.hideLoading();
          this.$message.error('用户数据加载失败');
        });
    },
    getOrderStatusType(status) {
      const map = { 0: '', 1: 'warning', 2: 'primary', 3: 'success', 4: 'info', 5: 'danger' };
      return map[status] || '';
    },
    getOrderStatusText(status) {
      return this.statusMap[status] || '未知状态';
    }
  }
};
</script>

<style scoped lang="scss">
.home {
  .card-item { margin-bottom: 20px; 
  }
  .data-overview .data-card {
    display: flex; align-items: center; padding: 20px 10px;
    .data-icon {
      width: 60px; height: 60px; border-radius: 8px; display: flex; align-items: center; justify-content: center; margin-right: 15px;
      i { font-size: 30px; color: #fff; }
    }
    .data-info {
      .data-title { font-size: 14px; color: #666; margin-bottom: 5px; }
      .data-value { font-size: 24px; font-weight: bold; color: #333; }
    }
  }
  .chart-container { width: 100%; height: 350px; }
  .latest-orders { height: 350px; ::v-deep .el-table { height: calc(100% - 40px); .el-table__body-wrapper { height: calc(100% - 40px); overflow-y: auto; } } }
}
</style>