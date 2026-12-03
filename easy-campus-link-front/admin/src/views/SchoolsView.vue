<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { adminApi, type School } from '@/api'

const rows = ref<School[]>([])
const editing = ref<number | null>(null)
const form = reactive({
  name: '',
  city: '',
  address: '',
  logoUrl: '',
  status: 'ENABLED',
  maxTaskDays: 30,
  autoCertification: false
})

const load = async () => {
  rows.value = await adminApi.schools()
}

const reset = () => {
  editing.value = null
  Object.assign(form, {
    name: '', city: '', address: '', logoUrl: '',
    status: 'ENABLED', maxTaskDays: 30, autoCertification: false
  })
}

const edit = (row: School) => {
  editing.value = row.id
  Object.assign(form, {
    name: row.name, city: row.city || '', address: row.address || '',
    logoUrl: row.logoUrl || '', status: row.status,
    maxTaskDays: row.maxTaskDays, autoCertification: row.autoCertification
  })
}

const submit = async () => {
  if (!form.name.trim()) {
    ElMessage.warning('学校名称不能为空')
    return
  }
  if (editing.value) {
    await adminApi.updateSchool(editing.value, { ...form })
    ElMessage.success('已更新')
  } else {
    await adminApi.createSchool({ ...form })
    ElMessage.success('已创建')
  }
  reset()
  await load()
}

onMounted(load)
</script>

<template>
  <div class="page">
    <div class="page-head"><div><span class="eyebrow">EASY CAMPUS · OPERATIONS</span><h2 class="page-title">学校管理</h2><p class="page-subtitle">平台运营总控，学校管理员作为校园大使负责本校日常。</p></div></div>
    <div class="card form">
      <div class="form-intro">
        <span class="soft-tag">{{ editing ? '编辑学校' : '添加学校' }}</span>
        <h3>把互助的种子种进更多校园</h3>
        <p>平台管理员创建学校后，可为本校配置校园大使与任务期限。</p>
      </div>
      <div class="form-fields">
        <label>学校名称<el-input v-model="form.name" placeholder="例如 示例大学" /></label>
        <label>城市<el-input v-model="form.city" placeholder="所在城市" /></label>
        <label>地址<el-input v-model="form.address" placeholder="详细地址" /></label>
        <label>Logo 地址（可选）<el-input v-model="form.logoUrl" placeholder="https://..." /></label>
        <label>最大任务期限（天）<el-input-number v-model="form.maxTaskDays" :min="1" :max="365" controls-position="right" /></label>
        <label>状态
          <el-select v-model="form.status">
            <el-option label="启用" value="ENABLED" />
            <el-option label="停用" value="DISABLED" />
          </el-select>
        </label>
        <label class="switch-field">
          <span>自动认证</span>
          <el-switch v-model="form.autoCertification" active-text="开启后提交即通过" />
        </label>
      </div>
      <div class="buttons">
        <el-button type="primary" @click="submit">{{ editing ? '保存修改' : '新增学校' }}</el-button>
        <el-button v-if="editing" @click="reset">取消</el-button>
      </div>
    </div>
    <el-table :data="rows" class="surface">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="name" label="学校" />
      <el-table-column prop="city" label="城市" width="120" />
      <el-table-column prop="maxTaskDays" label="最大天数" width="110" />
      <el-table-column prop="status" label="状态" width="100" />
      <el-table-column label="自动认证" width="100">
        <template #default="{ row }">{{ row.autoCertification ? '是' : '否' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button link type="primary" @click="edit(row)">编辑</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<style scoped>
.form {
  display: flex;
  flex-direction: column;
  gap: 20px;
  margin-bottom: 20px;
}

.form-intro h3 {
  margin: 10px 0 5px;
  color: #244437;
  font-size: 18px;
}

.form-intro p {
  margin: 0;
  color: #8ba095;
  font-size: 12px;
}

.form-fields {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
}

.form-fields label {
  display: flex;
  flex-direction: column;
  gap: 7px;
  color: #60776a;
  font-size: 12px;
}

.switch-field {
  justify-content: center;
}

.buttons {
  display: flex;
  gap: 10px;
}
</style>


