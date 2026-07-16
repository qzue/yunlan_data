import assert from 'node:assert/strict'
import test from 'node:test'
import { isMutatingMethod } from '../src/utils/http/security.ts'

test('CSRF protection covers every mutating HTTP method', () => {
  for (const method of ['post', 'PUT', 'Patch', 'DELETE']) {
    assert.equal(isMutatingMethod(method), true)
  }
})

test('read-only and missing methods do not request a CSRF token', () => {
  assert.equal(isMutatingMethod('GET'), false)
  assert.equal(isMutatingMethod('HEAD'), false)
  assert.equal(isMutatingMethod(undefined), false)
})
