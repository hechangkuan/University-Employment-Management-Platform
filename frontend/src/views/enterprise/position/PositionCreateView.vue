<template>
  <div class="position-create" v-loading="pageLoading">
    <!-- Header -->
    <div class="page-header">
      <div class="header-left">
        <h2 class="page-title">{{ isEdit ? 'Edit Position' : 'Create Position' }}</h2>
        <span class="page-desc text-secondary">
          {{ isEdit ? 'Update the details of your job posting' : 'Post a new job opening for students' }}
        </span>
      </div>
      <el-button size="large" @click="$router.back()">Cancel</el-button>
    </div>

    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-position="top"
      size="large"
      class="position-form"
    >
      <el-row :gutter="24">
        <!-- Left Column -->
        <el-col :xs="24" :lg="16">
          <!-- Basic Info -->
          <el-card shadow="never" class="form-section">
            <template #header>
              <span class="section-title">Basic Information</span>
            </template>
            <el-row :gutter="16">
              <el-col :span="24">
                <el-form-item label="Position Title" prop="title">
                  <el-input
                    v-model="form.title"
                    placeholder="e.g. Frontend Development Intern"
                    maxlength="100"
                    show-word-limit
                  />
                </el-form-item>
              </el-col>
              <el-col :xs="24" :sm="12">
                <el-form-item label="Category" prop="category">
                  <el-select v-model="form.category" placeholder="Select category" class="w-full">
                    <el-option label="Technology" value="technology" />
                    <el-option label="Design" value="design" />
                    <el-option label="Marketing" value="marketing" />
                    <el-option label="Finance" value="finance" />
                    <el-option label="HR" value="hr" />
                    <el-option label="Operations" value="operations" />
                    <el-option label="Sales" value="sales" />
                    <el-option label="Others" value="others" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :xs="24" :sm="12">
                <el-form-item label="Type" prop="type">
                  <el-select v-model="form.type" placeholder="Select type" class="w-full">
                    <el-option label="Full-time" value="full_time" />
                    <el-option label="Internship" value="intern" />
                    <el-option label="Part-time" value="part_time" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :xs="24" :sm="12">
                <el-form-item label="Headcount" prop="headcount">
                  <el-input-number
                    v-model="form.headcount"
                    :min="1"
                    :max="999"
                    :step="1"
                    class="w-full"
                  />
                </el-form-item>
              </el-col>
              <el-col :xs="24" :sm="12">
                <el-form-item label="Degree Required" prop="degreeRequired">
                  <el-select v-model="form.degreeRequired" placeholder="Select degree" class="w-full">
                    <el-option label="Any" value="any" />
                    <el-option label="Associate" value="associate" />
                    <el-option label="Bachelor" value="bachelor" />
                    <el-option label="Master" value="master" />
                    <el-option label="PhD" value="phd" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="24">
                <el-form-item label="Major Requirements" prop="majorRequirements">
                  <el-select
                    v-model="form.majorRequirements"
                    multiple
                    placeholder="Select majors (leave empty for all majors)"
                    class="w-full"
                  >
                    <el-option label="Computer Science" value="computer_science" />
                    <el-option label="Software Engineering" value="software_engineering" />
                    <el-option label="Information Systems" value="information_systems" />
                    <el-option label="Data Science" value="data_science" />
                    <el-option label="Artificial Intelligence" value="artificial_intelligence" />
                    <el-option label="Finance" value="finance" />
                    <el-option label="Accounting" value="accounting" />
                    <el-option label="Marketing" value="marketing" />
                    <el-option label="Business Administration" value="business_admin" />
                    <el-option label="Human Resources" value="human_resources" />
                    <el-option label="Mechanical Engineering" value="mechanical_engineering" />
                    <el-option label="Electrical Engineering" value="electrical_engineering" />
                    <el-option label="Civil Engineering" value="civil_engineering" />
                    <el-option label="Biology" value="biology" />
                    <el-option label="Chemistry" value="chemistry" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
          </el-card>

          <!-- Salary & Location -->
          <el-card shadow="never" class="form-section">
            <template #header>
              <span class="section-title">Salary & Location</span>
            </template>
            <el-row :gutter="16">
              <el-col :xs="24" :sm="6">
                <el-form-item label="Salary Min (k)" prop="salaryMin">
                  <el-input-number
                    v-model="form.salaryMin"
                    :min="0"
                    :max="999"
                    :step="1"
                    class="w-full"
                    placeholder="Min"
                  />
                </el-form-item>
              </el-col>
              <el-col :xs="24" :sm="6">
                <el-form-item label="Salary Max (k)" prop="salaryMax">
                  <el-input-number
                    v-model="form.salaryMax"
                    :min="0"
                    :max="999"
                    :step="1"
                    class="w-full"
                    placeholder="Max"
                  />
                </el-form-item>
              </el-col>
              <el-col :xs="24" :sm="12">
                <el-form-item label="Salary Detail" prop="salaryDetail">
                  <el-input
                    v-model="form.salaryDetail"
                    placeholder="e.g. 13-month salary, stock options, etc."
                    maxlength="200"
                    show-word-limit
                  />
                </el-form-item>
              </el-col>
              <el-col :xs="24" :sm="8">
                <el-form-item label="Province" prop="province">
                  <el-input v-model="form.province" placeholder="Province" />
                </el-form-item>
              </el-col>
              <el-col :xs="24" :sm="8">
                <el-form-item label="City" prop="city">
                  <el-input v-model="form.city" placeholder="City" />
                </el-form-item>
              </el-col>
              <el-col :xs="24" :sm="8">
                <el-form-item label="District" prop="district">
                  <el-input v-model="form.district" placeholder="District" />
                </el-form-item>
              </el-col>
              <el-col :span="24">
                <el-form-item label="Address" prop="address">
                  <el-input
                    v-model="form.address"
                    type="textarea"
                    :rows="2"
                    placeholder="Detailed address (street, building, floor)"
                  />
                </el-form-item>
              </el-col>
            </el-row>
          </el-card>

          <!-- Rich Content -->
          <el-card shadow="never" class="form-section">
            <template #header>
              <span class="section-title">Job Details</span>
            </template>
            <el-form-item label="Description" prop="description">
              <el-input
                v-model="form.description"
                type="textarea"
                :rows="6"
                placeholder="Describe the role, team, and day-to-day responsibilities..."
                maxlength="3000"
                show-word-limit
              />
            </el-form-item>
            <el-form-item label="Requirements" prop="requirements">
              <el-input
                v-model="form.requirements"
                type="textarea"
                :rows="6"
                placeholder="List qualifications, skills, experience needed..."
                maxlength="3000"
                show-word-limit
              />
            </el-form-item>
            <el-form-item label="Benefits" prop="benefits">
              <el-input
                v-model="form.benefits"
                type="textarea"
                :rows="6"
                placeholder="Describe benefits, perks, and growth opportunities..."
                maxlength="3000"
                show-word-limit
              />
            </el-form-item>
          </el-card>
        </el-col>

        <!-- Right Column -->
        <el-col :xs="24" :lg="8">
          <!-- Skills -->
          <el-card shadow="never" class="form-section">
            <template #header>
              <span class="section-title">Skills</span>
            </template>
            <el-form-item label="Required Skills" prop="skills">
              <el-select
                v-model="form.skills"
                multiple
                filterable
                allow-create
                default-first-option
                placeholder="Type and press enter to add"
                class="w-full"
              >
                <el-option
                  v-for="skill in commonSkills"
                  :key="skill"
                  :label="skill"
                  :value="skill"
                />
              </el-select>
              <div class="form-help">
                Type skill names and press Enter to add custom skills
              </div>
            </el-form-item>
          </el-card>

          <!-- Deadline -->
          <el-card shadow="never" class="form-section">
            <template #header>
              <span class="section-title">Application Deadline</span>
            </template>
            <el-form-item label="Deadline" prop="deadline" class="deadline-item">
              <el-date-picker
                v-model="form.deadline"
                type="date"
                placeholder="Select deadline date"
                :disabled-date="disabledDate"
                value-format="YYYY-MM-DD"
                class="w-full"
              />
            </el-form-item>
          </el-card>

          <!-- Submit -->
          <el-card shadow="never" class="form-section sticky-submit">
            <div class="submit-actions">
              <el-button size="large" class="w-full" @click="handleDraft" :disabled="submitting">
                Save as Draft
              </el-button>
              <el-button type="primary" size="large" class="w-full" :loading="submitting" @click="handleSubmit">
                {{ submitting ? 'Submitting...' : isEdit ? 'Update Position' : 'Publish Position' }}
              </el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </el-form>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'

