<template>
  <div class="layout-container">
    <!-- 侧边栏 -->
    <div class="sidebar">
      <div class="logo">慢性病管理系统</div>
      <div class="menu">
        <template v-for="menu in menuList" :key="menu.menuId">
          <!-- 目录（有子菜单） -->
          <div v-if="menu.children && menu.children.length > 0" class="menu-group">
            <div class="menu-title" @click="toggleSubmenu(menu.menuId)">
              <span>{{ menu.menuName }}</span>
              <span :class="{ 'arrow-down': openMenus.includes(menu.menuId) }">▶</span>
            </div>
            <div v-show="openMenus.includes(menu.menuId)" class="submenu">
              <template v-for="child in menu.children" :key="child.menuId">
                <div
                  class="menu-item" 
                  :class="{ active: $route.path === child.path }"
                  @click="$router.push(child.path)"
                >
                  {{ child.menuName }}
                </div>
              </template>
            </div>
          </div>
          <!-- 一级菜单（无子菜单） -->
          <div v-else class="menu-item" 
            :class="{ active: $route.path === menu.path }"
            @click="$router.push(menu.path)"
          >
            {{ menu.menuName }}
          </div>
        </template>
      </div>
    </div>
    <!-- 主内容区（原有代码保留不变） -->
    <div class="main">
      <div class="header">
        <div class="user-info">
          <span>欢迎您，{{ userInfo.realName }}</span>
          <span class="role">({{ getRoleName(userInfo.roleId) }})</span>
          <button class="update-pwd-btn" @click="$router.push('/update-password')">修改密码</button>
          <button class="logout-btn" @click="handleLogout">退出登录</button>
        </div>
      </div>
      <div class="content">
        <router-view />
      </div>
    </div>
  </div>
</template>
<script setup>
import { ref, onMounted, nextTick } from 'vue'
import axios from 'axios'
import { ElMessageBox, ElMessage } from 'element-plus'
import { useRouter, useRoute } from 'vue-router'
import { asyncRoutes, resetRouter } from '../router'

const router = useRouter()
const route = useRoute()
const userInfo = ref({})
const menuList = ref([])
const openMenus = ref([])

// 过滤动态路由：只保留用户有权限的路由
const filterAsyncRoutes = (routes, perms) => {
  const res = []
  routes.forEach(route => {
    const tmp = { ...route }
    if (tmp.children) {
      tmp.children = filterAsyncRoutes(tmp.children, perms)
      if (tmp.children.length > 0) {
        res.push(tmp)
      }
    } else {
      if (tmp.meta.perms) {
        if (perms.includes(tmp.meta.perms)) {
          res.push(tmp)
        }
      } else {
        res.push(tmp)
      }
    }
  })
  return res
}

// 加载动态路由（最终修复版）
const loadAsyncRoutes = async () => {
  try {
    // ✅ 移除错误的缓存判断！每次进入Layout都重新加载路由
    // if (localStorage.getItem('userPerms')) {
    //   return
    // }
    
    // 获取用户权限列表
    const permRes = await axios.get('/api/menu/perms')
    if (permRes.data.code === 200) {
      const userPerms = permRes.data.data
      localStorage.setItem('userPerms', JSON.stringify(userPerms))
      
      // 过滤并添加动态路由
      const accessRoutes = filterAsyncRoutes(asyncRoutes, userPerms)
      accessRoutes.forEach(route => {
        router.addRoute(route)
      })
      
      // ✅ 关键修复：强制刷新路由匹配
      await nextTick()
      // 如果当前路由不存在，跳转到首页
      if (router.getRoutes().some(r => r.path === route.path)) {
        router.replace(route.fullPath)
      } else {
        router.replace('/home')
      }
    }
  } catch (err) {
    ElMessage.error('加载权限失败，请重新登录')
    handleLogout()
  }
}


