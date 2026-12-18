import { test } from "../../fixtures/fixture"
import { UserPage } from "../../pages/UserPage"

test.describe('remove role test', () => {
    test('should search a user, remove role to a user when an admin peforming it and show role updated.', async({adminEngineerPage}) => {

        // Arrange
        const userEmail = "gyro@gmail.com"
        const userPage = new UserPage(adminEngineerPage)
        const userRowIndex = 0

        // Act
        await userPage.clickSidebarButton('Account')
        await userPage.clickManageUsersButton()
        await userPage.fillSearchInput("User", userEmail);

        // Assert
        await userPage.expect_RowHasRole(userEmail, "Oven Manager", false)

        // Act
        // await userPage.clickEditButton(userRowIndex)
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

    })
})

// npx playwright test tests/role/remove_role.spec.ts --headed --project=chromium --reporter=list