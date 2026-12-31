<template>
  <div class="ai-chat-container">
    <!-- 历史记录面板 -->
    <div class="history-panel" :class="{ 'show': showHistoryPanel }">
      <div class="history-header">
        <h3>对话历史</h3>
        <van-icon name="cross" @click="showHistoryPanel = false" />
      </div>
      <div class="history-list">
        <div v-if="chatHistory.length === 0" class="empty-history">
          <p>暂无对话历史</p>
        </div>
        <div
          v-for="chat in chatHistory"
          :key="chat.id"
          class="history-item"
          :class="{ 'active': chat.id === chatId }"
          @click="switchToChat(chat)"
        >
          <div class="history-content">
            <div class="history-title">{{ chat.summary }}</div>
            <div class="history-meta">
              <span class="model-name">{{ modelOptions.find(m => m.value === chat.modelId)?.text || '未知模型' }}</span>
              <span class="history-time">{{ formatDateTime(chat.lastUpdated) }}</span>
            </div>
          </div>
          <van-icon name="delete" class="delete-icon" @click.stop="deleteChat(chat.id, $event)" />
        </div>
      </div>
    </div>

    <!-- 主聊天区域 -->
    <div class="chat-main" :class="{ 'history-open': showHistoryPanel }">
      <!-- 顶部导航栏 -->
      <div class="chat-header">
        <div class="header-left">
          <van-icon name="list" @click="showHistoryPanel = !showHistoryPanel" style="margin-right: 10px;" />
          <h2>AI对话</h2>
        </div>
        <div class="header-right">
          <van-button type="default" size="small" @click="showModelDialog = true" style="margin-right: 10px;">
            当前模型: {{ modelOptions.find(m => m.value === selectedModel)?.text }}
          </van-button>
          <!-- 模型选择对话框 -->
          <van-dialog
            v-model:show="showModelDialog"
            title="选择模型"
            show-cancel-button
            confirm-button-text="确认"
            cancel-button-text="取消"
            @confirm="confirmModelSelection"
          >
            <div class="model-selection">
              <div
                v-for="model in modelOptions"
                :key="model.value"
                :class="['model-option', { 'selected': model.value === selectedModel }]"
                @click="selectedModel = model.value"
              >
                <span>{{ model.text }}</span>
                <div v-if="model.value === selectedModel" class="selected-indicator">✓</div>
              </div>
            </div>
          </van-dialog>
          <van-button type="primary" plain size="small" @click="newChat" style="margin-left: 10px;">
            新建对话
          </van-button>
        </div>
      </div>

      <!-- 消息列表区域 -->
      <div class="message-container" ref="messageContainer">
        <div v-if="messages.length === 0" class="empty-message">
          <p>开始与AI对话吧！</p>
        </div>
        <div v-for="(message, index) in messages" :key="index" :class="['message-item', message.role]">
          <div class="avatar">
            <img v-if="message.role === 'user' && user.avatarUrl" :src="$img(user.avatarUrl)" class="user-avatar" />
            <span v-else>{{ message.role === 'user' ? '👤' : '🤖' }}</span>
          </div>
          <div class="message-content">
            <div v-html="formatMessageContent(message.content)"></div>
          </div>
        </div>
        <div v-if="isStreaming" class="message-item assistant">
          <div class="avatar">🤖</div>
          <div class="message-content streaming">
            <div v-html="formatMessageContent(currentStreamContent)"></div>
            <div class="typing-indicator">
              <span></span>
              <span></span>
              <span></span>
            </div>
          </div>
        </div>
      </div>

      <!-- 输入区域 -->
      <div class="input-container">
        <textarea
          v-model="userInput"
          placeholder="请输入您的问题..."
          @keydown.enter.prevent="handleEnterKey"
          rows="3"
        ></textarea>
        <van-button type="primary" @click="sendMessage" :loading="isSending">
          发送
        </van-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, watch } from 'vue';
import { useRouter } from 'vue-router';
import { DropdownMenu, DropdownItem, Button, Icon, showToast, Dialog } from 'vant';

const router = useRouter();

// 响应式数据
const messages = ref([]);
const userInput = ref('');
const isSending = ref(false);
const isStreaming = ref(false);
const currentStreamContent = ref('');
const messageContainer = ref(null);
const chatId = ref('');
const chatHistory = ref([]);
const showHistoryPanel = ref(false);
const user = ref({});
const showModelDialog = ref(false);
const tempSelectedModel = ref(''); // 临时保存用户在对话框中的选择

