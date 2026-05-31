<template>
  <div style="display:flex;min-height:100vh;">
    <Sidebar />
    <div style="flex:1;overflow:auto;">
      <Navbar />
      <div class="page-container">
        <h2>控制台</h2>

        <!-- 统计卡片行 -->
        <div class="grid" style="grid-template-columns:repeat(5,1fr);margin:20px 0;gap:16px;">
          <div class="stat-card">
            <el-icon :size="32" color="#409eff"><User /></el-icon>
            <div class="stat-value">{{ dashboard.totalUsers || 0 }}</div>
            <div class="stat-label">用户总数</div>
          </div>
          <div class="stat-card">
            <el-icon :size="32" color="#67c23a"><Goods /></el-icon>
            <div class="stat-value">{{ dashboard.totalProducts || 0 }}</div>
            <div class="stat-label">商品总数</div>
          </div>
          <div class="stat-card">
            <el-icon :size="32" color="#e6a23c"><List /></el-icon>
            <div class="stat-value">{{ dashboard.totalOrders || 0 }}</div>
            <div class="stat-label">订单总数</div>
          </div>
          <div class="stat-card">
            <el-icon :size="32" color="#f56c6c"><Money /></el-icon>
            <div class="stat-value price">&yen;{{ dashboard.totalAmount || 0 }}</div>
            <div class="stat-label">销售总额</div>
          </div>
          <div class="stat-card">
            <el-icon :size="32" color="#909399"><Avatar /></el-icon>
            <div class="stat-value">{{ dashboard.totalLeaders || 0 }}</div>
            <div class="stat-label">团长总数</div>
          </div>
        </div>

        <!-- 最近订单 & 库存预警 -->
        <el-row :gutter="20" style="margin-top:16px;">
          <el-col :span="14">
            <div class="card">
              <h3>最近订单（最新10条）</h3>
              <el-table :data="recentOrders" stripe style="width:100%;margin-top:12px;">
                <el-table-column label="订单号" prop="orderNo" min-width="150" />
                <el-table-column label="买家" prop="userName" width="100" />
                <el-table-column label="金额" width="100">
                  <template #default="{row}"><span class="price">&yen;{{ row.totalAmount }}</span></template>
                </el-table-column>
                <el-table-column label="状态" width="110">
                  <template #default="{row}">
                    <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="下单时间" prop="createTime" width="170" />
              </el-table>
            </div>
          </el-col>
          <el-col :span="10">
            <div class="card">
              <h3>库存预警商品</h3>
              <el-table :data="warningProducts" stripe style="width:100%;margin-top:12px;">
                <el-table-column label="商品" prop="name" />
                <el-table-column label="当前库存" prop="stock" width="90" />
                <el-table-column label="预警阈值" prop="threshold" width="90" />
              </el-table>
              <div v-if="warningProducts.length === 0" style="text-align:center;color:#999;padding:24px 0;">暂无预警商品</div>
            </div>
          </el-col>
        </el-row>

        <!-- 快捷入口 -->
        <div class="card" style="margin-top:20px;">
          <h3>快捷入口</h3>
          <div class="quick-entry-grid">
            <div class="quick-entry-card" v-for="entry in quickEntries" :key="entry.path" @click="$router.push(entry.path)">
              <el-icon :size="28" :color="entry.color"><component :is="entry.icon" /></el-icon>
              <span>{{ entry.label }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, shallowRef, markRaw } from 'vue'
import Navbar from '@/components/Navbar.vue'
import Sidebar from '@/components/Sidebar.vue'
import { User, Goods, List, Money, Avatar, Folder, Present, TrendCharts } from '@element-plus/icons-vue'
import { getDashboard } from '@/api/statistics'
import { getOrders } from '@/api/order'
import { getWarningProducts } from '@/api/inventory'

const dashboard = ref({})
const recentOrders = ref([])
const warningProducts = ref([])

function statusText(s) {
  return { PENDING_PAYMENT: '待付款', PAID: '已付款', SHIPPED: '已发货', COMPLETED: '已完成', CANCELLED: '已取消' }[s] || s
}
function statusType(s) {
  return { PENDING_PAYMENT: 'warning', PAID: 'info', SHIPPED: '', COMPLETED: 'success', CANCELLED: 'danger' }[s] || ''
}

const quickEntries = [
  { label: '商品管理', path: '/admin/products', icon: markRaw(Goods), color: '#67c23a' },
  { label: '分类管理', path: '/admin/categories', icon: markRaw(Folder), color: '#409eff' },
  { label: '订单管理', path: '/admin/orders', icon: markRaw(List), color: '#e6a23c' },
  { label: '用户管理', path: '/admin/users', icon: markRaw(User), color: '#909399' },
  { label: '团长管理', path: '/admin/leaders', icon: markRaw(Avatar), color: '#f56c6c' },
  { label: '营销活动', path: '/admin/activities', icon: markRaw(Present), color: '#b37feb' },
  { label: '数据统计', path: '/admin/statistics', icon: markRaw(TrendCharts), color: '#409eff' },
]

onMounted(async () => {
  try { dashboard.value = await getDashboard() || {} } catch {}
  try {
    const res = await getOrders({ page: 1, size: 10 })
    recentOrders.value = res.records || res.list || res || []
  } catch {}
  try { warningProducts.value = await getWarningProducts() || [] } catch {}
})
</script>

<style scoped>
.stat-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  text-align: center;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
}
.stat-value { font-size: 26px; font-weight: bold; }
.stat-label { font-size: 13px; color: #999; }
.quick-entry-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
  gap: 16px;
  margin-top: 12px;
}
.quick-entry-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 16px 12px;
  border-radius: 8px;
  background: #f5f7fa;
  cursor: pointer;
  transition: all 0.2s;
  font-size: 13px;
  color: #606266;
}
.quick-entry-card:hover {
  background: #ecf5ff;
  color: #409eff;
  transform: translateY(-2px);
}
</style>
