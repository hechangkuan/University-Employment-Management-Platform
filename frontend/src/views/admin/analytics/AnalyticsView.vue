<template>
  <div class="analytics-page">
    <!-- Header -->
    <div class="page-header">
      <h2 class="page-title">Data Analytics</h2>
      <el-button type="success" :loading="generatingReport" @click="handleGenerateReport">
        <el-icon><Document /></el-icon>
        Generate Annual Report
      </el-button>
    </div>

    <!-- Tabs -->
    <el-tabs v-model="activeTab" type="border-card" @tab-change="handleTabChange">
      <!-- Employment Rate Tab -->
      <el-tab-pane label="Employment Rate" name="employmentRate">
        <div class="tab-content" v-loading="employmentLoading">
          <div class="filter-bar">
            <el-form :inline="true">
              <el-form-item label="College">
                <el-select
                  v-model="employmentCollege"
                  placeholder="Select college"
                  clearable
                  style="width: 220px"
                  @change="fetchEmploymentRate"
                >
                  <el-option
                    v-for="college in collegeList"
                    :key="college"
                    :label="college"
                    :value="college"
                  />
                </el-select>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleExport('employment-rate')">Export</el-button>
              </el-form-item>
            </el-form>
          </div>

          <el-row :gutter="16">
            <el-col :span="24">
              <el-card shadow="never" class="chart-card">
                <template #header><span>Employment Rate by College</span></template>
                <div class="chart-container" ref="employmentChartRef">
                  <VChart v-if="!employmentLoading && employmentChartOption" :option="employmentChartOption" autoresize />
                  <el-empty v-if="!employmentLoading && !employmentChartOption" description="No employment rate data" />
                </div>
              </el-card>
            </el-col>
          </el-row>

          <el-card shadow="never" class="data-table-card" v-if="employmentTableData.length > 0">
            <template #header><span>Data Details</span></template>
            <el-table :data="employmentTableData" stripe size="small">
              <el-table-column prop="college" label="College" min-width="180" />
              <el-table-column prop="totalStudents" label="Total Students" width="140" align="center" />
              <el-table-column prop="employedStudents" label="Employed Students" width="150" align="center" />
              <el-table-column prop="employmentRate" label="Employment Rate" width="140" align="center">
                <template #default="{ row }">
                  <span>{{ formatPercent(row.employmentRate) }}</span>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </div>
      </el-tab-pane>

      <!-- Salary Distribution Tab -->
      <el-tab-pane label="Salary Distribution" name="salary">
        <div class="tab-content" v-loading="salaryLoading">
          <div class="filter-bar">
            <el-form :inline="true">
              <el-form-item label="Major">
                <el-select
                  v-model="salaryMajor"
                  placeholder="Select major"
                  clearable
                  style="width: 220px"
                  @change="fetchSalaryDistribution"
                >
                  <el-option
                    v-for="major in majorList"
                    :key="major"
                    :label="major"
                    :value="major"
                  />
                </el-select>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleExport('salary-distribution')">Export</el-button>
              </el-form-item>
            </el-form>
          </div>

          <el-card shadow="never" class="chart-card">
            <template #header><span>Salary Range Distribution</span></template>
            <div class="chart-container" ref="salaryChartRef">
              <VChart v-if="!salaryLoading && salaryChartOption" :option="salaryChartOption" autoresize />
              <el-empty v-if="!salaryLoading && !salaryChartOption" description="No salary distribution data" />
            </div>
          </el-card>
        </div>
      </el-tab-pane>

      <!-- Destination Analysis Tab -->
      <el-tab-pane label="Destination Analysis" name="destination">
        <div class="tab-content" v-loading="destinationLoading">
          <div class="filter-bar">
            <el-form :inline="true">
              <el-form-item>
                <el-button type="primary" @click="handleExport('destination')">Export</el-button>
              </el-form-item>
            </el-form>
          </div>

          <el-row :gutter="16">
            <el-col :xs="24" :md="12">
              <el-card shadow="never" class="chart-card">
                <template #header><span>By Industry</span></template>
                <div class="chart-container chart-container--pie" ref="industryChartRef">
                  <VChart v-if="!destinationLoading && industryChartOption" :option="industryChartOption" autoresize />
                  <el-empty v-if="!destinationLoading && !industryChartOption" description="No industry data" />
                </div>
              </el-card>
            </el-col>
            <el-col :xs="24" :md="12">
              <el-card shadow="never" class="chart-card">
                <template #header><span>By Region</span></template>
                <div class="chart-container chart-container--pie" ref="regionChartRef">
                  <VChart v-if="!destinationLoading && regionChartOption" :option="regionChartOption" autoresize />
                  <el-empty v-if="!destinationLoading && !regionChartOption" description="No region data" />
                </div>
              </el-card>
            </el-col>
          </el-row>
        </div>
      </el-tab-pane>

      <!-- Trends Tab -->
      <el-tab-pane label="Trends" name="trends">
        <div class="tab-content" v-loading="trendsLoading">
          <div class="filter-bar">
            <el-form :inline="true">
              <el-form-item label="Years">
                <el-select
                  v-model="trendYears"
                  multiple
                  placeholder="Select years"
                  style="width: 300px"
                  @change="fetchTrends"
                >
                  <el-option
                    v-for="year in availableYears"
                    :key="year"
                    :label="String(year)"
                    :value="year"
                  />
                </el-select>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleExport('trends')">Export</el-button>
              </el-form-item>
            </el-form>
          </div>

          <el-card shadow="never" class="chart-card">
            <template #header><span>Employment Rate Trend</span></template>
            <div class="chart-container" ref="trendChartRef">
              <VChart v-if="!trendsLoading && trendChartOption" :option="trendChartOption" autoresize />
              <el-empty v-if="!trendsLoading && !trendChartOption" description="No trend data" />
            </div>
          </el-card>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Document } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

