<template>
  <div v-loading="loading" class="dashboard">
    <!-- Stats Cards -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="24" :sm="12" :md="6" v-for="stat in stats" :key="stat.label">
        <el-card shadow="hover" class="stat-card" :style="`border-left: 4px solid ${stat.color}`">
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-label">{{ stat.label }}</div>
              <div class="stat-value" :style="{ color: stat.color }">{{ stat.count }}</div>
            </div>
            <div class="stat-icon" :style="{ background: stat.color + '18', color: stat.color }">
              <el-icon :size="28">
                <component :is="stat.icon" />
              </el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="content-row">
      <!-- Funnel Chart -->
      <el-col :xs="24" :lg="14" class="mb-20">
        <el-card shadow="hover">
          <template #header>
            <span class="card-title">Application Funnel</span>
          </template>
          <v-chart :option="chartOption" autoresize style="height: 320px" />
        </el-card>
      </el-col>

      <!-- Upcoming Interviews -->
      <el-col :xs="24" :lg="10" class="mb-20">
        <el-card shadow="hover">
          <template #header>
            <span class="card-title">Upcoming Interviews</span>
          </template>
          <div v-if="upcomingInterviews.length === 0" class="empty-state">
            <el-icon :size="40" color="#c0c4cc"><Calendar /></el-icon>
            <p>No upcoming interviews</p>
          </div>
          <div v-else class="interview-list">
            <div v-for="item in upcomingInterviews" :key="item.id" class="interview-item">
              <div class="interview-time">
                <div class="time-badge">{{ dayjs(item.interviewTime).format('MM/DD') }}</div>
                <div class="time-hour">{{ dayjs(item.interviewTime).format('HH:mm') }}</div>
              </div>
              <div class="interview-info">
                <div class="company-name">{{ item.companyName }}</div>
                <div class="position-name">{{ item.positionName }}</div>
              </div>
              <el-tag :type="getInterviewStatusType(item.status)" size="small">
                {{ item.status }}
              </el-tag>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <!-- Recent Activity -->
      <el-col :xs="24" :lg="14" class="mb-20">
        <el-card shadow="hover">
          <template #header>
            <span class="card-title">Recent Activity</span>
          </template>
          <div v-if="recentActivity.length === 0" class="empty-state">
            <el-icon :size="40" color="#c0c4cc"><Tickets /></el-icon>
            <p>No activity yet</p>
          </div>
          <div v-else class="activity-list">
            <div v-for="(item, index) in recentActivity" :key="index" class="activity-item">
              <div class="activity-dot" :style="{ background: getStatusColor(item.status) }" />
              <div class="activity-content">
                <div class="activity-main">
                  <span class="activity-company">{{ item.companyName }}</span>
                  <span class="activity-divider">-</span>
                  <span class="activity-position">{{ item.positionName }}</span>
                </div>
                <div class="activity-meta">
                  <el-tag :type="getStatusTagType(item.status)" size="small">{{ item.status }}</el-tag>
                  <span class="activity-date">{{ dayjs(item.createdAt).format('YYYY-MM-DD HH:mm') }}</span>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- Quick Actions -->
      <el-col :xs="24" :lg="10" class="mb-20">
        <el-card shadow="hover">
          <template #header>
            <span class="card-title">Quick Actions</span>
          </template>
          <div class="quick-actions">
            <el-button type="primary" size="large" class="action-btn" @click="$router.push('/public/positions')">
              <el-icon><Search /></el-icon>
              Browse Jobs
            </el-button>
            <el-button type="success" size="large" class="action-btn" @click="$router.push('/student/resumes')">
              <el-icon><Document /></el-icon>
              My Resumes
            </el-button>
            <el-button type="warning" size="large" class="action-btn" @click="$router.push('/student/applications')">
              <el-icon><List /></el-icon>
              Applications
            </el-button>
            <el-button type="info" size="large" class="action-btn" @click="$router.push('/student/interviews')">
              <el-icon><AlarmClock /></el-icon>
              Interviews
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import dayjs from 'dayjs'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { BarChart } from 'echarts/charts'
import { TooltipComponent, GridComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { getDashboard as getStudentStats } from '@/api/student'
import { listStudentApplications as getStudentActivity } from '@/api/application'
import { listStudentInterviews as getUpcomingInterviews } from '@/api/interview'

use([BarChart, TooltipComponent, GridComponent, CanvasRenderer])

interface StatItem {
  label: string
  count: number
  icon: string
  color: string
  key: string
}

interface ActivityItem {
  companyName: string
  positionName: string
  status: string
  createdAt: string
}

interface InterviewItem {
  id: number
  companyName: string
  positionName: string
  interviewTime: string
  status: string
}

interface StatsData {
  totalApplications: number
  viewed: number
  interviews: number
  offers: number
  statusDistribution: Record<string, number>
}

const router = useRouter()
const loading = ref(false)
const statsData = ref<StatsData>({
  totalApplications: 0,
  viewed: 0,
  interviews: 0,
  offers: 0,
  statusDistribution: {}
})
const recentActivity = ref<ActivityItem[]>([])
const upcomingInterviews = ref<InterviewItem[]>([])

const stats = computed<StatItem[]>(() => [
  { label: 'Total Applications', count: statsData.value.totalApplications, icon: 'Document', color: '#409eff', key: 'totalApplications' },
  { label: 'Viewed', count: statsData.value.viewed, icon: 'View', color: '#00c9db', key: 'viewed' },
  { label: 'Interviews', count: statsData.value.interviews, icon: 'AlarmClock', color: '#9b59b6', key: 'interviews' },
  { label: 'Offers', count: statsData.value.offers, icon: 'Trophy', color: '#67c23a', key: 'offers' }
])

const funnelStages = ['Applied', 'Viewed', 'Screening', 'Interview', 'Offer']

const chartOption = computed(() => {
  const dist = statsData.value.statusDistribution
  const values = funnelStages.map(s => dist[s] || 0)

  return {
    tooltip: {
      trigger: 'axis' as const,
      axisPointer: { type: 'shadow' as const }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category' as const,
      data: funnelStages,
      axisLabel: { fontSize: 12 }
    },
    yAxis: {
      type: 'value' as const
    },
    series: [
      {
        name: 'Applications',
        type: 'bar' as const,
        data: values.map((v, i) => ({
          value: v,
          itemStyle: {
            color: ['#409eff', '#00c9db', '#9b59b6', '#e67e22', '#67c23a'][i],
            borderRadius: [4, 4, 0, 0]
          }
        })),
        barWidth: '50%',
        label: {
          show: true,
          position: 'top',
          formatter: (p: { value: number }) => p.value || 0
        }
      }
    ]
  }
})

function getStatusColor(status: string): string {
  const map: Record<string, string> = {
    Applied: '#409eff',
    Viewed: '#00c9db',
    Screening: '#9b59b6',
    Interview: '#e67e22',
    Offer: '#67c23a',
    Rejected: '#f56c6c',
    Accepted: '#67c23a'
  }
  return map[status] || '#909399'
}

function getStatusTagType(status: string): 'primary' | 'info' | 'warning' | 'success' | 'danger' {
  const map: Record<string, 'primary' | 'info' | 'warning' | 'success' | 'danger'> = {
    Applied: 'primary',
    Viewed: 'info',
    Screening: 'warning',
    Interview: 'warning',
    Offer: 'success',
    Rejected: 'danger',
    Accepted: 'success'
  }
  return map[status] || 'info'
}

function getInterviewStatusType(status: string): 'primary' | 'info' | 'warning' | 'success' | 'danger' {
  const map: Record<string, 'primary' | 'info' | 'warning' | 'success' | 'danger'> = {
    pending: 'warning',
    confirmed: 'success',
    completed: 'info',
    cancelled: 'danger'
  }
  return map[status] || 'info'
}

async function fetchData() {
  loading.value = true
  try {
    const [statsRes, activityRes, interviewsRes] = await Promise.all([
      getStudentStats(),
      getStudentActivity(),
      getUpcomingInterviews()
    ])
    const stats = statsRes.data || statsRes
    statsData.value = {
      totalApplications: stats.totalApplications ?? 0,
      viewed: stats.viewed ?? 0,
      interviews: stats.interviews ?? 0,
      offers: stats.offers ?? 0,
      statusDistribution: stats.statusDistribution ?? {}
    }

    const activity = activityRes.data || activityRes
    recentActivity.value = Array.isArray(activity) ? activity : (activity.list || activity.records || [])

    const interviews = interviewsRes.data || interviewsRes
    upcomingInterviews.value = Array.isArray(interviews) ? interviews : (interviews.list || interviews.records || [])
  } catch (error) {
    console.error('Failed to load dashboard data:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped lang="scss">
.dashboard {
  .stats-row {
    margin-bottom: 20px;
  }

  .stat-card {
    border-radius: 8px;
    transition: transform 0.2s;

    &:hover {
      transform: translateY(-2px);
    }

    :deep(.el-card__body) {
      padding: 20px;
    }
  }

  .stat-content {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .stat-info {
    .stat-label {
      font-size: 14px;
      color: #909399;
      margin-bottom: 8px;
    }

    .stat-value {
      font-size: 28px;
      font-weight: 700;
    }
  }

  .stat-icon {
    width: 56px;
    height: 56px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
  }

  .content-row {
    margin-bottom: 0;
  }

  .mb-20 {
    margin-bottom: 20px;
  }

  .card-title {
    font-size: 16px;
    font-weight: 600;
    color: #303133;
  }

  .empty-state {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 40px 0;
    color: #909399;
    font-size: 14px;

    p {
      margin-top: 12px;
    }
  }

  .interview-list {
    .interview-item {
      display: flex;
      align-items: center;
      gap: 16px;
      padding: 12px 0;
      border-bottom: 1px solid #f0f0f0;

      &:last-child {
        border-bottom: none;
      }
    }

    .interview-time {
      text-align: center;
      min-width: 56px;

      .time-badge {
        font-size: 14px;
        font-weight: 600;
        color: #303133;
      }

      .time-hour {
        font-size: 12px;
        color: #909399;
        margin-top: 2px;
      }
    }

    .interview-info {
      flex: 1;

      .company-name {
        font-size: 14px;
        font-weight: 500;
        color: #303133;
      }

      .position-name {
        font-size: 12px;
        color: #909399;
        margin-top: 2px;
      }
    }
  }

  .activity-list {
    .activity-item {
      display: flex;
      gap: 12px;
      padding: 12px 0;
      border-bottom: 1px solid #f0f0f0;

      &:last-child {
        border-bottom: none;
      }

      &:first-child {
        padding-top: 0;
      }
    }

    .activity-dot {
      width: 10px;
      height: 10px;
      border-radius: 50%;
      margin-top: 6px;
      flex-shrink: 0;
    }

    .activity-content {
      flex: 1;
    }

    .activity-main {
      font-size: 14px;
      margin-bottom: 4px;

      .activity-company {
        font-weight: 500;
        color: #303133;
      }

      .activity-divider {
        margin: 0 6px;
        color: #c0c4cc;
      }

      .activity-position {
        color: #606266;
      }
    }

    .activity-meta {
      display: flex;
      align-items: center;
      gap: 12px;

      .activity-date {
        font-size: 12px;
        color: #c0c4cc;
      }
    }
  }

  .quick-actions {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 12px;

    .action-btn {
      height: 80px;
      font-size: 15px;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      gap: 6px;
      border-radius: 8px;

      .el-icon {
        font-size: 24px;
      }
    }
  }
}
</style>
