<template>
  <div class="page-container">
    <el-row :gutter="16" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">总订单数</div>
          <div class="stat-value">{{ data.totalOrders || 0 }}</div>
          <div class="stat-extra">
            <span class="success">运输中 {{ data.inTransitOrders || 0 }}</span>
            <span class="info">已签收 {{ data.deliveredOrders || 0 }}</span>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">车辆总数</div>
          <div class="stat-value">{{ data.totalVehicles || 0 }}</div>
          <div class="stat-extra">
            <span class="success">空闲 {{ data.idleVehicles || 0 }}</span>
            <span class="warning">运输 {{ data.inTransitVehicles || 0 }}</span>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">司机总数</div>
          <div class="stat-value">{{ data.totalDrivers || 0 }}</div>
          <div class="stat-extra">
            <span class="success">可用 {{ data.availableDrivers || 0 }}</span>
            <span class="warning">繁忙 {{ data.busyDrivers || 0 }}</span>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">仓库总数</div>
          <div class="stat-value">{{ data.totalWarehouses || 0 }}</div>
          <div class="stat-extra">
            <span class="success">运营中 {{ data.activeWarehouses || 0 }}</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top: 16px;">
      <el-col :span="12">
        <el-card>
          <template #header>订单状态分布</template>
          <div ref="pieRef" style="height: 320px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>最近订单</template>
          <el-table :data="data.recentOrders || []" size="small" stripe>
            <el-table-column prop="orderNo" label="订单号" width="160" />
            <el-table-column prop="senderName" label="发货" />
            <el-table-column prop="receiverName" label="收货" />
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="statusType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="freight" label="运费" width="80" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { getOverview } from '@/api/dashboard'

const data = ref({})
const pieRef = ref()

const statusLabel = (s) => ({
  PENDING: '待处理', PICKED_UP: '已揽件', IN_TRANSIT: '运输中',
  DELIVERING: '派送中', DELIVERED: '已签收', CANCELLED: '已取消'
}[s] || s)

const statusType = (s) => ({
  PENDING: 'info', PICKED_UP: 'warning', IN_TRANSIT: 'primary',
  DELIVERING: 'success', DELIVERED: 'success', CANCELLED: 'danger'
}[s] || '')

const renderPie = () => {
  if (!pieRef.value) return
  const chart = echarts.init(pieRef.value)
  const dist = (data.value.statusDistribution || []).filter(d => d.value > 0)
  chart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0 },
    series: [{
      type: 'pie',
      radius: ['45%', '70%'],
      avoidLabelOverlap: true,
      label: { show: true, formatter: '{b}\n{c} 单 ({d}%)' },
      data: dist
    }]
  })
  window.addEventListener('resize', () => chart.resize())
}

onMounted(async () => {
  const { data: d } = await getOverview()
  data.value = d
  await nextTick()
  renderPie()
})
</script>

<style lang="scss" scoped>
.stat-card { transition: transform .2s; }
.stat-card:hover { transform: translateY(-2px); }
.stat-label { color: #909399; font-size: 13px; }
.stat-value { font-size: 28px; font-weight: 600; color: #303133; margin: 6px 0; }
.stat-extra { display: flex; gap: 12px; font-size: 12px; }
.stat-extra .success { color: #67c23a; }
.stat-extra .warning { color: #e6a23c; }
.stat-extra .info { color: #909399; }
</style>
