<template>
  <div class="merchant-application" v-if="canApply">
    <van-nav-bar title="商家申请" left-text="返回" left-arrow @click-left="goBack" />
    
    <div class="content">
      <!-- 申请记录列表 -->
      <div class="application-list" v-if="applications.length > 0">
        <div class="section-title">申请记录</div>
        
        <div class="application-item" v-for="application in applications" :key="application.id">
          <div class="application-info">
            <div class="status" :class="getStatusClass(application.status)">
              {{ application.status }}
            </div>
            <div class="time-info">
              <div class="apply-time">申请时间: {{ formatTime(application.applyTime) }}</div>
              <div class="handle-time" v-if="application.handleTime && application.status !== '已取消'">
                处理时间: {{ formatTime(application.handleTime) }}
              </div>
            </div>
          </div>
          
          <!-- 取消按钮（仅待处理状态显示） -->
          <van-button 
            v-if="application.status === '待处理'" 
            round 
            size="small" 
            type="default" 
            class="cancel-btn"
            @click="showCancelConfirm(application.id)"
          >
            取消申请
          </van-button>
        </div>
      </div>
      
      <!-- 空状态 -->
      <div class="empty-state" v-else>
        <van-empty description="暂无申请记录">
          <van-button round type="primary" @click="showApplyDialog">立即申请</van-button>
        </van-empty>
      </div>
      
      <!-- 底部申请按钮 -->
      <div class="action-container" v-if="applications.length > 0">
        <van-button 
          round 
          block 
          type="primary" 
          class="apply-btn"
          @click="showApplyDialog"
          :disabled="hasPendingApplication || hasApprovedApplication"
        >
          {{ hasPendingApplication ? '已有待处理申请' : hasApprovedApplication ? '申请已通过' : '申请成为商家' }}
        </van-button>
      </div>
    </div>
    
    <!-- 申请确认对话框 -->
    <van-dialog 
      v-model:show="showApplyConfirm" 
      title="确认申请" 
      show-cancel-button
      @confirm="submitApplication"
    >
      <div class="dialog-content">
        <p>确定要提交商家申请吗？</p>
        <p class="tip">申请提交后，管理员将在1-3个工作日内处理</p>
      </div>
    </van-dialog>
    
    <!-- 取消申请确认对话框 -->
    <van-dialog 
      v-model:show="showCancelConfirmDialog" 
      title="确认取消" 
      show-cancel-button
      @confirm="cancelApplication"
    >
      <div class="dialog-content">
        <p>确定要取消这个申请吗？</p>
      </div>
    </van-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import { useRouter } from 'vue-router';
import { showToast, showConfirmDialog } from 'vant';
import { getErrorMessage } from '../utils/error'

const router = useRouter();

// 响应式数据
const canApply = ref(false);
const applications = ref([]);
const showApplyConfirm = ref(false);
const showCancelConfirmDialog = ref(false);
const cancelApplicationId = ref(null);

// 计算属性
const hasPendingApplication = computed(() => {
  return applications.value.some(app => app.status === '待处理');
});

const hasApprovedApplication = computed(() => {
  return applications.value.some(app => app.status === '申请通过');
});

// 返回上一页
const goBack = () => {
  router.back();
};

// 获取状态对应的CSS类
const getStatusClass = (status) => {
  const statusMap = {
    '待处理': 'pending',
    '申请通过': 'approved',
    '申请驳回': 'rejected',
    '已取消': 'cancelled'
  };
  return statusMap[status] || '';
};

// 格式化时间
const formatTime = (timeString) => {
  if (!timeString) return '';
  const date = new Date(timeString);
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  });
};

// 显示申请对话框
const showApplyDialog = () => {
  if (hasPendingApplication.value) {
    showToast('您已有待处理的申请，请等待处理结果');
    return;
  }
  if (hasApprovedApplication.value) {
    showToast('您已有通过的申请，无需再次申请');
    return;
  }
  showApplyConfirm.value = true;
};

// 显示取消确认对话框
const showCancelConfirm = (applicationId) => {
  cancelApplicationId.value = applicationId;
  showCancelConfirmDialog.value = true;
};

