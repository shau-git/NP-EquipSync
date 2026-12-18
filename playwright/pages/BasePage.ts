import { expect, type Locator, type Page } from '@playwright/test';

export abstract class BasePage {
    readonly page: Page;

    constructor(page: Page) {
        this.page = page;
    }


    // --------------------------------- Input Search bar ---------------------------------
    /** Clear and optionally type into an input field */
    async clearInput(input_id: string) {
        await this.getInputBar(input_id).clear();
    }

    /** Common search input helper (e.g. "Search name or email") */
    async fillSearchInput(input_id: string, query: string) {
        await this.getInputBar(input_id).fill(query);
    }

    getInputBar(input_id: string): Locator {
        return this.page.locator(`input[id='Search-${input_id}']`)
    }

    // --------------------------------- shared button locator ---------------------------------
    getButtonByText(text: string, exact: boolean = true): Locator {
        return this.page.getByRole('button', { name: text, exact })
    }

    // --------------------------------- Modal ---------------------------------
    getModalByLabel(ariaLabel: string): Locator {
        return this.page.getByRole('dialog', { name: ariaLabel })
    }

    async expect_ModalAppear_byLabel(text: string) {
        await expect(this.page.getByLabel(text)).toBeVisible()
    }

    // --------------------------------- Sidebar ---------------------------------
    async clickSidebarButton(page: string) {
        return this.page.getByLabel(page).click()
    }

    /** Wait for text to become visible on the page */
    // async expectTextVisible(text: string | RegExp) {
    //     await expect(this.page.getByText(text).first()).toBeVisible();
    // }

    // --------------------------------- Table ---------------------------------
    getMemberRowByEamil(memberEmail: string) {
        return this.page.locator('tbody tr').filter({ hasText: new RegExp(memberEmail, 'i') });
    }
    
    // --------------------------------- React Toastify ---------------------------------
    async expect_ReactToastifyAppear(text: string) {
        await expect(this.page.getByText(text)).toBeVisible()
    }
}