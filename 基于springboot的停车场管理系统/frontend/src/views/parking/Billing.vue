<template>
  <div>
    <h2 class="page-header">计费规则</h2>
    <div class="card-panel">
      <el-button type="primary" class="mb" @click="openEdit()">新增规则</el-button>
      <el-table :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="ruleName" label="规则名称" />
        <el-table-column prop="ruleType" label="类型" width="120">
          <template #default="{ row }">{{ ['', '按小时', '按次', '日夜不同价', '高峰期分段'][row.ruleType] }}</template>
        </el-table-column>
        <el-table-column prop="basePrice" label="首小时/基础(元)" width="120" />
        <el-table-column prop="unitPrice" label="单位价(元)" width="100" />
        <el-table-column prop="freeMinutes" label="免费(分钟)" width="100" />
        <el-table-column prop="isDefault" label="默认" width="80">
          <template #default="{ row }">{{ row.isDefault ? '是' : '否' }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">{{ row.status === 1 ? '启用' : '禁用' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button type="primary" link @click="openEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    <el-dialog v-model="visible" title="计费规则" width="560px" @close="form = {}">
      <el-form :model="form" label-width="120px">
        <el-form-item label="规则名称"><el-input v-model="form.ruleName" /></el-form-item>
        <el-form-item label="类型">
          <el-select v-model="form.ruleType">
            <el-option label="按小时" :value="1" />
            <el-option label="按次" :value="2" />
            <el-option label="日夜不同价" :value="3" />
            <el-option label="高峰期分段" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="基础价/首小时(元)"><el-input-number v-model="form.basePrice" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="单位价(元)"><el-input-number v-model="form.unitPrice" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="免费时长(分钟)"><el-input-number v-model="form.freeMinutes" :min="0" /></el-form-item>
        <el-form-item label="单日封顶(元)"><el-input-number v-model="form.maxDailyAmount" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="默认规则"><el-switch v-model="form.isDefault" :active-value="1" :inactive-value="0" /></el-form-item>
        <el-form-item label="状态"><el-radio-group v-model="form.status"><el-radio :label="1">启用</el-radio><el-radio :label="0">禁用</el-radio></el-radio-group></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" @click="submit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { billingRule } from '@/api'

const list = ref([])
const visible = ref(false)
const form = ref({})

async function load() {
  list.value = await billingRule.list()
}

function openEdit(row) {
  form.value = row ? { ...row } : { ruleName: '', ruleType: 1, basePrice: 0, unitPrice: 0, freeMinutes: 15, isDefault: 0, status: 1 }
  visible.value = true
}

async function submit() {
  await billingRule.save(form.value)
  ElMessage.success('保存成功')
  visible.value = false
  load()
}

async function remove(row) {
  await ElMessageBox.confirm('确定删除？')
  await billingRule.delete(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>

<style scoped>
.mb { margin-bottom: 12px; }
</style>
