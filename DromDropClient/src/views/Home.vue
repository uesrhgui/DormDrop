<template>
  <div class="home">
    <van-nav-bar title="首页" />

      <!-- 搜索框 -->
      <van-search 
        v-model="searchKeyword" 
        show-action 
        placeholder="请输入商品名称" 
        @search="handleSearch" 
      >
        <template #action> 
          <div @click="handleSearch">搜索</div> 
        </template> 
      </van-search>
    <div class="content">

      <!-- 拍卖专区入口 -->
      <div class="auction-banner" @click="router.push('/auction-list')">
        <span class="auction-banner-title">🔨 拍卖专区</span>
        <span class="auction-banner-desc">参与竞拍 / 商家发布拍卖 ›</span>
      </div>

      <!-- 为你推荐 -->
      <div class="recommend-section" v-if="recommendList.length > 0">
        <div class="recommend-header">
          <h3 class="recommend-title">为你推荐</h3>
          <span class="recommend-tip">根据你的搜索、收藏和购买偏好生成</span>
        </div>
        <div class="recommend-list">
          <div
            v-for="goods in recommendList"
            :key="goods.id"
            class="recommend-card"
            @click="goToGoodsDetail(goods.id)"
          >
            <div class="recommend-img-container">
              <img :src="$img(goods.goodsImg)" :alt="goods.goodsName" class="recommend-img" />
            </div>
            <div class="recommend-info">
              <h4 class="recommend-name">{{ goods.goodsName }}</h4>
              <div class="recommend-price">¥{{ goods.goodsPrice }}</div>
            </div>
          </div>
        </div>
      </div>

      <!-- 商品分类 -->
      <div class="category-container">
        <div 
          v-for="category in categories" 
          :key="category.id"
          class="category-item"
          :class="{ active: selectedCategory === category.id }"
          @click="selectCategory(category.id)"
        >
          {{ category.name }}
        </div>
      </div>

      <!-- 商品列表 -->
      <div class="goods-list">
        <div 
          v-for="goods in goodsList" 
          :key="goods.id"
          class="goods-card"
          @click="goToGoodsDetail(goods.id)"
        >
          <div class="goods-img-container">
            <img :src="$img(goods.goodsImg)" :alt="goods.goodsName" class="goods-img" />
          </div>
          <div class="goods-info">
            <h3 class="goods-name">{{ goods.goodsName }}</h3>
            <div class="goods-price">¥{{ goods.goodsPrice }}</div>
            <div class="goods-sold">已售 {{ goods.soldNum }}</div>
            <div class="goods-exchange-note" v-if="goods.exchangeNote">
              换物：{{ goods.exchangeNote }}
            </div>
          </div>
        </div>
      </div>

      <!-- 加载更多 -->
      <div class="load-more" v-if="hasMore">
        <van-button 
          type="primary" 
          size="small" 
          @click="loadMore"
          :loading="loading"
        >
          加载更多
        </van-button>
      </div>

      <!-- 暂无商品提示 -->
      <div class="empty-tip" v-if="!loading && goodsList.length === 0">
        暂无商品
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
const categories = ref([])
const selectedCategory = ref(1) // 默认选择第一个分类
const goodsList = ref([])
const loading = ref(false)
const hasMore = ref(true)
const currentPage = ref(1)
const pageSize = ref(20)
const searchKeyword = ref('') // 搜索关键词
const recommendList = ref([]) // 推荐商品列表

// 检查40100错误并跳转登录页
const checkAuthError = (data) => {
  if (data.code === 40100) {
    showToast('请先登录')
    router.push('/login')
    return true
  }
  return false
}

// 获取为你推荐商品
const getRecommendList = async () => {
  try {
    const response = await fetch('/goods/recommend?size=10', {
      method: 'GET',
      credentials: 'include'
    })
    const data = await response.json()

    if (checkAuthError(data)) return

    if (data.code === 0) {
      recommendList.value = data.data || []
    }
  } catch (error) {
    console.error('获取推荐商品失败:', error)
  }
}

// 获取商品分类
const getCategories = async () => {
  try {
    const response = await fetch('/goods/allClass', {
      method: 'GET',
      credentials: 'include'
    })
    const data = await response.json()
    
    if (checkAuthError(data)) return
    
    if (data.code === 0) {
      categories.value = data.data
      // 默认选择第一个分类
      if (data.data.length > 0) {
        selectedCategory.value = data.data[0].id
        getGoodsList()
      }
    } else {
      showToast(getErrorMessage(data, '获取分类失败'))
    }
  } catch (error) {
    console.error('获取分类失败:', error)
    showToast('获取分类失败')
    // 使用模拟数据
    useMockData()
  }
}

// 获取商品列表
const getGoodsList = async () => {
  loading.value = true
  try {
    const response = await fetch('/goods/search', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      credentials: 'include',
      body: JSON.stringify({
        pageNum: currentPage.value,
        pageSize: pageSize.value,
        goodsClass: selectedCategory.value,
        goodsName: searchKeyword.value || undefined // 添加搜索关键词
      })
    })
    const data = await response.json()
    
    if (checkAuthError(data)) return
    
    if (data.code === 0) {
      if (currentPage.value === 1) {
        goodsList.value = data.data.records
      } else {
        goodsList.value = [...goodsList.value, ...data.data.records]
      }
      
      hasMore.value = currentPage.value < data.data.pages
    } else {
      showToast(getErrorMessage(data, '获取商品列表失败'))
    }
  } catch (error) {
    console.error('获取商品列表失败:', error)
    showToast('获取商品列表失败')
    // 使用模拟数据
    useMockData()
  } finally {
    loading.value = false
  }
}

