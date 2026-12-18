import { test } from "../../fixtures/fixture"
import { expect } from '@playwright/test'

test.describe('login test', () => {
    test('should redirected to the Google sign-in page if user visit the app while not logged in.', async({loggedOutPage}) => {

        // Assert
        await loggedOutPage.waitForURL(/accounts\.google\.com/)
        await expect(loggedOutPage.getByText("Sign in with Google")).toBeVisible()

    })
})