// 获取当前登录用户信息
const getUserInfo = async () => {
  try {
    const res = await axios.get('/api/user/info')
    if (res.data.code === 200) {
      userInfo.value = res.data.data
      localStorage.setItem('userInfo', JSON.stringify(res.data.data))
    }
  } catch (err) {
    ElMessage.error('获取用户信息失败，请重新登录')
    handleLogout()
  }
}

// 获取当前用户菜单
const getCurrentMenu = async () => {
  try {
    const res = await axios.get('/api/menu/current')
    if (res.data.code === 200) {
      menuList.value = res.data.data
      // 默认展开第一个目录
      if (menuList.value.length > 0 && menuList.value[0].children) {
        openMenus.value.push(menuList.value[0].menuId)
      }
    }
  } catch (err) {
    ElMessage.error('获取菜单失败')
  }
}

// 切换子菜单展开/收起
const toggleSubmenu = (menuId) => {
  const index = openMenus.value.indexOf(menuId)
  if (index > -1) {
    openMenus.value.splice(index, 1)
  } else {
    openMenus.value.push(menuId)
  }
}

// 角色名称映射
const getRoleName = (roleId) => {
  const roleMap = {
    1: '系统管理员',
    2: '县合管办领导',
    3: '县合管办经办人',
    4: '乡镇农合经办人'
  }
  return roleMap[roleId] || '未知角色'
}

// 退出登录
const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await axios.post('/api/logout')
      // ✅ 彻底清除所有缓存（顺序不能乱）
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      localStorage.removeItem('userPerms')
      // 重置路由
      resetRouter()
      // ✅ 强制刷新页面，彻底清除所有状态
      window.location.href = '/login'
    } catch (err) {
      ElMessage.error('退出失败：' + err.message)
    }
  }).catch(() => {})
}

onMounted(() => {
  // 只有登录后才加载菜单和路由
  if (localStorage.getItem('token')) {
    getUserInfo()
    getCurrentMenu()
    loadAsyncRoutes()
  }
})
</script>


<style scoped>
/* 原有样式（保留不变） */
.layout-container {
  display: flex;
  height: 100vh;
}
.sidebar {
  width: 220px;
  background-color: #304156;
  color: white;
  display: flex;
  flex-direction: column;
}
.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  font-size: 18px;
  font-weight: bold;
  border-bottom: 1px solid #1f2d3d;
}
.menu {
  flex: 1;
  padding-top: 20px;
}
.menu-item {
  height: 50px;
  line-height: 50px;
  padding-left: 20px;
  cursor: pointer;
  transition: all 0.3s;
}
.menu-item:hover {
  background-color: #263445;
}
.menu-item.active {
  background-color: #409eff;
}
.main {
  flex: 1;
  display: flex;
  flex-direction: column;
}
.header {
  height: 60px;
  line-height: 60px;
  background-color: white;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.1);
  padding: 0 20px;
  display: flex;
  justify-content: flex-end;
  align-items: center;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 15px;
}
.role {
  color: #909399;
  font-size: 14px;
}
.update-pwd-btn {
  padding: 6px 12px;
  background-color: #409eff;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}
.update-pwd-btn:hover {
  background-color: #66b1ff;
}
.logout-btn {
  padding: 6px 12px;
  background-color: #f56c6c;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}
.logout-btn:hover {
  background-color: #e64545;
}
.content {
  flex: 1;
  padding: 20px;
  background-color: #f5f7fa;
  overflow-y: auto;
}

/* 新增：多级菜单样式 */
.menu-group {
  margin-bottom: 5px;
}
.menu-title {
  height: 50px;
  line-height: 50px;
  padding-left: 20px;
  cursor: pointer;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-right: 20px;
  transition: all 0.3s;
}
.menu-title:hover {
  background-color: #263445;
}
.arrow-down {
  transform: rotate(90deg);
  transition: transform 0.3s;
}
.submenu {
  background-color: #1f2d3d;
}
.submenu .menu-item {
  padding-left: 40px;
}
</style>