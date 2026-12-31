<template>
  <div class="goods-detail">
    <van-nav-bar 
      title="商品详情" 
      left-text="返回" 
      left-arrow 
      @click-left="goBack" 
    />
    
    <div class="content">
      <!-- 商品图片 -->
      <div class="goods-img-container">
        <img :src="$img(goodsDetail.goodsImg)" :alt="goodsDetail.goodsName" class="goods-img" />
      </div>
      
      <!-- 商品信息 -->
      <div class="goods-info">
        <h1 class="goods-name">{{ goodsDetail.goodsName }}</h1>
        <div class="goods-price">¥{{ goodsDetail.goodsPrice }}</div>
        
        <div class="goods-meta">
          <span class="sold-num">已售 {{ goodsDetail.soldNum }}</span>
          <span class="remain-num">库存 {{ goodsDetail.remainNum }}</span>
        </div>
        
        <!-- 商家信息 -->
        <div class="merchant-info" v-if="goodsDetail.merchantName" @click="goMerchantDetail">
          <div class="merchant-header">
            <img :src="$img(goodsDetail.merchantImg)" :alt="goodsDetail.merchantName" class="merchant-avatar" />
            <span class="merchant-name">{{ goodsDetail.merchantName }}</span>
            <div class="merchant-right">
              <span class="merchant-score" v-if="goodsDetail.merchantScore && goodsDetail.merchantScore > 0">
                评分 {{ goodsDetail.merchantScore }}
              </span>
              <van-icon name="arrow" class="merchant-arrow" />
            </div>
          </div>
        </div>
        
        <!-- 商品描述 -->
        <div class="goods-desc">
          <h3>商品描述</h3>
          <p>{{ goodsDetail.goodsDesc || '暂无描述' }}</p>
        </div>

        <!-- 换物备注 -->
        <div class="exchange-note" v-if="goodsDetail.exchangeNote">
          <div class="exchange-note-header">
            <span class="exchange-note-title">换物备注</span>
            <van-button size="mini" type="primary" plain round @click="contactMerchant">
              和商家聊聊交换
            </van-button>
          </div>
          <div class="exchange-note-content">{{ goodsDetail.exchangeNote }}</div>
        </div>

        <!-- 商品评价 -->
        <div class="reviews-section">
          <div class="reviews-header">
            <h3>商品评价（{{ reviewSummary.reviewCount || 0 }}）</h3>
            <div class="reviews-score" v-if="reviewSummary.reviewCount > 0">
              <van-rate
                :model-value="Number(reviewSummary.avgScore || 0)"
                readonly
                allow-half
                :size="14"
              />
              <span>{{ reviewSummary.avgScore }} 分</span>
            </div>
            <span class="no-score" v-else>暂无评分</span>
          </div>
          <div class="review-list" v-if="reviewSummary.reviews && reviewSummary.reviews.length > 0">
            <div v-for="review in reviewSummary.reviews" :key="review.id" class="review-item">
              <img
                :src="$img(review.reviewerAvatar || defaultAvatar)"
                class="review-avatar"
                alt="评价人头像"
              />
              <div class="review-body">
                <div class="review-top">
                  <span class="review-author">{{ review.reviewerName || '用户' }}</span>
                  <span class="review-time">{{ formatReviewTime(review.createTime) }}</span>
                </div>
                <van-rate :model-value="Number(review.rating)" readonly :size="12" />
                <div class="review-content">{{ review.content }}</div>
              </div>
            </div>
          </div>
          <div class="review-empty" v-else>暂无评价</div>
        </div>
      </div>
      
      <!-- 下单按钮 -->
      <van-action-bar>
        <van-action-bar-icon
          :icon="isFavorite ? 'star' : 'star-o'"
          :color="isFavorite ? '#ff976a' : ''"
          :text="favoriteLoading ? '...' : (isFavorite ? '已收藏' : '收藏')"
          @click="toggleFavorite"
        />
        <van-action-bar-icon icon="cart-o" text="购物车" disabled />
        <van-action-bar-icon icon="chat-o" text="联系商家" @click="contactMerchant" />
        <van-action-bar-button type="warning" text="加入购物车" />
        <van-action-bar-button
          type="danger"
          text="立即购买"
          @click="showOrderPanel = true"
        />
      </van-action-bar>

      <!-- 下单面板 -->
      <van-action-sheet v-model:show="showOrderPanel" title="确认下单">
        <div class="order-panel-content">
          <!-- 商品信息 -->
          <div class="order-goods-info">
            <img :src="$img(goodsDetail.goodsImg)" :alt="goodsDetail.goodsName" class="order-goods-img" />
            <div class="order-goods-details">
              <h3 class="order-goods-name">{{ goodsDetail.goodsName }}</h3>
              <div class="order-goods-price">¥{{ goodsDetail.goodsPrice }}</div>
              <div class="order-goods-stock">库存 {{ goodsDetail.remainNum }}</div>
            </div>
          </div>
          
          <!-- 数量选择 -->
          <div class="quantity-selector">
            <span class="quantity-label">购买数量：</span>
            <van-stepper 
              v-model="orderQuantity" 
              :max="goodsDetail.remainNum" 
              :min="1"
              integer
            />
          </div>
          
          <!-- 收货地址 -->
          <div class="address-input">
            <van-field 
              v-model="orderAddress" 
              label="收货地址" 
              placeholder="请输入收货地址"
              required
            />
          </div>
          
          <!-- 备注信息 -->
          <div class="remark-input">
            <van-field 
              v-model="orderRemark" 
              label="备注" 
              placeholder="选填，如：不要辣、特殊要求等"
              type="textarea"
              rows="2"
            />
          </div>
          
          <!-- 下单按钮 -->
          <div class="confirm-order-btn">
            <van-button 
              type="primary" 
              size="large" 
              block
              @click="handleOrderSubmit"
              :loading="orderLoading"
            >
              确认下单
            </van-button>
          </div>
        </div>
      </van-action-sheet>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast, showConfirmDialog, ActionBar, ActionBarIcon, ActionBarButton } from 'vant'
