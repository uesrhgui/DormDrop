<template>
  <div class="auction-detail-page">
    <van-nav-bar
      title="拍卖详情"
      left-text="返回"
      left-arrow
      @click-left="goBack"
    />

    <div class="content" v-if="auction">
      <div class="auction-card">
        <img :src="$img(auction.goodsImg || defaultImg)" class="detail-img" alt="拍品图片" />
        <div class="detail-header">
          <span class="status-tag" :class="statusClass(auction.status)">{{ auction.status }}</span>
          <h2 class="detail-title">{{ auction.goodsName }}</h2>
        </div>
        <div class="merchant-row">
          <img :src="$img(auction.merchantAvatar || defaultAvatar)" class="merchant-avatar" alt="商家头像" />
          <span>{{ auction.merchantName || '商家' }}</span>
        </div>
        <p class="detail-desc">{{ auction.goodsDesc || '暂无描述' }}</p>
      </div>

      <div class="price-card">
        <div class="price-main">
          <div class="price-label">当前最高价</div>
          <div class="price-value">¥{{ auction.currentPrice }}</div>
          <div class="bidder-info" v-if="auction.highestBidderId">
            <img :src="$img(auction.highestBidderAvatar || defaultAvatar)" class="bidder-avatar" alt="头像" />
            <span>
              {{ auction.highestBidderName || '用户' }}
              {{ auction.highestBidTime ? formatTime(auction.highestBidTime) : '' }}
            </span>
          </div>
          <div class="bidder-info" v-else>暂无出价</div>
        </div>
        <div class="price-grid">
          <div class="price-item">
            <span>起拍价</span>
            <strong>¥{{ auction.startPrice }}</strong>
          </div>
          <div class="price-item">
            <span>最低加价</span>
            <strong>¥{{ auction.minIncrement }}</strong>
          </div>
          <div class="price-item" v-if="auction.expectedPrice !== null && auction.expectedPrice !== undefined">
            <span>预估价（仅自己可见）</span>
            <strong>¥{{ auction.expectedPrice }}</strong>
          </div>
          <div class="price-item">
            <span>截止时间</span>
            <strong>{{ formatTime(auction.endTime) }}</strong>
          </div>
        </div>
      </div>

      <div class="status-tip" v-if="auction.status === '已成交' && auction.orderId">
        <div class="status-tip-text">已成交，已为最高出价人自动创建待付款订单。</div>
        <van-button v-if="isWinner" size="small" type="primary" round @click="goOrder">
          去支付订单
        </van-button>
      </div>
      <div class="status-tip" v-else-if="auction.status === '已流拍'">
        拍卖已结束，无人出价，已流拍。
      </div>

      <div class="owner-actions" v-if="auction.canCloseEarly">
        <van-button block round type="warning" :loading="closing" @click="handleCloseEarly">
          达到预估价，提前截止
        </van-button>
      </div>

      <div class="bid-card" v-if="auction.status === '进行中' && !isOwner">
        <h3 class="section-title">出价竞拍</h3>
        <div class="bid-tip">当前最低出价：¥{{ minNextBid }}</div>
        <div class="bid-input-row">
          <van-field
            v-model="bidPrice"
            type="number"
            placeholder="请输入出价金额"
            class="bid-input"
          />
          <van-button type="danger" round :loading="bidding" @click="submitBid">出价</van-button>
        </div>
      </div>

      <div class="bids-card">
        <h3 class="section-title">出价记录（{{ bids.length }}）</h3>
        <div class="bid-list" v-if="bids.length > 0">
          <div v-for="(bid, index) in bids" :key="bid.id" class="bid-item">
            <div class="bid-user">
              <img :src="$img(bid.bidderAvatar || defaultAvatar)" class="bid-avatar" alt="头像" />
              <span class="bid-name">{{ bid.bidderName || '用户' }}</span>
              <span v-if="index === 0" class="top-tag">最高</span>
            </div>
            <div class="bid-right">
              <span class="bid-amount">¥{{ bid.bidPrice }}</span>
              <span class="bid-time">{{ formatTime(bid.createTime) }}</span>
            </div>
          </div>
        </div>
        <div class="empty-bid" v-else>暂无出价记录</div>
      </div>
    </div>

    <div class="loading-state" v-else>
      <van-loading type="spinner" size="24px">加载中...</van-loading>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast, showConfirmDialog } from 'vant'

