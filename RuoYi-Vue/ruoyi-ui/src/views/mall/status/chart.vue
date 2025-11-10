<template>
  <div class="app-container">
    <el-card>
      <div slot="header" class="clearfix">
        <el-form :inline="true">
          <el-form-item label="统计周期">
            <el-select v-model="queryParams.type" placeholder="请选择" @change="onTypeChange">
              <el-option label="按日" value="day" />
              <el-option label="按月" value="month" />
              <el-option label="按年" value="year" />
            </el-select>
          </el-form-item>

          <el-form-item label="选择时间">
            <!-- 按日：选择具体日期 -->
            <el-date-picker
              v-if="queryParams.type === 'day'"
              v-model="queryParams.date"
              type="date"
              value-format="yyyy-MM-dd"
              placeholder="请选择日期"
              @change="loadData"
            />
            <!-- 按月：选择年月 -->
            <el-date-picker
              v-else-if="queryParams.type === 'month'"
              v-model="queryParams.date"
              type="month"
              value-format="yyyy-MM"
              placeholder="请选择月份"
              @change="loadData"
            />
            <!-- 按年：选择年份 -->
            <el-date-picker
              v-else-if="queryParams.type === 'year'"
              v-model="queryParams.date"
              type="year"
              value-format="yyyy"
              placeholder="请选择年份"
              @change="loadData"
            />
            <span v-else>请选择统计周期</span>
          </el-form-item>
        </el-form>
      </div>

      <div ref="chartDom" style="width: 100%; height: 500px"></div>
    </el-card>
  </div>
</template>

<script>
import * as echarts from "echarts";
import { getOrderStatusByPeriod } from "@/api/mall/statistics"; // ✅ 使用新接口

export default {
  name: "OrderStatusChart",
  data() {
    return {
      chart: null,
      queryParams: {
        type: "day",
        date: this.getInitialDate("day")
      },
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
    this.initChart();
    this.loadData();
  },
  beforeDestroy() {
    if (this.chart) {
      this.chart.dispose();
    }
  },
  methods: {
    getInitialDate(type) {
      const now = new Date();
      if (type === "day") {
        return now.toISOString().substring(0, 10); // "2025-10-29"
      } else if (type === "month") {
        return now.toISOString().substring(0, 7); // "2025-10"
      } else if (type === "year") {
        return now.getFullYear().toString(); // "2025"
      }
      return "";
    },

    onTypeChange(newType) {
      this.queryParams.date = this.getInitialDate(newType);
      this.loadData();
    },

    initChart() {
      this.chart = echarts.init(this.$refs.chartDom);
    },

    async loadData() {
      const { type, date } = this.queryParams;
      if (!date) return;

      try {
        // ✅ 调用通用接口
        const response = await getOrderStatusByPeriod({ type, date });
        const rawData = response.data; // [{ status: 0, count: 5 }, ...]

        // 初始化所有状态为 0（确保顺序和完整性）
        const statusCounts = {};
        this.statusOrder.forEach(status => {
          statusCounts[status] = 0;
        });

        // 填充实际数据
        rawData.forEach(item => {
          if (statusCounts.hasOwnProperty(item.status)) {
            statusCounts[item.status] = item.count;
          }
        });

        const categories = this.statusOrder.map(s => this.statusMap[s]);
        const counts = this.statusOrder.map(s => statusCounts[s]);

        this.chart.setOption({
          title: {
            text: `${date} 订单状态分布`,
            left: "center"
          },
          tooltip: {
            trigger: "axis",
            axisPointer: { type: "shadow" }
          },
          grid: {
            left: "3%",
            right: "4%",
            bottom: "15%",
            containLabel: true
          },
          xAxis: {
            type: "category",
            data: categories
          },
          yAxis: {
            type: "value",
            name: "订单数量"
          },
          series: [
            {
              name: "订单数",
              type: "bar",
              data: counts,
              label: {
                show: true,
                position: "top"
              },
              itemStyle: {
                color: "#409EFF"
              }
            }
          ]
        }, true);
      } catch (error) {
        this.$message.error("加载订单状态数据失败");
        console.error(error);
      }
    }
  }
};
</script>