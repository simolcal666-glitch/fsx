<template>
  <div style="display:flex;min-height:100vh;">
    <Sidebar />
    <div style="flex:1;overflow:auto;">
      <Navbar />
      <div class="page-container">
        <h2>订单管理</h2>

        <!-- 筛选栏 -->
        <div class="card" style="margin:16px 0;padding:16px;">
          <el-form :inline="true" :model="searchForm">
            <el-form-item label="订单号">
              <el-input v-model="searchForm.orderNo" placeholder="请输入订单号" clearable @keyup.enter="handleSearch" />
            </el-form-item>
            <el-form-item label="状态">
              <el-select v-model="searchForm.status" placeholder="全部状态" clearable @change="handleSearch">
                <el-option label="待付款" :value="0" />
                <el-option label="已付款" :value="1" />
                <el-option label="已接单" :value="2" />
                <el-option label="已发货" :value="3" />
                <el-option label="待自提" :value="4" />
                <el-option label="已完成" :value="5" />
                <el-option label="已取消" :value="6" />
                <el-option label="退款中" :value="7" />
                <el-option label="已退款" :value="8" />
                <el-option label="换货中" :value="9" />
                <el-option label="换货完成" :value="10" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSearch">搜索</el-button>
              <el-button @click="resetSearch">重置</el-button>
            </el-form-item>
          </el-form>
        </div>

        <!-- 订单表格 -->
        <div class="card">
          <el-table :data="orders" stripe style="width:100%;">
            <el-table-column label="订单号" prop="orderNo" min-width="160" />
            <el-table-column label="用户" prop="userName" width="100" />
            <el-table-column label="商品摘要" min-width="180">
              <template #default="{row}">
                <div v-for="item in (row.items || []).slice(0, 2)" :key="item.productId" class="order-item-summary">
                  {{ item.productName }} x{{ item.quantity }}
                </div>
                <span v-if="(row.items || []).length > 2" style="color:#999;font-size:12px;">等{{ row.items.length }}件商品</span>
              </template>
            </el-table-column>
            <el-table-column label="金额" width="100">
              <template #default="{row}"><span class="price">&yen;{{ row.totalAmount }}</span></template>
            </el-table-column>
            <el-table-column label="实付金额" width="100">
              <template #default="{row}"><span class="price">&yen;{{ row.payAmount || '-' }}</span></template>
            </el-table-column>
            <el-table-column label="状态" width="110">
              <template #default="{row}">
                <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="下单时间" prop="createdAt" width="170" />
            <el-table-column label="操作" width="220" fixed="right">
              <template #default="{row}">
                <el-button-group>
                  <el-button v-if="row.status===1" type="primary" size="small" @click="handleAccept(row)">接单</el-button>
                  <el-button v-if="row.status===2" type="success" size="small" @click="handleShip(row)">发货</el-button>
                  <el-button v-if="row.status===3||row.status===4" type="info" size="small" @click="handleComplete(row)">完成</el-button>
                  <el-button v-if="row.status===7" type="warning" size="small" @click="handleRefund(row)">确认退款</el-button>
                  <el-button size="small" @click="openDetail(row.id)">详情</el-button>
                </el-button-group>
              </template>
            </el-table-column>
          </el-table>
          <Pagination :total="total" v-model:page="page" @change="loadOrders" />
        </div>
      </div>
    </div>

    <!-- 订单详情弹窗 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="700px" destroy-on-close>
      <template v-if="orderDetail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单号">{{ orderDetail.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="statusType(orderDetail.status)">{{ statusText(orderDetail.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="买家">{{ orderDetail.userName }}</el-descriptions-item>
          <el-descriptions-item label="下单时间">{{ orderDetail.createdAt }}</el-descriptions-item>
          <el-descriptions-item label="商品总额">{{ orderDetail.totalAmount }}</el-descriptions-item>
          <el-descriptions-item label="实付金额"><span class="price">&yen;{{ orderDetail.payAmount }}</span></el-descriptions-item>
        </el-descriptions>

        <h4 style="margin:16px 0 8px;">商品列表</h4>
        <el-table :data="orderDetail.items || []" stripe size="small">
          <el-table-column label="商品" prop="productName" />
          <el-table-column label="单价" prop="price" width="90" />
          <el-table-column label="数量" prop="quantity" width="70" />
          <el-table-column label="小计" width="100">
            <template #default="{row}"><span class="price">&yen;{{ (row.price * row.quantity).toFixed(2) }}</span></template>
          </el-table-column>
        </el-table>

        <div v-if="orderDetail.address">
          <h4 style="margin:16px 0 8px;">收货地址</h4>
          <el-descriptions :column="1" border size="small">
            <el-descriptions-item label="收货人">{{ orderDetail.address.name }}</el-descriptions-item>
            <el-descriptions-item label="手机号">{{ orderDetail.address.phone }}</el-descriptions-item>
            <el-descriptions-item label="地址">{{ orderDetail.address.detail }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <div v-if="orderDetail.payInfo">
          <h4 style="margin:16px 0 8px;">支付信息</h4>
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="支付方式">{{ orderDetail.payInfo.method }}</el-descriptions-item>
            <el-descriptions-item label="支付时间">{{ orderDetail.payInfo.payTime }}</el-descriptions-item>
          </el-descriptions>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import Navbar from '@/components/Navbar.vue'
import Sidebar from '@/components/Sidebar.vue'
import Pagination from '@/components/Pagination.vue'
import { getAdminOrders, getAdminOrderDetail, adminAcceptOrder, adminShipOrder, adminCompleteOrder, adminConfirmRefund } from '@/api/order'
import { ElMessage, ElMessageBox } from 'element-plus'

const orders = ref([])
const total = ref(0)
const page = ref(1)
const searchForm = ref({ orderNo: '', status: '' })
const detailVisible = ref(false)
const orderDetail = ref(null)

async function loadOrders() {
  try {
    const params = { page: page.value, size: 10 }
    if (searchForm.value.orderNo) params.orderNo = searchForm.value.orderNo
    if (searchForm.value.status !== '' && searchForm.value.status !== null) params.status = searchForm.value.status
    const res = await getAdminOrders(params)
    orders.value = res.records || res.list || res || []
    total.value = res.total || 0
  } catch {}
}

function handleSearch() { page.value = 1; loadOrders() }
function resetSearch() { searchForm.value = { orderNo: '', status: '' }; handleSearch() }

async function openDetail(id) {
  try {
    orderDetail.value = await getAdminOrderDetail(id) || {}
    detailVisible.value = true
  } catch {}
}

async function handleAccept(row) {
  try {
    await ElMessageBox.confirm('确认接单吗？', '提示', { type: 'info' })
    await adminAcceptOrder(row.id)
    ElMessage.success('接单成功')
    loadOrders()
  } catch {}
}

async function handleShip(row) {
  try {
    await ElMessageBox.confirm('确认发货吗？', '提示', { type: 'info' })
    await adminShipOrder(row.id)
    ElMessage.success('发货成功')
    loadOrders()
  } catch {}
}

async function handleComplete(row) {
  try {
    await ElMessageBox.confirm('确认完成该订单吗？', '提示', { type: 'info' })
    await adminCompleteOrder(row.id)
    ElMessage.success('订单已完成')
    loadOrders()
  } catch {}
}

async function handleRefund(row) {
  try {
    await ElMessageBox.confirm('确认退款吗？退款后库存将自动回补。', '提示', { type: 'warning' })
    await adminConfirmRefund(row.id)
    ElMessage.success('退款已确认')
    loadOrders()
  } catch {}
}

function statusText(s) {
  const map = {
    0: '待支付', 1: '已支付', 2: '已接单', 3: '已发货', 4: '待自提',
    5: '已完成', 6: '已取消', 7: '退款中', 8: '已退款', 9: '换货中', 10: '换货完成'
  }
  return map[s] || s
}
function statusType(s) {
  const map = {
    0: 'warning', 1: '', 2: 'info', 3: 'info', 4: 'info',
    5: 'success', 6: 'danger', 7: 'warning', 8: 'info', 9: 'warning', 10: 'success'
  }
  return map[s] || ''
}

onMounted(loadOrders)
</script>

<style scoped>
.order-item-summary { font-size: 12px; line-height: 1.6; }
</style>
