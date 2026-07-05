<template>
  <div class="offer-manage">
    <!-- Header -->
    <div class="page-header flex-between">
      <h2>Offer Management</h2>
      <el-button type="primary" @click="showSendDialog = true">
        <el-icon><Plus /></el-icon>
        Send Offer
      </el-button>
    </div>

    <!-- Table -->
    <div class="page-card" v-loading="loading">
      <el-table
        :data="offers"
        stripe
        style="width: 100%"
        v-if="offers.length > 0 || loading"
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
        <el-table-column label="Salary" width="120">
          <template #default="{ row }">
            {{ formatSalary(row.salary) }}
          </template>
        </el-table-column>
        <el-table-column label="Entry Date" width="110">
          <template #default="{ row }">
            {{ formatDate(row.entryDate) }}
          </template>
        </el-table-column>
        <el-table-column label="Status" width="110">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" effect="plain">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="Sent Date" width="110">
          <template #default="{ row }">
            {{ formatDate(row.sentDate || row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="Actions" width="160" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'draft'"
              size="small"
              type="primary"
              link
              @click="handleSendOffer(row)"
            >
              Send
            </el-button>
            <el-button
              v-if="row.status === 'sent'"
              size="small"
              type="danger"
              link
              @click="handleRevoke(row)"
            >
              Revoke
            </el-button>
            <el-button
              v-if="row.status === 'accepted'"
              size="small"
              type="success"
              link
              @click="showCelebration(row)"
            >
              Celebrate
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- Empty State -->
      <el-empty v-if="!loading && offers.length === 0" description="No offers sent yet">
        <el-button type="primary" @click="showSendDialog = true">Send First Offer</el-button>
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

    <!-- Send Offer Dialog -->
    <el-dialog
      v-model="showSendDialog"
      title="Send Offer"
      width="640px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="offerFormRef"
        :model="offerForm"
        :rules="offerRules"
        label-position="top"
      >
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="Position" prop="positionId">
              <el-select v-model="offerForm.positionId" placeholder="Select position" style="width: 100%" @change="onPositionChange">
                <el-option
                  v-for="pos in positions"
                  :key="pos.id"
                  :label="pos.title"
                  :value="pos.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Student" prop="studentId">
              <el-select
                v-model="offerForm.studentId"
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
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="Salary" prop="salary">
              <el-input-number
                v-model="offerForm.salary"
                :min="0"
                :step="1000"
                style="width: 100%"
                placeholder="Salary amount"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Entry Date" prop="entryDate">
              <el-date-picker
                v-model="offerForm.entryDate"
                type="date"
                placeholder="Select entry date"
                style="width: 100%"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="Location" prop="location">
          <el-input
            v-model="offerForm.location"
            placeholder="Work location"
          />
        </el-form-item>
        <el-form-item label="Contract Terms" prop="contractTerms">
          <el-input
            v-model="offerForm.contractTerms"
            type="textarea"
            :rows="4"
            placeholder="Contract terms, benefits, etc."
            maxlength="2000"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showSendDialog = false">Cancel</el-button>
        <el-button type="primary" :loading="sendingOffer" @click="handleSendOfferSubmit">
          Send Offer
        </el-button>
      </template>
    </el-dialog>

    <!-- Celebration Overlay for Accepted Offers -->
    <div v-if="showCelebrationOverlay" class="celebration-overlay" @click="showCelebrationOverlay = false">
      <div class="celebration-content">
        <div class="confetti-container">
          <div
            v-for="n in 30"
            :key="n"
            class="confetti-piece"
            :style="confettiStyle(n)"
          />
        </div>
        <div class="celebration-text">
          <el-icon :size="48" color="#ff9900"><Trophy /></el-icon>
          <h2>Offer Accepted!</h2>
          <p>{{ celebrationStudentName }} has accepted the offer for</p>
          <p class="celebration-position">{{ celebrationPositionTitle }}</p>
          <el-button type="primary" @click="showCelebrationOverlay = false">Close</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Trophy } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'
import dayjs from 'dayjs'
import {
  listOffers as getEnterpriseOffers,
  listPositions as getEnterprisePositions,
  sendOffer,
  listApplications as getEnterpriseApplications
} from '@/api/enterprise'

/* ─── Types ─────────────────────────────────────────── */
interface OfferItem {
  id: number
  studentName: string
  positionTitle: string
  salary: number
  entryDate: string
  status: string
  sentDate?: string
  createdAt?: string
  positionId?: number
  studentId?: number
}

interface PositionOption {
  id: number
  title: string
}

interface StudentOption {
  id: number
  name: string
}

/* ─── State ─────────────────────────────────────────── */
const loading = ref(false)
const offers = ref<OfferItem[]>([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

const positions = ref<PositionOption[]>([])
const studentOptions = ref<StudentOption[]>([])

/* ─── Send Offer Dialog ─────────────────────────────── */
const showSendDialog = ref(false)
const offerFormRef = ref<FormInstance>()
const offerForm = reactive({
  positionId: undefined as number | undefined,
  studentId: undefined as number | undefined,
  salary: undefined as number | undefined,
  entryDate: '',
  location: '',
  contractTerms: ''
})

const offerRules: FormRules = {
  positionId: [{ required: true, message: 'Please select a position', trigger: 'change' }],
  studentId: [{ required: true, message: 'Please select a student', trigger: 'change' }],
  salary: [{ required: true, message: 'Please enter salary', trigger: 'blur' }],
  entryDate: [{ required: true, message: 'Please select entry date', trigger: 'change' }]
}

const sendingOffer = ref(false)

/* ─── Celebration ───────────────────────────────────── */
const showCelebrationOverlay = ref(false)
const celebrationStudentName = ref('')
const celebrationPositionTitle = ref('')

/* ─── Helpers ───────────────────────────────────────── */
function formatSalary(salary?: number): string {
  if (!salary) return '-'
  return `$${salary.toLocaleString()}`
}

function formatDate(dateStr?: string): string {
  if (!dateStr) return '-'
  return dayjs(dateStr).format('YYYY-MM-DD')
}

function statusTagType(status: string): 'info' | 'primary' | 'success' | 'danger' | 'warning' {
  const map: Record<string, 'info' | 'primary' | 'success' | 'danger' | 'warning'> = {
    draft: 'info',
    sent: 'primary',
    accepted: 'success',
    rejected: 'danger'
  }
  return map[status] || 'info'
}

function statusLabel(status: string): string {
  const map: Record<string, string> = {
    draft: 'Draft',
    sent: 'Sent',
    accepted: 'Accepted',
    rejected: 'Rejected'
  }
  return map[status] || status
}

/* ─── Random Confetti Style ─────────────────────────── */
function confettiStyle(index: number): Record<string, string> {
  const colors = ['#ff6b6b', '#ffd93d', '#6bcb77', '#4d96ff', '#ff6b9d', '#c44dff']
  const left = Math.random() * 100
  const delay = Math.random() * 3
  const duration = 2 + Math.random() * 3
  const size = 6 + Math.random() * 8
  const rotation = Math.random() * 360

  return {
    left: `${left}%`,
    width: `${size}px`,
    height: `${size}px`,
    backgroundColor: colors[index % colors.length],
    animationDelay: `${delay}s`,
    animationDuration: `${duration}s`,
    transform: `rotate(${rotation}deg)`,
    borderRadius: Math.random() > 0.5 ? '50%' : '2px'
  }
}

/* ─── Load Data ─────────────────────────────────────── */
async function loadOffers() {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      pageSize: pageSize.value
    }
    const res = await getEnterpriseOffers(params)
    const data = res.data || res
    offers.value = data.records || data.list || data.items || data || []
    total.value = data.total || 0
  } catch {
    offers.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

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
    const res = await getEnterpriseApplications({ page: 1, pageSize: 999, status: 'screening_passed' })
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

/* ─── Event Handlers ────────────────────────────────── */
function onPageChange(page: number) {
  currentPage.value = page
  loadOffers()
}

function onSizeChange(size: number) {
  pageSize.value = size
  currentPage.value = 1
  loadOffers()
}

function onPositionChange(posId: number) {
  const pos = positions.value.find(p => p.id === posId)
  if (pos) {
    // Optionally update location or other defaults based on position
  }
}

/* ─── Send Offer ────────────────────────────────────── */
async function handleSendOfferSubmit() {
  const valid = await offerFormRef.value?.validate().catch(() => false)
  if (!valid) return

  sendingOffer.value = true
  try {
    await sendOffer({
      positionId: offerForm.positionId,
      studentId: offerForm.studentId,
      salary: offerForm.salary,
      entryDate: offerForm.entryDate,
      location: offerForm.location,
      contractTerms: offerForm.contractTerms
    })
    ElMessage.success('Offer sent successfully')
    showSendDialog.value = false
    offerFormRef.value?.resetFields()
    loadOffers()
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to send offer')
  } finally {
    sendingOffer.value = false
  }
}

async function handleSendOffer(row: OfferItem) {
  try {
    await ElMessageBox.confirm(
      `Send offer to ${row.studentName} for ${row.positionTitle}?`,
      'Send Offer',
      { confirmButtonText: 'Send', cancelButtonText: 'Cancel', type: 'info' }
    )
    // The draft row may have an ID; update its status
    const { updateApplicationStatus } = await import('@/api/enterprise')
    await updateApplicationStatus(row.id, { status: 'sent', type: 'offer' })
    ElMessage.success('Offer sent')
    loadOffers()
  } catch {
    // User cancelled
  }
}

/* ─── Revoke Offer ──────────────────────────────────── */
async function handleRevoke(row: OfferItem) {
  ElMessage.info('Offer revocation is not available')
}

/* ─── Celebration ───────────────────────────────────── */
function showCelebration(row: OfferItem) {
  celebrationStudentName.value = row.studentName
  celebrationPositionTitle.value = row.positionTitle
  showCelebrationOverlay.value = true
}

/* ─── Dialog reset ──────────────────────────────────── */
watch(showSendDialog, (val) => {
  if (!val) {
    offerFormRef.value?.resetFields()
  }
})

/* ─── Lifecycle ─────────────────────────────────────── */
onMounted(() => {
  loadPositions()
  loadStudentOptions()
  loadOffers()
})
</script>

<style scoped lang="scss">
.offer-manage {
  .page-header {
    margin-bottom: 16px;

    h2 {
      font-size: 20px;
      font-weight: 600;
      color: var(--text-primary);
      margin: 0;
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
}

/* ─── Celebration Overlay ─────────────────────────── */
.celebration-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 9999;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  animation: fadeIn 0.3s ease;

  .celebration-content {
    position: relative;
    text-align: center;
    padding: 60px 80px;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 20px;
    overflow: hidden;
    cursor: default;
    box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  }

  .celebration-text {
    position: relative;
    z-index: 2;
    color: #fff;

    h2 {
      font-size: 36px;
      font-weight: 700;
      margin: 16px 0 8px;
    }

    p {
      font-size: 16px;
      opacity: 0.9;
      margin-bottom: 4px;
    }

    .celebration-position {
      font-size: 20px;
      font-weight: 600;
      opacity: 1;
      margin-bottom: 24px;
    }
  }
}

.confetti-container {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  overflow: hidden;
}

.confetti-piece {
  position: absolute;
  top: -20px;
  animation: confettiFall linear infinite;
  opacity: 0.9;
}

@keyframes confettiFall {
  0% {
    transform: translateY(-20px) rotate(0deg);
    opacity: 1;
  }
  100% {
    transform: translateY(500px) rotate(720deg);
    opacity: 0;
  }
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}
</style>
