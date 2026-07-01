<template>
  <div class="page-container">
    <div class="page-header">
      <span class="page-title">司机管理</span>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增司机</el-button>
    </div>

    <div class="search-bar">
      <el-form :inline="true" :model="query">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="姓名/电话/驾照" clearable style="width: 240px" @keyup.enter="reload" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width: 140px">
            <el-option label="可用" value="AVAILABLE" />
            <el-option label="繁忙" value="BUSY" />
            <el-option label="休息" value="REST" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="reload">查询</el-button>
          <el-button :icon="Refresh" @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="table-card">
      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="phone" label="电话" width="130" />
        <el-table-column prop="idCard" label="身份证号" width="180" />
        <el-table-column prop="licenseNo" label="驾照编号" width="140" />
        <el-table-column prop="licenseType" label="准驾车型" width="100" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'AVAILABLE' ? 'success' : row.status === 'BUSY' ? 'warning' : 'info'" size="small">
              {{ {AVAILABLE:'可用',BUSY:'繁忙',REST:'休息'}[row.status] || row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="入职时间" width="160" />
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

    <el-dialog v-model="formVisible" :title="form.id ? '编辑司机' : '新增司机'" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="姓名" prop="name"><el-input v-model="form.name" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="电话"><el-input v-model="form.phone" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="身份证号"><el-input v-model="form.idCard" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="驾照编号"><el-input v-model="form.licenseNo" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="准驾车型">
            <el-select v-model="form.licenseType" style="width:100%">
              <el-option label="A1" value="A1" />
              <el-option label="A2" value="A2" />
              <el-option label="B1" value="B1" />
              <el-option label="B2" value="B2" />
              <el-option label="C1" value="C1" />
            </el-select>
          </el-form-item></el-col>
          <el-col :span="12"><el-form-item label="状态">
            <el-select v-model="form.status" style="width:100%">
              <el-option label="可用" value="AVAILABLE" />
              <el-option label="繁忙" value="BUSY" />
              <el-option label="休息" value="REST" />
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
import { pageDrivers, createDriver, updateDriver, deleteDriver } from '@/api/driver'

const query = reactive({ pageNum: 1, pageSize: 10, keyword: '', status: '' })
const list = ref([])
const total = ref(0)
const loading = ref(false)

const reload = async () => {
  loading.value = true
  try {
    const { data } = await pageDrivers(query)
    list.value = data.list
    total.value = data.total
  } finally { loading.value = false }
}
const reset = () => { query.keyword = ''; query.status = ''; query.pageNum = 1; reload() }

const formVisible = ref(false)
const submitting = ref(false)
const formRef = ref()
const form = reactive({ id: null, name: '', phone: '', idCard: '', licenseNo: '', licenseType: 'B2', status: 'AVAILABLE' })
const rules = { name: [{ required: true, message: '请输入姓名', trigger: 'blur' }] }

const openCreate = () => { Object.assign(form, { id: null, name: '', phone: '', idCard: '', licenseNo: '', licenseType: 'B2', status: 'AVAILABLE' }); formVisible.value = true }
const openEdit = (row) => { Object.assign(form, row); formVisible.value = true }
const submit = async () => {
  await formRef.value.validate()
  submitting.value = true
  try {
    if (form.id) await updateDriver(form.id, form)
    else await createDriver(form)
    ElMessage.success('保存成功')
    formVisible.value = false
    reload()
  } finally { submitting.value = false }
}
const remove = async (row) => {
  await ElMessageBox.confirm(`确定删除司机 ${row.name} 吗?`, '提示', { type: 'warning' })
  await deleteDriver(row.id)
  ElMessage.success('删除成功')
  reload()
}

onMounted(reload)
</script>
