<template>
  <div class="week-time-range-picker">
    <el-checkbox-group v-model="checkedDays">
      <el-checkbox
        v-for="day in daysOfWeek"
        :key="day.value"
        :label="day.value"
      >
        {{ day.label }}
      </el-checkbox>
    </el-checkbox-group>

    <div class="time-selectors">
      <div v-for="(item, index) in selectedItems" :key="index" class="time-item">
        <span>{{ getDayLabel(item.day) }}:</span>
        <el-time-picker
          is-range
          v-model="item.time"
          value-format="HH:mm"
          format="HH:mm"
          range-separator="至"
          start-placeholder="开始时间"
          end-placeholder="结束时间"
          :picker-options="{
            selectableRange: '00:00:00 - 23:59:59'
          }"
        />
        <el-button @click="removeItem(index)" type="text" style="margin-left: 10px;">删除</el-button>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: "WeekTimeRangePicker",
  data() {
    return {
      daysOfWeek: [
        { label: "周一", value: 1 },
        { label: "周二", value: 2 },
        { label: "周三", value: 3 },
        { label: "周四", value: 4 },
        { label: "周五", value: 5 },
        { label: "周六", value: 6 },
        { label: "周日", value: 0 },
      ],
      checkedDays: [],
      selectedItems: [], //{ day: 1, time: [...] }
    };
  },
  methods: {
    getDayLabel(dayValue) {
      const day = this.daysOfWeek.find(d => d.value === dayValue);
      return day ? day.label : "";
    },
    getDayValue(label) {
      const day = this.daysOfWeek.find(d => d.label === label);
      return day ? day.value : null;
    },

    // 设置初始数据
    setData(dataString) {
      if (!dataString) return;

      const lines = dataString.split(/\n|；|;/); // 多种换行或分隔符
      const items = [];
      const checkedDays = [];

      lines.forEach(line => {
        const match = line.trim().match(/(周一|周二|周三|周四|周五|周六|周日)\s*(\d{2}:\d{2})-(\d{2}:\d{2})/);
        if (match) {
          const dayLabel = match[1];
          const start = match[2];
          const end = match[3];

          const dayValue = this.getDayValue(dayLabel);
          if (dayValue !== null) {
            items.push({
              day: dayValue,
              time: [start, end],
            });
            checkedDays.push(dayValue);
          }
        }
      });

      this.checkedDays = [...new Set(checkedDays)]; // 去重
      this.selectedItems = items;
    },

    getData() {
      return this.selectedItems
        .filter(item => item.time && item.time[0] && item.time[1])
        .map(item => `${this.getDayLabel(item.day)} ${item.time[0]}-${item.time[1]}`)
        .join("\n");
    },

    removeItem(index) {
      this.selectedItems.splice(index, 1);
    },
  },
  watch: {
    checkedDays(newVal) {
      // 删除未勾选的项
      this.selectedItems = this.selectedItems.filter(item =>
        newVal.includes(item.day)
      );

      // 补充新勾选的项
      newVal.forEach(day => {
        const count = this.selectedItems.filter(item => item.day === day).length;
        if (count === 0) {
          this.selectedItems.push({ day, time: null });
        }
      });
    },
    selectedItems: {
      deep: true,
      handler() {
        const result = this.getData();
        this.$emit("change", result);
      },
    },
  },
};
</script>

<style scoped>
.week-time-range-picker {
  padding: 10px;
  border: 1px solid #ebeef5;
  border-radius: 4px;
}

.time-selectors {
  margin-top: 10px;
  display: flex;
  flex-direction: column;
}

.time-item {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}

.time-item span {
  width: 50px;
  margin-right: 10px;
}

</style>
