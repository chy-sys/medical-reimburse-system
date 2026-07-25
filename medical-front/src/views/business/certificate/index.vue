<template>
  <div class="certificate-manage-container">
    <!-- ==================== 顶部统计卡片 ==================== -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card stat-valid">
          <div class="stat-value">{{ statData.validCount }}</div>
          <div class="stat-label">有效证件</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card stat-expired">
          <div class="stat-value">{{ statData.expiredCount }}</div>
          <div class="stat-label">过期证件</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card stat-cancelled">
          <div class="stat-value">{{ statData.cancelledCount }}</div>
          <div class="stat-label">注销证件</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card stat-total">
          <div class="stat-value">{{ total }}</div>
          <div class="stat-label">证件总数</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- ==================== 搜索区 ==================== -->
    <el-card class="search-card" shadow="never">
      <el-form :model="queryParams" inline>
        <el-form-item label="农合证号">
          <el-input v-model="queryParams.medicalCardNo" placeholder="扫描/输入农合证号" clearable style="width:180px"
            @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="患者姓名">
          <el-input v-model="queryParams.name" placeholder="请输入姓名" clearable style="width:140px" />
        </el-form-item>
        <el-form-item label="慢病类型">
          <el-select v-model="queryParams.diseaseId" placeholder="请选择" clearable style="width:160px">
            <el-option v-for="d in diseaseOptions" :key="d.diseaseId" :label="d.diseaseName" :value="d.diseaseId" />
          </el-select>
        </el-form-item>
        <el-form-item label="证件状态">
          <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width:120px">
            <el-option label="有效" :value="1" />
            <el-option label="过期" :value="2" />
            <el-option label="注销" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="登记时间">
          <el-date-picker v-model="dateRange" type="daterange" range-separator="至" start-placeholder="开始日期"
            end-placeholder="结束日期" value-format="YYYY-MM-DD" style="width:240px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
          <el-button type="success" @click="exportExcel" v-perm="'biz:cert:list'">
            导出Excel
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- ==================== 表格区 ==================== -->
    <el-card class="table-card" shadow="never">
      <template #header>
        <div class="card-header">
          <span>慢病证列表</span>
          <div>
            <el-button type="primary" @click="handleAdd" v-perm="'biz:cert:add'">
              新增慢病证
            </el-button>
            <el-button @click="showStatistics = true">统计查询</el-button>
          </div>
        </div>
      </template>

      <el-table :data="tableData" border stripe style="width:100%" v-loading="loading" @row-dblclick="printCert">
        <el-table-column type="index" label="序号" width="55" align="center" />
        <el-table-column prop="certificateNo" label="慢病证编号" width="160" align="center" show-overflow-tooltip />
        <el-table-column prop="medicalCardNo" label="农合证号" width="140" align="center" />
        <el-table-column prop="name" label="患者姓名" width="100" align="center" />
        <el-table-column prop="diseaseName" label="慢病类型" min-width="130" align="center" />
        <el-table-column prop="areaName" label="所属区域" min-width="120" align="center" show-overflow-tooltip />
        <el-table-column prop="startTime" label="生效日期" width="110" align="center" />
        <el-table-column prop="endTime" label="失效日期" width="110" align="center" />
        <el-table-column label="证件状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success">有效</el-tag>
            <el-tag v-else-if="row.status === 2" type="warning">过期</el-tag>
            <el-tag v-else type="danger">注销</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operatorName" label="经办人" width="100" align="center" />
        <el-table-column label="操作" width="280" align="center" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link @click="handleEdit(row)" v-perm="'biz:cert:edit'">
              编辑
            </el-button>
            <el-button size="small" type="warning" link @click="handleRenew(row)" v-perm="'biz:cert:edit'"
              :disabled="row.status === 3">
              续期
            </el-button>
            <el-button size="small" type="info" link @click="printCert(row)">
              打印
            </el-button>
            <el-button size="small" type="danger" link @click="handleCancel(row)" v-perm="'biz:cert:delete'"
              :disabled="row.status === 3">
              注销
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination :current-page="queryParams.pageNum" :page-size="queryParams.pageSize"
        :total="total" :page-sizes="[10, 20, 50, 100]" layout="total, sizes, prev, pager, next, jumper" background
        @size-change="handleSizeChange" @current-change="handleCurrentChange" style="margin-top:20px; justify-content:flex-end" />
    </el-card>

    <!-- ==================== 新增/编辑弹窗 ==================== -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="650px" destroy-on-close @close="resetForm">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="110px">
        <el-form-item label="农合证号/身份证" prop="medicalCardNo">
          <el-input v-model="form.medicalCardNo" placeholder="输入农合证号或身份证号，自动检索参合信息"
            @blur="queryPersonByCard" :disabled="isEdit">
            <template #append>
              <el-button @click="queryPersonByCard" :loading="queryPersonLoading">
                检索
              </el-button>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="患者姓名">
          <el-input v-model="form.personName" disabled placeholder="自动获取" />
        </el-form-item>
        <el-form-item label="身份证号">
          <el-input v-model="form.idCard" disabled placeholder="自动获取" />
        </el-form-item>
        <el-form-item label="家庭信息">
          <el-input v-model="form.familyInfo" disabled placeholder="自动获取" />
        </el-form-item>
        <el-form-item label="参合状态">
          <el-tag v-if="form.isParticipated" type="success">已参合</el-tag>
          <el-tag v-else-if="form.medicalCardNo" type="danger">未参合 - 禁止办证</el-tag>
          <span v-else style="color:#909399">请先检索人员信息</span>
        </el-form-item>
        <el-form-item label="慢病类型" prop="diseaseId">
          <el-select v-model="form.diseaseId" placeholder="请选择慢病分类" style="width:100%">
            <el-option v-for="d in diseaseOptions" :key="d.diseaseId" :label="`${d.diseaseName} (${d.diseaseCode})`"
              :value="d.diseaseId" />
          </el-select>
        </el-form-item>
        <el-form-item label="慢病证编号" prop="certificateNo">
          <el-input v-model="form.certificateNo" placeholder="系统自动生成或手动输入" />
          <el-button size="small" style="margin-top:5px" @click="generateCertNo">自动生成编号</el-button>
        </el-form-item>
        <el-form-item label="生效日期" prop="startTime">
          <el-date-picker v-model="form.startTime" type="date" placeholder="选择生效日期" value-format="YYYY-MM-DD"
            style="width:100%" />
        </el-form-item>
        <el-form-item label="失效日期" prop="endTime">
          <el-date-picker v-model="form.endTime" type="date" placeholder="选择失效日期" value-format="YYYY-MM-DD"
            style="width:100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitLoading"
          :disabled="!form.isParticipated && !isEdit">
          确定
        </el-button>
      </template>
    </el-dialog>

    <!-- ==================== 打印弹窗（标准化慢病证模板） ==================== -->
    <el-dialog v-model="printVisible" title="慢病证打印预览" width="750px" destroy-on-close>
      <div id="printArea" class="cert-print-template" v-if="printData">
        <div class="cert-border">
          <div class="cert-header">
            <h2>慢性病管理专用证</h2>
            <p class="cert-agency">{{ userInfo.agencyName || '乡镇农合经办机构' }}</p>
          </div>
          <div class="cert-body">
           <table class="cert-info-table">
              <tbody>
                <tr>
                  <td class="label">证件编号</td>
                  <td class="value" colspan="3">{{ printData.certificateNo }}</td>
                </tr>
                <tr>
                  <td class="label">患者姓名</td>
                  <td class="value">{{ printData.name }}</td>
                  <td class="label">性别</td>
                  <td class="value">{{ printData.genderName || '-' }}</td>
                </tr>
                <tr>
                  <td class="label">身份证号</td>
                  <td class="value">{{ printData.idCard || '-' }}</td>
                  <td class="label">农合证号</td>
                  <td class="value">{{ printData.medicalCardNo }}</td>
                </tr>
                <tr>
                  <td class="label">家庭住址</td>
                  <td class="value" colspan="3">{{ printData.areaName || '-' }}</td>
                </tr>
                <tr>
                  <td class="label">慢病类型</td>
                  <td class="value">{{ printData.diseaseName }}</td>
                  <td class="label">疾病编码</td>
                  <td class="value">{{ printData.diseaseCode || '-' }}</td>
                </tr>
                <tr>
                  <td class="label">有效期限</td>
                  <td class="value" colspan="3">{{ printData.startTime }} 至 {{ printData.endTime }}</td>
                </tr>
                <tr>
                  <td class="label">经办机构</td>
                  <td class="value">{{ userInfo.agencyName || '-' }}</td>
                  <td class="label">经办人</td>
                  <td class="value">{{ printData.operatorName || userInfo.realName || '-' }}</td>
                </tr>
                <tr>
                  <td class="label">登记时间</td>
                  <td class="value" colspan="3">{{ printData.createTime || '-' }}</td>
                </tr>
              </tbody>
            </table>
          </div>
          <div class="cert-footer">
            <p>此证为慢性病报销凭证，请妥善保管</p>
            <p>证件状态：<span :class="printData.status === 1 ? 'valid' : printData.status === 2 ? 'expired' : 'cancelled'">
                {{ printData.statusName || '有效' }}</span></p>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="printVisible = false">关闭</el-button>
        <el-button type="primary" @click="doPrint">打印证件</el-button>
      </template>
    </el-dialog>

    <!-- ==================== 统计查询弹窗 ==================== -->
    <el-dialog v-model="showStatistics" title="慢病证统计查询" width="800px" destroy-on-close>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-card shadow="never">
            <template #header>按病种统计慢病证数量</template>
            <el-table :data="diseaseStats" border stripe max-height="350">
              <el-table-column prop="diseaseName" label="慢病类型" align="center" />
              <el-table-column prop="diseaseCode" label="疾病编码" align="center" />
              <el-table-column prop="certCount" label="办证数量" align="center">
                <template #default="{ row }">
                  <el-tag type="primary">{{ row.certCount }}</el-tag>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card shadow="never">
            <template #header>证件状态分布</template>
            <div class="stat-detail">
              <el-statistic title="有效" :value="statData.validCount" value-style="color:#67c23a" />
              <el-statistic title="过期" :value="statData.expiredCount" value-style="color:#e6a23c" />
              <el-statistic title="注销" :value="statData.cancelledCount" value-style="color:#f56c6c" />
            </div>
          </el-card>
        </el-col>
      </el-row>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'
