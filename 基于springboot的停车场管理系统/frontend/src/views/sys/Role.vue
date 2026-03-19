<template>
  <div>
    <h2 class="page-header">角色管理</h2>
    <div class="card-panel">
      <el-button type="primary" class="mb" @click="openEdit()">新增角色</el-button>
      <el-table :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="roleName" label="角色名称" />
        <el-table-column prop="roleCode" label="编码" />
        <el-table-column prop="description" label="描述" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button type="primary" link @click="openEdit(row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    <el-dialog v-model="visible" title="角色" width="500px" @close="form = {}">
      <el-form :model="form" label-width="80px">
        <el-form-item label="名称"><el-input v-model="form.roleName" /></el-form-item>
        <el-form-item label="编码"><el-input v-model="form.roleCode" :disabled="!!form.id" /></el-form-item>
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
import { ElMessage } from 'element-plus'
import { role } from '@/api'

const list = ref([])
const visible = ref(false)
const form = ref({})

async function load() {
  list.value = await role.list()
}

function openEdit(row) {
  form.value = row ? { ...row } : { roleName: '', roleCode: '', description: '' }
  visible.value = true
}

async function submit() {
  await role.save(form.value)
  ElMessage.success('保存成功')
  visible.value = false
  load()
}

onMounted(load)
</script>

<style scoped>
.mb { margin-bottom: 12px; }
</style>
