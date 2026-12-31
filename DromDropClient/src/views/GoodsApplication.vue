<template>
  <div class="goods-application">
    <van-nav-bar 
      title="商品申请" 
      left-text="返回" 
      left-arrow 
      @click-left="goBack" 
    />
    
    <div class="content">
      <!-- 标签页 -->
      <van-tabs v-model="activeTab" @change="handleTabChange" @click="handleTabClick">
        <van-tab title="待处理" name="0"></van-tab>
        <van-tab title="申请通过" name="1"></van-tab>
        <van-tab title="申请驳回" name="2"></van-tab>
        <van-tab title="已取消" name="3"></van-tab>
      </van-tabs>
      
      <!-- 商品申请列表 -->
      <div class="application-list" v-if="applications.length > 0">
        <div 
          v-for="application in applications" 
          :key="application.id" 
          class="application-item"
          @click="viewApplicationDetail(application)"
        >
          <div class="item-header">
            <img :src="$img(application.goodsImg)" :alt="application.goodsName" class="goods-image" />
            <div class="goods-info">
              <h3 class="goods-name">{{ application.goodsName }}</h3>
              <div class="goods-price">¥{{ application.goodsPrice }}</div>
              <div class="goods-class">{{ getGoodsClassName(application.goodsClass) }}</div>
            </div>
          </div>
          
          <div class="item-details">
            <div class="detail-row">
              <span class="label">申请时间：</span>
              <span class="value">{{ formatDate(application.applyTime) }}</span>
            </div>
            <div class="detail-row" v-if="application.handleTime && (application.status === '申请通过' || application.status === '申请驳回')">
              <span class="label">处理时间：</span>
              <span class="value">{{ formatDate(application.handleTime) }}</span>
            </div>
            <div class="detail-row">
              <span class="label">库存数量：</span>
              <span class="value">{{ application.goodsNum }}件</span>
            </div>
            <div class="detail-row">
              <span class="label">状态：</span>
              <span class="status" :class="getStatusClass(application.status)">{{ application.status }}</span>
            </div>
          </div>
          
          <div class="item-actions" v-if="application.status === '待处理'">
            <van-button 
              size="small" 
              type="primary" 
              @click.stop="cancelApplication(application)"
            >
              取消申请
            </van-button>
          </div>
        </div>
      </div>
      
      <!-- 空状态 -->
      <div class="empty-state" v-else>
        <van-empty description="暂无商品申请记录" />
      </div>
      
      <!-- 加载状态 -->
      <div class="loading-state" v-if="loading">
        <van-loading type="spinner" size="24px">加载中...</van-loading>
      </div>
    </div>
    
    <!-- 商品申请按钮 -->
    <div class="add-button-container">
      <van-button 
        class="add-button" 
        round 
        type="primary" 
        @click="goToApplicationForm"
      >
        <van-icon name="plus" size="24" />
      </van-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast, showConfirmDialog } from 'vant'
import { getErrorMessage } from '../utils/error'

const router = useRouter()

// 响应式数据
const activeTab = ref(0)
const applications = ref([])
const goodsClasses = ref([])
const loading = ref(false)

// 标签页标题映射
const tabTitles = ['待处理', '申请通过', '申请驳回', '已取消']

// 返回上一页
const goBack = () => {
  router.back()
}

// 检查40100错误并跳转登录页
const checkAuthError = (data) => {
  if (data.code === 40100) {
    showToast('请先登录')
    router.push('/login')
    return true
  }
  return false
}

// 获取商品分类列表
const getGoodsClasses = async () => {
  try {
    const response = await fetch('/goods/allClass', {
      method: 'GET',
      credentials: 'include'
    })
    const data = await response.json()
    
    if (checkAuthError(data)) return
    
    if (data.code === 0) {
      goodsClasses.value = data.data
    } else {
      showToast(getErrorMessage(data, '获取商品分类失败'))
    }
  } catch (error) {
    console.error('获取商品分类失败:', error)
    showToast('获取商品分类失败')
  }
}

// 根据商品分类ID获取分类名称
const getGoodsClassName = (classId) => {
  const goodsClass = goodsClasses.value.find(item => item.id === classId)
  return goodsClass ? goodsClass.name : '未知分类'
}

// 获取商品申请列表
const getApplications = async (status) => {
  loading.value = true
  try {
    const response = await fetch('/application/goodsSearch', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      credentials: 'include',
      body: JSON.stringify({ status })
    })
    const data = await response.json()
    
    if (checkAuthError(data)) return
    
    if (data.code === 0) {
      applications.value = data.data || []
    } else {
      showToast(getErrorMessage(data, '获取申请列表失败'))
      applications.value = []
    }
  } catch (error) {
    console.error('获取申请列表失败:', error)
    showToast('获取申请列表失败')
    applications.value = []
  } finally {
    loading.value = false
  }
}

