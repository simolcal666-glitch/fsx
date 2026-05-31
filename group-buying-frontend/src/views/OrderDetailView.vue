<template>
  <div>
    <Navbar />
    <div class="container page-container" v-if="order">
      <div class="card">
        <!-- 状态流程条 -->
        <div class="status-header">
          <h2>订单详情</h2>
          <el-tag :type="statusType(order.status)" size="large">{{ statusText(order.status) }}</el-tag>
        </div>
        <el-steps :active="stepActive" finish-status="success" align-center style="margin:24px 0;">
          <el-step title="下单" :description="formatTime(order.createTime)" />
          <el-step title="付款" :description="order.payTime ? formatTime(order.payTime) : ''" />
          <el-step title="接单/发货" />
          <el-step title="自提/收货" />
          <el-step title="完成" />
        </el-steps>

        <!-- 收货地址 -->
        <div v-if="order.address" class="info-section">
          <h3>收货信息</h3>
          <div class="address-info">
            <div><strong>{{ order.address.name }}</strong> {{ order.address.phone }}</div>
            <div style="color:#666;font-size:14px;margin-top:4px;">
              {{ order.address.province }}{{ order.address.city }}{{ order.address.district }}{{ order.address.detail }}
            </div>
          </div>
        </div>

        <!-- 商品列表 -->
        <div class="info-section">
          <h3>商品信息</h3>
          <div class="product-list">
            <div v-for="item in (order.items || [])" :key="item.id" class="product-row">
              <div class="product-image">
                <el-image :src="item.productImage || item.mainImage" fit="cover" style="width:100%;height:100%;">
                  <template #error>
                    <div class="img-placeholder"><el-icon :size="20"><Picture /></el-icon></div>
                  </template>
                </el-image>
              </div>
              <div class="product-name">{{ item.productName }}</div>
              <div class="product-price price">&yen;{{ item.price }}</div>
              <div class="product-qty">x{{ item.quantity }}</div>
              <div class="product-subtotal price">&yen;{{ (item.price * item.quantity).toFixed(2) }}</div>
            </div>
          </div>
        </div>

        <!-- 订单信息 -->
        <div class="info-section">
          <h3>订单信息</h3>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="订单号">{{ order.orderNo || order.id }}</el-descriptions-item>
            <el-descriptions-item label="下单时间">{{ formatTime(order.createTime) }}</el-descriptions-item>
            <el-descriptions-item label="支付方式">{{ payTypeText(order.payType) }}</el-descriptions-item>
            <el-descriptions-item label="支付时间">{{ order.payTime ? formatTime(order.payTime) : '未支付' }}</el-descriptions-item>
            <el-descriptions-item v-if="order.remark" label="备注">{{ order.remark }}</el-descriptions-item>
            <el-descriptions-item v-if="order.trackingNo" label="物流单号">{{ order.trackingCompany ? order.trackingCompany + ' ' : '' }}{{ order.trackingNo }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- 金额明细 -->
        <div class="info-section price-detail">
          <div class="price-row">
            <span>商品总额</span>
            <span>&yen;{{ order.totalAmount }}</span>
          </div>
          <div v-if="order.discountAmount" class="price-row discount">
            <span>优惠</span>
            <span>-&yen;{{ order.discountAmount }}</span>
          </div>
          <div class="price-row pay-row">
            <span>实付金额</span>
            <span class="price pay-amount">&yen;{{ order.payAmount || order.totalAmount }}</span>
          </div>
        </div>

        <!-- 操作按钮 -->
        <div class="action-bar">
          <el-button @click="$router.back()">返回</el-button>
          <div class="action-buttons">
            <template v-if="order.status === 0">
              <el-button type="primary" @click="handlePay">去支付</el-button>
              <el-button @click="handleCancel">取消订单</el-button>
            </template>
            <template v-if="order.status === 1">
              <el-button @click="handleRefund">申请退款</el-button>
            </template>
            <template v-if="order.status === 3">
              <el-button @click="handleExchange">申请换货</el-button>
              <el-button type="primary" @click="handleConfirm">确认收货</el-button>
            </template>
            <template v-if="order.status === 4">
              <el-button @click="handleExchange">申请换货</el-button>
              <el-button type="primary" @click="handleConfirm">确认收货</el-button>
            </template>
            <template v-if="order.status === 5">
              <el-button @click="handleExchange">申请换货</el-button>
              <el-button type="success" @click="$router.push('/review?orderId=' + order.id)">评价订单</el-button>
              <el-button type="primary" @click="$router.push('/')">再次购买</el-button>
            </template>
          </div>
        </div>
      </div>
    </div>

    <div v-else class="container page-container">
      <div class="card" style="text-align:center;padding:60px;">
        <el-icon class="is-loading" :size="40"><Loading /></el-icon>
        <p style="margin-top:16px;color:#999;">加载中...</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Picture, Loading } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import Navbar from '@/components/Navbar.vue'