// 处理搜索
const handleSearch = () => {
  currentPage.value = 1
  goodsList.value = []
  getGoodsList()
}

// 选择分类
const selectCategory = (categoryId) => {
  selectedCategory.value = categoryId
  currentPage.value = 1
  goodsList.value = []
  getGoodsList()
}

// 加载更多
const loadMore = () => {
  currentPage.value++
  getGoodsList()
}

// 跳转到商品详情页
const goToGoodsDetail = (goodsId) => {
  router.push(`/goods-detail?id=${goodsId}`)
}

// 使用模拟数据（当后端不可用时）
const useMockData = () => {
  // 模拟分类数据
  categories.value = [
    { id: 1, name: '食品' },
    { id: 2, name: '电子' },
    { id: 3, name: '美妆' },
    { id: 4, name: '医药' },
    { id: 5, name: '衣装' },
    { id: 6, name: '其他' }
  ]
  
  // 模拟商品数据
  goodsList.value = [
    {
      id: 1,
      goodsName: '铁牛牛肉面',
      goodsImg: 'https://via.placeholder.com/200x200?text=商品图片',
      goodsPrice: 18.80,
      soldNum: 0
    },
    {
      id: 2,
      goodsName: '兰州拉面',
      goodsImg: 'https://via.placeholder.com/200x200?text=商品图片',
      goodsPrice: 28.80,
      soldNum: 0
    }
  ]
}

onMounted(() => {
  getCategories()
  getRecommendList()
})
</script>

<style scoped>
.home {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.content {
  padding: 16px;
}

/* 搜索框样式 */
.van-search {
  margin-bottom: 15px;
}

/* 拍卖专区入口 */
.auction-banner {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(135deg, #ff976a, #ee0a24);
  color: #fff;
  border-radius: 12px;
  padding: 12px 14px;
  margin-bottom: 12px;
  cursor: pointer;
}

.auction-banner-title {
  font-size: 15px;
  font-weight: 600;
}

.auction-banner-desc {
  font-size: 12px;
  opacity: 0.9;
}

/* 为你推荐样式 */
.recommend-section {
  margin-bottom: 16px;
  background-color: #fff;
  border-radius: 12px;
  padding: 12px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
}

.recommend-header {
  display: flex;
  align-items: baseline;
  gap: 8px;
  margin-bottom: 10px;
}

.recommend-title {
  font-size: 16px;
  font-weight: 600;
  margin: 0;
  color: #1d2129;
}

.recommend-tip {
  font-size: 11px;
  color: #86909c;
}

.recommend-list {
  display: flex;
  gap: 10px;
  overflow-x: auto;
  padding-bottom: 4px;
  scrollbar-width: none;
}

.recommend-list::-webkit-scrollbar {
  display: none;
}

.recommend-card {
  width: 108px;
  flex-shrink: 0;
  cursor: pointer;
}

.recommend-img-container {
  width: 108px;
  height: 108px;
  border-radius: 8px;
  overflow: hidden;
  background-color: #f2f3f5;
  margin-bottom: 6px;
}

.recommend-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.recommend-name {
  font-size: 13px;
  font-weight: 500;
  margin: 0 0 4px 0;
  color: #1d2129;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.recommend-price {
  font-size: 14px;
  font-weight: bold;
  color: #ee0a24;
}

/* 分类样式 */
.category-container {
  display: flex;
  overflow-x: auto;
  margin-bottom: 16px;
  padding-bottom: 8px;
  gap: 12px;
  scrollbar-width: none; /* Firefox 隐藏滚动条 */
  -ms-overflow-style: none; /* IE 和 Edge 隐藏滚动条 */
}

/* Chrome, Safari 和 Opera 隐藏滚动条 */
.category-container::-webkit-scrollbar {
  display: none;
}

.category-item {
  padding: 8px 16px;
  background-color: #fff;
  border-radius: 20px;
  border: 1px solid #eee;
  white-space: nowrap;
  cursor: pointer;
  transition: all 0.3s;
}

.category-item.active {
  background-color: #ee0a24;
  color: #fff;
  border-color: #ee0a24;
}

/* 商品列表样式 */
.goods-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.goods-card {
  background-color: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  cursor: pointer;
  transition: transform 0.2s;
}

.goods-card:hover {
  transform: translateY(-2px);
}

.goods-img-container {
  width: 100%;
  height: 150px;
  overflow: hidden;
}

.goods-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.goods-info {
  padding: 12px;
}

.goods-name {
  font-size: 14px;
  font-weight: 500;
  margin: 0 0 8px 0;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.goods-price {
  font-size: 16px;
  font-weight: bold;
  color: #ee0a24;
  margin-bottom: 4px;
}

.goods-sold {
  font-size: 12px;
  color: #999;
}

.goods-exchange-note {
  font-size: 11px;
  color: #ff976a;
  background-color: #fff7ed;
  border-radius: 4px;
  padding: 2px 6px;
  margin-top: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 加载更多 */
.load-more {
  text-align: center;
  margin-top: 20px;
}

/* 空状态提示 */
.empty-tip {
  text-align: center;
  padding: 40px 0;
  color: #999;
  font-size: 14px;
}
</style>