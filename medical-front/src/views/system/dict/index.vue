<template>
  <div class="dict-manage-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>字典管理</span>
          <el-button type="primary" @click="openAddDict" v-perm="'sys:dict:add'">
            新增字典
          </el-button>
        </div>
      </template>
      
      <el-table :data="dictList" border stripe style="width: 100%; margin-top: 20px;">
        <el-table-column prop="dictId" label="字典ID" align="center" />
        <el-table-column prop="dictCode" label="字典编码" align="center" />
        <el-table-column prop="dictName" label="字典名称" align="center" />
        <el-table-column label="操作" align="center" width="250">
          <!-- ✅ 修复：添加作用域插槽获取row -->
          <template #default="scope">
            <el-button size="small" @click="handleEditDict(scope.row)" v-perm="'sys:dict:edit'">
              编辑
            </el-button>
            <el-button size="small" type="primary" @click="openDictItem(scope.row)">
              字典项
            </el-button>
            <el-button size="small" type="danger" @click="handleDeleteDict(scope.row)" v-perm="'sys:dict:delete'">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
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

    <!-- 新增/编辑字典弹窗 -->
    <el-dialog :title="dictDialogTitle" v-model="dictDialogVisible" width="500px" @close="resetDictForm">
      <el-form :model="dictForm" :rules="dictRules" ref="dictFormRef" label-width="100px">
        <el-form-item label="字典编码" prop="dictCode">
          <el-input v-model="dictForm.dictCode" :disabled="isDictEdit" placeholder="请输入字典编码" />
        </el-form-item>
        <el-form-item label="字典名称" prop="dictName">
          <el-input v-model="dictForm.dictName" placeholder="请输入字典名称" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dictDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitDictForm" :loading="loading">确定</el-button>
      </template>
    </el-dialog>

    <!-- 字典项管理弹窗 -->
    <el-dialog title="字典项管理" v-model="dictItemDialogVisible" width="700px">
      <div class="dict-item-header">
        <span>当前字典：{{ currentDict.dictName }} ({{ currentDict.dictCode }})</span>
        <el-button type="primary" size="small" @click="openAddDictItem" v-perm="'sys:dict:add'">
          新增字典项
        </el-button>
      </div>
      
      <el-table :data="dictItemList" border stripe style="width: 100%; margin-top: 15px;">
        <el-table-column prop="itemId" label="项ID" align="center" />
        <el-table-column prop="itemCode" label="项编码" align="center" />
        <el-table-column prop="itemName" label="项名称" align="center" />
        <el-table-column prop="sort" label="排序" align="center" />
        <el-table-column label="操作" align="center" width="200">
          <!-- ✅ 修复：添加作用域插槽获取row -->
          <template #default="scope">
            <el-button size="small" @click="handleEditDictItem(scope.row)" v-perm="'sys:dict:edit'">
              编辑
            </el-button>
            <el-button size="small" type="danger" @click="handleDeleteDictItem(scope.row)" v-perm="'sys:dict:delete'">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 新增/编辑字典项弹窗 -->
    <el-dialog :title="dictItemDialogTitle" v-model="dictItemFormVisible" width="500px" @close="resetDictItemForm">
      <el-form :model="dictItemForm" :rules="dictItemRules" ref="dictItemFormRef" label-width="100px">
        <el-form-item label="项编码" prop="itemCode">
          <el-input v-model="dictItemForm.itemCode" :disabled="isDictItemEdit" placeholder="请输入项编码" />
        </el-form-item>
        <el-form-item label="项名称" prop="itemName">
          <el-input v-model="dictItemForm.itemName" placeholder="请输入项名称" />
        </el-form-item>
        <el-form-item label="排序号" prop="sort">
          <el-input-number v-model="dictItemForm.sort" :min="0" style="width: 100%;" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dictItemFormVisible = false">取消</el-button>
        <el-button type="primary" @click="submitDictItemForm" :loading="loading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

const searchForm = reactive({ dictName: '' })
const dictList = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)

// 字典弹窗
const dictDialogVisible = ref(false)
const dictDialogTitle = ref('新增字典')
const isDictEdit = ref(false)
const dictFormRef = ref(null)
const dictForm = reactive({
  dictId: null,
  dictCode: '',
  dictName: ''
})
const dictRules = reactive({
  dictCode: [{ required: true, message: '请输入字典编码', trigger: 'blur' }],
  dictName: [{ required: true, message: '请输入字典名称', trigger: 'blur' }]
})

// 字典项弹窗
const dictItemDialogVisible = ref(false)
const currentDict = ref({})
const dictItemList = ref([])

// 字典项表单弹窗
const dictItemFormVisible = ref(false)
const dictItemDialogTitle = ref('新增字典项')
const isDictItemEdit = ref(false)
const dictItemFormRef = ref(null)
const dictItemForm = reactive({
  itemId: null,
  dictId: null,
  itemCode: '',
  itemName: '',
  sort: 0
})
const dictItemRules = reactive({
  itemCode: [{ required: true, message: '请输入项编码', trigger: 'blur' }],
  itemName: [{ required: true, message: '请输入项名称', trigger: 'blur' }]
})

