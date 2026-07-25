import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/login/Login.vue'
import UpdatePassword from '../views/user/UpdatePassword.vue'
import Home from '../views/Home.vue'
import Layout from '../layout/Layout.vue'
import NotFound from '../views/404.vue' // 建议创建404页面

// 公共路由（所有用户都能访问）
export const constantRoutes = [
  {
    path: '/login',
    name: 'Login',
    component: Login,
    meta: { requiresAuth: false, hidden: true }
  },
  {
    path: '/',
    component: Layout,
    redirect: '/home',
    children: [
      {
        path: 'home',
        name: 'Home',
        component: Home,
        meta: { title: '首页', icon: 'home' }
      },
      {
        path: 'update-password',
        name: 'UpdatePassword',
        component: UpdatePassword,
        meta: { title: '修改密码', hidden: true }
      }
    ]
  },
  // 404页面（必须放在公共路由最后）
  {
    path: '/404',
    name: 'NotFound',
    component: NotFound,
    meta: { requiresAuth: false, hidden: true }
  }
]

// 动态路由（根据用户权限加载）
export const asyncRoutes = [
  // 系统管理模块
  {
    path: '/system',
    component: Layout, // 关键修复：顶级路由必须指定Layout组件
    redirect: '/system/user',
    meta: { title: '系统管理', icon: 'setting' },
    children: [
      {
        path: 'user',
        name: 'UserManage',
        component: () => import('../views/system/user/index.vue'),
        meta: { title: '用户管理', perms: 'sys:user:list' }
      },
      {
        path: 'role',
        name: 'RoleManage',
        component: () => import('../views/system/role/index.vue'),
        meta: { title: '角色管理', perms: 'sys:role:list' }
      },
      {
        path: 'menu',
        name: 'MenuManage',
        component: () => import('../views/system/menu/index.vue'),
        meta: { title: '菜单管理', perms: 'sys:menu:list' }
      },
      {
        path: 'area',
        name: 'AreaManage',
        component: () => import('../views/system/area/index.vue'),
        meta: { title: '行政区域管理', perms: 'sys:area:list' }
      },
      {
        path: 'agency',
        name: 'AgencyManage',
        component: () => import('../views/system/agency/index.vue'),
        meta: { title: '经办点管理', perms: 'sys:agency:list' }
      },
      {
        path: 'medicalOrg',
        name: 'MedicalOrgManage',
        component: () => import('../views/system/medicalOrg/index.vue'),
        meta: { title: '定点医疗机构管理', perms: 'sys:org:list' }
      },
      {
        path: 'dict',
        name: 'DictManage',
        component: () => import('../views/system/dict/index.vue'),
        meta: { title: '系统字典管理', perms: 'sys:dict:list' }
      },
      {
        path: 'department',
        name: 'DepartmentManage',
        component: () => import('../views/system/department/index.vue'),
        meta: { title: '科室管理', perms: 'sys:dept:list' }
      },
      {
        path: 'chronic',
        name: 'ChronicDiseaseManage',
        component: () => import('../views/system/chronic/index.vue'),
        meta: { title: '慢病病种字典', perms: 'sys:chronic:list' }
      }
    ]
  },
  
  // 患者管理模块
  {
    path: '/patient',
    component: Layout,
    redirect: '/patient/family',
    meta: { title: '患者管理', icon: 'user' },
    children: [
      {
        path: 'family',
        name: 'FamilyManage',
        component: () => import('../views/patient/family/index.vue'),
        meta: { title: '家庭档案管理', perms: 'biz:family:list' }
      },
      {
        path: 'person',
        name: 'PersonManage',
        component: () => import('../views/patient/person/index.vue'),
        meta: { title: '参合人员档案', perms: 'biz:person:list' }
      }
    ]
  },
  
  // 缴费管理模块
  {
    path: '/payment',
    component: Layout,
    redirect: '/payment/index',
    meta: { title: '缴费管理', icon: 'money' },
    children: [
      {
        path: 'index',
        name: 'PaymentManage',
        component: () => import('../views/payment/index.vue'),
        meta: { title: '参合缴费管理', perms: 'biz:payment:list' }
      }
    ]
  },
  
  // 慢病管理模块
  {
    path: '/chronic',
    component: Layout,
    redirect: '/chronic/policy',
    meta: { title: '慢病管理', icon: 'heart' },
    children: [
      {
        path: 'policy',
        name: 'PolicyManage',
        component: () => import('../views/business/policy/index.vue'),
        meta: { title: '慢病政策管理', perms: 'biz:policy:list' }
      },
      {
        path: 'certificate',
        name: 'CertificateManage',
        component: () => import('../views/business/certificate/index.vue'),
        meta: { title: '慢病证管理', perms: 'biz:cert:list' }
      }
    ]
  },
  
  // 报销管理模块
  {
    path: '/reimburse',
    component: Layout,
    redirect: '/reimburse/apply',
    meta: { title: '报销管理', icon: 'document' },
    children: [
      {
        path: 'apply',
        name: 'ApplyManage',
        component: () => import('../views/business/apply/index.vue'),
        meta: { title: '报销申请管理', perms: 'biz:apply:list' }
      },
      {
        path: 'audit',
        name: 'AuditManage',
        component: () => import('../views/business/audit/index.vue'),
        meta: { title: '报销审核管理', perms: 'biz:audit:list' }
      }
    ]
  },
  
  // 404重定向（必须放在动态路由最后）
  {
    path: '/:pathMatch(.*)*',
    redirect: '/404',
    meta: { hidden: true }
  }
]

const router = createRouter({
  history: createWebHistory(process.env.BASE_URL), // 使用环境变量中的基础URL
  routes: constantRoutes
})

// 重置路由（退出登录时使用）
export function resetRouter() {
  const newRouter = createRouter({
    history: createWebHistory(process.env.BASE_URL),
    routes: constantRoutes
  })
  router.matcher = newRouter.matcher
}

// 全局路由守卫（完整权限验证版）
router.beforeEach(async (to, from, next) => {
  const token = localStorage.getItem('token')
  
  // 1. 未登录且需要认证：跳转到登录页
  if (to.meta.requiresAuth !== false && !token) {
    next({ path: '/login', query: { redirect: to.fullPath } })
    return
  }
  
  // 2. 已登录用户访问登录页：跳转到首页
  if (to.path === '/login' && token) {
    next('/home')
    return
  }
  
  // 3. 已登录但未加载权限：预加载权限后再放行
  if (token && !localStorage.getItem('userPerms') && to.path.startsWith('/system')) {
    try {
      const { default: axios } = await import('axios')
      const permRes = await axios.get('/api/menu/perms')
      if (permRes.data.code === 200) {
        localStorage.setItem('userPerms', JSON.stringify(permRes.data.data))
      }
    } catch (e) {
      console.warn('预加载权限失败', e)
    }
    next({ ...to, replace: true })
    return
  }
  
  // 4. 权限验证：检查用户是否有访问该路由的权限
  if (to.meta.perms) {
    const userPerms = JSON.parse(localStorage.getItem('userPerms') || '[]')
    if (!userPerms.includes(to.meta.perms)) {
      next('/404')
      return
    }
  }
  
  // 5. 其他情况正常放行
  next()
})

export default router