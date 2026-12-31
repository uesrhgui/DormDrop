<template>
  <div class="feishu-edit-container">
    <van-nav-bar 
      title="修改密码" 
      left-text="返回" 
      left-arrow 
      @click-left="goBack"
    />
    <van-form class="feishu-edit-form" @submit="onSubmit">
      <div class="feishu-field-group">
        <label class="feishu-field-label">原密码</label>
        <van-field
            v-model="form.oldPassword"
            type="password"
            name="oldPassword"
            placeholder="请输入原密码"
            class="feishu-input-field"
            :rules="[{ required: true, message: '请输入原密码' }]"
            :error-message="errors.oldPassword"
        >
          <template #right-icon>
            <van-icon 
              :name="showOldPassword ? 'closed-eye' : 'eye'" 
              class="eye-icon" 
              @click="toggleOldPassword"
            />
          </template>
        </van-field>
      </div>

      <div class="feishu-field-group">
        <label class="feishu-field-label">新密码</label>
        <van-field
            v-model="form.newPassword"
            type="password"
            name="newPassword"
            placeholder="请输入新密码"
            class="feishu-input-field"
            :rules="[{
              required: true, 
              message: '请输入新密码'
            }, {
              min: 8, 
              message: '密码长度至少8位'
            }]"
            :error-message="errors.newPassword"
        >
          <template #right-icon>
            <van-icon 
              :name="showNewPassword ? 'closed-eye' : 'eye'" 
              class="eye-icon" 
              @click="toggleNewPassword"
            />
          </template>
        </van-field>
      </div>

      <div class="feishu-actions">
        <van-button
            round
            block
            type="primary"
            native-type="submit"
            :loading="loading"
            class="feishu-submit-btn"
        >
          确认修改
        </van-button>
      </div>
    </van-form>
  </div>
</template>

<script setup>
import { useRouter } from "vue-router";
import { ref, reactive, onMounted } from "vue";
import { showToast } from "vant";
import { getErrorMessage } from '../utils/error'

const router = useRouter();

const form = reactive({
  oldPassword: '',
  newPassword: ''
});

const errors = reactive({
  oldPassword: '',
  newPassword: ''
});

const loading = ref(false);
const showOldPassword = ref(false);
const showNewPassword = ref(false);

// 返回上一页
const goBack = () => {
  router.back();
};

// 切换密码可见性
const toggleOldPassword = () => {
  showOldPassword.value = !showOldPassword.value;
};

const toggleNewPassword = () => {
  showNewPassword.value = !showNewPassword.value;
};

// 检查登录状态
onMounted(() => {
  const user = localStorage.getItem('user');
  if (!user) {
    router.push('/login');
    return;
  }
});

// 检查40100错误并跳转登录页
const checkAuthError = (data) => {
  if (data.code === 40100) {
    showToast('请先登录');
    router.push('/login');
    return true;
  }
  return false;
};

// 提交修改
const onSubmit = async () => {
  // 清除之前的错误信息
  errors.oldPassword = '';
  errors.newPassword = '';
  
  // 表单验证
  if (!form.oldPassword) {
    errors.oldPassword = '请输入原密码';
    return;
  }
  
  if (!form.newPassword || form.newPassword.length < 8) {
    errors.newPassword = '密码长度至少8位';
    return;
  }
  
  const user = localStorage.getItem('user');
  if (!user) {
    showToast({ message: '用户未登录', type: 'fail' });
    router.push('/login');
    return;
  }
  
  loading.value = true;
  try {
    // 使用代理路径调用API
    const res = await fetch('/user/updatePassword', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      credentials: 'include',
      body: JSON.stringify({
        oldPassword: form.oldPassword,
        newPassword: form.newPassword
      })
    });
    
    const result = await res.json();
    
    if (checkAuthError(result)) return;
    
    if (result.code === 0) {
      showToast({ message: '密码修改成功', type: 'success' });
      // 密码修改成功后，建议重新登录
      setTimeout(() => {
        localStorage.removeItem('user');
        router.push('/login');
      }, 1500);
    } else {
      // 根据错误类型显示不同的错误信息
      if (result.code === 50000) {
        errors.oldPassword = getErrorMessage(result, '原密码错误');
      } else {
        showToast({ message: getErrorMessage(result, '修改失败'), type: 'fail' });
      }
    }
  } catch (error) {
    console.error('修改密码失败:', error);
    showToast({ message: '网络错误，请重试', type: 'fail' });
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
/* 整体容器 */
.feishu-edit-container {
  padding: 0 16px 24px;
  background-color: #fff;
  min-height: 100vh;
}

/* 表单样式 */
.feishu-edit-form {
  margin-top: 24px;
}

/* 字段组 */
.feishu-field-group {
  margin-bottom: 24px;
}

.feishu-field-label {
  display: block;
  font-size: 14px;
  color: #646a73;
  margin-bottom: 8px;
  font-weight: 500;
}

/* 输入框样式 */
:deep(.feishu-input-field .van-field__control) {
  background-color: #f7f8fa;
  border-radius: 6px;
  padding: 12px 16px;
  border: 1px solid #dcdee0;
  transition: all 0.2s ease;
}

:deep(.feishu-input-field .van-field__control:focus) {
  border-color: #3370ff;
  box-shadow: 0 0 0 2px rgba(51, 112, 255, 0.2);
  background-color: white;
}

/* 眼睛图标 */
.eye-icon {
  font-size: 18px;
  color: #86909c;
}

/* 提交按钮 */
.feishu-submit-btn {
  background: linear-gradient(135deg, #3370ff 0%, #4f88ff 100%);
  border: none;
  height: 44px;
  font-size: 16px;
  font-weight: 500;
  box-shadow: 0 4px 12px rgba(51, 112, 255, 0.2);
  margin-top: 32px;
}

.feishu-submit-btn:active {
  opacity: 0.9;
}
</style>