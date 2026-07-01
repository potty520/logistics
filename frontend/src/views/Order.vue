<template>
  <div class="page-container">
    <div class="page-header">
      <span class="page-title">订单管理</span>
      <el-button type="primary" :icon="Plus" @click="openCreate">新建订单</el-button>
    </div>

    <div class="search-bar">
      <el-form :inline="true" :model="query">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="订单号/姓名" clearable style="width: 220px" @keyup.enter="reload" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width: 160px">
            <el-option v-for="s in statusOptions" :key="s.value" :label="s.label" :value="s.value" />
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
        <el-table-column prop="orderNo" label="订单号" width="170" />
        <el-table-column prop="senderName" label="发货人" width="100" />
        <el-table-column prop="receiverName" label="收货人" width="100" />
        <el-table-column prop="goodsName" label="货物" width="120" />
        <el-table-column prop="goodsWeight" label="重量(kg)" width="90" />
        <el-table-column prop="freight" label="运费" width="80" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button size="small" link type="primary" @click="openTracking(row)">轨迹</el-button>
            <el-button size="small" link type="primary" @click="openStatus(row)">状态</el-button>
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

    <!-- 表单弹窗 -->
    <el-dialog v-model="formVisible" :title="form.id ? '编辑订单' : '新建订单'" width="720px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12"><el-form-item label="订单号" prop="orderNo">
            <el-input v-model="form.orderNo" :disabled="!!form.id" />
          </el-form-item></el-col>
          <el-col :span="12"><el-form-item label="货物名称">
            <el-input v-model="form.goodsName" />
          </el-form-item></el-col>
          <el-col :span="12"><el-form-item label="发货人" prop="senderName">
            <el-input v-model="form.senderName" />
          </el-form-item></el-col>
          <el-col :span="12"><el-form-item label="发货电话">
            <el-input v-model="form.senderPhone" />
          </el-form-item></el-col>
          <el-col :span="24"><el-form-item label="发货地址">
            <el-input v-model="form.senderAddress" />
          </el-form-item></el-col>
          <el-col :span="12"><el-form-item label="收货人" prop="receiverName">
            <el-input v-model="form.receiverName" />
          </el-form-item></el-col>
          <el-col :span="12"><el-form-item label="收货电话">
            <el-input v-model="form.receiverPhone" />
          </el-form-item></el-col>
          <el-col :span="24"><el-form-item label="收货地址">
            <el-input v-model="form.receiverAddress" />
          </el-form-item></el-col>
          <el-col :span="8"><el-form-item label="重量(kg)">
            <el-input-number v-model="form.goodsWeight" :min="0" :precision="2" style="width:100%" />
          </el-form-item></el-col>
          <el-col :span="8"><el-form-item label="体积(m³)">
            <el-input-number v-model="form.goodsVolume" :min="0" :precision="2" style="width:100%" />
          </el-form-item></el-col>
          <el-col :span="8"><el-form-item label="数量">
            <el-input-number v-model="form.quantity" :min="1" style="width:100%" />
          </el-form-item></el-col>
          <el-col :span="8"><el-form-item label="运费(元)">
            <el-input-number v-model="form.freight" :min="0" :precision="2" style="width:100%" />
          </el-form-item></el-col>
          <el-col :span="8"><el-form-item label="出发仓库">
            <el-select v-model="form.warehouseId" clearable style="width:100%">
              <el-option v-for="w in warehouses" :key="w.id" :label="w.name" :value="w.id" />
            </el-select>
          </el-form-item></el-col>
          <el-col :span="8"><el-form-item label="车辆">
            <el-select v-model="form.vehicleId" clearable style="width:100%">
              <el-option v-for="v in vehicles" :key="v.id" :label="v.plateNo" :value="v.id" />
            </el-select>
          </el-form-item></el-col>
          <el-col :span="8"><el-form-item label="司机">
            <el-select v-model="form.driverId" clearable style="width:100%">
              <el-option v-for="d in drivers" :key="d.id" :label="d.name" :value="d.id" />
            </el-select>
          </el-form-item></el-col>
          <el-col :span="24"><el-form-item label="备注">
            <el-input v-model="form.remark" type="textarea" :rows="2" />
          </el-form-item></el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" @click="submit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>

    <!-- 状态更新弹窗 -->
    <el-dialog v-model="statusVisible" title="更新订单状态" width="500px">
      <el-form :model="statusForm" label-width="80px">
        <el-form-item label="新状态">
          <el-select v-model="statusForm.status" style="width:100%">
            <el-option v-for="s in statusOptions" :key="s.value" :label="s.label" :value="s.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="当前位置">
          <el-input v-model="statusForm.location" placeholder="如:上海中转中心" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="statusForm.description" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="操作员">
          <el-input v-model="statusForm.operator" placeholder="操作员姓名" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="statusVisible = false">取消</el-button>
        <el-button type="primary" @click="submitStatus">确定</el-button>
      </template>
    </el-dialog>

    <!-- 轨迹弹窗 -->
    <el-dialog v-model="trackVisible" title="物流轨迹" width="640px">
      <el-timeline>
        <el-timeline-item v-for="t in tracks" :key="t.id" :timestamp="t.eventTime" placement="top">
          <h4>{{ t.location || '系统记录' }}</h4>
          <p>{{ t.description }}</p>
          <small style="color:#909399">操作员: {{ t.operator }}</small>
        </el-timeline-item>
      </el-timeline>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageOrders, createOrder, updateOrder, deleteOrder, updateOrderStatus, getTracking } from '@/api/order'
