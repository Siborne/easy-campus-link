<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { adminApi, type DashboardMetrics, type RankingRow } from '@/api'
import EChart from '@/components/EChart.vue'
import campusLogin from '@/assets/admin-login-campus.jpg'

const router = useRouter()
const stats = ref<Record<string, number>>({})
const ranking = ref<RankingRow[]>([])
const metrics = ref<DashboardMetrics | null>(null)

onMounted(async () => {
  const [dashboard, top, chartMetrics] = await Promise.all([
    adminApi.dashboard(),
    adminApi.rankings('points', 'WEEK'),
    adminApi.dashboardMetrics()
  ])
  stats.value = dashboard
  ranking.value = top.slice(0, 5)
  metrics.value = chartMetrics
})

const cards = computed(() => [
  { key: 'users', label: '用户总数', note: '校园里的互助伙伴', tone: 'green', icon: '☺' },
  { key: 'tasks', label: '任务总数', note: 'Ta需要 · Ta能帮', tone: 'mint', icon: '✿' },
  { key: 'certifications', label: '待审核认证', note: '给认真互助的同学加个标记', tone: 'sun', icon: '✓' },
  { key: 'reports', label: '待处理举报', note: '让社区保持温柔有序', tone: 'coral', icon: '!' }
])

const trendOption = computed(() => ({
  color: ['#2aa866'],
  tooltip: {
    trigger: 'axis',
    backgroundColor: 'rgb(255 255 255 / 96%)',
    borderColor: '#dceade',
    textStyle: { color: '#355343' }
  },
  grid: { left: 8, right: 18, top: 24, bottom: 8, containLabel: true },
  xAxis: {
    type: 'category',
    boundaryGap: false,
    data: metrics.value?.trend.map((item) => item.day.slice(5)) ?? [],
    axisLine: { lineStyle: { color: '#dceade' } },
    axisTick: { show: false },
    axisLabel: { color: '#90a597', fontSize: 11 }
  },
  yAxis: {
    type: 'value',
    minInterval: 1,
    splitLine: { lineStyle: { color: '#eef5ee', type: 'dashed' } },
    axisLabel: { color: '#9aafa1', fontSize: 10 }
  },
  series: [{
    name: '新发布',
    type: 'line',
    smooth: true,
    symbol: 'circle',
    symbolSize: 7,
    data: metrics.value?.trend.map((item) => item.total) ?? [],
    lineStyle: { width: 3 },
    itemStyle: { borderColor: '#fff', borderWidth: 2 },
    areaStyle: {
      color: {
        type: 'linear',
        x: 0,
        y: 0,
        x2: 0,
        y2: 1,
        colorStops: [
          { offset: 0, color: 'rgb(42 168 102 / 26%)' },
          { offset: 1, color: 'rgb(42 168 102 / 1%)' }
        ]
      }
    }
  }]
}))

const statusLabels: Record<string, string> = {
  OPEN: '等待回应',
  MATCHED: '已匹配',
  IN_PROGRESS: '进行中',
  SUBMITTED: '待确认',
  COMPLETED: '已完成',
  CANCELLED: '已取消',
  EXPIRED: '已过期'
}

const statusOption = computed(() => ({
  color: ['#2aa866', '#f2c455', '#7dc7a2', '#4a9e78', '#c7e4d1', '#e6a39b', '#a8b8ae'],
  tooltip: {
    trigger: 'item',
    formatter: '{b}<br/>{c} 件 · {d}%',
    backgroundColor: 'rgb(255 255 255 / 96%)',
    borderColor: '#dceade',
    textStyle: { color: '#355343' }
  },
  legend: {
    bottom: 0,
    left: 'center',
    icon: 'circle',
    itemWidth: 8,
    itemHeight: 8,
    textStyle: { color: '#71867c', fontSize: 11 }
  },
  series: [{
    type: 'pie',
    radius: ['52%', '74%'],
    center: ['50%', '44%'],
    avoidLabelOverlap: true,
    itemStyle: { borderColor: '#fff', borderWidth: 3, borderRadius: 4 },
    label: { show: false },
    emphasis: { scale: true, scaleSize: 5 },
    data: metrics.value?.statusDistribution.map((item) => ({
      name: statusLabels[item.status] ?? item.status,
      value: item.total
    })) ?? []
  }]
}))

const needCount = computed(() =>
  metrics.value?.typeDistribution.find((item) => item.taskType === 'NEED')?.total ?? 0)
const offerCount = computed(() =>
  metrics.value?.typeDistribution.find((item) => item.taskType === 'OFFER')?.total ?? 0)
</script>

