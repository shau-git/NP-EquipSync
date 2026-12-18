import { expect } from '@playwright/test'
import { test } from "../../fixtures/fixture"
import { UserPage } from "../../pages/UserPage"

test.describe('assign role test', () => {
    test('should search a user, assign a new role to a user when an admin assign it and show role updated.', async({adminEngineerPage}) => {

        // Arrange
        const userEmail = "jojo@gmail.com"
        const userPage = new UserPage(adminEngineerPage)
        const userRowIndex = 0

        // Act
        await userPage.clickSidebarButton('Account')
        await userPage.clickManageUsersButton()
        await userPage.fillSearchInput("User", userEmail);

        //await userPage.clickEditButton(userRowIndex)
        await userPage.clickEditButtonFromRow(userEmail)

        // Assert
        await userPage.expect_ModalAppear_byLabel("Edit roles")
        await userPage.expect_SaveButtonDisabled()

        // Act
        await userPage.selectRole('Engineer')
        await userPage.selectRole('Oven Manager')

        // Assert
        await userPage.expect_SaveButtonEnabled()
  
        // Act
        await userPage.saveRole()

        // Assert
        await userPage.expect_ReactToastifyAppear("Roles updated")
        await userPage.expect_RowHasRole(userEmail, "Engineer")
        await userPage.expect_RowHasRole(userEmail, "Oven Manager")

    })

    test('should hide the user menu button if the user does not hold an admin role', async({ovenManagerPage}) => {

        // Arrange
        const user = new UserPage(ovenManagerPage)

        // Act
        await user.clickSidebarButton("Account")

        // Assert
        await expect(user.manageUserButton).not.toBeVisible()

    })

})

// npx playwright test tests/role/add_role.spec.ts --headed --project=chromium --reporter=list

