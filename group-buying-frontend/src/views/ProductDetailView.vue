<template>
  <div>
    <Navbar />
    <div class="container page-container" v-if="product">
      <div class="card">
        <div class="detail-layout">
          <!-- 左侧：图片轮播 -->
          <div class="detail-images">
            <el-carousel :interval="4000" height="400px" indicator-position="outside" :autoplay="images.length > 1" v-if="images.length">
              <el-carousel-item v-for="(img, idx) in images" :key="idx">
                <el-image :src="img" fit="contain" style="width:100%;height:100%;background:#f9f9f9;">
                  <template #error>
                    <div class="img-placeholder">
                      <el-icon :size="60"><Picture /></el-icon>
                    </div>
                  </template>
                </el-image>
              </el-carousel-item>
            </el-carousel>
            <div v-else class="img-placeholder">
              <el-icon :size="60"><Picture /></el-icon>
            </div>
          </div>

          <!-- 右侧：商品信息 -->
          <div class="detail-info">
            <h1 class="product-title">{{ product.name }}</h1>
            <div class="price-section">
              <span class="group-price">&yen;{{ product.groupPrice || product.price }}</span>
              <span v-if="product.originalPrice" class="original-price">&yen;{{ product.originalPrice }}</span>
            </div>
            <div class="meta-row">
              <span class="meta-item">销量：{{ product.sales || 0 }}</span>
              <span class="meta-item">库存：{{ product.stock ?? '充足' }}</span>
              <span v-if="product.categoryName" class="meta-item">分类：{{ product.categoryName }}</span>
              <span v-if="product.origin" class="meta-item">产地：{{ product.origin }}</span>
              <span v-if="product.specification" class="meta-item">规格：{{ product.specification }}</span>
            </div>

            <el-divider />

            <div class="quantity-row">
              <span class="label-text">数量</span>
              <el-input-number v-model="quantity" :min="1" :max="maxQuantity" size="large" />
              <span v-if="product.stock && product.stock <= 10" class="stock-warning">（库存紧张）</span>
              <span v-if="product.purchaseLimit > 0" class="limit-hint">（限购{{ product.purchaseLimit }}件）</span>
            </div>

            <div class="action-buttons">
              <el-button type="primary" size="large" @click="addToCart">
                <el-icon style="margin-right:4px;"><ShoppingCart /></el-icon>
                加入购物车
              </el-button>
              <el-button type="danger" size="large" @click="buyNow">立即购买</el-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 拼团区域 -->
      <div class="card mt-20" v-if="groupActivity || activeGroups.length > 0">
        <div class="group-header">
          <h3 style="margin:0;">拼团购买</h3>
          <el-tag type="danger" size="small">更优惠</el-tag>
        </div>

        <!-- 拼团活动信息 -->
        <div v-if="groupActivity" class="group-activity-banner">
          <div class="activity-info">
            <span class="activity-price">&yen;{{ groupActivity.activityPrice || product.groupPrice }}</span>
            <span class="activity-desc">{{ groupActivity.groupSize || 2 }}人成团，限时{{ groupActivity.groupTimeoutHours || 24 }}小时</span>
          </div>
          <el-button type="danger" size="large" @click="handleCreateGroup">
            发起拼团
          </el-button>
        </div>

        <!-- 进行中的拼团列表 -->
        <div v-if="activeGroups.length > 0" class="active-groups">
          <h4 style="margin:16px 0 12px;font-size:14px;color:#606266;">正在进行的拼团 ({{ activeGroups.length }})</h4>
          <div v-for="g in activeGroups" :key="g.id" class="group-item" @click="$router.push('/group/' + g.id)">
            <div class="group-item-left">
              <el-avatar :size="36" :src="g.members?.[0]?.avatar" :icon="UserFilled" />
              <div>
                <div class="group-creator">{{ g.members?.[0]?.nickname || '用户' }}</div>
                <div class="group-meta">
                  <GroupProgress :current="g.currentCount" :target="g.targetCount" :expire-time="g.expireTime" :status="g.status" />
                </div>
              </div>
            </div>
            <el-button type="danger" size="small" plain>去参团</el-button>
          </div>
        </div>

        <el-empty v-if="!groupActivity && activeGroups.length === 0" description="暂无拼团活动" :image-size="60" />
      </div>

      <!-- Tab 切换：商品详情 / 用户评价 -->
      <div class="card mt-20">
        <el-tabs v-model="activeTab">
          <el-tab-pane label="商品详情" name="detail">
            <div class="description" v-if="product.description" v-html="product.description"></div>
            <el-empty v-else description="暂无详细描述" />
          </el-tab-pane>
          <el-tab-pane :label="`用户评价(${reviewTotal})`" name="reviews">
            <div v-if="reviews.length">
              <div v-for="r in reviews" :key="r.id" class="review-item">
                <div class="review-header">
                  <div class="review-user">
                    <el-avatar :size="36" :icon="UserFilled" />
                    <div>
                      <div class="review-name">{{ r.nickname || r.username || '匿名用户' }}</div>
                      <div class="review-time">{{ formatTime(r.createTime) }}</div>
                    </div>
                  </div>
                  <el-rate :model-value="r.rating" disabled size="small" />
                </div>
                <p class="review-content">{{ r.content }}</p>
              </div>
              <Pagination :total="reviewTotal" v-model:page="reviewPage" @change="loadReviews" />
            </div>
            <el-empty v-else description="暂无评价" />
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>

    <!-- 加载中 -->
    <div v-else class="container page-container">
      <div class="card" style="text-align:center;padding:60px;">
        <el-icon class="is-loading" :size="40"><Loading /></el-icon>
        <p style="margin-top:16px;color:#999;">加载中...</p>
      </div>
    </div>

    <!-- 底部操作栏（移动端友好） -->
    <div class="bottom-bar">
      <div class="bottom-bar-inner container">
        <div class="bottom-icons">
          <router-link to="/" class="bottom-icon-item">
            <el-icon :size="20"><HomeFilled /></el-icon>
            <span>首页</span>
          </router-link>
          <router-link to="/cart" class="bottom-icon-item">
            <el-badge :value="cartStore.cartCount" :hidden="cartStore.cartCount === 0">
              <el-icon :size="20"><ShoppingCart /></el-icon>
            </el-badge>
            <span>购物车</span>
          </router-link>
        </div>
        <div class="bottom-actions">
          <el-button type="warning" size="large" @click="addToCart">加入购物车</el-button>
          <el-button type="danger" size="large" @click="buyNow">立即购买</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Picture, UserFilled, ShoppingCart, HomeFilled, Loading } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import Navbar from '@/components/Navbar.vue'
