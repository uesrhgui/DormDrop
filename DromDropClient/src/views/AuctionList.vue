<template>
  <div class="auction-page">
    <van-nav-bar
      title="拍卖专区"
      left-text="返回"
      left-arrow
      @click-left="goBack"
    />

    <van-search
      v-model="keyword"
      placeholder="搜索拍品名称或描述"
      show-action
      shape="round"
      @search="handleSearch"
      @clear="handleSearch"
    >
      <template #action>
        <div @click="handleSearch">搜索</div>
      </template>
    </van-search>

    <van-tabs v-model:active="activeTab" @change="handleTabChange">
      <van-tab title="全部" name="all"></van-tab>
      <van-tab title="进行中" name="进行中"></van-tab>
      <van-tab title="已成交" name="已成交"></van-tab>
      <van-tab title="已流拍" name="已流拍"></van-tab>
      <van-tab v-if="isMerchant" title="我的发布" name="mine"></van-tab>
    </van-tabs>

    <div class="content">
      <div class="auction-list" v-if="list.length > 0">
        <div
          v-for="item in list"
          :key="item.id"
          class="auction-card"
          @click="goDetail(item.id)"
        >
          <div class="img-wrap">
            <img :src="$img(item.goodsImg || defaultImg)" class="auction-img" alt="拍品图片" />
          </div>
          <div class="auction-body">
            <div class="auction-top">
              <h3 class="auction-name">{{ item.goodsName }}</h3>
              <span class="status-tag" :class="statusClass(item.status)">{{ item.status }}</span>
            </div>
            <p class="auction-desc">{{ item.goodsDesc || '暂无描述' }}</p>
            <div class="price-row">
              <span class="current-price">当前价 ¥{{ item.currentPrice }}</span>
              <span class="start-price">起拍 ¥{{ item.startPrice }}</span>
            </div>
            <div class="meta-row">
              <span>加价幅度 ¥{{ item.minIncrement }}</span>
              <span>截止 {{ formatTime(item.endTime) }}</span>
            </div>
            <div class="expected-row" v-if="item.expectedPrice !== null && item.expectedPrice !== undefined">
              <span>预估价 ¥{{ item.expectedPrice }}（仅自己可见）</span>
            </div>
            <div class="merchant-row">
              <span>商家：{{ item.merchantName || '-' }}</span>
              <span v-if="item.highestBidderId">
                最高出价：{{ item.highestBidderName || '-' }}
              </span>
            </div>
            <div class="owner-actions" v-if="item.canCloseEarly">
              <van-button
                size="small"
                type="warning"
                round
                @click.stop="closeEarly(item)"
              >
                已达预估价，提前截止
              </van-button>
            </div>
          </div>
        </div>
      </div>

      <div class="empty-tip" v-else-if="!loading">
        <van-empty description="暂无拍卖信息" />
      </div>

      <div class="load-more" v-if="hasMore && list.length > 0">
        <van-button size="small" type="primary" :loading="loading" @click="loadMore">
          加载更多
        </van-button>
      </div>

      <div class="loading-state" v-if="loading && list.length === 0">
        <van-loading type="spinner" size="24px">加载中...</van-loading>
      </div>
    </div>

    <div class="publish-btn" v-if="isMerchant" @click="goPublish">
      <van-icon name="plus" size="24" color="#fff" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast, showConfirmDialog } from 'vant'

const router = useRouter()
const defaultImg = 'https://via.placeholder.com/200x200?text=拍品'

const currentUser = (() => {
  try {
    return JSON.parse(localStorage.getItem('user') || 'null')
  } catch (error) {
    return null
  }
})()
const isMerchant = currentUser && currentUser.userRole === 2

