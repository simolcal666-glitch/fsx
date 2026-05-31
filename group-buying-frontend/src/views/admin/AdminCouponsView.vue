<template>
  <div style="display:flex;min-height:100vh;">
    <Sidebar />
    <div style="flex:1;overflow:auto;">
      <Navbar />
      <div class="page-container">
        <div class="flex-between mb-20">
          <h2>优惠券管理</h2>
          <el-button type="primary" @click="openDialog()">新建优惠券</el-button>
        </div>

        <el-table :data="coupons" stripe v-loading="loading">
          <el-table-column label="ID" prop="id" width="60" />
          <el-table-column label="名称" prop="name" min-width="140" />
          <el-table-column label="类型" width="90">
            <template #default="{row}">
              <el-tag :type="row.type === 1 ? 'danger' : 'warning'" size="small">
                {{ row.type === 1 ? '满减券' : '折扣券' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="使用条件" width="120">
            <template #default="{row}">
              {{ row.minAmount ? '满' + row.minAmount : '无门槛' }}
            </template>
          </el-table-column>
          <el-table-column label="优惠值" width="100">
            <template #default="{row}">
              <span v-if="row.type === 1" class="price">&yen;{{ row.discountAmount }}</span>
              <span v-else>{{ row.discountRate * 10 }}折</span>
            </template>
          </el-table-column>
          <el-table-column label="领取/总量" width="100">
            <template #default="{row}">{{ row.usedCount || 0 }} / {{ row.totalCount || '不限' }}</template>
          </el-table-column>
          <el-table-column label="有效期" width="200">
            <template #default="{row}">
              {{ row.startTime ? row.startTime.substring(0,10) : '-' }} ~ {{ row.endTime ? row.endTime.substring(0,10) : '-' }}
            </template>
          </el-table-column>
          <el-table-column label="状态" width="80">
            <template #default="{row}">
              <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
                {{ row.status === 1 ? '启用' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="160" fixed="right">
            <template #default="{row}">
              <el-button type="primary" link size="small" @click="openDialog(row)">编辑</el-button>
              <el-popconfirm title="确定删除？" @confirm="handleDelete(row.id)">
                <template #reference>
                  <el-button type="danger" link size="small">删除</el-button>
                </template>
              </el-popconfirm>
            </template>
          </el-table-column>
        </el-table>

        <Pagination :total="total" v-model:page="page" @change="loadCoupons" />

        <!-- 新建/编辑弹窗 -->
        <el-dialog v-model="dialogVisible" :title="editId ? '编辑优惠券' : '新建优惠券'" width="500px">
          <el-form :model="form" label-width="90px">
            <el-form-item label="名称" required>
              <el-input v-model="form.name" placeholder="如：新人专享券" />
            </el-form-item>
            <el-form-item label="类型" required>
              <el-radio-group v-model="form.type">
                <el-radio :value="1">满减券</el-radio>
                <el-radio :value="2">折扣券</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="使用门槛">
              <el-input-number v-model="form.minAmount" :min="0" :precision="2" placeholder="0为无门槛" />
            </el-form-item>
            <el-form-item v-if="form.type === 1" label="减免金额" required>
              <el-input-number v-model="form.discountAmount" :min="0.01" :precision="2" />
            </el-form-item>
            <el-form-item v-if="form.type === 2" label="折扣率" required>
              <el-input-number v-model="form.discountRate" :min="0.01" :max="0.99" :precision="2" :step="0.05" />
              <span style="margin-left:8px;color:#999;">如0.85表示85折</span>
            </el-form-item>
            <el-form-item label="发行总量">
              <el-input-number v-model="form.totalCount" :min="1" />
            </el-form-item>
            <el-form-item label="有效期">
              <el-date-picker v-model="form.dateRange" type="daterange" range-separator="至" start-placeholder="开始" end-placeholder="结束" />
            </el-form-item>
            <el-form-item label="状态">
              <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
            </el-form-item>
          </el-form>
          <template #footer>
            <el-button @click="dialogVisible = false">取消</el-button>
            <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
          </template>
        </el-dialog>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import Navbar from '@/components/Navbar.vue'
import Sidebar from '@/components/Sidebar.vue'
import Pagination from '@/components/Pagination.vue'
import { getAdminCoupons, createCoupon, updateCoupon, deleteCoupon } from '@/api/coupon'

const coupons = ref([])
const total = ref(0)
const page = ref(1)
const loading = ref(false)
const dialogVisible = ref(false)
const saving = ref(false)
const editId = ref(null)

const defaultForm = {
  name: '', type: 1, minAmount: 0, discountAmount: 10,
  discountRate: 0.85, totalCount: 100, dateRange: [], status: 1
}
const form = ref({ ...defaultForm })

async function loadCoupons() {
  loading.value = true
  try {
    const res = await getAdminCoupons({ page: page.value, size: 10 })
    coupons.value = res.records || res.list || res || []
    total.value = res.total || 0
  } catch {} finally { loading.value = false }
}

function openDialog(row) {
  if (row) {
    editId.value = row.id
    form.value = {
      name: row.name, type: row.type, minAmount: row.minAmount || 0,
      discountAmount: row.discountAmount || 0, discountRate: row.discountRate || 0.85,
      totalCount: row.totalCount || 100,
      dateRange: row.startTime && row.endTime ? [row.startTime, row.endTime] : [],
      status: row.status
    }
  } else {
    editId.value = null
    form.value = { ...defaultForm }
  }
  dialogVisible.value = true
}

async function handleSave() {
  if (!form.value.name) { ElMessage.warning('请输入名称'); return }
  saving.value = true
  try {
    const data = {
      name: form.value.name, type: form.value.type,
      minAmount: form.value.minAmount || null,
      discountAmount: form.value.type === 1 ? form.value.discountAmount : null,
      discountRate: form.value.type === 2 ? form.value.discountRate : null,
      totalCount: form.value.totalCount,
      startTime: form.value.dateRange?.[0] || null,
      endTime: form.value.dateRange?.[1] || null,
      status: form.value.status
    }
    if (editId.value) {
      await updateCoupon(editId.value, data)
    } else {
      await createCoupon(data)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadCoupons()
  } catch (err) {
    ElMessage.error(err.message || '保存失败')
  } finally { saving.value = false }
}

async function handleDelete(id) {
  try {
    await deleteCoupon(id)
    ElMessage.success('删除成功')
    loadCoupons()
  } catch {}
}

onMounted(loadCoupons)
</script>
