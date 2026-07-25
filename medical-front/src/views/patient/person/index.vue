<template>
  <div class="person-manage-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>参合人员档案管理</span>
          <el-button type="primary" @click="openAdd" v-perm="'biz:person:add'">
            新增人员
          </el-button>
        </div>
      </template>
      
      <!-- 搜索 -->
      <el-form inline :model="search">
        <el-form-item label="姓名">
          <el-input v-model="search.name" placeholder="请输入姓名"></el-input>
        </el-form-item>
        <el-form-item label="身份证号">
          <el-input v-model="search.idCard" placeholder="请输入身份证号"></el-input>
        </el-form-item>
        <el-form-item label="农合证号">
          <el-input v-model="search.medicalCardNo" placeholder="请输入农合证号"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 表格 -->
      <el-table :data="tableData" border stripe style="margin-top:15px">
        <el-table-column prop="personId" label="人员ID" align="center"/>
        <el-table-column prop="medicalCardNo" label="农合证号" align="center"/>
        <el-table-column prop="name" label="姓名" align="center"/>
        <el-table-column prop="genderName" label="性别" align="center"/>
        <el-table-column prop="age" label="年龄" align="center"/>
        <el-table-column prop="idCard" label="身份证号" align="center"/>
        <el-table-column prop="phone" label="联系电话" align="center"/>
        <el-table-column prop="familyCode" label="家庭编号" align="center"/>
        <el-table-column prop="householderName" label="户主姓名" align="center"/>
        <el-table-column label="操作" align="center" width="220">
          <template #default="scope">
            <el-button size="small" @click="openEdit(scope.row)" v-perm="'biz:person:edit'">编辑</el-button>
            <el-button size="small" type="danger" @click="del(scope.row)" v-perm="'biz:person:delete'">删除</el-button>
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
      <el-dialog v-model="dialogVisible" :title="title" @close="handleDialogClose">
        <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
          <el-form-item label="农合证号" prop="medicalCardNo">
            <el-input v-model="form.medicalCardNo" :disabled="isEdit" placeholder="请输入农合证号"></el-input>
          </el-form-item>
          <el-form-item label="姓名" prop="name">
            <el-input v-model="form.name" placeholder="请输入姓名"></el-input>
          </el-form-item>
          <el-form-item label="性别" prop="gender">
            <el-radio-group v-model="form.gender">
              <el-radio :label="1">男</el-radio>
              <el-radio :label="2">女</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="年龄" prop="age">
            <el-input-number v-model="form.age" :min="0" style="width: 100%;"></el-input-number>
          </el-form-item>
          <el-form-item label="身份证号" prop="idCard">
            <el-input v-model="form.idCard" maxlength="18" placeholder="请输入18位身份证号"></el-input>
          </el-form-item>
          <el-form-item label="联系电话" prop="phone">
            <el-input v-model="form.phone" maxlength="11" placeholder="请输入11位手机号"></el-input>
          </el-form-item>
          <el-form-item label="所属家庭" prop="familyId">
            <el-select 
              v-model="form.familyId" 
              placeholder="请选择所属家庭" 
              filterable
              remote
              :remote-method="searchFamily"
              style="width: 100%;"
            >
              <el-option 
                v-for="family in familyOptions" 
                :key="family.familyId" 
                :label="`${family.familyCode} - ${family.householderName}`" 
                :value="family.familyId"
              />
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
import {getPersonPage, addPerson, updatePerson, deletePerson} from '@/api/business/person'
import {getFamilyPage} from '@/api/business/family'

const debounce = (fn, delay) => {
  let timer = null
  return function(...args) {
    if (timer) clearTimeout(timer)
    timer = setTimeout(() => fn.apply(this, args), delay)
  }
}

const search = reactive({name:'', idCard:'', medicalCardNo:''})
const tableData = ref([])
const familyOptions = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const title = ref('新增人员')
const isEdit = ref(false)
const formRef = ref(null)
const form = reactive({
  personId: null,
  familyId: null,
  medicalCardNo: '',
  name: '',
  gender: 1,
  age: 0,
  idCard: '',
  phone: ''
})

const rules = {
  medicalCardNo: [
    { required: true, message: '请输入农合证号', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' }
  ],
  gender: [
    { required: true, message: '请选择性别', trigger: 'change' }
  ],
  age: [
    { required: true, message: '请输入年龄', trigger: 'blur' }
  ],
  idCard: [
    { required: true, message: '请输入身份证号', trigger: 'blur' },
    { pattern: /(^\d{15}$)|(^\d{18}$)|(^\d{17}(\d|X|x)$)/, message: '身份证号格式不正确', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  familyId: [
    { required: true, message: '请选择所属家庭', trigger: 'change' }
  ]
}

const searchFamily = debounce(async (query) => {
  if (!query) {
    familyOptions.value = []
    return
  }
  try {
    const res = await getFamilyPage({ householderName: query, pageNum: 1, pageSize: 20 })
    if (res.code === 200) {
      familyOptions.value = res.data.records
    }
  } catch {
    // 错误已在拦截器中处理
  }
}, 300)

const loadData = async()=>{
  try {
    const res = await getPersonPage({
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
  search.name=''
  search.idCard=''
  search.medicalCardNo=''
  pageNum.value = 1
  loadData()
}

const pageChange = val=>{
  pageNum.value=val
  loadData()
}

const sizeChange = val=>{
  pageSize.value=val
  pageNum.value = 1
  loadData()
}

const openAdd = ()=>{
  isEdit.value=false
  title.value='新增人员'
  form.personId=null
  form.familyId=null
  form.medicalCardNo=''
  form.name=''
  form.gender=1
  form.age=0
  form.idCard=''
  form.phone=''
  familyOptions.value = []
  dialogVisible.value=true
}

const openEdit = row=>{
  isEdit.value=true
  title.value='编辑人员'
  Object.assign(form, row)
  if (row.familyId) {
    familyOptions.value = [{
      familyId: row.familyId,
      familyCode: row.familyCode,
      householderName: row.householderName
    }]
  }
  dialogVisible.value=true
}

const handleDialogClose = () => {
  formRef.value?.resetFields()
}

const submit = async()=>{
  if (!formRef.value) return
  await formRef.value.validate(async valid=>{
    if(!valid)return
    try {
      let res
      if(isEdit.value) res = await updatePerson(form)
      else res = await addPerson(form)
      if(res.code===200){
        ElMessage.success(isEdit.value?'修改成功':'新增成功')
        dialogVisible.value=false
        loadData()
      }
    } catch {
      // 错误已在拦截器中处理
    }
  })
}

const del = row=>{
  ElMessageBox.confirm('确定删除？删除后该人员的缴费记录和报销记录将失去关联', '提示', {
    type: 'warning'
  }).then(async()=>{
    try {
      const res = await deletePerson(row.personId)
      if(res.code===200){
        ElMessage.success('删除成功')
        loadData()
      }
    } catch {
      // 错误已在拦截器中处理
    }
  }).catch(() => {})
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