import { describe, expect, it } from 'vitest'
import { adminApi } from '@/api'

describe('admin api', () => {
  it('exposes all management operations', () => {
    expect(adminApi.login).toBeTypeOf('function')
    expect(adminApi.users).toBeTypeOf('function')
    expect(adminApi.tasks).toBeTypeOf('function')
    expect(adminApi.certifications).toBeTypeOf('function')
    expect(adminApi.reports).toBeTypeOf('function')
    expect(adminApi.announcements).toBeTypeOf('function')
    expect(adminApi.schools).toBeTypeOf('function')
    expect(adminApi.categories).toBeTypeOf('function')
    expect(adminApi.configs).toBeTypeOf('function')
    expect(adminApi.rankings).toBeTypeOf('function')
    expect(adminApi.auditLogs).toBeTypeOf('function')
    expect(adminApi.adjustPoints).toBeTypeOf('function')
  })
})
