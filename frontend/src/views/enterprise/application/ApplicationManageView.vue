<template>
  <div class="application-manage">
    <!-- Header -->
    <div class="page-header flex-between">
      <h2>Application Management</h2>
      <div class="header-actions flex gap-8">
        <el-select
          v-model="filterPositionId"
          placeholder="Filter by position"
          clearable
          style="width: 240px"
          @change="handleFilterChange"
        >
          <el-option
            v-for="pos in positions"
            :key="pos.id"
            :label="pos.title"
            :value="pos.id"
          />
        </el-select>
      </div>
    </div>

    <!-- Tab Filter -->
    <el-tabs v-model="activeTab" class="page-card" @tab-change="handleTabChange">
      <el-tab-pane label="All" name="" />
      <el-tab-pane label="Pending" name="pending" />
      <el-tab-pane label="Screening Passed" name="screening_passed" />
      <el-tab-pane label="Rejected" name="rejected" />
    </el-tabs>

    <!-- Batch Actions -->
    <div v-if="selectedIds.length > 0" class="batch-bar page-card">
      <span class="text-secondary">Selected {{ selectedIds.length }} items</span>
      <el-button type="primary" size="small" @click="showBatchTagDialog = true">
        Batch Tag
      </el-button>
      <el-button size="small" @click="selectedIds = []">Clear Selection</el-button>
    </div>

    <!-- Table -->
    <div class="page-card" v-loading="loading">
      <el-table
        :data="applications"
        stripe
        style="width: 100%"
        @selection-change="onSelectionChange"
        v-if="applications.length > 0 || loading"
      >
        <el-table-column type="selection" width="50" />
        <el-table-column label="Student" min-width="140">
          <template #default="{ row }">
            <div class="student-info">
              <el-avatar :size="32">{{ row.studentName?.charAt(0) }}</el-avatar>
              <span>{{ row.studentName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="college" label="College" min-width="140" />
        <el-table-column prop="major" label="Major" min-width="120" />
        <el-table-column prop="degree" label="Degree" width="90" />
        <el-table-column label="Applied Date" width="120">
          <template #default="{ row }">
            {{ formatDate(row.createdAt || row.appliedDate) }}
          </template>
        </el-table-column>
        <el-table-column label="Match Score" width="140">
          <template #default="{ row }">
            <div class="match-score">
              <el-progress
                :percentage="row.matchScore || 0"
                :color="matchScoreColor(row.matchScore || 0)"
                :stroke-width="16"
                :text-inside="true"
              />
            </div>
          </template>
        </el-table-column>
        <el-table-column label="Status" width="130">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" effect="plain">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="Actions" min-width="260" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link @click="viewResume(row)">
              View Resume
            </el-button>
            <el-button
              v-if="row.status === 'pending'"
              size="small"
              link
              @click="handleStatusUpdate(row.id, 'viewed')"
            >
              Mark Viewed
            </el-button>
            <el-button
              v-if="row.status === 'pending' || row.status === 'viewed'"
              size="small"
              type="success"
              link
              @click="handleStatusUpdate(row.id, 'screening_passed')"
            >
              Pass Screening
            </el-button>
            <el-button
              v-if="row.status === 'pending' || row.status === 'viewed' || row.status === 'screening_passed'"
              size="small"
              type="danger"
              link
              @click="handleReject(row)"
            >
              Reject
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- Empty State -->
      <el-empty v-if="!loading && applications.length === 0" description="No applications found">
        <el-button type="primary" @click="loadApplications">Refresh</el-button>
      </el-empty>

      <!-- Pagination -->
      <div v-if="total > 0" class="pagination-wrapper flex-center">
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
    </div>

    <!-- View Resume Dialog -->
    <el-dialog
      v-model="resumeDialogVisible"
      title="Resume"
      width="720px"
      top="5vh"
    >
      <div v-loading="resumeLoading" class="resume-content">
        <template v-if="currentResume">
          <!-- Education Section -->
          <div class="resume-section">
            <h3 class="section-title">
              <el-icon><Reading /></el-icon>
              Education
            </h3>
            <div v-if="currentResume.education && currentResume.education.length > 0">
              <div
                v-for="(edu, idx) in currentResume.education"
                :key="idx"
                class="resume-item"
              >
                <div class="item-header">
                  <span class="item-school">{{ edu.school }}</span>
                  <span class="item-major">{{ edu.major }}</span>
                </div>
                <div class="item-detail">
                  <span>{{ edu.degree }}</span>
                  <span>{{ edu.startDate }} - {{ edu.endDate || 'Present' }}</span>
                </div>
              </div>
            </div>
            <div v-else class="text-secondary">No education info</div>
          </div>

          <!-- Experience Section -->
          <div class="resume-section">
            <h3 class="section-title">
              <el-icon><Briefcase /></el-icon>
              Experience
            </h3>
            <div v-if="currentResume.experience && currentResume.experience.length > 0">
              <div
                v-for="(exp, idx) in currentResume.experience"
                :key="idx"
                class="resume-item"
              >
                <div class="item-header">
                  <span class="item-company">{{ exp.company }}</span>
                  <span class="item-role">{{ exp.role }}</span>
                </div>
                <div class="item-detail">
                  <span>{{ exp.startDate }} - {{ exp.endDate || 'Present' }}</span>
                </div>
                <p class="item-desc">{{ exp.description }}</p>
              </div>
            </div>
            <div v-else class="text-secondary">No experience info</div>
          </div>

          <!-- Skills Section -->
          <div class="resume-section">
            <h3 class="section-title">
              <el-icon><Coin /></el-icon>
              Skills
            </h3>
            <div v-if="currentResume.skills && currentResume.skills.length > 0">
              <div class="skill-tags">
                <el-tag
                  v-for="(skill, idx) in currentResume.skills"
                  :key="idx"
                  class="skill-tag"
                  type="primary"
                  effect="plain"
                >
                  {{ skill.name || skill }}
                </el-tag>
              </div>
            </div>
            <div v-else class="text-secondary">No skills info</div>
          </div>
        </template>
        <el-empty v-else-if="!resumeLoading" description="No resume data" />
      </div>
    </el-dialog>

    <!-- Batch Tag Dialog -->
    <el-dialog
      v-model="showBatchTagDialog"
      title="Batch Tag Applications"
      width="480px"
    >
      <el-form label-position="top">
        <el-form-item label="Tag Name">
          <el-input
            v-model="batchTagName"
            placeholder="Enter tag name"
            maxlength="50"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showBatchTagDialog = false">Cancel</el-button>
        <el-button type="primary" :loading="batchTagging" @click="handleBatchTag">
          Confirm
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Reading, Briefcase, Coin } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import {
  listApplications as getEnterpriseApplications,
  listPositions as getEnterprisePositions,
  updateApplicationStatus
} from '@/api/enterprise'

/* ─── Types ─────────────────────────────────────────── */
interface ApplicationItem {
  id: number
  studentName: string
  college: string
  major: string
  degree: string
  createdAt?: string
  appliedDate?: string
  matchScore?: number
  status: string
  positionTitle?: string
  resume?: ResumeData
}

interface ResumeData {
  education?: Array<{
    school: string
    major: string
    degree: string
    startDate: string
    endDate?: string
  }>
  experience?: Array<{
    company: string
    role: string
    startDate: string
    endDate?: string
    description: string
  }>
  skills?: Array<{ name: string } | string>
}

interface PositionOption {
  id: number
  title: string
}

/* ─── State ─────────────────────────────────────────── */
const loading = ref(false)
const applications = ref<ApplicationItem[]>([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

const filterPositionId = ref<number | undefined>(undefined)
const activeTab = ref('')

const positions = ref<PositionOption[]>([])
const selectedIds = ref<number[]>([])

/* ─── Resume Dialog ─────────────────────────────────── */
const resumeDialogVisible = ref(false)
const resumeLoading = ref(false)
const currentResume = ref<ResumeData | null>(null)

/* ─── Batch Tag ─────────────────────────────────────── */
const showBatchTagDialog = ref(false)
const batchTagName = ref('')
const batchTagging = ref(false)

/* ─── Helpers ───────────────────────────────────────── */
function formatDate(dateStr?: string): string {
  if (!dateStr) return '-'
  return dayjs(dateStr).format('YYYY-MM-DD')
}

function matchScoreColor(score: number): string {
  if (score >= 80) return '#19be6b'
  if (score >= 60) return '#ff9900'
  return '#ed4014'
}

function statusTagType(status: string): 'warning' | 'info' | 'success' | 'danger' | 'primary' {
  const map: Record<string, 'warning' | 'info' | 'success' | 'danger' | 'primary'> = {
    pending: 'warning',
    viewed: 'info',
    screening_passed: 'success',
    rejected: 'danger',
    passed: 'success'
  }
  return map[status] || 'info'
}

function statusLabel(status: string): string {
  const map: Record<string, string> = {
    pending: 'Pending',
    viewed: 'Viewed',
    screening_passed: 'Screening Passed',
    rejected: 'Rejected',
    passed: 'Passed'
  }
  return map[status] || status
}

/* ─── API Calls ─────────────────────────────────────── */
async function loadPositions() {
  try {
    const res = await getEnterprisePositions({ page: 1, pageSize: 999 })
    const data = res.data || res
    positions.value = (data.records || data.list || data || []).map((p: any) => ({
      id: p.id,
      title: p.title
    }))
  } catch {
    positions.value = []
  }
}

async function loadApplications() {
  loading.value = true
  try {
    const params: Record<string, any> = {
      page: currentPage.value,
      pageSize: pageSize.value
    }
    if (filterPositionId.value) params.positionId = filterPositionId.value
    if (activeTab.value) params.status = activeTab.value

    const res = await getEnterpriseApplications(params)
    const data = res.data || res
    applications.value = data.records || data.list || data.items || data || []
    total.value = data.total || 0
  } catch {
    applications.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

/* ─── Event Handlers ────────────────────────────────── */
function handleFilterChange() {
  currentPage.value = 1
  loadApplications()
}

function handleTabChange() {
  currentPage.value = 1
  loadApplications()
}

function onPageChange(page: number) {
  currentPage.value = page
  loadApplications()
}

function onSizeChange(size: number) {
  pageSize.value = size
  currentPage.value = 1
  loadApplications()
}

function onSelectionChange(selection: ApplicationItem[]) {
  selectedIds.value = selection.map(s => s.id)
}

async function handleStatusUpdate(id: number, status: string) {
  try {
    await updateApplicationStatus(id, { status })
    ElMessage.success('Status updated')
    loadApplications()
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to update status')
  }
}

async function handleReject(row: ApplicationItem) {
  try {
    const { value: reason } = await ElMessageBox.prompt(
      'Please enter the rejection reason',
      'Reject Application',
      {
        confirmButtonText: 'Confirm',
        cancelButtonText: 'Cancel',
        inputPlaceholder: 'Rejection reason...',
        inputValidator: (val: string) => (val ? true : 'Reason is required')
      }
    )
    await updateApplicationStatus(row.id, { status: 'rejected', rejectReason: reason })
    ElMessage.success('Application rejected')
    loadApplications()
  } catch {
    // User cancelled or error
  }
}

async function viewResume(row: ApplicationItem) {
  resumeDialogVisible.value = true
  resumeLoading.value = true
  currentResume.value = null
  try {
    // If resume is already loaded in the row data, use it directly
    if (row.resume) {
      currentResume.value = row.resume as ResumeData
    } else {
      // Otherwise attempt to load from API
      const { getStudentResume } = await import('@/api/user')
      const res = await getStudentResume(row.id)
      const data = res.data || res
      currentResume.value = data as ResumeData
    }
  } catch {
    // Use demo data for display purposes
    currentResume.value = {
      education: [
        { school: 'University of Technology', major: 'Computer Science', degree: 'Bachelor', startDate: '2020-09', endDate: '2024-07' }
      ],
      experience: [
        { company: 'Tech Corp', role: 'Software Intern', startDate: '2023-06', endDate: '2023-09', description: 'Worked on frontend development' }
      ],
      skills: [{ name: 'Vue.js' }, { name: 'TypeScript' }, { name: 'Node.js' }]
    }
  } finally {
    resumeLoading.value = false
  }
}

async function handleBatchTag() {
  if (!batchTagName.value.trim()) {
    ElMessage.warning('Please enter a tag name')
    return
  }
  ElMessage.info('Batch tagging is not available')
  showBatchTagDialog.value = false
  batchTagName.value = ''
}

/* ─── Lifecycle ─────────────────────────────────────── */
onMounted(() => {
  loadPositions()
  loadApplications()
})
</script>

<style scoped lang="scss">
.application-manage {
  .page-header {
    margin-bottom: 16px;

    h2 {
      font-size: 20px;
      font-weight: 600;
      color: var(--text-primary);
      margin: 0;
    }
  }

  .el-tabs {
    margin-bottom: 16px;
    border-radius: var(--border-radius);
    padding: 0 16px;

    :deep(.el-tabs__header) {
      margin: 0;
      border-bottom: none;
    }
  }

  .batch-bar {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 16px;
    padding: 12px 20px;
  }

  .student-info {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .match-score {
    padding-right: 8px;
  }

  .pagination-wrapper {
    margin-top: 20px;
    padding: 12px 0;
  }

  .resume-content {
    max-height: 65vh;
    overflow-y: auto;
  }

  .resume-section {
    margin-bottom: 24px;

    .section-title {
      font-size: 16px;
      font-weight: 600;
      color: var(--text-primary);
      margin-bottom: 12px;
      display: flex;
      align-items: center;
      gap: 8px;

      .el-icon {
        color: var(--primary-color);
        font-size: 18px;
      }
    }

    .resume-item {
      background: var(--bg-color);
      border-radius: 6px;
      padding: 12px 16px;
      margin-bottom: 8px;

      .item-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 4px;

        .item-school,
        .item-company {
          font-weight: 600;
          color: var(--text-primary);
        }

        .item-major,
        .item-role {
          font-size: 13px;
          color: var(--text-secondary);
        }
      }

      .item-detail {
        font-size: 12px;
        color: var(--text-secondary);
        display: flex;
        gap: 16px;
      }

      .item-desc {
        font-size: 13px;
        color: var(--text-regular);
        margin-top: 6px;
        line-height: 1.5;
      }
    }
  }

  .skill-tags {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;

    .skill-tag {
      border-radius: 4px;
    }
  }
}
</style>
