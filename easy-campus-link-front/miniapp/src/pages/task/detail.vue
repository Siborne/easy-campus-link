<script setup lang="ts">
import { onLoad } from '@dcloudio/uni-app'
import { ref } from 'vue'
import { messageApi, taskApi, type Application, type Task } from '@/api'
import { useAuthStore } from '@/stores/auth'
import { taskCover } from '@/utils/task-cover'

const auth = useAuthStore()
const task = ref<Task | null>(null)
const applications = ref<Application[]>([])
const applyMessage = ref('')
const taskId = ref(0)
const comments = ref<any[]>([])
const commentText = ref('')
const images = ref<any[]>([])

const load = async () => {
  task.value = await taskApi.detail(taskId.value)
  if (auth.user?.id === task.value.publisherId) {
    applications.value = await taskApi.applications(taskId.value)
  }
  comments.value = await taskApi.comments(taskId.value)
  images.value = await taskApi.images(taskId.value)
}

onLoad((options) => {
  taskId.value = Number(options?.id || 0)
  load()
})

const apply = async () => {
  await taskApi.apply(taskId.value, applyMessage.value)
  uni.showToast({ title: '申请已提交', icon: 'success' })
  applyMessage.value = ''
}

const accept = async (application: Application) => {
  await taskApi.accept(taskId.value, application.id)
  uni.showToast({ title: '已选中', icon: 'success' })
  await load()
}

const start = async () => {
  await taskApi.start(taskId.value)
  await load()
}

const submit = async () => {
  await taskApi.submit(taskId.value)
  await load()
}

const confirm = async () => {
  await taskApi.confirm(taskId.value)
  await load()
}

const review = async () => {
  await taskApi.review(taskId.value, 5, '合作顺利')
  uni.showToast({ title: '评价成功', icon: 'success' })
}

const addComment = async () => {
  if (!commentText.value.trim()) return
  await taskApi.addComment(taskId.value, commentText.value)
  commentText.value = ''
  comments.value = await taskApi.comments(taskId.value)
}

const contact = async () => {
  if (!task.value) return
  const peerId = task.value.publisherId === auth.user?.id
    ? task.value.acceptedUserId
    : task.value.publisherId
  if (!peerId) {
    uni.showToast({ title: '暂无联系对象', icon: 'none' })
    return
  }
  await messageApi.open(peerId)
  uni.switchTab({ url: '/pages/message/index' })
}
</script>

