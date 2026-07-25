<template>
  <div class="policy-manage-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>慢病政策管理</span>
          <el-button type="primary" @click="openAdd" v-perm="'biz:policy:add'">
            新增政策
          </el-button>
        </div>
      </template>

      <!-- 搜索区 -->
      <el-form inline :model="search">
        <el-form-item label="政策年度">
          <el-input v-model="search.policyYear" placeholder="请输入年度" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 表格区 -->
      <el-table :data="tableData" border stripe style="margin-top:15px" v-loading="loading">
        <el-table-column prop="policyId" label="政策ID" align="center" width="80" />
        <el-table-column prop="policyYear" label="政策年度" align="center" />
        <el-table-column prop="capLine" label="报销封顶线(元)" align="center">
          <template #default="scope">
            {{ Number(scope.row.capLine).toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="reimburseRatio" label="报销比例" align="center">
          <template #default="scope">
            {{ (Number(scope.row.reimburseRatio) * 100).toFixed(0) + '%' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="200" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="openEdit(scope.row)" v-perm="'biz:policy:edit'">编辑</el-button>
            <el-button size="small" type="danger" @click="del(scope.row)" v-perm="'biz:policy:delete'">删除</el-button>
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
        layout="total,sizes,prev,pager,next,jumper"
        style="margin-top:15px;text-align:right"
      />

      <!-- 新增/编辑弹窗 -->
      <el-dialog v-model="dialogVisible" :title="title" width="500px" destroy-on-close @close="resetForm">
        <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
          <el-form-item label="政策年度" prop="policyYear">
            <el-input v-model="form.policyYear" :disabled="isEdit" placeholder="请输入4位年度，如2025" maxlength="4" />
          </el-form-item>
          <el-form-item label="报销封顶线" prop="capLine">
            <el-input-number v-model="form.capLine" :min="0" :precision="2" style="width:100%" />
          </el-form-item>
          <el-form-item label="报销比例" prop="reimburseRatio">
            <el-input-number v-model="form.reimburseRatio" :min="0" :max="1" :step="0.05" :precision="2" style="width:100%" />
            <div style="font-size:12px;color:#909399;margin-top:5px">取值范围 0~1，例如 0.6 代表60%报销</div>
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
  policyYear: ''
})

// 表格与分页
const tableData = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)

// 弹窗相关
const dialogVisible = ref(false)
const title = ref('新增政策')
const isEdit = ref(false)
const submitLoading = ref(false)
const formRef = ref(null)

// 表单数据
const form = reactive({
  policyId: null,
  policyYear: '',
  capLine: 0,
  reimburseRatio: 0
})

// 表单校验规则
const rules = {
  policyYear: [
    { required: true, message: '请输入政策年度', trigger: 'blur' },
    { pattern: /^\d{4}$/, message: '请输入4位数字年度', trigger: 'blur' }
  ],
  capLine: [
    { required: true, message: '请输入报销封顶线', trigger: 'blur' }
  ],
  reimburseRatio: [
    { required: true, message: '请输入报销比例', trigger: 'blur' }
  ]
}

// ✅ 核心：加载列表，必须加 async + await
const loadData = async () => {
  loading.value = true
  try {
    const res = await axios.get('/api/policy/page', {
      params: {
        pageNum: pageNum.value,
        pageSize: pageSize.value,
        policyYear: search.policyYear
      }
    })
    // ✅ 统一用 res.data.code 判断，和其他页面保持一致
    if (res.data.code === 200) {
      tableData.value = res.data.data.records || []
      total.value = res.data.data.total || 0
    } else {
      ElMessage.error(res.data.msg || '查询失败')
    }
  } catch (err) {
    ElMessage.error('获取政策列表失败：' + err.message)
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pageNum.value = 1
  loadData()
}

// 重置搜索
const resetSearch = () => {
  search.policyYear = ''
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
  title.value = '新增政策'
  dialogVisible.value = true
  setTimeout(() => {
    formRef.value?.resetFields()
    form.capLine = 0
    form.reimburseRatio = 0
  }, 0)
}

// 打开编辑弹窗
const openEdit = row => {
  isEdit.value = true
  title.value = '编辑政策'
  dialogVisible.value = true
  setTimeout(() => {
    formRef.value?.resetFields()
    Object.assign(form, {
      policyId: row.policyId,
      policyYear: row.policyYear,
      capLine: Number(row.capLine),
      reimburseRatio: Number(row.reimburseRatio)
    })
  }, 0)
}

// 重置表单
const resetForm = () => {
  formRef.value?.resetFields()
  form.policyId = null
  form.policyYear = ''
  form.capLine = 0
  form.reimburseRatio = 0
}

// 提交表单
const submit = async () => {
  if (!formRef.value) return
  submitLoading.value = true
  try {
    await formRef.value.validate()
    let res
    if (isEdit.value) {
      res = await axios.put('/api/policy', form)
    } else {
      res = await axios.post('/api/policy', form)
    }
    if (res.data.code === 200) {
      ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
      dialogVisible.value = false
      loadData()
    } else {
      ElMessage.error(res.data.msg || '操作失败')
    }
  } catch (err) {
    if (err !== false) {
      ElMessage.error('操作失败：' + err.message)
    }
  } finally {
    submitLoading.value = false
  }
}

// 删除
const del = row => {
  ElMessageBox.confirm('确定删除该政策？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await axios.delete(`/api/policy/${row.policyId}`)
      if (res.data.code === 200) {
        ElMessage.success('删除成功')
        loadData()
      } else {
        ElMessage.error(res.data.msg || '删除失败')
      }
    } catch (err) {
      ElMessage.error('删除失败：' + err.message)
    }
  }).catch(() => {})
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