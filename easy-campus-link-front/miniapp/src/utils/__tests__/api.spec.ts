import { describe, expect, it } from 'vitest'
import { authApi, taskApi } from '@/api'

describe('miniapp api contract', () => {
  it('exposes auth and task operations', () => {
    expect(authApi.login).toBeTypeOf('function')
    expect(authApi.register).toBeTypeOf('function')
    expect(taskApi.hall).toBeTypeOf('function')
    expect(taskApi.apply).toBeTypeOf('function')
    expect(taskApi.confirm).toBeTypeOf('function')
    expect(taskApi.mine).toBeTypeOf('function')
    expect(taskApi.helping).toBeTypeOf('function')
    expect(taskApi.myApplications).toBeTypeOf('function')
    expect(taskApi.comments).toBeTypeOf('function')
    expect(taskApi.addComment).toBeTypeOf('function')
  })
})
