import { createRouter, createWebHistory } from 'vue-router'

const publicRoutes = [
  { path: '/login', name: 'Login', component: () => import('@/views/Login.vue'), meta: { public: true } }
]

export const asyncRoutes = [
  { path: '/dashboard', name: 'Dashboard', component: () => import('@/views/Dashboard.vue'), meta: { title: '运营驾驶舱', icon: 'DataLine' } },
  { path: '/parking/zone', name: 'Zone', component: () => import('@/views/parking/Zone.vue'), meta: { title: '分区管理', icon: 'Place', parent: '停车场', roles: ['SUPER_ADMIN', 'ADMIN'] } },
  { path: '/parking/space', name: 'Space', component: () => import('@/views/parking/Space.vue'), meta: { title: '车位管理', parent: '停车场', roles: ['SUPER_ADMIN', 'ADMIN'] } },
  { path: '/parking/entry', name: 'Entry', component: () => import('@/views/parking/Entry.vue'), meta: { title: '车辆进出', parent: '停车场', roles: ['SUPER_ADMIN', 'ADMIN'] } },
  { path: '/parking/order', name: 'Order', component: () => import('@/views/parking/Order.vue'), meta: { title: '停车订单', parent: '停车场', roles: ['SUPER_ADMIN', 'ADMIN'] } },
  { path: '/parking/record', name: 'Record', component: () => import('@/views/parking/Record.vue'), meta: { title: '进出记录', parent: '停车场', roles: ['SUPER_ADMIN', 'ADMIN'] } },
  { path: '/parking/reservation', name: 'Reservation', component: () => import('@/views/parking/Reservation.vue'), meta: { title: '预约管理', parent: '停车场' } },
  { path: '/parking/billing', name: 'Billing', component: () => import('@/views/parking/Billing.vue'), meta: { title: '计费规则', icon: 'Money', roles: ['SUPER_ADMIN'] } },
  { path: '/sys/user', name: 'User', component: () => import('@/views/sys/User.vue'), meta: { title: '用户管理', icon: 'User', parent: '系统管理', roles: ['SUPER_ADMIN'] } },
  { path: '/sys/role', name: 'Role', component: () => import('@/views/sys/Role.vue'), meta: { title: '角色管理', parent: '系统管理', roles: ['SUPER_ADMIN'] } },
  { path: '/monthly', name: 'MonthlyCard', component: () => import('@/views/MonthlyCard.vue'), meta: { title: '月卡管理', icon: 'Ticket' } },
  { path: '/coupon', name: 'Coupon', component: () => import('@/views/Coupon.vue'), meta: { title: '优惠券', icon: 'Discount' } },
  { path: '/blacklist', name: 'Blacklist', component: () => import('@/views/Blacklist.vue'), meta: { title: '黑名单', icon: 'Warning', roles: ['SUPER_ADMIN', 'ADMIN'] } },
  { path: '/report', name: 'Report', component: () => import('@/views/Report.vue'), meta: { title: '财务报表', icon: 'Document', roles: ['SUPER_ADMIN'] } }
]

export function filterRoutesByRole(roleCode) {
  return asyncRoutes.filter(r => {
    if (!r.meta?.roles || r.meta.roles.length === 0) return true
    return r.meta.roles.includes(roleCode)
  })
}

const router = createRouter({
  history: createWebHistory(),
  routes: [
    ...publicRoutes,
    {
      path: '/',
      name: 'Layout',
      component: () => import('@/layout/AppLayout.vue'),
      redirect: '/dashboard',
      children: []
    }
  ]
})

let dynamicRoutesAdded = false

export function setupDynamicRoutes(roleCode) {
  asyncRoutes.forEach(route => {
    if (route.name && router.hasRoute(route.name)) {
      router.removeRoute(route.name)
    }
  })
  const allowed = filterRoutesByRole(roleCode)
  allowed.forEach(route => {
    router.addRoute('Layout', { ...route })
  })
  dynamicRoutesAdded = true
}

router.beforeEach((to, from, next) => {
  if (to.meta?.public) return next()
  const token = localStorage.getItem('token')
  if (!token) return next('/login')
  if (!dynamicRoutesAdded) {
    try {
      const user = JSON.parse(localStorage.getItem('user') || '{}')
      setupDynamicRoutes(user.roleCode || 'USER')
      return next({ ...to, replace: true })
    } catch {
      return next('/login')
    }
  }
  next()
})

export function resetRouter() {
  dynamicRoutesAdded = false
  const allowed = asyncRoutes
  allowed.forEach(route => {
    if (route.name && router.hasRoute(route.name)) {
      router.removeRoute(route.name)
    }
  })
}

export default router