import {
  getCertPage, addCert, updateCert, cancelCert,
  statByDisease, statStatus, exportCertData
} from '@/api/business/certificate'

// ========== 查询参数 ==========
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  medicalCardNo: '',
  name: '',
  diseaseId: null,
  status: null
})
const dateRange = ref([])

// ========== 表格数据 ==========
const tableData = ref([])
const total = ref(0)
const loading = ref(false)

// ========== 统计数据 ==========
const statData = reactive({ validCount: 0, expiredCount: 0, cancelledCount: 0 })
const diseaseStats = ref([])
const showStatistics = ref(false)

// ========== 弹窗相关 ==========
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const formRef = ref(null)
const submitLoading = ref(false)
const queryPersonLoading = ref(false)

const form = reactive({
  certificateId: null,
  certificateNo: '',
  medicalCardNo: '',
  personName: '',
  idCard: '',
  familyInfo: '',
  isParticipated: false,
  diseaseId: null,
  startTime: '',
  endTime: '',
  status: 1
})

const rules = {
  medicalCardNo: [{ required: true, message: '请输入农合证号', trigger: 'blur' }],
  diseaseId: [{ required: true, message: '请选择慢病类型', trigger: 'change' }],
  certificateNo: [{ required: true, message: '请输入/生成慢病证编号', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择生效日期', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择失效日期', trigger: 'change' }]
}

