<template>
  <div v-loading="loading">
    <el-alert :title="welcome" type="success" :closable="false" class="welcome" show-icon />

    <!-- 管理员视图 -->
    <template v-if="userStore.isAdmin">
      <div class="stat-grid">
        <div class="stat-card" v-for="item in adminCards" :key="item.label">
          <div class="stat-icon" :style="{ background: item.color }">
            <el-icon><component :is="item.icon" /></el-icon>
          </div>
          <div>
            <div class="stat-value">{{ item.value }}</div>
            <div class="stat-label">{{ item.label }}</div>
          </div>
        </div>
      </div>

      <el-row :gutter="16" class="mt16">
        <el-col :xs="24" :lg="14">
          <div class="page-card">
            <h3 class="page-title">各专业成绩概览</h3>
            <p class="page-desc">统计全部已提交成绩的平均分与及格率</p>
            <EChart :option="majorOption" height="320px" />
          </div>
        </el-col>
        <el-col :xs="24" :lg="10">
          <div class="page-card">
            <h3 class="page-title">成绩录入进度</h3>
            <p class="page-desc">当前学期 {{ data.semesterName }} 成绩提交情况</p>
            <div class="progress-box">
              <el-progress type="dashboard" :percentage="data.submitRate || 0" :width="150" :stroke-width="12">
                <template #default>
                  <div class="progress-value">{{ data.submitRate || 0 }}%</div>
                  <div class="progress-label">已提交</div>
                </template>
              </el-progress>
              <div class="progress-detail">
                <p><span>已完成</span><b>{{ data.submitted || 0 }} 条</b></p>
                <p><span>应录入</span><b>{{ data.expected || 0 }} 条</b></p>
                <p><span>本学期任务</span><b>{{ data.taskCount || 0 }} 个</b></p>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="16" class="mt16">
        <el-col :xs="24" :lg="12">
          <div class="page-card">
            <h3 class="page-title">学期成绩趋势</h3>
            <p class="page-desc">各学期平均分与及格率变化</p>
            <EChart :option="semesterOption" height="300px" />
          </div>
        </el-col>
        <el-col :xs="24" :lg="12">
          <div class="page-card">
            <h3 class="page-title">绩点排行榜 TOP10</h3>
            <p class="page-desc">当前学期学生绩点排名</p>
            <el-table :data="data.gpaRank || []" size="small" height="300">
              <el-table-column type="index" label="名次" width="60" />
              <el-table-column prop="studentName" label="姓名" width="90" />
              <el-table-column prop="studentNo" label="学号" width="110" />
              <el-table-column prop="className" label="班级" show-overflow-tooltip />
              <el-table-column prop="gpa" label="绩点" width="80">
                <template #default="{ row }">
                  <el-tag type="success" effect="plain">{{ row.gpa }}</el-tag>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-col>
      </el-row>
    </template>

    <!-- 教师视图 -->
    <template v-else-if="userStore.isTeacher">
      <div class="stat-grid">
        <div class="stat-card" v-for="item in teacherCards" :key="item.label">
          <div class="stat-icon" :style="{ background: item.color }">
            <el-icon><component :is="item.icon" /></el-icon>
          </div>
          <div>
            <div class="stat-value">{{ item.value }}</div>
            <div class="stat-label">{{ item.label }}</div>
          </div>
        </div>
      </div>

      <el-row :gutter="16" class="mt16">
        <el-col :xs="24" :lg="12">
          <div class="page-card">
            <h3 class="page-title">所授课程平均分</h3>
            <p class="page-desc">按教学任务统计已提交成绩的平均分</p>
            <EChart :option="teacherCourseOption" height="300px" />
          </div>
        </el-col>
        <el-col :xs="24" :lg="12">
          <div class="page-card">
            <h3 class="page-title">我的教学任务</h3>
            <p class="page-desc">点击“成绩录入”可直接进入录入页面</p>
            <el-table :data="(data.tasks || []).slice(0, 6)" size="small" height="300">
              <el-table-column prop="courseName" label="课程" show-overflow-tooltip />
              <el-table-column prop="className" label="班级" show-overflow-tooltip />
              <el-table-column prop="semesterName" label="学期" width="150" show-overflow-tooltip />
              <el-table-column label="状态" width="90">
                <template #default="{ row }">
                  <el-tag v-if="row.submittedCount >= row.studentCount" type="success" size="small">已提交</el-tag>
                  <el-tag v-else-if="row.submittedCount > 0" type="warning" size="small">部分提交</el-tag>
                  <el-tag v-else type="info" size="small">待录入</el-tag>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-col>
      </el-row>
    </template>

    <!-- 学生视图 -->
    <template v-else>
      <div class="stat-grid">
        <div class="stat-card" v-for="item in studentCards" :key="item.label">
          <div class="stat-icon" :style="{ background: item.color }">
            <el-icon><component :is="item.icon" /></el-icon>
          </div>
          <div>
            <div class="stat-value">{{ item.value }}</div>
            <div class="stat-label">{{ item.label }}</div>
          </div>
        </div>
      </div>

      <el-row :gutter="16" class="mt16">
        <el-col :xs="24" :lg="14">
          <div class="page-card">
            <h3 class="page-title">本学期课程成绩</h3>
            <p class="page-desc">{{ data.semesterName }} 已公布成绩</p>
            <EChart :option="studentCourseOption" height="300px" />
          </div>
        </el-col>
        <el-col :xs="24" :lg="10">
          <div class="page-card">
            <h3 class="page-title">学期绩点趋势</h3>
            <p class="page-desc">绩点按学分加权计算</p>
            <EChart :option="studentTrendOption" height="300px" />
          </div>
        </el-col>
      </el-row>

      <div class="page-card mt16">
        <h3 class="page-title">历学期学习情况</h3>
        <p class="page-desc">数据来源于教师已提交的成绩记录</p>
        <el-table :data="data.semesterTrend || []" size="small" border>
          <el-table-column prop="semesterName" label="学期" min-width="220" />
          <el-table-column prop="avgScore" label="学期平均分" width="160" />
          <el-table-column label="学期绩点" width="160">
            <template #default="{ row }">
              <el-tag :type="Number(row.gpa) >= 3 ? 'success' : 'warning'" effect="plain">{{ Number(row.gpa).toFixed(2) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="学业状态" min-width="200">
            <template #default="{ row }">
              <span v-if="Number(row.gpa) >= 3.5">学业优秀，可冲奖学金</span>
              <span v-else-if="Number(row.gpa) >= 2.5">学业良好，保持节奏</span>
              <span v-else>需要加强，注意学业预警</span>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </template>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { getDashboard } from '../api'
import { useUserStore } from '../stores/user'
import EChart from '../components/EChart.vue'
import { shortSemester } from '../utils/format'

const userStore = useUserStore()
const loading = ref(false)
const data = reactive({})

const welcome = computed(() => {
  const hour = new Date().getHours()
  const greet = hour < 12 ? '上午好' : hour < 18 ? '下午好' : '晚上好'
  return `${greet}，${userStore.realName}！${userStore.roleName}工作台已加载完成。`
})

const adminCards = computed(() => [
  { label: '在校学生', value: data.studentCount || 0, icon: 'User', color: '#2a5cd7' },
  { label: '任课教师', value: data.teacherCount || 0, icon: 'Avatar', color: '#17a673' },
  { label: '开设课程', value: data.courseCount || 0, icon: 'Notebook', color: '#f59f00' },
  { label: '行政班级', value: data.clazzCount || 0, icon: 'OfficeBuilding', color: '#e8590c' },
  { label: '本学期任务', value: data.taskCount || 0, icon: 'Calendar', color: '#7048e8' },
  { label: '成绩提交率', value: (data.submitRate || 0) + '%', icon: 'TrendCharts', color: '#1098ad' }
])

const teacherCards = computed(() => [
  { label: '我的教学任务', value: data.taskCount || 0, icon: 'Calendar', color: '#2a5cd7' },
  { label: '授课学生数', value: data.studentCount || 0, icon: 'User', color: '#17a673' },
  { label: '已完成任务', value: data.finishedTask || 0, icon: 'CircleCheck', color: '#f59f00' },
  { label: '平均分', value: data.avgScore || 0, icon: 'DataLine', color: '#e8590c' },
  { label: '及格率', value: (data.passRate || 0) + '%', icon: 'TrendCharts', color: '#7048e8' }
])

const studentCards = computed(() => [
  { label: '平均绩点', value: data.gpa || 0, icon: 'Medal', color: '#2a5cd7' },
  { label: '已修学分', value: data.totalCredit || 0, icon: 'Collection', color: '#17a673' },
  { label: '已修课程', value: data.courseCount || 0, icon: 'Notebook', color: '#f59f00' },
  { label: '不及格课程', value: data.failCount || 0, icon: 'Warning', color: '#e03131' }
])

/* ---------- 管理员图表 ---------- */
const majorOption = computed(() => {
  const list = data.majorStat || []
  return {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    legend: { data: ['平均分', '及格率(%)'], bottom: 0 },
    grid: { left: 40, right: 40, top: 30, bottom: 40 },
    xAxis: { type: 'category', data: list.map((i) => i.majorName), axisLabel: { interval: 0, fontSize: 11 } },
    yAxis: [
      { type: 'value', name: '平均分', min: 50, max: 100 },
      { type: 'value', name: '及格率(%)', min: 94, max: 100 }
    ],
    series: [
      { name: '平均分', type: 'bar', barWidth: 26, itemStyle: { color: '#2a5cd7', borderRadius: [4, 4, 0, 0] }, label: { show: true, position: 'top', fontSize: 11 }, data: list.map((i) => i.avgScore) },
      { name: '及格率(%)', type: 'line', yAxisIndex: 1, smooth: true, itemStyle: { color: '#f59f00' }, data: list.map((i) => i.passRate) }
    ]
  }
})

const semesterOption = computed(() => {
  const list = data.semesterStat || []
  return {
    tooltip: { trigger: 'axis' },
    legend: { data: ['平均分', '及格率(%)'], bottom: 0 },
    grid: { left: 40, right: 40, top: 30, bottom: 40 },
    xAxis: { type: 'category', data: list.map((i) => i.semesterName.replace('2024-2025学年', '').replace('2025-2026学年', '')) },
    yAxis: [
      { type: 'value', min: 60, max: 100 },
      { type: 'value', min: 90, max: 100 }
    ],
    series: [
      { name: '平均分', type: 'line', smooth: true, areaStyle: { opacity: 0.15 }, itemStyle: { color: '#2a5cd7' }, data: list.map((i) => i.avgScore) },
      { name: '及格率(%)', type: 'bar', yAxisIndex: 1, barWidth: 22, itemStyle: { color: '#4dabf7', borderRadius: [4, 4, 0, 0] }, data: list.map((i) => i.passRate) }
    ]
  }
})

/* ---------- 教师图表 ---------- */
const teacherCourseOption = computed(() => {
  const list = [...(data.courseAvg || [])].reverse()
  return {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 130, right: 40, top: 20, bottom: 20 },
    xAxis: { type: 'value', min: 50, max: 100 },
    yAxis: { type: 'category', data: list.map((i) => `${i.courseName}(${i.className})`), axisLabel: { fontSize: 11 } },
    series: [{ type: 'bar', barWidth: 16, itemStyle: { color: '#2a5cd7', borderRadius: [0, 4, 4, 0] }, data: list.map((i) => i.avgScore),
      label: { show: true, position: 'right' } }]
  }
})

/* ---------- 学生图表 ---------- */
const studentCourseOption = computed(() => {
  const list = data.currentCourses || []
  return {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 40, right: 20, top: 30, bottom: 60 },
    xAxis: { type: 'category', data: list.map((i) => i.courseName), axisLabel: { interval: 0, rotate: 20, fontSize: 11 } },
    yAxis: { type: 'value', min: 0, max: 100 },
    series: [{
      type: 'bar', barWidth: 26,
      itemStyle: {
        borderRadius: [4, 4, 0, 0],
        color: (p) => (p.value >= 60 ? '#2a5cd7' : '#e03131')
      },
      data: list.map((i) => i.totalScore),
      label: { show: true, position: 'top', fontSize: 11 }
    }]
  }
})

