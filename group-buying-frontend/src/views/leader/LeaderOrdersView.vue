<template>
  <div style="display:flex;min-height:100vh;">
    <Sidebar />
    <div style="flex:1;">
      <Navbar />
      <div class="page-container">
        <h2 class="mb-20">订单管理</h2>

        <!-- 状态Tab -->
        <div class="card">
          <el-tabs v-model="statusFilter" @tab-change="handleTabChange">
            <el-tab-pane label="全部" name="" />
            <el-tab-pane label="待接单" :name="1" />
            <el-tab-pane label="已接单" :name="2" />
            <el-tab-pane label="待取货" :name="3" />
            <el-tab-pane label="已完成" :name="5" />
          </el-tabs>

          <!-- 订单表格 -->
          <el-table :data="orders" style="width:100%;" v-loading="loading">
            <el-table-column label="订单号" prop="orderNo" min-width="170" />
            <el-table-column label="用户" prop="userName" width="100" />
            <el-table-column label="商品摘要" min-width="200">
              <template #default="{row}">
                <span class="text-ellipsis">{{ (row.items||[]).map(i => i.productName + ' x' + i.quantity).join(', ') }}</span>
              </template>
            </el-table-column>
            <el-table-column label="总金额" width="110">
              <template #default="{row}"><span class="price">&yen;{{ row.totalAmount }}</span></template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{row}">
                <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="下单时间" prop="createTime" width="180" />
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{row}">
                <el-button-group>
                  <el-button
                    v-if="row.status===1"
                    type="primary"
                    size="small"
                    @click="handleReceive(row.id)"
                  >接单</el-button>
                  <el-button
                    v-if="row.status===2"
                    type="success"
                    size="small"
                    @click="openShipDialog(row)"
                  >发货</el-button>
                  <el-button
                    v-if="row.status===3"
                    type="info"
                    size="small"
                    @click="handleComplete(row.id)"
                  >完成</el-button>
                  <el-button
                    v-if="row.status===9"
                    type="success"
                    size="small"
                    @click="handleConfirmExchange(row.id)"
                  >同意换货</el-button>
                  <el-button
                    v-if="row.status===9"
                    type="danger"
                    size="small"
                    @click="handleRejectExchange(row.id)"
                  >拒绝换货</el-button>
                  <el-button
                    size="small"
                    @click="openDetail(row)"
                  >详情</el-button>
                </el-button-group>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!loading && orders.length === 0" description="暂无订单" />
          <Pagination :total="total" v-model:page="page" @change="loadOrders" />
        </div>
      </div>
    </div>

    <!-- 发货弹窗 -->
    <el-dialog v-model="shipDialogVisible" title="发货" width="450px">
      <el-form label-width="80px">
        <el-form-item label="订单号">
          <span>{{ shipOrder?.orderNo }}</span>
        </el-form-item>
        <el-form-item label="物流公司">
          <el-select v-model="shipForm.company" placeholder="请选择物流公司" style="width:100%;">
            <el-option label="顺丰速运" value="SF" />
            <el-option label="中通快递" value="ZTO" />
            <el-option label="圆通速递" value="YTO" />
            <el-option label="韵达快递" value="YD" />
            <el-option label="自提" value="SELF" />
          </el-select>
        </el-form-item>
        <el-form-item label="物流单号">
          <el-input v-model="shipForm.trackingNo" placeholder="请输入物流单号" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="shipForm.remark" type="textarea" placeholder="可选备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="shipDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleShip" :loading="shipping">确认发货</el-button>
      </template>
    </el-dialog>

    <!-- 订单详情弹窗 -->
    <el-dialog v-model="detailDialogVisible" title="订单详情" width="600px">
      <template v-if="detailOrder">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单号">{{ detailOrder.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="statusType(detailOrder.status)">{{ statusText(detailOrder.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="用户">{{ detailOrder.userName }}</el-descriptions-item>
          <el-descriptions-item label="下单时间">{{ detailOrder.createTime }}</el-descriptions-item>
          <el-descriptions-item label="收货人">{{ detailOrder.receiverName }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ detailOrder.receiverPhone }}</el-descriptions-item>
          <el-descriptions-item label="收货地址" :span="2">{{ detailOrder.receiverAddress }}</el-descriptions-item>
        </el-descriptions>
        <h4 style="margin:16px 0 8px;">商品明细</h4>
        <el-table :data="detailOrder.items || []" size="small">
          <el-table-column label="商品" prop="productName" />
          <el-table-column label="单价" width="100">
            <template #default="{row}"><span class="price">&yen;{{ row.price }}</span></template>
          </el-table-column>
          <el-table-column label="数量" prop="quantity" width="80" />
          <el-table-column label="小计" width="110">
            <template #default="{row}"><span class="price">&yen;{{ (row.price * row.quantity).toFixed(2) }}</span></template>
          </el-table-column>
        </el-table>
        <div class="flex-between mt-20" style="font-size:16px;">
          <span>合计</span>
          <span class="price" style="font-size:20px;">&yen;{{ detailOrder.totalAmount }}</span>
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
import { getLeaderOrders } from '@/api/leader'
import { leaderReceive, leaderShip, leaderComplete, confirmExchange, rejectExchange } from '@/api/order'
import { ElMessage, ElMessageBox } from 'element-plus'

