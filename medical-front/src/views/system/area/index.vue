<template>
  <div class="area-manage-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>行政区域管理</span>
          <el-button type="primary" @click="handleAdd" v-perm="'sys:area:add'">
            新增区域
          </el-button>
        </div>
      </template>

      <!-- 搜索区域 -->
      <el-form :model="searchForm" inline>
        <el-form-item label="区域名称">
          <el-input
            v-model="searchForm.areaName"
            placeholder="请输入区域名称"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="区域级别">
          <el-select v-model="searchForm.level" placeholder="请选择级别" clearable style="width: 150px;">
            <el-option
              v-for="item in levelOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 表格区域 -->
      <el-table
        :data="areaList"
        border
        stripe
        v-loading="tableLoading"
        style="width: 100%; margin-top: 20px;"
      >
        <el-table-column prop="areaId" label="区域ID" align="center" width="80" />
        <el-table-column prop="areaCode" label="区域编码" align="center" />
        <el-table-column prop="areaName" label="区域名称" align="center" />
        <el-table-column prop="level" label="级别" align="center" width="80" />
        <el-table-column prop="parentCode" label="父级编码" align="center" />
        <el-table-column label="操作" align="center" width="200" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)" v-perm="'sys:area:edit'">
              编辑
            </el-button>
            <el-button
              size="small"
              type="danger"
              @click="handleDelete(scope.row)"
              v-perm="'sys:area:delete'"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="pageNum"
        :page-sizes="[10, 20, 50]"
        :page-size="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        style="margin-top: 20px; text-align: right;"
      />
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      :title="dialogTitle"
      v-model="dialogVisible"
      width="500px"
      @close="resetForm"
      destroy-on-close
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="区域编码" prop="areaCode">
          <el-input
            v-model="form.areaCode"
            :disabled="isEdit"
            placeholder="请输入区域编码"
          />
        </el-form-item>
        <el-form-item label="区域名称" prop="areaName">
          <el-input v-model="form.areaName" placeholder="请输入区域名称" />
        </el-form-item>
        <el-form-item label="区域级别" prop="level">
          <el-select v-model="form.level" placeholder="请选择级别" style="width: 100%;">
            <el-option
              v-for="item in levelOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="父级编码" prop="parentCode">
          <el-input v-model="form.parentCode" placeholder="请输入父级编码（顶级为0）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="loading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

// 区域级别字典（统一维护，避免多处硬编码）
const levelOptions = [
  { label: '县', value: '县' },
  { label: '镇', value: '镇' },
  { label: '村', value: '村' }
]

// 搜索表单
const searchForm = reactive({
  areaName: '',
  level: ''
})

// 列表与分页
const areaList = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const tableLoading = ref(false) // 表格加载状态
const loading = ref(false) // 提交按钮加载状态

// 弹窗相关
const dialogVisible = ref(false)
const dialogTitle = ref('新增区域')
const isEdit = ref(false)
const formRef = ref(null)
const form = reactive({
  areaId: null,
  areaCode: '',
  areaName: '',
  level: '',
  parentCode: ''
})

// 表单校验规则
const rules = reactive({
  areaCode: [{ required: true, message: '请输入区域编码', trigger: 'blur' }],
  areaName: [{ required: true, message: '请输入区域名称', trigger: 'blur' }],
  level: [{ required: true, message: '请选择区域级别', trigger: 'change' }]
})

// 获取区域列表
const getAreaList = async () => {
  tableLoading.value = true
  try {
    const res = await axios.get('/api/area/page', {
      params: {
        pageNum: pageNum.value,
        pageSize: pageSize.value,
        areaName: searchForm.areaName,
        level: searchForm.level
      }
    })
    if (res.data.code === 200) {
      areaList.value = res.data.data.records || []
      total.value = res.data.data.total || 0
    } else {
      ElMessage.error(res.data.msg)
    }
  } catch (err) {
    ElMessage.error('获取区域列表失败：' + err.message)
  } finally {
    tableLoading.value = false
  }
}

// 搜索（重置为第一页再查询）
const handleSearch = () => {
  pageNum.value = 1
  getAreaList()
}

// 重置搜索
const resetSearch = () => {
  searchForm.areaName = ''
  searchForm.level = ''
  pageNum.value = 1
  getAreaList()
}

// 分页事件
const handleSizeChange = (val) => {
  pageSize.value = val
  pageNum.value = 1
  getAreaList()
}
const handleCurrentChange = (val) => {
  pageNum.value = val
  getAreaList()
}

// 新增区域
const handleAdd = () => {
  dialogTitle.value = '新增区域'
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

// 编辑区域
const handleEdit = (row) => {
  dialogTitle.value = '编辑区域'
  isEdit.value = true
  Object.assign(form, row)
  dialogVisible.value = true
}

// 提交新增/编辑
const submitForm = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      let res
      if (isEdit.value) {
        res = await axios.put('/api/area', form)
      } else {
        res = await axios.post('/api/area', form)
      }
      if (res.data.code === 200) {
        ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
        dialogVisible.value = false
        getAreaList()
      } else {
        ElMessage.error(res.data.msg)
      }
    } catch (err) {
      ElMessage.error('操作失败：' + err.message)
    } finally {
      loading.value = false
    }
  })
}

// 重置表单
const resetForm = () => {
  // resetFields 会将所有带 prop 的字段重置为初始值
  formRef.value?.resetFields()
  // 无对应表单项的字段手动重置
  form.areaId = null
}

// 删除区域
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该区域吗？', '提示', {
    type: 'warning',
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  }).then(async () => {
    try {
      const res = await axios.delete(`/api/area/${row.areaId}`)
      if (res.data.code === 200) {
        ElMessage.success('删除成功')
        getAreaList()
      } else {
        ElMessage.error(res.data.msg)
      }
    } catch (err) {
      ElMessage.error('删除失败：' + err.message)
    }
  }).catch(() => {
    // 点击取消不做任何提示，避免控制台报错
  })
}

onMounted(() => {
  getAreaList()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>