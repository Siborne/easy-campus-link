<script setup lang="ts">
import { onShow } from '@dcloudio/uni-app'
import { onUnmounted, ref } from 'vue'
import { messageApi, type Conversation } from '@/api'
import { useAuthStore } from '@/stores/auth'
import { pickAndUpload } from '@/utils/upload'

const conversations = ref<Conversation[]>([])
const current = ref<Conversation | null>(null)
const messages = ref<any[]>([])
const content = ref('')
const pendingImages = ref<string[]>([])
const auth = useAuthStore()
let socket: UniApp.SocketTask | null = null

const load = async () => {
  conversations.value = await messageApi.conversations()
  if (conversations.value.length) {
    await open(conversations.value[0])
  }
}

const open = async (conversation: Conversation) => {
  current.value = conversation
  messages.value = await messageApi.messages(conversation.id)
  await messageApi.read(conversation.id)
}

const peerId = (conversation: Conversation) =>
  conversation.userLowId === auth.user?.id ? conversation.userHighId : conversation.userLowId

const send = async () => {
  if (!current.value || !content.value.trim()) return
  await messageApi.send(peerId(current.value), content.value, pendingImages.value)
  content.value = ''
  pendingImages.value = []
  messages.value = await messageApi.messages(current.value.id)
}

const addImages = async () => {
  pendingImages.value = [...pendingImages.value, ...(await pickAndUpload(3))]
}

const connect = () => {
  if (!auth.token || socket) return
  const base = import.meta.env.VITE_WS_BASE || 'ws://localhost:8088'
  socket = uni.connectSocket({
    url: `${base}/ws/chat?token=${encodeURIComponent(auth.token)}`,
    complete: () => {}
  })
  socket.onMessage((event) => {
    try {
      const payload = JSON.parse(event.data as string)
      if (payload.type === 'MESSAGE' && current.value) {
        messages.value = [...messages.value, payload.message]
      }
    } catch {
      // ignore malformed frames
    }
  })
}

onShow(async () => {
  await load()
  connect()
})

onUnmounted(() => {
  socket?.close({})
  socket = null
})
</script>

