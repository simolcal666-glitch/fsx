import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import * as cartApi from '@/api/cart'

export const useCartStore = defineStore('cart', () => {
  const cartItems = ref([])

  const cartCount = computed(() => cartItems.value.reduce((sum, item) => sum + item.quantity, 0))
  const cartTotal = computed(() => cartItems.value.reduce((sum, item) => sum + item.price * item.quantity, 0))

  async function fetchCart() {
    const res = await cartApi.getCart()
    cartItems.value = res.items || res || []
  }

  async function addItem(data) {
    await cartApi.addToCart(data)
    await fetchCart()
  }

  async function updateItem(id, data) {
    await cartApi.updateQuantity(id, data)
    await fetchCart()
  }

  async function removeItem(id) {
    await cartApi.removeFromCart(id)
    await fetchCart()
  }

  async function clearCart() {
    await cartApi.clearCart()
    cartItems.value = []
  }

  return { cartItems, cartCount, cartTotal, fetchCart, addItem, updateItem, removeItem, clearCart }
})