<template>
  <view class="page" v-if="task">
    <view class="detail-hero">
      <view class="hero-cover">
        <image :src="images[0]?.url || taskCover(task)" mode="aspectFill" class="hero-cover-image" />
        <view class="hero-cover-shade" />
      </view>
      <view class="top">
        <text :class="['type', task.taskType === 'NEED' ? 'type-need' : 'type-offer']">
          {{ task.taskType === 'NEED' ? '🌱 Ta需要' : '🌻 Ta能帮' }}
        </text>
        <text class="status">{{ task.status === 'OPEN' ? '等待回应' : task.status }}</text>
      </view>
      <text class="title">{{ task.title }}</text>
      <text class="content">{{ task.content }}</text>
      <view class="meta">
        <view class="meta-item">
          <text class="meta-label">悬赏</text>
          <text class="meta-value">{{ task.rewardPoints }} 积分</text>
        </view>
        <view class="meta-line" />
        <view class="meta-item">
          <text class="meta-label">截止</text>
          <text class="meta-value small">{{ task.expiresAt }}</text>
        </view>
      </view>
      <view v-if="images.length" class="task-images">
        <image v-for="image in images" :key="image.id" :src="image.url" mode="aspectFill" class="task-image" />
      </view>
    </view>

    <view class="card" v-if="auth.user?.id === task.publisherId && applications.length">
      <view class="section-row">
        <view>
          <text class="section-kicker">WHO WANTS TO HELP</text>
          <text class="section">收到的申请</text>
        </view>
        <text class="count">{{ applications.length }} 位同学</text>
      </view>
      <view v-for="application in applications" :key="application.id" class="application">
        <view class="applicant-row">
          <view class="avatar">{{ (application.applicantNickname || '同学').slice(0, 1) }}</view>
          <view class="applicant-copy">
            <text class="applicant">{{ application.applicantNickname || `用户 #${application.applicantId}` }}</text>
            <text :class="['cert', application.certificationStatus === 'APPROVED' ? 'ok' : 'no']">
              {{ application.certificationStatus === 'APPROVED' ? '✓ 已认证' : '未认证' }}
            </text>
          </view>
          <button
            v-if="application.status === 'PENDING' && task.status === 'OPEN'"
            size="mini"
            class="accept"
            @click="accept(application)"
          >
            选 TA
          </button>
        </view>
        <text class="message">{{ application.message || '未填写附言' }}</text>
      </view>
    </view>

    <view class="card apply-card" v-if="auth.user?.id !== task.publisherId && task.status === 'OPEN'">
      <view class="section-row">
        <view>
          <text class="section-kicker">SAY HELLO</text>
          <text class="section">申请任务</text>
        </view>
        <text class="count">认真介绍自己，更容易被选中</text>
      </view>
      <textarea v-model="applyMessage" class="textarea"
                :placeholder="task.taskType === 'NEED' ? '介绍一下你能怎么帮忙' : '说明你为什么需要这个帮助'" />
      <button class="action" @click="apply">发送申请</button>
    </view>

    <view class="card actions" v-if="auth.user?.id === (task.taskType === 'NEED' ? task.acceptedUserId : task.publisherId)">
      <text class="section">接下来的小步骤</text>
      <button v-if="task.status === 'MATCHED'" class="action" @click="start">开始任务</button>
      <button v-if="task.status === 'IN_PROGRESS'" class="action sun" @click="submit">提交完成</button>
    </view>

    <view class="card actions" v-if="auth.user?.id === (task.taskType === 'NEED' ? task.publisherId : task.acceptedUserId)">
      <text class="section">确认与评价</text>
      <button v-if="task.status === 'SUBMITTED'" class="action" @click="confirm">确认完成</button>
      <button v-if="task.status === 'COMPLETED'" class="action sun" @click="review">给 TA 一个好评</button>
    </view>

    <view class="card contact-card" v-if="auth.user?.id === task.publisherId || auth.user?.id === task.acceptedUserId">
      <view>
        <text class="section">想再聊聊细节？</text>
        <text class="contact-note">文字和图片都可以，私信里慢慢说。</text>
      </view>
      <button class="contact" @click="contact">私信对方</button>
    </view>

    <view class="card comments">
      <view class="section-row">
        <view>
          <text class="section-kicker">QUESTIONS &amp; NOTES</text>
          <text class="section">留言</text>
        </view>
        <text class="count">{{ comments.length }} 条</text>
      </view>
      <view v-for="comment in comments" :key="comment.id" class="comment">
        <view class="comment-avatar">☺</view>
        <view class="comment-body">
          <text class="comment-user">用户 #{{ comment.userId }}</text>
          <text class="comment-content">{{ comment.content }}</text>
        </view>
      </view>
      <view class="comment-input">
        <input v-model="commentText" placeholder="补充说明或提问..." />
        <button size="mini" class="send-comment" @click="addComment">发送</button>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.detail-hero {
  position: relative;
  margin-bottom: 22rpx;
  padding: 270rpx 30rpx 28rpx;
  border-radius: 34rpx;
  overflow: hidden;
  background: #ffffff;
  border: 1rpx solid #e5f0e6;
  box-shadow: 0 18rpx 46rpx rgb(45 82 58 / 7%);
}

.hero-cover,
.hero-cover-shade {
  position: absolute;
  left: 0;
  right: 0;
  top: 0;
  height: 300rpx;
  width: 100%;
}

.hero-cover-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: center 58%;
}

