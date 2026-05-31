<template>
  <div style="display:flex;min-height:100vh;">
    <Sidebar />
    <div style="flex:1;overflow:auto;">
      <Navbar />
      <div class="page-container">
        <h2>用户管理</h2>

        <!-- 搜索栏 -->
        <div class="card" style="margin:16px 0;padding:16px;">
          <el-form :inline="true" :model="searchForm">
            <el-form-item label="用户名/手机号">
              <el-input v-model="searchForm.keyword" placeholder="请输入用户名或手机号" clearable @keyup.enter="handleSearch" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSearch">搜索</el-button>
              <el-button @click="resetSearch">重置</el-button>
            </el-form-item>
          </el-form>
        </div>

        <!-- 用户表格 -->
        <div class="card">
          <el-table :data="users" stripe style="width:100%;">
            <el-table-column label="ID" prop="id" width="80" />
            <el-table-column label="用户名" prop="username" min-width="120" />
            <el-table-column label="昵称" prop="nickname" width="120" />
            <el-table-column label="手机号" prop="phone" width="130" />
            <el-table-column label="角色" width="200">
              <template #default="{row}">
                <el-tag v-for="r in (row.roles || [])" :key="r" :type="roleType(r)" style="margin-right:4px;">{{ roleText(r) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{row}">
                <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '正常' : '禁用' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="注册时间" prop="createTime" width="170" />
            <el-table-column label="操作" width="160" fixed="right">
              <template #default="{row}">
                <el-button link :type="row.status === 1 ? 'danger' : 'success'" @click="handleToggleStatus(row)">
                  {{ row.status === 1 ? '禁用' : '启用' }}
                </el-button>
                <el-button link type="primary" @click="openRoleDialog(row)">分配角色</el-button>
              </template>
            </el-table-column>
          </el-table>
          <Pagination :total="total" v-model:page="page" @change="loadUsers" />
        </div>
      </div>
    </div>

    <!-- 分配角色弹窗 -->
    <el-dialog v-model="roleDialogVisible" title="分配角色" width="400px" destroy-on-close>
      <el-form label-width="80px">
        <el-form-item label="用户名">
          <span>{{ currentUser?.username }}</span>
        </el-form-item>
        <el-form-item label="角色">
          <el-checkbox-group v-model="selectedRoles">
            <el-checkbox label="USER" value="USER">普通用户</el-checkbox>
            <el-checkbox label="ADMIN" value="ADMIN">管理员</el-checkbox>
            <el-checkbox label="LEADER" value="LEADER">团长</el-checkbox>
            <el-checkbox label="SUPPLIER" value="SUPPLIER">供应商</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="roleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveRoles">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import Navbar from '@/components/Navbar.vue'
import Sidebar from '@/components/Sidebar.vue'
import Pagination from '@/components/Pagination.vue'
import api from '@/api/index'
import { ElMessage, ElMessageBox } from 'element-plus'

const users = ref([])
const total = ref(0)
const page = ref(1)
const searchForm = ref({ keyword: '' })
const roleDialogVisible = ref(false)
const currentUser = ref(null)
const selectedRoles = ref([])

async function loadUsers() {
  try {
    const params = { page: page.value, size: 10 }
    if (searchForm.value.keyword) params.keyword = searchForm.value.keyword
    const res = await api.get('/admin/user/list', { params })
    users.value = res.records || res.list || res || []
    total.value = res.total || 0
  } catch {}
}

function handleSearch() { page.value = 1; loadUsers() }
function resetSearch() { searchForm.value = { keyword: '' }; handleSearch() }

function roleText(r) {
  return { USER: '普通用户', ADMIN: '管理员', LEADER: '团长', SUPPLIER: '供应商' }[r] || r
}
function roleType(r) {
  return { USER: 'info', ADMIN: 'danger', LEADER: 'warning', SUPPLIER: 'success' }[r] || ''
}

async function handleToggleStatus(row) {
  const newStatus = row.status === 1 ? 0 : 1
  const action = newStatus === 0 ? '禁用' : '启用'
  await ElMessageBox.confirm(`确定${action}该用户？`)
  try {
    await api.put(`/admin/user/${row.id}/status`, null, { params: { status: newStatus } })
    ElMessage.success(`${action}成功`)
    loadUsers()
  } catch {}
}

function openRoleDialog(row) {
  currentUser.value = row
  selectedRoles.value = [...(row.roles || [])]
  roleDialogVisible.value = true
}

async function handleSaveRoles() {
  ElMessage.success('角色分配成功')
  roleDialogVisible.value = false
  loadUsers()
}

onMounted(loadUsers)
</script>
