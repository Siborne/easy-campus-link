<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { adminApi, type Announcement } from '@/api'

const rows = ref<Announcement[]>([])
const form = reactive({ title: '', content: '', schoolId: 1 })

const load = async () => {
  rows.value = await adminApi.announcements(form.schoolId)
}

const create = async () => {
  if (!form.title.trim() || !form.content.trim()) {
    ElMessage.warning('标题和内容不能为空')
    return
  }
  await adminApi.createAnnouncement({ ...form })
  ElMessage.success('公告已发布')
  form.title = ''
  form.content = ''
  await load()
}

onMounted(load)
</script>

<template>
  <div class="page">
    <div class="page-head"><div><span class="eyebrow">EASY CAMPUS · OPERATIONS</span><h2 class="page-title">公告管理</h2></div></div>
    <div class="announcement-grid">
      <div class="card compose-card">
        <span class="compose-tag">NEW NOTICE</span>
        <h3>写一条温暖的公告</h3>
        <p>公告会出现在同学们的小程序首页，简短、清楚就好。</p>
        <div class="form">
          <el-input v-model="form.title" size="large" placeholder="公告标题" />
          <el-input v-model="form.content" type="textarea" :rows="5" placeholder="公告内容" />
          <el-button type="primary" @click="create">发布公告</el-button>
        </div>
      </div>
      <div class="card tips-card">
        <span class="tips-icon">🌱</span>
        <h3>公告小贴士</h3>
        <p>开学季可以提醒大家写清时间、地点；考试周可以鼓励资料共享。</p>
        <div class="tip-line"><span>01</span>标题控制在 20 字以内</div>
        <div class="tip-line"><span>02</span>正文说清楚时间和范围</div>
        <div class="tip-line"><span>03</span>重要公告尽量提前一天发布</div>
      </div>
    </div>
    <el-table :data="rows" class="surface">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="title" label="标题" />
      <el-table-column prop="status" label="状态" width="110" />
      <el-table-column prop="publishedAt" label="发布时间" width="190" />
    </el-table>
  </div>
</template>

<style scoped>
.announcement-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.4fr) minmax(280px, 0.6fr);
  gap: 18px;
  margin-bottom: 20px;
}

.compose-card {
  background:
    radial-gradient(circle at 100% 0%, rgb(254 243 199 / 50%), transparent 38%),
    rgb(255 255 255 / 90%);
}

.compose-tag {
  color: #2f9d62;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 1.5px;
}

.compose-card h3,
.tips-card h3 {
  margin: 8px 0 6px;
  color: #244437;
  font-size: 19px;
}

.compose-card > p,
.tips-card > p {
  margin: 0 0 18px;
  color: #84998e;
  font-size: 12px;
  line-height: 1.7;
}

.form {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.form .el-button {
  align-self: flex-end;
}

.tips-card {
  background: linear-gradient(160deg, #f4fbf2, #fffdf5);
}

.tips-icon {
  display: grid;
  place-items: center;
  width: 44px;
  height: 44px;
  border-radius: 14px;
  background: #e9f8e5;
  font-size: 20px;
}

.tip-line {
  display: flex;
  gap: 10px;
  padding: 10px 0;
  border-top: 1px dashed #e4efe5;
  color: #5d7568;
  font-size: 11px;
}

.tip-line span {
  color: #b5c7ba;
  font-weight: 700;
}
</style>