.hero-cover-shade {
  background: linear-gradient(180deg, rgb(18 75 52 / 18%) 0%, rgb(255 255 255 / 0%) 46%, #ffffff 100%);
}

.detail-hero::after {
  content: "";
  position: absolute;
  width: 200rpx;
  height: 200rpx;
  right: -90rpx;
  bottom: -100rpx;
  border-radius: 50%;
  background: rgb(220 252 231 / 50%);
}

.top {
  position: relative;
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 6rpx;
}

.type {
  padding: 6rpx 16rpx;
  border-radius: 999rpx;
  font-size: 20rpx;
  font-weight: 600;
  box-shadow: 0 6rpx 16rpx rgb(30 80 52 / 12%);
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
  padding: 5rpx 13rpx;
  border-radius: 999rpx;
  background: #fff9e7;
  color: #b38a24;
  font-size: 19rpx;
  box-shadow: 0 6rpx 16rpx rgb(30 80 52 / 8%);
}

.title {
  position: relative;
  display: block;
  margin: 22rpx 0 12rpx;
  color: #1d3d2e;
  font-size: 41rpx;
  font-weight: 800;
  line-height: 1.4;
  letter-spacing: -1rpx;
}

.content {
  position: relative;
  display: block;
  color: #6e8477;
  font-size: 24rpx;
  line-height: 1.8;
}

.meta {
  position: relative;
  display: flex;
  align-items: center;
  gap: 20rpx;
  margin-top: 26rpx;
  padding-top: 20rpx;
  border-top: 1rpx dashed #e9f1e9;
}

.meta-item {
  display: flex;
  flex-direction: column;
  gap: 5rpx;
}

.meta-label {
  color: #9bafa2;
  font-size: 18rpx;
}

.meta-value {
  color: #cf9821;
  font-size: 27rpx;
  font-weight: 800;
}

.meta-value.small {
  color: #688073;
  font-size: 20rpx;
  font-weight: 500;
}

.meta-line {
  width: 1rpx;
  height: 40rpx;
  background: #e9f1e9;
}

.task-images {
  position: relative;
  display: flex;
  gap: 12rpx;
  margin-top: 20rpx;
  flex-wrap: wrap;
}

.task-image {
  width: 200rpx;
  height: 200rpx;
  border-radius: 18rpx;
}

.section-row {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 16rpx;
  margin-bottom: 18rpx;
}

.section-kicker {
  display: block;
  margin-bottom: 4rpx;
  color: #9db0a3;
  font-size: 16rpx;
  letter-spacing: 2rpx;
}

.section {
  display: block;
  color: #284838;
  font-size: 28rpx;
  font-weight: 800;
}

.count {
  color: #9aafa1;
  font-size: 18rpx;
}

.application {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
  padding: 20rpx 0;
  border-bottom: 1rpx dashed #edf3ec;
}

.application:last-child {
  border-bottom: none;
}

.applicant-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.avatar {
  width: 54rpx;
  height: 54rpx;
  display: grid;
  place-items: center;
  border-radius: 18rpx;
  background: linear-gradient(145deg, #2fb96a, #17854c);
  color: #fff;
  font-size: 23rpx;
  font-weight: 700;
}

.applicant-copy {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 8rpx;
}

.applicant {
  color: #2f4e3f;
  font-size: 24rpx;
  font-weight: 700;
}

.cert {
  padding: 3rpx 10rpx;
  border-radius: 999rpx;
  font-size: 17rpx;
}

.ok {
  background: #e9f9ec;
  color: #1e8c50;
}

.no {
  background: #f3f6f3;
  color: #93a499;
}

.accept {
  margin: 0;
  padding: 0 18rpx;
  height: 48rpx;
  line-height: 48rpx;
  border-radius: 999rpx;
  background: #eaf9ee;
  color: #1e8f53;
  font-size: 19rpx;
  font-weight: 700;
}

.message {
  padding-left: 66rpx;
  color: #7d9185;
  font-size: 22rpx;
  line-height: 1.6;
}

.textarea {
  width: 100%;
  min-height: 160rpx;
  padding: 20rpx;
  box-sizing: border-box;
  margin-bottom: 18rpx;
  border-radius: 18rpx;
  background: #f7fbf5;
  border: 1rpx solid #e6f0e6;
  font-size: 23rpx;
  color: #375243;
}

.action {
  height: 82rpx;
  border-radius: 18rpx;
  background: linear-gradient(135deg, #28b96c, #158d4d);
  color: #fff;
  font-size: 26rpx;
  font-weight: 700;
  box-shadow: 0 14rpx 28rpx rgb(24 145 80 / 18%);
}

.action.sun {
  background: linear-gradient(135deg, #edbf55, #d69a26);
  box-shadow: 0 14rpx 28rpx rgb(190 137 28 / 18%);
}

.actions {
  display: flex;
  flex-direction: column;
  gap: 14rpx;
}

.contact-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18rpx;
}

.contact-note {
  display: block;
  margin-top: 5rpx;
  color: #92a79a;
  font-size: 19rpx;
}

.contact {
  flex: none;
  margin: 0;
  padding: 0 24rpx;
  height: 62rpx;
  line-height: 62rpx;
  border-radius: 999rpx;
  background: #eefaf0;
  color: #238e55;
  font-size: 21rpx;
}

.comment {
  display: flex;
  gap: 12rpx;
  padding: 16rpx 0;
  border-bottom: 1rpx dashed #edf3ec;
}

.comment-avatar {
  width: 42rpx;
  height: 42rpx;
  flex: none;
  display: grid;
  place-items: center;
  border-radius: 50%;
  background: #f2f8f0;
  color: #6a9879;
  font-size: 18rpx;
}

.comment-body {
  display: flex;
  flex-direction: column;
  gap: 4rpx;
}

.comment-user {
  color: #a0b1a5;
  font-size: 17rpx;
}

.comment-content {
  color: #476253;
  font-size: 23rpx;
  line-height: 1.6;
}

.comment-input {
  display: flex;
  gap: 10rpx;
  margin-top: 16rpx;
}

.comment-input input {
  flex: 1;
  height: 66rpx;
  padding: 0 22rpx;
  border-radius: 999rpx;
  background: #f7fbf5;
  border: 1rpx solid #e6f0e6;
  font-size: 22rpx;
}

.send-comment {
  margin: 0;
  padding: 0 22rpx;
  height: 66rpx;
  line-height: 66rpx;
  border-radius: 999rpx;
  background: #eaf9ee;
  color: #1e8f53;
  font-size: 20rpx;
}
</style>
