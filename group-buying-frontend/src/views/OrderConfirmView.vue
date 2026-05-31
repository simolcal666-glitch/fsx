<template>
  <div>
    <Navbar />
    <div class="container page-container">
      <div class="card">
        <h2>确认订单</h2>

        <!-- 收货地址 -->
        <div class="section">
          <div class="section-header">
            <h3>收货地址</h3>
            <el-button type="primary" link @click="$router.push('/address')">管理地址</el-button>
          </div>
          <div v-if="addresses.length" class="address-list">
            <div
              v-for="addr in addresses"
              :key="addr.id"
              class="address-card"
              :class="{ active: selectedAddress === addr.id }"
              @click="selectAddress(addr)"
            >
              <div class="address-header">
                <strong>{{ addr.name || addr.receiverName }}</strong>
                <span class="address-phone">{{ addr.phone || addr.receiverPhone }}</span>
                <el-tag v-if="addr.isDefault" type="success" size="small">默认</el-tag>
              </div>
              <div class="address-detail">
                {{ addr.province }}{{ addr.city }}{{ addr.district }}{{ addr.detail || addr.detailAddress }}
              </div>
              <div v-if="selectedAddress === addr.id" class="address-check">
                <el-icon color="#409eff" :size="18"><CircleCheckFilled /></el-icon>
              </div>
            </div>
          </div>
          <div v-else class="no-address">
            <el-empty description="暂无收货地址" :image-size="60">
              <el-button type="primary" @click="$router.push('/address')">添加收货地址</el-button>
            </el-empty>
          </div>
        </div>

        <el-divider />

        <!-- 选择团长 -->
        <div class="section">
          <div class="section-header">
            <h3>选择团长/提货点</h3>
          </div>
          <div v-if="leaders.length" class="leader-list">
            <div
              v-for="l in leaders"
              :key="l.userId"
              class="leader-card"
              :class="{ active: selectedLeader === l.userId }"
              @click="selectedLeader = l.userId"
            >
              <div class="leader-header">
                <strong>{{ l.communityName || l.nickname }}</strong>
                <el-tag v-if="l._match" type="success" size="small">就近</el-tag>
              </div>
              <div class="leader-info">
                <span v-if="l.realName">团长：{{ l.realName }}</span>
                <span v-if="l.address" style="margin-left:12px;">{{ l.address }}</span>
              </div>
              <div v-if="selectedLeader === l.userId" class="leader-check">
                <el-icon color="#409eff" :size="18"><CircleCheckFilled /></el-icon>
              </div>
            </div>
          </div>
          <div v-else style="color:#999;font-size:14px;">暂无可选团长，可不选直接下单</div>
        </div>

        <el-divider />

        <!-- 商品清单 -->
        <div class="section">
          <h3>商品清单</h3>
          <div class="product-list">
            <div v-for="item in orderItems" :key="item.productId" class="product-item">
              <div class="product-image">
                <el-image :src="item.productImage || item.mainImage" fit="cover" style="width:100%;height:100%;">
                  <template #error>
                    <div class="img-placeholder"><el-icon :size="24"><Picture /></el-icon></div>
                  </template>
                </el-image>
              </div>
              <div class="product-info">
                <div class="product-name">{{ item.productName || item.name }}</div>
                <div class="product-price">&yen;{{ item.price }}</div>
              </div>
              <div class="product-quantity">x{{ item.quantity }}</div>
              <div class="product-subtotal">&yen;{{ (item.price * item.quantity).toFixed(2) }}</div>
            </div>
          </div>
        </div>

        <el-divider />

        <!-- 备注 -->
        <div class="section">
          <h3>订单备注</h3>
          <el-input
            v-model="remark"
            type="textarea"
            :rows="2"
            placeholder="选填，请先和商家协商一致"
            maxlength="200"
            show-word-limit
          />
        </div>

        <el-divider />

        <!-- 支付方式 -->
        <div class="section">
          <h3>支付方式</h3>
          <el-radio-group v-model="payType">
            <el-radio-button value="wechat">
              <el-icon style="margin-right:4px;"><ChatDotRound /></el-icon>微信支付
            </el-radio-button>
            <el-radio-button value="alipay">
              <el-icon style="margin-right:4px;"><Money /></el-icon>支付宝
            </el-radio-button>
            <el-radio-button value="cash">
              <el-icon style="margin-right:4px;"><Coin /></el-icon>现金支付
            </el-radio-button>
          </el-radio-group>
        </div>

        <el-divider />

        <!-- 优惠券 -->
        <div class="section" v-if="myCoupons.length">
          <h3>优惠券</h3>
          <el-select v-model="selectedCouponId" placeholder="选择优惠券（可选）" clearable style="width:320px;">
            <el-option v-for="c in myCoupons" :key="c.id" :value="c.id" :label="couponLabel(c)" />
          </el-select>
          <div v-if="discount > 0" class="coupon-discount">
            已优惠 <span class="price">-&yen;{{ discount.toFixed(2) }}</span>
          </div>
        </div>

        <el-divider v-if="myCoupons.length" />

        <!-- 金额明细 -->
        <div class="section price-summary">
          <div class="price-row">
            <span>商品总额</span>
            <span>&yen;{{ totalAmount.toFixed(2) }}</span>
          </div>
          <div class="price-row discount">
            <span>优惠</span>
            <span>-&yen;{{ discount.toFixed(2) }}</span>
          </div>
          <div class="price-row total">
            <span>实付金额</span>
            <span class="price pay-amount">&yen;{{ payAmount.toFixed(2) }}</span>
          </div>
        </div>

        <!-- 提交按钮 -->
        <div class="submit-bar">
          <div class="submit-info">
            共 <strong>{{ orderItems.reduce((s, i) => s + i.quantity, 0) }}</strong> 件商品，
            应付金额：<strong class="price" style="font-size:22px;">&yen;{{ payAmount.toFixed(2) }}</strong>
          </div>
          <el-button type="danger" size="large" :loading="submitting" @click="handleSubmit">
            提交订单
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Picture, CircleCheckFilled, ChatDotRound, Money, Coin } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import Navbar from '@/components/Navbar.vue'
import { getAddresses } from '@/api/address'
import { getProductDetail } from '@/api/product'
import { createOrder } from '@/api/order'
import { pay } from '@/api/payment'
import { getLeaderList } from '@/api/leader'
import { createGroup, getProductGroups } from '@/api/group'
import { getMyCoupons } from '@/api/coupon'
import { useCartStore } from '@/stores/cart'

