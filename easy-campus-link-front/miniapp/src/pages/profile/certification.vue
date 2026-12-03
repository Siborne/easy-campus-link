<script setup lang="ts">
import { reactive, ref } from 'vue'
import { userApi } from '@/api'
import { pickAndUpload } from '@/utils/upload'

const form = reactive({
  schoolId: 1,
  studentNo: '',
  realName: '',
  className: '',
  evidenceUrl: ''
})
const loading = ref(false)

const uploadEvidence = async () => {
  const urls = await pickAndUpload(1)
  if (urls[0]) {
    form.evidenceUrl = urls[0]
  }
}

const submit = async () => {
  loading.value = true
  try {
    await userApi.certification({ ...form })
    uni.showToast({ title: '已提交认证', icon: 'success' })
    setTimeout(() => uni.navigateBack(), 800)
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <view class="page">
    <view class="cert-hero">
      <text class="cert-eyebrow">A LITTLE TRUST</text>
      <text class="cert-title">让同校的人，<br />更安心地认识你。</text>
      <text class="cert-copy">认证不是门槛。它只是让愿意帮你的人，多一份确定。</text>
      <view class="cert-badge">
        <text class="badge-icon">✓</text>
        <text>认证后展示「已认证」标识</text>
      </view>
    </view>
    <view class="card form">
      <view class="field">
        <text class="field-label">学号</text>
        <input v-model="form.studentNo" class="input" placeholder="请输入你的学号" />
      </view>
      <view class="field">
        <text class="field-label">真实姓名</text>
        <input v-model="form.realName" class="input" placeholder="请输入真实姓名" />
      </view>
      <view class="field">
        <text class="field-label">班级</text>
        <input v-model="form.className" class="input" placeholder="例如 软件2344" />
      </view>
      <view class="field">
        <text class="field-label">认证凭证（可选）</text>
        <view class="evidence" @click="uploadEvidence">
          <image v-if="form.evidenceUrl" :src="form.evidenceUrl" mode="aspectFill" class="evidence-img" />
          <view v-else class="evidence-empty">
            <text class="evidence-icon">＋</text>
            <text>上传学生证 / 学信网截图</text>
            <text class="evidence-hint">图片会加密存储，仅用于审核</text>
          </view>
        </view>
      </view>
      <button class="submit" :loading="loading" @click="submit">提交认证</button>
    </view>
    <view class="card tips">
      <view class="tip">
        <text class="tip-icon">🌱</text>
        <text>未认证也可以浏览、发布和接单。</text>
      </view>
      <view class="tip">
        <text class="tip-icon">✓</text>
        <text>认证通过后会展示标识，发布者会更愿意选择你。</text>
      </view>
      <view class="tip">
        <text class="tip-icon">⌁</text>
        <text>认证资料仅用于校园身份审核，不会公开展示。</text>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.cert-hero {
  position: relative;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
  margin-bottom: 22rpx;
  padding: 30rpx 28rpx;
  border-radius: 32rpx;
  overflow: hidden;
  background:
    radial-gradient(circle at 100% 0%, rgb(248 223 155 / 44%), transparent 38%),
    linear-gradient(155deg, #f1fbf0, #fffdf4);
  border: 1rpx solid #e7f1e2;
}

.cert-eyebrow {
  color: #8ca095;
  font-size: 17rpx;
  font-weight: 700;
  letter-spacing: 3rpx;
}

.cert-title {
  color: #1d3d2e;
  font-size: 39rpx;
  font-weight: 800;
  line-height: 1.42;
  letter-spacing: -1rpx;
}

.cert-copy {
  color: #80968a;
  font-size: 22rpx;
  line-height: 1.65;
}

.cert-badge {
  display: flex;
  align-items: center;
  gap: 8rpx;
  width: fit-content;
  margin-top: 8rpx;
  padding: 8rpx 16rpx;
  border-radius: 999rpx;
  background: #fff;
  color: #2b8e58;
  font-size: 19rpx;
  box-shadow: 0 8rpx 20rpx rgb(51 91 64 / 8%);
}

.badge-icon {
  width: 26rpx;
  height: 26rpx;
  display: grid;
  place-items: center;
  border-radius: 50%;
  background: #e9f9ec;
  font-size: 16rpx;
  font-weight: 700;
}

.form {
  display: flex;
  flex-direction: column;
  gap: 22rpx;
}

.field {
  display: flex;
  flex-direction: column;
  gap: 9rpx;
}

.field-label {
  padding-left: 4rpx;
  color: #5f7a69;
  font-size: 21rpx;
  font-weight: 600;
}

.input {
  height: 82rpx;
  padding: 0 22rpx;
  border-radius: 18rpx;
  background: #f7fbf5;
  border: 1rpx solid #e6f0e6;
  color: #375243;
  font-size: 24rpx;
}

.evidence {
  min-height: 160rpx;
  background: #fafdf9;
  border: 2rpx dashed #d7e7d9;
  border-radius: 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.evidence-img {
  width: 100%;
  height: 260rpx;
}

.evidence-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6rpx;
  color: #789483;
  font-size: 21rpx;
}

.evidence-icon {
  width: 48rpx;
  height: 48rpx;
  display: grid;
  place-items: center;
  border-radius: 15rpx;
  background: #eef9ef;
  color: #48a76d;
  font-size: 27rpx;
}

.evidence-hint {
  color: #a7b8ab;
  font-size: 17rpx;
}

.submit {
  height: 88rpx;
  margin-top: 4rpx;
  border-radius: 20rpx;
  background: linear-gradient(135deg, #28b96c, #158d4d);
  color: #fff;
  font-size: 28rpx;
  font-weight: 700;
  box-shadow: 0 16rpx 30rpx rgb(24 145 80 / 20%);
}

.tips {
  display: flex;
  flex-direction: column;
  gap: 14rpx;
  background: #fbfdf8;
}

.tip {
  display: flex;
  gap: 10rpx;
  color: #758b7d;
  font-size: 21rpx;
  line-height: 1.6;
}

.tip-icon {
  flex: none;
  color: #43a56a;
}
</style>
