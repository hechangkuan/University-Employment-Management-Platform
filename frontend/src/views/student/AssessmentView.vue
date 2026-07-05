<template>
  <div class="assessment-view">
    <div class="page-header">
      <h2 class="page-title">Assessments</h2>
    </div>

    <!-- Loading State -->
    <div v-if="loading" class="loading-container">
      <el-row :gutter="20">
        <el-col v-for="n in 4" :key="n" :xs="24" :sm="12" :lg="8">
          <el-card>
            <el-skeleton :rows="4" animated />
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- Empty State -->
    <div v-else-if="assessments.length === 0" class="empty-container">
      <el-empty description="No assessments available at the moment" />
    </div>

    <!-- Assessment Cards -->
    <div v-else class="assessment-grid">
      <el-row :gutter="20">
        <el-col
          v-for="assessment in assessments"
          :key="assessment.id"
          :xs="24"
          :sm="12"
          :lg="8"
          class="grid-col"
        >
          <el-card shadow="hover" class="assessment-card">
            <div class="card-body">
              <h3 class="assessment-name">{{ assessment.name }}</h3>

              <div class="assessment-type">
                <el-tag
                  :type="typeTagType(assessment.type)"
                  size="small"
                  effect="light"
                >
                  {{ assessment.type }}
                </el-tag>
              </div>

              <p class="assessment-desc">{{ assessment.description }}</p>

              <div class="assessment-meta" v-if="assessment.duration">
                <el-icon><Timer /></el-icon>
                <span>{{ assessment.duration }} minutes</span>
              </div>
            </div>

            <div class="card-footer">
              <template v-if="assessment.status === 'not_started' || !assessment.status">
                <el-button
                  type="primary"
                  :loading="startingId === assessment.id"
                  :disabled="startingId === assessment.id"
                  @click="handleStart(assessment)"
                >
                  {{ startingId === assessment.id ? 'Starting...' : 'Start' }}
                </el-button>
              </template>

              <template v-else-if="assessment.status === 'completed'">
                <el-button type="success" @click="handleViewResult(assessment)">
                  View Result
                </el-button>
                <span class="completed-badge">Completed</span>
              </template>

              <template v-else>
                <el-button disabled>In Progress</el-button>
              </template>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- Result Dialog -->
    <el-dialog
      v-model="resultDialogVisible"
      title="Assessment Result"
      width="650px"
      top="8vh"
      destroy-on-close
    >
      <div v-if="resultLoading" class="loading-container">
        <el-skeleton :rows="5" animated />
      </div>

      <div v-else-if="resultData" class="result-content">
        <div class="result-header">
          <h3>{{ resultData.assessmentName }}</h3>
          <el-tag
            :type="resultData.passed ? 'success' : 'danger'"
            size="medium"
            effect="dark"
          >
            {{ resultData.passed ? 'PASSED' : 'NOT PASSED' }}
          </el-tag>
        </div>

        <div class="score-overview">
          <div class="total-score">
            <span class="score-value">{{ resultData.totalScore }}</span>
            <span class="score-label">Total Score</span>
          </div>
        </div>

        <!-- Radar Chart -->
        <div v-if="resultData.dimensions && resultData.dimensions.length > 0" class="chart-wrapper">
          <v-chart :option="radarOption" autoresize style="height: 360px" />
        </div>

        <!-- Dimension Scores Table -->
        <el-table
          v-if="resultData.dimensions && resultData.dimensions.length > 0"
          :data="resultData.dimensions"
          stripe
          border
          size="small"
          style="width: 100%; margin-top: 16px"
        >
          <el-table-column prop="name" label="Dimension" />
          <el-table-column prop="score" label="Score" width="100" align="center" />
          <el-table-column prop="maxScore" label="Max Score" width="100" align="center" />
          <el-table-column label="Percentage" width="120" align="center">
            <template #default="{ row }">
              <span>{{ Math.round((row.score / (row.maxScore || 100)) * 100) }}%</span>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div v-else class="empty-container">
        <el-empty description="No result data available" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Timer } from '@element-plus/icons-vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { RadarChart } from 'echarts/charts'
import {
  TooltipComponent,
  LegendComponent,
  TitleComponent
} from 'echarts/components'

import { listAssessments as getAssessmentList, startAssessment, getAssessmentResult } from '@/api/assessment'

// Register ECharts components
use([
  CanvasRenderer,
  RadarChart,
  TooltipComponent,
  LegendComponent,
  TitleComponent
])

/* ------------------------------------------------------------------ */
/*  Types                                                              */
/* ------------------------------------------------------------------ */
interface Assessment {
  id: number
  name: string
  type: string
  description: string
  duration?: number
  status?: 'not_started' | 'in_progress' | 'completed'
}

interface DimensionScore {
  name: string
  score: number
  maxScore: number
}

interface AssessmentResult {
  assessmentName: string
  totalScore: number
  passed: boolean
  dimensions: DimensionScore[]
  [key: string]: any
}