const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()

const addresses = ref([])
const selectedAddress = ref(null)
const selectedAddressData = ref(null)
const leaders = ref([])
const selectedLeader = ref(null)
const orderItems = ref([])
const payType = ref('wechat')
const remark = ref('')
const submitting = ref(false)
const myCoupons = ref([])
const selectedCouponId = ref(null)

const totalAmount = computed(() => orderItems.value.reduce((s, i) => s + i.price * i.quantity, 0))
const discount = computed(() => {
  if (!selectedCouponId.value) return 0
  const c = myCoupons.value.find(c => c.id === selectedCouponId.value)
  if (!c) return 0
  if (c.type === 1) return Number(c.discountAmount) || 0
  if (c.type === 2 && c.discountRate) return totalAmount.value * (1 - c.discountRate)
  return 0
})
const payAmount = computed(() => Math.max(0, totalAmount.value - discount.value))

async function loadAddresses() {
  try {
    const res = await getAddresses()
    addresses.value = res || []
    const def = addresses.value.find(a => a.isDefault)
    if (def) {
      selectAddress(def)
    } else if (addresses.value.length) {
      selectAddress(addresses.value[0])
    }
  } catch {
    addresses.value = []
  }
}

function selectAddress(addr) {
  selectedAddress.value = addr.id
  selectedAddressData.value = addr
  matchLeaders(addr)
}

