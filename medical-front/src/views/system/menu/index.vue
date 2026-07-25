<template>
  <div class="menu-manage-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>菜单管理</span>
          <el-button type="primary" @click="handleAdd" v-perm="'sys:menu:add'">
            新增菜单
          </el-button>
        </div>
      </template>
      
      <el-table 
        :data="menuTree" 
        border 
        stripe 
        style="width: 100%; margin-top: 20px;" 
        row-key="menuId"
        default-expand-all
        v-loading="getListLoading"
      >
        <el-table-column prop="menuName" label="菜单名称" align="left" />
        <el-table-column prop="path" label="路由地址" align="center" />
        <el-table-column prop="component" label="组件路径" align="center" />
        <el-table-column prop="perms" label="权限标识" align="center" />
        <el-table-column prop="sort" label="排序" align="center" width="80" />
        <el-table-column label="操作" align="center" width="200">
          <!-- 修复：作用域插槽获取行数据 -->
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)" v-perm="'sys:menu:edit'">
              编辑
            </el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)" v-perm="'sys:menu:delete'">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑菜单弹窗 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="600px" @close="resetForm">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="父级菜单" prop="parentId">
          <el-select v-model="form.parentId" placeholder="请选择父级菜单" style="width: 100%;">
            <el-option label="顶级菜单" :value="0" />
            <el-option 
              v-for="menu in menuOptions" 
              :key="menu.menuId" 
              :label="menu.menuName" 
              :value="menu.menuId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="菜单名称" prop="menuName">
          <el-input v-model="form.menuName" placeholder="请输入菜单名称" />
        </el-form-item>
        <el-form-item label="菜单类型" prop="menuType">
          <el-radio-group v-model="form.menuType">
            <el-radio :label="1">目录</el-radio>
            <el-radio :label="2">菜单</el-radio>
            <el-radio :label="3">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="路由地址" prop="path" v-if="form.menuType !== 3">
          <el-input v-model="form.path" placeholder="请输入路由地址" />
        </el-form-item>
        <el-form-item label="组件路径" prop="component" v-if="form.menuType === 2">
          <el-input v-model="form.component" placeholder="请输入前端组件路径" />
        </el-form-item>
        <el-form-item label="权限标识" prop="perms" v-if="form.menuType === 3">
          <el-input v-model="form.perms" placeholder="如：sys:menu:add" />
        </el-form-item>
        <el-form-item label="菜单图标" prop="icon" v-if="form.menuType !== 3">
          <el-input v-model="form.icon" placeholder="请输入图标名称" />
        </el-form-item>
        <el-form-item label="排序号" prop="sort">
          <el-input-number v-model="form.sort" :min="0" style="width: 100%;" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted, computed, watch } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

const menuTree = ref([])
const getListLoading = ref(false)
const submitLoading = ref(false)

// 新增/编辑弹窗
const dialogVisible = ref(false)
const dialogTitle = ref('新增菜单')
const isEdit = ref(false)
const formRef = ref(null)
const form = reactive({
  menuId: null,
  parentId: 0,
  menuName: '',
  menuType: 2,
  path: '',
  component: '',
  perms: '',
  icon: '',
  sort: 0
})

// 动态校验规则
const rules = reactive({
  menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  menuType: [{ required: true, message: '请选择菜单类型', trigger: 'change' }],
  path: [{ required: true, message: '请输入路由地址', trigger: 'blur' }],
  component: [{ required: true, message: '请输入组件路径', trigger: 'blur' }],
  perms: [{ required: true, message: '请输入权限标识', trigger: 'blur' }]
})

// 监听菜单类型变化，清空对应字段避免无效数据提交
watch(() => form.menuType, (newType) => {
  if (newType === 3) {
    // 切换为按钮，清空目录/菜单专属字段
    form.path = ''
    form.component = ''
    form.icon = ''
  } else if (newType === 1) {
    // 切换为目录，清空菜单专属字段
    form.component = ''
    form.perms = ''
  } else if (newType === 2) {
    // 切换为菜单，清空按钮专属字段
    form.perms = ''
  }
})

