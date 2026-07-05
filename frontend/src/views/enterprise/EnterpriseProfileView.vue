<template>
  <div class="profile-view" v-loading="pageLoading">
    <el-row :gutter="24">
      <!-- Main Form -->
      <el-col :xs="24" :lg="16">
        <el-card shadow="never" class="form-card">
          <template #header>
            <span class="card-title">Company Profile</span>
          </template>

          <el-form
            ref="formRef"
            :model="form"
            :rules="rules"
            label-position="top"
            size="large"
          >
            <el-tabs v-model="activeTab" class="profile-tabs">
              <!-- Basic Info Tab -->
              <el-tab-pane label="Basic Info" name="basic">
                <el-row :gutter="16">
                  <el-col :span="24">
                    <el-form-item label="Company Name" prop="companyName">
                      <el-input v-model="form.companyName" placeholder="Enter company name" maxlength="100" show-word-limit />
                    </el-form-item>
                  </el-col>
                  <el-col :xs="24" :sm="8">
                    <el-form-item label="Company Type" prop="companyType">
                      <el-select v-model="form.companyType" placeholder="Select type" class="w-full">
                        <el-option label="State-owned Enterprise" value="soe" />
                        <el-option label="Private Enterprise" value="private" />
                        <el-option label="Foreign-invested Enterprise" value="foreign" />
                        <el-option label="Joint Venture" value="joint_venture" />
                        <el-option label="Government/Institution" value="government" />
                        <el-option label="Non-profit Organization" value="nonprofit" />
                        <el-option label="Others" value="others" />
                      </el-select>
                    </el-form-item>
                  </el-col>
                  <el-col :xs="24" :sm="8">
                    <el-form-item label="Industry" prop="industry">
                      <el-select v-model="form.industry" placeholder="Select industry" class="w-full">
                        <el-option label="Internet / Technology" value="technology" />
                        <el-option label="Finance / Banking" value="finance" />
                        <el-option label="Education / Training" value="education" />
                        <el-option label="Healthcare / Pharma" value="healthcare" />
                        <el-option label="Manufacturing" value="manufacturing" />
                        <el-option label="Real Estate" value="real_estate" />
                        <el-option label="Retail / E-commerce" value="retail" />
                        <el-option label="Media / Entertainment" value="media" />
                        <el-option label="Consulting" value="consulting" />
                        <el-option label="Energy / Environment" value="energy" />
                        <el-option label="Logistics / Transportation" value="logistics" />
                        <el-option label="Others" value="others" />
                      </el-select>
                    </el-form-item>
                  </el-col>
                  <el-col :xs="24" :sm="8">
                    <el-form-item label="Company Size" prop="companySize">
                      <el-select v-model="form.companySize" placeholder="Select size" class="w-full">
                        <el-option label="1-50 employees" value="1-50" />
                        <el-option label="51-200 employees" value="51-200" />
                        <el-option label="201-500 employees" value="201-500" />
                        <el-option label="501-1000 employees" value="501-1000" />
                        <el-option label="1001-5000 employees" value="1001-5000" />
                        <el-option label="5000+ employees" value="5000+" />
                      </el-select>
                    </el-form-item>
                  </el-col>
                </el-row>
              </el-tab-pane>

              <!-- Location Tab -->
              <el-tab-pane label="Location" name="location">
                <el-row :gutter="16">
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
                    <el-form-item label="Detailed Address" prop="address">
                      <el-input v-model="form.address" placeholder="Street, building, floor, room" type="textarea" :rows="3" />
                    </el-form-item>
                  </el-col>
                </el-row>
              </el-tab-pane>

              <!-- Contact Tab -->
              <el-tab-pane label="Contact" name="contact">
                <el-row :gutter="16">
                  <el-col :xs="24" :sm="12">
                    <el-form-item label="Contact Name" prop="contactName">
                      <el-input v-model="form.contactName" placeholder="Contact person name" />
                    </el-form-item>
                  </el-col>
                  <el-col :xs="24" :sm="12">
                    <el-form-item label="Contact Phone" prop="contactPhone">
                      <el-input v-model="form.contactPhone" placeholder="Contact phone number" maxlength="20" />
                    </el-form-item>
                  </el-col>
                  <el-col :xs="24" :sm="12">
                    <el-form-item label="Contact Email" prop="contactEmail">
                      <el-input v-model="form.contactEmail" placeholder="Contact email address" />
                    </el-form-item>
                  </el-col>
                  <el-col :xs="24" :sm="12">
                    <el-form-item label="Website" prop="website">
                      <el-input v-model="form.website" placeholder="https://www.example.com" />
                    </el-form-item>
                  </el-col>
                </el-row>
              </el-tab-pane>

              <!-- Description Tab -->
              <el-tab-pane label="Description" name="description">
                <el-form-item label="Company Description" prop="description">
                  <el-input
                    v-model="form.description"
                    type="textarea"
                    :rows="10"
                    placeholder="Describe your company, culture, mission, and what makes you unique as an employer..."
                    maxlength="2000"
                    show-word-limit
                  />
                </el-form-item>
              </el-tab-pane>
            </el-tabs>

            <!-- Submit -->
            <div class="form-actions">
              <el-button size="large" @click="handleReset">Reset</el-button>
              <el-button type="primary" size="large" :loading="submitting" @click="handleSubmit">
                {{ submitting ? 'Saving...' : 'Save Profile' }}
              </el-button>
            </div>
          </el-form>
        </el-card>
      </el-col>

      <!-- Sidebar -->
      <el-col :xs="24" :lg="8" class="sidebar-col">
        <!-- Logo Upload -->
        <el-card shadow="never" class="section-card mb-16">
          <template #header>
            <span class="card-title">Company Logo</span>
          </template>
          <div class="logo-upload-wrapper">
            <el-upload
              ref="uploadRef"
              action="#"
              :show-file-list="false"
              :before-upload="beforeLogoUpload"
              :http-request="handleUpload"
              accept="image/png,image/jpeg,image/jpg,image/gif"
            >
              <div class="logo-preview" :class="{ 'has-logo': !!form.logo }">
                <img v-if="form.logo" :src="form.logo" alt="Company Logo" />
                <div v-else class="upload-placeholder">
                  <el-icon :size="36"><Plus /></el-icon>
                  <span>Upload Logo</span>
                  <span class="hint">200x200 recommended</span>
                </div>
              </div>
            </el-upload>
          </div>
        </el-card>

        <!-- Preview Card -->
        <el-card shadow="never" class="section-card preview-card">
          <template #header>
            <span class="card-title">Student Preview</span>
          </template>
          <div class="preview-content">
            <div class="preview-logo">
              <img
                v-if="form.logo"
                :src="form.logo"
                alt="Logo"
                class="preview-logo-img"
              />
              <div v-else class="preview-logo-placeholder">
                <el-icon :size="32"><OfficeBuilding /></el-icon>
              </div>
            </div>
            <div class="preview-info">
              <h4 class="preview-name">{{ form.companyName || 'Company Name' }}</h4>
              <p class="preview-type">
                <el-tag v-if="form.companyType" size="small" type="info">
                  {{ companyTypeLabel(form.companyType) }}
                </el-tag>
              </p>
              <p class="preview-detail text-secondary">
                <span v-if="form.industry">{{ industryLabel(form.industry) }}</span>
                <span v-if="form.companySize"> | {{ companySizeLabel(form.companySize) }}</span>
              </p>
              <p v-if="form.city" class="preview-location text-secondary">
                <el-icon><Location /></el-icon>
                {{ form.city }}{{ form.district ? ` - ${form.district}` : '' }}
              </p>
            </div>
          </div>
          <el-divider />
          <p class="preview-desc">
            {{ form.description ? (form.description.length > 120 ? form.description.slice(0, 120) + '...' : form.description) : 'No description yet.' }}
          </p>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, OfficeBuilding, Location } from '@element-plus/icons-vue'
