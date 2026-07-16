<template>
  <div class="system-list-page art-full-height">
    <div class="system-search art-card-xs">
      <el-form :model="query" inline @submit.prevent="search">
        <el-form-item label="用户信息">
          <el-input
            v-model="query.keyword"
            clearable
            placeholder="账号 / 姓名 / 手机号 / 邮箱"
            style="width: 260px"
            @keyup.enter="search"
          />
        </el-form-item>
        <el-form-item label="所属部门">
          <el-select v-model="query.deptId" clearable placeholder="全部部门" style="width: 180px">
            <el-option v-for="d in depts" :key="d.id" :label="d.deptName ?? d.name" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="账号状态">
          <el-select v-model="query.status" clearable placeholder="全部状态" style="width: 140px">
            <el-option label="启用" :value="1" /><el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item class="search-actions">
          <el-button @click="reset">重置</el-button>
          <el-button type="primary" @click="search"
            ><ArtSvgIcon icon="ri:search-line" class="mr-1" />查询</el-button
          >
        </el-form-item>
      </el-form>
    </div>

    <el-card class="art-table-card system-table-card">
      <ArtTableHeader :loading="loading" layout="refresh,size,fullscreen,settings" @refresh="load">
        <template #left>
          <div class="table-heading"
            ><span class="title-mark"></span
            ><div
              ><strong>用户列表</strong><small> 共 {{ total }} 个账号</small></div
            ></div
          >
        </template>
      </ArtTableHeader>
      <div class="system-table-actions">
        <el-button v-if="canEditUserDetails" type="primary" @click="openDialog()"
          ><ArtSvgIcon icon="ri:user-add-line" class="mr-1" />新增用户</el-button
        >
      </div>
      <ArtTable
        :data="users"
        :loading="loading"
        :pagination="pagination"
        @pagination:size-change="changeSize"
        @pagination:current-change="changePage"
      >
        <el-table-column label="用户" min-width="190" fixed="left">
          <template #default="{ row }"
            ><div class="identity-cell"
              ><span class="identity-avatar">{{
                (row.realName || row.username || '?').slice(0, 1)
              }}</span
              ><div
                ><div class="primary-text">{{ row.realName || '-' }}</div
                ><div class="secondary-text">@{{ row.username }}</div></div
              ></div
            ></template
          >
        </el-table-column>
        <el-table-column prop="phone" label="手机号" min-width="135" show-overflow-tooltip />
        <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
        <el-table-column label="部门" min-width="140"
          ><template #default="{ row }">{{ deptName(row.deptId) }}</template></el-table-column
        >
        <el-table-column prop="positionName" label="岗位" min-width="130"
          ><template #default="{ row }">{{ row.positionName || '-' }}</template></el-table-column
        >
        <el-table-column prop="status" label="状态" width="90" align="center"
          ><template #default="{ row }"
            ><el-tag :type="row.status === 1 ? 'success' : 'info'" effect="light" round>{{
              row.status === 1 ? '启用' : '禁用'
            }}</el-tag></template
          ></el-table-column
        >
        <el-table-column prop="lastLoginTime" label="最后登录" min-width="170"
          ><template #default="{ row }">{{
            formatTime(row.lastLoginTime)
          }}</template></el-table-column
        >
        <el-table-column label="操作" width="150" fixed="right" align="center"
          ><template #default="{ row }"
            ><el-button v-if="canEditUserDetails" link type="primary" @click="openDialog(row)"
              >编辑</el-button
            ><el-button v-auth="'system:user:edit'" link type="danger" @click="remove(row)"
              >删除</el-button
            ></template
          ></el-table-column
        >
      </ArtTable>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="form.id ? '编辑用户' : '新增用户'"
      width="520px"
      destroy-on-close
    >
      <el-form :model="form" label-width="90px">
        <el-form-item label="账号"
          ><el-input v-model="form.username" :disabled="!!form.id"
        /></el-form-item>
        <el-form-item label="姓名"><el-input v-model="form.realName" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
        <el-form-item label="部门"
          ><el-select v-model="form.deptId" style="width: 100%"
            ><el-option
              v-for="d in depts"
              :key="d.id"
              :label="d.deptName ?? d.name"
              :value="d.id" /></el-select
        ></el-form-item>
        <el-form-item label="岗位"><el-input v-model="form.positionName" /></el-form-item>
        <el-form-item label="角色"
          ><el-select v-model="form.roleIds" multiple style="width: 100%"
            ><el-option
              v-for="r in roles"
              :key="r.id"
              :label="r.roleName"
              :value="r.id" /></el-select
        ></el-form-item>
        <el-form-item :label="form.id ? '重置密码' : '初始密码'"
          ><el-input
            v-model="form.password"
            type="password"
            show-password
            :placeholder="form.id ? '留空则不修改' : '请输入初始密码'"
        /></el-form-item>
        <el-form-item label="状态"
          ><el-switch v-model="form.status" :active-value="1" :inactive-value="0"
        /></el-form-item>
      </el-form>
      <template #footer
        ><el-button @click="dialogVisible = false">取消</el-button
        ><el-button type="primary" @click="save">保存</el-button></template
      >
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
  import { computed, onMounted, reactive, ref } from 'vue'
  import { ElMessage, ElMessageBox } from 'element-plus'
  import { analysisDel, analysisGet, analysisPost, analysisPut } from '@/api/yunlan'
  import { useUserStore } from '@/store/modules/user'
  defineOptions({ name: 'SystemUsers' })
  const userStore = useUserStore()
  const permissions = computed(() => new Set(userStore.getUserInfo.buttons ?? []))
  const canEditUserDetails = computed(
    () => permissions.value.has('system:user:edit') && permissions.value.has('system:role:view')
  )
  const users = ref<any[]>([]),
    roles = ref<any[]>([]),
    depts = ref<any[]>([])
  const total = ref(0),
    pageNum = ref(1),
    pageSize = ref(20),
    loading = ref(false),
    dialogVisible = ref(false)
  const query = reactive<{ keyword: string; deptId?: number; status?: number }>({ keyword: '' })
  const form = reactive<Record<string, any>>({})
  const pagination = computed(() => ({
    current: pageNum.value,
    size: pageSize.value,
    total: total.value
  }))
  const deptName = (id: number) => {
    const dept = depts.value.find((d) => d.id === id)
    return dept?.deptName ?? dept?.name ?? '-'
  }
  const formatTime = (v: any) => (v ? String(v).replace('T', ' ') : '-')
  const load = async () => {
    loading.value = true
    try {
      const data = await analysisGet('/api/system/users', {
        pageNum: pageNum.value,
        pageSize: pageSize.value,
        keyword: query.keyword || undefined,
        deptId: query.deptId,
        status: query.status
      })
      users.value = data.records
      total.value = data.total
    } finally {
      loading.value = false
    }
  }
  const search = () => {
    pageNum.value = 1
    load()
  }
  const reset = () => {
    query.keyword = ''
    query.deptId = undefined
    query.status = undefined
    search()
  }
  const changePage = (v: number) => {
    pageNum.value = v
    load()
  }
  const changeSize = (v: number) => {
    pageSize.value = v
    pageNum.value = 1
    load()
  }
  const openDialog = async (row?: any) => {
    if (!canEditUserDetails.value) return
    Object.keys(form).forEach((k) => delete form[k])
    if (row) {
      Object.assign(form, row, { password: '' })
      form.roleIds = await analysisGet(`/api/system/users/${row.id}/roles`)
    } else Object.assign(form, { status: 1, roleIds: [] })
    dialogVisible.value = true
  }
  const save = async () => {
    if (form.id) await analysisPut(`/api/system/users/${form.id}`, form)
    else {
      if (!form.username || !form.password) {
        ElMessage.warning('账号和初始密码不能为空')
        return
      }
      await analysisPost('/api/system/users', form)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  }
  const remove = async (row: any) => {
    await ElMessageBox.confirm(
      `删除用户「${row.realName || row.username}」后将无法登录，确认继续？`,
      '删除用户',
      { type: 'warning', confirmButtonText: '确认删除' }
    )
    await analysisDel(`/api/system/users/${row.id}`)
    ElMessage.success('用户已删除')
    if (users.value.length === 1 && pageNum.value > 1) pageNum.value--
    load()
  }
  onMounted(async () => {
    const optionRequests: Promise<any>[] = [analysisGet('/api/common/options/depts')]
    if (permissions.value.has('system:role:view')) {
      optionRequests.push(analysisGet('/api/system/roles'))
    }
    const [deptOptions, roleOptions] = await Promise.all(optionRequests)
    depts.value = deptOptions
    roles.value = roleOptions ?? []
    load()
  })
</script>
<style scoped lang="scss">
  @use './system-list';
</style>
