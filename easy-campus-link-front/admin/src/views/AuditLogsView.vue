<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { adminApi, type AuditLog } from '@/api'

const rows = ref<AuditLog[]>([])
const total = ref(0)
const query = reactive({ action: '', page: 1, size: 20 })

const load = async () => {
  const result = await adminApi.auditLogs(query)
  rows.value = result.records
  total.value = result.total
}

onMounted(load)
</script>

<template>
  <div class="page">
    <div class="page-head"><div><span class="eyebrow">EASY CAMPUS · OPERATIONS</span><h2 class="page-title">审计日志</h2><p class="page-subtitle">关键管理操作都会留下记录，方便回溯与追责。</p></div></div>
    <div class="toolbar">
      <el-input v-model="query.action" placeholder="操作类型，如 CONFIG_UPDATE" clearable />
      <el-button type="primary" @click="load">查询</el-button>
    </div>
    <el-table :data="rows" class="surface">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="actorId" label="操作人" width="100" />
      <el-table-column prop="action" label="操作" width="200" />
      <el-table-column prop="targetType" label="对象类型" width="140" />
      <el-table-column prop="targetId" label="对象ID" width="100" />
      <el-table-column prop="createdAt" label="时间" />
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