import type { FormInstance, FormRules, UploadInstance, UploadProps } from 'element-plus'

import { getProfile as getEnterpriseProfile, updateProfile as updateEnterpriseProfile } from '@/api/enterprise'
import { uploadFile as uploadLogo } from '@/api/file'

/* ─── Types ────────────────────────────────────────── */
interface ProfileForm {
  companyName: string
  companyType: string
  industry: string
  companySize: string
  province: string
  city: string
  district: string
  address: string
  contactName: string
  contactPhone: string
  contactEmail: string
  website: string
  description: string
  logo: string
}

/* ─── State ────────────────────────────────────────── */
const pageLoading = ref(true)
const submitting = ref(false)
const activeTab = ref('basic')
const formRef = ref<FormInstance>()
const uploadRef = ref<UploadInstance>()

const form = reactive<ProfileForm>({
  companyName: '',
  companyType: '',
  industry: '',
  companySize: '',
  province: '',
  city: '',
  district: '',
  address: '',
  contactName: '',
  contactPhone: '',
  contactEmail: '',
  website: '',
  description: '',
  logo: ''
})

/* ─── Validation Rules ─────────────────────────────── */
const validateWebsite = (_rule: any, value: string, callback: any) => {
  if (!value) {
    callback()
    return
  }
  const pattern = /^https?:\/\/.+/i
  if (!pattern.test(value)) {
    callback(new Error('Website must start with http:// or https://'))
  } else {
    callback()
  }
}

