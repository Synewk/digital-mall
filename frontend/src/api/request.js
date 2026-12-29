import axios from 'axios'
import store from '../store'
import router from '../router'

// 统一 Axios 实例：baseURL 走 Vite 代理，开发期转发到 8080
const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器：自动携带 JWT
request.interceptors.request.use((config) => {
  const token = store.state.user.token
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截器：后端统一返回 { code, message, data }
request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code === 200) {
      return res.data
    }
    // 401：未登录或令牌过期，清空登录态并跳转登录页
    if (res.code === 401) {
      store.dispatch('user/logout')
      router.push('/login')
    }
    return Promise.reject(new Error(res.message || '请求失败'))
  },
  (error) => {
    // HTTP 层 401（例如网关/拦截器直接返回）
    if (error.response && error.response.status === 401) {
      store.dispatch('user/logout')
      router.push('/login')
    }
    return Promise.reject(error)
  }
)

export default request
