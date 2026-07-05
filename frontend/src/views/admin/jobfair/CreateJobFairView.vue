<template>
  <div class="create-jobfair">
    <!-- Header -->
    <div class="page-header">
      <div class="header-left">
        <el-button text @click="goBack">
          <el-icon><ArrowLeft /></el-icon>
          Back
        </el-button>
        <h2 class="page-title">{{ isEditMode ? 'Edit Job Fair' : 'Create Job Fair' }}</h2>
      </div>
    </div>

    <!-- Form -->
    <el-card class="form-card" shadow="never" v-loading="pageLoading">
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="140px"
        label-position="top"
        size="large"
      >
        <!-- Title -->
        <el-form-item label="Title" prop="title">
          <el-input
            v-model="form.title"
            placeholder="Enter job fair title"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>

        <!-- Type -->
        <el-form-item label="Type" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio-button value="online">Online</el-radio-button>
            <el-radio-button value="offline">Offline</el-radio-button>
          </el-radio-group>
        </el-form-item>

        <!-- Description -->
        <el-form-item label="Description" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="6"
            placeholder="Enter job fair description"
            maxlength="2000"
            show-word-limit
          />
        </el-form-item>

        <!-- Date Range -->
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="Start Date" prop="startDate">
              <el-date-picker
                v-model="form.startDate"
                type="datetime"
                placeholder="Select start date"
                style="width: 100%"
                value-format="YYYY-MM-DD HH:mm:ss"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="End Date" prop="endDate">
              <el-date-picker
                v-model="form.endDate"
                type="datetime"
                placeholder="Select end date"
                style="width: 100%"
                value-format="YYYY-MM-DD HH:mm:ss"
                :disabled-date="disableEndDate"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- Location (offline) or URL (online) - conditional -->
        <el-form-item
          v-if="form.type === 'offline'"
          label="Location"
          prop="location"
        >
          <el-input
            v-model="form.location"
            placeholder="Enter venue/location"
            maxlength="300"
          />
        </el-form-item>

        <el-form-item
          v-if="form.type === 'online'"
          label="Online URL"
          prop="onlineUrl"
        >
          <el-input
            v-model="form.onlineUrl"
            placeholder="https://..."
            maxlength="500"
          />
        </el-form-item>

        <!-- Max Participants -->
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="Max Enterprises" prop="maxEnterprises">
              <el-input-number
                v-model="form.maxEnterprises"
                :min="1"
                :max="10000"
                style="width: 100%"
                placeholder="Max enterprises"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Max Students" prop="maxStudents">
              <el-input-number
                v-model="form.maxStudents"
                :min="1"
                :max="100000"
                style="width: 100%"
                placeholder="Max students"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- Cover Image -->
        <el-form-item label="Cover Image" prop="coverImage">
          <el-upload
            v-if="!form.coverImage"
            :auto-upload="false"
            :show-file-list="false"
            :on-change="handleImageChange"
            accept="image/png,image/jpeg,image/jpg,image/webp"
          >
            <template #trigger>
              <div class="upload-trigger">
                <el-icon :size="32"><Plus /></el-icon>
                <span>Upload Cover</span>
              </div>
            </template>
          </el-upload>
          <div v-else class="image-preview" @click="removeImage">
            <img :src="form.coverImage" alt="Cover" />
            <div class="image-overlay">
              <el-icon :size="24"><Delete /></el-icon>
              <span>Remove</span>
            </div>
          </div>
        </el-form-item>

        <!-- Submit -->
        <el-form-item>
          <div class="form-actions">
            <el-button type="primary" :loading="submitting" @click="handleSubmit">
              {{ submitting ? 'Saving...' : isEditMode ? 'Update Job Fair' : 'Create Job Fair' }}
            </el-button>
            <el-button @click="goBack">Cancel</el-button>
          </div>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Plus, Delete } from '@element-plus/icons-vue'
import type { FormInstance, FormRules, UploadFile, UploadRawFile } from 'element-plus'
import dayjs from 'dayjs'

import { createJobFair } from '@/api/admin'
import { getJobFairDetail } from '@/api/jobfair'
import { uploadFile } from '@/api/common'

// Types
interface JobFairForm {
  title: string
  type: 'online' | 'offline'
  description: string
  startDate: string
  endDate: string
  location: string
  onlineUrl: string
  maxEnterprises: number
  maxStudents: number
  coverImage: string
}

// Route & Router
const router = useRouter()
const route = useRoute()

// Edit mode detection
const fairId = computed<number | null>(() => {
  const id = route.params.id
  return id ? Number(id) : null
})
const isEditMode = computed(() => fairId.value !== null)

// Form ref
const formRef = ref<FormInstance>()
const pageLoading = ref(false)
const submitting = ref(false)

// Form data
const form = reactive<JobFairForm>({
  title: '',
  type: 'online',
  description: '',
  startDate: '',
  endDate: '',
  location: '',
  onlineUrl: '',
  maxEnterprises: 100,
  maxStudents: 500,
  coverImage: ''
})

// Validation rules
const validateEndDate = (_rule: any, value: string, callback: any) => {
  if (!value) {
    callback(new Error('Please select end date'))
  } else if (form.startDate && dayjs(value).isBefore(dayjs(form.startDate))) {
    callback(new Error('End date must be after start date'))
  } else {
    callback()
  }
}

