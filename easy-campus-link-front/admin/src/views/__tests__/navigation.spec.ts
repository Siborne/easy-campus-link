import { describe, expect, it } from 'vitest'
import router from '@/router'

describe('admin routes', () => {
  it('registers all operations pages', () => {
    const paths = router.getRoutes().map((route) => route.path)
    expect(paths).toContain('/dashboard')
    expect(paths).toContain('/users')
    expect(paths).toContain('/tasks')
    expect(paths).toContain('/certifications')
    expect(paths).toContain('/reports')
    expect(paths).toContain('/announcements')
    expect(paths).toContain('/schools')
    expect(paths).toContain('/categories')
    expect(paths).toContain('/rankings')
    expect(paths).toContain('/configs')
    expect(paths).toContain('/audit-logs')
  })
})
