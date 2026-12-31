<template>
  <div class="login-container">
    <div class="login-header">
      <h1>欢迎登录</h1>
      <p>使用账号密码登录系统</p>
    </div>

    <van-form @submit="onSubmit" class="login-form">
      <van-cell-group inset class="input-group">
        <van-field
            v-model="userAccount"
            name="userAccount"
            label=""
            placeholder="请输入账号"
            :rules="[{ required: true, message: '请填写用户名' }]"
            class="custom-field"
            left-icon="user-o"
        />
        <van-field
            v-model="userPassword"
            :type="showPassword ? 'text' : 'password'"
            name="userPassword"
            label=""
            placeholder="请输入密码"
            :rules="[{ required: true, message: '请填写密码' }]"
            class="custom-field"
            left-icon="lock"
        >
          <template #button>
            <van-icon
                :name="showPassword ? 'eye-o' : 'closed-eye'"
                @click="showPassword = !showPassword"
                class="eye-icon"
            />
          </template>
        </van-field>
      </van-cell-group>

      <div class="submit-btn">
        <van-button
            round
            block
            type="primary"
            native-type="submit"
            :loading="loading"
            loading-text="登录中..."
        >
          登录
        </van-button>
      </div>
    </van-form>

    <div class="footer-links">
      <a href="javascript:;" class="link">忘记密码</a>
      <span class="divider">|</span>
      <a href="javascript:;" @click="goToRegister" class="link">注册账号</a>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from "vue-router";
import { ref } from "vue";
import { showToast } from "vant";
import { getErrorMessage } from '../utils/error'

const router = useRouter();

const userAccount = ref('');
const userPassword = ref('');
const showPassword = ref(false);
const loading = ref(false);

// 跳转到注册页面
const goToRegister = () => {
  router.push('/register');
};

// 登录后预生成AI欢迎语，写入该用户的对话历史，避免进入AI对话页时等待
const initAiWelcome = async (user) => {
  try {
    const response = await fetch('/model/ai/welcome', {
      method: 'GET',
      credentials: 'include'
    });
    const data = await response.json();
    if (data.code !== 0 || !data.data) return;
    const storageKey = `aiChatHistory_${user.id}`;
    let history = [];
    try {
      history = JSON.parse(localStorage.getItem(storageKey) || '[]');
    } catch (error) {
      history = [];
    }
    if (!Array.isArray(history)) history = [];
    // 只保留真正有过用户发言的对话，清理纯欢迎语对话，避免历史堆积
    history = history.filter(chat => (chat.messages || []).some(msg => msg.role === 'user'));
    const welcomeChat = {
      id: Date.now().toString() + Math.random().toString(36).substr(2, 9),
      summary: '新对话',
      modelId: '4',
      messages: [{ role: 'assistant', content: data.data }],
      lastUpdated: new Date().toISOString()
    };
    history.unshift(welcomeChat);
    if (history.length > 20) history = history.slice(0, 20);
    localStorage.setItem(storageKey, JSON.stringify(history));
  } catch (error) {
    console.error('生成AI欢迎语失败:', error);
  }
};

const onSubmit = async () => {
  loading.value = true;
  try {
    const response = await fetch('/user/login', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        userAccount: userAccount.value,
        userPassword: userPassword.value,
      }),
      credentials: 'include'
    });
    const data = await response.json();

    console.log(data, '用户登录');
    if (data.code === 0 && data.data) {
      localStorage.setItem('user', JSON.stringify(data.data));
      await initAiWelcome(data.data);
      showToast('登录成功');
      router.push('/profile');
    } else {
      showToast(getErrorMessage(data, '登录失败'));
    }
  } catch (error) {
    console.error('登录失败:', error);
    showToast('登录失败，请稍后重试');
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.login-container {
  padding: 40px 24px;
  max-width: 400px;
  margin: 0 auto;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #FFFFFF;
}

.login-header {
  text-align: center;
  margin-bottom: 40px;
}

.login-header h1 {
  font-size: 24px;
  color: #1D2129;
  font-weight: 500;
  margin-bottom: 8px;
}

.login-header p {
  font-size: 14px;
  color: #86909C;
}

.input-group {
  margin-bottom: 24px;
  border-radius: 8px;
  overflow: hidden;
}

.custom-field {
  background: #F7F8FA;
  border-radius: 6px;
  margin-bottom: 16px;
}

.custom-field :deep(.van-field__left-icon) {
  color: #86909C;
  margin-right: 8px;
}

.eye-icon {
  color: #86909C;
  font-size: 18px;
}

.submit-btn {
  margin: 32px 0;
}

.submit-btn :deep(.van-button) {
  background-color: #165DFF;
  border: none;
  height: 44px;
  font-size: 16px;
}

.footer-links {
  text-align: center;
  margin-top: 24px;
  font-size: 14px;
}

.link {
  color: #165DFF;
  text-decoration: none;
  margin: 0 8px;
}

.divider {
  color: #E5E6EB;
}
</style>