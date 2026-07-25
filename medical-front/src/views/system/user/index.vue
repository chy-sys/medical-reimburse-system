<template>
  <div class="user-manage-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>用户管理</span>
          <el-button 
            type="primary" 
            @click="handleAdd" 
            v-perm="'sys:user:add'"
          >
            新增用户
          </el-button>
        </div>
      </template>
      
      <!-- 搜索区域 -->
      <el-form :model="searchForm" inline>
        <el-form-item label="用户名">
          <el-input v-model="searchForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input v-model="searchForm.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="getUserList">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 表格区域（添加空数据提示） -->
      <el-table 
        :data="userList" 
        border 
        stripe 
        style="width: 100%; margin-top: 20px;"
        empty-text="暂无用户数据"
      >
        <el-table-column prop="userId" label="用户ID" align="center" />
        <el-table-column prop="username" label="用户名" align="center" />
        <el-table-column prop="realName" label="真实姓名" align="center" />
        <el-table-column prop="roleName" label="角色" align="center" />
        <el-table-column prop="status" label="状态" align="center">
          <template #default="scope">
            <!-- ✅ 修复1：添加可选链操作符，防止row为undefined -->
            <el-tag :type="scope?.row?.status === 1 ? 'success' : 'danger'">
              {{ scope?.row?.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="300">
          <template #default="scope">
            <!-- ✅ 修复2：所有操作按钮都包裹在template中，统一添加空值保护 -->
            <el-button 
              size="small" 
              @click="handleEdit(scope.row)" 
              v-perm="'sys:user:edit'"
              :disabled="!scope.row"
            >
              编辑
            </el-button>
            <el-button 
              size="small" 
              type="warning" 
              @click="handleAssignRole(scope.row)" 
              v-perm="'sys:user:assign'"
              :disabled="!scope.row"
            >
              分配角色
            </el-button>
            <el-button 
              size="small" 
              :type="scope?.row?.status === 1 ? 'danger' : 'success'"
              @click="handleChangeStatus(scope.row)"
              v-perm="'sys:user:status'"
              :disabled="!scope.row"
            >
              {{ scope?.row?.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-button 
              size="small" 
              type="danger" 
              @click="handleDelete(scope.row)" 
              v-perm="'sys:user:delete'"
              :disabled="!scope.row"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="pageNum"
        :page-sizes="[10, 20, 50]"
        :page-size="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        style="margin-top: 20px; text-align: right;"
      />
    </el-card>

    <!-- 新增/编辑用户弹窗 -->
    <el-dialog 
      :title="dialogTitle" 
      v-model="dialogVisible" 
      width="500px"
      @close="resetForm"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" :disabled="isEdit" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="form.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="角色" prop="roleId">
          <el-select v-model="form.roleId" placeholder="请选择角色" style="width: 100%;">
            <el-option 
              v-for="role in roleList" 
              :key="role.roleId" 
              :label="role.roleName" 
              :value="role.roleId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="经办点" prop="agencyId">
          <el-input v-model="form.agencyId" placeholder="请输入经办点ID（可选）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="loading">确定</el-button>
      </template>
    </el-dialog>

    <!-- 分配角色弹窗 -->
    <el-dialog 
      title="分配角色" 
      v-model="assignRoleVisible" 
      width="400px"
    >
      <el-select 
        v-model="selectedRoleId" 
        placeholder="请选择角色" 
        style="width: 100%;"
      >
        <el-option 
          v-for="role in roleList" 
          :key="role.roleId" 
          :label="role.roleName" 
          :value="role.roleId"
        />
      </el-select>
      <template #footer>
        <el-button @click="assignRoleVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAssignRole" :loading="loading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

const searchForm = reactive({
  username: '',
  realName: ''
})
const userList = ref([])
const roleList = ref([]) // 角色列表
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)

// 新增/编辑弹窗
const dialogVisible = ref(false)
const dialogTitle = ref('新增用户')
const isEdit = ref(false)
const formRef = ref(null)
const form = reactive({
  userId: null,
  username: '',
  realName: '',
  roleId: null,
  agencyId: null
})
const rules = reactive({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  roleId: [
    { required: true, message: '请选择角色', trigger: 'change' }
  ]
})

// 分配角色弹窗
const assignRoleVisible = ref(false)
const currentUserId = ref(null)
const selectedRoleId = ref(null)

// ✅ 修复3：确保后端返回异常时数据始终为数组
const getUserList = async () => {
  try {
    const res = await axios.get('/api/user/page', {
      params: {
        pageNum: pageNum.value,
        pageSize: pageSize.value,
        username: searchForm.username,
        realName: searchForm.realName
      }
    })
    if (res.data.code === 200) {
      // 空值保护：即使后端返回null/undefined，也赋值为空数组
      userList.value = res.data.data?.records || []
      total.value = res.data.data?.total || 0
    } else {
      ElMessage.error(res.data.msg)
      // 接口失败时清空数据，避免残留旧数据
      userList.value = []
      total.value = 0
    }
  } catch (err) {
    ElMessage.error('获取用户列表失败：' + err.message)
    userList.value = []
    total.value = 0
  }
}

// 获取角色列表
const getRoleList = async () => {
  try {
    const res = await axios.get('/api/role/list')
    if (res.data.code === 200) {
      roleList.value = res.data.data || []
    } else {
      ElMessage.error(res.data.msg)
      roleList.value = []
    }
  } catch (err) {
    ElMessage.error('获取角色列表失败：' + err.message)
    roleList.value = []
  }
}

// 重置搜索
const resetSearch = () => {
  searchForm.username = ''
  searchForm.realName = ''
  getUserList()
}

// 分页事件
const handleSizeChange = (val) => {
  pageSize.value = val
  getUserList()
}
const handleCurrentChange = (val) => {
  pageNum.value = val
  getUserList()
}

// 新增用户
const handleAdd = () => {
  dialogTitle.value = '新增用户'
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

// 编辑用户
const handleEdit = (row) => {
  // ✅ 修复4：添加参数校验
  if (!row) {
    ElMessage.error('用户信息不存在')
    return
  }
  dialogTitle.value = '编辑用户'
  isEdit.value = true
  Object.assign(form, row)
  dialogVisible.value = true
}

// 提交新增/编辑
const submitForm = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    
    loading.value = true
    try {
      let res
      if (isEdit.value) {
        res = await axios.put('/api/user', form)
      } else {
        res = await axios.post('/api/user', form)
      }
      
      if (res.data.code === 200) {
        ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
        dialogVisible.value = false
        getUserList()
      } else {
        ElMessage.error(res.data.msg)
      }
    } catch (err) {
      ElMessage.error('操作失败：' + err.message)
    } finally {
      loading.value = false
    }
  })
}

// 重置表单
const resetForm = () => {
  formRef.value?.resetFields()
  form.userId = null
  form.username = ''
  form.realName = ''
  form.roleId = null
  form.agencyId = null
}

// 分配角色
const handleAssignRole = (row) => {
  if (!row) {
    ElMessage.error('用户信息不存在')
    return
  }
  currentUserId.value = row.userId
  selectedRoleId.value = row.roleId
  assignRoleVisible.value = true
}

// 提交分配角色
const submitAssignRole = async () => {
  if (!selectedRoleId.value) {
    ElMessage.warning('请选择角色')
    return
  }
  
  loading.value = true
  try {
    const res = await axios.put(`/api/user/assignRole/${currentUserId.value}`, null, {
      params: { roleId: selectedRoleId.value }
    })
    
    if (res.data.code === 200) {
      ElMessage.success('分配成功')
      assignRoleVisible.value = false
      getUserList()
    } else {
      ElMessage.error(res.data.msg)
    }
  } catch (err) {
    ElMessage.error('分配失败：' + err.message)
  } finally {
    loading.value = false
  }
}

// 修改用户状态
const handleChangeStatus = (row) => {
  if (!row) {
    ElMessage.error('用户信息不存在')
    return
  }
  const newStatus = row.status === 1 ? 0 : 1
  const text = newStatus === 1 ? '启用' : '禁用'
  
  ElMessageBox.confirm(`确定要${text}该用户吗？`, '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      const res = await axios.put(`/api/user/status/${row.userId}`, null, {
        params: { status: newStatus }
      })
      
      if (res.data.code === 200) {
        ElMessage.success(`${text}成功`)
        getUserList()
      } else {
        ElMessage.error(res.data.msg)
      }
    } catch (err) {
      ElMessage.error('操作失败：' + err.message)
    }
  })
}

// ✅ 修复5：删除方法接收row参数并添加校验
const handleDelete = (row) => {
  if (!row) {
    ElMessage.error('用户信息不存在')
    return
  }
  ElMessageBox.confirm('确定要删除该用户吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      const res = await axios.delete(`/api/user/${row.userId}`)
      
      if (res.data.code === 200) {
        ElMessage.success('删除成功')
        getUserList()
      } else {
        ElMessage.error(res.data.msg)
      }
    } catch (err) {
      ElMessage.error('删除失败：' + err.message)
    }
  })
}

onMounted(() => {
  getUserList()
  getRoleList()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>