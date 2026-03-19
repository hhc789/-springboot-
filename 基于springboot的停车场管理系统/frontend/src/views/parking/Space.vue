<template>
  <div>
    <h2 class="page-header">车位管理</h2>
    <div class="card-panel">
      <el-form :inline="true" class="toolbar">
        <el-form-item label="分区">
          <el-select v-model="zoneId" placeholder="选择分区" style="width:180px" @change="load">
            <el-option v-for="z in zones" :key="z.id" :label="z.zoneName" :value="z.id" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="zoneId">
          <el-button type="primary" @click="batchVisible = true">批量生成车位</el-button>
        </el-form-item>
      </el-form>
      <el-table v-if="zoneId" :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="spaceCode" label="车位编号" />
        <el-table-column prop="spaceNumber" label="序号" width="80" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'success' : row.status === 1 ? 'danger' : 'info'">
              {{ ['空闲', '占用', '维护', '预约'][row.status] || '未知' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button type="primary" link @click="openEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <p v-else class="tip">请先选择分区</p>
    </div>
    <el-dialog v-model="editVisible" title="车位" width="400px" @close="form = {}">
      <el-form :model="form" label-width="90px">
        <el-form-item label="车位编号"><el-input v-model="form.spaceCode" /></el-form-item>
        <el-form-item label="序号"><el-input-number v-model="form.spaceNumber" :min="1" /></el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status">
            <el-option label="空闲" :value="0" />
            <el-option label="占用" :value="1" />
            <el-option label="维护" :value="2" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="submitSpace">确定</el-button>
      </template>
    </el-dialog>
    <el-dialog v-model="batchVisible" title="批量生成" width="400px">
      <el-form-item label="数量">
        <el-input-number v-model="batchCount" :min="1" :max="200" />
      </el-form-item>
      <template #footer>
        <el-button @click="batchVisible = false">取消</el-button>
        <el-button type="primary" @click="batchCreate">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { zone, space } from '@/api'

const route = useRoute()
const zones = ref([])
const zoneId = ref(null)
const list = ref([])
const editVisible = ref(false)
const form = ref({})
const batchVisible = ref(false)
const batchCount = ref(10)

async function loadZones() {
  zones.value = await zone.list()
  if (route.query.zoneId) zoneId.value = Number(route.query.zoneId)
  else if (zones.value.length) zoneId.value = zones.value[0].id
}

async function load() {
  if (!zoneId.value) return
  list.value = await space.list(zoneId.value)
}

function openEdit(row) {
  form.value = row ? { ...row } : { zoneId: zoneId.value, spaceCode: '', spaceNumber: list.value.length + 1, status: 0 }
  editVisible.value = true
}

async function submitSpace() {
  await space.save(form.value)
  ElMessage.success('保存成功')
  editVisible.value = false
  load()
}

async function batchCreate() {
  await space.batch(zoneId.value, batchCount.value)
  ElMessage.success('生成成功')
  batchVisible.value = false
  load()
}

async function remove(row) {
  await ElMessageBox.confirm('确定删除该车位？')
  await space.delete(row.id)
  ElMessage.success('已删除')
  load()
}

watch(zoneId, load)
onMounted(loadZones)
</script>

<style scoped>
.toolbar { margin-bottom: 12px; }
.tip { color: #64748b; padding: 20px; }
</style>
