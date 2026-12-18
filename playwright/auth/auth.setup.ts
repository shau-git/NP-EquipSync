import { test as setup } from '@playwright/test'
import { LoginPage } from '../pages/LoginPage'
import { PW, testUser, baseUrl } from '../data'

// start setting up log in
for (const {user, email, storageState} of testUser) {
    console.log(user)
    console.log(email + " ......................")

    setup(`authenticate ${user}`, async ({ page }) => {

        await page.goto("localhost:5175")

        const loginPage = new LoginPage(page)

        // Act
        await loginPage.login(email, PW)

        await loginPage.expectAtDashboardPage()

        await page.context().storageState({
            path: storageState
        })


    })
}

// npx playwright test --project=auth_setup --reporter=list --headed