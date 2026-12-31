<template>
  <div class="goods-update-time">
    <van-nav-bar 
      title="修改商品日期" 
      left-text="返回" 
      left-arrow 
      @click-left="goBack" 
    />
    
    <div class="form-content">
      <van-form @submit="onSubmit">
        <!-- 是否有生产日期和保质期 -->
        <van-cell-group>
          <van-cell center title="有生产日期和保质期" label="服饰等商品可关闭">
            <template #right-icon>
              <van-checkbox v-model="form.hasExpiry" shape="square" />
            </template>
          </van-cell>
        </van-cell-group>

        <!-- 可编辑的生产日期 -->
        <van-cell-group v-if="form.hasExpiry">
          <van-field
            v-model="form.goodsTime"
            is-link
            readonly
            label="生产日期"
            placeholder="请选择生产日期"
            @click="handleDateFieldClick"
            :rules="[{ required: true, message: '请选择生产日期' }]"
          />
        </van-cell-group>

        <!-- 可编辑的保质天数 -->
        <van-cell-group v-if="form.hasExpiry">
          <van-field
            v-model="form.goodsShelf"
            label="保质天数"
            type="number"
            placeholder="请输入保质天数"
            :rules="[{ required: true, message: '请输入保质天数' }]"
          >
            <template #extra>
              <span>天</span>
            </template>
          </van-field>
        </van-cell-group>
        
        <!-- 提交按钮 -->
        <div style="margin: 16px;">
          <van-button round block type="primary" native-type="submit" :loading="submitting">
            {{ submitting ? '提交中...' : '保存修改' }}
          </van-button>
        </div>
      </van-form>
    </div>
    
    <!-- 日期选择器 -->
    <van-popup 
      v-model:show="showDatePicker" 
      position="bottom"
      :style="{ height: '40%' }"
      round
      teleport="body"
    >
      <van-date-picker
        type="date"
        title="选择生产日期"
        :min-date="new Date(2020, 0, 1)"
        :max-date="new Date(2030, 11, 31)"
        @confirm="onDateConfirm"
        @cancel="showDatePicker = false"
      />
    </van-popup>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { showToast } from 'vant'

const router = useRouter()
const route = useRoute()

// 获取URL参数
const goodsId = computed(() => route.query.goodsId)

// 表单数据
const form = ref({
  id: '',
  goodsTime: '',
  goodsShelf: 1,
  hasExpiry: true
})

// 是否显示日期选择器
const showDatePicker = ref(false)
// 提交状态
const submitting = ref(false)

// 返回上一页
const goBack = () => {
  router.back()
}

// 检查40100错误并跳转登录页
const checkAuthError = (data) => {
  if (data.code === 40100) {
    showToast('请先登录')
    router.push('/login')
    return true
  }
  return false
}

// 处理日期字段点击
const handleDateFieldClick = () => {
  showDatePicker.value = true
}

// 日期选择确认
const onDateConfirm = (value) => {
  try {
    let year, month, day;
    
    // 处理Vant DatePicker返回的格式
    if (value && typeof value === 'object' && Array.isArray(value.selectedValues)) {
      if (value.selectedValues.length >= 3) {
        year = value.selectedValues[0];
        month = String(value.selectedValues[1]).padStart(2, '0');
        day = String(value.selectedValues[2]).padStart(2, '0');
      }
    }
    else if (value && typeof value === 'object' && value.year !== undefined) {
      year = value.year;
      month = String(value.month).padStart(2, '0');
      day = String(value.day).padStart(2, '0');
    }
    else if (value instanceof Date) {
      year = value.getFullYear();
      month = String(value.getMonth() + 1).padStart(2, '0');
      day = String(value.getDate()).padStart(2, '0');
    }
    else {
      const date = new Date(value);
      if (!isNaN(date.getTime())) {
        year = date.getFullYear();
        month = String(date.getMonth() + 1).padStart(2, '0');
        day = String(date.getDate()).padStart(2, '0');
      }
    }
    
    if (year !== undefined && month !== undefined && day !== undefined) {
      form.value.goodsTime = `${year}-${month}-${day}`;
    }
  } catch (error) {
    console.error('日期处理错误:', error);
  }
  
  showDatePicker.value = false;
}

