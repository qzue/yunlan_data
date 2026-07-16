import request from '@/utils/http'

/**
 * 登录（对接云揽后端：POST /api/auth/login，JSON body {username, password}）
 * @param params 登录参数
 * @returns 登录响应
 */
export function fetchLogin(params: Api.Auth.LoginParams) {
  return request.post<Api.Auth.LoginResponse>({
    url: '/api/auth/login',
    data: {
      username: params.userName,
      password: params.password
    }
  })
}

/** 锁屏解锁由后端校验当前账户密码，浏览器不保存密码。 */
export function fetchVerifyPassword(password: string) {
  return request.post<void>({
    url: '/api/auth/verify-password',
    data: { password },
    showErrorMessage: false
  })
}

export function fetchChangePassword(currentPassword: string, newPassword: string) {
  return request.post<void>({
    url: '/api/auth/change-password',
    data: { currentPassword, newPassword }
  })
}

/** 主动撤销当前会话 JWT、清除 HttpOnly Cookie 后退出。 */
export function fetchLogout() {
  return request.post<void>({
    url: '/api/auth/logout',
    showErrorMessage: false
  })
}

/** 云揽后端用户信息原始结构 */
interface YunlanUserInfo {
  userId: number
  username: string
  realName: string
  phone: string
  email: string
  avatar: string
  positionName: string
  deptId: number
  roles: string[]
  permissions: string[]
  dataScope: number
  menus: unknown[]
}

/**
 * 获取用户信息（对接云揽后端：GET /api/auth/userinfo）
 * 后端 permissions 权限码映射为模板 buttons，用于 v-auth 按钮级权限
 */
export async function fetchGetUserInfo(): Promise<Api.Auth.UserInfo> {
  const info = await request.get<YunlanUserInfo>({
    url: '/api/auth/userinfo'
  })
  return {
    userId: info.userId,
    userName: info.realName || info.username,
    username: info.username,
    realName: info.realName || '',
    phone: info.phone || '',
    positionName: info.positionName || '',
    dataScope: info.dataScope,
    roles: info.roles ?? [],
    buttons: info.permissions ?? [],
    email: info.email || '',
    avatar: info.avatar || ''
  }
}

export interface ProfileUpdateParams {
  realName: string
  phone: string
  email: string
  positionName: string
}

export async function fetchUpdateProfile(params: ProfileUpdateParams): Promise<Api.Auth.UserInfo> {
  const info = await request.put<YunlanUserInfo>({
    url: '/api/auth/profile',
    data: params
  })
  return {
    userId: info.userId,
    userName: info.realName || info.username,
    username: info.username,
    realName: info.realName || '',
    phone: info.phone || '',
    positionName: info.positionName || '',
    dataScope: info.dataScope,
    roles: info.roles ?? [],
    buttons: info.permissions ?? [],
    email: info.email || '',
    avatar: info.avatar || ''
  }
}