const studentTrendOption = computed(() => {
  const list = data.semesterTrend || []
  return {
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 20, top: 30, bottom: 30 },
    xAxis: { type: 'category', data: list.map((i) => shortSemester(i.semesterName)), axisLabel: { interval: 0, fontSize: 11 } },
    yAxis: { type: 'value', min: 0, max: 4.5 },
    series: [{
      type: 'line', smooth: true, symbolSize: 8,
      itemStyle: { color: '#17a673' },
      areaStyle: { opacity: 0.12 },
      data: list.map((i) => Number(i.gpa).toFixed(2))
    }]
  }
})

onMounted(async () => {
  loading.value = true
  try {
    const res = await getDashboard()
    Object.assign(data, res.data)
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.welcome {
  margin-bottom: 16px;
  border-radius: 10px;
}

.mt16 {
  margin-top: 16px;
}

.progress-box {
  display: flex;
  align-items: center;
  gap: 24px;
  padding: 20px 0;
  flex-wrap: wrap;
}

.progress-value {
  font-size: 22px;
  font-weight: 600;
}

.progress-label {
  font-size: 12px;
  color: #8a94a6;
}

.progress-detail p {
  display: flex;
  justify-content: space-between;
  gap: 30px;
  margin: 10px 0;
  font-size: 13px;
  color: #5b6577;
}
</style>
