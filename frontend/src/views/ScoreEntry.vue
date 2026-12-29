<template>
  <div class="entry-page">
    <!-- 左：教学任务列表 -->
    <div class="page-card task-panel">
      <h3 class="page-title">我的教学任务</h3>
      <p class="page-desc">选择任务后录入该班级成绩</p>
      <el-input v-model="keyword" placeholder="搜索课程 / 班级" clearable :prefix-icon="Search" style="margin-bottom: 10px" />
      <div class="task-list">
        <div v-for="t in filteredTasks" :key="t.id" class="task-item"
             :class="{ active: selected && selected.id === t.id }" @click="selectTask(t)">
          <div class="task-title">{{ t.courseName }}</div>
          <div class="task-sub">{{ t.className }}</div>
          <div class="task-meta">
            <el-tag size="small" effect="plain">{{ t.semesterName }}</el-tag>
            <span class="task-count">{{ t.submittedCount || 0 }}/{{ t.studentCount }} 已提交</span>
          </div>
        </div>
        <el-empty v-if="!filteredTasks.length" description="暂无教学任务" :image-size="70" />
      </div>
    </div>

    <!-- 右：成绩录入 -->
    <div class="page-card entry-panel">
      <template v-if="selected">
        <div class="entry-header">
          <div>
            <h3 class="page-title">{{ selected.courseName }} · {{ selected.className }}</h3>
            <p class="page-desc">
              {{ selected.semesterName }} | 任课教师：{{ selected.teacherName }} |
              {{ selected.classTime }} | {{ selected.classroom }} | {{ selected.credit }} 学分
            </p>
          </div>
          <el-tag :type="submitted ? 'success' : 'warning'" effect="dark" size="large">
            {{ submitted ? '成绩已提交（锁定）' : '录入中，可保存暂存' }}
          </el-tag>
        </div>

        <div class="toolbar">
          <el-button type="primary" :icon="Check" :disabled="submitted" :loading="saving" @click="save(false)">保存暂存</el-button>
          <el-button type="success" :icon="Upload" :disabled="submitted" :loading="submitting" @click="save(true)">提交成绩</el-button>
          <el-button :icon="DataAnalysis" @click="showStat">成绩分布</el-button>
          <el-button v-if="userStore.isAdmin && submitted" type="warning" plain @click="onUnlock">解锁修改</el-button>
          <div class="spacer"></div>
          <span class="hint">总评 = 平时 × 30% + 期末 × 70%，绩点按五分制自动换算</span>
        </div>

        <el-table :data="rows" v-loading="loading" border height="calc(100vh - 320px)" size="default">
          <el-table-column type="index" label="#" width="50" />
          <el-table-column prop="studentNo" label="学号" width="105" />
          <el-table-column prop="studentName" label="姓名" width="85" />
          <el-table-column label="平时成绩（30%）" width="130">
            <template #default="{ row }">
              <el-input-number v-model="row.usualScore" :min="0" :max="100" :precision="1" :step="1"
                               :disabled="submitted" size="small" controls-position="right" style="width: 96px"
                               @change="calc(row)" />
            </template>
          </el-table-column>
          <el-table-column label="期末成绩（70%）" width="130">
            <template #default="{ row }">
              <el-input-number v-model="row.examScore" :min="0" :max="100" :precision="1" :step="1"
                               :disabled="submitted" size="small" controls-position="right" style="width: 96px"
                               @change="calc(row)" />
            </template>
          </el-table-column>
          <el-table-column label="总评成绩" width="95" align="center">
            <template #default="{ row }">
              <b :class="{ fail: row.totalScore != null && row.totalScore < 60 }">{{ row.totalScore ?? '-' }}</b>
            </template>
          </el-table-column>
          <el-table-column label="绩点" width="75" align="center">
            <template #default="{ row }">{{ row.gradePoint ?? '-' }}</template>
          </el-table-column>
          <el-table-column label="状态" width="90" align="center">
            <template #default="{ row }">
              <el-tag v-if="row.totalScore == null" type="info" size="small">未录入</el-tag>
              <el-tag v-else-if="row.status === 1" type="success" size="small">已提交</el-tag>
              <el-tag v-else type="warning" size="small">暂存</el-tag>
            </template>
          </el-table-column>
        </el-table>

        <div class="entry-footer">
          共 {{ rows.length }} 名学生，已录入 {{ filledCount }} 人，未录入 {{ rows.length - filledCount }} 人
        </div>
      </template>
      <el-empty v-else description="请先在左侧选择教学任务" />
    </div>

    <el-dialog v-model="statVisible" title="成绩分布" width="620px">
      <EChart v-if="statVisible" :option="statOption" height="320px" />
      <div class="stat-summary" v-if="statData">
        <span>平均分：{{ statData.avgScore }}</span>
        <span>最高分：{{ statData.maxScore }}</span>
        <span>最低分：{{ statData.minScore }}</span>
        <span>已提交：{{ statData.total }} 条</span>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Check, DataAnalysis, Search, Upload } from '@element-plus/icons-vue'
import { getTaskScores, getTaskStat, getTasks, saveScores, submitScores, unlockScores } from '../api'
import { useUserStore } from '../stores/user'
import EChart from '../components/EChart.vue'

const route = useRoute()
const userStore = useUserStore()

const keyword = ref('')
const tasks = ref([])
const selected = ref(null)
const rows = ref([])
const loading = ref(false)
const saving = ref(false)
const submitting = ref(false)
const statVisible = ref(false)
const statData = reactive({})
const statOption = ref({})

