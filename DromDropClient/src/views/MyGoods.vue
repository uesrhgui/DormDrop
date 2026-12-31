<template>
  <div class="my-goods">
    <van-nav-bar 
      title="我的商品" 
      left-text="返回" 
      left-arrow 
      @click-left="goBack" 
    />
    
    <div class="content">
      <!-- 搜索栏 -->
      <div class="search-container">
        <van-search
          v-model="searchQuery"
          placeholder="搜索商品名称"
          show-action
          @search="onSearch"
          @clear="onClear"
          shape="round"
        >
          <template #action>
            <span @click="onSearch">搜索</span>
          </template>
        </van-search>
      </div>
      
      <!-- 商品列表 -->
      <div class="goods-list" v-if="goodsList.length > 0">
        <div 
          v-for="goods in goodsList" 
          :key="goods.id" 
          class="goods-item"
        >
          <!-- 第一层：图片和基本信息 -->
          <div class="goods-layer layer-1">
            <div class="goods-image-container">
              <img :src="$img(goods.goodsImg)" :alt="goods.goodsName" class="goods-image" />
            </div>
            <div class="goods-basic-info">
              <h3 class="goods-name">{{ goods.goodsName }}</h3>
              <div class="goods-price">¥{{ goods.goodsPrice.toFixed(2) }}</div>
              <div class="goods-description">
                {{ goods.goodsDesc || '暂无描述' }}
              </div>
              <div class="goods-exchange-note" v-if="goods.exchangeNote">
                换物：{{ goods.exchangeNote }}
              </div>
            </div>
          </div>
          
          <!-- 第二层：时间和保质信息 -->
          <div class="goods-layer layer-2">
            <span class="goods-time-info">
              <i class="time-icon"></i>
              生产时间: {{ goods.goodsTime ? formatDate(goods.goodsTime) : '无' }}
            </span>
            <span class="goods-shelf-info">
              <i class="shelf-icon"></i>
              保质天数: {{ goods.goodsShelf != null ? goods.goodsShelf + '天' : '无' }}
            </span>
          </div>
          
          <!-- 第三层：其他信息 -->
          <div class="goods-layer layer-3">
            <div class="goods-detail">
              <span class="goods-class">{{ getGoodsClassName(goods.goodsClass) }}</span>
              <span class="goods-status" :class="getStatusClass(goods.status)">
                {{ goods.status === 0 ? '正常' : '已下架' }}
              </span>
            </div>
            <div class="goods-stock">
              <span>销量: {{ goods.soldNum }}</span>
              <span>库存: {{ goods.remainNum }}</span>
            </div>
          </div>
          
          <!-- 操作按钮 -->
          <div class="goods-actions">
            <van-button 
              v-if="goods.status === 0" 
              type="primary" 
              size="small" 
              @click="handleEditGoods(goods)"
            >
              修改
            </van-button>
            <van-button 
              v-else 
              type="default" 
              size="small" 
              @click="handleNewDateGoods(goods)"
            >
              上新日期
            </van-button>
          </div>
        </div>
      </div>
      
      <!-- 空状态 -->
      <div class="empty-state" v-else-if="!loading">
        <van-empty description="暂无商品" />
      </div>
      
      <!-- 加载状态 -->
      <div class="loading-state" v-if="loading">
        <van-loading type="spinner" size="24px">加载中...</van-loading>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { getErrorMessage } from '../utils/error'

const router = useRouter()

// 响应式数据
const searchQuery = ref('')
const goodsList = ref([])
const goodsClasses = ref([])
const loading = ref(false)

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

// 获取状态样式类
const getStatusClass = (status) => {
  return status === 0 ? 'status-normal' : 'status-offline'
}

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

