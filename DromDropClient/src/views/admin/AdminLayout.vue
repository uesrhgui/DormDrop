<template>
  <el-container class="admin-layout">
    <el-aside width="220px" class="admin-aside">
      <div class="admin-logo">DormDrop 管理后台</div>
      <el-menu
        :default-active="route.path"
        router
        background-color="#1f2d3d"
        text-color="#bfcbd9"
        active-text-color="#409eff"
        class="admin-menu"
      >
        <el-menu-item index="/admin/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>数据概览</span>
        </el-menu-item>
        <el-menu-item index="/admin/goods">
          <el-icon><Goods /></el-icon>
          <span>商品管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/goods-apply">
          <el-icon><Document /></el-icon>
          <span>商品申请</span>
        </el-menu-item>
        <el-menu-item index="/admin/merchant-apply">
          <el-icon><Shop /></el-icon>
          <span>商家申请</span>
        </el-menu-item>
        <el-menu-item index="/admin/users">
          <el-icon><User /></el-icon>
          <span>客户管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="admin-header">
        <div class="admin-header-title">{{ route.meta.title || '管理后台' }}</div>
        <div class="admin-header-user">
          <span class="admin-name">{{ adminUser?.username || adminUser?.userAccount }}</span>
          <el-button type="danger" link @click="handleLogout">退出登录</el-button>
        </div>
      </el-header>
      <el-main class="admin-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { DataAnalysis, Goods, Document, Shop, User } from '@element-plus/icons-vue'
import { adminLogout } from '../../api/admin'

const route = useRoute()
const router = useRouter()

const adminUser = computed(() => {
  try {
    return JSON.parse(localStorage.getItem('adminUser') || 'null')
  } catch (error) {
    return null
  }
})

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await adminLogout()
    router.replace('/admin/login')
  }).catch(() => {})
}
</script>

<style scoped>
.admin-layout {
  height: 100vh;
}

.admin-aside {
  background-color: #1f2d3d;
  overflow-x: hidden;
}

.admin-logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  font-size: 17px;
  font-weight: 600;
  color: #fff;
  background-color: #16212e;
}

.admin-menu {
  border-right: none;
}

.admin-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background-color: #fff;
  border-bottom: 1px solid #e4e7ed;
}

.admin-header-title {
  font-size: 16px;
  font-weight: 500;
  color: #1d2129;
}

.admin-header-user {
  display: flex;
  align-items: center;
  gap: 12px;
}

.admin-name {
  font-size: 14px;
  color: #606266;
}

.admin-main {
  background-color: #f5f7fa;
  padding: 16px;
}
</style>
