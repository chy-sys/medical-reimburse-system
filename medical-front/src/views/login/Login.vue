<template>
  <div class="login-page">
    <div class="login-box">
      <h2>慢性病管理系统</h2>

      <div class="item">
        <input v-model="form.username" type="text" placeholder="请输入账号" />
      </div>

      <div class="item">
        <input v-model="form.password" type="password" placeholder="请输入密码" @keyup.enter="login" />
      </div>

      <button class="login-btn" @click="login" :disabled="loading">
        {{ loading ? '登录中...' : '登录' }}
      </button>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const form = reactive({
  username: '',
  password: ''
})

const login = async () => {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入账号和密码')
    return
  }
  loading.value = true
  try {
    const res = await axios.post('/api/login', form)
    if (res.data.code === 200) {
      ElMessage.success('登录成功！欢迎：' + res.data.data.user.realName)
      // 存储token和用户信息
      localStorage.setItem('token', res.data.data.token)
      localStorage.setItem('userInfo', JSON.stringify(res.data.data.user))
      
      // ✅ 移除这一段：登录时不提前获取权限，让Layout统一处理
      // const permRes = await axios.get('/api/menu/perms')
      // if (permRes.data.code === 200) {
      //   localStorage.setItem('userPerms', JSON.stringify(permRes.data.data))
      // }
      
      // ✅ 使用window.location.href强制刷新页面，确保路由完全重置
      window.location.href = '/home'
    } else {
      ElMessage.error(res.data.msg)
    }
  } catch (e) {
    ElMessage.error('登录失败：' + e.message)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  width: 100vw;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f5;
}

.login-box {
  width: 400px;
  padding: 40px;
  background: white;
  border-radius: 10px;
  box-shadow: 0 0 10px rgba(0, 0, 0, 0.1);
  text-align: center;
}

.login-btn {
  width: 100%;
  height: 44px;
  background: #409eff;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.login-btn:hover {
  background: #66b1ff;
}

.login-btn:disabled {
  background: #909399;
  cursor: not-allowed;
}

input {
  width: 100%;
  height: 40px;
  margin-bottom: 15px;
  padding-left: 10px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  outline: none;
  transition: all 0.3s;
}

input:focus {
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}
</style>