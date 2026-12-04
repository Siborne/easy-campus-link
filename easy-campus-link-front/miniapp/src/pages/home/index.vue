<script setup lang="ts">
import { onShow } from '@dcloudio/uni-app'
import { ref } from 'vue'
import { metaApi, taskApi, type Task } from '@/api'
import { taskCover } from '@/utils/task-cover'

const announcements = ref<any[]>([])
const tasks = ref<Task[]>([])
const ranking = ref<any[]>([])

onShow(async () => {
  const [announcementResult, taskResult, rankingResult] = await Promise.all([
    metaApi.announcements(),
    taskApi.hall({ schoolId: 1, page: 1, size: 6 }),
    metaApi.rankings('points', 'WEEK')
  ])
  announcements.value = announcementResult
  tasks.value = taskResult.records
  ranking.value = rankingResult.slice(0, 5)
})

const goDetail = (id: number) => uni.navigateTo({ url: `/pages/task/detail?id=${id}` })
</script>

<template>
  <view class="page home">
    <view class="hero">
      <image class="hero-photo" src="/static/campus-hero.jpg" mode="aspectFill" />
      <view class="hero-shade" />
      <view class="hero-glow" />
      <view class="hero-top">
        <view>
          <text class="greeting">今天也来帮个小忙</text>
          <text class="eyebrow">EASY CAMPUS · {{ new Date().getMonth() + 1 }}月{{ new Date().getDate() }}日</text>
        </view>
        <view class="weather">
          <text class="sun" />
          <text>晴朗</text>
        </view>
      </view>
      <text class="headline">校园里的小事，<br />交给同校的人。</text>
      <text class="hero-copy">Ta需要，Ta能帮。每一份顺手的好意，都会在这里被认真接住。</text>
      <view class="actions">
        <button class="need" @click="uni.switchTab({ url: '/pages/task/publish' })">
          <text class="action-icon">＋</text> 发布需求
        </button>
        <button class="offer" @click="uni.switchTab({ url: '/pages/task/publish' })">
          <text class="action-icon">✿</text> 发布帮助
        </button>
      </view>
      <view class="hero-foot">
        <view class="stat"><strong>{{ tasks.length }}</strong><text>件小事正在发生</text></view>
        <view class="divider" />
        <view class="stat"><strong>{{ ranking.length }}</strong><text>位同学本周上榜</text></view>
      </view>
    </view>

    <view class="card notice" v-if="announcements.length">
      <view class="notice-icon">⌁</view>
      <view class="notice-copy">
        <text class="notice-tag">校园公告</text>
        <text class="notice-text">{{ announcements[0].title }}</text>
      </view>
      <text class="notice-arrow">›</text>
    </view>

    <view class="section-head">
      <view>
        <text class="eyebrow">FRESH &amp; NEARBY</text>
        <text class="title">小院新鲜事</text>
      </view>
      <text class="more" @click="uni.switchTab({ url: '/pages/task/list' })">去大厅逛逛 →</text>
    </view>
    <view v-for="task in tasks" :key="task.id" class="card task" @click="goDetail(task.id)">
      <view class="task-body">
        <view class="task-copy">
          <view class="task-top">
            <text :class="['type', task.taskType === 'NEED' ? 'need-type' : 'offer-type']">
              {{ task.taskType === 'NEED' ? '🌱 Ta需要' : '🌻 Ta能帮' }}
            </text>
            <text class="reward" v-if="task.rewardPoints">+{{ task.rewardPoints }} 积分</text>
          </view>
          <text class="task-title">{{ task.title }}</text>
          <text class="task-content">{{ task.content }}</text>
        </view>
        <image class="task-cover" :src="taskCover(task)" mode="aspectFill" />
      </view>
      <view class="task-meta">
        <view class="meta-left">
          <text class="status-dot" />
          <text>{{ task.status === 'OPEN' ? '等待回应' : task.status }}</text>
        </view>
        <text>{{ task.viewCount }} 人看过</text>
      </view>
    </view>

    <view class="section-head">
      <view>
        <text class="eyebrow">WARM HEARTS</text>
        <text class="title">本周热心同学</text>
      </view>
      <text class="more" @click="uni.navigateTo({ url: '/pages/ranking/index' })">完整榜单 →</text>
    </view>
    <view class="card ranking">
      <view v-for="(item, index) in ranking" :key="item.userId" class="rank-row">
        <text :class="['rank-no', `rank-${index + 1}`]">{{ index + 1 }}</text>
        <text class="rank-name">{{ item.nickname }}</text>
        <text class="rank-score">{{ item.score }} <text class="unit">积分</text></text>
      </view>
    </view>
    <view class="footer-note">🌿 善意会绕一圈，再回到你身边</view>
  </view>
