import { createAsyncThunk } from "@reduxjs/toolkit"

const BACKEND_DOMAIN = import.meta.env.VITE_BACKEND_DOMAIN

export type LoadStatus = "idle" | "loading" | "succeeded" | "failed"
export const NETWORK_ERROR = "Can't reach the server. Check your connection."
export const GENERIC_ERROR = "Something went wrong. Please try again."


// status 0 = no response at all (offline, server down, CORS)
export class ApiError extends Error {
    status: number
    constructor(message: string, status: number) {
        super(message)
        this.status = status
    }
}


// one place for fetch: cookies, JSON, and the backend's `message` on errors
/*
async functions always wrap their return value in a Promise, so async always returns Promise<T>;
success: callers get T once awaited
failed: throwing ApiError rejects the promise instead of returning T
*/
export async function request<T>(path: string, init: RequestInit = {}): Promise<T> {
    let res: Response
    try {
        res = await fetch(`${BACKEND_DOMAIN}${path}`, {
            credentials: "include",
            ...init,
            headers: {
                // only send Content-Type when there is a request body (avoids needless CORS preflight on GET), it skips setting this header to avoid triggering unnecessary CORS preflight requests.
                // JSON header only for JSON bodies; FormData needs the browser to set its own boundary
                ...(init.body && !(init.body instanceof FormData) ? { "Content-Type": "application/json" } : {}),
                ...init.headers,
            },
        })
    } catch {
        throw new ApiError(NETWORK_ERROR, 0)
    }
    const body = await res.json().catch(() => null) // empty body -> null
    // if the response status is not ok , get the error message field from the response body
    // this will be passed to the action.payload in the .rejected
    if (!res.ok) throw new ApiError(body?.message ?? GENERIC_ERROR, res.status) 
    return body as T
}



// createAsyncThunk with the try/catch + rejectWithValue written once
// fn just calls request() and returns the data; any thrown error becomes the rejected payload (a string)
// U=Void is a default generic type parameter in TypeScript. It lets you call apiThunk for endpoints that take no input arguments without having to manually write void every time, jusst like a default value for paramter in a function
/* 
createAsyncThunk<
    T,    // what the thunk returns on success (fulfilled payload)
    U,      // the argument you pass when calling it
    { rejectValue: string }         // extra config, here the tpye of the rejection payload
*/
export const apiThunk = <T, U = void>(type: string, fn: (arg: U) => Promise<T>) =>
    createAsyncThunk<T, U, { rejectValue: string }>(type, async (arg, { rejectWithValue }) => {
        try {
            return await fn(arg)
        } catch (e) {
            console.error(e)
            return rejectWithValue(e instanceof Error ? e.message : GENERIC_ERROR)
        }
})