// 获取字典列表
const getDictList = async () => {
  try {
    const res = await axios.get('/api/dict/page', {
      params: { pageNum: pageNum.value, pageSize: pageSize.value, dictName: searchForm.dictName }
    })
    if (res.data.code === 200) {
      dictList.value = res.data.data.records || []
      total.value = res.data.data.total || 0
    } else {
      ElMessage.error(res.data.msg)
    }
  } catch (err) {
    ElMessage.error('获取字典列表失败：' + err.message)
  }
}

// 分页事件
const handleSizeChange = (val) => {
  pageSize.value = val
  getDictList()
}
const handleCurrentChange = (val) => {
  pageNum.value = val
  getDictList()
}

// 新增字典
const openAddDict = () => {
  dictDialogTitle.value = '新增字典'
  isDictEdit.value = false
  resetDictForm()
  dictDialogVisible.value = true
}

// 编辑字典
const handleEditDict = (row) => {
  dictDialogTitle.value = '编辑字典'
  isDictEdit.value = true
  Object.assign(dictForm, row)
  dictDialogVisible.value = true
}

// 提交字典表单
const submitDictForm = () => {
  dictFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    loading.value = true
    try {
      let res
      if (isDictEdit.value) {
        res = await axios.put('/api/dict', dictForm)
      } else {
        res = await axios.post('/api/dict', dictForm)
      }
      
      if (res.data.code === 200) {
        ElMessage.success(isDictEdit.value ? '修改成功' : '新增成功')
        dictDialogVisible.value = false
        getDictList()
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

// 重置字典表单
const resetDictForm = () => {
  dictFormRef.value?.resetFields()
  dictForm.dictId = null
  dictForm.dictCode = ''
  dictForm.dictName = ''
}

// 删除字典
const handleDeleteDict = (row) => {
  ElMessageBox.confirm('确定要删除该字典吗？所有字典项将一并删除', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      const res = await axios.delete(`/api/dict/${row.dictId}`)
      if (res.data.code === 200) {
        ElMessage.success('删除成功')
        getDictList()
      } else {
        ElMessage.error(res.data.msg)
      }
    } catch (err) {
      ElMessage.error('删除失败：' + err.message)
    }
  })
}

// 打开字典项管理
const openDictItem = async (row) => {
  currentDict.value = row
  dictItemDialogVisible.value = true
  // 加载字典项
  try {
    const res = await axios.get(`/api/dict/items/${row.dictId}`)
    if (res.data.code === 200) {
      dictItemList.value = res.data.data || []
    }
  } catch (err) {
    ElMessage.error('获取字典项失败：' + err.message)
  }
}

// 新增字典项
const openAddDictItem = () => {
  dictItemDialogTitle.value = '新增字典项'
  isDictItemEdit.value = false
  resetDictItemForm()
  dictItemForm.dictId = currentDict.value.dictId
  dictItemFormVisible.value = true
}

// 编辑字典项
const handleEditDictItem = (row) => {
  dictItemDialogTitle.value = '编辑字典项'
  isDictItemEdit.value = true
  Object.assign(dictItemForm, row)
  dictItemFormVisible.value = true
}

// 提交字典项表单
const submitDictItemForm = () => {
  dictItemFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    loading.value = true
    try {
      let res
      if (isDictItemEdit.value) {
        res = await axios.put('/api/dict/item', dictItemForm)
      } else {
        res = await axios.post('/api/dict/item', dictItemForm)
      }
      
      if (res.data.code === 200) {
        ElMessage.success(isDictItemEdit.value ? '修改成功' : '新增成功')
        dictItemFormVisible.value = false
        // 刷新字典项列表
        const itemRes = await axios.get(`/api/dict/items/${currentDict.value.dictId}`)
        if (itemRes.data.code === 200) {
          dictItemList.value = itemRes.data.data || []
        }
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

// 重置字典项表单
const resetDictItemForm = () => {
  dictItemFormRef.value?.resetFields()
  dictItemForm.itemId = null
  dictItemForm.dictId = null
  dictItemForm.itemCode = ''
  dictItemForm.itemName = ''
  dictItemForm.sort = 0
}

// 删除字典项
const handleDeleteDictItem = (row) => {
  ElMessageBox.confirm('确定要删除该字典项吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      const res = await axios.delete(`/api/dict/item/${row.itemId}`)
      if (res.data.code === 200) {
        ElMessage.success('删除成功')
        // 刷新字典项列表
        const itemRes = await axios.get(`/api/dict/items/${currentDict.value.dictId}`)
        if (itemRes.data.code === 200) {
          dictItemList.value = itemRes.data.data || []
        }
      } else {
        ElMessage.error(res.data.msg)
      }
    } catch (err) {
      ElMessage.error('删除失败：' + err.message)
    }
  })
}

onMounted(() => {
  getDictList()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.dict-item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}
</style>