// ========== 打印相关 ==========
const printVisible = ref(false)
const printData = ref(null)
const userInfo = ref({})
const diseaseOptions = ref([])

// ========== 生命周期 ==========
onMounted(() => {
  const stored = localStorage.getItem('userInfo')
  if (stored) {
    // 修复1：给空catch加上错误打印
    try { 
      userInfo.value = JSON.parse(stored) 
    } catch (err) {
      console.error('解析本地用户信息失败', err)
    }
  }
  loadDiseaseOptions()
  getList()
  loadStats()
})

// ========== API调用 ==========
// 慢病分类下拉
const loadDiseaseOptions = async () => {
  try {
    const res = await axios.get('/api/chronic/list')
    if (res.data.code === 200) {
      diseaseOptions.value = res.data.data || []
    }
  } catch { ElMessage.error('获取慢病分类失败') }
}

// 加载列表
const getList = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    const res = await getCertPage(params)
    if (res.code === 200) {
      tableData.value = res.data.records
      total.value = res.data.total
    } else {
      ElMessage.error(res.msg)
    }
  } catch (err) {
    ElMessage.error('获取列表失败：' + err.message)
  } finally {
    loading.value = false
  }
}

// 统计加载
const loadStats = async () => {
  try {
    const res = await statStatus()
    if (res.code === 200 && res.data) {
      statData.validCount = res.data.validCount || 0
      statData.expiredCount = res.data.expiredCount || 0
      statData.cancelledCount = res.data.cancelledCount || 0
    }
    const diseaseRes = await statByDisease()
    if (diseaseRes.code === 200) {
      diseaseStats.value = diseaseRes.data || []
    }
  } catch (err) {
    console.error('加载统计数据失败', err)
  }
}

