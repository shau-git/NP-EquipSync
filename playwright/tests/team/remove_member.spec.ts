import { test } from "../../fixtures/fixture"
import { TeamPage } from "../../pages/team_page"


test.describe('remove team member', () => {
    test("should allow an engineer to click remove member and display 'Member removed from team successfully'", async({adminEngineerPage}) => {
        // Arrange
        const teamName = "Team B"
        const ariaLabel = 'Remove member'
        const memberEmail = "np.fsd.equipsync@gmail.com"
        const teamPage = new TeamPage(adminEngineerPage)

        // Act
        await teamPage.clickSidebarButton("Team")
        await teamPage.selectTeamFromTopBar(teamName)
        await teamPage.selectMemberToRemove(memberEmail)

        // Assert
        await teamPage.expect_ModalAppear_byLabel(ariaLabel)

        // Act
        await teamPage.clickConfirmRemoveButton()
        await teamPage.expandRemovedMemberList()


        // Assert
        await teamPage.expect_MemberNotInTable(memberEmail)
        await adminEngineerPage.waitForTimeout(2000)
        await teamPage.expect_MemberInRemovedSection(memberEmail)
        await teamPage.expect_ReactToastifyAppear(`Member removed from team successfully`)
    })

    test("should not display 'Remove' button in the team member table if the user does not hold engineer role.'", async({ovenManagerPage}) => {
        // Arrange
        const teamPage = new TeamPage(ovenManagerPage)

        // Act 
        await teamPage.clickSidebarButton("Team")
        
        // Assert
        await teamPage.expect_AddMemberButtonNotDisplay()
    })
})

// npx playwright test tests/team/remove_member.spec.ts --headed --project=chromium --reporter=list