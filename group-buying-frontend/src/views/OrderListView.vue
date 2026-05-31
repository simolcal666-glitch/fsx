<template>
  <div>
    <Navbar />
    <div class="container page-container">
      <div class="card">
        <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:20px;">
          <h2 style="margin:0;">我的订单</h2>
          <el-button type="primary" link @click="$router.push('/review')">待评价订单</el-button>
        </div>
        <el-tabs v-model="statusFilter" @tab-change="handleTabChange">
          <el-tab-pane label="全部" name="" />
          <el-tab-pane label="待支付" :name="0" />
          <el-tab-pane label="已支付" :name="1" />
          <el-tab-pane label="已发货" :name="3" />
          <el-tab-pane label="待自提" :name="4" />
          <el-tab-pane label="已完成" :name="5" />
          <el-tab-pane label="已取消" :name="6" />
        </el-tabs>

        <!-- 订单列表 -->
        <div v-if="orders.length">
          <div v-for="order in orders" :key="order.id" class="order-card">
            <div class="order-header">
              <span class="order-no">订单号：{{ order.orderNo || order.id }}</span>
              <el-tag :type="statusType(order.status)" size="small">{{ statusText(order.status) }}</el-tag>
            </div>

            <div class="order-items">
              <div
                v-for="item in (order.items || [])"
                :key="item.id"
                class="order-item"
                @click="$router.push('/order/' + order.id)"
              >
                <div class="order-item-image">
                  <el-image :src="item.productImage || item.mainImage" fit="cover" style="width:100%;height:100%;">
                    <template #error>
                      <div class="img-placeholder"><el-icon :size="20"><Picture /></el-icon></div>
                    </template>
                  </el-image>
                </div>
                <div class="order-item-info">
                  <div class="order-item-name">{{ item.productName }}</div>
                  <div class="order-item-meta">
                    <span class="price">&yen;{{ item.price }}</span>
                    <span class="quantity">x{{ item.quantity }}</span>
                  </div>
                </div>
              </div>
            </div>

            <div class="order-footer">
              <div class="order-total">
                共 {{ (order.items || []).reduce((s, i) => s + i.quantity, 0) }} 件商品，
                合计：<strong class="price">&yen;{{ order.totalAmount }}</strong>
              </div>
              <div class="order-time">{{ formatTime(order.createTime) }}</div>
              <div class="order-actions" @click.stop>
                <template v-if="order.status === 0">
                  <el-button type="primary" size="small" @click="handlePay(order)">去支付</el-button>
                  <el-button size="small" @click="handleCancel(order)">取消订单</el-button>
                </template>
                <template v-if="order.status === 3">
                  <el-button type="primary" size="small" @click="handleConfirm(order)">确认收货</el-button>
                </template>
                <template v-if="order.status === 1">
                  <el-button size="small" @click="handleRefund(order)">申请退款</el-button>
                </template>
                <template v-if="order.status === 5">
                  <el-button type="success" size="small" @click="$router.push('/review?orderId=' + order.id)">评价</el-button>
                </template>
                <el-button size="small" @click="$router.push('/order/' + order.id)">查看详情</el-button>
              </div>
            </div>
          </div>
        </div>

        <el-empty v-else description="暂无订单" />

        <Pagination :total="total" v-model:page="page" @change="loadOrders" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Picture } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import Navbar from '@/components/Navbar.vue'
import Pagination from '@/components/Pagination.vue'
import { getOrders, cancelOrder, confirmReceive } from '@/api/order'
import { pay, refund } from '@/api/payment'

const router = useRouter()
const orders = ref([])
const total = ref(0)
const page = ref(1)
const statusFilter = ref('')

function formatTime(time) {
  if (!time) return ''
  const d = new Date(time)
  const pad = n => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}

function statusText(s) {
  const map = {
    0: '待支付',
    1: '已支付',
    2: '已接单',
    3: '已发货',
    4: '待自提',
    5: '已完成',
    6: '已取消',
    7: '退款中',
    8: '已退款'
  }
  return map[s] || s
}

function statusType(s) {
  const map = {
    0: 'warning',
    1: '',
    2: 'info',
    3: 'info',
    4: 'info',
    5: 'success',
    6: 'danger',
    7: 'warning',
    8: 'info'
  }
  return map[s] || ''
}

async function loadOrders() {
  try {
    const res = await getOrders({ page: page.value, size: 10, status: statusFilter.value })
    orders.value = res.records || res.list || res || []
    total.value = res.total || 0
  } catch {
    orders.value = []
  }
}

function handleTabChange() {
  page.value = 1
  loadOrders()
}

async function handlePay(order) {
  try {
    await pay({ orderId: order.id })
    ElMessage.success('支付成功')
    loadOrders()
  } catch (err) {
    console.error(err)
  }
}

async function handleCancel(order) {
  try {
    await ElMessageBox.confirm('确定要取消该订单吗？', '提示', { type: 'warning' })
    await cancelOrder(order.id)
    ElMessage.success('订单已取消')
    loadOrders()
  } catch {}
}

async function handleConfirm(order) {
  try {
    await ElMessageBox.confirm('确认已收到商品？', '提示', { type: 'warning' })
    await confirmReceive(order.id)
    ElMessage.success('已确认收货')
    loadOrders()
  } catch {}
}

async function handleRefund(order) {
  try {
    await ElMessageBox.confirm('确定要申请退款吗？', '提示', { type: 'warning' })
    await refund({ orderId: order.id })
    ElMessage.success('退款申请已提交')
    loadOrders()
  } catch {}
}

onMounted(loadOrders)
</script>

<style scoped>
.order-card {
  background: #fafafa;
  border-radius: 8px;
  margin-bottom: 16px;
  overflow: hidden;
  border: 1px solid #f0f0f0;
}
.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 16px;
  border-bottom: 1px solid #f0f0f0;
}
.order-no {
  color: #999;
  font-size: 13px;
}
.order-items {
  padding: 0 16px;
}
.order-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px solid #f5f5f5;
  cursor: pointer;
}
.order-item:last-child {
  border-bottom: none;
}
.order-item-image {
  width: 60px;
  height: 60px;
  flex-shrink: 0;
  border-radius: 6px;
  overflow: hidden;
  background: #f5f5f5;
}
.img-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  color: #ccc;
}
.order-item-info {
  flex: 1;
  min-width: 0;
}
.order-item-name {
  font-size: 14px;
  color: #333;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.order-item-meta {
  display: flex;
  gap: 12px;
  margin-top: 6px;
  font-size: 13px;
}
.quantity {
  color: #999;
}
.order-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  background: #fff;
  border-top: 1px solid #f0f0f0;
}
.order-total {
  font-size: 13px;
  color: #666;
}
.order-time {
  font-size: 12px;
  color: #999;
}
.order-actions {
  display: flex;
  gap: 8px;
}
</style>