const route = useRoute()
const router = useRouter()
const auctionId = Number(route.query.id)
const defaultAvatar = 'https://sf1-ttcdn-tos.pstatp.com/obj/ee-appicon/feishu.ico'
const defaultImg = 'https://via.placeholder.com/400x400?text=拍品'

const auction = ref(null)
const bids = ref([])
const bidPrice = ref('')
const bidding = ref(false)
const closing = ref(false)
const loading = ref(true)
let pollTimer = null

const currentUserId = (() => {
  try {
    const user = JSON.parse(localStorage.getItem('user') || 'null')
    return user ? user.id : null
  } catch (error) {
    return null
  }
})()

const isOwner = computed(() => {
  return auction.value && Number(auction.value.merchantId) === Number(currentUserId)
})

const isWinner = computed(() => {
  return auction.value && auction.value.highestBidderId &&
    Number(auction.value.highestBidderId) === Number(currentUserId)
})

const minNextBid = computed(() => {
  if (!auction.value) return 0
  if (auction.value.highestBidderId) {
    return Number((Number(auction.value.currentPrice) + Number(auction.value.minIncrement)).toFixed(2))
  }
  return Number(Number(auction.value.startPrice).toFixed(2))
})

const goBack = () => {
  router.back()
}

const checkAuthError = (data) => {
  if (data.code === 40100) {
    showToast('请先登录')
    router.push('/login')
    return true
  }
  return false
}

const getErrorMessage = (data, fallback) => {
  if (data && data.description && data.description.trim() !== '') {
    return data.description
  }
  return (data && data.message) || fallback
}

const statusClass = (status) => {
  if (status === '已成交') return 'sold'
  if (status === '已流拍') return 'unsold'
  return 'ongoing'
}

const formatTime = (timeString) => {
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

const loadDetail = async () => {
  if (!auctionId) {
    showToast('拍卖ID不存在')
    router.back()
    return
  }
  try {
    const response = await fetch(`/auction/detail?id=${auctionId}`, {
      method: 'GET',
      credentials: 'include'
    })
    const data = await response.json()
    if (checkAuthError(data)) return
    if (data.code === 0) {
      auction.value = data.data
    } else {
      showToast(getErrorMessage(data, '获取拍卖详情失败'))
    }
  } catch (error) {
    console.error('获取拍卖详情失败:', error)
    showToast('获取拍卖详情失败')
  } finally {
    loading.value = false
  }
}

const loadBids = async () => {
  if (!auctionId) return
  try {
    const response = await fetch(`/auction/bids?auctionId=${auctionId}`, {
      method: 'GET',
      credentials: 'include'
    })
    const data = await response.json()
    if (checkAuthError(data)) return
    if (data.code === 0) {
      bids.value = data.data || []
    }
  } catch (error) {
    console.error('获取出价记录失败:', error)
  }
}

const loadData = async (initial = false) => {
  await loadDetail()
  await loadBids()
  if (initial && auction.value && auction.value.status === '进行中' && !isOwner.value) {
    bidPrice.value = minNextBid.value.toFixed(2)
  }
}

const submitBid = async () => {
  if (!auction.value) return
  const price = parseFloat(bidPrice.value)
  if (Number.isNaN(price) || price <= 0) {
    showToast('请输入正确的出价金额')
    return
  }
  if (price < minNextBid.value) {
    showToast(`最低出价为 ¥${minNextBid.value}`)
    return
  }
  if (bidding.value) return
  bidding.value = true
  try {
    const response = await fetch('/auction/bid', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      credentials: 'include',
      body: JSON.stringify({ auctionId, bidPrice: price })
    })
    const data = await response.json()
    if (checkAuthError(data)) return
    if (data.code === 0) {
      showToast('出价成功')
      await loadData(false)
      bidPrice.value = minNextBid.value.toFixed(2)
    } else {
      showToast(getErrorMessage(data, '出价失败'))
    }
  } catch (error) {
    console.error('出价失败:', error)
    showToast('出价失败，请重试')
  } finally {
    bidding.value = false
  }
}

const handleCloseEarly = () => {
  if (!auction.value) return
  showConfirmDialog({
    title: '提前截止拍卖',
    message: `当前最高出价 ¥${auction.value.currentPrice} 已达到预估价，确定提前截止并成交吗？`,
    confirmButtonColor: '#ff976a'
  }).then(async () => {
    closing.value = true
    try {
      const response = await fetch('/auction/close', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        credentials: 'include',
        body: JSON.stringify({ id: auctionId })
      })
      const data = await response.json()
      if (checkAuthError(data)) return
      if (data.code === 0) {
        showToast('已提前截止，成交订单已生成')
        await loadData(false)
      } else {
        showToast(getErrorMessage(data, '操作失败'))
      }
    } catch (error) {
      console.error('提前截止失败:', error)
      showToast('操作失败，请重试')
    } finally {
      closing.value = false
    }
  }).catch(() => {})
}

