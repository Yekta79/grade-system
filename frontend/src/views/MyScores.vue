<template>
  <div v-loading="loading">
    <div class="stat-grid">
      <div class="stat-card">
        <div class="stat-icon" style="background:#2a5cd7"><el-icon><Medal /></el-icon></div>
        <div><div class="stat-value">{{ summary.gpa || 0 }}</div><div class="stat-label">平均绩点</div></div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background:#17a673"><el-icon><Collection /></el-icon></div>
        <div><div class="stat-value">{{ summary.totalCredit || 0 }}</div><div class="stat-label">已修学分</div></div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background:#f59f00"><el-icon><Notebook /></el-icon></div>
        <div><div class="stat-value">{{ summary.courseCount || 0 }}</div><div class="stat-label">已修课程</div></div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background:#e03131"><el-icon><Warning /></el-icon></div>
        <div><div class="stat-value">{{ summary.failCount || 0 }}</div><div class="stat-label">不及格课程</div></div>
      </div>
    </div>

    <el-row :gutter="16" class="mt16">
      <el-col :xs="24" :lg="16">
        <div class="page-card">
          <div class="card-head">
            <div>
              <h3 class="page-title">成绩单</h3>
              <p class="page-desc">仅显示教师已提交并公布的成绩</p>
            </div>
            <el-select v-model="semesterId" placeholder="全部学期" clearable style="width: 230px" @change="loadScores">
              <el-option v-for="s in semesters" :key="s.id" :label="s.semesterName" :value="s.id" />
            </el-select>
          </div>

          <el-table :data="scores" border stripe>
            <el-table-column label="学期" width="195" show-overflow-tooltip>
              <template #default="{ row }">{{ row.semesterName }}</template>
            </el-table-column>
            <el-table-column prop="courseName" label="课程" min-width="125" show-overflow-tooltip />
            <el-table-column prop="credit" label="学分" width="60" align="center" />
            <el-table-column prop="teacherName" label="教师" width="75" />
            <el-table-column prop="usualScore" label="平时" width="60" align="center" />
            <el-table-column prop="examScore" label="期末" width="60" align="center" />
            <el-table-column label="总评" width="72" align="center">
              <template #default="{ row }">
                <b :class="{ fail: row.totalScore < 60 }">{{ row.totalScore }}</b>
              </template>
            </el-table-column>
            <el-table-column label="绩点" width="62" align="center">
              <template #default="{ row }">
                <el-tag :type="row.gradePoint >= 3 ? 'success' : row.gradePoint >= 1 ? 'warning' : 'danger'" size="small">
                  {{ row.gradePoint }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>

      <el-col :xs="24" :lg="8">
        <div class="page-card">
          <h3 class="page-title">绩点趋势</h3>
          <p class="page-desc">按学期统计的加权平均绩点</p>
          <EChart :option="trendOption" height="280px" />
          <el-divider />
          <div class="avg-box">
            <span>累计平均分</span>
            <b>{{ Number(summary.avgScore || 0).toFixed(1) }}</b>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { getMyScores, getMySummary, getMyTrend, getSemesters } from '../api'
import EChart from '../components/EChart.vue'
import { shortSemester } from '../utils/format'

const loading = ref(false)
const scores = ref([])
const semesters = ref([])
const semesterId = ref(null)
const summary = reactive({})
const trend = ref([])

const trendOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: 36, right: 16, top: 20, bottom: 30 },
  xAxis: { type: 'category', data: trend.value.map((i) => shortSemester(i.semesterName)), axisLabel: { interval: 0, fontSize: 11 } },
  yAxis: { type: 'value', min: 0, max: 4.5 },
  series: [{
    type: 'line', smooth: true, symbolSize: 8,
    itemStyle: { color: '#2a5cd7' }, areaStyle: { opacity: 0.12 },
    data: trend.value.map((i) => Number(i.gpa).toFixed(2))
  }]
}))

const loadScores = async () => {
  const res = await getMyScores(semesterId.value)
  scores.value = res.data
}

onMounted(async () => {
  loading.value = true
  try {
    const [sem, sum, tr] = await Promise.all([getSemesters(), getMySummary(), getMyTrend()])
    semesters.value = sem.data
    Object.assign(summary, sum.data)
    trend.value = tr.data
    await loadScores()
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.mt16 {
  margin-top: 16px;
}

.card-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 12px;
}

.fail {
  color: #e03131;
}

.avg-box {
  display: flex;
  justify-content: space-between;
  font-size: 14px;
  color: #5b6577;
}

.avg-box b {
  font-size: 20px;
  color: var(--el-color-primary);
}
</style>
