<template>
  <van-tabbar v-model="active" @change="onChange" class="safe-area-bottom">
    <van-tabbar-item name="home" icon="home-o" title="首页"></van-tabbar-item>
    <van-tabbar-item name="order" icon="orders-o" title="订单页"></van-tabbar-item>
    <van-tabbar-item name="lost-found" icon="bulb-o" title="失物招领"></van-tabbar-item>
    <van-tabbar-item name="chat" icon="chat-o" title="AI对话"></van-tabbar-item>
    <van-tabbar-item name="profile" icon="user-o" title="个人页"></van-tabbar-item>
  </van-tabbar>
</template>

<script setup>
import { ref, computed, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';

const route = useRoute();
const router = useRouter();

// 根据当前路由计算活动标签
const active = computed({
  get: () => {
    return route.path.replace('/', '') || 'home';
  },
  set: (value) => {
    // 这个setter主要是为了让v-model正常工作
  }
});

// 处理标签切换
const onChange = (value) => {
  router.push(`/${value}`);
};

// 监听路由变化，确保标签栏状态同步
watch(
  () => route.path,
  (newPath) => {
    // 路由变化时会自动通过computed更新active
  }
);
</script>