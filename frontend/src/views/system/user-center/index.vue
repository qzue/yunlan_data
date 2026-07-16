<!-- 个人中心页面 -->
<template>
  <main class="profile-page">
    <section class="profile-hero art-card-sm" aria-labelledby="profile-title">
      <div class="profile-hero__glow" aria-hidden="true"></div>
      <div class="profile-hero__content">
        <span class="profile-hero__eyebrow">PERSONAL WORKSPACE</span>
        <h1 id="profile-title">{{ greeting }}，{{ displayName }}</h1>
        <p>在这里维护你的联系信息与账户安全设置。</p>
      </div>
      <div class="profile-hero__mark" aria-hidden="true">YL</div>
    </section>

    <div class="profile-layout">
      <aside class="profile-card art-card-sm" aria-label="个人资料概览">
        <div class="profile-card__cover"></div>
        <div class="profile-card__body">
          <div class="avatar-wrap">
            <img :src="avatarSrc" :alt="`${displayName}的头像`" />
            <span class="avatar-status" title="账户正常"></span>
          </div>
          <h2>{{ displayName }}</h2>
          <p class="profile-account">@{{ userInfo.username || 'user' }}</p>

          <div class="profile-meta">
            <div>
              <ArtSvgIcon icon="ri:briefcase-4-line" />
              <span>{{ userInfo.positionName || '暂未设置职位' }}</span>
            </div>
            <div>
              <ArtSvgIcon icon="ri:mail-line" />
              <span>{{ userInfo.email || '暂未设置邮箱' }}</span>
            </div>
            <div>
              <ArtSvgIcon icon="ri:phone-line" />
              <span>{{ userInfo.phone || '暂未设置手机号' }}</span>
            </div>
          </div>

          <div class="role-block">
            <span class="role-block__label">账户角色</span>
            <div class="role-list">
              <span v-for="role in roleList" :key="role">{{ role }}</span>
            </div>
          </div>
        </div>
      </aside>

      <div class="settings-stack">
        <section class="settings-card art-card-sm" aria-labelledby="basic-settings-title">
          <header class="settings-card__header">
            <div>
              <span class="section-index">01</span>
              <h2 id="basic-settings-title">基本资料</h2>
              <p>登录账号不可修改，其余资料保存后立即生效。</p>
            </div>
            <ElButton v-if="!isEdit" type="primary" plain @click="startEdit">
              <ArtSvgIcon icon="ri:edit-line" />
              编辑资料
            </ElButton>
          </header>

          <ElForm
            ref="ruleFormRef"
            :model="form"
            :rules="rules"
            label-position="top"
            class="profile-form"
          >
            <div class="form-grid">
              <ElFormItem label="登录账号">
                <ElInput :model-value="userInfo.username || '—'" disabled />
              </ElFormItem>
              <ElFormItem label="姓名" prop="realName">
                <ElInput v-model="form.realName" :disabled="!isEdit" maxlength="50" />
              </ElFormItem>
              <ElFormItem label="手机号" prop="phone">
                <ElInput
                  v-model="form.phone"
                  :disabled="!isEdit"
                  maxlength="11"
                  placeholder="未设置"
                />
              </ElFormItem>
              <ElFormItem label="邮箱" prop="email">
                <ElInput
                  v-model="form.email"
                  :disabled="!isEdit"
                  maxlength="128"
                  placeholder="未设置"
                />
              </ElFormItem>
              <ElFormItem label="职位" prop="positionName" class="form-grid__wide">
                <ElInput
                  v-model="form.positionName"
                  :disabled="!isEdit"
                  maxlength="100"
                  placeholder="例如：数据分析师"
                />
              </ElFormItem>
            </div>

            <div v-if="isEdit" class="form-actions">
              <ElButton :disabled="savingProfile" @click="cancelEdit">取消</ElButton>
              <ElButton type="primary" :loading="savingProfile" @click="saveProfile">
                保存修改
              </ElButton>
            </div>
          </ElForm>
        </section>

        <section class="settings-card art-card-sm" aria-labelledby="security-settings-title">
          <header class="settings-card__header">
            <div>
              <span class="section-index section-index--amber">02</span>
              <h2 id="security-settings-title">账户安全</h2>
              <p>修改密码后，当前设备会退出登录。</p>
            </div>
            <span class="security-badge">
              <ArtSvgIcon icon="ri:shield-check-line" />
              安全保护中
            </span>
          </header>

          <ElForm
            ref="pwdFormRef"
            :model="pwdForm"
            :rules="pwdRules"
            label-position="top"
            class="profile-form"
          >
            <div class="form-grid">
              <ElFormItem label="当前密码" prop="password" class="form-grid__wide">
                <ElInput
                  v-model="pwdForm.password"
                  type="password"
                  :disabled="!isEditPwd"
                  autocomplete="current-password"
                  show-password
                />
              </ElFormItem>
              <ElFormItem label="新密码" prop="newPassword">
                <ElInput
                  v-model="pwdForm.newPassword"
                  type="password"
                  :disabled="!isEditPwd"
                  autocomplete="new-password"
                  show-password
                />
              </ElFormItem>
              <ElFormItem label="确认新密码" prop="confirmPassword">
                <ElInput
                  v-model="pwdForm.confirmPassword"
                  type="password"
                  :disabled="!isEditPwd"
                  autocomplete="new-password"
                  show-password
                />
              </ElFormItem>
            </div>

            <div class="password-hint">
              <ArtSvgIcon icon="ri:information-line" />
              需为 12–128 位，并包含大写字母、小写字母、数字、特殊字符中的至少三类。
            </div>

            <div class="form-actions">
              <template v-if="isEditPwd">
                <ElButton :disabled="savingPassword" @click="cancelPasswordEdit">取消</ElButton>
                <ElButton type="primary" :loading="savingPassword" @click="savePassword">
                  更新密码
                </ElButton>
              </template>
              <ElButton v-else type="primary" plain @click="isEditPwd = true">修改密码</ElButton>
            </div>
          </ElForm>
        </section>
      </div>
    </div>
  </main>
