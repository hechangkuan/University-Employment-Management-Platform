<template>
  <div class="interview-list-view">
    <!-- Header -->
    <div class="page-header">
      <h2>My Interviews</h2>
    </div>

    <!-- Tabs -->
    <el-tabs v-model="activeTab" class="interview-tabs" @tab-change="handleTabChange">
      <el-tab-pane label="Upcoming" name="upcoming" />
      <el-tab-pane label="Completed" name="completed" />
      <el-tab-pane label="Cancelled" name="cancelled" />
    </el-tabs>

    <!-- Loading -->
    <div v-if="loading" class="loading-container" v-loading="loading" />

    <!-- Empty state -->
    <el-empty
      v-else-if="interviews.length === 0"
      :description="`No ${activeTab} interviews`"
    />

    <!-- Interview Cards -->
    <div v-else class="interview-grid">
      <el-card
        v-for="item in interviews"
        :key="item.id"
        shadow="hover"
        class="interview-card"
      >
        <div class="card-header">
          <div class="card-title-group">
            <h3 class="position-title">{{ item.positionName }}</h3>
            <el-tag
              :type="interviewStatusTag(item.status)"
              effect="dark"
              size="small"
            >
              {{ interviewStatusLabel(item.status) }}
            </el-tag>
          </div>
          <span class="company-name">{{ item.companyName }}</span>
        </div>

        <div class="card-body">
          <div class="info-row">
            <el-icon><Calendar /></el-icon>
            <span>{{ formatInterviewTime(item) }}</span>
          </div>
          <div class="info-row">
            <el-icon><Location /></el-icon>
            <span v-if="item.interviewType === 'online'">
              <el-link
                type="primary"
                :href="item.link"
                target="_blank"
                :underline="false"
              >
                {{ item.link || 'Online Interview' }}
              </el-link>
            </span>
            <span v-else>{{ item.location || 'On-site Interview' }}</span>
          </div>
        </div>

        <div class="card-footer">
          <!-- Pending: Confirm / Reject -->
          <template v-if="item.status === 'pending'">
            <el-button type="success" size="small" :loading="confirmingId === item.id" @click="handleConfirm(item)">
              Confirm
            </el-button>
            <el-button type="danger" size="small" :loading="rejectingId === item.id" @click="handleReject(item)">
              Reject
            </el-button>
          </template>

          <!-- Completed: Rate -->
          <template v-if="item.status === 'completed' && !item.rated">
            <el-button type="primary" size="small" @click="openRateDialog(item)">
              Rate Interview
            </el-button>
          </template>

          <!-- Already rated -->
          <template v-if="item.status === 'completed' && item.rated">
            <el-tag type="info" effect="plain" size="small">Rated</el-tag>
          </template>
        </div>
      </el-card>
    </div>

    <!-- Rate Dialog -->
    <el-dialog
      v-model="rateDialogVisible"
      title="Rate Interview"
      width="420px"
      :close-on-click-modal="false"
    >
      <div class="rate-dialog-body">
        <div class="rate-section">
          <label class="rate-label">Rating</label>
          <el-rate
            v-model="rateForm.score"
            :texts="rateTexts"
            show-text
            allow-half
            size="large"
          />
        </div>
        <div class="rate-section">
          <label class="rate-label">Comment (optional)</label>
          <el-input
            v-model="rateForm.comment"
            type="textarea"
            :rows="4"
            placeholder="Share your interview experience..."
            maxlength="500"
            show-word-limit
          />
        </div>
      </div>
      <template #footer>
        <el-button @click="rateDialogVisible = false">Cancel</el-button>
        <el-button
          type="primary"
          :loading="submittingRate"
          :disabled="rateForm.score === 0"
          @click="submitRate"
        >
          Submit
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Calendar, Location } from '@element-plus/icons-vue'
import { listStudentInterviews as getInterviewList, confirmInterview, rejectInterview, rateInterview } from '@/api/interview'
import dayjs from 'dayjs'

type InterviewStatus = 'pending' | 'confirmed' | 'completed' | 'cancelled'

type InterviewType = 'online' | 'offline'

interface InterviewRecord {
  id: number
  positionName: string
  companyName: string
  interviewTime: string
  endTime?: string
  interviewType: InterviewType
  location?: string
  link?: string
  status: InterviewStatus
  rated?: boolean
  note?: string
}

// ----- Tab -----
const activeTab = ref<'upcoming' | 'completed' | 'cancelled'>('upcoming')

function handleTabChange() {
  fetchInterviews()
}

interface InterviewListParams {
  status?: string
}