// 递归获取指定菜单的所有子节点ID（用于编辑时过滤父级选项）
const getAllChildIds = (menuList, targetId) => {
  const ids = []
  const findChildren = (menus) => {
    menus.forEach(menu => {
      if (menu.menuId === targetId) {
        // 找到目标菜单，递归收集其所有子节点
        const collect = (children) => {
          children.forEach(child => {
            ids.push(child.menuId)
            if (child.children?.length) collect(child.children)
          })
        }
        if (menu.children?.length) collect(menu.children)
      } else if (menu.children?.length) {
        findChildren(menu.children)
      }
    })
  }
  findChildren(menuList)
  // 同时排除自身
  ids.push(targetId)
  return ids
}

// 计算菜单选项（带层级缩进，编辑时排除自身和子节点）
const menuOptions = computed(() => {
  const options = []
  const excludeIds = isEdit.value ? getAllChildIds(menuTree.value, form.menuId) : []
  
  const flatten = (menus, level = 0) => {
    menus.forEach(menu => {
      // 只保留目录和菜单，排除按钮；编辑时排除自身和所有子节点
      if (menu.menuType !== 3 && !excludeIds.includes(menu.menuId)) {
        // 根据层级添加缩进，体现父子关系
        const prefix = level > 0 ? '　'.repeat(level) + '├─ ' : ''
        options.push({ 
          menuId: menu.menuId, 
          menuName: prefix + menu.menuName 
        })
        if (menu.children && menu.children.length > 0) {
          flatten(menu.children, level + 1)
        }
      }
    })
  }
  flatten(menuTree.value)
  return options
})

// 获取菜单树
const getMenuTree = async () => {
  getListLoading.value = true
  try {
    const res = await axios.get('/api/menu/tree')
    if (res.data.code === 200) {
      menuTree.value = res.data.data || []
    } else {
      ElMessage.error(res.data.msg)
    }
  } catch (err) {
    ElMessage.error('获取菜单树失败：' + err.message)
  } finally {
    getListLoading.value = false
  }
}

// 新增菜单
const handleAdd = () => {
  dialogTitle.value = '新增菜单'
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

// 编辑菜单
const handleEdit = (row) => {
  dialogTitle.value = '编辑菜单'
  isEdit.value = true
  // 深拷贝避免直接修改表格数据
  Object.assign(form, JSON.parse(JSON.stringify(row)))
  dialogVisible.value = true
}

// 提交新增/编辑
const submitForm = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    
    submitLoading.value = true
    try {
      let res
      if (isEdit.value) {
        res = await axios.put('/api/menu', form)
      } else {
        res = await axios.post('/api/menu', form)
      }
      
      if (res.data.code === 200) {
        ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
        dialogVisible.value = false
        getMenuTree()
        // 刷新本地权限缓存
        localStorage.removeItem('userPerms')
      } else {
        ElMessage.error(res.data.msg)
      }
    } catch (err) {
      ElMessage.error('操作失败：' + err.message)
    } finally {
      submitLoading.value = false
    }
  })
}

// 重置表单
const resetForm = () => {
  formRef.value?.resetFields()
  // 重置为初始默认值
  Object.assign(form, {
    menuId: null,
    parentId: 0,
    menuName: '',
    menuType: 2,
    path: '',
    component: '',
    perms: '',
    icon: '',
    sort: 0
  })
}

// 删除菜单
const handleDelete = (row) => {
  // 前置校验：存在子菜单则禁止删除
  if (row.children && row.children.length > 0) {
    ElMessage.warning('该菜单下存在子菜单，请先删除子菜单后再操作')
    return
  }

  ElMessageBox.confirm('确定要删除该菜单吗？删除后所有角色将失去该权限', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      const res = await axios.delete(`/api/menu/${row.menuId}`)
      if (res.data.code === 200) {
        ElMessage.success('删除成功')
        getMenuTree()
        localStorage.removeItem('userPerms')
      } else {
        ElMessage.error(res.data.msg)
      }
    } catch (err) {
      ElMessage.error('删除失败：' + err.message)
    }
  })
}

onMounted(() => {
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