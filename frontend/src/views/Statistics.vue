<template>
  <div class="page-card" v-loading="loading">
    <h3 class="page-title">统计分析</h3>
    <p class="page-desc">从专业、学期、课程、学生四个维度分析成绩数据，辅助教学质量评估</p>

    <el-tabs v-model="tab">
      <el-tab-pane label="专业对比" name="major">
        <EChart :option="majorOption" height="380px" />
        <el-table :data="majorData" border stripe size="small" style="margin-top: 16px">
          <el-table-column prop="majorName" label="专业" />
          <el-table-column prop="studentCount" label="学生人数" width="120" />
          <el-table-column prop="avgScore" label="平均分" width="120" />
          <el-table-column prop="passRate" label="及格率(%)" width="130" />
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="学期趋势" name="semester">
        <EChart :option="semesterOption" height="380px" />
      </el-tab-pane>

      <el-tab-pane label="课程统计" name="course">
        <div class="toolbar">
          <el-select v-model="courseSemester" placeholder="全部学期" clearable style="width: 230px" @change="loadCourse">
            <el-option v-for="s in semesters" :key="s.id" :label="s.semesterName" :value="s.id" />
          </el-select>
        </div>
        <el-table :data="courseData" border stripe size="small" max-height="440">
          <el-table-column type="index" label="#" width="55" />
          <el-table-column prop="courseName" label="课程" />
          <el-table-column prop="recordCount" label="成绩条数" width="110" />
          <el-table-column prop="avgScore" label="平均分" width="100" />
          <el-table-column prop="passRate" label="及格率(%)" width="110" />
          <el-table-column prop="maxScore" label="最高分" width="100" />
          <el-table-column prop="minScore" label="最低分" width="100" />
          <el-table-column label="达标情况" width="140">
            <template #default="{ row }">
              <el-tag v-if="row.avgScore >= 80" type="success" size="small">优秀</el-tag>
              <el-tag v-else-if="row.avgScore >= 70" type="warning" size="small">良好</el-tag>
              <el-tag v-else type="danger" size="small">需关注</el-tag>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="绩点排行" name="rank">
        <div class="toolbar">
          <el-select v-model="rankSemester" placeholder="全部学期" clearable style="width: 230px" @change="loadRank">
            <el-option v-for="s in semesters" :key="s.id" :label="s.semesterName" :value="s.id" />
          </el-select>
        </div>
        <el-table :data="rankData" border stripe size="small" max-height="440">
          <el-table-column type="index" label="名次" width="70" />
          <el-table-column prop="studentNo" label="学号" width="130" />
          <el-table-column prop="studentName" label="姓名" width="110" />
          <el-table-column prop="className" label="班级" />
          <el-table-column prop="majorName" label="专业" width="180" />
          <el-table-column prop="avgScore" label="平均分" width="110" />
          <el-table-column label="绩点" width="100">
            <template #default="{ row }">
              <el-tag type="success" effect="plain">{{ row.gpa }}</el-tag>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="班级排名" name="class">
        <div class="toolbar">
          <el-select v-model="classId" placeholder="选择班级" style="width: 240px" @change="loadClassRank">
            <el-option v-for="c in classes" :key="c.id" :label="c.className" :value="c.id" />
          </el-select>
          <el-select v-model="classSemester" placeholder="全部学期" clearable style="width: 230px" @change="loadClassRank">
            <el-option v-for="s in semesters" :key="s.id" :label="s.semesterName" :value="s.id" />
          </el-select>
        </div>
        <el-table :data="classRank" border stripe size="small" max-height="440">
          <el-table-column type="index" label="名次" width="70" />
          <el-table-column prop="studentNo" label="学号" width="130" />
          <el-table-column prop="studentName" label="姓名" width="110" />
          <el-table-column prop="courseCount" label="课程数" width="100" />
          <el-table-column prop="totalCredit" label="学分" width="100" />
          <el-table-column prop="avgScore" label="平均分" width="110" />
          <el-table-column prop="gpa" label="绩点" width="100" />
          <el-table-column label="挂科数" width="100">
            <template #default="{ row }">
              <span :class="{ fail: row.failCount > 0 }">{{ row.failCount }}</span>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { getAllClasses, getClassRank, getCourseStat, getGpaRank, getMajorStat, getSemesterStat, getSemesters } from '../api'
import EChart from '../components/EChart.vue'

const loading = ref(false)
const tab = ref('major')
const semesters = ref([])
const classes = ref([])
const majorData = ref([])
const semesterData = ref([])
const courseData = ref([])
const rankData = ref([])
const classRank = ref([])
const courseSemester = ref(null)
const rankSemester = ref(null)
const classSemester = ref(null)
const classId = ref(null)

const majorOption = computed(() => ({
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  legend: { data: ['平均分', '及格率(%)'], bottom: 0 },
  grid: { left: 50, right: 50, top: 40, bottom: 50 },
  xAxis: { type: 'category', data: majorData.value.map((i) => i.majorName), axisLabel: { interval: 0 } },
  yAxis: [
    { type: 'value', name: '平均分', min: 50, max: 100 },
    { type: 'value', name: '及格率(%)', min: 94, max: 100 }
  ],
  series: [
    { name: '平均分', type: 'bar', barWidth: 42, itemStyle: { color: '#2a5cd7', borderRadius: [6, 6, 0, 0] }, label: { show: true, position: 'top', fontSize: 11 }, data: majorData.value.map((i) => i.avgScore) },
    { name: '及格率(%)', type: 'line', yAxisIndex: 1, smooth: true, itemStyle: { color: '#f59f00' }, data: majorData.value.map((i) => i.passRate) }
  ]
}))

const semesterOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  legend: { data: ['平均分', '及格率(%)', '成绩条数'], bottom: 0 },
  grid: { left: 50, right: 50, top: 40, bottom: 50 },
  xAxis: { type: 'category', data: semesterData.value.map((i) => i.semesterName) },
  yAxis: [
    { type: 'value', name: '分数' },
    { type: 'value', name: '条数' }
  ],
  series: [
    { name: '平均分', type: 'line', smooth: true, symbolSize: 8, itemStyle: { color: '#2a5cd7' }, data: semesterData.value.map((i) => i.avgScore) },
    { name: '及格率(%)', type: 'line', smooth: true, symbolSize: 8, itemStyle: { color: '#17a673' }, data: semesterData.value.map((i) => i.passRate) },
    { name: '成绩条数', type: 'bar', yAxisIndex: 1, barWidth: 26, itemStyle: { color: '#c9d6f2' }, data: semesterData.value.map((i) => i.recordCount) }
  ]
}))

const loadCourse = async () => {
  const res = await getCourseStat(courseSemester.value)
  courseData.value = res.data
}

const loadRank = async () => {
  const res = await getGpaRank({ semesterId: rankSemester.value, limit: 30 })
  rankData.value = res.data
}

const loadClassRank = async () => {
  if (!classId.value) return
  const res = await getClassRank({ clazzId: classId.value, semesterId: classSemester.value })
  classRank.value = res.data
}

onMounted(async () => {
  loading.value = true
  try {
    const [sem, cls, major, semester] = await Promise.all([getSemesters(), getAllClasses(), getMajorStat(), getSemesterStat()])
    semesters.value = sem.data
    classes.value = cls.data
    majorData.value = major.data
    semesterData.value = semester.data
    if (classes.value.length) {
      classId.value = classes.value[0].id
    }
    await Promise.all([loadCourse(), loadRank(), loadClassRank()])
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.fail {
  color: #e03131;
  font-weight: 600;
}
</style>