const rules: FormRules<JobFairForm> = {
  title: [
    { required: true, message: 'Please enter the job fair title', trigger: 'blur' },
    { min: 2, max: 200, message: 'Title must be 2-200 characters', trigger: 'blur' }
  ],
  type: [
    { required: true, message: 'Please select type', trigger: 'change' }
  ],
  description: [
    { required: true, message: 'Please enter a description', trigger: 'blur' },
    { min: 10, max: 2000, message: 'Description must be 10-2000 characters', trigger: 'blur' }
  ],
  startDate: [
    { required: true, message: 'Please select start date', trigger: 'change' }
  ],
  endDate: [
    { required: true, message: 'Please select end date', trigger: 'change' },
    { validator: validateEndDate, trigger: 'change' }
  ],
  location: [
    { required: true, message: 'Please enter location', trigger: 'blur' }
  ],
  onlineUrl: [
    { required: true, message: 'Please enter online URL', trigger: 'blur' },
    {
      pattern: /^https?:\/\/.+/,
      message: 'Please enter a valid URL (starting with http:// or https://)',
      trigger: 'blur'
    }
  ]
}

// Methods
const goBack = () => {
  router.push('/admin/jobfairs')
}

const disableEndDate = (date: Date) => {
  if (!form.startDate) return false
  return dayjs(date).isBefore(dayjs(form.startDate), 'day')
}

const handleImageChange = (uploadFile: UploadFile) => {
  const rawFile = uploadFile.raw
  if (!rawFile) return

  // Validate file type
  const validTypes = ['image/jpeg', 'image/png', 'image/jpg', 'image/webp']
  if (!validTypes.includes(rawFile.type)) {
    ElMessage.error('Only JPG, PNG, and WebP images are allowed')
    return
  }

  // Validate file size (max 5MB)
  if (rawFile.size > 5 * 1024 * 1024) {
    ElMessage.error('Image size must be less than 5MB')
    return
  }

  // Create preview URL
  const reader = new FileReader()
  reader.onload = (e) => {
    form.coverImage = e.target?.result as string
  }
  reader.readAsDataURL(rawFile)
  form.coverImage = URL.createObjectURL(rawFile)
}

const removeImage = () => {
  form.coverImage = ''
}

const uploadCoverImage = async (): Promise<string> => {
  // Find the file from the upload component
  // Since we use auto-upload false, we need to convert the base64/data-url to a file
  // We'll check if coverImage is a data URL or blob URL and upload it
  if (!form.coverImage || form.coverImage.startsWith('http')) {
    return form.coverImage // Already a URL from server
  }

  try {
    // Convert data URL or blob URL to a File object
    const response = await fetch(form.coverImage)
    const blob = await response.blob()
    const file = new File([blob], 'cover.jpg', { type: blob.type || 'image/jpeg' })
    const uploadRes = await uploadFile(file)
    const result = uploadRes.data || uploadRes
    return result.url || result.data?.url || ''
  } catch (err: any) {
    ElMessage.error('Failed to upload cover image')
    return ''
  }
}

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    // Upload cover image first if it's local
    let coverUrl = form.coverImage
    if (form.coverImage && !form.coverImage.startsWith('http')) {
      coverUrl = await uploadCoverImage()
    }

    const payload = {
      title: form.title,
      type: form.type,
      description: form.description,
      startDate: form.startDate,
      endDate: form.endDate,
      location: form.type === 'offline' ? form.location : undefined,
      onlineUrl: form.type === 'online' ? form.onlineUrl : undefined,
      maxEnterprises: form.maxEnterprises,
      maxStudents: form.maxStudents,
      coverImage: coverUrl || undefined
    }

    if (isEditMode.value && fairId.value) {
      await createJobFair(payload)
      ElMessage.success('Job fair saved successfully')
    } else {
      await createJobFair(payload)
      ElMessage.success('Job fair created successfully')
    }
    router.push('/admin/jobfairs')
  } catch (err: any) {
    ElMessage.error(err?.message || `Failed to ${isEditMode.value ? 'update' : 'create'} job fair`)
  } finally {
    submitting.value = false
  }
}

// Load existing data for edit mode
onMounted(async () => {
  if (!isEditMode.value || !fairId.value) return

  pageLoading.value = true
  try {
    const res = await getJobFairDetail(fairId.value)
    const data = res.data || res
    form.title = data.title || ''
    form.type = data.type || 'online'
    form.description = data.description || ''
    form.startDate = data.startDate || ''
    form.endDate = data.endDate || ''
    form.location = data.location || ''
    form.onlineUrl = data.onlineUrl || ''
    form.maxEnterprises = data.maxEnterprises || 100
    form.maxStudents = data.maxStudents || 500
    form.coverImage = data.coverImage || ''
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to load job fair details')
    router.push('/admin/jobfairs')
  } finally {
    pageLoading.value = false
  }
})
</script>

<style scoped>
.create-jobfair {
  padding: 24px;
}

.page-header {
  margin-bottom: 24px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.page-title {
  font-size: 22px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.form-card {
  border-radius: 8px;
  max-width: 900px;
}

.form-actions {
  display: flex;
  gap: 12px;
  padding-top: 8px;
}

/* Upload */
.upload-trigger {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 240px;
  height: 160px;
  border: 2px dashed #dcdfe6;
  border-radius: 8px;
  cursor: pointer;
  color: #909399;
  transition: border-color 0.2s, color 0.2s;
  background: #fafafa;
}

.upload-trigger:hover {
  border-color: #409eff;
  color: #409eff;
}

.upload-trigger span {
  margin-top: 8px;
  font-size: 14px;
}

.image-preview {
  position: relative;
  width: 240px;
  height: 160px;
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid #dcdfe6;
  cursor: pointer;
}

.image-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #fff;
  opacity: 0;
  transition: opacity 0.2s;
  font-size: 13px;
}

.image-overlay span {
  margin-top: 4px;
}

.image-preview:hover .image-overlay {
  opacity: 1;
}
</style>
