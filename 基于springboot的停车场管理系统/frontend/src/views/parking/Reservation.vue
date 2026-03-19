<template>
  <div>
    <h2 class="page-header">预约管理</h2>
    <div class="card-panel">
      <el-form :inline="true" class="toolbar">
        <el-form-item>
          <el-select v-model="query.status" placeholder="状态" clearable style="width:120px">
            <el-option label="待入场" :value="0" />
            <el-option label="已入场" :value="1" />
            <el-option label="已取消" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="load">查询</el-button>
          <el-button @click="openAdd">新增预约</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="list" border stripe>
        <el-table-column prop="plateNumber" label="车牌" width="110" />
        <el-table-column prop="zoneId" label="分区ID" width="80" />
        <el-table-column prop="reservedStartTime" label="预约开始" width="170" />
        <el-table-column prop="reservedEndTime" label="预约结束" width="170" />
        <el-table-column prop="depositAmount" label="保证金" width="90" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">{{ ['待入场', '已入场', '已取消', '已过期'][row.status] }}</template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" type="danger" link @click="cancel(row)">取消</el-button>
          </template>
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
    <el-dialog v-model="addVisible" title="新增预约" width="500px">
      <el-form :model="addForm" label-width="100px">
        <el-form-item label="车牌号"><el-input v-model="addForm.plateNumber" /></el-form-item>
        <el-form-item label="分区">
          <el-select v-model="addForm.zoneId" placeholder="选择分区" style="width:100%">
            <el-option v-for="z in zones" :key="z.id" :label="z.zoneName" :value="z.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="预约开始"><el-date-picker v-model="addForm.reservedStartTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width:100%" /></el-form-item>
        <el-form-item label="预约结束"><el-date-picker v-model="addForm.reservedEndTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width:100%" /></el-form-item>
        <el-form-item label="保证金"><el-input-number v-model="addForm.depositAmount" :min="0" :precision="2" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReservation">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { reservation, zone } from '@/api'

const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const query = reactive({ status: null })
const addVisible = ref(false)
const zones = ref([])
const addForm = reactive({
  plateNumber: '',
  zoneId: null,
  reservedStartTime: '',
  reservedEndTime: '',
  depositAmount: 0
})

async function load() {
  const res = await reservation.page({ pageNum: pageNum.value, pageSize: pageSize.value, ...query })
  list.value = res?.list || []
  total.value = res?.total || 0
}

async function loadZones() {
  zones.value = await zone.list()
}

function openAdd() {
  addForm.plateNumber = ''
  addForm.zoneId = zones.value[0]?.id
  addForm.reservedStartTime = ''
  addForm.reservedEndTime = ''
  addForm.depositAmount = 0
  addVisible.value = true
}

async function submitReservation() {
  await reservation.save(addForm)
  ElMessage.success('预约成功')
  addVisible.value = false
  load()
}

async function cancel(row) {
  await reservation.cancel(row.id)
  ElMessage.success('已取消')
  load()
}

onMounted(() => { load(); loadZones() })
</script>

<style scoped>
.toolbar { margin-bottom: 12px; }
.pagination { margin-top: 16px; }
</style>
