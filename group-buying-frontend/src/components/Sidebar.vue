<template>
  <div class="sidebar">
    <!-- 管理员菜单 -->
    <div v-if="showMenu('admin')">
      <div class="sidebar-title">管理后台</div>
      <el-menu :default-active="activeMenu" router>
        <el-menu-item index="/admin">
          <el-icon><DataBoard /></el-icon><span>控制台</span>
        </el-menu-item>
        <el-menu-item index="/admin/products">
          <el-icon><Goods /></el-icon><span>商品管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/categories">
          <el-icon><Folder /></el-icon><span>分类管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/orders">
          <el-icon><List /></el-icon><span>订单管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/users">
          <el-icon><User /></el-icon><span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/leaders">
          <el-icon><Avatar /></el-icon><span>团长管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/activities">
          <el-icon><Present /></el-icon><span>营销活动</span>
        </el-menu-item>
        <el-menu-item index="/admin/coupons">
          <el-icon><Ticket /></el-icon><span>优惠券管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/statistics">
          <el-icon><TrendCharts /></el-icon><span>数据统计</span>
        </el-menu-item>
      </el-menu>
    </div>

    <!-- 团长菜单 -->
    <div v-if="showMenu('leader') && isLeaderRoute">
      <div class="sidebar-title">团长中心</div>
      <el-menu :default-active="activeMenu" router>
        <el-menu-item index="/leader">
          <el-icon><HomeFilled /></el-icon><span>首页</span>
        </el-menu-item>
        <el-menu-item index="/leader/orders">
          <el-icon><List /></el-icon><span>订单管理</span>
        </el-menu-item>
        <el-menu-item index="/leader/commission">
          <el-icon><Money /></el-icon><span>佣金管理</span>
        </el-menu-item>
      </el-menu>
    </div>

    <!-- 供应商菜单 -->
    <div v-if="showMenu('supplier') && isSupplierRoute">
      <div class="sidebar-title">供应商中心</div>
      <el-menu :default-active="activeMenu" router>
        <el-menu-item index="/supplier">
          <el-icon><Shop /></el-icon><span>首页</span>
        </el-menu-item>
        <el-menu-item index="/supplier?tab=products">
          <el-icon><Goods /></el-icon><span>商品管理</span>
        </el-menu-item>
        <el-menu-item index="/supplier?tab=inventory">
          <el-icon><Box /></el-icon><span>库存管理</span>
        </el-menu-item>
      </el-menu>
    </div>

    <!-- 普通用户或无角色时显示空侧边栏 -->
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import {
  DataBoard, Goods, Folder, List, User, Avatar, Present,
  TrendCharts, HomeFilled, Money, Shop, Box, Ticket
} from '@element-plus/icons-vue'

const route = useRoute()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)

const isLeaderRoute = computed(() => route.path.startsWith('/leader'))
const isSupplierRoute = computed(() => route.path.startsWith('/supplier'))

function showMenu(type) {
  if (type === 'admin') return userStore.hasRole('ADMIN')
  if (type === 'leader') return userStore.hasRole('LEADER')
  if (type === 'supplier') return userStore.hasRole('SUPPLIER')
  return false
}
</script>

<style scoped>
.sidebar {
  width: 200px;
  min-height: calc(100vh - 60px);
  background: #fff;
  box-shadow: 2px 0 8px rgba(0,0,0,0.06);
  flex-shrink: 0;
}
.sidebar-title {
  padding: 16px 20px 8px;
  font-size: 13px;
  font-weight: bold;
  color: #909399;
  letter-spacing: 1px;
}
.sidebar .el-menu {
  border-right: none;
}
</style>
