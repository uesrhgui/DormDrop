<template>
  <div class="lost-found-publish">
    <van-nav-bar
      :title="postType === 'lost' ? '发布寻物求助' : '发布失物招领'"
      left-text="返回"
      left-arrow
      @click-left="goBack"
    />

    <div class="content">
      <van-form @submit="onSubmit">
        <van-cell-group inset>
          <van-field label="类型">
            <template #input>
              <van-radio-group v-model="postType" direction="horizontal">
                <van-radio name="found">失物招领</van-radio>
                <van-radio name="lost">寻物求助</van-radio>
              </van-radio-group>
            </template>
          </van-field>

          <van-field
            v-model="form.title"
            label="标题"
            placeholder="请输入标题"
            maxlength="100"
            :rules="[{ required: true, message: '请输入标题' }]"
          />

          <van-field
            v-model="form.content"
            label="描述"
            type="textarea"
            rows="4"
            autosize
            placeholder="请描述物品、时间、地点等信息"
            maxlength="2000"
            :rules="[{ required: true, message: '请输入描述' }]"
          />

          <van-cell title="图片" />
          <div class="uploader-wrapper">
            <van-uploader
              v-model="fileList"
              :max-count="3"
              accept="image/*"
              capture="environment"
              :after-read="handleAfterRead"
              :before-delete="handleBeforeDelete"
            />
            <div class="uploader-tip">可拍照上传，最多 3 张图片</div>
          </div>

          <van-field
            v-model="form.location"
            label="地点"
            placeholder="拾取/丢失地点（选填）"
            maxlength="200"
          />

          <van-field
            v-model="form.contact"
            label="联系方式"
            placeholder="手机号 / 微信号 / QQ"
            maxlength="100"
            :rules="[{ required: true, message: '请输入联系方式' }]"
          />
        </van-cell-group>

        <div class="submit-btn">
          <van-button
            round
            block
            type="primary"
            native-type="submit"
            :loading="submitting"
          >
            {{ submitting ? '发布中...' : '发布' }}
          </van-button>
        </div>
      </van-form>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast } from 'vant'

const route = useRoute()
const router = useRouter()

const postType = ref(route.query.postType === 'lost' ? 'lost' : 'found')
const fileList = ref([])
const submitting = ref(false)

const form = reactive({
  title: '',
  content: '',
  location: '',
  contact: ''
})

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
    const response = await fetch('/lostfound/uploadImage', {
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

const handleBeforeDelete = () => true

const onSubmit = async () => {
  if (fileList.value.some((item) => item.status === 'uploading')) {
    showToast('图片正在上传，请稍候')
    return
  }
  if (fileList.value.some((item) => item.status === 'failed' || !item.url)) {
    showToast('存在上传失败的图片，请删除后重试')
    return
  }
  const images = fileList.value.map((item) => item.url).join(',')
  submitting.value = true
  try {
    const response = await fetch('/lostfound/add', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      credentials: 'include',
      body: JSON.stringify({
        postType: postType.value,
        title: form.title,
        content: form.content,
        images,
        location: form.location,
        contact: form.contact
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
      router.replace('/lost-found')
    } else {
      showToast(getErrorMessage(data, '发布失败'))
    }
  } catch (error) {
    console.error('发布失败:', error)
    showToast('发布失败，请重试')
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.lost-found-publish {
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

.submit-btn {
  margin: 24px 16px 0;
}
</style>
