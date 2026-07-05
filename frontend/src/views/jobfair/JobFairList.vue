<template>
  <div class="jobfair-list-page">
    <!-- Hero Banner -->
    <div class="hero-banner">
      <div class="hero-content">
        <h1 class="hero-title">Job Fairs</h1>
        <p class="hero-subtitle">Connect with top employers and explore career opportunities on campus</p>
      </div>
    </div>

    <!-- Loading State -->
    <div v-if="loading" class="loading-state">
      <el-skeleton :rows="5" animated />
    </div>

    <!-- Error State -->
    <div v-else-if="error" class="error-state">
      <el-result icon="error" title="Failed to load job fairs" :sub-title="error">
        <template #extra>
          <el-button type="primary" @click="fetchJobFairs">Retry</el-button>
        </template>
      </el-result>
    </div>

    <!-- Empty State -->
    <div v-else-if="jobFairs.length === 0" class="empty-state">
      <el-empty description="No job fairs available at the moment">
        <template #image>
          <el-icon :size="80" color="#c0c4cc"><Promotion /></el-icon>
        </template>
        <p class="empty-hint">Check back later for upcoming career fairs and recruitment events.</p>
      </el-empty>
    </div>

    <!-- Job Fair Cards -->
    <div v-else class="fair-list">
      <div
        v-for="fair in jobFairs"
        :key="fair.id"
        class="fair-card"
        @click="viewDetail(fair.id)"
      >
        <div class="fair-card-header">
          <div class="fair-type-badge" :class="'type-' + (fair.type || 1)">
            {{ typeLabels[fair.type] || 'Offline' }}
          </div>
          <div class="fair-status" :class="'status-' + (fair.status || 0)">
            {{ statusLabels[fair.status] || 'Active' }}
          </div>
        </div>

        <h3 class="fair-title">{{ fair.title }}</h3>
        <p class="fair-desc" v-if="fair.description">{{ truncate(fair.description, 120) }}</p>

        <div class="fair-meta">
          <div class="meta-item">
            <el-icon><Calendar /></el-icon>
            <span>{{ formatDateRange(fair.startTime, fair.endTime) }}</span>
          </div>
          <div class="meta-item" v-if="fair.location">
            <el-icon><Location /></el-icon>
            <span>{{ fair.location }}</span>
          </div>
          <div class="meta-item" v-if="fair.onlineUrl">
            <el-icon><Monitor /></el-icon>
            <span>Online</span>
          </div>
        </div>

        <div class="fair-stats">
          <div class="stat-item">
            <span class="stat-value">{{ fair.currentEnterprises || 0 }}</span>
            <span class="stat-label">Enterprises</span>
          </div>
          <div class="stat-item">
            <span class="stat-value">{{ fair.currentStudents || 0 }}</span>
            <span class="stat-label">Students</span>
          </div>
          <div class="stat-item">
            <span class="stat-value">{{ fair.maxEnterprises || '-' }}</span>
            <span class="stat-label">Capacity</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Calendar, Location, Monitor, Promotion } from '@element-plus/icons-vue'
import { listJobFairs } from '@/api/jobfair'

interface JobFair {
  id: number
  title: string
  type: number
  description: string
  startTime: string
  endTime: string
  location: string
  onlineUrl: string
  maxEnterprises: number
  currentEnterprises: number
  maxStudents: number
  currentStudents: number
  status: number
  coverUrl: string
}

const router = useRouter()
const loading = ref(true)
const error = ref<string | null>(null)
const jobFairs = ref<JobFair[]>([])

const typeLabels: Record<number, string> = {
  1: 'Offline',
  2: 'Online',
  3: 'Hybrid'
}

const statusLabels: Record<number, string> = {
  0: 'Draft',
  1: 'Active',
  2: 'Ended',
  3: 'Cancelled'
}

function truncate(text: string, maxLen: number): string {
  if (text.length <= maxLen) return text
  return text.slice(0, maxLen) + '...'
}

function formatDateRange(start: string, end: string): string {
  if (!start) return 'TBD'
  const s = new Date(start)
  const options: Intl.DateTimeFormatOptions = { month: 'short', day: 'numeric', year: 'numeric' }
  if (!end) return s.toLocaleDateString('en-US', options)
  const e = new Date(end)
  return `${s.toLocaleDateString('en-US', options)} - ${e.toLocaleDateString('en-US', options)}`
}

function viewDetail(id: number) {
  router.push(`/job-fairs/${id}`)
}

async function fetchJobFairs() {
  loading.value = true
  error.value = null
  try {
    const res = await listJobFairs()
    jobFairs.value = res.data || []
  } catch (err: any) {
    error.value = err?.message || 'Failed to load job fairs'
    ElMessage.error(error.value)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchJobFairs()
})
</script>

<style scoped lang="scss">
.jobfair-list-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px 0;
}

.hero-banner {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 16px;
  padding: 48px 40px;
  margin-bottom: 32px;

  .hero-content {
    text-align: center;
  }

  .hero-title {
    font-size: 32px;
    font-weight: 700;
    color: #fff;
    margin: 0 0 12px 0;
  }

  .hero-subtitle {
    font-size: 16px;
    color: rgba(255, 255, 255, 0.85);
    margin: 0;
  }
}

.loading-state {
  padding: 40px 20px;
}

.error-state {
  display: flex;
  justify-content: center;
  padding: 60px 20px;
}

.empty-state {
  padding: 60px 20px;
  text-align: center;

  .empty-hint {
    color: #909399;
    font-size: 14px;
    margin-top: 8px;
  }
}

.fair-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(360px, 1fr));
  gap: 20px;
}

.fair-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid #ebeef5;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 12px 32px rgba(0, 0, 0, 0.1);
    border-color: #409eff;
  }

  .fair-card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
  }

  .fair-type-badge {
    display: inline-flex;
    align-items: center;
    padding: 4px 12px;
    border-radius: 20px;
    font-size: 12px;
    font-weight: 600;

    &.type-1 {
      background: #ecf5ff;
      color: #409eff;
    }
    &.type-2 {
      background: #f0f9eb;
      color: #67c23a;
    }
    &.type-3 {
      background: #fdf6ec;
      color: #e6a23c;
    }
  }

  .fair-status {
    font-size: 12px;
    font-weight: 500;

    &.status-1 {
      color: #67c23a;
    }
  }

  .fair-title {
    font-size: 18px;
    font-weight: 600;
    color: #303133;
    margin: 0 0 8px 0;
  }

  .fair-desc {
    font-size: 14px;
    color: #909399;
    margin: 0 0 16px 0;
    line-height: 1.5;
  }

  .fair-meta {
    display: flex;
    flex-wrap: wrap;
    gap: 16px;
    margin-bottom: 16px;

    .meta-item {
      display: flex;
      align-items: center;
      gap: 4px;
      font-size: 13px;
      color: #606266;

      .el-icon {
        color: #409eff;
      }
    }
  }

  .fair-stats {
    display: flex;
    gap: 24px;
    padding-top: 16px;
    border-top: 1px solid #f0f0f0;

    .stat-item {
      display: flex;
      flex-direction: column;
      align-items: center;

      .stat-value {
        font-size: 18px;
        font-weight: 700;
        color: #303133;
      }

      .stat-label {
        font-size: 12px;
        color: #909399;
        margin-top: 2px;
      }
    }
  }
}
</style>
