<template>
  <el-container class="layout">
    <el-aside :width="collapsed ? '64px' : '230px'" class="aside">
      <div class="logo-area">
        <el-icon :size="26"><School /></el-icon>
        <span v-show="!collapsed" class="logo-text">成绩管理系统</span>
      </div>
      <el-menu :default-active="route.path" :collapse="collapsed" router class="menu"
               background-color="transparent" text-color="#c9d6f2" active-text-color="#ffffff">
        <el-menu-item index="/dashboard">
          <el-icon><Odometer /></el-icon><template #title>首页概览</template>
        </el-menu-item>

        <el-sub-menu v-if="userStore.isAdmin" index="base">
          <template #title><el-icon><Files /></el-icon><span>基础数据</span></template>
          <el-menu-item index="/base/dept">院系管理</el-menu-item>
          <el-menu-item index="/base/major">专业管理</el-menu-item>
          <el-menu-item index="/base/class">班级管理</el-menu-item>
          <el-menu-item index="/base/student">学生管理</el-menu-item>
          <el-menu-item index="/base/teacher">教师管理</el-menu-item>
          <el-menu-item index="/base/course">课程管理</el-menu-item>
          <el-menu-item index="/base/semester">学期管理</el-menu-item>
        </el-sub-menu>

        <el-menu-item index="/task">
          <el-icon><Calendar /></el-icon><template #title>教学任务</template>
        </el-menu-item>

        <el-menu-item v-if="!userStore.isStudent" index="/score-entry">
          <el-icon><EditPen /></el-icon><template #title>成绩录入</template>
        </el-menu-item>

        <el-menu-item v-if="userStore.isStudent" index="/my-scores">
          <el-icon><Document /></el-icon><template #title>我的成绩</template>
        </el-menu-item>

        <el-menu-item index="/statistics">
          <el-icon><TrendCharts /></el-icon><template #title>统计分析</template>
        </el-menu-item>

        <el-menu-item index="/profile">
          <el-icon><Setting /></el-icon><template #title>个人中心</template>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" :size="20" @click="collapsed = !collapsed">
            <Fold v-if="!collapsed" /><Expand v-else />
          </el-icon>
          <span class="page-name">{{ route.meta.title || '首页' }}</span>
        </div>
        <div class="header-right">
          <el-tag :type="tagType" effect="light" round>{{ userStore.roleName }}</el-tag>
          <el-dropdown @command="onCommand">
            <span class="user-info">
              <el-avatar :size="30" class="avatar">{{ (userStore.realName || 'U').slice(0, 1) }}</el-avatar>
              <span class="user-name">{{ userStore.realName }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="main">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { logout } from '../api'
import { useUserStore } from '../stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const collapsed = ref(false)

const tagType = computed(() => ({ ADMIN: 'danger', TEACHER: 'warning', STUDENT: 'success' }[userStore.role]))

const onCommand = async (command) => {
  if (command === 'profile') {
    router.push('/profile')
    return
  }
  await ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' })
  try {
    await logout()
  } catch (e) {
    /* 退出接口异常不影响前端登出 */
  }
  userStore.clear()
  router.replace('/login')
}
</script>

<style scoped>
.layout {
  height: 100vh;
}

.aside {
  background: linear-gradient(180deg, #1b2c56 0%, #16224a 100%);
  transition: width 0.25s;
  overflow: hidden;
}

.logo-area {
  height: 60px;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 18px;
  color: #fff;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  white-space: nowrap;
}

.logo-text {
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 1px;
}

.menu {
  border-right: none;
  padding-top: 6px;
}

.menu :deep(.el-menu-item.is-active) {
  background: rgba(74, 137, 245, 0.3) !important;
  border-left: 3px solid #6fa4ff;
}

.header {
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 1px 8px rgba(22, 45, 92, 0.08);
  height: 60px;
  z-index: 5;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.collapse-btn {
  cursor: pointer;
  color: #5b6577;
}

.page-name {
  font-size: 16px;
  font-weight: 600;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  outline: none;
}

.avatar {
  background: var(--el-color-primary);
  color: #fff;
}

.user-name {
  font-size: 14px;
  color: #2c3345;
}

.main {
  padding: 18px;
  background: var(--page-bg);
  overflow-y: auto;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.18s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
