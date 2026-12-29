<template>
  <div class="page-card">
    <h3 class="page-title">学生管理</h3>
    <p class="page-desc">新增学生时系统会自动开通登录账号，账号为学号，初始密码 123456</p>

    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="姓名 / 学号" clearable style="width: 200px" @keyup.enter="load" />
      <el-select v-model="clazzId" placeholder="全部班级" clearable style="width: 220px" @change="load">
        <el-option v-for="c in classes" :key="c.id" :label="c.className" :value="c.id" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="load">查询</el-button>
      <div class="spacer"></div>
      <el-button type="primary" :icon="Plus" @click="openDialog()">新增学生</el-button>
    </div>

    <el-table :data="list" v-loading="loading" stripe border>
      <el-table-column prop="studentNo" label="学号" width="120" />
      <el-table-column prop="name" label="姓名" width="100" />
      <el-table-column prop="gender" label="性别" width="70" />
      <el-table-column prop="className" label="班级" width="200" show-overflow-tooltip />
      <el-table-column prop="majorName" label="专业" width="170" show-overflow-tooltip />
      <el-table-column prop="enrollYear" label="入学年份" width="100" />
      <el-table-column prop="phone" label="联系电话" width="130" />
      <el-table-column prop="status" label="学籍状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === '在读' ? 'success' : 'info'" size="small">{{ row.status }}</el-tag>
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
                     layout="total, sizes, prev, pager, next, jumper" :page-sizes="[10, 20, 50, 100]" @change="load" />
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑学生' : '新增学生'" width="560px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="学号" prop="studentNo"><el-input v-model="form.studentNo" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="姓名" prop="name"><el-input v-model="form.name" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别">
              <el-radio-group v-model="form.gender">
                <el-radio value="男">男</el-radio>
                <el-radio value="女">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="入学年份">
              <el-input-number v-model="form.enrollYear" :min="2018" :max="2030" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="所属班级" prop="clazzId">
              <el-select v-model="form.clazzId" placeholder="请选择班级" style="width: 100%" filterable>
                <el-option v-for="c in classes" :key="c.id" :label="c.className" :value="c.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出生日期">
              <el-date-picker v-model="form.birthday" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="学籍状态">
              <el-select v-model="form.status" style="width: 100%">
                <el-option label="在读" value="在读" />
                <el-option label="休学" value="休学" />
                <el-option label="毕业" value="毕业" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话"><el-input v-model="form.phone" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="电子邮箱"><el-input v-model="form.email" /></el-form-item>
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import { deleteStudent, getAllClasses, getStudents, saveStudent } from '../api'

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const classes = ref([])
const total = ref(0)
const clazzId = ref(null)
const query = reactive({ page: 1, size: 10, keyword: '' })
const dialogVisible = ref(false)
const formRef = ref(null)

const emptyForm = () => ({
  id: null, studentNo: '', name: '', gender: '男', clazzId: null,
  enrollYear: 2024, birthday: '', phone: '', email: '', status: '在读'
})
const form = reactive(emptyForm())
const rules = {
  studentNo: [{ required: true, message: '请输入学号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  clazzId: [{ required: true, message: '请选择班级', trigger: 'change' }]
}

const load = async () => {
  loading.value = true
  try {
    const res = await getStudents({ ...query, clazzId: clazzId.value })
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const openDialog = (row) => {
  Object.assign(form, emptyForm(), row || {})
  dialogVisible.value = true
}

const submit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      await saveStudent(form)
      ElMessage.success('保存成功')
      dialogVisible.value = false
      load()
    } finally {
      saving.value = false
    }
  })
}

const onDelete = async (row) => {
  await ElMessageBox.confirm(`确定删除学生“${row.name}”吗？其登录账号将一并删除。`, '提示', { type: 'warning' })
  await deleteStudent(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(async () => {
  const res = await getAllClasses()
  classes.value = res.data
  load()
})
</script>
