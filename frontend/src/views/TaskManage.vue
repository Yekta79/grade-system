<template>
  <div class="page-card">
    <h3 class="page-title">教学任务</h3>
    <p class="page-desc">教学任务是“学期 + 课程 + 教师 + 班级”的开课记录，成绩按教学任务录入</p>

    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="课程 / 教师 / 班级" clearable style="width: 200px" @keyup.enter="load" />
      <el-select v-model="semesterId" placeholder="全部学期" clearable style="width: 220px" @change="load">
        <el-option v-for="s in semesters" :key="s.id" :label="s.semesterName" :value="s.id" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="load">查询</el-button>
      <div class="spacer"></div>
      <el-button v-if="userStore.isAdmin" type="primary" :icon="Plus" @click="openDialog()">新增教学任务</el-button>
    </div>

    <el-table :data="list" v-loading="loading" stripe border>
      <el-table-column prop="semesterName" label="学期" width="190" show-overflow-tooltip />
      <el-table-column prop="courseName" label="课程" min-width="150" show-overflow-tooltip />
      <el-table-column prop="credit" label="学分" width="80" />
      <el-table-column prop="teacherName" label="任课教师" width="110" />
      <el-table-column prop="className" label="授课班级" width="180" show-overflow-tooltip />
      <el-table-column prop="classTime" label="上课时间" width="120" />
      <el-table-column prop="classroom" label="上课地点" width="110" />
      <el-table-column label="录入进度" width="170">
        <template #default="{ row }">
          <el-progress :percentage="Math.round(((row.submittedCount || 0) / (row.studentCount || 1)) * 100)"
                       :stroke-width="8" :status="row.submittedCount >= row.studentCount ? 'success' : ''" />
          <span class="progress-text">{{ row.submittedCount || 0 }} / {{ row.studentCount || 0 }} 人</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="170" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="goEntry(row)">成绩录入</el-button>
          <template v-if="userStore.isAdmin">
            <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
            <el-button link type="danger" @click="onDelete(row)">删除</el-button>
          </template>
        </template>
      </el-table-column>
    </el-table>

    <div class="pager">
      <el-pagination v-model:current-page="query.page" v-model:page-size="query.size" :total="total"
                     layout="total, sizes, prev, pager, next" :page-sizes="[10, 20, 50]" @change="load" />
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑教学任务' : '新增教学任务'" width="560px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="学期" prop="semesterId">
          <el-select v-model="form.semesterId" style="width: 100%">
            <el-option v-for="s in semesters" :key="s.id" :label="s.semesterName" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="课程" prop="courseId">
          <el-select v-model="form.courseId" filterable style="width: 100%">
            <el-option v-for="c in courses" :key="c.id" :label="`${c.courseName}（${c.credit}学分）`" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="任课教师" prop="teacherId">
          <el-select v-model="form.teacherId" filterable style="width: 100%">
            <el-option v-for="t in teachers" :key="t.id" :label="`${t.name}（${t.deptName || ''}）`" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="授课班级" prop="clazzId">
          <el-select v-model="form.clazzId" filterable style="width: 100%">
            <el-option v-for="c in classes" :key="c.id" :label="c.className" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="上课时间"><el-input v-model="form.classTime" placeholder="如 周一 1-2节" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="上课地点"><el-input v-model="form.classroom" placeholder="如 A101" /></el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import { deleteTask, getAllClasses, getAllCourses, getAllTeachers, getSemesters, getTasks, saveTask } from '../api'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()
const router = useRouter()
const loading = ref(false)
const saving = ref(false)
const list = ref([])
const total = ref(0)
const semesters = ref([])
const courses = ref([])
const teachers = ref([])
const classes = ref([])
const semesterId = ref(null)
const query = reactive({ page: 1, size: 10, keyword: '' })
const dialogVisible = ref(false)
const formRef = ref(null)
const form = reactive({ id: null, semesterId: null, courseId: null, teacherId: null, clazzId: null, classTime: '', classroom: '', status: 1 })
const rules = {
  semesterId: [{ required: true, message: '请选择学期', trigger: 'change' }],
  courseId: [{ required: true, message: '请选择课程', trigger: 'change' }],
  teacherId: [{ required: true, message: '请选择教师', trigger: 'change' }],
  clazzId: [{ required: true, message: '请选择班级', trigger: 'change' }]
}

const load = async () => {
  loading.value = true
  try {
    const res = await getTasks({ ...query, semesterId: semesterId.value })
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const goEntry = (row) => {
  router.push({ path: '/score-entry', query: { taskId: row.id } })
}

const openDialog = (row) => {
  Object.assign(form, { id: null, semesterId: null, courseId: null, teacherId: null, clazzId: null, classTime: '', classroom: '', status: 1 }, row || {})
  dialogVisible.value = true
}

const submit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      await saveTask(form)
      ElMessage.success('保存成功')
      dialogVisible.value = false
      load()
    } finally {
      saving.value = false
    }
  })
}

const onDelete = async (row) => {
  await ElMessageBox.confirm(`确定删除“${row.courseName} - ${row.className}”的教学任务吗？`, '提示', { type: 'warning' })
  await deleteTask(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(async () => {
  const [sem, cou, tea, cls] = await Promise.all([getSemesters(), getAllCourses(), getAllTeachers(), getAllClasses()])
  semesters.value = sem.data
  courses.value = cou.data
  teachers.value = tea.data
  classes.value = cls.data
  const current = sem.data.find((s) => s.isCurrent === 1)
  if (current) semesterId.value = current.id
  load()
})
</script>

<style scoped>
.progress-text {
  font-size: 12px;
  color: #8a94a6;
}
</style>
