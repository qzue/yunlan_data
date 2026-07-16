<template>
  <div class="p-1">
    <div class="art-custom-card panel">
      <div class="panel-header">
        <span class="panel-title">数据质量监控</span>
        <el-button
          v-auth="'data:quality:check'"
          type="primary"
          size="small"
          :loading="checking"
          @click="runCheck"
        >
          立即检查
        </el-button>
      </div>
      <el-table :data="summary" size="small" stripe>
        <el-table-column prop="issueType" label="问题类型" />
        <el-table-column prop="issueLevel" label="级别" width="100">
          <template #default="{ row }">
            <el-tag
              :type="row.issueLevel === 3 ? 'danger' : row.issueLevel === 2 ? 'warning' : 'info'"
              size="small"
            >
              {{ ({ 1: '提示', 2: '警告', 3: '严重' } as any)[row.issueLevel] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="total" label="累计问题数" width="110" />
        <el-table-column prop="pending" label="待处理" width="100" />
      </el-table>
    </div>

    <div class="art-custom-card panel mt-3">
      <div class="panel-header">
        <span class="panel-title">问题明细</span>
        <el-select
          v-model="fixStatus"
          clearable
          placeholder="全部状态"
          style="width: 130px"
          @change="loadIssues"
        >
          <el-option label="未处理" :value="0" />
          <el-option label="已修复" :value="1" />
          <el-option label="已忽略" :value="2" />
        </el-select>
      </div>
      <el-table :data="issues" v-loading="loading" size="small" stripe>
        <el-table-column prop="issueNo" label="问题编号" width="220" show-overflow-tooltip />
        <el-table-column prop="issueType" label="类型" width="140" />
        <el-table-column prop="sourceTable" label="来源表" width="150" />
        <el-table-column prop="sourceId" label="记录ID" width="90" />
        <el-table-column prop="issueDesc" label="问题描述" show-overflow-tooltip />
        <el-table-column prop="fixStatus" label="状态" width="90">
          <template #default="{ row }">
            {{ ({ 0: '未处理', 1: '已修复', 2: '已忽略' } as any)[row.fixStatus] }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140">
          <template #default="{ row }">
            <template v-if="row.fixStatus === 0">
              <el-button
                v-auth="'data:quality:check'"
                link
                type="success"
                @click="mark(row, 'fixed')"
                >已修复</el-button
              >
              <el-button v-auth="'data:quality:check'" link type="info" @click="mark(row, 'ignore')"
                >忽略</el-button
              >
            </template>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup lang="ts">
  import { onMounted, ref } from 'vue'
  import { ElMessage } from 'element-plus'
  import { analysisGet, analysisPost } from '@/api/yunlan'

  defineOptions({ name: 'DataQuality' })

  const summary = ref<any[]>([])
  const issues = ref<any[]>([])
  const fixStatus = ref<number | undefined>()
  const loading = ref(false)
  const checking = ref(false)

  const loadSummary = async () => {
    summary.value = await analysisGet('/api/data/quality/summary')
  }

  const loadIssues = async () => {
    loading.value = true
    try {
      issues.value = await analysisGet('/api/data/quality/issues', { fixStatus: fixStatus.value })
    } finally {
      loading.value = false
    }
  }

  const runCheck = async () => {
    checking.value = true
    try {
      const result = await analysisPost('/api/data/quality/check')
      ElMessage.success(
        `检查完成：订单问题 ${result.orderIssues}，线索问题 ${result.leadIssues}，重复手机号 ${result.duplicatePhones}`
      )
      loadSummary()
      loadIssues()
    } finally {
      checking.value = false
    }
  }

  const mark = async (row: any, action: string) => {
    await analysisPost(`/api/data/quality/issues/${row.id}/${action}`)
    ElMessage.success('已更新')
    loadSummary()
    loadIssues()
  }

  onMounted(() => {
    loadSummary()
    loadIssues()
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
