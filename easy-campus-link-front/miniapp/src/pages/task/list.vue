<script setup lang="ts">
import { onShow } from '@dcloudio/uni-app'
import { reactive, ref } from 'vue'
import { taskApi, type Task } from '@/api'
import { taskCover } from '@/utils/task-cover'

const tab = ref<'NEED' | 'OFFER'>('NEED')
const tasks = ref<Task[]>([])
const page = ref(1)
const loading = ref(false)
const keyword = ref('')

const load = async (reset = false) => {
  if (loading.value) return
  if (reset) page.value = 1
  loading.value = true
  try {
    const result = await taskApi.hall({
      schoolId: 1,
      taskType: tab.value,
      keyword: keyword.value || undefined,
      page: page.value,
      size: 20
    })
    tasks.value = reset ? result.records : [...tasks.value, ...result.records]
  } finally {
    loading.value = false
  }
}

const switchTab = (value: 'NEED' | 'OFFER') => {
  tab.value = value
  load(true)
}

onShow(() => load(true))
</script>

<template>
  <view class="page">
    <view class="hall-head">
      <text class="hall-eyebrow">CAMPUS HALL</text>
      <text class="hall-title">今天，想帮点什么？</text>
      <text class="hall-copy">看看同校同学的小需要，也把自己的擅长分享出来。</text>
    </view>
    <view class="tabs">
      <view :class="['tab', { active: tab === 'NEED' }]" @click="switchTab('NEED')">
        <text class="tab-icon">🌱</text>
        <view>
          <text class="tab-title">Ta需要</text>
          <text class="tab-note">去帮个小忙</text>
        </view>
      </view>
      <view :class="['tab', 'tab-sun', { active: tab === 'OFFER' }]" @click="switchTab('OFFER')">
        <text class="tab-icon">🌻</text>
        <view>
          <text class="tab-title">Ta能帮</text>
          <text class="tab-note">找到好帮手</text>
        </view>
      </view>
    </view>
    <view class="search card">
      <text class="search-icon">⌕</text>
      <input v-model="keyword" placeholder="搜一搜：快递、教材、辅导..." @confirm="load(true)" />
      <button size="mini" class="search-btn" @click="load(true)">搜索</button>
    </view>
    <view v-for="task in tasks" :key="task.id" class="card task" @click="uni.navigateTo({ url: `/pages/task/detail?id=${task.id}` })">
      <view class="task-body">
        <view class="task-copy">
          <view class="task-top">
            <text :class="['type', task.taskType === 'NEED' ? 'type-need' : 'type-offer']">
              {{ task.taskType === 'NEED' ? '🌱 Ta需要' : '🌻 Ta能帮' }}
            </text>
            <text class="reward" v-if="task.rewardPoints">+{{ task.rewardPoints }} 积分</text>
          </view>
          <text class="title">{{ task.title }}</text>
          <text class="content">{{ task.content }}</text>
        </view>
        <image class="task-cover" :src="taskCover(task)" mode="aspectFill" />
      </view>
      <view class="meta">
        <text class="meta-time">截止 {{ task.expiresAt }}</text>
        <text class="meta-more">查看详情 ›</text>
      </view>
    </view>
    <view v-if="!tasks.length && !loading" class="empty">
      <text class="empty-icon">🌿</text>
      <text>这里还很安静，去发布第一件小事吧</text>
    </view>
    <button v-if="tasks.length" class="load-more" :loading="loading" @click="page++; load()">加载更多</button>
  </view>
</template>

<style lang="scss" scoped>
.hall-head {
  display: flex;
  flex-direction: column;
  gap: 8rpx;
  margin: 8rpx 10rpx 26rpx;
}

.hall-eyebrow {
  color: #8ca095;
  font-size: 17rpx;
  font-weight: 700;
  letter-spacing: 3rpx;
}

.hall-title {
  color: #1d3d2e;
  font-size: 44rpx;
  font-weight: 800;
  letter-spacing: -1rpx;
}

.hall-copy {
  color: #81968a;
  font-size: 22rpx;
  line-height: 1.6;
}

.tabs {
  display: flex;
  gap: 16rpx;
  margin-bottom: 18rpx;
}

.tab {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 13rpx;
  padding: 22rpx 20rpx;
  border-radius: 24rpx;
  background: #fff;
  border: 1rpx solid #e7f1e7;
  color: #6f8678;
  box-shadow: 0 10rpx 24rpx rgb(45 82 58 / 4%);
}

.tab.active {
  background: linear-gradient(135deg, #26a762, #18854e);
  color: #fff;
  border-color: transparent;
  box-shadow: 0 14rpx 28rpx rgb(24 133 78 / 20%);
}

.tab-sun.active {
  background: linear-gradient(135deg, #e8b94c, #cf9422);
  box-shadow: 0 14rpx 28rpx rgb(190 137 28 / 20%);
}

.tab-icon {
  font-size: 30rpx;
}

.tab-title {
  display: block;
  font-size: 27rpx;
  font-weight: 700;
}

.tab-note {
  display: block;
  margin-top: 2rpx;
  color: #93a79a;
  font-size: 18rpx;
}

.tab.active .tab-note {
  color: rgb(240 255 245 / 62%);
}

.search {
  display: flex;
  gap: 12rpx;
  align-items: center;
  padding: 12rpx 16rpx 12rpx 22rpx;
  border-radius: 999rpx;
}

.search-icon {
  color: #9db1a4;
  font-size: 32rpx;
}

.search input {
  flex: 1;
  font-size: 24rpx;
  color: #375243;
}

.search-btn {
  margin: 0;
  padding: 0 26rpx;
  height: 58rpx;
  line-height: 58rpx;
  border-radius: 999rpx;
  background: #eefaf0;
  color: #238e55;
  font-size: 21rpx;
}

.task-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.task-body {
  display: flex;
  gap: 18rpx;
  align-items: flex-start;
}

.task-copy {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.task-cover {
  width: 160rpx;
  height: 160rpx;
  flex: none;
  border-radius: 20rpx;
  background: #f2f8f3;
}

.type {
  padding: 5rpx 14rpx;
  border-radius: 999rpx;
  font-size: 19rpx;
  font-weight: 600;
}

.type-need {
  background: #eefaf0;
  color: #238a52;
}

.type-offer {
  background: #fdf4d8;
  color: #a97a12;
}

.reward {
  color: #dba52b;
  font-size: 21rpx;
  font-weight: 700;
}

.title {
  display: block;
  margin: 14rpx 0 7rpx;
  color: #244437;
  font-size: 28rpx;
  font-weight: 800;
  line-height: 1.45;
}

.content {
  display: block;
  color: #7d9185;
  font-size: 21rpx;
  line-height: 1.65;
  display: -webkit-box;
  overflow: hidden;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 18rpx;
  padding-top: 14rpx;
  border-top: 1rpx dashed #edf3ec;
  color: #a0b1a6;
  font-size: 19rpx;
}

.meta-more {
  color: #3d9b66;
}

.empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12rpx;
  text-align: center;
  color: #9caf9f;
  padding: 90rpx;
  font-size: 23rpx;
}

.empty-icon {
  font-size: 48rpx;
}

.load-more {
  margin: 24rpx 0 60rpx;
  background: #fff;
  border-radius: 999rpx;
  color: #5f7969;
  font-size: 23rpx;
  border: 1rpx solid #e6f0e6;
}
</style>
