<script setup lang="ts">
import { onShow } from '@dcloudio/uni-app'
import { ref } from 'vue'
import { notificationApi } from '@/api'

const rows = ref<any[]>([])

const load = async () => {
  rows.value = await notificationApi.list()
}

const read = async (row: any) => {
  if (!row.readAt) {
    await notificationApi.read(row.id)
    await load()
  }
}

onShow(load)
</script>

<template>
  <view class="page">
    <view class="notice-head">
      <text class="notice-eyebrow">A LITTLE NOTE</text>
      <text class="notice-title">有人回应了<br />你的小小请求。</text>
    </view>
    <view v-for="row in rows" :key="row.id" :class="['card', { unread: !row.readAt }]" @click="read(row)">
      <view class="row">
        <view class="title-wrap">
          <text class="dot" v-if="!row.readAt" />
          <text class="title">{{ row.title }}</text>
        </view>
        <text class="time">{{ row.createdAt }}</text>
      </view>
      <text class="content">{{ row.content }}</text>
    </view>
    <view v-if="!rows.length" class="empty"><text class="empty-icon">🌿</text><text>暂时没有新的消息</text></view>
  </view>
</template>

<style lang="scss" scoped>
.notice-head {
  display: flex;
  flex-direction: column;
  gap: 8rpx;
  margin: 8rpx 10rpx 24rpx;
}

.notice-eyebrow {
  color: #8ca095;
  font-size: 17rpx;
  font-weight: 700;
  letter-spacing: 3rpx;
}

.notice-title {
  color: #1d3d2e;
  font-size: 40rpx;
  font-weight: 800;
  line-height: 1.4;
  letter-spacing: -1rpx;
}

.card {
  display: flex;
  flex-direction: column;
  gap: 10rpx;
}

.card.unread {
  border-left: 7rpx solid #e8b84a;
  background: linear-gradient(105deg, #fffdf5, #ffffff);
}

.row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12rpx;
}

.title-wrap {
  display: flex;
  align-items: center;
  gap: 8rpx;
}

.dot {
  width: 10rpx;
  height: 10rpx;
  border-radius: 50%;
  background: #e8b84a;
}

.title {
  color: #2c4a3b;
  font-size: 25rpx;
  font-weight: 700;
}

.time {
  flex: none;
  color: #a0b1a6;
  font-size: 18rpx;
}

.content {
  color: #7b9184;
  font-size: 23rpx;
  line-height: 1.65;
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