</template>

<script setup lang="ts">
  import { fetchChangePassword, fetchUpdateProfile } from '@/api/auth'
  import defaultAvatar from '@/assets/images/user/avatar.webp'
  import { useUserStore } from '@/store/modules/user'
  import { ElMessage } from 'element-plus'
  import type { FormInstance, FormRules } from 'element-plus'

  defineOptions({ name: 'UserCenter' })

  const userStore = useUserStore()
  const userInfo = computed(() => userStore.getUserInfo)
  const displayName = computed(() => userInfo.value.userName || userInfo.value.username || '用户')
  const avatarSrc = computed(() => userInfo.value.avatar || defaultAvatar)
  const roleList = computed(() =>
    userInfo.value.roles?.length ? userInfo.value.roles : ['普通用户']
  )
  const greeting = computed(() => {
    const hour = new Date().getHours()
    if (hour < 6) return '夜深了'
    if (hour < 11) return '早上好'
    if (hour < 13) return '中午好'
    if (hour < 18) return '下午好'
    return '晚上好'
  })

  const isEdit = ref(false)
  const isEditPwd = ref(false)
  const savingProfile = ref(false)
  const savingPassword = ref(false)
  const ruleFormRef = ref<FormInstance>()
  const pwdFormRef = ref<FormInstance>()

  const form = reactive({
    realName: '',
    phone: '',
    email: '',
    positionName: ''
  })

  const syncProfileForm = () => {
    form.realName = userInfo.value.realName || userInfo.value.userName || ''
    form.phone = userInfo.value.phone || ''
    form.email = userInfo.value.email || ''
    form.positionName = userInfo.value.positionName || ''
  }

  watch(userInfo, syncProfileForm, { immediate: true, deep: true })

  const rules = reactive<FormRules>({
    realName: [
      { required: true, message: '请输入姓名', trigger: 'blur' },
      { min: 1, max: 50, message: '姓名不能超过 50 个字符', trigger: 'blur' }
    ],
    phone: [{ pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }],
    email: [{ type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }],
    positionName: [{ max: 100, message: '职位不能超过 100 个字符', trigger: 'blur' }]
  })

  const pwdForm = reactive({ password: '', newPassword: '', confirmPassword: '' })

  const strongPassword = (_rule: unknown, value: string, callback: (error?: Error) => void) => {
    const categories = [/[A-Z]/, /[a-z]/, /\d/, /[^A-Za-z0-9]/].filter((pattern) =>
      pattern.test(value)
    ).length
    if (value.length < 12 || value.length > 128 || categories < 3) {
      callback(new Error('密码强度不符合要求'))
      return
    }
    callback()
  }

  const pwdRules = reactive<FormRules>({
    password: [{ required: true, message: '请输入当前密码', trigger: 'blur' }],
    newPassword: [{ required: true, validator: strongPassword, trigger: 'blur' }],
    confirmPassword: [
      { required: true, message: '请再次输入新密码', trigger: 'blur' },
      {
        validator: (_rule, value, callback) =>
          value === pwdForm.newPassword
            ? callback()
            : callback(new Error('两次输入的新密码不一致')),
        trigger: 'blur'
      }
    ]
  })

  const startEdit = () => {
    syncProfileForm()
    isEdit.value = true
  }

  const cancelEdit = () => {
    syncProfileForm()
    ruleFormRef.value?.clearValidate()
    isEdit.value = false
  }

  const saveProfile = async () => {
    if (!ruleFormRef.value || !(await ruleFormRef.value.validate().catch(() => false))) return
    savingProfile.value = true
    try {
      const updatedUser = await fetchUpdateProfile({ ...form })
      userStore.setUserInfo(updatedUser)
      isEdit.value = false
      ElMessage.success('个人资料已更新')
    } finally {
      savingProfile.value = false
    }
  }

  const resetPasswordForm = () => {
    pwdForm.password = ''
    pwdForm.newPassword = ''
    pwdForm.confirmPassword = ''
    pwdFormRef.value?.clearValidate()
  }

  const cancelPasswordEdit = () => {
    resetPasswordForm()
    isEditPwd.value = false
  }

  const savePassword = async () => {
    if (!pwdFormRef.value || !(await pwdFormRef.value.validate().catch(() => false))) return
    savingPassword.value = true
    try {
      await fetchChangePassword(pwdForm.password, pwdForm.newPassword)
      ElMessage.success('密码修改成功，请重新登录')
      resetPasswordForm()
      userStore.logOut()
    } finally {
      savingPassword.value = false
    }
  }
