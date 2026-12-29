<template>
  <div class="page-card">
    <h3 class="page-title">教师管理</h3>
    <p class="page-desc">新增教师自动开通账号，账号为工号，初始密码 123456</p>

    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="姓名 / 工号" clearable style="width: 200px" @keyup.enter="load" />
      <el-select v-model="deptId" placeholder="全部院系" clearable style="width: 180px" @change="load">
        <el-option v-for="d in depts" :key="d.id" :label="d.deptName" :value="d.id" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="load">查询</el-button>
      <div class="spacer"></div>
      <el-button type="primary" :icon="Plus" @click="openDialog()">新增教师</el-button>
    </div>

    <el-table :data="list" v-loading="loading" stripe border>
      <el-table-column prop="teacherNo" label="工号" width="130" />
      <el-table-column prop="name" label="姓名" width="110" />
      <el-table-column prop="gender" label="性别" width="70" />
      <el-table-column prop="title" label="职称" width="100" />
      <el-table-column prop="deptName" label="所属院系" />
      <el-table-column prop="phone" label="联系电话" width="140" />
      <el-table-column prop="email" label="电子邮箱" show-overflow-tooltip />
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

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑教师' : '新增教师'" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="工号" prop="teacherNo"><el-input v-model="form.teacherNo" /></el-form-item>
        <el-form-item label="姓名" prop="name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender">
            <el-radio value="男">男</el-radio>
            <el-radio value="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="职称">
          <el-select v-model="form.title" style="width: 100%">
            <el-option v-for="t in ['教授', '副教授', '讲师', '助教']" :key="t" :label="t" :value="t" />
          </el-select>
        </el-form-item>
        <el-form-item label="所属院系" prop="deptId">
          <el-select v-model="form.deptId" style="width: 100%">
            <el-option v-for="d in depts" :key="d.id" :label="d.deptName" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="联系电话"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="电子邮箱"><el-input v-model="form.email" /></el-form-item>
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
import { deleteTeacher, getAllDepartments, getTeachers, saveTeacher } from '../api'

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const depts = ref([])
const total = ref(0)
const deptId = ref(null)
const query = reactive({ page: 1, size: 10, keyword: '' })
const dialogVisible = ref(false)
const formRef = ref(null)
const form = reactive({ id: null, teacherNo: '', name: '', gender: '男', title: '讲师', deptId: null, phone: '', email: '' })
const rules = {
  teacherNo: [{ required: true, message: '请输入工号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  deptId: [{ required: true, message: '请选择院系', trigger: 'change' }]
}

const load = async () => {
  loading.value = true
  try {
    const res = await getTeachers({ ...query, deptId: deptId.value })
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const openDialog = (row) => {
  Object.assign(form, { id: null, teacherNo: '', name: '', gender: '男', title: '讲师', deptId: null, phone: '', email: '' }, row || {})
  dialogVisible.value = true
}

const submit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      await saveTeacher(form)
      ElMessage.success('保存成功')
      dialogVisible.value = false
      load()
    } finally {
      saving.value = false
    }
  })
}

const onDelete = async (row) => {
  await ElMessageBox.confirm(`确定删除教师“${row.name}”吗？`, '提示', { type: 'warning' })
  await deleteTeacher(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(async () => {
  const res = await getAllDepartments()
  depts.value = res.data
  load()
})
</script>
