<script setup lang="ts">
import { onShow } from '@dcloudio/uni-app'
import { reactive, ref } from 'vue'
import { metaApi, taskApi, type Category } from '@/api'
import { pickAndUpload } from '@/utils/upload'

const taskType = ref<'NEED' | 'OFFER'>('NEED')
const categories = ref<Category[]>([])
const imageUrls = ref<string[]>([])
const form = reactive({
  title: '',
  content: '',
  rewardPoints: 10,
  durationType: 'SHORT',
  expiresAt: '',
  categoryId: 0
})

onShow(async () => {
  categories.value = await metaApi.categories(1, taskType.value)
  if (categories.value.length) form.categoryId = categories.value[0].id
})

const switchType = async (type: 'NEED' | 'OFFER') => {
  taskType.value = type
  categories.value = await metaApi.categories(1, type)
  form.categoryId = categories.value[0]?.id || 0
}

const submit = async () => {
  if (!form.title || !form.content || !form.expiresAt) {
    uni.showToast({ title: '请填写完整信息', icon: 'none' })
    return
  }
  await taskApi.create({
    schoolId: 1,
    categoryId: form.categoryId,
    taskType: taskType.value,
    title: form.title,
    content: form.content,
    rewardPoints: Number(form.rewardPoints),
    durationType: form.durationType,
    expiresAt: form.expiresAt,
    imageUrls: imageUrls.value
  })
  uni.showToast({ title: '发布成功', icon: 'success' })
  form.title = ''
  form.content = ''
  imageUrls.value = []
  setTimeout(() => uni.switchTab({ url: '/pages/task/list' }), 800)
}

const addImages = async () => {
  imageUrls.value = [...imageUrls.value, ...(await pickAndUpload(3))]
}

const removeImage = (index: number) => {
  imageUrls.value.splice(index, 1)
}
</script>

<template>
  <view class="page">
    <view class="publish-head">
      <text class="publish-eyebrow">SHARE A LITTLE</text>
      <text class="publish-title">把需要或擅长，<br />说给同校的人听。</text>
      <text class="publish-copy">写清楚时间、地点和你能提供的帮助，匹配会更顺利。</text>
    </view>
    <view class="types">
      <view :class="['type-card', { active: taskType === 'NEED' }]" @click="switchType('NEED')">
        <text class="type-icon">🌱</text>
        <text class="type-title">Ta需要</text>
        <text class="type-desc">我有件小事，想请你帮忙</text>
      </view>
      <view :class="['type-card', 'offer-card', { active: taskType === 'OFFER' }]" @click="switchType('OFFER')">
        <text class="type-icon">🌻</text>
        <text class="type-title">Ta能帮</text>
        <text class="type-desc">我刚好擅长，可以帮你</text>
      </view>
    </view>
    <view class="card form">
      <view class="field">
        <text class="field-label">一句话说清楚</text>
        <input v-model="form.title" class="input" placeholder="例如：帮忙取一个快递" maxlength="120" />
      </view>
      <view class="field">
        <text class="field-label">详细描述</text>
        <textarea v-model="form.content" class="textarea" placeholder="时间、地点、需要注意的小细节..." maxlength="5000" />
      </view>
      <view class="two-col">
        <view class="field">
          <text class="field-label">分类</text>
          <picker :range="categories" range-key="name" @change="form.categoryId = categories[Number($event.detail.value)].id">
            <view class="picker">
              <text>{{ categories.find((item) => item.id === form.categoryId)?.name || '选择分类' }}</text>
              <text class="picker-arrow">⌄</text>
            </view>
          </picker>
        </view>
        <view class="field">
          <text class="field-label">悬赏积分</text>
          <view class="points-input">
            <input v-model="form.rewardPoints" type="number" class="small-input" />
            <text>积分</text>
          </view>
        </view>
      </view>
      <view class="long-term">
        <view>
          <text class="field-label">长期有效</text>
          <text class="field-hint">适合整个学期都能提供的帮助</text>
        </view>
        <switch :checked="form.durationType === 'LONG_TERM'" @change="form.durationType = $event.detail.value ? 'LONG_TERM' : 'SHORT'" />
      </view>
      <view class="field">
        <text class="field-label">截止日期</text>
        <picker mode="date" @change="form.expiresAt = $event.detail.value + ' 23:59:59'">
          <view class="picker">
            <text>{{ form.expiresAt || '选择截止日期' }}</text>
            <text class="picker-arrow">⌄</text>
          </view>
        </picker>
      </view>
      <view class="field">
        <text class="field-label">配图（可选）</text>
        <view class="images">
          <view v-for="(url, index) in imageUrls" :key="url" class="image-item">
            <image :src="url" mode="aspectFill" class="thumb" />
            <text class="remove" @click="removeImage(index)">×</text>
          </view>
          <view class="image-add" @click="addImages">
            <text class="add-icon">＋</text>
            <text>添加图片</text>
          </view>
        </view>
      </view>
      <button class="submit" @click="submit">发布这件小事</button>
      <text class="submit-note">发布后积分会被暂时冻结，完成互助后转给帮助你的同学。</text>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.publish-head {
  display: flex;
  flex-direction: column;
  gap: 8rpx;
  margin: 8rpx 10rpx 24rpx;
}

