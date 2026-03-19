<template>
  <div>
    <h2 class="page-header">用户管理</h2>
    <div class="card-panel">
      <el-form :inline="true" class="toolbar">
        <el-form-item>
          <el-input v-model="query.keyword" placeholder="用户名/手机/昵称" clearable style="width:200px" />
        </el-form-item>
        <el-form-item>
          <el-select v-model="query.status" placeholder="状态" clearable style="width:100px">
            <el-option label="正常" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="load">查询</el-button>
          <el-button @click="openEdit()">新增</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="nickname" label="昵称" />
        <el-table-column prop="phone" label="手机号" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">{{ row.status === 1 ? '正常' : '禁用' }}</template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="openEdit(row)">编辑</el-button>
            <el-button type="primary" link @click="openRoles(row)">角色</el-button>
            <el-button type="danger" link @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, sizes, prev, pager, next"
        class="pagination"
        @current-change="load"
        @size-change="load"
      />
    </div>
    <el-dialog v-model="editVisible" title="用户" width="500px" @close="form = {}">
      <el-form :model="form" label-width="80px">
        <el-form-item label="用户名"><el-input v-model="form.username" :disabled="!!form.id" /></el-form-item>
        <el-form-item label="密码"><el-input v-model="form.password" type="password" :placeholder="form.id ? '不填则不修改' : ''" /></el-form-item>
        <el-form-item label="昵称"><el-input v-model="form.nickname" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">正常</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="submitUser">确定</el-button>
      </template>
    </el-dialog>
    <el-dialog v-model="roleVisible" title="分配角色" width="400px">
      <el-checkbox-group v-model="selectedRoleIds">
        <el-checkbox v-for="r in roles" :key="r.id" :label="r.id">{{ r.roleName }}</el-checkbox>
      </el-checkbox-group>
      <template #footer>
        <el-button @click="roleVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRoles">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { user, role } from '@/api'

const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const query = reactive({ keyword: '', status: null })
const editVisible = ref(false)
const form = ref({})
const roleVisible = ref(false)
const roles = ref([])
const selectedRoleIds = ref([])
const currentUserId = ref(null)

async function load() {
  const res = await user.page({
    pageNum: pageNum.value,
    pageSize: pageSize.value,
    ...query
  })
  list.value = res?.list || []
  total.value = res?.total || 0
}

function openEdit(row) {
  form.value = row ? { ...row } : { username: '', password: '', nickname: '', phone: '', status: 1 }
  editVisible.value = true
}

async function submitUser() {
  await user.save(form.value)
  ElMessage.success('保存成功')
  editVisible.value = false
  load()
}

async function openRoles(row) {
  currentUserId.value = row.id
  roles.value = await role.list()
  selectedRoleIds.value = await user.getRoleIds(row.id) || []
  roleVisible.value = true
}

async function submitRoles() {
  await user.updateRoles(currentUserId.value, selectedRoleIds.value)
  ElMessage.success('保存成功')
  roleVisible.value = false
}

async function remove(row) {
  await ElMessageBox.confirm('确定删除该用户？')
  await user.delete(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>

<style scoped>
.pagination { margin-top: 16px; }
.toolbar { margin-bottom: 12px; }
</style>
