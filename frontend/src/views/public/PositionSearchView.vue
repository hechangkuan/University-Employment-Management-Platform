<template>
  <div class="position-search" v-loading="loading">
    <!-- Search Bar -->
    <div class="search-bar">
      <el-input
        v-model="searchParams.keyword"
        placeholder="Search positions, keywords, company name..."
        class="search-input"
        clearable
        @keyup.enter="handleSearch"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      <el-button type="primary" size="large" @click="handleSearch">
        <el-icon class="mr-4"><Search /></el-icon>
        Search
      </el-button>
    </div>

    <!-- Filter Panel -->
    <div class="filter-panel page-card">
      <el-form :model="searchParams" label-width="80px" class="filter-form">
        <el-row :gutter="16">
          <el-col :xs="24" :sm="12" :md="8" :lg="6">
            <el-form-item label="Category">
              <el-select v-model="searchParams.categoryId" placeholder="All categories" clearable class="w-full">
                <el-option
                  v-for="cat in categories"
                  :key="cat.value"
                  :label="cat.label"
                  :value="cat.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12" :md="8" :lg="6">
            <el-form-item label="Type">
              <el-select v-model="searchParams.type" placeholder="All types" clearable class="w-full">
                <el-option label="Full-time" value="full_time" />
                <el-option label="Internship" value="intern" />
                <el-option label="Part-time" value="part_time" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12" :md="8" :lg="6">
            <el-form-item label="City">
              <el-input v-model="searchParams.city" placeholder="City" clearable />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12" :md="8" :lg="6">
            <el-form-item label="Degree">
              <el-select v-model="searchParams.degree" placeholder="All degrees" clearable class="w-full">
                <el-option label="High School" value="high_school" />
                <el-option label="Associate" value="associate" />
                <el-option label="Bachelor" value="bachelor" />
                <el-option label="Master" value="master" />
                <el-option label="PhD" value="phd" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12" :md="8" :lg="6">
            <el-form-item label="Salary Min">
              <el-input v-model.number="searchParams.salaryMin" placeholder="Min" type="number" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12" :md="8" :lg="6">
            <el-form-item label="Salary Max">
              <el-input v-model.number="searchParams.salaryMax" placeholder="Max" type="number" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12" :md="8" :lg="6" class="filter-actions">
            <el-form-item label-width="0">
              <el-button type="primary" @click="handleSearch">Filter</el-button>
              <el-button @click="handleReset">Reset</el-button>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </div>

    <!-- Result Stats -->
    <div class="result-stats flex-between">
      <span class="text-secondary">
        Found <strong class="text-primary">{{ total }}</strong> positions
      </span>
      <div class="view-options flex items-center gap-8">
        <el-radio-group v-model="viewMode" size="small">
          <el-radio-button value="card">
            <el-icon><Grid /></el-icon>
          </el-radio-button>
          <el-radio-button value="list">
            <el-icon><List /></el-icon>
          </el-radio-button>
        </el-radio-group>
      </div>
    </div>

    <!-- Position List -->
    <div v-if="positions.length > 0" class="position-list" :class="viewMode">
      <el-card
        v-for="pos in positions"
        :key="pos.id"
        class="position-card"
        shadow="hover"
        @click="goToDetail(pos.id)"
      >
        <div class="card-content">
          <div class="card-main">
            <div class="card-header flex-between">
              <h3 class="position-title">{{ pos.title }}</h3>
              <div v-if="authStore.isStudent" class="bookmark-wrapper" @click.stop>
                <el-tooltip
                  :content="isBookmarked(pos.id) ? 'Remove bookmark' : 'Add bookmark'"
                  placement="top"
                >
                  <el-icon
                    :class="['bookmark-icon', { 'is-bookmarked': isBookmarked(pos.id) }]"
                    @click="toggleBookmark(pos)"
                  >
                    <Star v-if="isBookmarked(pos.id)" />
                    <StarFilled v-else />
                  </el-icon>
                </el-tooltip>
              </div>
            </div>
            <div class="company-name text-secondary">
              <el-icon><OfficeBuilding /></el-icon>
              {{ pos.companyName || pos.enterpriseName }}
            </div>
            <div class="position-info flex gap-16">
              <span class="salary-range">
                <el-icon><Money /></el-icon>
                {{ formatSalary(pos.salaryMin, pos.salaryMax) }}
              </span>
              <span class="city-info">
                <el-icon><Location /></el-icon>
                {{ pos.city }}
              </span>
              <span class="publish-date text-secondary">
                <el-icon><Clock /></el-icon>
                {{ formatDate(pos.publishDate || pos.createdAt) }}
              </span>
            </div>
            <div v-if="pos.tags && pos.tags.length > 0" class="tags-section">
              <el-tag
                v-for="tag in pos.tags"
                :key="tag"
                size="small"
                :type="tagType(tag)"
                class="tag-item"
              >
                {{ tag }}
              </el-tag>
            </div>
          </div>
        </div>
      </el-card>
    </div>

    <!-- Empty State -->
    <el-empty v-else-if="!loading" description="No positions found">
      <template #image>
        <el-icon class="empty-icon" :size="80"><Search /></el-icon>
      </template>
      <el-button type="primary" @click="handleReset">Reset Filters</el-button>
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
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import {
  searchPositions,
  bookmarkPosition,
  unbookmarkPosition,
  getBookmarks
} from '@/api/position'
import { getColleges } from '@/api/common'
import {
  Search,
  Star,
  StarFilled,
  OfficeBuilding,
  Money,
  Location,
  Clock,
  Grid,
  List
} from '@element-plus/icons-vue'
import type { ElMessage } from 'element-plus'

