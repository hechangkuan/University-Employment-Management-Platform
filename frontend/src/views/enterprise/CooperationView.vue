<template>
  <div class="cooperation-view">
    <!-- Page Header -->
    <div class="page-header flex-between">
      <div>
        <h2>Cooperation Management</h2>
        <p class="text-secondary page-desc">Manage school-enterprise cooperation and partnerships</p>
      </div>
      <el-button type="primary" @click="showApplyDialog = true">
        <el-icon><Plus /></el-icon>
        Apply Cooperation
      </el-button>
    </div>

    <!-- Cooperations Table -->
    <div class="page-card" v-loading="loading">
      <!-- Table -->
      <el-table
        :data="cooperations"
        stripe
        style="width: 100%"
        v-if="cooperations.length > 0 || loading"
      >
        <el-table-column prop="collegeName" label="College" min-width="180" />
        <el-table-column label="Type" width="220">
          <template #default="{ row }">
            <el-tag
              :type="cooperationTypeTagType(row.type)"
              effect="plain"
            >
              {{ cooperationTypeLabel(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="Status" width="130">
          <template #default="{ row }">
            <el-tag
              :type="statusTagType(row.status)"
              effect="dark"
            >
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="Application Date" width="140">
          <template #default="{ row }">
            {{ formatDate(row.createdAt || row.applyDate) }}
          </template>
        </el-table-column>
        <el-table-column label="Actions" width="100" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'pending'"
              size="small"
              type="warning"
              link
            >
              Pending Review
            </el-button>
            <el-button
              v-else-if="row.status === 'approved'"
              size="small"
              type="success"
              link
            >
              <el-icon><CircleCheck /></el-icon>
              Approved
            </el-button>
            <el-button
              v-else-if="row.status === 'rejected'"
              size="small"
              type="danger"
              link
            >
              View Reason
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- Empty State -->
      <el-empty v-if="!loading && cooperations.length === 0" description="No cooperation records yet">
        <el-button type="primary" @click="showApplyDialog = true">Apply Now</el-button>
      </el-empty>

      <!-- Loading skeleton for initial load - handled by v-loading -->
    </div>

    <!-- Apply Cooperation Dialog -->
    <el-dialog
      v-model="showApplyDialog"
      title="Apply for Cooperation"
      width="560px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="applyFormRef"
        :model="applyForm"
        :rules="applyRules"
        label-position="top"
      >
        <el-form-item label="College" prop="collegeId">
          <el-select
            v-model="applyForm.collegeId"
            placeholder="Select college"
            filterable
            style="width: 100%"
          >
            <el-option
              v-for="college in colleges"
              :key="college.id"
              :label="college.name"
              :value="college.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="Cooperation Type" prop="type">
          <el-select v-model="applyForm.type" placeholder="Select type" style="width: 100%">
            <el-option label="School-Enterprise Cooperation" value="school_enterprise" />
            <el-option label="Internship Base" value="internship_base" />
            <el-option label="Industry-Academia Project" value="industry_academia" />
          </el-select>
        </el-form-item>
        <el-form-item label="Description" prop="description">
          <el-input
            v-model="applyForm.description"
            type="textarea"
            :rows="5"
            placeholder="Describe the cooperation purpose, scope, expected outcomes..."
            maxlength="2000"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showApplyDialog = false">Cancel</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">
          Submit Application
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, CircleCheck } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'
import dayjs from 'dayjs'
import { listCooperations as getEnterpriseCooperations, applyCooperation } from '@/api/cooperation'
import { getColleges } from '@/api/common'

/* ─── Types ─────────────────────────────────────────── */
interface CooperationItem {
  id: number
  collegeName: string
  type: string
  status: string
  createdAt?: string
  applyDate?: string
  rejectReason?: string
}

interface CollegeOption {
  id: number
  name: string
}

/* ─── State ─────────────────────────────────────────── */
const loading = ref(false)
const cooperations = ref<CooperationItem[]>([])
const colleges = ref<CollegeOption[]>([])

/* ─── Apply Dialog ──────────────────────────────────── */
const showApplyDialog = ref(false)
const applyFormRef = ref<FormInstance>()
const applyForm = reactive({
  collegeId: undefined as number | undefined,
  type: '',
  description: ''
})
const applyRules: FormRules = {
  collegeId: [{ required: true, message: 'Please select a college', trigger: 'change' }],
  type: [{ required: true, message: 'Please select cooperation type', trigger: 'change' }],
  description: [{ required: true, message: 'Please enter a description', trigger: 'blur' }]
}
const submitting = ref(false)

/* ─── Helpers ───────────────────────────────────────── */
function formatDate(dateStr?: string): string {
  if (!dateStr) return '-'
  return dayjs(dateStr).format('YYYY-MM-DD')
}

function cooperationTypeLabel(type: string): string {
  const map: Record<string, string> = {
    school_enterprise: 'School-Enterprise Cooperation',
    internship_base: 'Internship Base',
    industry_academia: 'Industry-Academia Project'
  }
  return map[type] || type
}

function cooperationTypeTagType(type: string): 'success' | 'warning' | 'primary' | 'info' {
  const map: Record<string, 'success' | 'warning' | 'primary' | 'info'> = {
    school_enterprise: 'primary',
    internship_base: 'success',
    industry_academia: 'warning'
  }
  return map[type] || 'info'
}

function statusTagType(status: string): 'warning' | 'success' | 'danger' | 'info' {
  const map: Record<string, 'warning' | 'success' | 'danger' | 'info'> = {
    pending: 'warning',
    approved: 'success',
    rejected: 'danger'
  }
  return map[status] || 'info'
}

function statusLabel(status: string): string {
  const map: Record<string, string> = {
    pending: 'Pending',
    approved: 'Approved',
    rejected: 'Rejected'
  }
  return map[status] || status
}

/* ─── Load Data ─────────────────────────────────────── */
async function loadCooperations() {
  loading.value = true
  try {
    const res = await getEnterpriseCooperations()
    const data = res.data || res
    cooperations.value = Array.isArray(data) ? data : data.records || data.list || data || []
  } catch {
    cooperations.value = []
  } finally {
    loading.value = false
  }
}

async function loadColleges() {
  try {
    const res = await getColleges()
    const data = res.data || res
    const items = Array.isArray(data) ? data : data.records || data.list || []
    colleges.value = items.map((c: any) => ({
      id: c.id || c.collegeId,
      name: c.name || c.collegeName
    }))
  } catch {
    colleges.value = []
  }
}

/* ─── Submit Application ────────────────────────────── */
async function handleSubmit() {
  const valid = await applyFormRef.value?.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    await applyCooperation({
      collegeId: applyForm.collegeId,
      type: applyForm.type,
      description: applyForm.description
    })
    ElMessage.success('Cooperation application submitted successfully')
    showApplyDialog.value = false
    applyFormRef.value?.resetFields()
    loadCooperations()
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to submit application')
  } finally {
    submitting.value = false
  }
}

/* ─── Dialog Reset ──────────────────────────────────── */
watch(showApplyDialog, (val) => {
  if (!val) {
    applyFormRef.value?.resetFields()
  }
})

/* ─── Lifecycle ─────────────────────────────────────── */
onMounted(() => {
  loadColleges()
  loadCooperations()
})
</script>

<style scoped lang="scss">
.cooperation-view {
  .page-header {
    margin-bottom: 16px;

    h2 {
      font-size: 20px;
      font-weight: 600;
      color: var(--text-primary);
      margin: 0 0 4px 0;
    }

    .page-desc {
      margin: 0;
      font-size: 13px;
    }
  }

  .page-card {
    // Table styling handled by Element Plus
  }

  .status-badge {
    display: inline-flex;
    align-items: center;
    gap: 4px;
    padding: 2px 10px;
    border-radius: 12px;
    font-size: 12px;
    font-weight: 500;

    &.status-pending {
      background: rgba(255, 153, 0, 0.1);
      color: #ff9900;
    }

    &.status-approved {
      background: rgba(25, 190, 107, 0.1);
      color: #19be6b;
    }

    &.status-rejected {
      background: rgba(237, 64, 20, 0.1);
      color: #ed4014;
    }
  }
}
</style>
