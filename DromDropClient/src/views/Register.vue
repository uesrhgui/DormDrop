<template>
  <div class="register-container">
    <div class="register-header">
      <h1>注册账号</h1>
      <p>创建您的系统账号</p>
    </div>

    <van-form @submit="onSubmit" class="register-form">
      <van-cell-group inset class="input-group">
        <van-field
            v-model="formData.userAccount"
            name="userAccount"
            label=""
            placeholder="请输入账号"
            :rules="[{ required: true, message: '请填写账号' }]"
            class="custom-field"
            left-icon="user-o"
        />
        <van-field
            v-model="formData.userPassword"
            :type="showPassword ? 'text' : 'password'"
            name="userPassword"
            label=""
            placeholder="请输入密码(不少于8位)"
            :rules="[{ required: true, pattern: /^.{8,}$/, message: '密码长度不能少于8位' }]"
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
        <van-field
            v-model="formData.checkPassword"
            :type="showCheckPassword ? 'text' : 'password'"
            name="checkPassword"
            label=""
            placeholder="请再次输入密码"
            :rules="[{ validator: checkPasswordValidator, message: '两次输入的密码不一致' }]"
            class="custom-field"
            left-icon="lock"
        >
          <template #button>
            <van-icon
                :name="showCheckPassword ? 'eye-o' : 'closed-eye'"
                @click="showCheckPassword = !showCheckPassword"
                class="eye-icon"
            />
          </template>
        </van-field>
        <van-field
            v-model="formData.planetCode"
            name="planetCode"
            label=""
            placeholder="请输入唯一ID"
            :rules="[{ required: true, message: '请填写唯一ID' }]"
            class="custom-field"
            left-icon="idcard"
        />
      </van-cell-group>

      <div class="submit-btn">
        <van-button
            round
            block
            type="primary"
            native-type="submit"
            :loading="loading"
            loading-text="注册中..."
        >
          注册
        </van-button>
      </div>
    </van-form>

    <div class="footer-links">
      <span>已有账号？</span>
      <a href="javascript:;" @click="goToLogin" class="link">立即登录</a>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from "vue-router";
import { ref } from "vue";
import { showToast } from "vant";
import { getErrorMessage } from '../utils/error'

const router = useRouter();

const formData = ref({
  userAccount: '',
  userPassword: '',
  checkPassword: '',
  planetCode: ''
});

const showPassword = ref(false);
const showCheckPassword = ref(false);
const loading = ref(false);

// 跳转到登录页面
const goToLogin = () => {
  router.push('/login');
};

// 验证两次密码是否一致
const checkPasswordValidator = () => {
  return formData.value.userPassword === formData.value.checkPassword;
};

const onSubmit = async () => {
  // 前端验证
  if (formData.value.userPassword !== formData.value.checkPassword) {
    showToast('两次输入的密码不一致');
    return;
  }

  if (formData.value.userPassword.length < 8) {
    showToast('密码长度不能少于8位');
    return;
  }

  loading.value = true;
  try {
    const response = await fetch('/user/register', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(formData.value),
      credentials: 'include'
    });
    const data = await response.json();

    console.log(data, '用户注册');
    if (data.code === 0) {
      showToast('注册成功');
      router.push('/login');
    } else {
      // 使用后端返回的description或默认消息
      showToast(data.description || getErrorMessage(data, '注册失败'));
    }
  } catch (error) {
    console.error('注册失败:', error);
    showToast('注册失败，请稍后重试');
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.register-container {
  padding: 40px 24px;
  max-width: 400px;
  margin: 0 auto;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #FFFFFF;
}

.register-header {
  text-align: center;
  margin-bottom: 40px;
}

.register-header h1 {
  font-size: 24px;
  color: #1D2129;
  font-weight: 500;
  margin-bottom: 8px;
}

.register-header p {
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
  margin-left: 8px;
}
</style>