// 表单提交
const onSubmit = async () => {
  submitting.value = true
  
  try {
    // 准备提交数据，只包含必要的字段
    const requestData = {
      id: parseInt(form.value.id),
      hasExpiry: form.value.hasExpiry,
      goodsTime: form.value.hasExpiry ? form.value.goodsTime : null,
      goodsShelf: form.value.hasExpiry ? parseInt(form.value.goodsShelf) : null
    }
    
    console.log('提交修改日期数据:', requestData)
    
    // 提交修改请求
    const response = await fetch('/goods/updateTime', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      credentials: 'include',
      body: JSON.stringify(requestData)
    })
    
    const data = await response.json()
    console.log('修改日期响应:', data)
    
    if (checkAuthError(data)) {
      submitting.value = false
      return
    }
    
    if (data.code === 0) {
      showToast('商品日期修改成功')
      // 返回我的商品页面
      router.push('/my-goods')
    } else {
      // 优先显示description，如果为空则显示message
      const errorMsg = data.description && data.description.trim() !== '' ? data.description : data.message
      showToast(errorMsg || '商品日期修改失败')
    }
  } catch (error) {
    console.error('提交失败:', error)
    showToast('提交失败')
  } finally {
    submitting.value = false
  }
}

// 监听路由参数变化，设置商品ID
watch(() => route.query.goodsId, (newGoodsId) => {
  if (newGoodsId) {
    form.value.id = newGoodsId
  } else {
    showToast('商品ID不存在')
    router.back()
  }
}, { immediate: true })
</script>

<style scoped>
.goods-update-time {
  min-height: 100vh;
  background-color: #f7f8fa;
  display: flex;
  flex-direction: column;
}

.form-content {
  padding: 16px;
  flex: 1;
}

/* 页面标题样式 */
.page-title {
  font-size: 14px;
  color: #86909c;
  margin-bottom: 16px;
  padding: 0 16px;
}

/* 单元格组样式 */
:deep(.van-cell-group) {
  margin-bottom: 16px;
  background-color: #fff;
  border-radius: 8px;
  overflow: hidden;
}

/* 确保van-popup能正确显示 */
:deep(.van-popup) {
  z-index: 2000 !important;
}

:deep(.van-picker) {
  z-index: 2001 !important;
}

/* 表单字段样式 */
:deep(.van-field) {
  padding: 12px 16px;
  border-bottom: 1px solid #f2f3f5;
}

:deep(.van-field:last-child) {
  border-bottom: none;
}

/* 表单禁用状态样式优化 */
:deep(.van-field__control[disabled]) {
  background-color: #f5f5f5;
  color: #86909c;
  border-radius: 4px;
}

/* 按钮样式优化 */
:deep(.van-button--primary) {
  background-color: #1989fa;
  border-color: #1989fa;
  font-size: 16px;
  height: 48px;
  line-height: 48px;
  transition: all 0.2s ease;
}

:deep(.van-button--primary:active) {
  background-color: #096dd9;
  border-color: #096dd9;
  transform: scale(0.98);
}

/* 表单提示信息样式 */
:deep(.van-field__label) {
  font-weight: 500;
  color: #1d2129;
}

/* 表单错误提示样式 */
:deep(.van-field__error-message) {
  color: #ee0a24;
  font-size: 12px;
  margin-top: 4px;
}

/* 日期选择器样式 */
:deep(.van-date-picker__title) {
  font-weight: 600;
  color: #1d2129;
}

:deep(.van-date-picker__confirm) {
  color: #1989fa;
  font-weight: 500;
}

/* 加载状态优化 */
.loading-container {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 40px 0;
}

/* 响应式调整 */
@media (min-width: 768px) {
  .goods-update-time {
    max-width: 768px;
    margin: 0 auto;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  }
}
</style>