/* ─── Types ─────────────────────────────────────────── */
interface PositionItem {
  id: number
  title: string
  companyName?: string
  enterpriseName?: string
  salaryMin?: number
  salaryMax?: number
  city?: string
  category?: string
  categoryId?: number
  type?: string
  degree?: string
  tags?: string[]
  publishDate?: string
  createdAt?: string
}

interface SearchParams {
  keyword: string
  categoryId: number | undefined
  type: string
  city: string
  salaryMin: number | undefined
  salaryMax: number | undefined
  degree: string
}

interface CategoryOption {
  value: number
  label: string
}

/* ─── Stores ────────────────────────────────────────── */
const authStore = useAuthStore()
const router = useRouter()
const route = useRoute()

/* ─── Loading & Data ────────────────────────────────── */
const loading = ref(false)
const positions = ref<PositionItem[]>([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const viewMode = ref<'card' | 'list'>('card')
const categories = ref<CategoryOption[]>([])
const bookmarkedIds = ref<Set<number>>(new Set())

/* ─── Search Params ─────────────────────────────────── */
const DEFAULT_PARAMS: SearchParams = {
  keyword: '',
  categoryId: undefined,
  type: '',
  city: '',
  salaryMin: undefined,
  salaryMax: undefined,
  degree: ''
}

const searchParams = reactive<SearchParams>({ ...DEFAULT_PARAMS })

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

function tagType(_tag: string): 'success' | 'warning' | 'info' | 'primary' | 'danger' {
  const types: Array<'success' | 'warning' | 'info' | 'primary' | 'danger'> = [
    'success', 'warning', 'info', 'primary', 'danger'
  ]
  return types[Math.floor(Math.random() * types.length)]
}

function isBookmarked(id: number): boolean {
  return bookmarkedIds.value.has(id)
}

/* ─── API ────────────────────────────────────────────── */
async function loadPositions() {
  loading.value = true
  try {
    const params: Record<string, any> = {
      page: currentPage.value,
      pageSize: pageSize.value
    }
    if (searchParams.keyword) params.keyword = searchParams.keyword
    if (searchParams.categoryId) params.categoryId = searchParams.categoryId
    if (searchParams.type) params.type = searchParams.type
    if (searchParams.city) params.city = searchParams.city
    if (searchParams.salaryMin) params.salaryMin = searchParams.salaryMin
    if (searchParams.salaryMax) params.salaryMax = searchParams.salaryMax
    if (searchParams.degree) params.degree = searchParams.degree

    const res = await searchPositions(params)
    const data = res.data || res
    positions.value = data.records || data.list || data.items || data || []
    total.value = data.total || 0
  } catch {
    positions.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

async function loadCategories() {
  try {
    const res = await getColleges()
    // Use colleges as category options for now, or try a dedicated category endpoint
    const data = res.data || res
    if (Array.isArray(data)) {
      categories.value = data.map((item: any) => ({
        value: item.id || item.collegeId,
        label: item.name || item.collegeName
      }))
    }
  } catch {
    categories.value = []
  }
}

async function loadBookmarks() {
  if (!authStore.isStudent) return
  try {
    const res = await getBookmarks()
    const data = res.data || res
    const list = Array.isArray(data) ? data : data.records || data.list || []
    bookmarkedIds.value = new Set(list.map((b: any) => b.positionId || b.id))
  } catch {
    bookmarkedIds.value = new Set()
  }
}

async function toggleBookmark(pos: PositionItem) {
  if (!authStore.isLoggedIn) {
    const { ElMessage } = await import('element-plus')
    ElMessage.warning('Please log in to bookmark positions')
    return
  }
  try {
    if (isBookmarked(pos.id)) {
      await unbookmarkPosition(pos.id)
      bookmarkedIds.value.delete(pos.id)
    } else {
      await bookmarkPosition(pos.id)
      bookmarkedIds.value.add(pos.id)
    }
    // Refresh bookmark list
    await loadBookmarks()
  } catch {
    const { ElMessage } = await import('element-plus')
    ElMessage.error('Operation failed, please try again')
  }
}

/* ─── Event Handlers ────────────────────────────────── */
function handleSearch() {
  currentPage.value = 1
  loadPositions()
}

function handleReset() {
  Object.assign(searchParams, DEFAULT_PARAMS)
  currentPage.value = 1
  loadPositions()
}

function onPageChange(page: number) {
  currentPage.value = page
  loadPositions()
}

function onSizeChange(size: number) {
  pageSize.value = size
  currentPage.value = 1
  loadPositions()
}

function goToDetail(id: number) {
  router.push(`/positions/${id}`)
}

/* ─── Watch route query for external navigation ─────── */
watch(
  () => route.query,
  (query) => {
    if (query.keyword) searchParams.keyword = query.keyword as string
    if (query.categoryId) searchParams.categoryId = Number(query.categoryId)
    if (query.type) searchParams.type = query.type as string
    if (query.city) searchParams.city = query.city as string
    if (query.degree) searchParams.degree = query.degree as string
    if (query.page) currentPage.value = Number(query.page)
    loadPositions()
  }
)

/* ─── Lifecycle ─────────────────────────────────────── */
onMounted(() => {
  loadCategories()
  loadBookmarks()

  // Sync initial route query to params
  if (route.query.keyword) searchParams.keyword = route.query.keyword as string
  if (route.query.categoryId) searchParams.categoryId = Number(route.query.categoryId)
  if (route.query.type) searchParams.type = route.query.type as string
  if (route.query.city) searchParams.city = route.query.city as string
  if (route.query.degree) searchParams.degree = route.query.degree as string
  if (route.query.page) currentPage.value = Number(route.query.page)

  loadPositions()
})
</script>

<style scoped lang="scss">
.position-search {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px 16px;
  min-height: 60vh;

  .search-bar {
    display: flex;
    gap: 12px;
    margin-bottom: 20px;

    .search-input {
      flex: 1;
      max-width: 600px;
      :deep(.el-input__wrapper) {
        border-radius: 8px;
      }
    }

    .el-button {
      border-radius: 8px;
    }
  }

  .filter-panel {
    margin-bottom: 20px;

    .filter-form {
      .filter-actions {
        display: flex;
        align-items: flex-start;
        padding-top: 4px;
      }
    }

    :deep(.el-form-item) {
      margin-bottom: 0;
    }
  }

  .result-stats {
    margin-bottom: 16px;
    padding: 0 4px;
  }

  .position-list {
    display: flex;
    flex-direction: column;
    gap: 12px;

    &.card {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(360px, 1fr));
      gap: 16px;
    }
  }

  .position-card {
    cursor: pointer;
    border-radius: 8px;
    transition: all 0.25s ease;

    &:hover {
      transform: translateY(-2px);
    }

    :deep(.el-card__body) {
      padding: 20px;
    }

    .card-content {
      .card-header {
        margin-bottom: 8px;

        .position-title {
          font-size: 16px;
          font-weight: 600;
          color: var(--text-primary);
          margin: 0;
          flex: 1;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }

        .bookmark-wrapper {
          flex-shrink: 0;
          margin-left: 8px;

          .bookmark-icon {
            font-size: 20px;
            color: var(--text-disabled);
            cursor: pointer;
            transition: color 0.2s, transform 0.2s;

            &:hover {
              color: var(--warning-color);
              transform: scale(1.15);
            }

            &.is-bookmarked {
              color: var(--warning-color);
            }
          }
        }
      }

      .company-name {
        font-size: 13px;
        margin-bottom: 12px;
        display: flex;
        align-items: center;
        gap: 4px;

        .el-icon {
          font-size: 14px;
        }
      }

      .position-info {
        font-size: 13px;
        flex-wrap: wrap;
        row-gap: 8px;

        .salary-range {
          color: var(--danger-color);
          font-weight: 600;
          display: flex;
          align-items: center;
          gap: 4px;
        }

        .city-info,
        .publish-date {
          display: flex;
          align-items: center;
          gap: 4px;
        }
      }

      .tags-section {
        margin-top: 12px;
        display: flex;
        flex-wrap: wrap;
        gap: 6px;

        .tag-item {
          border-radius: 4px;
        }
      }
    }
  }

  .pagination-wrapper {
    margin-top: 32px;
    padding: 16px 0;
  }

  .empty-icon {
    color: var(--text-disabled);
  }
}

/* ── Responsive ─────────── */
@media (max-width: 768px) {
  .position-search {
    padding: 16px 12px;

    .search-bar {
      flex-direction: column;

      .search-input {
        max-width: 100%;
      }
    }

    .position-list.card {
      grid-template-columns: 1fr;
    }
  }
}
</style>
