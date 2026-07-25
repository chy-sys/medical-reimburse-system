<template>
  <div class="audit-manage-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>报销审核管理</span>
        </div>
      </template>
      
      <!-- 搜索区域 -->
      <el-form :inline="true" :model="search">
        <el-form-item label="农合证号">
          <el-input v-model="search.medicalCardNo" placeholder="请输入农合证号" clearable></el-input>
        </el-form-item>
        <el-form-item label="审核状态">
          <el-select v-model="search.auditStatus" placeholder="请选择状态" clearable style="width: 150px">
            <el-option label="待审核" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已驳回" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 数据表格 -->
      <el-table 
        :data="tableData" 
        border 
        stripe 
        v-loading="tableLoading"
        style="margin-top: 15px; width: 100%"
      >
        <el-table-column prop="applyId" label="申请ID" align="center" width="80"/>
        <el-table-column prop="applyNo" label="申请单号" align="center" min-width="160"/>
        <el-table-column prop="medicalCardNo" label="农合证号" align="center" min-width="140"/>
        <el-table-column prop="name" label="患者姓名" align="center" width="100"/>
        <el-table-column prop="diseaseName" label="慢病类型" align="center" min-width="120"/>
        <el-table-column prop="totalCost" label="总费用(元)" align="right" width="110"/>
        <el-table-column prop="reimburseAmount" label="报销金额(元)" align="right" width="120"/>
        <el-table-column prop="applyTime" label="申请时间" align="center" min-width="160"/>
        <el-table-column prop="auditStatusName" label="审核状态" align="center" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.auditStatus === 0 ? 'warning' : scope.row.auditStatus === 1 ? 'success' : 'danger'">
              {{ scope.row.auditStatusName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="220" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="viewDetail(scope.row)" v-perm="'biz:audit:query'">详情</el-button>
            <el-button 
              size="small" 
              type="primary" 
              @click="openAudit(scope.row)" 
              v-perm="'biz:audit:operate'"
              :disabled="scope.row.auditStatus !== 0"
            >审核</el-button>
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
        style="margin-top: 15px; text-align: right"
      />
      
      <!-- 审核弹窗 -->
      <el-dialog v-model="auditVisible" title="报销审核" width="600px" :close-on-click-modal="false">
        <el-descriptions :column="2" border style="margin-bottom: 20px;">
          <el-descriptions-item label="申请单号">{{ currentApply.applyNo }}</el-descriptions-item>
          <el-descriptions-item label="患者姓名">{{ currentApply.name }}</el-descriptions-item>
          <el-descriptions-item label="总费用">{{ currentApply.totalCost }} 元</el-descriptions-item>
          <el-descriptions-item label="报销金额">{{ currentApply.reimburseAmount }} 元</el-descriptions-item>
        </el-descriptions>
        
        <el-form ref="auditFormRef" :model="auditForm" label-width="100px" :rules="auditRules">
          <el-form-item label="审核结果" prop="auditResult">
            <el-radio-group v-model="auditForm.auditResult">
              <el-radio :value="1">通过</el-radio>
              <el-radio :value="2">驳回</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="审核意见" prop="auditOpinion">
            <el-input 
              v-model="auditForm.auditOpinion" 
              type="textarea" 
              :rows="3" 
              placeholder="请输入审核意见，驳回时必填"
              maxlength="200"
              show-word-limit
            ></el-input>
          </el-form-item>
        </el-form>
        
        <template #footer>
          <el-button @click="auditVisible = false">取消</el-button>
          <el-button type="primary" @click="submitAudit" :loading="loading">提交审核</el-button>
        </template>
      </el-dialog>
      
      <!-- 详情弹窗 -->
      <el-dialog v-model="detailVisible" title="报销申请详情" width="700px">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="申请单号">{{ detail.applyNo }}</el-descriptions-item>
          <el-descriptions-item label="农合证号">{{ detail.medicalCardNo }}</el-descriptions-item>
          <el-descriptions-item label="患者姓名">{{ detail.name }}</el-descriptions-item>
          <el-descriptions-item label="慢病类型">{{ detail.diseaseName }}</el-descriptions-item>
          <el-descriptions-item label="总费用">{{ detail.totalCost }} 元</el-descriptions-item>
          <el-descriptions-item label="报销金额">{{ detail.reimburseAmount }} 元</el-descriptions-item>
          <el-descriptions-item label="申请时间">{{ detail.applyTime }}</el-descriptions-item>
          <el-descriptions-item label="审核状态">{{ detail.auditStatusName }}</el-descriptions-item>
        </el-descriptions>
        
        <div class="audit-history" style="margin-top: 20px;">
          <h4>审核历史</h4>
          <el-table :data="auditHistory" border stripe style="margin-top: 10px;">
            <el-table-column prop="auditTime" label="审核时间" align="center" min-width="160"/>
            <el-table-column prop="auditorName" label="审核人" align="center" width="120"/>
            <el-table-column prop="auditResultName" label="审核结果" align="center" width="100">
              <template #default="scope">
                <el-tag :type="scope.row.auditResult === 1 ? 'success' : 'danger'">
                  {{ scope.row.auditResultName }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="auditOpinion" label="审核意见" align="center" min-width="200"/>
          </el-table>
        </div>
      </el-dialog>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { getApplyPage, getApplyDetail } from '@/api/business/apply'
import { getAuditHistory, auditApply } from '@/api/business/audit'

// 搜索条件
const search = reactive({
  medicalCardNo: '',
  auditStatus: null
})

// 表格相关
const tableData = ref([])
const tableLoading = ref(false)
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 审核弹窗相关
const auditVisible = ref(false)
const loading = ref(false)
const currentApply = ref({
  applyNo: '',
  name: '',
  totalCost: 0,
  reimburseAmount: 0
})
const auditFormRef = ref(null)
const auditForm = reactive({
  applyId: null,
  auditResult: 1,
  auditOpinion: ''
})

// 审核表单校验规则
const validateOpinion = (rule, value, callback) => {
  if (auditForm.auditResult === 2 && !value?.trim()) {
    callback(new Error('驳回申请时必须填写审核意见'))
  } else {
    callback()
  }
}
const auditRules = reactive({
  auditResult: [{ required: true, message: '请选择审核结果', trigger: 'change' }],
  auditOpinion: [{ validator: validateOpinion, trigger: 'blur' }]
})

// 详情弹窗相关
const detailVisible = ref(false)
const detail = ref({
  applyNo: '',
  medicalCardNo: '',
  name: '',
  diseaseName: '',
  totalCost: 0,
  reimburseAmount: 0,
  applyTime: '',
  auditStatusName: ''
})
const auditHistory = ref([])

// 加载列表数据
const loadData = async () => {
  tableLoading.value = true
  try {
    const res = await getApplyPage({
      ...search,
      pageNum: pageNum.value,
      pageSize: pageSize.value
    })
    if (res.code === 200) {
      tableData.value = res.data.records
      total.value = res.data.total
    } else {
      ElMessage.error(res.msg)
    }
  } catch (err) {
    ElMessage.error('加载数据失败：' + err.message)
  } finally {
    tableLoading.value = false
  }
}

// 重置搜索
const resetSearch = () => {
  Object.assign(search, {
    medicalCardNo: '',
    auditStatus: null
  })
  pageNum.value = 1
  loadData()
}

// 分页切换
const pageChange = val => {
  pageNum.value = val
  loadData()
}

const sizeChange = val => {
  pageSize.value = val
  pageNum.value = 1
  loadData()
}

// 打开审核弹窗
const openAudit = (row) => {
  currentApply.value = row
  auditForm.applyId = row.applyId
  auditForm.auditResult = 1
  auditForm.auditOpinion = ''
  auditVisible.value = true
  // 清除上一次的校验状态
  nextTick(() => {
    auditFormRef.value?.resetFields()
  })
}

// 提交审核
const submitAudit = async () => {
  try {
    await auditFormRef.value.validate()
  } catch {
    return
  }

  loading.value = true
  try {
    const res = await auditApply(auditForm)
    if (res.code === 200) {
      ElMessage.success('审核成功')
      auditVisible.value = false
      loadData()
    } else {
      ElMessage.error(res.msg)
    }
  } catch (err) {
    ElMessage.error('审核失败：' + err.message)
  } finally {
    loading.value = false
  }
}

// 查看详情
const viewDetail = async (row) => {
  try {
    const detailRes = await getApplyDetail(row.applyId)
    if (detailRes.code === 200) {
      detail.value = detailRes.data
      
      // 加载审核历史
      const auditRes = await getAuditHistory(row.applyId)
      if (auditRes.code === 200) {
        auditHistory.value = auditRes.data
      }
      
      detailVisible.value = true
    } else {
      ElMessage.error(detailRes.msg)
    }
  } catch (err) {
    ElMessage.error('获取详情失败：' + err.message)
  }
}

onMounted(loadData)
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.audit-history h4 {
  margin-bottom: 10px;
  color: #303133;
  font-size: 14px;
  font-weight: 600;
}
</style>