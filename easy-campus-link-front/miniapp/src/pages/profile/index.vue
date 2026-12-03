<script setup lang="ts">
import { onShow } from '@dcloudio/uni-app'
import { ref } from 'vue'
import { notificationApi, userApi } from '@/api'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const profile = ref<any>(null)
const points = ref<any>(null)
const unread = ref(0)
const maxTaskDays = ref(7)
const saving = ref(false)

onShow(async () => {
  if (!auth.token) return
  const [profileResult, pointsResult, unreadResult] = await Promise.all([
    userApi.me(),
    userApi.points(),
    notificationApi.unread()
  ])
  profile.value = profileResult
  points.value = pointsResult
  unread.value = unreadResult
  maxTaskDays.value = profileResult.maxTaskDays || 7
})

const logout = () => {
  auth.clear()
  uni.reLaunch({ url: '/pages/login/index' })
}

const saveMaxDays = async () => {
  if (!profile.value) return
  saving.value = true
  try {
    profile.value = await userApi.update({
      nickname: profile.value.nickname,
      avatarUrl: profile.value.avatarUrl,
      gender: profile.value.gender,
      phone: profile.value.phone,
      email: profile.value.email,
      maxTaskDays: Number(maxTaskDays.value)
    })
    uni.showToast({ title: '已保存', icon: 'success' })
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <view class="page">
    <view class="profile-hero" v-if="profile">
      <view class="hero-ornament" />
      <view class="user">
        <view class="avatar">{{ profile.nickname?.slice(0, 1) }}</view>
        <view class="user-info">
          <view class="name-row">
            <text class="name">{{ profile.nickname }}</text>
            <text :class="['cert', profile.certificationStatus === 'APPROVED' ? 'ok' : 'no']">
              {{ profile.certificationStatus === 'APPROVED' ? '✓ 已认证' : '未认证' }}
            </text>
          </view>
          <text class="user-meta">完成 {{ profile.completedCount }} 单 · 评分 {{ profile.ratingAvg }}</text>
        </view>
      </view>
      <view class="points" v-if="points">
        <view><text class="num">{{ points.balance }}</text><text class="label">可用积分</text></view>
        <view><text class="num">{{ points.frozen }}</text><text class="label">冻结中</text></view>
        <view><text class="num">{{ points.totalEarned }}</text><text class="label">累计获得</text></view>
      </view>
    </view>
    <view class="card setting-card">
      <view class="setting-copy">
        <text class="menu-kicker">MY PUBLISH LIMIT</text>
        <text class="setting-title">我的发布期限上限</text>
        <text class="setting-note">超过这个天数的任务将无法发布，学校上限内可自由缩短。</text>
      </view>
      <view class="setting-row">
        <input v-model="maxTaskDays" type="number" class="setting-input" />
        <text class="setting-unit">天</text>
        <button class="setting-save" :loading="saving" @click="saveMaxDays">保存</button>
      </view>
    </view>
    <view class="card menu">
      <text class="menu-kicker">MY LITTLE SPACE</text>
      <view class="row" @click="uni.navigateTo({ url: '/pages/profile/certification' })">
        <text class="row-icon">✓</text>
        <view class="row-copy"><text class="row-title">学生认证</text><text class="row-note">让发布者更安心地选择你</text></view>
        <text class="arrow">›</text>
      </view>
      <view class="row" @click="uni.navigateTo({ url: '/pages/ranking/index' })">
        <text class="row-icon sun">♛</text>
        <view class="row-copy"><text class="row-title">排行榜</text><text class="row-note">看看本周的热心同学</text></view>
        <text class="arrow">›</text>
      </view>
      <view class="row" @click="uni.navigateTo({ url: '/pages/task/mine' })">
        <text class="row-icon">✿</text>
        <view class="row-copy"><text class="row-title">我的需求 / 我的帮助</text><text class="row-note">发布、参与与申请的记录</text></view>
        <text class="arrow">›</text>
      </view>
      <view class="row" @click="uni.navigateTo({ url: '/pages/notice/index' })">
        <text class="row-icon">⌁</text>
        <view class="row-copy"><text class="row-title">消息通知</text><text class="row-note">申请、完成与系统消息</text></view>
        <text class="badge" v-if="unread">{{ unread }}</text>
        <text class="arrow">›</text>
      </view>
    </view>
    <button class="logout" @click="logout">退出登录</button>
    <text class="footer">🌿 你在小院里的每一次出现，都很好</text>
  </view>
</template>

<style lang="scss" scoped>
.profile-hero {
  position: relative;
  margin-bottom: 22rpx;
  padding: 32rpx 28rpx 26rpx;
  border-radius: 34rpx;
  overflow: hidden;
  color: #f3fff7;
  background:
    radial-gradient(circle at 92% 0%, rgb(248 223 155 / 34%), transparent 36%),
    linear-gradient(150deg, #27985e, #187c4d 58%, #126244);
  box-shadow: 0 22rpx 48rpx rgb(24 112 68 / 20%);
}

.hero-ornament {
  position: absolute;
  width: 260rpx;
  height: 260rpx;
  right: -100rpx;
  top: -120rpx;
  border-radius: 50%;
  border: 1rpx solid rgb(255 255 255 / 16%);
  box-shadow: 0 0 0 34rpx rgb(255 255 255 / 5%);
}

.user {
  position: relative;
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.avatar {
  width: 104rpx;
  height: 104rpx;
  border-radius: 34rpx;
  background: linear-gradient(145deg, #fbe7a1, #f2bf4d);
  color: #14532d;
  display: grid;
  place-items: center;
  font-size: 42rpx;
  font-weight: 800;
  box-shadow: 0 12rpx 26rpx rgb(10 60 38 / 24%);
}

.user-info {
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.name-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.name {
  color: #fff;
  font-size: 35rpx;
  font-weight: 800;
}

.user-meta {
  color: rgb(231 251 239 / 64%);
  font-size: 20rpx;
}

.cert {
  padding: 3rpx 11rpx;
  border-radius: 999rpx;
  font-size: 17rpx;
}

.ok {
  background: rgb(255 255 255 / 16%);
  color: #eafff1;
}

.no {
  background: rgb(255 255 255 / 12%);
  color: rgb(239 252 244 / 74%);
}

.points {
  position: relative;
  display: flex;
  justify-content: space-around;
  text-align: center;
  margin-top: 28rpx;
  padding-top: 22rpx;
  border-top: 1rpx solid rgb(255 255 255 / 14%);
}

.points view {
  display: flex;
  flex-direction: column;
  gap: 6rpx;
}

.num {
  color: #f8dfa0;
  font-size: 36rpx;
  font-weight: 800;
}

.label {
  color: rgb(230 250 238 / 54%);
  font-size: 18rpx;
}

.menu {
  padding: 20rpx 26rpx 8rpx;
}

.setting-card {
  padding: 24rpx 26rpx;
}

.setting-copy {
  display: flex;
  flex-direction: column;
  gap: 5rpx;
}

.setting-title {
  color: #355343;
  font-size: 25rpx;
  font-weight: 700;
}

.setting-note {
  color: #9aafa1;
  font-size: 18rpx;
  line-height: 1.6;
}

.setting-row {
  display: flex;
  align-items: center;
  gap: 10rpx;
  margin-top: 14rpx;
}

.setting-input {
  width: 100rpx;
  height: 60rpx;
  padding: 0 16rpx;
  border-radius: 14rpx;
  background: #f7fbf5;
  border: 1rpx solid #e6f0e6;
  color: #2c8d57;
  font-size: 24rpx;
  font-weight: 700;
}

.setting-unit {
  color: #8ca095;
  font-size: 20rpx;
}

.setting-save {
  margin: 0 0 0 auto;
  padding: 0 22rpx;
  height: 58rpx;
  line-height: 58rpx;
  border-radius: 999rpx;
  background: #eaf9ee;
  color: #1e8f53;
  font-size: 20rpx;
}

.menu-kicker {
  display: block;
  padding: 0 4rpx 10rpx;
  color: #9db0a3;
  font-size: 16rpx;
  letter-spacing: 2rpx;
}

.row {
  display: flex;
  align-items: center;
  gap: 16rpx;
  padding: 20rpx 4rpx;
  border-bottom: 1rpx dashed #edf3ec;
}

.row:last-child {
  border-bottom: none;
}

.row-icon {
  width: 52rpx;
  height: 52rpx;
  flex: none;
  display: grid;
  place-items: center;
  border-radius: 17rpx;
  background: #eefaf0;
  color: #2a9158;
  font-size: 21rpx;
  font-weight: 700;
}

.row-icon.sun {
  background: #fdf4d8;
  color: #b18518;
}

.row-copy {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4rpx;
}

.row-title {
  color: #355343;
  font-size: 24rpx;
  font-weight: 600;
}

.row-note {
  color: #9aafa1;
  font-size: 18rpx;
}

.arrow {
  color: #bdcbbf;
  font-size: 28rpx;
}

.badge {
  min-width: 32rpx;
  padding: 2rpx 9rpx;
  border-radius: 999rpx;
  background: #e6a93b;
  color: #fff;
  font-size: 17rpx;
  text-align: center;
}

.logout {
  margin-top: 24rpx;
  background: rgb(255 255 255 / 78%);
  color: #b86363;
  border: 1rpx solid #f1e2dd;
  border-radius: 20rpx;
  font-size: 24rpx;
}

.footer {
  display: block;
  margin: 26rpx 0 14rpx;
  text-align: center;
  color: #a6b7aa;
  font-size: 18rpx;
  letter-spacing: 1rpx;
}
</style>
