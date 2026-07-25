<template>
  <div class="role-manage-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>角色管理</span>
          <el-button type="primary" @click="handleAdd" v-perm="'sys:role:add'">
            新增角色
          </el-button>
        </div>
      </template>
      
      <el-table :data="roleList" border stripe style="width: 100%; margin-top: 20px;">
        <el-table-column prop="roleId" label="角色ID" align="center" />
        <el-table-column prop="roleName" label="角色名称" align="center" />
        <el-table-column prop="roleCode" label="角色编码" align="center" />
        <!-- 修复：补充作用域插槽，解决 scope 未定义报错 -->
        <el-table-column label="操作" align="center" width="250">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)" v-perm="'sys:role:edit'">
              编辑
            </el-button>
            <el-button size="small" type="warning" @click="handleAssignMenu(scope.row)" v-perm="'sys:role:perm'">
              分配权限
            </el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)" v-perm="'sys:role:delete'">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑角色弹窗 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="500px" @close="resetForm">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="form.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色编码" prop="roleCode">
          <el-input v-model="form.roleCode" :disabled="isEdit" placeholder="请输入角色编码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="loading">确定</el-button>
      </template>
    </el-dialog>

    <!-- 分配权限弹窗 -->
    <el-dialog title="分配菜单权限" v-model="assignMenuVisible" width="600px" @close="resetTreeCheck">
      <el-tree
        ref="treeRef"
        :data="menuTree"
        show-checkbox
        node-key="menuId"
        default-expand-all
        :props="{ label: 'menuName', children: 'children' }"
      />
      <template #footer>
        <el-button @click="assignMenuVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAssignMenu" :loading="loading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted, nextTick } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

const roleList = ref([])
const menuTree = ref([])
const loading = ref(false)

// 新增/编辑弹窗
const dialogVisible = ref(false)
const dialogTitle = ref('新增角色')
const isEdit = ref(false)
const formRef = ref(null)
const form = reactive({
  roleId: null,
  roleName: '',
  roleCode: ''
})

const rules = reactive({
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleCode: [{ required: true, message: '请输入角色编码', trigger: 'blur' }]
})

// 分配权限弹窗
const assignMenuVisible = ref(false)
const currentRoleId = ref(null)
const treeRef = ref(null)

// 获取角色列表
const getRoleList = async () => {
  try {
    const res = await axios.get('/api/role/list')
    if (res.data.code === 200) {
      roleList.value = res.data.data || []
    } else {
      ElMessage.error(res.data.msg)
    }
  } catch (err) {
    ElMessage.error('获取角色列表失败：' + err.message)
  }
}

// 获取菜单树
const getMenuTree = async () => {
  try {
    const res = await axios.get('/api/menu/tree')
    if (res.data.code === 200) {
      menuTree.value = res.data.data || []
    }
  } catch (err) {
    ElMessage.error('获取菜单树失败：' + err.message)
  }
}

// 新增角色
const handleAdd = () => {
  dialogTitle.value = '新增角色'
  isEdit.value = false
  dialogVisible.value = true
  // 优化：弹窗DOM渲染完成后再重置表单，保证resetFields生效
  nextTick(() => {
    resetForm()
  })
}

// 编辑角色
const handleEdit = (row) => {
  dialogTitle.value = '编辑角色'
  isEdit.value = true
  dialogVisible.value = true
  // 优化：精准赋值，避免row中多余字段污染表单
  nextTick(() => {
    form.roleId = row.roleId
    form.roleName = row.roleName
    form.roleCode = row.roleCode
  })
}

// 提交新增/编辑
const submitForm = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    
    loading.value = true
    try {
      let res
      if (isEdit.value) {
        res = await axios.put('/api/role', form)
      } else {
        res = await axios.post('/api/role', form)
      }
      
      if (res.data.code === 200) {
        ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
        dialogVisible.value = false
        getRoleList()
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
  form.roleId = null
  form.roleName = ''
  form.roleCode = ''
}

// 重置树勾选状态
const resetTreeCheck = () => {
  treeRef.value?.setCheckedKeys([])
  currentRoleId.value = null
}

// 分配权限
const handleAssignMenu = async (row) => {
  currentRoleId.value = row.roleId
  assignMenuVisible.value = true
  
  // 获取该角色已有的菜单ID
  try {
    const res = await axios.get(`/api/role/menuIds/${row.roleId}`)
    if (res.data.code === 200) {
      // 等待树组件渲染完成后设置勾选
      await nextTick()
      treeRef.value.setCheckedKeys(res.data.data || [])
    }
  } catch (err) {
    ElMessage.error('获取角色权限失败：' + err.message)
  }
}

// 提交分配权限
const submitAssignMenu = async () => {
  // 修复：合并全选节点 + 半选父节点，避免丢失父级菜单ID
  const checkedKeys = treeRef.value.getCheckedKeys()
  const halfCheckedKeys = treeRef.value.getHalfCheckedKeys()
  const allMenuIds = [...checkedKeys, ...halfCheckedKeys]

  loading.value = true
  try {
    const res = await axios.put(`/api/role/assignMenu/${currentRoleId.value}`, allMenuIds)
    if (res.data.code === 200) {
      ElMessage.success('权限分配成功')
      assignMenuVisible.value = false
      // 刷新当前用户权限（如果是给自己分配）
      // 优化：本地存储读取加容错，避免空值解析报错
      const userInfoStr = localStorage.getItem('userInfo')
      const currentUser = userInfoStr ? JSON.parse(userInfoStr) : {}
      if (currentUser.roleId === currentRoleId.value) {
        localStorage.removeItem('userPerms')
        window.location.reload()
      }
    } else {
      ElMessage.error(res.data.msg)
    }
  } catch (err) {
    ElMessage.error('分配失败：' + err.message)
  } finally {
    loading.value = false
  }
}

// 删除角色
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该角色吗？删除后关联用户将失去权限', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      const res = await axios.delete(`/api/role/${row.roleId}`)
      if (res.data.code === 200) {
        ElMessage.success('删除成功')
        getRoleList()
      } else {
        ElMessage.error(res.data.msg)
      }
    } catch (err) {
      ElMessage.error('删除失败：' + err.message)
    }
  })
}

onMounted(() => {
  getRoleList()
  getMenuTree()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>