import { listPositions as getEnterprisePositions, createPosition, updatePosition } from '@/api/enterprise'

/* ─── Types ────────────────────────────────────────── */
interface PositionForm {
  title: string
  category: string
  type: string
  headcount: number
  degreeRequired: string
  majorRequirements: string[]
  salaryMin: number
  salaryMax: number
  salaryDetail: string
  province: string
  city: string
  district: string
  address: string
  description: string
  requirements: string
  benefits: string
  skills: string[]
  deadline: string
}

/* ─── State ────────────────────────────────────────── */
const router = useRouter()
const route = useRoute()
const formRef = ref<FormInstance>()
const pageLoading = ref(true)
const submitting = ref(false)
const positionId = computed(() => route.params.id ? Number(route.params.id) : null)
const isEdit = computed(() => !!positionId.value)

const form = reactive<PositionForm>({
  title: '',
  category: '',
  type: '',
  headcount: 1,
  degreeRequired: 'any',
  majorRequirements: [],
  salaryMin: 0,
  salaryMax: 0,
  salaryDetail: '',
  province: '',
  city: '',
  district: '',
  address: '',
  description: '',
  requirements: '',
  benefits: '',
  skills: [],
  deadline: ''
})

/* ─── Common Skills ────────────────────────────────── */
const commonSkills = [
  'JavaScript', 'TypeScript', 'Python', 'Java', 'Go', 'Rust',
  'React', 'Vue', 'Angular', 'Node.js', 'Spring Boot',
  'SQL', 'NoSQL', 'Redis', 'Docker', 'Kubernetes', 'AWS',
  'Git', 'CI/CD', 'Agile', 'Scrum', 'UI/UX', 'Figma',
  'Photoshop', 'Illustrator', 'SEO', 'SEM', 'Content Writing',
  'Data Analysis', 'Machine Learning', 'Deep Learning', 'NLP',
  'Excel', 'PowerPoint', 'Communication', 'Teamwork', 'Leadership'
]

