<template>
  <div class="order-detail">
    <van-nav-bar 
      title="订单详情" 
      left-text="返回" 
      left-arrow 
      @click-left="goBack" 
    />
    
    <div class="content" v-if="orderDetail">
      <!-- 步骤条（订单状态不是"已完成"时显示） -->
      <div class="steps-container" v-if="orderDetail.orderState !== '已取消'">
        <van-steps :active="activeStep">
          <van-step>待付款</van-step>
          <van-step>待发货</van-step>
          <van-step>配送中</van-step>
          <van-step>已送达</van-step>
          <van-step>已完成</van-step>
        </van-steps>
      </div>
      
      <!-- 订单基本信息 -->
      <div class="order-info">
        <div class="info-item">
          <span class="label">订单编号：</span>
          <span class="value">{{ orderDetail.id }}</span>
        </div>
        <div class="info-item">
          <span class="label">下单时间：</span>
          <span class="value">{{ formatTime(orderDetail.orderTime) }}</span>
        </div>
        <div class="info-item" v-if="orderDetail.payTime">
          <span class="label">支付时间：</span>
          <span class="value">{{ formatTime(orderDetail.payTime) }}</span>
        </div>
        <div class="info-item" v-if="orderDetail.finishTime">
          <span class="label">完成时间：</span>
          <span class="value">{{ formatTime(orderDetail.finishTime) }}</span>
        </div>
        <div class="info-item">
          <span class="label">订单状态：</span>
          <span class="value state">{{ orderDetail.orderState }}</span>
        </div>
      </div>
      
      <!-- 商品信息 -->
      <div class="goods-section">
        <h3 class="section-title">商品信息</h3>
        <div class="goods-info">
          <img 
            :src="$img(orderDetail.goodsImg)" 
            :alt="orderDetail.goodsName" 
            class="goods-img"
            @click="goToGoodsDetail"
          />
          <div class="goods-details">
            <h4 class="goods-name">{{ orderDetail.goodsName }}</h4>
            <div class="goods-meta">
              <span class="quantity">数量：{{ orderDetail.orderNum }}</span>
              <span class="price">总价：¥{{ orderDetail.totalPrice }}</span>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 商家信息 -->
      <div class="merchant-section">
        <h3 class="section-title">商家信息</h3>
        <div class="merchant-info">
          <img :src="$img(orderDetail.merchantImg)" :alt="orderDetail.merchantName" class="merchant-avatar" />
          <span class="merchant-name">{{ orderDetail.merchantName }}</span>
          <van-button
            size="small"
            type="primary"
            plain
            round
            class="contact-merchant-btn"
            @click="contactMerchant"
          >
            联系商家
          </van-button>
        </div>
      </div>
      
      <!-- 收货信息 -->
      <div class="address-section">
        <h3 class="section-title">收货信息</h3>
        <div class="address-info">
          <span class="address">{{ orderDetail.address }}</span>
        </div>
      </div>
      
      <!-- 备注信息 -->
      <div class="remark-section" v-if="orderDetail.remark">
        <h3 class="section-title">备注</h3>
        <div class="remark-info">
          <span class="remark">{{ orderDetail.remark }}</span>
        </div>
      </div>

      <!-- 商品评价 -->
      <div class="review-section" v-if="orderDetail.orderState === '已完成'">
        <h3 class="section-title">商品评价</h3>
        <div v-if="review" class="review-done">
          <div class="review-done-top">
            <van-rate :model-value="Number(review.rating)" readonly :size="14" />
            <span class="review-done-time">{{ formatTime(review.createTime) }}</span>
          </div>
          <div class="review-done-content">{{ review.content }}</div>
        </div>
        <div v-else class="review-entry">
          <span class="review-entry-tip">订单已完成，快来评价一下商品吧</span>
          <van-button type="primary" size="small" round @click="openReviewPopup">
            去评价
          </van-button>
        </div>
      </div>

      <!-- 底部按钮 -->
      <div class="action-buttons">
        <!-- 待支付状态：显示支付按钮和取消订单按钮 -->
        <div v-if="orderDetail.orderState === '待付款'" class="button-group">
          <van-button type="primary" size="large" round @click="handlePay" class="pay-btn">
            立即支付
          </van-button>
          <van-button type="default" size="large" round @click="handleCancel" class="cancel-btn">
            取消订单
          </van-button>
        </div>
        
        <!-- 待发货状态：显示取消订单按钮 -->
        <van-button 
          v-else-if="orderDetail.orderState === '待发货'" 
          type="default" 
          size="large" 
          round 
          @click="handleCancel"
          class="single-btn"
        >
          取消订单
        </van-button>
        
        <!-- 已送达状态：显示已取货按钮 -->
        <van-button 
          v-else-if="orderDetail.orderState === '已送达'" 
          type="primary" 
          size="large" 
          round 
          @click="handleConfirm"
          class="single-btn"
        >
          已取货
        </van-button>
        
        <!-- 其他状态不显示按钮 -->
      </div>
    </div>
    
    <!-- 加载状态 -->
    <div class="loading-container" v-else>
      <van-loading type="spinner" size="24px">加载中...</van-loading>
    </div>

    <!-- 评价弹窗 -->
    <van-popup v-model:show="showReviewPopup" position="bottom" round>
      <div class="review-popup">
        <h3 class="review-popup-title">评价商品</h3>
        <div class="review-rate-row">
          <span class="review-rate-label">评分</span>
          <van-rate v-model="reviewForm.rating" :size="24" />
        </div>
        <van-field
          v-model="reviewForm.content"
          type="textarea"
          rows="4"
          autosize
          maxlength="1000"
          show-word-limit
          placeholder="说说商品的质量、体验或对商家的评价吧"
          class="review-textarea"
        />
        <van-button
          block
          round
          type="primary"
          class="review-submit-btn"
          :loading="reviewSubmitting"
          @click="submitReview"
        >
          提交评价
        </van-button>
      </div>
    </van-popup>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast, showConfirmDialog } from 'vant'
