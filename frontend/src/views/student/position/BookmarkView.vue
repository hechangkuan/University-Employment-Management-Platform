<template>
  <div class="bookmark-view">
    <div class="page-header">
      <h2 class="page-title">Bookmarked Positions</h2>
      <span class="bookmark-count" v-if="positions.length > 0">
        {{ positions.length }} position{{ positions.length !== 1 ? 's' : '' }}
      </span>
    </div>

    <!-- Loading State -->
    <div v-if="loading" class="loading-container">
      <el-row :gutter="20">
        <el-col v-for="n in 6" :key="n" :xs="24" :sm="12" :lg="8">
          <el-card shadow="hover">
            <el-skeleton :rows="4" animated />
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- Empty State -->
    <div v-else-if="positions.length === 0" class="empty-container">
      <el-empty>
        <template #image>
          <div class="empty-illustration">
            <el-icon :size="80" color="#c0c4cc"><StarFilled /></el-icon>
          </div>
        </template>
        <template #description>
          <p class="empty-text">No bookmarked positions yet</p>
          <p class="empty-hint">Browse positions and bookmark the ones you're interested in</p>
        </template>
        <el-button type="primary" @click="$router.push('/student/positions')">
          Browse Positions
        </el-button>
      </el-empty>
    </div>

    <!-- Position Grid -->
    <div v-else class="position-grid">
      <el-row :gutter="20">
        <el-col
          v-for="position in positions"
          :key="position.id"
          :xs="24"
          :sm="12"
          :lg="8"
          class="grid-col"
        >
          <el-card
            shadow="hover"
            class="position-card"
            @mouseenter="hoveredId = position.id"
            @mouseleave="hoveredId = null"
          >
            <div class="card-header">
              <h3 class="pos-title">{{ position.title }}</h3>
              <el-icon
                v-show="hoveredId === position.id"
                class="bookmark-icon"
                @click="handleRemoveBookmark(position)"
              >
                <StarFilled />
              </el-icon>
            </div>

            <p class="company-name">{{ position.companyName }}</p>

            <div class="pos-meta">
              <span class="salary">${{ position.salary.toLocaleString() }}</span>
              <span class="meta-sep">|</span>
              <span class="city">{{ position.city }}</span>
            </div>

            <div v-if="position.tags && position.tags.length > 0" class="tags-row">
              <el-tag
                v-for="tag in position.tags.slice(0, 4)"
                :key="tag"
                size="small"
                type="info"
                effect="plain"
              >
                {{ tag }}
              </el-tag>
              <el-tag v-if="position.tags.length > 4" size="small" type="info">
                +{{ position.tags.length - 4 }}
              </el-tag>
            </div>

            <div class="card-actions">
              <el-button type="primary" size="small" @click="handleApply(position)">
                Apply
              </el-button>
              <el-button size="small" @click="handleViewDetail(position)">
                Details
              </el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- Resume Select Dialog -->
    <el-dialog
      v-model="resumeDialogVisible"
      title="Select Resume"
      width="480px"
      destroy-on-close
    >
      <div v-if="resumesLoading" class="loading-container">
        <el-skeleton :rows="3" animated />
      </div>
      <div v-else-if="resumes.length === 0" class="empty-container">
        <el-empty description="No resumes found. Please create a resume first.">
          <el-button type="primary" @click="$router.push('/student/resume')">
            Create Resume
          </el-button>
        </el-empty>
      </div>
      <div v-else class="resume-list">
        <el-radio-group v-model="selectedResumeId" class="resume-radio-group">
          <div
            v-for="resume in resumes"
            :key="resume.id"
            class="resume-option"
            :class="{ active: selectedResumeId === resume.id }"
          >
            <el-radio :value="resume.id" class="resume-radio">
              <div class="resume-info">
                <span class="resume-name">{{ resume.title || resume.name }}</span>
                <span v-if="resume.isDefault" class="default-tag">Default</span>
              </div>
            </el-radio>
          </div>
        </el-radio-group>
      </div>
      <template #footer>
        <el-button @click="resumeDialogVisible = false">Cancel</el-button>
        <el-button
          type="primary"
          :loading="submitting"
          :disabled="!selectedResumeId || submitting"
          @click="confirmApply"
        >
          Submit Application
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { StarFilled } from '@element-plus/icons-vue'

import {
  getBookmarks as getBookmarkList,
  unbookmarkPosition as removeBookmark
} from '@/api/position'
import { listResumes as getResumeList } from '@/api/resume'
import { apply as submitApplication } from '@/api/application'

/* ------------------------------------------------------------------ */
/*  Types                                                              */
/* ------------------------------------------------------------------ */
interface BookmarkedPosition {
  id: number
  title: string
  companyName: string
  salary: number
  city: string
  tags?: string[]
  [key: string]: any
}

interface Resume {
  id: number
  title?: string
  name?: string
  isDefault?: boolean
  [key: string]: any
}

