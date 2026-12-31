<template>
  <div class="my-favorites">
    <van-nav-bar
      title="我的收藏"
      left-text="返回"
      left-arrow
      @click-left="goBack"
    />

    <div class="content">
      <div class="favorite-list" v-if="favoriteList.length > 0">
        <div
          v-for="goods in favoriteList"
          :key="goods.id"
          class="favorite-card"
          @click="goToDetail(goods)"
        >
          <img :src="$img(goods.goodsImg)" :alt="goods.goodsName" class="goods-img" />
          <div class="goods-info">
            <h3 class="goods-name">{{ goods.goodsName }}</h3>
            <div class="goods-price">¥{{ goods.goodsPrice }}</div>
            <div class="goods-meta">
              <span class="goods-sold">已售 {{ goods.soldNum }}</span>
              <span class="goods-status" :class="{ offline: goods.status === 1 }">
                {{ goods.status === 1 ? '已下架' : '在售' }}
              </span>
            </div>
          </div>
          <van-button
            size="small"
            round
            class="cancel-btn"
            @click.stop="cancelFavorite(goods)"
          >
            取消收藏
          </van-button>
        </div>
      </div>

      <div class="empty-state" v-else-if="!loading">
        <van-empty description="暂无收藏商品" />
      </div>

      <div class="loading-state" v-if="loading">
        <van-loading type="spinner" size="24px">加载中...</van-loading>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast, showConfirmDialog } from 'vant'

const router = useRouter()
const favoriteList = ref([])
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

const getFavorites = async () => {
  loading.value = true
  try {
    const response = await fetch('/favorite/list', {
      method: 'GET',
      credentials: 'include'
    })
    const data = await response.json()
    if (checkAuthError(data)) return
    if (data.code === 0) {
      favoriteList.value = data.data || []
    } else {
      showToast(getErrorMessage(data, '获取收藏列表失败'))
    }
  } catch (error) {
    console.error('获取收藏列表失败:', error)
    showToast('获取收藏列表失败')
  } finally {
    loading.value = false
  }
}

const goToDetail = (goods) => {
  if (goods.status === 1) {
    showToast('商品已下架')
    return
  }
  router.push({ path: '/goods-detail', query: { id: goods.id } })
}

const cancelFavorite = (goods) => {
  showConfirmDialog({
    title: '取消收藏',
    message: `确定要取消收藏“${goods.goodsName}”吗？`,
    confirmButtonColor: '#f53f3f'
  }).then(async () => {
    try {
      const response = await fetch('/favorite/cancel', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        credentials: 'include',
        body: JSON.stringify({ goodsId: goods.id })
      })
      const data = await response.json()
      if (checkAuthError(data)) return
      if (data.code === 0) {
        favoriteList.value = favoriteList.value.filter((item) => item.id !== goods.id)
        showToast('已取消收藏')
      } else {
        showToast(getErrorMessage(data, '取消收藏失败'))
      }
    } catch (error) {
      console.error('取消收藏失败:', error)
      showToast('取消收藏失败')
    }
  }).catch(() => {})
}

onMounted(() => {
  getFavorites()
})
</script>

<style scoped>
.my-favorites {
  min-height: 100vh;
  background-color: #f7f8fa;
}

.content {
  padding: 16px;
}

.favorite-card {
  display: flex;
  align-items: center;
  gap: 12px;
  background-color: #fff;
  border-radius: 12px;
  padding: 12px;
  margin-bottom: 12px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
  cursor: pointer;
}

.goods-img {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  object-fit: cover;
  flex-shrink: 0;
}

.goods-info {
  flex: 1;
  min-width: 0;
}

.goods-name {
  font-size: 15px;
  font-weight: 500;
  margin: 0 0 6px 0;
  color: #1d2129;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.goods-price {
  font-size: 16px;
  font-weight: bold;
  color: #ee0a24;
  margin-bottom: 4px;
}

.goods-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: #86909c;
}

.goods-status {
  color: #07c160;
}

.goods-status.offline {
  color: #969799;
}

.cancel-btn {
  flex-shrink: 0;
  color: #ee0a24;
  border-color: #ee0a24;
}

.empty-state,
.loading-state {
  padding-top: 60px;
  text-align: center;
}
</style>
