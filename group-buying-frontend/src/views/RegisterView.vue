<template>
  <div class="login-page">
    <div class="login-container">
      <div class="brand-side">
        <div class="brand-content">
          <div class="brand-icon">
            <svg viewBox="0 0 48 48" width="48" height="48" fill="none">
              <circle cx="24" cy="24" r="24" fill="rgba(255,255,255,0.2)"/>
              <path d="M14 20l4-8h12l4 8" stroke="#fff" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"/>
              <rect x="12" y="20" width="24" height="16" rx="3" stroke="#fff" stroke-width="2.5"/>
              <path d="M20 28h8" stroke="#fff" stroke-width="2" stroke-linecap="round"/>
              <circle cx="18" cy="36" r="2" fill="#fff"/>
              <circle cx="30" cy="36" r="2" fill="#fff"/>
            </svg>
          </div>
          <h1 class="brand-title">社区团购</h1>
          <p class="brand-slogan">新鲜好物，邻里共享</p>
          <div class="brand-features">
            <div class="feature-item">
              <span class="feature-dot"></span>
              <span>源头直采，品质保障</span>
            </div>
            <div class="feature-item">
              <span class="feature-dot"></span>
              <span>社区拼团，价格实惠</span>
            </div>
            <div class="feature-item">
              <span class="feature-dot"></span>
              <span>团长服务，送货上门</span>
            </div>
          </div>
        </div>
      </div>
      <div class="form-side">
        <div class="form-content">
          <h2 class="form-title">注册账号</h2>
          <p class="form-subtitle">加入社区团购，享受优惠购物</p>
          <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent="handleRegister">
            <el-form-item label="用户名" prop="username">
              <el-input v-model="form.username" prefix-icon="User" placeholder="请输入用户名（3-20个字符）" maxlength="20" size="large" />
            </el-form-item>
            <el-form-item label="昵称" prop="nickname">
              <el-input v-model="form.nickname" placeholder="请输入昵称（选填）" maxlength="20" size="large" />
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入手机号" maxlength="11" size="large" />
            </el-form-item>
            <el-form-item label="密码" prop="password">
              <el-input v-model="form.password" type="password" prefix-icon="Lock" placeholder="请输入密码（6-20个字符）" show-password size="large" />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="form.confirmPassword" type="password" placeholder="请再次输入密码" show-password size="large" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="loading" size="large" class="login-btn" native-type="submit">注 册</el-button>
            </el-form-item>
          </el-form>
          <div class="form-footer">
            已有账号？<router-link to="/login" class="register-link">立即登录</router-link>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)

const form = ref({
  username: '',
  nickname: '',
  phone: '',
  password: '',
  confirmPassword: ''
})

const validateConfirm = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请确认密码'))
  } else if (value !== form.value.password) {
    callback(new Error('两次密码输入不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度为3-20个字符', trigger: 'blur' }
  ],
  nickname: [
    { max: 20, message: '昵称长度不能超过20个字符', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

async function handleRegister() {
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  loading.value = true
  try {
    const data = { ...form.value }
    delete data.confirmPassword
    if (!data.nickname) delete data.nickname
    await userStore.register(data)
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (err) {
    console.error('注册失败', err)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f2f5;
  padding: 24px 0;
}

.login-container {
  display: flex;
  width: 860px;
  min-height: 640px;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 12px 48px rgba(0, 0, 0, 0.12);
}

.brand-side {
  flex: 1;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 48px 40px;
}

.brand-content {
  color: #fff;
  text-align: center;
}

.brand-icon {
  margin-bottom: 20px;
}

.brand-title {
  font-size: 32px;
  font-weight: 700;
  margin: 0 0 8px;
  letter-spacing: 2px;
}

.brand-slogan {
  font-size: 15px;
  opacity: 0.85;
  margin: 0 0 36px;
}

.brand-features {
  text-align: left;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  opacity: 0.9;
}

.feature-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.7);
  flex-shrink: 0;
}

.form-side {
  flex: 1;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
}

.form-content {
  width: 100%;
  max-width: 320px;
}

.form-title {
  font-size: 26px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 6px;
}

.form-subtitle {
  font-size: 14px;
  color: #909399;
  margin: 0 0 24px;
}

.login-btn {
  width: 100%;
  height: 44px;
  font-size: 15px;
  letter-spacing: 4px;
}

.form-footer {
  text-align: center;
  color: #909399;
  font-size: 14px;
  margin-top: 8px;
}

.register-link {
  color: #667eea;
  font-weight: 500;
  text-decoration: none;
}

.register-link:hover {
  color: #764ba2;
}
</style>
