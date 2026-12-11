import { configureStore } from "@reduxjs/toolkit";
import authReducer from "./auth/authSlice"
import usersReducer from "./user/usersSlice"
import teamReducer from "./team/teamSlice"
import masterItemReducer from "./masterItem/masterItemSlice"

const store = configureStore({
    reducer: {
        auth: authReducer,
        users: usersReducer, 
        team: teamReducer,
        masterItem: masterItemReducer
    }
})

export type RootState = ReturnType<typeof store.getState>;
export type AppDispatch = typeof store.dispatch;
export default store
