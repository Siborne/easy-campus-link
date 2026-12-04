<script setup lang="ts">
import { reactive, ref } from 'vue'
import { authApi } from '@/api'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const mode = ref<'login' | 'register'>('login')
const loading = ref(false)
const form = reactive({
  account: 'student01',
  nickname: '林同学',
  password: 'password123'
})

const submit = async () => {
  loading.value = true
  try {
    const result = mode.value === 'login'
      ? await authApi.login(form.account, form.password)
      : await authApi.register(form.account, form.nickname, form.password)
    auth.setSession(result.token, result.user)
    uni.showToast({ title: mode.value === 'login' ? '登录成功' : '注册成功', icon: 'success' })
    afterLogin(result.user)
  } finally {
    loading.value = false
  }
}

const afterLogin = (user: { certificationStatus?: string }) => {
  const hasToken = Boolean(uni.getStorageSync('campus_token'))
  uni.switchTab({ url: '/pages/home/index' })
  if (hasToken && user.certificationStatus !== 'APPROVED') {
    setTimeout(() => {
      uni.showModal({
        title: '还差一步认证',
        content: '认证后，同校同学会更安心地选择你。现在去完成学生认证吗？',
        confirmText: '去认证',
        cancelText: '稍后',
        success: (result) => {
          if (result.confirm) {
            uni.navigateTo({ url: '/pages/profile/certification' })
          }
        }
      })
    }, 500)
  }
}

const wechatLogin = async () => {
  // #ifdef MP-WEIXIN
  const login = await new Promise<UniApp.LoginRes>((resolve, reject) => {
    uni.login({ provider: 'weixin', success: resolve, fail: reject })
  })
  const result = await authApi.wechat(login.code || 'mock-code', form.nickname)
  auth.setSession(result.token, result.user)
  afterLogin(result.user)
  // #endif
  // #ifndef MP-WEIXIN
  uni.showToast({ title: '微信登录仅在小程序中可用', icon: 'none' })
  // #endif
}
</script>

<template>
  <view class="page login">
    <view class="glow glow-one" />
    <view class="glow glow-two" />

    <view class="hero">
      <image class="hero-photo" src="/static/campus-hero.jpg" mode="aspectFill" />
      <view class="hero-photo-shade" />
      <view class="logo">校</view>
      <text class="brand">EASY CAMPUS</text>
      <text class="title">把小事交给<text class="accent">同校的人</text></text>
      <text class="subtitle">Ta需要，Ta能帮。校园里的举手之劳，也可以很温暖。</text>
    </view>

    <view class="card form">
      <view class="form-head">
        <text class="form-title">{{ mode === 'login' ? '欢迎回来' : '加入小院' }}</text>
        <text class="form-note">{{ mode === 'login' ? '今天也来帮个小忙吧' : '注册后即可发布与接单' }}</text>
      </view>
      <view class="field">
        <text class="field-label">账号</text>
        <input v-model="form.account" class="input" placeholder="请输入账号" />
      </view>
      <view v-if="mode === 'register'" class="field">
        <text class="field-label">昵称</text>
        <input v-model="form.nickname" class="input" placeholder="大家怎么称呼你" />
      </view>
      <view class="field">
        <text class="field-label">密码</text>
        <input v-model="form.password" class="input" password placeholder="请输入密码" />
      </view>
      <button class="primary" :loading="loading" @click="submit">
        {{ mode === 'login' ? '进入校园小院' : '注册并登录' }}
      </button>
      <button class="wechat" @click="wechatLogin">
        <text class="wechat-icon">◎</text>
        微信一键登录
      </button>
      <view class="switch" @click="mode = mode === 'login' ? 'register' : 'login'">
        {{ mode === 'login' ? '第一次来？创建账号' : '已经有账号？去登录' }}
      </view>
      <view class="demo">
        <text class="demo-dot" />
        <text>演示账号 student01 / password123</text>
      </view>
    </view>
    <text class="footer">Easy Campus Link · 让善意在校园里流动</text>
  </view>
</template>

