import { test } from "../../fixtures/fixture"
import { TeamPage } from "../../pages/team_page"



test.describe('create team', () => {
    test("should create a team when an engineer submits it and display 'Team Created'", async({adminEngineerPage}) => {
        // Arrange
        const newTeamName = "Team E"
        const teamPage = new TeamPage(adminEngineerPage)
        // Act
        await teamPage.clickSidebarButton("Team")
        await teamPage.clickCreateTeamButton()
        // Assert
        await adminEngineerPage.waitForTimeout(2000)
        await teamPage.expect_ModalAppear_byLabel("Create team")

        // Act
        await teamPage.fillInTeamName(newTeamName)
        await teamPage.clickCreateButton()

        // Assert
        await adminEngineerPage.waitForTimeout(2000)
        await teamPage.expect_ReactToastifyAppear(`${newTeamName} created!`)
    })


    test("should display 'Team already exists' when an engineer submits a duplicate team name", async({adminEngineerPage}) => {
        // Arrange
        const teamName = "Team A"
        const teamPage = new TeamPage(adminEngineerPage)
        // Act
        await teamPage.clickSidebarButton("Team")
        await teamPage.clickCreateTeamButton()
        // Assert
        await teamPage.expect_ModalAppear_byLabel("Create team")

        // Act
        await teamPage.fillInTeamName(teamName)
        await teamPage.clickCreateButton()

        // Assert
        // expect the modal still appearing
        await teamPage.expect_ModalAppear_byLabel("Create team")
        await teamPage.expect_ReactToastifyAppear(`Team already exists with name: ${teamName}`)
    })


    test("should not display 'CREATE TEAM' button if the user does not hold engineer role.", async({ovenManagerPage}) => {
        // Arrange
        const teamPage = new TeamPage(ovenManagerPage)

        // Act
        await teamPage.clickSidebarButton("Team")

        // Assert
        await teamPage.expect_createTeamButtonNotDisplay()
    })

})
// npx playwright test tests/team/create_team.spec.ts --headed --project=chromium --reporter=list