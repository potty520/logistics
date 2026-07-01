import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  { path: '/login', name: 'Login', component: () => import('@/views/Login.vue'), meta: { public: true } },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('@/views/Dashboard.vue'), meta: { title: '工作台' } },
      { path: 'orders', name: 'Orders', component: () => import('@/views/Order.vue'), meta: { title: '订单管理' } },
      { path: 'warehouses', name: 'Warehouses', component: () => import('@/views/Warehouse.vue'), meta: { title: '仓库管理' } },
      { path: 'vehicles', name: 'Vehicles', component: () => import('@/views/Vehicle.vue'), meta: { title: '车辆管理' } },
      { path: 'drivers', name: 'Drivers', component: () => import('@/views/Driver.vue'), meta: { title: '司机管理' } }
    ]
  }
]

const router = createRouter({ history: createWebHistory(), routes })

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  if (to.meta.public) return next()
  if (!userStore.token) return next('/login')
  next()
})

export default router
