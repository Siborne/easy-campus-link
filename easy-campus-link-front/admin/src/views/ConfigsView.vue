<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { adminApi, type SystemConfig } from '@/api'

const rows = ref<SystemConfig[]>([])

const load = async () => {
  rows.value = await adminApi.configs()
}

const save = async (row: SystemConfig) => {
  await adminApi.updateConfig(row.configKey, row.configValue, row.description)
  ElMessage.success('已保存')
  await load()
}

onMounted(load)
</script>

<template>
  <div class="page">
    <div class="page-head"><div><span class="eyebrow">EASY CAMPUS · OPERATIONS</span><h2 class="page-title">系统配置</h2><p class="page-subtitle">调整自动确认、任务期限与积分规则，保存后对全平台生效。</p></div></div>
    <div class="config-note">
      <span>🌿</span>
      <p>这里的规则会直接影响发单与完成体验，建议先小范围试运行，再逐步放宽。</p>
    </div>
    <el-table :data="rows" class="surface">
      <el-table-column prop="configKey" label="配置键" width="240" />
      <el-table-column label="配置值" width="260">
        <template #default="{ row }">
          <el-input v-model="row.configValue" />
        </template>
      </el-table-column>
      <el-table-column prop="description" label="说明" />
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button link type="primary" @click="save(row)">保存</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<style scoped>
.config-note {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
  padding: 13px 16px;
  border-radius: 14px;
  background: linear-gradient(100deg, #f1fbf2, #fffdf3);
  border: 1px solid #e4f1e3;
  color: #6b8275;
  font-size: 12px;
}

.config-note span {
  font-size: 18px;
}

.config-note p {
  margin: 0;
}
</style>


