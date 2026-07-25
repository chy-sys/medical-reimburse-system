<template>
  <div class="apply-manage">
    <!-- 搜索区 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="queryParams" inline>
        <el-form-item label="农合证号" prop="medicalCardNo">
          <el-input v-model="queryParams.medicalCardNo" placeholder="请输入农合证号" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="审核状态" prop="auditStatus">
          <el-select v-model="queryParams.auditStatus" placeholder="请选择状态" clearable style="width: 160px">
            <el-option label="待审核" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已驳回" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="getList">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 操作区 + 表格 -->
    <el-card class="table-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>报销申请列表</span>
          <el-button type="primary" v-perm="'biz:apply:add'" @click="handleAdd">新增申请</el-button>
        </div>
      </template>

      <el-table :data="tableData" border stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="applyId" label="申请ID" width="80" align="center" />
        <el-table-column prop="applyNo" label="申请单号" min-width="160" align="center" />
        <el-table-column prop="medicalCardNo" label="农合证号" width="140" align="center" />
        <el-table-column prop="name" label="患者姓名" width="100" align="center" />
        <el-table-column prop="certificateNo" label="慢病证号" width="140" align="center" />
        <el-table-column prop="diseaseName" label="慢病类型" width="120" align="center" />
        <el-table-column prop="policyYear" label="政策年度" width="100" align="center" />
        <el-table-column prop="totalCost" label="总费用(元)" width="120" align="center">
          <template #default="{ row }">¥{{ row.totalCost }}</template>
        </el-table-column>
        <el-table-column prop="reimburseAmount" label="报销金额(元)" width="140" align="center">
          <template #default="{ row }">¥{{ row.reimburseAmount }}</template>
        </el-table-column>
        <el-table-column prop="auditStatusName" label="审核状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.auditStatus === 0" type="warning">待审核</el-tag>
            <el-tag v-else-if="row.auditStatus === 1" type="success">已通过</el-tag>
            <el-tag v-else type="danger">已驳回</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="applyTime" label="申请时间" width="170" align="center" />
        <el-table-column label="操作" width="220" align="center" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link v-perm="'biz:apply:edit'"
              :disabled="row.auditStatus !== 0" @click="handleEdit(row)">
              编辑
            </el-button>
            <el-button size="small" type="danger" link v-perm="'biz:apply:delete'"
              :disabled="row.auditStatus !== 0" @click="handleDelete(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        background
        @size-change="getList"
        @current-change="getList"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="650px" destroy-on-close @close="resetForm">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="110px">
        <el-form-item label="申请单号" prop="applyNo">
          <el-input v-model="form.applyNo" :disabled="isEdit" placeholder="请输入申请单号" />
        </el-form-item>
        <el-form-item label="农合证号" prop="medicalCardNo">
          <el-input v-model="form.medicalCardNo" placeholder="请输入农合证号" @blur="queryPersonAndCerts" />
        </el-form-item>
        <el-form-item label="患者姓名">
          <el-input v-model="form.personName" disabled placeholder="自动获取" />
        </el-form-item>
        <el-form-item label="慢病证" prop="certificateId">
          <el-select v-model="form.certificateId" placeholder="请选择有效的慢病证" style="width: 100%">
            <el-option
              v-for="cert in certOptions"
              :key="cert.certificateId"
              :label="`${cert.certificateNo} - ${cert.diseaseName || ''}`"
              :value="cert.certificateId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="报销政策" prop="policyId">
          <el-select v-model="form.policyId" placeholder="请选择报销政策年度" style="width: 100%">
            <el-option
              v-for="p in policyOptions"
              :key="p.policyId"
              :label="`${p.policyYear}年度 (封顶${p.capLine}元, 比例${(p.reimburseRatio * 100).toFixed(0)}%)`"
              :value="p.policyId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="总费用(元)" prop="totalCost">
          <el-input-number v-model="form.totalCost" :min="0" :precision="2" style="width: 100%" placeholder="请输入总费用" />
          <el-button type="primary" size="small" style="margin-top: 8px" @click="handleCalculateReimburse">
            计算报销金额
          </el-button>
        </el-form-item>
        <el-form-item label="报销金额(元)" prop="reimburseAmount">
          <el-input-number v-model="form.reimburseAmount" :min="0" :precision="2" style="width: 100%" disabled placeholder="系统自动计算" />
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  medicalCardNo: '',
  auditStatus: null
})

const tableData = ref([])
const total = ref(0)
const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const isEdit = ref(false)
const submitLoading = ref(false)
const policyOptions = ref([])
const certOptions = ref([])

const form = reactive({
  applyId: null,
  applyNo: '',
  medicalCardNo: '',
  personName: '',
  certificateId: null,
  policyId: null,
  totalCost: null,
  reimburseAmount: null
})

const rules = {
  applyNo: [{ required: true, message: '请输入申请单号', trigger: 'blur' }],
  medicalCardNo: [{ required: true, message: '请输入农合证号', trigger: 'blur' }],
  certificateId: [{ required: true, message: '请选择慢病证', trigger: 'change' }],
  policyId: [{ required: true, message: '请选择报销政策', trigger: 'change' }],
  totalCost: [{ required: true, message: '请输入总费用', trigger: 'blur' }]
}

