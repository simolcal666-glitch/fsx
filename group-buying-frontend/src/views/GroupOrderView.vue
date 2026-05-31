<template>
  <div>
    <Navbar />
    <div class="container page-container" v-if="group">
      <!-- 拼团状态卡片 -->
      <div class="card group-status-card">
        <div class="status-banner" :class="'status-' + group.status">
          <div class="status-icon">
            <el-icon v-if="group.status === 0" :size="48"><Timer /></el-icon>
            <el-icon v-if="group.status === 1" :size="48"><CircleCheck /></el-icon>
            <el-icon v-if="group.status === 2" :size="48"><CircleClose /></el-icon>
          </div>
          <div class="status-text">
            <h2 v-if="group.status === 0">拼团进行中</h2>
            <h2 v-if="group.status === 1">拼团成功</h2>
            <h2 v-if="group.status === 2">拼团失败</h2>
            <p v-if="group.status === 0">还差 {{ group.targetCount - group.currentCount }} 人成团，快邀请好友加入吧！</p>
            <p v-if="group.status === 1">恭喜！已成功成团，商品将尽快发货。</p>
            <p v-if="group.status === 2">拼团未在规定时间内满员，款项已退回。</p>
          </div>
        </div>

        <!-- 进度条 -->
        <div style="margin: 20px 0;">
          <GroupProgress
            :current="group.currentCount"
            :target="group.targetCount"
            :expire-time="group.expireTime"
            :status="group.status"
          />
        </div>

        <!-- 成员列表 -->
        <div class="members-section">
          <h3 class="section-title">拼团成员 ({{ group.members?.length || 0 }}/{{ group.targetCount }})</h3>
          <div class="member-list">
            <div v-for="(member, idx) in group.members" :key="idx" class="member-item">
              <el-avatar :size="48" :src="member.avatar" :icon="UserFilled" />
              <div class="member-info">
                <span class="member-name">{{ member.nickname || '用户' + member.userId }}</span>
                <span v-if="member.userId === group.creatorId" class="creator-tag">团长</span>
              </div>
            </div>
            <!-- 占位 -->
            <div v-for="i in Math.max(0, group.targetCount - (group.members?.length || 0))" :key="'empty-' + i" class="member-item empty">
              <el-avatar :size="48" :icon="QuestionFilled" />
              <span class="member-name">等待加入</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 商品信息 -->
      <div class="card mt-20">
        <h3 class="section-title">拼团商品</h3>
        <div class="product-card" @click="$router.push('/product/' + group.productId)">
          <el-image :src="group.productImage" fit="cover" class="product-img">
            <template #error>
              <div class="img-placeholder"><el-icon :size="30"><Picture /></el-icon></div>
            </template>
          </el-image>
          <div class="product-info">
            <div class="product-name">{{ group.productName }}</div>
            <div class="product-price">
              <span class="group-price">&yen;{{ group.activityPrice || group.groupPrice }}</span>
              <span class="target-count">{{ group.targetCount }}人成团</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 操作区域 -->
      <div class="card mt-20" v-if="group.status === 0">
        <!-- 未参团：显示参团按钮 -->
        <div v-if="!hasJoined" class="join-section">
          <h3 class="section-title">参与拼团</h3>
          <el-form label-position="top">
            <el-form-item label="收货地址">
              <el-select v-model="selectedAddress" placeholder="请选择收货地址" style="width:100%;">
                <el-option v-for="addr in addresses" :key="addr.id" :label="addr.receiverName + ' - ' + addr.receiverPhone + ' ' + addr.province + addr.city + addr.district + addr.detailAddress" :value="addr.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="备注">
              <el-input v-model="remark" placeholder="选填" />
            </el-form-item>
          </el-form>
          <el-button type="danger" size="large" style="width:100%;" :loading="joining" @click="handleJoin">
            立即参团
          </el-button>
        </div>

        <!-- 已参团：显示邀请按钮 -->
        <div v-else class="invite-section">
          <p style="text-align:center;color:#67c23a;margin-bottom:16px;">
            <el-icon><CircleCheck /></el-icon> 您已参与此拼团
          </p>
          <el-button type="primary" size="large" style="width:100%;" @click="copyLink">
            邀请好友参团
          </el-button>
        </div>
      </div>
    </div>

    <!-- 加载中 -->
    <div v-else class="container page-container">
      <div class="card" style="text-align:center;padding:60px;">
        <el-icon class="is-loading" :size="40"><Loading /></el-icon>
        <p style="margin-top:16px;color:#999;">加载中...</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Timer, CircleCheck, CircleClose, UserFilled, QuestionFilled, Picture, Loading } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import Navbar from '@/components/Navbar.vue'