// 提交商家申请
const submitApplication = async () => {
  try {
    const response = await fetch('/application/merchantsAdd', {
      method: 'POST',
      credentials: 'include'
    });
    
    const data = await response.json();
    
    if (data.code === 0) {
      showToast('申请提交成功');
      // 重新加载申请记录
      loadApplications();
    } else if (data.code === 40100) {
      showToast('请先登录');
      router.push('/login');
    } else {
      showToast(getErrorMessage(data, '申请失败'));
    }
  } catch (error) {
    console.error('申请失败:', error);
    showToast('申请失败，请重试');
  }
};

// 取消申请
const cancelApplication = async () => {
  if (!cancelApplicationId.value) return;
  
  try {
    const response = await fetch(`/application/merchantsCancel?id=${cancelApplicationId.value}`, {
      method: 'GET',
      credentials: 'include'
    });
    
    const data = await response.json();
    
    if (data.code === 0) {
      showToast('取消成功');
      // 重新加载申请记录
      loadApplications();
    } else if (data.code === 40100) {
      showToast('请先登录');
      router.push('/login');
    } else {
      showToast(getErrorMessage(data, '取消失败'));
    }
  } catch (error) {
    console.error('取消失败:', error);
    showToast('取消失败，请重试');
  }
};

// 加载申请记录
const loadApplications = async () => {
  try {
    const response = await fetch('/application/merchantsSearch', {
      method: 'GET',
      credentials: 'include'
    });
    
    const data = await response.json();
    
    if (data.code === 0) {
      applications.value = data.data || [];
    } else if (data.code === 40100) {
      showToast('请先登录');
      router.push('/login');
    } else {
      showToast(getErrorMessage(data, '加载申请记录失败'));
    }
  } catch (error) {
    console.error('加载申请记录失败:', error);
    showToast('加载申请记录失败，请重试');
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
};

const checkUserRoleAndLoad = async () => {
  try {
    const response = await fetch('/user/current', {
      method: 'GET',
      credentials: 'include'
    });
    const data = await response.json();
    if (checkAuthError(data)) return;

    if (data.code === 0 && data.data) {
      localStorage.setItem('user', JSON.stringify(data.data));
      if (data.data.userRole === 2) {
        showToast('您已是商家');
        router.replace('/profile');
        return;
      }
      canApply.value = true;
      loadApplications();
    } else {
      router.replace('/login');
    }
  } catch (error) {
    console.error('获取用户信息失败:', error);
    const storedUser = localStorage.getItem('user');
    if (storedUser) {
      try {
        const parsedUser = JSON.parse(storedUser);
        if (parsedUser && parsedUser.userRole === 2) {
          showToast('您已是商家');
          router.replace('/profile');
          return;
        }
      } catch (e) {
        // ignore parse error
      }
      canApply.value = true;
      loadApplications();
    } else {
      router.replace('/login');
    }
  }
};

onMounted(() => {
  checkUserRoleAndLoad();
});
</script>

<style scoped>
.merchant-application {
  min-height: 100vh;
  background-color: #f7f8fa;
}

.content {
  padding: 16px;
}

.section-title {
  font-size: 16px;
  font-weight: 500;
  color: #1d2129;
  margin-bottom: 12px;
}

.application-list {
  margin-bottom: 20px;
}

.application-item {
  background-color: #fff;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 12px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
}

.application-info {
  flex: 1;
}

.status {
  font-size: 14px;
  font-weight: 500;
  margin-bottom: 8px;
  padding: 4px 8px;
  border-radius: 4px;
  display: inline-block;
}

.status.pending {
  background-color: #e8f4fd;
  color: #1890ff;
}

.status.approved {
  background-color: #f6ffed;
  color: #52c41a;
}

.status.rejected {
  background-color: #fff2f0;
  color: #ff4d4f;
}

.status.cancelled {
  background-color: #f5f5f5;
  color: #8c8c8c;
}

.time-info {
  font-size: 12px;
  color: #86909c;
}

.apply-time {
  margin-bottom: 4px;
}

.cancel-btn {
  margin-left: 12px;
  color: #ff4d4f;
  border-color: #ff4d4f;
}

.empty-state {
  margin-top: 60px;
}

.action-container {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 16px;
  background-color: #fff;
  border-top: 1px solid #f0f0f0;
}

.apply-btn {
  height: 48px;
  font-size: 16px;
  font-weight: 500;
}

.apply-btn:disabled {
  background-color: #f5f5f5;
  color: #8c8c8c;
  border-color: #d9d9d9;
}

.dialog-content {
  padding: 16px 0;
  text-align: center;
}

.dialog-content .tip {
  font-size: 12px;
  color: #86909c;
  margin-top: 8px;
}
</style>