</template>

<style lang="scss" scoped>
.home {
  padding-bottom: 50rpx;
}

.hero {
  position: relative;
  display: flex;
  flex-direction: column;
  margin-bottom: 24rpx;
  padding: 34rpx 34rpx 28rpx;
  border-radius: 38rpx;
  overflow: hidden;
  color: #f2fff6;
  background: #126244;
  box-shadow: 0 24rpx 54rpx rgb(24 112 68 / 22%);
}

.hero-photo,
.hero-shade {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
}

.hero-photo {
  object-fit: cover;
  object-position: center 48%;
}

.hero-shade {
  background:
    radial-gradient(circle at 92% 6%, rgb(248 223 155 / 20%), transparent 32%),
    linear-gradient(120deg, rgb(14 91 59 / 94%) 0%, rgb(18 98 68 / 88%) 52%, rgb(20 104 66 / 48%) 100%);
}

.hero-glow {
  position: absolute;
  width: 360rpx;
  height: 360rpx;
  right: -150rpx;
  bottom: -190rpx;
  border-radius: 50%;
  border: 1rpx solid rgb(255 255 255 / 14%);
  box-shadow:
    0 0 0 32rpx rgb(255 255 255 / 5%),
    0 0 0 74rpx rgb(255 255 255 / 4%);
}

.hero-top {
  position: relative;
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 26rpx;
}

.greeting {
  display: block;
  margin-bottom: 6rpx;
  color: #fff;
  font-size: 27rpx;
  font-weight: 600;
}

.eyebrow {
  display: block;
  color: rgb(231 251 239 / 56%);
  font-size: 17rpx;
  letter-spacing: 2rpx;
}

.weather {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 8rpx 14rpx;
  border-radius: 999rpx;
  background: rgb(255 255 255 / 10%);
  color: rgb(240 255 246 / 82%);
  font-size: 19rpx;
}

.sun {
  width: 15rpx;
  height: 15rpx;
  border-radius: 50%;
  background: #f8d977;
  box-shadow: 0 0 0 5rpx rgb(248 217 119 / 18%);
}

.headline {
  position: relative;
  font-size: 49rpx;
  font-weight: 800;
  line-height: 1.34;
  letter-spacing: -1rpx;
}

.hero-copy {
  position: relative;
  max-width: 500rpx;
  margin-top: 14rpx;
  color: rgb(229 250 237 / 64%);
  font-size: 22rpx;
  line-height: 1.7;
}

.actions {
  position: relative;
  display: flex;
  gap: 16rpx;
  margin-top: 28rpx;
}

.actions button {
  flex: 1;
  height: 80rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6rpx;
  border-radius: 20rpx;
  font-size: 25rpx;
  font-weight: 700;
}

.need {
  background: #fffdf6;
  color: #1b7f4b;
  box-shadow: 0 12rpx 24rpx rgb(8 69 42 / 18%);
}

.offer {
  background: rgb(255 255 255 / 12%);
  color: #fff;
  border: 1rpx solid rgb(255 255 255 / 20%);
}

.action-icon {
  color: #e8b84a;
  font-size: 27rpx;
}

.hero-foot {
  position: relative;
  display: flex;
  align-items: center;
  gap: 24rpx;
  margin-top: 28rpx;
  padding-top: 20rpx;
  border-top: 1rpx solid rgb(255 255 255 / 12%);
}

