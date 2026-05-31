<template>
  <div>
    <Navbar />
    <div class="container page-container">
      <div class="card">
        <div class="flex-between mb-20">
          <h2>收货地址</h2>
          <el-button type="primary" @click="openDialog()">
            <el-icon style="margin-right:4px;"><Plus /></el-icon>新增地址
          </el-button>
        </div>

        <div v-if="addresses.length" class="address-list">
          <div v-for="addr in addresses" :key="addr.id" class="address-card">
            <div class="address-card-header">
              <div class="address-card-left">
                <strong class="addr-name">{{ addr.receiverName }}</strong>
                <span class="addr-phone">{{ addr.receiverPhone }}</span>
                <el-tag v-if="addr.isDefault === 1" type="success" size="small">默认</el-tag>
              </div>
              <div class="address-card-actions">
                <el-button link type="primary" size="small" @click="openDialog(addr)">编辑</el-button>
                <el-button link type="danger" size="small" @click="handleDelete(addr.id)">删除</el-button>
                <el-button
                  v-if="addr.isDefault !== 1"
                  link
                  size="small"
                  @click="handleSetDefault(addr.id)"
                >设为默认</el-button>
              </div>
            </div>
            <div class="address-card-body">
              {{ addr.province }}{{ addr.city }}{{ addr.district }}{{ addr.detailAddress }}
            </div>
          </div>
        </div>

        <el-empty v-else description="暂无收货地址，点击上方按钮添加" />
      </div>
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑地址' : '新增地址'"
      width="520px"
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="收货人" prop="name">
          <el-input v-model="form.name" placeholder="请输入收货人姓名" maxlength="20" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" maxlength="11" />
        </el-form-item>
        <el-form-item label="所在地区" prop="region">
          <el-cascader
            v-model="form.region"
            :options="regionData"
            placeholder="请选择省/市/区"
            style="width:100%;"
            clearable
          />
        </el-form-item>
        <el-form-item label="详细地址" prop="detail">
          <el-input
            v-model="form.detail"
            type="textarea"
            :rows="3"
            placeholder="请输入详细地址（街道、门牌号等）"
            maxlength="100"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="默认地址">
          <el-switch v-model="form.isDefault" />
          <span style="color:#999;font-size:12px;margin-left:8px;">设为默认地址后会自动选中</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import Navbar from '@/components/Navbar.vue'
import { getAddresses, addAddress, updateAddress, deleteAddress, setDefault } from '@/api/address'
import { regionData } from '@/data/region'

const addresses = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref(null)
const formRef = ref(null)
const saving = ref(false)

const form = ref({
  name: '',
  phone: '',
  region: [],
  detail: '',
  isDefault: false
})

const rules = {
  name: [
    { required: true, message: '请输入收货人姓名', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  region: [
    { required: true, type: 'array', message: '请选择所在地区', trigger: 'change' }
  ],
  detail: [
    { required: true, message: '请输入详细地址', trigger: 'blur' }
  ]
}

async function load() {
  try {
    addresses.value = await getAddresses() || []
  } catch {
    addresses.value = []
  }
}

function openDialog(addr) {
  isEdit.value = !!addr
  editId.value = addr?.id || null
  if (addr) {
    const region = []
    if (addr.province) region.push(addr.province)
    if (addr.city) region.push(addr.city)
    if (addr.district) region.push(addr.district)
    form.value = {
      name: addr.name || addr.receiverName || '',
      phone: addr.phone || addr.receiverPhone || '',
      region,
      detail: addr.detail || addr.detailAddress || '',
      isDefault: !!(addr.isDefault || addr.defaultFlag)
    }
  } else {
    form.value = {
      name: '',
      phone: '',
      region: [],
      detail: '',
      isDefault: false
    }
  }
  dialogVisible.value = true
}

async function handleSave() {
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  saving.value = true
  try {
    const data = {
      receiverName: form.value.name,
      receiverPhone: form.value.phone,
      province: form.value.region[0] || '',
      city: form.value.region[1] || '',
      district: form.value.region[2] || '',
      detailAddress: form.value.detail,
      isDefault: form.value.isDefault ? 1 : 0
    }
    if (isEdit.value) {
      await updateAddress(editId.value, data)
      ElMessage.success('地址更新成功')
    } else {
      await addAddress(data)
      ElMessage.success('地址添加成功')
    }
    dialogVisible.value = false
    load()
  } catch (err) {
    console.error(err)
  } finally {
    saving.value = false
  }
}

async function handleDelete(id) {
  try {
    await ElMessageBox.confirm('确定要删除该地址吗？', '提示', { type: 'warning' })
    await deleteAddress(id)
    ElMessage.success('地址已删除')
    load()
  } catch {}
}

async function handleSetDefault(id) {
  try {
    await setDefault(id)
    ElMessage.success('默认地址设置成功')
    load()
  } catch (err) {
    console.error(err)
  }
}

onMounted(load)
</script>

<style scoped>
.address-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.address-card {
  border: 1px solid #eee;
  border-radius: 8px;
  padding: 16px 20px;
  transition: border-color 0.2s;
}
.address-card:hover {
  border-color: #409eff;
}
.address-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}
.address-card-left {
  display: flex;
  align-items: center;
  gap: 12px;
}
.addr-name {
  font-size: 15px;
  color: #333;
}
.addr-phone {
  color: #666;
  font-size: 14px;
}
.address-card-actions {
  display: flex;
  gap: 8px;
}
.address-card-body {
  color: #666;
  font-size: 14px;
  line-height: 1.5;
}
</style>
