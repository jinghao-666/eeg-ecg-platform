import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import router from '@/router'

// 创建Axios实例
const service = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL, // 后端接口基础地址（从环境变量读取）
  timeout: 60000 // 请求超时时间（60秒，适配大文件上传）
})

// 请求拦截器：添加token
service.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('admin_token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    ElMessage.error('请求异常，请稍后重试')
    return Promise.reject(error)
  }
)

// 响应拦截器：统一处理响应
service.interceptors.response.use(
  (response) => {
    // 如果是blob类型的响应，直接返回（用于文件下载）
    if (response.config.responseType === 'blob') {
      return response.data
    }
    
    const res = response.data
    // 假设后端返回code=200为成功
    if (res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      // token过期/无效，跳转到登录页
      if (res.code === 401) {
        ElMessageBox.confirm('登录状态已过期，请重新登录', '提示', {
          confirmButtonText: '重新登录',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          localStorage.removeItem('admin_token')
          router.push('/login')
        })
      }
      return Promise.reject(res)
    }
    return res
  },
  (error) => {
    ElMessage.error(error.message || '服务器异常，请稍后重试')
    return Promise.reject(error)
  }
)

export default service