import { createSlice, isAnyOf, isFulfilled, isPending, isRejected , type PayloadAction } from "@reduxjs/toolkit"
import { apiThunk, request, GENERIC_ERROR} from "../api"
import { logoutUser } from "../auth/authSlice";


// ------------------------------------- Types & data ------------------------------------- 
import type {Team, TeamMembers,  TeamState} from "./teamSlice.type"

interface CreateTeamReturned {
    team: Team; 
    message: string
}

type MemberResult = { teamId: number; teamMember: TeamMembers; message: string }
type MemberArgs = { teamId: number; userId: number }



// ------------------------------------- initial state -------------------------------------
const initialState: TeamState = { teams: [], selectedId: null, status: "idle", error: null, saving: false }




// -------------------------------------  Action -------------------------------------

// GET the teams the logged-in user belongs to
export const fetchMyTeams = apiThunk<Team[]>("team/fetchMine", () => request<Team[]>("/api/team/getYourTeam"))
//           ^^^^^^^^^^^                      ^^^^^^^^^^^^^^^
//           variable name                    action type string


// POST create a team; the backend replies { teamInfo, message }
export const createTeam = apiThunk<CreateTeamReturned, string>("team/create", async (name) => {
    const data = await request<CreateTeamReturned>("/api/team", {
        method: "POST",
        body: JSON.stringify({ name }),
    })
    return { team: data.team, message: data.message }
})


// add and remove share the same URL and response { teamMember, message }
const memberThunk = (type: string, method: "POST" | "DELETE") =>
    apiThunk<MemberResult, MemberArgs>(type, async ({ teamId, userId }) => {
        const data = await request<{ teamMember: TeamMembers; message: string }>(`/api/team/${teamId}/member`, {
            method,
            body: JSON.stringify({ userId }),
        })
    return { teamId, ...data }
  })

export const addTeamMember = memberThunk("team/addMember", "POST") // assumed method
export const removeTeamMember = memberThunk("team/removeMember", "DELETE")






// ------------------------------------- slice -------------------------------------
// replaces the team's member lists with the fresh ones from the server
const applyMembers = (state: TeamState, action: PayloadAction<MemberResult>) => {
    const team = state.teams.find((team) => team.teamId === action.payload.teamId)
    if (team) team.teamMember = action.payload.teamMember
}


const teamSlice = createSlice({
    name: "team",
    initialState,
    reducers: {
        selectTeam(state, action: PayloadAction<number>) {
        state.selectedId = action.payload
        },
    },
    extraReducers: (builder) => {
        builder
        .addCase(fetchMyTeams.pending, (state) => {
            state.status = "loading"
            state.error = null
        })
        .addCase(fetchMyTeams.fulfilled, (state, action) => {
            state.status = "succeeded"
            state.teams = action.payload
            // keep the current selection if it still exists, otherwise pick the first team
            if (!action.payload.some((team) => team.teamId === state.selectedId)) {
            state.selectedId = action.payload[0]?.teamId ?? null
            }
        })
        .addCase(fetchMyTeams.rejected, (state, action) => {
            state.status = "failed"
            state.error = action.payload ?? GENERIC_ERROR
        })
        .addCase(createTeam.fulfilled, (state, action) => {
            state.teams.push(action.payload.team)
            state.selectedId = action.payload.team.teamId // jump to the new team
        })
        .addCase(addTeamMember.fulfilled, applyMembers)
        .addCase(removeTeamMember.fulfilled, applyMembers)
        .addCase(logoutUser.fulfilled, () => initialState)
        // matchers must come after all addCase calls.
        // they run after the cases above, so `saving` is handled in one place:
        .addMatcher(isPending(createTeam, addTeamMember, removeTeamMember), (state) => {
            state.saving = true
        })
        .addMatcher(
            isAnyOf(
                isFulfilled(createTeam, addTeamMember, removeTeamMember),
                isRejected(createTeam, addTeamMember, removeTeamMember)
            ),
            (state) => {
                state.saving = false
            }
        )
    },
})

export const { selectTeam } = teamSlice.actions
export default teamSlice.reducer