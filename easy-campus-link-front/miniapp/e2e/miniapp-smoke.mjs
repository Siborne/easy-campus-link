import { chromium } from 'playwright-core'
import { mkdir } from 'node:fs/promises'
import { fileURLToPath } from 'node:url'
import { dirname, resolve } from 'node:path'

const chrome = 'C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe'
const root = resolve(dirname(fileURLToPath(import.meta.url)), '..')
const shots = resolve(root, '..', '..', 'docs', 'screenshots')

await mkdir(shots, { recursive: true })

const browser = await chromium.launch({ executablePath: chrome, headless: true })
const context = await browser.newContext({ viewport: { width: 430, height: 932 } })
const page = await context.newPage()

const shot = async (name) => {
  await page.waitForTimeout(400)
  await page.screenshot({ path: resolve(shots, `${name}.png`) })
}

const login = async (target, account) => {
  await target.goto('http://localhost:5180/#/pages/login/index', { waitUntil: 'networkidle' })
  await target.locator('uni-input input, input').first().waitFor({ timeout: 20000 })
  const inputs = target.locator('uni-input input, input')
  await inputs.nth(0).fill(account)
  await inputs.nth(1).fill('password123')
  await target.getByText('进入校园小院', { exact: true }).click()
  await target.getByText('校园里的小事，交给同校的人').waitFor({ timeout: 20000 })
  await target.locator('.uni-toast').waitFor({ state: 'hidden', timeout: 6000 }).catch(() => {})
  await target.waitForTimeout(800)
}

try {
  await page.goto('http://localhost:5180/#/pages/login/index', { waitUntil: 'networkidle' })
  await page.locator('uni-input input, input').first().waitFor({ timeout: 20000 })
  await page.waitForTimeout(400)
  await shot('miniapp-login')

  await login(page, 'student01')
  await page.waitForTimeout(1800)
  await shot('miniapp-home')

  await page.goto('http://localhost:5180/#/pages/task/list', { waitUntil: 'networkidle' })
  await page.getByText('Ta需要', { exact: true }).first().waitFor({ timeout: 20000 })
  await page.getByText('帮忙取一个快递').waitFor({ timeout: 20000 })
  await shot('miniapp-hall')

  await page.goto('http://localhost:5180/#/pages/task/detail?id=2', { waitUntil: 'domcontentloaded' })
  await page.getByText('可以辅导 Java 基础', { exact: true }).waitFor({ timeout: 20000 })
  await page.getByText('悬赏', { exact: true }).waitFor({ timeout: 20000 })
  await page.getByText('0 积分', { exact: true }).waitFor({ timeout: 20000 })
  await page.getByText('申请任务').waitFor({ timeout: 20000 })
  await shot('miniapp-task-detail')

  const applicationsPage = await context.newPage()
  await login(applicationsPage, 'student01')
  await applicationsPage.goto('http://localhost:5180/#/pages/task/detail?id=1', { waitUntil: 'domcontentloaded' })
  await applicationsPage.getByText('收到的申请').waitFor({ timeout: 30000 })
  await applicationsPage.getByText('陈同学').first().waitFor({ timeout: 30000 })
  await applicationsPage.getByText('✓ 已认证').first().waitFor({ timeout: 20000 })
  await applicationsPage.waitForTimeout(500)
  await applicationsPage.screenshot({ path: resolve(shots, 'miniapp-applications.png') })
  await applicationsPage.close()

  await page.goto('http://localhost:5180/#/pages/task/publish', { waitUntil: 'networkidle' })
  await page.getByText('说给同校的人听').waitFor({ timeout: 20000 })
  await shot('miniapp-publish')

  await page.goto('http://localhost:5180/#/pages/ranking/index', { waitUntil: 'networkidle' })
  await page.getByText('积分榜').first().waitFor({ timeout: 20000 })
  await page.getByText('周同学').first().waitFor({ timeout: 20000 })
  await shot('miniapp-ranking')

  await page.goto('http://localhost:5180/#/pages/message/index', { waitUntil: 'networkidle' })
  await page.getByText('与用户 #3 的会话').waitFor({ timeout: 20000 })
  await shot('miniapp-messages')

  await page.goto('http://localhost:5180/#/pages/profile/index', { waitUntil: 'networkidle' })
  await page.getByText('林同学', { exact: true }).waitFor({ timeout: 20000 })
  await page.getByText('可用积分', { exact: true }).waitFor({ timeout: 20000 })
  await shot('miniapp-profile')

  await page.goto('http://localhost:5180/#/pages/profile/certification', { waitUntil: 'networkidle' })
  await page.getByText('认证凭证（可选）').waitFor({ timeout: 20000 })
  await page.getByText('上传学生证 / 学信网截图').waitFor({ timeout: 20000 })
  await shot('miniapp-certification')

  await page.goto('http://localhost:5180/#/pages/task/mine', { waitUntil: 'networkidle' })
  await page.getByText('我发布的', { exact: true }).waitFor({ timeout: 20000 })
  await page.getByText('求一本二手数据结构教材').waitFor({ timeout: 20000 })
  await shot('miniapp-my-tasks')

  await page.goto('http://localhost:5180/#/pages/notice/index', { waitUntil: 'networkidle' })
  await page.getByText('收到新的申请', { exact: true }).waitFor({ timeout: 20000 })
  await shot('miniapp-notifications')

  const unverifiedPage = await context.newPage()
  await login(unverifiedPage, 'student02')
  const modal = unverifiedPage.locator('.uni-modal')
  await modal.waitFor({ timeout: 10000 })
  await modal.getByText('稍后', { exact: true }).click()
  await unverifiedPage.goto('http://localhost:5180/#/pages/profile/index', { waitUntil: 'networkidle' })
  await unverifiedPage.getByText('陈同学', { exact: true }).waitFor({ timeout: 20000 })
  await unverifiedPage.getByText('未认证', { exact: true }).waitFor({ timeout: 20000 })
  await unverifiedPage.waitForTimeout(500)
  await unverifiedPage.screenshot({ path: resolve(shots, 'miniapp-unverified.png') })
  await unverifiedPage.close()

  console.log('miniapp smoke passed')
} finally {
  await browser.close()
}
