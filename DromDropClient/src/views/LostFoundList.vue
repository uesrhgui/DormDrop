<template>
  <div class="lost-found-page">
    <van-nav-bar title="失物招领" />

    <van-search
      v-model="keyword"
      placeholder="搜索标题或内容"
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
      <van-tab title="失物招领" name="found"></van-tab>
      <van-tab title="寻物求助" name="lost"></van-tab>
    </van-tabs>

    <div class="content">
      <div class="post-list" v-if="postList.length > 0">
        <div
          v-for="post in postList"
          :key="post.id"
          class="post-card"
          @click="goDetail(post.id)"
        >
          <div class="post-header">
            <span class="type-tag" :class="post.postType === 'lost' ? 'lost' : 'found'">
              {{ post.postType === 'lost' ? '寻物求助' : '失物招领' }}
            </span>
            <span class="post-time">{{ formatTime(post.createTime) }}</span>
          </div>
          <h3 class="post-title">{{ post.title }}</h3>
          <p class="post-content">{{ post.content }}</p>
          <div class="post-images" v-if="post.imageList && post.imageList.length > 0">
            <img
              v-for="(img, index) in post.imageList.slice(0, 3)"
              :key="index"
              :src="$img(img)"
              class="post-image"
              alt="帖子图片"
            />
          </div>
          <div class="post-footer">
            <div class="author">
              <img :src="$img(post.authorAvatar || defaultAvatar)" class="author-avatar" alt="头像" />
              <span class="author-name">{{ post.authorName || '用户' }}</span>
            </div>
            <div class="post-meta">
              <span v-if="post.location" class="post-location">{{ post.location }}</span>
              <span class="comment-count">评论 {{ post.commentCount || 0 }}</span>
            </div>
          </div>
        </div>
      </div>

      <div class="empty-tip" v-else-if="!loading">
        <van-empty description="暂无失物招领信息" />
      </div>

      <div class="load-more" v-if="hasMore && postList.length > 0">
        <van-button size="small" type="primary" :loading="loading" @click="loadMore">
          加载更多
        </van-button>
      </div>

      <div class="loading-state" v-if="loading && postList.length === 0">
        <van-loading type="spinner" size="24px">加载中...</van-loading>
      </div>
    </div>

    <div class="publish-btn" @click="showPublishSheet = true">
      <van-icon name="plus" size="24" color="#fff" />
    </div>

    <van-action-sheet
      v-model:show="showPublishSheet"
      :actions="publishActions"
      cancel-text="取消"
      @select="onSelectPublish"
    />
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'

const router = useRouter()
const defaultAvatar = 'https://sf1-ttcdn-tos.pstatp.com/obj/ee-appicon/feishu.ico'

const postList = ref([])
const activeTab = ref('all')
const keyword = ref('')
const pageNum = ref(1)
const pageSize = 10
const hasMore = ref(false)
const loading = ref(false)
const showPublishSheet = ref(false)

const publishActions = [
  { name: '发布失物招领', value: 'found' },
  { name: '发布寻物求助', value: 'lost' }
]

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

const formatTime = (timeString) => {
  if (!timeString) return ''
  const date = new Date(timeString)
  if (Number.isNaN(date.getTime())) return ''
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${month}-${day} ${hours}:${minutes}`
}

const buildQuery = () => ({
  pageNum: pageNum.value,
  pageSize,
  postType: activeTab.value === 'all' ? null : activeTab.value,
  keyword: keyword.value.trim() || null
})

const getList = async (reset = true) => {
  if (reset) {
    pageNum.value = 1
  }
  loading.value = true
  try {
    const response = await fetch('/lostfound/list', {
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
        postList.value = records
      } else {
        postList.value = [...postList.value, ...records]
      }
      hasMore.value = (page.current || 1) < (page.pages || 0)
    } else {
      showToast(getErrorMessage(data, '获取帖子列表失败'))
      if (reset) postList.value = []
    }
  } catch (error) {
    console.error('获取帖子列表失败:', error)
    showToast('获取帖子列表失败')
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
  router.push({ path: '/lost-found-detail', query: { id } })
}

const onSelectPublish = (action) => {
  showPublishSheet.value = false
  router.push({ path: '/lost-found-publish', query: { postType: action.value } })
}

onMounted(() => {
  getList(true)
})
</script>

<style scoped>
.lost-found-page {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 80px;
  box-sizing: border-box;
}

.content {
  padding: 12px 16px;
}

.post-card {
  background-color: #fff;
  border-radius: 12px;
  padding: 14px;
  margin-bottom: 12px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
  cursor: pointer;
}

.post-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.type-tag {
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 10px;
  font-weight: 500;
}

.type-tag.found {
  background-color: #e8f8ef;
  color: #07c160;
}

.type-tag.lost {
  background-color: #fff3e8;
  color: #ff976a;
}

.post-time {
  font-size: 12px;
  color: #86909c;
}

.post-title {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 8px;
  color: #1d2129;
  line-height: 1.4;
}

.post-content {
  font-size: 14px;
  color: #4e5969;
  margin: 0 0 10px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.post-images {
  display: flex;
  gap: 8px;
  margin-bottom: 10px;
}

.post-image {
  width: 84px;
  height: 84px;
  border-radius: 8px;
  object-fit: cover;
  flex-shrink: 0;
}

.post-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-top: 1px solid #f2f3f5;
  padding-top: 10px;
}

.author {
  display: flex;
  align-items: center;
  gap: 6px;
}

.author-avatar {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  object-fit: cover;
}

.author-name {
  font-size: 13px;
  color: #4e5969;
}

.post-meta {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 12px;
  color: #86909c;
}

.post-location {
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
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
  bottom: 76px;
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background-color: #1989fa;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 12px rgba(25, 137, 250, 0.35);
  cursor: pointer;
  z-index: 10;
}
</style>
