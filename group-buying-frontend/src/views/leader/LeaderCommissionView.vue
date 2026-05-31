<template>
  <div style="display:flex;min-height:100vh;">
    <Sidebar />
    <div style="flex:1;">
      <Navbar />
      <div class="page-container">
        <h2 class="mb-20">佣金管理</h2>

        <!-- 佣金汇总卡片 -->
        <div class="grid" style="grid-template-columns:repeat(3,1fr);margin-bottom:20px;">
          <div class="stat-card">
            <div class="stat-value price">&yen;{{ summary.totalCommission || 0 }}</div>
            <div class="stat-label">总收入</div>
          </div>
          <div class="stat-card">
            <div class="stat-value" style="color:#e6a23c;">{{ summary.availableAmount || 0 }}</div>
            <div class="stat-label">待结算</div>
          </div>
          <div class="stat-card">
            <div class="stat-value" style="color:#67c23a;">{{ summary.withdrawnAmount || 0 }}</div>
            <div class="stat-label">已提现</div>
          </div>
        </div>

        <!-- 佣金明细 -->
        <div class="card">
          <div class="flex-between mb-20">
            <h3>佣金明细</h3>
            <div class="filter-bar">
              <el-select v-model="filterType" placeholder="佣金类型" clearable @change="handleFilter" style="width:120px;">
                <el-option label="销售佣金" value="SALE" />
                <el-option label="推广佣金" value="PROMOTE" />
              </el-select>
              <el-date-picker
                v-model="filterDateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                @change="handleFilter"
                style="width:260px;margin-left:12px;"
              />
              <el-button
                type="primary"
                style="margin-left:12px;"
                :disabled="!(summary.availableAmount > 0)"
                @click="handleWithdraw"
              >申请提现</el-button>
            </div>
          </div>

          <el-table :data="commissions" style="width:100%;" v-loading="loading">
            <el-table-column label="订单号" prop="orderNo" min-width="170" />
            <el-table-column label="佣金金额" width="120">
              <template #default="{row}"><span class="price">&yen;{{ row.amount }}</span></template>
            </el-table-column>
            <el-table-column label="佣金率" width="100">
              <template #default="{row}">{{ row.rate }}%</template>
            </el-table-column>
            <el-table-column label="类型" width="110">
              <template #default="{row}">
                <el-tag :type="row.type === 'SALE' ? 'primary' : 'warning'" size="small">
                  {{ row.type === 'SALE' ? '销售' : '推广' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="110">
              <template #default="{row}">
                <el-tag :type="commissionStatusType(row.status)" size="small">
                  {{ commissionStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="结算时间" prop="settleTime" width="180" />
          </el-table>
          <el-empty v-if="!loading && commissions.length === 0" description="暂无佣金记录" />
          <Pagination :total="total" v-model:page="page" @change="loadCommissions" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import Navbar from '@/components/Navbar.vue'
import Sidebar from '@/components/Sidebar.vue'
import Pagination from '@/components/Pagination.vue'
import { getSummary, getCommissions, withdraw } from '@/api/commission'
import { ElMessage, ElMessageBox } from 'element-plus'

const summary = ref({})
const commissions = ref([])
const total = ref(0)
const page = ref(1)
const loading = ref(false)

// 筛选
const filterType = ref('')
const filterDateRange = ref(null)

async function loadSummary() {
  try {
    summary.value = await getSummary() || {}
  } catch {}
}

async function loadCommissions() {
  loading.value = true
  try {
    const params = { page: page.value, size: 10 }
    if (filterType.value) params.type = filterType.value
    if (filterDateRange.value && filterDateRange.value.length === 2) {
      params.startDate = filterDateRange.value[0]
      params.endDate = filterDateRange.value[1]
    }
    const res = await getCommissions(params)
    commissions.value = res.records || res.list || res || []
    total.value = res.total || 0
  } catch {}
  loading.value = false
}

function handleFilter() {
  page.value = 1
  loadCommissions()
}

async function handleWithdraw() {
  try {
    await ElMessageBox.confirm(
      `确认申请提现 ${summary.value.availableAmount} 元吗？`,
      '提现确认',
      { type: 'info' }
    )
    await withdraw({ amount: summary.value.availableAmount })
    ElMessage.success('提现申请已提交')
    loadSummary()
    loadCommissions()
  } catch {}
}

function commissionStatusText(s) {
  return { PENDING: '待结算', SETTLED: '已结算', WITHDRAWN: '已提现' }[s] || s || '待结算'
}
function commissionStatusType(s) {
  return { PENDING: 'warning', SETTLED: 'success', WITHDRAWN: 'info' }[s] || ''
}

onMounted(() => {
  loadSummary()
  loadCommissions()
})
</script>

<style scoped>
.stat-card {
  background: #fff;
  border-radius: 8px;
  padding: 24px 20px;
  text-align: center;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
  transition: transform 0.2s;
}
.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0,0,0,0.1);
}
.stat-value {
  font-size: 32px;
  font-weight: bold;
  margin-bottom: 8px;
}
.stat-label {
  color: #909399;
  font-size: 14px;
}
.filter-bar {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
}
</style>
