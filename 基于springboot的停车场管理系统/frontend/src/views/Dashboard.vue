<template>
  <div class="dashboard">
    <h2 class="page-header">运营驾驶舱</h2>
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <div class="stat-card blue">
          <div class="label">今日营收（元）</div>
          <div class="value">{{ overview.todayRevenue ?? '0.00' }}</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card slate">
          <div class="label">今日订单数</div>
          <div class="value">{{ overview.todayOrderCount ?? 0 }}</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card indigo">
          <div class="label">当前在场车辆</div>
          <div class="value">{{ overview.currentParkingCount ?? 0 }}</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="label">车位利用率</div>
          <div class="value">{{ utilization }}%</div>
        </div>
      </el-col>
    </el-row>
    <el-row :gutter="20">
      <el-col :span="12">
        <div class="card-panel">
          <div class="panel-title">收入趋势</div>
          <div ref="revenueChartRef" style="height: 300px;"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="card-panel">
          <div class="panel-title">车位热度（按小时）</div>
          <div ref="heatChartRef" style="height: 300px;"></div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import * as echarts from 'echarts'
import { dashboard } from '@/api'

const overview = ref({})
const revenueList = ref([])
const heatList = ref([])
const revenueChartRef = ref(null)
const heatChartRef = ref(null)

const utilization = computed(() => {
  const stats = overview.value?.zoneStats?.[0]
  if (!stats || !stats.totalSpaces) return 0
  return Math.round((stats.occupied / stats.totalSpaces) * 100) || 0
})

async function loadOverview() {
  overview.value = await dashboard.overview()
}

async function loadRevenue() {
  const end = new Date()
  const start = new Date()
  start.setDate(start.getDate() - 7)
  const res = await dashboard.revenue({
    startDate: start.toISOString().slice(0, 10),
    endDate: end.toISOString().slice(0, 10)
  })
  revenueList.value = res?.list || []
}

async function loadHeat() {
  heatList.value = await dashboard.heat({}) || []
}

function initRevenueChart() {
  if (!revenueChartRef.value) return
  const chart = echarts.init(revenueChartRef.value)
  chart.setOption({
    color: ['#2563eb'],
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: revenueList.value.map(i => i.date) },
    yAxis: { type: 'value', name: '元' },
    series: [{ name: '收入', type: 'bar', data: revenueList.value.map(i => Number(i.amount)) }]
  })
}

function initHeatChart() {
  if (!heatChartRef.value) return
  const chart = echarts.init(heatChartRef.value)
  chart.setOption({
    color: ['#3b82f6'],
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: heatList.value.map(i => i.label) },
    yAxis: { type: 'value', name: '入场数' },
    series: [{ name: '入场', type: 'line', smooth: true, data: heatList.value.map(i => i.count) }]
  })
}

onMounted(async () => {
  await loadOverview()
  await loadRevenue()
  await loadHeat()
  initRevenueChart()
  initHeatChart()
})
</script>

<style scoped lang="scss">
.stats-row { margin-bottom: 20px; }
.stat-card {
  padding: 20px;
  border-radius: 10px;
  .label { font-size: 13px; opacity: 0.9; margin-bottom: 8px; }
  .value { font-size: 26px; font-weight: 700; }
}
.panel-title { font-weight: 600; margin-bottom: 16px; color: #0f172a; }
</style>
