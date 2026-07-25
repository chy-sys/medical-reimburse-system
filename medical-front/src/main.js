import { createApp } from 'vue'
import App from './App.vue'
import axios from 'axios'
import router from './router'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'

// 使用相对路径，通过vue.config.js代理转发到后端
// axios.defaults.baseURL 不设置，使用相对路径
axios.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => Promise.reject(error)
)
axios.interceptors.response.use(
  response => response,
  error => {
    if (error.response && error.response.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      localStorage.removeItem('userPerms') // 新增：清除权限缓存
      alert('登录已过期，请重新登录')
      router.push('/login')
    }
    return Promise.reject(error)
  }
)

const app = createApp(App)
app.use(router)
app.use(ElementPlus)

// 新增：全局权限指令v-perm
app.directive('perm', {
  mounted(el, binding) {
    const requiredPerm = binding.value
    if (!requiredPerm) return
    
    // 从本地存储获取用户权限
    const checkPerm = () => {
      const userPerms = JSON.parse(localStorage.getItem('userPerms') || '[]')
      // 权限未加载时不做移除（延迟到updated再判断）
      if (userPerms.length === 0) return
      if (!userPerms.includes(requiredPerm)) {
        el.parentNode && el.parentNode.removeChild(el)
      }
    }
    // 延迟50ms再检查，等待Layout加载完权限
    setTimeout(checkPerm, 50)
  }
})

app.config.globalProperties.$axios = axios
app.mount('#app')