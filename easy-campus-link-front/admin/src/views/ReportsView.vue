<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminApi, type Report } from '@/api'

const rows = ref<Report[]>([])
const status = ref('PENDING')

const load = async () => {
  rows.value = await adminApi.reports(status.value)
}

const handle = async (row: Report) => {
  const result = window.prompt('请输入处理结果') || '已核实并处理'
  await ElMessageBox.confirm('确定提交处理结果？', '确认')
  await adminApi.handleReport(row.id, result)
  ElMessage.success('已处理')
  await load()
}

onMounted(load)
</script>

<template>
  <div class="page">
    <div class="page-head"><div><span class="eyebrow">EASY CAMPUS · OPERATIONS</span><h2 class="page-title">举报处理</h2><p class="page-subtitle">认真对待每一条反馈，让互助社区保持温柔而清晰。</p></div></div>
    <div class="toolbar">
      <el-select v-model="status" @change="load">
        <el-option label="待处理" value="PENDING" />
        <el-option label="已处理" value="HANDLED" />
      </el-select>
      <el-button @click="load">刷新</el-button>
    </div>
    <el-table :data="rows" class="surface">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="targetType" label="对象类型" width="120" />
      <el-table-column prop="targetId" label="对象ID" width="100" />
      <el-table-column prop="reason" label="举报原因" />
      <el-table-column prop="status" label="状态" width="100" />
      <el-table-column label="操作" width="110">
        <template #default="{ row }">
          <el-button v-if="row.status === 'PENDING'" link type="primary" @click="handle(row)">处理</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>


