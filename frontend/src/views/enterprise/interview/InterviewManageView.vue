<template>
  <div class="interview-manage">
    <!-- Header -->
    <div class="page-header flex-between">
      <h2>Interview Management</h2>
      <div class="header-actions flex gap-8">
        <el-button type="primary" @click="showScheduleDialog = true">
          <el-icon><Plus /></el-icon>
          Schedule Interview
        </el-button>
        <el-button @click="showBatchScheduleDialog = true">
          <el-icon><List /></el-icon>
          Batch Schedule
        </el-button>
      </div>
    </div>

    <!-- Filters -->
    <div class="filter-bar page-card">
      <el-form :model="filters" layout="inline" size="default">
        <el-form-item label="Position">
          <el-select
            v-model="filters.positionId"
            placeholder="All positions"
            clearable
            style="width: 200px"
            @change="handleFilterChange"
          >
            <el-option
              v-for="pos in positions"
              :key="pos.id"
              :label="pos.title"
              :value="pos.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="Status">
          <el-select
            v-model="filters.status"
            placeholder="All status"
            clearable
            style="width: 160px"
            @change="handleFilterChange"
          >
            <el-option label="All" value="" />
            <el-option label="Scheduled" value="scheduled" />
            <el-option label="Completed" value="completed" />
            <el-option label="Cancelled" value="cancelled" />
          </el-select>
        </el-form-item>
      </el-form>
    </div>

    <!-- Table -->
    <div class="page-card" v-loading="loading">
      <el-table
        :data="interviews"
        stripe
        style="width: 100%"
        v-if="interviews.length > 0 || loading"
      >
        <el-table-column label="Student" min-width="140">
          <template #default="{ row }">
            <div class="student-info">
              <el-avatar :size="30">{{ row.studentName?.charAt(0) }}</el-avatar>
              <span>{{ row.studentName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="positionTitle" label="Position" min-width="150" />
        <el-table-column label="Interview Time" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.interviewTime) }}
          </template>
        </el-table-column>
        <el-table-column label="Type" width="100">
          <template #default="{ row }">
            <el-tag :type="row.type === 'online' ? 'primary' : 'info'" effect="plain" size="small">
              {{ row.type === 'online' ? 'Online' : 'Offline' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="Status" width="110">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" effect="plain">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="interviewer" label="Interviewer" min-width="120" />
        <el-table-column label="Actions" width="200" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'scheduled'"
              size="small"
              type="warning"
              link
              @click="handleCancel(row)"
            >
              Cancel
            </el-button>
            <el-button
              v-if="row.status === 'completed'"
              size="small"
              type="success"
              link
              @click="openFeedbackDialog(row)"
            >
              Feedback
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- Empty State -->
      <el-empty v-if="!loading && interviews.length === 0" description="No interviews found">
        <el-button type="primary" @click="loadInterviews">Refresh</el-button>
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

    <!-- Schedule Interview Dialog -->
    <el-dialog
      v-model="showScheduleDialog"
      title="Schedule Interview"
      width="560px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="scheduleFormRef"
        :model="scheduleForm"
        :rules="scheduleRules"
        label-position="top"
      >
        <el-form-item label="Position" prop="positionId">
          <el-select v-model="scheduleForm.positionId" placeholder="Select position" style="width: 100%">
            <el-option
              v-for="pos in positions"
              :key="pos.id"
              :label="pos.title"
              :value="pos.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="Student" prop="studentId">
          <el-select
            v-model="scheduleForm.studentId"
            placeholder="Select student"
            filterable
            style="width: 100%"
          >
            <el-option
              v-for="stu in studentOptions"
              :key="stu.id"
              :label="stu.name"
              :value="stu.id"
            />
          </el-select>
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="Interview Time" prop="interviewTime">
              <el-date-picker
                v-model="scheduleForm.interviewTime"
                type="datetime"
                placeholder="Select date & time"
                style="width: 100%"
                value-format="YYYY-MM-DD HH:mm:ss"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Type" prop="type">
              <el-select v-model="scheduleForm.type" placeholder="Select type" style="width: 100%">
                <el-option label="Online" value="online" />
                <el-option label="Offline" value="offline" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="Location / Online Link" prop="location">
          <el-input
            v-model="scheduleForm.location"
            :placeholder="scheduleForm.type === 'online' ? 'Enter video meeting link' : 'Enter interview location'"
          />
        </el-form-item>
        <el-form-item label="Interviewer" prop="interviewer">
          <el-input v-model="scheduleForm.interviewer" placeholder="Interviewer name" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showScheduleDialog = false">Cancel</el-button>
        <el-button type="primary" :loading="scheduling" @click="handleSchedule">
          Confirm
        </el-button>
      </template>
    </el-dialog>

    <!-- Batch Schedule Dialog -->
    <el-dialog
      v-model="showBatchScheduleDialog"
      title="Batch Schedule Interviews"
      width="800px"
      :close-on-click-modal="false"
    >
      <el-steps :active="batchStep" finish-status="success" class="batch-steps">
        <el-step title="Configure Time" />
        <el-step title="Assign Students" />
        <el-step title="Confirm" />
      </el-steps>

      <!-- Step 1: Configure Time -->
      <div v-if="batchStep === 0" class="batch-step-content">
        <el-form
          ref="batchConfigFormRef"
          :model="batchConfig"
          :rules="batchConfigRules"
          label-position="top"
        >
          <el-form-item label="Position" prop="positionId">
            <el-select v-model="batchConfig.positionId" placeholder="Select position" style="width: 100%">
              <el-option
                v-for="pos in positions"
                :key="pos.id"
                :label="pos.title"
                :value="pos.id"
              />
            </el-select>
          </el-form-item>
          <el-row :gutter="16">
            <el-col :span="8">
              <el-form-item label="Date" prop="date">
                <el-date-picker
                  v-model="batchConfig.date"
                  type="date"
                  placeholder="Select date"
                  style="width: 100%"
                  value-format="YYYY-MM-DD"
                />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="Start Time" prop="startTime">
                <el-time-picker
                  v-model="batchConfig.startTime"
                  placeholder="Start time"
                  style="width: 100%"
                  value-format="HH:mm"
                />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="End Time" prop="endTime">
                <el-time-picker
                  v-model="batchConfig.endTime"
                  placeholder="End time"
                  style="width: 100%"
                  value-format="HH:mm"
                />
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="Interval (minutes)" prop="interval">
            <el-input-number
              v-model="batchConfig.interval"
              :min="10"
              :max="120"
              :step="5"
            />
          </el-form-item>
        </el-form>
      </div>

      <!-- Step 2: Assign Students -->
      <div v-if="batchStep === 1" class="batch-step-content">
        <div class="time-slots">
          <div
            v-for="(slot, idx) in timeSlots"
            :key="idx"
            class="time-slot-card"
            :class="{ 'is-full': slot.students.length > 0 }"
          >
            <div class="slot-time">{{ slot.time }}</div>
            <el-select
              v-model="slot.students"
              multiple
              filterable
              placeholder="Select students"
              style="width: 100%"
              :max-collapse-tags="2"
            >
              <el-option
                v-for="stu in studentOptions"
                :key="stu.id"
                :label="stu.name"
                :value="stu.id"
              />
            </el-select>
          </div>
        </div>
      </div>

      <!-- Step 3: Confirm -->
      <div v-if="batchStep === 2" class="batch-step-content">
        <el-table :data="batchPreviewList" stripe style="width: 100%">
          <el-table-column prop="time" label="Time" width="160" />
          <el-table-column label="Student" min-width="160">
            <template #default="{ row }">
              {{ row.studentName || '-' }}
            </template>
          </el-table-column>
          <el-table-column prop="positionTitle" label="Position" min-width="150" />
        </el-table>
      </div>

      <template #footer>
        <el-button v-if="batchStep > 0" @click="batchStep--">Previous</el-button>
        <el-button v-if="batchStep < 2" type="primary" @click="nextBatchStep">Next</el-button>
        <el-button v-if="batchStep === 2" type="primary" :loading="batchScheduling" @click="handleBatchSchedule">
          Confirm Schedule
        </el-button>
      </template>
    </el-dialog>

    <!-- Feedback Dialog -->
    <el-dialog
      v-model="showFeedbackDialog"
      title="Interview Feedback"
      width="480px"
      :close-on-click-modal="false"
    >
      <el-form label-position="top">
        <el-form-item label="Result">
          <el-radio-group v-model="feedbackForm.result">
            <el-radio value="pass">Pass</el-radio>
            <el-radio value="fail">Fail</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="Notes">
          <el-input
            v-model="feedbackForm.notes"
            type="textarea"
            :rows="4"
            placeholder="Enter feedback notes..."
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showFeedbackDialog = false">Cancel</el-button>
        <el-button type="primary" :loading="submittingFeedback" @click="handleSubmitFeedback">
          Submit
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, List } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'
import dayjs from 'dayjs'
import {
  listInterviews as getEnterpriseInterviews,
  listPositions as getEnterprisePositions,
  scheduleInterview,
  batchScheduleInterviews,
  submitFeedback as interviewFeedback,
  listApplications as getEnterpriseApplications
} from '@/api/enterprise'

/* ─── Types ─────────────────────────────────────────── */
interface InterviewItem {
  id: number
  studentName: string
  positionTitle: string
  interviewTime: string
  type: string
  status: string
  interviewer: string
  studentId?: number
  positionId?: number
  location?: string
}

interface StudentOption {
  id: number
  name: string
}

interface PositionOption {
  id: number
  title: string
}

interface TimeSlot {
  time: string
  students: number[]
}

interface BatchPreviewItem {
  time: string
  studentName?: string
  positionTitle: string
}

/* ─── Filters ───────────────────────────────────────── */
const filters = reactive({
  positionId: undefined as number | undefined,
  status: ''
})

/* ─── State ─────────────────────────────────────────── */
const loading = ref(false)
const interviews = ref<InterviewItem[]>([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const positions = ref<PositionOption[]>([])
const studentOptions = ref<StudentOption[]>([])

/* ─── Single Schedule ──────────────────────────────── */
const showScheduleDialog = ref(false)
const scheduleFormRef = ref<FormInstance>()
const scheduleForm = reactive({
  positionId: undefined as number | undefined,
  studentId: undefined as number | undefined,
  interviewTime: '',
  type: 'online',
  location: '',
  interviewer: ''
})
const scheduleRules: FormRules = {
  positionId: [{ required: true, message: 'Please select a position', trigger: 'change' }],
  studentId: [{ required: true, message: 'Please select a student', trigger: 'change' }],
  interviewTime: [{ required: true, message: 'Please select interview time', trigger: 'change' }],
  type: [{ required: true, message: 'Please select type', trigger: 'change' }]
}
const scheduling = ref(false)

/* ─── Batch Schedule ────────────────────────────────── */
const showBatchScheduleDialog = ref(false)
const batchStep = ref(0)
const batchConfigFormRef = ref<FormInstance>()
const batchConfig = reactive({
  positionId: undefined as number | undefined,
  date: '',
  startTime: '',
  endTime: '',
  interval: 30
})
const batchConfigRules: FormRules = {
  positionId: [{ required: true, message: 'Please select a position', trigger: 'change' }],
  date: [{ required: true, message: 'Please select a date', trigger: 'change' }],
  startTime: [{ required: true, message: 'Please select start time', trigger: 'change' }],
  endTime: [{ required: true, message: 'Please select end time', trigger: 'change' }]
}
const timeSlots = ref<TimeSlot[]>([])
const batchScheduling = ref(false)
const currentPositionTitle = ref('')

/* ─── Feedback ──────────────────────────────────────── */
const showFeedbackDialog = ref(false)
const feedbackForm = reactive({
  result: 'pass' as 'pass' | 'fail',
  notes: ''
})
const submittingFeedback = ref(false)
const currentFeedbackId = ref<number | null>(null)

/* ─── Helpers ───────────────────────────────────────── */
function formatDateTime(dateStr?: string): string {
  if (!dateStr) return '-'
  return dayjs(dateStr).format('YYYY-MM-DD HH:mm')
}

function statusTagType(status: string): 'warning' | 'success' | 'danger' | 'info' | 'primary' {
  const map: Record<string, 'warning' | 'success' | 'danger' | 'info' | 'primary'> = {
    scheduled: 'warning',
    completed: 'success',
    cancelled: 'danger'
  }
  return map[status] || 'info'
}

function statusLabel(status: string): string {
  const map: Record<string, string> = {
    scheduled: 'Scheduled',
    completed: 'Completed',
    cancelled: 'Cancelled'
  }
  return map[status] || status
}

/* ─── Load Data ─────────────────────────────────────── */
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

async function loadStudentOptions() {
  try {
    const res = await getEnterpriseApplications({ page: 1, pageSize: 999 })
    const data = res.data || res
    const items = data.records || data.list || data || []
    studentOptions.value = items.map((a: any) => ({
      id: a.studentId || a.id,
      name: a.studentName
    }))
    // Deduplicate
    const seen = new Set<number>()
    studentOptions.value = studentOptions.value.filter(s => {
      const dup = seen.has(s.id)
      seen.add(s.id)
      return !dup
    })
  } catch {
    studentOptions.value = []
  }
}

async function loadInterviews() {
  loading.value = true
  try {
    const params: Record<string, any> = {
      page: currentPage.value,
      pageSize: pageSize.value
    }
    if (filters.positionId) params.positionId = filters.positionId
    if (filters.status) params.status = filters.status

    const res = await getEnterpriseInterviews(params)
    const data = res.data || res
    interviews.value = data.records || data.list || data.items || data || []
    total.value = data.total || 0
  } catch {
    interviews.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

/* ─── Event Handlers ────────────────────────────────── */
function handleFilterChange() {
  currentPage.value = 1
  loadInterviews()
}

function onPageChange(page: number) {
  currentPage.value = page
  loadInterviews()
}

function onSizeChange(size: number) {
  pageSize.value = size
  currentPage.value = 1
  loadInterviews()
}

/* ─── Single Schedule ───────────────────────────────── */
async function handleSchedule() {
  const valid = await scheduleFormRef.value?.validate().catch(() => false)
  if (!valid) return

  scheduling.value = true
  try {
    await scheduleInterview({
      positionId: scheduleForm.positionId,
      studentId: scheduleForm.studentId,
      interviewTime: scheduleForm.interviewTime,
      type: scheduleForm.type,
      location: scheduleForm.location,
      interviewer: scheduleForm.interviewer
    })
    ElMessage.success('Interview scheduled successfully')
    showScheduleDialog.value = false
    scheduleFormRef.value?.resetFields()
    loadInterviews()
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to schedule interview')
  } finally {
    scheduling.value = false
  }
}

/* ─── Batch Schedule ────────────────────────────────── */
function generateTimeSlots() {
  if (!batchConfig.date || !batchConfig.startTime || !batchConfig.endTime) return

  const slots: TimeSlot[] = []
  const date = batchConfig.date
  let current = dayjs(`${date} ${batchConfig.startTime}`)
  const end = dayjs(`${date} ${batchConfig.endTime}`)

  while (current.isBefore(end)) {
    const next = current.add(batchConfig.interval, 'minute')
    if (next.isAfter(end)) break
    slots.push({
      time: current.format('HH:mm') + ' - ' + next.format('HH:mm'),
      students: []
    })
    current = next
  }
  timeSlots.value = slots
}

async function nextBatchStep() {
  if (batchStep.value === 0) {
    const valid = await batchConfigFormRef.value?.validate().catch(() => false)
    if (!valid) return
    generateTimeSlots()
    // Load position title for preview
    const pos = positions.value.find(p => p.id === batchConfig.positionId)
    currentPositionTitle.value = pos?.title || ''
    batchStep.value = 1
  } else if (batchStep.value === 1) {
    // Check at least one student assigned
    const hasStudents = timeSlots.value.some(s => s.students.length > 0)
    if (!hasStudents) {
      ElMessage.warning('Please assign at least one student to a time slot')
      return
    }
    batchStep.value = 2
  }
}

const batchPreviewList = computed<BatchPreviewItem[]>(() => {
  const list: BatchPreviewItem[] = []
  for (const slot of timeSlots.value) {
    for (const stuId of slot.students) {
      const stu = studentOptions.value.find(s => s.id === stuId)
      list.push({
        time: slot.time,
        studentName: stu?.name || `Student #${stuId}`,
        positionTitle: currentPositionTitle.value
      })
    }
  }
  return list
})

async function handleBatchSchedule() {
  batchScheduling.value = true
  try {
    const interviewsData = timeSlots.value.flatMap(slot =>
      slot.students.map(stuId => ({
        studentId: stuId,
        time: `${batchConfig.date} ${slot.time.split(' - ')[0]}`,
        positionId: batchConfig.positionId
      }))
    )

    await batchScheduleInterviews({
      positionId: batchConfig.positionId,
      date: batchConfig.date,
      interviews: interviewsData
    })
    ElMessage.success(`Scheduled ${interviewsData.length} interviews successfully`)
    showBatchScheduleDialog.value = false
    batchStep.value = 0
    batchConfigFormRef.value?.resetFields()
    timeSlots.value = []
    loadInterviews()
  } catch (err: any) {
    ElMessage.error(err?.message || 'Batch scheduling failed')
  } finally {
    batchScheduling.value = false
  }
}

/* ─── Cancel Interview ──────────────────────────────── */
async function handleCancel(row: InterviewItem) {
  try {
    await ElMessageBox.confirm(
      'Are you sure you want to cancel this interview?',
      'Confirm Cancel',
      { confirmButtonText: 'Confirm', cancelButtonText: 'Cancel', type: 'warning' }
    )
    await updateApplicationStatus('cancelled' as any)
    // Use the existing updateApplicationStatus to cancel — pass interview ID as application ID
    const res = await import('@/api/enterprise')
    await res.updateApplicationStatus(row.id, { status: 'cancelled', type: 'interview' })
    ElMessage.success('Interview cancelled')
    loadInterviews()
  } catch {
    // User cancelled
  }
}

/* ─── Feedback ──────────────────────────────────────── */
function openFeedbackDialog(row: InterviewItem) {
  currentFeedbackId.value = row.id
  feedbackForm.result = 'pass'
  feedbackForm.notes = ''
  showFeedbackDialog.value = true
}

async function handleSubmitFeedback() {
  if (!currentFeedbackId.value) return
  submittingFeedback.value = true
  try {
    await interviewFeedback(currentFeedbackId.value, {
      result: feedbackForm.result,
      notes: feedbackForm.notes
    })
    ElMessage.success('Feedback submitted')
    showFeedbackDialog.value = false
    currentFeedbackId.value = null
    loadInterviews()
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to submit feedback')
  } finally {
    submittingFeedback.value = false
  }
}

/* ─── Dialog reset watches ──────────────────────────── */
watch(showScheduleDialog, (val) => {
  if (!val) {
    scheduleFormRef.value?.resetFields()
  }
})

watch(showBatchScheduleDialog, (val) => {
  if (!val) {
    batchStep.value = 0
    timeSlots.value = []
    batchConfigFormRef.value?.resetFields()
  }
})

watch(showFeedbackDialog, (val) => {
  if (!val) {
    currentFeedbackId.value = null
  }
})

/* ─── Lifecycle ─────────────────────────────────────── */
onMounted(() => {
  loadPositions()
  loadStudentOptions()
  loadInterviews()
})
</script>

<style scoped lang="scss">
.interview-manage {
  .page-header {
    margin-bottom: 16px;

    h2 {
      font-size: 20px;
      font-weight: 600;
      color: var(--text-primary);
      margin: 0;
    }
  }

  .filter-bar {
    margin-bottom: 16px;
    padding: 16px 20px;

    :deep(.el-form-item) {
      margin-bottom: 0;
    }
  }

  .student-info {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .pagination-wrapper {
    margin-top: 20px;
    padding: 12px 0;
  }

  .batch-steps {
    margin: 20px 0 32px;
  }

  .batch-step-content {
    min-height: 200px;
  }

  .time-slots {
    display: flex;
    flex-direction: column;
    gap: 12px;
    max-height: 400px;
    overflow-y: auto;

    .time-slot-card {
      display: flex;
      align-items: center;
      gap: 16px;
      padding: 12px 16px;
      background: var(--bg-color);
      border-radius: 6px;
      border: 1px solid var(--border-color);
      transition: border-color 0.2s;

      &.is-full {
        border-color: var(--primary-color);
        background: rgba(45, 140, 240, 0.04);
      }

      .slot-time {
        width: 140px;
        flex-shrink: 0;
        font-weight: 600;
        color: var(--text-primary);
        font-size: 14px;
      }

      .el-select {
        flex: 1;
      }
    }
  }
}
</style>
