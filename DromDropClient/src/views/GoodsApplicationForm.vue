<template>
  <div class="goods-application-form">
    <van-nav-bar 
      title="商品申请" 
      left-text="返回" 
      left-arrow 
      @click-left="goBack" 
    />
    
    <div class="form-content">
      <van-form @submit="onSubmit">
        <!-- 商品名称 -->
        <van-cell-group>
          <van-field
            v-model="form.goodsName"
            label="商品名称"
            placeholder="请输入商品名称"
            :rules="[{ required: true, message: '请输入商品名称' }]"
          />
        </van-cell-group>
        
        <!-- 商品图片上传 -->
        <van-cell-group>
          <van-cell title="商品图片" />
          <div class="image-upload">
            <van-uploader
              v-model="fileList"
              :max-count="1"
              :before-read="beforeRead"
              accept="image/*"
            >
              <div class="upload-area">
                <van-icon name="photograph" size="24" />
                <span>点击选择商品图片</span>
              </div>
            </van-uploader>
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
          >
            <template #extra>
              <span>元</span>
            </template>
          </van-field>
        </van-cell-group>
        
        <!-- 库存数量 -->
        <van-cell-group>
          <van-field
            v-model="form.goodsNum"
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
        
        <!-- 商品分类 -->
        <van-cell-group>
          <van-field
            v-model="selectedClassName"
            is-link
            readonly
            label="商品分类"
            placeholder="请选择商品分类"
            @click="handleClassFieldClick"
            :rules="[{ required: true, message: '请选择商品分类' }]"
          />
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
        
        <!-- 提交按钮 -->
        <div style="margin: 16px;">
          <van-button round block type="primary" native-type="submit" :loading="submitting">
            {{ submitting ? '提交中...' : '提交申请' }}
          </van-button>
        </div>
      </van-form>
    </div>
    
    <!-- 商品分类选择器 -->
    <van-popup 
      v-model:show="showClassPicker" 
      position="bottom"
      :style="{ height: '40%' }"
      round
      teleport="body"
    >
      <van-picker
        :columns="goodsClasses"
        @confirm="onClassConfirm"
        @cancel="showClassPicker = false"
        :columns-field-names="{ text: 'name', value: 'id' }"
        show-toolbar
        title="选择商品分类"
      />
    </van-popup>
    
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
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { showToast, showConfirmDialog, Popup, Picker, DatePicker } from 'vant'
import { getErrorMessage } from '../utils/error'

const router = useRouter()

// 表单数据
const form = ref({
  goodsName: '',
  goodsImg: '',
  goodsPrice: '',
  goodsNum: '',
  goodsTime: '',
  goodsShelf: 1,
  goodsDesc: '',
  exchangeNote: '',
  hasExpiry: true,
  goodsClass: ''
})

// 文件列表
const fileList = ref([])
// 商品分类列表
const goodsClasses = ref([])
// 是否显示分类选择器
const showClassPicker = ref(false)
// 是否显示日期选择器
const showDatePicker = ref(false)
// 提交状态
const submitting = ref(false)

// 选中的分类名称
const selectedClassName = computed(() => {
  if (!form.value.goodsClass) return ''
  const selectedClass = goodsClasses.value.find(item => item.id === parseInt(form.value.goodsClass))
  return selectedClass ? selectedClass.name : ''
})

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

// 获取商品分类列表
const getGoodsClasses = async () => {
  try {
    console.log('开始获取商品分类列表...')
    const response = await fetch('/goods/allClass', {
      method: 'GET',
      credentials: 'include'
    })
    console.log('API响应状态:', response.status)
    const data = await response.json()
    console.log('API返回数据:', data)
    
    if (checkAuthError(data)) return
    
    if (data.code === 0) {
      goodsClasses.value = data.data.map(item => ({
        ...item,
        name: item.name
      }))
      console.log('商品分类列表设置成功:', goodsClasses.value)
    } else {
      console.error('获取商品分类失败:', getErrorMessage(data, '获取商品分类失败'))
      showToast(getErrorMessage(data, '获取商品分类失败'))
    }
  } catch (error) {
    console.error('获取商品分类失败:', error)
    showToast('获取商品分类失败')
  }
}