import { use } from 'echarts/core'
import { BarChart, LineChart, PieChart } from 'echarts/charts'
import {
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent
} from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import VChart from 'vue-echarts'

import {
  getEmploymentRate as getEmploymentRateData,
  getSalaryDistribution,
  getDestinationDistribution as getDestinationAnalysis,
  getTrend as getTrendData,
  exportReport as exportAnalytics,
  generateReport as generateAnnualReport
} from '@/api/admin'
import { getColleges, getMajors } from '@/api/common'

// Register ECharts components
use([BarChart, LineChart, PieChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent, CanvasRenderer])

// Types
interface EmploymentRateItem {
  college: string
  totalStudents: number
  employedStudents: number
  employmentRate: number
}

interface SalaryDistributionItem {
  range: string
  count: number
  percentage: number
}

interface DestinationItem {
  name: string
  value: number
}

interface TrendItem {
  year: number
  rate: number
}

// ---- Tab ----
const activeTab = ref('employmentRate')

// ---- Loading states ----
const employmentLoading = ref(false)
const salaryLoading = ref(false)
const destinationLoading = ref(false)
const trendsLoading = ref(false)
const generatingReport = ref(false)

// ---- Filter options ----
const collegeList = ref<string[]>([])
const majorList = ref<string[]>([])
const availableYears = computed(() => {
  const currentYear = dayjs().year()
  const years: number[] = []
  for (let y = currentYear; y >= currentYear - 10; y--) {
    years.push(y)
  }
  return years
})

// ---- Employment Rate state ----
const employmentCollege = ref('')
const employmentTableData = ref<EmploymentRateItem[]>([])
const employmentChartOption = ref<any>(null)

// ---- Salary Distribution state ----
const salaryMajor = ref('')
const salaryChartOption = ref<any>(null)

// ---- Destination Analysis state ----
const industryChartOption = ref<any>(null)
const regionChartOption = ref<any>(null)

// ---- Trends state ----
const trendYears = ref<number[]>([dayjs().year()])
const trendChartOption = ref<any>(null)

// Chart refs
const employmentChartRef = ref<HTMLElement>()
const salaryChartRef = ref<HTMLElement>()
const industryChartRef = ref<HTMLElement>()
const regionChartRef = ref<HTMLElement>()
const trendChartRef = ref<HTMLElement>()

// Helpers
const formatPercent = (value: number): string => {
  if (value == null) return '-'
  return `${(value * 100).toFixed(2)}%`
}

// ---- Filter options loading ----
const loadFilterOptions = async () => {
  try {
    const collegeRes = await getColleges()
    const collegeData = collegeRes.data || collegeRes
    collegeList.value = Array.isArray(collegeData) ? collegeData : collegeData.list || []

    const majorRes = await getMajors()
    const majorData = majorRes.data || majorRes
    majorList.value = Array.isArray(majorData) ? majorData : majorData.list || []
  } catch {
    // Filters are optional, silent fail
  }
}