/* ─── Validation Rules ─────────────────────────────── */
const validateSalary = (_rule: any, _value: any, callback: any) => {
  const min = form.salaryMin
  const max = form.salaryMax
  if (min && max && min > max) {
    callback(new Error('Salary min cannot be greater than max'))
  } else {
    callback()
  }
}

const rules: FormRules = {
  title: [
    { required: true, message: 'Please enter position title', trigger: 'blur' },
    { min: 2, max: 100, message: 'Title must be 2-100 characters', trigger: 'blur' }
  ],
  category: [
    { required: true, message: 'Please select a category', trigger: 'change' }
  ],
  type: [
    { required: true, message: 'Please select position type', trigger: 'change' }
  ],
  headcount: [
    { required: true, message: 'Please set headcount', trigger: 'blur' }
  ],
  degreeRequired: [
    { required: true, message: 'Please select degree requirement', trigger: 'change' }
  ],
  salaryMin: [
    { validator: validateSalary, trigger: 'blur' }
  ],
  salaryMax: [
    { validator: validateSalary, trigger: 'blur' }
  ],
  city: [
    { required: true, message: 'Please enter city', trigger: 'blur' }
  ],
  description: [
    { required: true, message: 'Please enter job description', trigger: 'blur' },
    { min: 20, message: 'Description must be at least 20 characters', trigger: 'blur' }
  ],
  requirements: [
    { required: true, message: 'Please enter job requirements', trigger: 'blur' },
    { min: 20, message: 'Requirements must be at least 20 characters', trigger: 'blur' }
  ],
  skills: [
    { required: true, message: 'Please add at least one skill', trigger: 'change' }
  ],
  deadline: [
    { required: true, message: 'Please select application deadline', trigger: 'change' }
  ]
}

