<template>
  <div class="offer-view">
    <div class="page-header">
      <h2 class="page-title">My Offers</h2>
      <el-button
        v-if="pendingOffers.length >= 2"
        type="warning"
        :icon="Rank"
        @click="compareDialogVisible = true"
      >
        Rank Offers ({{ pendingOffers.length }})
      </el-button>
    </div>

    <el-tabs v-model="activeTab" class="offer-tabs" @tab-change="handleTabChange">
      <el-tab-pane label="All" name="all" />
      <el-tab-pane label="Pending" name="pending" />
      <el-tab-pane label="Accepted" name="accepted" />
      <el-tab-pane label="Rejected" name="rejected" />
    </el-tabs>

    <!-- Loading State -->
    <div v-if="loading" class="loading-container">
      <el-skeleton :rows="3" animated />
      <el-skeleton :rows="3" animated style="margin-top: 16px" />
      <el-skeleton :rows="3" animated style="margin-top: 16px" />
    </div>

    <!-- Empty State -->
    <div v-else-if="filteredOffers.length === 0" class="empty-container">
      <el-empty :description="emptyText">
        <template #image>
          <svg-icon name="no-offers" />
        </template>
      </el-empty>
    </div>

    <!-- Offer Cards -->
    <div v-else class="offer-list">
      <el-card
        v-for="offer in filteredOffers"
        :key="offer.id"
        class="offer-card"
        shadow="hover"
      >
        <div class="offer-card-body">
          <div class="offer-main">
            <el-avatar :size="56" class="company-logo">
              <el-image
                v-if="offer.companyLogo"
                :src="offer.companyLogo"
                fit="cover"
                style="width: 56px; height: 56px"
              >
                <template #error>
                  <div class="logo-placeholder">{{ offer.companyName.charAt(0) }}</div>
                </template>
              </el-image>
              <div v-else class="logo-placeholder">{{ offer.companyName.charAt(0) }}</div>
            </el-avatar>

            <div class="offer-info">
              <h3 class="position-title">{{ offer.positionTitle }}</h3>
              <p class="company-name">{{ offer.companyName }}</p>
              <div class="offer-meta">
                <span class="salary-text">${{ offer.salary.toLocaleString() }}</span>
                <span class="meta-divider">|</span>
                <span class="location-text">{{ offer.location }}</span>
              </div>
            </div>
          </div>

          <div class="offer-side">
            <el-tag
              :type="statusTagType(offer.status)"
              size="small"
              effect="dark"
            >
              {{ offer.status }}
            </el-tag>
            <p v-if="offer.expiryDate" class="expiry-countdown">
              <el-icon><Timer /></el-icon>
              {{ daysRemaining(offer.expiryDate) }}
            </p>
          </div>
        </div>

        <div v-if="offer.status === 'pending'" class="offer-actions">
          <el-button type="success" size="small" @click="handleAccept(offer)">
            Accept
          </el-button>
          <el-button type="danger" size="small" @click="handleReject(offer)">
            Reject
          </el-button>
        </div>
      </el-card>
    </div>

    <!-- Rank Dialog -->
    <el-dialog
      v-model="compareDialogVisible"
      title="Rank Offers"
      width="900px"
      top="5vh"
      destroy-on-close
    >
      <el-table
        v-if="pendingOffers.length > 0"
        :data="compareTableData"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column label="Item" prop="item" width="120" align="center" />
        <el-table-column
          v-for="offer in pendingOffers"
          :key="offer.id"
          :label="offer.companyName"
          align="center"
        >
          <template #default="{ row }">
            <template v-if="row.item === 'Salary'">
              <span class="salary-highlight">${{ offer.salary.toLocaleString() }}</span>
            </template>
            <template v-else-if="row.item === 'Location'">
              {{ offer.location }}
            </template>
            <template v-else-if="row.item === 'Benefits'">
              <span v-if="offer.benefits && offer.benefits.length > 0">
                <el-tag
                  v-for="benefit in offer.benefits"
                  :key="benefit"
                  size="small"
                  style="margin: 2px"
                >
                  {{ benefit }}
                </el-tag>
              </span>
              <span v-else class="no-data">--</span>
            </template>
            <template v-else-if="row.item === 'Position'">
              {{ offer.positionTitle }}
            </template>
            <template v-else-if="row.item === 'Status'">
              <el-tag :type="statusTagType(offer.status)" size="small" effect="dark">
                {{ offer.status }}
              </el-tag>
            </template>
            <template v-else>
              {{ customFieldValue(offer, row.item) }}
            </template>
          </template>
        </el-table-column>
      </el-table>
      <div v-else class="empty-container">
        <el-empty description="No pending offers to compare" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Timer, Rank } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

import { listStudentOffers as getOfferList, acceptOffer, rejectOffer } from '@/api/offer'

/* ------------------------------------------------------------------ */
/*  Types                                                              */
/* ------------------------------------------------------------------ */
interface Offer {
  id: number
  companyName: string
  companyLogo?: string
  positionTitle: string
  salary: number
  location: string
  status: 'pending' | 'accepted' | 'rejected'
  expiryDate?: string
  benefits?: string[]
  [key: string]: any
}

