<template>
  <div class="position-manage" v-loading="loading">
    <!-- Header -->
    <div class="page-header">
      <div class="header-left">
        <h2 class="page-title">Position Management</h2>
        <span class="page-desc text-secondary">Manage your job postings</span>
      </div>
      <el-button type="primary" size="large" @click="handleCreate">
        <el-icon class="mr-4"><Plus /></el-icon>
        Create Position
      </el-button>
    </div>

    <!-- Filters -->
    <el-card shadow="never" class="filter-card">
      <el-form :model="filter" label-width="80px" size="default">
        <el-row :gutter="16" align="middle">
          <el-col :xs="24" :sm="12" :md="8">
            <el-form-item label="Status">
              <el-select v-model="filter.status" placeholder="All Status" clearable class="w-full" @change="handleFilter">
                <el-option label="All Status" value="" />
                <el-option label="Draft" value="draft" />
                <el-option label="Under Review" value="pending" />
                <el-option label="Published" value="published" />
                <el-option label="Offline" value="offline" />
                <el-option label="Expired" value="expired" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="12" :sm="6" :md="4">
            <el-button @click="handleResetFilter">Reset</el-button>
          </el-col>
        </el-row>
      </el-form>
    </el-card>

    <!-- Table -->
    <el-card shadow="never" class="table-card">
      <el-table
        :data="positions"
        stripe
        style="width: 100%"
        @expand-change="handleExpandChange"
        :row-key="(row: any) => row.id"
      >
        <el-table-column type="expand" width="50">
          <template #default="{ row }">
            <div v-loading="row._statsLoading" class="expanded-stats">
              <el-row :gutter="16">
                <el-col :span="12">
                  <div class="expand-stat-item">
                    <span class="stat-label">Views</span>
                    <span class="stat-value">{{ row._stats?.views ?? '-' }}</span>
                  </div>
                </el-col>
                <el-col :span="12">
                  <div class="expand-stat-item">
                    <span class="stat-label">Applications</span>
                    <span class="stat-value">{{ row._stats?.applications ?? '-' }}</span>
                  </div>
                </el-col>
              </el-row>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="title" label="Title" min-width="180">
          <template #default="{ row }">
            <span class="link-like" @click="$router.push(`/positions/${row.id}`)">{{ row.title }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="category" label="Category" width="140">
          <template #default="{ row }">
            {{ categoryLabel(row.category) }}
          </template>
        </el-table-column>

        <el-table-column prop="type" label="Type" width="120">
          <template #default="{ row }">
            <el-tag :type="row.type === 'full_time' ? 'primary' : row.type === 'intern' ? 'success' : 'warning'" size="small">
              {{ typeLabel(row.type) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="headcount" label="Headcount" width="100" align="center" />

        <el-table-column label="Applications" width="130" align="center">
          <template #default="{ row }">
            <el-button
              v-if="(row.applicationCount ?? row.applications) > 0"
              text
              size="small"
              type="primary"
              @click="$router.push('/enterprise/applications')"
            >
              {{ row.applicationCount ?? row.applications ?? 0 }}
            </el-button>
            <span v-else>-</span>
          </template>
        </el-table-column>

        <el-table-column prop="status" label="Status" width="130">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="publishDate" label="Publish Date" width="140">
          <template #default="{ row }">
            {{ formatDate(row.publishDate || row.createdAt) }}
          </template>
        </el-table-column>

        <el-table-column label="Actions" width="220" fixed="right">
          <template #default="{ row }">
            <el-button text size="small" type="primary" @click="handleEdit(row)">
              Edit
            </el-button>
            <el-button
              v-if="row.status === 'published'"
              text
              size="small"
              type="warning"
              @click="handleOffline(row)"
            >
              Offline
            </el-button>
            <el-button
              v-if="row.status === 'offline' || row.status === 'expired'"
              text
              size="small"
              type="success"
              @click="handleRepublish(row)"
            >
              Republish
            </el-button>
            <el-button
              v-if="row.status === 'draft' || row.status === 'pending'"
              text
              size="small"
              type="warning"
              @click="handleOffline(row)"
            >
              Offline
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- Pagination -->
      <div v-if="total > 0" class="pagination-wrapper">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 30, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @current-change="onPageChange"
          @size-change="onSizeChange"
        />
      </div>

      <el-empty v-if="!loading && positions.length === 0" description="No positions found" :image-size="80" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

import { listPositions as getEnterprisePositions, offlinePosition, republishPosition } from '@/api/enterprise'
import dayjs from 'dayjs'

/* ─── Types ────────────────────────────────────────── */
interface PositionItem {
  id: number
  title: string
  category: string
  type: string
  headcount: number
  applicationCount?: number
  applications?: number
  status: string
  publishDate?: string
  createdAt?: string
  _statsLoading?: boolean
  _stats?: {
    views: number
    applications: number
  }
}

interface FilterParams {
  status: string
}

/* ─── State ────────────────────────────────────────── */
const router = useRouter()
const loading = ref(false)
const positions = ref<PositionItem[]>([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

const filter = reactive<FilterParams>({
  status: ''
})

/* ─── Label Helpers ────────────────────────────────── */
function categoryLabel(val: string): string {
  const map: Record<string, string> = {
    technology: 'Technology',
    design: 'Design',
    marketing: 'Marketing',
    finance: 'Finance',
    hr: 'HR',
    operations: 'Operations',
    sales: 'Sales',
    others: 'Others'
  }
  return map[val] || val
}

function typeLabel(val: string): string {
  const map: Record<string, string> = {
    full_time: 'Full-time',
    intern: 'Internship',
    part_time: 'Part-time'
  }
  return map[val] || val
}

function statusType(status: string): 'info' | 'warning' | 'success' | 'danger' {
  const map: Record<string, 'info' | 'warning' | 'success' | 'danger'> = {
    draft: 'info',
    pending: 'warning',
    published: 'success',
    offline: 'info',
    expired: 'danger'
  }
  return map[status] || 'info'
}

function statusLabel(status: string): string {
  const map: Record<string, string> = {
    draft: 'Draft',
    pending: 'Under Review',
    published: 'Published',
    offline: 'Offline',
    expired: 'Expired'
  }
  return map[status] || status
}

function formatDate(dateStr?: string): string {
  if (!dateStr) return '-'
  return dayjs(dateStr).format('YYYY-MM-DD')
}

/* ─── Load Positions ───────────────────────────────── */
async function loadPositions() {
  loading.value = true
  try {
    const params: Record<string, any> = {
      page: currentPage.value,
      pageSize: pageSize.value
    }
    if (filter.status) {
      params.status = filter.status
    }

    const res = await getEnterprisePositions(params)
    const data = res.data || res
    positions.value = (data.records || data.list || data.items || []).map((item: any) => ({
      ...item,
      _statsLoading: false,
      _stats: undefined
    }))
    total.value = data.total || 0
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to load positions')
    positions.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

/* ─── Expand row: load stats ───────────────────────── */
function handleExpandChange(row: PositionItem, expanded: boolean) {
  if (!expanded) return

  row._stats = {
    views: row.viewCount ?? row.views ?? 0,
    applications: row.applications ?? row.applicationCount ?? 0
  }
}

/* ─── Actions ──────────────────────────────────────── */
function handleCreate() {
  router.push('/enterprise/positions/create')
}

function handleEdit(row: PositionItem) {
  router.push(`/enterprise/positions/${row.id}/edit`)
}

async function handleOffline(row: PositionItem) {
  try {
    await ElMessageBox.confirm(
      `Are you sure you want to take "${row.title}" offline?`,
      'Confirm',
      { confirmButtonText: 'Confirm', cancelButtonText: 'Cancel', type: 'warning' }
    )
    await offlinePosition(row.id)
    ElMessage.success('Position has been taken offline')
    await loadPositions()
  } catch {
    // cancelled or error
  }
}

async function handleRepublish(row: PositionItem) {
  try {
    await ElMessageBox.confirm(
      `Are you sure you want to republish "${row.title}"?`,
      'Confirm',
      { confirmButtonText: 'Confirm', cancelButtonText: 'Cancel', type: 'info' }
    )
    await republishPosition(row.id)
    ElMessage.success('Position has been republished')
    await loadPositions()
  } catch {
    // cancelled or error
  }
}

/* ─── Filter & Pagination ──────────────────────────── */
function handleFilter() {
  currentPage.value = 1
  loadPositions()
}

function handleResetFilter() {
  filter.status = ''
  currentPage.value = 1
  loadPositions()
}

function onPageChange(page: number) {
  currentPage.value = page
  loadPositions()
}

function onSizeChange(size: number) {
  pageSize.value = size
  currentPage.value = 1
  loadPositions()
}

/* ─── Lifecycle ────────────────────────────────────── */
onMounted(() => {
  loadPositions()
})
</script>

<style scoped lang="scss">
.position-manage {
  min-height: 60vh;

  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 20px;

    .header-left {
      .page-title {
        font-size: 22px;
        font-weight: 700;
        color: #303133;
        margin: 0 0 4px 0;
      }

      .page-desc {
        font-size: 14px;
      }
    }
  }

  .filter-card {
    border-radius: 8px;
    margin-bottom: 16px;

    :deep(.el-form-item) {
      margin-bottom: 0;
    }
  }

  .table-card {
    border-radius: 8px;

    .expanded-stats {
      padding: 16px 40px;

      .expand-stat-item {
        display: flex;
        flex-direction: column;
        align-items: center;
        gap: 4px;
        padding: 12px;
        background: #f5f7fa;
        border-radius: 8px;

        .stat-label {
          font-size: 12px;
          color: #909399;
        }

        .stat-value {
          font-size: 24px;
          font-weight: 700;
          color: #303133;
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

  .pagination-wrapper {
    display: flex;
    justify-content: center;
    padding: 20px 0 8px;
  }
}

.text-secondary {
  color: #909399;
}

.mr-4 {
  margin-right: 4px;
}

:deep(.w-full) {
  width: 100%;
}
</style>
