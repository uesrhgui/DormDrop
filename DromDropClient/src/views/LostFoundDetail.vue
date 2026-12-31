<template>
  <div class="lost-found-detail-page">
    <van-nav-bar
      title="详情"
      left-text="返回"
      left-arrow
      @click-left="goBack"
    />

    <div class="content" v-if="post">
      <div class="post-card">
        <div class="post-header">
          <span class="type-tag" :class="post.postType === 'lost' ? 'lost' : 'found'">
            {{ post.postType === 'lost' ? '寻物求助' : '失物招领' }}
          </span>
          <span class="post-time">{{ formatTime(post.createTime) }}</span>
        </div>
        <h2 class="post-title">{{ post.title }}</h2>
        <div class="author-row">
          <img :src="$img(post.authorAvatar || defaultAvatar)" class="author-avatar" alt="头像" />
          <span class="author-name">{{ post.authorName || '用户' }}</span>
        </div>
        <p class="post-content">{{ post.content }}</p>

        <div class="post-images" v-if="post.imageList && post.imageList.length > 0">
          <img
            v-for="(img, index) in post.imageList"
            :key="index"
            :src="$img(img)"
            class="post-image"
            alt="帖子图片"
            @click="previewImage(index)"
          />
        </div>

        <div class="post-info" v-if="post.location">
          <span class="info-label">地点：</span>
          <span class="info-value">{{ post.location }}</span>
        </div>

        <div class="contact-box">
          <div class="contact-label">联系方式</div>
          <div class="contact-value">{{ post.contact }}</div>
        </div>

        <div class="post-actions" v-if="isAuthor">
          <van-button size="small" type="danger" plain round @click="handleDeletePost">
            删除帖子
          </van-button>
        </div>
      </div>

      <div class="comments-section">
        <h3 class="section-title">评论（{{ comments.length }}）</h3>
        <div class="comment-list" v-if="comments.length > 0">
          <div v-for="comment in comments" :key="comment.id" class="comment-item">
            <img :src="$img(comment.authorAvatar || defaultAvatar)" class="comment-avatar" alt="头像" />
            <div class="comment-body">
              <div class="comment-top">
                <span class="comment-author">{{ comment.authorName || '用户' }}</span>
                <span class="comment-time">{{ formatTime(comment.createTime) }}</span>
              </div>
              <div class="comment-content">{{ comment.content }}</div>
            </div>
            <van-icon
              v-if="isCommentAuthor(comment)"
              name="delete-o"
              class="comment-delete"
              @click="handleDeleteComment(comment)"
            />
          </div>
        </div>
        <div class="empty-comment" v-else>暂无评论，来发表第一条评论吧</div>
      </div>
    </div>

    <div class="loading-state" v-else>
      <van-loading type="spinner" size="24px">加载中...</van-loading>
    </div>

    <div class="comment-bar" v-if="post">
      <van-field
        v-model="commentContent"
        placeholder="写评论..."
        class="comment-input"
      />
      <van-button
        type="primary"
        size="small"
        round
        :loading="submitting"
        @click="submitComment"
      >
        发送
      </van-button>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast, showConfirmDialog, showImagePreview } from 'vant'
import { resolveImageUrl } from '../utils/image'

const route = useRoute()
const router = useRouter()
const postId = Number(route.query.id)
const defaultAvatar = 'https://sf1-ttcdn-tos.pstatp.com/obj/ee-appicon/feishu.ico'

const post = ref(null)
const comments = ref([])
const commentContent = ref('')
const submitting = ref(false)

const currentUserId = (() => {
  try {
    const user = JSON.parse(localStorage.getItem('user') || 'null')
    return user ? user.id : null
  } catch (error) {
    return null
  }
})()

const isAuthor = computed(() => {
  return post.value && Number(post.value.userId) === Number(currentUserId)
})

const isCommentAuthor = (comment) => Number(comment.userId) === Number(currentUserId)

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

const previewImage = (index) => {
  if (post.value && post.value.imageList && post.value.imageList.length > 0) {
    showImagePreview({
      images: post.value.imageList.map(resolveImageUrl),
      startPosition: index
    })
  }
}

const getDetail = async () => {
  if (!postId) {
    showToast('帖子ID不存在')
    router.back()
    return
  }
  try {
    const response = await fetch(`/lostfound/detail?id=${postId}`, {
      method: 'GET',
      credentials: 'include'
    })
    const data = await response.json()
    if (checkAuthError(data)) return
    if (data.code === 0) {
      post.value = data.data
    } else {
      showToast(getErrorMessage(data, '获取帖子详情失败'))
    }
  } catch (error) {
    console.error('获取帖子详情失败:', error)
    showToast('获取帖子详情失败')
  }
}

const getComments = async () => {
  if (!postId) return
  try {
    const response = await fetch(`/lostfound/comments?postId=${postId}`, {
      method: 'GET',
      credentials: 'include'
    })
    const data = await response.json()
    if (checkAuthError(data)) return
    if (data.code === 0) {
      comments.value = data.data || []
    }
  } catch (error) {
    console.error('获取评论失败:', error)
  }
}

