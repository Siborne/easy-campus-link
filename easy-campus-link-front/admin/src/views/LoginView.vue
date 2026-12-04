<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { adminApi } from '@/api'
import campusLogin from '@/assets/admin-login-campus.jpg'

const router = useRouter()
const loading = ref(false)
const captchaImage = ref('')
const form = reactive({
  account: 'admin',
  password: 'password123',
  captchaKey: '',
  captchaCode: ''
})

const loadCaptcha = async () => {
  const key = crypto.randomUUID()
  form.captchaKey = key
  const result = await adminApi.captcha(key)
  captchaImage.value = result.image
}

const submit = async () => {
  loading.value = true
  try {
    const result = await adminApi.login(form)
    localStorage.setItem('campus_admin_token', result.token)
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } finally {
    loading.value = false
    await loadCaptcha()
  }
}

onMounted(loadCaptcha)
</script>

<template>
  <div class="login-page">
    <div class="ambient ambient-one" />
    <div class="ambient ambient-two" />
    <div class="login-shell">
      <section class="story">
        <img class="story-photo" :src="campusLogin" alt="校园里同学们互相帮助的场景">
        <span class="story-shade" />
        <div class="brand">
          <span class="brand-mark">校</span>
          <span>Easy Campus Link</span>
        </div>
        <p class="eyebrow">CAMPUS MUTUAL AID</p>
        <h1>让校园里的小事<br />找到恰好能帮忙的人</h1>
        <p class="story-copy">
          一个更轻、更温暖的校园互助空间。Ta需要，Ta能帮，
          每一次举手之劳都值得被认真看见。
        </p>
        <div class="story-points">
          <div><strong>9</strong><span>位同学正在互助</span></div>
          <div><strong>8</strong><span>件校园小事</span></div>
          <div><strong>100</strong><span>初始互助积分</span></div>
        </div>
        <div class="quote">
          <span>“</span>
          <p>你顺手的一次帮忙，可能是别人今天最轻松的一刻。</p>
        </div>
      </section>

      <div class="login-card">
        <div class="hero">
          <span class="leaf">✿</span>
          <h2>欢迎回来</h2>
          <p>登录校园互助运营台，继续守护每一份善意。</p>
        </div>
        <el-form label-position="top" @submit.prevent="submit">
          <el-form-item label="账号">
            <el-input v-model="form.account" size="large" autocomplete="username" />
          </el-form-item>
          <el-form-item label="密码">
            <el-input
              v-model="form.password"
              size="large"
              type="password"
              show-password
              autocomplete="current-password"
            />
          </el-form-item>
          <el-form-item label="图形验证码">
            <div class="captcha-row">
              <el-input
                v-model="form.captchaCode"
                size="large"
                maxlength="4"
                placeholder="输入 4 位验证码"
                @keyup.enter="submit"
              />
              <img :src="captchaImage" alt="验证码" @click="loadCaptcha" />
            </div>
          </el-form-item>
          <el-button type="primary" native-type="submit" :loading="loading" class="submit" size="large">
            进入运营台
          </el-button>
        </el-form>
        <div class="hint-row">
          <span class="dot" />
          <p class="hint">本地演示账号：admin / password123</p>
        </div>
      </div>
    </div>
    <p class="footer-note">Easy Campus Link · 校园互助平台运营后台</p>
  </div>
</template>

<style scoped>
.login-page {
  position: relative;
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: 40px;
  overflow: hidden;
  background:
    linear-gradient(125deg, rgb(240 253 244 / 90%), rgb(254 252 232 / 82%)),
    #f7faf4;
}

.ambient {
  position: absolute;
  border-radius: 50%;
  filter: blur(2px);
  pointer-events: none;
}

.ambient-one {
  width: 520px;
  height: 520px;
  top: -220px;
  right: -110px;
  background: radial-gradient(circle, rgb(134 239 172 / 44%), transparent 68%);
}

.ambient-two {
  width: 420px;
  height: 420px;
  bottom: -190px;
  left: -90px;
  background: radial-gradient(circle, rgb(247 215 116 / 40%), transparent 68%);
}

.login-shell {
  position: relative;
  z-index: 1;
  width: min(1080px, 100%);
  display: grid;
  grid-template-columns: 1.1fr 0.9fr;
  gap: 28px;
  align-items: stretch;
}

