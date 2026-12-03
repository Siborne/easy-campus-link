<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminApi, type Category } from '@/api'

const rows = ref<Category[]>([])
const editing = ref<number | null>(null)
const form = reactive({ name: '', taskType: 'BOTH', sortNo: 0, enabled: true })

const load = async () => {
  rows.value = await adminApi.categories()
}

const reset = () => {
  editing.value = null
  Object.assign(form, { name: '', taskType: 'BOTH', sortNo: 0, enabled: true })
}

const edit = (row: Category) => {
  editing.value = row.id
  Object.assign(form, {
    name: row.name, taskType: row.taskType, sortNo: row.sortNo, enabled: row.enabled
  })
}

const submit = async () => {
  if (!form.name.trim()) {
    ElMessage.warning('分类名称不能为空')
    return
  }
  if (editing.value) {
    await adminApi.updateCategory(editing.value, { ...form })
  } else {
    await adminApi.createCategory({ ...form })
  }
  ElMessage.success('已保存')
  reset()
  await load()
}

const remove = async (row: Category) => {
  await ElMessageBox.confirm(`确定删除分类「${row.name}」？`, '确认')
  await adminApi.deleteCategory(row.id)
  ElMessage.success('已删除')
  await load()
}

onMounted(load)
</script>

<template>
  <div class="page">
    <div class="page-head"><div><span class="eyebrow">EASY CAMPUS · OPERATIONS</span><h2 class="page-title">分类管理</h2></div></div>
    <div class="card form">
      <div class="form-copy">
        <span class="soft-tag">{{ editing ? '正在编辑分类' : '新增分类' }}</span>
        <p>用清晰的分类，让同学们更快找到彼此。</p>
      </div>
      <el-input v-model="form.name" placeholder="分类名称，例如 取快递" />
      <el-select v-model="form.taskType">
        <el-option label="两类通用" value="BOTH" />
        <el-option label="Ta需要" value="NEED" />
        <el-option label="Ta能帮" value="OFFER" />
      </el-select>
      <el-input-number v-model="form.sortNo" :min="0" controls-position="right" />
      <el-switch v-model="form.enabled" active-text="启用" />
      <el-button type="primary" @click="submit">{{ editing ? '保存修改' : '新增分类' }}</el-button>
      <el-button v-if="editing" @click="reset">取消</el-button>
    </div>
    <el-table :data="rows" class="surface">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="name" label="名称" />
      <el-table-column prop="taskType" label="类型" width="110" />
      <el-table-column prop="sortNo" label="排序" width="90" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">{{ row.enabled ? '启用' : '停用' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="140">
        <template #default="{ row }">
          <el-button link type="primary" @click="edit(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<style scoped>
.form {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  align-items: center;
  margin-bottom: 20px;
}

.form-copy {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 4px;
}

.form-copy p {
  margin: 0;
  color: #8ba095;
  font-size: 12px;
}
</style>