import { listWarehouses } from '@/api/warehouse'
import { listVehicles } from '@/api/vehicle'
import { listDrivers } from '@/api/driver'

const statusOptions = [
  { value: 'PENDING', label: '待处理' },
  { value: 'PICKED_UP', label: '已揽件' },
  { value: 'IN_TRANSIT', label: '运输中' },
  { value: 'DELIVERING', label: '派送中' },
  { value: 'DELIVERED', label: '已签收' },
  { value: 'CANCELLED', label: '已取消' }
]
const statusLabel = (s) => statusOptions.find(x => x.value === s)?.label || s
const statusType = (s) => ({ PENDING: 'info', PICKED_UP: 'warning', IN_TRANSIT: 'primary', DELIVERING: 'success', DELIVERED: 'success', CANCELLED: 'danger' }[s] || '')

const query = reactive({ pageNum: 1, pageSize: 10, keyword: '', status: '' })
const list = ref([])
const total = ref(0)
const loading = ref(false)
const warehouses = ref([])
const vehicles = ref([])
const drivers = ref([])

const reload = async () => {
  loading.value = true
  try {
    const { data } = await pageOrders(query)
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}
const reset = () => { query.keyword = ''; query.status = ''; query.pageNum = 1; reload() }

const formVisible = ref(false)
const submitting = ref(false)
const formRef = ref()
const form = reactive({ id: null, orderNo: '', goodsName: '', senderName: '', senderPhone: '', senderAddress: '', receiverName: '', receiverPhone: '', receiverAddress: '', goodsWeight: 0, goodsVolume: 0, quantity: 1, freight: 0, warehouseId: null, vehicleId: null, driverId: null, remark: '' })
const rules = {
  orderNo: [{ required: true, message: '请输入订单号', trigger: 'blur' }],
  senderName: [{ required: true, message: '请输入发货人', trigger: 'blur' }],
  receiverName: [{ required: true, message: '请输入收货人', trigger: 'blur' }]
}

const openCreate = () => {
  Object.assign(form, { id: null, orderNo: 'LG' + Date.now(), goodsName: '', senderName: '', senderPhone: '', senderAddress: '', receiverName: '', receiverPhone: '', receiverAddress: '', goodsWeight: 0, goodsVolume: 0, quantity: 1, freight: 0, warehouseId: null, vehicleId: null, driverId: null, remark: '' })
  formVisible.value = true
}
const openEdit = (row) => { Object.assign(form, row); formVisible.value = true }
const submit = async () => {
  await formRef.value.validate()
  submitting.value = true
  try {
    if (form.id) await updateOrder(form.id, form)
    else await createOrder(form)
    ElMessage.success('保存成功')
    formVisible.value = false
    reload()
  } finally { submitting.value = false }
}
const remove = async (row) => {
  await ElMessageBox.confirm(`确定删除订单 ${row.orderNo} 吗?`, '提示', { type: 'warning' })
  await deleteOrder(row.id)
  ElMessage.success('删除成功')
  reload()
}

const statusVisible = ref(false)
const statusForm = reactive({ status: '', location: '', description: '', operator: '' })
let currentRow = null
const openStatus = (row) => {
  currentRow = row
  Object.assign(statusForm, { status: 'IN_TRANSIT', location: '', description: '', operator: '' })
  statusVisible.value = true
}
const submitStatus = async () => {
  await updateOrderStatus(currentRow.id, statusForm)
  ElMessage.success('状态已更新')
  statusVisible.value = false
  reload()
}

const trackVisible = ref(false)
const tracks = ref([])
const openTracking = async (row) => {
  const { data } = await getTracking(row.id)
  tracks.value = data
  trackVisible.value = true
}

onMounted(async () => {
  const [w, v, d] = await Promise.all([listWarehouses(), listVehicles(), listDrivers()])
  warehouses.value = w.data
  vehicles.value = v.data
  drivers.value = d.data
  reload()
})
</script>
