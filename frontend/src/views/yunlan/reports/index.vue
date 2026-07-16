<template>
  <div class="p-1">
    <div class="art-custom-card panel">
      <div class="panel-header">
        <span class="panel-title">报表生成</span>
        <div class="flex items-center gap-2">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            value-format="YYYY-MM-DD"
            range-separator="至"
            style="width: 250px"
          />
          <el-select v-model="granularity" style="width: 90px">
            <el-option label="日" value="DAY" />
            <el-option label="周" value="WEEK" />
            <el-option label="月" value="MONTH" />
          </el-select>
        </div>
      </div>
      <el-table :data="configs" v-loading="loading" size="small" stripe>
        <el-table-column prop="reportCode" label="报表编码" width="160" />
        <el-table-column prop="reportName" label="报表名称" />
        <el-table-column prop="reportType" label="类型" width="100" />
        <el-table-column prop="metricCodes" label="包含指标" show-overflow-tooltip />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button
              v-auth="'analysis:reports:export'"
              link
              type="primary"
              :loading="generating === row.reportCode"
              @click="generate(row)"
            >
              生成下载
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="art-custom-card panel mt-3">
      <div class="panel-header">
        <span class="panel-title">生成记录</span>
        <el-button size="small" @click="loadTasks">刷新</el-button>
      </div>
      <el-table :data="tasks" size="small" stripe>
        <el-table-column prop="taskNo" label="任务编号" width="180" />
        <el-table-column prop="reportName" label="报表名称" />
        <el-table-column prop="bizDateStart" label="开始日期" width="110" />
        <el-table-column prop="bizDateEnd" label="结束日期" width="110" />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag
              :type="row.status === 2 ? 'success' : row.status === 3 ? 'danger' : 'info'"
              size="small"
            >
              {{ ({ 0: '排队中', 1: '生成中', 2: '成功', 3: '失败' } as any)[row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="finishTime" label="完成时间" width="170">
          <template #default="{ row }">{{
            row.finishTime ? String(row.finishTime).replace('T', ' ') : '-'
          }}</template>
        </el-table-column>
        <el-table-column prop="errorMessage" label="失败原因" show-overflow-tooltip />
      </el-table>
    </div>
  </div>
</template>

<script setup lang="ts">
  import { onMounted, ref } from 'vue'
  import { ElMessage } from 'element-plus'
  import { analysisGet, downloadExcel } from '@/api/yunlan'

  defineOptions({ name: 'ReportsCenter' })

  const fmt = (d: Date) => d.toISOString().slice(0, 10)
  const start = new Date()
  start.setDate(start.getDate() - 29)
  const dateRange = ref<[string, string]>([fmt(start), fmt(new Date())])
  const granularity = ref('DAY')

  const loading = ref(false)
  const generating = ref('')
  const configs = ref<any[]>([])
  const tasks = ref<any[]>([])

  const loadConfigs = async () => {
    loading.value = true
    try {
      configs.value = await analysisGet('/api/reports/configs')
    } finally {
      loading.value = false
    }
  }

  const loadTasks = async () => {
    tasks.value = await analysisGet('/api/reports/tasks')
  }

  const generate = async (row: any) => {
    generating.value = row.reportCode
    try {
      await downloadExcel(
        '/api/reports/generate',
        {
          reportCode: row.reportCode,
          startDate: dateRange.value?.[0],
          endDate: dateRange.value?.[1],
          timeGranularity: granularity.value
        },
        `${row.reportName}.xlsx`
      )
      ElMessage.success('报表已生成下载')
      loadTasks()
    } catch (e: any) {
      ElMessage.error(e?.message || '生成失败')
    } finally {
      generating.value = ''
    }
  }

  onMounted(() => {
    loadConfigs()
    loadTasks()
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