// 根据农合证号检索人员
const queryPersonByCard = async () => {
  if (!form.medicalCardNo) {
    resetPersonFields()
    return
  }
  queryPersonLoading.value = true
  try {
    // 查询人员信息
    const personRes = await axios.get(`/api/person/card/${form.medicalCardNo}`)
    if (personRes.data.code === 200 && personRes.data.data) {
      const person = personRes.data.data
      form.personName = person.name || ''
      form.idCard = person.idCard || ''

      // 查询家庭信息
      if (person.familyId) {
        try {
          const familyRes = await axios.get(`/api/person/family/${person.familyId}`)
          if (familyRes.data.code === 200) {
            form.familyInfo = `家庭编号:${person.familyId}`
          }
          // 修复2：给空catch加上错误打印
        } catch (err) {
          console.error('查询家庭信息失败', err)
        }
      }

      // 人员档案存在即视为已参合，允许办理慢病证
      form.isParticipated = true
    } else {
      resetPersonFields()
      ElMessage.warning('未找到该农合证号对应的人员信息')
    }
  } catch (err) {
    resetPersonFields()
    ElMessage.error('检索人员信息失败：' + err.message)
  } finally {
    queryPersonLoading.value = false
  }
}

const resetPersonFields = () => {
  form.personName = ''
  form.idCard = ''
  form.familyInfo = ''
  form.isParticipated = false
}

// 自动生成慢病证编号
const generateCertNo = () => {
  const now = new Date()
  const y = now.getFullYear()
  const m = String(now.getMonth() + 1).padStart(2, '0')
  const d = String(now.getDate()).padStart(2, '0')
  const rand = Math.floor(Math.random() * 9000) + 1000
  form.certificateNo = `MC${y}${m}${d}${rand}`
}

// ========== 操作按钮 ==========
const handleSearch = () => {
  queryParams.pageNum = 1
  getList()
}

const handleSizeChange = (val) => {
  queryParams.pageSize = val
  queryParams.pageNum = 1
  getList()
}

const handleCurrentChange = (val) => {
  queryParams.pageNum = val
  getList()
}

