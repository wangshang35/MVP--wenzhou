import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 30000,
  headers: { 'Content-Type': 'application/json' }
})

api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token && token !== 'undefined' && token !== 'null') {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

api.interceptors.response.use(
  response => {
    const apiResponse = response.data
    if (apiResponse && (apiResponse.code === 200 || apiResponse.code === 201)) {
      return apiResponse.data
    }
    if (apiResponse && apiResponse.code) {
      var err = new Error(apiResponse.message || '请求失败')
      err.code = apiResponse.code
      return Promise.reject(err)
    }
    return apiResponse
  },
  error => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('manager')
      localStorage.removeItem('permissions')
      localStorage.removeItem('roles')
      localStorage.removeItem('userMenus')
      const currentPath = window.location.pathname
      if (currentPath.startsWith('/m/')) {
        window.location.href = '/m/login'
      } else {
        window.location.href = '/login'
      }
    }
    const errData = error.response?.data
    if (errData && errData.message) {
      return Promise.reject(new Error(errData.message))
    }
    return Promise.reject(error)
  }
)

export default api
