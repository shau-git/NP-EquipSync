import { expect , type Page, type Locator} from '@playwright/test'
import { BasePage } from './BasePage';

export class TeamPage extends BasePage{
    readonly createButton: Locator
    readonly createTeamButton: Locator
    readonly addMemberButton: Locator
    readonly addButton: Locator
    readonly confirmRemoveButton: Locator

    constructor(page: Page) {
        super(page);
        this.createButton = this.getButtonByText('Create')  
        this.createTeamButton = this.getButtonByText(' CREATE TEAM')
        this.addMemberButton = this.getButtonByText(' ADD MEMBER') 
        this.addButton = this.getButtonByText('Add') 
        this.confirmRemoveButton = this.getButtonByText('Confirm') 
    }



    private getModalInputBox(ariaLabel: string) :Locator {
        return this.getModalByLabel(ariaLabel).locator('input')
    }


     
    // --------------------------- create team ---------------------------
    // Act
    async clickCreateTeamButton() {
        await this.createTeamButton.click()
    }

    async fillInTeamName(name: string) {
        await this.getModalInputBox('Create team').fill(name);
    }

    async clickCreateButton() {
        await this.createButton.click()
    }

    // Asert
    async expect_createButtonEnabled() {
        await expect(this.createButton).toBeEnabled();
    }

    async expect_createButtonDisabled() {
        await expect(this.createButton).toBeDisabled();
    }

    async expect_createTeamButtonNotDisplay() {
        await expect(this.createTeamButton).not.toBeVisible()
    }


    // --------------------------- team member ---------------------------

    // ============ shared ============
    // private getMemberRowByEamil(memberEmail: string) {
    //     return this.page.locator('tbody tr').filter({ hasText: new RegExp(memberEmail, 'i') });
    // }

    private emailCellByMember(memberEmail: string) {
        // In your DOM, the checkbox is td index 0 , the NAME is td index 1, EMAIL is td index 2
        return this.getMemberRowByEamil(memberEmail).locator('td').nth(2);
    }

    async selectTeamFromTopBar(teamName: string) {
        //await this.page.getByLabel('team-selector').getByRole('button', { name: teamName, exact: true }).click();
        await  this.getButtonByText(teamName).click()
    }

    // ============ add member ============
    // Act
    async clickAddMemberButton() {
        await this.addMemberButton.click()
    }

    async selectMemberToAdd(ariaLabel: string, email: string) {
        const dialog = this.getModalByLabel(ariaLabel)
        await dialog.locator('input').fill(email)
        await dialog.locator('ul li button', { hasText: new RegExp(email, 'i') }).first().click();

    }

    async clickAddButton() {
        await this.addButton.click()
    }

    // Assert
    async expect_MemberInTable(email: string) {
        await expect(this.emailCellByMember(email)).toBeVisible()
    }
    
    async expect_AddMemberButtonNotDisplay() {
        await expect(this.addMemberButton).not.toBeVisible()
    }

    // ============ remove member ============
    // Act  
    async selectMemberToRemove(memberEmail: string) {
        const memberRow = this.getMemberRowByEamil(memberEmail);
        const removeButton = memberRow.getByRole('button', { name: /remove/i });
        await removeButton.click();
    }

    async clickConfirmRemoveButton() {
        this.confirmRemoveButton.click()
    }

    async expandRemovedMemberList() {
        await this.getButtonByText('Removed members', false).click()
    }

    // Assert
    /** Verify there are no Remove buttons anywhere in the table */
    async expect_NoRemoveButtonInTable() {
        const tableRemoveButtons = this.page
            .locator('tbody')
            .getByRole('button', { name: /remove/i });
        await expect(tableRemoveButtons).toHaveCount(0);
    }

    async expect_MemberInRemovedSection(memberEmail: string) {
        await expect(this.page.getByLabel('removed-member-list').locator('li').filter({ hasText: memberEmail })).toBeVisible()
    }

    async expect_MemberNotInTable(memberEmail: string) {
        await expect(this.emailCellByMember(memberEmail)).not.toBeVisible()
    }

}