.hero-foot .stat {
  display: flex;
  align-items: baseline;
  gap: 8rpx;
}

.hero-foot strong {
  color: #f8dfa0;
  font-size: 28rpx;
}

.hero-foot text {
  color: rgb(228 250 236 / 58%);
  font-size: 18rpx;
}

.hero-foot .divider {
  width: 1rpx;
  height: 24rpx;
  background: rgb(255 255 255 / 16%);
}

.notice {
  display: flex;
  align-items: center;
  gap: 16rpx;
  padding: 22rpx 24rpx;
  border-radius: 24rpx;
  background: linear-gradient(105deg, #fffdf4, #ffffff);
  border-color: #f4ecd2;
}

.notice-icon {
  width: 54rpx;
  height: 54rpx;
  flex: none;
  display: grid;
  place-items: center;
  border-radius: 18rpx;
  background: #fdf3d2;
  color: #b88b24;
  font-size: 26rpx;
}

.notice-copy {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4rpx;
  min-width: 0;
}

.notice-tag {
  color: #b18a2d;
  font-size: 18rpx;
  font-weight: 700;
  letter-spacing: 1rpx;
}

.notice-text {
  color: #5d6f63;
  font-size: 24rpx;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.notice-arrow {
  color: #c3b28c;
  font-size: 32rpx;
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
  width: 150rpx;
  height: 150rpx;
  flex: none;
  border-radius: 18rpx;
  background: #f2f8f3;
}

.type {
  padding: 6rpx 16rpx;
  border-radius: 999rpx;
  font-size: 20rpx;
  font-weight: 600;
}

.need-type {
  background: #eefaf0;
  color: #238a52;
}

.offer-type {
  background: #fdf4d8;
  color: #a97a12;
}

.reward {
  color: #e0a82c;
  font-size: 21rpx;
  font-weight: 700;
}

.task-title {
  display: block;
  margin: 14rpx 0 6rpx;
  color: #244437;
  font-size: 29rpx;
  font-weight: 800;
  line-height: 1.45;
}

.task-content {
  display: block;
  color: #7c9084;
  font-size: 21rpx;
  line-height: 1.65;
  display: -webkit-box;
  overflow: hidden;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.task-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20rpx;
  padding-top: 16rpx;
  border-top: 1rpx dashed #edf3ec;
  color: #a0b1a6;
  font-size: 19rpx;
}

.meta-left {
  display: flex;
  align-items: center;
  gap: 8rpx;
}

.status-dot {
  width: 9rpx;
  height: 9rpx;
  border-radius: 50%;
  background: #3ec478;
  box-shadow: 0 0 0 5rpx rgb(62 196 120 / 12%);
}

.rank-row {
  display: flex;
  align-items: center;
  gap: 16rpx;
  padding: 16rpx 0;
  border-bottom: 1rpx dashed #edf3ec;
}

.rank-row:last-child {
  border-bottom: none;
}

.rank-no {
  width: 42rpx;
  height: 42rpx;
  display: grid;
  place-items: center;
  border-radius: 13rpx;
  background: #f4f9f3;
  color: #93a69a;
  font-size: 20rpx;
  font-weight: 700;
}

.rank-1 {
  background: #fdf0bf;
  color: #a2740c;
}

.rank-2 {
  background: #edf4ee;
  color: #6c8375;
}

.rank-3 {
  background: #f8e8d8;
  color: #a97347;
}

.rank-name {
  flex: 1;
  color: #3c5a4b;
  font-size: 25rpx;
}

.rank-score {
  color: #1c9356;
  font-size: 25rpx;
  font-weight: 700;
}

.rank-score .unit {
  color: #9fb0a4;
  font-size: 17rpx;
  font-weight: 400;
}

.footer-note {
  margin: 12rpx 0 20rpx;
  text-align: center;
  color: #a6b7aa;
  font-size: 19rpx;
  letter-spacing: 1rpx;
}
</style>

