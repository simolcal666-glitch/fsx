<template>
  <div>
    <Navbar />
    <div class="container" style="padding-top:20px;padding-bottom:40px;">
      <div v-if="loading" v-loading="true" style="min-height:300px;" />
      <template v-else-if="activity">
        <!-- 活动头部 -->
        <div class="activity-header">
          <div class="activity-info">
            <el-tag :type="activityTypeTag(activity.type)" size="large">
              {{ activityTypeText(activity.type) }}
            </el-tag>
            <h1 class="activity-name">{{ activity.name }}</h1>
            <p v-if="activity.description" class="activity-desc">{{ activity.description }}</p>
            <div class="activity-meta">
              <div class="time-info">
                <el-icon><Clock /></el-icon>
                <span>{{ activity.startTime }} ~ {{ activity.endTime }}</span>
              </div>
              <div class="discount-info">
                <span v-if="activity.discountType === 1">满{{ activity.minAmount }}减{{ activity.discountValue }}</span>
                <span v-else-if="activity.discountType === 2">{{ activity.discountValue }}折</span>
                <span v-else-if="activity.discountType === 3">立减{{ activity.discountValue }}元</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 活动商品列表 -->
        <div class="section-title">活动商品</div>
        <div v-if="products.length" class="product-grid">
          <div v-for="p in products" :key="p.id" class="product-card" @click="goProduct(p.id)">
            <div class="product-image">
              <img :src="p.mainImage ? '/uploads/' + p.mainImage : '/placeholder.png'" :alt="p.name" />
              <div class="activity-badge">活动价</div>
            </div>
            <div class="product-info">
              <h3 class="product-name">{{ p.name }}</h3>
              <div class="price-row">
                <span class="activity-price">¥{{ p.activityPrice }}</span>
                <span v-if="p.originalPrice" class="original-price">¥{{ p.originalPrice }}</span>
              </div>
              <div class="stock-info">库存: {{ p.stock }}</div>
            </div>
          </div>
        </div>
        <el-empty v-else description="暂无活动商品" />
      </template>
      <el-empty v-else description="活动不存在" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Clock } from '@element-plus/icons-vue'
import Navbar from '@/components/Navbar.vue'
import { getActivityDetail, getActivityProducts } from '@/api/activity'

const route = useRoute()
const router = useRouter()
const activity = ref(null)
const products = ref([])
const loading = ref(true)

function activityTypeText(t) {
  return { 1: '秒杀', 2: '团购', 3: '满减', 4: '优惠券' }[t] || t
}

function activityTypeTag(t) {
  return { 1: 'danger', 2: 'warning', 3: 'success', 4: '' }[t] || 'info'
}

function goProduct(id) {
  router.push('/product/' + id)
}

async function loadData() {
  loading.value = true
  try {
    const id = route.params.id
    const [detail, prods] = await Promise.all([
      getActivityDetail(id),
      getActivityProducts(id)
    ])
    activity.value = detail
    products.value = prods || []
  } catch (e) {
    console.error('加载活动详情失败', e)
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<style scoped>
.activity-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  padding: 32px;
  margin-bottom: 24px;
  color: #fff;
}

.activity-name {
  font-size: 28px;
  margin: 12px 0 8px;
}

.activity-desc {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 16px;
}

.activity-meta {
  display: flex;
  gap: 24px;
  font-size: 14px;
}

.time-info, .discount-info {
  display: flex;
  align-items: center;
  gap: 6px;
}

.section-title {
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 16px;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 16px;
}

.product-card {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.product-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0,0,0,0.1);
}

.product-image {
  position: relative;
  height: 200px;
  overflow: hidden;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.activity-badge {
  position: absolute;
  top: 8px;
  left: 8px;
  background: #f56c6c;
  color: #fff;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.product-info {
  padding: 12px;
}

.product-name {
  font-size: 14px;
  margin: 0 0 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.price-row {
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.activity-price {
  color: #f56c6c;
  font-size: 18px;
  font-weight: 600;
}

.original-price {
  color: #999;
  font-size: 13px;
  text-decoration: line-through;
}

.stock-info {
  color: #999;
  font-size: 12px;
  margin-top: 4px;
}
</style>
