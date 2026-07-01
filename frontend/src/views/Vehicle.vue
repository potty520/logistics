<template>
  <div class="page-container">
    <div class="page-header">
      <span class="page-title">车辆管理</span>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增车辆</el-button>
    </div>

    <div class="search-bar">
      <el-form :inline="true" :model="query">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="车牌号/类型" clearable style="width: 220px" @keyup.enter="reload" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width: 140px">
            <el-option label="空闲" value="IDLE" />
            <el-option label="运输中" value="IN_TRANSIT" />
            <el-option label="维修中" value="MAINTENANCE" />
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
        <el-table-column prop="plateNo" label="车牌号" width="120" />
        <el-table-column prop="type" label="类型" width="120" />
        <el-table-column prop="loadCapacity" label="载重(吨)" width="100" />
        <el-table-column prop="volume" label="容积(m³)" width="100" />
        <el-table-column label="司机" width="100">
          <template #default="{ row }">
            {{ getDriverName(row.driverId) }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'IDLE' ? 'success' : row.status === 'IN_TRANSIT' ? 'primary' : 'warning'" size="small">
              {{ {IDLE:'空闲',IN_TRANSIT:'运输中',MAINTENANCE:'维修中'}[row.status] || row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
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

    <el-dialog v-model="formVisible" :title="form.id ? '编辑车辆' : '新增车辆'" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="车牌号" prop="plateNo"><el-input v-model="form.plateNo" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="类型" prop="type">
            <el-select v-model="form.type" style="width:100%">
              <el-option label="厢式货车" value="厢式货车" />
              <el-option label="平板车" value="平板车" />
              <el-option label="冷藏车" value="冷藏车" />
              <el-option label="牵引车" value="牵引车" />
            </el-select>
          </el-form-item></el-col>
          <el-col :span="12"><el-form-item label="载重(吨)"><el-input-number v-model="form.loadCapacity" :min="0" :precision="2" style="width:100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="容积(m³)"><el-input-number v-model="form.volume" :min="0" :precision="2" style="width:100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="司机">
            <el-select v-model="form.driverId" clearable style="width:100%">
              <el-option v-for="d in drivers" :key="d.id" :label="d.name" :value="d.id" />
            </el-select>
          </el-form-item></el-col>
          <el-col :span="12"><el-form-item label="状态">
            <el-select v-model="form.status" style="width:100%">
              <el-option label="空闲" value="IDLE" />
              <el-option label="运输中" value="IN_TRANSIT" />
              <el-option label="维修中" value="MAINTENANCE" />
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
import { pageVehicles, createVehicle, updateVehicle, deleteVehicle } from '@/api/vehicle'
import { listDrivers } from '@/api/driver'

const query = reactive({ pageNum: 1, pageSize: 10, keyword: '', status: '' })
const list = ref([])
const total = ref(0)
const loading = ref(false)
const drivers = ref([])

const getDriverName = (id) => drivers.value.find(d => d.id === id)?.name || '-'

const reload = async () => {
  loading.value = true
  try {
    const { data } = await pageVehicles(query)
    list.value = data.list
    total.value = data.total
  } finally { loading.value = false }
}
const reset = () => { query.keyword = ''; query.status = ''; query.pageNum = 1; reload() }

const formVisible = ref(false)
const submitting = ref(false)
const formRef = ref()
const form = reactive({ id: null, plateNo: '', type: '厢式货车', loadCapacity: 0, volume: 0, driverId: null, status: 'IDLE' })
const rules = {
  plateNo: [{ required: true, message: '请输入车牌号', trigger: 'blur' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }]
}

const openCreate = () => { Object.assign(form, { id: null, plateNo: '', type: '厢式货车', loadCapacity: 0, volume: 0, driverId: null, status: 'IDLE' }); formVisible.value = true }
const openEdit = (row) => { Object.assign(form, row); formVisible.value = true }
const submit = async () => {
  await formRef.value.validate()
  submitting.value = true
  try {
    if (form.id) await updateVehicle(form.id, form)
    else await createVehicle(form)
    ElMessage.success('保存成功')
    formVisible.value = false
    reload()
  } finally { submitting.value = false }
}
const remove = async (row) => {
  await ElMessageBox.confirm(`确定删除车辆 ${row.plateNo} 吗?`, '提示', { type: 'warning' })
  await deleteVehicle(row.id)
  ElMessage.success('删除成功')
  reload()
}

onMounted(async () => {
  const { data } = await listDrivers()
  drivers.value = data
  reload()
})
</script>
