import { defineStore } from 'pinia'

// 登录用户信息（持久化到 localStorage，刷新页面不丢失）
export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userId: localStorage.getItem('userId') || '',
    username: localStorage.getItem('username') || '',
    realName: localStorage.getItem('realName') || '',
    role: localStorage.getItem('role') || '',
    refId: localStorage.getItem('refId') || ''
  }),
  getters: {
    isAdmin: (s) => s.role === 'ADMIN',
    isTeacher: (s) => s.role === 'TEACHER',
    isStudent: (s) => s.role === 'STUDENT',
    roleName: (s) => ({ ADMIN: '管理员', TEACHER: '教师', STUDENT: '学生' }[s.role] || '未知')
  },
  actions: {
    setLogin(data) {
      this.token = data.token
      this.userId = data.userId
      this.username = data.username
      this.realName = data.realName
      this.role = data.role
      this.refId = data.refId
      localStorage.setItem('token', data.token)
      localStorage.setItem('userId', data.userId)
      localStorage.setItem('username', data.username)
      localStorage.setItem('realName', data.realName)
      localStorage.setItem('role', data.role)
      localStorage.setItem('refId', data.refId)
    },
    clear() {
      this.token = ''
      this.role = ''
      localStorage.clear()
    }
  }
})
