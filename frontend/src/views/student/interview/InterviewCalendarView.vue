<template>
  <div class="interview-calendar-view">
    <!-- Header -->
    <div class="page-header">
      <h2>Interview Calendar</h2>
      <div class="header-actions">
        <el-radio-group v-model="viewMode" size="default" @change="handleViewModeChange">
          <el-radio-button value="month">Month</el-radio-button>
          <el-radio-button value="week">Week</el-radio-button>
          <el-radio-button value="agenda">Agenda</el-radio-button>
        </el-radio-group>
      </div>
    </div>

    <!-- Loading -->
    <div v-if="loading" v-loading="loading" class="loading-container" />

    <template v-else>
      <!-- ===== Month View ===== -->
      <div v-show="viewMode === 'month'" class="calendar-wrapper">
        <el-calendar v-model="currentDate">
          <template #date-cell="{ data }">
            <div class="calendar-cell" @click="handleDayClick(data.day)">
              <span
                class="cell-day"
                :class="{
                  'is-today': isToday(data.day),
                  'is-current-month': data.type === 'current-month',
                  'is-other-month': data.type !== 'current-month',
                }"
              >
                {{ data.day.split('-').pop()?.replace(/^0/, '') }}
              </span>
              <div v-if="getDayInterviews(data.day).length > 0" class="cell-dots">
                <span
                  v-for="(it, idx) in getDayInterviews(data.day).slice(0, 3)"
                  :key="idx"
                  class="interview-dot"
                  :class="it.interviewType === 'online' ? 'dot-online' : 'dot-offline'"
                  :title="it.positionName"
                />
                <span
                  v-if="getDayInterviews(data.day).length > 3"
                  class="dot-more"
                >
                  +{{ getDayInterviews(data.day).length - 3 }}
                </span>
              </div>
            </div>
          </template>
        </el-calendar>
      </div>

      <!-- ===== Week View ===== -->
      <div v-show="viewMode === 'week'" class="week-view">
        <el-card shadow="never" class="table-card">
          <el-table :data="currentWeekInterviews" stripe style="width: 100%" empty-text=" ">
            <template #empty>
              <el-empty description="No interviews this week" />
            </template>
            <el-table-column label="Date" width="140">
              <template #default="{ row }">
                {{ dayjs(row.interviewTime).format('YYYY-MM-DD') }}
              </template>
            </el-table-column>
            <el-table-column label="Time" width="120">
              <template #default="{ row }">
                {{ formatTimeRange(row) }}
              </template>
            </el-table-column>
            <el-table-column prop="companyName" label="Company" min-width="150" />
            <el-table-column prop="positionName" label="Position" min-width="160" />
            <el-table-column label="Type" width="100">
              <template #default="{ row }">
                <el-tag
                  :type="row.interviewType === 'online' ? 'primary' : 'success'"
                  size="small"
                  effect="plain"
                >
                  {{ row.interviewType === 'online' ? 'Online' : 'Offline' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="Status" width="110">
              <template #default="{ row }">
                <el-tag
                  :type="weekStatusTag(row.status)"
                  size="small"
                  effect="dark"
                >
                  {{ weekStatusLabel(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </div>

      <!-- ===== Agenda View ===== -->
      <div v-show="viewMode === 'agenda'" class="agenda-view">
        <el-empty v-if="upcomingInterviews.length === 0" description="No upcoming interviews" />
        <el-timeline v-else>
          <el-timeline-item
            v-for="item in upcomingInterviews"
            :key="item.id"
            :timestamp="dayjs(item.interviewTime).format('YYYY-MM-DD HH:mm')"
            placement="top"
            :color="item.interviewType === 'online' ? '#409eff' : '#67c23a'"
          >
            <el-card shadow="hover" class="agenda-card">
              <div class="agenda-card-header">
                <span class="agenda-position">{{ item.positionName }}</span>
                <el-tag
                  :type="item.interviewType === 'online' ? 'primary' : 'success'"
                  size="small"
                  effect="plain"
                >
                  {{ item.interviewType === 'online' ? 'Online' : 'Offline' }}
                </el-tag>
              </div>
              <p class="agenda-company">{{ item.companyName }}</p>
              <p class="agenda-meta">
                {{ formatTimeRange(item) }}
                <template v-if="item.interviewType === 'offline' && item.location">
                  &middot; {{ item.location }}
                </template>
                <template v-if="item.interviewType === 'online' && item.link">
                  &middot;
                  <el-link type="primary" :href="item.link" target="_blank" :underline="false">
                    Join Link
                  </el-link>
                </template>
              </p>
            </el-card>
          </el-timeline-item>
        </el-timeline>
      </div>
    </template>

    <!-- Day Detail Dialog -->
    <el-dialog
      v-model="dayDialogVisible"
      :title="selectedDayLabel"
      width="500px"
    >
      <div v-if="selectedDayInterviews.length === 0" class="dialog-empty">
        <el-empty description="No interviews on this day" />
      </div>
      <div v-else class="day-interview-list">
        <div
          v-for="item in selectedDayInterviews"
          :key="item.id"
          class="day-interview-item"
        >
          <div class="day-item-time">
            <el-icon><Clock /></el-icon>
            <span>{{ formatTimeRange(item) }}</span>
          </div>
          <div class="day-item-info">
            <span class="day-item-company">{{ item.companyName }}</span>
            <span class="day-item-position">{{ item.positionName }}</span>
          </div>
          <el-tag
            :type="item.interviewType === 'online' ? 'primary' : 'success'"
            size="small"
            effect="plain"
          >
            {{ item.interviewType === 'online' ? 'Online' : 'Offline' }}
          </el-tag>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Clock } from '@element-plus/icons-vue'
import { getInterviewList } from '@/api/user'
import dayjs from 'dayjs'
import isoWeek from 'dayjs/plugin/isoWeek'
import isSameOrAfter from 'dayjs/plugin/isSameOrAfter'

dayjs.extend(isoWeek)
dayjs.extend(isSameOrAfter)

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
  note?: string
  rated?: boolean
}

// ----- View mode -----
type ViewMode = 'month' | 'week' | 'agenda'
const viewMode = ref<ViewMode>('month')

function handleViewModeChange() {
  // no extra fetch needed; computed properties react
}

// ----- Month calendar date -----
const currentDate = ref<Date>(new Date())

// ----- Data -----
const loading = ref(false)
const allInterviews = ref<InterviewRecord[]>([])

async function fetchInterviews() {
  loading.value = true
  try {
    const res = await getInterviewList({})
    allInterviews.value = (res.data?.list ?? res.data?.records ?? res.data ?? []) as InterviewRecord[]
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to load interviews')
    allInterviews.value = []
  } finally {
    loading.value = false
  }
}

// ----- Group interviews by date (YYYY-MM-DD) -----
const interviewsByDate = computed<Map<string, InterviewRecord[]>>(() => {
  const map = new Map<string, InterviewRecord[]>()
  for (const item of allInterviews.value) {
    const key = dayjs(item.interviewTime).format('YYYY-MM-DD')
    if (!map.has(key)) {
      map.set(key, [])
    }
    // eslint-disable-next-line @typescript-eslint/no-non-null-assertion
    map.get(key)!.push(item)
  }
  return map
})

function getDayInterviews(dateStr: string): InterviewRecord[] {
  return interviewsByDate.value.get(dateStr) ?? []
}

// ----- Calendar helpers -----
function isToday(dateStr: string): boolean {
  return dayjs(dateStr).isSame(dayjs(), 'day')
}

// ----- Day dialog -----
const dayDialogVisible = ref(false)
const selectedDay = ref<string>('')

const selectedDayLabel = computed(() => {
  if (!selectedDay.value) return ''
  return dayjs(selectedDay.value).format('dddd, MMMM D, YYYY')
})

const selectedDayInterviews = computed<InterviewRecord[]>(() => {
  return getDayInterviews(selectedDay.value)
})

function handleDayClick(dayStr: string) {
  selectedDay.value = dayStr
  dayDialogVisible.value = true
}

// ----- Week view -----
const currentWeekInterviews = computed<InterviewRecord[]>(() => {
  // Determine the current week based on the selected month date
  // We just use "today" as anchor, but let's use the currentDate for month, or just today for week
  const today = dayjs()
  const startOfWeek = today.startOf('isoWeek')
  const endOfWeek = today.endOf('isoWeek')

  return allInterviews.value.filter((item) => {
    const d = dayjs(item.interviewTime)
    return d.isSameOrAfter(startOfWeek, 'day') && d.isBefore(endOfWeek.add(1, 'day'), 'day')
  }).sort((a, b) => dayjs(a.interviewTime).valueOf() - dayjs(b.interviewTime).valueOf())
})

function weekStatusLabel(status: InterviewStatus): string {
  const map: Record<InterviewStatus, string> = {
    pending: 'Pending',
    confirmed: 'Confirmed',
    completed: 'Completed',
    cancelled: 'Cancelled',
  }
  return map[status] || status
}

function weekStatusTag(status: InterviewStatus): string {
  const map: Record<InterviewStatus, string> = {
    pending: 'warning',
    confirmed: 'success',
    completed: 'info',
    cancelled: 'danger',
  }
  return map[status] || 'info'
}

// ----- Agenda view -----
const upcomingInterviews = computed<InterviewRecord[]>(() => {
  const now = dayjs()
  return allInterviews.value
    .filter((item) => {
      const d = dayjs(item.interviewTime)
      return d.isSameOrAfter(now, 'day') && item.status !== 'cancelled'
    })
    .sort((a, b) => dayjs(a.interviewTime).valueOf() - dayjs(b.interviewTime).valueOf())
})

// ----- Formatting -----
function formatTimeRange(item: InterviewRecord): string {
  const start = dayjs(item.interviewTime)
  const base = start.format('HH:mm')
  if (item.endTime) {
    return `${base} - ${dayjs(item.endTime).format('HH:mm')}`
  }
  return base
}

// ----- Init -----
onMounted(() => {
  fetchInterviews()
})
</script>

<style scoped>
.interview-calendar-view {
  padding: 24px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 22px;
  font-weight: 600;
  color: #303133;
}

.header-actions {
  flex-shrink: 0;
}

.loading-container {
  min-height: 400px;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* ===== Calendar ===== */
.calendar-wrapper {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
}

.calendar-wrapper :deep(.el-calendar) {
  --el-calendar-border: 1px solid #ebeef5;
}

.calendar-wrapper :deep(.el-calendar-table td.is-today) {
  background-color: transparent;
}

.calendar-wrapper :deep(.el-calendar-table td.is-selected) {
  background-color: transparent;
}

.calendar-cell {
  min-height: 70px;
  cursor: pointer;
  padding: 2px;
}

.cell-day {
  display: inline-block;
  width: 24px;
  height: 24px;
  line-height: 24px;
  text-align: center;
  font-size: 13px;
  border-radius: 50%;
  margin-bottom: 2px;
}

.is-today {
  background-color: #409eff;
  color: #fff;
  font-weight: 600;
}

.is-current-month {
  color: #303133;
}

.is-other-month {
  color: #c0c4cc;
}

.cell-dots {
  display: flex;
  flex-wrap: wrap;
  gap: 3px;
  align-items: center;
}

.interview-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  display: inline-block;
}

.dot-online {
  background-color: #409eff;
}

.dot-offline {
  background-color: #67c23a;
}

.dot-more {
  font-size: 10px;
  color: #909399;
  line-height: 1;
}

/* ===== Week View ===== */
.week-view .table-card {
  border-radius: 8px;
}

.week-view .table-card :deep(.el-card__body) {
  padding: 0;
}

/* ===== Agenda View ===== */
.agenda-view {
  max-width: 720px;
  margin: 0 auto;
}

.agenda-card {
  border-radius: 8px;
}

.agenda-card :deep(.el-card__body) {
  padding: 14px 18px;
}

.agenda-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

.agenda-position {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.agenda-company {
  font-size: 13px;
  color: #909399;
  margin: 0 0 4px 0;
}

.agenda-meta {
  font-size: 12px;
  color: #606266;
  margin: 0;
}

.agenda-meta .el-link {
  font-size: 12px;
}

/* ===== Day Dialog ===== */
.dialog-empty {
  padding: 20px 0;
}

.day-interview-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.day-interview-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  transition: background-color 0.2s;
}

.day-interview-item:hover {
  background-color: #f5f7fa;
}

.day-item-time {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #606266;
  white-space: nowrap;
  min-width: 90px;
}

.day-item-time .el-icon {
  font-size: 14px;
  color: #909399;
}

.day-item-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.day-item-company {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.day-item-position {
  font-size: 12px;
  color: #909399;
}
</style>
