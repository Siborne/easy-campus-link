<script setup lang="ts">
import { onLaunch } from '@dcloudio/uni-app'
import { useAuthStore } from '@/stores/auth'

onLaunch(() => {
  useAuthStore().restore()
})
</script>

<style lang="scss">
page {
  --leaf-900: #14532d;
  --leaf-700: #15803d;
  --leaf-600: #16a34a;
  --leaf-500: #22c55e;
  --leaf-100: #dcfce7;
  --leaf-50: #f0fdf4;
  --sun-500: #f0bd45;
  --sun-300: #f8df9b;
  --sun-100: #fef3c7;
  --ink-900: #1e3a2e;
  --ink-700: #476457;
  --ink-500: #7d9287;
  --line: #e7f0e9;
  background:
    radial-gradient(circle at 100% 0%, rgb(247 215 116 / 20%), transparent 32%),
    radial-gradient(circle at 0% 12%, rgb(187 247 208 / 26%), transparent 34%),
    #f8fbf5;
  color: var(--ink-900);
  font-family: "PingFang SC", "Microsoft YaHei", sans-serif;
}

.page {
  min-height: 100vh;
  padding: 24rpx;
  box-sizing: border-box;
}

.card {
  background: rgb(255 255 255 / 92%);
  border: 1rpx solid rgb(220 235 223 / 88%);
  border-radius: 30rpx;
  padding: 30rpx;
  margin-bottom: 22rpx;
  box-shadow: 0 16rpx 44rpx rgb(45 82 58 / 7%);
}

.btn-primary {
  background: linear-gradient(135deg, #25b466, #158f4e);
  color: #fff;
  border-radius: 999rpx;
}

.muted {
  color: var(--ink-500);
}

.section-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  margin: 34rpx 8rpx 18rpx;
}

.section-head .eyebrow {
  display: block;
  margin-bottom: 5rpx;
  color: #8aa294;
  font-size: 18rpx;
  font-weight: 600;
  letter-spacing: 2rpx;
}

.section-head .title {
  font-size: 36rpx;
  font-weight: 800;
  letter-spacing: -0.5rpx;
}

.section-head .more {
  color: #17945a;
  font-size: 23rpx;
}

.soft-tag {
  display: inline-flex;
  align-items: center;
  padding: 4rpx 13rpx;
  border-radius: 999rpx;
  background: #eefaf0;
  color: #2b8e5b;
  font-size: 19rpx;
  font-weight: 600;
}

button::after {
  border: none;
}
</style>
