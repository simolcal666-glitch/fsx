<template>
  <router-view />
</template>

<script setup>
import { onMounted } from 'vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

// 应用加载时刷新用户信息，确保角色变更（如团长审批通过）能及时反映
onMounted(() => {
  if (userStore.isLoggedIn) {
    userStore.fetchUserInfo().catch(() => {})
  }
})
</script>
