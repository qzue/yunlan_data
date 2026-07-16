<!-- 登录页面 -->
<template>
  <div class="flex w-full h-screen">
    <LoginLeftView />

    <div class="relative flex-1">
      <AuthTopBar />

      <div class="auth-right-wrap">
        <div class="form">
          <h3 class="title">{{ $t('login.title') }}</h3>
          <p class="sub-title">{{ $t('login.subTitle') }}</p>
          <ElForm
            ref="formRef"
            :model="formData"
            :rules="rules"
            :key="formKey"
            @keyup.enter="handleSubmit"
            style="margin-top: 25px"
          >
            <ElFormItem v-if="isDemoMode" prop="account" class="account-selector">
              <ElSelect v-model="formData.account" @change="setupAccount">
                <ElOption
                  v-for="account in visibleAccounts"
                  :key="account.key"
                  :label="account.label"
                  :value="account.key"
                >
                  <span>{{ account.label }}</span>
                </ElOption>
              </ElSelect>
              <button
                type="button"
                class="account-toggle"
                @click="showAllAccounts = !showAllAccounts"
              >
                {{ showAllAccounts ? '收起其他演示账号' : '使用其他演示账号' }}
                <ArtSvgIcon
                  :icon="showAllAccounts ? 'ri:arrow-up-s-line' : 'ri:arrow-down-s-line'"
                />
              </button>
            </ElFormItem>
            <ElFormItem prop="username">
              <ElInput
                class="custom-height"
                :placeholder="$t('login.placeholder.username')"
                v-model.trim="formData.username"
              />
            </ElFormItem>
            <ElFormItem prop="password">
              <ElInput
                class="custom-height"
                :placeholder="$t('login.placeholder.password')"
                v-model.trim="formData.password"
                type="password"
                autocomplete="off"
                show-password
              />
            </ElFormItem>

            <!-- 推拽验证 -->
            <div class="relative pb-5 mt-6">
              <div
                class="relative z-[2] overflow-hidden select-none rounded-lg border border-transparent tad-300"
                :class="{ '!border-[#FF4E4F]': !isPassing && isClickPass }"
              >
                <ArtDragVerify
                  ref="dragVerify"
                  v-model:value="isPassing"
                  :text="$t('login.sliderText')"
                  textColor="var(--art-gray-700)"
                  :successText="$t('login.sliderSuccessText')"
                  progressBarBg="var(--main-color)"
                  :background="isDark ? '#26272F' : '#F1F1F4'"
                  handlerBg="var(--default-box-color)"
                />
              </div>
              <p
                class="absolute top-0 z-[1] px-px mt-2 text-xs text-[#f56c6c] tad-300"
                :class="{ 'translate-y-10': !isPassing && isClickPass }"
              >
                {{ $t('login.placeholder.slider') }}
              </p>
            </div>

            <div class="flex-cb mt-2 text-sm">
              <ElCheckbox v-model="formData.rememberPassword">{{
                $t('login.rememberPwd')
              }}</ElCheckbox>
            </div>

            <div style="margin-top: 30px">
              <ElButton
                class="w-full custom-height"
                type="primary"
                @click="handleSubmit"
                :loading="loading"
                v-ripple
              >
                {{ $t('login.btnText') }}
              </ElButton>
            </div>
          </ElForm>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
  import AppConfig from '@/config'
  import { useUserStore } from '@/store/modules/user'
  import { useI18n } from 'vue-i18n'
  import { HttpError } from '@/utils/http/error'
  import { fetchLogin } from '@/api/auth'
  import { ElNotification, type FormInstance, type FormRules } from 'element-plus'
  import { useSettingStore } from '@/store/modules/setting'

  defineOptions({ name: 'Login' })

  const settingStore = useSettingStore()
  const { isDark } = storeToRefs(settingStore)
  const { t, locale } = useI18n()
  const formKey = ref(0)
  const isDemoMode = import.meta.env.VITE_DEMO_MODE === 'true'

  // 监听语言切换，重置表单
  watch(locale, () => {
    formKey.value++
  })

  type AccountKey = string

  export interface Account {
    key: AccountKey
    label: string
    userName: string
    roles: string[]
  }

  // 云揽平台内置角色演示账号（与 sql/08_init_base.sql 初始化数据一致）
  const accounts = computed<Account[]>(() => [
    {
      key: 'admin',
      label: '系统管理员（全部数据）',
      userName: 'admin',
      roles: ['ADMIN']
    },
    {
      key: 'boss',
      label: '管理层（全部数据）',
      userName: 'boss',
      roles: ['BOSS']
    },
    {
      key: 'manager1',
      label: '销售主管（本部门及下级）',
      userName: 'manager1',
      roles: ['SALES_MANAGER']
    },
    {
      key: 'sales1',
      label: '销售人员（仅本人数据）',
      userName: 'sales1',
      roles: ['SALES']
    },
    {
      key: 'operation1',
      label: '运营人员（手机号脱敏）',
      userName: 'operation1',
      roles: ['OPERATION']
    },
    {
      key: 'finance1',
      label: '财务人员',
      userName: 'finance1',
      roles: ['FINANCE']
    },
    {
      key: 'analyst1',
      label: '数据分析师',
      userName: 'analyst1',
      roles: ['DATA_ANALYST']
    },
    {
      key: 'auditor1',
      label: '审计人员（只读+日志）',
      userName: 'auditor1',
      roles: ['AUDITOR']
    }
  ])
  // 登录页默认只展示常用业务角色；其余内置账号仍可按需展开使用。
  const primaryAccountKeys = ['admin', 'boss', 'manager1', 'sales1']
  const showAllAccounts = ref(false)
  const visibleAccounts = computed(() =>
    showAllAccounts.value
      ? accounts.value
      : accounts.value.filter((account) => primaryAccountKeys.includes(account.key))
  )

  const dragVerify = ref()

  const userStore = useUserStore()
  const router = useRouter()
  const route = useRoute()
  const isPassing = ref(false)
  const isClickPass = ref(false)

  const systemName = AppConfig.systemInfo.name
  const formRef = ref<FormInstance>()

  const formData = reactive({
    account: '',
    username: '',
    password: '',
    rememberPassword: true
  })

  const rules = computed<FormRules>(() => ({
    username: [{ required: true, message: t('login.placeholder.username'), trigger: 'blur' }],
    password: [{ required: true, message: t('login.placeholder.password'), trigger: 'blur' }]
  }))

  const loading = ref(false)

  onMounted(() => {
    if (isDemoMode) setupAccount('admin')
  })

  // 设置账号
  const setupAccount = (key: AccountKey) => {
    const selectedAccount = accounts.value.find((account: Account) => account.key === key)
    formData.account = key
    formData.username = selectedAccount?.userName ?? ''
    formData.password = ''
  }

  // 登录
  const handleSubmit = async () => {
    if (!formRef.value) return

    try {
      // 表单验证
      const valid = await formRef.value.validate()
      if (!valid) return

      // 拖拽验证
      if (!isPassing.value) {
        isClickPass.value = true
        return
      }

      loading.value = true

      // 登录请求
      const { username, password } = formData

      const { authenticated } = await fetchLogin({
        userName: username,
        password
      })

      if (!authenticated) {
        throw new Error('Login failed')
      }

      // JWT 已写入 HttpOnly Cookie，前端只保存界面登录状态。
      userStore.setLoginStatus(true)

      // 登录成功处理
      showLoginSuccessNotice()

      // 获取 redirect 参数，如果存在则跳转到指定页面，否则跳转到首页
      const redirect = route.query.redirect as string
      router.push(redirect || '/')
    } catch (error) {
      // 处理 HttpError
      if (error instanceof HttpError) {
        // console.log(error.code)
      } else {
        // 处理非 HttpError
        // ElMessage.error('登录失败，请稍后重试')
        console.error('[Login] Unexpected error:', error)
      }
    } finally {
      loading.value = false
      resetDragVerify()
    }
  }

  // 重置拖拽验证
  const resetDragVerify = () => {
    dragVerify.value.reset()
  }

  // 登录成功提示
  const showLoginSuccessNotice = () => {
    setTimeout(() => {
      ElNotification({
        title: t('login.success.title'),
        type: 'success',
        duration: 2500,
        zIndex: 10000,
        message: `${t('login.success.message')}, ${systemName}!`
      })
    }, 1000)
  }
</script>

<style scoped>
  @import './style.css';
</style>

<style lang="scss" scoped>
  .account-selector {
    :deep(.el-form-item__content) {
      display: block;
    }
  }

  :deep(.el-select__wrapper) {
    height: 40px !important;
  }

  .account-toggle {
    display: flex;
    gap: 3px;
    align-items: center;
    padding: 7px 0 0;
    font-size: 12px;
    line-height: 1;
    color: var(--el-color-primary);
    cursor: pointer;
    background: transparent;
    border: 0;

    &:hover {
      opacity: 0.78;
    }
  }
</style>
