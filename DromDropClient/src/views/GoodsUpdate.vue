<template>
  <div class="goods-update">
    <van-nav-bar 
      title="修改商品" 
      left-text="返回" 
      left-arrow 
      @click-left="goBack" 
    />
    
    <!-- 操作模式提示 -->
    <div class="mode-info" v-if="mode === 'newDate'">
      <van-tag color="warning">上新日期模式</van-tag>
      <span class="mode-desc">此模式下仅可更新生产日期、库存、保质天数等信息</span>
    </div>
    
    <div class="form-content">
      <van-form @submit="onSubmit">
        <!-- 商品名称 -->
        <van-cell-group>
          <van-field
            v-model="form.goodsName"
            label="商品名称"
            placeholder="请输入商品名称"
            :rules="[{ required: true, message: '请输入商品名称' }]"
            disabled
          />
        </van-cell-group>
        
        <!-- 商品图片 -->
        <van-cell-group>
          <van-cell title="商品图片" />
          <div class="image-display" v-if="form.goodsImg">
            <img :src="$img(form.goodsImg)" alt="商品图片" class="current-image" />
            <span class="image-hint">商品图片暂不支持修改</span>
          </div>
        </van-cell-group>
        
        <!-- 商品价格 -->
        <van-cell-group>
          <van-field
            v-model="form.goodsPrice"
            label="商品价格"
            type="number"
            placeholder="请输入商品价格"
            :rules="[{ required: true, message: '请输入商品价格' }]"
            disabled
          >
            <template #extra>
              <span>元</span>
            </template>
          </van-field>
        </van-cell-group>
        
        <!-- 库存数量 -->
        <van-cell-group>
          <van-field
            v-model="form.remainNum"
            label="库存数量"
            type="number"
            placeholder="请输入库存数量"
            :rules="[{ required: true, message: '请输入库存数量' }]"
          >
            <template #extra>
              <span>件</span>
            </template>
          </van-field>
        </van-cell-group>
        
        <!-- 是否有生产日期和保质期 -->
        <van-cell-group>
          <van-cell center title="有生产日期和保质期" label="服饰等商品可关闭">
            <template #right-icon>
              <van-checkbox v-model="form.hasExpiry" shape="square" />
            </template>
          </van-cell>
        </van-cell-group>

        <!-- 生产日期 -->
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

        <!-- 保质天数 -->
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
        
        <!-- 商品描述 -->
        <van-cell-group>
          <van-field
            v-model="form.goodsDesc"
            label="商品描述"
            type="textarea"
            placeholder="请输入商品描述"
            rows="3"
            autosize
          />
        </van-cell-group>

        <!-- 换物备注 -->
        <van-cell-group>
          <van-field
            v-model="form.exchangeNote"
            label="换物备注"
            placeholder="如：可用XXX交换（选填）"
            maxlength="500"
          />
        </van-cell-group>
        
        <!-- 商品状态 -->
        <van-cell-group>
          <van-field
            v-model="statusText"
            is-link
            readonly
            label="商品状态"
            placeholder="请选择商品状态"
            @click="handleStatusFieldClick"
          />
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
    
    <!-- 状态选择器 -->
    <van-popup 
      v-model:show="showStatusPicker" 
      position="bottom"
      :style="{ height: '30%' }"
      round
      teleport="body"
    >
      <van-picker
        :columns="statusOptions"
        @confirm="onStatusConfirm"
        @cancel="showStatusPicker = false"
        show-toolbar
        title="选择商品状态"
      />
    </van-popup>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { showToast } from 'vant'
import { getErrorMessage } from '../utils/error'

const router = useRouter()
const route = useRoute()

// 获取URL参数
const goodsId = computed(() => route.query.goodsId)
const mode = computed(() => route.query.mode) // 'newDate' 表示上新日期模式

// 表单数据
const form = ref({
  id: '',
  goodsName: '',
  goodsImg: '',
  goodsPrice: '',
  remainNum: '',
  goodsTime: '',
  goodsShelf: 1,
  goodsDesc: '',
  exchangeNote: '',
  hasExpiry: true,
  status: '0' // 0:正常 1:已下架
})

// 是否显示日期选择器
const showDatePicker = ref(false)
// 是否显示状态选择器
const showStatusPicker = ref(false)
// 提交状态
const submitting = ref(false)

// 状态选项
const statusOptions = ref([
  { text: '正常', value: '0' },
  { text: '已下架', value: '1' }
])

// 计算当前状态文本
const statusText = computed(() => {
  const option = statusOptions.value.find(item => item.value === form.value.status)
  return option ? option.text : ''
})

// 是否可以编辑商品名称（上新日期模式下可能不允许编辑）
const canEditName = computed(() => mode.value !== 'newDate')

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