const submitComment = async () => {
  const content = commentContent.value.trim()
  if (!content) {
    showToast('请输入评论内容')
    return
  }
  if (submitting.value) return
  submitting.value = true
  try {
    const response = await fetch('/lostfound/comment', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      credentials: 'include',
      body: JSON.stringify({ postId, content })
    })
    const data = await response.json()
    if (checkAuthError(data)) return
    if (data.code === 0) {
      commentContent.value = ''
      showToast('评论成功')
      await getComments()
    } else {
      showToast(getErrorMessage(data, '评论失败'))
    }
  } catch (error) {
    console.error('评论失败:', error)
    showToast('评论失败，请重试')
  } finally {
    submitting.value = false
  }
}

const handleDeleteComment = (comment) => {
  showConfirmDialog({
    title: '删除评论',
    message: '确定要删除这条评论吗？',
    confirmButtonColor: '#f53f3f'
  }).then(async () => {
    try {
      const response = await fetch('/lostfound/deleteComment', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        credentials: 'include',
        body: JSON.stringify({ id: comment.id })
      })
      const data = await response.json()
      if (checkAuthError(data)) return
      if (data.code === 0) {
        comments.value = comments.value.filter((item) => item.id !== comment.id)
        showToast('删除成功')
      } else {
        showToast(getErrorMessage(data, '删除失败'))
      }
    } catch (error) {
      console.error('删除评论失败:', error)
      showToast('删除失败')
    }
  }).catch(() => {})
}

const handleDeletePost = () => {
  showConfirmDialog({
    title: '删除帖子',
    message: '确定要删除这条帖子吗？',
    confirmButtonColor: '#f53f3f'
  }).then(async () => {
    try {
      const response = await fetch('/lostfound/delete', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        credentials: 'include',
        body: JSON.stringify({ id: postId })
      })
      const data = await response.json()
      if (checkAuthError(data)) return
      if (data.code === 0) {
        showToast('删除成功')
        router.back()
      } else {
        showToast(getErrorMessage(data, '删除失败'))
      }
    } catch (error) {
      console.error('删除帖子失败:', error)
      showToast('删除失败')
    }
  }).catch(() => {})
}

onMounted(() => {
  getDetail()
  getComments()
})
</script>

<style scoped>
.lost-found-detail-page {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 80px;
  box-sizing: border-box;
}

.content {
  padding: 12px 16px;
}

.post-card,
.comments-section {
  background-color: #fff;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 12px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
}

.post-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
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
  font-size: 19px;
  font-weight: 600;
  margin: 0 0 12px;
  color: #1d2129;
  line-height: 1.4;
}

.author-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 14px;
}

.author-avatar {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  object-fit: cover;
}

.author-name {
  font-size: 14px;
  color: #4e5969;
}

.post-content {
  font-size: 15px;
  color: #1d2129;
  line-height: 1.7;
  margin: 0 0 12px;
  white-space: pre-wrap;
  word-break: break-word;
}

.post-images {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 12px;
}

.post-image {
  width: 100px;
  height: 100px;
  border-radius: 8px;
  object-fit: cover;
  cursor: pointer;
}

.post-info {
  font-size: 14px;
  color: #4e5969;
  margin-bottom: 12px;
}

.info-label {
  color: #86909c;
}

.contact-box {
  background-color: #f7f8fa;
  border-radius: 8px;
  padding: 12px;
}

.contact-label {
  font-size: 12px;
  color: #86909c;
  margin-bottom: 4px;
}

.contact-value {
  font-size: 15px;
  font-weight: 500;
  color: #1d2129;
  word-break: break-all;
}

.post-actions {
  margin-top: 14px;
  text-align: right;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 12px;
  color: #1d2129;
}

.comment-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 10px 0;
  border-bottom: 1px solid #f2f3f5;
}

.comment-item:last-child {
  border-bottom: none;
}

.comment-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
}

.comment-body {
  flex: 1;
  min-width: 0;
}

.comment-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.comment-author {
  font-size: 13px;
  color: #4e5969;
  font-weight: 500;
}

.comment-time {
  font-size: 11px;
  color: #86909c;
}

.comment-content {
  font-size: 14px;
  color: #1d2129;
  line-height: 1.5;
  word-break: break-word;
}

.comment-delete {
  color: #86909c;
  font-size: 18px;
  cursor: pointer;
  flex-shrink: 0;
}

.empty-comment {
  text-align: center;
  color: #86909c;
  font-size: 13px;
  padding: 16px 0;
}

.loading-state {
  text-align: center;
  padding-top: 80px;
}

.comment-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  background-color: #fff;
  border-top: 1px solid #ebedf0;
}

.comment-input {
  flex: 1;
  padding: 0;
  background-color: #f7f8fa;
  border-radius: 18px;
}

.comment-input :deep(.van-field__body) {
  padding: 6px 12px;
}
</style>