const filteredTasks = computed(() => {
  const k = keyword.value.trim()
  if (!k) return tasks.value
  return tasks.value.filter((t) => t.courseName.includes(k) || t.className.includes(k))
})

const submitted = computed(() => rows.value.length > 0 && rows.value.every((r) => r.status === 1))
const filledCount = computed(() => rows.value.filter((r) => r.totalScore != null).length)

// 与服务端一致的成绩换算规则
const calc = (row) => {
  if (row.usualScore == null || row.examScore == null) {
    row.totalScore = null
    row.gradePoint = null
    return
  }
  const total = Math.round((row.usualScore * 0.3 + row.examScore * 0.7) * 10) / 10
  row.totalScore = total
  const table = [[90, 4.0], [85, 3.7], [82, 3.3], [78, 3.0], [75, 2.7], [72, 2.3], [68, 2.0], [64, 1.5], [60, 1.0]]
  const hit = table.find(([line]) => total >= line)
  row.gradePoint = hit ? hit[1] : 0
}

const loadTasks = async () => {
  const res = await getTasks({ page: 1, size: 100 })
  tasks.value = res.data.records
  const targetId = Number(route.query.taskId)
  const target = tasks.value.find((t) => t.id === targetId) || tasks.value[0]
  if (target) selectTask(target)
}

const selectTask = async (task) => {
  selected.value = task
  loading.value = true
  try {
    const res = await getTaskScores(task.id)
    rows.value = res.data.map((r) => ({ ...r, usualScore: r.usualScore ?? null, examScore: r.examScore ?? null }))
  } finally {
    loading.value = false
  }
}

const save = async (isSubmit) => {
  const items = rows.value
    .filter((r) => r.usualScore != null && r.examScore != null)
    .map((r) => ({ studentId: r.studentId, usualScore: r.usualScore, examScore: r.examScore }))
  if (!items.length) {
    ElMessage.warning('请至少录入一名学生的成绩')
    return
  }
  if (isSubmit) {
    await ElMessageBox.confirm(
      `本次将提交 ${items.length} 名学生的成绩，提交后学生即可查询且不可再修改，确定提交吗？`,
      '提交确认',
      { type: 'warning' }
    )
    submitting.value = true
  } else {
    saving.value = true
  }
  try {
    await saveScores({ taskId: selected.value.id, items })
    if (isSubmit) {
      await submitScores(selected.value.id)
      ElMessage.success('成绩提交成功')
    } else {
      ElMessage.success('成绩已暂存')
    }
    await selectTask(selected.value)
    await loadTasks()
  } finally {
    saving.value = false
    submitting.value = false
  }
}

const onUnlock = async () => {
  await ElMessageBox.confirm('解锁后该任务成绩将回到“暂存”状态，教师可重新修改，确定解锁吗？', '解锁确认', { type: 'warning' })
  await unlockScores(selected.value.id)
  ElMessage.success('已解锁')
  await selectTask(selected.value)
  await loadTasks()
}

const showStat = async () => {
  const res = await getTaskStat(selected.value.id)
  Object.assign(statData, res.data)
  const d = res.data
  statOption.value = {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 50, right: 30, top: 30, bottom: 30 },
    xAxis: { type: 'category', data: ['90-100', '80-89', '70-79', '60-69', '60以下'] },
    yAxis: { type: 'value', name: '人数' },
    series: [{
      type: 'bar', barWidth: 40,
      itemStyle: { borderRadius: [6, 6, 0, 0], color: (p) => ['#17a673', '#4dabf7', '#2a5cd7', '#f59f00', '#e03131'][p.dataIndex] },
      data: [d.excellent || 0, d.good || 0, d.medium || 0, d.pass || 0, d.fail || 0],
      label: { show: true, position: 'top' }
    }]
  }
  statVisible.value = true
}

onMounted(loadTasks)
</script>

<style scoped>
.entry-page {
  display: flex;
  gap: 16px;
  align-items: flex-start;
}

.task-panel {
  width: 300px;
  flex-shrink: 0;
}

.task-list {
  max-height: calc(100vh - 250px);
  overflow-y: auto;
}

.task-item {
  padding: 12px 14px;
  border: 1px solid #e8edf5;
  border-radius: 8px;
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.2s;
}

.task-item:hover {
  border-color: #a9c2f5;
  box-shadow: 0 2px 10px rgba(42, 92, 215, 0.08);
}

.task-item.active {
  border-color: var(--el-color-primary);
  background: #f2f6ff;
}

.task-title {
  font-weight: 600;
  font-size: 14px;
}

.task-sub {
  font-size: 12px;
  color: #8a94a6;
  margin: 4px 0 8px;
}

.task-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #8a94a6;
}

.entry-panel {
  flex: 1;
  min-width: 0;
}

.entry-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 12px;
}

.hint {
  font-size: 12px;
  color: #8a94a6;
}

.entry-footer {
  margin-top: 12px;
  font-size: 13px;
  color: #5b6577;
}

.fail {
  color: #e03131;
}

.stat-summary {
  display: flex;
  gap: 24px;
  justify-content: center;
  font-size: 13px;
  color: #5b6577;
  padding: 10px 0 0;
}

@media (max-width: 900px) {
  .entry-page {
    flex-direction: column;
  }
  .task-panel {
    width: 100%;
  }
}
</style>
