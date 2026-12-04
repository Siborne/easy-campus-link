<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminApi, type Task } from '@/api'
import { taskCover } from '@/assets/task-cover'

const loading = ref(false)
const rows = ref<Task[]>([])
const total = ref(0)
const query = reactive({ status: '', page: 1, size: 20 })
const commentsDialog = ref(false)
const comments = ref<any[]>([])
const selectedTask = ref<Task | null>(null)

const load = async () => {
  loading.value = true
  try {
    const result = await adminApi.tasks(query)
    rows.value = result.records
    total.value = result.total
  } finally {
    loading.value = false
  }
}

const close = async (row: Task) => {
  await ElMessageBox.confirm(`确定关闭任务「${row.title}」？`, '确认')
  await adminApi.closeTask(row.id)
  ElMessage.success('已关闭')
  await load()
}

const openComments = async (row: Task) => {
  selectedTask.value = row
  comments.value = await adminApi.comments(row.id)
  commentsDialog.value = true
}

const deleteComment = async (comment: any) => {
  await adminApi.deleteComment(comment.id)
  if (selectedTask.value) {
    comments.value = await adminApi.comments(selectedTask.value.id)
  }
  ElMessage.success('已删除')
}

onMounted(load)
</script>

<template>
  <div class="page">
    <div class="page-head"><div><span class="eyebrow">EASY CAMPUS · OPERATIONS</span><h2 class="page-title">任务管理</h2><p class="page-subtitle">查看 Ta需要 与 Ta能帮 的完整生命周期，必要时温和介入。</p></div></div>
    <div class="toolbar">
      <el-select v-model="query.status" placeholder="全部状态" clearable @change="load">
        <el-option v-for="s in ['OPEN', 'MATCHED', 'IN_PROGRESS', 'SUBMITTED', 'COMPLETED', 'CANCELLED', 'EXPIRED']" :key="s" :label="s" :value="s" />
      </el-select>
      <el-button type="primary" @click="load">刷新</el-button>
    </div>
    <el-table v-loading="loading" :data="rows" class="card">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column label="封面" width="82">
        <template #default="{ row }">
          <img class="task-thumb" :src="taskCover(row)" :alt="row.title">
        </template>
      </el-table-column>
      <el-table-column prop="title" label="标题" />
      <el-table-column prop="taskType" label="类型" width="110">
        <template #default="{ row }">
          <el-tag :type="row.taskType === 'NEED' ? 'warning' : 'success'">
            {{ row.taskType === 'NEED' ? 'Ta需要' : 'Ta能帮' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="130" />
      <el-table-column prop="rewardPoints" label="积分" width="90" />
      <el-table-column prop="publisherId" label="发布者" width="100" />
      <el-table-column label="操作" width="110">
        <template #default="{ row }">
          <el-button link type="primary" @click="openComments(row)">留言</el-button>
          <el-button link type="danger" @click="close(row)">关闭</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination
      v-model:current-page="query.page"
      v-model:page-size="query.size"
      :total="total"
      layout="total, prev, pager, next"
      class="pager"
      @current-change="load"
    />

    <el-dialog v-model="commentsDialog" :title="`任务留言 · ${selectedTask?.title || ''}`" width="600px">
      <el-table :data="comments" height="300">
        <el-table-column prop="userId" label="用户" width="90" />
        <el-table-column prop="content" label="内容" />
        <el-table-column prop="createdAt" label="时间" width="170" />
        <el-table-column label="操作" width="80">
          <template #default="{ row }">
            <el-button link type="danger" @click="deleteComment(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!comments.length" description="暂无留言" />
    </el-dialog>
  </div>
</template>

<style scoped>
.pager {
  margin-top: 16px;
}

.task-thumb {
  width: 48px;
  height: 48px;
  border-radius: 10px;
  object-fit: cover;
  background: #f2f8f3;
  display: block;
}
</style>


