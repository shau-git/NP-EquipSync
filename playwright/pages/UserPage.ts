import { expect , type Page, type Locator} from '@playwright/test'
import { BasePage } from './BasePage';

export type RoleName = 'Operator' | 'Admin' | 'Oven Manager' | 'Engineer';

export class UserPage extends BasePage{
    // readonly userIconButton: Locator
    readonly manageUserButton: Locator
    readonly saveButton: Locator

    constructor(page: Page) {
        super(page);
        // this.userIconButton = page.getByLabel('Account')
        this.manageUserButton = page.locator("a:has-text('Manage users')")
        this.saveButton = this.getButtonByText('Save') 
    }


    // async clickUserIcon() {
    //     await this.userIconButton.click()
    // }


    async clickManageUsersButton() {
        await this.manageUserButton.click()
        await expect(this.page.getByText('Role Management')).toBeVisible()
    }


    


    async selectRole(roleName: RoleName, checked = true) {
        if (checked) {
            await this.page.getByLabel(roleName).check()
        } else {
            await this.page.getByLabel(roleName).uncheck()
        }
    }


    async saveRole() {
        await this.saveButton.click()
    }


    async expect_SaveButtonDisabled() {
        await expect(this.saveButton).toBeDisabled();
    }

    async expect_SaveButtonEnabled() {
        await expect(this.saveButton).toBeEnabled();
    }


    // async expect_RowHasRole(rowIndex: number, roleName: RoleName, shouldHave=true) {
    //     // Note: if there is a header row inside <tbody>, use 'table tr' instead of 'tbody tr'
    //     const row = this.page.locator('tbody tr').nth(rowIndex);
    //     const roleBadge = row.locator('span', { hasText: new RegExp(`^${roleName}$`) });

    //     if (shouldHave) {
    //         await expect(roleBadge).toBeVisible();
    //     } else {
    //         await expect(roleBadge).toHaveCount(0);
    //     }
    // }




    // async clickEditButton(index: number) {
    //     await this.page.locator('button[name="edit role"]').nth(index).click();
    // }


    async clickEditButtonFromRow(memberEmail: string) {
        const memberRow = this.getMemberRowByEamil(memberEmail);
        const editButton = memberRow.locator('button[name="edit role"]')
        await editButton.click()
    }

    async expect_RowHasRole(memberEmail: string, roleName: RoleName, shouldHave=true) {
        // Note: if there is a header row inside <tbody>, use 'table tr' instead of 'tbody tr'
        const row = this.getMemberRowByEamil(memberEmail)
        const roleBadge = row.locator('span', { hasText: new RegExp(`^${roleName}$`) });

        if (shouldHave) {
            await expect(roleBadge).toBeVisible();
        } else {
            await expect(roleBadge).toHaveCount(0);
        }
    }
}
