<template>
  <div class="chat-window-page">
    <van-nav-bar
      :title="peerName || '聊天'"
      left-text="返回"
      left-arrow
      @click-left="goBack"
    />

    <div class="message-list" ref="messageListRef">
      <div class="empty-chat" v-if="messages.length === 0 && !loading">
        暂无消息，发送第一条消息吧
      </div>
      <div
        v-for="message in messages"
        :key="message.id"
        class="message-row"
        :class="{ own: isOwn(message) }"
      >
        <img
          v-if="!isOwn(message)"
          :src="$img(peerAvatar || defaultAvatar)"
          class="message-avatar"
          alt="头像"
        />
        <div class="message-content">
          <div v-if="message.messageType === 'image'" class="image-bubble">
            <img
              :src="$img(message.content)"
              class="chat-image"
              alt="图片消息"
              @click="previewImage(message.content)"
            />
          </div>
          <div v-else class="text-bubble">{{ message.content }}</div>
          <div class="message-time">{{ formatTime(message.createTime) }}</div>
        </div>
      </div>
      <div class="loading-state" v-if="loading">
        <van-loading type="spinner" size="20px">加载中...</van-loading>
      </div>
    </div>

    <div class="input-bar">
      <van-icon name="photograph" size="26" class="image-btn" @click="chooseImage" />
      <van-field
        v-model="inputText"
        placeholder="输入消息..."
        class="message-input"
        @keyup.enter="sendText"
      />
      <van-button
        type="primary"
        size="small"
        round
        class="send-btn"
        :loading="sending"
        @click="sendText"
      >
        发送
      </van-button>
      <input
        ref="imageInputRef"
        type="file"
        accept="image/*"
        style="display: none"
        @change="handleImageChange"
      />
    </div>
  </div>
</template>

<script setup>
import { nextTick, onMounted, onUnmounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast, showImagePreview } from 'vant'
import { resolveImageUrl } from '../utils/image'

const route = useRoute()
const router = useRouter()
const conversationId = Number(route.query.conversationId)

const messages = ref([])
const inputText = ref('')
const loading = ref(false)
const sending = ref(false)
const peerName = ref('聊天')
const peerAvatar = ref('')
const messageListRef = ref(null)
const imageInputRef = ref(null)
const defaultAvatar = 'https://sf1-ttcdn-tos.pstatp.com/obj/ee-appicon/feishu.ico'

let lastMessageId = 0
let pollTimer = null

const currentUserId = (() => {
  try {
    const user = JSON.parse(localStorage.getItem('user') || 'null')
    return user ? user.id : null
  } catch (error) {
    return null
  }
})()

const isOwn = (message) => Number(message.senderId) === Number(currentUserId)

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
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const scrollToBottom = () => {
  nextTick(() => {
    if (messageListRef.value) {
      messageListRef.value.scrollTop = messageListRef.value.scrollHeight
    }
  })
}

const previewImage = (url) => {
  if (url) {
    showImagePreview([resolveImageUrl(url)])
  }
}

const fetchMessages = async (initial = false) => {
  if (!conversationId) return
  try {
    const url = `/im/messages?conversationId=${conversationId}` +
      (lastMessageId > 0 ? `&lastId=${lastMessageId}` : '')
    const response = await fetch(url, {
      method: 'GET',
      credentials: 'include'
    })
    const data = await response.json()
    if (checkAuthError(data)) return
    if (data.code === 0 && data.data) {
      const result = data.data
      peerName.value = result.peerName || `用户${result.peerId}`
      peerAvatar.value = result.peerAvatar || ''
      const newMessages = result.messages || []
      if (initial) {
        messages.value = newMessages
        if (newMessages.length > 0) {
          lastMessageId = newMessages[newMessages.length - 1].id
        }
        loading.value = false
        scrollToBottom()
      } else if (newMessages.length > 0) {
        const existingIds = new Set(messages.value.map((message) => message.id))
        const appended = newMessages.filter((message) => !existingIds.has(message.id))
        if (appended.length > 0) {
          messages.value = [...messages.value, ...appended]
          lastMessageId = appended[appended.length - 1].id
          scrollToBottom()
        }
      }
    } else if (initial) {
      loading.value = false
      showToast(getErrorMessage(data, '获取消息失败'))
    }
  } catch (error) {
    console.error('获取消息失败:', error)
    if (initial) {
      loading.value = false
      showToast('获取消息失败')
    }
  }
}

