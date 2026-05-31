<template>
  <div>
    <Navbar />
    <div class="container page-container">
      <div class="profile-layout">
        <!-- 左侧：个人信息 -->
        <div class="profile-card card">
          <div class="profile-header">
            <el-avatar :size="80" :icon="UserFilled" />
            <div class="profile-name">
              <h3>{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</h3>
              <div class="profile-roles">
                <el-tag
                  v-for="role in userStore.userInfo?.roles"
                  :key="role"
                  size="small"
                  type="info"
                >{{ roleText(role) }}</el-tag>
              </div>
            </div>
          </div>

          <el-descriptions :column="1" border style="margin-top:20px;">
            <el-descriptions-item label="用户名">{{ userStore.userInfo?.username }}</el-descriptions-item>
            <el-descriptions-item label="昵称">{{ userStore.userInfo?.nickname || '未设置' }}</el-descriptions-item>
            <el-descriptions-item label="手机号">{{ userStore.userInfo?.phone || '未绑定' }}</el-descriptions-item>
            <el-descriptions-item label="邮箱">{{ userStore.userInfo?.email || '未绑定' }}</el-descriptions-item>
          </el-descriptions>

          <div style="margin-top:20px;display:flex;gap:12px;flex-wrap:wrap;">
            <el-button type="primary" @click="showEditDialog = true">
              <el-icon style="margin-right:4px;"><Edit /></el-icon>修改信息
            </el-button>
            <el-button @click="showPwdDialog = true">
              <el-icon style="margin-right:4px;"><Lock /></el-icon>修改密码
            </el-button>
            <el-button v-if="!userStore.hasRole('LEADER')" type="warning" @click="handleApplyLeader">
              申请成为团长
            </el-button>
          </div>
        </div>

        <!-- 右侧：快捷入口 -->
        <div class="profile-quick card">
          <h3 style="margin-bottom:16px;">快捷入口</h3>
          <div class="quick-grid">
            <div class="quick-item" @click="$router.push('/order')">
              <el-icon :size="28" color="#409eff"><List /></el-icon>
              <span>我的订单</span>
            </div>
            <div class="quick-item" @click="$router.push('/address')">
              <el-icon :size="28" color="#67c23a"><Location /></el-icon>
              <span>收货地址</span>
            </div>
            <div class="quick-item" @click="$router.push('/cart')">
              <el-icon :size="28" color="#e6a23c"><ShoppingCart /></el-icon>
              <span>购物车</span>
            </div>
            <div v-if="userStore.hasRole('LEADER')" class="quick-item" @click="$router.push('/leader')">
              <el-icon :size="28" color="#f56c6c"><UserFilled /></el-icon>
              <span>团长中心</span>
            </div>
          </div>

          <!-- 订单状态快捷 -->
          <div class="order-status-bar">
            <div class="status-item" @click="$router.push({ path: '/order', query: { status: 0 } })">
              <el-badge :value="0" :hidden="true">
                <el-icon :size="22"><Wallet /></el-icon>
              </el-badge>
              <span>待支付</span>
            </div>
            <div class="status-item" @click="$router.push({ path: '/order', query: { status: 3 } })">
              <el-badge :value="0" :hidden="true">
                <el-icon :size="22"><Van /></el-icon>
              </el-badge>
              <span>待收货</span>
            </div>
            <div class="status-item" @click="$router.push({ path: '/order', query: { status: 5 } })">
              <el-badge :value="0" :hidden="true">
                <el-icon :size="22"><CircleCheck /></el-icon>
              </el-badge>
              <span>已完成</span>
            </div>
            <div class="status-item" @click="$router.push({ path: '/order', query: { status: 6 } })">
              <el-badge :value="0" :hidden="true">
                <el-icon :size="22"><CircleClose /></el-icon>
              </el-badge>
              <span>已取消</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 修改信息弹窗 -->
    <el-dialog v-model="showEditDialog" title="修改个人信息" width="420px">
      <el-form ref="editFormRef" :model="editForm" :rules="editRules" label-width="70px">
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="editForm.nickname" placeholder="请输入昵称" maxlength="20" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="editForm.phone" placeholder="请输入手机号" maxlength="11" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="editForm.email" placeholder="请输入邮箱" maxlength="50" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSaveInfo">保存</el-button>
      </template>
    </el-dialog>

    <!-- 修改密码弹窗 -->
    <el-dialog v-model="showPwdDialog" title="修改密码" width="420px">
      <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="80px">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="请输入新密码" />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="pwdForm.confirmPassword" type="password" show-password placeholder="请确认新密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showPwdDialog = false">取消</el-button>
        <el-button type="primary" @click="handleChangePassword">确认</el-button>
      </template>
    </el-dialog>

    <!-- 申请团长弹窗 -->
    <el-dialog v-model="showLeaderDialog" title="申请成为团长" width="500px">
      <el-form ref="leaderFormRef" :model="leaderForm" :rules="leaderRules" label-width="90px">
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="leaderForm.realName" placeholder="请输入真实姓名" maxlength="20" />
        </el-form-item>
        <el-form-item label="身份证号" prop="idCard">
          <el-input v-model="leaderForm.idCard" placeholder="请输入身份证号" maxlength="18" />
        </el-form-item>
        <el-form-item label="社区名称" prop="communityName">
          <el-input v-model="leaderForm.communityName" placeholder="如：XX小区、XX花园" maxlength="50" />
        </el-form-item>
        <el-form-item label="详细地址" prop="address">
          <el-input v-model="leaderForm.address" type="textarea" :rows="2" placeholder="请输入提货点详细地址" maxlength="100" />
        </el-form-item>
        <el-form-item label="申请理由">
          <el-input v-model="leaderForm.reason" type="textarea" :rows="3" placeholder="请简单介绍自己（选填）" maxlength="200" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showLeaderDialog = false">取消</el-button>
        <el-button type="primary" :loading="leaderSubmitting" @click="handleSubmitLeader">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import {
  UserFilled, Edit, Lock, List, Location, ShoppingCart,
  Wallet, Van, CircleCheck, CircleClose
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import Navbar from '@/components/Navbar.vue'
import { useUserStore } from '@/stores/user'
import { applyLeader } from '@/api/leader'
import { changePassword, updateUserInfo } from '@/api/auth'

const userStore = useUserStore()

// 进入个人中心时刷新用户信息，确保角色（如团长审批通过）能及时更新
onMounted(() => {
  userStore.fetchUserInfo().catch(() => {})
})

const showEditDialog = ref(false)
const showPwdDialog = ref(false)
const showLeaderDialog = ref(false)
const editFormRef = ref(null)
const pwdFormRef = ref(null)
const leaderFormRef = ref(null)
const leaderSubmitting = ref(false)

const editForm = ref({
  nickname: userStore.userInfo?.nickname || '',
  phone: userStore.userInfo?.phone || '',
  email: userStore.userInfo?.email || ''
})

const editRules = {
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

const pwdForm = ref({ oldPassword: '', newPassword: '', confirmPassword: '' })

const leaderForm = ref({
  realName: '',
  idCard: '',
  communityName: '',
  address: '',
  reason: ''
})

const leaderRules = {
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  idCard: [
    { required: true, message: '请输入身份证号', trigger: 'blur' },
    { pattern: /^\d{17}[\dXx]$/, message: '请输入正确的身份证号', trigger: 'blur' }
  ],
  communityName: [{ required: true, message: '请输入社区名称', trigger: 'blur' }],
  address: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
}

const validatePwdConfirm = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请确认密码'))
  } else if (value !== pwdForm.value.newPassword) {
    callback(new Error('两次密码输入不一致'))
  } else {
    callback()
  }
}

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validatePwdConfirm, trigger: 'blur' }
  ]
}