</script>

<style scoped lang="scss">
  .profile-page {
    --profile-ink: #14213d;
    --profile-blue: #3567f0;
    --profile-cyan: #36c8d8;
    --profile-amber: #f2a23a;

    width: 100%;
    padding-bottom: 24px;
  }

  .profile-hero {
    position: relative;
    min-height: 188px;
    padding: 38px 44px;
    overflow: hidden;
    color: #fff;
    background:
      linear-gradient(110deg, rgb(14 35 73 / 98%), rgb(44 88 178 / 94%)),
      url('@/assets/images/user/bg.webp') center 42% / cover;
  }

  .profile-hero__glow {
    position: absolute;
    top: -160px;
    right: 12%;
    width: 360px;
    height: 360px;
    background: radial-gradient(circle, rgb(54 200 216 / 65%), transparent 68%);
  }

  .profile-hero__content {
    position: relative;
    z-index: 1;

    h1 {
      margin: 9px 0 8px;
      font-size: clamp(28px, 3vw, 42px);
      font-weight: 650;
      letter-spacing: -1px;
    }

    p {
      font-size: 14px;
      color: rgb(255 255 255 / 72%);
    }
  }

  .profile-hero__eyebrow {
    font-size: 11px;
    font-weight: 700;
    color: #82eaf3;
    letter-spacing: 2.4px;
  }

  .profile-hero__mark {
    position: absolute;
    right: 42px;
    bottom: -33px;
    font-size: 154px;
    font-weight: 800;
    line-height: 1;
    color: rgb(255 255 255 / 8%);
    letter-spacing: -12px;
    user-select: none;
  }

  .profile-layout {
    display: grid;
    grid-template-columns: minmax(260px, 330px) minmax(0, 1fr);
    gap: 20px;
    align-items: start;
    margin-top: 20px;
  }

  .profile-card {
    position: sticky;
    top: 20px;
    overflow: hidden;
  }

  .profile-card__cover {
    height: 92px;
    background:
      radial-gradient(circle at 78% 0%, rgb(54 200 216 / 75%), transparent 42%),
      linear-gradient(135deg, #17336b, #3567f0);
  }

  .profile-card__body {
    padding: 0 28px 28px;

    h2 {
      margin-top: 14px;
      font-size: 22px;
      font-weight: 650;
      color: var(--art-text-gray-900);
    }
  }

  .avatar-wrap {
    position: relative;
    width: 86px;
    height: 86px;
    margin-top: -43px;

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
      border: 4px solid var(--art-main-bg-color);
      border-radius: 26px;
      box-shadow: 0 12px 30px rgb(15 42 91 / 22%);
    }
  }

  .avatar-status {
    position: absolute;
    right: -1px;
    bottom: 5px;
    width: 14px;
    height: 14px;
    background: #25bd78;
    border: 3px solid var(--art-main-bg-color);
    border-radius: 50%;
  }

  .profile-account {
    margin-top: 3px;
    font-size: 13px;
    color: var(--art-gray-500);
  }

  .profile-meta {
    display: grid;
    gap: 14px;
    padding: 24px 0;
    margin-top: 22px;
    border-top: 1px solid var(--art-gray-300);
    border-bottom: 1px solid var(--art-gray-300);

    div {
      display: flex;
      gap: 11px;
      align-items: center;
      min-width: 0;
      font-size: 13px;
      color: var(--art-gray-700);
    }

    .art-svg-icon {
      flex: 0 0 auto;
      font-size: 17px;
      color: var(--profile-blue);
    }

    span {
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
  }

  .role-block {
    margin-top: 22px;
  }

  .role-block__label {
    font-size: 11px;
    font-weight: 700;
    color: var(--art-gray-500);
    letter-spacing: 1px;
  }

  .role-list {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    margin-top: 10px;

    span {
      padding: 5px 9px;
      font-size: 12px;
      color: var(--profile-blue);
      background: rgb(53 103 240 / 10%);
      border: 1px solid rgb(53 103 240 / 18%);
      border-radius: 7px;
    }
  }

  .settings-stack {
    display: grid;
    gap: 20px;
    min-width: 0;
  }

  .settings-card {
    padding: 28px 32px;
  }

  .settings-card__header {
    display: flex;
    gap: 20px;
    align-items: flex-start;
    justify-content: space-between;
    padding-bottom: 22px;
    border-bottom: 1px solid var(--art-gray-300);

    > div {
      position: relative;
      padding-left: 48px;
    }

    h2 {
      font-size: 19px;
      font-weight: 650;
      color: var(--art-text-gray-900);
    }

    p {
      margin-top: 5px;
      font-size: 13px;
      color: var(--art-gray-500);
    }
  }

  .section-index {
    position: absolute;
    top: 0;
    left: 0;
    font-size: 12px;
    font-weight: 800;
    color: var(--profile-blue);
    letter-spacing: 1px;

    &::after {
      position: absolute;
      bottom: -8px;
      left: 0;
      width: 25px;
      height: 3px;
      content: '';
      background: var(--profile-cyan);
      border-radius: 999px;
    }
  }

  .section-index--amber {
    color: var(--profile-amber);

    &::after {
      background: var(--profile-amber);
    }
  }

  .security-badge {
    display: inline-flex;
    gap: 6px;
    align-items: center;
    padding: 7px 10px;
    font-size: 12px;
    color: #16875b;
    white-space: nowrap;
    background: rgb(37 189 120 / 10%);
    border-radius: 8px;
  }

  .profile-form {
    padding-top: 24px;
  }

  .form-grid {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 0 20px;
  }

  .form-grid__wide {
    grid-column: 1 / -1;
  }

  .form-actions {
    display: flex;
    gap: 10px;
    justify-content: flex-end;
    padding-top: 8px;
  }

  .password-hint {
    display: flex;
    gap: 8px;
    align-items: flex-start;
    padding: 11px 13px;
    margin: 2px 0 18px;
    font-size: 12px;
    line-height: 1.6;
    color: var(--art-gray-600);
    background: var(--art-gray-100);
    border-radius: 8px;

    .art-svg-icon {
      flex: 0 0 auto;
      margin-top: 2px;
      color: var(--profile-blue);
    }
  }

  :deep(.el-input.is-disabled .el-input__wrapper) {
    background-color: var(--art-gray-100);
    box-shadow: none;
  }

  @media (width <= 900px) {
    .profile-layout {
      grid-template-columns: 1fr;
    }

    .profile-card {
      position: static;
    }
  }

  @media (width <= 600px) {
    .profile-hero {
      min-height: 170px;
      padding: 30px 24px;
    }

    .profile-hero__mark {
      right: 22px;
      font-size: 112px;
    }

    .settings-card {
      padding: 22px 18px;
    }

    .settings-card__header {
      flex-direction: column;

      > .el-button,
      .security-badge {
        margin-left: 48px;
      }
    }

    .form-grid {
      grid-template-columns: 1fr;
    }

    .form-grid__wide {
      grid-column: auto;
    }
  }

  @media (prefers-reduced-motion: reduce) {
    *,
    *::before,
    *::after {
      scroll-behavior: auto !important;
      transition-duration: 0.01ms !important;
    }
  }
</style>
