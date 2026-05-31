<template>
  <div style="display:flex;min-height:100vh;">
    <Sidebar />
    <div style="flex:1;">
      <Navbar />
      <div class="page-container">
        <h2 class="mb-20">供应商中心</h2>

        <!-- 概览卡片 -->
        <div class="grid" style="grid-template-columns:repeat(3,1fr);margin-bottom:20px;">
          <div class="stat-card">
            <div class="stat-value">{{ stats.totalProducts || 0 }}</div>
            <div class="stat-label">我的商品数</div>
          </div>
          <div class="stat-card">
            <div class="stat-value" style="color:#67c23a;">{{ stats.onSaleProducts || 0 }}</div>
            <div class="stat-label">在售商品</div>
          </div>
          <div class="stat-card">
            <div class="stat-value" style="color:#f56c6c;">{{ stats.warningCount || 0 }}</div>
            <div class="stat-label">库存预警数</div>
          </div>
        </div>

        <el-tabs v-model="activeTab" @tab-change="handleTabChange">
          <!-- 商品管理 -->
          <el-tab-pane label="商品管理" name="products">
            <div class="flex-between mb-20">
              <span class="text-muted">共 {{ products.length }} 件商品</span>
              <el-button type="primary" @click="openProductDialog(null)">新增商品</el-button>
            </div>
            <el-table :data="products" style="width:100%;" v-loading="productsLoading">
              <el-table-column label="图片" width="80">
                <template #default="{row}">
                  <el-image
                    :src="row.mainImage || '/placeholder.png'"
                    :preview-src-list="row.mainImage ? [row.mainImage] : []"
                    fit="cover"
                    style="width:50px;height:50px;border-radius:4px;"
                  />
                </template>
              </el-table-column>
              <el-table-column label="名称" prop="name" min-width="150" />
              <el-table-column label="团购价" width="100">
                <template #default="{row}"><span class="price">&yen;{{ row.groupPrice }}</span></template>
              </el-table-column>
              <el-table-column label="原价" width="100">
                <template #default="{row}">
                  <span v-if="row.originalPrice" style="text-decoration:line-through;color:#999;">{{ row.originalPrice }}</span>
                </template>
              </el-table-column>
              <el-table-column label="规格" prop="specification" width="100" />
              <el-table-column label="产地" prop="origin" width="100" />
              <el-table-column label="库存" prop="stock" width="80" />
              <el-table-column label="销量" prop="sales" width="80" />
              <el-table-column label="状态" width="100">
                <template #default="{row}">
                  <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
                    {{ row.status === 1 ? '在售' : '下架' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="180" fixed="right">
                <template #default="{row}">
                  <el-button-group>
                    <el-button size="small" @click="openProductDialog(row)">编辑</el-button>
                    <el-button
                      :type="row.status === 1 ? 'warning' : 'success'"
                      size="small"
                      @click="toggleStatus(row)"
                    >{{ row.status === 1 ? '下架' : '上架' }}</el-button>
                    <el-button type="danger" size="small" @click="handleDeleteProduct(row)">删除</el-button>
                  </el-button-group>
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-if="!productsLoading && products.length === 0" description="暂无商品" />
          </el-tab-pane>

          <!-- 采购订单 -->
          <el-tab-pane label="采购订单" name="orders">
            <el-table :data="orders" style="width:100%;" v-loading="ordersLoading">
              <el-table-column label="订单号" prop="orderNo" min-width="170" />
              <el-table-column label="商品摘要" min-width="200">
                <template #default="{row}">
                  <span class="text-ellipsis">{{ (row.items||[]).map(i => i.productName + ' x' + i.quantity).join(', ') }}</span>
                </template>
              </el-table-column>
              <el-table-column label="总金额" width="110">
                <template #default="{row}"><span class="price">&yen;{{ row.totalAmount }}</span></template>
              </el-table-column>
              <el-table-column label="状态" width="100">
                <template #default="{row}">
                  <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="下单时间" width="180">
                <template #default="{row}">{{ formatTime(row.createdAt) }}</template>
              </el-table-column>
              <el-table-column label="操作" width="120" fixed="right">
                <template #default="{row}">
                  <el-button v-if="row.status === 2" type="primary" size="small" @click="openShipDialog(row)">发货</el-button>
                  <el-button v-else size="small" @click="viewOrderDetail(row)">详情</el-button>
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-if="!ordersLoading && orders.length === 0" description="暂无采购订单" />
            <Pagination :total="ordersTotal" v-model:page="ordersPage" @change="loadOrders" />
          </el-tab-pane>

          <!-- 库存管理 -->
          <el-tab-pane label="库存管理" name="inventory">
            <el-table :data="inventory" style="width:100%;" v-loading="inventoryLoading">
              <el-table-column label="商品" prop="productName" min-width="150" />
              <el-table-column label="当前库存" prop="quantity" width="110">
                <template #default="{row}">
                  <span :style="{ color: row.quantity <= row.warningLine ? '#f56c6c' : '' }">{{ row.quantity }}</span>
                </template>
              </el-table-column>
              <el-table-column label="锁定库存" prop="lockedQuantity" width="110" />
              <el-table-column label="预警线" prop="warningLine" width="100" />
              <el-table-column label="状态" width="100">
                <template #default="{row}">
                  <el-tag :type="row.quantity <= row.warningLine ? 'danger' : 'success'" size="small">
                    {{ row.quantity <= row.warningLine ? '预警' : '正常' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="180">
                <template #default="{row}">
                  <el-button-group>
                    <el-button type="primary" size="small" @click="openStockDialog(row, 'add')">入库</el-button>
                    <el-button size="small" @click="openStockDialog(row, 'adjust')">调整</el-button>
                  </el-button-group>
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-if="!inventoryLoading && inventory.length === 0" description="暂无库存数据" />

            <!-- 库存预警列表 -->
            <div v-if="warningProducts.length > 0" class="mt-20">
              <h4 style="color:#f56c6c;margin-bottom:12px;">
                <el-icon class="mr-10"><WarningFilled /></el-icon>库存预警
              </h4>
              <el-table :data="warningProducts" style="width:100%;" size="small">
                <el-table-column label="商品" prop="productName" />
                <el-table-column label="当前库存" prop="quantity" width="100" />
                <el-table-column label="预警线" prop="warningLine" width="100" />
                <el-table-column label="操作" width="120">
                  <template #default="{row}">
                    <el-button type="primary" size="small" @click="openStockDialog(row, 'add')">补货</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>

    <!-- 新增/编辑商品弹窗 -->
    <el-dialog
      v-model="productDialogVisible"
      :title="editingProduct ? '编辑商品' : '新增商品'"
      width="600px"
      destroy-on-close
    >
      <el-form ref="productFormRef" :model="productForm" label-width="80px">
        <el-form-item label="商品名称" required>
          <el-input v-model="productForm.name" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="productForm.categoryId" placeholder="请选择分类" style="width:100%;">
            <el-option
              v-for="cat in categories"
              :key="cat.id"
              :label="cat.name"
              :value="cat.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="团购价" required>
          <el-input-number v-model="productForm.groupPrice" :min="0.01" :precision="2" style="width:100%;" />
        </el-form-item>
        <el-form-item label="原价">
          <el-input-number v-model="productForm.originalPrice" :min="0" :precision="2" style="width:100%;" />
        </el-form-item>
        <el-form-item label="库存" required>
          <el-input-number v-model="productForm.stock" :min="0" style="width:100%;" />
        </el-form-item>
        <el-form-item label="规格">
          <el-input v-model="productForm.specification" placeholder="如：500g/袋" />
        </el-form-item>
        <el-form-item label="产地">
          <el-input v-model="productForm.origin" placeholder="如：山东烟台" />
        </el-form-item>
        <el-form-item label="限购">
          <el-input-number v-model="productForm.purchaseLimit" :min="0" style="width:100%;" />
          <span style="color:#999;font-size:12px;margin-left:8px;">0 表示不限购</span>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="productForm.description" type="textarea" :rows="3" placeholder="商品描述" />
        </el-form-item>
        <el-form-item label="商品图片">
          <el-upload
            class="avatar-uploader"
            :action="uploadAction"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
          >
            <img v-if="productForm.mainImage" :src="productForm.mainImage" class="avatar-preview" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="productDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveProduct" :loading="saving">保存</el-button>
      </template>
    </el-dialog>

    <!-- 库存操作弹窗 -->
    <el-dialog v-model="stockDialogVisible" :title="stockAction === 'add' ? '入库' : '调整库存'" width="400px">
      <el-form label-width="80px">
        <el-form-item label="商品">{{ stockItem?.productName || stockItem?.name }}</el-form-item>
        <el-form-item label="当前库存">{{ stockItem?.quantity ?? stockItem?.stock }}</el-form-item>
        <el-form-item label="数量">
          <el-input-number v-model="stockAmount" :min="1" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="stockDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleStock" :loading="stockSaving">确认</el-button>
      </template>
    </el-dialog>

    <!-- 发货弹窗 -->
    <el-dialog v-model="shipDialogVisible" title="发货" width="450px">
      <el-form label-width="80px">
        <el-form-item label="订单号">{{ shipOrder?.orderNo }}</el-form-item>
        <el-form-item label="物流公司">
          <el-select v-model="shipForm.company" placeholder="请选择物流公司" style="width:100%;">
            <el-option label="顺丰速运" value="SF" />
            <el-option label="中通快递" value="ZTO" />
            <el-option label="圆通速递" value="YTO" />
            <el-option label="韵达快递" value="YD" />
            <el-option label="自提" value="SELF" />
          </el-select>
        </el-form-item>
        <el-form-item label="物流单号">
          <el-input v-model="shipForm.trackingNo" placeholder="请输入物流单号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="shipDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleShip" :loading="shipping">确认发货</el-button>
      </template>
    </el-dialog>

    <!-- 订单详情弹窗 -->
    <el-dialog v-model="orderDetailVisible" title="订单详情" width="600px">
      <template v-if="detailOrder">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单号">{{ detailOrder.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="statusType(detailOrder.status)">{{ statusText(detailOrder.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="下单时间">{{ formatTime(detailOrder.createdAt) }}</el-descriptions-item>
          <el-descriptions-item label="总金额"><span class="price">&yen;{{ detailOrder.totalAmount }}</span></el-descriptions-item>
          <el-descriptions-item label="物流单号" v-if="detailOrder.trackingNo">{{ detailOrder.trackingCompany }} {{ detailOrder.trackingNo }}</el-descriptions-item>
        </el-descriptions>
        <h4 style="margin:16px 0 8px;">商品明细</h4>
        <el-table :data="detailOrder.items || []" size="small">
          <el-table-column label="商品" prop="productName" />
          <el-table-column label="单价" width="100">
            <template #default="{row}"><span class="price">&yen;{{ row.price }}</span></template>
          </el-table-column>
          <el-table-column label="数量" prop="quantity" width="80" />
          <el-table-column label="小计" width="110">
            <template #default="{row}"><span class="price">&yen;{{ (row.price * row.quantity).toFixed(2) }}</span></template>
          </el-table-column>
        </el-table>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, watch } from 'vue'
import { useRoute } from 'vue-router'
import Navbar from '@/components/Navbar.vue'
import Sidebar from '@/components/Sidebar.vue'
import Pagination from '@/components/Pagination.vue'
import { getCategories } from '@/api/product'
import {
  getSupplierProducts, createProduct, updateProduct, deleteProduct, updateProductStatus,
  getSupplierInventory, addSupplierStock, adjustSupplierStock, getSupplierStats, getSupplierWarning,
  getSupplierOrders, shipSupplierOrder
} from '@/api/supplier'
import { ElMessage, ElMessageBox } from 'element-plus'
import { WarningFilled, Plus } from '@element-plus/icons-vue'

const route = useRoute()
const activeTab = ref(route.query.tab || 'products')
watch(() => route.query.tab, (val) => { if (val) activeTab.value = val })

// 概览统计
const stats = ref({ totalProducts: 0, onSaleProducts: 0, warningCount: 0 })

// 商品管理
const products = ref([])
const productsLoading = ref(false)
const categories = ref([])

// 商品弹窗
const productDialogVisible = ref(false)
const editingProduct = ref(null)
const saving = ref(false)
const productForm = ref({
  name: '',
  categoryId: null,
  groupPrice: 0,
  originalPrice: 0,
  stock: 0,
  specification: '',
  origin: '',
  purchaseLimit: 0,
  description: '',
  mainImage: ''
})

// 图片上传
const uploadAction = '/api/upload'
const uploadHeaders = computed(() => ({
  Authorization: 'Bearer ' + localStorage.getItem('token')
}))
function handleUploadSuccess(res) {
  const url = res.url || res.data?.url || res
  productForm.value.mainImage = typeof url === 'string' ? url : ''
}
function beforeUpload(file) {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isImage) { ElMessage.error('只能上传图片'); return false }
  if (!isLt2M) { ElMessage.error('图片大小不能超过2MB'); return false }
  return true
}

// 库存管理
const inventory = ref([])
const inventoryLoading = ref(false)
const warningProducts = ref([])

// 采购订单
const orders = ref([])
const ordersLoading = ref(false)
const ordersTotal = ref(0)
const ordersPage = ref(1)
const shipDialogVisible = ref(false)
const shipOrder = ref(null)
const shipForm = ref({ company: '', trackingNo: '' })
const shipping = ref(false)
const orderDetailVisible = ref(false)
const detailOrder = ref(null)

// 库存弹窗
const stockDialogVisible = ref(false)
const stockAction = ref('add')
const stockItem = ref(null)
const stockAmount = ref(1)
const stockSaving = ref(false)

// === 数据加载 ===

async function loadStats() {
  try {
    const res = await getSupplierStats() || {}
    stats.value = {
      totalProducts: res.totalProducts || 0,
      onSaleProducts: res.onSaleProducts || 0,
      warningCount: res.warningCount || 0
    }
  } catch {}
}

async function loadProducts() {
  productsLoading.value = true
  try {
    const res = await getSupplierProducts({ size: 100 })
    products.value = res.records || res.list || res || []
  } catch {}
  productsLoading.value = false
}

async function loadCategories() {
  try {
    const res = await getCategories()
    categories.value = res.records || res.list || res || []
  } catch {}
}

async function loadInventory() {
  inventoryLoading.value = true
  try {
    const res = await getSupplierInventory({ size: 100 })
    inventory.value = res.records || res.list || res || []
  } catch {}
  try {
    const warnRes = await getSupplierWarning()
    warningProducts.value = warnRes || []
    stats.value.warningCount = warningProducts.value.length
  } catch {}
  inventoryLoading.value = false
}

function handleTabChange(tab) {
  if (tab === 'products') loadProducts()
  else if (tab === 'inventory') loadInventory()
  else if (tab === 'orders') loadOrders()
}

// === 采购订单 ===

function formatTime(t) {
  if (!t) return ''
  return t.replace('T', ' ').substring(0, 16)
}

function statusText(s) {
  const map = { 0: '待支付', 1: '已支付', 2: '已接单', 3: '已发货', 4: '待自提', 5: '已完成', 6: '已取消', 7: '退款中', 8: '已退款', 9: '换货中', 10: '换货完成' }
  return map[s] || s
}

function statusType(s) {
  const map = { 0: 'warning', 1: '', 2: 'info', 3: 'info', 4: 'info', 5: 'success', 6: 'danger', 7: 'warning', 8: 'info', 9: 'warning', 10: 'success' }
  return map[s] || ''
}

async function loadOrders() {
  ordersLoading.value = true
  try {
    const res = await getSupplierOrders({ page: ordersPage.value, size: 10 })
    orders.value = res.records || res.list || res || []
    ordersTotal.value = res.total || 0
  } catch {}
  ordersLoading.value = false
}

function openShipDialog(order) {
  shipOrder.value = order
  shipForm.value = { company: '', trackingNo: '' }
  shipDialogVisible.value = true
}

async function handleShip() {
  if (!shipForm.value.company) { ElMessage.warning('请选择物流公司'); return }
  if (!shipForm.value.trackingNo) { ElMessage.warning('请输入物流单号'); return }
  shipping.value = true
  try {
    await shipSupplierOrder(shipOrder.value.id, {
      trackingCompany: shipForm.value.company,
      trackingNo: shipForm.value.trackingNo
    })
    ElMessage.success('发货成功')
    shipDialogVisible.value = false
    loadOrders()
  } catch {}
  shipping.value = false
}

function viewOrderDetail(order) {
  detailOrder.value = order
  orderDetailVisible.value = true
}

// === 商品操作 ===

function openProductDialog(product) {
  editingProduct.value = product
  if (product) {
    productForm.value = { ...product }
  } else {
    productForm.value = {
      name: '',
      categoryId: null,
      groupPrice: 0,
      originalPrice: 0,
      stock: 0,
      specification: '',
      origin: '',
      purchaseLimit: 0,
      description: '',
      mainImage: ''
    }
  }
  productDialogVisible.value = true
}

async function handleSaveProduct() {
  if (!productForm.value.name) { ElMessage.warning('请输入商品名称'); return }
  if (!productForm.value.groupPrice) { ElMessage.warning('请输入团购价'); return }
  saving.value = true
  try {
    if (editingProduct.value) {
      await updateProduct(editingProduct.value.id, productForm.value)
      ElMessage.success('商品已更新')
    } else {
      await createProduct(productForm.value)
      ElMessage.success('商品已创建')
    }
    productDialogVisible.value = false
    loadProducts()
  } catch {}
  saving.value = false
}

async function toggleStatus(product) {
  const newStatus = product.status === 1 ? 0 : 1
  try {
    await updateProductStatus(product.id, newStatus)
    ElMessage.success(newStatus === 1 ? '已上架' : '已下架')
    loadProducts()
  } catch {}
}

async function handleDeleteProduct(product) {
  try {
    await ElMessageBox.confirm(`确认删除商品"${product.name}"吗？`, '提示', { type: 'warning' })
    await deleteProduct(product.id)
    ElMessage.success('商品已删除')
    loadProducts()
  } catch {}
}

// === 库存操作 ===

function openStockDialog(item, action) {
  stockItem.value = item
  stockAction.value = action
  stockAmount.value = 1
  stockDialogVisible.value = true
}

async function handleStock() {
  const data = {
    productId: stockItem.value.productId || stockItem.value.id,
    quantity: stockAmount.value
  }
  stockSaving.value = true
  try {
    if (stockAction.value === 'add') await addSupplierStock(data)
    else await adjustSupplierStock(data)
    ElMessage.success('操作成功')
    stockDialogVisible.value = false
    loadInventory()
  } catch {}
  stockSaving.value = false
}

onMounted(() => {
  loadStats()
  loadProducts()
  loadCategories()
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
.text-muted {
  color: #909399;
  font-size: 14px;
}

/* 图片上传 */
.avatar-uploader :deep(.el-upload) {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  width: 120px;
  height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.avatar-uploader :deep(.el-upload:hover) {
  border-color: #409eff;
}
.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
}
.avatar-preview {
  width: 120px;
  height: 120px;
  object-fit: cover;
}
</style>