/* ─── Helpers ──────────────────────────────────────── */
function disabledDate(time: Date): boolean {
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  return time.getTime() <= today.getTime()
}

/* ─── Load Position (edit mode) ────────────────────── */
async function loadPosition() {
  if (!isEdit.value) {
    pageLoading.value = false
    return
  }

  pageLoading.value = true
  try {
    const res = await getEnterprisePositions({ page: 1, pageSize: 100 })
    const data = res.data || res
    const list: any[] = data.records || data.list || data.items || []
    const pos = list.find((p: any) => p.id === positionId.value)

    if (pos) {
      form.title = pos.title || ''
      form.category = pos.category || ''
      form.type = pos.type || ''
      form.headcount = pos.headcount ?? 1
      form.degreeRequired = pos.degreeRequired || 'any'
      form.majorRequirements = pos.majorRequirements || []
      form.salaryMin = pos.salaryMin ?? 0
      form.salaryMax = pos.salaryMax ?? 0
      form.salaryDetail = pos.salaryDetail || ''
      form.province = pos.province || ''
      form.city = pos.city || ''
      form.district = pos.district || ''
      form.address = pos.address || ''
      form.description = pos.description || ''
      form.requirements = pos.requirements || ''
      form.benefits = pos.benefits || ''
      form.skills = pos.skills || []
      form.deadline = pos.deadline || ''
    } else {
      ElMessage.warning('Position not found')
      router.push('/enterprise/positions')
    }
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to load position data')
  } finally {
    pageLoading.value = false
  }
}

/* ─── Submit ───────────────────────────────────────── */
function buildPayload(status: string): Record<string, any> {
  return {
    ...form,
    status
  }
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    if (isEdit.value) {
      await updatePosition(positionId.value!, buildPayload('published'))
      ElMessage.success('Position updated successfully')
    } else {
      await createPosition(buildPayload('published'))
      ElMessage.success('Position created and published successfully')
    }
    router.push('/enterprise/positions')
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to save position')
  } finally {
    submitting.value = false
  }
}

async function handleDraft() {
  // Only validate title for draft
  if (!form.title || form.title.length < 2) {
    ElMessage.warning('Please enter at least a title before saving as draft')
    return
  }

  submitting.value = true
  try {
    if (isEdit.value) {
      await updatePosition(positionId.value!, buildPayload('draft'))
      ElMessage.success('Draft saved')
    } else {
      await createPosition(buildPayload('draft'))
      ElMessage.success('Draft saved')
    }
    router.push('/enterprise/positions')
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to save draft')
  } finally {
    submitting.value = false
  }
}

/* ─── Lifecycle ────────────────────────────────────── */
onMounted(() => {
  loadPosition()
})
</script>

<style scoped lang="scss">
.position-create {
  min-height: 60vh;

  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 20px;

    .header-left {
      .page-title {
        font-size: 22px;
        font-weight: 700;
        color: #303133;
        margin: 0 0 4px 0;
      }

      .page-desc {
        font-size: 14px;
      }
    }
  }

  .position-form {
    .form-section {
      border-radius: 8px;
      margin-bottom: 16px;

      .section-title {
        font-size: 15px;
        font-weight: 600;
        color: #303133;
      }

      .form-help {
        font-size: 12px;
        color: #c0c4cc;
        margin-top: 6px;
        line-height: 1.4;
      }
    }

    .sticky-submit {
      position: sticky;
      top: 16px;

      .submit-actions {
        display: flex;
        flex-direction: column;
        gap: 12px;

        .w-full {
          width: 100%;
        }
      }
    }
  }
}

.text-secondary {
  color: #909399;
}

:deep(.w-full) {
  width: 100%;
}

:deep(.deadline-item) {
  .el-form-item__content {
    width: 100%;
  }
}
</style>
