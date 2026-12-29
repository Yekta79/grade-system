// 通用格式化方法
export const formatTime = (value) => {
  if (!value) return ''
  return String(value).replace('T', ' ').slice(0, 19)
}

export const formatDate = (value) => {
  if (!value) return ''
  return String(value).slice(0, 10)
}

// 学期名称转简称，如 2025-2026学年第一学期 -> 25-26-1
export const shortSemester = (name) => {
  if (!name) return ''
  const m = String(name).match(/(\d{4})-(\d{4}).*(一|二|三|1|2|3)/)
  if (!m) return name
  const term = { 一: 1, 二: 2, 三: 3 }[m[3]] || m[3]
  return `${m[1].slice(2)}-${m[2].slice(2)}-${term}`
}
