<template>
  <div class="product-card" @click="$router.push('/product/' + product.id)">
    <div class="product-img">
      <el-image :src="product.image || product.mainImage" fit="cover" style="width:100%;height:100%;">
        <template #error>
          <div class="img-placeholder"><el-icon :size="40"><Picture /></el-icon></div>
        </template>
      </el-image>
      <div v-if="product.originalPrice" class="discount-tag">
        {{ discountText }}
      </div>
    </div>
    <div class="product-info">
      <h3 class="product-name">{{ product.name }}</h3>
      <div class="price-row">
        <span class="group-price">&yen;{{ product.groupPrice || product.price }}</span>
        <span v-if="product.originalPrice" class="original-price">&yen;{{ product.originalPrice }}</span>
      </div>
      <div class="meta-row">
        <span class="sales">已售 {{ product.sales || 0 }}</span>
      </div>
      <el-button
        type="primary"
        size="small"
        class="add-btn"
        @click.stop="handleAddCart"
      >
        加入购物车
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { Picture } from '@element-plus/icons-vue'
import { useCartStore } from '@/stores/cart'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'

const props = defineProps({
  product: { type: Object, required: true }
})

const cartStore = useCartStore()
const userStore = useUserStore()
const router = useRouter()

const discountText = computed(() => {
  const price = props.product.groupPrice || props.product.price
  if (props.product.originalPrice && price) {
    const discount = (price / props.product.originalPrice * 10).toFixed(1)
    return discount < 10 ? `${discount}折` : ''
  }
  return ''
})

const handleAddCart = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  try {
    await cartStore.addItem({ productId: props.product.id, quantity: 1 })
    ElMessage.success('已加入购物车')
  } catch (err) {
    console.error(err)
  }
}
</script>

<style scoped>
.product-card {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  border: 1px solid #f0f0f0;
}
.product-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}
.product-img {
  position: relative;
  width: 100%;
  height: 200px;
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
.discount-tag {
  position: absolute;
  top: 8px;
  left: 0;
  background: #f56c6c;
  color: #fff;
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 0 4px 4px 0;
}
.product-info {
  padding: 12px;
}
.product-name {
  font-size: 14px;
  line-height: 1.4;
  height: 40px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  color: #333;
  margin: 0 0 8px;
}
.price-row {
  display: flex;
  align-items: baseline;
  gap: 8px;
}
.group-price {
  font-size: 18px;
  font-weight: bold;
  color: #f56c6c;
}
.original-price {
  font-size: 12px;
  color: #999;
  text-decoration: line-through;
}
.meta-row {
  margin-top: 6px;
}
.sales {
  font-size: 12px;
  color: #999;
}
.add-btn {
  width: 100%;
  margin-top: 10px;
}
</style>
