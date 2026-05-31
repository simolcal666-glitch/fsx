<template>
  <div>
    <Navbar />
    <div class="container page-container">
      <div class="card">
        <div class="page-header">
          <h2>消息通知</h2>
          <div class="header-actions">
            <el-radio-group v-model="filter" @change="handleFilterChange">
              <el-radio-button label="">全部</el-radio-button>
              <el-radio-button label="unread">未读</el-radio-button>
            </el-radio-group>
            <el-button type="primary" link @click="handleMarkAllRead" :disabled="!notifications.length">
              全部已读
            </el-button>
          </div>
        </div>

        <div v-if="notifications.length" class="notification-list">
          <div
            v-for="n in notifications"
            :key="n.id"
            class="notification-card"
            :class="{ unread: n.isRead === 0 }"
            @click="handleClick(n)"
          >
            <div class="n-icon">
              <el-icon :size="24" :color="typeColor(n.type)">
                <component :is="typeIcon(n.type)" />
              </el-icon>
            </div>
            <div class="n-body">
              <div class="n-title">{{ n.title }}</div>
              <div class="n-content">{{ n.content }}</div>
              <div class="n-meta">
                <span class="n-type">{{ typeText(n.type) }}</span>
                <span class="n-time">{{ formatTime(n.createTime) }}</span>
              </div>
            </div>
            <div v-if="n.isRead === 0" class="n-dot"></div>
          </div>
        </div>
        <el-empty v-else description="暂无通知" />

        <Pagination :total="total" v-model:page="page" @change="loadNotifications" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Bell, ShoppingCart, Flag, Message } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import Navbar from '@/components/Navbar.vue'
import Pagination from '@/components/Pagination.vue'
import { getNotifications, markRead, markAllRead } from '@/api/notification'
import { useNotificationStore } from '@/stores/notification'

const router = useRouter()
const notificationStore = useNotificationStore()

const notifications = ref([])
const total = ref(0)
const page = ref(1)
const filter = ref('')

function formatTime(time) {
  if (!time) return ''
  const d = new Date(time)
  const pad = n => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}

function typeText(t) {
  const map = { 1: '系统通知', 2: '订单通知', 3: '活动通知' }
  return map[t] || '通知'
}

function typeIcon(t) {
  const map = { 1: Bell, 2: ShoppingCart, 3: Flag }
  return map[t] || Message
}

function typeColor(t) {
  const map = { 1: '#909399', 2: '#409eff', 3: '#67c23a' }
  return map[t] || '#909399'
}

async function loadNotifications() {
  try {
    const params = {}
    if (filter.value === 'unread') params.unreadOnly = true
    const res = await getNotifications(params)
    const list = res.records || res.list || res || []
    // 前端分页（后端返回全量列表）
    total.value = list.length
    const start = (page.value - 1) * 15
    notifications.value = list.slice(start, start + 15)
  } catch {
    notifications.value = []
  }
}

function handleFilterChange() {
  page.value = 1
  loadNotifications()
}

async function handleClick(n) {
  if (n.isRead === 0) {
    await markRead(n.id)
    n.isRead = 1
    notificationStore.fetchUnreadCount()
  }
  if (n.relatedId && n.type === 2) {
    router.push('/order/' + n.relatedId)
  }
}

async function handleMarkAllRead() {
  try {
    await markAllRead()
    notifications.value.forEach(n => { n.isRead = 1 })
    notificationStore.fetchUnreadCount()
    ElMessage.success('已全部标记为已读')
  } catch {}
}

onMounted(loadNotifications)
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
.page-header h2 {
  margin: 0;
}
.header-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}
.notification-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.notification-card {
  display: flex;
  align-items: flex-start;
  gap: 14px;
  padding: 16px;
  background: #fafafa;
  border-radius: 8px;
  border: 1px solid #f0f0f0;
  cursor: pointer;
  transition: box-shadow 0.2s, background 0.2s;
  position: relative;
}
.notification-card:hover {
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
  background: #fff;
}
.notification-card.unread {
  background: #ecf5ff;
  border-color: #d9ecff;
}
.n-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #f0f2f5;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.notification-card.unread .n-icon {
  background: #d9ecff;
}
.n-body {
  flex: 1;
  min-width: 0;
}
.n-title {
  font-size: 15px;
  font-weight: 500;
  color: #333;
  margin-bottom: 6px;
}
.n-content {
  font-size: 13px;
  color: #666;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.n-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 8px;
}
.n-type {
  font-size: 12px;
  color: #909399;
  background: #f0f2f5;
  padding: 2px 8px;
  border-radius: 4px;
}
.notification-card.unread .n-type {
  background: #d9ecff;
  color: #409eff;
}
.n-time {
  font-size: 12px;
  color: #999;
}
.n-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #f56c6c;
  flex-shrink: 0;
  margin-top: 4px;
}
</style>
