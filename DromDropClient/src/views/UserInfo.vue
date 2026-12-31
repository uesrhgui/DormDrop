<template>
  <van-nav-bar 
      title="个人信息" 
      left-text="返回" 
      left-arrow 
      @click-left="goBack"
    />
  <div class="user-update-page">
    
    <div class="user-header">
      <div class="avatar-container">
        <img :src="$img(user?.avatarUrl || 'https://sf1-ttcdn-tos.pstatp.com/obj/ee-appicon/feishu.ico')" class="avatar" />
        <div class="avatar-edit" @click="toEditAvatar">修改</div>
      </div>
      <h2 class="username">{{ user?.username }}</h2>
      <p class="account-id">账号: {{ user?.userAccount }}</p>
    </div>

    <div class="card">
      <van-cell
          title="昵称"
          :value="user?.username"
          is-link
          class="cell-item"
          @click="toEdit('username', '昵称', user?.username)"
      />
      <van-cell
          title="性别"
          :value="user?.gender === 0 ? '男' : '女'"
          class="cell-item"
      />
      <van-cell
          title="电话"
          :value="user?.phone || '未填写'"
          is-link
          class="cell-item"
          @click="toEdit('phone', '电话', user?.phone)"
      />
    </div>

    <div class="card">
      <van-cell
          title="学号"
          :value="user?.academicNumber || user?.planetCode || '未填写'"
          class="cell-item"
      />
      <van-cell
          title="注册时间"
          :value="formatDate(user?.createTime)"
          class="cell-item"
      />
    </div>

    <div class="card">
      <van-cell
          title="修改密码"
          is-link
          class="cell-item"
          @click="toUpdatePassword"
      />
    </div>
  </div>
</template>

<script setup>
import {useRouter} from "vue-router";
import {ref, onMounted} from "vue";
import {Toast} from "vant";

const user = ref();
const router = useRouter();

// 返回上一页
const goBack = () => {
  router.back();
};

// 加载用户信息
const loadUserInfo = () => {
  const userData = localStorage.getItem('user');
  if (userData) {
    user.value = JSON.parse(userData);
  } else {
    router.push('/login');
  }
};

onMounted(() => {
  loadUserInfo();
});

const toEdit = (editKey, editName, currentValue) => {
  router.push({
    path: '/user-edit',
    query: {
      editKey,
      editName,
      currentValue: currentValue || ''
    }
  });
};

const toEditAvatar = () => {
  router.push({
    path: '/user-edit',
    query: {
      editKey: 'avatarUrl',
      editName: '头像',
      currentValue: user.value?.avatarUrl || ''
    }
  });
};

const toUpdatePassword = () => {
  router.push('/user-password-update');
};

const formatDate = (dateString) => {
  if (!dateString) return '未知';
  const date = new Date(dateString);
  return `${date.getFullYear()}-${(date.getMonth() + 1).toString().padStart(2, '0')}-${date.getDate().toString().padStart(2, '0')}`;
};
</script>

<style scoped>
.user-update-page {
  padding: 16px 16px 16px;
  background-color: #f7f8fa;
  min-height: 100vh;
}

.user-header {
  text-align: center;
  padding: 24px 0;
  margin-bottom: 16px;
  background-color: #fff;
  border-radius: 12px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
}

.avatar-container {
  position: relative;
  display: inline-block;
  margin-bottom: 12px;
}

.avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #f0f0f0;
}

.avatar-edit {
  position: absolute;
  bottom: 0;
  right: 0;
  background-color: #3370ff;
  color: white;
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 12px;
  cursor: pointer;
}

.username {
  margin: 0;
  font-size: 18px;
  font-weight: 500;
  color: #1d2129;
}

.account-id {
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

.cell-item :deep(.van-cell__title) {
  flex: none;
  width: 80px;
  color: #4e5969;
}

.cell-item :deep(.van-cell__value) {
  color: #1d2129;
  text-align: left;
  padding-left: 12px;
}

.cell-item :deep(.van-cell__right-icon) {
  color: #86909c;
}
</style>