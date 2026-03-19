<template>
  <div>
    <h2 class="page-header">分区管理</h2>
    <div class="card-panel">
      <el-button v-permission="['SUPER_ADMIN']" type="primary" class="mb" @click="openEdit()">新增分区</el-button>
      <el-table :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="zoneName" label="分区名称" />
        <el-table-column prop="zoneCode" label="编码" width="100" />
        <el-table-column prop="totalSpaces" label="车位数" width="100" />
        <el-table-column prop="description" label="描述" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button v-permission="['SUPER_ADMIN']" type="primary" link @click="openEdit(row)">编辑</el-button>
            <el-button type="primary" link @click="$router.push({ path: '/parking/space', query: { zoneId: row.id } })">车位</el-button>
            <el-button v-permission="['SUPER_ADMIN']" type="danger" link @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    <el-dialog v-model="visible" title="分区" width="500px" @close="form = {}">
      <el-form :model="form" label-width="90px">
        <el-form-item label="分区名称"><el-input v-model="form.zoneName" /></el-form-item>
        <el-form-item label="编码"><el-input v-model="form.zoneCode" :disabled="!!form.id" placeholder="如 A,B,F1" /></el-form-item>
        <el-form-item label="车位数"><el-input-number v-model="form.totalSpaces" :min="0" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" /></el-form-item>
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
import { zone } from '@/api'

const list = ref([])
const visible = ref(false)
const form = ref({})

async function load() {
  list.value = await zone.list()
}

function openEdit(row) {
  form.value = row ? { ...row } : { zoneName: '', zoneCode: '', totalSpaces: 0, description: '' }
  visible.value = true
}

async function submit() {
  await zone.save(form.value)
  ElMessage.success('保存成功')
  visible.value = false
  load()
}

async function remove(row) {
  await ElMessageBox.confirm('确定删除该分区？')
  await zone.delete(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>

<style scoped>
.mb { margin-bottom: 12px; }
</style>