// ---- Employment Rate ----
const fetchEmploymentRate = async () => {
  employmentLoading.value = true
  employmentChartOption.value = null
  try {
    const params: Record<string, any> = {}
    if (employmentCollege.value) params.college = employmentCollege.value

    const res = await getEmploymentRateData(params)
    const data = res.data || res
    const list: EmploymentRateItem[] = data.list || data.records || data.items || (Array.isArray(data) ? data : [])

    employmentTableData.value = list

    if (list.length > 0) {
      employmentChartOption.value = {
        tooltip: {
          trigger: 'axis',
          formatter: (params: any) => {
            const item = params[0]
            if (!item) return ''
            const row = list[item.dataIndex]
            return `
              <strong>${row.college}</strong><br/>
              Total Students: ${row.totalStudents}<br/>
              Employed: ${row.employedStudents}<br/>
              Rate: ${formatPercent(row.employmentRate)}
            `
          }
        },
        grid: { left: '3%', right: '4%', bottom: '10%', containLabel: true },
        xAxis: {
          type: 'category',
          data: list.map(i => i.college),
          axisLabel: { rotate: 30, fontSize: 11 }
        },
        yAxis: {
          type: 'value',
          name: 'Rate (%)',
          axisLabel: {
            formatter: (v: number) => `${(v * 100).toFixed(0)}%`
          }
        },
        series: [
          {
            type: 'bar',
            data: list.map(i => i.employmentRate),
            itemStyle: {
              color: '#409eff',
              borderRadius: [4, 4, 0, 0]
            },
            label: {
              show: true,
              position: 'top',
              formatter: (params: any) => `${(params.value * 100).toFixed(1)}%`
            }
          }
        ]
      }
    }
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to load employment rate data')
    employmentTableData.value = []
  } finally {
    employmentLoading.value = false
  }
}

// ---- Salary Distribution ----
const fetchSalaryDistribution = async () => {
  salaryLoading.value = true
  salaryChartOption.value = null
  try {
    const params: Record<string, any> = {}
    if (salaryMajor.value) params.major = salaryMajor.value

    const res = await getSalaryDistribution(params)
    const data = res.data || res
    const list: SalaryDistributionItem[] = data.list || data.records || data.items || (Array.isArray(data) ? data : [])

    if (list.length > 0) {
      salaryChartOption.value = {
        tooltip: {
          trigger: 'axis',
          formatter: (params: any) => {
            const item = params[0]
            if (!item) return ''
            const row = list[item.dataIndex]
            return `
              <strong>${row.range}</strong><br/>
              Count: ${row.count}<br/>
              Percentage: ${row.percentage ? row.percentage.toFixed(1) + '%' : '-'}
            `
          }
        },
        grid: { left: '3%', right: '4%', bottom: '10%', containLabel: true },
        xAxis: {
          type: 'category',
          data: list.map(i => i.range),
          axisLabel: { fontSize: 11 }
        },
        yAxis: {
          type: 'value',
          name: 'Count'
        },
        series: [
          {
            type: 'bar',
            data: list.map(i => i.count),
            itemStyle: {
              color: '#409eff',
              borderRadius: [4, 4, 0, 0]
            },
            label: {
              show: true,
              position: 'top'
            }
          }
        ]
      }
    }
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to load salary distribution data')
  } finally {
    salaryLoading.value = false
  }
}

// ---- Destination Analysis ----
const fetchDestinationAnalysis = async () => {
  destinationLoading.value = true
  industryChartOption.value = null
  regionChartOption.value = null
  try {
    const res = await getDestinationAnalysis({})
    const data = res.data || res

    const industryData: DestinationItem[] = data.industries || data.byIndustry || data.industry || []
    const regionData: DestinationItem[] = data.regions || data.byRegion || data.region || []

    if (industryData.length > 0) {
      industryChartOption.value = {
        tooltip: {
          trigger: 'item',
          formatter: (params: any) => {
            return `<strong>${params.name}</strong><br/>Count: ${params.value}<br/>占比: ${params.percent}%`
          }
        },
        legend: {
          orient: 'vertical',
          right: 10,
          top: 'center',
          type: 'scroll'
        },
        series: [
          {
            type: 'pie',
            radius: ['40%', '70%'],
            center: ['40%', '50%'],
            avoidLabelOverlap: true,
            itemStyle: {
              borderRadius: 4,
              borderColor: '#fff',
              borderWidth: 2
            },
            label: {
              show: true,
              formatter: '{b}: {d}%'
            },
            emphasis: {
              label: { show: true, fontSize: 14, fontWeight: 'bold' }
            },
            data: industryData
          }
        ]
      }
    }

    if (regionData.length > 0) {
      regionChartOption.value = {
        tooltip: {
          trigger: 'item',
          formatter: (params: any) => {
            return `<strong>${params.name}</strong><br/>Count: ${params.value}<br/>占比: ${params.percent}%`
          }
        },
        legend: {
          orient: 'vertical',
          right: 10,
          top: 'center',
          type: 'scroll'
        },
        series: [
          {
            type: 'pie',
            radius: ['40%', '70%'],
            center: ['40%', '50%'],
            avoidLabelOverlap: true,
            itemStyle: {
              borderRadius: 4,
              borderColor: '#fff',
              borderWidth: 2
            },
            label: {
              show: true,
              formatter: '{b}: {d}%'
            },
            emphasis: {
              label: { show: true, fontSize: 14, fontWeight: 'bold' }
            },
            data: regionData
          }
        ]
      }
    }
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to load destination analysis data')
  } finally {
    destinationLoading.value = false
  }
}

