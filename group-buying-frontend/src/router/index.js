import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  { path: '/', name: 'Home', component: () => import('@/views/HomeView.vue') },
  { path: '/login', name: 'Login', component: () => import('@/views/LoginView.vue'), meta: { guest: true } },
  { path: '/register', name: 'Register', component: () => import('@/views/RegisterView.vue'), meta: { guest: true } },
  { path: '/product/:id', name: 'ProductDetail', component: () => import('@/views/ProductDetailView.vue') },
  { path: '/activity/:id', name: 'ActivityDetail', component: () => import('@/views/ActivityDetailView.vue') },
  { path: '/group/:id', name: 'GroupOrder', component: () => import('@/views/GroupOrderView.vue'), meta: { auth: true } },
  { path: '/cart', name: 'Cart', component: () => import('@/views/CartView.vue'), meta: { auth: true } },
  { path: '/order/confirm', name: 'OrderConfirm', component: () => import('@/views/OrderConfirmView.vue'), meta: { auth: true } },
  { path: '/order', name: 'OrderList', component: () => import('@/views/OrderListView.vue'), meta: { auth: true } },
  { path: '/order/:id', name: 'OrderDetail', component: () => import('@/views/OrderDetailView.vue'), meta: { auth: true } },
  { path: '/review', name: 'Review', component: () => import('@/views/ReviewView.vue'), meta: { auth: true } },
  { path: '/address', name: 'Address', component: () => import('@/views/AddressView.vue'), meta: { auth: true } },
  { path: '/notification', name: 'Notification', component: () => import('@/views/NotificationView.vue'), meta: { auth: true } },
  { path: '/profile', name: 'Profile', component: () => import('@/views/ProfileView.vue'), meta: { auth: true } },
  { path: '/coupon', name: 'Coupon', component: () => import('@/views/CouponView.vue'), meta: { auth: true } },
  { path: '/coupon/my', name: 'MyCoupon', component: () => import('@/views/MyCouponView.vue'), meta: { auth: true } },
  { path: '/leader', name: 'Leader', component: () => import('@/views/leader/LeaderView.vue'), meta: { auth: true, roles: ['LEADER'] } },
  { path: '/leader/orders', name: 'LeaderOrders', component: () => import('@/views/leader/LeaderOrdersView.vue'), meta: { auth: true, roles: ['LEADER'] } },
  { path: '/leader/commission', name: 'LeaderCommission', component: () => import('@/views/leader/LeaderCommissionView.vue'), meta: { auth: true, roles: ['LEADER'] } },
  { path: '/supplier', name: 'Supplier', component: () => import('@/views/supplier/SupplierView.vue'), meta: { auth: true, roles: ['SUPPLIER'] } },
  { path: '/admin', name: 'Admin', component: () => import('@/views/admin/AdminView.vue'), meta: { auth: true, roles: ['ADMIN'] } },
  { path: '/admin/products', name: 'AdminProducts', component: () => import('@/views/admin/AdminProductsView.vue'), meta: { auth: true, roles: ['ADMIN'] } },
  { path: '/admin/categories', name: 'AdminCategories', component: () => import('@/views/admin/AdminCategoriesView.vue'), meta: { auth: true, roles: ['ADMIN'] } },
  { path: '/admin/orders', name: 'AdminOrders', component: () => import('@/views/admin/AdminOrdersView.vue'), meta: { auth: true, roles: ['ADMIN'] } },
  { path: '/admin/users', name: 'AdminUsers', component: () => import('@/views/admin/AdminUsersView.vue'), meta: { auth: true, roles: ['ADMIN'] } },
  { path: '/admin/leaders', name: 'AdminLeaders', component: () => import('@/views/admin/AdminLeadersView.vue'), meta: { auth: true, roles: ['ADMIN'] } },
  { path: '/admin/activities', name: 'AdminActivities', component: () => import('@/views/admin/AdminActivitiesView.vue'), meta: { auth: true, roles: ['ADMIN'] } },
  { path: '/admin/coupons', name: 'AdminCoupons', component: () => import('@/views/admin/AdminCouponsView.vue'), meta: { auth: true, roles: ['ADMIN'] } },
  { path: '/admin/statistics', name: 'AdminStatistics', component: () => import('@/views/admin/AdminStatisticsView.vue'), meta: { auth: true, roles: ['ADMIN'] } },
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  if (to.meta.auth && !userStore.isLoggedIn) {
    return next({ path: '/login', query: { redirect: to.fullPath } })
  }
  if (to.meta.guest && userStore.isLoggedIn) {
    return next('/')
  }
  if (to.meta.roles && !to.meta.roles.some(r => userStore.hasRole(r))) {
    return next('/')
  }
  next()
})

export default router