import { getErrorMessage } from '../utils/error'

const route = useRoute()
const router = useRouter()

// 商品详情数据
const goodsDetail = ref({
  goodsName: '',
  goodsImg: '',
  goodsPrice: 0,
  soldNum: 0,
  remainNum: 0,
  goodsDesc: '',
  exchangeNote: '',
  merchantId: null,
  merchantScore: 0,
  merchantName: '',
  merchantImg: ''
})

// 商品评价汇总
const reviewSummary = ref({
  avgScore: 0,
  reviewCount: 0,
  reviews: []
})
const defaultAvatar = 'https://sf1-ttcdn-tos.pstatp.com/obj/ee-appicon/feishu.ico'

// 收藏状态
const isFavorite = ref(false)
const favoriteLoading = ref(false)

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

// 获取商品详情
const getGoodsDetail = async () => {
  const goodsId = route.query.id
  if (!goodsId) {
    showToast('商品ID不存在')
    router.back()
    return
  }

  try {
    const response = await fetch(`/goods/detail?id=${goodsId}`, {
      method: 'GET',
      credentials: 'include'
    })
    const data = await response.json()
    
    if (checkAuthError(data)) return
    
    if (data.code === 0) {
      goodsDetail.value = data.data
      getFavoriteStatus(goodsDetail.value.id || goodsId)
      getGoodsReviews(goodsDetail.value.id || goodsId)
    } else {
      showToast(getErrorMessage(data, '获取商品详情失败'))
      // 使用模拟数据
      useMockData(goodsId)
    }
  } catch (error) {
    console.error('获取商品详情失败:', error)
    showToast('获取商品详情失败')
    // 使用模拟数据
    useMockData(goodsId)
  }
}

// 获取商品评价
const getGoodsReviews = async (goodsId) => {
  if (!goodsId) return
  try {
    const response = await fetch(`/review/goods?goodsId=${goodsId}`, {
      method: 'GET',
      credentials: 'include'
    })
    const data = await response.json()
    if (checkAuthError(data)) return
    if (data.code === 0 && data.data) {
      reviewSummary.value = data.data
    }
  } catch (error) {
    console.error('获取商品评价失败:', error)
  }
}

const formatReviewTime = (timeString) => {
  if (!timeString) return ''
  const date = new Date(timeString)
  if (Number.isNaN(date.getTime())) return ''
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 进入商家详情
const goMerchantDetail = () => {
  if (!goodsDetail.value.merchantId) {
    showToast('商家信息不存在')
    return
  }
  router.push({ path: '/merchant-detail', query: { id: goodsDetail.value.merchantId } })
}

// 获取商品收藏状态
const getFavoriteStatus = async (goodsId) => {
  if (!goodsId) return
  try {
    const response = await fetch(`/favorite/status?goodsId=${goodsId}`, {
      method: 'GET',
      credentials: 'include'
    })
    const data = await response.json()
    if (checkAuthError(data)) return
    if (data.code === 0) {
      isFavorite.value = Boolean(data.data)
    }
  } catch (error) {
    console.error('获取收藏状态失败:', error)
  }
}

// 联系商家
const contactMerchant = async () => {
  const goodsId = goodsDetail.value.id || Number(route.query.id)
  if (!goodsId) {
    showToast('商品ID不存在')
    return
  }
  try {
    const response = await fetch('/im/start', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      credentials: 'include',
      body: JSON.stringify({ goodsId })
    })
    const data = await response.json()
    if (checkAuthError(data)) return
    if (data.code === 0 && data.data) {
      router.push({ path: '/chat-window', query: { conversationId: data.data } })
    } else {
      const errorMsg = data.description && data.description.trim() !== '' ? data.description : data.message
      showToast(errorMsg || '发起会话失败')
    }
  } catch (error) {
    console.error('联系商家失败:', error)
    showToast('联系商家失败，请稍后重试')
  }
}

