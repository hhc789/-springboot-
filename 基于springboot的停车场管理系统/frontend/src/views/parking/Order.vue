<template>
  <div>
    <h2 class="page-header">停车订单</h2>
    <div class="card-panel">
      <el-form :inline="true" class="toolbar">
        <el-form-item>
          <el-input v-model="query.orderNo" placeholder="订单号" clearable style="width:200px" />
        </el-form-item>
        <el-form-item>
          <el-select v-model="query.payStatus" placeholder="支付状态" clearable style="width:120px">
            <el-option label="未支付" :value="0" />
            <el-option label="已支付" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="load">查询</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="list" border stripe>
        <el-table-column prop="orderNo" label="订单号" width="200" />
        <el-table-column prop="plateNumber" label="车牌" width="110" />
        <el-table-column prop="entryTime" label="入场时间" width="170" />
        <el-table-column prop="exitTime" label="出场时间" width="170" />
        <el-table-column prop="durationMinutes" label="时长(分钟)" width="100" />
        <el-table-column prop="finalAmount" label="实付(元)" width="90" />
        <el-table-column prop="payStatus" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.payStatus === 1 ? 'success' : 'warning'">{{ ['未支付', '已支付', '已退款', '已取消'][row.payStatus] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="payType" label="支付方式" width="90" />
      </el-table>
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        class="pagination"
        @current-change="load"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { order } from '@/api'

const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const query = reactive({ orderNo: '', payStatus: null })

async function load() {
  const res = await order.page({ pageNum: pageNum.value, pageSize: pageSize.value, ...query })
  list.value = res?.list || []
  total.value = res?.total || 0
}

onMounted(load)
</script>

<style scoped>
.toolbar { margin-bottom: 12px; }
.pagination { margin-top: 16px; }
</style>
