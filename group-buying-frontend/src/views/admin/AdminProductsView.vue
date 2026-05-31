<template>
  <div style="display:flex;min-height:100vh;">
    <Sidebar />
    <div style="flex:1;overflow:auto;">
      <Navbar />
      <div class="page-container">
        <div class="flex-between mb-20">
          <h2>商品管理</h2>
          <el-button type="primary" @click="openDialog()">新增商品</el-button>
        </div>

        <!-- 搜索栏 -->
        <div class="card" style="margin-bottom:16px;padding:16px;">
          <el-form :inline="true" :model="searchForm">
            <el-form-item label="商品名称">
              <el-input v-model="searchForm.keyword" placeholder="请输入商品名称" clearable @keyup.enter="handleSearch" />
            </el-form-item>
            <el-form-item label="分类">
              <el-select v-model="searchForm.categoryId" placeholder="全部分类" clearable>
                <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSearch">搜索</el-button>
              <el-button @click="resetSearch">重置</el-button>
            </el-form-item>
          </el-form>
        </div>

        <!-- 商品表格 -->
        <div class="card">
          <el-table :data="products" stripe style="width:100%;">
            <el-table-column label="图片" width="80">
              <template #default="{row}">
                <el-image v-if="row.mainImage" :src="row.mainImage" style="width:50px;height:50px;border-radius:4px;" fit="cover" />
                <span v-else style="color:#ccc;">无图</span>
              </template>
            </el-table-column>
            <el-table-column label="商品名" prop="name" min-width="160" />
            <el-table-column label="规格" prop="specification" width="100" />
            <el-table-column label="产地" prop="origin" width="90" />
            <el-table-column label="团购价" width="100">
              <template #default="{row}"><span class="price">&yen;{{ row.groupPrice }}</span></template>
            </el-table-column>
            <el-table-column label="原价" width="100">
              <template #default="{row}"><span style="text-decoration:line-through;color:#999;">{{ row.originalPrice || '-' }}</span></template>
            </el-table-column>
            <el-table-column label="库存" prop="stock" width="80" />
            <el-table-column label="销量" prop="sales" width="80" />
            <el-table-column label="状态" width="90">
              <template #default="{row}">
                <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '在售' : '下架' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{row}">
                <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
                <el-button link :type="row.status === 1 ? 'warning' : 'success'" @click="handleToggleStatus(row)">
                  {{ row.status === 1 ? '下架' : '上架' }}
                </el-button>
                <el-button link type="danger" @click="handleDelete(row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <Pagination :total="total" v-model:page="page" @change="loadProducts" />
        </div>
      </div>
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑商品' : '新增商品'" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入商品名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分类" prop="categoryId">
              <el-select v-model="form.categoryId" placeholder="请选择分类" style="width:100%;">
                <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="团购价" prop="groupPrice">
              <el-input-number v-model="form.groupPrice" :min="0.01" :precision="2" style="width:100%;" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="原价">
              <el-input-number v-model="form.originalPrice" :min="0" :precision="2" style="width:100%;" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="库存" prop="stock">
              <el-input-number v-model="form.stock" :min="0" style="width:100%;" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="单位">
              <el-input v-model="form.unit" placeholder="如：箱、斤、袋" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="图片URL">
              <el-input v-model="form.mainImage" placeholder="如：/uploads/apple.jpg" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入商品描述" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="规格">
              <el-input v-model="form.specification" placeholder="如：5斤/箱" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="产地">
              <el-input v-model="form.origin" placeholder="如：山东烟台" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="限购">
              <el-input-number v-model="form.purchaseLimit" :min="0" style="width:100%;" placeholder="0=不限" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import Navbar from '@/components/Navbar.vue'
import Sidebar from '@/components/Sidebar.vue'
import Pagination from '@/components/Pagination.vue'
import { getProducts, getCategories, createProduct, updateProduct, deleteProduct } from '@/api/product'
import { ElMessage, ElMessageBox } from 'element-plus'

const products = ref([])
const categories = ref([])
const total = ref(0)
const page = ref(1)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const saving = ref(false)
const editId = ref(null)

const searchForm = ref({ keyword: '', categoryId: '' })

const form = ref({ name: '', categoryId: '', groupPrice: 0, originalPrice: 0, stock: 0, unit: '', description: '', mainImage: '', specification: '', origin: '', purchaseLimit: 0 })

const rules = {
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  groupPrice: [{ required: true, message: '请输入团购价', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }],
}

async function loadProducts() {
  try {
    const params = { page: page.value, size: 10 }
    if (searchForm.value.keyword) params.keyword = searchForm.value.keyword
    if (searchForm.value.categoryId) params.categoryId = searchForm.value.categoryId
    const res = await getProducts(params)
    products.value = res.records || res.list || res || []
    total.value = res.total || 0
  } catch {}
}

async function loadCategories() {
  try { categories.value = await getCategories() || [] } catch {}
}

function handleSearch() { page.value = 1; loadProducts() }
function resetSearch() { searchForm.value = { keyword: '', categoryId: '' }; handleSearch() }

function openDialog(row) {
  isEdit.value = !!row
  if (row) {
    editId.value = row.id
    form.value = {
      name: row.name,
      categoryId: row.categoryId,
      groupPrice: row.groupPrice,
      originalPrice: row.originalPrice || 0,
      stock: row.stock,
      unit: row.unit || '',
      description: row.description || '',
      mainImage: row.mainImage || '',
      specification: row.specification || '',
      origin: row.origin || '',
      purchaseLimit: row.purchaseLimit || 0
    }
  } else {
    editId.value = null
    form.value = { name: '', categoryId: '', groupPrice: 0, originalPrice: 0, stock: 0, unit: '', description: '', mainImage: '', specification: '', origin: '', purchaseLimit: 0 }
  }
  dialogVisible.value = true
}

async function handleSave() {
  try {
    await formRef.value?.validate()
  } catch { return }
  saving.value = true
  try {
    if (isEdit.value) {
      await updateProduct(editId.value, form.value)
      ElMessage.success('更新成功')
    } else {
      await createProduct(form.value)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadProducts()
  } catch (err) {
    ElMessage.error(err.message || '操作失败')
  } finally {
    saving.value = false
  }
}

async function handleToggleStatus(row) {
  const newStatus = row.status === 1 ? 0 : 1
  const action = newStatus === 0 ? '下架' : '上架'
  await ElMessageBox.confirm(`确定${action}该商品？`)
  try {
    await updateProduct(row.id, { ...row, status: newStatus })
    ElMessage.success(`${action}成功`)
    loadProducts()
  } catch (err) {
    ElMessage.error(err.message || '操作失败')
  }
}

async function handleDelete(id) {
  await ElMessageBox.confirm('确定删除此商品？删除后不可恢复。')
  try {
    await deleteProduct(id)
    ElMessage.success('已删除')
    loadProducts()
  } catch (err) {
    ElMessage.error(err.message || '删除失败')
  }
}

onMounted(() => { loadProducts(); loadCategories() })
</script>
