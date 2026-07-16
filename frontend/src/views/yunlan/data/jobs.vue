<template>
  <div class="p-1">
    <div class="art-custom-card panel">
      <div class="panel-header">
        <span class="panel-title">手动重跑汇总</span>
      </div>
      <el-form inline>
        <el-form-item label="日期区间">
          <el-date-picker
            v-model="range"
            type="daterange"
            value-format="YYYY-MM-DD"
            range-separator="至"
            style="width: 260px"
          />
        </el-form-item>
        <el-form-item>
          <el-button v-auth="'data:job:execute'" type="primary" :loading="running" @click="rerun">
            重跑 DWS 汇总
          </el-button>
        </el-form-item>
      </el-form>
      <el-alert
        type="info"
        :closable="false"
        title="重跑 = 删除区间内全部 DWS 汇总后按明细重算（幂等）；导入数据修正后按对应日期重跑即可"
      />
    </div>

    <div class="art-custom-card panel mt-3">
      <div class="panel-header">
        <span class="panel-title">任务执行记录</span>
        <el-button size="small" @click="load">刷新</el-button>
      </div>
      <el-table :data="logs" v-loading="loading" size="small" stripe>
        <el-table-column prop="jobName" label="任务名称" show-overflow-tooltip />
        <el-table-column prop="jobType" label="类型" width="120" />
        <el-table-column prop="triggerType" label="触发方式" width="100">
          <template #default="{ row }">
            {{ ({ 1: '定时调度', 2: '手动触发', 3: '导入触发' } as any)[row.triggerType] }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag
              :type="row.status === 1 ? 'success' : row.status === 2 ? 'danger' : 'info'"
              size="small"
            >
              {{ ({ 0: '运行中', 1: '成功', 2: '失败' } as any)[row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="successCount" label="写入行数" width="100" />
        <el-table-column prop="startTime" label="开始时间" width="165">
          <template #default="{ row }">{{
            String(row.startTime ?? '').replace('T', ' ')
          }}</template>
        </el-table-column>
        <el-table-column prop="endTime" label="结束时间" width="165">
          <template #default="{ row }">{{
            row.endTime ? String(row.endTime).replace('T', ' ') : '-'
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
  import { analysisGet, analysisPost } from '@/api/yunlan'

  defineOptions({ name: 'DataJobs' })

  const fmt = (d: Date) => d.toISOString().slice(0, 10)
  const start = new Date()
  start.setDate(start.getDate() - 6)
  const range = ref<[string, string]>([fmt(start), fmt(new Date())])

  const logs = ref<any[]>([])
  const loading = ref(false)
  const running = ref(false)

  const load = async () => {
    loading.value = true
    try {
      logs.value = await analysisGet('/api/data/jobs/logs')
    } finally {
      loading.value = false
    }
  }

  const rerun = async () => {
    running.value = true
    try {
      const result = await analysisPost('/api/data/jobs/rerun', {
        dateStart: range.value?.[0],
        dateEnd: range.value?.[1]
      })
      ElMessage.success(`重跑完成，写入 ${result.successCount} 行`)
      load()
    } catch (e: any) {
      ElMessage.error(e?.message || '重跑失败')
    } finally {
      running.value = false
    }
  }

  onMounted(load)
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
