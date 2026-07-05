<template>
  <div class="position-detail">
    <!-- Back Button -->
    <div class="back-bar">
      <el-button text @click="goBack">
        <el-icon><ArrowLeft /></el-icon>
        Back to search results
      </el-button>
    </div>

    <!-- Loading State -->
    <div v-if="loading" class="loading-section flex-center" v-loading="loading" style="min-height: 400px">
      <span class="text-secondary">Loading position details...</span>
    </div>

    <!-- Error State -->
    <div v-else-if="error" class="error-section">
      <el-result
        icon="error"
        title="Position Not Found"
        sub-title="The position you are looking for does not exist or has been removed."
      >
        <template #extra>
          <el-button type="primary" @click="goBack">Back to Search</el-button>
        </template>
      </el-result>
    </div>

    <!-- Content -->
    <template v-else-if="position">
      <div class="detail-grid">
        <!-- Left Column: Main Info -->
        <div class="main-column">
          <!-- Position Info Card -->
          <el-card class="detail-card position-header-card" shadow="never">
            <div v-loading="loading" class="position-header">
              <h1 class="position-title">{{ position.title }}</h1>

              <div class="salary-badge">
                <el-tag :type="salaryTagType" size="large" effect="dark">
                  {{ formatSalary(position.salaryMin, position.salaryMax) }}
                </el-tag>
              </div>

              <div class="position-meta flex gap-16 flex-wrap">
                <span class="meta-item">
                  <el-icon><Location /></el-icon>
                  {{ position.city || 'N/A' }}
                </span>
                <span class="meta-item">
                  <el-icon><Reading /></el-icon>
                  {{ degreeLabel(position.degree) }}
                </span>
                <span class="meta-item">
                  <el-icon><Collection /></el-icon>
                  {{ position.category || position.categoryName || 'General' }}
                </span>
                <span class="meta-item">
                  <el-icon><Clock /></el-icon>
                  {{ formatDate(position.publishDate || position.createdAt) }}
                </span>
                <span class="meta-item">
                  <el-icon><User /></el-icon>
                  {{ position.headcount ? `${position.headcount} openings` : 'Open' }}
                </span>
              </div>

              <div v-if="position.tags && position.tags.length > 0" class="tags-section mt-16">
                <el-tag
                  v-for="tag in position.tags"
                  :key="tag"
                  size="small"
                  class="tag-item"
                  :type="tagType(tag)"
                >
                  {{ tag }}
                </el-tag>
              </div>
            </div>
          </el-card>

          <!-- Description -->
          <el-card class="detail-card" shadow="never">
            <template #header>
              <span class="section-title">Job Description</span>
            </template>
            <div v-loading="loading" class="formatted-content">
              <div v-if="position.description" v-html="renderMarkdown(position.description)" />
              <p v-else class="text-secondary">No description provided.</p>
            </div>
          </el-card>

          <!-- Requirements -->
          <el-card class="detail-card" shadow="never">
            <template #header>
              <span class="section-title">Requirements</span>
            </template>
            <div v-loading="loading" class="formatted-content">
              <div v-if="position.requirements" v-html="renderMarkdown(position.requirements)" />
              <p v-else class="text-secondary">No requirements listed.</p>
            </div>
          </el-card>

          <!-- Benefits -->
          <el-card class="detail-card" shadow="never">
            <template #header>
              <span class="section-title">Benefits</span>
            </template>
            <div v-loading="loading" class="formatted-content">
              <div v-if="position.benefits" v-html="renderMarkdown(position.benefits)" />
              <p v-else class="text-secondary">No benefits information provided.</p>
            </div>
          </el-card>
        </div>

        <!-- Right Column: Sidebar -->
        <div class="sidebar-column">
          <!-- Action Buttons -->
          <el-card class="detail-card action-card" shadow="never">
            <div class="action-buttons">
              <el-button
                v-if="authStore.isStudent"
                type="primary"
                size="large"
                class="action-btn"
                @click="showApplyDialog"
              >
                <el-icon><Select /></el-icon>
                Apply Now
              </el-button>

              <el-button
                :type="isBookmarked ? 'warning' : 'default'"
                size="large"
                class="action-btn"
                @click="toggleBookmark"
                :loading="bookmarkLoading"
              >
                <el-icon>
                  <StarFilled v-if="isBookmarked" />
                  <Star v-else />
                </el-icon>
                {{ isBookmarked ? 'Bookmarked' : 'Bookmark' }}
              </el-button>
            </div>

            <div v-if="!authStore.isLoggedIn" class="login-hint mt-16 text-center">
              <span class="text-secondary">Please </span>
              <router-link to="/auth/login">log in</router-link>
              <span class="text-secondary"> to apply.</span>
            </div>
          </el-card>

          <!-- Enterprise Info -->
          <el-card class="detail-card" shadow="never">
            <template #header>
              <span class="section-title">Company Info</span>
            </template>
            <div class="enterprise-info">
              <div class="enterprise-header flex items-center gap-12">
                <el-image
                  v-if="enterprise?.logo"
                  :src="enterprise.logo"
                  class="enterprise-logo"
                  fit="contain"
                >
                  <template #error>
                    <div class="logo-placeholder">
                      <el-icon :size="32"><OfficeBuilding /></el-icon>
                    </div>
                  </template>
                </el-image>
                <div v-else class="logo-placeholder">
                  <el-icon :size="32"><OfficeBuilding /></el-icon>
                </div>
                <div class="enterprise-name-section">
                  <h3 class="enterprise-name">
                    {{ enterprise?.name || position.companyName || position.enterpriseName || 'N/A' }}
                  </h3>
                  <router-link
                    v-if="enterprise?.id"
                    :to="`/enterprise/profile/${enterprise.id}`"
                    class="enterprise-link"
                  >
                    View company page
                    <el-icon><Right /></el-icon>
                  </router-link>
                </div>
              </div>

              <el-divider />

              <div class="enterprise-details">
                <div class="detail-row">
                  <span class="label">Type</span>
                  <span class="value">{{ enterprise?.type || position.enterpriseType || 'N/A' }}</span>
                </div>
                <div class="detail-row">
                  <span class="label">Industry</span>
                  <span class="value">{{ enterprise?.industry || position.industry || 'N/A' }}</span>
                </div>
                <div class="detail-row">
                  <span class="label">Size</span>
                  <span class="value">{{ enterprise?.size || position.enterpriseSize || 'N/A' }}</span>
                </div>
                <div v-if="enterprise?.website" class="detail-row">
                  <span class="label">Website</span>
                  <a :href="enterprise.website" target="_blank" class="value link">{{ enterprise.website }}</a>
                </div>
              </div>
            </div>
          </el-card>
        </div>
      </div>

      <!-- Similar Positions -->
      <el-card v-if="similarPositions.length > 0" class="detail-card similar-section" shadow="never">
        <template #header>
          <span class="section-title">Similar Positions</span>
        </template>
        <div class="similar-grid">
          <el-card
            v-for="pos in similarPositions.slice(0, 4)"
            :key="pos.id"
            class="similar-card"
            shadow="hover"
            @click="goToDetail(pos.id)"
          >
            <h4 class="similar-title">{{ pos.title }}</h4>
            <p class="similar-company text-secondary">{{ pos.companyName || pos.enterpriseName }}</p>
            <span class="similar-salary">{{ formatSalary(pos.salaryMin, pos.salaryMax) }}</span>
            <div class="similar-meta flex gap-8 mt-8">
              <span class="similar-city">
                <el-icon><Location /></el-icon>
                {{ pos.city }}
              </span>
            </div>
          </el-card>
        </div>
      </el-card>
    </template>

    <!-- Apply Dialog -->
    <el-dialog
      v-model="applyDialogVisible"
      title="Apply for Position"
      width="520px"
      :close-on-click-modal="false"
    >
      <div v-loading="resumeLoading">
        <p class="dialog-subtitle mb-16">
          Select a resume to submit your application for <strong>{{ position?.title }}</strong>
        </p>
        <el-radio-group v-model="selectedResumeId" class="resume-list w-full">
          <el-radio
            v-for="resume in resumeList"
            :key="resume.id"
            :value="resume.id"
            class="resume-option"
            border
          >
            <div class="resume-info">
              <span class="resume-name">{{ resume.title || resume.name || `Resume #${resume.id}` }}</span>
              <span v-if="resume.isDefault" class="default-badge">
                <el-tag size="small" type="success">Default</el-tag>
              </span>
              <span v-if="resume.updatedAt" class="resume-date text-secondary">
                Updated: {{ formatDate(resume.updatedAt) }}
              </span>
            </div>
          </el-radio>
        </el-radio-group>

        <el-empty v-if="!resumeLoading && resumeList.length === 0" description="No resumes found">
          <router-link to="/student/resumes/create">
            <el-button type="primary">Create Resume</el-button>
          </router-link>
        </el-empty>
      </div>

      <template #footer>
        <el-button @click="applyDialogVisible = false">Cancel</el-button>
        <el-button
          type="primary"
          :disabled="!selectedResumeId"
          :loading="submitting"
          @click="submitApplicationHandler"
        >
          Submit Application
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import {
  getPositionDetail,
  getRecommended as getSimilarPositions,
  bookmarkPosition as addBookmark,
  unbookmarkPosition as removeBookmark,
  getBookmarks as getBookmarkList
} from '@/api/position'
import { apply as submitApplication } from '@/api/application'
import { listResumes as getResumeList } from '@/api/resume'
import {
  ArrowLeft,
  Location,
  Reading,
  Collection,
  Clock,
  User,
  Star,
  StarFilled,
  Select,
  OfficeBuilding,
  Right
} from '@element-plus/icons-vue'