<style lang="scss" scoped>
.login {
  position: relative;
  display: flex;
  flex-direction: column;
  padding: 70rpx 34rpx 40rpx;
  overflow: hidden;
  background:
    radial-gradient(circle at 100% 0%, rgb(248 223 155 / 34%), transparent 34%),
    linear-gradient(160deg, #f2fbf1 0%, #fbfcf2 52%, #f7fbf4 100%);
}

.glow {
  position: absolute;
  border-radius: 50%;
  pointer-events: none;
}

.glow-one {
  width: 380rpx;
  height: 380rpx;
  top: -180rpx;
  right: -120rpx;
  background: radial-gradient(circle, rgb(134 239 172 / 36%), transparent 68%);
}

.glow-two {
  width: 300rpx;
  height: 300rpx;
  bottom: -130rpx;
  left: -100rpx;
  background: radial-gradient(circle, rgb(248 223 155 / 44%), transparent 68%);
}

.hero {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  gap: 14rpx;
  margin: 10rpx 0 34rpx;
  padding: 30rpx 26rpx 34rpx;
  border-radius: 34rpx;
  overflow: hidden;
  background: #1c6d48;
  box-shadow: 0 22rpx 50rpx rgb(26 104 68 / 18%);
}

.hero-photo,
.hero-photo-shade {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
}

.hero-photo {
  object-fit: cover;
  object-position: center;
}

.hero-photo-shade {
  background:
    linear-gradient(180deg, rgb(10 68 45 / 24%) 0%, rgb(10 68 45 / 46%) 100%),
    linear-gradient(115deg, rgb(12 82 54 / 92%) 0%, rgb(19 104 68 / 82%) 52%, rgb(31 121 75 / 52%) 100%);
}

.hero > .logo,
.hero > .brand,
.hero > .title,
.hero > .subtitle {
  position: relative;
  z-index: 1;
}

.logo {
  width: 76rpx;
  height: 76rpx;
  display: grid;
  place-items: center;
  border-radius: 25rpx;
  background: linear-gradient(145deg, #fbe7a1, #f2bf4d);
  color: #14532d;
  font-size: 34rpx;
  font-weight: 800;
  box-shadow: 0 14rpx 28rpx rgb(26 137 78 / 24%);
}

.brand {
  margin-top: 10rpx;
  color: rgb(245 255 248 / 66%);
  font-size: 18rpx;
  font-weight: 700;
  letter-spacing: 4rpx;
}

.title {
  color: #fff;
  font-size: 58rpx;
  font-weight: 800;
  line-height: 1.32;
  letter-spacing: -1rpx;
}

.accent {
  color: #f8dfa0;
}

.subtitle {
  max-width: 540rpx;
  color: rgb(232 250 239 / 68%);
  font-size: 24rpx;
  line-height: 1.75;
}

.form {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  gap: 22rpx;
  padding: 38rpx 32rpx 30rpx;
  border-radius: 36rpx;
  background: rgb(255 255 255 / 92%);
  box-shadow: 0 24rpx 70rpx rgb(51 91 64 / 12%);
}

.form-head {
  display: flex;
  flex-direction: column;
  gap: 6rpx;
  margin-bottom: 6rpx;
}

.form-title {
  color: #1f3e30;
  font-size: 38rpx;
  font-weight: 800;
}

.form-note {
  color: #8ca095;
  font-size: 22rpx;
}

.field {
  display: flex;
  flex-direction: column;
  gap: 10rpx;
}

.field-label {
  padding-left: 4rpx;
  color: #6f8779;
  font-size: 21rpx;
}

.input {
  height: 88rpx;
  padding: 0 26rpx;
  border-radius: 18rpx;
  background: #f6fbf5;
  border: 1rpx solid #e5f0e6;
  color: #254435;
  font-size: 27rpx;
}

button {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10rpx;
  border-radius: 20rpx;
  font-size: 30rpx;
}

.primary {
  height: 92rpx;
  margin-top: 6rpx;
  background: linear-gradient(135deg, #28b96c, #158d4d);
  color: #fff;
  font-weight: 700;
  box-shadow: 0 16rpx 30rpx rgb(24 145 80 / 22%);
}

.wechat {
  height: 88rpx;
  background: #f1fbf2;
  color: #258c56;
  border: 1rpx solid #d8eedc;
}

.wechat-icon {
  font-size: 30rpx;
}

.switch {
  text-align: center;
  color: #249b5c;
  font-size: 23rpx;
}

.demo {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10rpx;
  padding-top: 18rpx;
  border-top: 1rpx dashed #e3efe4;
  color: #9aada0;
  font-size: 19rpx;
}

.demo-dot {
  width: 10rpx;
  height: 10rpx;
  border-radius: 50%;
  background: #f0bd45;
}

.footer {
  position: relative;
  z-index: 1;
  margin-top: 42rpx;
  text-align: center;
  color: #a4b5a8;
  font-size: 19rpx;
  letter-spacing: 1rpx;
}
</style>