<template>
  <view class="page message-page">
    <view class="message-head">
      <text class="message-eyebrow">A LITTLE CHAT</text>
      <text class="message-title">慢慢说，<br />我在听。</text>
    </view>
    <view
      v-for="conversation in conversations"
      :key="conversation.id"
      :class="['card', 'conversation', { current: current?.id === conversation.id }]"
      @click="open(conversation)"
    >
      <view class="conversation-avatar">☺</view>
      <view class="conversation-copy">
        <text class="conversation-title">与用户 #{{ peerId(conversation) }} 的会话</text>
        <text class="conversation-meta">点击继续聊聊</text>
      </view>
      <text class="conversation-meta badge" v-if="conversation.lowUnread + conversation.highUnread">
        {{ conversation.lowUnread + conversation.highUnread }}
      </text>
    </view>
    <view v-if="!conversations.length" class="card empty">
      <text class="empty-icon">🌿</text>
      <text>还没有会话，去任务详情认识一位同学吧</text>
    </view>

    <view class="card chat" v-if="current">
      <view class="chat-head">
        <view class="chat-avatar">☺</view>
        <view>
          <text class="chat-name">用户 #{{ peerId(current) }}</text>
          <text class="chat-status">同校互助伙伴</text>
        </view>
      </view>
      <view v-for="message in messages" :key="message.id" class="bubble-row">
        <view :class="['bubble', { mine: message.senderId === auth.user?.id }]">
          <text v-if="message.content">{{ message.content }}</text>
          <view v-if="message.imageUrls?.length" class="bubble-images">
            <image v-for="url in message.imageUrls" :key="url" :src="url" mode="aspectFill" class="bubble-image" />
          </view>
        </view>
      </view>
      <view class="send-row">
        <button size="mini" class="image-btn" @click="addImages">＋</button>
        <input v-model="content" class="send-input" placeholder="输入消息" @confirm="send" />
        <button size="mini" class="send-btn" @click="send">发送</button>
      </view>
      <view v-if="pendingImages.length" class="pending-images">
        <image v-for="url in pendingImages" :key="url" :src="url" mode="aspectFill" class="bubble-image" />
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.message-page {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.message-head {
  display: flex;
  flex-direction: column;
  gap: 8rpx;
  margin: 8rpx 10rpx 16rpx;
}

.message-eyebrow {
  color: #8ca095;
  font-size: 17rpx;
  font-weight: 700;
  letter-spacing: 3rpx;
}

.message-title {
  color: #1d3d2e;
  font-size: 40rpx;
  font-weight: 800;
  line-height: 1.4;
  letter-spacing: -1rpx;
}

.conversation {
  display: flex;
  align-items: center;
  gap: 13rpx;
  padding: 20rpx 22rpx;
  border-radius: 24rpx;
}

.conversation.current {
  border-color: #bfe4c8;
  background: linear-gradient(105deg, #f2fbf2, #ffffff);
}

.conversation-avatar,
.chat-avatar {
  width: 56rpx;
  height: 56rpx;
  flex: none;
  display: grid;
  place-items: center;
  border-radius: 18rpx;
  background: #eaf9ee;
  color: #3b9c64;
  font-size: 22rpx;
}

.conversation-copy {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4rpx;
}

.conversation-title {
  color: #31503f;
  font-size: 24rpx;
  font-weight: 700;
}

.conversation-meta {
  color: #a0b1a5;
  font-size: 18rpx;
}

.conversation-meta.badge {
  min-width: 30rpx;
  padding: 2rpx 9rpx;
  border-radius: 999rpx;
  background: #e8b84a;
  color: #fff;
  font-size: 17rpx;
  text-align: center;
}

.empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10rpx;
  text-align: center;
  color: #9aafa1;
  font-size: 22rpx;
  padding: 60rpx;
}

.empty-icon {
  font-size: 42rpx;
}

.chat {
  display: flex;
  flex-direction: column;
  gap: 14rpx;
}

.chat-head {
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding-bottom: 16rpx;
  border-bottom: 1rpx dashed #edf3ec;
}

.chat-name {
  display: block;
  color: #31503f;
  font-size: 23rpx;
  font-weight: 700;
}

.chat-status {
  display: block;
  margin-top: 2rpx;
  color: #a1b3a6;
  font-size: 17rpx;
}

.bubble-row {
  display: flex;
}

.bubble {
  background: #f1faf2;
  padding: 16rpx 22rpx;
  border-radius: 20rpx 20rpx 20rpx 6rpx;
  max-width: 80%;
  color: #456050;
  font-size: 23rpx;
  line-height: 1.6;
}

.bubble.mine {
  margin-left: auto;
  background: linear-gradient(135deg, #d9f5e1, #effbf1);
  border-radius: 20rpx 20rpx 6rpx 20rpx;
  color: #236843;
}

.bubble-images {
  display: flex;
  gap: 8rpx;
  flex-wrap: wrap;
  margin-top: 8rpx;
}
.bubble-image {
  width: 140rpx;
  height: 140rpx;
  border-radius: 12rpx;
}
.image-btn {
  margin: 0;
  padding: 0;
  width: 62rpx;
  height: 62rpx;
  line-height: 62rpx;
  border-radius: 50%;
  background: #f1faf2;
  color: #4a9b6a;
  font-size: 30rpx;
}
.pending-images {
  display: flex;
  gap: 8rpx;
  margin-top: 10rpx;
}
.send-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-top: 14rpx;
}

.send-input {
  flex: 1;
  background: #f7fbf5;
  border: 1rpx solid #e6f0e6;
  border-radius: 999rpx;
  padding: 0 24rpx;
  height: 66rpx;
  font-size: 22rpx;
}

.send-btn {
  margin: 0;
  padding: 0 22rpx;
  height: 62rpx;
  line-height: 62rpx;
  border-radius: 999rpx;
  background: linear-gradient(135deg, #28b96c, #158d4d);
  color: #fff;
  font-size: 20rpx;
}
</style>