/* ─── Types ─────────────────────────────────────────── */
interface PositionDetail {
  id: number
  title: string
  companyName?: string
  enterpriseName?: string
  enterpriseId?: number
  salaryMin?: number
  salaryMax?: number
  city?: string
  degree?: string
  category?: string
  categoryName?: string
  type?: string
  tags?: string[]
  description?: string
  requirements?: string
  benefits?: string
  publishDate?: string
  createdAt?: string
  headcount?: number
  industry?: string
  enterpriseType?: string
  enterpriseSize?: string
}

interface EnterpriseInfo {
  id: number
  name: string
  logo?: string
  type?: string
  industry?: string
  size?: string
  website?: string
}

interface ResumeItem {
  id: number
  title?: string
  name?: string
  isDefault?: boolean
  updatedAt?: string
}

interface SimilarPosition {
  id: number
  title: string
  companyName?: string
  enterpriseName?: string
  salaryMin?: number
  salaryMax?: number
  city?: string
}

/* ─── Stores & Router ───────────────────────────────── */
const authStore = useAuthStore()
const route = useRoute()
const router = useRouter()

/* ─── State ─────────────────────────────────────────── */
const loading = ref(true)
const error = ref(false)
const bookmarkLoading = ref(false)
const position = ref<PositionDetail | null>(null)
const enterprise = ref<EnterpriseInfo | null>(null)
const similarPositions = ref<SimilarPosition[]>([])
const isBookmarked = ref(false)

