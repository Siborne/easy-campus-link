<script setup lang="ts">
import { onShow } from '@dcloudio/uni-app'
import { ref } from 'vue'
import { taskApi, type Task } from '@/api'
import { taskCover } from '@/utils/task-cover'

const tab = ref<'published' | 'helping' | 'applications'>('published')
const publishedType = ref<'NEED' | 'OFFER'>('NEED')
const tasks = ref<Task[]>([])
const applications = ref<any[]>([])

const load = async () => {
  if (tab.value === 'published') {
    tasks.value = (await taskApi.mine(publishedType.value)).records
  } else if (tab.value === 'helping') {
    tasks.value = (await taskApi.helping()).records
  } else {
    applications.value = await taskApi.myApplications()
  }
}

const switchType = (value: 'NEED' | 'OFFER') => {
  publishedType.value = value
  load()
}

const switchTab = (value: typeof tab.value) => {
  tab.value = value
  load()
}

const cancel = async (task: Task) => {
  await taskApi.cancel(task.id, '用户主动取消')
  uni.showToast({ title: '已取消', icon: 'success' })
  await load()
}

onShow(load)
</script>

<template>
  <view class="page">
    <view class="mine-head">
      <text class="mine-eyebrow">MY LITTLE THINGS</text>
      <text class="mine-title">我在这里留下的<br />每一份需要与帮助。</text>
    </view>
    <view class="tabs">
      <view :class="['tab', { active: tab === 'published' }]" @click="switchTab('published')">我发布的</view>
      <view :class="['tab', { active: tab === 'helping' }]" @click="switchTab('helping')">我参与的</view>
      <view :class="['tab', { active: tab === 'applications' }]" @click="switchTab('applications')">我的申请</view>
    </view>

    <view class="subtabs" v-if="tab === 'published'">
      <text :class="{ active: publishedType === 'NEED' }" @click="switchType('NEED')">🌱 我的需求</text>
      <text :class="{ active: publishedType === 'OFFER' }" @click="switchType('OFFER')">🌻 我的帮助</text>
    </view>

    <template v-if="tab !== 'applications'">
      <view v-for="task in tasks" :key="task.id" class="card task" @click="uni.navigateTo({ url: `/pages/task/detail?id=${task.id}` })">
        <view class="task-body">
          <view class="task-copy">
            <view class="row">
              <text :class="['type', task.taskType === 'NEED' ? 'type-need' : 'type-offer']">
                {{ task.taskType === 'NEED' ? '🌱 Ta需要' : '🌻 Ta能帮' }}
              </text>
            </view>
            <text class="title">{{ task.title }}</text>
            <view class="meta-row">
              <text class="points">{{ task.rewardPoints }} 积分</text>
              <text class="meta">{{ task.expiresAt }}</text>
            </view>
            <view class="task-actions">
              <text class="status">{{ task.status }}</text>
              <button v-if="task.status === 'OPEN'" size="mini" class="cancel" @click.stop="cancel(task)">取消任务</button>
            </view>
          </view>
          <image class="task-cover" :src="taskCover(task)" mode="aspectFill" />
        </view>
      </view>
      <view v-if="!tasks.length" class="empty"><text class="empty-icon">🌿</text><text>这里还没有留下小事的痕迹</text></view>
    </template>

    <template v-else>
      <view v-for="application in applications" :key="application.id" class="card">
        <view class="row">
          <text class="title">{{ application.applicantNickname || `申请 #${application.id}` }}</text>
          <text class="status">{{ application.status }}</text>
        </view>
        <text class="meta">任务 #{{ application.taskId }}</text>
        <text class="message">{{ application.message }}</text>
      </view>
      <view v-if="!applications.length" class="empty"><text class="empty-icon">🌿</text><text>还没有提交过申请</text></view>
    </template>
  </view>
</template>

<style lang="scss" scoped>
.mine-head {
  display: flex;
  flex-direction: column;
  gap: 8rpx;
  margin: 8rpx 10rpx 24rpx;
}

.mine-eyebrow {
  color: #8ca095;
  font-size: 17rpx;
  font-weight: 700;
  letter-spacing: 3rpx;
}

.mine-title {
  color: #1d3d2e;
  font-size: 39rpx;
  font-weight: 800;
  line-height: 1.42;
  letter-spacing: -1rpx;
}

.tabs {
  display: flex;
  gap: 10rpx;
  margin-bottom: 18rpx;
}

.tab {
  flex: 1;
  text-align: center;
  padding: 18rpx 8rpx;
  border-radius: 18rpx;
  background: #fff;
  border: 1rpx solid #e7f1e7;
  color: #71887a;
  font-size: 21rpx;
}

.tab.active {
  background: linear-gradient(135deg, #26a762, #18854e);
  color: #fff;
  border-color: transparent;
  box-shadow: 0 12rpx 24rpx rgb(24 133 78 / 18%);
}

.task {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.task-body {
  display: flex;
  gap: 16rpx;
  align-items: flex-start;
}

.task-copy {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 10rpx;
}

.task-cover {
  width: 138rpx;
  height: 138rpx;
  flex: none;
  border-radius: 18rpx;
  background: #f2f8f3;
}

.subtabs {
  display: flex;
  gap: 10rpx;
  margin-bottom: 18rpx;
}

.subtabs text {
  padding: 8rpx 20rpx;
  border-radius: 999rpx;
  background: #eef6ed;
  color: #82978a;
  font-size: 20rpx;
}

.subtabs .active {
  background: #fff;
  color: #238b54;
  font-weight: 700;
  box-shadow: 0 5rpx 14rpx rgb(41 94 58 / 9%);
}

.row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12rpx;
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

.status {
  flex: none;
  color: #b18a2d;
  font-size: 18rpx;
}

.title {
  color: #2a4939;
  font-size: 28rpx;
  font-weight: 800;
}

.meta-row {
  display: flex;
  align-items: center;
  gap: 14rpx;
}

.task-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12rpx;
}

.points {
  color: #d09a24;
  font-size: 21rpx;
  font-weight: 700;
}

.meta {
  color: #9aafa1;
  font-size: 19rpx;
}

.message {
  color: #71887a;
  font-size: 22rpx;
  line-height: 1.6;
}

.cancel {
  margin: 0;
  padding: 0 20rpx;
  height: 52rpx;
  line-height: 52rpx;
  border-radius: 999rpx;
  background: #fff6f2;
  color: #b4695d;
  font-size: 19rpx;
}

.empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10rpx;
  text-align: center;
  color: #9aafa1;
  padding: 90rpx;
  font-size: 22rpx;
}

.empty-icon {
  font-size: 42rpx;
}
</style>
