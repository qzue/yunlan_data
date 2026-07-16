<template>
  <div class="p-1">
    <div class="art-custom-card panel">
      <div class="panel-header">
        <span class="panel-title">Excel 数据导入</span>
      </div>
      <el-form inline>
        <el-form-item label="导入类型">
          <el-select v-model="importType" style="width: 180px">
            <el-option v-for="t in types" :key="t.type" :label="t.name" :value="t.type" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="needsOwner && !isSales" label="数据归属销售">
          <el-select
            v-model="ownerSalesUserId"
            filterable
            placeholder="请选择销售"
            style="width: 220px"
          >
            <el-option
              v-for="u in salesUsers"
              :key="u.id"
              :label="`${u.name}（${u.deptName || '-'}）`"
              :value="u.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button v-auth="'data:import:view'" @click="downloadTemplate">下载模板</el-button>
        </el-form-item>
        <el-form-item>
          <el-upload
            :show-file-list="false"
            :auto-upload="false"
            accept=".xlsx"
            @change="onFileChange"
          >
            <el-button v-auth="'data:import:upload'" type="primary" :loading="uploading">
              选择文件并导入
            </el-button>
          </el-upload>
        </el-form-item>
      </el-form>
      <el-alert
        type="info"
        :closable="false"
        title="线索和订单必须归属到销售：销售本人导入时固定归本人，其他导入人员需显式选择权限范围内的销售；单次最多 5000 行"
      />
    </div>

    <div class="art-custom-card panel mt-3">
      <div class="panel-header">
        <span class="panel-title">导入任务记录</span>
        <el-button size="small" @click="loadTasks">刷新</el-button>
      </div>
      <el-table :data="tasks" v-loading="loading" size="small" stripe>
        <el-table-column prop="taskNo" label="任务编号" width="180" />
        <el-table-column prop="importType" label="类型" width="110" />
        <el-table-column prop="fileName" label="文件名" show-overflow-tooltip />
        <el-table-column prop="totalCount" label="总行数" width="80" />
        <el-table-column prop="successCount" label="成功" width="70" />
        <el-table-column prop="failCount" label="失败" width="70" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag
              :type="
                row.status === 2
                  ? 'success'
                  : row.status === 3
                    ? 'warning'
                    : row.status === 4
                      ? 'danger'
                      : 'info'
              "
              size="small"
            >
              {{
                ({ 0: '待处理', 1: '处理中', 2: '成功', 3: '部分失败', 4: '失败' } as any)[
                  row.status
                ]
              }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="summaryRefreshed" label="汇总" width="80">
          <template #default="{ row }">{{
            row.summaryRefreshed === 1 ? '已刷新' : '待刷新'
          }}</template>
        </el-table-column>
        <el-table-column prop="operatorName" label="操作人" width="90" />
        <el-table-column prop="finishedTime" label="完成时间" width="165">
          <template #default="{ row }">{{
            row.finishedTime ? String(row.finishedTime).replace('T', ' ') : '-'
          }}</template>
        </el-table-column>
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button v-if="row.failCount > 0" link type="primary" @click="showErrors(row)"
              >错误明细</el-button
            >
            <el-button
              v-if="row.failCount > 0"
              v-auth="'data:import:error-download'"
              link
              type="warning"
              @click="downloadErrors(row)"
            >
              错误文件
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="errorDialog" title="导入错误明细" width="760px">
      <el-table :data="errors" size="small" max-height="420">
        <el-table-column prop="rowNum" label="行号" width="70" />
        <el-table-column prop="columnName" label="出错列" width="110" />
        <el-table-column prop="errorType" label="类型" width="110" />
        <el-table-column prop="errorMessage" label="错误原因" show-overflow-tooltip />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
  import { computed, onMounted, ref } from 'vue'
  import { ElMessage } from 'element-plus'
  import { analysisGet, downloadExcel } from '@/api/yunlan'
  import { ensureCsrfToken } from '@/utils/http'
  import { useUserStore } from '@/store/modules/user'

  defineOptions({ name: 'DataImport' })

  const types = ref<any[]>([])
  const importType = ref('LEAD')
  const ownerSalesUserId = ref<number>()
  const salesUsers = ref<any[]>([])
  const uploading = ref(false)
  const loading = ref(false)
  const tasks = ref<any[]>([])
  const errors = ref<any[]>([])
  const errorDialog = ref(false)
  const userStore = useUserStore()
  const isSales = computed(() => userStore.info?.roles?.includes('SALES') === true)
  const needsOwner = computed(() => importType.value === 'LEAD' || importType.value === 'ORDER')

  const loadTasks = async () => {
    loading.value = true
    try {
      tasks.value = await analysisGet('/api/data/import/tasks')
    } finally {
      loading.value = false
    }
  }

  const downloadTemplate = () =>
    downloadExcel('/api/data/import/template', { type: importType.value }, '导入模板.xlsx')

  const onFileChange = async (file: any) => {
    if (!file?.raw) return
    if (needsOwner.value && !isSales.value && !ownerSalesUserId.value) {
      ElMessage.warning('请先选择数据归属销售')
      return
    }
    uploading.value = true
    try {
      const form = new FormData()
      form.append('file', file.raw)
      const ownerParam = ownerSalesUserId.value ? `&ownerSalesUserId=${ownerSalesUserId.value}` : ''
      const res = await fetch(`/api/data/import/upload?type=${importType.value}${ownerParam}`, {
        method: 'POST',
        credentials: 'same-origin',
        headers: { 'X-XSRF-TOKEN': await ensureCsrfToken() },
        body: form
      })
      const body = await res.json()
      if (body.code !== 200) {
        throw new Error(body.msg || '导入失败')
      }
      const task = body.data
      if (task.status === 2) {
        ElMessage.success(`导入成功 ${task.successCount} 行，汇总已刷新`)
      } else {
        ElMessage.warning(
          `导入完成：成功 ${task.successCount} 行 / 失败 ${task.failCount} 行，可查看错误明细`
        )
      }
      loadTasks()
    } catch (e: any) {
      ElMessage.error(e?.message || '导入失败')
    } finally {
      uploading.value = false
    }
  }

  const showErrors = async (row: any) => {
    errors.value = await analysisGet(`/api/data/import/tasks/${row.id}/errors`)
    errorDialog.value = true
  }

  const downloadErrors = (row: any) =>
    downloadExcel(`/api/data/import/tasks/${row.id}/error-file`, {}, '导入错误明细.xlsx')

  onMounted(async () => {
    types.value = await analysisGet('/api/data/import/types')
    if (!isSales.value) {
      salesUsers.value = await analysisGet('/api/common/options/sales-users')
    }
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
