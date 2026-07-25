<template>
  <div class="home-container">
    <!-- 欢迎卡片 -->
    <div class="welcome-card">
      <div class="welcome-left">
        <h1>慢性病管理系统</h1>
        <p class="welcome-subtitle">欢迎您，{{ userInfo.realName }} <el-tag size="small" type="info" style="margin-left: 8px;">{{ getRoleName(userInfo.roleId) }}</el-tag></p>
        <p class="welcome-subtitle">
          {{ userInfo.agencyId ? '隶属乡镇农合经办点' : '县级管理中心' }}
          &nbsp;|&nbsp; 当前日期：{{ today }}
        </p>
      </div>
      <div class="welcome-right">
        <el-button type="primary" @click="$router.push('/reimburse/apply')" v-perm="'biz:apply:add'">
          快速报销申请
        </el-button>
        <el-button type="success" @click="$router.push('/payment/index')" v-perm="'biz:payment:add'" style="margin-left: 10px;">
          参合缴费登记
        </el-button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-grid">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card stat-blue">
          <div class="stat-content">
            <div class="stat-icon">📋</div>
            <div class="stat-info">
              <div class="stat-number">{{ stats.todayApplyCount }}</div>
              <div class="stat-label">今日报销申请</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card stat-orange">
          <div class="stat-content">
            <div class="stat-icon">⏳</div>
            <div class="stat-info">
              <div class="stat-number">{{ stats.pendingAuditCount }}</div>
              <div class="stat-label">待审核申请</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card stat-green">
          <div class="stat-content">
            <div class="stat-icon">💰</div>
            <div class="stat-info">
              <div class="stat-number">{{ formatMoney(stats.monthReimburseAmount) }}</div>
              <div class="stat-label">本月报销金额(元)</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card stat-purple">
          <div class="stat-content">
            <div class="stat-icon">👨‍👩‍👧‍👦</div>
            <div class="stat-info">
              <div class="stat-number">{{ stats.familyCount }}</div>
              <div class="stat-label">参合家庭总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 快捷操作面板 -->
    <el-card class="quick-actions-card" shadow="never">
      <template #header>
        <span class="section-title">快捷功能</span>
      </template>
      <el-row :gutter="20">
        <el-col :span="6" v-for="action in quickActions" :key="action.title">
          <div class="quick-action-item" @click="$router.push(action.path)" v-perm="action.perm">
            <div class="action-icon" :style="{ backgroundColor: action.bgColor }">
              <span style="font-size:20px;">{{ action.iconText }}</span>
            </div>
            <div class="action-title">{{ action.title }}</div>
            <div class="action-desc">{{ action.desc }}</div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 最近报销申请表格 -->
    <el-card class="recent-card" shadow="never">
      <template #header>
        <div class="section-header">
          <span class="section-title">最近报销申请</span>
          <el-button text type="primary" @click="$router.push('/reimburse/apply')">
            查看全部 →
          </el-button>
        </div>
      </template>
      <el-table :data="recentApplies" border stripe v-loading="recentLoading" empty-text="暂无报销申请记录">
        <el-table-column prop="applyNo" label="申请单号" min-width="160" align="center" />
        <el-table-column prop="medicalCardNo" label="农合证号" width="140" align="center" />
        <el-table-column prop="name" label="患者姓名" width="100" align="center" />
        <el-table-column prop="diseaseName" label="慢病类型" min-width="120" align="center" />
        <el-table-column prop="totalCost" label="总费用(元)" width="120" align="center">
          <template #default="{ row }">¥{{ row.totalCost }}</template>
        </el-table-column>
        <el-table-column prop="reimburseAmount" label="报销金额(元)" width="140" align="center">
          <template #default="{ row }">¥{{ row.reimburseAmount }}</template>
        </el-table-column>
        <el-table-column label="审核状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.auditStatus === 0" type="warning">待审核</el-tag>
            <el-tag v-else-if="row.auditStatus === 1" type="success">已通过</el-tag>
            <el-tag v-else type="danger">已驳回</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="applyTime" label="申请时间" width="170" align="center" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getHomeStats } from '@/api/home'
import { getApplyPage } from '@/api/business/apply'

const formatDate = () => {
  const now = new Date()
  const y = now.getFullYear()
  const m = String(now.getMonth() + 1).padStart(2, '0')
  const d = String(now.getDate()).padStart(2, '0')
  return `${y}年${m}月${d}日`
}

const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || '{}'))
const today = ref(formatDate())

