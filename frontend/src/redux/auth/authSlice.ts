import {createSlice, createAsyncThunk } from "@reduxjs/toolkit"
import type {User} from "../user/usersSlice.type"
import { ApiError, request } from "../api"


// ------------------------------------- Types & data ------------------------------------- 
interface AuthState  {
    user: User | null
    isAuthenticated: boolean
    isInitialized: boolean  
    networkError: boolean    
}



// ------------------------------------- initial state -------------------------------------
const initialState: AuthState = {
    user: null,
    isAuthenticated: false,
    isInitialized: false,
    networkError: false,
}



// -------------------------------------  Action -------------------------------------
// get current user data
// const fetchCurrentUser = createAsyncThunk<
//     User, // what the thunk returns on success (fulfilled payload)
//     void, // the argument you pass when calling it
//     { rejectValue: 'unauthorized' | 'network' } // extra config, here the tpye of the rejection payload
// >('auth/fetchCurrentUser', async (_, { rejectWithValue }) => {
//     try {
//         const res = await fetch(`${BACKEND_DOMAIN}/api/user/currentUser`, {
//             credentials: 'include'
// 		})
        
//         // fetch doesn't throw on HTTP errors, so check the status manually
//         if (res.status === 401) return rejectWithValue('unauthorized')
//         if (!res.ok) return rejectWithValue('network')

//         return (await res.json()) as User
//     } catch (e) {
//         // only network failures (offline, DNS, CORS) end up here
//         console.error(e)
//         return rejectWithValue('network')
//     }
// })
const fetchCurrentUser = createAsyncThunk<User, void, { rejectValue: "unauthorized" | "network" }>(
	"auth/fetchCurrentUser",
	async (_, { rejectWithValue }) => {
		try {
			return await request<User>("/api/user/currentUser")
		} catch (e) {
			return rejectWithValue(e instanceof ApiError && e.status === 401 ? "unauthorized" : "network")
		}
	}
)


// logout from app
// const logoutUser = createAsyncThunk('auth/logout', async () => {
// 	await fetch(`${BACKEND_DOMAIN}/api/auth/logout`, {
// 		method: 'POST',
// 		credentials: 'include',
// 	})
// })
const logoutUser = createAsyncThunk("auth/logout", async () => {
	try {
		await request<void>("/api/auth/logout", { method: "POST" })
	} catch (e) {
		// an HTTP error (e.g. session already expired) still means "log out locally";
		// only a real network failure should stop it
		if (!(e instanceof ApiError) || e.status === 0) throw e
	}
})

// ------------------------------------- slice -------------------------------------
const authSlice = createSlice({
    name: 'auth',
    initialState,
    reducers: {},
    extraReducers: (builder) => {
    	builder
			.addCase(fetchCurrentUser.fulfilled, (state, action) => {
				// 200: logged in
				state.user = action.payload
				state.isAuthenticated = true
				state.isInitialized = true
				state.networkError = false
			})
			.addCase(fetchCurrentUser.rejected, (state, action) => {
				console.error(action)
				state.isInitialized = true // the reply (or failure) has arrived
				if (action.payload === 'unauthorized') {
					// 401: definitely not logged in
					state.user = null
					state.isAuthenticated = false
					state.networkError = false
				} else {
					// couldn't reach the server: we DON'T know, so don't send to Google
					state.networkError = true
				}
			})
			.addCase(logoutUser.fulfilled, () => ({ ...initialState, isInitialized: true }))
	},
})


export { fetchCurrentUser, logoutUser }
export default authSlice.reducer 