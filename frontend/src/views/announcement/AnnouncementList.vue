<template>
  <div class="announcement-list-page">
    <!-- Hero Banner -->
    <div class="hero-banner">
      <div class="hero-content">
        <h1 class="hero-title">Announcements</h1>
        <p class="hero-subtitle">Stay informed with the latest campus news, policies, and activity notifications</p>
      </div>
    </div>

    <!-- Loading State -->
    <div v-if="loading" class="loading-state">
      <el-skeleton :rows="4" animated />
      <el-skeleton :rows="4" animated class="mt-4" />
      <el-skeleton :rows="4" animated class="mt-4" />
    </div>

    <!-- Error State -->
    <div v-else-if="error" class="error-state">
      <el-result icon="error" title="Failed to load announcements" :sub-title="error">
        <template #extra>
          <el-button type="primary" @click="fetchList">Retry</el-button>
        </template>
      </el-result>
    </div>

    <!-- Empty State -->
    <div v-else-if="announcements.length === 0 && !loading" class="empty-state">
      <el-empty description="No announcements available">
        <template #image>
          <el-icon :size="80" color="#c0c4cc"><Notification /></el-icon>
        </template>
        <p class="empty-hint" v-if="activeType">No {{ typeLabel(activeType) }} announcements at the moment.</p>
        <p class="empty-hint" v-else>Check back later for new announcements and updates.</p>
      </el-empty>
    </div>

    <!-- Content -->
    <template v-else>
      <!-- Type Filter Tabs -->
      <div class="filter-section">
        <el-tabs v-model="activeType" @tab-change="handleTypeChange">
          <el-tab-pane label="All" name="" />
          <el-tab-pane label="Notice" name="notice" />
          <el-tab-pane label="Policy" name="policy" />
          <el-tab-pane label="Activity" name="activity" />
        </el-tabs>
      </div>

      <!-- Announcement List -->
      <div class="announcement-list">
        <div
          v-for="item in announcements"
          :key="item.id"
          class="announcement-card"
          @click="viewDetail(item)"
        >
          <div class="card-header">
            <div class="card-tags">
              <el-tag :type="typeTagType(item.type)" size="small" effect="plain">
                {{ typeLabel(item.type) }}
              </el-tag>
              <el-tag v-if="item.isTop" type="warning" size="small" effect="dark">Top</el-tag>
            </div>
            <span class="card-date">{{ formatDate(item.createTime) }}</span>
          </div>

          <h3 class="card-title">{{ item.title }}</h3>
          <p class="card-excerpt">{{ truncate(stripHtml(item.content), 200) }}</p>

          <div class="card-footer">
            <span class="read-more">Read more <el-icon><ArrowRight /></el-icon></span>
          </div>
        </div>
      </div>

      <!-- Pagination -->
      <div class="pagination-wrap" v-if="total > 0">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 30, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </template>

    <!-- Detail Dialog -->
    <el-dialog
      v-model="detailVisible"
      :title="detailItem?.title || 'Announcement Detail'"
      width="720px"
      top="5vh"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <template v-if="detailItem">
        <div class="detail-meta">
          <el-tag :type="typeTagType(detailItem.type)" size="small" effect="plain">
            {{ typeLabel(detailItem.type) }}
          </el-tag>
          <el-tag v-if="detailItem.isTop" type="warning" size="small" effect="dark" class="ml-2">Top</el-tag>
          <span class="detail-date">{{ formatDate(detailItem.createTime) }}</span>
        </div>
        <div class="detail-content" v-html="detailItem.content"></div>
      </template>
      <div v-else class="detail-empty">
        <el-skeleton :rows="6" animated />
      </div>

      <template #footer>
        <el-button type="primary" @click="detailVisible = false">Close</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { ArrowRight, Notification } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

import { listAnnouncements } from '@/api/announcement'

// Types
interface Announcement {
  id: number
  title: string
  content: string
  type: string
  isTop: boolean
  status: number
  attachmentUrls?: string
  createTime: string
}

// State
const loading = ref(true)
const error = ref<string | null>(null)
const announcements = ref<Announcement[]>([])

// Pagination
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// Filter
const activeType = ref('')

// Detail dialog
const detailVisible = ref(false)
const detailItem = ref<Announcement | null>(null)

// Helpers
const typeTagType = (type: string): string => {
  const map: Record<string, string> = {
    notice: 'primary',
    policy: 'success',
    activity: 'warning'
  }
  return map[type] || 'info'
}

const typeLabel = (type: string): string => {
  const map: Record<string, string> = {
    notice: 'Notice',
    policy: 'Policy',
    activity: 'Activity'
  }
  return map[type] || type
}

