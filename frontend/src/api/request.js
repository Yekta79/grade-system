import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

// 统一的 axios 实例，所有请求自动携带 Token
const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

request.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code === 200) {
      return res
    }
    ElMessage.error(res.msg || '请求失败')
    if (res.code === 401) {
      localStorage.clear()
      router.replace('/login')
    }
    return Promise.reject(new Error(res.msg))
  },
  (error) => {
    if (error.response && error.response.status === 401) {
      localStorage.clear()
      router.replace('/login')
      ElMessage.error('登录已失效，请重新登录')
    } else {
      ElMessage.error('网络异常，请稍后重试')
    }
    return Promise.reject(error)
  }
)

export default request
