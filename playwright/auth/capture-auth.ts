// auth/capture-auth.ts
import { chromium } from '@playwright/test'
import fs from 'fs'

const name = process.argv[2] // e.g. admin_engr or operator
if (!name) throw new Error('Usage: npx ts-node auth/capture-auth.ts <name>')

;(async () => {
  const browser = await chromium.connectOverCDP('http://127.0.0.1:9222')
  const context = browser.contexts()[0]
  const state = await context.storageState()

  const trimmed = {
    cookies: state.cookies.filter(
      c => c.domain === 'localhost' && c.name === 'equipsync_cookie'
    ),
    origins: [],
  }
  fs.writeFileSync(`auth/.auth/${name}.json`, JSON.stringify(trimmed, null, 2))
  await browser.close()
})()


// & "C:\Program Files\Google\Chrome\Application\chrome.exe" --remote-debugging-port=9222 --user-data-dir="D:\School\SchoolNotes\5_Industry_Pratice\00_Equipsync\playwright\.chrome-profile"
// http://localhost:9222/json/version
// http://localhost:5175/
// npx ts-node auth/capture-auth.ts admin_engr
// npx ts-node auth/capture-auth.ts oven_manager