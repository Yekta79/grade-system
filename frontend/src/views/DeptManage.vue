<template>
  <div class="page-card">
    <h3 class="page-title">院系管理</h3>
    <p class="page-desc">维护学校院系基础信息，院系下可继续维护专业与班级</p>

    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="院系名称 / 编码" clearable style="width: 220px" @keyup.enter="load" />
      <el-button type="primary" :icon="Search" @click="load">查询</el-button>
      <el-button :icon="Refresh" @click="reset">重置</el-button>
      <div class="spacer"></div>
      <el-button type="primary" :icon="Plus" @click="openDialog()">新增院系</el-button>
    </div>

    <el-table :data="list" v-loading="loading" stripe border>
      <el-table-column prop="deptCode" label="院系编码" width="130" />
      <el-table-column prop="deptName" label="院系名称" />
      <el-table-column prop="dean" label="院长" width="120" />
      <el-table-column prop="phone" label="联系电话" width="160" />
      <el-table-column prop="createTime" label="创建时间" width="180">
        <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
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

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑院系' : '新增院系'" width="460px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="院系编码" prop="deptCode">
          <el-input v-model="form.deptCode" placeholder="如 GDRJ" />
        </el-form-item>
        <el-form-item label="院系名称" prop="deptName">
          <el-input v-model="form.deptName" placeholder="如 工业软件学院" />
        </el-form-item>
        <el-form-item label="院长">
          <el-input v-model="form.dean" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.phone" />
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
import { Plus, Refresh, Search } from '@element-plus/icons-vue'
import { deleteDepartment, getDepartments, saveDepartment } from '../api'
import { formatTime } from '../utils/format'

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ page: 1, size: 10, keyword: '' })
const dialogVisible = ref(false)
const formRef = ref(null)
const form = reactive({ id: null, deptCode: '', deptName: '', dean: '', phone: '' })
const rules = {
  deptCode: [{ required: true, message: '请输入院系编码', trigger: 'blur' }],
  deptName: [{ required: true, message: '请输入院系名称', trigger: 'blur' }]
}

const load = async () => {
  loading.value = true
  try {
    const res = await getDepartments(query)
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const reset = () => {
  query.keyword = ''
  query.page = 1
  load()
}

const openDialog = (row) => {
  Object.assign(form, { id: null, deptCode: '', deptName: '', dean: '', phone: '' }, row || {})
  dialogVisible.value = true
}

const submit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      await saveDepartment(form)
      ElMessage.success('保存成功')
      dialogVisible.value = false
      load()
    } finally {
      saving.value = false
    }
  })
}

const onDelete = async (row) => {
  await ElMessageBox.confirm(`确定删除院系“${row.deptName}”吗？`, '提示', { type: 'warning' })
  await deleteDepartment(row.id)
  ElMessage.success('删除成功')
  load()
}

onMounted(load)
</script>