// Apply Dialog
const applyDialogVisible = ref(false)
const resumeLoading = ref(false)
const submitting = ref(false)
const resumeList = ref<ResumeItem[]>([])
const selectedResumeId = ref<number | undefined>(undefined)

/* ─── Computed ──────────────────────────────────────── */
const salaryTagType = computed(() => {
  const salary = position.value?.salaryMax || position.value?.salaryMin || 0
  if (salary >= 20) return 'danger'
  if (salary >= 10) return 'warning'
  return 'success'
})

/* ─── Helpers ───────────────────────────────────────── */
function formatSalary(min?: number, max?: number): string {
  if (min && max) return `${min}k - ${max}k`
  if (min) return `From ${min}k`
  if (max) return `Up to ${max}k`
  return 'Negotiable'
}

function formatDate(dateStr?: string): string {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  const now = new Date()
  const diff = now.getTime() - d.getTime()
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))

  if (days === 0) return 'Today'
  if (days === 1) return 'Yesterday'
  if (days < 7) return `${days} days ago`
  if (days < 30) return `${Math.floor(days / 7)} weeks ago`
  if (days < 365) return `${Math.floor(days / 30)} months ago`
  return d.toLocaleDateString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit' })
}

function degreeLabel(degree?: string): string {
  const map: Record<string, string> = {
    high_school: 'High School',
    associate: 'Associate',
    bachelor: 'Bachelor',
    master: 'Master',
    phd: 'PhD'
  }
  return degree ? map[degree] || degree : 'N/A'
}

