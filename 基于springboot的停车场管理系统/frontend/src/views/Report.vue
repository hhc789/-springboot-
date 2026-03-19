<template>
  <div>
    <h2 class="page-header">财务报表</h2>
    <div class="card-panel">
      <el-form :inline="true" class="toolbar">
        <el-form-item label="开始日期">
          <el-date-picker v-model="startDate" type="date" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="结束日期">
          <el-date-picker v-model="endDate" type="date" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="load">查询</el-button>
        </el-form-item>
      </el-form>
      <div ref="chartRef" style="height: 400px;"></div>
      <el-table :data="revenueList" border stripe class="mt">
        <el-table-column prop="date" label="日期" width="120" />
        <el-table-column prop="amount" label="收入(元)" />
        <el-table-column prop="count" label="订单数" width="100" />
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import * as echarts from 'echarts'
import { dashboard } from '@/api'

const chartRef = ref(null)
const startDate = ref('')
const endDate = ref('')
const revenueList = ref([])

function initDates() {
  const end = new Date()
  const start = new Date()
  start.setDate(start.getDate() - 30)
  startDate.value = start.toISOString().slice(0, 10)
  endDate.value = end.toISOString().slice(0, 10)
}

async function load() {
  const res = await dashboard.revenue({ startDate: startDate.value, endDate: endDate.value })
  revenueList.value = res?.list || []
  if (chartRef.value) {
    const chart = echarts.init(chartRef.value)
    chart.setOption({
      color: ['#2563eb'],
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: { type: 'category', data: revenueList.value.map(i => i.date) },
      yAxis: { type: 'value', name: '元' },
      series: [{ name: '收入', type: 'bar', data: revenueList.value.map(i => Number(i.amount)) }]
    })
  }
}

onMounted(() => {
  initDates()
  load()
})
</script>

<style scoped>
.toolbar { margin-bottom: 16px; }
.mt { margin-top: 20px; }
</style>
