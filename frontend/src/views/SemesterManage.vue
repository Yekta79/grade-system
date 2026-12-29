<template>
  <div class="page-card">
    <h3 class="page-title">学期管理</h3>
    <p class="page-desc">系统同一时间只允许存在一个“当前学期”，成绩统计与教学任务默认按当前学期展示</p>

    <div class="toolbar">
      <el-button type="primary" :icon="Plus" @click="openDialog()">新增学期</el-button>
    </div>

    <el-table :data="list" v-loading="loading" stripe border>
      <el-table-column prop="semesterCode" label="学期编码" width="150" />
      <el-table-column prop="semesterName" label="学期名称" />
      <el-table-column prop="startDate" label="开始日期" width="140" />
      <el-table-column prop="endDate" label="结束日期" width="140" />
      <el-table-column label="当前学期" width="120">
        <template #default="{ row }">
          <el-tag v-if="row.isCurrent === 1" type="success" size="small">当前学期</el-tag>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
          <el-button v-if="row.isCurrent !== 1" link type="success" @click="onSetCurrent(row)">设为当前</el-button>
          <el-button link type="danger" @click="onDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑学期' : '新增学期'" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="学期编码" prop="semesterCode">
          <el-input v-model="form.semesterCode" placeholder="如 2026-2027-1" />
        </el-form-item>
        <el-form-item label="学期名称" prop="semesterName">
          <el-input v-model="form.semesterName" placeholder="如 2026-2027学年第一学期" />
        </el-form-item>
        <el-form-item label="开始日期" prop="startDate">
          <el-date-picker v-model="form.startDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束日期" prop="endDate">
          <el-date-picker v-model="form.endDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="设为当前">
          <el-switch v-model="form.isCurrent" :active-value="1" :inactive-value="0" />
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
import { Plus } from '@element-plus/icons-vue'
import { deleteSemester, getSemesters, saveSemester, setCurrentSemester } from '../api'

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const dialogVisible = ref(false)
const formRef = ref(null)
const form = reactive({ id: null, semesterCode: '', semesterName: '', startDate: '', endDate: '', isCurrent: 0 })
const rules = {
  semesterCode: [{ required: true, message: '请输入学期编码', trigger: 'blur' }],
  semesterName: [{ required: true, message: '请输入学期名称', trigger: 'blur' }],
  startDate: [{ required: true, message: '请选择开始日期', trigger: 'change' }],
  endDate: [{ required: true, message: '请选择结束日期', trigger: 'change' }]
}

const load = async () => {
  loading.value = true
  try {
    const res = await getSemesters()
    list.value = res.data
  } finally {
    loading.value = false
  }
}

const openDialog = (row) => {
  Object.assign(form, { id: null, semesterCode: '', semesterName: '', startDate: '', endDate: '', isCurrent: 0 }, row || {})
  dialogVisible.value = true
}

const submit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      await saveSemester(form)
      ElMessage.success('保存成功')
      dialogVisible.value = false
      load()
    } finally {
      saving.value = false
    }
  })
}

const onSetCurrent = async (row) => {
  await setCurrentSemester(row.id)
  ElMessage.success('已设为当前学期')
  load()
}

const onDelete = async (row) => {
  await ElMessageBox.confirm(`确定删除学期“${row.semesterName}”吗？`, '提示', { type: 'warning' })
  await deleteSemester(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(load)
</script>
