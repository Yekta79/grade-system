<template>
  <div class="page-card">
    <h3 class="page-title">班级管理</h3>
    <p class="page-desc">班级是成绩统计与教学任务的基本单位</p>

    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="班级名称 / 编码" clearable style="width: 200px" @keyup.enter="load" />
      <el-select v-model="majorId" placeholder="全部专业" clearable style="width: 200px" @change="load">
        <el-option v-for="m in majors" :key="m.id" :label="m.majorName" :value="m.id" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="load">查询</el-button>
      <div class="spacer"></div>
      <el-button type="primary" :icon="Plus" @click="openDialog()">新增班级</el-button>
    </div>

    <el-table :data="list" v-loading="loading" stripe border>
      <el-table-column prop="classCode" label="班级编码" width="120" />
      <el-table-column prop="className" label="班级名称" />
      <el-table-column prop="majorName" label="所属专业" width="180" />
      <el-table-column prop="deptName" label="所属院系" width="160" />
      <el-table-column prop="gradeYear" label="年级" width="90" />
      <el-table-column prop="studentCount" label="学生人数" width="100" />
      <el-table-column prop="counselor" label="辅导员" width="110" />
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

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑班级' : '新增班级'" width="480px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="班级编码" prop="classCode"><el-input v-model="form.classCode" /></el-form-item>
        <el-form-item label="班级名称" prop="className"><el-input v-model="form.className" /></el-form-item>
        <el-form-item label="所属专业" prop="majorId">
          <el-select v-model="form.majorId" placeholder="请选择专业" style="width: 100%">
            <el-option v-for="m in majors" :key="m.id" :label="m.majorName" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="年级" prop="gradeYear">
          <el-input-number v-model="form.gradeYear" :min="2018" :max="2030" />
        </el-form-item>
        <el-form-item label="辅导员"><el-input v-model="form.counselor" /></el-form-item>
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
import { deleteClass, getAllMajors, getClasses, saveClass } from '../api'

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const majors = ref([])
const total = ref(0)
const majorId = ref(null)
const query = reactive({ page: 1, size: 10, keyword: '' })
const dialogVisible = ref(false)
const formRef = ref(null)
const form = reactive({ id: null, classCode: '', className: '', majorId: null, gradeYear: 2024, counselor: '' })
const rules = {
  classCode: [{ required: true, message: '请输入班级编码', trigger: 'blur' }],
  className: [{ required: true, message: '请输入班级名称', trigger: 'blur' }],
  majorId: [{ required: true, message: '请选择所属专业', trigger: 'change' }],
  gradeYear: [{ required: true, message: '请输入年级', trigger: 'blur' }]
}

const load = async () => {
  loading.value = true
  try {
    const res = await getClasses({ ...query, majorId: majorId.value })
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const openDialog = (row) => {
  Object.assign(form, { id: null, classCode: '', className: '', majorId: null, gradeYear: 2024, counselor: '' }, row || {})
  dialogVisible.value = true
}

const submit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      await saveClass(form)
      ElMessage.success('保存成功')
      dialogVisible.value = false
      load()
    } finally {
      saving.value = false
    }
  })
}

const onDelete = async (row) => {
  await ElMessageBox.confirm(`确定删除班级“${row.className}”吗？`, '提示', { type: 'warning' })
  await deleteClass(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(async () => {
  const res = await getAllMajors()
  majors.value = res.data
  load()
})
</script>
