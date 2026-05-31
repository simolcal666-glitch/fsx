<template>
  <div>
    <Navbar />
    <div class="container page-container">
      <div class="card">
        <h2 class="mb-20">{{ isSubmit ? '评价订单' : '待评价订单' }}</h2>

        <!-- 评价表单 -->
        <div v-if="isSubmit" class="review-form">
          <div v-if="orderItems.length" class="order-items-preview">
            <div v-for="item in orderItems" :key="item.productId" class="item-row">
              <el-image :src="item.productImage" fit="cover" class="item-img">
                <template #error>
                  <div class="img-placeholder"><el-icon :size="20"><Picture /></el-icon></div>
                </template>
              </el-image>
              <span class="item-name">{{ item.productName }}</span>
              <span class="item-price price">&yen;{{ item.price }} x{{ item.quantity }}</span>
            </div>
          </div>

          <el-form label-position="top">
            <el-form-item label="评分">
              <el-rate v-model="reviewForm.rating" show-text :texts="['很差','较差','一般','满意','非常满意']" />
            </el-form-item>
            <el-form-item label="评价内容">
              <el-input
                v-model="reviewForm.content"
                type="textarea"
                :rows="4"
                placeholder="分享您的使用体验，帮助其他买家做出决策~"
                maxlength="500"
                show-word-limit
              />
            </el-form-item>
            <el-form-item>
              <el-checkbox v-model="reviewForm.isAnonymous">匿名评价</el-checkbox>
            </el-form-item>
          </el-form>

          <div class="form-actions">
            <el-button @click="$router.back()">取消</el-button>
            <el-button type="primary" :loading="submitting" @click="handleSubmitReview">提交评价</el-button>
          </div>
        </div>

        <!-- 待评价订单列表 -->
        <div v-else>
          <div v-if="pendingOrders.length">
            <div v-for="order in pendingOrders" :key="order.id" class="pending-order-card">
              <div class="order-header">
                <span class="order-no">订单号：{{ order.orderNo || order.id }}</span>
                <span class="order-time">{{ formatTime(order.completeTime || order.createTime) }}</span>
              </div>
              <div class="order-items">
                <div v-for="item in (order.items || [])" :key="item.productId" class="mini-item">
                  <el-image :src="item.productImage" fit="cover" class="mini-img">
                    <template #error>
                      <div class="img-placeholder-sm"><el-icon :size="14"><Picture /></el-icon></div>
                    </template>
                  </el-image>
                  <span class="mini-name">{{ item.productName }}</span>
                </div>
                <span v-if="!order.items?.length" class="no-items">共 {{ order.totalAmount }} 元</span>
              </div>
              <div class="order-footer">
                <span class="order-amount price">&yen;{{ order.totalAmount }}</span>
                <el-button type="primary" size="small" @click="goReview(order)">去评价</el-button>
              </div>
            </div>
            <Pagination :total="total" v-model:page="page" @change="loadPending" />
          </div>
          <el-empty v-else description="暂无待评价订单" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Picture } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import Navbar from '@/components/Navbar.vue'
import Pagination from '@/components/Pagination.vue'
import { getPendingReviews, createReview } from '@/api/review'
import { getOrderDetail } from '@/api/order'

const route = useRoute()
const router = useRouter()

const isSubmit = computed(() => !!route.query.orderId)

// 待评价列表相关
const pendingOrders = ref([])
const total = ref(0)
const page = ref(1)

// 评价表单相关
const orderItems = ref([])
const reviewForm = ref({
  rating: 5,
  content: '',
  isAnonymous: false
})
const submitting = ref(false)

function formatTime(time) {
  if (!time) return ''
  const d = new Date(time)
  const pad = n => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}

async function loadPending() {
  try {
    const res = await getPendingReviews({ page: page.value, size: 10 })
    const orders = res.records || res.list || res || []
    total.value = res.total || 0
    // 为每个订单加载商品信息
    for (const order of orders) {
      try {
        const detail = await getOrderDetail(order.id)
        order.items = detail.items || []
      } catch {
        order.items = []
      }
    }
    pendingOrders.value = orders
  } catch {
    pendingOrders.value = []
  }
}

async function loadOrderItems() {
  if (!route.query.orderId) return
  try {
    const detail = await getOrderDetail(route.query.orderId)
    orderItems.value = detail.items || []
    // 默认评价第一个商品
    if (orderItems.value.length > 0) {
      reviewForm.value.productId = orderItems.value[0].productId
    }
  } catch {
    ElMessage.error('加载订单信息失败')
  }
}

function goReview(order) {
  router.push({ path: '/review', query: { orderId: order.id } })
}

async function handleSubmitReview() {
  if (!reviewForm.value.rating) {
    ElMessage.warning('请选择评分')
    return
  }
  submitting.value = true
  try {
    // 为订单中的每个商品创建评价
    const orderId = Number(route.query.orderId)
    for (const item of orderItems.value) {
      await createReview({
        orderId,
        productId: item.productId,
        rating: reviewForm.value.rating,
        content: reviewForm.value.content || undefined,
        isAnonymous: reviewForm.value.isAnonymous ? 1 : 0
      })
    }
    ElMessage.success('评价成功！')
    router.push('/order/' + orderId)
  } catch (err) {
    ElMessage.error(err.message || '评价失败')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  if (isSubmit.value) {
    loadOrderItems()
  } else {
    loadPending()
  }
})
</script>

<style scoped>
.mb-20 { margin-bottom: 20px; }
.review-form {
  max-width: 600px;
}
.order-items-preview {
  background: #f8f8f8;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 20px;
}
.item-row {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 0;
}
.item-row + .item-row {
  border-top: 1px solid #eee;
}
.item-img {
  width: 48px;
  height: 48px;
  border-radius: 6px;
  flex-shrink: 0;
}
.img-placeholder {
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f0f0;
  color: #ccc;
  border-radius: 6px;
}
.item-name {
  flex: 1;
  font-size: 14px;
  color: #333;
}
.item-price {
  font-size: 13px;
  color: #999;
}
.form-actions {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
  margin-top: 20px;
}
.pending-order-card {
  border: 1px solid #f0f0f0;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 12px;
  transition: box-shadow 0.2s;
}
.pending-order-card:hover {
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
}
.order-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
}
.order-no {
  font-size: 14px;
  color: #333;
  font-weight: 500;
}
.order-time {
  font-size: 13px;
  color: #999;
}
.order-items {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  margin-bottom: 12px;
}
.mini-item {
  display: flex;
  align-items: center;
  gap: 6px;
}
.mini-img {
  width: 36px;
  height: 36px;
  border-radius: 4px;
}
.img-placeholder-sm {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f0f0;
  color: #ccc;
  border-radius: 4px;
}
.mini-name {
  font-size: 13px;
  color: #666;
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.no-items {
  font-size: 13px;
  color: #999;
}
.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.order-amount {
  font-size: 16px;
  font-weight: 600;
}
</style>