// 获取我的商品列表
const getMyGoods = async (goodsName = '') => {
  loading.value = true
  try {
    const params = new URLSearchParams()
    if (goodsName) {
      params.append('goodsName', goodsName)
    }
    
    const response = await fetch(`/goods/myGoods?${params.toString()}`, {
      method: 'GET',
      credentials: 'include'
    })
    const data = await response.json()
    
    if (checkAuthError(data)) return
    
    if (data.code === 0) {
      goodsList.value = data.data || []
    } else {
      showToast(getErrorMessage(data, '获取商品列表失败'))
      goodsList.value = []
    }
  } catch (error) {
    console.error('获取商品列表失败:', error)
    showToast('获取商品列表失败')
    goodsList.value = []
  } finally {
    loading.value = false
  }
}

// 搜索商品
const onSearch = () => {
  getMyGoods(searchQuery.value)
}

// 清空搜索
const onClear = () => {
  searchQuery.value = ''
  getMyGoods()
}

// 处理修改商品
const handleEditGoods = (goods) => {
  router.push({ 
    path: '/goods-update', 
    query: { goodsId: goods.id } 
  })
}

// 处理上新日期
const handleNewDateGoods = (goods) => {
  router.push({ 
    path: '/goods-update-time', 
    query: { goodsId: goods.id } 
  })
}

onMounted(() => {
  // 先获取商品分类
  getGoodsClasses()
  // 然后获取商品列表
  getMyGoods()
})
</script>

<style scoped>
.my-goods {
  min-height: 100vh;
  background-color: #f7f8fa;
}

.content {
  padding-bottom: 20px;
}

.search-container {
  padding: 12px;
  background-color: #fff;
}

.goods-list {
  padding: 12px;
}

.goods-item {
  background-color: #fff;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

/* 通用层样式 */
.goods-layer {
  width: 100%;
  margin-bottom: 12px;
}

/* 第一层：图片和基本信息 */
.layer-1 {
  display: flex;
  gap: 16px;
}

.goods-image-container {
  flex-shrink: 0;
}

.goods-image {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  object-fit: cover;
}

.goods-basic-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.goods-name {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 4px 0;
  line-height: 1.3;
  color: #1d2129;
}

.goods-price {
  font-size: 16px;
  font-weight: bold;
  color: #ee0a24;
  margin-bottom: 4px;
}

.goods-description {
  font-size: 12px;
  color: #4e5969;
  line-height: 1.4;
}

.goods-exchange-note {
  font-size: 12px;
  color: #ff976a;
  background-color: #fff7ed;
  border-radius: 6px;
  padding: 4px 8px;
  margin-top: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 第二层：时间和保质信息 */
.layer-2 {
  display: flex;
  justify-content: space-between;
  padding: 12px;
  background-color: #f7f8fa;
  border-radius: 8px;
  margin-bottom: 16px;
}

.goods-time-info,
.goods-shelf-info {
  display: flex;
  align-items: center;
  font-size: 14px;
  color: #4e5969;
}

.goods-time-info i,
.goods-shelf-info i {
  width: 16px;
  height: 16px;
  margin-right: 6px;
  background-color: #86909c;
  border-radius: 50%;
}

.goods-price {
  font-size: 18px;
  font-weight: bold;
  color: #ee0a24;
  margin-bottom: 4px;
}

.goods-detail {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.goods-class {
  font-size: 12px;
  color: #86909c;
  background-color: #f2f3f5;
  padding: 2px 8px;
  border-radius: 12px;
}

.goods-status {
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 12px;
  font-weight: 500;
}

.status-normal {
  background-color: #f6ffed;
  color: #52c41a;
}

.status-offline {
  background-color: #f5f5f5;
  color: #8c8c8c;
}

.goods-stock {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #86909c;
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

/* 操作按钮样式 */
.goods-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
  gap: 12px;
  padding-top: 12px;
  border-top: 1px solid #f2f3f5;
}

/* 按钮悬停效果 */
:deep(.van-button) {
  transition: all 0.2s ease;
}

:deep(.van-button--primary) {
  background-color: #1989fa;
  border-color: #1989fa;
}

:deep(.van-button--primary:active) {
  background-color: #096dd9;
  border-color: #096dd9;
}
</style>