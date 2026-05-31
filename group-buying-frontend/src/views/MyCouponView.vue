<template>
  <div>
    <Navbar />
    <div class="container page-container">
      <div class="card">
        <div class="page-header">
          <h2>我的优惠券</h2>
          <el-button type="primary" link @click="$router.push('/coupon')">去领取</el-button>
        </div>

        <el-tabs v-model="statusFilter" @tab-change="loadMyCoupons">
          <el-tab-pane label="可使用" :name="0" />
          <el-tab-pane label="已使用" :name="1" />
          <el-tab-pane label="已过期" :name="2" />
        </el-tabs>

        <div v-if="coupons.length" class="coupon-list">
          <div v-for="c in coupons" :key="c.id" class="coupon-card" :class="{ used: c.status === 1, expired: c.status === 2 }">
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
              <div class="coupon-status">
                <el-tag v-if="c.status === 0" type="success" size="small">可使用</el-tag>
                <el-tag v-else-if="c.status === 1" type="info" size="small">已使用</el-tag>
                <el-tag v-else type="danger" size="small">已过期</el-tag>
              </div>
            </div>
          </div>
        </div>
        <el-empty v-else description="暂无优惠券" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import Navbar from '@/components/Navbar.vue'
import { getMyCoupons } from '@/api/coupon'

const coupons = ref([])
const statusFilter = ref(0)

function formatTime(t) {
  if (!t) return ''
  return t.substring(0, 10)
}

async function loadMyCoupons() {
  try {
    const res = await getMyCoupons({ status: statusFilter.value })
    coupons.value = res || []
  } catch {}
}

onMounted(loadMyCoupons)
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
  margin-top: 16px;
}
.coupon-card {
  display: flex;
  border: 1px solid #f0f0f0;
  border-radius: 10px;
  overflow: hidden;
}
.coupon-card.used, .coupon-card.expired { opacity: 0.6; }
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
.coupon-card.used .coupon-left,
.coupon-card.expired .coupon-left {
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
.coupon-time { font-size: 12px; color: #999; }
</style>