// ---- Trends ----
const fetchTrends = async () => {
  if (trendYears.value.length === 0) {
    trendChartOption.value = null
    return
  }

  trendsLoading.value = true
  trendChartOption.value = null
  try {
    const params = { years: trendYears.value.join(',') }
    const res = await getTrendData(params)
    const data = res.data || res
    const list: TrendItem[] = data.list || data.records || data.items || (Array.isArray(data) ? data : [])

    if (list.length > 0) {
      trendChartOption.value = {
        tooltip: {
          trigger: 'axis',
          formatter: (params: any) => {
            const item = params[0]
            if (!item) return ''
            return `<strong>${item.name}</strong><br/>Employment Rate: ${(item.value * 100).toFixed(2)}%`
          }
        },
        grid: { left: '3%', right: '4%', bottom: '10%', containLabel: true },
        xAxis: {
          type: 'category',
          data: list.map(i => String(i.year)),
          axisLabel: { fontSize: 12 }
        },
        yAxis: {
          type: 'value',
          name: 'Rate (%)',
          axisLabel: {
            formatter: (v: number) => `${(v * 100).toFixed(0)}%`
          },
          min: 0,
          max: 1
        },
        series: [
          {
            type: 'line',
            data: list.map(i => i.rate),
            smooth: true,
            symbol: 'circle',
            symbolSize: 8,
            lineStyle: {
              width: 3,
              color: '#409eff'
            },
            itemStyle: {
              color: '#409eff'
            },
            areaStyle: {
              color: {
                type: 'linear',
                x: 0, y: 0, x2: 0, y2: 1,
                colorStops: [
                  { offset: 0, color: 'rgba(64,158,255,0.3)' },
                  { offset: 1, color: 'rgba(64,158,255,0.05)' }
                ]
              }
            },
            label: {
              show: true,
              position: 'top',
              formatter: (params: any) => `${(params.value * 100).toFixed(1)}%`
            }
          }
        ]
      }
    }
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to load trend data')
  } finally {
    trendsLoading.value = false
  }
}

// ---- Tab change handler ----
const handleTabChange = (tabName: string) => {
  switch (tabName) {
    case 'employmentRate':
      if (employmentTableData.value.length === 0) {
        fetchEmploymentRate()
      }
      break
    case 'salary':
      if (!salaryChartOption.value) {
        fetchSalaryDistribution()
      }
      break
    case 'destination':
      if (!industryChartOption.value && !regionChartOption.value) {
        fetchDestinationAnalysis()
      }
      break
    case 'trends':
      if (!trendChartOption.value) {
        fetchTrends()
      }
      break
  }
}

// ---- Export ----
const handleExport = async (type: string) => {
  try {
    ElMessage.info('Preparing export...')
    const params: Record<string, any> = {}

    if (type === 'employment-rate' && employmentCollege.value) {
      params.college = employmentCollege.value
    } else if (type === 'salary-distribution' && salaryMajor.value) {
      params.major = salaryMajor.value
    } else if (type === 'trends' && trendYears.value.length > 0) {
      params.years = trendYears.value.join(',')
    }

    const res = await exportAnalytics(type, params)
    const blob = res instanceof Blob ? res : res.data

    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `${type}_${dayjs().format('YYYYMMDD')}.xlsx`
    link.click()
    window.URL.revokeObjectURL(url)

    ElMessage.success('Export completed successfully')
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to export data')
  }
}

// ---- Generate Annual Report ----
const handleGenerateReport = async () => {
  generatingReport.value = true
  try {
    const res = await generateAnnualReport()
    ElMessage.success('Annual report generation started. It will be available in your reports section.')
  } catch (err: any) {
    ElMessage.error(err?.message || 'Failed to generate annual report')
  } finally {
    generatingReport.value = false
  }
}

// Init
onMounted(() => {
  loadFilterOptions()
  fetchEmploymentRate()
})
</script>

<style scoped>
.analytics-page {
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

.tab-content {
  min-height: 400px;
  position: relative;
}

.filter-bar {
  margin-bottom: 16px;
}

.chart-card {
  border-radius: 8px;
  margin-bottom: 16px;
}

.chart-container {
  width: 100%;
  height: 400px;
}

.chart-container--pie {
  height: 380px;
}

.data-table-card {
  border-radius: 8px;
  margin-top: 8px;
}
</style>
