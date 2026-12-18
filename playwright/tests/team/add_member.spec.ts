import { test } from "../../fixtures/fixture"
import { TeamPage } from "../../pages/team_page"

test.describe('add team member', () => {
    test("should allow an engineer to click add member, search for a user, add them, and display 'Team member added'", async({adminEngineerPage}) => {
        // Arrange
        const teamName = "Team B"
        const ariaLabel = `Add to ${teamName}`
        const memberEmail = "gyro@gmail.com"
        const teamPage = new TeamPage(adminEngineerPage)

        // Act
        // select the team to add team member
        await teamPage.clickSidebarButton("Team")
        await teamPage.selectTeamFromTopBar(teamName)
        await adminEngineerPage.waitForTimeout(3000)
        await teamPage.clickAddMemberButton()

        // Assert
        await teamPage.expect_ModalAppear_byLabel(ariaLabel)

        // Act
        await teamPage.selectMemberToAdd(ariaLabel, memberEmail)
        await teamPage.clickAddButton()

        // Assert
        await teamPage.expect_MemberInTable(memberEmail)
        await teamPage.expect_ReactToastifyAppear(`Member added to team successfully`)
    })


    test("should not display 'ADD MEMBER' button if the user does not hold engineer role.'", async({ovenManagerPage}) => {
        // Arrange
        const teamPage = new TeamPage(ovenManagerPage)

        // Act 
        await teamPage.clickSidebarButton("Team")

        // Assert
        await teamPage.expect_NoRemoveButtonInTable()
    })
})

// npx playwright test tests/team/add_member.spec.ts --headed --project=chromium --reporter=list