<template>
  <div class="page dashboard">
    <section class="welcome-card">
      <img class="welcome-photo" :src="campusLogin" alt="校园互助场景">
      <span class="welcome-shade" />
      <div>
        <p class="eyebrow">GOOD MORNING · CAMPUS</p>
        <h2>今天也有人在等一句「我来帮你」</h2>
        <p class="welcome-copy">
          这里是校园互助的运营客厅。先看看大家的近况，再去处理需要被看见的小事。
        </p>
        <div class="welcome-actions">
          <el-button type="primary" @click="router.push('/certifications')">去审核认证</el-button>
          <el-button @click="router.push('/tasks')">逛逛任务大厅</el-button>
        </div>
      </div>
      <div class="welcome-art">
        <span class="blob blob-a" />
        <span class="blob blob-b" />
        <span class="leaf-card">🌿</span>
        <div class="art-note">
          <strong>{{ stats.users ?? 0 }}</strong>
          <span>位同学在这里互相帮忙</span>
        </div>
      </div>
    </section>

    <div class="stat-grid">
      <article v-for="card in cards" :key="card.key" :class="['stat', `tone-${card.tone}`]">
        <div class="stat-head">
          <span class="stat-icon">{{ card.icon }}</span>
          <span class="stat-label">{{ card.label }}</span>
        </div>
        <strong>{{ stats[card.key] ?? 0 }}</strong>
        <p>{{ card.note }}</p>
      </article>
    </div>

    <div class="chart-grid">
      <section class="card chart-card">
        <div class="section-head">
          <div>
            <span class="section-kicker">LAST 7 DAYS</span>
            <h3>近 7 天发布趋势</h3>
          </div>
          <span class="soft-tag">每天的新互助</span>
        </div>
        <EChart :option="trendOption" />
      </section>

      <section class="card chart-card">
        <div class="section-head">
          <div>
            <span class="section-kicker">TASK HEALTH</span>
            <h3>任务状态分布</h3>
          </div>
          <span class="soft-tag">完成率 {{ metrics?.completionRate ?? 0 }}%</span>
        </div>
        <EChart :option="statusOption" />
      </section>
    </div>

    <section class="type-strip">
      <div class="type-item">
        <span class="type-icon need">🌱</span>
        <div>
          <strong>{{ needCount }}</strong>
          <span>Ta需要</span>
        </div>
      </div>
      <div class="type-divider" />
      <div class="type-item">
        <span class="type-icon offer">🌻</span>
        <div>
          <strong>{{ offerCount }}</strong>
          <span>Ta能帮</span>
        </div>
      </div>
      <p class="type-note">大厅里的两类内容，共同组成校园互助的日常。</p>
    </section>

    <div class="lower-grid">
      <section class="card todo-card">
        <div class="section-head">
          <div>
            <span class="section-kicker">TODAY'S FOCUS</span>
            <h3>今日待办</h3>
          </div>
          <span class="soft-tag">轻松一点，一件件来</span>
        </div>
        <div class="todo-list">
          <button class="todo-item" @click="router.push('/certifications')">
            <span class="todo-icon mint">✓</span>
            <span>
              <strong>{{ stats.certifications ?? 0 }} 条学生认证待审核</strong>
              <small>通过后，同学们会更容易被信任和选择</small>
            </span>
            <span class="arrow">→</span>
          </button>
          <button class="todo-item" @click="router.push('/reports')">
            <span class="todo-icon sun">!</span>
            <span>
              <strong>{{ stats.reports ?? 0 }} 条举报待处理</strong>
              <small>温柔而坚定地维护社区边界</small>
            </span>
            <span class="arrow">→</span>
          </button>
          <button class="todo-item" @click="router.push('/announcements')">
            <span class="todo-icon leaf">⌁</span>
            <span>
              <strong>发布一条校园公告</strong>
              <small>把本周的小贴士送到每个同学首页</small>
            </span>
            <span class="arrow">→</span>
          </button>
        </div>
      </section>

      <section class="card ranking-card">
        <div class="section-head">
          <div>
            <span class="section-kicker">THIS WEEK</span>
            <h3>本周积分榜</h3>
          </div>
          <el-button link type="primary" @click="router.push('/rankings')">完整榜单</el-button>
        </div>
        <div class="rank-list">
          <div v-for="(row, index) in ranking" :key="row.userId" class="rank-row">
            <span :class="['rank-no', `rank-${index + 1}`]">{{ index + 1 }}</span>
            <span class="rank-name">{{ row.nickname }}</span>
            <span class="rank-score">{{ row.score }} <small>积分</small></span>
          </div>
          <el-empty v-if="!ranking.length" description="本周榜单还在生长" :image-size="70" />
        </div>
      </section>
    </div>
  </div>