.publish-eyebrow {
  color: #8ca095;
  font-size: 17rpx;
  font-weight: 700;
  letter-spacing: 3rpx;
}

.publish-title {
  color: #1d3d2e;
  font-size: 41rpx;
  font-weight: 800;
  line-height: 1.4;
  letter-spacing: -1rpx;
}

.publish-copy {
  color: #81968a;
  font-size: 22rpx;
  line-height: 1.6;
}

.types {
  display: flex;
  gap: 16rpx;
  margin-bottom: 20rpx;
}

.type-card {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 7rpx;
  padding: 24rpx 22rpx;
  border-radius: 26rpx;
  background: #fff;
  border: 2rpx solid #e7f1e7;
  box-shadow: 0 10rpx 24rpx rgb(45 82 58 / 4%);
}

.type-card.active {
  border-color: #47b878;
  background: linear-gradient(150deg, #f4fcf5, #ffffff);
  box-shadow: 0 14rpx 30rpx rgb(34 143 84 / 12%);
}

.offer-card.active {
  border-color: #e6bd5a;
  background: linear-gradient(150deg, #fffdf3, #ffffff);
  box-shadow: 0 14rpx 30rpx rgb(187 137 30 / 12%);
}

.type-icon {
  font-size: 30rpx;
}

.type-title {
  color: #294838;
  font-size: 28rpx;
  font-weight: 800;
}

.type-desc {
  color: #8ca095;
  font-size: 19rpx;
  line-height: 1.5;
}

.form {
  display: flex;
  flex-direction: column;
  gap: 22rpx;
  padding: 32rpx 28rpx;
}

.field {
  display: flex;
  flex-direction: column;
  gap: 10rpx;
}

.field-label {
  padding-left: 4rpx;
  color: #5f7a69;
  font-size: 22rpx;
  font-weight: 600;
}

.field-hint {
  display: block;
  margin-top: 3rpx;
  color: #9bafa2;
  font-size: 18rpx;
}

.input,
.textarea,
.picker,
.small-input {
  background: #f7fbf5;
  border: 1rpx solid #e6f0e6;
  border-radius: 18rpx;
  padding: 20rpx 22rpx;
  color: #345243;
  font-size: 24rpx;
}

.textarea {
  width: 100%;
  min-height: 210rpx;
  box-sizing: border-box;
}

.picker {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.picker-arrow {
  color: #9fb2a4;
}

.two-col {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16rpx;
}

.points-input {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding-right: 20rpx;
  background: #f7fbf5;
  border: 1rpx solid #e6f0e6;
  border-radius: 18rpx;
  color: #9aae9f;
  font-size: 21rpx;
}

.small-input {
  flex: 1;
  width: 80rpx;
  background: transparent;
  border: none;
  padding: 20rpx;
  color: #2c8d57;
  font-size: 28rpx;
  font-weight: 700;
}

.long-term {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 18rpx 20rpx;
  border-radius: 18rpx;
  background: #fbfdf9;
  border: 1rpx dashed #e0ece1;
}

.submit {
  height: 90rpx;
  margin-top: 4rpx;
  border-radius: 20rpx;
  background: linear-gradient(135deg, #28b96c, #158d4d);
  color: #fff;
  font-size: 29rpx;
  font-weight: 700;
  box-shadow: 0 16rpx 30rpx rgb(24 145 80 / 22%);
}

.submit-note {
  text-align: center;
  color: #a2b4a6;
  font-size: 18rpx;
  line-height: 1.6;
}

.images {
  display: flex;
  gap: 12rpx;
  flex-wrap: wrap;
}

.image-item {
  position: relative;
}

.thumb {
  width: 150rpx;
  height: 150rpx;
  border-radius: 18rpx;
}

.remove {
  position: absolute;
  top: -10rpx;
  right: -10rpx;
  width: 36rpx;
  height: 36rpx;
  line-height: 32rpx;
  text-align: center;
  border-radius: 50%;
  background: #ef4444;
  color: #fff;
  font-size: 28rpx;
}

.image-add {
  width: 150rpx;
  height: 150rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 5rpx;
  border: 2rpx dashed #cfe2d2;
  border-radius: 18rpx;
  background: #fafdf9;
  color: #9bb0a1;
  font-size: 18rpx;
}

.add-icon {
  color: #61ad7d;
  font-size: 34rpx;
  line-height: 1;
}
</style>