async function loadLeaders() {
  try {
    const res = await getLeaderList()
    leaders.value = res || []
  } catch {
    leaders.value = []
  }
}

function matchLeaders(addr) {
  if (!leaders.value.length) return
  // 尝试按城市/区域就近匹配
  const city = (addr.city || '').replace(/市$/, '')
  const district = addr.district || ''
  leaders.value.forEach(l => {
    const text = (l.communityName || '') + (l.address || '')
    l._match = (city && text.includes(city)) || (district && text.includes(district))
  })
  // 按匹配优先排序
  leaders.value.sort((a, b) => (b._match ? 1 : 0) - (a._match ? 1 : 0))
  // 自动选中第一个就近匹配的
  const matched = leaders.value.find(l => l._match)
  if (matched) {
    selectedLeader.value = matched.userId
  } else if (leaders.value.length) {
    selectedLeader.value = leaders.value[0].userId
  }
}

async function loadMyCoupons() {
  try {
    const res = await getMyCoupons({ status: 0 })
    myCoupons.value = (res || []).filter(c => {
      if (c.endTime && new Date(c.endTime) < new Date()) return false
      if (c.minAmount && totalAmount.value < c.minAmount) return false
      return true
    })
    // 自动选中最优惠的
    if (myCoupons.value.length) {
      let best = null, bestDiscount = 0
      for (const c of myCoupons.value) {
        let d = 0
        if (c.type === 1) d = Number(c.discountAmount) || 0
        else if (c.type === 2 && c.discountRate) d = totalAmount.value * (1 - c.discountRate)
        if (d > bestDiscount) { bestDiscount = d; best = c }
      }
      if (best) selectedCouponId.value = best.id
    }
  } catch {}
}

async function loadOrderItems() {
  if (route.query.cartIds) {
    try {
      await cartStore.fetchCart()
      const ids = route.query.cartIds.split(',').map(Number)
      orderItems.value = cartStore.cartItems
        .filter(i => ids.includes(i.id))
        .map(i => ({
          productId: i.productId,
          productName: i.productName || i.name,
          productImage: i.productImage || i.mainImage,
          price: i.price,
          quantity: i.quantity,
          cartId: i.id
        }))
    } catch {
      orderItems.value = []
    }
    return
  }

  if (route.query.productId) {
    try {
      const product = await getProductDetail(route.query.productId)
      orderItems.value = [{
        productId: product.id,
        productName: product.name,
        productImage: product.mainImage || product.image,
        price: product.groupPrice || product.price,
        quantity: Number(route.query.quantity) || 1
      }]
    } catch {
      ElMessage.error('商品信息加载失败')
    }
  }
}

async function handleSubmit() {
  if (!selectedAddress.value) {
    ElMessage.warning('请选择收货地址')
    return
  }
  if (!orderItems.value.length) {
    ElMessage.warning('没有要结算的商品')
    return
  }
  submitting.value = true
  try {
    // 拼团下单
    if (route.query.groupBuy === '1') {
      const productId = Number(route.query.productId) || orderItems.value[0]?.productId
      if (!productId) {
        ElMessage.error('商品信息异常')
        submitting.value = false
        return
      }
      // 获取该商品的拼团活动
      let activityId = route.query.activityId ? Number(route.query.activityId) : null
      if (!activityId) {
        try {
          const groups = await getProductGroups(productId)
          if (groups && groups.length > 0) {
            activityId = groups[0].activityId
          }
        } catch {}
      }
      if (!activityId) {
        // 没有进行中的拼团，创建新团需要活动ID
        ElMessage.error('暂无拼团活动')
        submitting.value = false
        return
      }
      const groupResult = await createGroup({
        activityId,
        productId,
        quantity: orderItems.value[0]?.quantity || 1,
        addressId: selectedAddress.value,
        leaderId: selectedLeader.value || undefined,
        remark: remark.value || undefined
      })
      ElMessage.success('开团成功！')
      router.push('/group/' + groupResult.id)
      return
    }

    // 普通下单
    const orderData = {
      addressId: selectedAddress.value,
      items: orderItems.value.map(i => ({ productId: i.productId, quantity: i.quantity })),
      cartIds: route.query.cartIds ? route.query.cartIds.split(',').map(Number) : undefined,
      leaderId: selectedLeader.value || undefined,
      payType: payType.value,
      remark: remark.value || undefined,
      couponId: selectedCouponId.value || undefined
    }
    const order = await createOrder(orderData)
    ElMessage.success('订单创建成功')
    try {
      await pay({ orderId: order.id, payType: payType.value })
    } catch {}
    router.push('/order/' + order.id)
  } catch (err) {
    console.error(err)
  } finally {
    submitting.value = false
  }
}