</template>

<style scoped>
.dashboard {
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.welcome-card {
  position: relative;
  display: flex;
  justify-content: space-between;
  min-height: 230px;
  padding: 34px 38px;
  border-radius: 26px;
  overflow: hidden;
  color: #f4fff7;
  background: #166345;
  box-shadow: 0 24px 60px rgb(24 82 53 / 20%);
}

.welcome-photo,
.welcome-shade {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
}

.welcome-photo {
  object-fit: cover;
  object-position: center 48%;
}

.welcome-shade {
  background:
    radial-gradient(circle at 88% 12%, rgb(247 215 116 / 20%), transparent 34%),
    linear-gradient(105deg, rgb(15 84 55 / 96%) 0%, rgb(20 99 65 / 90%) 46%, rgb(26 117 74 / 52%) 100%);
}

.welcome-card > div:not(.welcome-art) {
  position: relative;
  z-index: 2;
}

.welcome-card::after {
  content: "";
  position: absolute;
  z-index: 1;
  right: -80px;
  bottom: -160px;
  width: 420px;
  height: 420px;
  border-radius: 50%;
  border: 1px solid rgb(255 255 255 / 12%);
  box-shadow:
    0 0 0 34px rgb(255 255 255 / 5%),
    0 0 0 80px rgb(255 255 255 / 4%);
}

.welcome-card .eyebrow {
  color: #f8dfa0;
}

.welcome-card h2 {
  max-width: 540px;
  margin: 4px 0 12px;
  font-size: 30px;
  line-height: 1.35;
  letter-spacing: -0.4px;
}

.welcome-copy {
  max-width: 540px;
  margin: 0;
  color: rgb(230 250 238 / 70%);
  font-size: 13px;
  line-height: 1.8;
}

.welcome-actions {
  display: flex;
  gap: 10px;
  margin-top: 26px;
}

.welcome-actions :deep(.el-button:not(.el-button--primary)) {
  color: #eafaf0;
  border-color: rgb(255 255 255 / 24%);
  background: rgb(255 255 255 / 8%);
}

.welcome-art {
  position: relative;
  width: 260px;
  flex: none;
}

.blob {
  position: absolute;
  border-radius: 50%;
  background: rgb(255 255 255 / 10%);
}

.blob-a {
  width: 170px;
  height: 170px;
  top: 10px;
  right: 0;
}

.blob-b {
  width: 92px;
  height: 92px;
  right: 135px;
  bottom: 0;
  background: rgb(247 215 116 / 16%);
}

.leaf-card {
  position: absolute;
  top: 36px;
  right: 42px;
  width: 112px;
  height: 112px;
  display: grid;
  place-items: center;
  border-radius: 34px;
  background: rgb(255 255 255 / 13%);
  border: 1px solid rgb(255 255 255 / 16%);
  font-size: 48px;
  transform: rotate(-7deg);
}

.art-note {
  position: absolute;
  right: 24px;
  bottom: 20px;
  width: 158px;
  padding: 14px 16px;
  border-radius: 16px;
  background: rgb(255 255 255 / 90%);
  color: #285b42;
  box-shadow: 0 14px 32px rgb(10 52 34 / 20%);
}

.art-note strong {
  display: block;
  font-size: 25px;
}

.art-note span {
  display: block;
  margin-top: 2px;
  color: #7b9486;
  font-size: 10px;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}

.stat {
  position: relative;
  padding: 20px 22px;
  border-radius: 20px;
  border: 1px solid rgb(220 234 224 / 85%);
  background: rgb(255 255 255 / 88%);
  box-shadow: 0 16px 42px rgb(41 78 55 / 6%);
  overflow: hidden;
}

.stat::after {
  content: "";
  position: absolute;
  width: 94px;
  height: 94px;
  right: -36px;
  top: -38px;
  border-radius: 50%;
  background: var(--tone-soft);
}

.tone-green {
  --tone: #16894a;
  --tone-soft: #dcfce7;
}

.tone-mint {
  --tone: #2b9c78;
  --tone-soft: #d8f5e9;
}

.tone-sun {
  --tone: #b98310;
  --tone-soft: #fef3c7;
}

.tone-coral {
  --tone: #c45c5c;
  --tone-soft: #fee7e2;
}

.stat-head {
  display: flex;
  align-items: center;
  gap: 9px;
}

.stat-icon {
  display: grid;
  place-items: center;
  width: 28px;
  height: 28px;
  border-radius: 9px;
  color: var(--tone);
  background: var(--tone-soft);
  font-weight: 800;
}

.stat-label {
  color: #6e857a;
  font-size: 12px;
}

.stat strong {
  display: block;
  margin: 16px 0 5px;
  color: var(--tone);
  font-size: 32px;
  letter-spacing: -1px;
}

.stat p {
  margin: 0;
  color: #93a69b;
  font-size: 11px;
}

.lower-grid {
  display: grid;
  grid-template-columns: 1.4fr 0.9fr;
  gap: 18px;
}

.chart-grid {
  display: grid;
  grid-template-columns: 1.55fr 0.85fr;
  gap: 18px;
}

.chart-card {
  min-width: 0;
}

.chart-card :deep(.chart) {
  height: 244px;
}

.type-strip {
  display: flex;
  align-items: center;
  gap: 22px;
  padding: 18px 24px;
  border-radius: 20px;
  border: 1px solid rgb(220 234 224 / 85%);
  background: linear-gradient(100deg, rgb(244 251 245 / 96%), rgb(255 252 238 / 88%));
  box-shadow: 0 16px 42px rgb(41 78 55 / 5%);
}

.type-item {
  display: flex;
  align-items: center;
  gap: 11px;
}

.type-icon {
  width: 40px;
  height: 40px;
  display: grid;
  place-items: center;
  border-radius: 13px;
  font-size: 19px;
}

.type-icon.need {
  background: #dcfce7;
}

.type-icon.offer {
  background: #fef3c7;
}

.type-item strong {
  display: block;
  color: #1f5c3f;
  font-size: 23px;
  line-height: 1.1;
}

.type-item span:last-child {
  color: #8da196;
  font-size: 11px;
}

.type-divider {
  width: 1px;
  height: 34px;
  background: #e1ede4;
}

.type-note {
  margin: 0 0 0 auto;
  color: #91a49a;
  font-size: 11px;
}

.section-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 18px;
}

