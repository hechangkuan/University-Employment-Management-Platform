<template>
  <div class="resume-list-page">
    <!-- Page Header -->
    <div class="page-header">
      <div class="header-left">
        <h2>My Resumes</h2>
        <span class="header-count" v-if="resumes.length">Total {{ resumes.length }} resume(s)</span>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="handleCreate">
          <el-icon><Plus /></el-icon>
          Create Resume
        </el-button>
        <el-button @click="showOcrDialog = true">
          <el-icon><Upload /></el-icon>
          OCR Import
        </el-button>
      </div>
    </div>

    <!-- Loading State -->
    <div v-if="loading" v-loading="loading" class="loading-container" />

    <!-- Empty State -->
    <div v-else-if="resumes.length === 0" class="empty-state">
      <el-icon :size="64" color="#c0c4cc"><Document /></el-icon>
      <h3>No resumes yet</h3>
      <p>Create your first resume to start applying for jobs</p>
      <el-button type="primary" size="large" @click="handleCreate">
        <el-icon><Plus /></el-icon>
        Create Resume
      </el-button>
    </div>

    <!-- Resume Cards -->
    <div v-else class="resume-grid">
      <div
        v-for="resume in resumes"
        :key="resume.id"
        class="resume-card-wrapper"
      >
        <el-card
          shadow="hover"
          class="resume-card"
          @click="goEdit(resume)"
        >
          <div class="card-top">
            <div class="card-title-row">
              <span class="resume-title">{{ resume.title || 'Untitled Resume' }}</span>
              <el-tag v-if="resume.isDefault" type="warning" size="small" effect="dark">Default</el-tag>
            </div>
            <el-dropdown trigger="click" @command="(cmd: string) => handleAction(cmd, resume)" @click.stop>
              <el-button class="more-btn" text size="small" @click.stop>
                <el-icon><MoreFilled /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item
                    :disabled="resume.isDefault"
                    command="setDefault"
                  >
                    <el-icon><StarFilled /></el-icon>
                    Set as Default
                  </el-dropdown-item>
                  <el-dropdown-item
                    command="delete"
                    divided
                    style="color: #f56c6c"
                  >
                    <el-icon><Delete /></el-icon>
                    Delete
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>

          <div class="card-body">
            <div class="completeness-row">
              <span class="completeness-label">Completeness</span>
              <span class="completeness-value">{{ resume.completeness || 0 }}%</span>
            </div>
            <el-progress
              :percentage="resume.completeness || 0"
              :color="completenessColor(resume.completeness || 0)"
              :stroke-width="8"
              :show-text="false"
            />
          </div>

          <div class="card-footer">
            <el-icon><Clock /></el-icon>
            <span>Updated {{ dayjs(resume.updatedAt).format('YYYY-MM-DD') }}</span>
          </div>
        </el-card>
      </div>
    </div>

    <!-- OCR Import Dialog -->
    <el-dialog
      v-model="showOcrDialog"
      title="OCR Import Resume"
      width="480px"
      :close-on-click-modal="false"
    >
      <el-upload
        ref="uploadRef"
        drag
        accept=".pdf,.doc,.docx"
        :auto-upload="false"
        :limit="1"
        :on-change="handleFileChange"
        :on-exceed="handleExceed"
      >
        <el-icon class="upload-icon" :size="48"><UploadFilled /></el-icon>
        <div class="upload-text">
          <span>Drag your resume file here, or <em>click to browse</em></span>
        </div>
        <template #tip>
          <div class="upload-tip">
            Supported formats: PDF, DOC, DOCX (Max 10MB)
          </div>
        </template>
      </el-upload>
      <template #footer>
        <el-button @click="showOcrDialog = false">Cancel</el-button>
        <el-button
          type="primary"
          :loading="importing"
          :disabled="!selectedFile"
          @click="handleImport"
        >
          {{ importing ? 'Importing...' : 'Import' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import {
  listResumes as getResumeList,
  deleteResume,
  setDefaultResume
} from '@/api/resume'
import { uploadFile as uploadResume } from '@/api/file'

interface ResumeItem {
  id: number
  title: string
  isDefault: boolean
  completeness: number
  updatedAt: string
}

const router = useRouter()
const loading = ref(false)
const resumes = ref<ResumeItem[]>([])
const showOcrDialog = ref(false)
const importing = ref(false)
const selectedFile = ref<File | null>(null)
const uploadRef = ref()

async function fetchResumes() {
  loading.value = true
  try {
    const res = await getResumeList()
    const data = res.data || res
    resumes.value = Array.isArray(data) ? data : (data.list || data.records || [])
  } catch (error) {
    console.error('Failed to load resumes:', error)
    ElMessage.error('Failed to load resume list')
  } finally {
    loading.value = false
  }
}

function handleCreate() {
  router.push('/student/resumes/create')
}

function goEdit(resume: ResumeItem) {
  router.push(`/student/resumes/${resume.id}/edit`)
}

async function handleAction(cmd: string, resume: ResumeItem) {
  if (cmd === 'setDefault') {
    await handleSetDefault(resume)
  } else if (cmd === 'delete') {
    await handleDelete(resume)
  }
}

async function handleSetDefault(resume: ResumeItem) {
  try {
    await setDefaultResume(resume.id)
    ElMessage.success('Default resume updated')
    await fetchResumes()
  } catch (error) {
    console.error('Failed to set default resume:', error)
    ElMessage.error('Failed to set default resume')
  }
}

async function handleDelete(resume: ResumeItem) {
  try {
    await ElMessageBox.confirm(
      `Are you sure you want to delete "${resume.title || 'Untitled Resume'}"? This action cannot be undone.`,
      'Confirm Deletion',
      {
        confirmButtonText: 'Delete',
        cancelButtonText: 'Cancel',
        type: 'warning'
      }
    )
    await deleteResume(resume.id)
    ElMessage.success('Resume deleted successfully')
    await fetchResumes()
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('Failed to delete resume:', error)
      ElMessage.error('Failed to delete resume')
    }
  }
}

function handleFileChange(file: any) {
  selectedFile.value = file.raw || file
}

function handleExceed() {
  ElMessage.warning('Only one file can be uploaded at a time')
}

async function handleImport() {
  if (!selectedFile.value) return
  importing.value = true
  try {
    await uploadResume(selectedFile.value)
    ElMessage.success('Resume imported successfully')
    showOcrDialog.value = false
    selectedFile.value = null
    uploadRef.value?.clearFiles()
    await fetchResumes()
  } catch (error) {
    console.error('Failed to import resume:', error)
    ElMessage.error('Failed to import resume')
  } finally {
    importing.value = false
  }
}

function completenessColor(percentage: number): string {
  if (percentage < 40) return '#f56c6c'
  if (percentage < 70) return '#e6a23c'
  return '#67c23a'
}

onMounted(() => {
  fetchResumes()
})
</script>

<style scoped lang="scss">
.resume-list-page {
  .page-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 24px;

    .header-left {
      display: flex;
      align-items: baseline;
      gap: 12px;

      h2 {
        margin: 0;
        font-size: 20px;
        font-weight: 600;
        color: #303133;
      }

      .header-count {
        font-size: 14px;
        color: #909399;
      }
    }

    .header-actions {
      display: flex;
      gap: 12px;
    }
  }

  .loading-container {
    min-height: 200px;
  }

  .empty-state {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 80px 20px;
    text-align: center;

    h3 {
      margin-top: 16px;
      font-size: 18px;
      color: #303133;
    }

    p {
      margin-top: 8px;
      color: #909399;
      font-size: 14px;
    }

    .el-button {
      margin-top: 24px;
    }
  }

  .resume-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
    gap: 20px;
  }

  .resume-card-wrapper {
    cursor: pointer;
  }

  .resume-card {
    border-radius: 8px;
    transition: transform 0.2s, box-shadow 0.2s;

    &:hover {
      transform: translateY(-3px);
    }

    :deep(.el-card__body) {
      padding: 20px;
    }

    .card-top {
      display: flex;
      align-items: flex-start;
      justify-content: space-between;
      margin-bottom: 16px;
    }

    .card-title-row {
      display: flex;
      align-items: center;
      gap: 8px;
      flex: 1;
      min-width: 0;

      .resume-title {
        font-size: 16px;
        font-weight: 600;
        color: #303133;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }
    }

    .more-btn {
      flex-shrink: 0;
    }

    .card-body {
      margin-bottom: 16px;

      .completeness-row {
        display: flex;
        justify-content: space-between;
        margin-bottom: 6px;

        .completeness-label {
          font-size: 13px;
          color: #909399;
        }

        .completeness-value {
          font-size: 13px;
          font-weight: 500;
          color: #606266;
        }
      }
    }

    .card-footer {
      display: flex;
      align-items: center;
      gap: 6px;
      font-size: 12px;
      color: #c0c4cc;
    }
  }

  .upload-icon {
    margin-bottom: 8px;
    color: #c0c4cc;
  }

  .upload-text {
    font-size: 14px;
    color: #606266;

    em {
      color: #409eff;
      font-style: normal;
    }
  }

  .upload-tip {
    font-size: 12px;
    color: #909399;
    margin-top: 8px;
  }
}
</style>
