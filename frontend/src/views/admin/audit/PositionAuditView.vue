<template>
  <div class="position-audit-view">
    <!-- Filter Row -->
    <el-card shadow="never" class="filter-card">
      <el-row :gutter="16" align="middle">
        <el-col :span="6">
          <el-select
            v-model="filterStatus"
            placeholder="Filter by status"
            clearable
            style="width: 100%"
            @change="handleFilterChange"
          >
            <el-option label="All" value="" />
            <el-option label="Pending" value="pending" />
            <el-option label="Approved" value="approved" />
            <el-option label="Rejected" value="rejected" />
          </el-select>
        </el-col>
        <el-col :span="18" class="filter-info">
          <span class="filter-total">Total: {{ total }}</span>
        </el-col>
      </el-row>
    </el-card>

    <!-- Loading State -->
    <el-card v-if="loading" shadow="never" class="table-card">
      <el-skeleton :rows="6" animated />
    </el-card>

    <!-- Error State -->
    <el-card v-else-if="error" shadow="never" class="table-card">
      <el-result icon="error" title="Failed to load data" :sub-title="error">
        <template #extra>
          <el-button type="primary" @click="fetchData">Retry</el-button>
        </template>
      </el-result>
    </el-card>

    <!-- Empty State -->
    <el-card v-else-if="list.length === 0" shadow="never" class="table-card">
      <el-empty description="No positions found" />
    </el-card>

    <!-- Table -->
    <el-card v-else shadow="never" class="table-card">
      <el-table
        :data="list"
        stripe
        style="width: 100%"
        @expand-change="handleExpandChange"
        row-key="id"
      >
        <el-table-column type="expand" width="40">
          <template #default="{ row }">
            <div class="expanded-detail">
              <el-descriptions :column="2" border size="small">
                <el-descriptions-item label="Title" span="2">
                  {{ row.title }}
                </el-descriptions-item>
                <el-descriptions-item label="Company">
                  {{ row.companyName }}
                </el-descriptions-item>
                <el-descriptions-item label="Category">
                  {{ row.category || '-' }}
                </el-descriptions-item>
                <el-descriptions-item label="Type">
                  {{ row.type || '-' }}
                </el-descriptions-item>
                <el-descriptions-item label="Salary Range">
                  {{ formatSalary(row.salaryMin, row.salaryMax) }}
                </el-descriptions-item>
                <el-descriptions-item label="Degree Required">
                  {{ row.degreeRequired || '-' }}
                </el-descriptions-item>
                <el-descriptions-item label="Description" span="2">
                  <span style="white-space: pre-line">{{ row.description || '-' }}</span>
                </el-descriptions-item>
                <el-descriptions-item label="Requirements" span="2">
                  <span style="white-space: pre-line">{{ row.requirements || '-' }}</span>
                </el-descriptions-item>
                <el-descriptions-item label="Benefits" span="2">
                  <span style="white-space: pre-line">{{ row.benefits || '-' }}</span>
                </el-descriptions-item>
              </el-descriptions>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="title" label="Position Title" min-width="160" show-overflow-tooltip />
        <el-table-column prop="companyName" label="Company" min-width="140" show-overflow-tooltip />
        <el-table-column prop="category" label="Category" width="110" show-overflow-tooltip />
        <el-table-column prop="createdDate" label="Created Date" width="110">
          <template #default="{ row }">
            {{ formatDate(row.createdDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="Status" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" effect="dark" size="small">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="Actions" width="180" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 'pending'">
              <el-button
                type="success"
                size="small"
                :loading="actionLoading === row.id"
                :disabled="actionLoading !== null"
                @click="handleApprove(row)"
              >
                Approve
              </el-button>
              <el-button
                type="danger"
                size="small"
                :loading="actionLoading === row.id"
                :disabled="actionLoading !== null"
                @click="handleReject(row)"
              >
                Reject
              </el-button>
            </template>
            <span v-else class="text-muted">--</span>
          </template>
        </el-table-column>
      </el-table>

      <!-- Pagination -->
      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

import { listPendingPositions as getPositionAuditList, auditPosition } from '@/api/admin'

// --- Interfaces ---
interface PositionItem {
  id: number
  title: string
  companyName: string
  category: string
  type: string
  salaryMin: number
  salaryMax: number
  degreeRequired: string
  description: string
  requirements: string
  benefits: string
  createdDate: string
  status: string
}

interface PaginatedResponse<T> {
  records: T[]
  total: number
  page: number
  pageSize: number
}

// --- State ---
const loading = ref(true)
const error = ref<string | null>(null)

const list = ref<PositionItem[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const filterStatus = ref('')

const actionLoading = ref<number | null>(null)

// --- Status Helpers ---
function statusTagType(status: string): 'warning' | 'success' | 'danger' {
  switch (status) {
    case 'pending':
      return 'warning'
    case 'approved':
      return 'success'
    case 'rejected':
      return 'danger'
    default:
      return 'warning'
  }
}

function statusLabel(status: string): string {
  switch (status) {
    case 'pending':
      return 'Pending'
    case 'approved':
      return 'Approved'
    case 'rejected':
      return 'Rejected'
    default:
      return status
  }
}

function formatDate(dateStr: string): string {
  if (!dateStr) return '-'
  const d = new Date(dateStr)
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${y}-${m}-${day}`
}

function formatSalary(min: number, max: number): string {
  if (!min && !max) return '-'
  if (min && max) return `$${min.toLocaleString()} - $${max.toLocaleString()}`
  if (min) return `From $${min.toLocaleString()}`
  return `Up to $${max.toLocaleString()}`
}

// --- Fetch Data ---
async function fetchData() {
  loading.value = true
  error.value = null

  try {
    const params: Record<string, any> = {
      page: page.value,
      pageSize: pageSize.value
    }
    if (filterStatus.value) {
      params.status = filterStatus.value
    }

    const res = await getPositionAuditList(params)
    const data: PaginatedResponse<PositionItem> = res.data

    list.value = data.records ?? []
    total.value = data.total ?? 0
  } catch (err: any) {
    error.value = err?.message || 'Failed to fetch position audit list'
    ElMessage.error(error.value)
  } finally {
    loading.value = false
  }
}

// --- Filter & Pagination ---
function handleFilterChange() {
  page.value = 1
  fetchData()
}

function handleSizeChange(val: number) {
  pageSize.value = val
  page.value = 1
  fetchData()
}

function handlePageChange(val: number) {
  page.value = val
  fetchData()
}

// --- Expand ---
function handleExpandChange() {
  // Row expansion toggled - nothing additional to load server-side
}

// --- Actions ---
async function handleApprove(row: PositionItem) {
  try {
    await ElMessageBox.confirm(
      `Are you sure you want to approve the position "${row.title}"?`,
      'Confirm Approval',
      {
        confirmButtonText: 'Approve',
        cancelButtonText: 'Cancel',
        type: 'success'
      }
    )

    actionLoading.value = row.id
    await auditPosition(row.id, { status: 'approved' })
    ElMessage.success(`"${row.title}" has been approved`)
    await fetchData()
  } catch (err: any) {
    if (err !== 'cancel') {
      ElMessage.error(err?.message || 'Failed to approve position')
    }
  } finally {
    actionLoading.value = null
  }
}

async function handleReject(row: PositionItem) {
  try {
    const { value: reason } = await ElMessageBox.prompt(
      `Please enter the reason for rejecting "${row.title}":`,
      'Confirm Rejection',
      {
        confirmButtonText: 'Reject',
        cancelButtonText: 'Cancel',
        type: 'warning',
        inputType: 'textarea',
        inputPlaceholder: 'Rejection reason...',
        inputValidator: (val: string) => {
          if (!val || !val.trim()) {
            return 'Please enter a rejection reason'
          }
          return true
        }
      }
    )

    actionLoading.value = row.id
    await auditPosition(row.id, {
      status: 'rejected',
      rejectReason: reason.trim()
    })
    ElMessage.success(`"${row.title}" has been rejected`)
    await fetchData()
  } catch (err: any) {
    if (err !== 'cancel') {
      ElMessage.error(err?.message || 'Failed to reject position')
    }
  } finally {
    actionLoading.value = null
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped lang="scss">
.position-audit-view {
  min-height: 400px;
}

.filter-card {
  margin-bottom: 16px;
}

.filter-info {
  display: flex;
  align-items: center;
  justify-content: flex-end;
}

.filter-total {
  font-size: 13px;
  color: #909399;
}

.table-card {
  margin-bottom: 16px;
}

.expanded-detail {
  padding: 16px 24px;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  padding: 16px 0 0;
}

.text-muted {
  color: #c0c4cc;
  font-size: 13px;
}
</style>
