<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminApi, type AdminUser } from '@/api'

const loading = ref(false)
const rows = ref<AdminUser[]>([])
const total = ref(0)
const query = reactive({ keyword: '', page: 1, size: 20 })
const pointsDialog = ref(false)
const selected = ref<AdminUser | null>(null)
const points = ref<any>(null)
const ledger = ref<any[]>([])
const adjust = reactive({ amount: 0, note: '' })

const load = async () => {
  loading.value = true
  try {
    const result = await adminApi.users(query)
    rows.value = result.records
    total.value = result.total
  } finally {
    loading.value = false
  }
}

const disable = async (row: AdminUser) => {
  await ElMessageBox.confirm(`确定禁用用户 ${row.nickname}？`, '确认')
  await adminApi.disableUser(row.id)
  ElMessage.success('已禁用')
  await load()
}

const openPoints = async (row: AdminUser) => {
  selected.value = row
  pointsDialog.value = true
  points.value = await adminApi.userPoints(row.id)
  ledger.value = await adminApi.userLedger(row.id)
}

const submitAdjust = async () => {
  if (!selected.value || !adjust.amount) {
    ElMessage.warning('请输入非 0 调整值')
    return
  }
  points.value = await adminApi.adjustPoints(selected.value.id, adjust.amount, adjust.note)
  ledger.value = await adminApi.userLedger(selected.value.id)
  adjust.amount = 0
  adjust.note = ''
  ElMessage.success('已调整')
}

onMounted(load)
</script>

<template>
  <div class="page">
    <div class="page-head"><div><span class="eyebrow">EASY CAMPUS · OPERATIONS</span><h2 class="page-title">用户管理</h2><p class="page-subtitle">查看同学认证、积分与完成情况，维护一个友善的互助环境。</p></div></div>
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="昵称或账号" clearable @keyup.enter="load" />
      <el-button type="primary" @click="load">查询</el-button>
    </div>
    <el-table v-loading="loading" :data="rows" class="surface">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="account" label="账号" width="140" />
      <el-table-column prop="nickname" label="昵称" />
      <el-table-column prop="certificationStatus" label="认证" width="120">
        <template #default="{ row }">
          <el-tag :type="row.certificationStatus === 'APPROVED' ? 'success' : 'info'">
            {{ row.certificationStatus }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="ratingAvg" label="评分" width="90" />
      <el-table-column prop="completedCount" label="完成数" width="90" />
      <el-table-column prop="status" label="状态" width="100" />
      <el-table-column label="操作" width="110">
        <template #default="{ row }">
          <el-button link type="primary" @click="openPoints(row)">积分</el-button>
          <el-button link type="danger" @click="disable(row)">{{ row.status === 'DISABLED' ? '已禁用' : '禁用' }}</el-button>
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

    <el-dialog v-model="pointsDialog" title="积分管理" width="640px">
      <div v-if="points" class="points-head">
        <span>可用 {{ points.balance }}</span>
        <span>冻结 {{ points.frozen }}</span>
        <span>累计获得 {{ points.totalEarned }}</span>
      </div>
      <div class="adjust">
        <el-input-number v-model="adjust.amount" :min="-1000" :max="1000" />
        <el-input v-model="adjust.note" placeholder="调整原因" />
        <el-button type="primary" @click="submitAdjust">调整</el-button>
      </div>
      <el-table :data="ledger" height="260">
        <el-table-column prop="entryType" label="类型" width="130" />
        <el-table-column prop="amount" label="变动" width="90" />
        <el-table-column prop="balanceAfter" label="余额" width="90" />
        <el-table-column prop="note" label="备注" />
        <el-table-column prop="createdAt" label="时间" width="170" />
      </el-table>
    </el-dialog>
  </div>
</template>

<style scoped>
.pager {
  margin-top: 16px;
}
.points-head {
  display: flex;
  gap: 24px;
  margin-bottom: 16px;
  color: #334155;
}
.adjust {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}
</style>