/* ------------------------------------------------------------------ */
/*  Reactive state                                                     */
/* ------------------------------------------------------------------ */
const loading = ref(true)
const offers = ref<Offer[]>([])
const activeTab = ref<string>('all')
const compareDialogVisible = ref(false)

/* ------------------------------------------------------------------ */
/*  Computed                                                           */
/* ------------------------------------------------------------------ */
const filteredOffers = computed(() => {
  if (activeTab.value === 'all') return offers.value
  return offers.value.filter((o) => o.status === activeTab.value)
})

const pendingOffers = computed(() =>
  offers.value.filter((o) => o.status === 'pending')
)

const emptyText = computed(() => {
  const map: Record<string, string> = {
    all: 'No offers yet',
    pending: 'No pending offers',
    accepted: 'No accepted offers',
    rejected: 'No rejected offers'
  }
  return map[activeTab.value] || 'No offers'
})

const compareTableData = computed(() => {
  const items = ['Position', 'Salary', 'Location', 'Benefits', 'Status']
  return items.map((item) => ({ item }))
})

/* ------------------------------------------------------------------ */
/*  Methods                                                            */
/* ------------------------------------------------------------------ */
const statusTagType = (
  status: string
): 'warning' | 'success' | 'danger' | 'info' => {
  const map: Record<string, 'warning' | 'success' | 'danger' | 'info'> = {
    pending: 'warning',
    accepted: 'success',
    rejected: 'danger'
  }
  return map[status] || 'info'
}

const daysRemaining = (dateStr: string): string => {
  const diff = dayjs(dateStr).diff(dayjs(), 'day')
  if (diff < 0) return 'Expired'
  if (diff === 0) return 'Expires today'
  return `${diff} days remaining`
}

const customFieldValue = (offer: Offer, field: string): string | number => {
  if (field === 'Item') return ''
  return (offer as any)[field] ?? '--'
}

const fetchOffers = async () => {
  loading.value = true
  try {
    const res = await getOfferList()
    offers.value = (res.data || res) as Offer[]
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to load offers')
    offers.value = []
  } finally {
    loading.value = false
  }
}

const handleTabChange = () => {
  // tabs are already reactive via filteredOffers
}

const handleAccept = async (offer: Offer) => {
  try {
    await ElMessageBox.confirm(
      `Are you sure you want to accept the offer from ${offer.companyName}?`,
      'Accept Offer',
      {
        confirmButtonText: 'Accept',
        cancelButtonText: 'Cancel',
        type: 'success'
      }
    )
    await acceptOffer(offer.id)
    ElMessage.success(`You have accepted the offer from ${offer.companyName}!`)
    await fetchOffers()
  } catch (err: any) {
    if (err !== 'cancel') {
      ElMessage.error(err?.message || 'Failed to accept offer')
    }
  }
}

const handleReject = async (offer: Offer) => {
  try {
    await ElMessageBox.confirm(
      `Are you sure you want to reject the offer from ${offer.companyName}?`,
      'Reject Offer',
      {
        confirmButtonText: 'Reject',
        cancelButtonText: 'Cancel',
        type: 'warning'
      }
    )
    await rejectOffer(offer.id)
    ElMessage.success(`You have rejected the offer from ${offer.companyName}`)
    await fetchOffers()
  } catch (err: any) {
    if (err !== 'cancel') {
      ElMessage.error(err?.message || 'Failed to reject offer')
    }
  }
}

/* ------------------------------------------------------------------ */
/*  Lifecycle                                                          */
/* ------------------------------------------------------------------ */
onMounted(() => {
  fetchOffers()
})
</script>

<style scoped>
.offer-view {
  max-width: 960px;
  margin: 0 auto;
  padding: 24px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.page-title {
  font-size: 22px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.offer-tabs {
  margin-bottom: 20px;
}

/* Loading */
.loading-container {
  padding: 40px 0;
}

.loading-container .el-skeleton {
  padding: 16px 0;
}

/* Empty */
.empty-container {
  padding: 60px 0;
  display: flex;
  justify-content: center;
}

/* Card */
.offer-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.offer-card {
  border-radius: 12px;
  transition: box-shadow 0.2s;
}

.offer-card-body {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.offer-main {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  flex: 1;
}

.company-logo {
  flex-shrink: 0;
  background: #f0f2f5;
}

.logo-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  font-weight: 700;
  color: #409eff;
  background: #ecf5ff;
  border-radius: 50%;
}

.offer-info {
  flex: 1;
  min-width: 0;
}

.position-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 4px 0;
}

.company-name {
  font-size: 14px;
  color: #606266;
  margin: 0 0 8px 0;
}

.offer-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
}

.salary-text {
  color: #e6a23c;
  font-weight: 700;
  font-size: 16px;
}

.meta-divider {
  color: #dcdfe6;
}

.location-text {
  color: #909399;
}

.offer-side {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 8px;
  flex-shrink: 0;
  margin-left: 16px;
}

.expiry-countdown {
  font-size: 12px;
  color: #909399;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 4px;
  white-space: nowrap;
}

.offer-actions {
  display: flex;
  gap: 8px;
  margin-top: 16px;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

/* Rank dialog */
.salary-highlight {
  color: #e6a23c;
  font-weight: 700;
}

.no-data {
  color: #c0c4cc;
}
</style>