const resetQuery = () => {
  queryParams.medicalCardNo = ''
  queryParams.name = ''
  queryParams.diseaseId = null
  queryParams.status = null
  dateRange.value = []
  queryParams.pageNum = 1
  getList()
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增慢病证'
  Object.assign(form, {
    certificateId: null,
    certificateNo: '',
    medicalCardNo: '',
    personName: '',
    idCard: '',
    familyInfo: '',
    isParticipated: false,
    diseaseId: null,
    startTime: '',
    endTime: '',
    status: 1
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑慢病证'
  Object.assign(form, {
    certificateId: row.certificateId,
    certificateNo: row.certificateNo,
    medicalCardNo: row.medicalCardNo,
    personName: row.name || '',
    idCard: row.idCard || '',
    familyInfo: row.familyCode ? `户主:${row.householderName || ''}` : '',
    isParticipated: true,
    diseaseId: row.diseaseId,
    startTime: row.startTime,
    endTime: row.endTime,
    status: row.status
  })
  dialogVisible.value = true
}

const handleRenew = (row) => {
  // 续期：延长有效期
  isEdit.value = true
  dialogTitle.value = '续期慢病证'
  Object.assign(form, {
    certificateId: row.certificateId,
    certificateNo: row.certificateNo,
    medicalCardNo: row.medicalCardNo,
    personName: row.name || '',
    idCard: row.idCard || '',
    familyInfo: row.familyCode ? `户主:${row.householderName || ''}` : '',
    isParticipated: true,
    diseaseId: row.diseaseId,
    startTime: row.endTime,  // 从原失效日期开始
    endTime: '',             // 用户重新选择
    status: row.status
  })
  dialogVisible.value = true
}

const handleCancel = (row) => {
  ElMessageBox.confirm(
    `确定要注销慢病证「${row.certificateNo}」吗？注销后将无法用于报销。`,
    '注销确认',
    { confirmButtonText: '确定注销', cancelButtonText: '取消', type: 'warning' }
  ).then(async () => {
    try {
      const res = await cancelCert(row.certificateId)
      if (res.code === 200) {
        ElMessage.success('证件已注销')
        getList()
        loadStats()
      } else {
        ElMessage.error(res.msg)
      }
    } catch (err) {
      ElMessage.error('注销失败：' + err.message)
    }
  }).catch(() => {
    // 用户点击取消，不做任何操作
    return
  })
}

const submitForm = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return

    if (!isEdit.value && !form.isParticipated) {
      ElMessage.error('未参合人员禁止办理慢病证')
      return
    }

    submitLoading.value = true
    try {
      const payload = {
        certificateId: form.certificateId,
        certificateNo: form.certificateNo,
        medicalCardNo: form.medicalCardNo,
        diseaseId: form.diseaseId,
        startTime: form.startTime,
        endTime: form.endTime
      }
      let res
      if (isEdit.value) {
        res = await updateCert(payload)
      } else {
        res = await addCert(payload)
      }
      if (res.code === 200) {
        ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
        dialogVisible.value = false
        getList()
        loadStats()
      } else {
        ElMessage.error(res.msg || '操作失败')
      }
    } catch (err) {
      ElMessage.error('操作失败：' + err.message)
    } finally {
      submitLoading.value = false
    }
  })
}

const resetForm = () => {
  formRef.value?.resetFields()
}

// ========== 打印功能 ==========
const printCert = (row) => {
  printData.value = {
    ...row,
    genderName: row.genderName || (row.gender === 1 ? '男' : row.gender === 2 ? '女' : '-'),
    statusName: row.status === 1 ? '有效' : row.status === 2 ? '过期' : '注销'
  }
  printVisible.value = true
}

const doPrint = () => {
  const printContent = document.getElementById('printArea')
  if (!printContent) return
  const win = window.open('', '_blank', 'width=750,height=600')
  win.document.write(`
    <html>
    <head>
      <title>慢病证打印</title>
      <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: 'SimSun', serif; padding: 40px; }
        .cert-border { border: 3px solid #1a3a5c; padding: 30px; max-width: 650px; margin: 0 auto; }
        .cert-header { text-align: center; border-bottom: 2px solid #1a3a5c; padding-bottom: 15px; margin-bottom: 20px; }
        .cert-header h2 { font-size: 24px; color: #1a3a5c; letter-spacing: 5px; }
        .cert-agency { font-size: 14px; color: #666; margin-top: 5px; }
        .cert-info-table { width: 100%; border-collapse: collapse; }
        .cert-info-table td { border: 1px solid #1a3a5c; padding: 10px 12px; font-size: 14px; }
        .cert-info-table .label { background: #f0f5ff; font-weight: bold; width: 20%; text-align: right; color: #1a3a5c; }
        .cert-info-table .value { width: 30%; }
        .cert-footer { text-align: center; margin-top: 20px; font-size: 13px; color: #666; }
        .cert-footer .valid { color: #67c23a; font-weight: bold; }
        .cert-footer .expired { color: #e6a23c; font-weight: bold; }
        .cert-footer .cancelled { color: #f56c6c; font-weight: bold; }
        @media print { body { padding: 0; } .cert-border { border: 2px solid #000; } }
      </style>
    </head>
    <body>${printContent.innerHTML}</body>
    </html>
  `)
  win.document.close()
  setTimeout(() => {
    win.print()
    win.close()
  }, 500)
}