function roleText(role) {
  const map = { ADMIN: '管理员', LEADER: '团长', SUPPLIER: '供应商', USER: '用户' }
  return map[role] || role
}

async function handleSaveInfo() {
  try {
    await editFormRef.value.validate()
  } catch {
    return
  }
  try {
    const res = await updateUserInfo(editForm.value)
    userStore.userInfo = { ...userStore.userInfo, ...res }
    localStorage.setItem('userInfo', JSON.stringify(userStore.userInfo))
    ElMessage.success('信息更新成功')
    showEditDialog.value = false
  } catch (err) {
    ElMessage.error(err.message || '更新失败')
  }
}

async function handleChangePassword() {
  try {
    await pwdFormRef.value.validate()
  } catch {
    return
  }
  try {
    await changePassword({ oldPassword: pwdForm.value.oldPassword, newPassword: pwdForm.value.newPassword })
    ElMessage.success('密码修改成功')
    showPwdDialog.value = false
    pwdForm.value = { oldPassword: '', newPassword: '', confirmPassword: '' }
  } catch (err) {
    ElMessage.error(err.message || '密码修改失败')
  }
}

function handleApplyLeader() {
  showLeaderDialog.value = true
}

async function handleSubmitLeader() {
  try {
    await leaderFormRef.value.validate()
  } catch { return }
  leaderSubmitting.value = true
  try {
    await applyLeader(leaderForm.value)
    ElMessage.success('申请已提交，请等待审核')
    showLeaderDialog.value = false
  } catch (err) {
    ElMessage.error(err.message || '申请提交失败')
  } finally {
    leaderSubmitting.value = false
  }
}
</script>

<style scoped>
.profile-layout {
  display: flex;
  gap: 20px;
}
.profile-card {
  flex: 1;
  max-width: 500px;
}
.profile-quick {
  flex: 1;
}
.profile-header {
  display: flex;
  align-items: center;
  gap: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
}
.profile-name h3 {
  margin: 0 0 8px;
  font-size: 20px;
  color: #333;
}
.profile-roles {
  display: flex;
  gap: 6px;
}
.quick-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}
.quick-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 16px 0;
  border-radius: 8px;
  cursor: pointer;
  transition: background 0.2s;
  font-size: 13px;
  color: #666;
}
.quick-item:hover {
  background: #f5f7fa;
}
.order-status-bar {
  display: flex;
  justify-content: space-around;
  padding: 16px 0;
  border-top: 1px solid #f0f0f0;
}
.status-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  color: #666;
  font-size: 12px;
}
.status-item:hover {
  color: #409eff;
}

@media (max-width: 768px) {
  .profile-layout {
    flex-direction: column;
  }
  .profile-card {
    max-width: 100%;
  }
  .quick-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
