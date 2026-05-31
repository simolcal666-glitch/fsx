<template>
  <div style="display:flex;min-height:100vh;">
    <Sidebar />
    <div style="flex:1;overflow:auto;">
      <Navbar />
      <div class="page-container">
        <div class="flex-between mb-20">
          <h2>营销活动管理</h2>
          <el-button type="primary" @click="openDialog()">创建活动</el-button>
        </div>

        <!-- 筛选栏 -->
        <div class="card" style="margin-bottom:16px;padding:16px;">
          <el-form :inline="true" :model="searchForm">
            <el-form-item label="活动类型">
              <el-select v-model="searchForm.type" placeholder="全部类型" clearable @change="handleSearch">
                <el-option label="秒杀" :value="1" />
                <el-option label="团购" :value="2" />
                <el-option label="满减" :value="3" />
                <el-option label="优惠券" :value="4" />
              </el-select>
            </el-form-item>
            <el-form-item label="状态">
              <el-select v-model="searchForm.status" placeholder="全部状态" clearable @change="handleSearch">
                <el-option label="未开始" :value="0" />
                <el-option label="进行中" :value="1" />
                <el-option label="已结束" :value="2" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSearch">搜索</el-button>
              <el-button @click="resetSearch">重置</el-button>
            </el-form-item>
          </el-form>
        </div>

        <!-- 活动列表 -->
        <div class="card">
          <el-table :data="activities" stripe style="width:100%;">
            <el-table-column label="名称" prop="name" min-width="150" />
            <el-table-column label="类型" width="100">
              <template #default="{row}">
                <el-tag :type="activityTypeTag(row.type)">{{ activityTypeText(row.type) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="时间范围" min-width="260">
              <template #default="{row}">{{ row.startTime }} ~ {{ row.endTime }}</template>
            </el-table-column>
            <el-table-column label="状态" width="90">
              <template #default="{row}">
                <el-tag :type="row.status===1?'success':row.status===0?'warning':'info'">
                  {{ row.status===1?'进行中':row.status===0?'未开始':'已结束' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="参与商品" prop="productCount" width="90" />
            <el-table-column label="创建时间" prop="createTime" width="170" />
            <el-table-column label="操作" width="160" fixed="right">
              <template #default="{row}">
                <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
                <el-button v-if="row.status===1" link type="warning" @click="handleEnd(row.id)">结束</el-button>
              </template>
            </el-table-column>
          </el-table>
          <Pagination :total="total" v-model:page="page" @change="loadActivities" />
        </div>
      </div>
    </div>

    <!-- 新增/编辑活动弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑活动' : '创建活动'" width="650px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="活动名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入活动名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="活动类型" prop="type">
              <el-select v-model="form.type" placeholder="请选择类型" style="width:100%;">
                <el-option label="秒杀" :value="1" />
                <el-option label="团购" :value="2" />
                <el-option label="满减" :value="3" />
                <el-option label="优惠券" :value="4" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="活动描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入活动描述" />
        </el-form-item>
        <el-form-item label="活动状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择状态" style="width:100%;">
            <el-option label="未开始" :value="0" />
            <el-option label="进行中" :value="1" />
            <el-option label="已结束" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="时间范围" prop="dateRange">
          <el-date-picker v-model="form.dateRange" type="datetimerange" range-separator="至" start-placeholder="开始时间" end-placeholder="结束时间" style="width:100%;" />
        </el-form-item>

        <el-divider content-position="left">优惠设置</el-divider>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="优惠类型">
              <el-select v-model="form.discountType" placeholder="请选择" style="width:100%;">
                <el-option label="满减" :value="1" />
                <el-option label="折扣" :value="2" />
                <el-option label="固定价格" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="优惠值">
              <el-input-number v-model="form.discountValue" :min="0" :precision="2" style="width:100%;" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="最低金额">
              <el-input-number v-model="form.minAmount" :min="0" :precision="2" style="width:100%;" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="最高优惠">
              <el-input-number v-model="form.maxDiscount" :min="0" :precision="2" style="width:100%;" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="关联商品">
          <el-button size="small" type="primary" @click="productSelectVisible = true">添加关联商品</el-button>
          <div style="margin-top:8px;">
            <el-tag v-for="p in form.products" :key="p.id" closable @close="removeProduct(p)" style="margin-right:4px;">
              {{ p.name }}
            </el-tag>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">确定</el-button>
      </template>
    </el-dialog>

    <!-- 关联商品选择弹窗（弹窗内弹窗） -->
    <el-dialog v-model="productSelectVisible" title="选择商品" width="600px" append-to-body destroy-on-close>
      <el-input v-model="productKeyword" placeholder="搜索商品" clearable style="margin-bottom:12px;" />
      <el-table :data="filteredProducts" stripe style="width:100%;" @selection-change="handleProductSelect" max-height="360">
        <el-table-column type="selection" width="45" />
        <el-table-column label="商品名" prop="name" />
        <el-table-column label="价格" prop="price" width="90" />
        <el-table-column label="库存" prop="stock" width="80" />
      </el-table>
      <template #footer>
        <el-button @click="productSelectVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmProductSelect">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import Navbar from '@/components/Navbar.vue'
import Sidebar from '@/components/Sidebar.vue'
import Pagination from '@/components/Pagination.vue'
import { getActivities, endActivity, createActivity, updateActivity } from '@/api/activity'
import { getProducts } from '@/api/product'
import { ElMessage, ElMessageBox } from 'element-plus'

const activities = ref([])
const total = ref(0)
const page = ref(1)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const productSelectVisible = ref(false)
const productKeyword = ref('')
const allProducts = ref([])
const tempSelectedProducts = ref([])

const searchForm = ref({ type: '', status: '' })

const form = ref({
  name: '', type: '', description: '', status: 1, dateRange: [],
  discountType: '', discountValue: 0, minAmount: 0, maxDiscount: 0,
  products: [],
})

const rules = {
  name: [{ required: true, message: '请输入活动名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择活动类型', trigger: 'change' }],
  dateRange: [{ required: true, message: '请选择时间范围', trigger: 'change' }],
}

const filteredProducts = computed(() => {
  if (!productKeyword.value) return allProducts.value
  return allProducts.value.filter(p => p.name.includes(productKeyword.value))
})

async function loadActivities() {
  try {
    const params = { page: page.value, size: 10 }
    if (searchForm.value.type) params.type = searchForm.value.type
    if (searchForm.value.status) params.status = searchForm.value.status
    const res = await getActivities(params)
    activities.value = res.records || res.list || res || []
    total.value = res.total || 0
  } catch {}
}

function handleSearch() { page.value = 1; loadActivities() }
function resetSearch() { searchForm.value = { type: '', status: '' }; handleSearch() }

async function loadAllProducts() {
  try {
    const res = await getProducts({ page: 1, size: 200 })
    allProducts.value = res.records || res.list || res || []
  } catch {}
}

function openDialog(row) {
  isEdit.value = !!row
  form.value = row
    ? { ...row, dateRange: [row.startTime, row.endTime], products: row.products || [] }
    : { name: '', type: '', description: '', status: 1, dateRange: [], discountType: '', discountValue: 0, minAmount: 0, maxDiscount: 0, products: [] }
  dialogVisible.value = true
}

function handleProductSelect(selection) { tempSelectedProducts.value = selection }

function confirmProductSelect() {
  form.value.products = [...tempSelectedProducts.value]
  productSelectVisible.value = false
}

function removeProduct(p) {
  form.value.products = form.value.products.filter(item => item.id !== p.id)
}

async function handleSave() {
  try { await formRef.value?.validate() } catch { return }
  try {
    const data = {
      name: form.value.name,
      type: form.value.type,
      description: form.value.description,
      status: form.value.status,
      startTime: form.value.dateRange?.[0],
      endTime: form.value.dateRange?.[1],
      discountType: form.value.discountType,
      discountValue: form.value.discountValue,
      minAmount: form.value.minAmount,
      maxDiscount: form.value.maxDiscount,
    }
    if (isEdit.value) {
      await updateActivity(form.value.id, data)
      ElMessage.success('更新成功')
    } else {
      await createActivity(data)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadActivities()
  } catch {}
}

async function handleEnd(id) {
  await ElMessageBox.confirm('确定结束此活动？结束后不可恢复。')
  try { await endActivity(id) } catch {}
  ElMessage.success('活动已结束')
  loadActivities()
}

function activityTypeText(t) {
  return { 1: '秒杀', 2: '团购', 3: '满减', 4: '优惠券' }[t] || t
}
function activityTypeTag(t) {
  return { 1: 'danger', 2: 'warning', 3: 'success', 4: '' }[t] || 'info'
}

onMounted(() => { loadActivities(); loadAllProducts() })
</script>
