<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()

const menuGroups = [
  {
    label: '概览',
    items: [{ path: '/dashboard', title: '数据看板', icon: '◒' }]
  },
  {
    label: '社区运营',
    items: [
      { path: '/users', title: '用户管理', icon: '☺' },
      { path: '/tasks', title: '任务管理', icon: '✿' },
      { path: '/certifications', title: '学生认证', icon: '✓' },
      { path: '/reports', title: '举报处理', icon: '!' }
    ]
  },
  {
    label: '内容与激励',
    items: [
      { path: '/announcements', title: '公告管理', icon: '⌁' },
      { path: '/rankings', title: '榜单管理', icon: '♛' }
    ]
  },
  {
    label: '平台设置',
    items: [
      { path: '/schools', title: '学校管理', icon: '⌂' },
      { path: '/categories', title: '分类管理', icon: '❖' },
      { path: '/configs', title: '系统配置', icon: '⚙' },
      { path: '/audit-logs', title: '审计日志', icon: '≡' }
    ]
  }
]

const currentTitle = computed(() => {
  for (const group of menuGroups) {
    const item = group.items.find((entry) => entry.path === route.path)
    if (item) return item.title
  }
  return '运营后台'
})

const logout = () => {
  localStorage.removeItem('campus_admin_token')
  router.push('/login')
}
</script>

<template>
  <el-container class="shell">
    <el-aside width="248px" class="aside">
      <div class="brand">
        <div class="brand-mark">校</div>
        <div>
          <strong>Easy Campus</strong>
          <span>校园互助运营台</span>
        </div>
      </div>

      <nav class="menu">
        <section v-for="group in menuGroups" :key="group.label" class="menu-group">
          <p class="menu-label">{{ group.label }}</p>
          <router-link
            v-for="item in group.items"
            :key="item.path"
            :to="item.path"
            :class="['menu-item', { active: route.path === item.path }]"
          >
            <span class="menu-icon">{{ item.icon }}</span>
            <span>{{ item.title }}</span>
          </router-link>
        </section>
      </nav>

      <div class="aside-footer">
        <div class="ambassador">
          <span class="dot" />
          <div>
            <strong>校园大使在线</strong>
            <span>让每一次互助被看见</span>
          </div>
        </div>
      </div>
    </el-aside>

    <el-container class="main-shell">
      <el-header class="header">
        <div>
          <p class="crumb">Easy Campus Link / {{ currentTitle }}</p>
          <h1 class="current-title">{{ currentTitle }}</h1>
        </div>
        <div class="header-actions">
          <div class="season">
            <span class="sun" />
            <span>今日校园 · 晴朗</span>
          </div>
          <el-button round @click="logout">退出登录</el-button>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.shell {
  min-height: 100vh;
  background: transparent;
}

.aside {
  position: sticky;
  top: 0;
  height: 100vh;
  padding: 26px 18px 22px;
  display: flex;
  flex-direction: column;
  color: #fff;
  background:
    radial-gradient(circle at 100% 0%, rgb(247 215 116 / 30%), transparent 42%),
    linear-gradient(165deg, #1d7a4b 0%, #176344 52%, #124b3a 100%);
  box-shadow: 12px 0 40px rgb(24 51 42 / 10%);
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 4px 10px 26px;
}

.brand-mark {
  width: 42px;
  height: 42px;
  display: grid;
  place-items: center;
  border-radius: 14px;
  background: linear-gradient(145deg, #fbe7a1, #f2bf4d);
  color: #14532d;
  font-size: 19px;
  font-weight: 800;
  box-shadow: 0 10px 22px rgb(9 44 30 / 28%);
}

.brand strong {
  display: block;
  font-size: 15px;
  letter-spacing: 0.3px;
}

.brand span {
  display: block;
  margin-top: 3px;
  color: rgb(226 245 232 / 66%);
  font-size: 11px;
}

.menu {
  flex: 1;
  overflow: auto;
  padding-right: 2px;
}

.menu-group + .menu-group {
  margin-top: 20px;
}

.menu-label {
  margin: 0 0 7px;
  padding: 0 12px;
  color: rgb(220 245 227 / 46%);
  font-size: 10px;
  letter-spacing: 1.8px;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 11px;
  padding: 10px 12px;
  border-radius: 11px;
  color: rgb(235 250 239 / 80%);
  font-size: 13px;
  text-decoration: none;
  transition: background 160ms ease, transform 160ms ease;
}

.menu-item:hover {
  background: rgb(255 255 255 / 9%);
  transform: translateX(2px);
}

.menu-item.active {
  background: linear-gradient(100deg, rgb(255 255 255 / 20%), rgb(247 215 116 / 18%));
  color: #fff;
  box-shadow: inset 0 0 0 1px rgb(255 255 255 / 13%);
}

.menu-icon {
  width: 22px;
  text-align: center;
  color: #f6d675;
  font-size: 14px;
}

.aside-footer {
  padding-top: 18px;
}

.ambassador {
  display: flex;
  gap: 10px;
  padding: 13px;
  border-radius: 14px;
  background: rgb(255 255 255 / 8%);
  border: 1px solid rgb(255 255 255 / 10%);
}

.ambassador .dot {
  width: 8px;
  height: 8px;
  margin-top: 5px;
  border-radius: 50%;
  background: #f7d774;
  box-shadow: 0 0 0 5px rgb(247 215 116 / 14%);
}

.ambassador strong {
  display: block;
  font-size: 12px;
}

.ambassador span:last-child {
  display: block;
  margin-top: 3px;
  color: rgb(225 246 232 / 55%);
  font-size: 10px;
}

.main-shell {
  min-width: 0;
}

.header {
  height: auto;
  padding: 25px 34px 14px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: transparent;
}

.crumb {
  margin: 0 0 5px;
  color: #8aa094;
  font-size: 11px;
  letter-spacing: 0.4px;
}

.current-title {
  margin: 0;
  color: #18332a;
  font-size: 24px;
  letter-spacing: -0.4px;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.season {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 14px;
  border-radius: 999px;
  background: rgb(255 255 255 / 68%);
  border: 1px solid rgb(221 235 224 / 85%);
  color: #63796e;
  font-size: 12px;
}

.sun {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: #f5c451;
  box-shadow: 0 0 0 4px rgb(245 196 81 / 18%);
}

.main {
  padding: 0;
  background: transparent;
}
</style>
