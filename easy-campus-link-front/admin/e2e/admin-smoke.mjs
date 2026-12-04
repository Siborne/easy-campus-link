import { chromium } from 'playwright-core'
import { mkdir } from 'node:fs/promises'
import { fileURLToPath } from 'node:url'
import { dirname, resolve } from 'node:path'

const chrome = 'C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe'
const root = resolve(dirname(fileURLToPath(import.meta.url)), '..')
const shots = resolve(root, '..', '..', 'docs', 'screenshots')
const base = process.env.ADMIN_BASE || 'http://localhost:5173'

await mkdir(shots, { recursive: true })

const browser = await chromium.launch({ executablePath: chrome, headless: true })
const page = await browser.newPage({ viewport: { width: 1440, height: 900 } })

const shot = async (name) => {
  await page.screenshot({ path: resolve(shots, `${name}.png`), fullPage: true })
}

try {
  await page.goto(base, { waitUntil: 'networkidle' })
  await page.locator('input').nth(2).waitFor({ timeout: 10000 })
  await page.locator('.captcha-row img').waitFor({ timeout: 10000 })
  await page.waitForTimeout(400)
  await shot('admin-login')
  await page.locator('input').nth(2).fill('1234')
  await page.getByRole('button', { name: '进入运营台' }).click()
  await page.getByRole('heading', { name: '今天也有人在等一句「我来帮你」' }).waitFor({ timeout: 20000 })
  await page.getByText('位同学在这里互相帮忙').waitFor({ timeout: 10000 })
  await page.locator('.el-message').waitFor({ state: 'hidden', timeout: 10000 }).catch(() => {})
  await page.waitForTimeout(800)
  await shot('admin-dashboard')

  const pages = [
    ['用户管理', '用户管理', 'admin-users', '林同学'],
    ['任务管理', '任务管理', 'admin-tasks', '帮忙取一个快递'],
    ['学生认证', '学生认证', 'admin-certifications', '陈同学'],
    ['举报处理', '举报处理', 'admin-reports', '描述与实际提供的帮助不一致'],
    ['公告管理', '公告管理', 'admin-announcements', '欢迎使用校园互助'],
    ['学校管理', '学校管理', 'admin-schools', '示例大学'],
    ['分类管理', '分类管理', 'admin-categories', '跑腿代办'],
    ['榜单管理', '榜单管理', 'admin-rankings', '周同学'],
    ['系统配置', '系统配置', 'admin-configs', 'task.auto_confirm_hours'],
    ['审计日志', '审计日志', 'admin-audit', 'CONFIG_UPDATE']
  ]

  for (const [menu, heading, name, content] of pages) {
    await page.locator('.menu-item', { hasText: menu }).click()
    await page.locator('h2.page-title', { hasText: heading }).waitFor({ timeout: 10000 })
    await page.getByText(content).first().waitFor({ timeout: 10000 })
    await page.waitForTimeout(500)
    await shot(name)
  }

  console.log('admin smoke passed')
} finally {
  await browser.close()
}
