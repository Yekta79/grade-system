import request from './request'

/* ---------------- 认证 ---------------- */
export const login = (data) => request.post('/auth/login', data)
export const getMe = () => request.get('/auth/me')
export const changePassword = (data) => request.put('/auth/password', data)
export const logout = () => request.post('/auth/logout')

/* ---------------- 首页 ---------------- */
export const getDashboard = () => request.get('/dashboard')

/* ---------------- 基础数据 ---------------- */
export const getDepartments = (params) => request.get('/departments', { params })
export const getAllDepartments = () => request.get('/departments/all')
export const saveDepartment = (data) => request.post('/departments', data)
export const deleteDepartment = (id) => request.delete(`/departments/${id}`)

export const getMajors = (params) => request.get('/majors', { params })
export const getAllMajors = () => request.get('/majors/all')
export const saveMajor = (data) => request.post('/majors', data)
export const deleteMajor = (id) => request.delete(`/majors/${id}`)

export const getClasses = (params) => request.get('/classes', { params })
export const getAllClasses = () => request.get('/classes/all')
export const saveClass = (data) => request.post('/classes', data)
export const deleteClass = (id) => request.delete(`/classes/${id}`)

export const getStudents = (params) => request.get('/students', { params })
export const saveStudent = (data) => request.post('/students', data)
export const deleteStudent = (id) => request.delete(`/students/${id}`)

export const getTeachers = (params) => request.get('/teachers', { params })
export const getAllTeachers = () => request.get('/teachers/all')
export const saveTeacher = (data) => request.post('/teachers', data)
export const deleteTeacher = (id) => request.delete(`/teachers/${id}`)

export const getCourses = (params) => request.get('/courses', { params })
export const getAllCourses = () => request.get('/courses/all')
export const saveCourse = (data) => request.post('/courses', data)
export const deleteCourse = (id) => request.delete(`/courses/${id}`)

export const getSemesters = () => request.get('/semesters/all')
export const getCurrentSemester = () => request.get('/semesters/current')
export const saveSemester = (data) => request.post('/semesters', data)
export const setCurrentSemester = (id) => request.put(`/semesters/${id}/current`)
export const deleteSemester = (id) => request.delete(`/semesters/${id}`)

/* ---------------- 教学任务 ---------------- */
export const getTasks = (params) => request.get('/tasks', { params })
export const getMyTasks = () => request.get('/tasks/my')
export const saveTask = (data) => request.post('/tasks', data)
export const deleteTask = (id) => request.delete(`/tasks/${id}`)

/* ---------------- 成绩 ---------------- */
export const getTaskScores = (taskId) => request.get(`/scores/task/${taskId}`)
export const saveScores = (data) => request.post('/scores/save', data)
export const submitScores = (taskId) => request.post(`/scores/submit/${taskId}`)
export const unlockScores = (taskId) => request.post(`/scores/unlock/${taskId}`)
export const getMyScores = (semesterId) => request.get('/scores/my', { params: { semesterId } })
export const getMySummary = () => request.get('/scores/my/summary')
export const getMyTrend = () => request.get('/scores/my/trend')

/* ---------------- 统计 ---------------- */
export const getTaskStat = (taskId) => request.get(`/stats/task/${taskId}`)
export const getClassRank = (params) => request.get('/stats/class-rank', { params })
export const getMajorStat = () => request.get('/stats/major')
export const getSemesterStat = () => request.get('/stats/semester')
export const getCourseStat = (semesterId) => request.get('/stats/course', { params: { semesterId } })
export const getGpaRank = (params) => request.get('/stats/gpa-rank', { params })
