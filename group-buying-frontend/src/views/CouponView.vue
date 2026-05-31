<template>
  <div>
    <Navbar />
    <div class="container page-container">
      <div class="card">
        <div class="page-header">
          <h2>优惠券中心</h2>
          <el-button type="primary" link @click="$router.push('/coupon/my')">我的优惠券</el-button>
        </div>

        <div v-if="coupons.length" class="coupon-list">
          <div v-for="c in coupons" :key="c.id" class="coupon-card" :class="{ disabled: !canClaim(c) }">
            <div class="coupon-left">
              <div class="coupon-value" v-if="c.type === 1">
                <span class="symbol">&yen;</span><span class="amount">{{ c.discountAmount }}</span>
              </div>
              <div class="coupon-value" v-else>
                <span class="amount">{{ c.discountRate * 10 }}</span><span class="symbol">折</span>
              </div>
              <div class="coupon-condition">
                {{ c.minAmount ? '满' + c.minAmount + '可用' : '无门槛' }}
              </div>
            </div>
            <div class="coupon-right">
              <div class="coupon-name">{{ c.name }}</div>
              <div class="coupon-time" v-if="c.endTime">
                有效期至 {{ formatTime(c.endTime) }}
              </div>
              <div class="coupon-stock" v-if="c.totalCount">
                剩余 {{ c.totalCount - (c.usedCount || 0) }} 张
              </div>
              <el-button
                type="danger" size="small"
                :disabled="!canClaim(c)"
                @click="handleClaim(c)"
              >
                {{ claimText(c) }}
              </el-button>
            </div>
          </div>
        </div>
        <el-empty v-else description="暂无可领取的优惠券" />

        <Pagination :total="total" v-model:page="page" @change="loadCoupons" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import Navbar from '@/components/Navbar.vue'
import Pagination from '@/components/Pagination.vue'
import { getAvailableCoupons, claimCoupon, getMyCoupons } from '@/api/coupon'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const coupons = ref([])
const myCouponIds = ref(new Set())
const total = ref(0)
const page = ref(1)

function formatTime(t) {
  if (!t) return ''
  return t.substring(0, 10)
}

function canClaim(c) {
  if (c.status !== 1) return false
  if (c.totalCount && c.usedCount >= c.totalCount) return false
  if (c.endTime && new Date(c.endTime) < new Date()) return false
  if (myCouponIds.value.has(c.id)) return false
  return true
}

function claimText(c) {
  if (myCouponIds.value.has(c.id)) return '已领取'
  if (c.totalCount && c.usedCount >= c.totalCount) return '已领完'
  if (c.endTime && new Date(c.endTime) < new Date()) return '已过期'
  return '立即领取'
}

async function loadCoupons() {
  try {
    const res = await getAvailableCoupons({ page: page.value, size: 10 })
    coupons.value = res.records || res.list || res || []
    total.value = res.total || 0
  } catch {}
}

async function loadMyCoupons() {
  try {
    const res = await getMyCoupons({})
    const list = res || []
    myCouponIds.value = new Set(list.map(c => c.couponId))
  } catch {}
}

async function handleClaim(c) {
  try {
    await claimCoupon(c.id)
    ElMessage.success('领取成功')
    myCouponIds.value.add(c.id)
    c.usedCount = (c.usedCount || 0) + 1
  } catch (err) {
    ElMessage.error(err.message || '领取失败')
  }
}

onMounted(() => {
  loadCoupons()
  if (userStore.isLoggedIn) loadMyCoupons()
})
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
.page-header h2 { margin: 0; }
.coupon-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}
.coupon-card {
  display: flex;
  border: 1px solid #f0f0f0;
  border-radius: 10px;
  overflow: hidden;
  transition: box-shadow 0.2s;
}
.coupon-card:hover { box-shadow: 0 2px 12px rgba(0,0,0,0.06); }
.coupon-card.disabled { opacity: 0.6; }
.coupon-left {
  width: 140px;
  background: linear-gradient(135deg, #f56c6c, #e64444);
  color: #fff;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 20px 16px;
  flex-shrink: 0;
}
.coupon-card.disabled .coupon-left {
  background: linear-gradient(135deg, #c0c4cc, #909399);
}
.coupon-value {
  display: flex;
  align-items: baseline;
}
.symbol { font-size: 16px; margin-right: 2px; }
.amount { font-size: 32px; font-weight: bold; }
.coupon-condition {
  font-size: 12px;
  margin-top: 6px;
  opacity: 0.9;
}
.coupon-right {
  flex: 1;
  padding: 16px 20px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 8px;
}
.coupon-name {
  font-size: 15px;
  font-weight: 500;
  color: #333;
}
.coupon-time, .coupon-stock {
  font-size: 12px;
  color: #999;
}
</style>
