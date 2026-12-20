import { chromium, request } from '@playwright/test';

// Runs once before all tests. The first request to each server is slow (cold start), and
// without this the first test absorbs that delay and times out; later tests pass because
// everything is already warm.
export default async function globalSetup() {
  const api = 'http://127.0.0.1:8081';
  const app = 'http://localhost:5175';

  // Backend warm-up: the first calls load the security filters, JPA, springdoc, etc.
  // Errors are ignored on purpose, because we only want to wake it up, not assert anything.
  const ctx = await request.newContext();
  for (let i = 0; i < 3; i++) {
    await ctx.get(`${api}/api/user/currentUser`).catch(() => {});
  }
  await ctx.dispose();

  // Frontend warm-up: Vite compiles and pre-bundles the app on the first page load,
  // so we load it once in a real browser and wait until the network is idle.
  const browser = await chromium.launch();
  const page = await browser.newPage();
  await page.goto(app, { waitUntil: 'networkidle', timeout: 120_000 }).catch(() => {});
  await browser.close();
}