import Pagination from '@/components/Pagination.vue'
import GroupProgress from '@/components/GroupProgress.vue'
import { getProductDetail } from '@/api/product'
import { getProductReviews } from '@/api/review'
import { getProductGroups, createGroup } from '@/api/group'
import { useCartStore } from '@/stores/cart'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()
const userStore = useUserStore()

const product = ref(null)
const quantity = ref(1)
const reviews = ref([])
const reviewTotal = ref(0)
const reviewPage = ref(1)
const activeTab = ref('detail')
const groupActivity = ref(null)
const activeGroups = ref([])

const images = computed(() => {
  if (!product.value) return []
  if (product.value.images && product.value.images.length) return product.value.images
  if (product.value.mainImage) return [product.value.mainImage]
  if (product.value.image) return [product.value.image]
  return []
})

const maxQuantity = computed(() => {
  if (!product.value) return 999
  const stock = product.value.stock || 999
  const limit = product.value.purchaseLimit || 0
  if (limit > 0) return Math.min(stock, limit)
  return stock
})

function formatTime(time) {
  if (!time) return ''
  const d = new Date(time)
  const pad = n => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}

async function loadProduct() {
  try {
    product.value = await getProductDetail(route.params.id)
  } catch {
    ElMessage.error('商品加载失败')
  }
}

async function loadReviews() {
  try {
    const res = await getProductReviews(route.params.id, { page: reviewPage.value, size: 5 })
    reviews.value = res.records || res.list || res || []
    reviewTotal.value = res.total || 0
  } catch {
    reviews.value = []
  }
}

async function loadGroups() {
  try {
    const groups = await getProductGroups(route.params.id)
    activeGroups.value = groups || []
    // 从第一个团中提取活动信息
    if (activeGroups.value.length > 0) {
      const first = activeGroups.value[0]
      groupActivity.value = {
        activityId: first.activityId,
        activityPrice: first.activityPrice || first.groupPrice,
        groupSize: first.targetCount,
        groupTimeoutHours: 24
      }
    }
  } catch {
    activeGroups.value = []
  }
}