import { getErrorMessage } from '../utils/error'

export default {
  name: 'OrderDetail',
  setup() {
    const route = useRoute()
    const router = useRouter()
    const orderDetail = ref(null)
    const loading = ref(false)
    const review = ref(null)
    const showReviewPopup = ref(false)
    const reviewForm = ref({ rating: 5, content: '' })
    const reviewSubmitting = ref(false)
    
    // 步骤条激活状态映射
    const stepMap = {
      '待支付': 0,
      '待发货': 1,
      '配送中': 2,
      '已送达': 3,
      '已完成': 4
    }
    
    // 计算当前激活的步骤
    const activeStep = ref(0)
    
    // 返回上一页
    const goBack = () => {
      router.back()
    }
    
    // 格式化时间
    const formatTime = (timeString) => {
      if (!timeString) return ''
      const date = new Date(timeString)
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    }
    
    // 跳转到商品详情页
    const goToGoodsDetail = () => {
      router.push({
        path: '/goods-detail',
        query: { id: orderDetail.value.goodsId }
      })
    }

    // 联系商家
    const contactMerchant = async () => {
      if (!orderDetail.value) return
      try {
        const response = await fetch('/im/start', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json'
          },
          credentials: 'include',
          body: JSON.stringify({ orderId: orderDetail.value.id })
        })
        const data = await response.json()
        if (data.code === 40100) {
          showToast('请先登录')
          router.push('/login')
          return
        }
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
    
    // 获取订单评价
    const getOrderReview = async (orderId) => {
      if (!orderId) return
      try {
        const response = await fetch(`/review/order?orderId=${orderId}`, {
          method: 'GET',
          credentials: 'include'
        })
        const data = await response.json()
        if (data.code === 40100) {
          showToast('请先登录')
          router.push('/login')
          return
        }
        if (data.code === 0) {
          review.value = data.data
        }
      } catch (error) {
        console.error('获取订单评价失败:', error)
      }
    }

    // 打开评价弹窗
    const openReviewPopup = () => {
      reviewForm.value = { rating: 5, content: '' }
      showReviewPopup.value = true
    }

    // 提交评价
    const submitReview = async () => {
      if (!orderDetail.value) return
      const content = reviewForm.value.content.trim()
      if (!content) {
        showToast('请输入评价内容')
        return
      }
      if (reviewSubmitting.value) return
      reviewSubmitting.value = true
      try {
        const response = await fetch('/review/add', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json'
          },
          credentials: 'include',
          body: JSON.stringify({
            orderId: orderDetail.value.id,
            rating: reviewForm.value.rating,
            content
          })
        })
        const data = await response.json()
        if (data.code === 40100) {
          showToast('请先登录')
          router.push('/login')
          return
        }
        if (data.code === 0) {
          showToast('评价成功')
          showReviewPopup.value = false
          await getOrderReview(orderDetail.value.id)
        } else {
          showToast(getErrorMessage(data, '评价失败'))
        }
      } catch (error) {
        console.error('评价失败:', error)
        showToast('评价失败，请重试')
      } finally {
        reviewSubmitting.value = false
      }
    }

    // 获取订单详情
    const getOrderDetail = async () => {
      const orderId = route.query.id
      if (!orderId) {
        showToast('订单ID不存在')
        router.back()
        return
      }
      
      loading.value = true
      try {
        const response = await fetch(`/orders/detail?id=${orderId}`, {
          method: 'GET',
          credentials: 'include'
        })
        const data = await response.json()
        
        if (data.code === 0) {
          orderDetail.value = data.data
          // 设置步骤条激活状态
          activeStep.value = stepMap[orderDetail.value.orderState] || 0
          if (orderDetail.value.orderState === '已完成') {
            await getOrderReview(orderDetail.value.id)
          } else {
            review.value = null
          }
        } else {
          showToast(getErrorMessage(data, '获取订单详情失败'))
        }
      } catch (error) {
        console.error('获取订单详情失败:', error)
        showToast('获取订单详情失败')
      } finally {
        loading.value = false
      }
    }
    

    
    // 处理支付
    const handlePay = async () => {
      showConfirmDialog({
        title: '确认支付',
        message: `确定要支付 ¥${orderDetail.value.totalPrice} 吗？`,
      }).then(async () => {
        try {
          const response = await fetch(`/orders/pay?id=${orderDetail.value.id}`, {
            method: 'GET',
            credentials: 'include'
          })
          
          const data = await response.json()
          
          if (data.code === 0) {
            showToast('支付成功')
            // 刷新订单详情
            getOrderDetail()
          } else {
            showToast(getErrorMessage(data, '支付失败'))
          }
        } catch (error) {
          console.error('支付失败:', error)
          showToast('支付失败，请重试')
        }
      }).catch(() => {
        // 用户取消
      })
    }
    
    // 处理取消订单
    const handleCancel = async () => {
      showConfirmDialog({
        title: '确认取消',
        message: '确定要取消这个订单吗？',
      }).then(async () => {
        try {
          const response = await fetch(`/orders/cancel?id=${orderDetail.value.id}`, {
            method: 'GET',
            credentials: 'include'
          })
          
          const data = await response.json()
          
          if (data.code === 0) {
            showToast('取消成功')
            // 刷新订单详情
            getOrderDetail()
          } else {
            showToast(getErrorMessage(data, '取消失败'))
          }
        } catch (error) {
          console.error('取消失败:', error)
          showToast('取消失败，请重试')
        }
      }).catch(() => {
        // 用户取消
      })
    }
    
    // 处理确认收货
    const handleConfirm = async () => {
      showConfirmDialog({
        title: '确认收货',
        message: '确定已取货吗？',
      }).then(async () => {
        try {
          const response = await fetch(`/orders/confirm?id=${orderDetail.value.id}`, {
            method: 'GET',
            credentials: 'include'
          })
          
          const data = await response.json()
          
          if (data.code === 0) {
            showToast('确认成功')
            // 刷新订单详情
            getOrderDetail()
          } else {
            showToast(getErrorMessage(data, '确认失败'))
          }
        } catch (error) {
          console.error('确认失败:', error)
          showToast('确认失败，请重试')
        }
      }).catch(() => {
        // 用户取消
      })
    }
    
    onMounted(() => {
      getOrderDetail()
    })
    
    return {
      orderDetail,
      activeStep,
      review,
      showReviewPopup,
      reviewForm,
      reviewSubmitting,
      goBack,
      formatTime,
      goToGoodsDetail,
      contactMerchant,
      openReviewPopup,
      submitReview,
      handlePay,
      handleCancel,
      handleConfirm
    }
  }
}
</script>

