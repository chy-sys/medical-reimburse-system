<template>
  <div class="family-manage-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>家庭档案管理</span>
          <el-button type="primary" @click="openAdd" v-perm="'biz:family:add'">
            新增家庭
          </el-button>
        </div>
      </template>
      
      <!-- 搜索 -->
      <el-form inline :model="search">
        <el-form-item label="户主姓名">
          <el-input v-model="search.householderName" placeholder="请输入户主姓名"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 表格 -->
      <el-table :data="tableData" border stripe style="margin-top:15px">
        <el-table-column prop="familyId" label="家庭ID" align="center"/>
        <el-table-column prop="familyCode" label="家庭编号" align="center"/>
        <el-table-column prop="householderName" label="户主姓名" align="center"/>
        <el-table-column prop="familyNum" label="家庭人口数" align="center"/>
        <el-table-column prop="familyAddress" label="家庭住址" align="center"/>
        <el-table-column prop="areaName" label="所属区域" align="center"/>
        <el-table-column prop="operatorName" label="登记人" align="center"/>
        <el-table-column label="操作" align="center" width="280">
          <template #default="scope">
            <el-button size="small" @click="openEdit(scope.row)" v-perm="'biz:family:edit'">编辑</el-button>
            <el-button size="small" type="primary" @click="viewMembers(scope.row)">查看成员</el-button>
            <el-button size="small" type="danger" @click="del(scope.row)" v-perm="'biz:family:delete'">删除</el-button>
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
          <el-form-item label="家庭编号" prop="familyCode">
            <el-input v-model="form.familyCode" :disabled="isEdit" placeholder="请输入家庭编号"></el-input>
          </el-form-item>
          <el-form-item label="户主姓名" prop="householderName">
            <el-input v-model="form.householderName" placeholder="请输入户主姓名"></el-input>
          </el-form-item>
          <el-form-item label="家庭人口数" prop="familyNum">
            <el-input-number v-model="form.familyNum" :min="1" style="width: 100%;"></el-input-number>
          </el-form-item>
          <el-form-item label="家庭住址" prop="familyAddress">
            <el-input v-model="form.familyAddress" placeholder="请输入家庭住址"></el-input>
          </el-form-item>
          <el-form-item label="所属区域" prop="areaCode">
            <el-cascader 
              v-model="areaCascader" 
              :options="areaOptions" 
              placeholder="请选择所属区域"
              @change="handleAreaChange"
              style="width: 100%;"
            />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="dialogVisible=false">取消</el-button>
          <el-button type="primary" @click="submit">确定</el-button>
        </template>
      </el-dialog>
      
      <!-- 家庭成员弹窗 -->
      <el-dialog title="家庭成员列表" v-model="memberDialogVisible" width="700px">
        <el-table :data="memberList" border stripe>
          <el-table-column prop="medicalCardNo" label="农合证号" align="center"/>
          <el-table-column prop="name" label="姓名" align="center"/>
          <el-table-column prop="genderName" label="性别" align="center"/>
          <el-table-column prop="age" label="年龄" align="center"/>
          <el-table-column prop="phone" label="联系电话" align="center"/>
        </el-table>
      </el-dialog>
    </el-card>
  </div>
</template>

<script setup>
import {ref,reactive,onMounted} from 'vue'
import axios from 'axios'
import {ElMessage,ElMessageBox} from 'element-plus'

const search = reactive({householderName:''})
const tableData = ref([])
const areaOptions = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const memberDialogVisible = ref(false)
const title = ref('新增家庭')
const isEdit = ref(false)
const formRef = ref(null)
const form = reactive({
  familyId: null,
  familyCode: '',
  householderName: '',
  familyNum: 1,
  familyAddress: '',
  areaCode: ''
})
const areaCascader = ref([])
const memberList = ref([])

// 表单校验规则
const rules = {
  familyCode: [
    { required: true, message: '请输入家庭编号', trigger: 'blur' }
  ],
  householderName: [
    { required: true, message: '请输入户主姓名', trigger: 'blur' }
  ],
  familyNum: [
    { required: true, message: '请输入家庭人口数', trigger: 'blur' }
  ],
  familyAddress: [
    { required: true, message: '请输入家庭住址', trigger: 'blur' }
  ],
  areaCode: [
    { required: true, message: '请选择所属区域', trigger: 'change' }
  ]
}

