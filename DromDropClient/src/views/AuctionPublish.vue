<template>
  <div class="auction-publish-page">
    <van-nav-bar
      title="发布拍卖"
      left-text="返回"
      left-arrow
      @click-left="goBack"
    />

    <div class="content">
      <van-form @submit="onSubmit">
        <van-cell-group inset>
          <van-field
            v-model="form.goodsName"
            label="商品名称"
            placeholder="请输入拍品名称"
            maxlength="100"
            :rules="[{ required: true, message: '请输入商品名称' }]"
          />

          <van-cell title="商品图片" />
          <div class="uploader-wrapper">
            <van-uploader
              v-model="fileList"
              :max-count="1"
              accept="image/*"
              capture="environment"
              :after-read="handleAfterRead"
              :before-delete="handleBeforeDelete"
            />
            <div class="uploader-tip">可拍照上传商品图片</div>
          </div>

          <van-field
            v-model="form.goodsDesc"
            label="商品描述"
            type="textarea"
            rows="3"
            autosize
            placeholder="请输入拍品描述（选填）"
            maxlength="1000"
          />

          <van-field
            v-model="form.startPrice"
            label="起拍价"
            type="number"
            placeholder="请输入起拍价"
            :rules="[{ required: true, message: '请输入起拍价' }]"
          >
            <template #extra><span>元</span></template>
          </van-field>

          <van-field
            v-model="form.minIncrement"
            label="最低加价"
            type="number"
            placeholder="请输入最低加价"
            :rules="[{ required: true, message: '请输入最低加价' }]"
          >
            <template #extra><span>元</span></template>
          </van-field>

          <van-field
            v-model="form.expectedPrice"
            label="预估价"
            type="number"
            placeholder="仅自己可见"
            :rules="[{ required: true, message: '请输入预估价' }]"
          >
            <template #extra><span>元</span></template>
          </van-field>

          <van-field label="截止时间">
            <template #input>
              <input
                v-model="form.endTime"
                type="datetime-local"
                class="datetime-input"
                :min="minDateTime"
              />
            </template>
          </van-field>
        </van-cell-group>

        <div class="rule-tip">
          预估价只有你自己可以看到；当最高出价达到预估价后，你可以选择提前截止拍卖。到达截止时间后，系统会自动为最高出价人生成待付款订单。
        </div>

        <div class="submit-btn">
          <van-button round block type="primary" native-type="submit" :loading="submitting">
            {{ submitting ? '发布中...' : '发布拍卖' }}
          </van-button>
        </div>
      </van-form>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'

const router = useRouter()

const form = reactive({
  goodsName: '',
  goodsDesc: '',
  startPrice: '',
  minIncrement: '',
  expectedPrice: '',
  endTime: ''
})
const fileList = ref([])
const goodsImg = ref('')
const submitting = ref(false)

const pad = (num) => String(num).padStart(2, '0')
const now = new Date()
const minDateTime = `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())}T${pad(now.getHours())}:${pad(now.getMinutes())}`

const goBack = () => {
  router.back()
}

const getErrorMessage = (data, fallback) => {
  if (data && data.description && data.description.trim() !== '') {
    return data.description
  }
  return (data && data.message) || fallback
}

const uploadFile = async (item) => {
  item.status = 'uploading'
  item.message = '上传中...'
  const formData = new FormData()
  formData.append('file', item.file)
  try {
    const response = await fetch('/auction/uploadImage', {
      method: 'POST',
      credentials: 'include',
      body: formData
    })
    const data = await response.json()
    if (data.code === 40100) {
      item.status = 'failed'
      item.message = '上传失败'
      showToast('请先登录')
      router.push('/login')
      return
    }
    if (data.code === 0 && data.data) {
      item.url = data.data
      item.status = 'done'
      item.message = ''
      goodsImg.value = data.data
    } else {
      item.status = 'failed'
      item.message = '上传失败'
      showToast(getErrorMessage(data, '图片上传失败'))
    }
  } catch (error) {
    console.error('图片上传失败:', error)
    item.status = 'failed'
    item.message = '上传失败'
    showToast('图片上传失败')
  }
}

const handleAfterRead = async (file) => {
  const items = Array.isArray(file) ? file : [file]
  for (const item of items) {
    await uploadFile(item)
  }
}

const handleBeforeDelete = () => {
  goodsImg.value = ''
  return true
}

const onSubmit = async () => {
  if (!goodsImg.value) {
    showToast('请上传商品图片')
    return
  }
  if (fileList.value.some((item) => item.status === 'uploading')) {
    showToast('图片正在上传，请稍候')
    return
  }
  if (!form.endTime) {
    showToast('请选择截止时间')
    return
  }
  const startPrice = parseFloat(form.startPrice)
  const minIncrement = parseFloat(form.minIncrement)
  const expectedPrice = parseFloat(form.expectedPrice)
  if (Number.isNaN(startPrice) || startPrice <= 0) {
    showToast('请输入正确的起拍价')
    return
  }
  if (Number.isNaN(minIncrement) || minIncrement <= 0) {
    showToast('请输入正确的最低价加价')
    return
  }
  if (Number.isNaN(expectedPrice) || expectedPrice <= 0) {
    showToast('请输入正确的预估价')
    return
  }
  if (expectedPrice < startPrice) {
    showToast('预估价不能低于起拍价')
    return
  }
  const endTime = form.endTime.length === 16 ? `${form.endTime.replace('T', ' ')}:00` : form.endTime.replace('T', ' ')
  if (new Date(endTime.replace(' ', 'T')) <= new Date()) {
    showToast('截止时间必须晚于当前时间')
    return
  }
  submitting.value = true
  try {
    const response = await fetch('/auction/add', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      credentials: 'include',
      body: JSON.stringify({
        goodsName: form.goodsName,
        goodsImg: goodsImg.value,
        goodsDesc: form.goodsDesc,
        startPrice,
        minIncrement,
        expectedPrice,
        endTime
      })
    })
    const data = await response.json()
    if (data.code === 40100) {
      showToast('请先登录')
      router.push('/login')
      return
    }
    if (data.code === 0) {
      showToast('发布成功')
      router.replace('/auction-list')
    } else {
      showToast(getErrorMessage(data, '发布失败'))
    }
  } catch (error) {
    console.error('发布拍卖失败:', error)
    showToast('发布失败，请重试')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  try {
    const user = JSON.parse(localStorage.getItem('user') || 'null')
    if (!user || user.userRole !== 2) {
      showToast('只有商家可以发布拍卖')
      router.back()
    }
  } catch (error) {
    router.back()
  }
})
</script>

<style scoped>
.auction-publish-page {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.content {
  padding: 16px 0 40px;
}

.uploader-wrapper {
  background-color: #fff;
  padding: 12px 16px;
}

.uploader-tip {
  margin-top: 8px;
  font-size: 12px;
  color: #86909c;
}

.datetime-input {
  width: 100%;
  border: none;
  background: transparent;
  font-size: 14px;
  color: #1d2129;
  outline: none;
}

.rule-tip {
  margin: 16px;
  padding: 12px;
  background-color: #fff7ed;
  color: #ff976a;
  font-size: 12px;
  line-height: 1.6;
  border-radius: 8px;
}

.submit-btn {
  margin: 24px 16px 0;
}
</style>