const rules: FormRules = {
  companyName: [
    { required: true, message: 'Please enter company name', trigger: 'blur' },
    { min: 2, max: 100, message: 'Company name must be 2-100 characters', trigger: 'blur' }
  ],
  companyType: [
    { required: true, message: 'Please select company type', trigger: 'change' }
  ],
  industry: [
    { required: true, message: 'Please select industry', trigger: 'change' }
  ],
  companySize: [
    { required: true, message: 'Please select company size', trigger: 'change' }
  ],
  city: [
    { required: true, message: 'Please enter city', trigger: 'blur' }
  ],
  contactName: [
    { required: true, message: 'Please enter contact name', trigger: 'blur' }
  ],
  contactPhone: [
    { required: true, message: 'Please enter contact phone', trigger: 'blur' }
  ],
  contactEmail: [
    { required: true, message: 'Please enter contact email', trigger: 'blur' },
    { type: 'email', message: 'Invalid email format', trigger: 'blur' }
  ],
  website: [
    { validator: validateWebsite, trigger: 'blur' }
  ],
  description: [
    { required: true, message: 'Please enter company description', trigger: 'blur' },
    { min: 20, message: 'Description must be at least 20 characters', trigger: 'blur' }
  ]
}

/* ─── Label Helpers ────────────────────────────────── */
function companyTypeLabel(val: string): string {
  const map: Record<string, string> = {
    soe: 'State-owned Enterprise',
    private: 'Private Enterprise',
    foreign: 'Foreign-invested',
    joint_venture: 'Joint Venture',
    government: 'Government/Institution',
    nonprofit: 'Non-profit Organization',
    others: 'Others'
  }
  return map[val] || val
}

function industryLabel(val: string): string {
  const map: Record<string, string> = {
    technology: 'Internet / Technology',
    finance: 'Finance / Banking',
    education: 'Education / Training',
    healthcare: 'Healthcare / Pharma',
    manufacturing: 'Manufacturing',
    real_estate: 'Real Estate',
    retail: 'Retail / E-commerce',
    media: 'Media / Entertainment',
    consulting: 'Consulting',
    energy: 'Energy / Environment',
    logistics: 'Logistics / Transportation',
    others: 'Others'
  }
  return map[val] || val
}

function companySizeLabel(val: string): string {
  const map: Record<string, string> = {
    '1-50': '1-50 employees',
    '51-200': '51-200 employees',
    '201-500': '201-500 employees',
    '501-1000': '501-1000 employees',
    '1001-5000': '1001-5000 employees',
    '5000+': '5000+ employees'
  }
  return map[val] || val
}

/* ─── Logo Upload ──────────────────────────────────── */
const beforeLogoUpload: UploadProps['beforeUpload'] = (file) => {
  const isImage = ['image/jpeg', 'image/png', 'image/gif', 'image/jpg'].includes(file.type)
  if (!isImage) {
    ElMessage.error('Logo must be an image file (JPG, PNG, GIF)')
    return false
  }
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isLt2M) {
    ElMessage.error('Logo must be less than 2MB')
    return false
  }
  return true
}

