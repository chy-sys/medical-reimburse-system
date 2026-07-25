<template>
  <el-card>
    <template #header>
      <div class="card-header">
        <span>定点医疗机构管理</span>
        <el-button type="primary" @click="openAdd" v-perm="'sys:org:add'">新增机构</el-button>
      </div>
    </template>

    <!-- 搜索区域 -->
    <el-form inline :model="search">
      <el-form-item label="机构名称">
        <el-input v-model="search.orgName" placeholder="请输入机构名称" clearable />
      </el-form-item>
      <el-form-item label="所属区域编码">
        <el-input v-model="search.areaCode" placeholder="请输入区域编码" clearable />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 数据表格 -->
    <el-table 
      :data="tableData" 
      border 
      stripe 
      style="margin-top: 15px"
      v-loading="loading"
      empty-text="暂无数据"
    >
      <el-table-column prop="orgId" label="ID" align="center" width="80" />
      <el-table-column prop="orgCode" label="机构编码" align="center" />
      <el-table-column prop="orgName" label="机构名称" align="center" />
      <el-table-column prop="areaCode" label="所属区域编码" align="center" />
      <el-table-column label="操作" align="center" width="220" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openEdit(row)" v-perm="'sys:org:edit'">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDel(row)" v-perm="'sys:org:delete'">删除</el-button>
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
      layout="total, sizes, prev, pager, next"
      style="margin-top: 15px; text-align: right"
    />

    <!-- 新增/编辑弹窗 -->
    <el-dialog 
      v-model="dialogVisible" 
      :title="title"
      width="500px"
      @close="handleDialogClose"
    >
      <el-form 
        ref="formRef" 
        :model="form" 
        :rules="rules"
        label-width="110px"
      >
        <el-form-item label="机构编码" prop="orgCode">
          <el-input 
            v-model="form.orgCode" 
            :disabled="isEdit" 
            placeholder="请输入机构编码"
          />
        </el-form-item>
        <el-form-item label="机构名称" prop="orgName">
          <el-input v-model="form.orgName" placeholder="请输入机构名称" />
        </el-form-item>
        <el-form-item label="所属区域编码" prop="areaCode">
          <el-input v-model="form.areaCode" placeholder="请输入区域编码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

// ========== 搜索与分页数据 ==========
const search = reactive({
  orgName: '',
  areaCode: ''
})
const tableData = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false) // 表格加载状态

// ========== 弹窗与表单数据 ==========
const dialogVisible = ref(false)
const title = ref('新增机构')
const isEdit = ref(false)
const submitLoading = ref(false) // 提交按钮加载状态
const formRef = ref(null)

// 表单初始值（用于重置）
const initForm = {
  orgId: null,
  orgCode: '',
  orgName: '',
  areaCode: ''
}
const form = reactive({ ...initForm })

// 表单校验规则
const rules = {
  orgCode: [
    { required: true, message: '请输入机构编码', trigger: 'blur' },
    { max: 50, message: '长度不能超过50个字符', trigger: 'blur' }
  ],
  orgName: [
    { required: true, message: '请输入机构名称', trigger: 'blur' },
    { max: 100, message: '长度不能超过100个字符', trigger: 'blur' }
  ],
  areaCode: [
    { required: true, message: '请输入所属区域编码', trigger: 'blur' }
  ]
}

// ========== 核心方法 ==========
// 加载列表数据
const loadData = async () => {
  loading.value = true
  try {
    const res = await axios.get('/api/medicalOrg/page', {
      params: {
        ...search,
        pageNum: pageNum.value,
        pageSize: pageSize.value
      }
    })
    if (res.data.code === 200) {
      tableData.value = res.data.data.records
      total.value = res.data.data.total
    } else {
      ElMessage.error(res.data.msg || '查询失败')
    }
  } catch (err) {
    ElMessage.error('网络请求失败，请稍后重试')
    console.error('查询机构列表异常：', err)
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pageNum.value = 1 // 搜索时重置到第一页
  loadData()
}

// 重置搜索
const handleReset = () => {
  // 批量重置搜索字段
  Object.keys(search).forEach(key => {
    search[key] = ''
  })
  pageNum.value = 1
  loadData()
}

// 页码变化
const pageChange = (val) => {
  pageNum.value = val
  loadData()
}

// 每页条数变化
const sizeChange = (val) => {
  pageSize.value = val
  pageNum.value = 1 // 切换每页条数时重置到第一页
  loadData()
}

// 打开新增弹窗
const openAdd = () => {
  isEdit.value = false
  title.value = '新增机构'
  dialogVisible.value = true
}

// 打开编辑弹窗
const openEdit = (row) => {
  isEdit.value = true
  title.value = '编辑机构'
  // 只赋值需要的字段，避免多余字段污染表单
  form.orgId = row.orgId
  form.orgCode = row.orgCode
  form.orgName = row.orgName
  form.areaCode = row.areaCode
  dialogVisible.value = true
}

// 弹窗关闭回调
const handleDialogClose = () => {
  // 重置表单值和校验状态
  formRef.value?.resetFields()
  // 恢复初始值（resetFields 会重置为表单初始值，这里兜底）
  Object.assign(form, initForm)
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    const valid = await formRef.value.validate()
    if (!valid) return

    submitLoading.value = true
    let res
    if (isEdit.value) {
      res = await axios.put('/api/medicalOrg', form)
    } else {
      res = await axios.post('/api/medicalOrg', form)
    }

    if (res.data.code === 200) {
      ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
      dialogVisible.value = false
      loadData()
    } else {
      ElMessage.error(res.data.msg || '操作失败')
    }
  } catch (err) {
    // 校验不通过或网络异常都进入这里
    if (err !== false) { // validate 失败返回 false，不提示错误
      ElMessage.error('网络请求失败，请稍后重试')
      console.error('提交表单异常：', err)
    }
  } finally {
    submitLoading.value = false
  }
}

// 删除操作
const handleDel = (row) => {
  ElMessageBox.confirm('确定要删除该机构吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await axios.delete(`/api/medicalOrg/${row.orgId}`)
      if (res.data.code === 200) {
        ElMessage.success('删除成功')
        loadData()
      } else {
        ElMessage.error(res.data.msg || '删除失败')
      }
    } catch (err) {
      ElMessage.error('网络请求失败，请稍后重试')
      console.error('删除机构异常：', err)
    }
  }).catch(() => {
    // 用户点击取消，不做任何操作
  })
}

onMounted(() => {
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