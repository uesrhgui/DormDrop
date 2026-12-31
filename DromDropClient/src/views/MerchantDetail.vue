<template>
  <div class="merchant-detail-page">
    <van-nav-bar
      title="商家详情"
      left-text="返回"
      left-arrow
      @click-left="goBack"
    />

    <div class="content" v-if="merchant">
      <div class="merchant-card">
        <div class="merchant-header">
          <img :src="$img(merchant.merchantAvatar || defaultAvatar)" class="merchant-avatar" alt="商家头像" />
          <div class="merchant-info">
            <h2 class="merchant-name">{{ merchant.merchantName || '商家' }}</h2>
            <div class="merchant-score-row">
              <van-rate
                :model-value="Number(merchant.score || 0)"
                readonly
                allow-half
                :size="15"
              />
              <span class="score-text">{{ merchant.score ? merchant.score : '暂无' }}</span>
              <span class="review-count">评价 {{ merchant.reviewCount || 0 }}</span>
            </div>
          </div>
        </div>
        <div class="merchant-footer">
          <span class="goods-count">在售商品 {{ merchant.goodsCount || 0 }} 件</span>
          <van-button size="small" type="primary" round @click="contactMerchant">
            联系商家
          </van-button>
        </div>
      </div>

      <div class="goods-section">
        <h3 class="section-title">在售商品</h3>
        <div class="goods-list" v-if="merchant.goodsList && merchant.goodsList.length > 0">
          <div
            v-for="goods in merchant.goodsList"
            :key="goods.id"
            class="goods-card"
            @click="goGoodsDetail(goods.id)"
          >
            <img :src="$img(goods.goodsImg)" class="goods-img" alt="商品图片" />
            <div class="goods-info">
              <h4 class="goods-name">{{ goods.goodsName }}</h4>
              <div class="goods-price">¥{{ goods.goodsPrice }}</div>
              <div class="goods-sold">已售 {{ goods.soldNum }}</div>
            </div>
          </div>
        </div>
        <div class="empty-tip" v-else>
          <van-empty description="该商家暂无在售商品" />
        </div>
      </div>
    </div>

    <div class="loading-state" v-else>
      <van-loading type="spinner" size="24px">加载中...</van-loading>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast } from 'vant'
import { getErrorMessage } from '../utils/error'

const route = useRoute()
const router = useRouter()
const merchantId = Number(route.query.id)
const defaultAvatar = 'https://sf1-ttcdn-tos.pstatp.com/obj/ee-appicon/feishu.ico'

const merchant = ref(null)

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

const getMerchantDetail = async () => {
  if (!merchantId) {
    showToast('商家ID不存在')
    router.back()
    return
  }
  try {
    const response = await fetch(`/merchant/detail?id=${merchantId}`, {
      method: 'GET',
      credentials: 'include'
    })
    const data = await response.json()
    if (checkAuthError(data)) return
    if (data.code === 0) {
      merchant.value = data.data
    } else {
      showToast(getErrorMessage(data, '获取商家详情失败'))
    }
  } catch (error) {
    console.error('获取商家详情失败:', error)
    showToast('获取商家详情失败')
  }
}

const goGoodsDetail = (goodsId) => {
  router.push({ path: '/goods-detail', query: { id: goodsId } })
}

const contactMerchant = async () => {
  try {
    const response = await fetch('/im/start', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      credentials: 'include',
      body: JSON.stringify({ merchantId })
    })
    const data = await response.json()
    if (checkAuthError(data)) return
    if (data.code === 0 && data.data) {
      router.push({ path: '/chat-window', query: { conversationId: data.data } })
    } else {
      showToast(getErrorMessage(data, '发起会话失败'))
    }
  } catch (error) {
    console.error('联系商家失败:', error)
    showToast('联系商家失败，请稍后重试')
  }
}

onMounted(() => {
  getMerchantDetail()
})
</script>

<style scoped>
.merchant-detail-page {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 30px;
}

.content {
  padding: 12px 16px;
}

.merchant-card {
  background-color: #fff;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 12px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
}

.merchant-header {
  display: flex;
  align-items: center;
  gap: 12px;
}

.merchant-avatar {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
}

.merchant-info {
  flex: 1;
  min-width: 0;
}

.merchant-name {
  font-size: 18px;
  font-weight: 600;
  margin: 0 0 6px;
  color: #1d2129;
}

.merchant-score-row {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #86909c;
}

.score-text {
  color: #ff976a;
  font-weight: 500;
}

.merchant-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 14px;
  padding-top: 12px;
  border-top: 1px solid #f2f3f5;
}

.goods-count {
  font-size: 13px;
  color: #86909c;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  margin: 4px 0 10px;
  color: #1d2129;
}

.goods-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.goods-card {
  background-color: #fff;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
  cursor: pointer;
}

.goods-img {
  width: 100%;
  height: 140px;
  object-fit: cover;
  display: block;
  background-color: #f2f3f5;
}

.goods-info {
  padding: 10px;
}

.goods-name {
  font-size: 14px;
  font-weight: 500;
  margin: 0 0 6px;
  color: #1d2129;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.goods-price {
  font-size: 15px;
  font-weight: 600;
  color: #ee0a24;
  margin-bottom: 2px;
}

.goods-sold {
  font-size: 12px;
  color: #86909c;
}

.empty-tip,
.loading-state {
  padding-top: 60px;
  text-align: center;
}
</style>