import GroupProgress from '@/components/GroupProgress.vue'
import { getGroupDetail, joinGroup } from '@/api/group'
import { getAddresses } from '@/api/address'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const group = ref(null)
const addresses = ref([])
const selectedAddress = ref(null)
const remark = ref('')
const joining = ref(false)

const hasJoined = computed(() => {
  if (!group.value || !userStore.userInfo) return false
  return group.value.members?.some(m => m.userId === userStore.userInfo.id)
})

async function loadGroup() {
  try {
    group.value = await getGroupDetail(route.params.id)
  } catch {
    ElMessage.error('加载拼团信息失败')
  }
}

async function loadAddresses() {
  try {
    addresses.value = await getAddresses() || []
    const defaultAddr = addresses.value.find(a => a.isDefault === 1)
    if (defaultAddr) selectedAddress.value = defaultAddr.id
    else if (addresses.value.length) selectedAddress.value = addresses.value[0].id
  } catch {}
}

async function handleJoin() {
  if (!selectedAddress.value) {
    ElMessage.warning('请选择收货地址')
    return
  }
  joining.value = true
  try {
    await joinGroup(route.params.id, {
      addressId: selectedAddress.value,
      quantity: 1,
      remark: remark.value || undefined
    })
    ElMessage.success('参团成功！')
    loadGroup()
  } catch (err) {
    ElMessage.error(err.message || '参团失败')
  } finally {
    joining.value = false
  }
}

function copyLink() {
  const url = window.location.href
  navigator.clipboard.writeText(url).then(() => {
    ElMessage.success('链接已复制，快分享给好友吧！')
  }).catch(() => {
    ElMessage.info('请手动复制链接：' + url)
  })
}

onMounted(() => {
  loadGroup()
  loadAddresses()
})
</script>

<style scoped>
.group-status-card {
  text-align: center;
}
.status-banner {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 24px 0;
}
.status-banner .status-icon {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}
.status-0 .status-icon {
  background: #fdf6ec;
  color: #e6a23c;
}
.status-1 .status-icon {
  background: #f0f9eb;
  color: #67c23a;
}
.status-2 .status-icon {
  background: #fef0f0;
  color: #f56c6c;
}
.status-banner h2 {
  margin: 0;
  font-size: 22px;
}
.status-banner p {
  margin: 4px 0 0;
  color: #909399;
  font-size: 14px;
}
.section-title {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 16px;
}
.members-section {
  margin-top: 20px;
}
.member-list {
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
  justify-content: center;
}
.member-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  width: 80px;
}
.member-item.empty {
  opacity: 0.4;
}
.member-info {
  display: flex;
  align-items: center;
  gap: 4px;
}
.member-name {
  font-size: 13px;
  color: #606266;
  max-width: 70px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.creator-tag {
  font-size: 11px;
  background: #409eff;
  color: #fff;
  padding: 1px 6px;
  border-radius: 10px;
}
.product-card {
  display: flex;
  gap: 16px;
  cursor: pointer;
  padding: 12px;
  border-radius: 8px;
  transition: background 0.2s;
}
.product-card:hover {
  background: #f5f7fa;
}
.product-img {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  flex-shrink: 0;
}
.img-placeholder {
  width: 80px;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f5;
  color: #ccc;
}
.product-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}
.product-name {
  font-size: 15px;
  color: #333;
  line-height: 1.5;
}
.product-price {
  display: flex;
  align-items: center;
  gap: 12px;
}
.group-price {
  font-size: 20px;
  font-weight: bold;
  color: #f56c6c;
}
.target-count {
  font-size: 13px;
  color: #909399;
}
.join-section {
  max-width: 500px;
  margin: 0 auto;
}
.mt-20 {
  margin-top: 20px;
}
</style>