const stats = reactive({
  todayApplyCount: 0,
  pendingAuditCount: 0,
  monthReimburseAmount: 0,
  familyCount: 0
})

const recentApplies = ref([])
const recentLoading = ref(false)

const getRoleName = (roleId) => {
  const roleMap = {
    1: '系统管理员',
    2: '县合管办领导',
    3: '县合管办经办人',
    4: '乡镇农合经办人'
  }
  return roleMap[roleId] || '未知角色'
}

const formatMoney = (val) => {
  if (!val) return '0.00'
  return Number(val).toFixed(2)
}

// 快捷操作
const quickActions = [
  { title: '慢病证管理', desc: '登记/查询慢病证', path: '/chronic/certificate', perm: 'biz:cert:list', iconText: '📄', bgColor: '#409eff' },
  { title: '报销申请', desc: '提交报销申请', path: '/reimburse/apply', perm: 'biz:apply:add', iconText: '💰', bgColor: '#67c23a' },
  { title: '审核报销', desc: '审核待处理报销', path: '/reimburse/audit', perm: 'biz:audit:list', iconText: '🔍', bgColor: '#e6a23c' },
  { title: '家庭档案', desc: '管理参合家庭', path: '/patient/family', perm: 'biz:family:list', iconText: '👨‍👩‍👧‍👦', bgColor: '#f56c6c' }
]

const loadStats = async () => {
  try {
    const res = await getHomeStats()
    if (res.code === 200) {
      Object.assign(stats, {
        todayApplyCount: res.data.todayApplyCount || 0,
        pendingAuditCount: res.data.pendingAuditCount || 0,
        monthReimburseAmount: res.data.monthReimburseAmount || 0,
        familyCount: res.data.familyCount || 0
      })
    }
  } catch {
    // 错误已在拦截器中处理
  }
}

const loadRecentApplies = async () => {
  recentLoading.value = true
  try {
    const res = await getApplyPage({ pageNum: 1, pageSize: 10 })
    if (res.code === 200) {
      recentApplies.value = res.data.records || []
    }
  } catch {
    // 错误已在拦截器中处理
  } finally {
    recentLoading.value = false
  }
}

onMounted(() => {
  loadStats()
  loadRecentApplies()
})
</script>

<style scoped>
.home-container {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;
}

.welcome-card {
  background: linear-gradient(135deg, #409eff 0%, #337ecc 100%);
  color: white;
  padding: 28px 36px;
  border-radius: 12px;
  margin-bottom: 22px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 4px 15px rgba(64, 158, 255, 0.3);
}

.welcome-left h1 {
  font-size: 26px;
  margin-bottom: 10px;
  font-weight: 600;
  color: white;
}

.welcome-subtitle {
  margin: 5px 0;
  font-size: 14px;
  opacity: 0.92;
  display: flex;
  align-items: center;
  color: white;
}

.welcome-right {
  display: flex;
  gap: 10px;
}

.stats-grid {
  margin-bottom: 22px;
}

.stat-card {
  border-radius: 10px;
  cursor: default;
}

.stat-card .stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 6px 0;
}

.stat-icon {
  width: 52px;
  height: 52px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26px;
  flex-shrink: 0;
  color: white;
  background: #409eff;
}

.stat-blue .stat-icon { background: linear-gradient(135deg, #409eff, #337ecc); }
.stat-orange .stat-icon { background: linear-gradient(135deg, #e6a23c, #d48806); }
.stat-green .stat-icon { background: linear-gradient(135deg, #67c23a, #529b2e); }
.stat-purple .stat-icon { background: linear-gradient(135deg, #9b59b6, #7d3c98); }

.stat-number {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
  line-height: 1.2;
}

.stat-blue .stat-number { color: #409eff; }
.stat-orange .stat-number { color: #e6a23c; }
.stat-green .stat-number { color: #67c23a; }
.stat-purple .stat-number { color: #9b59b6; }

.stat-label {
  font-size: 13px;
  color: #909399;
  margin-top: 2px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.quick-actions-card {
  margin-bottom: 22px;
}

.quick-action-item {
  text-align: center;
  padding: 22px 14px;
  cursor: pointer;
  border-radius: 10px;
  transition: all 0.3s ease;
  border: 1px solid transparent;
}

.quick-action-item:hover {
  background: #f5f7fa;
  border-color: #dcdfe6;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.action-icon {
  width: 46px;
  height: 46px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 10px;
  color: white;
  font-size: 20px;
}

.action-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.action-desc {
  font-size: 12px;
  color: #909399;
}

.recent-card {
  margin-bottom: 22px;
}
</style>
