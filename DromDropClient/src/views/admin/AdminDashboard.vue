<template>
  <div class="admin-dashboard">
    <el-row :gutter="16">
      <el-col :span="8" v-for="card in cards" :key="card.key">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">{{ card.label }}</div>
          <div class="stat-value" :style="{ color: card.color }">{{ stats[card.key] ?? 0 }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" class="welcome-card">
      <h3>欢迎使用 DormDrop 管理后台</h3>
      <p>可通过左侧菜单管理商品、审核商品申请与商家申请、管理客户信息。</p>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { getAdminStats } from '../../api/admin'

const stats = reactive({
  userCount: 0,
  goodsCount: 0,
  pendingGoodsApplyCount: 0,
  pendingMerchantApplyCount: 0,
  orderCount: 0
})

const cards = [
  { key: 'userCount', label: '客户总数', color: '#409eff' },
  { key: 'goodsCount', label: '商品总数', color: '#67c23a' },
  { key: 'pendingGoodsApplyCount', label: '待处理商品申请', color: '#e6a23c' },
  { key: 'pendingMerchantApplyCount', label: '待处理商家申请', color: '#f56c6c' },
  { key: 'orderCount', label: '订单总数', color: '#909399' }
]

const loadStats = async () => {
  try {
    const data = await getAdminStats()
    Object.assign(stats, data || {})
  } catch (error) {
    ElMessage.error(error.message || '获取统计数据失败')
  }
}

onMounted(() => {
  loadStats()
})
</script>

<style scoped>
.stat-card {
  margin-bottom: 16px;
  text-align: center;
}

.stat-label {
  font-size: 14px;
  color: #86909c;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 30px;
  font-weight: 600;
}

.welcome-card h3 {
  margin: 0 0 8px;
  font-size: 16px;
  color: #1d2129;
}

.welcome-card p {
  margin: 0;
  font-size: 14px;
  color: #606266;
}
</style>
