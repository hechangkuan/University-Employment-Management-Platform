<template>
  <div class="dashboard-view">
    <!-- Loading Overlay -->
    <div v-if="loading" class="loading-overlay">
      <el-skeleton :rows="10" animated />
    </div>

    <template v-if="!loading">
      <!-- Stats Row -->
      <el-row :gutter="16" class="stats-row">
        <el-col :xs="12" :sm="8" :md="4" v-for="stat in statsCards" :key="stat.label">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-inner">
              <el-icon :size="28" :color="stat.color" class="stat-icon">
                <component :is="stat.icon" />
              </el-icon>
              <div class="stat-info">
                <span class="stat-label">{{ stat.label }}</span>
                <span class="stat-value">{{ stat.value }}</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- Charts Row -->
      <el-row :gutter="16" class="charts-row">
        <el-col :xs="24" :lg="10" class="chart-col">
          <el-card shadow="hover">
            <template #header>
              <span class="card-title">Employment Rate by College</span>
            </template>
            <v-chart :option="barChartOption" autoresize style="height: 350px" />
          </el-card>
        </el-col>
        <el-col :xs="24" :lg="6" class="chart-col">
          <el-card shadow="hover">
            <template #header>
              <span class="card-title">Job Distribution by Industry</span>
            </template>
            <v-chart :option="pieChartOption" autoresize style="height: 350px" />
          </el-card>
        </el-col>
        <el-col :xs="24" :lg="8" class="chart-col">
          <el-card shadow="hover">
            <template #header>
              <span class="card-title">Monthly Trend</span>
            </template>
            <v-chart :option="lineChartOption" autoresize style="height: 350px" />
          </el-card>
        </el-col>
      </el-row>

      <!-- Bottom Row: Recent Registrations + Pending Audits -->
      <el-row :gutter="16" class="bottom-row">
        <el-col :xs="24" :lg="12" class="bottom-col">
          <el-card shadow="hover">
            <template #header>
              <span class="card-title">Recent Registrations</span>
            </template>
            <div v-if="recentRegistrations.length === 0" class="empty-state">
              <el-empty description="No recent registrations" />
            </div>
            <el-table v-else :data="recentRegistrations" stripe size="small" style="width: 100%">
              <el-table-column prop="name" label="Name" min-width="100" />
              <el-table-column prop="college" label="College" min-width="120" />
              <el-table-column prop="createdAt" label="Registered" width="100">
                <template #default="{ row }">
                  {{ formatDate(row.createdAt) }}
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>
        <el-col :xs="24" :lg="12" class="bottom-col">
          <el-card shadow="hover">
            <template #header>
              <span class="card-title">Pending Audits</span>
            </template>
            <div v-if="pendingEnterprises.length === 0 && pendingPositions.length === 0" class="empty-state">
              <el-empty description="No pending audits" />
            </div>
            <div v-else class="pending-list">
              <div v-if="pendingEnterprises.length > 0" class="pending-section">
                <h4 class="pending-section-title">Enterprises</h4>
                <div
                  v-for="item in pendingEnterprises"
                  :key="'ent-' + item.id"
                  class="pending-item"
                >
                  <span class="pending-name">{{ item.companyName }}</span>
                  <el-tag size="small" type="warning">Pending</el-tag>
                </div>
              </div>
              <div v-if="pendingPositions.length > 0" class="pending-section">
                <h4 class="pending-section-title">Positions</h4>
                <div
                  v-for="item in pendingPositions"
                  :key="'pos-' + item.id"
                  class="pending-item"
                >
                  <span class="pending-name">{{ item.title }}</span>
                  <el-tag size="small" type="warning">Pending</el-tag>
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </template>

    <!-- Error State -->
    <div v-if="error" class="error-state">
      <el-result icon="error" title="Failed to load dashboard" :sub-title="error">
        <template #extra>
          <el-button type="primary" @click="fetchData">Retry</el-button>
        </template>
      </el-result>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, shallowRef } from 'vue'
import { ElMessage } from 'element-plus'
import {
  User,
  School,
  Money,
  OfficeBuilding,
  Briefcase,
  Document
} from '@element-plus/icons-vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { BarChart, LineChart, PieChart } from 'echarts/charts'
import {
  GridComponent,
  TooltipComponent,
  LegendComponent
} from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import type { EChartsOption } from 'echarts'

import {
  getDashboard as getAdminStats,
  getEmploymentRate as getEmploymentRateByCollege,
  getDestinationDistribution as getJobDistributionByIndustry,
  getTrend as getMonthlyTrend,
  listPendingEnterprises as getEnterpriseAuditList,
  listPendingPositions as getPositionAuditList
} from '@/api/admin'

