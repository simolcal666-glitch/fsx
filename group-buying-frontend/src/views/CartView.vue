<template>
  <div>
    <Navbar />
    <div class="container page-container">
      <div class="card">
        <h2>我的购物车</h2>

        <!-- 有商品时 -->
        <div v-if="cartStore.cartItems.length" class="cart-content">
          <div class="select-all-row">
            <el-checkbox v-model="selectAll" @change="handleSelectAll">全选</el-checkbox>
            <span class="cart-count">共 {{ cartStore.cartItems.length }} 件商品</span>
          </div>

          <div class="cart-list">
            <div v-for="item in cartStore.cartItems" :key="item.id" class="cart-item">
              <el-checkbox v-model="item.selected" class="item-check" />
              <div class="item-image" @click="$router.push('/product/' + item.productId)">
                <el-image :src="item.productImage || item.mainImage" fit="cover" style="width:100%;height:100%;">
                  <template #error>
                    <div class="img-placeholder"><el-icon :size="30"><Picture /></el-icon></div>
                  </template>
                </el-image>
              </div>
              <div class="item-info">
                <div class="item-name" @click="$router.push('/product/' + item.productId)">
                  {{ item.productName || item.name }}
                </div>
                <div class="item-price">&yen;{{ item.price }}</div>
              </div>
              <div class="item-quantity">
                <el-input-number
                  v-model="item.quantity"
                  :min="1"
                  :max="item.stock || 999"
                  size="small"
                  @change="v => handleQuantityChange(item, v)"
                />
              </div>
              <div class="item-subtotal">&yen;{{ (item.price * item.quantity).toFixed(2) }}</div>
              <el-button type="danger" link @click="handleRemove(item.id)">
                <el-icon><Delete /></el-icon>
                删除
              </el-button>
            </div>
          </div>
        </div>

        <!-- 空购物车 -->
        <div v-else class="empty-cart">
          <el-empty description="购物车还是空的">
            <el-button type="primary" @click="$router.push('/')">去逛逛</el-button>
          </el-empty>
        </div>
      </div>

      <!-- 底部结算栏 -->
      <div v-if="cartStore.cartItems.length" class="settle-bar">
        <div class="settle-bar-inner">
          <div class="settle-info">
            <el-checkbox v-model="selectAll" @change="handleSelectAll">全选</el-checkbox>
            <el-button type="danger" link @click="handleClearCart">清空购物车</el-button>
          </div>
          <div class="settle-right">
            <span class="settle-text">
              已选 <strong class="price">{{ selectedCount }}</strong> 件，
              合计 <strong class="price settle-total">&yen;{{ selectedTotal.toFixed(2) }}</strong>
            </span>
            <el-button
              type="danger"
              size="large"
              :disabled="!selectedCount"
              @click="handleCheckout"
            >
              去结算
            </el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Picture, Delete } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import Navbar from '@/components/Navbar.vue'
import { useCartStore } from '@/stores/cart'

const router = useRouter()
const cartStore = useCartStore()

const selectAll = computed({
  get() {
    return cartStore.cartItems.length > 0 && cartStore.cartItems.every(item => item.selected)
  },
  set(val) {
    cartStore.cartItems.forEach(item => { item.selected = val })
  }
})

const selectedItems = computed(() => cartStore.cartItems.filter(item => item.selected))
const selectedCount = computed(() => selectedItems.value.reduce((sum, item) => sum + item.quantity, 0))
const selectedTotal = computed(() => selectedItems.value.reduce((sum, item) => sum + item.price * item.quantity, 0))

function handleSelectAll(val) {
  cartStore.cartItems.forEach(item => { item.selected = val })
}

async function handleQuantityChange(item, val) {
  try {
    await cartStore.updateItem(item.id, { quantity: val })
  } catch (err) {
    console.error(err)
  }
}

async function handleRemove(id) {
  try {
    await ElMessageBox.confirm('确定要从购物车中删除该商品吗？', '提示', { type: 'warning' })
    await cartStore.removeItem(id)
    ElMessage.success('已删除')
  } catch {}
}

async function handleClearCart() {
  try {
    await ElMessageBox.confirm('确定要清空购物车吗？', '提示', { type: 'warning' })
    await cartStore.clearCart()
    ElMessage.success('购物车已清空')
  } catch {}
}

function handleCheckout() {
  if (!selectedItems.value.length) {
    ElMessage.warning('请选择要结算的商品')
    return
  }
  const ids = selectedItems.value.map(i => i.id).join(',')
  router.push({ path: '/order/confirm', query: { cartIds: ids } })
}

onMounted(() => {
  cartStore.fetchCart().catch(() => {})
})
</script>

<style scoped>
.cart-content {
  margin-top: 16px;
}
.select-all-row {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}
.cart-count {
  color: #999;
  font-size: 13px;
}
.cart-list {
  margin-top: 8px;
}
.cart-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 0;
  border-bottom: 1px solid #f5f5f5;
}
.cart-item:last-child {
  border-bottom: none;
}
.item-check {
  flex-shrink: 0;
}
.item-image {
  width: 80px;
  height: 80px;
  flex-shrink: 0;
  border-radius: 8px;
  overflow: hidden;
  background: #f5f5f5;
  cursor: pointer;
}
.img-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  color: #ccc;
}
.item-info {
  flex: 1;
  min-width: 0;
}
.item-name {
  font-size: 14px;
  color: #333;
  cursor: pointer;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.5;
}
.item-name:hover {
  color: #409eff;
}
.item-price {
  color: #999;
  font-size: 13px;
  margin-top: 8px;
}
.item-quantity {
  flex-shrink: 0;
}
.item-subtotal {
  flex-shrink: 0;
  width: 100px;
  text-align: right;
  font-weight: 500;
  font-size: 15px;
  color: #f56c6c;
}
.empty-cart {
  padding: 40px 0;
}
.settle-bar {
  position: sticky;
  bottom: 0;
  margin-top: 16px;
}
.settle-bar-inner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  border-radius: 8px;
  padding: 16px 24px;
  box-shadow: 0 -2px 12px rgba(0, 0, 0, 0.08);
}
.settle-info {
  display: flex;
  align-items: center;
  gap: 16px;
}
.settle-right {
  display: flex;
  align-items: center;
  gap: 20px;
}
.settle-text {
  font-size: 15px;
  color: #333;
}
.settle-total {
  font-size: 22px;
  color: #f56c6c;
}
</style>
