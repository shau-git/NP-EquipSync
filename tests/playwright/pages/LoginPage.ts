import { expect , type Page, type Locator} from '@playwright/test'

export class LoginPage {
    readonly page: Page
    readonly userIconButton: Locator
    readonly loginOptionButton: Locator

    readonly emailInput: Locator
    readonly passwordInput: Locator
    readonly nextButton: Locator
    readonly continueButton: Locator

    readonly EquipSync: Locator

    constructor(page: Page) {
        this.page = page

        // Login modal
        this.userIconButton = page.locator('#user')
        this.loginOptionButton = page.getByRole('button', { name: 'Login' })

        // Login form
        this.emailInput = page.locator("input[name='identifier']")
        this.passwordInput = page.locator("input[type='password']")
        this.nextButton = page.getByText('Next')
        this.continueButton = page.getByText('Continue')

        // Login result
        this.EquipSync = page.getByText('Sucessfully Logged In.')
    }


    async login(email: string, password: string) {
        // fill in email
        await this.emailInput.waitFor({ state: 'visible' })

        await this.emailInput.fill(email)
        console.log(this.emailInput)
        await this.nextButton.click()

        await this.page.waitForTimeout(10000)

        // fill in password
        await this.passwordInput.fill(password)
        await this.nextButton.click()

        // wait for your continue button to appear
        await this.continueButton.waitFor({ state: 'visible' });
        await this.continueButton.click()
    }

    async expectAtDashboardPage() {
        await expect(this.page.getByText('EQUIPSYNC')).toBeVisible()
    }

    async logout() {
        await this.userIconButton.click()
        await expect(this.loginOptionButton).toBeVisible()
    }


    async expectAtSignPage() {
        await this.page.waitForURL(/accounts\.google\.com/)
        await expect(this.page.getByText("Sign in with Google")).toBeVisible()
    }
}