const handleUpload = async (options: any) => {
  const file = options.file
  try {
    const res = await uploadLogo(file)
    const data = res.data || res
    form.logo = data.url || data.logo || data
    ElMessage.success('Logo uploaded successfully')
  } catch (err: any) {
    ElMessage.error(err?.message || 'Logo upload failed')
  }
}

/* ─── Load Profile ─────────────────────────────────── */
async function loadProfile() {
  pageLoading.value = true
  try {
    const res = await getEnterpriseProfile()
    const data = res.data || res
    if (data) {
      Object.assign(form, {
        companyName: data.companyName || '',
        companyType: data.companyType || '',
        industry: data.industry || '',
        companySize: data.companySize || '',
        province: data.province || '',
        city: data.city || '',
        district: data.district || '',
        address: data.address || '',
        contactName: data.contactName || '',
        contactPhone: data.contactPhone || '',
        contactEmail: data.contactEmail || '',
        website: data.website || '',
        description: data.description || '',
        logo: data.logo || ''
      })
    }
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to load profile')
  } finally {
    pageLoading.value = false
  }
}

/* ─── Handle Submit ────────────────────────────────── */
function handleReset() {
  loadProfile()
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    await updateEnterpriseProfile({ ...form })
    ElMessage.success('Profile saved successfully')
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to save profile')
  } finally {
    submitting.value = false
  }
}

/* ─── Lifecycle ────────────────────────────────────── */
onMounted(() => {
  loadProfile()
})
</script>

<style scoped lang="scss">
.profile-view {
  min-height: 60vh;

  .form-card {
    border-radius: 8px;

    .card-title {
      font-size: 16px;
      font-weight: 600;
      color: #303133;
    }

    .profile-tabs {
      margin-bottom: 8px;
    }

    .form-actions {
      display: flex;
      justify-content: flex-end;
      gap: 12px;
      padding-top: 16px;
      border-top: 1px solid #f0f0f0;
      margin-top: 8px;
    }
  }

  .sidebar-col {
    .mb-16 {
      margin-bottom: 16px;
    }
  }

  .section-card {
    border-radius: 8px;

    .card-title {
      font-size: 14px;
      font-weight: 600;
      color: #303133;
    }
  }

  .logo-upload-wrapper {
    display: flex;
    justify-content: center;

    .logo-preview {
      width: 160px;
      height: 160px;
      border: 2px dashed #dcdfe6;
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      cursor: pointer;
      transition: all 0.25s ease;
      overflow: hidden;
      background: #fafafa;

      &:hover {
        border-color: #409eff;
        background: #f0f7ff;
      }

      &.has-logo {
        border-style: solid;
        border-color: #e0e0e0;

        &:hover {
          border-color: #409eff;
        }

        img {
          width: 100%;
          height: 100%;
          object-fit: contain;
        }
      }

      .upload-placeholder {
        display: flex;
        flex-direction: column;
        align-items: center;
        gap: 8px;
        color: #909399;

        .hint {
          font-size: 11px;
          color: #c0c4cc;
        }
      }
    }
  }

  .preview-card {
    .preview-content {
      display: flex;
      gap: 16px;

      .preview-logo {
        flex-shrink: 0;

        .preview-logo-img {
          width: 72px;
          height: 72px;
          border-radius: 12px;
          object-fit: contain;
          border: 1px solid #f0f0f0;
          background: #fafafa;
        }

        .preview-logo-placeholder {
          width: 72px;
          height: 72px;
          border-radius: 12px;
          background: #f5f7fa;
          display: flex;
          align-items: center;
          justify-content: center;
          color: #c0c4cc;
        }
      }

      .preview-info {
        flex: 1;
        min-width: 0;

        .preview-name {
          font-size: 16px;
          font-weight: 600;
          color: #303133;
          margin: 0 0 6px 0;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }

        .preview-type {
          margin: 0 0 6px 0;
        }

        .preview-detail {
          font-size: 13px;
          margin: 0 0 4px 0;
        }

        .preview-location {
          font-size: 13px;
          margin: 0;
          display: flex;
          align-items: center;
          gap: 4px;
        }
      }
    }

    .preview-desc {
      font-size: 13px;
      color: #606266;
      line-height: 1.6;
      margin: 0;
    }
  }
}

.text-secondary {
  color: #909399;
}

:deep(.w-full) {
  width: 100%;
}
</style>
