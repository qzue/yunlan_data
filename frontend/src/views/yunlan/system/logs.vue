<template>
  <div class="system-list-page art-full-height">
    <div class="system-search art-card-xs"
      ><el-form :model="query" inline @submit.prevent="search">
        <el-form-item label="关键词"
          ><el-input
            v-model="query.keyword"
            clearable
            :placeholder="
              activeTab === 'operation' ? '操作 / 操作人 / 接口 / IP' : '账号 / IP / 信息'
            "
            style="width: 270px"
            @keyup.enter="search"
        /></el-form-item>
        <template v-if="activeTab === 'operation'">
          <el-form-item label="模块"
            ><el-input
              v-model="query.moduleName"
              clearable
              placeholder="全部模块"
              style="width: 150px"
          /></el-form-item>
          <el-form-item label="操作类型"
            ><el-select
              v-model="query.operationType"
              clearable
              placeholder="全部类型"
              style="width: 140px"
              ><el-option
                v-for="t in operationTypes"
                :key="t"
                :label="operationName(t)"
                :value="t" /></el-select
          ></el-form-item>
        </template>
        <el-form-item v-else label="登录类型"
          ><el-select
            v-model="query.loginType"
            clearable
            placeholder="全部类型"
            style="width: 140px"
            ><el-option label="登录" :value="1" /><el-option label="登出" :value="2" /></el-select
        ></el-form-item>
        <el-form-item label="结果"
          ><el-select v-model="query.status" clearable placeholder="全部结果" style="width: 130px"
            ><el-option label="成功" :value="1" /><el-option label="失败" :value="0" /></el-select
        ></el-form-item>
        <el-form-item class="search-actions"
          ><el-button @click="reset">重置</el-button
          ><el-button type="primary" @click="search"
            ><ArtSvgIcon icon="ri:search-line" class="mr-1" />查询</el-button
          ></el-form-item
        >
      </el-form></div
    >
    <el-card class="art-table-card system-table-card log-card">
      <el-tabs v-model="activeTab" class="log-tabs" @tab-change="changeTab"
        ><el-tab-pane v-if="canViewOperation" label="操作日志" name="operation" /><el-tab-pane
          v-if="canViewLogin"
          label="登录日志"
          name="login"
      /></el-tabs>
      <ArtTableHeader :loading="loading" layout="refresh,size,fullscreen,settings" @refresh="load"
        ><template #left
          ><div class="table-heading"
            ><span class="title-mark"></span
            ><div
              ><strong>{{ activeTab === 'operation' ? '操作日志' : '登录日志' }}</strong
              ><small> 共 {{ currentTotal }} 条记录</small></div
            ></div
          ></template
        ></ArtTableHeader
      >
      <ArtTable
        v-if="activeTab === 'operation'"
        :data="opLogs"
        :loading="loading"
        :pagination="opPagination"
        @pagination:size-change="changeOpSize"
        @pagination:current-change="changeOpPage"
      >
        <el-table-column prop="moduleName" label="模块" min-width="120" /><el-table-column
          prop="operationType"
          label="类型"
          width="105"
          ><template #default="{ row }"
            ><el-tag effect="plain">{{ operationName(row.operationType) }}</el-tag></template
          ></el-table-column
        >
        <el-table-column
          prop="operationName"
          label="操作内容"
          min-width="180"
          show-overflow-tooltip
        /><el-table-column prop="operatorName" label="操作人" min-width="110" /><el-table-column
          prop="requestUri"
          label="请求接口"
          min-width="250"
          show-overflow-tooltip
          ><template #default="{ row }"
            ><span class="code-text">{{ row.requestMethod }} {{ row.requestUri }}</span></template
          ></el-table-column
        >
        <el-table-column prop="operatorIp" label="IP 地址" min-width="140" /><el-table-column
          prop="costTime"
          label="耗时"
          width="95"
          align="right"
          ><template #default="{ row }">{{ row.costTime }} ms</template></el-table-column
        >
        <el-table-column prop="status" label="结果" width="90" align="center"
          ><template #default="{ row }"
            ><el-tag :type="row.status === 1 ? 'success' : 'danger'" round>{{
              row.status === 1 ? '成功' : '失败'
            }}</el-tag></template
          ></el-table-column
        >
        <el-table-column prop="createdTime" label="操作时间" min-width="170" fixed="right"
          ><template #default="{ row }">{{
            formatTime(row.createdTime)
          }}</template></el-table-column
        >
      </ArtTable>
      <ArtTable
        v-else
        :data="loginLogs"
        :loading="loading"
        :pagination="loginPagination"
        @pagination:size-change="changeLoginSize"
        @pagination:current-change="changeLoginPage"
      >
        <el-table-column label="账号" min-width="180"
          ><template #default="{ row }"
            ><div class="identity-cell"
              ><span class="identity-avatar">{{
                (row.username || '?').slice(0, 1).toUpperCase()
              }}</span
              ><span class="primary-text">{{ row.username }}</span></div
            ></template
          ></el-table-column
        >
        <el-table-column prop="loginType" label="类型" width="100"
          ><template #default="{ row }">{{
            row.loginType === 1 ? '登录' : '登出'
          }}</template></el-table-column
        ><el-table-column prop="loginIp" label="IP 地址" min-width="160" /><el-table-column
          prop="browser"
          label="浏览器"
          min-width="190"
          show-overflow-tooltip
        />
        <el-table-column
          prop="message"
          label="信息"
          min-width="240"
          show-overflow-tooltip
        /><el-table-column prop="status" label="结果" width="90" align="center"
          ><template #default="{ row }"
            ><el-tag :type="row.status === 1 ? 'success' : 'danger'" round>{{
              row.status === 1 ? '成功' : '失败'
            }}</el-tag></template
          ></el-table-column
        >
        <el-table-column prop="loginTime" label="登录时间" min-width="170" fixed="right"
          ><template #default="{ row }">{{ formatTime(row.loginTime) }}</template></el-table-column
        >
      </ArtTable>
    </el-card>
  </div>
