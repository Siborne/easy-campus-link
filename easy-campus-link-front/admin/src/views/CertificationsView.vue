<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminApi, type Certification } from '@/api'

const loading = ref(false)
const rows = ref<Certification[]>([])
const total = ref(0)
const query = reactive({ status: 'PENDING', page: 1, size: 20 })

const load = async () => {
  loading.value = true
  try {
    const result = await adminApi.certifications(query)
    rows.value = result.records
    total.value = result.total
  } finally {
    loading.value = false
  }
}

const review = async (row: Certification, approved: boolean) => {
  const note = approved ? '认证通过' : window.prompt('请输入驳回原因') || '资料不符合要求'
  await ElMessageBox.confirm(`确定${approved ? '通过' : '驳回'}该认证？`, '确认')
  await adminApi.reviewCertification(row.id, approved, note)
  ElMessage.success('已处理')
  await load()
}

onMounted(load)
</script>

<template>
  <div class="page">
    <div class="page-head"><div><span class="eyebrow">EASY CAMPUS · OPERATIONS</span><h2 class="page-title">学生认证</h2><p class="page-subtitle">认证不是门槛，而是让发布者更安心地选择你。</p></div></div>
    <div class="toolbar">
      <el-select v-model="query.status" clearable placeholder="全部状态" @change="load">
        <el-option v-for="s in ['PENDING', 'APPROVED', 'REJECTED']" :key="s" :label="s" :value="s" />
      </el-select>
      <el-button type="primary" @click="load">刷新</el-button>
    </div>
    <el-table v-loading="loading" :data="rows" class="card">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="userId" label="用户" width="90" />
      <el-table-column prop="realName" label="真实姓名" />
      <el-table-column prop="studentNo" label="学号" />
      <el-table-column prop="className" label="班级" />
      <el-table-column prop="status" label="状态" width="110" />
      <el-table-column label="凭证" width="100">
        <template #default="{ row }">
          <el-link v-if="row.evidenceUrl" :href="row.evidenceUrl" target="_blank">查看</el-link>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button link type="success" @click="review(row, true)">通过</el-button>
          <el-button link type="danger" @click="review(row, false)">驳回</el-button>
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
  </div>
</template>

<style scoped>
.pager {
  margin-top: 16px;
}
</style>