const orders = ref([])
const total = ref(0)
const page = ref(1)
const statusFilter = ref('')
const loading = ref(false)

// 发货弹窗
const shipDialogVisible = ref(false)
const shipOrder = ref(null)
const shipForm = ref({ company: '', trackingNo: '', remark: '' })
const shipping = ref(false)

// 详情弹窗
const detailDialogVisible = ref(false)
const detailOrder = ref(null)

async function loadOrders() {
  loading.value = true
  try {
    const res = await getLeaderOrders({ page: page.value, size: 10, status: statusFilter.value })
    orders.value = res.records || res.list || res || []
    total.value = res.total || 0
  } catch {}
  loading.value = false
}

function handleTabChange() {
  page.value = 1
  loadOrders()
}

async function handleReceive(id) {
  try {
    await ElMessageBox.confirm('确认接单吗？', '提示', { type: 'info' })
    await leaderReceive(id)
    ElMessage.success('接单成功')
    loadOrders()
  } catch {}
}

function openShipDialog(order) {
  shipOrder.value = order
  shipForm.value = { company: '', trackingNo: '', remark: '' }
  shipDialogVisible.value = true
}

async function handleShip() {
  if (!shipForm.value.company) {
    ElMessage.warning('请选择物流公司')
    return
  }
  if (!shipForm.value.trackingNo) {
    ElMessage.warning('请输入物流单号')
    return
  }
  shipping.value = true
  try {
    await leaderShip(shipOrder.value.id, {
      trackingCompany: shipForm.value.company,
      trackingNo: shipForm.value.trackingNo
    })
    ElMessage.success('发货成功')
    shipDialogVisible.value = false
    loadOrders()
  } catch {}
  shipping.value = false
}

async function handleComplete(id) {
  try {
    await ElMessageBox.confirm('确认完成该订单吗？', '提示', { type: 'info' })
    await leaderComplete(id)
    ElMessage.success('订单已完成')
    loadOrders()
  } catch {}
}

async function handleConfirmExchange(id) {
  try {
    await ElMessageBox.confirm('确认同意换货吗？', '提示', { type: 'warning' })
    await confirmExchange(id)
    ElMessage.success('已同意换货')
    loadOrders()
  } catch {}
}

async function handleRejectExchange(id) {
  try {
    await ElMessageBox.confirm('确认拒绝换货吗？订单将恢复为已完成状态。', '提示', { type: 'warning' })
    await rejectExchange(id)
    ElMessage.success('已拒绝换货')
    loadOrders()
  } catch {}
}

function openDetail(order) {
  detailOrder.value = order
  detailDialogVisible.value = true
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
    8: '已退款',
    9: '换货中',
    10: '换货完成'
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
    8: 'info',
    9: 'warning',
    10: 'success'
  }
  return map[s] || ''
}

onMounted(loadOrders)
</script>

<style scoped>
.text-ellipsis {
  display: inline-block;
  max-width: 200px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
