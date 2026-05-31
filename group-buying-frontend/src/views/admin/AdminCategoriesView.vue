<template>
  <div style="display:flex;min-height:100vh;">
    <Sidebar />
    <div style="flex:1;overflow:auto;">
      <Navbar />
      <div class="page-container">
        <div class="flex-between mb-20">
          <h2>分类管理</h2>
          <el-button type="primary" @click="openDialog()">新增分类</el-button>
        </div>
        <div class="card">
          <el-table :data="categories" stripe row-key="id" style="width:100%;">
            <el-table-column label="ID" prop="id" width="80" />
            <el-table-column label="分类名称" prop="name" min-width="160" />
            <el-table-column label="图标" width="80">
              <template #default="{row}">
                <el-image v-if="row.icon" :src="row.icon" style="width:32px;height:32px;" fit="contain" />
                <span v-else style="color:#ccc;">-</span>
              </template>
            </el-table-column>
            <el-table-column label="排序" prop="sortOrder" width="80" />
            <el-table-column label="状态" width="100">
              <template #default="{row}">
                <el-tag :type="row.status === 1 ? 'success' : 'info'" style="cursor:pointer;" @click="handleToggleStatus(row)">
                  {{ row.status === 1 ? '启用' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="160">
              <template #default="{row}">
                <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
                <el-button link type="danger" @click="handleDelete(row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑分类' : '新增分类'" width="480px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入分类描述" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="图标">
          <el-upload action="#" :auto-upload="false" :show-file-list="false" :on-change="handleIconChange">
            <el-image v-if="form.icon" :src="form.icon" style="width:60px;height:60px;border-radius:4px;" fit="contain" />
            <el-button v-else size="small">选择图标</el-button>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import Navbar from '@/components/Navbar.vue'
import Sidebar from '@/components/Sidebar.vue'
import api from '@/api/index'
import { ElMessage, ElMessageBox } from 'element-plus'

const categories = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const form = ref({ name: '', description: '', sortOrder: 0, icon: '', status: 1 })

const rules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }],
}

async function load() {
  try { categories.value = await api.get('/category/list') || [] } catch {}
}

function openDialog(row) {
  isEdit.value = !!row
  form.value = row ? { ...row } : { name: '', description: '', sortOrder: 0, icon: '', status: 1 }
  dialogVisible.value = true
}

function handleIconChange(file) {
  // 预览用：将文件转为base64
  const reader = new FileReader()
  reader.onload = e => { form.value.icon = e.target.result }
  reader.readAsDataURL(file.raw)
}

async function handleSave() {
  try { await formRef.value?.validate() } catch { return }
  try {
    if (isEdit.value) {
      await api.put('/category/' + form.value.id, form.value)
      ElMessage.success('更新成功')
    } else {
      await api.post('/category', form.value)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    load()
  } catch {}
}

async function handleToggleStatus(row) {
  try {
    const newStatus = row.status === 1 ? 0 : 1
    await api.put('/category/' + row.id, { ...row, status: newStatus })
    ElMessage.success(newStatus === 1 ? '已启用' : '已禁用')
    load()
  } catch {}
}

async function handleDelete(id) {
  await ElMessageBox.confirm('确定删除此分类？')
  try {
    await api.delete('/category/' + id)
    ElMessage.success('已删除')
    load()
  } catch {}
}

onMounted(load)
</script>
