<template>
  <div>
    <h2 class="page-header">优惠券</h2>
    <div class="card-panel">
      <el-form :inline="true" class="toolbar">
        <el-form-item>
          <el-input v-model="query.keyword" placeholder="名称" clearable style="width:180px" />
        </el-form-item>
        <el-form-item>
          <el-select v-model="query.status" placeholder="状态" clearable style="width:100px">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="load">查询</el-button>
          <el-button v-permission="['SUPER_ADMIN']" @click="openEdit()">新增</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="couponName" label="名称" />
        <el-table-column prop="couponType" label="类型" width="90">
          <template #default="{ row }">{{ row.couponType === 1 ? '满减' : '折扣' }}</template>
        </el-table-column>
        <el-table-column prop="minAmount" label="最低消费" width="90" />
        <el-table-column prop="discountAmount" label="减免/折扣" width="90" />
        <el-table-column prop="totalCount" label="总量" width="80" />
        <el-table-column prop="receivedCount" label="已领" width="80" />
        <el-table-column prop="startTime" label="开始时间" width="170" />
        <el-table-column prop="endTime" label="结束时间" width="170" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">{{ row.status === 1 ? '启用' : '禁用' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button v-permission="['SUPER_ADMIN']" type="primary" link @click="openEdit(row)">编辑</el-button>
            <el-button v-permission="['SUPER_ADMIN']" type="danger" link @click="remove(row)">删除</el-button>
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
    <el-dialog v-model="visible" title="优惠券" width="520px" @close="form = {}">
      <el-form :model="form" label-width="100px">
        <el-form-item label="名称"><el-input v-model="form.couponName" /></el-form-item>
        <el-form-item label="类型">
          <el-radio-group v-model="form.couponType">
            <el-radio :label="1">满减</el-radio>
            <el-radio :label="2">折扣</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="最低消费(元)"><el-input-number v-model="form.minAmount" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="减免(元)"><el-input-number v-model="form.discountAmount" :min="0" :precision="2" /></el-form-item>
        <el-form-item label="发放总量"><el-input-number v-model="form.totalCount" :min="0" /></el-form-item>
        <el-form-item label="开始时间"><el-date-picker v-model="form.startTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width:100%" /></el-form-item>
        <el-form-item label="结束时间"><el-date-picker v-model="form.endTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width:100%" /></el-form-item>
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { coupon } from '@/api'

const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const query = reactive({ keyword: '', status: null })
const visible = ref(false)
const form = ref({})

async function load() {
  const res = await coupon.page({ pageNum: pageNum.value, pageSize: pageSize.value, ...query })
  list.value = res?.list || []
  total.value = res?.total || 0
}

function openEdit(row) {
  form.value = row ? { ...row } : { couponName: '', couponType: 1, minAmount: 0, discountAmount: 0, totalCount: 100, startTime: '', endTime: '', status: 1 }
  visible.value = true
}

async function submit() {
  await coupon.save(form.value)
  ElMessage.success('保存成功')
  visible.value = false
  load()
}

async function remove(row) {
  await ElMessageBox.confirm('确定删除？')
  await coupon.delete(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>

<style scoped>
.toolbar { margin-bottom: 12px; }
.pagination { margin-top: 16px; }
</style>
