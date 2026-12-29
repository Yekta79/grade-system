<template>
  <el-row :gutter="16">
    <el-col :xs="24" :lg="10">
      <div class="page-card">
        <div class="profile-head">
          <el-avatar :size="64" class="avatar">{{ (userStore.realName || 'U').slice(0, 1) }}</el-avatar>
          <div>
            <h3 class="page-title">{{ userStore.realName }}</h3>
            <el-tag :type="tagType" size="small">{{ userStore.roleName }}</el-tag>
          </div>
        </div>
        <el-divider />
        <el-descriptions :column="1" border>
          <el-descriptions-item label="登录账号">{{ userStore.username }}</el-descriptions-item>
          <el-descriptions-item label="用户角色">{{ userStore.roleName }}</el-descriptions-item>
          <el-descriptions-item label="关联编号">{{ userStore.refId || '—' }}</el-descriptions-item>
          <el-descriptions-item label="系统名称">大学成绩管理系统 v1.0</el-descriptions-item>
          <el-descriptions-item label="技术架构">Spring Boot 4 + Vue 3 + MySQL 8</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-col>

    <el-col :xs="24" :lg="14">
      <div class="page-card">
        <h3 class="page-title">修改密码</h3>
        <p class="page-desc">为保障账号安全，建议定期更换密码（6-20 位）</p>
        <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" style="max-width: 420px">
          <el-form-item label="原密码" prop="oldPassword">
            <el-input v-model="form.oldPassword" type="password" show-password />
          </el-form-item>
          <el-form-item label="新密码" prop="newPassword">
            <el-input v-model="form.newPassword" type="password" show-password />
          </el-form-item>
          <el-form-item label="确认新密码" prop="confirm">
            <el-input v-model="form.confirm" type="password" show-password />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="saving" @click="submit">保存修改</el-button>
            <el-button @click="formRef.resetFields()">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-col>
  </el-row>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { changePassword } from '../api'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()
const formRef = ref(null)
const saving = ref(false)
const form = reactive({ oldPassword: '', newPassword: '', confirm: '' })

const tagType = computed(() => ({ ADMIN: 'danger', TEACHER: 'warning', STUDENT: 'success' }[userStore.role]))

const rules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为 6-20 位', trigger: 'blur' }
  ],
  confirm: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== form.newPassword) callback(new Error('两次输入的密码不一致'))
        else callback()
      },
      trigger: 'blur'
    }
  ]
}

const submit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      await changePassword({ oldPassword: form.oldPassword, newPassword: form.newPassword })
      ElMessage.success('密码修改成功，请重新登录')
      userStore.clear()
      location.href = '/login'
    } finally {
      saving.value = false
    }
  })
}
</script>

<style scoped>
.profile-head {
  display: flex;
  align-items: center;
  gap: 16px;
}

.avatar {
  background: var(--el-color-primary);
  font-size: 26px;
}
</style>
