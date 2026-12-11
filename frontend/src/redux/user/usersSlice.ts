import {createSlice, createAsyncThunk } from "@reduxjs/toolkit"
import type {User} from "./usersSlice.type"
import type {Role} from "../../components/role/roles"
import { apiThunk, request, GENERIC_ERROR, type LoadStatus} from "../api"
import { logoutUser } from "../auth/authSlice";



// -------------------------------- Types & data -------------------------------- 
type UsersState = {
    userList: User[]
    status: LoadStatus // loading state of the user list
    error: string | null                                 // error from loading the list
    saving: boolean                                      // true while a role update is in flight
    saveError: string | null                             // error from saving, shown in the modal
}



//  ------------------------------------- initial state -------------------------------------
const initialState: UsersState = {
    userList: [],
    status: "idle",
    error: null,
    saving: false,
    saveError: null,
}



// -------------------------------------  Action -------------------------------------
// GET all users 
// export const fetchUsers = createAsyncThunk<User[], void, { rejectValue: string }>(
//     "users/fetchUsers",
//     async (_, { rejectWithValue }) => {
//         try {
//             const res = await fetch(`${BACKEND_DOMAIN}/api/user/allUser`, { credentials: "include" })
//             if (!res.ok) return rejectWithValue("Failed to load users")
//             return (await res.json()) as User[]
//         } catch {
//             return rejectWithValue("Network error")
//         }
//     }
// )
export const fetchUsers = apiThunk<User[]>("users/fetchUsers", () => request<User[]>("/api/user/allUser"))


// add/remove roles one request at a time (POST adds one role, DELETE removes one)
// export const updateUserRoles = createAsyncThunk<
//     User,                                        // the updated user returned by the server
//     { userId: number; addNewRoleList: Role[]; removeRoleList: Role[] },
//     { rejectValue: string }
// >("users/updateUserRoles", async ({ userId, addNewRoleList, removeRoleList }, { rejectWithValue }) => {
//     const send = (method: "POST" | "DELETE", role: Role) =>
//         // function for sending the role updating
//         fetch(`${BACKEND_DOMAIN}/api/user/${userId}/roles`, {
//             method,
//             credentials: "include",
//             headers: { "Content-Type": "application/json" },
//             body: JSON.stringify({ name: role }), // matches RoleRequestDTO
//         })

//     try {
//         // only initial value can be null
//         let latest: User | null = null

//         // sequential on purpose: stop at the first failure
//         for (const role of addNewRoleList) {
//             const res = await send("POST", role)
//             if (!res.ok) return rejectWithValue(`Failed to add ${role}`)
//             latest = (await res.json()) as User
//         }
//         for (const role of removeRoleList) {
//             const res = await send("DELETE", role)
//             if (!res.ok) return rejectWithValue(`Failed to remove ${role}`)
//             latest = (await res.json()) as User
//         }

//         return latest! // the last response has the final role list
//     } catch {
//         return rejectWithValue("Network error")
//     }
// })

// the backend adds/removes one role per request, so send them one by one
export const updateUserRoles = apiThunk<
    User, // the updated user returned by the server
    { userId: number; addNewRoleList: Role[]; removeRoleList: Role[] }
>("users/updateUserRoles", async ({ userId, addNewRoleList, removeRoleList }) => {
    const send = (method: "POST" | "DELETE", role: Role) =>
        request<User>(`/api/user/${userId}/roles`, { method, body: JSON.stringify({ name: role }) })

    let latest: User | undefined
    // sequential on purpose: stops at the first failure (request throws)
    for (const role of addNewRoleList) latest = await send("POST", role)
    for (const role of removeRoleList) latest = await send("DELETE", role)

    if (!latest) throw new Error("No role changes to save") // both lists were empty
    return latest // the last response has the final role list
})


// ------------------------------------- slice -------------------------------------
const usersSlice = createSlice({
    name: 'user',
    initialState,
    reducers: {
        // called when the modal closes, so an old error doesn't show next time
        clearSaveError(state) {
            state.saveError = null
        },
    },
    extraReducers: (builder) => {
        builder
            // load list
            .addCase(fetchUsers.pending, (state) => {
                state.status = "loading"
                state.error = null
        })
            .addCase(fetchUsers.fulfilled, (state, action) => {
                state.status = "succeeded"
                state.userList = action.payload
        })
            .addCase(fetchUsers.rejected, (state, action) => {
                state.status = "failed"
                state.error = action.payload ?? GENERIC_ERROR
        })
            // save roles
            .addCase(updateUserRoles.pending, (state) => {
                state.saving = true
                state.saveError = null
        })
            .addCase(updateUserRoles.fulfilled, (state, action) => {
                state.saving = false
                const targetUserIndex = state.userList.findIndex((user) => user.userId === action.payload.userId)
                if (targetUserIndex != -1) state.userList[targetUserIndex] = action.payload // use the server's version
        })
            .addCase(updateUserRoles.rejected, (state, action) => {
                state.saving = false
                state.saveError = action.payload ?? GENERIC_ERROR
        })
        .addCase(logoutUser.fulfilled, () => initialState) // don't keep the old user's data
    },
})


export const { clearSaveError } = usersSlice.actions
export default usersSlice.reducer