function buildParams(): InterviewListParams {
  const params: InterviewListParams = {}
  if (activeTab.value === 'upcoming') {
    params.status = 'pending,confirmed'
  } else if (activeTab.value === 'completed') {
    params.status = 'completed'
  } else if (activeTab.value === 'cancelled') {
    params.status = 'cancelled'
  }
  return params
}

// ----- Fetch -----
const loading = ref(false)
const interviews = ref<InterviewRecord[]>([])

async function fetchInterviews() {
  loading.value = true
  try {
    const params = buildParams()
    const res = await getInterviewList(params)
    interviews.value = (res.data?.list ?? res.data?.records ?? res.data ?? []) as InterviewRecord[]
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to load interviews')
    interviews.value = []
  } finally {
    loading.value = false
  }
}

// ----- Confirm / Reject -----
const confirmingId = ref<number | null>(null)
const rejectingId = ref<number | null>(null)

async function handleConfirm(item: InterviewRecord) {
  confirmingId.value = item.id
  try {
    await confirmInterview(item.id)
    ElMessage.success('Interview confirmed')
    await fetchInterviews()
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to confirm interview')
  } finally {
    confirmingId.value = null
  }
}

async function handleReject(item: InterviewRecord) {
  rejectingId.value = item.id
  try {
    await rejectInterview(item.id)
    ElMessage.success('Interview rejected')
    await fetchInterviews()
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to reject interview')
  } finally {
    rejectingId.value = null
  }
}

// ----- Rate Dialog -----
const rateDialogVisible = ref(false)
const submittingRate = ref(false)
const ratingTarget = ref<InterviewRecord | null>(null)

const rateTexts = ['Very Poor', 'Poor', 'Average', 'Good', 'Excellent']

const rateForm = reactive({
  score: 0,
  comment: '',
})

function openRateDialog(item: InterviewRecord) {
  ratingTarget.value = item
  rateForm.score = 0
  rateForm.comment = ''
  rateDialogVisible.value = true
}

async function submitRate() {
  if (!ratingTarget.value) return
  if (rateForm.score === 0) {
    ElMessage.warning('Please select a rating')
    return
  }
  submittingRate.value = true
  try {
    await rateInterview(ratingTarget.value.id, {
      score: rateForm.score,
      comment: rateForm.comment,
    })
    ElMessage.success('Rating submitted successfully')
    rateDialogVisible.value = false
    await fetchInterviews()
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to submit rating')
  } finally {
    submittingRate.value = false
  }
}

// ----- Formatting helpers -----
function formatInterviewTime(item: InterviewRecord): string {
  const start = dayjs(item.interviewTime)
  const base = start.format('YYYY-MM-DD HH:mm')
  if (item.endTime) {
    const end = dayjs(item.endTime)
    return `${base} - ${end.format('HH:mm')}`
  }
  return base
}

function interviewStatusLabel(status: InterviewStatus): string {
  const map: Record<InterviewStatus, string> = {
    pending: 'Pending',
    confirmed: 'Confirmed',
    completed: 'Completed',
    cancelled: 'Cancelled',
  }
  return map[status] || status
}

function interviewStatusTag(status: InterviewStatus): string {
  const map: Record<InterviewStatus, string> = {
    pending: 'warning',
    confirmed: 'success',
    completed: 'info',
    cancelled: 'danger',
  }
  return map[status] || 'info'
}

// ----- Init -----
onMounted(() => {
  fetchInterviews()
})
</script>

<style scoped>
.interview-list-view {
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

.interview-tabs {
  margin-bottom: 16px;
}

.loading-container {
  min-height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.interview-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(360px, 1fr));
  gap: 16px;
}

.interview-card {
  border-radius: 8px;
  transition: transform 0.2s, box-shadow 0.2s;
}

.interview-card:hover {
  transform: translateY(-2px);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 16px;
}

.card-title-group {
  display: flex;
  flex-direction: column;
  gap: 4px;
  flex: 1;
  min-width: 0;
}

.position-title {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.company-name {
  font-size: 13px;
  color: #909399;
  white-space: nowrap;
  margin-left: 12px;
}

.card-body {
  margin-bottom: 16px;
}

.info-row {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #606266;
  margin-bottom: 8px;
}

.info-row:last-child {
  margin-bottom: 0;
}

.info-row .el-icon {
  font-size: 16px;
  color: #909399;
  flex-shrink: 0;
}

.card-footer {
  display: flex;
  gap: 8px;
  padding-top: 12px;
  border-top: 1px solid #f2f3f5;
}

/* Rate Dialog */
.rate-dialog-body {
  padding: 8px 0;
}

.rate-section {
  margin-bottom: 20px;
}

.rate-section:last-child {
  margin-bottom: 0;
}

.rate-label {
  display: block;
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 8px;
}
</style>
