<template>
  <div class="feishu-edit-container">
    <van-nav-bar 
      :title="editUser.editName ? `修改${editUser.editName}` : '编辑信息'" 
      left-text="返回" 
      left-arrow 
      @click-left="goBack"
    />
    <van-form class="feishu-edit-form">
      <div class="feishu-field-group">
        <label class="feishu-field-label">{{ editUser.editName || '请填写信息' }}</label>
        <van-field
            v-model="editUser.currentValue"
            :name="editUser.editKey"
            :placeholder="editUser.editName ? `请输入${editUser.editName}` : '请输入信息'"
            class="feishu-input-field"
            :rules="[{ required: true, message: editUser.editName ? `请填写${editUser.editName}` : '请填写信息' }]"
        />
      </div>

      <div class="feishu-actions">
        <van-button
            round
            block
            type="primary"
            @click="handleSubmit"
            :loading="loading"
            class="feishu-submit-btn"
        >
          提交修改
        </van-button>
      </div>
    </van-form>
  </div>
</template>

<script setup>
import { useRoute, useRouter } from "vue-router";
import { ref, onMounted } from "vue";
import { showConfirmDialog, showToast } from "vant";
import { getErrorMessage } from '../utils/error'

const route = useRoute();
const router = useRouter();

const editUser = ref({
  editKey: '',
  currentValue: '',
  editName: ''
});

const loading = ref(false);

// 返回上一页
const goBack = () => {
  router.back();
};

// 检查登录状态并加载路由参数
onMounted(() => {
  const user = localStorage.getItem('user');
  if (!user) {
    router.push('/login');
    return;
  }
  
  // 从路由参数中获取编辑信息
  editUser.value = {
    editKey: route.query.editKey || '',
    currentValue: route.query.currentValue || '',
    editName: route.query.editName || ''
  };
});

const handleSubmit = () => {
  // 表单验证
  if (!editUser.value.currentValue) {
    showToast({
      message: editUser.value.editName ? `请输入${editUser.value.editName}` : '请输入信息',
      type: 'fail'
    });
    return;
  }

  showConfirmDialog({
      title: '确认修改',
      message: editUser.value.editName ? `确定要修改${editUser.value.editName}吗？` : '确定要修改此信息吗？',
      confirmButtonText: '确认',
      cancelButtonText: '取消'
    })
    .then(() => {
      onSubmit();
    })
    .catch(() => {
      // 取消操作
    });
};

// 检查40100错误并跳转登录页
const checkAuthError = (data) => {
  if (data.code === 40100) {
    showToast('请先登录');
    router.push('/login');
    return true;
  }
  return false;
}

const onSubmit = async () => {
  const user = localStorage.getItem('user');
  if (!user) {
    showToast({
      message: '用户未登录',
      type: 'fail'
    });
    return;
  }
  
  const userData = JSON.parse(user);
  
  loading.value = true;
  try {
    // 使用代理路径调用API
    const res = await fetch('/user/update', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      credentials: 'include',
      body: JSON.stringify({
        'id': userData.id,
        [editUser.value.editKey]: editUser.value.currentValue
      })
    });
    
    const result = await res.json();
    
    if (checkAuthError(result)) return;
    
    if (result.code === 0 && result.data > 0) {
      // 更新本地存储中的用户信息
      userData[editUser.value.editKey] = editUser.value.currentValue;
      localStorage.setItem('user', JSON.stringify(userData));
      
      showToast({
        message: '修改成功',
        type: 'success'
      });
      router.back();
    } else {
      showToast({
        message: getErrorMessage(result, '修改失败'),
        type: 'fail'
      });
    }
  } catch (error) {
    console.error('修改失败:', error);
    showToast({
      message: '网络错误，请重试',
      type: 'fail'
    });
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
  margin-bottom: 32px;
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

/* 提交按钮 */
.feishu-submit-btn {
  background: linear-gradient(135deg, #3370ff 0%, #4f88ff 100%);
  border: none;
  height: 44px;
  font-size: 16px;
  font-weight: 500;
  box-shadow: 0 4px 12px rgba(51, 112, 255, 0.2);
  margin-top: 24px;
}

.feishu-submit-btn:active {
  opacity: 0.9;
}
</style>

<style>
/* 全局对话框样式 */
.van-dialog {
  border-radius: 12px;
  overflow: hidden;
}

.van-dialog__header {
  font-size: 16px;
  font-weight: 500;
  padding: 20px 16px 12px;
}

.van-dialog__message {
  font-size: 14px;
  color: #646a73;
  padding: 0 16px 20px;
}

.van-dialog__footer {
  padding: 0;
}

.van-dialog__cancel {
  color: #646a73;
}

.van-dialog__confirm {
  color: #3370ff;
  font-weight: 500;
}
</style>