import { getOrderDetail, cancelOrder, confirmReceive, applyExchange } from '@/api/order'
import { pay, refund } from '@/api/payment'

const route = useRoute()
const router = useRouter()
const order = ref(null)

const stepMap = { 0: 0, 1: 1, 2: 2, 3: 3, 4: 3, 5: 4, 6: 0, 7: 0, 8: 0, 9: 4, 10: 4 }
const stepActive = computed(() => stepMap[order.value?.status] ?? 0)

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

function payTypeText(s) {
  const map = { wechat: '微信支付', alipay: '支付宝', cash: '现金支付' }
  return map[s] || s || '-'
}

async function loadOrder() {
  try {
    order.value = await getOrderDetail(route.params.id)
  } catch {
    ElMessage.error('订单加载失败')
  }
}

async function handlePay() {
  try {
    await pay({ orderId: order.value.id })
    ElMessage.success('支付成功')
    loadOrder()
  } catch (err) {
    console.error(err)
  }
}

async function handleCancel() {
  try {
    await ElMessageBox.confirm('确定要取消该订单吗？', '提示', { type: 'warning' })
    await cancelOrder(order.value.id)
    ElMessage.success('订单已取消')
    loadOrder()
  } catch {}
}

async function handleRefund() {
  try {
    await ElMessageBox.confirm('确定要申请退款吗？', '提示', { type: 'warning' })
    await refund({ orderId: order.value.id })
    ElMessage.success('退款申请已提交')
    loadOrder()
  } catch {}
}

async function handleConfirm() {
  try {
    await ElMessageBox.confirm('确认已收到商品？', '提示', { type: 'warning' })
    await confirmReceive(order.value.id)
    ElMessage.success('已确认收货')
    loadOrder()
  } catch {}
}

async function handleExchange() {
  try {
    await ElMessageBox.confirm('确定要申请换货吗？团长审核后完成换货。', '提示', { type: 'warning' })
    await applyExchange(order.value.id)
    ElMessage.success('换货申请已提交')
    loadOrder()
  } catch {}
}

onMounted(loadOrder)
</script>

<style scoped>
.status-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.info-section {
  margin: 24px 0;
}
.info-section h3 {
  font-size: 16px;
  color: #333;
  margin-bottom: 14px;
}
.address-info {
  background: #f8f8f8;
  border-radius: 8px;
  padding: 16px;
}
.product-list {
  border: 1px solid #f0f0f0;
  border-radius: 8px;
  overflow: hidden;
}
.product-row {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px 16px;
  border-bottom: 1px solid #f5f5f5;
}
.product-row:last-child {
  border-bottom: none;
}
.product-image {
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
.product-name {
  flex: 1;
  font-size: 14px;
  color: #333;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.product-price {
  flex-shrink: 0;
  width: 80px;
}
.product-qty {
  flex-shrink: 0;
  color: #999;
  width: 60px;
  text-align: center;
}
.product-subtotal {
  flex-shrink: 0;
  width: 100px;
  text-align: right;
  font-weight: 500;
}
.price-detail {
  max-width: 360px;
  margin-left: auto;
}
.price-row {
  display: flex;
  justify-content: space-between;
  padding: 6px 0;
  font-size: 14px;
  color: #666;
}
.pay-row {
  border-top: 1px solid #eee;
  margin-top: 8px;
  padding-top: 12px;
  font-size: 16px;
  color: #333;
}
.pay-amount {
  font-size: 22px;
}
.discount {
  color: #67c23a;
}
.action-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
}
.action-buttons {
  display: flex;
  gap: 10px;
}
</style>
