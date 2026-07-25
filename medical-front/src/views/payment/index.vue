<template>
  <div class="payment-manage-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>参合缴费管理</span>
          <el-button type="primary" @click="openAdd" v-perm="'biz:payment:add'">
            新增缴费
          </el-button>
        </div>
      </template>
      
      <!-- 搜索 -->
      <el-form inline :model="search">
        <el-form-item label="农合证号">
          <el-input v-model="search.medicalCardNo"></el-input>
        </el-form-item>
        <el-form-item label="缴费年度">
          <el-select v-model="search.payYear" placeholder="请选择年度" clearable>
            <el-option label="2025" value="2025" />
            <el-option label="2024" value="2024" />
            <el-option label="2023" value="2023" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 表格 -->
      <el-table :data="tableData" border stripe style="margin-top:15px">
        <el-table-column prop="payId" label="缴费ID" align="center"/>
        <el-table-column prop="medicalCardNo" label="农合证号" align="center"/>
        <el-table-column prop="name" label="缴费人" align="center"/>
        <el-table-column prop="payAmount" label="缴费金额(元)" align="center"/>
        <el-table-column prop="payYear" label="缴费年度" align="center"/>
        <el-table-column prop="payTime" label="缴费时间" align="center"/>
        <el-table-column prop="realName" label="操作员" align="center"/>
        <el-table-column label="操作" align="center" width="150">
          <el-button size="small" type="danger" @click="del(row)" v-perm="'biz:payment:delete'">删除</el-button>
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
      
      <!-- 新增缴费弹窗 -->
      <el-dialog v-model="dialogVisible" title="新增缴费">
        <el-form ref="formRef" :model="form" label-width="110px">
          <el-form-item label="农合证号" prop="medicalCardNo">
            <el-input 
              v-model="form.medicalCardNo" 
              placeholder="请输入农合证号"
              @blur="queryPersonInfo"
            ></el-input>
          </el-form-item>
          <el-form-item label="缴费人" prop="name">
            <el-input v-model="form.name" disabled></el-input>
          </el-form-item>
          <el-form-item label="缴费金额(元)" prop="payAmount">
            <el-input-number v-model="form.payAmount" :min="0" precision="2" style="width: 100%;"></el-input-number>
          </el-form-item>
          <el-form-item label="缴费年度" prop="payYear">
            <el-select v-model="form.payYear" placeholder="请选择年度" style="width: 100%;">
              <el-option label="2025" value="2025" />
              <el-option label="2024" value="2024" />
              <el-option label="2023" value="2023" />
            </el-select>
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="dialogVisible=false">取消</el-button>
          <el-button type="primary" @click="submit">确定</el-button>
        </template>
      </el-dialog>
    </el-card>
  </div>
</template>

<script setup>
import {ref,reactive,onMounted} from 'vue'
import {ElMessage,ElMessageBox} from 'element-plus'
import {getPaymentPage, addPayment, deletePayment} from '@/api/business/payment'
import {getPersonByMedicalCardNo} from '@/api/business/person'

const search = reactive({medicalCardNo:'', payYear:''})
const tableData = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const formRef = ref(null)
const form = reactive({
  medicalCardNo: '',
  name: '',
  payAmount: 380.00, // 默认2025年缴费标准
  payYear: '2025'
})

// 根据农合证号查询人员信息
const queryPersonInfo = async () => {
  if (!form.medicalCardNo) {
    form.name = ''
    return
  }
  try {
    const res = await getPersonByMedicalCardNo(form.medicalCardNo)
    if (res.code === 200 && res.data) {
      form.name = res.data.name
    } else {
      ElMessage.warning('未找到该农合证号对应的人员')
      form.name = ''
    }
  } catch (err) {
    ElMessage.error('查询人员信息失败：' + err.message)
  }
}

const loadData = async()=>{
  try {
    const res = await getPaymentPage({
      ...search,
      pageNum: pageNum.value,
      pageSize: pageSize.value
    })
    if(res.code===200){
      tableData.value = res.data.records
      total.value = res.data.total
    }
  } catch {
    // 错误已在拦截器中处理
  }
}

const resetSearch = ()=>{
  search.medicalCardNo=''
  search.payYear=''
  loadData()
}

const pageChange = val=>{
  pageNum.value=val
  loadData()
}

const sizeChange = val=>{
  pageSize.value=val
  loadData()
}

const openAdd = ()=>{
  form.medicalCardNo=''
  form.name=''
  form.payAmount=380.00
  form.payYear='2025'
  dialogVisible.value=true
}

const submit = async()=>{
  await formRef.value.validate(async valid=>{
    if(!valid)return
    if (!form.name) {
      ElMessage.warning('请先输入有效的农合证号')
      return
    }
    try {
      const res = await addPayment(form)
      if(res.code===200){
        ElMessage.success('缴费登记成功')
        dialogVisible.value=false
        loadData()
      }
    } catch {
      // 错误已在拦截器中处理
    }
  })
}

const del = row=>{
  ElMessageBox.confirm('确定删除该缴费记录？此操作不可恢复').then(async()=>{
    try {
      const res = await deletePayment(row.payId)
      if(res.code===200){
        ElMessage.success('删除成功')
        loadData()
      }
    } catch {
      // 错误已在拦截器中处理
    }
  })
}

onMounted(()=>{
  loadData()
})
</script>

<style scoped>
.card-header{
  display:flex;
  justify-content:space-between;
  align-items:center
}
</style>