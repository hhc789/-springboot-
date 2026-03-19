<template>
  <div class="login-page">
    <div class="login-card">
      <h1 class="title">智慧停车场管理系统</h1>
      <p class="subtitle">Parking Management System</p>
      <el-form ref="formRef" :model="form" :rules="rules" class="form" @submit.prevent="onSubmit">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名" size="large">
            <template #prefix><el-icon><User /></el-icon></template>
          </el-input>
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码" size="large" show-password @keyup.enter="onSubmit">
            <template #prefix><el-icon><Lock /></el-icon></template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" :loading="loading" class="btn" @click="onSubmit">登 录</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { auth } from '@/api'
import { setupDynamicRoutes } from '@/router'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)
const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function onSubmit() {
  await formRef.value?.validate().catch(() => {})
  loading.value = true
  try {
    const res = await auth.login(form)
    localStorage.setItem('token', res.token)
    localStorage.setItem('user', JSON.stringify({
      userId: res.userId,
      username: res.username,
      nickname: res.nickname,
      roleCode: res.roleCode,
      roleNames: res.roleNames
    }))
    setupDynamicRoutes(res.roleCode || 'USER')
    ElMessage.success('登录成功')
    router.push('/')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped lang="scss">
.login-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #0f172a 0%, #1e3a5f 50%, #1e40af 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}
.login-card {
  width: 400px;
  padding: 48px 40px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 25px 50px -12px rgba(0,0,0,0.25);
  .title { font-size: 22px; color: #0f172a; margin-bottom: 4px; text-align: center; }
  .subtitle { font-size: 13px; color: #64748b; margin-bottom: 32px; text-align: center; }
  .form { margin-top: 24px; }
  .btn { width: 100%; }
}
</style>
