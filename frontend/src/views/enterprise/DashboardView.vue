<template>
  <div class="dashboard-view" v-loading="loading">
    <!-- Stats Row -->
    <el-row :gutter="16" class="stats-row">
      <el-col :xs="12" :sm="6" v-for="stat in statsCards" :key="stat.label">
        <el-card shadow="hover" class="stat-card" @click="stat.onClick">
          <div class="stat-content">
            <div class="stat-info">
              <p class="stat-label">{{ stat.label }}</p>
              <p class="stat-value">{{ stat.value }}</p>
            </div>
            <div class="stat-icon" :style="{ background: stat.bgColor }">
              <el-icon :size="28" :color="stat.iconColor">
                <component :is="stat.icon" />
              </el-icon>
            </div>
          </div>
          <div v-if="stat.trendText" class="stat-trend" :class="stat.trendType">
            <el-icon :size="12">
              <Top v-if="stat.trendType === 'up'" />
              <Bottom v-else-if="stat.trendType === 'down'" />
            </el-icon>
            <span>{{ stat.trendText }}</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Charts & Tables Row -->
    <el-row :gutter="16" class="content-row">
      <!-- Recruitment Funnel Chart -->
      <el-col :xs="24" :lg="16" class="mb-16">
        <el-card shadow="never" class="section-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">Recruitment Funnel</span>
              <el-tag size="small" type="info">{{ totalApplications }} total applications this period</el-tag>
            </div>
          </template>
          <v-chart :option="funnelOption" autoresize style="height: 350px" />
        </el-card>
      </el-col>

      <!-- Upcoming Interviews -->
      <el-col :xs="24" :lg="8" class="mb-16">
        <el-card shadow="never" class="section-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">Upcoming Interviews</span>
              <el-button text size="small" @click="$router.push('/enterprise/interviews')">
                View All
              </el-button>
            </div>
          </template>
          <div v-if="upcomingInterviews.length > 0" class="interview-list">
            <el-timeline>
              <el-timeline-item
                v-for="item in upcomingInterviews"
                :key="item.id"
                :timestamp="formatInterviewTime(item)"
                placement="top"
                :color="item.status === 'confirmed' ? '#67c23a' : '#e6a23c'"
              >
                <div class="interview-item">
                  <p class="interview-student">{{ item.studentName }}</p>
                  <p class="interview-position text-secondary">{{ item.positionTitle }}</p>
                  <el-tag size="small" :type="item.status === 'confirmed' ? 'success' : 'warning'">
                    {{ item.status === 'confirmed' ? 'Confirmed' : 'Pending' }}
                  </el-tag>
                </div>
              </el-timeline-item>
            </el-timeline>
          </div>
          <el-empty v-else description="No upcoming interviews" :image-size="80" />
        </el-card>
      </el-col>
    </el-row>

    <!-- Recent Applications -->
    <el-row>
      <el-col :span="24">
        <el-card shadow="never" class="section-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">Recent Applications</span>
              <el-button text size="small" @click="$router.push('/enterprise/applications')">
                View All
              </el-button>
            </div>
          </template>
          <el-table
            v-if="recentApplications.length > 0"
            :data="recentApplications"
            stripe
            style="width: 100%"
          >
            <el-table-column prop="studentName" label="Student Name" min-width="140" />
            <el-table-column prop="positionTitle" label="Position" min-width="180">
              <template #default="{ row }">
                <span class="link-like" @click="$router.push(`/positions/${row.positionId}`)">
                  {{ row.positionTitle }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="appliedDate" label="Applied Date" width="180">
              <template #default="{ row }">
                {{ formatDate(row.appliedDate) }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="Status" width="130">
              <template #default="{ row }">
                <el-tag :type="applicationStatusType(row.status)" size="small">
                  {{ applicationStatusLabel(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="Action" width="100" fixed="right">
              <template #default="{ row }">
                <el-button text size="small" @click="$router.push(`/enterprise/applications`)">
                  View
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-else description="No applications yet" :image-size="80" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Top, Bottom, Briefcase, Document, Calendar, Tickets } from '@element-plus/icons-vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { BarChart } from 'echarts/charts'
import { GridComponent, TooltipComponent, LegendComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'

import { getDashboard as getEnterpriseStats } from '@/api/enterprise'
import dayjs from 'dayjs'

// Register ECharts components
use([BarChart, GridComponent, TooltipComponent, LegendComponent, CanvasRenderer])

/* ─── Types ────────────────────────────────────────── */
interface StatsData {
  activePositions: number
  totalApplications: number
  interviewsToday: number
  offersSent: number
  funnel: {
    applications: number
    screened: number
    interviewed: number
    offered: number
    hired: number
  }
  recentApplications: ApplicationItem[]
  upcomingInterviews: InterviewItem[]
}

interface ApplicationItem {
  id: number
  studentName: string
  positionTitle: string
  positionId: number
  appliedDate: string
  status: string
}

interface InterviewItem {
  id: number
  studentName: string
  positionTitle: string
  status: string
  interviewDate: string
  startTime?: string
  endTime?: string
}

interface StatCard {
  label: string
  value: string | number
  icon: any
  bgColor: string
  iconColor: string
  trendText?: string
  trendType?: 'up' | 'down'
  onClick?: () => void
}

/* ─── Router ───────────────────────────────────────── */
const router = useRouter()

/* ─── State ────────────────────────────────────────── */
const loading = ref(true)
const stats = ref<StatsData>({
  activePositions: 0,
  totalApplications: 0,
  interviewsToday: 0,
  offersSent: 0,
  funnel: {
    applications: 0,
    screened: 0,
    interviewed: 0,
    offered: 0,
    hired: 0
  },
  recentApplications: [],
  upcomingInterviews: []
})

const totalApplications = computed(() => stats.value.funnel.applications)
const recentApplications = computed(() => stats.value.recentApplications)
const upcomingInterviews = computed(() => stats.value.upcomingInterviews)

/* ─── Stats Cards ──────────────────────────────────── */
const statsCards = computed<StatCard[]>(() => [
  {
    label: 'Active Positions',
    value: stats.value.activePositions,
    icon: Briefcase,
    bgColor: '#e6f7ff',
    iconColor: '#1890ff',
    onClick: () => router.push('/enterprise/positions')
  },
  {
    label: 'Total Applications',
    value: stats.value.totalApplications,
    icon: Document,
    bgColor: '#fff7e6',
    iconColor: '#fa8c16',
    onClick: () => router.push('/enterprise/applications')
  },
  {
    label: 'Interviews Today',
    value: stats.value.interviewsToday,
    icon: Calendar,
    bgColor: '#f6ffed',
    iconColor: '#52c41a',
    onClick: () => router.push('/enterprise/interviews')
  },
  {
    label: 'Offers Sent',
    value: stats.value.offersSent,
    icon: Tickets,
    bgColor: '#f0f5ff',
    iconColor: '#2f54eb',
    onClick: () => router.push('/enterprise/offers')
  }
])

/* ─── Funnel Chart Option ──────────────────────────── */
const funnelOption = computed(() => {
  const f = stats.value.funnel
  return {
    tooltip: {
      trigger: 'axis' as const,
      axisPointer: { type: 'shadow' as const }
    },
    grid: {
      left: '3%',
      right: '8%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category' as const,
      data: ['Applications', 'Screened', 'Interviewed', 'Offered', 'Hired'],
      axisLabel: { fontSize: 13, fontWeight: 500 }
    },
    yAxis: {
      type: 'value' as const,
      minInterval: 1
    },
    series: [
      {
        type: 'bar' as const,
        data: [
          { value: f.applications, itemStyle: { color: '#1890ff' } },
          { value: f.screened, itemStyle: { color: '#52c41a' } },
          { value: f.interviewed, itemStyle: { color: '#fa8c16' } },
          { value: f.offered, itemStyle: { color: '#722ed1' } },
          { value: f.hired, itemStyle: { color: '#eb2f96' } }
        ],
        barWidth: '48%',
        borderRadius: [6, 6, 0, 0],
        label: {
          show: true,
          position: 'top',
          fontWeight: 600,
          fontSize: 14
        }
      }
    ]
  }
})

/* ─── Helpers ──────────────────────────────────────── */
function applicationStatusType(status: string): string {
  const map: Record<string, string> = {
    pending: 'warning',
    screening: 'info',
    interview: 'primary',
    offered: 'success',
    rejected: 'danger',
    withdrawn: 'info',
    hired: 'success'
  }
  return map[status] || 'info'
}

function applicationStatusLabel(status: string): string {
  const map: Record<string, string> = {
    pending: 'Pending',
    screening: 'Screening',
    interview: 'Interview',
    offered: 'Offered',
    rejected: 'Rejected',
    withdrawn: 'Withdrawn',
    hired: 'Hired'
  }
  return map[status] || status
}

function formatDate(dateStr?: string): string {
  if (!dateStr) return '-'
  return dayjs(dateStr).format('YYYY-MM-DD HH:mm')
}

function formatInterviewTime(item: InterviewItem): string {
  const date = dayjs(item.interviewDate).format('MM/DD')
  const start = item.startTime ? ` ${item.startTime}` : ''
  return `${date}${start}`
}

/* ─── Load Data ────────────────────────────────────── */
async function loadStats() {
  loading.value = true
  try {
    const res = await getEnterpriseStats()
    const data = res.data || res
    stats.value = {
      activePositions: data.activePositions ?? 0,
      totalApplications: data.totalApplications ?? 0,
      interviewsToday: data.interviewsToday ?? 0,
      offersSent: data.offersSent ?? 0,
      funnel: {
        applications: data.funnel?.applications ?? 0,
        screened: data.funnel?.screened ?? 0,
        interviewed: data.funnel?.interviewed ?? 0,
        offered: data.funnel?.offered ?? 0,
        hired: data.funnel?.hired ?? 0
      },
      recentApplications: data.recentApplications ?? [],
      upcomingInterviews: data.upcomingInterviews ?? []
    }
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to load dashboard data')
  } finally {
    loading.value = false
  }
}

/* ─── Lifecycle ────────────────────────────────────── */
onMounted(() => {
  loadStats()
})
</script>

<style scoped lang="scss">
.dashboard-view {
  min-height: 60vh;

  .stats-row {
    margin-bottom: 16px;

    .stat-card {
      border-radius: 8px;
      cursor: pointer;
      transition: all 0.25s ease;

      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 6px 20px rgba(0, 0, 0, 0.08);
      }

      .stat-content {
        display: flex;
        justify-content: space-between;
        align-items: flex-start;

        .stat-info {
          .stat-label {
            font-size: 13px;
            color: #909399;
            margin: 0 0 8px 0;
          }

          .stat-value {
            font-size: 28px;
            font-weight: 700;
            color: #303133;
            margin: 0;
            line-height: 1.2;
          }
        }

        .stat-icon {
          width: 52px;
          height: 52px;
          border-radius: 12px;
          display: flex;
          align-items: center;
          justify-content: center;
          flex-shrink: 0;
        }
      }

      .stat-trend {
        margin-top: 12px;
        font-size: 12px;
        display: flex;
        align-items: center;
        gap: 4px;

        &.up {
          color: #52c41a;
        }

        &.down {
          color: #ff4d4f;
        }
      }
    }
  }

  .content-row {
    margin-bottom: 0;
  }

  .mb-16 {
    margin-bottom: 16px;
  }

  .section-card {
    border-radius: 8px;
    height: 100%;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .card-title {
        font-size: 16px;
        font-weight: 600;
        color: #303133;
      }
    }
  }

  .interview-list {
    padding: 0 4px;

    .interview-item {
      .interview-student {
        font-weight: 600;
        font-size: 14px;
        margin: 0 0 4px 0;
        color: #303133;
      }

      .interview-position {
        font-size: 12px;
        margin: 0 0 6px 0;
      }
    }
  }

  .link-like {
    color: #409eff;
    cursor: pointer;

    &:hover {
      color: #66b1ff;
    }
  }
}
</style>
