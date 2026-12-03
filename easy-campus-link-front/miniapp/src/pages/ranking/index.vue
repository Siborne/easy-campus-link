<script setup lang="ts">
import { onShow } from '@dcloudio/uni-app'
import { ref } from 'vue'
import { metaApi } from '@/api'

const dimension = ref('points')
const period = ref('WEEK')
const rows = ref<any[]>([])

const load = async () => {
  rows.value = await metaApi.rankings(dimension.value, period.value)
}

onShow(load)
</script>

<template>
  <view class="page">
    <view class="ranking-head">
      <text class="ranking-eyebrow">WARM HEARTS</text>
      <text class="ranking-title">每一份善意，<br />都值得被记住。</text>
      <text class="ranking-copy">积分、完成与好评，记录你在小院里留下的温度。</text>
    </view>
    <view class="tabs">
      <view :class="['tab', { active: dimension === 'points' }]" @click="dimension = 'points'; load()">
        <text class="tab-icon">✦</text>积分榜
      </view>
      <view :class="['tab', { active: dimension === 'completion' }]" @click="dimension = 'completion'; load()">
        <text class="tab-icon">✓</text>完成榜
      </view>
      <view :class="['tab', { active: dimension === 'rating' }]" @click="dimension = 'rating'; load()">
        <text class="tab-icon">♡</text>好评榜
      </view>
    </view>
    <view class="periods">
      <text :class="{ active: period === 'WEEK' }" @click="period = 'WEEK'; load()">本周</text>
      <text :class="{ active: period === 'MONTH' }" @click="period = 'MONTH'; load()">本月</text>
      <text :class="{ active: period === 'ALL' }" @click="period = 'ALL'; load()">总榜</text>
    </view>
    <view class="card board">
      <view v-if="rows.length" class="podium">
        <view v-for="(row, index) in rows.slice(0, 3)" :key="row.userId" :class="['podium-item', `podium-${index + 1}`]">
          <view class="medal">{{ index + 1 }}</view>
          <text class="podium-name">{{ row.nickname }}</text>
          <text class="podium-score">{{ row.score }}</text>
        </view>
      </view>
      <text class="board-kicker">ALL WARM HEARTS</text>
      <view v-for="(row, index) in rows" :key="row.userId" class="row">
        <text :class="['no', `no-${index + 1}`]">{{ index + 1 }}</text>
        <text class="name">{{ row.nickname }}</text>
        <text class="score">{{ row.score }} <text class="unit">积分</text></text>
      </view>
      <view v-if="!rows.length" class="empty">
        <text class="empty-icon">🌱</text>
        <text>榜单还在生长，先去帮一个小忙吧</text>
      </view>
    </view>
    <text class="footer">🌿 本周的每一份热心，都会被记住</text>
  </view>
</template>

<style lang="scss" scoped>
.ranking-head {
  display: flex;
  flex-direction: column;
  gap: 8rpx;
  margin: 8rpx 10rpx 24rpx;
}

.ranking-eyebrow {
  color: #8ca095;
  font-size: 17rpx;
  font-weight: 700;
  letter-spacing: 3rpx;
}

.ranking-title {
  color: #1d3d2e;
  font-size: 42rpx;
  font-weight: 800;
  line-height: 1.4;
  letter-spacing: -1rpx;
}

.ranking-copy {
  color: #81968a;
  font-size: 22rpx;
  line-height: 1.6;
}

.tabs {
  display: flex;
  gap: 10rpx;
}

.tab {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 5rpx;
  background: #fff;
  padding: 18rpx 8rpx;
  border-radius: 18rpx;
  border: 1rpx solid #e7f1e7;
  color: #71887a;
  font-size: 22rpx;
}

.tab.active {
  background: linear-gradient(135deg, #26a762, #18854e);
  color: #fff;
  border-color: transparent;
  box-shadow: 0 12rpx 24rpx rgb(24 133 78 / 18%);
}

.tab-icon {
  color: #e7ba4f;
  font-size: 20rpx;
}

.periods {
  display: flex;
  gap: 8rpx;
  margin: 20rpx 4rpx;
  padding: 6rpx;
  border-radius: 999rpx;
  background: #edf6ec;
  width: fit-content;
}

.periods text {
  padding: 8rpx 22rpx;
  border-radius: 999rpx;
  color: #82978a;
  font-size: 20rpx;
}

.periods .active {
  background: #fff;
  color: #238b54;
  font-weight: 700;
  box-shadow: 0 5rpx 14rpx rgb(41 94 58 / 9%);
}

.board {
  padding: 28rpx 26rpx 18rpx;
}

.podium {
  display: flex;
  justify-content: center;
  align-items: flex-end;
  gap: 14rpx;
  margin: 8rpx 0 30rpx;
}

.podium-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 7rpx;
  padding: 20rpx 10rpx;
  border-radius: 22rpx;
  background: linear-gradient(160deg, #f2fbf3, #ffffff);
  border: 1rpx solid #e6f1e6;
}

.podium-1 {
  padding-top: 30rpx;
  padding-bottom: 30rpx;
  background: linear-gradient(160deg, #fff9e5, #ffffff);
  border-color: #f2e4b4;
}

.medal {
  width: 42rpx;
  height: 42rpx;
  display: grid;
  place-items: center;
  border-radius: 50%;
  background: #fdf0bf;
  color: #a77912;
  font-size: 20rpx;
  font-weight: 800;
}

.podium-2 .medal {
  background: #edf3ee;
  color: #708779;
}

.podium-3 .medal {
  background: #f8e9da;
  color: #a9774d;
}

.podium-name {
  color: #405d4c;
  font-size: 21rpx;
  font-weight: 600;
}

.podium-score {
  color: #1c9356;
  font-size: 27rpx;
  font-weight: 800;
}

.board-kicker {
  display: block;
  margin-bottom: 8rpx;
  color: #a1b2a5;
  font-size: 15rpx;
  letter-spacing: 2rpx;
}

.row {
  display: flex;
  align-items: center;
  gap: 14rpx;
  padding: 18rpx 0;
  border-bottom: 1rpx dashed #edf3ec;
}

.row:last-child {
  border-bottom: none;
}

.no {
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

.no-1 {
  background: #fdf0bf;
  color: #a2740c;
}

.no-2 {
  background: #edf4ee;
  color: #6c8375;
}

.no-3 {
  background: #f8e8d8;
  color: #a97347;
}

.name {
  flex: 1;
  color: #3c5a4b;
  font-size: 25rpx;
}

.score {
  color: #1c9356;
  font-size: 25rpx;
  font-weight: 700;
}

.score .unit {
  color: #9fb0a4;
  font-size: 17rpx;
  font-weight: 400;
}

.empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10rpx;
  text-align: center;
  color: #9aafa1;
  padding: 70rpx;
  font-size: 22rpx;
}

.empty-icon {
  font-size: 42rpx;
}

.footer {
  display: block;
  margin: 24rpx 0 14rpx;
  text-align: center;
  color: #a6b7aa;
  font-size: 18rpx;
  letter-spacing: 1rpx;
}
</style>