// 模型选项配置
const modelOptions = [
  { text: 'qwen-plus', value: '1' },
  { text: 'deepseek-v3', value: '2' },
  { text: 'deepseek-r1', value: '3' },
  { text: 'qwen-max-latest', value: '4' },
  { text: 'kimi-k2-thinking', value: '5' }
];
const selectedModel = ref('4'); // 默认选择 qwen-max-latest

// 确认模型选择
function confirmModelSelection() {
  showModelDialog.value = false;
  showToast(`已切换到模型: ${modelOptions.find(m => m.value === selectedModel.value)?.text}`);
}

// 生成唯一的对话ID
function generateChatId() {
  return Date.now().toString() + Math.random().toString(36).substr(2, 9);
}

// 滚动到底部
function scrollToBottom() {
  nextTick(() => {
    if (messageContainer.value) {
      messageContainer.value.scrollTop = messageContainer.value.scrollHeight;
    }
  });
}

// 获取基于用户ID的localStorage键名
function getUserSpecificKey(baseKey) {
  const userId = user.value.id || 'anonymous';
  return `${baseKey}_${userId}`;
}

// 保存对话历史到本地存储
function saveChatHistory() {
  if (messages.value.length === 0) return;
  // 只有欢迎语、还没有用户发言时不保存历史记录
  if (!messages.value.some(msg => msg.role === 'user')) return;
  
  // 创建对话摘要（使用第一条用户消息作为标题）
  const firstUserMessage = messages.value.find(msg => msg.role === 'user');
  const chatSummary = firstUserMessage ? firstUserMessage.content.substring(0, 30) + '...' : '新对话';
  
  // 保存当前对话信息
  const currentChat = {
    id: chatId.value,
    summary: chatSummary,
    modelId: selectedModel.value,
    messages: [...messages.value],
    lastUpdated: new Date().toISOString()
  };
  
  // 获取现有历史记录
  const storageKey = getUserSpecificKey('aiChatHistory');
  let history = JSON.parse(localStorage.getItem(storageKey) || '[]');
  
  // 更新或添加对话
  const existingIndex = history.findIndex(chat => chat.id === chatId.value);
  if (existingIndex >= 0) {
    history[existingIndex] = currentChat;
  } else {
    history.unshift(currentChat); // 新对话添加到开头
  }
  
  // 限制保存的对话数量
  if (history.length > 20) {
    history = history.slice(0, 20);
  }
  
  localStorage.setItem(storageKey, JSON.stringify(history));
  
  // 更新本地对话历史引用
  loadChatHistory();
}

// 加载对话历史
function loadChatHistory() {
  const storageKey = getUserSpecificKey('aiChatHistory');
  const history = JSON.parse(localStorage.getItem(storageKey) || '[]');
  chatHistory.value = history;
}

// 切换到已保存的对话
function switchToChat(chat) {
  chatId.value = chat.id;
  messages.value = [...chat.messages];
  selectedModel.value = chat.modelId;
  showHistoryPanel.value = false;
  scrollToBottom();
}

// 删除对话
function deleteChat(chatIdToDelete, event) {
  event.stopPropagation();
  
  const storageKey = getUserSpecificKey('aiChatHistory');
  let history = JSON.parse(localStorage.getItem(storageKey) || '[]');
  history = history.filter(chat => chat.id !== chatIdToDelete);
  localStorage.setItem(storageKey, JSON.stringify(history));
  loadChatHistory();
  
  // 如果删除的是当前对话，创建新对话
  if (chatIdToDelete === chatId.value) {
    newChat();
  }
}

// 发送消息
async function sendMessage() {
  const message = userInput.value.trim();
  if (!message || isSending.value) return;

  // 添加用户消息到列表
  messages.value.push({
    role: 'user',
    content: message
  });
  userInput.value = '';
  isSending.value = true;
  isStreaming.value = true;
  currentStreamContent.value = '';

  scrollToBottom();

  try {
    // 调用后端API进行流式对话
    await streamChat(message);
    // 保存对话历史
    saveChatHistory();
  } catch (error) {
    console.error('对话出错:', error);
    const errorMessage = {
      role: 'assistant',
      content: '抱歉，对话过程中出现错误，请稍后重试。'
    };
    messages.value.push(errorMessage);
    saveChatHistory();
  } finally {
    isSending.value = false;
    isStreaming.value = false;
    currentStreamContent.value = '';
    scrollToBottom();
  }
}

// 处理Enter键发送
function handleEnterKey(event) {
  if (!event.shiftKey) {
    sendMessage();
  }
}

// 新建对话
function newChat() {
  messages.value = [];
  chatId.value = generateChatId();
  userInput.value = '';
  showHistoryPanel.value = false;
}

