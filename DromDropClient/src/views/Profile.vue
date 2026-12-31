<template>

  <van-nav-bar title="个人页" />
  <div class="profile">

    <div class="content">
      <!-- 用户信息卡片 -->
      <div class="user-header" v-if="user" @click="goToUserInfo">
        <div class="avatar-container">
          <img :src="$img(user.avatarUrl)" class="avatar" />
        </div>
        <div class="user-info">
          <h2 class="username">{{ user.username || '用户' }}</h2>
          <p class="account">账号: {{ user.userAccount }}</p>
        </div>
      </div>

      <!-- 功能菜单卡片 -->
      <div class="card" v-if="user">
        <van-cell title="个人信息" :value="user.username" is-link to="/user-info" class="cell-item" />
        <van-cell title="我的消息" is-link to="/chat-list" class="cell-item" />
        <van-cell title="我的收藏" is-link to="/my-favorites" class="cell-item" />
        <van-cell title="拍卖专区" is-link to="/auction-list" class="cell-item" />
        <van-cell
          v-if="user.userRole !== undefined && user.userRole !== 2"
          title="申请成为商家"
          is-link
          to="/merchant-application"
          class="cell-item"
        />
        <van-cell 
          v-if="user.userRole === 2" 
          title="查看订单" 
          is-link 
          @click="goToMerchantOrder" 
          class="cell-item" 
        />
        <van-cell 
          v-if="user.userRole === 2" 
          title="商品申请" 
          is-link 
          @click="goToGoodsApplication" 
          class="cell-item" 
        />
        <van-cell 
          v-if="user.userRole === 2" 
          title="我的商品" 
          is-link 
          @click="goToMyGoods" 
          class="cell-item" 
        />

      </div>

      <div class="logout-container">
        <van-button round block type="default" class="logout-btn" @click="showLogoutConfirm">退出登录</van-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { showToast, showConfirmDialog } from 'vant';

const router = useRouter();
const user = ref({});

// 跳转到用户信息页面
const goToUserInfo = () => {
  router.push('/user-info');
};

// 跳转到商家订单页面
const goToMerchantOrder = () => {
  router.push('/merchant-order');
};

// 跳转到商品申请页面
const goToGoodsApplication = () => {
  router.push('/goods-application');
};

// 跳转到我的商品页面
const goToMyGoods = () => {
  router.push('/my-goods');
};

// 显示退出登录确认对话框
const showLogoutConfirm = () => {
  showConfirmDialog({
    title: '退出登录',
    message: '确定要退出当前账号吗？',
    confirmButtonColor: '#f53f3f',
    cancelButtonText: '取消',
    confirmButtonText: '退出',
  })
      .then(() => {
        onSubmit();
      })
      .catch(() => {
        showToast('已取消');
      });
}

// 处理退出登录
const onSubmit = async () => {
  try {
    const response = await fetch('/user/logout', {
      method: 'POST',
      credentials: 'include'
    });
    const data = await response.json();
    
    if (data.code === 0) {
      localStorage.removeItem('user');
      showToast('退出成功');
      router.replace('/login');
    } else {
      showToast('退出失败');
    }
  } catch (error) {
    console.error('退出登录失败:', error);
    showToast('退出登录失败');
  }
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
      localStorage.removeItem('user');
      router.push('/login');
    }
  } catch (error) {
    console.error('获取用户信息失败:', error);
    showToast('获取用户信息失败');
    // 尝试从localStorage获取用户信息
    const storedUser = localStorage.getItem('user');
    if (storedUser) {
      user.value = JSON.parse(storedUser);
    } else {
      router.push('/login');
    }
  }
};

onMounted(() => {
  getCurrentUser();
});
</script>

<style scoped>
.profile {
  padding: 16px;
  background-color: #f7f8fa;
  min-height: 100vh;
}

.content {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.user-header {
  display: flex;
  align-items: center;
  padding: 20px 16px;
  margin-bottom: 16px;
  background-color: #fff;
  border-radius: 12px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
  cursor: pointer;
}

.avatar-container {
  margin-right: 16px;
  cursor: pointer;
  transition: transform 0.2s ease;
}

.avatar-container:active {
  transform: scale(0.95);
}

.avatar {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #f0f0f0;
}

.user-info {
  flex: 1;
}

.username {
  margin: 0;
  font-size: 18px;
  font-weight: 500;
  color: #1d2129;
}

.account {
  margin: 4px 0 0;
  font-size: 14px;
  color: #86909c;
}

.card {
  background-color: #fff;
  border-radius: 12px;
  margin-bottom: 16px;
  overflow: hidden;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
}

.cell-item {
  padding: 16px;
}

.logout-container {
  padding: 16px;
}

.logout-btn {
  color: #f53f3f;
  border: 1px solid #ffebee;
  background-color: #ffebee;
  font-weight: 500;
}
</style>