function couponLabel(c) {
  const type = c.type === 1 ? `减${c.discountAmount}元` : `${c.discountRate * 10}折`
  const condition = c.minAmount ? `满${c.minAmount}` : '无门槛'
  return `${c.name}（${condition}${type}）`
}

onMounted(() => {
  loadAddresses()
  loadLeaders()
  loadOrderItems()
  loadMyCoupons()
})
</script>

<style scoped>
.section {
  margin: 20px 0;
}
.section h3 {
  margin-bottom: 14px;
  font-size: 16px;
  color: #333;
}
.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
}
.section-header h3 {
  margin-bottom: 0;
}
.address-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}
.address-card {
  position: relative;
  border: 2px solid #eee;
  border-radius: 8px;
  padding: 14px 18px;
  width: 280px;
  cursor: pointer;
  transition: all 0.2s;
}
.address-card:hover {
  border-color: #409eff;
}
.address-card.active {
  border-color: #409eff;
  background: #f0f7ff;
}
.address-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
}
.address-phone {
  color: #666;
  font-size: 13px;
}
.address-detail {
  color: #666;
  font-size: 13px;
  line-height: 1.5;
}
.address-check {
  position: absolute;
  right: 8px;
  bottom: 8px;
}

/* 团长选择 */
.leader-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}
.leader-card {
  position: relative;
  border: 2px solid #eee;
  border-radius: 8px;
  padding: 14px 18px;
  width: 280px;
  cursor: pointer;
  transition: all 0.2s;
}
.leader-card:hover {
  border-color: #409eff;
}
.leader-card.active {
  border-color: #409eff;
  background: #f0f7ff;
}
.leader-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
}
.leader-info {
  color: #666;
  font-size: 13px;
}
.leader-check {
  position: absolute;
  right: 8px;
  bottom: 8px;
}

.product-list {
  border: 1px solid #f0f0f0;
  border-radius: 8px;
  overflow: hidden;
}
.product-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 14px 16px;
  border-bottom: 1px solid #f5f5f5;
}
.product-item:last-child {
  border-bottom: none;
}
.product-image {
  width: 64px;
  height: 64px;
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
.product-info {
  flex: 1;
  min-width: 0;
}
.product-name {
  font-size: 14px;
  color: #333;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.product-price {
  color: #999;
  font-size: 13px;
  margin-top: 4px;
}
.product-quantity {
  color: #666;
  font-size: 14px;
  flex-shrink: 0;
}
.product-subtotal {
  width: 100px;
  text-align: right;
  font-weight: 500;
  color: #333;
  flex-shrink: 0;
}
.price-summary {
  max-width: 400px;
  margin-left: auto;
}
.price-row {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  font-size: 14px;
  color: #666;
}
.price-row.total {
  border-top: 1px solid #eee;
  margin-top: 8px;
  padding-top: 16px;
  font-size: 16px;
  color: #333;
}
.pay-amount {
  font-size: 22px;
}
.discount {
  color: #67c23a;
}
.coupon-discount {
  margin-top: 8px;
  font-size: 14px;
  color: #67c23a;
}
.submit-bar {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 24px;
  margin-top: 24px;
  padding: 20px 0;
  border-top: 1px solid #f0f0f0;
}
.submit-info {
  font-size: 14px;
  color: #333;
}
</style>