const sendText = async () => {
  const content = inputText.value.trim()
  if (!content) {
    showToast('请输入消息内容')
    return
  }
  if (sending.value) return
  sending.value = true
  try {
    const response = await fetch('/im/send', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      credentials: 'include',
      body: JSON.stringify({ conversationId, content })
    })
    const data = await response.json()
    if (checkAuthError(data)) return
    if (data.code === 0) {
      inputText.value = ''
      await fetchMessages(false)
    } else {
      showToast(getErrorMessage(data, '发送失败'))
    }
  } catch (error) {
    console.error('发送消息失败:', error)
    showToast('发送失败，请重试')
  } finally {
    sending.value = false
  }
}

const chooseImage = () => {
  if (imageInputRef.value) {
    imageInputRef.value.value = ''
    imageInputRef.value.click()
  }
}

const handleImageChange = async (event) => {
  const file = event.target.files && event.target.files[0]
  if (!file) return
  if (!file.type.startsWith('image/')) {
    showToast('请选择图片文件')
    event.target.value = ''
    return
  }
  const formData = new FormData()
  formData.append('conversationId', conversationId)
  formData.append('file', file)
  try {
    const response = await fetch('/im/sendImage', {
      method: 'POST',
      credentials: 'include',
      body: formData
    })
    const data = await response.json()
    if (checkAuthError(data)) return
    if (data.code === 0) {
      await fetchMessages(false)
    } else {
      showToast(getErrorMessage(data, '发送图片失败'))
    }
  } catch (error) {
    console.error('发送图片失败:', error)
    showToast('发送图片失败，请重试')
  } finally {
    event.target.value = ''
  }
}

onMounted(() => {
  if (!conversationId) {
    showToast('会话不存在')
    router.back()
    return
  }
  loading.value = true
  fetchMessages(true)
  pollTimer = setInterval(() => {
    fetchMessages(false)
  }, 3000)
})

onUnmounted(() => {
  if (pollTimer) {
    clearInterval(pollTimer)
    pollTimer = null
  }
})
</script>

<style scoped>
.chat-window-page {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f5f5f5;
}

.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
  box-sizing: border-box;
}

.empty-chat {
  text-align: center;
  color: #86909c;
  font-size: 13px;
  padding-top: 40px;
}

.message-row {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  margin-bottom: 14px;
}

.message-row.own {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
}

.message-content {
  max-width: 70%;
  display: flex;
  flex-direction: column;
}

.message-row.own .message-content {
  align-items: flex-end;
}

.text-bubble {
  padding: 10px 12px;
  border-radius: 10px;
  background-color: #fff;
  color: #1d2129;
  font-size: 14px;
  line-height: 1.5;
  word-break: break-word;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
}

.message-row.own .text-bubble {
  background-color: #1989fa;
  color: #fff;
}

.image-bubble {
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.08);
}

.chat-image {
  display: block;
  max-width: 160px;
  max-height: 220px;
  object-fit: cover;
  cursor: pointer;
}

.message-time {
  margin-top: 4px;
  font-size: 10px;
  color: #86909c;
}

.input-bar {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  background-color: #fff;
  border-top: 1px solid #ebedf0;
}

.image-btn {
  color: #606266;
  flex-shrink: 0;
  cursor: pointer;
}

.message-input {
  flex: 1;
  padding: 0;
  background-color: #f7f8fa;
  border-radius: 18px;
}

.message-input :deep(.van-field__body) {
  padding: 6px 12px;
}

.send-btn {
  flex-shrink: 0;
}

.loading-state {
  text-align: center;
  padding: 16px 0;
}
</style>