function tagType(_tag: string): 'success' | 'warning' | 'info' | 'primary' | 'danger' {
  const types: Array<'success' | 'warning' | 'info' | 'primary' | 'danger'> = [
    'success', 'warning', 'info', 'primary', 'danger'
  ]
  return types[Math.floor(Math.random() * types.length)]
}

function renderMarkdown(text: string): string {
  // Simple markdown-like rendering: convert headings, lists, and line breaks
  let html = text
    .replace(/^### (.+)$/gm, '<h3>$1</h3>')
    .replace(/^## (.+)$/gm, '<h2>$1</h2>')
    .replace(/^# (.+)$/gm, '<h1>$1</h1>')
    .replace(/^- (.+)$/gm, '<li>$1</li>')
    .replace(/\n\n/g, '</p><p>')
    .replace(/\n/g, '<br />')
  // Wrap consecutive <li> in <ul>
  html = html.replace(/((?:<li>.*?<\/li><br \/>?)+)/g, '<ul>$1</ul>')
  return `<p>${html}</p>`
}

/* ─── API ────────────────────────────────────────────── */
async function loadPosition() {
  const id = Number(route.params.id)
  if (!id || isNaN(id)) {
    error.value = true
    loading.value = false
    return
  }

  loading.value = true
  error.value = false
  try {
    const res = await getPositionDetail(id)
    const data = res.data || res
    position.value = data

    // Extract enterprise info from nested data if available
    if (data.enterprise) {
      enterprise.value = data.enterprise
    } else if (data.enterpriseId) {
      enterprise.value = {
        id: data.enterpriseId,
        name: data.companyName || data.enterpriseName || '',
        type: data.enterpriseType,
        industry: data.industry,
        size: data.enterpriseSize
      }
    }
  } catch {
    error.value = true
    position.value = null
  } finally {
    loading.value = false
  }
}

async function loadSimilarPositions() {
  const id = Number(route.params.id)
  if (!id || isNaN(id)) return

  try {
    const res = await getSimilarPositions(id)
    const data = res.data || res
    similarPositions.value = Array.isArray(data) ? data : data.records || data.list || []
  } catch {
    similarPositions.value = []
  }
}

async function checkBookmarkStatus() {
  if (!authStore.isStudent) return
  const id = Number(route.params.id)
  if (!id) return

  try {
    const res = await getBookmarkList()
    const data = res.data || res
    const list = Array.isArray(data) ? data : data.records || data.list || []
    isBookmarked.value = list.some((b: any) => (b.positionId || b.id) === id)
  } catch {
    isBookmarked.value = false
  }
}

async function toggleBookmark() {
  if (!authStore.isLoggedIn) {
    const { ElMessage } = await import('element-plus')
    ElMessage.warning('Please log in first')
    return
  }

  const id = Number(route.params.id)
  if (!id) return

  bookmarkLoading.value = true
  try {
    if (isBookmarked.value) {
      await removeBookmark(id)
      isBookmarked.value = false
    } else {
      await addBookmark(id)
      isBookmarked.value = true
    }
    const { ElMessage } = await import('element-plus')
    ElMessage.success(isBookmarked.value ? 'Bookmark added' : 'Bookmark removed')
  } catch {
    const { ElMessage } = await import('element-plus')
    ElMessage.error('Operation failed, please try again')
  } finally {
    bookmarkLoading.value = false
  }
}

/* ─── Apply Flow ────────────────────────────────────── */
async function showApplyDialog() {
  if (!authStore.isStudent) return

  selectedResumeId.value = undefined
  resumeLoading.value = true
  applyDialogVisible.value = true

  try {
    const res = await getResumeList()
    const data = res.data || res
    resumeList.value = Array.isArray(data) ? data : data.records || data.list || []

    // Auto-select default resume
    const defaultResume = resumeList.value.find((r) => r.isDefault)
    if (defaultResume) {
      selectedResumeId.value = defaultResume.id
    } else if (resumeList.value.length === 1) {
      selectedResumeId.value = resumeList.value[0].id
    }
  } catch {
    resumeList.value = []
    const { ElMessage } = await import('element-plus')
    ElMessage.error('Failed to load resumes')
  } finally {
    resumeLoading.value = false
  }
}

async function submitApplicationHandler() {
  if (!selectedResumeId.value || !position.value) return

  submitting.value = true
  try {
    await submitApplication({
      positionId: position.value.id,
      resumeId: selectedResumeId.value
    })
    const { ElMessage } = await import('element-plus')
    ElMessage.success('Application submitted successfully!')
    applyDialogVisible.value = false
  } catch {
    const { ElMessage } = await import('element-plus')
    ElMessage.error('Failed to submit application, please try again')
  } finally {
    submitting.value = false
  }
}

/* ─── Navigation ────────────────────────────────────── */
function goBack() {
  router.push('/public/positions')
}

function goToDetail(id: number) {
  router.push(`/positions/${id}`)
}

/* ─── Lifecycle ─────────────────────────────────────── */
onMounted(async () => {
  await loadPosition()

  // Load supplementary data in parallel
  if (!error.value) {
    await Promise.all([
      loadSimilarPositions(),
      checkBookmarkStatus()
    ])
  }
})
</script>

<style scoped lang="scss">
.position-detail {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px 16px;
  min-height: 60vh;

  .back-bar {
    margin-bottom: 20px;
  }

  .loading-section {
    min-height: 400px;
  }

  .error-section {
    padding: 60px 0;
  }

  /* ── Detail Grid ── */
  .detail-grid {
    display: grid;
    grid-template-columns: 1fr 340px;
    gap: 20px;
    align-items: start;
  }

  .detail-card {
    border-radius: 8px;
    margin-bottom: 20px;

    .section-title {
      font-size: 16px;
      font-weight: 600;
      color: var(--text-primary);
    }
  }

  /* ── Position Header ── */
  .position-header {
    .position-title {
      font-size: 24px;
      font-weight: 700;
      color: var(--text-primary);
      margin-bottom: 12px;
      line-height: 1.3;
    }

    .salary-badge {
      margin-bottom: 16px;

      .el-tag {
        font-size: 16px;
        font-weight: 700;
        padding: 0 16px;
        height: 32px;
        line-height: 32px;
        border-radius: 6px;
      }
    }

    .position-meta {
      .meta-item {
        display: flex;
        align-items: center;
        gap: 4px;
        font-size: 13px;
        color: var(--text-regular);

        .el-icon {
          font-size: 15px;
        }
      }
    }
  }

  /* ── Formatted Content ── */
  .formatted-content {
    line-height: 1.8;
    font-size: 14px;
    color: var(--text-regular);

    :deep(h1),
    :deep(h2),
    :deep(h3) {
      color: var(--text-primary);
      margin-top: 20px;
      margin-bottom: 10px;
    }

    :deep(h1) { font-size: 20px; }
    :deep(h2) { font-size: 18px; }
    :deep(h3) { font-size: 16px; }

    :deep(p) {
      margin-bottom: 12px;
    }

    :deep(ul) {
      list-style: disc;
      padding-left: 20px;
      margin-bottom: 12px;

      li {
        margin-bottom: 6px;
      }
    }

    :deep(br) {
      display: block;
      content: '';
      margin-top: 4px;
    }
  }

  /* ── Action Card ── */
  .action-card {
    .action-buttons {
      display: flex;
      flex-direction: column;
      gap: 12px;

      .action-btn {
        width: 100%;
        border-radius: 8px;
      }
    }
  }

  /* ── Enterprise Info ── */
  .enterprise-info {
    .enterprise-header {
      .enterprise-logo {
        width: 56px;
        height: 56px;
        border-radius: 8px;
        flex-shrink: 0;
        border: 1px solid var(--border-color);
      }

      .logo-placeholder {
        width: 56px;
        height: 56px;
        border-radius: 8px;
        background: var(--bg-color);
        display: flex;
        align-items: center;
        justify-content: center;
        color: var(--text-disabled);
        flex-shrink: 0;
      }

      .enterprise-name-section {
        flex: 1;
        min-width: 0;

        .enterprise-name {
          font-size: 15px;
          font-weight: 600;
          color: var(--text-primary);
          margin-bottom: 4px;
        }

        .enterprise-link {
          font-size: 12px;
          display: inline-flex;
          align-items: center;
          gap: 2px;

          .el-icon {
            font-size: 12px;
          }
        }
      }
    }

    .enterprise-details {
      .detail-row {
        display: flex;
        padding: 8px 0;
        font-size: 13px;

        .label {
          flex-shrink: 0;
          width: 72px;
          color: var(--text-secondary);
        }

        .value {
          flex: 1;
          color: var(--text-regular);

          &.link {
            color: var(--primary-color);
            word-break: break-all;
          }
        }
      }
    }
  }

  /* ── Similar Positions ── */
  .similar-section {
    margin-top: 20px;
  }

  .similar-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 16px;

    .similar-card {
      cursor: pointer;
      border-radius: 8px;
      transition: all 0.25s ease;

      &:hover {
        transform: translateY(-2px);
      }

      :deep(.el-card__body) {
        padding: 16px;
      }

      .similar-title {
        font-size: 14px;
        font-weight: 600;
        color: var(--text-primary);
        margin-bottom: 4px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }

      .similar-company {
        font-size: 12px;
        margin-bottom: 8px;
      }

      .similar-salary {
        font-size: 14px;
        font-weight: 600;
        color: var(--danger-color);
      }

      .similar-meta {
        font-size: 12px;
        color: var(--text-secondary);

        .el-icon {
          font-size: 13px;
        }
      }
    }
  }

  /* ── Apply Dialog ── */
  .dialog-subtitle {
    font-size: 14px;
    color: var(--text-regular);
  }

  .resume-list {
    display: flex;
    flex-direction: column;
    gap: 8px;

    .resume-option {
      display: flex;
      align-items: center;
      width: 100%;
      margin-right: 0;
      padding: 12px 16px;
      border-radius: 8px;
      height: auto;

      .el-radio__label {
        width: 100%;
      }

      .resume-info {
        display: flex;
        align-items: center;
        gap: 8px;
        flex-wrap: wrap;

        .resume-name {
          font-weight: 500;
          font-size: 14px;
          color: var(--text-primary);
        }

        .resume-date {
          font-size: 12px;
          margin-left: auto;
        }
      }
    }
  }

  /* ── Responsive ── */
  @media (max-width: 1024px) {
    .detail-grid {
      grid-template-columns: 1fr;
    }

    .similar-grid {
      grid-template-columns: repeat(2, 1fr);
    }
  }

  @media (max-width: 640px) {
    .position-detail {
      padding: 16px 12px;
    }

    .position-header {
      .position-title {
        font-size: 20px;
      }
    }

    .similar-grid {
      grid-template-columns: 1fr;
    }
  }
}
</style>
