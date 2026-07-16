<template>
  <div class="p-1">
    <div class="art-custom-card panel">
      <div class="panel-header">
        <span class="panel-title">指标字典（统计口径唯一标准）</span>
        <div class="flex items-center gap-2">
          <el-select
            v-model="category"
            clearable
            placeholder="全部分类"
            style="width: 130px"
            @change="load"
          >
            <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
          </el-select>
          <el-input
            v-model="keyword"
            placeholder="搜索指标名称/编码"
            clearable
            style="width: 200px"
            @change="load"
          />
        </div>
      </div>
      <el-table :data="metrics" v-loading="loading" size="small" stripe>
        <el-table-column prop="metricCode" label="指标编码" width="180" />
        <el-table-column prop="metricName" label="指标名称" width="130" />
        <el-table-column prop="metricCategory" label="分类" width="100" />
        <el-table-column prop="metricUnit" label="单位" width="60" />
        <el-table-column prop="metricDesc" label="业务含义" show-overflow-tooltip />
        <el-table-column prop="calculationRule" label="计算口径" show-overflow-tooltip />
        <el-table-column prop="dataSource" label="数据来源" width="160" />
        <el-table-column label="操作" width="80">
          <template #default="{ row }">
            <el-button v-auth="'analysis:metrics:edit'" link type="primary" @click="openDialog(row)"
              >编辑</el-button
            >
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" title="编辑指标口径" width="560px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="指标编码">
          <el-input v-model="form.metricCode" disabled />
        </el-form-item>
        <el-form-item label="指标名称">
          <el-input v-model="form.metricName" />
        </el-form-item>
        <el-form-item label="单位">
          <el-input v-model="form.metricUnit" style="width: 120px" />
        </el-form-item>
        <el-form-item label="业务含义">
          <el-input v-model="form.metricDesc" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="计算口径">
          <el-input v-model="form.calculationRule" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
  import { onMounted, reactive, ref } from 'vue'
  import { ElMessage } from 'element-plus'
  import { analysisGet, analysisPut } from '@/api/yunlan'

  defineOptions({ name: 'MetricsDict' })

  const loading = ref(false)
  const metrics = ref<any[]>([])
  const categories = ref<string[]>([])
  const category = ref('')
  const keyword = ref('')
  const dialogVisible = ref(false)
  const form = reactive<Record<string, any>>({})

  const load = async () => {
    loading.value = true
    try {
      metrics.value = await analysisGet('/api/metrics', {
        category: category.value || undefined,
        keyword: keyword.value || undefined
      })
    } finally {
      loading.value = false
    }
  }

  const openDialog = (row: any) => {
    Object.assign(form, row)
    dialogVisible.value = true
  }

  const save = async () => {
    await analysisPut(`/api/metrics/${form.id}`, form)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  }

  onMounted(async () => {
    categories.value = await analysisGet('/api/metrics/categories')
    load()
  })
</script>

<style scoped>
  .panel {
    padding: 16px;
    background: var(--art-main-bg-color, var(--el-bg-color));
    border: 1px solid var(--el-border-color-lighter);
    border-radius: 10px;
  }

  .panel-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 12px;
  }

  .panel-title {
    font-size: 14px;
    font-weight: 600;
  }
</style>