const list = ref([])
const activeTab = ref('all')
const keyword = ref('')
const pageNum = ref(1)
const pageSize = 10
const hasMore = ref(false)
const loading = ref(false)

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
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}`
}

const buildQuery = () => ({
  pageNum: pageNum.value,
  pageSize,
  status: activeTab.value === '进行中' || activeTab.value === '已成交' || activeTab.value === '已流拍'
    ? activeTab.value
    : null,
  keyword: keyword.value.trim() || null,
  onlyMine: activeTab.value === 'mine'
})

const getList = async (reset = true) => {
  if (reset) {
    pageNum.value = 1
  }
  loading.value = true
  try {
    const response = await fetch('/auction/list', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      credentials: 'include',
      body: JSON.stringify(buildQuery())
    })
    const data = await response.json()
    if (checkAuthError(data)) return
    if (data.code === 0) {
      const page = data.data || {}
      const records = page.records || []
      if (reset) {
        list.value = records
      } else {
        list.value = [...list.value, ...records]
      }
      hasMore.value = (page.current || 1) < (page.pages || 0)
    } else {
      showToast(getErrorMessage(data, '获取拍卖列表失败'))
      if (reset) list.value = []
    }
  } catch (error) {
    console.error('获取拍卖列表失败:', error)
    showToast('获取拍卖列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  getList(true)
}

const handleTabChange = (name) => {
  if (name) {
    activeTab.value = name
  }
  getList(true)
}

const loadMore = () => {
  pageNum.value += 1
  getList(false)
}

const goDetail = (id) => {
  router.push({ path: '/auction-detail', query: { id } })
}

const goPublish = () => {
  router.push('/auction-publish')
}

const closeEarly = (item) => {
  showConfirmDialog({
    title: '提前截止拍卖',
    message: `当前最高出价 ¥${item.currentPrice} 已达到预估价，确定提前截止并成交吗？`,
    confirmButtonColor: '#ff976a'
  }).then(async () => {
    try {
      const response = await fetch('/auction/close', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        credentials: 'include',
        body: JSON.stringify({ id: item.id })
      })
      const data = await response.json()
      if (checkAuthError(data)) return
      if (data.code === 0) {
        showToast('已提前截止，成交订单已生成')
        getList(true)
      } else {
        showToast(getErrorMessage(data, '操作失败'))
      }
    } catch (error) {
      console.error('提前截止失败:', error)
      showToast('操作失败，请重试')
    }
  }).catch(() => {})
}

onMounted(() => {
  getList(true)
})
</script>

<style scoped>
.auction-page {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 80px;
  box-sizing: border-box;
}

.content {
  padding: 12px 16px;
}

.auction-card {
  display: flex;
  gap: 12px;
  background-color: #fff;
  border-radius: 12px;
  padding: 12px;
  margin-bottom: 12px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
  cursor: pointer;
}

.img-wrap {
  width: 100px;
  height: 100px;
  border-radius: 8px;
  overflow: hidden;
  background-color: #f2f3f5;
  flex-shrink: 0;
}

.auction-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.auction-body {
  flex: 1;
  min-width: 0;
}

.auction-top {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 8px;
  margin-bottom: 4px;
}

.auction-name {
  font-size: 15px;
  font-weight: 600;
  margin: 0;
  color: #1d2129;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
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

.auction-desc {
  font-size: 12px;
  color: #86909c;
  margin: 0 0 6px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.price-row {
  display: flex;
  align-items: baseline;
  gap: 10px;
  margin-bottom: 4px;
}

.current-price {
  font-size: 15px;
  font-weight: 600;
  color: #ee0a24;
}

.start-price {
  font-size: 12px;
  color: #86909c;
}

.meta-row,
.merchant-row {
  display: flex;
  justify-content: space-between;
  gap: 8px;
  font-size: 11px;
  color: #86909c;
  margin-top: 2px;
}

.expected-row {
  font-size: 12px;
  color: #ff976a;
  margin-top: 4px;
}

.owner-actions {
  margin-top: 8px;
  display: flex;
  justify-content: flex-end;
}

.empty-tip,
.loading-state {
  padding-top: 50px;
  text-align: center;
}

.load-more {
  text-align: center;
  padding: 12px 0;
}

.publish-btn {
  position: fixed;
  right: 20px;
  bottom: 40px;
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background-color: #ee0a24;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 12px rgba(238, 10, 36, 0.35);
  cursor: pointer;
  z-index: 10;
}
</style>
