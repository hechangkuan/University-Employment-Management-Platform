<template>
  <div class="announcement-manage">
    <!-- Header -->
    <div class="page-header">
      <h2 class="page-title">Announcement Management</h2>
      <el-button type="primary" @click="openCreateDialog">
        <el-icon><Plus /></el-icon>
        Create Announcement
      </el-button>
    </div>

    <!-- Filter Bar -->
    <el-card class="filter-card" shadow="never">
      <el-form :inline="true" :model="filters" label-width="auto">
        <el-form-item label="Type">
          <el-select v-model="filters.type" placeholder="All Types" clearable style="width: 160px">
            <el-option label="Notice" value="notice" />
            <el-option label="Policy" value="policy" />
            <el-option label="Activity" value="activity" />
          </el-select>
        </el-form-item>
        <el-form-item label="Status">
          <el-select v-model="filters.status" placeholder="All Statuses" clearable style="width: 160px">
            <el-option label="Draft" value="draft" />
            <el-option label="Published" value="published" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">Search</el-button>
          <el-button @click="handleReset">Reset</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- Table -->
    <el-card class="table-card" shadow="never">
      <el-table
        :data="announcementList"
        stripe
        style="width: 100%"
        v-loading="loading"
        empty-text=" "
      >
        <el-table-column prop="title" label="Title" min-width="220" show-overflow-tooltip />
        <el-table-column label="Type" width="110">
          <template #default="{ row }">
            <el-tag :type="typeTagType(row.type)" effect="plain">
              {{ typeLabel(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="Status" width="110">
          <template #default="{ row }">
            <el-tag :type="row.status === 'published' ? 'success' : 'info'" size="small">
              {{ row.status === 'published' ? 'Published' : 'Draft' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="Top" width="80" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.isTop" type="warning" size="small">Top</el-tag>
            <span v-else class="no-top">-</span>
          </template>
        </el-table-column>
        <el-table-column label="Created Date" width="180">
          <template #default="{ row }">
            <span>{{ formatDate(row.createdDate || row.createdAt) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="Actions" width="250" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link @click="openEditDialog(row)">
              Edit
            </el-button>
            <el-button
              size="small"
              :type="row.isTop ? 'warning' : 'default'"
              link
              :loading="togglingTopId === row.id"
              @click="handleToggleTop(row)"
            >
              {{ row.isTop ? 'Unpin' : 'Pin Top' }}
            </el-button>
            <el-button
              v-if="row.status === 'published'"
              size="small"
              type="danger"
              link
              :loading="offliningId === row.id"
              @click="handleOffline(row)"
            >
              Offline
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- Empty State -->
      <el-empty v-if="!loading && announcementList.length === 0" description="No announcements found" />

      <!-- Pagination -->
      <div class="pagination-wrap" v-if="total > 0">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next, jumper"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- Create / Edit Dialog -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEditing ? 'Edit Announcement' : 'Create Announcement'"
      width="680px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
        label-position="top"
        v-loading="dialogLoading"
      >
        <el-form-item label="Title" prop="title">
          <el-input
            v-model="form.title"
            placeholder="Enter announcement title"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="Type" prop="type">
          <el-select v-model="form.type" placeholder="Select type" style="width: 100%">
            <el-option label="Notice" value="notice" />
            <el-option label="Policy" value="policy" />
            <el-option label="Activity" value="activity" />
          </el-select>
        </el-form-item>

        <el-form-item label="Content" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="8"
            placeholder="Enter announcement content"
            maxlength="5000"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="Status" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio value="draft">Draft</el-radio>
            <el-radio value="published">Published</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">Cancel</el-button>
        <el-button type="primary" :loading="dialogSubmitting" @click="handleDialogSubmit">
          {{ dialogSubmitting ? 'Saving...' : isEditing ? 'Update' : 'Create' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'
import dayjs from 'dayjs'

import {
  listAnnouncements as getAnnouncementList,
  createAnnouncement,
  updateAnnouncement,
  toggleTop as toggleAnnouncementTop,
  offlineAnnouncement
} from '@/api/admin'

// Types
interface Announcement {
  id: number
  title: string
  type: string
  content: string
  status: string
  isTop: boolean
  createdDate?: string
  createdAt?: string
}

interface AnnouncementForm {
  title: string
  type: string
  content: string
  status: string
}

// State
const loading = ref(false)
const announcementList = ref<Announcement[]>([])

// Pagination
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// Filters
const filters = reactive({
  type: '',
  status: ''
})

// Dialog state
const dialogVisible = ref(false)
const isEditing = ref(false)
const editingId = ref<number | null>(null)
const dialogLoading = ref(false)
const dialogSubmitting = ref(false)
const formRef = ref<FormInstance>()

// Action loading states
const togglingTopId = ref<number | null>(null)
const offliningId = ref<number | null>(null)

// Form data
const form = reactive<AnnouncementForm>({
  title: '',
  type: '',
  content: '',
  status: 'draft'
})

// Validation rules
const rules: FormRules<AnnouncementForm> = {
  title: [
    { required: true, message: 'Please enter the announcement title', trigger: 'blur' },
    { min: 2, max: 200, message: 'Title must be 2-200 characters', trigger: 'blur' }
  ],
  type: [
    { required: true, message: 'Please select a type', trigger: 'change' }
  ],
  content: [
    { required: true, message: 'Please enter the announcement content', trigger: 'blur' },
    { min: 10, max: 5000, message: 'Content must be 10-5000 characters', trigger: 'blur' }
  ],
  status: [
    { required: true, message: 'Please select a status', trigger: 'change' }
  ]
}

// Helpers
const formatDate = (date: string | undefined): string => {
  if (!date) return '-'
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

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

// Data fetching
const fetchList = async () => {
  loading.value = true
  try {
    const params: Record<string, any> = {
      page: currentPage.value,
      pageSize: pageSize.value
    }
    if (filters.type) params.type = filters.type
    if (filters.status) params.status = filters.status

    const res = await getAnnouncementList(params)
    const data = res.data || res
    announcementList.value = data.list || data.records || data.items || data
    total.value = data.total || data.count || data.totalCount || (Array.isArray(data) ? data.length : 0)
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to load announcements')
    announcementList.value = []
  } finally {
    loading.value = false
  }
}

// Filter handlers
const handleSearch = () => {
  currentPage.value = 1
  fetchList()
}

const handleReset = () => {
  filters.type = ''
  filters.status = ''
  currentPage.value = 1
  fetchList()
}

const handlePageChange = (page: number) => {
  currentPage.value = page
  fetchList()
}

// Dialog open / close
const resetForm = () => {
  form.title = ''
  form.type = ''
  form.content = ''
  form.status = 'draft'
}

const openCreateDialog = () => {
  isEditing.value = false
  editingId.value = null
  resetForm()
  dialogVisible.value = true
}

const openEditDialog = (row: Announcement) => {
  isEditing.value = true
  editingId.value = row.id
  form.title = row.title
  form.type = row.type
  form.content = row.content
  form.status = row.status
  dialogVisible.value = true
}

// Dialog submit
const handleDialogSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  dialogSubmitting.value = true
  try {
    if (isEditing.value && editingId.value) {
      await updateAnnouncement(editingId.value, {
        title: form.title,
        type: form.type,
        content: form.content,
        status: form.status
      })
      ElMessage.success('Announcement updated successfully')
    } else {
      await createAnnouncement({
        title: form.title,
        type: form.type,
        content: form.content,
        status: form.status
      })
      ElMessage.success('Announcement created successfully')
    }
    dialogVisible.value = false
    fetchList()
  } catch (err: any) {
    ElMessage.error(err?.message || `Failed to ${isEditing.value ? 'update' : 'create'} announcement`)
  } finally {
    dialogSubmitting.value = false
  }
}

// Actions
const handleToggleTop = async (row: Announcement) => {
  togglingTopId.value = row.id
  try {
    await toggleAnnouncementTop(row.id)
    ElMessage.success(row.isTop ? 'Announcement unpinned' : 'Announcement pinned to top')
    row.isTop = !row.isTop
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to toggle top status')
  } finally {
    togglingTopId.value = null
  }
}

const handleOffline = async (row: Announcement) => {
  try {
    await ElMessageBox.confirm(
      `Are you sure you want to take "${row.title}" offline?`,
      'Confirm',
      { confirmButtonText: 'Yes', cancelButtonText: 'Cancel', type: 'warning' }
    )
  } catch {
    return
  }

  offliningId.value = row.id
  try {
    await offlineAnnouncement(row.id)
    ElMessage.success('Announcement taken offline')
    row.status = 'draft'
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to take announcement offline')
  } finally {
    offliningId.value = null
  }
}

// Init
onMounted(() => {
  fetchList()
})
</script>

<style scoped>
.announcement-manage {
  padding: 24px;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
}

.page-title {
  font-size: 22px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.filter-card {
  margin-bottom: 16px;
  border-radius: 8px;
}

.table-card {
  border-radius: 8px;
  min-height: 300px;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  padding: 20px 0 4px;
}

.no-top {
  color: #c0c4cc;
}
</style>
