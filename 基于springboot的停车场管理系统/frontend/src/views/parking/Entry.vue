<template>
  <div>
    <h2 class="page-header">车辆进出</h2>
    <div class="card-panel">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="车辆入场" name="in">
          <el-form :inline="true">
            <el-form-item label="车牌号">
              <el-input v-model="entryForm.plateNumber" placeholder="请输入车牌" style="width:180px" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="entryLoading" @click="doEntry">确认入场</el-button>
            </el-form-item>
          </el-form>
          <p class="tip">入场后将自动分配空闲车位，月卡/预约车将自动识别。</p>
        </el-tab-pane>
        <el-tab-pane label="车辆出场" name="out">
          <el-form :inline="true">
            <el-form-item label="车牌号">
              <el-input v-model="exitForm.plateNumber" placeholder="请输入车牌" style="width:180px" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="exitLoading" @click="doExit">确认出场</el-button>
            </el-form-item>
          </el-form>
          <template v-if="currentOrder">
            <el-descriptions title="计费信息" border class="mt">
              <el-descriptions-item label="车牌">{{ currentOrder.plateNumber }}</el-descriptions-item>
              <el-descriptions-item label="停车时长">{{ currentOrder.durationMinutes }} 分钟</el-descriptions-item>
              <el-descriptions-item label="应付金额">¥ {{ currentOrder.finalAmount }}</el-descriptions-item>
            </el-descriptions>
            <el-button type="primary" class="mt" @click="doPay">模拟支付</el-button>
          </template>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { entryExit } from '@/api'

const activeTab = ref('in')
const entryForm = reactive({ plateNumber: '' })
const exitForm = reactive({ plateNumber: '' })
const entryLoading = ref(false)
const exitLoading = ref(false)
const currentOrder = ref(null)

async function doEntry() {
  if (!entryForm.plateNumber?.trim()) {
    ElMessage.warning('请输入车牌号')
    return
  }
  entryLoading.value = true
  try {
    const res = await entryExit.entry({ plateNumber: entryForm.plateNumber.trim() })
    ElMessage.success('入场成功，车位已分配')
    entryForm.plateNumber = ''
  } finally {
    entryLoading.value = false
  }
}

async function doExit() {
  if (!exitForm.plateNumber?.trim()) {
    ElMessage.warning('请输入车牌号')
    return
  }
  exitLoading.value = true
  try {
    const res = await entryExit.exit({ plateNumber: exitForm.plateNumber.trim() })
    currentOrder.value = res
    ElMessage.success('出场成功，请支付')
  } finally {
    exitLoading.value = false
  }
}

async function doPay() {
  if (!currentOrder.value?.id) return
  await entryExit.pay({ orderId: currentOrder.value.id, payType: 'WECHAT', transactionId: 'MOCK-' + Date.now() })
  ElMessage.success('支付成功')
  currentOrder.value = null
  exitForm.plateNumber = ''
}
</script>