// 获取商品详情
const getGoodsDetail = async () => {
  if (!goodsId.value) {
    showToast('商品ID不存在')
    router.back()
    return
  }
  
  submitting.value = true
  
  try {
    const response = await fetch(`/goods/detail?id=${goodsId.value}`, {
      method: 'GET',
      credentials: 'include'
    })
    
    const data = await response.json()
    
    if (checkAuthError(data)) return
    
    if (data.code === 0) {
      const goods = data.data
      form.value = {
        id: goods.id,
        goodsName: goods.goodsName || '',
        goodsImg: goods.goodsImg || '',
        goodsPrice: goods.goodsPrice || '',
        remainNum: goods.remainNum || '',
        goodsTime: formatDate(goods.goodsTime),
        goodsShelf: goods.goodsShelf !== null && goods.goodsShelf !== undefined ? goods.goodsShelf : 1,
        goodsDesc: goods.goodsDesc || '',
        exchangeNote: goods.exchangeNote || '',
        hasExpiry: Boolean(goods.goodsTime) || (goods.goodsShelf !== null && goods.goodsShelf !== undefined),
        status: goods.status !== undefined ? goods.status.toString() : '0'
      }
    } else {
      showToast(getErrorMessage(data, '获取商品详情失败'))
      router.back()
    }
  } catch (error) {
    console.error('获取商品详情失败:', error)
    showToast('获取商品详情失败')
    router.back()
  } finally {
    submitting.value = false
  }
}

// 格式化日期为YYYY-MM-DD
const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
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

// 处理状态字段点击
const handleStatusFieldClick = () => {
  showStatusPicker.value = true
}

// 状态选择确认
const onStatusConfirm = (value) => {
  if (value && value.selectedOptions && value.selectedOptions.length > 0) {
    form.value.status = value.selectedOptions[0].value
  }
  showStatusPicker.value = false
}

// 表单提交
const onSubmit = async () => {
  submitting.value = true
  
  try {
    // 准备提交数据，不包含商品名称和价格（这两个字段不可修改）
    const requestData = {
      id: parseInt(form.value.id),
      goodsTime: form.value.hasExpiry ? form.value.goodsTime : null,
      remainNum: parseInt(form.value.remainNum),
      goodsShelf: form.value.hasExpiry ? parseInt(form.value.goodsShelf) : null,
      goodsDesc: form.value.goodsDesc,
      exchangeNote: form.value.exchangeNote,
      hasExpiry: form.value.hasExpiry,
      status: parseInt(form.value.status)
    }
    
    console.log('提交修改商品数据:', requestData)
    
    // 提交修改请求
    const response = await fetch('/goods/update', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      credentials: 'include',
      body: JSON.stringify(requestData)
    })
    
    const data = await response.json()
    console.log('修改商品响应:', data)
    
    if (checkAuthError(data)) {
      submitting.value = false
      return
    }
    
    if (data.code === 0) {
      showToast('商品修改成功')
      // 返回我的商品页面
      router.push('/my-goods')
    } else {
      // 优先显示description，如果为空则显示message
      const errorMsg = data.description && data.description.trim() !== '' ? data.description : data.message
      showToast(errorMsg || '商品修改失败')
    }
  } catch (error) {
    console.error('提交失败:', error)
    showToast('提交失败')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  // 获取商品详情
  getGoodsDetail()
})
</script>

<style scoped>
.goods-update {
  min-height: 100vh;
  background-color: #f7f8fa;
}

/* 模式信息提示 */
.mode-info {
  background-color: #fff;
  padding: 12px 16px;
  display: flex;
  align-items: center;
  gap: 8px;
  border-bottom: 1px solid #f2f3f5;
}

.mode-desc {
  font-size: 14px;
  color: #86909c;
  flex: 1;
}

.form-content {
  padding: 16px;
}

.image-display {
  padding: 16px;
  background-color: #fff;
  text-align: center;
  transition: all 0.2s ease;
}

.current-image {
  width: 120px;
  height: 120px;
  object-fit: cover;
  border-radius: 8px;
  margin-bottom: 8px;
}

.image-hint {
  font-size: 12px;
  color: #86909c;
}

/* 确保van-popup能正确显示 */
:deep(.van-popup) {
  z-index: 2000 !important;
}

:deep(.van-picker) {
  z-index: 2001 !important;
}

/* 表单加载状态 */
:deep(.van-field__control[disabled]) {
  background-color: #f5f5f5;
  color: #86909c;
}

/* 按钮样式优化 */
:deep(.van-button--primary) {
  transition: all 0.2s ease;
}

:deep(.van-button--primary:active) {
  transform: scale(0.98);
}
</style>