// 文件上传前验证
const beforeRead = (file) => {
  if (!file.type.startsWith('image/')) {
    showToast('请上传图片文件')
    return false
  }
  if (file.size > 5 * 1024 * 1024) {
    showToast('图片大小不能超过5MB')
    return false
  }
  return true
}



// 处理商品分类字段点击
const handleClassFieldClick = () => {
  console.log('点击商品分类字段')
  console.log('商品分类列表:', goodsClasses.value)
  console.log('showClassPicker当前值:', showClassPicker.value)
  showClassPicker.value = true
  console.log('showClassPicker设置后值:', showClassPicker.value)
}

// 商品分类确认
const onClassConfirm = (value, index) => {
  console.log('选中的分类对象:', value)
  if (value && value.selectedOptions && value.selectedOptions.length > 0) {
    form.value.goodsClass = value.selectedOptions[0].id
    console.log('设置商品分类ID:', form.value.goodsClass)
    console.log('选中的分类名称:', value.selectedOptions[0].name)
  }
  showClassPicker.value = false
}

// 处理日期字段点击
const handleDateFieldClick = () => {
  console.log('点击生产日期字段')
  console.log('showDatePicker当前值:', showDatePicker.value)
  showDatePicker.value = true
  console.log('showDatePicker设置后值:', showDatePicker.value)
}

// 日期选择确认
const onDateConfirm = (value) => {
  console.log('选中的日期:', value)
  // 格式化日期为 YYYY-MM-DD
  let year, month, day;
  
  try {
    // 处理Vant DatePicker返回的格式 {selectedValues: Array(3), ...}
    if (value && typeof value === 'object' && Array.isArray(value.selectedValues)) {
      // selectedValues通常包含[年, 月, 日]数组
      if (value.selectedValues.length >= 3) {
        year = value.selectedValues[0];
        month = String(value.selectedValues[1]).padStart(2, '0');
        day = String(value.selectedValues[2]).padStart(2, '0');
      } else {
        throw new Error('selectedValues数组长度不足');
      }
    }
    // 检查value是否是包含year、month、day属性的对象
    else if (value && typeof value === 'object' && value.year !== undefined) {
      year = value.year;
      month = String(value.month).padStart(2, '0');
      day = String(value.day).padStart(2, '0');
    }
    // 检查value是否已经是Date对象
    else if (value instanceof Date) {
      year = value.getFullYear();
      month = String(value.getMonth() + 1).padStart(2, '0');
      day = String(value.getDate()).padStart(2, '0');
    }
    // 尝试作为时间戳或日期字符串处理
    else {
      const date = new Date(value);
      if (!isNaN(date.getTime())) {
        year = date.getFullYear();
        month = String(date.getMonth() + 1).padStart(2, '0');
        day = String(date.getDate()).padStart(2, '0');
      } else {
        throw new Error('无法解析为有效日期');
      }
    }
    
    // 确保所有值都已正确获取
    if (year !== undefined && month !== undefined && day !== undefined) {
      form.value.goodsTime = `${year}-${month}-${day}`;
      console.log('设置生产日期:', form.value.goodsTime);
    } else {
      throw new Error('日期组件缺失必要值');
    }
  } catch (error) {
    console.error('日期处理错误:', error.message, '，原始值:', value);
    // 如果出错，使用当前日期作为默认值
    const defaultDate = new Date();
    year = defaultDate.getFullYear();
    month = String(defaultDate.getMonth() + 1).padStart(2, '0');
    day = String(defaultDate.getDate()).padStart(2, '0');
    form.value.goodsTime = `${year}-${month}-${day}`;
    console.log('使用默认日期:', form.value.goodsTime);
  }
  
  showDatePicker.value = false;
}