// 收藏/取消收藏
const toggleFavorite = async () => {
  if (favoriteLoading.value) return
  const goodsId = goodsDetail.value.id || Number(route.query.id)
  if (!goodsId) {
    showToast('商品ID不存在')
    return
  }
  favoriteLoading.value = true
  try {
    const action = isFavorite.value ? 'cancel' : 'add'
    const response = await fetch(`/favorite/${action}`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      credentials: 'include',
      body: JSON.stringify({ goodsId })
    })
    const data = await response.json()
    if (checkAuthError(data)) return
    if (data.code === 0) {
      isFavorite.value = !isFavorite.value
      showToast(isFavorite.value ? '收藏成功' : '已取消收藏')
    } else {
      const errorMsg = data.description && data.description.trim() !== '' ? data.description : data.message
      showToast(errorMsg || '操作失败')
    }
  } catch (error) {
    console.error('收藏操作失败:', error)
    showToast('操作失败，请重试')
  } finally {
    favoriteLoading.value = false
  }
}

// 使用模拟数据
const useMockData = (goodsId) => {
  const mockData = {
    1: {
      id: 1,
      merchantName: '李政阳',
      merchantImg: 'https://img2.baidu.com/it/u=50984261,1864835341&fm=253&fmt=auto&app=120&f=JPEG?w=500&h=500',
      goodsName: '铁牛牛肉面',
      goodsImg: 'https://via.placeholder.com/400x400?text=商品图片',
      goodsPrice: 18.80,
      soldNum: 0,
      remainNum: 28,
      goodsDesc: '我不吃牛肉'
    },
    2: {
      id: 2,
      merchantName: '张老板',
      merchantImg: 'https://img2.baidu.com/it/u=50984261,1864835341&fm=253&fmt=auto&app=120&f=JPEG?w=500&h=500',
      goodsName: '兰州拉面',
      goodsImg: 'https://via.placeholder.com/400x400?text=商品图片',
      goodsPrice: 28.80,
      soldNum: 0,
      remainNum: 8,
      goodsDesc: '嘎嘎香'
    }
  }
  
  goodsDetail.value = mockData[goodsId] || {
    goodsName: '示例商品',
    goodsImg: 'https://via.placeholder.com/400x400?text=商品图片',
    goodsPrice: 99.99,
    soldNum: 100,
    remainNum: 50,
    goodsDesc: '这是一个示例商品描述'
  }
}

// 下单相关数据
const showOrderPanel = ref(false)
const orderQuantity = ref(1)
const orderAddress = ref('')
const orderRemark = ref('')
const orderLoading = ref(false)

// 处理下单提交
const handleOrderSubmit = async () => {
  // 验证表单
  if (!orderAddress.value.trim()) {
    showToast('请输入收货地址')
    return
  }
  
  if (orderQuantity.value < 1) {
    showToast('购买数量不能小于1')
    return
  }
  
  if (orderQuantity.value > goodsDetail.value.remainNum) {
    showToast('购买数量不能超过库存')
    return
  }
  
  // 显示确认对话框
  showConfirmDialog({
    title: '确认下单',
    message: `确定要购买 ${orderQuantity.value} 件商品吗？`,
  }).then(async () => {
    // 用户确认下单
    await submitOrder()
  }).catch(() => {
    // 用户取消
    console.log('用户取消下单')
  })
}

// 提交订单
const submitOrder = async () => {
  orderLoading.value = true
  
  try {
    const orderData = {
      goodsId: goodsDetail.value.id || route.query.id,
      orderNum: orderQuantity.value,
      address: orderAddress.value.trim(),
      remark: orderRemark.value.trim() || null
    }
    
    const response = await fetch('/orders/add', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      credentials: 'include',
      body: JSON.stringify(orderData)
    })
    
    const data = await response.json()
    
    if (checkAuthError(data)) return
    
    if (data.code === 0) {
      showToast('下单成功')
      showOrderPanel.value = false
      // 重置表单
      orderQuantity.value = 1
      orderAddress.value = ''
      orderRemark.value = ''
      // 刷新商品详情（库存可能变化）
      getGoodsDetail()
    } else if (data.code === 40101) {
      showToast('不能购买自己的商品')
    } else {
      showToast(getErrorMessage(data, '下单失败'))
    }
  } catch (error) {
    console.error('下单失败:', error)
    showToast('下单失败，请重试')
  } finally {
    orderLoading.value = false
  }
}

