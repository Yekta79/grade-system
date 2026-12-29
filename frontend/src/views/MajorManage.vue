<template>
  <div class="page-card">
    <h3 class="page-title">专业管理</h3>
    <p class="page-desc">一个院系下可设置多个专业，专业下再设置行政班级</p>

    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="专业名称 / 编码" clearable style="width: 200px" @keyup.enter="load" />
      <el-select v-model="deptId" placeholder="全部院系" clearable style="width: 180px" @change="load">
        <el-option v-for="d in depts" :key="d.id" :label="d.deptName" :value="d.id" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="load">查询</el-button>
      <div class="spacer"></div>
      <el-button type="primary" :icon="Plus" @click="openDialog()">新增专业</el-button>
    </div>

    <el-table :data="list" v-loading="loading" stripe border>
      <el-table-column prop="majorCode" label="专业编码" width="120" />
      <el-table-column prop="majorName" label="专业名称" />
      <el-table-column prop="deptName" label="所属院系" width="180" />
      <el-table-column prop="degree" label="授予学位" width="130" />
      <el-table-column prop="duration" label="学制" width="90">
        <template #default="{ row }">{{ row.duration }} 年</template>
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

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑专业' : '新增专业'" width="480px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="专业编码" prop="majorCode"><el-input v-model="form.majorCode" /></el-form-item>
        <el-form-item label="专业名称" prop="majorName"><el-input v-model="form.majorName" /></el-form-item>
        <el-form-item label="所属院系" prop="deptId">
          <el-select v-model="form.deptId" placeholder="请选择院系" style="width: 100%">
            <el-option v-for="d in depts" :key="d.id" :label="d.deptName" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="授予学位"><el-input v-model="form.degree" placeholder="如 工学学士" /></el-form-item>
        <el-form-item label="学制（年）"><el-input-number v-model="form.duration" :min="2" :max="8" /></el-form-item>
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
import { deleteMajor, getAllDepartments, getMajors, saveMajor } from '../api'

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const depts = ref([])
const total = ref(0)
const deptId = ref(null)
const query = reactive({ page: 1, size: 10, keyword: '' })
const dialogVisible = ref(false)
const formRef = ref(null)
const form = reactive({ id: null, majorCode: '', majorName: '', deptId: null, degree: '工学学士', duration: 4 })
const rules = {
  majorCode: [{ required: true, message: '请输入专业编码', trigger: 'blur' }],
  majorName: [{ required: true, message: '请输入专业名称', trigger: 'blur' }],
  deptId: [{ required: true, message: '请选择所属院系', trigger: 'change' }]
}

const load = async () => {
  loading.value = true
  try {
    const res = await getMajors({ ...query, deptId: deptId.value })
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const openDialog = (row) => {
  Object.assign(form, { id: null, majorCode: '', majorName: '', deptId: null, degree: '工学学士', duration: 4 }, row || {})
  dialogVisible.value = true
}

const submit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      await saveMajor(form)
      ElMessage.success('保存成功')
      dialogVisible.value = false
      load()
    } finally {
      saving.value = false
    }
  })
}

const onDelete = async (row) => {
  await ElMessageBox.confirm(`确定删除专业“${row.majorName}”吗？`, '提示', { type: 'warning' })
  await deleteMajor(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(async () => {
  const res = await getAllDepartments()
  depts.value = res.data
  load()
})
</script>
