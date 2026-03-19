<template>
  <div>
    <h2 class="page-header">黑名单</h2>
    <div class="card-panel">
      <el-form :inline="true" class="toolbar">
        <el-form-item>
          <el-input v-model="query.plateNumber" placeholder="车牌号" clearable style="width:180px" />
        </el-form-item>
        <el-form-item>
          <el-select v-model="query.status" placeholder="状态" clearable style="width:100px">
            <el-option label="生效" :value="1" />
            <el-option label="已解除" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="load">查询</el-button>
          <el-button @click="openEdit()">新增</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="plateNumber" label="车牌" width="120" />
        <el-table-column prop="reason" label="原因" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">{{ row.status === 1 ? '生效中' : '已解除' }}</template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button type="primary" link @click="openEdit(row)">编辑</el-button>
            <el-button v-if="row.status === 1" type="danger" link @click="remove(row)">解除</el-button>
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
    <el-dialog v-model="visible" title="黑名单" width="500px" @close="form = {}">
      <el-form :model="form" label-width="80px">
        <el-form-item label="车牌号"><el-input v-model="form.plateNumber" /></el-form-item>
        <el-form-item label="原因"><el-input v-model="form.reason" type="textarea" /></el-form-item>
        <el-form-item label="状态"><el-radio-group v-model="form.status"><el-radio :label="1">生效</el-radio><el-radio :label="0">解除</el-radio></el-radio-group></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" @click="submit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { blacklist } from '@/api'

const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const query = reactive({ plateNumber: '', status: null })
const visible = ref(false)
const form = ref({})

async function load() {
  const res = await blacklist.page({ pageNum: pageNum.value, pageSize: pageSize.value, ...query })
  list.value = res?.list || []
  total.value = res?.total || 0
}

function openEdit(row) {
  form.value = row ? { ...row } : { plateNumber: '', reason: '', status: 1 }
  visible.value = true
}

async function submit() {
  await blacklist.save(form.value)
  ElMessage.success('保存成功')
  visible.value = false
  load()
}

async function remove(row) {
  await ElMessageBox.confirm('确定解除该黑名单？')
  await blacklist.delete(row.id)
  ElMessage.success('已解除')
  load()
}

onMounted(load)
</script>

<style scoped>
.toolbar { margin-bottom: 12px; }
.pagination { margin-top: 16px; }
</style>
