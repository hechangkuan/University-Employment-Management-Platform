<template>
  <div class="application-list-view">
    <!-- Header -->
    <div class="page-header">
      <h2>My Applications</h2>
    </div>

    <!-- Tabs -->
    <el-tabs v-model="activeTab" class="application-tabs" @tab-change="handleTabChange">
      <el-tab-pane label="All" name="all" />
      <el-tab-pane label="In Progress" name="in_progress" />
      <el-tab-pane label="Interviews" name="interviewing" />
      <el-tab-pane label="Offers" name="offered" />
      <el-tab-pane label="Rejected" name="rejected" />
    </el-tabs>

    <!-- Table -->
    <el-card shadow="never" class="table-card">
      <el-table
        v-loading="loading"
        :data="applications"
        stripe
        style="width: 100%"
        empty-text=" "
      >
        <template #empty>
          <el-empty :description="loading ? 'Loading...' : 'No applications found'" />
        </template>

        <el-table-column label="Position" min-width="200">
          <template #default="{ row }">
            <el-button
              link
              type="primary"
              class="position-link"
              @click="openPosition(row.positionId)"
            >
              {{ row.positionName }}
            </el-button>
          </template>
        </el-table-column>

        <el-table-column prop="companyName" label="Company" min-width="160" />

        <el-table-column label="Applied Date" width="160">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>

        <el-table-column label="Status" width="140">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)" effect="dark" size="small">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="Actions" width="120" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'applied'"
              text
              type="danger"
              size="small"
              @click="handleWithdraw(row)"
            >
              Withdraw
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- Pagination -->
      <div v-if="total > 0" class="pagination-wrapper">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next"
          background
          @size-change="fetchApplications"
          @current-change="fetchApplications"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  listStudentApplications as getApplicationList,
  withdrawApplication
} from '@/api/application'
import dayjs from 'dayjs'

/** Application status type matching the backend */
type ApplicationStatus =
  | 'applied'
  | 'viewed'
  | 'screening_passed'
  | 'interviewing'
  | 'offered'
  | 'rejected'
  | 'withdrawn'

interface ApplicationRecord {
  id: number
  positionId: number
  positionName: string
  companyName: string
  status: ApplicationStatus
  createdAt: string
  updatedAt: string
}

// ----- Tab -----
const activeTab = ref<string>('all')

/** Map tab name to API status filter (empty = all) */
function tabFilter(tab: string): string | undefined {
  const map: Record<string, string> = {
    in_progress: 'applied,viewed,screening_passed',
    interviewing: 'interviewing',
    offered: 'offered',
    rejected: 'rejected',
  }
  return map[tab]
}

function handleTabChange() {
  currentPage.value = 1
  fetchApplications()
}

// ----- Table data -----
const loading = ref(false)
const applications = ref<ApplicationRecord[]>([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

async function fetchApplications() {
  loading.value = true
  try {
    const filter = tabFilter(activeTab.value)
    const params: Record<string, any> = {
      page: currentPage.value,
      pageSize: pageSize.value,
    }
    if (filter) {
      params.status = filter
    }
    const res = await getApplicationList(params)
    applications.value = (res.data?.list ?? res.data?.records ?? res.data ?? []) as ApplicationRecord[]
    total.value = res.data?.total ?? applications.value.length
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to load applications')
    applications.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

// ----- Helpers -----
function formatDate(dateStr: string): string {
  if (!dateStr) return '-'
  return dayjs(dateStr).format('YYYY-MM-DD HH:mm')
}

function openPosition(id: number) {
  window.open(`/positions/${id}`, '_blank')
}

const statusLabelMap: Record<ApplicationStatus, string> = {
  applied: 'Applied',
  viewed: 'Viewed',
  screening_passed: 'Screening Passed',
  interviewing: 'Interviewing',
  offered: 'Offered',
  rejected: 'Rejected',
  withdrawn: 'Withdrawn',
}

function statusLabel(status: ApplicationStatus): string {
  return statusLabelMap[status] || status
}

const statusTagMap: Record<ApplicationStatus, string> = {
  applied: 'primary',
  viewed: 'cyan',
  screening_passed: 'warning',
  interviewing: 'purple',
  offered: 'success',
  rejected: 'danger',
  withdrawn: 'info',
}

function statusTag(status: ApplicationStatus): string {
  return (statusTagMap[status] || 'info') as any
}

// ----- Withdraw -----
async function handleWithdraw(row: ApplicationRecord) {
  try {
    await ElMessageBox.confirm(
      `Are you sure you want to withdraw your application for "${row.positionName}"?`,
      'Confirm Withdraw',
      {
        confirmButtonText: 'Yes, withdraw',
        cancelButtonText: 'Cancel',
        type: 'warning',
      }
    )
    await withdrawApplication(row.id)
    ElMessage.success('Application withdrawn successfully')
    await fetchApplications()
  } catch {
    // cancelled by user or error handled by API interceptor
  }
}

// ----- Init -----
onMounted(() => {
  fetchApplications()
})
</script>

<style scoped>
.application-list-view {
  padding: 24px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 22px;
  font-weight: 600;
  color: #303133;
}

.application-tabs {
  margin-bottom: 16px;
}

.table-card {
  border-radius: 8px;
}

.table-card :deep(.el-card__body) {
  padding: 0;
}

.position-link {
  font-size: 14px;
  padding: 0;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  padding: 16px 20px;
  border-top: 1px solid #ebeef5;
}
</style>
