<template>
  <div class="page-card">
    <h3 class="page-title">课程管理</h3>
    <p class="page-desc">课程学分用于绩点加权计算，请谨慎修改</p>

    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="课程名称 / 课程号" clearable style="width: 220px" @keyup.enter="load" />
      <el-select v-model="courseType" placeholder="全部性质" clearable style="width: 150px" @change="load">
        <el-option label="必修" value="必修" />
        <el-option label="选修" value="选修" />
        <el-option label="实践" value="实践" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="load">查询</el-button>
      <div class="spacer"></div>
      <el-button type="primary" :icon="Plus" @click="openDialog()">新增课程</el-button>
    </div>

    <el-table :data="list" v-loading="loading" stripe border>
      <el-table-column prop="courseCode" label="课程号" width="120" />
      <el-table-column prop="courseName" label="课程名称" />
      <el-table-column prop="credit" label="学分" width="90" />
      <el-table-column prop="hours" label="学时" width="90" />
      <el-table-column prop="courseType" label="课程性质" width="110">
        <template #default="{ row }">
          <el-tag :type="row.courseType === '必修' ? 'danger' : row.courseType === '选修' ? 'warning' : 'info'" size="small">
            {{ row.courseType }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="deptName" label="开课院系" width="180" />
      <el-table-column prop="status" label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
          <el-button link type="danger" @click="onDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pager">
      <el-pagination v-model:current-page="query.page" v-model:page-size="query.size" :total="total"
                     layout="total, sizes, prev, pager, next" :page-sizes="[10, 20, 50]" @change="load" />
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑课程' : '新增课程'" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="课程号" prop="courseCode"><el-input v-model="form.courseCode" /></el-form-item>
        <el-form-item label="课程名称" prop="courseName"><el-input v-model="form.courseName" /></el-form-item>
        <el-form-item label="学分" prop="credit">
          <el-input-number v-model="form.credit" :min="0.5" :max="10" :step="0.5" />
        </el-form-item>
        <el-form-item label="学时">
          <el-input-number v-model="form.hours" :min="8" :max="200" :step="8" />
        </el-form-item>
        <el-form-item label="课程性质">
          <el-select v-model="form.courseType" style="width: 100%">
            <el-option label="必修" value="必修" />
            <el-option label="选修" value="选修" />
            <el-option label="实践" value="实践" />
          </el-select>
        </el-form-item>
        <el-form-item label="开课院系">
          <el-select v-model="form.deptId" style="width: 100%">
            <el-option v-for="d in depts" :key="d.id" :label="d.deptName" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="停用" />
        </el-form-item>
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import { deleteCourse, getAllDepartments, getCourses, saveCourse } from '../api'

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const depts = ref([])
const total = ref(0)
const courseType = ref('')
const query = reactive({ page: 1, size: 10, keyword: '' })
const dialogVisible = ref(false)
const formRef = ref(null)
const form = reactive({ id: null, courseCode: '', courseName: '', credit: 3, hours: 48, courseType: '必修', deptId: null, status: 1 })
const rules = {
  courseCode: [{ required: true, message: '请输入课程号', trigger: 'blur' }],
  courseName: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
  credit: [{ required: true, message: '请输入学分', trigger: 'blur' }]
}

const load = async () => {
  loading.value = true
  try {
    const res = await getCourses({ ...query, courseType: courseType.value })
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const openDialog = (row) => {
  Object.assign(form, { id: null, courseCode: '', courseName: '', credit: 3, hours: 48, courseType: '必修', deptId: null, status: 1 }, row || {})
  dialogVisible.value = true
}

const submit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      await saveCourse(form)
      ElMessage.success('保存成功')
      dialogVisible.value = false
      load()
    } finally {
      saving.value = false
    }
  })
}

const onDelete = async (row) => {
  await ElMessageBox.confirm(`确定删除课程“${row.courseName}”吗？`, '提示', { type: 'warning' })
  await deleteCourse(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(async () => {
  const res = await getAllDepartments()
  depts.value = res.data
  load()
})
</script>
