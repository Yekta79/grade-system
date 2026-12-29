<template>
  <div class="login-page">
    <div class="login-brand">
      <div class="brand-inner">
        <div class="logo">JXUST</div>
        <h1>大学成绩管理系统</h1>
        <p class="slogan">面向高校教务场景的一体化成绩管理平台</p>
        <ul>
          <li>院系、专业、班级、学生、教师、课程全量基础数据管理</li>
          <li>按教学任务录入成绩，自动计算总评与绩点，提交后锁定</li>
          <li>成绩分布、及格率、绩点排名多维度统计分析</li>
          <li>管理员 / 教师 / 学生三类角色分级授权</li>
        </ul>
      </div>
    </div>

    <div class="login-form-wrap">
      <div class="login-card">
        <h2>账号登录</h2>
        <p class="tip">请使用学号、工号或管理员账号登录</p>
        <el-form ref="formRef" :model="form" :rules="rules" size="large" @keyup.enter="onSubmit">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="用户名 / 学号 / 工号" :prefix-icon="User" clearable />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="密码" :prefix-icon="Lock" show-password />
          </el-form-item>
          <el-button type="primary" class="submit-btn" :loading="loading" @click="onSubmit">登 录</el-button>
        </el-form>

        <el-divider>演示账号</el-divider>
        <div class="demo-accounts">
          <div v-for="item in demos" :key="item.username" class="demo-item" @click="fill(item)">
            <span class="demo-role">{{ item.label }}</span>
            <span class="demo-user">{{ item.username }} / 123456</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { login } from '../api'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref(null)
const loading = ref(false)
const form = reactive({ username: 'admin', password: '123456' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const demos = [
  { label: '管理员', username: 'admin' },
  { label: '教师', username: 'T2024006' },
  { label: '学生', username: '20240201' }
]

const fill = (item) => {
  form.username = item.username
  form.password = '123456'
}

const onSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const res = await login(form)
      userStore.setLogin(res.data)
      ElMessage.success(`欢迎回来，${res.data.realName}`)
      router.replace('/dashboard')
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.login-page {
  display: flex;
  height: 100vh;
  background: #fff;
}

.login-brand {
  flex: 1.1;
  background: var(--brand-gradient);
  color: #fff;
  display: flex;
  align-items: center;
  padding: 0 8%;
}

.brand-inner .logo {
  display: inline-block;
  padding: 4px 12px;
  border: 1px solid rgba(255, 255, 255, 0.6);
  border-radius: 4px;
  letter-spacing: 3px;
  font-size: 14px;
  margin-bottom: 24px;
}

.brand-inner h1 {
  font-size: 36px;
  margin: 0 0 12px;
  letter-spacing: 2px;
}

.slogan {
  font-size: 16px;
  opacity: 0.9;
  margin-bottom: 36px;
}

.brand-inner ul {
  list-style: none;
  padding: 0;
  margin: 0;
}

.brand-inner li {
  position: relative;
  padding-left: 20px;
  margin-bottom: 14px;
  font-size: 14px;
  opacity: 0.92;
}

.brand-inner li::before {
  content: '';
  position: absolute;
  left: 0;
  top: 7px;
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #9dc0ff;
}

.login-form-wrap {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
}

.login-card {
  width: 100%;
  max-width: 380px;
}

.login-card h2 {
  font-size: 24px;
  margin: 0 0 6px;
}

.tip {
  color: #8a94a6;
  font-size: 13px;
  margin: 0 0 24px;
}

.submit-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
  letter-spacing: 4px;
}

.demo-accounts {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.demo-item {
  display: flex;
  justify-content: space-between;
  padding: 8px 12px;
  border: 1px dashed #d7dee9;
  border-radius: 6px;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
}

.demo-item:hover {
  border-color: var(--el-color-primary);
  background: #f2f6ff;
}

.demo-role {
  color: var(--el-color-primary);
  font-weight: 600;
}

.demo-user {
  color: #8a94a6;
}

@media (max-width: 900px) {
  .login-brand {
    display: none;
  }
}
</style>
