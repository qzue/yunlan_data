import request from '@/utils/http'

// 获取用户列表
export function fetchGetUserList(params: Api.SystemManage.UserSearchParams) {
  return request.get<Api.SystemManage.UserList>({
    url: '/api/user/list',
    params
  })
}

// 获取角色列表
export function fetchGetRoleList(params: Api.SystemManage.RoleSearchParams) {
  return request.get<Api.SystemManage.RoleList>({
    url: '/api/role/list',
    params
  })
}

// 获取菜单列表
export interface BackendMenu {
  id: number
  parentId: number
  name: string
  code: string
  type: 'DIR' | 'MENU'
  path: string
  component?: string
  icon?: string
  children: BackendMenu[]
}

export function fetchGetAuthorizedMenus() {
  return request.get<BackendMenu[]>({
    url: '/api/auth/menus'
  })
}

// 模板自带菜单管理页的数据接口（云揽业务使用 /api/system/admin/permissions）。
export function fetchGetMenuList() {
  return request.get<import('@/types/router').AppRouteRecord[]>({
    url: '/api/v3/system/menus'
  })
}
