import { test as base, type Page } from '@playwright/test'
import { baseUrl, testUser } from '../data'


type MyFixtures = {
    loggedOutPage: Page
    adminEngineerPage: Page
    ovenManagerPage: Page
}

export const test = base.extend<MyFixtures>({
    // Logged out
    loggedOutPage: async ({ browser }, use) => {

        const context = await browser.newContext({
            storageState: undefined
        })

        const page = await context.newPage()

        await page.goto(baseUrl)

        await use(page)

        await context.close()
    },

    // admin & Engineer
    adminEngineerPage: async ({ browser }, use) => {

        const context = await browser.newContext({
            storageState: "auth/.auth/admin_engr.json"
        })

        const page = await context.newPage()

        await page.goto(baseUrl)

        await use(page)

        await context.close()
    },

    // oven manager
    ovenManagerPage: async ({ browser }, use) => {

        const context = await browser.newContext({
            storageState: "auth/.auth/oven_manager.json"
        })

        const page = await context.newPage()

        await page.goto(baseUrl)

        await use(page)

        await context.close()
    },

})