<style scoped>
.order-detail {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.content {
  padding: 16px;
  padding-bottom: 100px;
}

/* 步骤条 */
.steps-container {
  background-color: #fff;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

/* 订单基本信息 */
.order-info {
  background-color: #fff;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.info-item:last-child {
  margin-bottom: 0;
}

.label {
  font-size: 14px;
  color: #666;
  flex-shrink: 0;
}

.value {
  font-size: 14px;
  color: #333;
  text-align: right;
}

.state {
  color: #ee0a24;
  font-weight: 500;
}

/* 各信息区块 */
.goods-section,
.merchant-section,
.address-section,
.remark-section {
  background-color: #fff;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.section-title {
  font-size: 16px;
  font-weight: 500;
  margin: 0 0 12px 0;
  color: #333;
}

/* 商品信息 */
.goods-info {
  display: flex;
  gap: 12px;
}

.goods-img {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  object-fit: cover;
  cursor: pointer;
  flex-shrink: 0;
}

.goods-details {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.goods-name {
  font-size: 16px;
  font-weight: 500;
  margin: 0;
  line-height: 1.4;
}

.goods-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.quantity,
.price {
  font-size: 14px;
  color: #666;
}

.price {
  color: #ee0a24;
  font-weight: 500;
}

/* 商家信息 */
.merchant-info {
  display: flex;
  align-items: center;
  gap: 12px;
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

.contact-merchant-btn {
  margin-left: auto;
}

/* 地址信息 */
.address {
  font-size: 14px;
  color: #333;
  line-height: 1.5;
}

/* 备注信息 */
.remark {
  font-size: 14px;
  color: #666;
  line-height: 1.5;
}

/* 底部按钮 */
.action-buttons {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background-color: #fff;
  padding: 16px;
  border-top: 1px solid #f0f0f0;
}

/* 按钮组样式 - 两个按钮左右显示 */
.button-group {
  display: flex;
  gap: 12px;
  align-items: center;
}

.button-group .van-button {
  flex: 1;
  border-radius: 25px !important;
  font-weight: 500;
  font-size: 16px;
  height: 48px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.button-group .van-button:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

/* 支付按钮样式 */
.pay-btn {
  background: linear-gradient(135deg, #ee0a24, #ff6b6b);
  border: none;
  color: white !important;
}

.pay-btn:active {
  background: linear-gradient(135deg, #d40a1f, #e55c5c);
}

/* 取消按钮样式 */
.cancel-btn {
  background: #f8f9fa;
  border: 1px solid #e8e8e8;
  color: #666 !important;
}

.cancel-btn:active {
  background: #e9ecef;
  border-color: #d9d9d9;
}

/* 单个按钮样式 */
.single-btn {
  border-radius: 25px !important;
  font-weight: 500;
  font-size: 16px;
  height: 48px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.single-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.single-btn.van-button--default {
  background: #f8f9fa;
  border: 1px solid #e8e8e8;
  color: #666 !important;
}

.single-btn.van-button--primary {
  background: linear-gradient(135deg, #ee0a24, #ff6b6b);
  border: none;
  color: white !important;
}

/* 加载状态 */
.loading-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 200px;
}

/* 商品评价 */
.review-section {
  background-color: #fff;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.review-entry {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
}

.review-entry-tip {
  font-size: 14px;
  color: #4e5969;
}

.review-done-top {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.review-done-time {
  font-size: 12px;
  color: #86909c;
}

.review-done-content {
  font-size: 14px;
  color: #1d2129;
  line-height: 1.6;
  word-break: break-word;
}

.review-popup {
  padding: 20px 16px 24px;
}

.review-popup-title {
  text-align: center;
  font-size: 17px;
  margin: 0 0 16px;
  color: #1d2129;
}

.review-rate-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.review-rate-label {
  font-size: 14px;
  color: #4e5969;
}

.review-textarea {
  background-color: #f7f8fa;
  border-radius: 8px;
  margin-bottom: 16px;
  padding: 8px 12px;
}

.review-submit-btn {
  margin-top: 4px;
}
</style>