// 处理标签点击（处理点击当前已激活的tab）
const handleTabClick = (tab) => {
  // 如果点击的是当前已激活的tab，则重新加载数据
  if (activeTab.value === tab.name) {
    const status = tabTitles[activeTab.value]
    getApplications(status)
  }
}

// 处理标签切换（用于v-model变化）
const handleTabChange = (index) => {
  const status = tabTitles[index]
  getApplications(status)
}

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return '--'
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 获取状态样式类
const getStatusClass = (status) => {
  switch (status) {
    case '申请通过':
      return 'status-approved'
    case '申请驳回':
      return 'status-rejected'
    case '已取消':
      return 'status-cancelled'
    default:
      return 'status-pending'
  }
}

// 查看申请详情
const viewApplicationDetail = (application) => {
  // 这里可以跳转到申请详情页面，暂时先显示详细信息
  showConfirmDialog({
    title: '申请详情',
    message: `
商品名称：${application.goodsName}
商品价格：¥${application.goodsPrice}
库存数量：${application.goodsNum}件
商品分类：${getGoodsClassName(application.goodsClass)}
申请时间：${formatDate(application.applyTime)}
处理时间：${application.handleTime ? formatDate(application.handleTime) : '--'}
商品描述：${application.goodsDesc || '暂无描述'}
    `,
    confirmButtonText: '确定',
    showCancelButton: false
  })
}

// 取消申请
const cancelApplication = (application) => {
  showConfirmDialog({
    title: '取消申请',
    message: '确定要取消这个商品申请吗？',
    confirmButtonColor: '#f53f3f',
  }).then(async () => {
    await cancelApplicationRequest(application.id)
  }).catch(() => {
    // 用户取消
  })
}

// 取消申请请求
const cancelApplicationRequest = async (applicationId) => {
  try {
    // 使用GET请求，参数通过URL传递
    const response = await fetch(`/application/goodsCancel?id=${applicationId}`, {
      method: 'GET',
      credentials: 'include'
    })
    const data = await response.json()
    
    if (checkAuthError(data)) return
    
    if (data.code === 0) {
      showToast('取消申请成功')
      // 重新加载当前标签页的数据
      const currentStatus = tabTitles[activeTab.value]
      getApplications(currentStatus)
    } else {
      showToast(getErrorMessage(data, '取消申请失败'))
    }
  } catch (error) {
    console.error('取消申请失败:', error)
    showToast('取消申请失败')
  }
}

// 跳转到商品申请表单页面
const goToApplicationForm = () => {
  router.push('/goods-application-form')
}

onMounted(() => {
  // 先获取商品分类
  getGoodsClasses()
  // 然后获取默认标签页的数据（待处理）
  getApplications('待处理')
})
</script>

<style scoped>
.goods-application {
  min-height: 100vh;
  background-color: #f7f8fa;
}

.content {
  padding-bottom: 20px;
}

/* 申请列表 */
.application-list {
  padding: 16px;
}

.application-item {
  background-color: #fff;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 16px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
  cursor: pointer;
  transition: transform 0.2s ease;
}

.application-item:active {
  transform: scale(0.98);
}

.item-header {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 12px;
}

.goods-image {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  object-fit: cover;
  flex-shrink: 0;
}

.goods-info {
  flex: 1;
}

.goods-name {
  font-size: 16px;
  font-weight: 500;
  margin: 0 0 8px 0;
  line-height: 1.4;
  color: #1d2129;
}

.goods-price {
  font-size: 18px;
  font-weight: bold;
  color: #ee0a24;
  margin-bottom: 4px;
}

.goods-class {
  font-size: 12px;
  color: #86909c;
  background-color: #f2f3f5;
  padding: 2px 8px;
  border-radius: 12px;
  display: inline-block;
}

.item-details {
  border-top: 1px solid #f0f0f0;
  padding-top: 12px;
}

.detail-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  font-size: 14px;
}

.label {
  color: #86909c;
}

.value {
  color: #1d2129;
}

.status {
  padding: 2px 8px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.status-pending {
  background-color: #fff7e6;
  color: #fa8c16;
}

.status-approved {
  background-color: #f6ffed;
  color: #52c41a;
}

.status-rejected {
  background-color: #fff2f0;
  color: #ff4d4f;
}

.status-cancelled {
  background-color: #f5f5f5;
  color: #8c8c8c;
}

.item-actions {
  border-top: 1px solid #f0f0f0;
  padding-top: 12px;
  margin-top: 12px;
  display: flex;
  justify-content: flex-end;
}

.empty-state {
  padding: 60px 16px;
}

.loading-state {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 40px 16px;
}

/* 商品申请按钮样式 */
.add-button-container {
  position: fixed;
  right: 20px;
  bottom: 20px;
  z-index: 1000;
}

.add-button {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  box-shadow: 0 4px 12px rgba(25, 137, 250, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
}

.add-button:active {
  transform: scale(0.95);
}
</style>