// 流式对话API调用
async function streamChat(prompt) {
  const response = await fetch('/model/ai/chat', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({
      chatId: parseInt(chatId.value),
      modelId: parseInt(selectedModel.value),
      prompt: prompt
    })
  });

  if (!response.ok) {
    throw new Error(`HTTP error! status: ${response.status}`);
  }

  const reader = response.body.getReader();
  const decoder = new TextDecoder('utf-8');
  let fullResponse = '';

  while (true) {
    const { done, value } = await reader.read();
    if (done) {
      break;
    }
    
    const chunk = decoder.decode(value, { stream: true });
    fullResponse += chunk;
    currentStreamContent.value = fullResponse;
    
    // 更新界面并滚动到底部
    await nextTick();
    scrollToBottom();
  }

  // 流式响应完成后，将完整内容添加到消息列表
  messages.value.push({
    role: 'assistant',
    content: fullResponse
  });
}

// 格式化消息内容，支持换行和加粗
function formatMessageContent(content) {
  if (!content) return '';
  
  // 替换换行符为HTML换行标签
  let formattedContent = content.replace(/\n/g, '<br>');
  
  // 替换加粗格式 **文本** 为 <strong>文本</strong>
  formattedContent = formattedContent.replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>');
  
  return formattedContent;
}

// 格式化日期时间
function formatDateTime(dateString) {
  const date = new Date(dateString);
  const now = new Date();
  const diffInDays = Math.floor((now - date) / (1000 * 60 * 60 * 24));
  
  if (diffInDays === 0) {
    return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' });
  } else if (diffInDays === 1) {
    return '昨天 ' + date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' });
  } else if (diffInDays < 7) {
    return diffInDays + '天前';
  } else {
    return date.toLocaleDateString('zh-CN');
  }
}

// 检查40100错误并跳转登录页
const checkAuthError = (data) => {
  if (data.code === 40100) {
    showToast('请先登录');
    router.push('/login');
    return true;
  }
  return false;
}

// 获取当前登录用户信息
const getCurrentUser = async () => {
  try {
    const response = await fetch('/user/current', {
      method: 'GET',
      credentials: 'include'
    });
    const data = await response.json();
    
    if (checkAuthError(data)) return;
    
    if (data.code === 0 && data.data) {
      user.value = data.data;
      localStorage.setItem('user', JSON.stringify(data.data));
    } else {
      // 尝试从localStorage获取用户信息
      const storedUser = localStorage.getItem('user');
      if (storedUser) {
        user.value = JSON.parse(storedUser);
      }
    }
    
    // 获取用户信息后重新加载对话历史
    loadChatHistory();
    
    // 如果有历史对话，默认加载第一条
    if (chatHistory.value.length > 0) {
      switchToChat(chatHistory.value[0]);
    } else {
      // 清空当前对话
      messages.value = [];
      chatId.value = generateChatId();
    }
  } catch (error) {
    console.error('获取用户信息失败:', error);
    // 尝试从localStorage获取用户信息
    const storedUser = localStorage.getItem('user');
    if (storedUser) {
      user.value = JSON.parse(storedUser);
    }
    
    // 即使出错也尝试加载对话历史
    loadChatHistory();
  }
};

// 组件挂载时的初始化
onMounted(() => {
  // 初始化对话ID
  chatId.value = generateChatId();
  // 先获取用户信息，getCurrentUser内部会处理对话历史的加载
  getCurrentUser();
});

// 监听消息变化，自动保存（防抖）
let saveTimer = null;
watch(messages, () => {
  if (saveTimer) clearTimeout(saveTimer);
  saveTimer = setTimeout(() => {
    if (messages.value.length > 0 && !isStreaming.value) {
      saveChatHistory();
    }
  }, 1000);
}, { deep: true });
// 监听对话框显示状态，同步当前模型到临时选择
watch(showModelDialog, (newVal) => {
  if (newVal) {
    tempSelectedModel.value = selectedModel.value;
  }
});

// 监听临时选择，当对话框打开时更新到主选择
watch(tempSelectedModel, (newVal) => {
  if (showModelDialog.value) {
    selectedModel.value = newVal;
  }
});
</script>

<style scoped>
/* 模型选择对话框样式 */
.model-selection {
  padding: 10px;
}

.model-option {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 16px;
  margin-bottom: 6px;
  border-radius: 4px;
  background-color: #f5f5f5;
  cursor: pointer;
  border: 1px solid #e0e0e0;
}

.model-option:hover {
  background-color: #e8e8e8;
}