async function handleCreateGroup() {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  // 跳转到订单确认页，带拼团参数
  router.push({
    path: '/order/confirm',
    query: {
      productId: product.value.id,
      quantity: quantity.value,
      groupBuy: '1'
    }
  })
}

async function addToCart() {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  try {
    await cartStore.addItem({ productId: product.value.id, quantity: quantity.value })
    ElMessage.success('已加入购物车')
  } catch (err) {
    console.error(err)
  }
}

function buyNow() {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  router.push({
    path: '/order/confirm',
    query: { productId: product.value.id, quantity: quantity.value }
  })
}

onMounted(() => {
  loadProduct()
  loadReviews()
  loadGroups()
})
</script>

<style scoped>
.detail-layout {
  display: flex;
  gap: 30px;
}
.detail-images {
  width: 420px;
  flex-shrink: 0;
}
.detail-info {
  flex: 1;
}
.product-title {
  font-size: 22px;
  line-height: 1.5;
  color: #333;
  margin-bottom: 16px;
}
.price-section {
  background: linear-gradient(135deg, #fff5f5, #fff);
  padding: 16px 20px;
  border-radius: 8px;
  margin-bottom: 16px;
}
.group-price {
  font-size: 32px;
  font-weight: bold;
  color: #f56c6c;
}
.original-price {
  font-size: 16px;
  color: #999;
  text-decoration: line-through;
  margin-left: 12px;
}
.meta-row {
  display: flex;
  gap: 24px;
  color: #666;
  font-size: 14px;
}
.meta-item {
  color: #999;
}
.meta-item::before {
  content: '';
}
.quantity-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 24px;
}
.label-text {
  color: #666;
  font-size: 14px;
}
.stock-warning {
  color: #e6a23c;
  font-size: 13px;
}
.limit-hint {
  color: #909399;
  font-size: 13px;
}
.action-buttons {
  display: flex;
  gap: 16px;
}
.action-buttons .el-button {
  min-width: 140px;
}
.img-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 400px;
  background: #f9f9f9;
  color: #ccc;
}
.description {
  line-height: 1.8;
  word-break: break-all;
}
.description :deep(img) {
  max-width: 100%;
  height: auto;
}
.review-item {
  padding: 16px 0;
  border-bottom: 1px solid #f0f0f0;
}
.review-item:last-child {
  border-bottom: none;
}
.review-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 10px;
}
.review-user {
  display: flex;
  align-items: center;
  gap: 10px;
}
.review-name {
  font-weight: 500;
  color: #333;
  font-size: 14px;
}
.review-time {
  font-size: 12px;
  color: #999;
  margin-top: 2px;
}
.review-content {
  color: #666;
  font-size: 14px;
  line-height: 1.6;
  margin: 0;
}
.bottom-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: #fff;
  box-shadow: 0 -2px 12px rgba(0, 0, 0, 0.08);
  z-index: 100;
  padding: 10px 0;
}
.bottom-bar-inner {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.bottom-icons {
  display: flex;
  gap: 24px;
}
.bottom-icon-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  color: #666;
  font-size: 12px;
  cursor: pointer;
  text-decoration: none;
}
.bottom-icon-item:hover {
  color: #409eff;
}
.bottom-actions {
  display: flex;
  gap: 12px;
}

@media (max-width: 768px) {
  .detail-layout {
    flex-direction: column;
  }
  .detail-images {
    width: 100%;
  }
  .action-buttons {
    display: none;
  }
}
.group-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;
}
.group-activity-banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: linear-gradient(135deg, #fff5f5, #fff);
  padding: 16px 20px;
  border-radius: 8px;
}
.activity-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.activity-price {
  font-size: 28px;
  font-weight: bold;
  color: #f56c6c;
}
.activity-desc {
  font-size: 13px;
  color: #909399;
}
.active-groups {
  margin-top: 8px;
}
.group-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px;
  border: 1px solid #f0f0f0;
  border-radius: 8px;
  margin-bottom: 8px;
  cursor: pointer;
  transition: all 0.2s;
}
.group-item:hover {
  border-color: #f56c6c;
  background: #fffafa;
}
.group-item-left {
  display: flex;
  align-items: center;
  gap: 12px;
}
.group-creator {
  font-size: 14px;
  font-weight: 500;
  color: #333;
  margin-bottom: 4px;
}
.group-meta {
  min-width: 200px;
}
</style>
