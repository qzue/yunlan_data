import assert from 'node:assert/strict'
import test from 'node:test'
import {
  collectBackendPaths,
  hasRoutePermissions,
  isBackendPathAllowed
} from '../src/router/core/backendMenuAccess.ts'

test('collectBackendPaths traverses nested authorized menus', () => {
  const paths = collectBackendPaths([
    {
      id: 1,
      parentId: 0,
      name: '系统管理',
      code: 'system',
      type: 'DIR',
      path: '/system',
      children: [
        {
          id: 2,
          parentId: 1,
          name: '用户管理',
          code: 'system:user:view',
          type: 'MENU',
          path: '/system/user',
          children: []
        }
      ]
    }
  ])

  assert.deepEqual([...paths], ['/system', '/system/user'])
})

test('local aggregate routes only open for their explicit backend aliases', () => {
  assert.equal(isBackendPathAllowed('/system/users', new Set(['/system/user'])), true)
  assert.equal(isBackendPathAllowed('/system/logs', new Set(['/system/login-log'])), true)
  assert.equal(isBackendPathAllowed('/system/roles', new Set(['/system/user'])), false)
})

test('route API permission contract supports all-of and any-of requirements', () => {
  const granted = new Set(['analysis:sales:view', 'system:loginlog:view'])
  assert.equal(hasRoutePermissions(['analysis:sales:view'], undefined, granted), true)
  assert.equal(
    hasRoutePermissions(['analysis:sales:view', 'analysis:sales:export'], undefined, granted),
    false
  )
  assert.equal(
    hasRoutePermissions(undefined, ['system:oplog:view', 'system:loginlog:view'], granted),
    true
  )
  assert.equal(hasRoutePermissions(undefined, ['system:oplog:view'], granted), false)
})