// 表单提交
const onSubmit = async () => {
  if (fileList.value.length === 0) {
    showToast('请选择商品图片')
    return
  }
  
  submitting.value = true
  
  try {
    // 先提交商品申请
    const requestData = {
      goodsName: form.value.goodsName,
      goodsImg: fileList.value.length > 0 ? fileList.value[0].file.name : '', // 传递商品图片的名称
      goodsPrice: parseFloat(form.value.goodsPrice),
      goodsNum: parseInt(form.value.goodsNum),
      goodsTime: form.value.hasExpiry ? form.value.goodsTime : null,
      goodsShelf: form.value.hasExpiry ? form.value.goodsShelf : null,
      goodsDesc: form.value.goodsDesc,
      exchangeNote: form.value.exchangeNote || null,
      hasExpiry: form.value.hasExpiry,
      goodsClass: parseInt(form.value.goodsClass)
    }
    
    console.log('提交商品申请数据:', requestData)
    
    // 先提交商品申请
    const goodsResponse = await fetch('/application/goodsAdd', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      credentials: 'include',
      body: JSON.stringify(requestData)
    })
    
    const goodsData = await goodsResponse.json()
    console.log('商品申请响应:', goodsData)
    
    if (checkAuthError(goodsData)) {
      submitting.value = false
      return
    }
    
    if (goodsData.code === 0) {
      console.log('商品申请提交成功，开始上传图片')
      
      // 商品申请成功后上传图片
      const imageUploadResult = await submitImageUpload()
      
      if (!imageUploadResult.success) {
        showToast('商品申请成功，但图片上传失败')
        submitting.value = false
        return
      }
      
      console.log('图片上传成功，文件名:', imageUploadResult.fileName)
      
      // 更新商品图片信息（如果需要）
      // 这里可以根据后端需求决定是否需要更新商品图片信息
      
      showToast('商品申请提交成功')
      // 返回商品申请列表页面
      router.push('/goods-application')
    } else {
      showToast(getErrorMessage(goodsData, '商品申请提交失败'))
    }
    
  } catch (error) {
    console.error('提交失败:', error)
    showToast('提交失败')
  } finally {
    submitting.value = false
  }
}

// 提交图片上传请求
const submitImageUpload = async () => {
  if (fileList.value.length === 0) {
    return { success: false, fileName: '' }
  }
  
  try {
    const file = fileList.value[0]
    const formData = new FormData()
    formData.append('file', file.file)
    
    const response = await fetch('/application/goodsAddImg', {
      method: 'POST',
      credentials: 'include',
      body: formData
    })
    
    const data = await response.json()
    
    if (data.code === 0) {
      // 假设后端返回图片名称，如果没有则使用原文件名
      const fileName = data.data || file.file.name
      return { success: true, fileName: fileName }
    } else {
      console.warn('图片上传失败:', getErrorMessage(data, '图片上传失败'))
      return { success: false, fileName: '' }
    }
  } catch (error) {
    console.error('图片上传失败:', error)
    return { success: false, fileName: '' }
  }
}

onMounted(() => {
  getGoodsClasses()
})
</script>

<style scoped>
.goods-application-form {
  min-height: 100vh;
  background-color: #f7f8fa;
}

.form-content {
  padding: 16px;
}

.image-upload {
  padding: 16px;
  background-color: #fff;
}

.upload-area {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 120px;
  border: 1px dashed #dcdee0;
  border-radius: 8px;
  color: #969799;
  gap: 8px;
}

.upload-area:active {
  background-color: #f2f3f5;
}

/* 确保van-popup能正确显示 */
:deep(.van-popup) {
  z-index: 2000 !important;
}

:deep(.van-picker) {
  z-index: 2001 !important;
}
</style>