const formatDate = (date: string | undefined): string => {
  if (!date) return '-'
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

function truncate(text: string, maxLen: number): string {
  if (!text || text.length <= maxLen) return text || ''
  return text.slice(0, maxLen) + '...'
}

function stripHtml(html: string): string {
  if (!html) return ''
  const div = document.createElement('div')
  div.innerHTML = html
  return div.textContent || div.innerText || ''
}

// Data fetching
async function fetchList() {
  loading.value = true
  error.value = null
  try {
    const params: Record<string, any> = {
      page: currentPage.value,
      size: pageSize.value
    }
    if (activeType.value) {
      params.type = activeType.value
    }

    const res = await listAnnouncements(params)
    const data = res.data
    if (data) {
      announcements.value = data.records || data.list || data.items || []
      total.value = data.total || 0
    } else {
      announcements.value = []
      total.value = 0
    }
  } catch (err: any) {
    error.value = err?.message || 'Failed to load announcements'
    announcements.value = []
  } finally {
    loading.value = false
  }
}

// Filter handlers
function handleTypeChange() {
  currentPage.value = 1
  fetchList()
}

function handlePageChange(page: number) {
  currentPage.value = page
  fetchList()
}

function handleSizeChange(size: number) {
  pageSize.value = size
  currentPage.value = 1
  fetchList()
}

// Detail
function viewDetail(item: Announcement) {
  detailItem.value = item
  detailVisible.value = true
}

// Init
onMounted(() => {
  fetchList()
})
</script>

<style scoped lang="scss">
.announcement-list-page {
  max-width: 1000px;
  margin: 0 auto;
  padding: 24px 0;
}

/* Hero Banner */
.hero-banner {
  background: linear-gradient(135deg, #3a7bd5 0%, #00d2ff 100%);
  border-radius: 16px;
  padding: 48px 40px;
  margin-bottom: 32px;

  .hero-content {
    text-align: center;
  }

  .hero-title {
    font-size: 32px;
    font-weight: 700;
    color: #fff;
    margin: 0 0 12px 0;
  }

  .hero-subtitle {
    font-size: 16px;
    color: rgba(255, 255, 255, 0.85);
    margin: 0;
  }
}

/* Loading State */
.loading-state {
  padding: 40px 20px;

  .mt-4 {
    margin-top: 24px;
  }
}

/* Error State */
.error-state {
  display: flex;
  justify-content: center;
  padding: 60px 20px;
}

/* Empty State */
.empty-state {
  padding: 60px 20px;
  text-align: center;

  .empty-hint {
    color: #909399;
    font-size: 14px;
    margin-top: 8px;
  }
}

/* Filter Section */
.filter-section {
  margin-bottom: 24px;
  background: #fff;
  border-radius: 12px;
  padding: 0 20px;
  border: 1px solid #ebeef5;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);

  :deep(.el-tabs) {
    .el-tabs__header {
      margin: 0;
    }
    .el-tabs__nav-wrap::after {
      display: none;
    }
    .el-tabs__item {
      font-size: 15px;
      padding: 0 20px;
      height: 48px;
      line-height: 48px;
    }
  }
}

/* Announcement List */
.announcement-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.announcement-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid #ebeef5;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
    border-color: #409eff;
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;
  }

  .card-tags {
    display: flex;
    gap: 8px;
    align-items: center;
  }

  .card-date {
    font-size: 13px;
    color: #909399;
    white-space: nowrap;
  }

  .card-title {
    font-size: 18px;
    font-weight: 600;
    color: #303133;
    margin: 0 0 10px 0;
    line-height: 1.4;
  }

  .card-excerpt {
    font-size: 14px;
    color: #909399;
    margin: 0 0 16px 0;
    line-height: 1.6;
    display: -webkit-box;
    -webkit-line-clamp: 3;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }

  .card-footer {
    display: flex;
    justify-content: flex-end;
  }

  .read-more {
    display: inline-flex;
    align-items: center;
    gap: 4px;
    font-size: 14px;
    color: #409eff;
    font-weight: 500;
    transition: gap 0.2s;

    .el-icon {
      transition: transform 0.2s;
    }
  }

  &:hover .read-more .el-icon {
    transform: translateX(4px);
  }
}

/* Pagination */
.pagination-wrap {
  display: flex;
  justify-content: center;
  padding: 32px 0 16px;
}

/* Detail Dialog */
.detail-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #ebeef5;

  .ml-2 {
    margin-left: 8px;
  }

  .detail-date {
    margin-left: auto;
    font-size: 13px;
    color: #909399;
  }
}

.detail-content {
  font-size: 15px;
  color: #303133;
  line-height: 1.8;
  min-height: 100px;

  :deep(h1), :deep(h2), :deep(h3), :deep(h4) {
    margin-top: 1.2em;
    margin-bottom: 0.6em;
    color: #303133;
  }

  :deep(p) {
    margin-bottom: 1em;
  }

  :deep(ul), :deep(ol) {
    padding-left: 20px;
    margin-bottom: 1em;
  }

  :deep(blockquote) {
    border-left: 4px solid #409eff;
    padding: 8px 16px;
    margin: 12px 0;
    background: #f5f7fa;
    border-radius: 0 4px 4px 0;
    color: #606266;
  }

  :deep(img) {
    max-width: 100%;
    border-radius: 8px;
    margin: 12px 0;
  }

  :deep(a) {
    color: #409eff;
    text-decoration: none;

    &:hover {
      text-decoration: underline;
    }
  }

  :deep(pre) {
    background: #f5f7fa;
    border-radius: 8px;
    padding: 16px;
    overflow-x: auto;
    margin: 12px 0;
  }

  :deep(code) {
    background: #f5f7fa;
    padding: 2px 6px;
    border-radius: 4px;
    font-size: 14px;
    color: #e6a23c;
  }
}

.detail-empty {
  min-height: 200px;
  display: flex;
  align-items: center;
}

/* Responsive */
@media (max-width: 768px) {
  .announcement-list-page {
    padding: 16px 12px;
  }

  .hero-banner {
    padding: 32px 24px;

    .hero-title {
      font-size: 24px;
    }

    .hero-subtitle {
      font-size: 14px;
    }
  }

  .announcement-card {
    padding: 16px;

    .card-title {
      font-size: 16px;
    }
  }
}
</style>