.section-kicker {
  color: #96aa9f;
  font-size: 10px;
  letter-spacing: 1.4px;
}

.section-head h3 {
  margin: 5px 0 0;
  color: #1d3a2d;
  font-size: 18px;
}

.todo-list {
  display: flex;
  flex-direction: column;
  gap: 9px;
}

.todo-item {
  display: flex;
  align-items: center;
  gap: 13px;
  width: 100%;
  padding: 13px 14px;
  border: 1px solid transparent;
  border-radius: 14px;
  background: #f8fbf6;
  text-align: left;
  cursor: pointer;
  transition: border-color 160ms ease, transform 160ms ease, background 160ms ease;
}

.todo-item:hover {
  border-color: #d7e9dc;
  background: #f3faf3;
  transform: translateY(-1px);
}

.todo-icon {
  width: 34px;
  height: 34px;
  flex: none;
  display: grid;
  place-items: center;
  border-radius: 11px;
  font-size: 14px;
  font-weight: 800;
}

.todo-icon.mint {
  color: #178252;
  background: #dcfce7;
}

.todo-icon.sun {
  color: #b1780a;
  background: #fef3c7;
}

.todo-icon.leaf {
  color: #35846a;
  background: #e2f5ec;
}

.todo-item strong {
  display: block;
  color: #2d4a3d;
  font-size: 12px;
}

.todo-item small {
  display: block;
  margin-top: 3px;
  color: #91a49a;
  font-size: 10px;
}

.arrow {
  margin-left: auto;
  color: #9fb3a7;
}

.rank-list {
  display: flex;
  flex-direction: column;
}

.rank-row {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 4px;
  border-bottom: 1px dashed #e8f1ea;
}

.rank-row:last-child {
  border-bottom: none;
}

.rank-no {
  width: 25px;
  height: 25px;
  display: grid;
  place-items: center;
  border-radius: 8px;
  color: #8ba095;
  background: #f2f7f2;
  font-size: 11px;
  font-weight: 700;
}

.rank-1 {
  color: #9a6b00;
  background: #fdf0bf;
}

.rank-2 {
  color: #5f776a;
  background: #e9f1ec;
}

.rank-3 {
  color: #a76e43;
  background: #f8e6d5;
}

.rank-name {
  flex: 1;
  color: #3c584b;
  font-size: 12px;
}

.rank-score {
  color: #16894a;
  font-size: 13px;
  font-weight: 700;
}

.rank-score small {
  color: #9cb0a4;
  font-size: 9px;
  font-weight: 400;
}

@media (max-width: 1280px) {
  .welcome-art {
    display: none;
  }

  .chart-grid {
    grid-template-columns: 1fr;
  }
}
</style>