.model-option.selected {
  background-color: #409eff;
  color: white;
  border-color: #409eff;
}

.model-option:last-child {
  margin-bottom: 0;
}

/* 选中指示样式 */
.selected-indicator {
  font-size: 16px;
  font-weight: bold;
}

.ai-chat-container {
  display: flex;
  height: 100vh;
  background-color: #f5f5f5;
  overflow: hidden;
}

/* 历史记录面板样式 */
.history-panel {
  width: 280px;
  background-color: #fff;
  border-right: 1px solid #e0e0e0;
  display: flex;
  flex-direction: column;
  transform: translateX(-100%);
  transition: transform 0.3s ease;
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  z-index: 100;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.1);
}

.history-panel.show {
  transform: translateX(0);
}

.history-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  border-bottom: 1px solid #e0e0e0;
}

.history-header h3 {
  margin: 0;
  font-size: 16px;
  color: #333;
}

.history-list {
  flex: 1;
  overflow-y: auto;
  padding: 10px;
}

.empty-history {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100px;
  color: #999;
}

.history-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px;
  margin-bottom: 8px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  background-color: #f8f8f8;
  border: 1px solid transparent;
}

.history-item:hover {
  background-color: #f0f0f0;
}

.history-item.active {
  background-color: #ecf5ff;
  border-color: #409eff;
}

.history-content {
  flex: 1;
  overflow: hidden;
}

.history-title {
  font-size: 14px;
  font-weight: 500;
  color: #333;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.history-meta {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #999;
}

.delete-icon {
  font-size: 16px;
  color: #999;
  padding: 4px;
  border-radius: 4px;
  transition: all 0.2s;
}

.delete-icon:hover {
  background-color: #fef0f0;
  color: #f56c6c;
}

/* 主聊天区域样式 */
.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  transition: margin-left 0.3s ease;
  margin-left: 0;
}

.chat-main.history-open {
  margin-left: 280px;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  background-color: #fff;
  border-bottom: 1px solid #e0e0e0;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.header-left {
  display: flex;
  align-items: center;
}

.header-left h2 {
  margin: 0;
  font-size: 18px;
  color: #333;
}

.header-right {
  display: flex;
  align-items: center;
}

.message-container {
  flex: 1;
  overflow-y: auto;
  padding: 15px;
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.empty-message {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 200px;
  color: #999;
}

.message-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
}

.message-item.user {
  flex-direction: row-reverse;
}

.message-item.user .message-content {
  background-color: #abe1ef;
  color: #303133;
  border-radius: 10px 10px 0 10px;
}

.message-item.assistant .message-content {
  background-color: #fff;
  color: #333;
  border-radius: 10px 10px 10px 0;
}

.avatar {
  font-size: 24px;
  flex-shrink: 0;
  margin-top: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.user-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
}

.message-content {
  max-width: 70%;
  padding: 10px 15px;
  border-radius: 10px;
  word-wrap: break-word;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.message-content p {
  margin: 0;
  line-height: 1.5;
}

.input-container {
  display: flex;
  gap: 10px;
  padding: 15px 15px 70px;
  background-color: #fff;
  border-top: 1px solid #e0e0e0;
  align-items: flex-end;
}

.input-container textarea {
  flex: 1;
  padding: 6px 10px;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  resize: none;
  font-size: 14px;
  line-height: 1.5;
  outline: none;
  height: 36px;
}

.input-container textarea:focus {
  border-color: #409eff;
}

.input-container .van-button {
  height: 30px;
  flex-shrink: 0;
  margin-bottom: 0px;
}

.input-container .van-button {
  height: 40px;
  flex-shrink: 0;
}

.typing-indicator {
  display: flex;
  gap: 4px;
  margin-top: 8px;
}

.typing-indicator span {
  width: 8px;
  height: 8px;
  background-color: #909399;
  border-radius: 50%;
  animation: typing 1.4s infinite ease-in-out both;
}

.typing-indicator span:nth-child(1) {
  animation-delay: -0.32s;
}

.typing-indicator span:nth-child(2) {
  animation-delay: -0.16s;
}

@keyframes typing {
  0%, 80%, 100% {
    transform: scale(0);
    opacity: 0.5;
  }
  40% {
    transform: scale(1);
    opacity: 1;
  }
}

.streaming {
  position: relative;
}

/* 响应式设计 */
@media screen and (max-width: 768px) {
  .history-panel {
    width: 250px;
  }
  
  .chat-main.history-open {
    margin-left: 250px;
  }
  
  .message-content {
    max-width: 85%;
  }
}
</style>