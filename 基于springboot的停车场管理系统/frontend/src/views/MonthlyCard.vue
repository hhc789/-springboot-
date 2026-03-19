<template>
  <div>
    <h2 class="page-header">月卡管理</h2>
    <el-tabs v-model="activeTab">
      <el-tab-pane label="月卡套餐" name="type">
        <div class="card-panel">
          <el-button type="primary" class="mb" @click="openTypeEdit()">新增套餐</el-button>
          <el-table :data="typeList" border stripe>
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="cardName" label="名称" />
            <el-table-column prop="cardType" label="类型" width="90">
              <template #default="{ row }">{{ ['', '月卡', '季卡', '年卡'][row.cardType] }}</template>
            </el-table-column>
            <el-table-column prop="durationDays" label="有效天数" width="100" />
            <el-table-column prop="price" label="价格(元)" width="100" />
            <el-table-column prop="status" label="状态" width="80">
              <template #default="{ row }">{{ row.status === 1 ? '上架' : '下架' }}</template>
            </el-table-column>
            <el-table-column label="操作" width="120">
              <template #default="{ row }">
                <el-button type="primary" link @click="openTypeEdit(row)">编辑</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>
      <el-tab-pane label="我的月卡" name="my">
        <div class="card-panel">
          <el-table :data="myList" border stripe>
            <el-table-column prop="plateNumber" label="车牌" />
            <el-table-column prop="startTime" label="生效开始" width="170" />
            <el-table-column prop="endTime" label="生效结束" width="170" />
            <el-table-column prop="status" label="状态" width="80">
              <template #default="{ row }">{{ row.status === 1 ? '有效' : '已过期' }}</template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>
    </el-tabs>
    <el-dialog v-model="typeVisible" title="月卡套餐" width="500px" @close="typeForm = {}">
      <el-form :model="typeForm" label-width="90px">
        <el-form-item label="名称"><el-input v-model="typeForm.cardName" /></el-form-item>
        <el-form-item label="类型">
          <el-select v-model="typeForm.cardType">
            <el-option label="月卡" :value="1" />
            <el-option label="季卡" :value="2" />
            <el-option label="年卡" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="有效天数"><el-input-number v-model="typeForm.durationDays" :min="1" /></el-form-item>
        <el-form-item label="价格(元)"><el-input-number v-model="typeForm.price" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="typeForm.description" type="textarea" /></el-form-item>
        <el-form-item label="状态"><el-radio-group v-model="typeForm.status"><el-radio :label="1">上架</el-radio><el-radio :label="0">下架</el-radio></el-radio-group></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="typeVisible = false">取消</el-button>
        <el-button type="primary" @click="submitType">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { monthlyCard } from '@/api'

const activeTab = ref('type')
const typeList = ref([])
const myList = ref([])
const typeVisible = ref(false)
const typeForm = ref({})

async function loadTypes() {
  typeList.value = await monthlyCard.typeList(1)
}

async function loadMy() {
  myList.value = await monthlyCard.my()
}

function openTypeEdit(row) {
  typeForm.value = row ? { ...row } : { cardName: '', cardType: 1, durationDays: 30, price: 0, description: '', status: 1 }
  typeVisible.value = true
}

async function submitType() {
  await monthlyCard.saveType(typeForm.value)
  ElMessage.success('保存成功')
  typeVisible.value = false
  loadTypes()
}

watch(activeTab, (v) => { if (v === 'my') loadMy() })
onMounted(loadTypes)
</script>

<style scoped>
.mb { margin-bottom: 12px; }
</style>
