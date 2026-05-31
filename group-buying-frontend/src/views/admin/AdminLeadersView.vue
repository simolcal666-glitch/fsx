<template>
  <div style="display:flex;min-height:100vh;">
    <Sidebar />
    <div style="flex:1;overflow:auto;">
      <Navbar />
      <div class="page-container">
        <h2>团长管理</h2>

        <!-- 状态Tab -->
        <el-tabs v-model="activeTab" @tab-change="handleTabChange" style="margin:16px 0;">
          <el-tab-pane label="全部" name="ALL" />
          <el-tab-pane label="待审核" :name="0" />
          <el-tab-pane label="已通过" :name="1" />
          <el-tab-pane label="已拒绝" :name="2" />
        </el-tabs>

        <!-- 团长申请列表 -->
        <div class="card">
          <el-table :data="leaders" stripe style="width:100%;">
            <el-table-column label="用户" min-width="120">
              <template #default="{row}">{{ row.nickname || row.username }}</template>
            </el-table-column>
            <el-table-column label="真实姓名" prop="realName" width="100" />
            <el-table-column label="手机号" prop="phone" width="130" />
            <el-table-column label="申请理由" prop="reason" min-width="200" show-overflow-tooltip />
            <el-table-column label="申请时间" prop="applyTime" width="170" />
            <el-table-column label="状态" width="100">
              <template #default="{row}">
                <el-tag :type="row.status===1?'success':row.status===0?'warning':'danger'">
                  {{ row.status===1?'已通过':row.status===0?'待审核':'已拒绝' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180" fixed="right">
              <template #default="{row}">
                <template v-if="row.status===0">
                  <el-button type="success" size="small" @click="handleApprove(row.id)">通过</el-button>
                  <el-button type="danger" size="small" @click="openRejectDialog(row.id)">拒绝</el-button>
                </template>
                <span v-else-if="row.status===1" style="font-size:12px;color:#999;">
                  门店：{{ row.storeName || '-' }}
                </span>
              </template>
            </el-table-column>
          </el-table>
          <Pagination :total="total" v-model:page="page" @change="loadLeaders" />
        </div>

        <!-- 已通过团长信息展示（额外卡片） -->
        <div v-if="activeTab === 1 && approvedLeaders.length > 0" class="card" style="margin-top:16px;">
          <h3>已通过团长详情</h3>
          <el-table :data="approvedLeaders" stripe style="width:100%;margin-top:12px;">
            <el-table-column label="团长" min-width="120">
              <template #default="{row}">{{ row.nickname || row.username }}</template>
            </el-table-column>
            <el-table-column label="真实姓名" prop="realName" width="100" />
            <el-table-column label="手机号" prop="phone" width="130" />
            <el-table-column label="门店名称" prop="storeName" width="150" />
            <el-table-column label="地址" prop="address" min-width="200" show-overflow-tooltip />
            <el-table-column label="佣金率" width="100">
              <template #default="{row}">{{ row.commissionRate ? (row.commissionRate * 100).toFixed(1) + '%' : '-' }}</template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </div>

    <!-- 拒绝理由弹窗 -->
    <el-dialog v-model="rejectDialogVisible" title="拒绝理由" width="400px">
      <el-input v-model="rejectReason" type="textarea" :rows="4" placeholder="请输入拒绝理由" />
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="handleReject">确认拒绝</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import Navbar from '@/components/Navbar.vue'
import Sidebar from '@/components/Sidebar.vue'
import Pagination from '@/components/Pagination.vue'
import api from '@/api/index'
import { ElMessage, ElMessageBox } from 'element-plus'

const leaders = ref([])
const total = ref(0)
const page = ref(1)
const activeTab = ref('ALL')
const rejectDialogVisible = ref(false)
const rejectReason = ref('')
const rejectTargetId = ref(null)

const approvedLeaders = computed(() => leaders.value.filter(l => l.status === 1))

async function loadLeaders() {
  try {
    const params = { page: page.value, size: 10 }
    if (activeTab.value !== 'ALL') params.status = Number(activeTab.value)
    const res = await api.get('/admin/leader/list', { params })
    leaders.value = res.records || res.list || res || []
    total.value = res.total || 0
  } catch {}
}

function handleTabChange() {
  page.value = 1
  loadLeaders()
}

async function handleApprove(id) {
  await ElMessageBox.confirm('确定通过该团长申请？')
  try {
    await api.put('/admin/leader/audit/' + id, null, { params: { status: 1 } })
    ElMessage.success('已通过')
    loadLeaders()
  } catch {}
}

function openRejectDialog(id) {
  rejectTargetId.value = id
  rejectReason.value = ''
  rejectDialogVisible.value = true
}

async function handleReject() {
  if (!rejectReason.value.trim()) {
    ElMessage.warning('请输入拒绝理由')
    return
  }
  try {
    await api.put('/admin/leader/audit/' + rejectTargetId.value, null, { params: { status: 2, rejectReason: rejectReason.value } })
    ElMessage.success('已拒绝')
    rejectDialogVisible.value = false
    loadLeaders()
  } catch {}
}

onMounted(loadLeaders)
</script>
