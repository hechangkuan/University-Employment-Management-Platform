<template>
  <div class="jobfair-manage">
    <!-- Header -->
    <div class="page-header">
      <h2 class="page-title">Job Fair Management</h2>
      <el-button type="primary" @click="$router.push('/admin/jobfairs/create')">
        <el-icon><Plus /></el-icon>
        Create Job Fair
      </el-button>
    </div>

    <!-- Filter Bar -->
    <el-card class="filter-card" shadow="never">
      <el-form :inline="true" :model="filters" label-width="auto">
        <el-form-item label="Status">
          <el-select v-model="filters.status" placeholder="All Statuses" clearable style="width: 180px">
            <el-option label="Draft" value="draft" />
            <el-option label="Preparing" value="preparing" />
            <el-option label="Registering" value="registering" />
            <el-option label="Ongoing" value="ongoing" />
            <el-option label="Ended" value="ended" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">Search</el-button>
          <el-button @click="handleReset">Reset</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- Table -->
    <el-card class="table-card" shadow="never" v-loading="loading">
      <el-table
        :data="jobFairList"
        stripe
        style="width: 100%"
        row-key="id"
        @expand-change="handleExpandChange"
        v-if="!loading"
      >
        <el-table-column type="expand" width="1">
          <template #default="{ row }">
            <div class="expand-detail" v-if="expandedId === row.id">
              <!-- Statistics -->
              <el-row :gutter="16" class="expand-stats">
                <el-col :span="6">
                  <div class="stat-item">
                    <span class="stat-label">Registered Enterprises</span>
                    <span class="stat-value">{{ row.enterprisesCount || 0 }}</span>
                  </div>
                </el-col>
                <el-col :span="6">
                  <div class="stat-item">
                    <span class="stat-label">Approved Enterprises</span>
                    <span class="stat-value">{{ approvedEnterpriseCount }}</span>
                  </div>
                </el-col>
                <el-col :span="6">
                  <div class="stat-item">
                    <span class="stat-label">Registered Students</span>
                    <span class="stat-value">{{ row.studentsCount || 0 }}</span>
                  </div>
                </el-col>
                <el-col :span="6">
                  <div class="stat-item">
                    <span class="stat-label">Total Participants</span>
                    <span class="stat-value">{{ (row.enterprisesCount || 0) + (row.studentsCount || 0) }}</span>
                  </div>
                </el-col>
              </el-row>

              <!-- Enterprises -->
              <div class="expand-section">
                <h4 class="section-title">Registered Enterprises</h4>
                <el-table :data="enterpriseList" stripe size="small" v-loading="expandLoading" empty-text="No enterprises registered yet">
                  <el-table-column prop="companyName" label="Company Name" min-width="160" />
                  <el-table-column prop="contactPerson" label="Contact Person" min-width="120" />
                  <el-table-column prop="contactPhone" label="Contact Phone" min-width="130" />
                  <el-table-column label="Status" width="120">
                    <template #default="{ row: ent }">
                      <el-tag :type="ent.status === 'approved' ? 'success' : ent.status === 'rejected' ? 'danger' : 'warning'" size="small">
                        {{ ent.status === 'approved' ? 'Approved' : ent.status === 'rejected' ? 'Rejected' : 'Pending' }}
                      </el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column label="Actions" width="200" fixed="right">
                    <template #default="{ row: ent }">
                      <el-button
                        type="success"
                        size="small"
                        :disabled="ent.status === 'approved'"
                        :loading="approvingId === ent.id"
                        @click="handleApproveEnterprise(row.id, ent.id)"
                      >
                        Approve
                      </el-button>
                      <el-button
                        type="danger"
                        size="small"
                        :disabled="ent.status === 'rejected'"
                        :loading="rejectingId === ent.id"
                        @click="handleRejectEnterprise(row.id, ent.id)"
                      >
                        Reject
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </div>

              <!-- Students -->
              <div class="expand-section">
                <h4 class="section-title">Registered Students</h4>
                <el-table :data="studentList" stripe size="small" v-loading="expandLoading" empty-text="No students registered yet">
                  <el-table-column prop="studentName" label="Student Name" min-width="130" />
                  <el-table-column prop="studentNo" label="Student No." width="130" />
                  <el-table-column prop="college" label="College" min-width="150" />
                  <el-table-column prop="major" label="Major" min-width="150" />
                </el-table>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="title" label="Title" min-width="200" show-overflow-tooltip />
        <el-table-column label="Type" width="110">
          <template #default="{ row }">
            <el-tag :type="row.type === 'online' ? 'info' : 'warning'" effect="plain">
              {{ row.type === 'online' ? 'Online' : 'Offline' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="Date" width="200">
          <template #default="{ row }">
            <span>{{ formatDate(row.startDate) }} ~ {{ formatDate(row.endDate) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="enterprisesCount" label="Enterprises" width="110" align="center" />
        <el-table-column prop="studentsCount" label="Students" width="100" align="center" />
        <el-table-column label="Status" width="120">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" effect="dark" size="small">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="Actions" width="240" fixed="right">
          <template #default="{ row }">
            <el-button
              size="small"
              :type="row.status === 'preparing' ? 'primary' : 'default'"
              :disabled="row.status !== 'preparing'"
              :loading="changingStatusId === row.id"
              @click="handleChangeStatus(row, 'registering')"
            >
              Start Registration
            </el-button>
            <el-button
              size="small"
              :type="row.status === 'registering' ? 'primary' : 'default'"
              :disabled="row.status !== 'registering'"
              :loading="changingStatusId === row.id"
              @click="handleChangeStatus(row, 'ongoing')"
            >
              Start Event
            </el-button>
            <el-button
              size="small"
              :type="row.status === 'ongoing' ? 'primary' : 'default'"
              :disabled="row.status !== 'ongoing'"
              :loading="changingStatusId === row.id"
              @click="handleChangeStatus(row, 'ended')"
            >
              End
            </el-button>
            <el-button
              size="small"
              @click="$router.push(`/admin/jobfairs/${row.id}/edit`)"
            >
              Edit
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- Empty State -->
      <el-empty v-if="!loading && jobFairList.length === 0" description="No job fairs found" />

      <!-- Pagination -->
      <div class="pagination-wrap" v-if="total > 0">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next, jumper"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import type { FormInstance } from 'element-plus'
import dayjs from 'dayjs'

import {
  updateJobFairStatus,
  auditParticipant
} from '@/api/admin'
import { listJobFairs as getJobFairList } from '@/api/jobfair'

// Types
interface JobFairItem {
  id: number
  title: string
  type: 'online' | 'offline'
  startDate: string
  endDate: string
  enterprisesCount: number
  studentsCount: number
  status: string
  description?: string
  location?: string
  onlineUrl?: string
  maxEnterprises?: number
  maxStudents?: number
  coverImage?: string
  enterprises?: JobFairEnterprise[]
  students?: JobFairStudent[]
}

interface JobFairEnterprise {
  id: number
  companyName: string
  contactPerson: string
  contactPhone: string
  status: string
}

interface JobFairStudent {
  id: number
  studentName: string
  studentNo: string
  college: string
  major: string
}

// State
const router = useRouter()
const loading = ref(false)
const expandLoading = ref(false)
const expandedId = ref<number | null>(null)
const changingStatusId = ref<number | null>(null)
const approvingId = ref<number | null>(null)
const rejectingId = ref<number | null>(null)
const approvedEnterpriseCount = ref(0)

const jobFairList = ref<JobFairItem[]>([])
const enterpriseList = ref<JobFairEnterprise[]>([])
const studentList = ref<JobFairStudent[]>([])

// Pagination
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// Filters
const filters = reactive({
  status: ''
})

// Helpers
const formatDate = (date: string | undefined): string => {
  if (!date) return '-'
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

const statusTagType = (status: string): string => {
  const map: Record<string, string> = {
    draft: 'info',
    preparing: 'warning',
    registering: 'primary',
    ongoing: 'success',
    ended: 'default'
  }
  return map[status] || 'info'
}

const statusLabel = (status: string): string => {
  const map: Record<string, string> = {
    draft: 'Draft',
    preparing: 'Preparing',
    registering: 'Registering',
    ongoing: 'Ongoing',
    ended: 'Ended'
  }
  return map[status] || status
}

// Data fetching
const fetchList = async () => {
  loading.value = true
  try {
    const params: Record<string, any> = {
      page: currentPage.value,
      pageSize: pageSize.value
    }
    if (filters.status) {
      params.status = filters.status
    }
    const res = await getJobFairList(params)
    const data = res.data || res
    jobFairList.value = data.list || data.records || data.items || data
    total.value = data.total || data.count || data.totalCount || (Array.isArray(data) ? data.length : 0)
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to load job fair list')
    jobFairList.value = []
  } finally {
    loading.value = false
  }
}

const fetchDetailData = async (id: number) => {
  expandLoading.value = true
  try {
    // Import and use getJobFairDetail to fetch enterprises and students
    const { getJobFairDetail } = await import('@/api/admin')
    const res = await getJobFairDetail(id)
    const data = res.data || res
    enterpriseList.value = data.enterprises || []
    studentList.value = data.students || []
    approvedEnterpriseCount.value = enterpriseList.value.filter(e => e.status === 'approved').length
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to load job fair details')
    enterpriseList.value = []
    studentList.value = []
  } finally {
    expandLoading.value = false
  }
}

// Event handlers
const handleSearch = () => {
  currentPage.value = 1
  fetchList()
}

const handleReset = () => {
  filters.status = ''
  currentPage.value = 1
  fetchList()
}

const handlePageChange = (page: number) => {
  currentPage.value = page
  fetchList()
}

const handleExpandChange = (row: JobFairItem, expandedRows: JobFairItem[]) => {
  const isExpanding = expandedRows.length > 0 && expandedRows.some(r => r.id === row.id)
  if (isExpanding) {
    expandedId.value = row.id
    fetchDetailData(row.id)
  } else {
    expandedId.value = null
  }
}

const handleChangeStatus = async (row: JobFairItem, newStatus: string) => {
  const statusLabels: Record<string, string> = {
    registering: 'start registration',
    ongoing: 'start the event',
    ended: 'end'
  }
  try {
    await ElMessageBox.confirm(
      `Are you sure you want to ${statusLabels[newStatus] || 'change status of'} "${row.title}"?`,
      'Confirm',
      { confirmButtonText: 'Yes', cancelButtonText: 'Cancel', type: 'warning' }
    )
  } catch {
    return
  }

  changingStatusId.value = row.id
  try {
    await updateJobFairStatus(row.id, newStatus)
    ElMessage.success(`Job fair status updated to "${statusLabel(newStatus)}"`)
    row.status = newStatus
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to update job fair status')
  } finally {
    changingStatusId.value = null
  }
}

const handleApproveEnterprise = async (jobfairId: number, enterpriseId: number) => {
  approvingId.value = enterpriseId
  try {
    await auditParticipant(jobfairId, enterpriseId, 'approved')
    ElMessage.success('Enterprise approved successfully')
    const ent = enterpriseList.value.find(e => e.id === enterpriseId)
    if (ent) {
      ent.status = 'approved'
    }
    approvedEnterpriseCount.value = enterpriseList.value.filter(e => e.status === 'approved').length
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to approve enterprise')
  } finally {
    approvingId.value = null
  }
}

const handleRejectEnterprise = async (jobfairId: number, enterpriseId: number) => {
  rejectingId.value = enterpriseId
  try {
    await auditParticipant(jobfairId, enterpriseId, 'rejected')
    ElMessage.success('Enterprise rejected')
    const ent = enterpriseList.value.find(e => e.id === enterpriseId)
    if (ent) {
      ent.status = 'rejected'
    }
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to reject enterprise')
  } finally {
    rejectingId.value = null
  }
}

// Init
onMounted(() => {
  fetchList()
})
</script>

<style scoped>
.jobfair-manage {
  padding: 24px;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
}

.page-title {
  font-size: 22px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.filter-card {
  margin-bottom: 16px;
  border-radius: 8px;
}

.table-card {
  border-radius: 8px;
  min-height: 300px;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  padding: 20px 0 4px;
}

/* Expand detail styles */
.expand-detail {
  padding: 16px 24px;
}

.expand-stats {
  margin-bottom: 24px;
}

.stat-item {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 16px;
  text-align: center;
}

.stat-label {
  display: block;
  font-size: 13px;
  color: #909399;
  margin-bottom: 8px;
}

.stat-value {
  display: block;
  font-size: 24px;
  font-weight: 700;
  color: #303133;
}

.expand-section {
  margin-bottom: 24px;
}

.section-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 12px 0;
  padding-bottom: 8px;
  border-bottom: 1px solid #ebeef5;
}
</style>
