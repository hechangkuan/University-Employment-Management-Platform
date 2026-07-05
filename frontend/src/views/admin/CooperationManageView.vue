<template>
  <div class="cooperation-manage-view">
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
      <el-empty description="No cooperation applications found" />
    </el-card>

    <!-- Table -->
    <el-card v-else shadow="never" class="table-card">
      <el-table :data="list" stripe style="width: 100%">
        <el-table-column prop="enterpriseName" label="Enterprise Name" min-width="160" show-overflow-tooltip />
        <el-table-column prop="collegeName" label="College Name" min-width="150" show-overflow-tooltip />
        <el-table-column prop="type" label="Type" width="120">
          <template #default="{ row }">
            <el-tag :type="typeTagType(row.type)" effect="plain" size="small">
              {{ row.type || '-' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="Status" width="110">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" effect="dark" size="small">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="applicationDate" label="Application Date" width="110">
          <template #default="{ row }">
            {{ formatDate(row.applicationDate) }}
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

import { listCooperations as getCooperationList, auditCooperation } from '@/api/cooperation'

// --- Interfaces ---
interface CooperationItem {
  id: number
  enterpriseName: string
  collegeName: string
  type: string
  status: string
  applicationDate: string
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

const list = ref<CooperationItem[]>([])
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

function typeTagType(type: string): 'info' | 'primary' | 'success' | 'warning' | 'danger' {
  switch (type?.toLowerCase()) {
    case 'internship':
      return 'info'
    case 'employment':
      return 'primary'
    case 'school-enterprise':
      return 'success'
    case 'industry-academy':
      return 'warning'
    default:
      return 'info'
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

    const res = await getCooperationList(params)
    const data: PaginatedResponse<CooperationItem> = res.data

    list.value = data.records ?? []
    total.value = data.total ?? 0
  } catch (err: any) {
    error.value = err?.message || 'Failed to fetch cooperation list'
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

// --- Actions ---
async function handleApprove(row: CooperationItem) {
  try {
    await ElMessageBox.confirm(
      `Are you sure you want to approve the cooperation application from "${row.enterpriseName}"?`,
      'Confirm Approval',
      {
        confirmButtonText: 'Approve',
        cancelButtonText: 'Cancel',
        type: 'success'
      }
    )

    actionLoading.value = row.id
    await auditCooperation(row.id, { status: 'approved' })
    ElMessage.success(`Cooperation with "${row.enterpriseName}" has been approved`)
    await fetchData()
  } catch (err: any) {
    if (err !== 'cancel') {
      ElMessage.error(err?.message || 'Failed to approve cooperation')
    }
  } finally {
    actionLoading.value = null
  }
}

async function handleReject(row: CooperationItem) {
  try {
    const { value: reason } = await ElMessageBox.prompt(
      `Please enter the reason for rejecting "${row.enterpriseName}":`,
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
    await auditCooperation(row.id, { status: 'rejected', rejectReason: reason.trim() })
    ElMessage.success(`Cooperation with "${row.enterpriseName}" has been rejected`)
    await fetchData()
  } catch (err: any) {
    if (err !== 'cancel') {
      ElMessage.error(err?.message || 'Failed to reject cooperation')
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
.cooperation-manage-view {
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
