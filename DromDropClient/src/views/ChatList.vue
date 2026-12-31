<template>
  <div class="chat-list-page">
    <van-nav-bar
      title="我的消息"
      left-text="返回"
      left-arrow
      @click-left="goBack"
    />

    <div class="content">
      <div class="conversation-list" v-if="conversations.length > 0">
        <div
          v-for="item in conversations"
          :key="item.id"
          class="conversation-card"
          @click="openChat(item)"
        >
          <div class="avatar-wrapper">
            <img :src="$img(item.peerAvatar || defaultAvatar)" class="peer-avatar" alt="头像" />
            <span v-if="item.unreadCount > 0" class="unread-badge">
              {{ item.unreadCount > 99 ? '99+' : item.unreadCount }}
            </span>
          </div>
          <div class="conversation-info">
            <div class="conversation-top">
              <span class="peer-name">{{ item.peerName || ('用户' + item.peerId) }}</span>
              <span class="last-time">{{ formatTime(item.lastMessageTime) }}</span>
            </div>
            <div class="last-message">{{ getLastMessage(item) }}</div>
          </div>
        </div>
      </div>

      <div class="empty-state" v-else-if="!loading">
        <van-empty description="暂无消息" />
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
import { showToast } from 'vant'

const router = useRouter()
const conversations = ref([])
const loading = ref(false)
const defaultAvatar = 'https://sf1-ttcdn-tos.pstatp.com/obj/ee-appicon/feishu.ico'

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

const getLastMessage = (item) => {
  if (item.lastMessageType === 'image') {
    return '[图片]'
  }
  return item.lastMessage || '暂无消息'
}

const formatTime = (timeString) => {
  if (!timeString) return ''
  const date = new Date(timeString)
  if (Number.isNaN(date.getTime())) return ''
  const now = new Date()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  if (date.getFullYear() === now.getFullYear() && date.getMonth() === now.getMonth() && date.getDate() === now.getDate()) {
    return `${hours}:${minutes}`
  }
  return `${month}-${day} ${hours}:${minutes}`
}

const loadConversations = async () => {
  loading.value = true
  try {
    const response = await fetch('/im/conversations', {
      method: 'GET',
      credentials: 'include'
    })
    const data = await response.json()
    if (checkAuthError(data)) return
    if (data.code === 0) {
      conversations.value = data.data || []
    } else {
      showToast(getErrorMessage(data, '获取消息列表失败'))
    }
  } catch (error) {
    console.error('获取消息列表失败:', error)
    showToast('获取消息列表失败')
  } finally {
    loading.value = false
  }
}

const openChat = (item) => {
  router.push({ path: '/chat-window', query: { conversationId: item.id } })
}

onMounted(() => {
  loadConversations()
})
</script>

<style scoped>
.chat-list-page {
  min-height: 100vh;
  background-color: #f7f8fa;
}

.content {
  padding: 12px 16px;
}

.conversation-card {
  display: flex;
  align-items: center;
  gap: 12px;
  background-color: #fff;
  border-radius: 12px;
  padding: 12px;
  margin-bottom: 10px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
  cursor: pointer;
}

.avatar-wrapper {
  position: relative;
  flex-shrink: 0;
}

.peer-avatar {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  object-fit: cover;
}

.unread-badge {
  position: absolute;
  top: -4px;
  right: -6px;
  min-width: 18px;
  height: 18px;
  padding: 0 5px;
  border-radius: 9px;
  background-color: #ee0a24;
  color: #fff;
  font-size: 11px;
  line-height: 18px;
  text-align: center;
  box-sizing: border-box;
}

.conversation-info {
  flex: 1;
  min-width: 0;
}

.conversation-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

.peer-name {
  font-size: 15px;
  font-weight: 500;
  color: #1d2129;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.last-time {
  font-size: 11px;
  color: #86909c;
  flex-shrink: 0;
  margin-left: 8px;
}

.last-message {
  font-size: 13px;
  color: #86909c;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.empty-state,
.loading-state {
  padding-top: 60px;
  text-align: center;
}
</style>
