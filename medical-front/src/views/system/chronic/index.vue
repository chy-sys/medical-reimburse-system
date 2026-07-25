<template>
  <div class="chronic-disease-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>慢病基础病种字典</span>
          <el-button type="primary" @click="handleAdd" v-perm="'sys:chronic:add'">
            新增病种
          </el-button>
        </div>
      </template>

      <el-form inline :model="search">
        <el-form-item label="病种名称">
          <el-input v-model="search.diseaseName" placeholder="请输入病种名称" clearable
            @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" border stripe style="margin-top:15px" v-loading="loading">
        <el-table-column prop="diseaseId" label="病种ID" width="80" align="center" />
        <el-table-column prop="diseaseCode" label="疾病编码" min-width="140" align="center" />
        <el-table-column prop="diseaseName" label="疾病名称" min-width="200" align="center" />
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)" v-perm="'sys:chronic:edit'">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)" v-perm="'sys:chronic:delete'">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        @current-change="pageChange"
        @size-change="sizeChange"
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        layout="total,sizes,prev,pager,next,jumper"
        style="margin-top:15px;text-align:right"
      />

      <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px" destroy-on-close @close="resetForm">
        <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
          <el-form-item label="疾病编码" prop="diseaseCode">
            <el-input v-model="form.diseaseCode" :disabled="isEdit" placeholder="请输入疾病编码" />
          </el-form-item>
          <el-form-item label="疾病名称" prop="diseaseName">
            <el-input v-model="form.diseaseName" placeholder="请输入疾病名称" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm" :loading="submitLoading">确定</el-button>
        </template>
      </el-dialog>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

const search = reactive({ diseaseName: '' })
const tableData = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)

const dialogVisible = ref(false)
const dialogTitle = ref('新增病种')
const isEdit = ref(false)
const submitLoading = ref(false)
const formRef = ref(null)
const form = reactive({ diseaseId: null, diseaseCode: '', diseaseName: '' })

const rules = {
  diseaseCode: [{ required: true, message: '请输入疾病编码', trigger: 'blur' }],
  diseaseName: [{ required: true, message: '请输入疾病名称', trigger: 'blur' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await axios.get('/api/chronic/page', {
      params: { pageNum: pageNum.value, pageSize: pageSize.value, diseaseName: search.diseaseName }
    })
    if (res.data.code === 200) {
      tableData.value = res.data.data.records || []
      total.value = res.data.data.total || 0
    } else {
      ElMessage.error(res.data.msg)
    }
  } catch (err) {
    ElMessage.error('加载失败：' + err.message)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { pageNum.value = 1; loadData() }
const resetSearch = () => { search.diseaseName = ''; pageNum.value = 1; loadData() }
const pageChange = val => { pageNum.value = val; loadData() }
const sizeChange = val => { pageSize.value = val; pageNum.value = 1; loadData() }

const handleAdd = () => {
  isEdit.value = false; dialogTitle.value = '新增病种'
  form.diseaseId = null; form.diseaseCode = ''; form.diseaseName = ''
  dialogVisible.value = true
  setTimeout(() => formRef.value?.resetFields(), 0)
}

const handleEdit = row => {
  isEdit.value = true; dialogTitle.value = '编辑病种'
  form.diseaseId = row.diseaseId; form.diseaseCode = row.diseaseCode; form.diseaseName = row.diseaseName
  dialogVisible.value = true
  setTimeout(() => formRef.value?.resetFields(), 0)
}

const resetForm = () => {
  formRef.value?.resetFields()
  form.diseaseId = null; form.diseaseCode = ''; form.diseaseName = ''
}

const submitForm = async () => {
  if (!formRef.value) return
  submitLoading.value = true
  try {
    await formRef.value.validate()
    let res
    if (isEdit.value) {
      res = await axios.put('/api/chronic', form)
    } else {
      res = await axios.post('/api/chronic', form)
    }
    if (res.data.code === 200) {
      ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
      dialogVisible.value = false
      loadData()
    } else {
      ElMessage.error(res.data.msg || '操作失败')
    }
  } catch (err) {
    if (err !== false) ElMessage.error('操作失败：' + err.message)
  } finally {
    submitLoading.value = false
  }
}

const handleDelete = row => {
  ElMessageBox.confirm(`确定删除病种「${row.diseaseName}」？删除后关联慢病证将受影响`, '提示', {
    confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
  }).then(async () => {
    try {
      const res = await axios.delete(`/api/chronic/${row.diseaseId}`)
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

onMounted(loadData)
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>