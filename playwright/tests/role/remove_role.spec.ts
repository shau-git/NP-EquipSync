import {expect} from '@playwright/test'
import { test } from "../../fixtures/fixture"
import { UserPage } from "../../pages/UserPage"

test.describe('remove role test', () => {
    test('should search a user, remove role to a user when an admin peforming it and show role updated.', async({adminEngineerPage}) => {

        // Arrange
        const userEmail = "gyro@gmail.com"
        const userPage = new UserPage(adminEngineerPage)

        // Act
        await expect(adminEngineerPage.getByText('Loading...')).toBeHidden({ timeout: 30000 });
        await userPage.clickSidebarButton('Account')
        await userPage.clickManageUsersButton()
        await userPage.fillSearchInput("User", userEmail);

        // Assert
        await userPage.expect_RowHasRole(userEmail, "Oven Manager", false)

        // Act
        await userPage.clickEditButtonFromRow(userEmail)

        // Assert
        await userPage.expect_ModalAppear_byLabel("Edit roles")
        await userPage.expect_SaveButtonDisabled()

        // Act
        await userPage.selectRole('Oven Manager', false)

        // Assert
        await userPage.expect_SaveButtonEnabled()


        // Act
        await userPage.saveRole()

        // Assert
        await userPage.expect_ReactToastifyAppear("Roles updated")
        await userPage.expect_RowHasRole(userEmail, "Oven Manager", false)
        await adminEngineerPage.waitForTimeout(3000)

    })
})

// npx playwright test tests/role/remove_role.spec.ts --headed --project=chromium --reporter=list