// 获取政策列表
const loadPolicyOptions = async () => {
  try {
    const res = await axios.get('/api/policy/list')
    if (res.data.code === 200) {
      policyOptions.value = res.data.data || []
    }
  } catch (err) {
    ElMessage.error('获取政策列表失败')
  }
}

// 根据农合证号查询人员和慢病证
const queryPersonAndCerts = async () => {
  if (!form.medicalCardNo) {
    form.personName = ''
    certOptions.value = []
    return
  }
  try {
    // 查询人员信息
    const personRes = await axios.get(`/api/person/card/${form.medicalCardNo}`)
    if (personRes.data.code === 200 && personRes.data.data) {
      form.personName = personRes.data.data.name
    } else {
      form.personName = ''
    }
    // 查询有效慢病证
    const certRes = await axios.get(`/api/certificate/card/${form.medicalCardNo}`)
    if (certRes.data.code === 200) {
      certOptions.value = certRes.data.data || []
    } else {
      certOptions.value = []
    }
  } catch (err) {
    ElMessage.error('查询信息失败')
    form.personName = ''
    certOptions.value = []
  }
}

// 获取列表数据
const getList = async () => {
  loading.value = true
  try {
    const res = await axios.get('/api/apply/page', {
      params: {
        pageNum: queryParams.pageNum,
        pageSize: queryParams.pageSize,
        medicalCardNo: queryParams.medicalCardNo,
        auditStatus: queryParams.auditStatus
      }
    })
    if (res.data.code === 200) {
      tableData.value = res.data.data.records
      total.value = res.data.data.total
    } else {
      ElMessage.error(res.data.msg)
    }
  } catch (err) {
    ElMessage.error('获取列表失败')
  } finally {
    loading.value = false
  }
}

// 重置查询
const resetQuery = () => {
  queryParams.medicalCardNo = ''
  queryParams.auditStatus = null
  queryParams.pageNum = 1
  getList()
}

// 新增
const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增报销申请'
  Object.assign(form, {
    applyId: null,
    applyNo: '',
    medicalCardNo: '',
    personName: '',
    certificateId: null,
    policyId: null,
    totalCost: null,
    reimburseAmount: null
  })
  certOptions.value = []
  dialogVisible.value = true
}

// 编辑
const handleEdit = async (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑报销申请'
  try {
    const res = await axios.get(`/api/apply/${row.applyId}`)
    if (res.data.code === 200) {
      const data = res.data.data
      Object.assign(form, {
        applyId: data.applyId,
        applyNo: data.applyNo,
        medicalCardNo: data.medicalCardNo,
        personName: data.name || '',
        certificateId: data.certificateId,
        policyId: data.policyId,
        totalCost: data.totalCost,
        reimburseAmount: data.reimburseAmount
      })
      // 加载该农合证号下的有效慢病证
      await queryPersonAndCerts()
    } else {
      ElMessage.error(res.data.msg)
    }
  } catch (err) {
    ElMessage.error('获取详情失败')
  }
  dialogVisible.value = true
}

// 重置表单
const resetForm = () => {
  formRef.value?.resetFields()
}

// 计算报销金额
const handleCalculateReimburse = async () => {
  if (!form.policyId || !form.totalCost) {
    ElMessage.warning('请先选择报销政策并填写总费用')
    return
  }
  try {
    const res = await axios.get('/api/apply/calculate', {
      params: {
        totalCost: form.totalCost,
        policyId: form.policyId
      }
    })
    if (res.data.code === 200) {
      form.reimburseAmount = res.data.data
      ElMessage.success('计算成功')
    } else {
      ElMessage.error(res.data.msg)
    }
  } catch (err) {
    ElMessage.error('计算失败')
  }
}

// 提交表单
const submitForm = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      let res
      const payload = {
        applyId: form.applyId,
        applyNo: form.applyNo,
        medicalCardNo: form.medicalCardNo,
        certificateId: form.certificateId,
        policyId: form.policyId,
        totalCost: form.totalCost,
        reimburseAmount: form.reimburseAmount
      }
      if (isEdit.value) {
        res = await axios.put('/api/apply', payload)
      } else {
        res = await axios.post('/api/apply', payload)
      }
      if (res.data.code === 200) {
        ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
        dialogVisible.value = false
        getList()
      } else {
        ElMessage.error(res.data.msg || '操作失败')
      }
    } catch (err) {
      ElMessage.error('操作失败')
    } finally {
      submitLoading.value = false
    }
  })
}

// 删除
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该申请记录吗？只能删除待审核状态的申请', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await axios.delete(`/api/apply/${row.applyId}`)
      if (res.data.code === 200) {
        ElMessage.success('删除成功')
        getList()
      } else {
        ElMessage.error(res.data.msg)
      }
    } catch (err) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

onMounted(() => {
  loadPolicyOptions()
  getList()
})
</script>

<style scoped>
.apply-manage {
  padding: 20px;
}
.search-card {
  margin-bottom: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>