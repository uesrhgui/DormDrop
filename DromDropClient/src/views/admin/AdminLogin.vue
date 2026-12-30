<template>
  <div class="admin-login-page">
    <el-card class="admin-login-card">
      <h2 class="admin-login-title">DormDrop 管理后台</h2>
      <p class="admin-login-subtitle">请使用管理员账号登录</p>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="0">
        <el-form-item prop="userAccount">
          <el-input
            v-model="form.userAccount"
            size="large"
            placeholder="请输入账号"
            clearable
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        <el-form-item prop="userPassword">
          <el-input
            v-model="form.userPassword"
            size="large"
            type="password"
            show-password
            placeholder="请输入密码"
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            size="large"
            class="admin-login-button"
            :loading="loading"
            @click="handleLogin"
          >
            {{ loading ? '登录中...' : '登录' }}
          </el-button>
        </el-form-item>
      </el-form>
      <div class="admin-login-footer">
        <router-link to="/home">返回用户端</router-link>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { adminLogin } from '../../api/admin'

const router = useRouter()
const formRef = ref()
const loading = ref(false)
const form = reactive({
  userAccount: '',
  userPassword: ''
})

const rules = {
  userAccount: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  userPassword: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      await adminLogin(form.userAccount, form.userPassword)
      ElMessage.success('登录成功')
      router.replace('/admin/dashboard')
    } catch (error) {
      ElMessage.error(error.message || '登录失败')
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.admin-login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #e8f1ff 0%, #f5f7fa 100%);
}

.admin-login-card {
  width: 400px;
  border-radius: 12px;
}

.admin-login-title {
  text-align: center;
  margin: 8px 0 4px;
  font-size: 22px;
  color: #1d2129;
}

.admin-login-subtitle {
  text-align: center;
  margin: 0 0 24px;
  font-size: 14px;
  color: #86909c;
}

.admin-login-button {
  width: 100%;
}

.admin-login-footer {
  text-align: center;
  font-size: 13px;
}

.admin-login-footer a {
  color: #409eff;
  text-decoration: none;
}
</style>