onMounted(() => {
  getGoodsDetail()
})
</script>

<style scoped>
.goods-detail {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.content {
  padding-bottom: 80px;
}

/* 商品图片 */
.goods-img-container {
  width: 100%;
  height: 300px;
  overflow: hidden;
  background-color: #fff;
}

.goods-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* 商品信息 */
.goods-info {
  background-color: #fff;
  padding: 16px;
  margin-bottom: 16px;
}

.goods-name {
  font-size: 18px;
  font-weight: bold;
  margin: 0 0 12px 0;
  line-height: 1.4;
}

.goods-price {
  font-size: 24px;
  font-weight: bold;
  color: #ee0a24;
  margin-bottom: 12px;
}

.goods-meta {
  display: flex;
  gap: 16px;
  margin-bottom: 16px;
  font-size: 14px;
  color: #666;
}

/* 商家信息 */
.merchant-info {
  padding: 16px 0;
  border-top: 1px solid #f0f0f0;
  border-bottom: 1px solid #f0f0f0;
  margin: 16px 0;
}

.merchant-header {
  display: flex;
  align-items: center;
  gap: 12px;
}

.merchant-info {
  cursor: pointer;
}

.merchant-right {
  margin-left: auto;
  display: flex;
  align-items: center;
  gap: 6px;
}

.merchant-score {
  font-size: 13px;
  color: #ff976a;
  font-weight: 500;
}

.merchant-arrow {
  color: #c8c9cc;
}

.merchant-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
}

.merchant-name {
  font-size: 16px;
  font-weight: 500;
}

/* 商品描述 */
.goods-desc h3 {
  font-size: 16px;
  font-weight: 500;
  margin: 0 0 8px 0;
}

.goods-desc p {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
  margin: 0;
}

/* 换物备注 */
.exchange-note {
  margin-top: 16px;
  padding: 12px;
  background-color: #fff7ed;
  border-radius: 8px;
}

.exchange-note-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.exchange-note-title {
  font-size: 15px;
  font-weight: 600;
  color: #ff976a;
}

.exchange-note-content {
  font-size: 14px;
  color: #1d2129;
  line-height: 1.6;
  word-break: break-word;
}

/* 商品评价 */
.reviews-section {
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

.reviews-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.reviews-header h3 {
  font-size: 16px;
  font-weight: 500;
  margin: 0;
}

.reviews-score {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #ff976a;
}

.no-score {
  font-size: 12px;
  color: #86909c;
}

.review-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 10px 0;
  border-bottom: 1px solid #f2f3f5;
}

.review-item:last-child {
  border-bottom: none;
}

.review-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
}

.review-body {
  flex: 1;
  min-width: 0;
}

.review-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.review-author {
  font-size: 13px;
  color: #4e5969;
  font-weight: 500;
}

.review-time {
  font-size: 11px;
  color: #86909c;
}

.review-content {
  margin-top: 6px;
  font-size: 14px;
  color: #1d2129;
  line-height: 1.5;
  word-break: break-word;
}

.review-empty {
  text-align: center;
  color: #86909c;
  font-size: 13px;
  padding: 12px 0;
}

/* 下单按钮 */
.order-footer {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background-color: #fff;
  padding: 16px;
  border-top: 1px solid #f0f0f0;
}

.order-btn {
  width: 100%;
}

.order-btn:disabled {
  background-color: #ccc;
  border-color: #ccc;
  color: #999;
}

/* 下单面板样式 */
.order-panel-content {
  padding: 16px 16px 160px;
}

.order-goods-info {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.order-goods-img {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  object-fit: cover;
}

.order-goods-details {
  flex: 1;
}

.order-goods-name {
  font-size: 16px;
  font-weight: 500;
  margin: 0 0 8px 0;
  line-height: 1.4;
}

.order-goods-price {
  font-size: 18px;
  font-weight: bold;
  color: #ee0a24;
  margin-bottom: 4px;
}

.order-goods-stock {
  font-size: 14px;
  color: #666;
}

.quantity-selector {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
  padding: 12px 0;
}

.quantity-label {
  font-size: 16px;
  font-weight: 500;
}

.address-input,
.remark-input {
  margin-bottom: 16px;
}

.confirm-order-btn {
  margin-top: 24px;
}
</style>