.story {
  position: relative;
  display: flex;
  flex-direction: column;
  padding: 48px;
  border-radius: 32px;
  color: #f3fff7;
  background: #165d40;
  box-shadow: 0 30px 80px rgb(24 68 45 / 24%);
  overflow: hidden;
}

.story-photo,
.story-shade {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
}

.story-photo {
  object-fit: cover;
  object-position: center;
}

.story-shade {
  background:
    radial-gradient(circle at 88% 10%, rgb(247 215 116 / 20%), transparent 34%),
    linear-gradient(120deg, rgb(12 76 50 / 95%) 0%, rgb(17 91 60 / 88%) 48%, rgb(24 108 70 / 50%) 100%);
}

.story > *:not(.story-photo):not(.story-shade) {
  position: relative;
  z-index: 1;
}

.story::after {
  content: "";
  position: absolute;
  z-index: 1;
  width: 360px;
  height: 360px;
  right: -120px;
  bottom: -160px;
  border-radius: 50%;
  border: 1px solid rgb(255 255 255 / 16%);
  box-shadow:
    0 0 0 40px rgb(255 255 255 / 5%),
    0 0 0 90px rgb(255 255 255 / 4%);
}

.brand {
  display: flex;
  align-items: center;
  gap: 11px;
  font-size: 14px;
  font-weight: 600;
  position: relative;
  z-index: 2;
}

.brand-mark {
  width: 38px;
  height: 38px;
  display: grid;
  place-items: center;
  border-radius: 12px;
  color: #14532d;
  background: linear-gradient(145deg, #fbe7a1, #f2bf4d);
  font-weight: 800;
}

.eyebrow {
  margin: 64px 0 16px;
  color: #f7d774;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 3px;
}

.story h1 {
  margin: 0;
  font-size: 43px;
  line-height: 1.3;
  letter-spacing: -0.6px;
}

.story-copy {
  max-width: 410px;
  margin: 22px 0 0;
  color: rgb(231 250 238 / 72%);
  font-size: 14px;
  line-height: 1.9;
}

.story-points {
  display: flex;
  gap: 38px;
  margin-top: 44px;
}

.story-points strong {
  display: block;
  color: #f8dfa0;
  font-size: 26px;
}

.story-points span {
  display: block;
  margin-top: 5px;
  color: rgb(226 248 235 / 56%);
  font-size: 11px;
}

.quote {
  display: flex;
  gap: 8px;
  margin-top: auto;
  padding-top: 54px;
  color: rgb(232 250 239 / 62%);
}

.quote span {
  color: #f7d774;
  font-family: Georgia, serif;
  font-size: 32px;
  line-height: 1;
}

.quote p {
  margin: 0;
  font-size: 12px;
  line-height: 1.8;
}

.login-card {
  align-self: center;
  padding: 44px 40px 34px;
  border-radius: 28px;
  background: rgb(255 255 255 / 92%);
  border: 1px solid rgb(255 255 255 / 80%);
  box-shadow: 0 26px 70px rgb(55 92 66 / 14%);
  backdrop-filter: blur(18px);
}

.hero .leaf {
  display: grid;
  place-items: center;
  width: 42px;
  height: 42px;
  margin-bottom: 18px;
  border-radius: 14px;
  background: #ecfdf3;
  color: #16a34a;
  font-size: 19px;
}

.hero h2 {
  margin: 0;
  color: #18332a;
  font-size: 27px;
  letter-spacing: -0.4px;
}

.hero p {
  margin: 9px 0 28px;
  color: #7b9185;
  font-size: 13px;
}

.captcha-row {
  display: flex;
  gap: 12px;
  width: 100%;
}

.captcha-row img {
  height: 42px;
  width: 132px;
  flex: none;
  cursor: pointer;
  border-radius: 10px;
  border: 1px solid #e6f0e9;
  background: #f7faf4;
}

.submit {
  width: 100%;
  height: 46px;
  margin-top: 10px;
  border-radius: 12px;
  font-size: 14px;
}

.hint-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 26px;
  padding-top: 18px;
  border-top: 1px dashed #e4efe7;
}

.hint-row .dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #f5c451;
}

.hint {
  margin: 0;
  color: #93a69b;
  font-size: 11px;
}

.footer-note {
  position: absolute;
  bottom: 22px;
  margin: 0;
  color: #9aada2;
  font-size: 11px;
  letter-spacing: 0.4px;
}

@media (max-width: 900px) {
  .login-shell {
    grid-template-columns: 1fr;
  }

  .story {
    display: none;
  }
}
</style>
