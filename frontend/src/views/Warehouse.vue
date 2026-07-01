<template>
  <div class="page-container">
    <div class="page-header">
      <span class="page-title">仓库管理</span>
      <el-button type="primary" :icon="Plus" @click="openCreate">新建仓库</el-button>
    </div>

    <div class="search-bar">
      <el-form :inline="true" :model="query">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="编码/名称/地址" clearable style="width: 240px" @keyup.enter="reload" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="reload">查询</el-button>
          <el-button :icon="Refresh" @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-card">
      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="code" label="编码" width="100" />
        <el-table-column prop="name" label="仓库名称" width="160" />
        <el-table-column prop="address" label="地址" />
        <el-table-column prop="manager" label="负责人" width="100" />
        <el-table-column prop="phone" label="电话" width="130" />
        <el-table-column label="使用率" width="180">
          <template #default="{ row }">
            <el-progress :percentage="row.capacity ? Math.round(row.used * 100 / row.capacity) : 0" :stroke-width="14" />
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'info'" size="small">
              {{ row.status === 'ACTIVE' ? '运营中' : '已停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button size="small" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button size="small" link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="reload"
          @current-change="reload" />
      </div>
    </div>

    <el-dialog v-model="formVisible" :title="form.id ? '编辑仓库' : '新建仓库'" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="仓库编码" prop="code"><el-input v-model="form.code" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="仓库名称" prop="name"><el-input v-model="form.name" /></el-form-item></el-col>
          <el-col :span="24"><el-form-item label="地址"><el-input v-model="form.address" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="负责人"><el-input v-model="form.manager" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="电话"><el-input v-model="form.phone" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="总容量"><el-input-number v-model="form.capacity" :min="0" style="width:100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="已使用"><el-input-number v-model="form.used" :min="0" style="width:100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="状态">
            <el-select v-model="form.status" style="width:100%">
              <el-option label="运营中" value="ACTIVE" />
              <el-option label="已停用" value="INACTIVE" />
            </el-select>
          </el-form-item></el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" @click="submit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageWarehouses, createWarehouse, updateWarehouse, deleteWarehouse } from '@/api/warehouse'

const query = reactive({ pageNum: 1, pageSize: 10, keyword: '' })
const list = ref([])
const total = ref(0)
const loading = ref(false)

const reload = async () => {
  loading.value = true
  try {
    const { data } = await pageWarehouses(query)
    list.value = data.list
    total.value = data.total
  } finally { loading.value = false }
}
const reset = () => { query.keyword = ''; query.pageNum = 1; reload() }

const formVisible = ref(false)
const submitting = ref(false)
const formRef = ref()
const form = reactive({ id: null, code: '', name: '', address: '', manager: '', phone: '', capacity: 0, used: 0, status: 'ACTIVE' })
const rules = {
  code: [{ required: true, message: '请输入编码', trigger: 'blur' }],
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }]
}

const openCreate = () => { Object.assign(form, { id: null, code: '', name: '', address: '', manager: '', phone: '', capacity: 0, used: 0, status: 'ACTIVE' }); formVisible.value = true }
const openEdit = (row) => { Object.assign(form, row); formVisible.value = true }
const submit = async () => {
  await formRef.value.validate()
  submitting.value = true
  try {
    if (form.id) await updateWarehouse(form.id, form)
    else await createWarehouse(form)
    ElMessage.success('保存成功')
    formVisible.value = false
    reload()
  } finally { submitting.value = false }
}
const remove = async (row) => {
  await ElMessageBox.confirm(`确定删除仓库 ${row.name} 吗?`, '提示', { type: 'warning' })
  await deleteWarehouse(row.id)
  ElMessage.success('删除成功')
  reload()
}

onMounted(reload)
</script>
