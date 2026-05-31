<template>
  <div>
    <Navbar />
    <div class="container" style="padding-top:20px;">
      <!-- 活动轮播 -->
      <div v-if="activities.length" class="activity-banner">
        <el-carousel height="200px" :interval="5000" arrow="hover">
          <el-carousel-item v-for="act in activities" :key="act.id">
            <div class="banner-card" @click="goActivity(act.id)">
              <div class="banner-bg" :style="{ background: bannerBg(act.type) }">
                <div class="banner-content">
                  <el-tag :type="activityTypeTag(act.type)" size="small">{{ activityTypeText(act.type) }}</el-tag>
                  <h2 class="banner-title">{{ act.name }}</h2>
                  <p v-if="act.description" class="banner-desc">{{ act.description }}</p>
                  <div class="banner-meta">
                    <span v-if="act.discountType === 1">满{{ act.minAmount }}减{{ act.discountValue }}</span>
                    <span v-else-if="act.discountType === 2">{{ act.discountValue }}折优惠</span>
                    <span v-else-if="act.discountType === 3">立减{{ act.discountValue }}元</span>
                    <span class="banner-time">截止 {{ act.endTime }}</span>
                  </div>
                </div>
              </div>
            </div>
          </el-carousel-item>
        </el-carousel>
      </div>

      <!-- 主内容区 -->
      <div style="display:flex;gap:20px;margin-top:20px;">
      <div class="category-sidebar">
        <h3 style="padding:12px 16px;border-bottom:1px solid #eee;">商品分类</h3>
        <div class="cat-list">
          <div class="cat-item" :class="{active: !currentCategory}" @click="currentCategory=null">全部商品</div>
          <div v-for="cat in categories" :key="cat.id" class="cat-item" :class="{active: currentCategory===cat.id}" @click="currentCategory=cat.id">{{ cat.name }}</div>
        </div>
      </div>
      <div style="flex:1;">
        <div class="flex-between mb-20">
          <el-input v-model="keyword" placeholder="搜索商品" clearable style="max-width:300px;" @keyup.enter="loadProducts">
            <template #append><el-button :icon="Search" @click="loadProducts" /></template>
          </el-input>
          <el-select v-model="sortBy" placeholder="排序" style="width:150px;" @change="loadProducts">
            <el-option label="默认排序" value="" />
            <el-option label="价格升序" value="price_asc" />
            <el-option label="价格降序" value="price_desc" />
            <el-option label="销量优先" value="sales_desc" />
          </el-select>
        </div>
        <div v-if="products.length" class="grid">
          <ProductCard v-for="p in products" :key="p.id" :product="p" />
        </div>
        <el-empty v-else description="暂无商品" />
        <Pagination :total="total" v-model:page="page" @change="loadProducts" />
      </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import Navbar from '@/components/Navbar.vue'
import ProductCard from '@/components/ProductCard.vue'
import Pagination from '@/components/Pagination.vue'
import { getProducts, getCategories, getCategoryProducts } from '@/api/product'
import { getActiveActivities } from '@/api/activity'

const route = useRoute()
const router = useRouter()
const categories = ref([])
const products = ref([])
const total = ref(0)
const page = ref(1)
const keyword = ref('')
const currentCategory = ref(null)
const sortBy = ref('')
const activities = ref([])

function activityTypeText(t) {
  return { 1: '秒杀', 2: '团购', 3: '满减', 4: '优惠券' }[t] || t
}

function activityTypeTag(t) {
  return { 1: 'danger', 2: 'warning', 3: 'success', 4: '' }[t] || 'info'
}

function bannerBg(t) {
  const gradients = {
    1: 'linear-gradient(135deg, #f56c6c 0%, #e64980 100%)',
    2: 'linear-gradient(135deg, #e6a23c 0%, #f7ba2a 100%)',
    3: 'linear-gradient(135deg, #67c23a 0%, #85ce61 100%)',
    4: 'linear-gradient(135deg, #409eff 0%, #66b1ff 100%)'
  }
  return gradients[t] || gradients[2]
}

function goActivity(id) {
  router.push('/activity/' + id)
}

async function loadActivities() {
  try {
    activities.value = await getActiveActivities() || []
  } catch { activities.value = [] }
}

async function loadCategories() {
  try { categories.value = await getCategories() || [] } catch { categories.value = [] }
}

async function loadProducts() {
  try {
    const params = { page: page.value, size: 12, keyword: keyword.value, sort: sortBy.value }
    let res
    if (currentCategory.value) {
      res = await getCategoryProducts(currentCategory.value, params)
    } else {
      res = await getProducts(params)
    }
    products.value = res.records || res.list || res || []
    total.value = res.total || 0
  } catch { products.value = [] }
}

watch(currentCategory, () => { page.value = 1; loadProducts() })

onMounted(() => {
  if (route.query.keyword) keyword.value = route.query.keyword
  loadCategories()
  loadProducts()
  loadActivities()
})
</script>

<style scoped>
.activity-banner {
  border-radius: 12px;
  overflow: hidden;
}

.banner-card {
  cursor: pointer;
  height: 100%;
}

.banner-bg {
  height: 100%;
  display: flex;
  align-items: center;
  padding: 0 40px;
}

.banner-content {
  color: #fff;
}

.banner-title {
  font-size: 24px;
  margin: 8px 0;
}

.banner-desc {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 8px;
}

.banner-meta {
  font-size: 14px;
  display: flex;
  gap: 16px;
}

.banner-time {
  opacity: 0.8;
}

.category-sidebar {
  width: 180px;
  background: #fff;
  border-radius: 8px;
  flex-shrink: 0;
  align-self: flex-start;
  position: sticky;
  top: 80px;
}
.cat-list { padding: 8px 0; }
.cat-item {
  padding: 10px 16px;
  cursor: pointer;
  font-size: 14px;
  transition: background 0.2s;
}
.cat-item:hover { background: #f5f7fa; }
.cat-item.active { color: #409eff; background: #ecf5ff; }
</style>