</template>
<script setup lang="ts">
  import { computed, onMounted, reactive, ref } from 'vue'
  import { analysisGet } from '@/api/yunlan'
  import { useUserStore } from '@/store/modules/user'
  defineOptions({ name: 'SystemLogs' })
  const userStore = useUserStore()
  const permissions = computed(() => new Set(userStore.getUserInfo.buttons ?? []))
  const canViewOperation = computed(() => permissions.value.has('system:oplog:view'))
  const canViewLogin = computed(() => permissions.value.has('system:loginlog:view'))
  const activeTab = ref(canViewOperation.value ? 'operation' : 'login'),
    loading = ref(false),
    opLogs = ref<any[]>([]),
    opTotal = ref(0),
    opPage = ref(1),
    opSize = ref(20),
    loginLogs = ref<any[]>([]),
    loginTotal = ref(0),
    loginPage = ref(1),
    loginSize = ref(20)
  const query = reactive<{
    keyword: string
    moduleName: string
    operationType?: string
    loginType?: number
    status?: number
  }>({ keyword: '', moduleName: '' })
  const operationTypes = ['CREATE', 'UPDATE', 'DELETE', 'LOGIN', 'LOGOUT', 'EXPORT', 'IMPORT']
  const operationName = (v: string) =>
    (
      ({
        CREATE: '新增',
        UPDATE: '修改',
        DELETE: '删除',
        LOGIN: '登录',
        LOGOUT: '登出',
        EXPORT: '导出',
        IMPORT: '导入'
      }) as Record<string, string>
    )[v] || v
  const opPagination = computed(() => ({
      current: opPage.value,
      size: opSize.value,
      total: opTotal.value
    })),
    loginPagination = computed(() => ({
      current: loginPage.value,
      size: loginSize.value,
      total: loginTotal.value
    })),
    currentTotal = computed(() =>
      activeTab.value === 'operation' ? opTotal.value : loginTotal.value
    )
  const formatTime = (v: any) => (v ? String(v).replace('T', ' ') : '-')
  const load = async () => {
    if (
      (activeTab.value === 'operation' && !canViewOperation.value) ||
      (activeTab.value === 'login' && !canViewLogin.value)
    ) {
      return
    }
    loading.value = true
    try {
      if (activeTab.value === 'operation') {
        const d = await analysisGet('/api/system/operation-logs', {
          pageNum: opPage.value,
          pageSize: opSize.value,
          keyword: query.keyword || undefined,
          moduleName: query.moduleName || undefined,
          operationType: query.operationType,
          status: query.status
        })
        opLogs.value = d.records
        opTotal.value = d.total
      } else {
        const d = await analysisGet('/api/system/login-logs', {
          pageNum: loginPage.value,
          pageSize: loginSize.value,
          keyword: query.keyword || undefined,
          loginType: query.loginType,
          status: query.status
        })
        loginLogs.value = d.records
        loginTotal.value = d.total
      }
    } finally {
      loading.value = false
    }
  }
  const search = () => {
    if (activeTab.value === 'operation') opPage.value = 1
    else loginPage.value = 1
    load()
  }
  const reset = () => {
    query.keyword = ''
    query.moduleName = ''
    query.operationType = undefined
    query.loginType = undefined
    query.status = undefined
    search()
  }
  const changeTab = () => reset()
  const changeOpPage = (v: number) => {
      opPage.value = v
      load()
    },
    changeOpSize = (v: number) => {
      opSize.value = v
      opPage.value = 1
      load()
    },
    changeLoginPage = (v: number) => {
      loginPage.value = v
      load()
    },
    changeLoginSize = (v: number) => {
      loginSize.value = v
      loginPage.value = 1
      load()
    }
  onMounted(load)
</script>
<style scoped lang="scss">
  @use './system-list';

  .log-card :deep(.el-card__body) {
    padding-top: 4px;
  }

  .log-tabs {
    flex: none;
    margin-bottom: 4px;
  }

  .log-tabs :deep(.el-tabs__header) {
    margin-bottom: 8px;
  }

  .log-tabs :deep(.el-tabs__content) {
    display: none;
  }
</style>