// 递归查找区域级联路径（用于编辑回显）
const findAreaPath = (options, targetCode, path = []) => {
  for (let item of options) {
    const currentPath = [...path, item.value]
    if (item.value === targetCode) {
      return currentPath
    }
    if (item.children && item.children.length > 0) {
      const result = findAreaPath(item.children, targetCode, currentPath)
      if (result) return result
    }
  }
  return null
}

// 加载区域列表（三级联动）
const loadAreaOptions = async () => {
  try {
    // 加载县级区域
    const res = await axios.get('/api/area/children/0')
    if (res.data.code !== 200) {
      ElMessage.error('加载区域列表失败')
      return
    }
    areaOptions.value = res.data.data.map(county => ({
      value: county.areaCode,
      label: county.areaName,
      children: []
    }))
    
    // 加载镇级区域
    for (let county of areaOptions.value) {
      const townRes = await axios.get(`/api/area/children/${county.value}`)
      if (townRes.data.code === 200) {
        county.children = townRes.data.data.map(town => ({
          value: town.areaCode,
          label: town.areaName,
          children: []
        }))
        
        // 加载村级区域
        for (let town of county.children) {
          const villageRes = await axios.get(`/api/area/children/${town.value}`)
          if (villageRes.data.code === 200) {
            town.children = villageRes.data.data.map(village => ({
              value: village.areaCode,
              label: village.areaName
            }))
          }
        }
      }
    }
  } catch (err) {
    ElMessage.error('加载区域列表失败：' + err.message)
  }
}

// 区域选择变化
const handleAreaChange = (val) => {
  if (val && val.length > 0) {
    form.areaCode = val[val.length - 1] // 取最后一级编码
  }
}

const loadData = async()=>{
  try {
    const res = await axios.get('/api/family/page',{
      params:{
        ...search,
        pageNum: pageNum.value,
        pageSize: pageSize.value
      }
    })
    if(res.data.code===200){
      tableData.value = res.data.data.records
      total.value = res.data.data.total
    }else {
      ElMessage.error(res.data.msg || '加载数据失败')
    }
  } catch (err) {
    ElMessage.error('加载数据失败：' + err.message)
  }
}

const resetSearch = ()=>{
  search.householderName=''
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
  title.value='新增家庭'
  form.familyId=null
  form.familyCode=''
  form.householderName=''
  form.familyNum=1
  form.familyAddress=''
  form.areaCode=''
  areaCascader.value=[]
  dialogVisible.value=true
}

const openEdit = row=>{
  isEdit.value=true
  title.value='编辑家庭'
  Object.assign(form, row)
  // 编辑时回显区域级联选择器
  if (row.areaCode && areaOptions.value.length > 0) {
    const path = findAreaPath(areaOptions.value, row.areaCode)
    areaCascader.value = path || []
  } else {
    areaCascader.value = []
  }
  dialogVisible.value=true
}

// 弹窗关闭重置表单
const handleDialogClose = () => {
  formRef.value?.resetFields()
}

const submit = async()=>{
  if (!formRef.value) return
  await formRef.value.validate(async valid=>{
    if(!valid)return
    try {
      let res
      if(isEdit.value) res = await axios.put('/api/family',form)
      else res = await axios.post('/api/family',form)
      if(res.data.code===200){
        ElMessage.success(isEdit.value?'修改成功':'新增成功')
        dialogVisible.value=false
        loadData()
      }else {
        ElMessage.error(res.data.msg || '操作失败')
      }
    } catch (err) {
      ElMessage.error('操作失败：' + err.message)
    }
  })
}

const del = row=>{
  ElMessageBox.confirm('确定删除？删除后所有家庭成员档案将失去关联', '提示', {
    type: 'warning'
  }).then(async()=>{
    try {
      const res = await axios.delete(`/api/family/${row.familyId}`)
      if(res.data.code===200){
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

// 查看家庭成员
const viewMembers = async (row) => {
  memberDialogVisible.value = true
  try {
    const res = await axios.get(`/api/person/family/${row.familyId}`)
    if (res.data.code === 200) {
      memberList.value = res.data.data.map(person => ({
        ...person,
        genderName: person.gender === 1 ? '男' : person.gender === 2 ? '女' : '未知'
      }))
    } else {
      ElMessage.error(res.data.msg || '获取家庭成员失败')
    }
  } catch (err) {
    ElMessage.error('获取家庭成员失败：' + err.message)
  }
}

onMounted(async ()=>{
  await loadAreaOptions() // 先加载区域数据，保证编辑回显正常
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