<template>
  <el-container class="app-layout">
    <el-aside width="220px" class="sidebar">
      <div class="logo">智慧停车</div>
      <el-menu
        :default-active="$route.path"
        router
        background-color="#0f172a"
        text-color="#94a3b8"
        active-text-color="#f1f5f9"
      >
        <template v-for="item in menuList" :key="item.path || item.title">
          <el-sub-menu v-if="item.children" :index="item.path">
            <template #title>
              <el-icon><component :is="item.icon" /></el-icon>
              <span>{{ item.title }}</span>
            </template>
            <el-menu-item v-for="child in item.children" :key="child.path" :index="child.path">
              {{ child.title }}
            </el-menu-item>
          </el-sub-menu>
          <el-menu-item v-else :index="item.path">
            <el-icon><component :is="item.icon" /></el-icon>
            <span>{{ item.title }}</span>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <span class="title">{{ $route.meta?.title || '智慧停车场管理系统' }}</span>
        <div class="user">
          <el-tag size="small" type="info">{{ roleLabel }}</el-tag>
          <span>{{ userInfo?.nickname || userInfo?.username }}</span>
          <el-button type="primary" link @click="logout">退出</el-button>
        </div>
      </el-header>
      <el-main class="main">
        <router-view v-slot="{ Component }">
          <keep-alive>
            <component :is="Component" />
          </keep-alive>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { filterRoutesByRole, resetRouter } from '@/router'

const userInfo = computed(() => {
  try { return JSON.parse(localStorage.getItem('user') || '{}') } catch { return {} }
})

const roleLabel = computed(() => {
  const map = { SUPER_ADMIN: '超级管理员', ADMIN: '停车场管理员', USER: '普通用户' }
  return map[userInfo.value?.roleCode] || '未知'
})

const menuList = computed(() => {
  const roleCode = userInfo.value?.roleCode || 'USER'
  const routes = filterRoutesByRole(roleCode)
  const groups = {}
  const result = []
  const parentIcons = { '停车场': 'Place', '系统管理': 'User' }

  routes.forEach(r => {
    const parentName = r.meta?.parent
    if (parentName) {
      if (!groups[parentName]) {
        groups[parentName] = { title: parentName, icon: parentIcons[parentName] || 'Folder', path: '/' + parentName, children: [] }
        result.push(groups[parentName])
      }
      groups[parentName].children.push({ path: r.path, title: r.meta.title })
    } else {
      result.push({ path: r.path, title: r.meta.title, icon: r.meta.icon || 'Menu' })
    }
  })
  return result
})

const router = useRouter()
function logout() {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
  resetRouter()
  router.push('/login')
}
</script>

<style scoped lang="scss">
.app-layout { min-height: 100vh; }
.sidebar {
  background: #0f172a;
  .logo {
    height: 56px; line-height: 56px; text-align: center;
    color: #f1f5f9; font-weight: 700; font-size: 16px;
    border-bottom: 1px solid #1e293b;
  }
  .el-menu { border-right: none; }
  .el-menu-item:hover, .el-sub-menu__title:hover { background: #1e293b !important; color: #f1f5f9; }
  .el-menu-item.is-active { background: #1e3a5f !important; color: #f1f5f9; }
}
.header {
  background: var(--header-bg);
  border-bottom: 1px solid var(--card-border);
  display: flex; align-items: center; justify-content: space-between;
  padding: 0 24px;
  .title { font-weight: 600; color: #0f172a; }
  .user { display: flex; align-items: center; gap: 12px; color: #64748b; }
}
.main { padding: 20px; background: #f8fafc; }
</style>
