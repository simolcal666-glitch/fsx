<template>
  <div class="navbar">
    <div class="navbar-inner container">
      <router-link to="/" class="logo">社区团购</router-link>
      <router-link to="/" class="nav-home">
        <el-icon :size="18"><HomeFilled /></el-icon>
        <span>首页</span>
      </router-link>
      <div class="search-box">
        <el-input v-model="keyword" placeholder="搜索商品" clearable @keyup.enter="handleSearch">
          <template #append>
            <el-button :icon="Search" @click="handleSearch" />
          </template>
        </el-input>
      </div>
      <div class="nav-right">
        <router-link to="/cart" class="nav-item cart-link">
          <el-badge :value="cartStore.cartCount" :hidden="cartStore.cartCount === 0">
            <el-icon :size="22"><ShoppingCart /></el-icon>
          </el-badge>
          <span>购物车</span>
        </router-link>
        <el-popover placement="bottom" :width="350" trigger="click" v-if="userStore.isLoggedIn" @show="handleShowNotification">
          <template #reference>
            <div class="nav-item">
              <el-badge :value="notificationStore.unreadCount" :hidden="notificationStore.unreadCount === 0">
                <el-icon :size="22"><Bell /></el-icon>
              </el-badge>
            </div>
          </template>
          <div class="notification-panel">
            <div class="flex-between mb-10">
              <span>消息通知</span>
              <el-button link type="primary" size="small" @click="handleMarkAllRead">全部已读</el-button>
            </div>
            <div v-if="notifications.length" class="notification-list">
              <div v-for="n in notifications" :key="n.id"
                   class="notification-item" :class="{ unread: n.isRead === 0 }"
                   @click="handleReadNotification(n)">
                <div class="n-title">{{ n.title }}</div>
                <div class="n-content">{{ n.content }}</div>
                <div class="n-time">{{ n.createTime }}</div>
              </div>
            </div>
            <el-empty v-else description="暂无通知" :image-size="60" />
            <div class="notification-footer" @click="router.push('/notification')">查看全部通知</div>
          </div>
        </el-popover>
        <el-dropdown v-if="userStore.isLoggedIn" @command="handleCommand">
          <div class="nav-item user-item">
            <el-icon :size="22"><User /></el-icon>
            <span>{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</span>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">个人中心</el-dropdown-item>
              <el-dropdown-item command="orders">我的订单</el-dropdown-item>
              <el-dropdown-item command="coupons">我的优惠券</el-dropdown-item>
              <el-dropdown-item command="address">收货地址</el-dropdown-item>
              <el-dropdown-item v-if="userStore.hasRole('LEADER')" command="leader">团长中心</el-dropdown-item>
              <el-dropdown-item v-if="userStore.hasRole('SUPPLIER')" command="supplier">供应商中心</el-dropdown-item>
              <el-dropdown-item v-if="userStore.hasRole('ADMIN')" command="admin">后台管理</el-dropdown-item>
              <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        <template v-else>
          <router-link to="/login" class="nav-item">登录</router-link>
          <router-link to="/register" class="nav-item">注册</router-link>
        </template>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search, ShoppingCart, Bell, User, HomeFilled } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'
import { useNotificationStore } from '@/stores/notification'
import { getNotifications, markRead, markAllRead } from '@/api/notification'

const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()
const notificationStore = useNotificationStore()
const keyword = ref('')
const notifications = ref([])

const handleShowNotification = async () => {
  try {
    const res = await getNotifications({ page: 1, size: 20 })
    notifications.value = res.records || res.list || res || []
  } catch {}
}

const handleReadNotification = async (n) => {
  if (n.isRead === 0) {
    await markRead(n.id)
    n.isRead = 1
    notificationStore.fetchUnreadCount()
  }
}

const handleMarkAllRead = async () => {
  await markAllRead()
  notifications.value.forEach(n => { n.isRead = 1 })
  notificationStore.fetchUnreadCount()
}

const handleSearch = () => {
  if (keyword.value.trim()) {
    router.push({ path: '/', query: { keyword: keyword.value } })
  }
}

const handleCommand = (cmd) => {
  const map = {
    profile: '/profile',
    orders: '/order',
    coupons: '/coupon/my',
    address: '/address',
    leader: '/leader',
    supplier: '/supplier',
    admin: '/admin'
  }
  if (cmd === 'logout') {
    userStore.logout()
    router.push('/login')
  } else if (map[cmd]) {
    router.push(map[cmd])
  }
}

onMounted(() => {
  if (userStore.isLoggedIn) {
    cartStore.fetchCart().catch(() => {})
    notificationStore.fetchUnreadCount().catch(() => {})
  }
})
</script>

<style scoped>
.navbar {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  position: sticky;
  top: 0;
  z-index: 1000;
}
.navbar-inner {
  display: flex;
  align-items: center;
  height: 60px;
  gap: 20px;
}
.logo {
  font-size: 22px;
  font-weight: bold;
  color: #409eff;
  white-space: nowrap;
}
.nav-home {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #666;
  font-size: 14px;
  text-decoration: none;
  white-space: nowrap;
  padding: 6px 12px;
  border-radius: 6px;
  transition: background 0.2s, color 0.2s;
}
.nav-home:hover {
  background: #ecf5ff;
  color: #409eff;
}
.search-box {
  flex: 1;
  max-width: 500px;
}
.nav-right {
  display: flex;
  align-items: center;
  gap: 16px;
}
.nav-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  cursor: pointer;
  color: #666;
  font-size: 12px;
  white-space: nowrap;
}
.nav-item:hover { color: #409eff; }
.user-item {
  flex-direction: row;
  gap: 4px;
  font-size: 14px;
}
.notification-list {
  max-height: 360px;
  overflow-y: auto;
}
.notification-item {
  padding: 10px 12px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background 0.2s;
}
.notification-item:hover { background: #f5f7fa; }
.notification-item.unread {
  background: #ecf5ff;
  border-left: 3px solid #409eff;
}
.n-title {
  font-size: 14px;
  font-weight: 500;
  color: #333;
  margin-bottom: 4px;
}
.n-content {
  font-size: 12px;
  color: #666;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.n-time {
  font-size: 11px;
  color: #999;
  margin-top: 4px;
}
.notification-footer {
  text-align: center;
  padding: 10px;
  font-size: 13px;
  color: #409eff;
  cursor: pointer;
  border-top: 1px solid #f0f0f0;
}
.notification-footer:hover {
  background: #ecf5ff;
}
</style>
