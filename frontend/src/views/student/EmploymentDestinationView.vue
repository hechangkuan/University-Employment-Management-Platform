<template>
  <div class="employment-destination-view">
    <div class="page-header">
      <h2 class="page-title">Employment Destination Registration</h2>
    </div>

    <el-row :gutter="24">
      <!-- Current Status Section -->
      <el-col :xs="24" :lg="10">
        <el-card class="status-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <el-icon><InfoFilled /></el-icon>
              <span>Current Status</span>
            </div>
          </template>

          <div v-if="statusLoading" class="loading-container">
            <el-skeleton :rows="4" animated />
          </div>

          <div v-else-if="error" class="error-container">
            <el-alert
              :title="error"
              type="error"
              show-icon
              :closable="false"
            />
            <el-button
              type="primary"
              size="small"
              style="margin-top: 12px"
              @click="fetchStatus"
            >
              Retry
            </el-button>
          </div>

          <div v-else-if="existingData" class="status-content">
            <div class="status-badge">
              <el-tag type="success" size="large" effect="dark">
                Submitted
              </el-tag>
            </div>

            <div class="info-list">
              <div class="info-item">
                <span class="info-label">Destination Type</span>
                <span class="info-value">{{ destinationTypeLabel(existingData.destinationType) }}</span>
              </div>

              <template v-if="existingData.destinationType === 'employment'">
                <div class="info-item">
                  <span class="info-label">Company</span>
                  <span class="info-value">{{ existingData.companyName }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">Position</span>
                  <span class="info-value">{{ existingData.position }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">Salary</span>
                  <span class="info-value">${{ existingData.salary?.toLocaleString() }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">Location</span>
                  <span class="info-value">{{ existingData.location }}</span>
                </div>
              </template>

              <template v-else-if="existingData.destinationType === 'graduate_study'">
                <div class="info-item">
                  <span class="info-label">University</span>
                  <span class="info-value">{{ existingData.universityName }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">Program</span>
                  <span class="info-value">{{ existingData.program }}</span>
                </div>
              </template>

              <template v-else-if="existingData.destinationType === 'study_abroad'">
                <div class="info-item">
                  <span class="info-label">Country</span>
                  <span class="info-value">{{ existingData.country }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">University</span>
                  <span class="info-value">{{ existingData.universityName }}</span>
                </div>
              </template>

              <template v-else-if="existingData.destinationType === 'entrepreneurship'">
                <div class="info-item">
                  <span class="info-label">Project Name</span>
                  <span class="info-value">{{ existingData.projectName }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">Industry</span>
                  <span class="info-value">{{ existingData.industry }}</span>
                </div>
              </template>
            </div>

            <div v-if="existingData.submittedAt" class="submitted-at">
              Submitted on {{ formatDate(existingData.submittedAt) }}
            </div>
          </div>

          <div v-else class="status-content">
            <div class="status-badge">
              <el-tag type="info" size="large" effect="dark">
                Not Submitted
              </el-tag>
            </div>
            <p class="status-hint">
              You haven't registered your employment destination yet.
              Please fill out the form to submit your information.
            </p>
          </div>
        </el-card>
      </el-col>

      <!-- Form Section -->
      <el-col :xs="24" :lg="14">
        <el-card class="form-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <el-icon><Edit /></el-icon>
              <span>{{ existingData ? 'Update Information' : 'Submit Information' }}</span>
            </div>
          </template>

          <el-form
            ref="formRef"
            :model="form"
            :rules="formRules"
            label-position="top"
            size="default"
            class="dest-form"
          >
            <el-form-item label="Destination Type" prop="destinationType">
              <el-select
                v-model="form.destinationType"
                placeholder="Select destination type"
                style="width: 100%"
                @change="handleTypeChange"
              >
                <el-option label="Employment" value="employment" />
                <el-option label="Graduate Study" value="graduate_study" />
                <el-option label="Study Abroad" value="study_abroad" />
                <el-option label="Entrepreneurship" value="entrepreneurship" />
              </el-select>
            </el-form-item>

            <!-- Employment Fields -->
            <template v-if="form.destinationType === 'employment'">
              <el-form-item label="Company Name" prop="companyName">
                <el-input v-model="form.companyName" placeholder="Enter company name" />
              </el-form-item>
              <el-form-item label="Position" prop="position">
                <el-input v-model="form.position" placeholder="Enter position title" />
              </el-form-item>
              <el-form-item label="Annual Salary (USD)" prop="salary">
                <el-input-number
                  v-model="form.salary"
                  :min="0"
                  :step="1000"
                  style="width: 100%"
                  placeholder="Enter salary"
                />
              </el-form-item>
              <el-form-item label="Location" prop="location">
                <el-input v-model="form.location" placeholder="e.g. New York, NY" />
              </el-form-item>
            </template>

            <!-- Graduate Study Fields -->
            <template v-if="form.destinationType === 'graduate_study'">
              <el-form-item label="University Name" prop="universityName">
                <el-input v-model="form.universityName" placeholder="Enter university name" />
              </el-form-item>
              <el-form-item label="Program" prop="program">
                <el-input v-model="form.program" placeholder="e.g. Master of Science in Computer Science" />
              </el-form-item>
            </template>

            <!-- Study Abroad Fields -->
            <template v-if="form.destinationType === 'study_abroad'">
              <el-form-item label="Country" prop="country">
                <el-input v-model="form.country" placeholder="Enter country" />
              </el-form-item>
              <el-form-item label="University Name" prop="universityName">
                <el-input v-model="form.universityName" placeholder="Enter university name" />
              </el-form-item>
            </template>

            <!-- Entrepreneurship Fields -->
            <template v-if="form.destinationType === 'entrepreneurship'">
              <el-form-item label="Project Name" prop="projectName">
                <el-input v-model="form.projectName" placeholder="Enter project/business name" />
              </el-form-item>
              <el-form-item label="Industry" prop="industry">
                <el-input v-model="form.industry" placeholder="e.g. Technology, Healthcare" />
              </el-form-item>
            </template>

            <el-form-item>
              <el-button
                type="primary"
                size="large"
                :loading="submitting"
                :disabled="submitting || !form.destinationType"
                @click="handleSubmit"
              >
                {{ submitting ? 'Submitting...' : 'Submit' }}
              </el-button>
              <el-button
                v-if="existingData"
                size="large"
                @click="resetForm"
              >
                Reset
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { InfoFilled, Edit } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'
import dayjs from 'dayjs'

import {
  getEmploymentDestination,
  submitEmploymentDestination
} from '@/api/user'

/* ------------------------------------------------------------------ */
/*  Types                                                              */
/* ------------------------------------------------------------------ */
type DestinationType = 'employment' | 'graduate_study' | 'study_abroad' | 'entrepreneurship'

interface EmploymentDestination {
  destinationType: DestinationType
  companyName?: string
  position?: string
  salary?: number
  location?: string
  universityName?: string
  program?: string
  country?: string
  projectName?: string
  industry?: string
  submittedAt?: string
  [key: string]: any
}

interface DestinationForm {
  destinationType: DestinationType | ''
  companyName: string
  position: string
  salary: number | undefined
  location: string
  universityName: string
  program: string
  country: string
  projectName: string
  industry: string
}

/* ------------------------------------------------------------------ */
/*  State                                                              */
/* ------------------------------------------------------------------ */
const formRef = ref<FormInstance>()
const submitting = ref(false)
const statusLoading = ref(true)
const error = ref<string | null>(null)
const existingData = ref<EmploymentDestination | null>(null)

const form = reactive<DestinationForm>({
  destinationType: '',
  companyName: '',
  position: '',
  salary: undefined,
  location: '',
  universityName: '',
  program: '',
  country: '',
  projectName: '',
  industry: ''
})

/* ------------------------------------------------------------------ */
/*  Validation rules                                                   */
/* ------------------------------------------------------------------ */
const formRules: FormRules = {
  destinationType: [
    { required: true, message: 'Please select destination type', trigger: 'change' }
  ],
  companyName: [
    { required: true, message: 'Please enter company name', trigger: 'blur' }
  ],
  position: [
    { required: true, message: 'Please enter position title', trigger: 'blur' }
  ],
  salary: [
    { required: true, message: 'Please enter salary', trigger: 'blur' }
  ],
  location: [
    { required: true, message: 'Please enter location', trigger: 'blur' }
  ],
  universityName: [
    { required: true, message: 'Please enter university name', trigger: 'blur' }
  ],
  program: [
    { required: true, message: 'Please enter program', trigger: 'blur' }
  ],
  country: [
    { required: true, message: 'Please enter country', trigger: 'blur' }
  ],
  projectName: [
    { required: true, message: 'Please enter project name', trigger: 'blur' }
  ],
  industry: [
    { required: true, message: 'Please enter industry', trigger: 'blur' }
  ]
}

/* ------------------------------------------------------------------ */
/*  Methods                                                            */
/* ------------------------------------------------------------------ */
const destinationTypeLabel = (type: DestinationType): string => {
  const map: Record<DestinationType, string> = {
    employment: 'Employment',
    graduate_study: 'Graduate Study',
    study_abroad: 'Study Abroad',
    entrepreneurship: 'Entrepreneurship'
  }
  return map[type] || type
}

const formatDate = (dateStr: string): string => {
  return dayjs(dateStr).format('YYYY-MM-DD HH:mm')
}

const fetchStatus = async () => {
  statusLoading.value = true
  error.value = null
  try {
    const res = await getEmploymentDestination()
    const data = (res.data || res) as EmploymentDestination | null
    if (data && data.destinationType) {
      existingData.value = data
      // Pre-fill the form with existing data
      Object.assign(form, {
        destinationType: data.destinationType || '',
        companyName: data.companyName || '',
        position: data.position || '',
        salary: data.salary ?? undefined,
        location: data.location || '',
        universityName: data.universityName || '',
        program: data.program || '',
        country: data.country || '',
        projectName: data.projectName || '',
        industry: data.industry || ''
      })
    } else {
      existingData.value = null
    }
  } catch (err: any) {
    error.value = err?.message || 'Failed to load current status'
    existingData.value = null
  } finally {
    statusLoading.value = false
  }
}

const handleTypeChange = () => {
  // Clear conditional fields when type changes
  form.companyName = ''
  form.position = ''
  form.salary = undefined
  form.location = ''
  form.universityName = ''
  form.program = ''
  form.country = ''
  form.projectName = ''
  form.industry = ''
  formRef.value?.clearValidate()
}

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    const payload: Record<string, any> = {
      destinationType: form.destinationType
    }

    switch (form.destinationType) {
      case 'employment':
        payload.companyName = form.companyName
        payload.position = form.position
        payload.salary = form.salary
        payload.location = form.location
        break
      case 'graduate_study':
        payload.universityName = form.universityName
        payload.program = form.program
        break
      case 'study_abroad':
        payload.country = form.country
        payload.universityName = form.universityName
        break
      case 'entrepreneurship':
        payload.projectName = form.projectName
        payload.industry = form.industry
        break
    }

    await submitEmploymentDestination(payload)
    ElMessage.success('Employment destination submitted successfully!')
    await fetchStatus()
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to submit employment destination')
  } finally {
    submitting.value = false
  }
}

const resetForm = () => {
  if (existingData.value) {
    Object.assign(form, {
      destinationType: existingData.value.destinationType || '',
      companyName: existingData.value.companyName || '',
      position: existingData.value.position || '',
      salary: existingData.value.salary ?? undefined,
      location: existingData.value.location || '',
      universityName: existingData.value.universityName || '',
      program: existingData.value.program || '',
      country: existingData.value.country || '',
      projectName: existingData.value.projectName || '',
      industry: existingData.value.industry || ''
    })
  } else {
    form.destinationType = ''
    form.companyName = ''
    form.position = ''
    form.salary = undefined
    form.location = ''
    form.universityName = ''
    form.program = ''
    form.country = ''
    form.projectName = ''
    form.industry = ''
  }
  formRef.value?.clearValidate()
}

/* ------------------------------------------------------------------ */
/*  Lifecycle                                                          */
/* ------------------------------------------------------------------ */
onMounted(() => {
  fetchStatus()
})
</script>

<style scoped>
.employment-destination-view {
  max-width: 1100px;
  margin: 0 auto;
  padding: 24px;
}

.page-header {
  margin-bottom: 24px;
}

.page-title {
  font-size: 22px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

/* Cards */
.status-card,
.form-card {
  border-radius: 12px;
  margin-bottom: 24px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  font-size: 15px;
}

/* Status Card */
.loading-container {
  padding: 20px 0;
}

.error-container {
  padding: 12px 0;
}

.status-content {
  padding: 8px 0;
}

.status-badge {
  margin-bottom: 20px;
}

.status-hint {
  font-size: 14px;
  color: #909399;
  line-height: 1.6;
  margin: 12px 0 0 0;
}

.info-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.info-label {
  font-size: 12px;
  color: #909399;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.info-value {
  font-size: 15px;
  color: #303133;
  font-weight: 500;
}

.submitted-at {
  margin-top: 20px;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
  font-size: 13px;
  color: #909399;
}

/* Form */
.dest-form {
  padding: 8px 0;
}
</style>