// ========== 导出Excel ==========
const exportExcel = async () => {
  try {
    const params = { ...queryParams }
    delete params.pageNum
    delete params.pageSize
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    const res = await exportCertData(params)
    if (res.code === 200 && res.data && res.data.length > 0) {
      // 生成CSV并下载
      const headers = ['慢病证编号', '农合证号', '患者姓名', '身份证号', '慢病类型', '疾病编码',
        '家庭编号', '户主姓名', '所属区域', '证件状态', '生效日期', '失效日期', '经办人']
      const keys = ['certificateNo', 'medicalCardNo', 'name', 'idCard', 'diseaseName', 'diseaseCode',
        'familyCode', 'householderName', 'areaName', 'statusName', 'startTime', 'endTime', 'operatorName']

      let csv = '\uFEFF' + headers.join(',') + '\n'
      res.data.forEach(row => {
        csv += keys.map(k => {
          let v = (row[k] || '').toString()
          if (v.includes(',') || v.includes('"')) { v = `"${v.replace(/"/g, '""')}"` }
          return v
        }).join(',') + '\n'
      })

      const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' })
      const link = document.createElement('a')
      link.href = URL.createObjectURL(blob)
      link.download = `慢病证登记台账_${new Date().toISOString().slice(0, 10)}.csv`
      link.click()
      ElMessage.success('导出成功')
    } else {
      ElMessage.warning('没有可导出的数据')
    }
  } catch (err) {
    ElMessage.error('导出失败：' + err.message)
  }
}
</script>

<style scoped>
.certificate-manage-container {
  padding: 20px;
}

.stat-row {
  margin-bottom: 20px;
}

.stat-card {
  text-align: center;
  cursor: default;
}

.stat-card .stat-value {
  font-size: 32px;
  font-weight: bold;
}

.stat-card .stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
}

.stat-valid .stat-value {
  color: #67c23a;
}

.stat-expired .stat-value {
  color: #e6a23c;
}

.stat-cancelled .stat-value {
  color: #f56c6c;
}

.stat-total .stat-value {
  color: #409eff;
}

.search-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

/* 打印模板样式 */
.cert-print-template .cert-border {
  border: 3px solid #1a3a5c;
  padding: 30px;
}

.cert-print-template .cert-header {
  text-align: center;
  border-bottom: 2px solid #1a3a5c;
  padding-bottom: 15px;
  margin-bottom: 20px;
}

.cert-print-template .cert-header h2 {
  font-size: 24px;
  color: #1a3a5c;
  letter-spacing: 5px;
  margin: 0;
}

.cert-print-template .cert-agency {
  font-size: 14px;
  color: #666;
  margin-top: 5px;
}

.cert-print-template .cert-info-table {
  width: 100%;
  border-collapse: collapse;
}

.cert-print-template .cert-info-table td {
  border: 1px solid #1a3a5c;
  padding: 10px 12px;
  font-size: 14px;
}

.cert-print-template .cert-info-table .label {
  background: #f0f5ff;
  font-weight: bold;
  width: 20%;
  text-align: right;
  color: #1a3a5c;
}

.cert-print-template .cert-info-table .value {
  width: 30%;
}

.cert-print-template .cert-footer {
  text-align: center;
  margin-top: 20px;
  font-size: 13px;
  color: #666;
}

.cert-print-template .cert-footer .valid {
  color: #67c23a;
  font-weight: bold;
}

.cert-print-template .cert-footer .expired {
  color: #e6a23c;
  font-weight: bold;
}

.cert-print-template .cert-footer .cancelled {
  color: #f56c6c;
  font-weight: bold;
}

.stat-detail {
  display: flex;
  justify-content: space-around;
  padding: 20px 0;
}
</style>