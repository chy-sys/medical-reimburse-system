<template>
  <div class="department-manage-container">
    <el-card v-loading="loading">
      <template #header>
        <div class="card-header">
          <span>科室管理</span>
          <el-button type="primary" @click="openAdd" v-perm="'sys:dept:add'">
            新增科室
          </el-button>
        </div>
      </template>
      
      <!-- 搜索区 -->
      <el-form inline :model="search">
        <el-form-item label="科室名称">
          <el-input v-model="search.deptName" placeholder="请输入科室名称" clearable />
        </el-form-item>
        <el-form-item label="所属医疗机构">
          <el-select v-model="search.orgId" placeholder="请选择医疗机构" clearable style="width: 200px">
            <el-option 
              v-for="org in orgList" 
              :key="org.orgId" 
              :label="org.orgName" 
              :value="org.orgId"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 表格区 -->
      <el-table :data="tableData" border stripe style="margin-top:15px">
        <el-table-column prop="deptId" label="ID" align="center" width="80" />
        <el-table-column prop="deptCode" label="科室编码" align="center" />
        <el-table-column prop="deptName" label="科室名称" align="center" />
        <el-table-column prop="orgName" label="所属机构" align="center" />
        <el-table-column prop="sort" label="排序" align="center" width="100" />
        <el-table-column label="操作" align="center" width="220" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openEdit(row)" v-perm="'sys:dept:edit'">编辑</el-button>
            <el-button size="small" type="danger" @click="del(row)" v-perm="'sys:dept:delete'">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <el-pagination
        @current-change="pageChange"
        @size-change="sizeChange"
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        layout="total,sizes,prev,pager,next"
        style="margin-top:15px;text-align:right"
      />
      
      <!-- 新增/编辑弹窗 -->
      <el-dialog v-model="dialogVisible" :title="title" width="500px" destroy-on-close>
        <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
          <el-form-item label="科室编码" prop="deptCode">
            <el-input v-model="form.deptCode" :disabled="isEdit" placeholder="请输入科室编码" />
          </el-form-item>
          <el-form-item label="科室名称" prop="deptName">
            <el-input v-model="form.deptName" placeholder="请输入科室名称" />
          </el-form-item>
          <el-form-item label="所属医疗机构" prop="orgId">
            <el-select v-model="form.orgId" placeholder="请选择医疗机构" style="width: 100%;">
              <el-option 
                v-for="org in orgList" 
                :key="org.orgId" 
                :label="org.orgName" 
                :value="org.orgId"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="排序号" prop="sort">
            <el-input-number v-model="form.sort" :min="0" style="width: 100%;" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submit" :loading="submitLoading">确定</el-button>
        </template>
      </el-dialog>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

// 搜索条件
const search = reactive({
  deptName: '',
  orgId: null
})

// 表格与分页
const tableData = ref([])
const orgList = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)

// 弹窗相关
const dialogVisible = ref(false)
const title = ref('新增科室')
const isEdit = ref(false)
const submitLoading = ref(false)
const formRef = ref(null)

// 表单数据
const form = reactive({
  deptId: null,
  deptCode: '',
  deptName: '',
  orgId: null,
  sort: 0
})

// 表单校验规则
const rules = {
  deptCode: [
    { required: true, message: '请输入科室编码', trigger: 'blur' },
    { max: 50, message: '科室编码长度不能超过50位', trigger: 'blur' }
  ],
  deptName: [
    { required: true, message: '请输入科室名称', trigger: 'blur' },
    { max: 100, message: '科室名称长度不能超过100位', trigger: 'blur' }
  ],
  orgId: [
    { required: true, message: '请选择所属医疗机构', trigger: 'change' }
  ],
  sort: [
    { required: true, message: '请输入排序号', trigger: 'blur' }
  ]
}

// 加载医疗机构下拉列表
const loadOrgList = async () => {
  try {
    const res = await axios.get('/api/medicalOrg/page', {
      params: { pageNum: 1, pageSize: 1000 }
    })
    if (res.data.code === 200) {
      orgList.value = res.data.data.records || []
    } else {
      ElMessage.error(res.data.msg || '加载医疗机构失败')
    }
  } catch (err) {
    ElMessage.error('加载医疗机构失败：' + err.message)
  }
}

// 加载科室列表
const loadData = async () => {
  loading.value = true
  try {
    const res = await axios.get('/api/department/page', {
      params: {
        ...search,
        pageNum: pageNum.value,
        pageSize: pageSize.value
      }
    })
    if (res.data.code === 200) {
      tableData.value = res.data.data.records || []
      total.value = res.data.data.total || 0
    } else {
      ElMessage.error(res.data.msg || '加载科室列表失败')
    }
  } catch (err) {
    ElMessage.error('加载科室列表失败：' + err.message)
  } finally {
    loading.value = false
  }
}

// 搜索（回到第1页）
const handleSearch = () => {
  pageNum.value = 1
  loadData()
}

// 重置搜索
const resetSearch = () => {
  search.deptName = ''
  search.orgId = null
  pageNum.value = 1
  loadData()
}

// 页码切换
const pageChange = val => {
  pageNum.value = val
  loadData()
}

// 每页条数切换
const sizeChange = val => {
  pageSize.value = val
  pageNum.value = 1
  loadData()
}

// 打开新增弹窗
const openAdd = () => {
  isEdit.value = false
  title.value = '新增科室'
  dialogVisible.value = true
  // 延迟重置，确保弹窗DOM已渲染
  setTimeout(() => {
    formRef.value?.resetFields()
    form.sort = 0
  }, 0)
}

// 打开编辑弹窗
const openEdit = row => {
  isEdit.value = true
  title.value = '编辑科室'
  dialogVisible.value = true
  setTimeout(() => {
    formRef.value?.resetFields()
    // 统一字段类型，避免下拉框回显失败
    Object.assign(form, {
      deptId: row.deptId,
      deptCode: row.deptCode,
      deptName: row.deptName,
      orgId: Number(row.orgId),
      sort: row.sort ?? 0
    })
  }, 0)
}

// 提交表单
const submit = async () => {
  if (!formRef.value) return
  submitLoading.value = true
  try {
    const valid = await formRef.value.validate()
    if (!valid) return

    let res
    if (isEdit.value) {
      res = await axios.put('/api/department', form)
    } else {
      res = await axios.post('/api/department', form)
    }

    if (res.data.code === 200) {
      ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
      dialogVisible.value = false
      loadData()
    } else {
      ElMessage.error(res.data.msg || '操作失败')
    }
  } catch (err) {
    // 校验不通过会返回 false，仅对真实异常做提示
    if (err !== false) {
      ElMessage.error('操作失败：' + err.message)
    }
  } finally {
    submitLoading.value = false
  }
}

// 删除科室
const del = row => {
  ElMessageBox.confirm('确定删除该科室？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await axios.delete(`/api/department/${row.deptId}`)
      if (res.data.code === 200) {
        ElMessage.success('删除成功')
        loadData()
      } else {
        ElMessage.error(res.data.msg || '删除失败')
      }
    } catch (err) {
      ElMessage.error('删除失败：' + err.message)
    }
  }).catch(() => {
    // 用户点击取消，不做额外处理
  })
}

onMounted(() => {
  loadOrgList()
  loadData()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>