const goOrder = () => {
  if (auction.value && auction.value.orderId) {
    router.push({ path: '/order-detail', query: { id: auction.value.orderId } })
  }
}

onMounted(async () => {
  await loadData(true)
  pollTimer = setInterval(() => {
    loadData(false)
  }, 5000)
})

onUnmounted(() => {
  if (pollTimer) {
    clearInterval(pollTimer)
    pollTimer = null
  }
})
</script>

<style scoped>
.auction-detail-page {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 30px;
  box-sizing: border-box;
}

.content {
  padding: 12px 16px;
}

.auction-card,
.price-card,
.bid-card,
.bids-card {
  background-color: #fff;
  border-radius: 12px;
  padding: 14px;
  margin-bottom: 12px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
}

.detail-img {
  width: 100%;
  height: 220px;
  object-fit: cover;
  border-radius: 8px;
  margin-bottom: 12px;
  background-color: #f2f3f5;
}

.detail-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
}

.status-tag {
  font-size: 11px;
  padding: 2px 6px;
  border-radius: 8px;
  flex-shrink: 0;
}

.status-tag.ongoing {
  background-color: #e8f8ef;
  color: #07c160;
}

.status-tag.sold {
  background-color: #e8f1ff;
  color: #1989fa;
}

.status-tag.unsold {
  background-color: #f2f3f5;
  color: #86909c;
}

.detail-title {
  font-size: 18px;
  font-weight: 600;
  margin: 0;
  color: #1d2129;
}

.merchant-row {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #4e5969;
  margin-bottom: 10px;
}

.merchant-avatar {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  object-fit: cover;
}

.detail-desc {
  font-size: 14px;
  color: #4e5969;
  line-height: 1.6;
  margin: 0;
  white-space: pre-wrap;
  word-break: break-word;
}

.price-main {
  text-align: center;
  padding-bottom: 14px;
  border-bottom: 1px solid #f2f3f5;
  margin-bottom: 14px;
}

.price-label {
  font-size: 12px;
  color: #86909c;
  margin-bottom: 4px;
}

.price-value {
  font-size: 28px;
  font-weight: 700;
  color: #ee0a24;
  margin-bottom: 6px;
}

.bidder-info {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  font-size: 12px;
  color: #86909c;
}

.bidder-avatar {
  width: 20px;
  height: 20px;
  border-radius: 50%;
  object-fit: cover;
}

.price-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
}

.price-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
  font-size: 12px;
  color: #86909c;
}

.price-item strong {
  color: #1d2129;
  font-size: 14px;
}

.status-tip {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  background-color: #e8f1ff;
  color: #1989fa;
  border-radius: 10px;
  padding: 12px;
  font-size: 13px;
  margin-bottom: 12px;
}

.owner-actions {
  margin-bottom: 12px;
}

.section-title {
  font-size: 15px;
  font-weight: 600;
  margin: 0 0 12px;
  color: #1d2129;
}

.bid-tip {
  font-size: 13px;
  color: #ff976a;
  margin-bottom: 10px;
}

.bid-input-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.bid-input {
  flex: 1;
  padding: 0;
  background-color: #f7f8fa;
  border-radius: 18px;
}

.bid-input :deep(.van-field__body) {
  padding: 6px 12px;
}

.bid-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid #f2f3f5;
}

.bid-item:last-child {
  border-bottom: none;
}

.bid-user {
  display: flex;
  align-items: center;
  gap: 8px;
}

.bid-avatar {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  object-fit: cover;
}

.bid-name {
  font-size: 13px;
  color: #1d2129;
}

.top-tag {
  font-size: 10px;
  color: #ee0a24;
  background-color: #fff1f0;
  padding: 1px 6px;
  border-radius: 8px;
}

.bid-right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 2px;
}

.bid-amount {
  font-size: 14px;
  font-weight: 600;
  color: #ee0a24;
}

.bid-time {
  font-size: 11px;
  color: #86909c;
}

.empty-bid {
  text-align: center;
  color: #86909c;
  font-size: 13px;
  padding: 12px 0;
}

.loading-state {
  text-align: center;
  padding-top: 80px;
}
</style>