/* ------------------------------------------------------------------ */
/*  State                                                              */
/* ------------------------------------------------------------------ */
const loading = ref(true)
const assessments = ref<Assessment[]>([])
const startingId = ref<number | null>(null)

// Result dialog
const resultDialogVisible = ref(false)
const resultLoading = ref(false)
const resultData = ref<AssessmentResult | null>(null)

/* ------------------------------------------------------------------ */
/*  Computed                                                           */
/* ------------------------------------------------------------------ */
const radarOption = computed(() => {
  const dims = resultData.value?.dimensions
  if (!dims || dims.length === 0) {
    return {}
  }

  return {
    title: {
      text: 'Dimension Scores',
      left: 'center',
      textStyle: { fontSize: 14 }
    },
    tooltip: {
      trigger: 'item'
    },
    legend: {
      data: ['Your Score'],
      bottom: 0
    },
    radar: {
      indicator: dims.map((d) => ({
        name: d.name,
        max: d.maxScore || 100
      })),
      center: ['50%', '50%'],
      radius: '70%',
      splitNumber: 4,
      shape: 'polygon',
      splitArea: {
        areaStyle: {
          color: ['rgba(64, 158, 255, 0.02)', 'rgba(64, 158, 255, 0.05)']
        }
      },
      axisLine: {
        lineStyle: {
          color: 'rgba(0, 0, 0, 0.1)'
        }
      },
      splitLine: {
        lineStyle: {
          color: 'rgba(0, 0, 0, 0.1)'
        }
      }
    },
    series: [
      {
        type: 'radar',
        data: [
          {
            value: dims.map((d) => d.score),
            name: 'Your Score',
            areaStyle: {
              color: 'rgba(64, 158, 255, 0.3)'
            },
            lineStyle: {
              color: '#409eff',
              width: 2
            },
            itemStyle: {
              color: '#409eff'
            }
          }
        ]
      }
    ]
  }
})

/* ------------------------------------------------------------------ */
/*  Methods                                                            */
/* ------------------------------------------------------------------ */
const typeTagType = (
  type: string
): 'primary' | 'success' | 'warning' | 'info' | 'danger' => {
  const map: Record<string, 'primary' | 'success' | 'warning' | 'info' | 'danger'> = {
    aptitude: 'primary',
    personality: 'success',
    technical: 'warning',
    language: 'danger'
  }
  return map[type?.toLowerCase()] || 'info'
}

const fetchAssessments = async () => {
  loading.value = true
  try {
    const res = await getAssessmentList()
    assessments.value = (res.data || res) as Assessment[]
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to load assessments')
    assessments.value = []
  } finally {
    loading.value = false
  }
}

const handleStart = async (assessment: Assessment) => {
  startingId.value = assessment.id
  try {
    await startAssessment(assessment.id)
    ElMessage.success(`Assessment "${assessment.name}" started!`)
    // Update status locally
    assessment.status = 'in_progress'
    await fetchAssessments()
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to start assessment')
  } finally {
    startingId.value = null
  }
}

const handleViewResult = async (assessment: Assessment) => {
  resultDialogVisible.value = true
  resultLoading.value = true
  resultData.value = null

  try {
    const res = await getAssessmentResult(assessment.id)
    resultData.value = (res.data || res) as AssessmentResult
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to load assessment result')
    resultData.value = null
  } finally {
    resultLoading.value = false
  }
}

/* ------------------------------------------------------------------ */
/*  Lifecycle                                                          */
/* ------------------------------------------------------------------ */
onMounted(() => {
  fetchAssessments()
})
</script>

<style scoped>
.assessment-view {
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

/* Loading */
.loading-container {
  padding: 20px 0;
}

/* Empty */
.empty-container {
  padding: 60px 0;
  display: flex;
  justify-content: center;
}

/* Assessment Grid */
.assessment-grid {
  min-height: 300px;
}

.grid-col {
  margin-bottom: 20px;
}

.assessment-card {
  border-radius: 12px;
  transition: transform 0.2s, box-shadow 0.2s;
  display: flex;
  flex-direction: column;
  height: 100%;
}

.assessment-card:hover {
  transform: translateY(-2px);
}

.card-body {
  flex: 1;
}

.assessment-name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
}

.assessment-type {
  margin-bottom: 12px;
}

.assessment-desc {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  margin: 0 0 12px 0;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.assessment-meta {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #909399;
  margin-bottom: 8px;
}

.card-footer {
  display: flex;
  align-items: center;
  gap: 12px;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

.completed-badge {
  font-size: 12px;
  color: #67c23a;
}

/* Result Dialog */
.result-content {
  padding: 8px 0;
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.result-header h3 {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.score-overview {
  text-align: center;
  margin-bottom: 24px;
}

.total-score {
  display: inline-flex;
  flex-direction: column;
  align-items: center;
}

.score-value {
  font-size: 48px;
  font-weight: 700;
  color: #409eff;
  line-height: 1;
}

.score-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.chart-wrapper {
  background: #fafafa;
  border-radius: 8px;
  padding: 8px;
}
</style>
