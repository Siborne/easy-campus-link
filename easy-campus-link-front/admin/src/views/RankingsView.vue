<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { adminApi, type RankingRow } from '@/api'

const dimension = ref('points')
const period = ref('ALL')
const rows = ref<RankingRow[]>([])

const load = async () => {
  rows.value = await adminApi.rankings(dimension.value, period.value)
}

onMounted(load)
</script>

<template>
  <div class="page">
    <div class="page-head"><div><span class="eyebrow">EASY CAMPUS · OPERATIONS</span><h2 class="page-title">榜单管理</h2><p class="page-subtitle">积分、完成与好评，多维度记录每一份被看见的善意。</p></div></div>
    <div class="toolbar">
      <el-select v-model="dimension" @change="load">
        <el-option label="积分榜" value="points" />
        <el-option label="完成榜" value="completion" />
        <el-option label="好评榜" value="rating" />
      </el-select>
      <el-select v-model="period" @change="load">
        <el-option label="总榜" value="ALL" />
        <el-option label="月榜" value="MONTH" />
        <el-option label="周榜" value="WEEK" />
      </el-select>
    </div>
    <el-table :data="rows" class="surface">
      <el-table-column type="index" label="名次" width="80" />
      <el-table-column prop="userId" label="用户ID" width="100" />
      <el-table-column prop="nickname" label="昵称" />
      <el-table-column prop="score" label="分数" width="120" />
      <el-table-column prop="reviewCount" label="评价数" width="120" />
    </el-table>
  </div>
</template>


