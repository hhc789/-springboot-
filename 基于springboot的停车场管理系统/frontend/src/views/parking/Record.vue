<template>
  <div>
    <h2 class="page-header">进出记录</h2>
    <div class="card-panel">
      <el-form :inline="true" class="toolbar">
        <el-form-item>
          <el-input v-model="query.plateNumber" placeholder="车牌号" clearable style="width:180px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="load">查询</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="plateNumber" label="车牌" width="110" />
        <el-table-column prop="zoneId" label="分区ID" width="80" />
        <el-table-column prop="spaceId" label="车位ID" width="80" />
        <el-table-column prop="entryTime" label="入场时间" width="170" />
        <el-table-column prop="exitTime" label="出场时间" width="170" />
        <el-table-column prop="entryType" label="类型" width="90">
          <template #default="{ row }">{{ ['临时车', '预约车', '月卡'][row.entryType] }}</template>
        </el-table-column>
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
import { record } from '@/api'

const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const query = reactive({ plateNumber: '' })

async function load() {
  const res = await record.page({ pageNum: pageNum.value, pageSize: pageSize.value, ...query })
  list.value = res?.list || []
  total.value = res?.total || 0
}

onMounted(load)
</script>

<style scoped>
.toolbar { margin-bottom: 12px; }
.pagination { margin-top: 16px; }
</style>