// Register ECharts modules
use([CanvasRenderer, BarChart, LineChart, PieChart, GridComponent, TooltipComponent, LegendComponent])

// --- Interfaces ---
interface StatsData {
  totalStudents: number
  employmentRate: number
  averageSalary: number
  registeredCompanies: number
  activePositions: number
  totalApplications: number
  recentRegistrations?: RecentRegistration[]
}

interface RecentRegistration {
  id: number
  name: string
  college: string
  createdAt: string
}

interface CollegeRate {
  college: string
  rate: number
}

interface IndustryItem {
  industry: string
  count: number
}

interface TrendItem {
  month: string
  count: number
}

interface AuditItem {
  id: number
  companyName?: string
  title?: string
  status: string
}

// --- State ---
const loading = ref(true)
const error = ref<string | null>(null)

const stats = ref<StatsData>({
  totalStudents: 0,
  employmentRate: 0,
  averageSalary: 0,
  registeredCompanies: 0,
  activePositions: 0,
  totalApplications: 0
})

const recentRegistrations = ref<RecentRegistration[]>([])
const pendingEnterprises = ref<AuditItem[]>([])
const pendingPositions = ref<AuditItem[]>([])

const employmentRateByCollege = ref<CollegeRate[]>([])
const jobDistribution = ref<IndustryItem[]>([])
const monthlyTrend = ref<TrendItem[]>([])

// --- Stats Cards ---
const statsCards = computed(() => [
  {
    icon: User,
    label: 'Total Students',
    value: stats.value.totalStudents.toLocaleString(),
    color: '#409eff'
  },
  {
    icon: School,
    label: 'Employment Rate',
    value: `${stats.value.employmentRate}%`,
    color: '#67c23a'
  },
  {
    icon: Money,
    label: 'Average Salary',
    value: `$${stats.value.averageSalary.toLocaleString()}`,
    color: '#e6a23c'
  },
  {
    icon: OfficeBuilding,
    label: 'Registered Companies',
    value: stats.value.registeredCompanies.toLocaleString(),
    color: '#909399'
  },
  {
    icon: Briefcase,
    label: 'Active Positions',
    value: stats.value.activePositions.toLocaleString(),
    color: '#f56c6c'
  },
  {
    icon: Document,
    label: 'Total Applications',
    value: stats.value.totalApplications.toLocaleString(),
    color: '#b37feb'
  }
])

// --- ECharts Options ---
const barChartOption = computed<EChartsOption>(() => ({
  tooltip: {
    trigger: 'axis',
    axisPointer: { type: 'shadow' }
  },
  grid: {
    left: '3%',
    right: '4%',
    bottom: '3%',
    containLabel: true
  },
  xAxis: {
    type: 'value',
    max: 100,
    axisLabel: {
      formatter: '{value}%'
    }
  },
  yAxis: {
    type: 'category',
    data: employmentRateByCollege.value.map((item) => item.college),
    inverse: true,
    axisLabel: {
      overflow: 'truncate',
      width: 80
    }
  },
  series: [
    {
      name: 'Employment Rate',
      type: 'bar',
      data: employmentRateByCollege.value.map((item) => item.rate),
      itemStyle: {
        color: '#409eff',
        borderRadius: [0, 4, 4, 0]
      },
      label: {
        show: true,
        position: 'right',
        formatter: '{c}%'
      }
    }
  ]
}))