/* ------------------------------------------------------------------ */
/*  State                                                              */
/* ------------------------------------------------------------------ */
const router = useRouter()
const loading = ref(true)
const positions = ref<BookmarkedPosition[]>([])
const hoveredId = ref<number | null>(null)

// Resume dialog state
const resumeDialogVisible = ref(false)
const resumesLoading = ref(false)
const resumes = ref<Resume[]>([])
const selectedResumeId = ref<number | null>(null)
const submitting = ref(false)
const applyingPosition = ref<BookmarkedPosition | null>(null)

/* ------------------------------------------------------------------ */
/*  Methods                                                            */
/* ------------------------------------------------------------------ */
const fetchBookmarks = async () => {
  loading.value = true
  try {
    const res = await getBookmarkList()
    positions.value = (res.data || res) as BookmarkedPosition[]
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to load bookmarks')
    positions.value = []
  } finally {
    loading.value = false
  }
}

const handleRemoveBookmark = async (position: BookmarkedPosition) => {
  try {
    await removeBookmark(position.id)
    positions.value = positions.value.filter((p) => p.id !== position.id)
    ElMessage.success('Bookmark removed')
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to remove bookmark')
  }
}

const handleViewDetail = (position: BookmarkedPosition) => {
  router.push(`/student/positions/${position.id}`)
}

const handleApply = async (position: BookmarkedPosition) => {
  applyingPosition.value = position
  selectedResumeId.value = null
  resumeDialogVisible.value = true
  resumesLoading.value = true

  try {
    const res = await getResumeList()
    const list = (res.data || res) as Resume[]
    resumes.value = list
    // Pre-select default resume
    const defaultResume = list.find((r) => r.isDefault)
    if (defaultResume) {
      selectedResumeId.value = defaultResume.id
    } else if (list.length > 0) {
      selectedResumeId.value = list[0].id
    }
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to load resumes')
    resumes.value = []
  } finally {
    resumesLoading.value = false
  }
}

const confirmApply = async () => {
  if (!selectedResumeId.value || !applyingPosition.value) return

  submitting.value = true
  try {
    await submitApplication({
      positionId: applyingPosition.value.id,
      resumeId: selectedResumeId.value
    })
    ElMessage.success('Application submitted successfully!')
    resumeDialogVisible.value = false
    applyingPosition.value = null
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to submit application')
  } finally {
    submitting.value = false
  }
}

/* ------------------------------------------------------------------ */
/*  Lifecycle                                                          */
/* ------------------------------------------------------------------ */
onMounted(() => {
  fetchBookmarks()
})
</script>

<style scoped>
.bookmark-view {
  max-width: 1100px;
  margin: 0 auto;
  padding: 24px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-title {
  font-size: 22px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.bookmark-count {
  font-size: 14px;
  color: #909399;
}

/* Loading */
.loading-container {
  padding: 20px 0;
}

.loading-container .el-card {
  margin-bottom: 20px;
}

/* Empty */
.empty-container {
  padding: 60px 0;
  display: flex;
  justify-content: center;
}

.empty-illustration {
  display: flex;
  justify-content: center;
  margin-bottom: 16px;
}

.empty-text {
  font-size: 16px;
  font-weight: 600;
  color: #606266;
  margin: 0 0 8px 0;
}

.empty-hint {
  font-size: 14px;
  color: #909399;
  margin: 0 0 16px 0;
}

/* Position Grid */
.position-grid {
  min-height: 300px;
}

.grid-col {
  margin-bottom: 20px;
}

.position-card {
  border-radius: 12px;
  transition: transform 0.2s, box-shadow 0.2s;
  position: relative;
}

.position-card:hover {
  transform: translateY(-2px);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.pos-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 6px 0;
  flex: 1;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.bookmark-icon {
  color: #e6a23c;
  font-size: 18px;
  cursor: pointer;
  flex-shrink: 0;
  margin-left: 8px;
  transition: color 0.2s;
}

.bookmark-icon:hover {
  color: #d48806;
}

.company-name {
  font-size: 14px;
  color: #606266;
  margin: 0 0 10px 0;
}

.pos-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  margin-bottom: 10px;
}

.salary {
  color: #e6a23c;
  font-weight: 700;
}

.meta-sep {
  color: #dcdfe6;
}

.city {
  color: #909399;
}

.tags-row {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 14px;
}

.card-actions {
  display: flex;
  gap: 8px;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

/* Resume dialog */
.resume-radio-group {
  display: flex;
  flex-direction: column;
  gap: 12px;
  width: 100%;
}

.resume-option {
  border: 1px solid #dcdfe6;
  border-radius: 8px;
  padding: 12px 16px;
  transition: border-color 0.2s;
}

.resume-option.active {
  border-color: #409eff;
}

.resume-radio {
  width: 100%;
  display: flex;
  align-items: center;
}

.resume-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.resume-name {
  font-size: 14px;
  color: #303133;
}

.default-tag {
  font-size: 12px;
  color: #409eff;
  background: #ecf5ff;
  padding: 1px 6px;
  border-radius: 4px;
}
</style>
