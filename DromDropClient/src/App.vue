<script setup>
import { ref, watch } from 'vue';
import { useRoute } from 'vue-router';
import Tabbar from './components/Tabbar.vue';

const route = useRoute();
const showTabbar = ref(true);

// 监听路由变化，根据meta决定是否显示标签栏
watch(
  () => route.meta.showTabbar,
  (newVal) => {
    showTabbar.value = newVal !== false;
  },
  { immediate: true }
);
</script>

<template>
  <div class="app">
    <router-view />
    <Tabbar v-if="showTabbar" />
  </div>
</template>

<style scoped>
.app {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}
</style>
