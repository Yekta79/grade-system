import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/login', name: 'login', component: () => import('../views/Login.vue') },
  {
    path: '/',
    component: () => import('../layout/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'dashboard', component: () => import('../views/Dashboard.vue'), meta: { title: '首页概览' } },
      { path: 'base/dept', name: 'dept', component: () => import('../views/DeptManage.vue'), meta: { title: '院系管理', roles: ['ADMIN'] } },
      { path: 'base/major', name: 'major', component: () => import('../views/MajorManage.vue'), meta: { title: '专业管理', roles: ['ADMIN'] } },
      { path: 'base/class', name: 'class', component: () => import('../views/ClassManage.vue'), meta: { title: '班级管理', roles: ['ADMIN'] } },
      { path: 'base/student', name: 'student', component: () => import('../views/StudentManage.vue'), meta: { title: '学生管理', roles: ['ADMIN'] } },
      { path: 'base/teacher', name: 'teacher', component: () => import('../views/TeacherManage.vue'), meta: { title: '教师管理', roles: ['ADMIN'] } },
      { path: 'base/course', name: 'course', component: () => import('../views/CourseManage.vue'), meta: { title: '课程管理', roles: ['ADMIN'] } },
      { path: 'base/semester', name: 'semester', component: () => import('../views/SemesterManage.vue'), meta: { title: '学期管理', roles: ['ADMIN'] } },
      { path: 'task', name: 'task', component: () => import('../views/TaskManage.vue'), meta: { title: '教学任务' } },
      { path: 'score-entry', name: 'scoreEntry', component: () => import('../views/ScoreEntry.vue'), meta: { title: '成绩录入', roles: ['TEACHER', 'ADMIN'] } },
      { path: 'my-scores', name: 'myScores', component: () => import('../views/MyScores.vue'), meta: { title: '我的成绩', roles: ['STUDENT'] } },
      { path: 'statistics', name: 'statistics', component: () => import('../views/Statistics.vue'), meta: { title: '统计分析' } },
      { path: 'profile', name: 'profile', component: () => import('../views/Profile.vue'), meta: { title: '个人中心' } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/dashboard' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 全局前置守卫：未登录跳转登录页，越权访问提示后回到首页
router.beforeEach((to) => {
  const token = localStorage.getItem('token')
  const role = localStorage.getItem('role')
  if (to.path !== '/login' && !token) {
    return { path: '/login' }
  }
  if (to.meta && to.meta.roles && !to.meta.roles.includes(role)) {
    return { path: '/dashboard' }
  }
  return true
})

export default router
