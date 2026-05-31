<template>
  <div style="display:flex;min-height:100vh;">
    <Sidebar />
    <div style="flex:1;">
      <Navbar />
      <div class="page-container">
        <h2 class="mb-20">团长中心</h2>

        <!-- 统计卡片 -->
        <div class="grid" style="grid-template-columns:repeat(4,1fr);margin-bottom:20px;">
          <div class="stat-card">
            <div class="stat-value">{{ stats.todayOrders }}</div>
            <div class="stat-label">今日订单数</div>
          </div>
          <div class="stat-card">
            <div class="stat-value price">&yen;{{ stats.todayAmount }}</div>
            <div class="stat-label">今日销售额</div>
          </div>
          <div class="stat-card">
            <div class="stat-value" style="color:#e6a23c;">{{ stats.pendingOrders }}</div>
            <div class="stat-label">待处理订单</div>
          </div>
          <div class="stat-card">
            <div class="stat-value price">&yen;{{ stats.totalCommission }}</div>
            <div class="stat-label">累计佣金</div>
          </div>
        </div>

        <!-- 最近待处理订单 -->
        <div class="card">
          <div class="flex-between mb-20">
            <h3>最近待处理订单</h3>
            <el-button text type="primary" @click="$router.push('/leader/orders')">查看全部</el-button>
          </div>
          <el-table :data="pendingOrders" style="width:100%;" v-loading="loading">
            <el-table-column label="订单号" prop="orderNo" min-width="160" />
            <el-table-column label="用户" prop="userName" width="120" />
            <el-table-column label="商品摘要" min-width="200">
              <template #default="{row}">
                <span class="text-ellipsis">{{ (row.items||[]).map(i => i.productName + ' x' + i.quantity).join(', ') }}</span>
              </template>
            </el-table-column>
            <el-table-column label="总金额" width="120">
              <template #default="{row}"><span class="price">&yen;{{ row.totalAmount }}</span></template>
            </el-table-column>
            <el-table-column label="下单时间" prop="createTime" width="180" />
            <el-table-column label="操作" width="120">
              <template #default="{row}">
                <el-button type="primary" size="small" @click="handleReceive(row.id)">接单</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!loading && pendingOrders.length === 0" description="暂无待处理订单" />
        </div>

        <!-- 快捷操作 -->
        <div class="card">
          <h3 class="mb-20">快捷操作</h3>
          <div class="quick-actions">
            <el-button type="primary" size="large" @click="$router.push('/leader/orders')">
              <el-icon class="mr-10"><List /></el-icon>订单管理
            </el-button>
            <el-button type="success" size="large" @click="$router.push('/leader/commission')">
              <el-icon class="mr-10"><Money /></el-icon>佣金管理
            </el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import Navbar from '@/components/Navbar.vue'
import Sidebar from '@/components/Sidebar.vue'
import { getLeaderOrders } from '@/api/leader'
import { leaderReceive } from '@/api/order'
import { getSummary } from '@/api/commission'
import { ElMessage } from 'element-plus'
import { List, Money } from '@element-plus/icons-vue'

const stats = ref({
  pendingOrders: 0,
  todayOrders: 0,
  todayAmount: 0,
  totalCommission: 0
})
const pendingOrders = ref([])
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    // 加载待处理订单
    const orderRes = await getLeaderOrders({ status: 1, page: 1, size: 5 })
    pendingOrders.value = orderRes.records || orderRes.list || orderRes || []
    stats.value.pendingOrders = pendingOrders.value.length

    // 加载佣金汇总
    try {
      const commissionRes = await getSummary() || {}
      stats.value.totalCommission = commissionRes.totalCommission || 0
    } catch {}

    // 加载今日统计（通过全部订单计算）
    try {
      const allRes = await getLeaderOrders({ page: 1, size: 100 })
      const allOrders = allRes.records || allRes.list || allRes || []
      const today = new Date().toISOString().slice(0, 10)
      const todayOrders = allOrders.filter(o => o.createTime && o.createTime.startsWith(today))
      stats.value.todayOrders = todayOrders.length
      stats.value.todayAmount = todayOrders.reduce((sum, o) => sum + (o.totalAmount || 0), 0)
    } catch {}
  } catch {}
  loading.value = false
}

async function handleReceive(id) {
  try {
    await leaderReceive(id)
    ElMessage.success('接单成功')
    load()
  } catch {}
}

onMounted(load)
</script>

<style scoped>
.stat-card {
  background: #fff;
  border-radius: 8px;
  padding: 24px 20px;
  text-align: center;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
  transition: transform 0.2s;
}
.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0,0,0,0.1);
}
.stat-value {
  font-size: 32px;
  font-weight: bold;
  margin-bottom: 8px;
}
.stat-label {
  color: #909399;
  font-size: 14px;
}
.quick-actions {
  display: flex;
  gap: 16px;
}
.text-ellipsis {
  display: inline-block;
  max-width: 200px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