const pieChartOption = computed<EChartsOption>(() => ({
  tooltip: {
    trigger: 'item',
    formatter: '{b}: {c} ({d}%)'
  },
  legend: {
    orient: 'vertical',
    left: 'left',
    type: 'scroll',
    textStyle: { fontSize: 12 }
  },
  series: [
    {
      name: 'Job Distribution',
      type: 'pie',
      radius: ['40%', '70%'],
      center: ['55%', '50%'],
      avoidLabelOverlap: true,
      itemStyle: {
        borderRadius: 4,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: {
        show: false
      },
      emphasis: {
        label: {
          show: true,
          fontSize: 14,
          fontWeight: 'bold'
        }
      },
      data: jobDistribution.value.map((item) => ({
        name: item.industry,
        value: item.count
      }))
    }
  ]
}))

const lineChartOption = computed<EChartsOption>(() => ({
  tooltip: {
    trigger: 'axis'
  },
  grid: {
    left: '3%',
    right: '4%',
    bottom: '3%',
    containLabel: true
  },
  xAxis: {
    type: 'category',
    data: monthlyTrend.value.map((item) => item.month),
    boundaryGap: false
  },
  yAxis: {
    type: 'value'
  },
  series: [
    {
      name: 'Applications',
      type: 'line',
      data: monthlyTrend.value.map((item) => item.count),
      smooth: true,
      lineStyle: {
        color: '#67c23a',
        width: 3
      },
      itemStyle: {
        color: '#67c23a'
      },
      areaStyle: {
        color: {
          type: 'linear',
          x: 0,
          y: 0,
          x2: 0,
          y2: 1,
          colorStops: [
            { offset: 0, color: 'rgba(103, 194, 58, 0.3)' },
            { offset: 1, color: 'rgba(103, 194, 58, 0.02)' }
          ]
        }
      }
    }
  ]
}))

// --- Helpers ---
function formatDate(dateStr: string): string {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  const mm = String(d.getMonth() + 1).padStart(2, '0')
  const dd = String(d.getDate()).padStart(2, '0')
  return `${mm}-${dd}`
}

// --- Fetch Data ---
async function fetchData() {
  loading.value = true
  error.value = null

  try {
    const [statsRes, collegeRes, industryRes, trendRes, pendingEntRes, pendingPosRes] =
      await Promise.allSettled([
        getAdminStats(),
        getEmploymentRateByCollege(),
        getJobDistributionByIndustry(),
        getMonthlyTrend(),
        getEnterpriseAuditList({ status: 'pending', page: 1, pageSize: 5 }),
        getPositionAuditList({ status: 'pending', page: 1, pageSize: 5 })
      ])

    if (statsRes.status === 'fulfilled') {
      const data = statsRes.value.data
      stats.value = {
        totalStudents: data.totalStudents ?? 0,
        employmentRate: data.employmentRate ?? 0,
        averageSalary: data.averageSalary ?? 0,
        registeredCompanies: data.registeredCompanies ?? 0,
        activePositions: data.activePositions ?? 0,
        totalApplications: data.totalApplications ?? 0
      }
      recentRegistrations.value = data.recentRegistrations ?? []
    } else {
      console.error('Failed to load stats:', statsRes.reason)
    }

    if (collegeRes.status === 'fulfilled') {
      employmentRateByCollege.value = collegeRes.value.data ?? []
    } else {
      console.error('Failed to load college rates:', collegeRes.reason)
    }

    if (industryRes.status === 'fulfilled') {
      jobDistribution.value = industryRes.value.data ?? []
    } else {
      console.error('Failed to load industry distribution:', industryRes.reason)
    }

    if (trendRes.status === 'fulfilled') {
      monthlyTrend.value = trendRes.value.data ?? []
    } else {
      console.error('Failed to load monthly trend:', trendRes.reason)
    }

    if (pendingEntRes.status === 'fulfilled') {
      const records = pendingEntRes.value.data?.records ?? []
      pendingEnterprises.value = records.slice(0, 5)
    } else {
      console.error('Failed to load pending enterprises:', pendingEntRes.reason)
    }

    if (pendingPosRes.status === 'fulfilled') {
      const records = pendingPosRes.value.data?.records ?? []
      pendingPositions.value = records.slice(0, 5)
    } else {
      console.error('Failed to load pending positions:', pendingPosRes.reason)
    }
  } catch (err: any) {
    error.value = err?.message || 'Failed to fetch dashboard data'
    ElMessage.error(error.value)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped lang="scss">
.dashboard-view {
  position: relative;
  min-height: 400px;
}

.loading-overlay {
  padding: 20px;
}

.stats-row {
  margin-bottom: 16px;
}

.stat-card {
  margin-bottom: 16px;
  :deep(.el-card__body) {
    padding: 16px;
  }
}

.stat-inner {
  display: flex;
  align-items: center;
  gap: 12px;
}

.stat-icon {
  flex-shrink: 0;
}

.stat-info {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.stat-label {
  font-size: 12px;
  color: #909399;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.stat-value {
  font-size: 20px;
  font-weight: 700;
  color: #303133;
  line-height: 1.3;
}

.charts-row {
  margin-bottom: 16px;
}

.chart-col {
  margin-bottom: 16px;
}

.card-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.bottom-row {
  margin-bottom: 16px;
}

.bottom-col {
  margin-bottom: 16px;
}

.empty-state {
  padding: 20px 0;
}

.pending-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.pending-section-title {
  font-size: 13px;
  font-weight: 600;
  color: #606266;
  margin: 0 0 8px 0;
}

.pending-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 6px 0;
  border-bottom: 1px solid #f0f0f0;
}

.pending-name {
  font-size: 13px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  flex: 1;
  margin-right: 8px;
}

.pending-section:last-child {
  margin-top: 8px;
}

.error-state {
  display: flex;
  justify-content: center;
  padding: 60px 20px;
}
</style>
