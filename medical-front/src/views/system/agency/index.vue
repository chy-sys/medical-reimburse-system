<template>
  <el-card>
    <template #header>
      <div class="card-header">
        <span>农合经办点管理</span>
        <el-button type="primary" @click="openAdd" v-perm="'sys:agency:add'">新增经办点</el-button>
      </div>
    </template>

    <!-- 搜索区 -->
    <el-form inline :model="searchForm">
      <el-form-item label="经办点名称">
        <el-input v-model="searchForm.agencyName" placeholder="请输入经办点名称" clearable />
      </el-form-item>
      <el-form-item label="所属区域编码">
        <el-input v-model="searchForm.areaCode" placeholder="请输入所属区域编码" clearable />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 数据表格 -->
    <el-table :data="tableData" border stripe style="margin-top: 15px" v-loading="loading">
      <el-table-column prop="agencyId" label="ID" align="center" width="80" />
      <el-table-column prop="agencyCode" label="经办点编码" align="center" />
      <el-table-column prop="agencyName" label="经办点名称" align="center" />
      <el-table-column prop="areaCode" label="所属区域编码" align="center" />
      <el-table-column label="操作" align="center" width="220" fixed="right">
        <el-button size="small" @click="openEdit(row)" v-perm="'sys:agency:edit'">编辑</el-button>
        <el-button size="small" type="danger" @click="handleDelete(row)" v-perm="'sys:agency:delete'">删除</el-button>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <el-pagination
      @current-change="handlePageChange"
      @size-change="handleSizeChange"
      v-model:current-page="pageNum"
      v-model:page-size="pageSize"
      :total="total"
      layout="total, sizes, prev, pager, next"
      style="margin-top: 15px; text-align: right"
    />

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px" :close-on-click-modal="false">
      <el-form 
        ref="formRef" 
        :model="form" 
        :rules="formRules" 
        label-width="110px"
      >
        <el-form-item label="经办点编码" prop="agencyCode">
          <el-input v-model="form.agencyCode" :disabled="isEdit" placeholder="请输入经办点编码" />
        </el-form-item>
        <el-form-item label="经办点名称" prop="agencyName">
          <el-input v-model="form.agencyName" placeholder="请输入经办点名称" />
        </el-form-item>
        <el-form-item label="所属区域编码" prop="areaCode">
          <el-input v-model="form.areaCode" placeholder="请输入所属区域编码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

// ========== 搜索相关 ==========
const searchForm = reactive({
  agencyName: '',
  areaCode: ''
})

// ========== 表格与分页 ==========
const tableData = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false) // 列表加载状态

// ========== 弹窗表单相关 ==========
const dialogVisible = ref(false)
const dialogTitle = ref('新增经办点')
const isEdit = ref(false)
const submitLoading = ref(false) // 提交按钮loading
const formRef = ref(null)

// 表单数据
const form = reactive({
  agencyId: null,
  agencyCode: '',
  agencyName: '',
  areaCode: ''
})

// 表单校验规则
const formRules = {
  agencyCode: [
    { required: true, message: '请输入经办点编码', trigger: 'blur' },
    { max: 50, message: '编码长度不能超过50位', trigger: 'blur' }
  ],
  agencyName: [
    { required: true, message: '请输入经办点名称', trigger: 'blur' },
    { max: 100, message: '名称长度不能超过100位', trigger: 'blur' }
  ],
  areaCode: [
    { required: true, message: '请输入所属区域编码', trigger: 'blur' }
  ]
}

// ========== 核心方法 ==========
/**
 * 加载列表数据
 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await axios.get('/api/agency/page', {
      params: {
        ...searchForm,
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
    console.error('查询经办点列表失败：', err)
    ElMessage.error('网络异常，查询失败')
  } finally {
    loading.value = false
  }
}

/**
 * 搜索：重置为第1页再查询
 */
const handleSearch = () => {
  pageNum.value = 1
  loadData()
}

/**
 * 重置搜索条件
 */
const handleReset = () => {
  searchForm.agencyName = ''
  searchForm.areaCode = ''
  pageNum.value = 1
  loadData()
}

/**
 * 页码切换
 */
const handlePageChange = (val) => {
  pageNum.value = val
  loadData()
}

/**
 * 每页条数切换
 */
const handleSizeChange = (val) => {
  pageSize.value = val
  pageNum.value = 1
  loadData()
}

/**
 * 打开新增弹窗
 */
const openAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增经办点'
  // 重置表单数据
  form.agencyId = null
  form.agencyCode = ''
  form.agencyName = ''
  form.areaCode = ''
  dialogVisible.value = true
  // DOM更新后重置表单校验状态
  nextTick(() => {
    formRef.value?.resetFields()
  })
}

/**
 * 打开编辑弹窗
 */
const openEdit = (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑经办点'
  // 仅赋值需要的字段，避免冗余字段污染
  form.agencyId = row.agencyId
  form.agencyCode = row.agencyCode
  form.agencyName = row.agencyName
  form.areaCode = row.areaCode
  dialogVisible.value = true
  nextTick(() => {
    formRef.value?.clearValidate()
  })
}

/**
 * 提交表单
 */
const handleSubmit = async () => {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    let res
    if (isEdit.value) {
      res = await axios.put('/api/agency', form)
    } else {
      res = await axios.post('/api/agency', form)
    }
    if (res.data.code === 200) {
      ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
      dialogVisible.value = false
      loadData()
    } else {
      ElMessage.error(res.data.msg || '操作失败')
    }
  } catch (err) {
    console.error('提交失败：', err)
    ElMessage.error('网络异常，操作失败')
  } finally {
    submitLoading.value = false
  }
}

/**
 * 删除操作
 */
const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该经办点？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await axios.delete(`/api/agency/${row.agencyId}`)
      if (res.data.code === 200) {
        ElMessage.success('删除成功')
        loadData()
      } else {
        ElMessage.error(res.data.msg || '删除失败')
      }
    } catch (err) {
      console.error('删除失败：', err)
      ElMessage.error('网络异常，删除失败')
    }
  }).catch(() => {
    // 捕获取消操作，避免控制台报错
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